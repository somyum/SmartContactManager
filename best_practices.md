# 📘 Project Best Practices

## 1. Project Purpose
Smart Contact Manager is a Spring Boot backend intended to power a contact management application with a separate React frontend. It exposes REST APIs for managing users and contacts, persists data using JPA to a PostgreSQL database, and secures endpoints using Spring Security with JWTs for API authentication. The system uses a layered architecture (controller → service → repository) and Jakarta Bean Validation for input validation.

## 2. Project Structure
Current layout (backend only):
- pom.xml — Maven build, dependencies, Java version (17)
- src/main/java/com/smartcontact/manager/SmartContactManagerApplication.java — Spring Boot entry point
- src/main/resources/application.properties — App configuration (DB, JPA, CORS, JWT)
- src/main/resources/static — Static assets (currently unused)
- src/main/resources/templates — Templates (currently unused)
- src/test/java/.../SmartContactManagerApplicationTests.java — Basic context load test

Main application packages under com.smartcontact.manager:
- advice — Global exception translation (@ControllerAdvice)
- config — Environment-specific configuration (e.g., dev DataInitializer)
- controller — REST controllers (API endpoints)
- domain/entity — JPA entities (User, Contact)
- dto — Request/response DTOs (Java records) with validation annotations
- exception — Custom exceptions annotated with @ResponseStatus
- mapper — Mappers to convert between entities and DTOs
- repository — Spring Data JPA repositories
- security — Security config, JWT filter/service, UserDetailsService
- service — Business logic with @Transactional boundaries

Recommended resource structure as project grows:
- application-{profile}.properties or .yml (e.g., application-dev.yml, application-prod.yml)
- db/migration (if Flyway or Liquibase is introduced)

Conventions:
- Base API path: /api/v1
- Endpoints: kebab-case in URLs (e.g., /api/v1/contacts)
- Ownership: contact resources are scoped to the authenticated User (enforced in service layer)

## 3. Test Strategy
Dependencies available: spring-boot-starter-test (JUnit 5, Mockito) and spring-security-test.

Test types and annotations:
- Unit tests: Plain JUnit + Mockito. Scope: services, mappers, utilities. No Spring context.
- Slice tests:
  - @WebMvcTest for controllers (mock service layer, verify JSON contracts). Use spring-security-test helpers.
  - @DataJpaTest for repositories (consider Testcontainers PostgreSQL for realistic DB behavior).
- Integration tests: @SpringBootTest loading full context; use Testcontainers for PostgreSQL and execute through security filters.

Organization & conventions:
- src/test/java mirrors src/main/java package structure
- Test class naming: {ClassUnderTest}Test or {Feature}IT for integration
- Method names: shouldDescribeBehavior_whenCondition_thenOutcome
- Mocking: Mockito (@Mock, @InjectMocks) or @MockBean in slice tests
- Security testing: @WithMockUser for role-based tests, SecurityMockMvcRequestPostProcessors.jwt() if/when resource servers are used
- JSON tests: ObjectMapper or JacksonTester for request/response assertions
- Coverage expectations: prioritize critical paths (security, token issuance, business rules, repository queries). Aim 80%+ on services and controllers.

Test data & DB:
- Prefer builders or factory helpers for test data
- For @DataJpaTest and @SpringBootTest, use Testcontainers PostgreSQL instead of H2 for parity

## 4. Code Style
Language and general rules (Java 17):
- Prefer immutability: make fields final where sensible. DTOs are Java records (already used).
- Avoid Lombok unless explicitly added; use explicit constructors/getters/setters when needed.
- Use Optional only for return types, not for fields or parameters.
- Validate external inputs with Jakarta Bean Validation annotations on DTOs; enforce with @Valid at controller boundaries.
- Do not expose entities directly in controllers; use DTOs for requests/responses (already enforced).
- Controllers should return ResponseEntity and appropriate HTTP status codes.
- Logging: use SLF4J (no System.out). Levels: INFO for lifecycle, DEBUG for diagnostics, WARN/ERROR for problems. Never log secrets/tokens.
- Transactions: place @Transactional at service layer methods or classes where needed. Avoid on controllers.
- Exceptions: throw meaningful custom exceptions from services; translate to API errors via @ControllerAdvice (GlobalExceptionHandler).
- Collections: favor interfaces in signatures (List, Set, Map). Return unmodifiable views where appropriate.

Naming conventions:
- Packages: lowercase, dot-separated by layer (e.g., com.smartcontact.manager.service)
- Classes: PascalCase; DTOs end with Request/Response; repositories end with Repository; services end with Service
- Methods/fields: lowerCamelCase; constants: UPPER_SNAKE_CASE
- Endpoints: kebab-case in URLs; versioned base path (e.g., /api/v1/contacts)

