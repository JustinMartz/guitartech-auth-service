# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**guitartech-auth-service** is a Spring Boot 4.0.1 REST API for user authentication and management. It implements JWT-based authentication with user registration, login, and profile management endpoints. The project uses Gradle for builds, PostgreSQL for persistence, and Liquibase for database migrations.

## Build & Development Commands

### Build and Run
```bash
./gradlew clean build          # Full clean build
./gradlew bootRun              # Run the application (localhost:8080)
./gradlew build -x test        # Build without running tests
```

### Testing
```bash
./gradlew test                 # Run all tests
./gradlew test --tests SomeTest # Run a specific test
./gradlew test --rerun-tasks   # Re-run tests even if up-to-date
```

### Database
```bash
# Note: Liquibase automatically applies migrations on application startup
# To reset the database locally, drop tables from psql:
# DROP TABLE auth_user CASCADE;
# DROP TABLE database_changelog;
# DROP TABLE database_changelog_lock;
```

### Development Setup
Ensure PostgreSQL is running with a database named `guitartech_auth_service` (default user: postgres, password: postgres). The application will automatically apply Liquibase migrations on startup.

## High-Level Architecture

### Layered Architecture
The application follows a standard layered pattern:

```
Controller Layer (AuthController, UserController)
    ↓
Service Layer (UserServiceImpl)
    ↓
Repository Layer (UserRepository - JPA)
    ↓
Database (PostgreSQL)
```

### Key Components

**Controllers** (`controller/`)
- `AuthController` - Endpoints: POST /api/auth/register, POST /api/auth/login
- `UserController` - Endpoints: PUT /api/users/{id} (requires JWT authentication)

**Service** (`service/`)
- `UserServiceImpl` - Core business logic for registration, login, and user updates
- Handles validation, duplicate checking, password encoding, and JWT token generation

**Data Access** (`repository/`)
- `UserRepository` - JPA repository with methods: findByUsername, findByEmail, findByExternalId, existsByUsername, existsByEmail

**Domain Models** (`domain/`, `entity/`, `dto/`)
- `UserEntity` - JPA entity (mapped to auth_user table)
- `User` - Domain model (business object)
- `RegistrationDto`, `LoginDto`, `UpdateUserDto` - Request DTOs
- `LoginResponseDto`, `RegistrationResponseDto` - Response DTOs

**Security** (`filter/`, `config/`)
- `SecurityConfig` - Spring Security configuration, JWT settings, filter chain setup
- `JwtAuthenticationFilter` - Validates JWT tokens on protected endpoints
- JWT algorithm: HS512, 24-hour expiration
- Password encoding: BCrypt (strength factor: 12)

**Exception Handling** (`exception/`)
- `ExceptionAdvice` - Global exception handler using @RestControllerAdvice
- Custom exceptions: `UsernameExistsException` (400), `EmailExistsException` (400), `InvalidLoginException` (401), `InvalidPasswordException` (400)
- `GuitarTechError` - Standard error response format

**Mapper** (`mapper/`)
- `UserMapper` - Converts UserEntity to User domain objects

### Validation Pipeline

