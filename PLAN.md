# GuitarTech Auth Service - Development & Deployment Plan

## Current Phase: Local Development Bootstrap
- ✅ Core service architecture (controllers, services, entities)
- ✅ JWT token generation and validation
- ✅ User registration and login endpoints
- ✅ User profile update endpoint
- ⏳ **Next: Investigate why id and externalId exist for user**
- ⏳ **Next: Custom exceptions for all things related to JWT validation**
- ⏳ **Next: Thorough validation of user update requests**
- ⏳ **Next: Password endpoints for reset and change**
- ⏳ **Next: Use UUID as principal**
- ⏳ **Next: Unit tests**
- ⏳ **Then: CI/CD & deployment**

---

## Phase 2: Unit Tests
When ready to implement:
1. Write tests for `TokenService` (JWT generation, parsing, expiration)
2. Write tests for `UserServiceImpl` (registration, login, updates)
3. Write tests for `AuthController` and `UserController` endpoints
4. Write tests for validation pipeline
5. Configure test database (H2 or TestContainers with PostgreSQL)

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
