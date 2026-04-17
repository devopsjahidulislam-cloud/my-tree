# 🌳 MyTree API Documentation

> **Base URL:** `http://localhost:8080/api` (Development)  
> **Production:** `https://api.mytree.space/api`

---

## 📋 Table of Contents

1. [Request/Response Format](#requestresponse-format)
2. [Authentication](#authentication)
3. [User Endpoints](#user-endpoints)
4. [Vendor/QR Endpoints](#vendorqr-endpoints)
5. [Planting Endpoints](#planting-endpoints)
6. [Verification Endpoints (Admin)](#verification-endpoints-admin)
7. [Map Endpoints](#map-endpoints)
8. [Stats Endpoints](#stats-endpoints)
9. [Error Responses](#error-responses)

---

## 📡 Request/Response Format

### Request Headers

| Header | Required | Description |
|--------|----------|-------------|
| `Authorization` | For protected endpoints | `Bearer <firebase_id_token>` |
| `Content-Type` | For POST/PATCH | `application/json` |
| `X-Request-ID` | Optional | Client-provided correlation ID |

### Response Headers

All responses include these headers:

| Header | Description |
|--------|-------------|
| `X-Request-ID` | Correlation ID for tracing |
| `X-RateLimit-Limit` | Max requests allowed |
| `X-RateLimit-Remaining` | Remaining requests |
| `X-RateLimit-Reset` | Seconds until reset |
| `X-Content-Type-Options` | nosniff |
| `X-Frame-Options` | DENY |

### Standard Response Format

**Success Response:**
```json
{
  "success": true,
  "data": { ... },
  "timestamp": "2026-04-17T20:00:00Z"
}
```

**Error Response:**
```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable message",
    "details": { ... }
  },
  "timestamp": "2026-04-17T20:00:00Z"
}
```

---

## 🔐 Authentication

### Method: Firebase Phone OTP

**Flow:**
1. Client → Firebase Auth SDK → Phone OTP verify
2. Client receives Firebase ID Token
3. Client sends ID Token in `Authorization` header
4. Backend verifies token and maps to local user

**Header Format:**
```
Authorization: Bearer <firebase_id_token>
```

### Mock Authentication (Development Only)

When `FIREBASE_ENABLED=false`, use mock tokens:

```
Authorization: Bearer mock-token-{any-user-id}
```

Example:
```bash
curl -H "Authorization: Bearer mock-token-test-user-001" \
     http://localhost:8080/api/me
```

---

## 👤 User Endpoints

### GET /api/me
**Description:** Get current logged in user profile

**Auth Required:** ✅ Yes  
**Rate Limit:** 100 req/min

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "John Doe",
    "phoneE164": "+8801712345678",
    "email": "john@example.com",
    "role": "FIELD_WORKER",
    "avatarUrl": "https://storage.mytree.space/avatars/...",
    "createdAt": "2026-04-15T10:30:00Z"
  }
}
```

---

### PATCH /api/me
**Description:** Update current user profile

**Auth Required:** ✅ Yes  
**Rate Limit:** 30 req/min

**Request Body:**
```json
{
  "name": "Updated Name",
  "avatarUrl": "https://..."
}
```

**Validation Rules:**
- `name`: 1-255 characters
- `avatarUrl`: Valid URL format (http/https)

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "Updated Name",
    "phoneE164": "+8801712345678",
    "role": "FIELD_WORKER",
    "avatarUrl": "https://...",
    "updatedAt": "2026-04-15T11:00:00Z"
  }
}
```

---

### GET /api/me/role
**Description:** Get current user's role

**Auth Required:** ✅ Yes

**Response (200):**
```json
{
  "success": true,
  "data": "PUBLIC"
}
```

**Possible Roles:** `ADMIN`, `VENDOR`, `FIELD_WORKER`, `PUBLIC`

---

## 🏷️ Vendor/QR Endpoints

### POST /api/vendor/qr/single
**Description:** Create a single QR code for one plant

**Auth Required:** ✅ Yes  
**Roles:** VENDOR, ADMIN  
**Rate Limit:** 30 req/min

**Request Body:**
```json
{
  "plantName": "Mango Tree",
  "category": "FRUIT", 
  "size": "MEDIUM",
  "referencePhotos": [
    "https://storage.mytree.space/vendor-photos/abc123.jpg"
  ]
}
```

**Categories:** `FRUIT`, `TIMBER`, `MEDICINAL`, `ORNAMENTAL`, `SHADE`, `OTHER`  
**Sizes:** `SMALL`, `MEDIUM`, `LARGE`

**Response (201):**
```json
{
  "success": true,
  "data": {
    "recordId": "uuid",
    "type": "SINGLE",
    "qrUrl": "mytree.space/scan?recordId=uuid",
    "qrPngUrl": "https://storage.mytree.space/qr/uuid.png",
    "plant": {
      "name": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM",
      "photos": ["..."]
    },
    "createdAt": "2026-04-15T10:00:00Z"
  }
}
```

---

### POST /api/vendor/qr/batch
**Description:** Create batch QR code with multiple plant items

**Auth Required:** ✅ Yes  
**Roles:** VENDOR, ADMIN

**Request Body:**
```json
{
  "batchName": "Spring Planting Batch",
  "plants": [
    {
      "plantName": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM",
      "referencePhotos": ["https://..."]
    },
    {
      "plantName": "Neem Tree",
      "category": "MEDICINAL",
      "size": "LARGE",
      "referencePhotos": ["https://..."]
    }
  ]
}
```

**Response (201):**
```json
{
  "success": true,
  "data": {
    "recordId": "uuid",
    "type": "BATCH",
    "qrUrl": "mytree.space/scan?recordId=uuid",
    "qrPngUrl": "https://storage.mytree.space/qr/uuid.png",
    "batchName": "Spring Planting Batch",
    "plantCount": 2,
    "plants": [
      {
        "id": "plant-uuid-1",
        "name": "Mango Tree",
        "category": "FRUIT",
        "size": "MEDIUM"
      },
      {
        "id": "plant-uuid-2",
        "name": "Neem Tree",
        "category": "MEDICINAL",
        "size": "LARGE"
      }
    ],
    "createdAt": "2026-04-15T10:00:00Z"
  }
}
```

---

### GET /api/qr/{recordId}
**Description:** Get QR record info (used when scanning)

**Auth Required:** ❌ No (Public)

**Path Parameters:**
- `recordId` (UUID) - The QR record ID

**Response (200) - Single QR:**
```json
{
  "success": true,
  "data": {
    "recordId": "uuid",
    "type": "SINGLE",
    "status": "ACTIVE",
    "plant": {
      "id": "plant-uuid",
      "name": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM",
      "referencePhotos": [
        {
          "url": "https://...",
          "thumbnailUrl": "https://..."
        }
      ]
    }
  }
}
```

**Response (200) - Batch QR:**
```json
{
  "success": true,
  "data": {
    "recordId": "uuid",
    "type": "BATCH",
    "status": "ACTIVE",
    "batchName": "Spring Planting Batch",
    "plants": [
      {
        "id": "plant-uuid-1",
        "name": "Mango Tree",
        "category": "FRUIT",
        "size": "MEDIUM",
        "referencePhotos": [...]
      },
      {
        "id": "plant-uuid-2",
        "name": "Neem Tree",
        "category": "MEDICINAL",
        "size": "LARGE",
        "referencePhotos": [...]
      }
    ]
  }
}
```

---

## 🌱 Planting Endpoints

### POST /api/plantings
**Description:** Submit a tree planting record

**Auth Required:** ✅ Yes  
**Roles:** FIELD_WORKER, VENDOR

**Request Body:**
```json
{
  "qrRecordId": "uuid",
  "qrRecordPlantId": "plant-uuid",  // Required for BATCH, null for SINGLE
  "lat": 23.8103,
  "lng": 90.4125,
  "plantedAt": "2026-04-15T09:30:00Z",
  "photos": [
    "https://storage.mytree.space/planting-photos/abc.jpg",
    "https://storage.mytree.space/planting-photos/def.jpg"
  ],
  "requestId": "client-generated-uuid"  // For idempotency
}
```

**Response (201):**
```json
{
  "success": true,
  "data": {
    "treePlantingId": "uuid",
    "verificationStatus": "PENDING",
    "location": {
      "lat": 23.8103,
      "lng": 90.4125,
      "district": "Dhaka"
    },
    "mapUrl": "https://mytree.space/map?tree=uuid",
    "message": "Tree planting submitted successfully. Verification in progress."
  }
}
```

---

### GET /api/plantings/{id}
**Description:** Get tree planting profile (privacy rules apply)

**Auth Required:** ⚡ Optional (affects response)

**Path Parameters:**
- `id` (UUID) - Tree planting ID

**Response (200) - Public (not logged in):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "plant": {
      "name": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM"
    },
    "location": {
      "district": "Dhaka",
      "approximate": true
      // No exact lat/lng for privacy
    },
    "verificationStatus": "VERIFIED",
    "plantedAt": "2026-04-15T09:30:00Z",
    "photos": [
      {
        "url": "https://...",
        "thumbnailUrl": "https://..."
      }
    ],
    "aiVerification": {
      "similarityScore": 85,
      "verifiedAt": "2026-04-15T10:00:00Z"
    }
  }
}
```

**Response (200) - Logged in user (verified tree):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "plant": {
      "name": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM"
    },
    "location": {
      "lat": 23.8103,
      "lng": 90.4125,
      "district": "Dhaka",
      "approximate": false
    },
    "verificationStatus": "VERIFIED",
    "plantedAt": "2026-04-15T09:30:00Z",
    "planter": {
      "id": "user-uuid",
      "name": "John Doe"
      // No phone for privacy
    },
    "photos": [...],
    "aiVerification": {...}
  }
}
```

---

## ⚠️ Verification Endpoints (Admin)

### GET /api/admin/verifications/flagged
**Description:** Get list of flagged plantings for manual review

**Auth Required:** ✅ Yes  
**Roles:** ADMIN only

**Query Parameters:**
- `page` (int, default: 0)
- `size` (int, default: 20)
- `sortBy` (string, default: "createdAt")
- `sortDir` (string, default: "desc")

**Response (200):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "treePlantingId": "uuid",
        "plant": {
          "name": "Mango Tree",
          "category": "FRUIT"
        },
        "planter": {
          "id": "user-uuid",
          "name": "John Doe",
          "phone": "+8801712345678"
        },
        "location": {
          "lat": 23.8103,
          "lng": 90.4125,
          "district": "Dhaka"
        },
        "plantedAt": "2026-04-15T09:30:00Z",
        "submittedPhotos": [...],
        "vendorReferencePhotos": [...],
        "aiVerification": {
          "similarityScore": 55,
          "justification": "Partial match. Leaf shape similar but different angle."
        },
        "createdAt": "2026-04-15T09:31:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 45,
    "totalPages": 3
  }
}
```

---

### POST /api/admin/verifications/{id}/approve
**Description:** Approve a flagged planting

**Auth Required:** ✅ Yes  
**Roles:** ADMIN only

**Path Parameters:**
- `id` (UUID) - Tree planting ID

**Request Body:**
```json
{
  "notes": "Verified manually. Photos match despite angle difference."
}
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "treePlantingId": "uuid",
    "newStatus": "VERIFIED",
    "reviewedBy": "admin-user-id",
    "reviewedAt": "2026-04-15T11:00:00Z",
    "notes": "Verified manually. Photos match despite angle difference."
  }
}
```

---

### POST /api/admin/verifications/{id}/reject
**Description:** Reject a flagged planting

**Auth Required:** ✅ Yes  
**Roles:** ADMIN only

**Path Parameters:**
- `id` (UUID) - Tree planting ID

**Request Body:**
```json
{
  "notes": "Photos do not match. Different plant species."
}
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "treePlantingId": "uuid",
    "newStatus": "REJECTED",
    "reviewedBy": "admin-user-id",
    "reviewedAt": "2026-04-15T11:00:00Z",
    "notes": "Photos do not match. Different plant species."
  }
}
```

---

## 🗺️ Map Endpoints

### GET /api/map/trees
**Description:** Get verified trees for map display with bounding box filter

**Auth Required:** ⚡ Optional (affects GPS precision)

**Query Parameters:**
- `bbox` (string, required) - Bounding box: "minLng,minLat,maxLng,maxLat"
- `page` (int, default: 0)
- `size` (int, default: 100)
- `category` (string, optional) - Filter by category
- `district` (string, optional) - Filter by district

**Example:**
```
GET /api/map/trees?bbox=90.3,23.7,90.5,23.9&page=0&size=50
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "trees": [
      {
        "id": "uuid",
        "lat": 23.8103,  // Exact if logged in, approximate if not
        "lng": 90.4125,
        "plantName": "Mango Tree",
        "category": "FRUIT",
        "verifiedAt": "2026-04-15T10:00:00Z"
      }
    ],
    "page": 0,
    "size": 50,
    "totalElements": 1250,
    "totalPages": 25,
    "bbox": {
      "minLng": 90.3,
      "minLat": 23.7,
      "maxLng": 90.5,
      "maxLat": 23.9
    }
  }
}
```

---

## 📊 Stats Endpoints

### GET /api/stats/home
**Description:** Get dashboard statistics

**Auth Required:** ❌ No

**Response (200):**
```json
{
  "success": true,
  "data": {
    "today": 125,
    "thisWeek": 890,
    "thisMonth": 3420,
    "thisYear": 45600,
    "allTime": 123456,
    "verifiedCount": 108025,
    "verifiedPercentage": 87.5,
    "pendingCount": 15431,
    "lastUpdated": "2026-04-15T12:00:00Z"
  }
}
```

---

### GET /api/stats/districts
**Description:** Get tree counts by district

**Auth Required:** ❌ No

**Query Parameters:**
- `limit` (int, default: 10) - Top N districts

**Response (200):**
```json
{
  "success": true,
  "data": {
    "districts": [
      {"name": "Dhaka", "count": 15000, "percentage": 12.15},
      {"name": "Chittagong", "count": 12000, "percentage": 9.72},
      {"name": "Sylhet", "count": 9500, "percentage": 7.70},
      {"name": "Rajshahi", "count": 8200, "percentage": 6.64}
    ],
    "totalDistricts": 64,
    "lastUpdated": "2026-04-15T12:00:00Z"
  }
}
```

---

## ❌ Error Responses

### Standard Error Format
```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable error message",
    "details": {} // Optional additional details
  },
  "timestamp": "2026-04-15T10:00:00Z"
}
```

### Error Code Categories

| Prefix | Category | Example |
|--------|----------|---------|
| `AUTH_*` | Authentication | AUTH_TOKEN_INVALID |
| `USER_*` | User management | USER_NOT_FOUND |
| `VALIDATION_*` | Input validation | VALIDATION_ERROR |
| `QR_*` | QR operations | QR_ALREADY_USED |
| `PLANTING_*` | Tree planting | PLANTING_DUPLICATE |
| `VERIFICATION_*` | AI verification | VERIFICATION_FAILED |
| `MEDIA_*` | File uploads | MEDIA_FILE_TOO_LARGE |
| `RATE_*` | Rate limiting | RATE_LIMIT_EXCEEDED |
| `SYSTEM_*` | Internal errors | SYSTEM_INTERNAL_ERROR |

### Common Error Codes

| HTTP Status | Code | Description |
|-------------|------|-------------|
| 400 | `VALIDATION_001` | Invalid request body/params |
| 401 | `AUTH_001` | Missing authentication token |
| 401 | `AUTH_002` | Invalid authentication token |
| 401 | `AUTH_003` | Expired authentication token |
| 403 | `AUTH_004` | Insufficient permissions |
| 404 | `USER_001` | User not found |
| 404 | `QR_001` | QR record not found |
| 404 | `PLANTING_001` | Tree planting not found |
| 409 | `PLANTING_002` | Duplicate submission (requestId) |
| 409 | `QR_002` | QR code already used |
| 410 | `QR_003` | QR code expired |
| 413 | `MEDIA_002` | File size exceeds limit |
| 429 | `RATE_001` | Too many requests |
| 500 | `SYSTEM_001` | Internal server error |
| 503 | `SYSTEM_002` | Service temporarily unavailable |

### Example Error Responses

**Validation Error (400):**
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_001",
    "message": "Invalid request body",
    "details": {
      "fields": {
        "lat": "Latitude must be between -90 and 90",
        "photos": "At least one photo is required"
      }
    }
  }
}
```

