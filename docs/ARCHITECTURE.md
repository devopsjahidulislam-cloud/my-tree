# 🏗️ MyTree Backend Architecture

> Professional-grade backend infrastructure documentation

---

## 📊 System Overview

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Client (Mobile App)                          │
└────────────────────────────────┬────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         Load Balancer                                │
│                    (X-Request-ID injection)                          │
└────────────────────────────────┬────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      MyTree Backend (Spring Boot)                    │
│  ┌─────────────┐  ┌──────────────┐  ┌─────────────┐                 │
│  │ Rate Limit  │→│ Security     │→│ Auth Filter │→ Controllers     │
│  │ Interceptor │  │ Headers      │  │ (Firebase)  │                  │
│  └─────────────┘  └──────────────┘  └─────────────┘                 │
└────────────────────────────────┬────────────────────────────────────┘
                                 │
            ┌────────────────────┼────────────────────┐
            ▼                    ▼                    ▼
    ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
    │  PostgreSQL  │     │    Redis     │     │   Firebase   │
    │     (DB)     │     │   (Cache)    │     │    (Auth)    │
    └──────────────┘     └──────────────┘     └──────────────┘
```

---

## 🔐 Security Infrastructure

### 1. Security Headers (OWASP Compliant)

All responses include these security headers:

| Header | Value | Purpose |
|--------|-------|---------|
| `X-Content-Type-Options` | nosniff | Prevent MIME sniffing |
| `X-Frame-Options` | DENY | Prevent clickjacking |
| `X-XSS-Protection` | 0 | Disabled (use CSP instead) |
| `Content-Security-Policy` | default-src 'self' | Restrict resource loading |
| `Referrer-Policy` | strict-origin-when-cross-origin | Control referrer info |
| `Permissions-Policy` | camera=(), geolocation=() | Restrict browser features |
| `Cache-Control` | no-store | Prevent API response caching |

**Configuration:** [SecurityHeadersFilter.java](../src/main/java/com/mytree/common/security/SecurityHeadersFilter.java)

### 2. Authentication Flow

```
┌──────────┐     ┌────────────┐     ┌─────────────────┐     ┌───────────┐
│  Client  │────▶│  Firebase  │────▶│ FirebaseAuthFilter│────▶│  Service  │
│          │     │   (OTP)    │     │   (Token Verify)  │     │   Layer   │
└──────────┘     └────────────┘     └─────────────────┘     └───────────┘
                                             │
                                    ┌────────▼────────┐
                                    │ SecurityContext │
                                    │ + UserEntity    │
                                    │ + ROLE_*        │
                                    └─────────────────┘
```

**Mock Auth (Development):**
```bash
# Use mock token format:
Authorization: Bearer mock-token-{any-uid}

# Example:
Authorization: Bearer mock-token-test-user-001
```

---

## 📡 Request Tracing

### X-Request-ID Flow

Every request gets a unique correlation ID for distributed tracing:

```
Client Request                    Server Response
┌─────────────────┐               ┌─────────────────┐
│ X-Request-ID:   │     ───▶      │ X-Request-ID:   │
│ (optional)      │               │ abc-123-def     │
└─────────────────┘               └─────────────────┘
                                         │
                    ┌────────────────────┼────────────────────┐
                    ▼                    ▼                    ▼
            [ MDC Logging ]      [ Audit Trail ]      [ Error Response ]
            requestId=abc-123    requestId=abc-123    requestId=abc-123
