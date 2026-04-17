# 🌳 MyTree Backend Development Plan

> **প্রজেক্ট:** MyTree - QR + GPS + Photo + AI Verification দিয়ে গাছ লাগানোর verifiable record তৈরি  
> **Tech Stack:** Java Spring Boot + PostgreSQL + Firebase Auth + Gemini AI

---

## 📊 Overall Progress

| Milestone | Description | Status | Completion |
|-----------|-------------|--------|------------|
| M1 (Week 1) | Foundation & Project Setup | ✅ Complete | 100% |
| M2 (Week 2) | Firebase Auth + RBAC + Users | ✅ Complete | 100% |
| M3 (Week 3) | QR Generation + Vendor Photos | 🔴 Not Started | 0% |
| M4 (Week 4) | Planting Submission Flow | 🔴 Not Started | 0% |
| M5 (Week 5) | Gemini AI Verification + Admin Review | 🔴 Not Started | 0% |
| M6 (Week 6) | Map + Stats + Dashboard | 🔴 Not Started | 0% |

**Current Milestone:** M3  
**Last Updated:** April 17, 2026

---

## 🎯 Milestone 1: Foundation & Project Setup (Week 1)
**Target:** Project structure, environment, CI/CD, base security, DB migration framework

### Tasks
- [x] **T1.1** Spring Boot project initialization (Gradle/Maven)
- [x] **T1.2** Package structure তৈরি (config, common, auth, users, etc.)
- [x] **T1.3** PostgreSQL Docker setup (`docker/docker-compose.yml`)
- [x] **T1.4** Flyway migration setup (`db/migration/`)
- [x] **T1.5** Environment configs (dev/stage/prod profiles)
- [x] **T1.6** Base security config (SecurityConfig.java)
- [x] **T1.7** Global exception handler
- [x] **T1.8** API response wrappers (ApiResponse, ApiError, PageResponse)
- [x] **T1.9** Health check endpoint `GET /health`
- [x] **T1.10** README.md + initial Postman collection

### Database Migrations (M1)
```sql
-- V1__init.sql
-- Base setup only, no tables yet
```

### API Endpoints (M1)
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | /health | Health check | ❌ |
| GET | /api/info | API version info | ❌ |

### Deliverables
```
✅ Spring Boot project running on localhost:8080
✅ PostgreSQL connected via Docker
✅ Flyway migrations working
✅ Environment profiles configured
✅ Basic Postman collection
```

---

## 🎯 Milestone 2: Firebase Auth + RBAC + Users (Week 2)
**Target:** Firebase token verification, local user table, role-based access

### Tasks
- [x] **T2.1** Firebase Admin SDK integration
- [x] **T2.2** FirebaseTokenService (verify ID token)
- [x] **T2.3** FirebaseAuthFilter (request filter)
- [x] **T2.4** V2__users_table.sql migration
- [x] **T2.5** UserEntity + UserRepository
- [x] **T2.6** UserService (create/update/find)
- [x] **T2.7** RBAC implementation (ADMIN, VENDOR, FIELD_WORKER, PUBLIC)
- [x] **T2.8** CurrentUser resolver
- [x] **T2.9** `GET /api/me` endpoint
- [x] **T2.10** `PATCH /api/me` endpoint
- [x] **T2.11** Phone E164 validation
- [x] **T2.12** Update Postman collection

### Database Tables (M2)
```sql
-- users table
users (
  id UUID PRIMARY KEY,
  firebase_uid VARCHAR UNIQUE NOT NULL,
  name VARCHAR,
  phone_e164 VARCHAR,
  role VARCHAR NOT NULL DEFAULT 'PUBLIC', -- ADMIN/VENDOR/FIELD_WORKER/PUBLIC
  avatar_url VARCHAR,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
```

### API Endpoints (M2)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| GET | /api/me | Get current user profile | ✅ | ALL |
| PATCH | /api/me | Update profile (name/avatar) | ✅ | ALL |
| GET | /api/me/role | Get current user's role | ✅ | ALL |

### Deliverables
```
✅ Firebase Phone OTP authentication working
✅ Mock auth mode for dev (mock-token-{uid})
✅ Local user created on first login
✅ Role-based endpoint protection (ADMIN, VENDOR, FIELD_WORKER, PUBLIC)
✅ @CurrentUser annotation for injecting authenticated user
✅ E164 phone number validation
✅ V2 & V3 Flyway migrations for users table
✅ Postman collection with mock auth tokens
```

