# 🚀 MyTree Development Flow Guide

> এই guide টি follow করলে আপনি সহজে milestone-based development করতে পারবেন

---

## 📋 প্রতিদিনের Development Routine

### 1. শুরুতে (প্রতিদিন)
```
আজকে কোন milestone এ কাজ করব?
```
Agent `PROJECT_PLAN.md` চেক করে current milestone এর tasks দেখাবে।

### 2. Task শুরু করার আগে
```
T1.1 task শুরু কর
```
Agent:
- Task understand করবে
- Required files তৈরি করবে
- Code লিখবে
- Comments বাংলায়/ইংরেজিতে দেবে

### 3. Task শেষে
```
T1.1 complete করে PROJECT_PLAN update কর
```
Agent task checkbox ✅ mark করবে।

---

## 💬 Useful Prompts (Copy-Paste Ready)

### Milestone Management
```
# Milestone status দেখতে
Milestone 1 এর progress দাও

# নতুন milestone শুরু করতে
Milestone 2 শুরু কর

# Milestone review
Milestone 1 সব কাজ হয়েছে কিনা check কর
```

### Coding Tasks
```
# Entity তৈরি
UserEntity তৈরি কর JPA annotation সহ

# Repository তৈরি
UserRepository তৈরি কর

# Service তৈরি
UserService তৈরি কর CRUD operations সহ

# Controller তৈরি
UserController তৈরি কর REST endpoints সহ

# Migration তৈরি
V2__users_table.sql migration তৈরি কর
```

### Testing & Documentation
```
# Postman update
Postman collection এ User endpoints add কর

# API test
User registration endpoint test কর

# Documentation update
API_DOCS.md এ User endpoints add কর
```

### Docker & Database
```
# Docker শুরু
PostgreSQL Docker container start কর

# Migration run
Flyway migration run কর

# Database check
Database tables দেখাও

# Redis start
Redis Docker container start কর
```

### Testing
```
# Unit tests run
Unit tests run কর

# Integration tests
Integration tests run কর UserController এর

# All tests
সব tests run কর

# Test coverage check
Test coverage report দাও
```

### Infrastructure
```
# Request tracing check
Request ID ঠিকমত কাজ করছে কিনা test কর

# Rate limiting test
Rate limiting test কর

# Security headers check
Response headers দেখাও
```

---

## 🎯 Milestone-wise Prompts

### Milestone 1: Foundation
```
Spring Boot project initialize কর Gradle দিয়ে
Package structure তৈরি কর
Docker compose file তৈরি কর PostgreSQL এর জন্য
Flyway setup কর
SecurityConfig তৈরি কর
GlobalExceptionHandler তৈরি কর
Health check endpoint বানাও
```

### Milestone 2: Auth + Users
```
Firebase Admin SDK integrate কর
FirebaseTokenService তৈরি কর
FirebaseAuthFilter তৈরি কর
V2__users_table.sql migration তৈরি কর
UserEntity + Repository + Service তৈরি কর
GET /api/me endpoint বানাও
PATCH /api/me endpoint বানাও
RBAC implement কর (ADMIN, VENDOR, FIELD_WORKER, PUBLIC)
Unit tests লিখ UserService এর জন্য
Integration tests লিখ UserController এর জন্য
```

### Milestone 3: QR Generation
```
VendorEntity তৈরি কর
V4__vendors_qr_tables.sql migration তৈরি কর
QrRecordEntity + QrRecordPlantEntity তৈরি কর
QrService তৈরি কর single/batch QR এর জন্য
QrPngService তৈরি কর QR image generate করতে
POST /api/vendor/qr/single endpoint বানাও
POST /api/vendor/qr/batch endpoint বানাও
GET /api/qr/{recordId} endpoint বানাও (public)
```

