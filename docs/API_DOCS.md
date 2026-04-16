# 🌳 MyTree API Documentation

> **Base URL:** `http://localhost:8080/api` (Development)  
> **Production:** `https://api.mytree.space/api`

---

## 📋 Table of Contents

1. [Authentication](#authentication)
2. [User Endpoints](#user-endpoints)
3. [Vendor/QR Endpoints](#vendorqr-endpoints)
4. [Planting Endpoints](#planting-endpoints)
5. [Verification Endpoints (Admin)](#verification-endpoints-admin)
6. [Map Endpoints](#map-endpoints)
7. [Stats Endpoints](#stats-endpoints)
8. [Error Responses](#error-responses)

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

---

## 👤 User Endpoints

### GET /api/me
**Description:** Get current logged in user profile

**Auth Required:** ✅ Yes

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "John Doe",
    "phone": "+8801712345678",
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

**Request Body:**
```json
{
  "name": "Updated Name",
  "avatarUrl": "https://..."
}
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "Updated Name",
    "phone": "+8801712345678",
    "role": "FIELD_WORKER",
    "avatarUrl": "https://...",
    "updatedAt": "2026-04-15T11:00:00Z"
  }
}
```

---

## 🏷️ Vendor/QR Endpoints

### POST /api/vendor/qr/single
**Description:** Create a single QR code for one plant

**Auth Required:** ✅ Yes  
**Roles:** VENDOR, ADMIN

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

### Common Error Codes

| HTTP Status | Code | Description |
|-------------|------|-------------|
| 400 | `VALIDATION_ERROR` | Invalid request body/params |
| 401 | `UNAUTHORIZED` | Missing or invalid auth token |
| 403 | `FORBIDDEN` | Insufficient permissions |
| 404 | `NOT_FOUND` | Resource not found |
| 409 | `CONFLICT` | Duplicate submission (requestId) |
| 429 | `RATE_LIMITED` | Too many requests |
| 500 | `INTERNAL_ERROR` | Server error |

### Example Error Responses

**Validation Error (400):**
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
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
    "code": "UNAUTHORIZED",
    "message": "Invalid or expired authentication token"
  }
}
```

**Forbidden (403):**
```json
{
  "success": false,
  "error": {
    "code": "FORBIDDEN",
    "message": "You don't have permission to access this resource",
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
    "code": "CONFLICT",
    "message": "Duplicate submission detected",
    "details": {
      "existingPlantingId": "uuid",
      "requestId": "client-request-id"
    }
  }
}
```

---

## 📝 Notes

### Postman Collection
Import the Postman collection from: `docs/postman/MyTree_API.postman_collection.json`

### Rate Limits
- Public endpoints: 100 requests/minute
- Authenticated endpoints: 300 requests/minute
- OTP requests: 5 requests/minute per phone number

### File Upload
- Max file size: 10MB
- Allowed types: `image/jpeg`, `image/png`, `image/webp`
- Recommended: Compress images client-side before upload
