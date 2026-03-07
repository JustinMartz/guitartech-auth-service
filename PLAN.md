# GuitarTech Auth Service - Development & Deployment Plan

## Current Phase: Local Development Bootstrap
- ✅ Core service architecture (controllers, services, entities)
- ✅ JWT token generation and validation
- ✅ User registration and login endpoints
- ✅ User profile update endpoint
- ✅ **Integration test framework (Testcontainers + PostgreSQL)**
- ✅ **Repository integration tests (UserRepositoryTest - all tests passing)**
- ⏳ **Next: Password endpoint for reset: requires email and password reset service**
- [ ] Implement salting for password hashes
- ⏳ **Next: Update passwordUpdatedOn to match updatedOn**
- ⏳ **Next: Service layer unit tests**
- ⏳ **Next: Controller integration tests**
- ⏳ **Then: CI/CD & deployment**

---

## Phase 2: Integration & Unit Tests

### ✅ Completed: Integration Test Framework
- Configured Testcontainers with PostgreSQL 16
- Set up `AbstractIntegrationTest` base class for all integration tests
- Implemented database cleanup strategy for test isolation
- Fixed timezone handling (UTC) across JVM, database, and Hibernate
- All 39 UserRepository integration tests passing

### Next Steps:
1. Write tests for `UserServiceImpl` (registration, login, updates, edge cases)
2. Write tests for `AuthController` and `UserController` endpoints
3. Write tests for validation pipeline edge cases
4. Add service layer unit tests with mocked repositories
5. Add controller layer tests with MockMvc

---

## Phase 3: Multi-Environment Setup & CI/CD

### Local Development Environment

**Structure:**
```
src/main/resources/
├── application.properties              # Defaults
├── application-dev.properties          # Local development overrides
└── application-production.properties   # Production config (no secrets)
```

**Local Setup:**
1. Create `application-dev.properties`:
```properties
# Local database
spring.datasource.url=jdbc:postgresql://localhost:5432/guitartech_auth_service_dev
spring.datasource.username=postgres
spring.datasource.password=postgres

# Local JWT secret (non-production, for testing)
jwt.secret=local-dev-secret-key-at-least-256-bits-long-for-testing
jwt.expiration-ms=86400000
```

2. Activate profile locally:
   - **IDE:** Add VM option: `-Dspring.profiles.active=dev`
   - **CLI:** `export SPRING_PROFILES_ACTIVE=dev && ./gradlew bootRun`
   - **Environment:** Set `SPRING_PROFILES_ACTIVE=dev` in system env vars

3. Update `.gitignore` (if not already done):
```
# Local dev files
.env
.env.local
application-local.properties
```

### Production Environment

**Structure:**
`application-production.properties` contains non-secret, production-specific config:
```properties
# Production database URL (actual host set via env var)
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Production settings
spring.jpa.hibernate.ddl-auto=validate
spring.datasource.hikari.maximum-pool-size=20

# JWT (secret injected via env var, not in properties)
jwt.expiration-ms=86400000
```

### GitLab CI/CD Setup

**1. Define CI/CD Variables in GitLab:**
- Project → Settings → CI/CD → Variables
- Create variables (mark as "Protected" and "Masked"):
  - `JWT_SECRET_DEV` - Development JWT secret
  - `JWT_SECRET_PROD` - Production JWT secret
  - `DB_URL_DEV` - Development database URL
  - `DB_URL_PROD` - Production database URL
  - `DB_USERNAME_DEV` / `DB_USERNAME_PROD`
  - `DB_PASSWORD_DEV` / `DB_PASSWORD_PROD`