### Professional Infrastructure (M2 Bonus)
```
✅ Request Tracing (X-Request-ID correlation)
✅ MDC Structured Logging (userId, requestId, clientIp)
✅ Security Headers (OWASP compliant)
   - X-Content-Type-Options: nosniff
   - X-Frame-Options: DENY
   - X-XSS-Protection: 1; mode=block
   - Content-Security-Policy
   - Strict-Transport-Security (prod)
✅ Rate Limiting (Bucket4j + Caffeine)
   - @RateLimit annotation
   - 429 response with X-RateLimit-* headers
✅ Database Auditing (JPA Auditing)
   - createdAt, updatedAt automatic
   - createdBy, updatedBy from SecurityContext
✅ Centralized Error Codes (ErrorCode enum)
   - AUTH_*, USER_*, VALIDATION_*, SYSTEM_*, RATE_*
✅ Structured JSON Logging (logback-spring.xml)
   - Console: dev profile
   - JSON: prod profile
✅ Unit Tests (UserServiceTest)
✅ Integration Tests (UserControllerIntegrationTest)
✅ Docker Compose (PostgreSQL + Redis + PgAdmin)
✅ Multi-stage Dockerfile
```

---

## 🎯 Milestone 3: QR Generation + Vendor Photos (Week 3)
**Target:** Single/batch QR creation, vendor reference photo upload

### Tasks
- [ ] **T3.1** VendorEntity + VendorRepository
- [ ] **T3.2** V3__vendors_qr_tables.sql migration
- [ ] **T3.3** QrRecordEntity (SINGLE/BATCH type)
- [ ] **T3.4** QrRecordPlantEntity (batch items)
- [ ] **T3.5** VendorPhotoEntity
- [ ] **T3.6** QrService (single/batch creation)
- [ ] **T3.7** QrPngService (QR PNG generation)
- [ ] **T3.8** StorageService (Firebase Storage/S3)
- [ ] **T3.9** `POST /api/vendor/qr/single` endpoint
- [ ] **T3.10** `POST /api/vendor/qr/batch` endpoint
- [ ] **T3.11** `POST /api/vendor/photos` endpoint
- [ ] **T3.12** `GET /api/qr/{recordId}` (public scan fetch)
- [ ] **T3.13** Categories & Sizes constants (6 categories, 3 sizes)
- [ ] **T3.14** Update Postman collection

### Database Tables (M3)
```sql
-- vendors
vendors (id, name, contact_info, created_at)

-- qr_records (header)
qr_records (
  id UUID PRIMARY KEY,
  type VARCHAR NOT NULL, -- SINGLE/BATCH
  vendor_id UUID REFERENCES vendors,
  status VARCHAR DEFAULT 'ACTIVE', -- ACTIVE/INACTIVE
  created_at TIMESTAMP
)

-- qr_record_plants (items)
qr_record_plants (
  id UUID PRIMARY KEY,
  qr_record_id UUID REFERENCES qr_records,
  plant_name VARCHAR NOT NULL,
  category VARCHAR, -- 6 categories
  size VARCHAR, -- 3 sizes (small/medium/large)
  created_at TIMESTAMP
)

-- vendor_photos (reference photos)
vendor_photos (
  id UUID PRIMARY KEY,
  qr_record_plant_id UUID REFERENCES qr_record_plants,
  url VARCHAR NOT NULL,
  thumbnail_url VARCHAR,
  created_at TIMESTAMP
)
```

### API Endpoints (M3)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| POST | /api/vendor/qr/single | Create single QR | ✅ | VENDOR, ADMIN |
| POST | /api/vendor/qr/batch | Create batch QR | ✅ | VENDOR, ADMIN |
| POST | /api/vendor/photos | Upload reference photos | ✅ | VENDOR, ADMIN |
| GET | /api/qr/{recordId} | Get QR info (scan fetch) | ❌ | PUBLIC |

### QR Data Format
```
mytree.space/scan?recordId={uuid}
```

### Deliverables
```
✅ Single QR generation with reference photos
✅ Batch QR with multiple plant items
✅ QR PNG download
✅ Photo upload to cloud storage
✅ Public scan endpoint
```

---

## 🎯 Milestone 4: Planting Submission Flow (Week 4)
**Target:** QR scan → GPS + form + photos → submission → map pin

### Tasks
- [ ] **T4.1** V4__planting_tables.sql migration
- [ ] **T4.2** TreePlantingEntity
- [ ] **T4.3** TreePhotoEntity
- [ ] **T4.4** PlantingService (validation + submission)
- [ ] **T4.5** TreePrivacyService (exact vs masked DTO)
- [ ] **T4.6** `POST /api/plantings` (submit planting)
- [ ] **T4.7** `GET /api/plantings/{id}` (tree profile)
- [ ] **T4.8** Photo upload during submission
- [ ] **T4.9** GPS validation (lat/lng bounds check)
- [ ] **T4.10** District derivation (reverse geocode or cache)
- [ ] **T4.11** Idempotency (requestId for duplicate prevention)
- [ ] **T4.12** Response with map coordinates
- [ ] **T4.13** Update Postman collection