Input validation occurs at multiple layers:
1. **DTO Level** (`RegistrationDto`, `LoginDto`) - Uses Jakarta validation annotations:
   - Username: 3-32 chars, alphanumeric with . _ - (via @Pattern)
   - Password: 8-128 chars, requires 1 uppercase + 1 special char (!@#$%^&*), no consecutive spaces (via @Pattern)
   - Email: Valid email format (via @Email)

2. **Service Level** (`UserServiceImpl`) - Business rules:
   - Username uniqueness check
   - Email uniqueness check
   - Password validation for updates

3. **Global Handler** (`ExceptionAdvice`) - Consistent error responses (400/401 status codes)

## Database Schema

**Table: auth_user**
- `id` (BIGSERIAL) - Internal primary key
- `external_id` (UUID) - Public user identifier
- `username` (VARCHAR, UNIQUE) - Login username
- `password_hash` (VARCHAR) - BCrypt hashed password
- `email` (VARCHAR, UNIQUE) - User email
- `role` (VARCHAR) - User role (currently stored as string, not normalized)
- `created_on` (TIMESTAMP WITH TIME ZONE, UTC) - Creation timestamp
- `updated_on` (TIMESTAMP WITH TIME ZONE, UTC) - Last update timestamp
- `deleted_on` (TIMESTAMP WITH TIME ZONE, nullable) - Soft delete marker (not yet used in queries)
- `password_updated_on` (TIMESTAMP WITH TIME ZONE, UTC) - Password change timestamp

**Important:** All timestamps are stored in UTC (offset +00:00). Hibernatemarks all timestamp columns as `insertable = false, updatable = false` to let the database defaults handle them.

### Database Migrations (Liquibase)

Migrations are in `src/main/resources/db/changelog/migrations/`:
- `0.0.1-create-user-table.sql` - Initial table and indexes
- `0.0.1-create-password-updated.sql` - Added password_updated_on column with UTC defaults

Master changelog is `db/changelog/db.changelog-master.yaml`. Migrations run automatically on application startup.

Migration filenames should include the current version of the service. If the service is 0.0.1 then any migration file should start with that version, for example: 0.0.1-combined-initial-schema.sql. There should only be one migration file per service version.

## API Endpoints & Security

### Public Endpoints
- **POST /api/auth/register** - User registration
  - Input: `username` (3-32 chars), `password` (8+ chars, 1 uppercase, 1 special char), `email`
  - Response: 201 Created with user details or 400 Bad Request

- **POST /api/auth/login** - User authentication
  - Input: `usernameOrEmail`, `password`
  - Response: 200 OK with JWT token + user info or 401 Unauthorized

### Protected Endpoints (Require JWT Bearer token)
- **PUT /api/users/{id}** - Update user profile
  - Only users can update their own profile
  - Input: `username` (optional), `email` (optional), `role` (optional)
  - Response: 200 OK or 403 Forbidden

### JWT Token Details
- Algorithm: HS512 (HMAC with SHA-512)
- Expiration: 24 hours from issue
- Secret: Currently hardcoded in SecurityConfig (SHOULD BE EXTERNALIZED)
- Claims: subject (user ID), username, email, role, issued_at, expiration
- Token format: `Authorization: Bearer <token>`
- Validation: Applied via `JwtAuthenticationFilter` on every request to protected endpoints

## Important Implementation Notes

### Timestamp Handling
- All timestamps default to `CURRENT_TIMESTAMP AT TIME ZONE 'UTC'` at the database level
- Hibernate is configured with `insertable = false, updatable = false` for timestamp columns
- Java side uses `Instant` type (which is always UTC-agnostic)
- No manual timestamp setting needed in code; database defaults handle it

### Password Validation
- Registration uses `@Pattern` annotation in DTO for complexity rules
- Login uses `InvalidLoginException` for authentication failures
- Password updates (future) will use `InvalidPasswordException`
- Pattern enforces: minimum 8 characters, 1 uppercase letter, 1 special character from !@#$%^&*, no consecutive spaces

### Exception Handling Flow
```
Request → DTO Validation (@NotEmpty, @Size, @Pattern)
       ↓
Exception → ExceptionAdvice.handleValidationExceptions() → 400 with GuitarTechError

Service Logic → Custom Exceptions (UsernameExistsException, etc.)
             ↓
Exception → ExceptionAdvice.handleUsernameExists() → 400 with GuitarTechError

Login Failure → InvalidLoginException
            ↓
Exception → ExceptionAdvice.handleInvalidLogin() → 401 Unauthorized
```

### User ID Strategy
- Database uses auto-increment `id` (BIGSERIAL) as primary key (internal use only)
- Public-facing user identifier is `external_id` (UUID)
- All API responses and queries reference `external_id`, never internal `id`
- This allows safe database normalization without exposing auto-increment sequences

### Role and Subscription Strategy

**Role** (Authorization/Entitlement)
- Determines what actions a user can perform (delete users, manage content, etc.)
- Two roles: `ADMIN` (full access, can manage users), `PLAYER` (standard user)
- Default role for new registrations: `PLAYER`
- Only ADMINs can change another user's role
- Role is embedded in JWT claims for every request
- Protected endpoints use `@PreAuthorize("hasRole('ADMIN')")` to enforce access control

**Subscription Status** (`isUserPaid`)
- Determines what features a user can access (upload limits, storage quotas, etc.)
- Boolean flag: `true` for paid users, `false` for free tier
- Also embedded in JWT claims for feature-level decisions
- Service layers check `isUserPaid` to enforce feature limits
- Can be toggled by ADMINs but typically managed through payment system integration

**Implementation Details**
- Both `role` and `isUserPaid` are stored in `UserEntity`
- Both are included in JWT claims during token generation (in `SecurityConfig`)
- Role is a string field; consider converting to enum for type safety
- `isUserPaid` defaults to `false` for new users
- Main service can validate both without making callbacks to auth service

## Security Considerations & Known Issues

**Current Issues (Should Be Addressed):**
1. **JWT Secret** - Hardcoded in SecurityConfig (move to environment variable or application.properties)
2. **JWT Secret Duplication** - Same secret in multiple places; should centralize
3. **No Token Refresh** - Tokens expire after 24 hours with no refresh mechanism
4. **No Token Revocation** - No logout/token blacklisting; tokens valid until expiration
5. **Role Management** - Role stored as plain string, not a normalized enum or separate table
6. **Soft Deletes** - `deleted_on` column exists but soft delete logic not implemented in repository queries
7. **Incomplete Test Coverage** - Repository layer comprehensive (39 tests); still needs service and controller tests
8. **No Audit Logging** - No created_by/updated_by fields for audit trails

## Development Workflow

1. **Feature branches** - Branch off `main` (default branch)
2. **Validation** - Always validate at DTO level first, add service-level checks for business rules
3. **Exception handling** - Add handler to `ExceptionAdvice` for custom exceptions
4. **Database changes** - Create new Liquibase migration files; DO NOT modify existing ones
5. **Timestamps** - Let database handle via defaults (defaults set to `CURRENT_TIMESTAMP AT TIME ZONE 'UTC'`); don't set in Java code
6. **Testing**:
   - **Repository tests**: Extend `AbstractRepositoryTest`, use `UserEntityBuilder` for fixtures
   - **Service tests**: Extend `AbstractIntegrationTest`, mock repositories or use real DB
   - **Controller tests**: Use `@WebMvcTest` with MockMvc, mock service layer
   - Run all tests: `./gradlew test` (Testcontainers automatically manages database)

## Testing Framework

### Overview
The project uses **Testcontainers** with PostgreSQL for integration testing. Tests run against a real PostgreSQL database instance (containerized), not an in-memory database. This ensures tests validate actual database behavior.

### Key Components

**Dependencies** (in `build.gradle`):
```gradle
testImplementation 'org.springframework.boot:spring-boot-testcontainers'
testImplementation 'org.testcontainers:junit-jupiter:1.20.4'
testImplementation 'org.testcontainers:postgresql:1.20.4'
```

**Test Configuration** (`src/test/resources/application.properties`):
```properties
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.liquibase.enabled=true  # Liquibase migrations run in test DB
```

### Base Test Classes

**AbstractIntegrationTest** (`tech.guitar.auth`):
- Declares PostgreSQL container with @Container and @ServiceConnection
- JVM timezone set to UTC in static initializer
- PostgreSQL server configured with timezone=UTC
- All integration tests extend this class

**AbstractRepositoryTest** (`tech.guitar.auth.repository`):
- Extends AbstractIntegrationTest
- Provides EntityManager and DataSource access
- Implements @AfterEach database cleanup via raw JDBC
- Template for repository-layer tests

### Writing Integration Tests

**Pattern:**
```java
@DisplayName("Feature name")
class UserRepositoryTest extends AbstractRepositoryTest {

  @Autowired private UserRepository userRepository;

  @Test
  @DisplayName("should do something")
  void shouldDoSomething() {
    // Given
    UserEntity user = UserEntityBuilder.aUser().build();

    // When
    UserEntity saved = userRepository.save(user);

    // Then
    assertThat(saved.getId()).isNotNull();
  }
}
```

### Database Cleanup Strategy

After each test, `cleanupDatabase()` executes:
1. `entityManager.clear()` - Removes all Hibernate-managed entities
2. Raw JDBC `DELETE FROM auth_user` - Bypasses Spring transaction management
3. Connection auto-commits the delete

This approach handles PostgreSQL's transaction abort state when tests intentionally trigger constraint violations.

### Timezone Handling in Tests

Timestamps work correctly because:
1. **JVM Default**: `TimeZone.setDefault(TimeZone.getTimeZone("UTC"))` in AbstractIntegrationTest
2. **PostgreSQL Server**: `-c timezone=UTC` passed to container startup
3. **Hibernate**: `spring.jpa.properties.hibernate.jdbc.time_zone=UTC` configured

All three layers aligned to UTC ensures `Instant` objects in Java match database timestamps without offset issues.

### Testing Constraints and Exceptions

Tests can safely validate exception scenarios:
```java
@Test
@DisplayName("should throw on duplicate username")
void shouldThrowOnDuplicate() {
  userRepository.save(UserEntityBuilder.aUser().withUsername("dup").build());

  UserEntity duplicate = UserEntityBuilder.aUser().withUsername("dup").build();
  assertThatThrownBy(() -> userRepository.saveAndFlush(duplicate))
      .isInstanceOf(DataIntegrityViolationException.class);
}
```

The database cleanup strategy ensures the failed transaction state doesn't break subsequent tests.

### Test Utilities

**UserEntityBuilder** (`tech.guitar.auth.testutil`):
- Fluent builder for creating UserEntity test fixtures
- Methods: `withUsername()`, `withEmail()`, `withRole()`, `asPaidUser()`, etc.
- Generates valid random data by default

---

## CI/CD & Deployment

The project uses **Gradle** for builds and **GitLab CI/CD** (defined in `.gitlab-ci.yml`):
- Stages: build, test
- Build: Gradle compilation with caching
- Test: `./gradlew test` runs all tests (including Testcontainers)
- Environment: JDK 21, Gradle 9.2+

## File Structure Quick Reference

```
src/main/java/tech/guitar/auth/
├── GuitartechAuthServiceApplication.java       # Entry point
├── config/SecurityConfig.java                   # Security configuration
├── controller/{AuthController,UserController}  # API endpoints
├── service/{UserService,UserServiceImpl}        # Business logic
├── repository/UserRepository.java               # Data access
├── entity/UserEntity.java                       # JPA entity
├── domain/User.java                             # Domain model
├── dto/{*Dto}.java                             # Request/response DTOs
├── filter/JwtAuthenticationFilter.java         # JWT validation
├── mapper/UserMapper.java                       # Entity conversion
└── exception/{*Exception,ExceptionAdvice}      # Error handling

src/main/resources/
├── application.properties                       # App configuration
└── db/changelog/
    ├── db.changelog-master.yaml                # Migration master list
    └── migrations/{*.sql}                      # SQL migrations

src/test/java/tech/guitar/auth/
├── AbstractIntegrationTest.java                # Base class for all integration tests (Testcontainers)
├── repository/
│   ├── AbstractRepositoryTest.java             # Base class for repository tests
│   ├── UserRepositoryTest.java                 # 39 integration tests for UserRepository
│   └── ...                                     # Future: Other repository tests
├── service/
│   └── ...                                     # Future: Service layer tests
├── controller/
│   └── ...                                     # Future: Controller layer tests
└── testutil/
    └── UserEntityBuilder.java                  # Test fixture builder

src/test/resources/
├── application.properties                       # Test-specific configuration (test profile)
└── db/changelog/                               # (Same as main - migrations run on test DB)
```