**2. Sample `.gitlab-ci.yml`:**
```yaml
stages:
  - build
  - test
  - deploy

variables:
  GRADLE_OPTS: "-Dorg.gradle.daemon=false"

build_dev:
  stage: build
  image: gradle:9.2.1-jdk21
  script:
    - export SPRING_PROFILES_ACTIVE=dev
    - export JWT_SECRET=$JWT_SECRET_DEV
    - export DB_URL=$DB_URL_DEV
    - export DB_USERNAME=$DB_USERNAME_DEV
    - export DB_PASSWORD=$DB_PASSWORD_DEV
    - ./gradlew clean build -x test
  artifacts:
    paths:
      - build/libs/*.jar
  only:
    - develop

build_production:
  stage: build
  image: gradle:9.2.1-jdk21
  script:
    - export SPRING_PROFILES_ACTIVE=production
    - export JWT_SECRET=$JWT_SECRET_PROD
    - export DB_URL=$DB_URL_PROD
    - export DB_USERNAME=$DB_USERNAME_PROD
    - export DB_PASSWORD=$DB_PASSWORD_PROD
    - ./gradlew clean build -x test
  artifacts:
    paths:
      - build/libs/*.jar
  only:
    - master

deploy_production:
  stage: deploy
  image: alpine:latest
  script:
    - # Deploy to VPS (copy JAR, restart systemd service, etc.)
    - # Example: ssh user@vps.com "systemctl restart guitartech-auth-service"
  dependencies:
    - build_production
  environment:
    name: production
    url: https://api.guitartech.com
  only:
    - master
```

**3. Deployment Approach:**
- Option A: Deploy JAR to VPS via SSH + systemd service
- Option B: Docker container + Docker registry
- Option C: Kubernetes (if scaling later)

**Key Principles:**
- ✅ Secrets stored in GitLab CI/CD variables
- ✅ No hardcoded secrets in codebase
- ✅ Same code, different configurations per environment
- ✅ Spring profiles isolate environment-specific properties

### Deployment Checklist (Future)
- [ ] Set up production PostgreSQL database on VPS
- [ ] Configure VPS systemd service for auth service
- [ ] Set GitLab CI/CD variables (secrets)
- [ ] Test full CI/CD pipeline on develop branch
- [ ] Set up monitoring/logging on production
- [ ] Document rollback procedures
- [ ] Test JWT secret rotation strategy

---

## Testing Infrastructure (Implemented)

### Test Framework Setup
- **Test Containers**: PostgreSQL 16 Alpine image with automatic lifecycle management
- **Base Class**: `AbstractIntegrationTest` provides shared test configuration
- **Automatic Database Cleanup**: Raw JDBC-based cleanup between tests to handle PostgreSQL transaction states
- **UTC Timezone Handling**: JVM-level timezone override + Hibernate configuration

### Key Implementation Details
1. **Testcontainers Configuration** (`AbstractIntegrationTest.java`):
   - Static initializer sets JVM default timezone to UTC
   - PostgreSQL container started with `-c timezone=UTC` flag
   - @ServiceConnection auto-configures Spring DataSource

2. **Database Cleanup Strategy** (`AbstractRepositoryTest.java`):
   - Clear Hibernate EntityManager before cleanup
   - Use raw JDBC connection (bypass Spring transaction management)
   - Auto-commit executes DELETE query cleanly
   - Avoids "current transaction is aborted" PostgreSQL errors from constraint violations

3. **Hibernate Timezone** (`application.properties` - test profile):
   - `spring.jpa.properties.hibernate.jdbc.time_zone=UTC` ensures timestamp consistency
   - Database stores all timestamps in UTC with proper formatting

### Test Isolation
- Each test class extends `AbstractRepositoryTest` which extends `AbstractIntegrationTest`
- @AfterEach cleanup removes all data after each test
- Tests can safely use constraint violation assertions without affecting subsequent tests
- Transactional state is fully reset between test methods

### Lessons Learned
1. **Timezone Complexity**: Required configuration at three levels (JVM, database, ORM) to ensure consistency
2. **PostgreSQL Transaction Handling**: Constraint violations leave transactions in "aborted" state; Spring's transaction management can't recover
3. **Raw JDBC in Tests**: Sometimes necessary to bypass Spring abstractions when testing exception scenarios
4. **Connection Pool Reset**: Using fresh connections directly from DataSource ensures clean state between tests

---

## Known Issues / Technical Debt
- JWT secret hardcoded in `SecurityConfig` (move to centralized config)
- No token refresh mechanism
- No token revocation/blacklisting
- `deleted_on` column exists but soft delete not used
- Role stored as string (consider enum)
- Limited test coverage

---

## Architecture Decisions Made
1. **TokenService Pattern** - Centralized JWT handling (interface + implementation for extensibility)
2. **Spring Profiles** - Multi-environment support via `application-{profile}.properties`
3. **Environment Variables** - Secrets injected at runtime, not in codebase
4. **Liquibase** - Version-controlled database migrations
5. **JPA + PostgreSQL** - Standard persistence layer
