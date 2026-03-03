# Repository Guidelines

## Project Structure & Module Organization
This project is a Spring Boot 3.2 application for campus textbook trading.
- `src/main/java/com/campus/textbook/`: backend code organized by layer:
  - `config/`, `security/`: app and auth configuration
  - `controller/`: MVC endpoints
  - `service/`: business logic
  - `repository/`: Spring Data JPA repositories
  - `entity/`: JPA entities
  - `util/`: shared helpers
- `src/main/resources/templates/`: Thymeleaf pages (`admin/`, `merchant/`, `student/`, `textbook/`, `fragments/`).
- `src/main/resources/application.yml`: runtime configuration.
- `src/test/java/`: add all unit/integration tests here.
- `target/`: build output only; do not edit manually.

## Build, Test, and Development Commands
Run from repository root:
- `mvn spring-boot:run`: start local server on `http://localhost:8080`.
- `mvn test`: run automated tests.
- `mvn clean package`: compile, test, and build executable JAR in `target/`.
- `mvn clean`: remove generated artifacts.

## Coding Style & Naming Conventions
- Java: 4-space indentation, UTF-8, one public class per file.
- Class naming: `*Controller`, `*Service`, `*Repository`, entity nouns (for example, `Textbook`, `OrderItem`).
- Methods/fields: `camelCase`; constants: `UPPER_SNAKE_CASE`.
- Keep controllers thin; put business rules in services.
- Keep templates feature-scoped (for example, `templates/admin/users.html`).

## Testing Guidelines
- Use JUnit 5 via `spring-boot-starter-test`; use `spring-security-test` for secured endpoints.
- Name test classes `*Test` (unit) or `*IT` (integration).
- Prefer service-layer tests first, then controller/repository integration tests.
- For DB-dependent tests, use isolated test configuration and avoid production credentials.

## Commit & Pull Request Guidelines
Git history is unavailable in this workspace, so use a consistent convention:
- Commit format: `type(scope): summary` (for example, `feat(auth): add login audit handler`).
- Keep commits focused and buildable.
- PRs should include: purpose, key changes, test evidence (`mvn test` output), linked issue, and UI screenshots for template changes.

## Security & Configuration Tips
- Do not commit real database passwords in `application.yml`.
- Prefer environment variables (for example, `DB_USERNAME`, `DB_PASSWORD`) for local overrides.
- Review security-related changes in `config/SecurityConfig.java` and `security/` with extra care.