Configuration & properties:
- Never commit secrets. Externalize using environment variables or a secret manager, not application.properties.
- Use @ConfigurationProperties for structured config (e.g., jwt, oauth) with validation.
- Use Spring profiles: dev (local), test (CI), prod (deployed) with dedicated property files.
- Centralize CORS configuration with a CorsConfigurationSource bean or Spring Boot’s spring.web.cors.* properties (avoid duplicating both).

## 5. Common Patterns
- Layered architecture: controller → service → repository → database
- DTO mapping layer decouples API contracts from persistence (Mappers)
- API error envelope with consistent schema (timestamp, status, message, optional errors for validation)
- JWT issuance/validation services (JwtService) with stateless auth via filter (JwtAuthenticationFilter)
- Pageable endpoints: leverage Spring Data Pageable for list endpoints
- Audit fields on entities (createdAt, updatedAt) via JPA lifecycle callbacks
- Ownership enforcement: queries scoped by current authenticated user
- Optional future: Specifications for dynamic queries; soft delete via flag or @SQLDelete if business requires

## 6. Do's and Don'ts
✅ Do
- Use DTOs with validation to protect domain and validate inputs
- Keep business logic in services; keep controllers thin
- Use @Transactional for write operations; readOnly = true for queries where applicable
- Write focused unit tests and selective integration tests against real Postgres (Testcontainers)
- Enforce clear API contracts and error responses; document with OpenAPI/Swagger if added
- Log contextual information; consider correlation/trace IDs via MDC when adding tracing
- Use pagination for lists that can grow large
- Ensure CORS configuration matches deployed frontend origins
- Scope repository queries to the authenticated user to prevent data leaks

❌ Don’t
- Don’t commit secrets (DB passwords, JWT keys) to VCS
- Don’t return entities from controllers or accept entities as request bodies
- Don’t put business logic in controllers or repositories
- Don’t catch and swallow exceptions silently; translate and log appropriately
- Don’t expose stack traces or internal error messages in API responses in prod
- Don’t create N+1 query issues; use fetch joins or projections where needed
- Don’t duplicate CORS configuration in both properties and code without alignment

## 7. Tools & Dependencies
Key libraries (from pom.xml):
- spring-boot-starter-web — REST API support
- spring-boot-starter-data-jpa — JPA/Hibernate integration
- postgresql — JDBC driver
- spring-boot-starter-security — Core security
- spring-boot-starter-oauth2-client — OAuth2 client (available for future provider logins)
- jjwt (api, impl, jackson) — JWT creation/validation
- spring-boot-starter-validation — Jakarta Bean Validation
- spring-boot-devtools — Local dev convenience
- spring-boot-starter-test, spring-security-test — Testing stack

Recommended additions (optional):
- Testcontainers (PostgreSQL) for realistic integration tests
- Flyway or Liquibase for schema migrations
- springdoc-openapi-ui for API documentation
- Checkstyle/Spotless for formatting and linting

Project setup & run:
- Prerequisites: Java 17, Maven, PostgreSQL running and accessible
- Configuration: Use environment variables in dev and prod. Example:
  - SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/smart_contact_db
  - SPRING_DATASOURCE_USERNAME=postgres
  - SPRING_DATASOURCE_PASSWORD=your_password
  - APP_JWT_SECRET=generate_a_long_random_secret
  - APP_JWT_TTLSECONDS=3600
  - SPRING_PROFILES_ACTIVE=dev
  - CORS_ALLOWED_ORIGINS=http://localhost:3000
- Run: ./mvnw spring-boot:run
- Test: ./mvnw test

## 8. Other Notes
- This backend is designed to serve a React UI. Keep allowed origins configurable per environment.
- Prefer application.yml over .properties for complex hierarchical configuration and per-profile overrides.
- Align CORS: choose either Spring’s properties-based config or a CorsConfigurationSource bean; source values (origins, methods, headers) from properties to avoid drift.
- JWT TTL: ensure the AuthController’s expiresInSeconds value aligns with app.jwt.ttlSeconds to prevent client inconsistencies.
- Secrets currently in application.properties should be removed and sourced from the environment immediately.
- Maintain consistent API versioning (/api/v1) and introduce breaking changes under new versions.
- When adding new modules, follow the layering and naming conventions defined above.
- Avoid adding Lombok or meta-tools unless agreed; be explicit in code for clarity and tooling compatibility.
