# API · 에러 · 통신 규칙

## REST API

- RESTful로 설계하고, 리소스 이름은 복수형 명사를 쓴다.
- 응답은 `ApiResponses`로 만든 `ResponseEntity<ApiResponse<T>>`를 반환한다. 그래야 HTTP 상태 코드와 body의 `status`가 일치한다.
- 페이지네이션: 페이지 번호는 0부터, 기본 크기는 20. `PageConstants`를 쓰고 `PageResult`/`CursorResult`로 반환한다.
- springdoc api-docs 경로: `/api/coupon-service/v3/api-docs`

### 경로 규칙

| 구분 | 경로 | Controller 예 |
|---|---|---|
| 사용자 | `/api/v1/coupons/**`, `/api/v1/shop-coupons/**` | `UserCouponController`, `UserCouponClaimController`, `ShopCouponController` |
| 판매자 | `/api/v1/seller/coupons/shops/{shopId}/**` | `SellerShopCouponController` |
| 관리자 | `/api/v1/admin/coupons/**` | `AdminCouponController` |
| 내부(서비스 간) | `/internal/v1/coupons/shops/**` | `InternalShopCouponController` |
| 테스트 | `/api/v1/test/coupons/**` | `TestCouponController` |

- 판매자, 관리자, 내부, 테스트 API는 Controller를 분리한다. 모두 각 도메인의 `presentation/controller`에 둔다.
- 공통 쿠폰(`Coupon`) CRUD는 서비스 내부에서만 쓰고 공개 API로 제공하지 않는다. 동작 확인용으로 테스트 API만 둔다.
- 내부 API는 Gateway로 외부에 노출하지 않는 것을 전제로 한다.
- 판매자 API는 `shopId`를 경로 변수로 받는다. Gateway는 `/api/v1/seller/coupons/shops/*/**`를 coupon-service로 라우팅해야 한다.

### 요청자 식별과 역할 (common-auth)

- 게이트웨이가 `X-Account-Id`(UUID)와 `X-User-Role`(`MEMBER`·`SELLER`·`MANAGER`)을 넣는다. 서비스는 `@RequestHeader`로 직접 읽지 않는다.
- 로그인이 필요한 API: `@CurrentUser AuthUser user`. 헤더가 없거나 UUID가 아니면 401(`COMMON4010`)이다.
- 로그인이 선택인 API: `@CurrentUser(required = false) AuthUser user`. `user`는 `null`일 수 있고, 헤더 형식이 틀려도 `null`(비로그인)로 본다.
  - 컨트롤러에서 `user == null ? null : user.accountId()`로 ID만 Service·Facade에 넘긴다.
- 역할 제한: `@RequireRole(UserRole.MANAGER)`를 컨트롤러 메서드에 붙인다. 헤더가 없으면 401, 역할이 맞지 않으면 403(`COMMON4030`)이다.
- Swagger: `AuthUser` 파라미터는 `@Parameter(hidden = true)`로 숨기고, 헤더 이름은 operation 설명이나 응답 설명에 쓴다.
- `@WebMvcTest`는 `CommonAuthAutoConfiguration`을 읽지 않으므로 테스트에 `@Import(CommonAuthAutoConfiguration.class)`를 추가한다.
- 서비스 간 호출의 내부 토큰(`X-Internal-Token`)은 아직 Feign에 연결하지 않았다. 후속 작업에서 Feign `RequestInterceptor`로 붙인다.

### 판매자 API 권한 확인

