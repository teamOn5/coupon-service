# coupon-service

MSA 프로젝트(teamOn5)의 COUPON 서버. Java + Spring Boot, 모듈별 레이어드 아키텍처.
쿠폰 정책 관리, 사용자 쿠폰 발급, 쿠폰 사용·사용 취소를 담당한다.

## 상세 문서

작업과 관련된 문서를 먼저 읽는다.

| 문서 | 내용 | 읽어야 할 때 |
|---|---|---|
| [docs/code-style.md](docs/code-style.md) | 포맷, import, 주석, 테스트 작성 규칙 | 코드나 테스트를 작성·수정할 때 |
| [docs/convention.md](docs/convention.md) | API 경로, 요청자 인증·역할, 에러 코드, FeignClient, Kafka, 저장소 역할, 동시성 | API·인증·예외·통신·저장소 작업 |
| [docs/common-module.md](docs/common-module.md) | common-core/web/monitoring/auth/event 클래스와 규칙 | 공통 모듈 클래스를 쓰거나 설정을 추가할 때 |
| [docs/git-workflow.md](docs/git-workflow.md) | 브랜치, 커밋 메시지, 커밋 전 검수, PR 템플릿, CI/CD | 커밋·push·PR을 요청받았을 때 (반드시) |

## 빌드 및 실행

```bash
./gradlew build        # Windows: gradlew.bat build
./gradlew test
./gradlew bootRun
```

- 공통 모듈을 GitHub Packages에서 받으므로 `gradle.properties`에 `githubUsername`, `githubToken`이 있어야 한다. 이 파일은 `.gitignore` 대상이므로 절대 커밋하지 않는다.
- `jar` 태스크가 비활성화되어 있어 bootJar만 생성된다. Dockerfile은 `build/libs/*.jar`를 복사한다.
- 접속 정보는 환경변수로 받는다: `SPRING_DATASOURCE_*`, `SPRING_DATA_REDIS_*`, `SPRING_KAFKA_BOOTSTRAP_SERVERS`, `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`
- 로컬 개발: `.env.example`을 `.env`로 복사하고 `docker compose -f docker-compose-local.yml up -d`로 MySQL·Redis·Kafka를 띄운다. 앱은 `spring.config.import`로 루트의 `.env`를 읽는다. `.env`는 커밋하지 않는다.
- 운영 배포용 compose는 이 저장소의 `docker-compose.prod.yml`로 관리하고, `deploy-prod.yml`이 EC2의 `~/apps/coupon-service/`에 복사해 배포한다. 호스트 포트는 `8102`, 컨테이너는 `SPRING_PROFILES_ACTIVE=prod`로 실행된다. 접속 정보는 GitHub Secrets로 같은 경로의 `.env`에 쓴다.
- 개발 서버 배포용 compose는 인프라 저장소에서 통합 관리한다. 이 저장소의 `deploy-dev.yml`은 수정하지 않는다.
- 테스트 프로필(`src/test/resources/application-test.yaml`)의 DB는 `localhost:3306/coupon_test`를 가리킨다. 실제 MySQL·Redis 동작과 동시성은 Testcontainers 통합 테스트로 확인하고, 웹 계층 테스트(`@WebMvcTest`)는 외부 인프라 없이 돈다.
- CI(`.github/workflows/ci.yml`)는 push/PR마다 `./gradlew clean build`를 실행한다.

## 기술 스택

| 항목 | 값 |
|---|---|
| Java | 17 (toolchain) |
| Spring Boot | 4.0.9 |
| Spring Cloud | 2025.1.4 (Eureka Client, OpenFeign) |
| 빌드 | Gradle 9.6.0, Groovy DSL, `settings.gradle` 없음 |
| Web | webmvc, validation, springdoc-openapi 3.0.3 |
| 저장소 | JPA (MySQL), Redis |
| 메시징 | spring-boot-starter-kafka |
| 기타 | Lombok |
| 공통 모듈 | common-core 0.2.1, common-web 0.1.0, common-monitoring 0.1.2, common-auth 0.3.0, common-event 1.6.0 |

## 패키지 구조

기본 패키지: `com.teamon5.livepick`. `CouponServiceApplication`이 이 위치에 있어서 하위 패키지는 모두 컴포넌트 스캔된다.

기능을 모듈(최상위 패키지)로 나누고, 각 모듈 안을 레이어드 구조로 나눈다. 모듈 이름은 기능 이름을 소문자로 붙여 쓴다(예: `couponissue`). 도메인 분리는 하나의 Spring Boot 서비스 안에서 패키지 단위로만 한다. 도메인마다 Gradle 모듈이나 마이크로서비스를 만들지 않는다.

