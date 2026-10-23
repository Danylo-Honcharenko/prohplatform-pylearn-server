# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Java 21, Spring Boot, Maven wrapper.

- `./mvnw test` — run all tests (JaCoCo report generated in the test phase)
- `./mvnw -Dtest=CourseServiceTest test` — run a single test class (`-Dtest=CourseServiceTest#method` for one method)
- `./mvnw package` — build executable JAR into `target/`
- `./mvnw spring-boot:run` — run locally; needs PostgreSQL (`db.*`) from `src/main/resources/application.properties`. Don't commit real credentials.

No formatter or linter is configured.

## Multi-repo architecture

This server is one of three sibling Maven projects (all `org.ua.fkrkm`, version `1.0-DEV`, wired via `progplatform.dao.version` / `progplatform.client.lib.version` in `pom.xml`). They must be installed into the local Maven repo (`./mvnw install` in the sibling) before changes there are visible here:

- `../progplatformdao` (`ProgPlatformDAO`) — entities (`entity`, `entity/view`, `entity/ext`), `*DaoI` interfaces and `dao/impl/*DaoImpl` (Spring JDBC). Note the package is `org.ua.fkrkm.proglatformdao` (typo "proglatform", not "progplatform").
- `../progplatformclientlib` (`ProgPlatformClientLib`) — shared `request` / `response` / `data` DTOs used by controllers.
- this repo — REST API in `org.ua.fkrkm.progplatform`.

DAO beans are not component-scanned; they are declared explicitly in `configuration/DaoConfiguration.java` against the `databaseProg` Hikari `DataSource` (`DatabaseConfiguration`). A new DAO needs a bean there.

## Request flow

`controllers` (incl. `controllers/admin`, errors in `controllers/error`) → `services` (interfaces named `*ServiceI`, implementations in `services/impl`) → DAO (`*DaoI`) → PostgreSQL.

- **Converters** (`converters/`): entity ↔ view ↔ clientlib request/response mapping is done by `Converter` classes; `MultiConverter<S,T>` adds list conversion. Reuse/extend these rather than mapping inline.
- **`function/`**: small `Function`-style classes (e.g. `GetUserInfo`, `CheckAnswers`, `GenerateJwtTokenAndPrepareResponse`) holding reusable business steps, instantiated with DAOs.
- **`utils/AuthChain` / `ObjectModifier`**: fluent chain used for login/validation steps.
- **Errors**: throw `ProgPlatformException` subclasses (`...BadRequest`, `...NotFound`, `...AccessDenied`) with messages from `exceptions/ErrorConsts`; handled via `ErrorCfg` / `controllers/error`.
- **Security**: JWT in a cookie (`cookies.jwt.token.name`) validated by `filter/JwtAuthenticationFilter`; sessions are stored in the DB (revocable, with `sid`) and expired ones purged by `schedule/DeletingExpiredSessionsInDB`. Route access (`PERMIT_ALL`, admin, teacher+admin) is configured in `configuration/SecurityConfig`. Also `RateLimitingFilter` and `LoggerFilter`. Roles in `consts/Roles`.
- **Tests (quizzes)**: stored in PostgreSQL (`test` + `question` tables, `test_result` references `test_id`). Responses use `QuestionData`, which deliberately omits `correctAnswer`; answers are submitted as `AnswerData` (`questionId` + `answer`) and graded in `function/CheckAnswers`. `function/SetTest` is still fully commented out (waiting on how tests are attached to topics).
- OpenAPI/Swagger via springdoc (`OpenAPIConfig`).

## Database

Flyway migrations in `src/main/resources/db/migration` (`V<n>__description.sql`, currently up to V20). Add new schema changes as the next version; never edit applied migrations. `src/main/resources/db/*.sql` (courses, module, topics) are seed data, not migrations.

## Tests

JUnit 5 + Mockito + Spring Security test, layout mirrors main (`service/`, `controllers/`, `converters/`). Test config in `src/test/resources/application-test.properties`.

## Conventions

Code comments and Javadoc are written in Ukrainian; keep that. Use constructor injection; four-space indent. Commit messages are short lowercase with a prefix (`feature:`, `fix:`, `refactoring:`, `improvements:`, `update:`).