- 조회(GET)는 쇼핑몰 관리자 권한을 확인하지 않는다. 판매자는 쇼핑몰 서비스의 내 쇼핑몰 목록(관리자 권한이 있는 쇼핑몰만 노출)에서 진입하고, 프론트가 진입 경로를 제한한다. 조회마다 shop-service를 호출하면 응답이 느려지기 때문이다.
- 생성·수정·삭제(POST, PUT, PATCH, DELETE)는 shop-service에 `shopId`와 요청자 ID를 보내 쇼핑몰 관리자인지 확인한 뒤 처리한다. 관리자가 아니면 403으로 응답한다.
  - 요청자 ID는 들어올 때 `X-Account-Id`로 받고(`@CurrentUser`), shop-service로 나갈 때는 경로 변수 `shopAdminId`로 보낸다. 헤더는 보내지 않는다(live-service와 같은 계약).
  - 호출: `GET /api/v1/internal/shops/{shopUuid}/admins/{shopAdminId}/permissions`로 쇼핑몰 역할을 받는다. 응답 본문은 `{"shopRole": "OWNER"}` 형식이고, 역할 필드는 `shopRole`이다.
  - 역할: 관리자(`MEMBER`)와 오너(`OWNER`)는 생성·조회·수정을 할 수 있고, 삭제와 관리자 관리는 오너만 할 수 있다.
  - shop-service가 403·404로 응답하면 역할이 없는 것으로 보고 403(`COMMON4030`), 그 외 오류는 502(`COMMON5020`)로 응답한다.
  - 권한 확인은 Facade 흐름의 맨 앞에서 하고, 외부 호출이므로 락과 트랜잭션 밖에서 한다.
  - 로컬 프로필(`local`)에서는 shop-service 없이 확인할 수 있도록 항상 `OWNER`를 반환하는 구현을 쓴다(`@Profile("local")`, 실제 구현은 `@Profile("!local")`).
- 쇼핑몰 정지 여부는 쇼핑몰 화면에서 진입하는 흐름이라 확인하지 않는다.

## 동시성

조회한 값으로 판단한 뒤 저장하는 규칙(발급 수량 제한, 중복 발급 검사, 사용 상태 전이)은 동시 요청에서 깨질 수 있다. `@Transactional`만으로는 막을 수 없다.

- 이런 규칙은 락이나 DB 유니크 제약으로 보호한다.
  - 같은 대상에 대한 검사와 저장은 대상 단위 락(예: 쿠폰 단위 Redis 락) 안에서 한다.
  - 락 안에서 트랜잭션을 열고 커밋한 뒤에 락을 푼다. 커밋 전에 락을 풀면 다음 요청이 저장 전 데이터를 보게 된다.
  - 락에는 TTL을 두고, 해제할 때는 내가 잡은 락인지(토큰) 확인한다.
  - 락을 잡지 못하면 409로 응답한다.
  - 외부 서비스 호출(Feign)은 락 밖에서 한다.