### Database Tables (M4)
```sql
-- tree_plantings
tree_plantings (
  id UUID PRIMARY KEY,
  qr_record_id UUID REFERENCES qr_records,
  qr_record_plant_id UUID REFERENCES qr_record_plants, -- nullable for single
  planter_user_id UUID REFERENCES users,
  planted_at TIMESTAMP NOT NULL, -- BD timezone
  lat DECIMAL(10,7) NOT NULL,
  lng DECIMAL(10,7) NOT NULL,
  district VARCHAR,
  verification_status VARCHAR DEFAULT 'PENDING', -- PENDING/VERIFIED/FLAGGED/REJECTED
  request_id VARCHAR UNIQUE, -- idempotency
  created_at TIMESTAMP
)

-- tree_photos
tree_photos (
  id UUID PRIMARY KEY,
  tree_planting_id UUID REFERENCES tree_plantings,
  url VARCHAR NOT NULL,
  thumbnail_url VARCHAR,
  created_at TIMESTAMP
)
```

### API Endpoints (M4)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| POST | /api/plantings | Submit tree planting | ✅ | FIELD_WORKER, VENDOR |
| GET | /api/plantings/{id} | Get tree profile | ⚡ | ALL (privacy rules) |

### Privacy Rules
```
Public (not logged in):
- Only VERIFIED trees
- GPS: rounded/blurred বা district-only
- No phone

Logged in (FIELD_WORKER/VENDOR/PUBLIC):
- VERIFIED trees: exact lat/lng
- PENDING/FLAGGED: owner-only

Admin:
- Full access + exact
```

### Deliverables
```
✅ Planting submission with photos
✅ GPS capture and validation
✅ Privacy-based response (TreePublicDto vs TreeVerifiedDto)
✅ Duplicate prevention with requestId
✅ Map pin coordinates in response
```

---

## 🎯 Milestone 5: Gemini AI Verification + Admin Review (Week 5)
**Target:** Async AI verification, threshold-based flagging, manual review endpoints

### Tasks
- [ ] **T5.1** V5__verification_tables.sql migration
- [ ] **T5.2** AiVerificationEntity
- [ ] **T5.3** AdminReviewEntity
- [ ] **T5.4** JobEntity (async job queue)
- [ ] **T5.5** GeminiClient (API integration)
- [ ] **T5.6** VerificationService
- [ ] **T5.7** VerificationPolicy (thresholds: 70/40)
- [ ] **T5.8** AiVerificationWorker (@Async job runner)
- [ ] **T5.9** Job creation on planting submission
- [ ] **T5.10** `GET /api/admin/verifications/flagged` (queue list)
- [ ] **T5.11** `POST /api/admin/verifications/{id}/approve`
- [ ] **T5.12** `POST /api/admin/verifications/{id}/reject`
- [ ] **T5.13** Audit logging for admin actions
- [ ] **T5.14** Retry policy for Gemini failures
- [ ] **T5.15** Update Postman collection

### Database Tables (M5)
```sql
-- ai_verifications
ai_verifications (
  id UUID PRIMARY KEY,
  tree_planting_id UUID UNIQUE REFERENCES tree_plantings,
  similarity_score INT, -- 0-100
  justification TEXT,
  model VARCHAR, -- gemini version
  verified_at TIMESTAMP,
  created_at TIMESTAMP
)

-- admin_reviews
admin_reviews (
  id UUID PRIMARY KEY,
  tree_planting_id UUID REFERENCES tree_plantings,
  reviewer_user_id UUID REFERENCES users,
  decision VARCHAR NOT NULL, -- APPROVE/REJECT
  notes TEXT,
  created_at TIMESTAMP
)

-- jobs (async queue)
jobs (
  id UUID PRIMARY KEY,
  type VARCHAR NOT NULL, -- AI_VERIFY, NDVI_FETCH, etc.
  status VARCHAR DEFAULT 'QUEUED', -- QUEUED/RUNNING/SUCCESS/FAILED
  attempts INT DEFAULT 0,
  payload_json JSONB,
  last_error TEXT,
  next_run_at TIMESTAMP,
  created_at TIMESTAMP
)
```

### AI Verification Policy
```
Gemini API → similarity score (0-100)

Score ≥ 70  → VERIFIED ✅
Score 40-69 → FLAGGED ⚠️ (manual review required)
Score < 40  → FLAGGED/REJECTED ❌
```

### API Endpoints (M5)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| GET | /api/admin/verifications/flagged | Get flagged queue | ✅ | ADMIN |
| POST | /api/admin/verifications/{id}/approve | Approve flagged | ✅ | ADMIN |
| POST | /api/admin/verifications/{id}/reject | Reject flagged | ✅ | ADMIN |