```text
com.teamon5.livepick
├── coupon                # 쿠폰 정책: 생성·수정·조회, 쿠폰명, 할인 방식
├── shopcoupon            # 쇼핑몰 발행: 쿠폰 타입(GENERAL·LIVE), 발급 수량, 발급 기간, 활성 여부
├── couponissue           # 발급: 사용자별 쿠폰 발급, 선착순 수량 제한, 중복 발급 방지
└── couponusage           # 사용: 주문 적용, 사용 취소(복원), 사용 이력
```

각 도메인은 같은 구조를 따른다.

```text
{도메인}
├── presentation
│   ├── controller
│   │   └── docs          # Swagger 문서 인터페이스 ({이름}ControllerDocs)
│   └── dto
├── application
│   ├── service           # Service 인터페이스와 ServiceImpl
│   ├── facade            # Service 3개 이상을 조합하는 Facade
│   ├── client            # 외부 의존 인터페이스 (infrastructure가 구현)
│   └── dto               # Service 입력·출력 객체
├── domain
│   ├── model             # 엔티티와 VO (같은 패키지여야 package-private 제한이 된다)
│   ├── enums             # enum
│   ├── exception         # 에러 코드
│   └── repository        # 저장소 인터페이스 (infrastructure/repository가 구현)
└── infrastructure
    ├── repository        # domain/repository 구현체
    └── mysql             # 저장 기술 전용 코드 (Spring Data 리포지토리, Entity, 매퍼)
```

- 레이어의 의존성은 위에서 아래로 향한다: `presentation → application → domain`. `application`은 `infrastructure`를 직접 호출할 수 있다. 교체 가능성이나 테스트 격리가 필요한 외부 의존에 한해서만 `application`에 인터페이스를 두고 `infrastructure`가 구현한다.
- 저장소는 예외다. Service는 `domain/repository`의 `{이름}Repository` 인터페이스에만 의존하고, Spring Data 리포지토리(`JpaRepository`)나 Entity를 직접 참조하지 않는다. 구현체 `{이름}RepositoryImpl`은 `infrastructure/repository`에 두고, `infrastructure/{저장 기술}`의 Spring Data 리포지토리를 호출해 도메인 모델로 바꿔 반환한다.
- `domain`은 프레임워크와 `infrastructure` 어느 쪽에도 의존하지 않는다.
- 모듈 간 참조는 ID로만 한다. 다른 도메인의 Domain Model을 가져와 수정하지 않고, 다른 도메인 객체를 필드로 보유하지 않는다. 식별자 타입은 기존 DB 설계와 API 명세를 확인해서 정한다.
- 같은 서비스 안의 다른 도메인 데이터는 그 도메인의 Service 인터페이스를 직접 호출해서 가져온다. 다른 도메인의 Repository나 `infrastructure`를 참조하지 않고, 이를 감싸는 클라이언트 클래스도 만들지 않는다.
- Service는 `application/service`에 인터페이스(`{이름}Service`)를 두고 같은 패키지의 `{이름}ServiceImpl`로 구현한다. Controller는 인터페이스에 의존한다.
- 하나의 흐름에서 서로 다른 Service를 3개 이상 호출해야 하면 Facade 패턴을 쓴다. `application/facade`에 `{이름}Facade`를 두고, Facade는 Service 호출 순서와 결과 조합만 맡는다. 비즈니스 로직은 각 Service에 둔다. Controller는 Facade를 호출한다. 2개 이하면 Service에서 다른 Service를 직접 호출한다.
- Service 외의 포트(인터페이스)는 바깥 기술과 맞닿는 경계에만 두고 `application/client`에 둔다. 예: 외부 서비스 클라이언트, Redis 락. 저장소(DB)는 `domain/repository`에 둔다.
- `application`의 하위 패키지(`service`, `facade`, `client`, `dto`)는 그 패키지에 실제 코드를 처음 추가할 때 만든다. `.gitkeep`은 `application` 폴더가 비어 있을 때만 둔다.
- `domain/repository`와 `infrastructure/repository`도 실제 코드를 처음 추가할 때 만들고, `.gitkeep`을 두지 않는다.
- `application/port/in`, `application/port/out`을 관습적으로 만들지 않는다. 헥사고날 아키텍처로 전환하지 않는다.
- `presentation`에는 `controller`와 `dto` 패키지만 둔다. `request`, `response` 같은 하위 계층은 만들지 않는다.
- Swagger 어노테이션(`@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`)은 `controller/docs` 패키지의 `{이름}ControllerDocs` 인터페이스에 두고, Controller가 이를 구현한다. Controller에는 Spring MVC 매핑과 검증 어노테이션만 둔다.
- 새 도메인은 다음 중 하나 이상에 해당할 때만 추가한다: 기존 도메인과 독립된 쓰기·조회 흐름이 있다, 전용 저장소나 외부 연동이 있다, 변경 주기가 다른 기능과 분리된다. 단순한 필드 추가는 기존 도메인에 둔다.
- 4개 도메인은 기본 구조를 모두 갖추며, 빈 패키지는 `.gitkeep`으로 유지한다. 폴더 안에 다른 파일이 하나라도 있으면(하위 폴더의 파일 포함) 그 폴더의 `.gitkeep`을 삭제한다. 작업 중 이런 `.gitkeep`을 발견하면 함께 지운다.