- 카운터처럼 값을 더하거나 빼는 수정은 읽고 쓰지 말고 원자적 증가(Redis `INCR`, `UPDATE ... SET count = count + 1`)나 낙관적 락(`@Version`)을 쓴다.
- 상태 전이는 현재 상태를 조건으로 거는 UPDATE(`WHERE status = ?`)나 낙관적 락으로 한쪽만 성공하게 한다.
- 생성·수정 작업에는 아래 중 해당하는 동시성 테스트를 반드시 추가한다. 작성 방법은 [code-style.md](code-style.md#동시성-테스트)에 있다.

| 항목 | 확인할 것 | 예 |
|---|---|---|
| 개수 제한 경합 | 제한 개수 N보다 많은 요청을 동시에 보내면 정확히 N개만 저장되고 나머지는 409 | 선착순 100장 쿠폰 |
| 중복 제출 | 같은 요청이 동시에 두 번 오면 하나만 생성 | 같은 사용자의 발급 버튼 연타 |
| 갱신 손실 | 같은 값을 동시에 수정해도 변경이 사라지지 않음 | 발급 수량, 사용 수량 |
| 상태 전이 경합 | 서로 다른 전이가 동시에 일어나면 한쪽만 성공 | 쿠폰 사용과 만료, 같은 쿠폰 동시 사용 |
| 락 경계 | 커밋 뒤에 락이 풀리고, TTL 만료나 해제 실패에도 규칙이 지켜짐 | 발급 락 |
| 보상 처리 | 외부 처리 뒤 내부 저장이 실패하거나 그 반대일 때 되돌림 | 주문 실패 시 쿠폰 사용 취소 |

## 에러 처리

- 비즈니스 예외는 항상 `BusinessException`을 쓴다.
- 도메인 전용 에러는 도메인별 enum(`ErrorCode` 구현)에 정의한다. 처음 필요할 때 그 도메인의 `domain/exception` 패키지에 만든다.
  - 이름: `CouponErrorCode`, `CouponIssueErrorCode`, `CouponUsageErrorCode`
  - 상수명: 대문자 SNAKE_CASE
  - 코드: `COUPON` + HTTP 상태 3자리 + 순번. 순번은 0~9까지 1자리, 10부터 2자리로 쓴다. 예: `COUPON4040`(NOT_FOUND), `COUPON4090`(CONFLICT), `COUPON40010`(400의 순번 10)
  - 코드의 상태값 3자리는 `status()`와 같아야 한다. status는 400~599 범위, 코드는 서비스 전체에서 중복 불가
  - 테스트에서 `ErrorCodeValidator.validate(CouponErrorCode.values())`로 검증하고, 다른 도메인 에러 코드와 겹치지 않는지 확인한다.
- `detail`은 로그용이다. 사용자 응답에는 `errorCode.message()`가 쓰인다.
- 잘못된 입력, 권한, 외부 서비스 오류 같은 공통 상황에는 `CommonErrorCode`를 쓴다.

## 내부 API / FeignClient

- `@EnableFeignClients`는 `CouponServiceApplication`에 선언되어 있다.
- 현재 Feign 호출(`ShopPermissionFeignClient`)은 경로 변수만 보내고, 내부 토큰 인터셉터는 연결하지 않았다. common-auth에는 Feign 인터셉터가 없으므로 `InternalTokenSigner`를 감싼 `RequestInterceptor`를 직접 만든다.
- 외부 서비스 호출은 `application/client`에 인터페이스(예: `ShopAuthorizationClient`)를 두고, Service는 이 인터페이스에만 의존한다.
- FeignClient(`@FeignClient` 인터페이스)와 이를 감싸 `application/client` 인터페이스를 구현하는 어댑터는 `infrastructure/client`에 둔다.
- 호출 대상은 Eureka 서비스 이름으로 지정한다. 예: `@FeignClient(name = "shop-service")`
- 내부 API도 `ApiResponse` 형식을 쓰고, 내부 서비스의 에러 코드는 호출한 서비스에 그대로 전파한다.

## Kafka

- 설정: `application.yaml`의 `spring.kafka`
  - 접속 주소: `SPRING_KAFKA_BOOTSTRAP_SERVERS`
  - consumer group: `coupon-service`
  - key와 value 모두 String 직렬화
- 발행: 공통 이벤트 객체를 `EventEnvelope`·`EventJson`으로 String으로 직렬화해서 보낸다. 쇼핑몰 쿠폰 이벤트는 먼저 outbox 테이블(`ShopCouponOutboxEntity`)에 저장하고, `ShopCouponOutboxRelay`(`infrastructure/messaging`)가 `KafkaTemplate`으로 순서대로 발행한다. 발행이 실패하면 거기서 멈추고 다음 주기에 다시 보낸다.
- 소비: String을 받아 공통 이벤트 객체로 역직렬화한다. 소비자는 아직 없다.
- Producer와 Consumer는 각 도메인의 `infrastructure/messaging`에 둔다.
- 이벤트 클래스는 `common-event` 1.6.0(`com.msa.common.event`)의 것을 쓴다. 공통 모듈에 없는 이벤트 클래스를 서비스에 임의로 만들지 않는다. 필요하면 먼저 개발자에게 확인한다.

## 저장소 역할 (기본안)

| 저장소 | 용도 |
|---|---|
| MySQL (JPA) | 쿠폰 정책, 발급 내역, 사용 이력 등 영속 핵심 데이터 |
| Redis | 선착순 발급 수량 카운터, 발급 락 등 휘발성·고빈도 데이터 |

기본안이다. 이 표에 없는 데이터를 새로 저장하거나 용도를 바꿀 때는 개발자에게 확인한다.
