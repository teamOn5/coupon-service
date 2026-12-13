# 공통 모듈 (`com.msa.common.*`)

GitHub Packages(`https://maven.pkg.github.com/teamon5/common-module`)에서 받는다.
사용 전에 실제 클래스와 메서드를 확인하고, 구현을 추측하지 않는다. 소스 jar 위치는 `~/.gradle/caches/modules-2/files-2.1/com.teamon5/`이다.
공통 모듈이 이미 제공하는 기능은 서비스 안에 다시 구현하지 않는다.

## common-core 0.2.1 (`com.msa.common.core`)

- `error`
  - `ErrorCode`: `status()`, `code()`, `message()`
  - `CommonErrorCode`: INVALID_INPUT, NOT_FOUND, CONFLICT, EXTERNAL_SERVICE_ERROR 등 공통 에러
  - `BusinessException(errorCode)`, `(errorCode, detail)`, `(errorCode, cause)`
  - `ErrorCodeValidator.validate(ErrorCode[])`: 형식 `^[A-Z]+(\d{3})\d{0,2}$`, 숫자 앞 3자리를 `status()`와 비교
- `page`
  - `PageConstants`: `DEFAULT_PAGE=0`, `DEFAULT_SIZE=20`, `MAX_SIZE=100`
  - `PageResult<T>`: `of(content, page, size, totalElements)`, `map()`
  - `CursorResult<T>`: `of(content, nextCursor)`, `map()`
- `type`: `MediaType`, `ShopRole`, `UserRole`

## common-web 0.1.0 (`com.msa.common.web`)

- `response`
  - `ApiResponse<T>`: `status`, `code`, `message`, `data`, `errors`, `timestamp`
  - `ApiResponses`: `ok(data)`, `ok()`, `created(data)`, `fail(errorCode)`. 반환형은 `ResponseEntity<ApiResponse<T>>`
  - `FieldErrorResponse`, `SuccessCode`(`COMMON2000`, `COMMON2010`)
- `exception.GlobalExceptionHandler`
  - 자동 설정(`CommonWebAutoConfiguration`)으로 등록된다.
  - `BusinessException`, 검증 예외, 타입 불일치, 404, 405, 그 밖의 `Exception`을 처리한다.
  - 같은 예외를 처리하는 `@RestControllerAdvice`를 서비스 안에 만들지 않는다.

## common-monitoring 0.1.2 (`com.msa.common.monitoring`)

EnvironmentPostProcessor가 가장 낮은 우선순위로 아래 기본값을 넣는다. 이 설정들을 `application.yaml`에 다시 작성하지 않는다.

- `management.endpoints.web.exposure.include=health,info,prometheus`
- `management.metrics.tags.application=${spring.application.name}`
- `management.metrics.distribution.percentiles-histogram.http.server.requests=true`
- `eureka.instance.metadata-map[prometheus.scrape|prometheus.path]`
- `eureka.instance.prefer-ip-address=true`

## common-auth 0.3.0 (`com.msa.common.auth`)

게이트웨이가 넣은 `X-Account-Id`(UUID), `X-User-Role`(`MEMBER`·`SELLER`·`MANAGER`) 헤더로 요청자를 식별한다. 자동 설정(`CommonAuthAutoConfiguration`)이 서블릿 웹 앱에서 아래를 등록하므로 의존성만 추가하면 된다.

- `AuthHeaders`: `ACCOUNT_ID`(`X-Account-Id`), `USER_ROLE`(`X-User-Role`), `INTERNAL_TOKEN`(`X-Internal-Token`)
- `AuthUser(UUID accountId, UserRole role)`
  - role이 null이면 `MEMBER`. `hasAnyRole(...)`로 확인한다.
  - `AuthUser.parseRole(String)`: 모르는 값이나 빈 값은 `MEMBER`.
- `@CurrentUser` (파라미터): `required` 기본값 `true`.
  - 헤더가 없거나 UUID 형식이 아니면 `required=true`는 401(`COMMON4010`), `required=false`는 `null`을 준다.
- `@RequireRole(UserRole...)` (메서드 또는 타입): 헤더가 없으면 401, 역할이 맞지 않으면 403(`COMMON4030`).
  - 메서드 어노테이션이 타입 어노테이션보다 우선한다.
- `internal.InternalTokenSigner`: 서비스 간 호출에 `X-Internal-Token`을 붙인다. 서명에는 나가는 요청의 `X-Account-Id`, `X-User-Role` 값을 쓴다.
  - 비밀 키가 없으면 아무것도 붙이지 않는다.
- `internal.InternalTokenFilter`: 들어오는 `X-Internal-Token`을 검증한다.
- `internal.InternalTokenClientInterceptor`: Spring `RestClient`용 `ClientHttpRequestInterceptor`다. **Feign 인터셉터가 아니다.** Feign에 쓰려면 `InternalTokenSigner` 빈을 `feign.RequestInterceptor`에서 호출한다.

내부 토큰 설정 (`application.yaml`):

- `common.auth.internal-token.secret`: 없으면 환경변수 `INTERNAL_TOKEN_SECRET`을 쓴다.
- `common.auth.internal-token.mode`: `OFF` · `LOG` · `ENFORCE`, 기본값 `LOG`.
  - `LOG`는 검증 실패를 로그만 남기고 통과시킨다.
  - `ENFORCE`는 비밀 키가 없으면 기동이 실패한다.
- `common.auth.internal-token.max-skew`: 기본 60s.
- `common.auth.internal-token.excluded-paths`: 기본 `/actuator/**,/v3/api-docs/**,/swagger-ui/**,/swagger-ui.html,/error`.

테스트: `@WebMvcTest`는 이 자동 설정을 읽지 않는다. 헤더 기반 테스트에서는 `@Import(CommonAuthAutoConfiguration.class)`를 함께 쓴다.

## common-event 1.6.0 (`com.msa.common.event`)

- 이벤트 공통 클래스: `EventEnvelope`, `EventJson`, `EventTopics`, `EventPayload`, `EventErrorCode`, `AggregateType`, 도메인별 패키지(`coupon`, `order`, `live`, `product`, `shop` 등)의 이벤트 클래스.
- 쇼핑몰 쿠폰 이벤트는 `EventEnvelope`·`EventJson`·`EventTopics`로 만들어 outbox 테이블에 저장하고, `ShopCouponOutboxRelay`가 Kafka로 발행한다.
- **공통 이벤트 클래스를 서비스 안에 임의로 만들지 않는다.** 없는 이벤트가 필요하면 개발자에게 먼저 문의한다.