### Deliverables
```
✅ Gemini API integration working
✅ Async job processing
✅ Automatic verification on submission
✅ Admin manual review UI endpoints
✅ Audit trail for all admin decisions
```

---

## 🎯 Milestone 6: Map + Stats + Dashboard (Week 6)
**Target:** Bbox queries, pagination, dashboard counters, district aggregation

### Tasks
- [ ] **T6.1** MapQueryService (bbox + pagination)
- [ ] **T6.2** ClusterService (optional, for many trees)
- [ ] **T6.3** `GET /api/map/trees` endpoint (bbox filter)
- [ ] **T6.4** StatsService (counters)
- [ ] **T6.5** StatsCacheService (Redis optional)
- [ ] **T6.6** `GET /api/stats/home` endpoint
- [ ] **T6.7** District aggregation v1
- [ ] **T6.8** Daily/Weekly/Monthly scheduled jobs
- [ ] **T6.9** Final API documentation (OpenAPI/Swagger)
- [ ] **T6.10** Complete Postman collection export
- [ ] **T6.11** Docker production config
- [ ] **T6.12** Deployment checklist & runbook

### API Endpoints (M6)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| GET | /api/map/trees?bbox=...&page=... | Get trees for map | ⚡ | ALL |
| GET | /api/stats/home | Dashboard counters | ❌ | PUBLIC |
| GET | /api/stats/districts | District aggregation | ❌ | PUBLIC |

### Stats Response Example
```json
{
  "today": 125,
  "thisMonth": 3420,
  "thisYear": 45600,
  "allTime": 123456,
  "verifiedPercentage": 87.5,
  "topDistricts": [
    {"name": "Dhaka", "count": 15000},
    {"name": "Chittagong", "count": 12000}
  ]
}
```

### Deliverables
```
✅ Map bbox query with pagination
✅ Dashboard counters (today/month/year/all-time)
✅ District-wise aggregation
✅ Complete API documentation
✅ Production-ready Docker config
✅ Deployment guide
```

---

## 📝 Phase 2-3 Features (Future)

এই milestones complete হলে পরে যোগ হবে:
- 🌱 Survival reports & growth updates
- 🏆 Leaderboard & rewards
- 🌍 Carbon calculation
- 📡 NDVI satellite integration
- 🎨 NFT certificates
- 📊 Advanced analytics

---

## 🔧 Environment Variables (.env)

```bash
# Server
SERVER_PORT=8080

# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=mytree
DB_USERNAME=postgres
DB_PASSWORD=your_password

# Firebase
FIREBASE_PROJECT_ID=your-project-id
FIREBASE_CREDENTIALS_PATH=firebase/firebase-service-account.json

# Gemini AI
GEMINI_API_KEY=your_gemini_api_key

# Storage
STORAGE_BUCKET=your-storage-bucket

# App
APP_BASE_URL=https://mytree.space
```

---

## ✅ Senior Backend Checklist

প্রতিটি milestone এ ensure করুন:

| Check | Description | Status |
|-------|-------------|--------|
| 🔍 Request Tracing | X-Request-ID for distributed tracing | ✅ M2 |
| 📝 Structured Logging | MDC context (userId, requestId) | ✅ M2 |
| 🛡️ Security Headers | OWASP compliant headers | ✅ M2 |
| ⚡ Idempotency | Submission retry তে duplicate না হয় | 🔴 M4 |
| 🚦 Rate Limiting | @RateLimit annotation, 429 response | ✅ M2 |
| 🔒 Upload Security | File type/size validation | 🔴 M3 |
| 🔄 Async Retry | Gemini failure তে retry + DLQ | 🔴 M5 |
| 📝 Audit Log | Admin actions logged | ✅ M2 (JPA Auditing) |
| 🔐 Privacy | Public response এ phone/exact GPS leak না হয় | 🔴 M4 |
| 📇 Indexing | planted_at, verification_status, geo | 🔴 M4 |
| 🧪 Unit Tests | Service layer tests | ✅ M2 |
| 🧪 Integration Tests | Controller + MockMvc tests | ✅ M2 |
| 🐳 Docker | Multi-stage Dockerfile + Compose | ✅ M2 |
| 📊 Error Codes | Centralized ErrorCode enum | ✅ M2 |

---

## 📅 Timeline

| Milestone | Duration | Target Date |
|-----------|----------|-------------|
| M1 | Week 1 | _________ |
| M2 | Week 2 | _________ |
| M3 | Week 3 | _________ |
| M4 | Week 4 | _________ |
| M5 | Week 5 | _________ |
| M6 | Week 6 | _________ |

---

## 🎉 Client Demo Checklist

প্রতিটি milestone শেষে client demo:

- [ ] সব endpoints Postman এ test করা
- [ ] Error responses proper format এ
- [ ] Success responses documented
- [ ] Known issues listed
- [ ] Next milestone preview