### Milestone 4: Planting ✅ COMPLETE
```
V6__tree_plantings_table.sql migration তৈরি কর ✅
TreePlantingEntity + StringListConverter তৈরি কর ✅
TreePlantingRepository তৈরি কর ✅
TreePlantingService তৈরি কর validation সহ ✅
PrivacyUtil তৈরি কর (exact vs masked coordinates) ✅
DistrictUtil তৈরি কর (64 districts) ✅
SubmitPlantingRequest + TreePlantingResponse DTO তৈরি কর ✅
POST /api/plantings endpoint বানাও ✅
GET /api/plantings/{id} endpoint বানাও privacy rules সহ ✅
GET /api/plantings/my endpoint বানাও ✅
Idempotency implement কর requestId দিয়ে ✅
GPS validation কর (Bangladesh bounds: 20.5-26.6 lat, 88.0-92.7 lng) ✅
Admin verification endpoints বানাও ✅
```

### Milestone 5: Verification (Partial - Admin Endpoints Complete)
```
V6__tree_plantings_table.sql migration এ verification fields included ✅
AiVerification fields TreePlantingEntity এ included ✅
AdminReview fields TreePlantingEntity এ included ✅
JobEntity তৈরি কর async queue এর জন্য - Deferred
GeminiClient তৈরি কর API integration এ - Next
VerificationService তৈরি কর threshold সহ (70/40) - Next
AiVerificationWorker তৈরি কর @Async এ - Next
GET /api/admin/verifications/flagged endpoint বানাও ✅
POST /api/admin/verifications/{id}/approve endpoint বানাও ✅
POST /api/admin/verifications/{id}/reject endpoint বানাও ✅
Audit logging add কর admin actions এ ✅
```

### Milestone 6: Map + Stats
```
MapQueryService তৈরি কর bbox + pagination সহ
GET /api/map/trees endpoint বানাও
StatsService তৈরি কর counters এর জন্য
GET /api/stats/home endpoint বানাও
GET /api/stats/districts endpoint বানাও
Swagger/OpenAPI documentation generate কর
Final Postman collection export কর
Docker production config তৈরি কর
Deployment guide লিখ
```

---

## ✅ Client Demo Checklist

প্রতিটি milestone শেষে এগুলো করুন:

### Postman Test
```
Postman এ সব endpoints test কর এই milestone এর
```

### Error Response Check
```
Error responses সব ঠিক আছে কিনা check কর (ErrorCode enum use হচ্ছে কিনা)
```

### Documentation
```
API_DOCS.md update হয়েছে কিনা verify কর
ARCHITECTURE.md update হয়েছে কিনা verify কর
```

### Tests
```
Unit tests pass হচ্ছে কিনা check কর
Integration tests pass হচ্ছে কিনা check কর
```

### Demo Preparation
```
Client demo এর জন্য summary দাও এই milestone এর
```

---

## 🔧 Troubleshooting

### Database Connection Error
```
Docker container running আছে কিনা check কর
```

### Firebase Token Error
```
Firebase service account file সঠিক path এ আছে কিনা check কর
```

### Build Error
```
Gradle/Maven build errors দেখাও এবং fix কর
```

---

## 📚 Reference Files

| File | Purpose |
|------|---------|
| `docs/PROJECT_PLAN.md` | Milestone tracker, task checklist |
| `docs/API_DOCS.md` | API documentation |
| `docs/ARCHITECTURE.md` | System architecture reference |
| `docs/DEVELOPMENT_FLOW.md` | This file - developer guide |
| `docs/postman/MyTree_API.postman_collection.json` | Postman collection |
| `.github/copilot/agents/backend-dev.agent.md` | Copilot agent instructions (coding standards, workflow) |

---

## 🎉 Success Indicators

প্রতিটি milestone শেষে যা ensure করবেন:

✅ সব planned endpoints working  
✅ Postman collection updated  
✅ API documentation updated  
✅ PROJECT_PLAN.md tasks checked  
✅ No hardcoded credentials  
✅ Error handling in place  
✅ Privacy rules followed (GPS, phone)