## 핵심 규칙 요약

- 응답은 `ApiResponses`로 만든 `ResponseEntity<ApiResponse<T>>`, 예외는 `BusinessException` + 도메인별 에러 코드(`COUPON4040` 형식)를 쓴다.
- 공통 모듈이 제공하는 기능(응답 객체, 전역 예외 처리, 모니터링 설정)은 다시 구현하지 않는다.
- 이벤트 클래스는 `common-event` 1.6.0(`com.msa.common.event`)의 것을 쓴다. 공통 모듈에 없는 Kafka 이벤트 클래스를 임의로 만들지 않는다. ([common-module.md](docs/common-module.md))
- 요청자 식별·역할은 `common-auth`의 `@CurrentUser`(`AuthUser`)와 `@RequireRole`로 처리한다. `X-Account-Id`, `X-User-Role` 헤더를 `@RequestHeader`로 직접 읽지 않는다. ([convention.md](docs/convention.md#요청자-식별과-역할-common-auth))
- 판매자 생성·수정·삭제는 shop-service로 쇼핑몰 관리자 권한을 확인한다. 로컬 프로필은 항상 `OWNER`로 본다. ([convention.md](docs/convention.md#판매자-api-권한-확인))
- 발급 수량 제한, 중복 발급, 사용 상태 전이처럼 조회한 값으로 판단한 뒤 저장하는 규칙은 락이나 유니크 제약으로 보호하고, 락은 커밋 뒤에 푼다. ([convention.md](docs/convention.md#동시성))
- 코드 포맷은 Google Java Style을 따른다(공백 2칸, 100자, 와일드카드 import 금지).

## 코드 규칙

- 요청하지 않은 기능을 추가하지 않는다. 지금 작업에서 쓰지 않는 파일·클래스·인터페이스를 미리 만들지 않는다.
- 단일 책임 원칙을 따른다. 하나의 메서드는 하나의 책임만 진다. 권한 확인, 조회, 변환처럼 성격이 다른 일이 한 메서드에 섞이면 메서드를 나눈다.
- 기존 코드를 바꾸기 전에 호출 흐름과 의존성을 확인한다. 변경 범위는 요청한 작업에 한정한다.
- 테스트를 작성하고(JUnit 5 + AssertJ, 메서드명은 한글 + 언더스코어), 기존 테스트가 깨지지 않게 한다.
- 생성·수정 작업은 동시성 테스트를 반드시 추가한다. 제한 개수보다 많은 요청을 동시에 보내고 정확히 제한 개수만 저장되는지 확인한다. 항목과 작성법은 [convention.md](docs/convention.md#동시성)와 [code-style.md](docs/code-style.md#동시성-테스트)에 있다.
- API를 구현하면 루트의 `http/` 폴더에 IntelliJ HTTP Client용 `.http` 파일을 함께 만든다. 파일은 Controller 단위(예: `seller-coupon.http`)로 두고, 정상 요청과 로컬에서 재현할 수 있는 주요 오류 케이스(400 등)를 넣는다. `host`, 사용자 ID 같은 값은 파일 상단 변수로 둔다.
- 주석은 최소한으로, **왜**가 필요한 곳에만 쓴다. 빌드·설정 파일에는 설명 주석을 넣지 않는다.
- AI 작성 흔적(`Generated by Claude` 같은 문구, 이모지, 장식용 주석)을 남기지 않는다.
- TODO / FIXME를 새로 넣지 않는다. 이미 있는 것은 개발자 승인 없이 삭제하거나 수정하지 않는다.

## 도메인 모델 규칙

- VO는 정규식 등 뚜렷한 규칙이 있거나, 여러 필드가 얽힌 규칙(예: 유효 기간 시작·종료 시각 관계)이 있을 때만 만든다.
- 길이, null, 범위 같은 단순 검증만 필요한 값은 VO로 만들지 않는다. 엔티티 생성자나 정적 팩토리에서 검사하고 `BusinessException`을 던진다.
- 요청 DTO의 크기 제한은 DTO Validation 어노테이션(`@Size`, `@NotBlank` 등)으로 처리한다. 도메인 검사는 DTO 검증을 대신하지 않으므로 생략하지 않는다.
- 엔티티는 `@Builder` 없이 정적 팩토리(`create`)로 생성한다. DTO에는 빌더를 허용한다.
- ID는 외부에 노출되는 것과 내부에서만 쓰는 것을 나눈다.
  - 외부에 노출되는 식별자(API 응답, 이벤트, 다른 서비스와의 주고받음)는 UUID로 두고, 내부 DB 기본 키(`Long id`)는 밖으로 드러내지 않는다.
  - 같은 서비스 안에서 엔티티를 참조할 때는 참조 대상이 외부에 노출되는지로 고른다. 외부에 노출되는 엔티티(예: `Coupon`)는 그 UUID로 참조하고, 외부에 노출되지 않는 내부 엔티티끼리는 `Long` ID로 참조한다. 객체를 직접 참조하지 않는다.
  - API 계층이 UUID를 받아 내부 ID로 바꿔서 도메인을 호출하고, 응답은 다시 UUID로 만든다.
- 객체가 커지면 빌더로 해결하지 말고 객체를 나눠서 해결한다.

## 커밋 규칙 요약

상세 내용은 [docs/git-workflow.md](docs/git-workflow.md)에 있다. 커밋을 요청받으면 먼저 읽는다.

- 브랜치: `{타입}/#{이슈번호}-{이름}`, 커밋 메시지: `{타입} : {한글 메시지} (#{이슈번호})`, PR 대상: `develop`
- 커밋 전 필수 순서:
  1. `./gradlew test --rerun-tasks` 통과
  2. 변경 파일 검수
  3. TODO / FIXME가 있으면 위치와 내용을 먼저 보고
  4. 변경 파일 표(번호, 파일, 상태, 변경 내용) 제시
  5. 개발자 확인 후 커밋
- **PR 하나는 변경 파일 20개 이하, 변경 줄 수(추가+삭제) 500줄 이하로 유지한다.** 하나의 이슈가 이를 넘을 것 같으면 구현 전에 알리고 PR stack으로 나눈다.
- PR은 연결된 이슈의 기능만 담는다. PR stack 중에 다른 기능(예: 권한 확인, 외부 서비스 연동)이 생기면 이슈를 새로 만들어 그 PR에 연결한다.

## 작업 원칙 (Claude)

- 작업을 시작하기 전에 `git fetch`로 최신 `develop`을 확인한다. 지침과 코드 구조는 최신 `develop` 기준으로 따르고, 작업 브랜치가 뒤처져 있으면 먼저 알린다.
- 관련 코드와 설정을 먼저 확인한다. 구현 전에 작업 범위와 변경 계획을 간단히 설명한다.
- 요구사항이 불명확하거나 기술적 결정이 필요하면 임의로 판단하지 말고 질문한다.
  - 질문은 선택지로 묻는다. 선택지마다 무엇이 바뀌는지와 영향(바뀌는 파일, 규칙, 배포)을 구체적으로 적고, 추천안을 첫 번째에 둔다.
- 명세대로 구현하면 데이터 정합성 문제가 생기는 경우(예: 주문 실패 시 사용 처리된 쿠폰이 복원되지 않음)는 그대로 구현하지 말고 먼저 알린다.
- 다른 저장소나 예시 코드를 참고하라고 하면 구현 방식만 참고한다. 패키지 구조, 이름, 레이어 배치는 이 문서를 따른다.
- 프로젝트나 공통 모듈에 없는 클래스, 메서드, 라이브러리를 쓰지 않는다.
- 불필요한 파일을 만들거나 관련 없는 파일을 수정하지 않는다.
- 코드를 바꾼 뒤에는 수정한 파일과 주요 변경 사항을 정리한다.
- 빈 패키지에 실제 파일을 추가하면 그 폴더의 `.gitkeep`을 함께 삭제한다.
- 실행하지 않은 테스트를 실행했다고 보고하지 않는다. 테스트가 실패하면 삭제하거나 우회하지 않는다.
- **Git commit, push, PR 생성, merge는 개발자가 명시적으로 요청할 때만 한다.**
