# 🌳 MyTree Backend Development Plan

> **প্রজেক্ট:** MyTree - QR + GPS + Photo + AI Verification দিয়ে গাছ লাগানোর verifiable record তৈরি  
> **Platform:** React Native App (iOS/Android) + Separate Backend  
> **Tech Stack:** Java Spring Boot + PostgreSQL + Firebase Auth + Gemini AI + Hyperledger Fabric

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    React Native App                              │
│  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐        │
│  │ Local SQLite  │  │ Offline Queue │  │ Sync Manager  │        │
│  │ (WatermelonDB)│  │ (Pending Ops) │  │ (Background)  │        │
│  └───────────────┘  └───────────────┘  └───────────────┘        │
└─────────────────────────────────────────────────────────────────┘
                              │ REST API (Online)
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Spring Boot Backend                           │
│  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐        │
│  │ Auth Service  │  │ Sync Service  │  │ Blockchain    │        │
│  │ (Firebase)    │  │ (Delta Sync)  │  │ Service       │        │
│  └───────────────┘  └───────────────┘  └───────────────┘        │
│                              │                  │                │
│  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐        │
│  │ PostgreSQL    │  │ Redis Cache   │  │ Hyperledger   │        │
│  │ (Primary DB)  │  │ (Rate Limit)  │  │ Fabric        │        │
│  └───────────────┘  └───────────────┘  └───────────────┘        │
└─────────────────────────────────────────────────────────────────┘
```

### Key Features
- **Offline-First:** App works without internet, syncs when online
- **Delta Sync:** Only sync changed records (lastSyncAt timestamp)
- **Private Blockchain:** Hyperledger Fabric for NFT certificates
- **Conflict Resolution:** Server-wins strategy with conflict logging

---

## 📊 Overall Progress

| Milestone | Description | Status | Completion |
|-----------|-------------|--------|------------|
| M1 (Week 1) | Foundation & Project Setup | ✅ Complete | 100% |
| M2 (Week 2) | Firebase Auth + RBAC + Users | ✅ Complete | 100% |
| M3 (Week 3) | QR Generation + Vendor Photos | ✅ Complete | 100% |
| M4 (Week 4) | Planting Submission Flow | ✅ Complete | 100% |
| M5 (Week 5) | Gemini AI Verification + Admin Review | ✅ Complete | 100% |
| M6 (Week 6) | Map + Stats + Dashboard | ✅ Complete | 100% |
| M7 (Week 7) | Offline Sync APIs | 🔴 Not Started | 0% |
| M8 (Week 8) | Hyperledger Fabric + NFT | 🔴 Not Started | 0% |

**Current Milestone:** M6  
**Last Updated:** April 23, 2026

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
- [x] **T3.1** VendorEntity + VendorRepository
- [x] **T3.2** V4__vendors_qr_tables.sql migration
- [x] **T3.3** QrRecordEntity (SINGLE/BATCH type)
- [x] **T3.4** QrRecordPlantEntity (batch items)
- [x] **T3.5** VendorPhotoEntity
- [x] **T3.6** QrService (single/batch creation)
- [x] **T3.7** QrPngService (QR PNG generation via ZXing)
- [ ] **T3.8** StorageService (Firebase Storage/S3) - Deferred
- [x] **T3.9** `POST /api/vendor/qr/single` endpoint
- [x] **T3.10** `POST /api/vendor/qr/batch` endpoint
- [ ] **T3.11** `POST /api/vendor/photos` endpoint - Deferred
- [x] **T3.12** `GET /api/qr/{recordId}` (public scan fetch)
- [x] **T3.13** Categories & Sizes enums (6 categories, 3 sizes)
- [x] **T3.14** Update Postman collection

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
| GET | /api/vendor/qr/my | Get my QR records (paginated) | ✅ | VENDOR, ADMIN |
| DELETE | /api/vendor/qr/{recordId} | Deactivate QR | ✅ | VENDOR, ADMIN |
| GET | /api/qr/{recordId} | Get QR info (public scan) | ❌ | PUBLIC |
| GET | /api/qr/{recordId}/png | Download QR PNG image | ❌ | PUBLIC |
| GET | /api/qr/{recordId}/details | Get detailed QR info | ✅ | Any |

### QR Data Format
```
{baseUrl}/api/qr/{recordId}
```

### Deliverables
```
✅ Single QR generation with reference photos
✅ Batch QR with multiple plant items
✅ QR PNG download via ZXing
✅ Paginated vendor QR list
✅ QR deactivation
✅ Public scan endpoint
✅ Postman collection updated
```

---

## 🎯 Milestone 4: Planting Submission Flow (Week 4)
**Target:** QR scan → GPS + form + photos → submission → map pin

### Tasks
- [x] **T4.1** V6__tree_plantings_table.sql migration
- [x] **T4.2** TreePlantingEntity
- [x] **T4.3** StringListConverter (JSONB for photo URLs)
- [x] **T4.4** TreePlantingService (validation + submission)
- [x] **T4.5** PrivacyUtil (exact vs masked coordinates)
- [x] **T4.6** `POST /api/plantings` (submit planting)
- [x] **T4.7** `GET /api/plantings/{id}` (tree profile)
- [x] **T4.8** Photo URLs during submission (JSONB array)
- [x] **T4.9** GPS validation (lat/lng bounds check)
- [x] **T4.10** District derivation (DistrictUtil - 64 districts)
- [x] **T4.11** Idempotency (requestId for duplicate prevention)
- [x] **T4.12** Response with map coordinates
- [x] **T4.13** Admin verification endpoints (approve/reject/flagged)

### Database Tables (M4)
```sql
-- tree_plantings (V6__tree_plantings_table.sql)
tree_plantings (
  id UUID PRIMARY KEY,
  qr_record_id UUID REFERENCES qr_records,
  qr_record_plant_id UUID REFERENCES qr_record_plants, -- nullable for single
  planted_by_user_id UUID REFERENCES users,
  planted_at TIMESTAMP NOT NULL, -- BD timezone
  latitude DECIMAL(10,8) NOT NULL,
  longitude DECIMAL(11,8) NOT NULL,
  photo_urls JSONB DEFAULT '[]', -- stored as JSON array
  verification_status VARCHAR DEFAULT 'PENDING', -- PENDING/VERIFIED/FLAGGED/REJECTED
  ai_similarity_score DECIMAL(5,2),
  ai_justification TEXT,
  ai_model VARCHAR(50),
  ai_verified_at TIMESTAMP,
  reviewed_by_user_id UUID REFERENCES users,
  reviewed_at TIMESTAMP,
  review_notes TEXT,
  notes TEXT,
  request_id VARCHAR UNIQUE, -- idempotency
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
```

### API Endpoints (M4)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| POST | /api/plantings | Submit tree planting | ✅ | FIELD_WORKER, VENDOR, ADMIN |
| GET | /api/plantings/{id} | Get tree profile | ⚡ | ALL (privacy rules) |
| GET | /api/plantings/my | Get my planted trees | ✅ | ALL |
| POST | /api/admin/verifications/{id}/approve | Approve flagged planting | ✅ | ADMIN |
| POST | /api/admin/verifications/{id}/reject | Reject flagged planting | ✅ | ADMIN |
| GET | /api/admin/verifications/flagged | Get flagged plantings | ✅ | ADMIN |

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
✅ Planting submission with photo URLs (JSONB)
✅ GPS capture and validation (Bangladesh bounds)
✅ Privacy-based response (blurred vs exact coordinates)
✅ Duplicate prevention with requestId
✅ Map pin coordinates in response
✅ District auto-detection from GPS (64 districts)
✅ AI verification status tracking
✅ Admin manual review workflow (approve/reject)
✅ Paginated list of user's planted trees
```

---

## 🎯 Milestone 5: Gemini AI Verification + Admin Review (Week 5)
**Target:** Async AI verification, threshold-based flagging, manual review endpoints

### Tasks
- [x] **T5.1** V6__tree_plantings_table.sql migration (verification fields included)
- [x] **T5.2** AiVerificationEntity (fields in TreePlantingEntity)
- [x] **T5.3** AdminReviewEntity (fields in TreePlantingEntity)
- [x] **T5.4** AsyncConfig + AiVerificationWorker (@Async job runner)
- [x] **T5.5** GeminiClient (API integration)
- [x] **T5.6** VerificationService
- [x] **T5.7** VerificationPolicy (thresholds: 70/40) via @Value
- [x] **T5.8** AiVerificationWorker (@Async job runner)
- [x] **T5.9** Auto-trigger verification on planting submission
- [x] **T5.10** `GET /api/admin/verifications/flagged` (queue list)
- [x] **T5.11** `POST /api/admin/verifications/{id}/approve`
- [x] **T5.12** `POST /api/admin/verifications/{id}/reject`
- [x] **T5.13** Audit logging for admin actions
- [ ] **T5.14** Retry policy for Gemini failures - Future
- [ ] **T5.15** Update Postman collection - Future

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
- [x] **T6.1** MapService (bbox + pagination)
- [x] **T6.2** MapTreeDto (lightweight map display DTO)
- [x] **T6.3** `GET /api/map/trees` endpoint (bbox filter + category)
- [x] **T6.4** StatsService (counters + Redis caching)
- [x] **T6.5** HomeStats, DistrictStat, CategoryStat DTOs
- [x] **T6.6** `GET /api/stats/home` endpoint
- [x] **T6.7** District aggregation via DistrictUtil
- [x] **T6.8** `GET /api/stats/districts` endpoint
- [x] **T6.9** `GET /api/stats/categories` endpoint
- [ ] **T6.10** Final API documentation (OpenAPI/Swagger) - Future
- [ ] **T6.11** Complete Postman collection export - Future
- [ ] **T6.12** Docker production config - Future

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

## 🎯 Milestone 7: Offline Sync APIs (Week 7)
**Target:** Delta sync endpoints for React Native app offline support

### Tasks
- [ ] **T7.1** SyncMetadata table (user sync tracking)
- [ ] **T7.2** V7__sync_tables.sql migration
- [ ] **T7.3** SyncService (delta calculation)
- [ ] **T7.4** ConflictResolver (server-wins strategy)
- [ ] **T7.5** `POST /api/sync/pull` (get server changes)
- [ ] **T7.6** `POST /api/sync/push` (upload local changes)
- [ ] **T7.7** `GET /api/sync/status` (sync health check)
- [ ] **T7.8** Batch operations support
- [ ] **T7.9** Conflict logging for debugging
- [ ] **T7.10** Update Postman collection

### Database Tables (M7)
```sql
-- sync_metadata (per user sync tracking)
sync_metadata (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users,
  entity_type VARCHAR NOT NULL, -- USER, PLANTING, QR_RECORD
  last_sync_at TIMESTAMP NOT NULL,
  sync_version BIGINT DEFAULT 0,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)

-- sync_conflicts (conflict log)
sync_conflicts (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users,
  entity_type VARCHAR NOT NULL,
  entity_id UUID NOT NULL,
  client_data JSONB,
  server_data JSONB,
  resolution VARCHAR, -- SERVER_WINS, CLIENT_WINS, MERGED
  resolved_at TIMESTAMP,
  created_at TIMESTAMP
)
```

### API Endpoints (M7)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| POST | /api/sync/pull | Get changes since lastSyncAt | ✅ | ALL |
| POST | /api/sync/push | Upload local changes | ✅ | ALL |
| GET | /api/sync/status | Get sync status | ✅ | ALL |

### Sync Pull Request
```json
{
  "lastSyncAt": "2026-04-15T10:00:00Z",
  "entities": ["USER", "PLANTING", "QR_RECORD"]
}
```

### Sync Pull Response
```json
{
  "success": true,
  "data": {
    "serverTime": "2026-04-17T12:00:00Z",
    "changes": {
      "users": [{"id": "...", "_action": "UPDATE", ...}],
      "plantings": [{"id": "...", "_action": "CREATE", ...}],
      "qrRecords": []
    },
    "hasMore": false
  }
}
```

### Deliverables
```
✅ Delta sync based on lastSyncAt timestamp
✅ Batch push/pull support
✅ Conflict detection and logging
✅ Server-wins resolution strategy
✅ Pagination for large sync payloads
```

---

## 🎯 Milestone 8: Hyperledger Fabric + NFT (Week 8)
**Target:** Private blockchain integration for tree planting certificates

### Tasks
- [ ] **T8.1** Hyperledger Fabric network setup (Docker)
- [ ] **T8.2** Chaincode development (TreePlantingContract)
- [ ] **T8.3** FabricGatewayService (Java SDK integration)
- [ ] **T8.4** CertificateService (NFT minting on verification)
- [ ] **T8.5** `POST /api/certificates/mint` (mint NFT)
- [ ] **T8.6** `GET /api/certificates/{id}` (get certificate)
- [ ] **T8.7** `GET /api/certificates/verify/{hash}` (verify on-chain)
- [ ] **T8.8** Certificate PDF generation
- [ ] **T8.9** QR code linking to blockchain record
- [ ] **T8.10** Update Postman collection

### Hyperledger Fabric Setup
```yaml
# Network: mytree-network
# Organizations: MyTreeOrg, ValidatorOrg
# Channel: mytree-channel
# Chaincode: tree-planting-contract

# Chaincode Functions:
- CreateTreeRecord(plantingId, planter, location, timestamp)
- VerifyTreeRecord(plantingId, verifier, score)
- MintCertificate(plantingId, certificateData)
- GetTreeRecord(plantingId)
- GetCertificate(certificateId)
- QueryByPlanter(planterId)
```

### Database Tables (M8)
```sql
-- certificates (NFT metadata)
certificates (
  id UUID PRIMARY KEY,
  tree_planting_id UUID UNIQUE REFERENCES tree_plantings,
  blockchain_tx_id VARCHAR UNIQUE,
  certificate_hash VARCHAR UNIQUE,
  minted_at TIMESTAMP,
  pdf_url VARCHAR,
  metadata JSONB,
  created_at TIMESTAMP
)
```

### API Endpoints (M8)
| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| POST | /api/certificates/mint | Mint NFT for verified tree | ✅ | SYSTEM |
| GET | /api/certificates/{id} | Get certificate details | ⚡ | ALL |
| GET | /api/certificates/verify/{hash} | Verify on blockchain | ❌ | PUBLIC |
| GET | /api/me/certificates | Get my certificates | ✅ | ALL |

### Certificate Response
```json
{
  "success": true,
  "data": {
    "id": "cert-uuid",
    "treePlantingId": "planting-uuid",
    "blockchainTxId": "0x...",
    "certificateHash": "sha256:...",
    "verificationUrl": "https://mytree.space/verify/sha256:...",
    "pdfUrl": "https://storage.mytree.space/certs/cert-uuid.pdf",
    "mintedAt": "2026-04-15T12:00:00Z",
    "tree": {
      "name": "Mango Tree",
      "location": "Dhaka, Bangladesh",
      "plantedAt": "2026-04-15T09:30:00Z"
    },
    "planter": {
      "name": "John Doe"
    }
  }
}
```

### Deliverables
```
✅ Hyperledger Fabric network running in Docker
✅ Tree planting chaincode deployed
✅ Automatic NFT minting on VERIFIED status
✅ Certificate PDF generation
✅ Public verification endpoint
✅ Blockchain explorer integration (optional)
```

---

## 📝 Phase 2-3 Features (Future)

এই milestones complete হলে পরে যোগ হবে:
- 🌱 Survival reports & growth updates
- 🏆 Leaderboard & rewards
- 🌍 Carbon calculation
- 📡 NDVI satellite integration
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

# Hyperledger Fabric
FABRIC_NETWORK_PATH=/path/to/fabric-network
FABRIC_CHANNEL_NAME=mytree-channel
FABRIC_CHAINCODE_NAME=tree-planting-contract
FABRIC_MSP_ID=MyTreeOrgMSP
FABRIC_WALLET_PATH=/path/to/wallet
FABRIC_CONNECTION_PROFILE=/path/to/connection-profile.json
```

---

## ✅ Senior Backend Checklist

প্রতিটি milestone এ ensure করুন:

| Check | Description | Status |
|-------|-------------|--------|
| 🔍 Request Tracing | X-Request-ID for distributed tracing | ✅ M2 |
| 📝 Structured Logging | MDC context (userId, requestId) | ✅ M2 |
| 🛡️ Security Headers | OWASP compliant headers | ✅ M2 |
| ⚡ Idempotency | Submission retry তে duplicate না হয় | ✅ M4 |
| 🚦 Rate Limiting | @RateLimit annotation, 429 response | ✅ M2 |
| 🔒 Upload Security | File type/size validation | 🔴 M3 |
| 🔄 Async Retry | Gemini failure তে retry + DLQ | 🔴 M5 |
| 📝 Audit Log | Admin actions logged | ✅ M2 (JPA Auditing) |
| 🔐 Privacy | Public response এ phone/exact GPS leak না হয় | ✅ M4 |
| 📇 Indexing | planted_at, verification_status, geo | ✅ M4 |
| 🧪 Unit Tests | Service layer tests | ✅ M2 |
| 🧪 Integration Tests | Controller + MockMvc tests | ✅ M2 |
| 🐳 Docker | Multi-stage Dockerfile + Compose | ✅ M2 |
| 📊 Error Codes | Centralized ErrorCode enum | ✅ M2 |
| 📱 Offline Sync | Delta sync for React Native | 🔴 M7 |
| ⛓️ Blockchain | Hyperledger Fabric integration | 🔴 M8 |
| 🎫 NFT Certs | Certificate minting on verification | 🔴 M8 |

---

## 📅 Timeline

| Milestone | Duration | Target Date |
|-----------|----------|-------------|
| M1 | Week 1 | _________ |
| M2 | Week 2 | _________ |
| M3 | Week 3 | _________ |
| M7 | Week 7 | _________ |
| M8 | Week 8 | _________ |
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
