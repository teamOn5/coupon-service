# coupon-service

teamOn5 MSA 프로젝트의 쿠폰 서버. 쿠폰 정책 관리, 사용자 쿠폰 발급, 쿠폰 사용을 담당한다.

## 기술 스택

Java 17, Spring Boot 4.0.9, Spring Cloud 2025.1.4 (Eureka Client, OpenFeign), MySQL, Redis, Kafka

## 로컬 실행

1. GitHub Packages 인증 정보를 `gradle.properties`(프로젝트 루트 또는 `~/.gradle/`)에 넣는다. 토큰은 `read:packages` 권한이 필요하다.

   ```properties
   githubUsername=<GitHub 아이디>
   githubToken=<GitHub 토큰>
   ```

2. 환경변수 파일을 만들고 인프라를 띄운다.

   ```bash
   cp .env.example .env
   docker compose -f docker-compose-local.yml up -d
   ```

3. 애플리케이션을 실행한다.

   ```bash
   ./gradlew bootRun      # Windows: gradlew.bat bootRun
   ```

- Swagger UI: `http://localhost:8102/swagger-ui.html`
- API 문서: `http://localhost:8102/api/coupon-service/v3/api-docs`

## 테스트

```bash
./gradlew test
```

`test` 프로필로 외부 인프라 없이 실행된다.

## 배포

| 브랜치 | 워크플로우 | 동작 |
|---|---|---|
| 작업 브랜치, PR | `ci.yml` | 빌드 및 테스트 |
| `develop` | `deploy-dev.yml` | self-hosted 러너에서 빌드 |
| `main` | `deploy-prod.yml` | Docker 이미지 push 후 EC2 배포 (호스트 포트 8102) |
