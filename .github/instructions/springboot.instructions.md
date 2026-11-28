<!-- Inspired by: https://github.com/github/awesome-copilot/blob/main/instructions/springboot.instructions.md -->
---
applyTo: '**/*.java'
description: 'Spring Boot 3 and Java backend development standards for this repository'
---

# Spring Boot Backend Guidelines

## Project conventions

- This is a Java 25 Spring Boot 4.2 application built with Maven. Preserve the existing package layout under `com.backend.api` and its feature-oriented modules: `core`, `security`, `smart`, `wiki`, and `scheduled`.
- Match the existing naming and architecture instead of introducing a second framework style or package structure.
- Use constructor injection for required dependencies. Declare injected fields `private final`.
- Preserve application configuration in `src/main/resources/application.yml` and environment/profile behavior; use Spring profiles rather than hardcoding environment-specific values.
- Do not upgrade Spring Boot, Java, Lombok, Spring Security, or Jakarta dependencies implicitly.
- Jackson is version 3 (`tools.jackson.*` for databind); annotations stay in `com.fasterxml.jackson.annotation`.
- Reuse existing repositories, DTOs, projections, security configuration, and domain services before creating overlapping abstractions.

## API and domain design

- Keep controllers thin: validate input and delegate orchestration to service classes.
- Place business logic in `@Service` classes and keep services stateless and testable.
- Prefer interfaces for service contracts when the repository already follows that pattern.
- Expose DTOs or domain result types from services rather than leaking persistence entities into controllers.
- Use Bean Validation on request bodies and parameters (`@Valid`, `@NotNull`, `@Size`, and project-specific constraints). Return consistent HTTP and validation errors through existing exception handling.
- Use parameterized Spring Data JPA queries or `NamedParameterJdbcTemplate`; never concatenate SQL from user input.
- Preserve transaction boundaries and use `@Transactional` only where work must be atomic.

## Configuration and security

- Externalize secrets and environment-specific values through environment variables or existing Spring configuration properties.
- Never print credentials, tokens, database passwords, or private configuration in logs or tests.
- Preserve OAuth2 resource-server and Keycloak integration patterns.
- Apply least-privilege authorization rules and return explicit 401/403 behavior through existing security configuration.
- Add or change security permit rules deliberately and test route coverage.

## Logging and errors

- Use SLF4J and the existing parameterized logging style. Do not use `System.out.println()` or concrete logging implementations directly.
- Do not log sensitive request bodies or authentication tokens.
- Handle edge cases and convert known failures to clear exception types and HTTP responses.
- Do not expose internal stack traces or database details to API clients.

## Testing and verification

- Use JUnit 5/Spring test conventions already present in `src/test/java`.
- Add focused unit tests for domain behavior and slice/integration tests for HTTP, persistence, or security changes.
- Tests should assert externally meaningful outcomes, use descriptive names, and avoid redundant setup helpers.
- Use `./mvnw test` for focused validation and `./mvnw verify` as the verification gate so configured integration tests are not skipped.
- Run the build with the existing Maven wrapper and preserve the executable JAR/Docker workflow.
- Check for Lombok-generated code only after Maven annotation processing succeeds; do not replace Lombok patterns unnecessarily.


## Commit format

- Dont add Claude as commit author. Use my GitHub account for commits.