**Unauthorized (401):**
```json
{
  "success": false,
  "error": {
    "code": "AUTH_002",
    "message": "Invalid or expired authentication token"
  }
}
```

**Forbidden (403):**
```json
{
  "success": false,
  "error": {
    "code": "AUTH_004",
    "message": "Insufficient permissions for this operation",
    "details": {
      "requiredRole": "ADMIN",
      "currentRole": "FIELD_WORKER"
    }
  }
}
```

**Duplicate Submission (409):**
```json
{
  "success": false,
  "error": {
    "code": "PLANTING_002",
    "message": "Duplicate planting submission",
    "details": {
      "existingResourceId": "uuid",
      "requestId": "client-request-id"
    }
  }
}
```

**Rate Limit Exceeded (429):**
```json
{
  "success": false,
  "error": {
    "code": "RATE_001",
    "message": "Too many requests. Please try again later.",
    "details": {
      "retryAfterSeconds": 30,
      "limit": 100
    }
  }
}
```

---

## 📝 Notes

### Architecture Documentation
See [ARCHITECTURE.md](./ARCHITECTURE.md) for:
- Request tracing (X-Request-ID)
- Security headers
- Rate limiting configuration
- Database auditing
- Logging setup

### Postman Collection
Import the Postman collection from: `docs/postman/MyTree_API.postman_collection.json`

### Rate Limits
- Public endpoints: 100 requests/minute
- Authenticated endpoints: 100 requests/minute
- Sensitive endpoints (OTP): 10 requests/minute per IP

### File Upload
- Max file size: 10MB
- Max request size: 50MB
- Allowed types: `image/jpeg`, `image/png`, `image/webp`
- Recommended: Compress images client-side before upload