```

**MDC Context Variables:**

| Key | Description |
|-----|-------------|
| `requestId` | Unique request correlation ID |
| `userId` | Authenticated user's UUID |
| `clientIp` | Client IP (proxy-aware) |
| `httpMethod` | GET, POST, etc. |
| `requestUri` | /api/me, etc. |
| `durationMs` | Request processing time |

**Configuration:** [RequestTraceFilter.java](../src/main/java/com/mytree/common/logging/RequestTraceFilter.java)

---

## 🚦 Rate Limiting

### Default Limits

| Endpoint Type | Requests | Window | Key |
|---------------|----------|--------|-----|
| Public API | 100 | 60 sec | IP |
| Authenticated | 100 | 60 sec | IP |
| Sensitive (OTP) | 10 | 60 sec | IP + User |

### Response Headers

```http
HTTP/1.1 200 OK
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 45
```

### Rate Limit Exceeded (429)

```json
{
  "success": false,
  "error": {
    "code": "RATE_LIMIT_EXCEEDED",
    "message": "Too many requests. Please try again later.",
    "details": {
      "retryAfterSeconds": 30,
      "limit": 100
    }
  }
}
```

### Custom Rate Limits

Use `@RateLimit` annotation on controllers:

```java
@RateLimit(requests = 10, durationSeconds = 60, keyType = KeyType.IP)
@PostMapping("/send-otp")
public ResponseEntity<Void> sendOtp(...) { ... }
```

**Configuration:** [RateLimitService.java](../src/main/java/com/mytree/common/ratelimit/RateLimitService.java)

---

## 🗃️ Database Auditing

### Auditable Fields

All entities extending `AuditableEntity` get automatic auditing:

| Field | Type | Description |
|-------|------|-------------|
| `created_at` | TIMESTAMP | Auto-set on INSERT |
| `updated_at` | TIMESTAMP | Auto-set on UPDATE |
| `created_by` | VARCHAR(36) | User ID or "SYSTEM" |
| `updated_by` | VARCHAR(36) | User ID or "SYSTEM" |

### Usage

```java
@Entity
@Table(name = "my_table")
public class MyEntity extends AuditableEntity {
    // Your fields here - auditing is automatic!
}
```

**Configuration:** [AuditableEntity.java](../src/main/java/com/mytree/common/audit/AuditableEntity.java)

---

## 📝 Error Handling

### Centralized Error Codes

All errors use codes from `ErrorCode` enum:

```java
// Throwing errors
throw ErrorCode.USER_NOT_FOUND.toException();
throw ErrorCode.AUTH_TOKEN_INVALID.toException("Token expired");
```

### Error Categories

| Prefix | Category |
|--------|----------|
| AUTH_* | Authentication errors |
| USER_* | User management |
| VALIDATION_* | Input validation |
| QR_* | QR code operations |
| PLANTING_* | Tree planting |
| VERIFICATION_* | AI verification |
| MEDIA_* | File uploads |
| SYSTEM_* | Internal errors |
| RATE_* | Rate limiting |

**Reference:** [ErrorCode.java](../src/main/java/com/mytree/common/exception/ErrorCode.java)

---

## 📊 Logging

### Log Levels by Environment

| Environment | Root | com.mytree | SQL |
|-------------|------|------------|-----|
| dev | INFO | DEBUG | DEBUG |
| test | WARN | INFO | WARN |
| prod | INFO | INFO | WARN |

### Log Format

**Development (Console):**
```
2026-04-17 20:15:30.123 INFO  [main] c.m.MyTreeApplication - abc-123-def Starting...
```

**Production (JSON):**
```json
{
  "timestamp": "2026-04-17T20:15:30.123+06:00",
  "level": "INFO",
  "logger": "com.mytree.users.controller.UserController",
  "message": "User profile updated",
  "requestId": "abc-123-def",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "clientIp": "192.168.1.100"
}
```

**Configuration:** [logback-spring.xml](../src/main/resources/logback-spring.xml)

---

## 🐳 Docker Infrastructure

### Services

| Service | Port | Purpose |
|---------|------|---------|
| PostgreSQL | 5432 | Primary database |
| Redis | 6379 | Caching & rate limiting |
| PgAdmin | 5050 | DB management UI |
| MyTree App | 8080 | Backend API |

### Quick Start

```bash
# Development (DB + Redis only)
docker-compose up -d postgres redis

# Full stack with tools
docker-compose --profile tools up -d

# Logs
docker-compose logs -f postgres

# Clean up
docker-compose down -v
```

**Configuration:** [docker-compose.yml](../docker/docker-compose.yml)

---

## 🧪 Testing

### Unit Tests

```bash
./gradlew test --tests "*ServiceTest"
```

Coverage: Services, Utilities, Validators

### Integration Tests

```bash
./gradlew test --tests "*IntegrationTest"
```

Coverage: Controllers, Security, Full request cycle

### Test Profile

Tests use H2 in-memory database with `application-test.yml`:
- Flyway disabled
- Firebase mock mode
- Higher rate limits

---

## 📁 Package Structure

```
com.mytree/
├── auth/                    # Firebase Auth
│   ├── annotation/          # @CurrentUser
│   ├── dto/                 # FirebaseUserInfo
│   ├── resolver/            # CurrentUserArgumentResolver
│   ├── security/            # FirebaseAuthFilter
│   └── service/             # FirebaseTokenService
├── common/                  # Shared infrastructure
│   ├── api/                 # ApiResponse, ApiError
│   ├── audit/               # AuditableEntity
│   ├── exception/           # ErrorCode, GlobalExceptionHandler
│   ├── logging/             # RequestTraceFilter, RequestContext
│   ├── ratelimit/           # RateLimitService, @RateLimit
│   ├── security/            # SecurityHeadersFilter
│   ├── util/                # Utilities
│   └── validation/          # E164Phone, custom validators
├── config/                  # Spring configurations
├── users/                   # User domain
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
└── ... (other domains)
```

---

## 🔧 Configuration Reference

### application.yml

```yaml
mytree:
  # Rate Limiting
  ratelimit:
    enabled: true
    default-requests: 100
    default-duration-seconds: 60
  
  # Logging
  logging:
    slow-request-threshold-ms: 1000
    log-request-body: false
  
  # Security
  security:
    hsts-enabled: false  # true in prod
    csp-enabled: true
```

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | dev | Active profile |
| `DB_HOST` | localhost | Database host |
| `DB_PORT` | 5432 | Database port |
| `FIREBASE_ENABLED` | true | Enable Firebase auth |
| `RATE_LIMIT_ENABLED` | true | Enable rate limiting |
| `HSTS_ENABLED` | false | Enable HSTS header |

---

## 📚 Related Documentation

- [API_DOCS.md](./API_DOCS.md) - API endpoint reference
- [PROJECT_PLAN.md](./PROJECT_PLAN.md) - Development milestones
- [DEVELOPMENT_FLOW.md](./DEVELOPMENT_FLOW.md) - Developer guide
