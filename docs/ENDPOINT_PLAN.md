# 🌳 MyTree Complete Endpoint Plan

> **Base URL:** `http://localhost:8080/api` (Development)  
> **Production:** `https://api.mytree.space/api`  
> **Response Format:** All responses use `ApiResponse<T>` wrapper

---

## 📋 Table of Contents

1. [M1: Foundation Endpoints](#m1-foundation-endpoints)
2. [M2: User Endpoints](#m2-user-endpoints)
3. [M3: Vendor/QR Endpoints](#m3-vendorqr-endpoints)
4. [M4: Planting Endpoints](#m4-planting-endpoints)
5. [M5: Verification Endpoints](#m5-verification-endpoints)
6. [M6: Map & Stats Endpoints](#m6-map--stats-endpoints)
7. [M7: Sync Endpoints](#m7-sync-endpoints)
8. [M8: Certificate Endpoints](#m8-certificate-endpoints)

---

## 📡 Standard Response Format

### Success Response
```json
{
  "success": true,
  "data": { ... },
  "timestamp": "2026-04-23T20:00:00Z"
}
```

### Paginated Response
```json
{
  "success": true,
  "data": {
    "content": [...],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  },
  "timestamp": "2026-04-23T20:00:00Z"
}
```

### Error Response
```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable message",
    "details": {}
  },
  "timestamp": "2026-04-23T20:00:00Z"
}
```

---

## M1: Foundation Endpoints

### GET /health
**Description:** Health check endpoint  
**Auth:** ❌ Public  
**Rate Limit:** 100 req/min

**Response (200):**
```json
{
  "status": "UP",
  "components": {
    "database": "UP",
    "redis": "UP"
  },
  "timestamp": "2026-04-23T20:00:00Z"
}
```

### GET /api/info
**Description:** API version and info  
**Auth:** ❌ Public  
**Rate Limit:** 100 req/min

**Response (200):**
```json
{
  "success": true,
  "data": {
    "name": "MyTree API",
    "version": "1.0.0",
    "environment": "dev",
    "baseUrl": "http://localhost:8080/api"
  }
}
```

---

## M2: User Endpoints

### GET /api/me
**Description:** Get current logged-in user profile  
**Auth:** ✅ Required (Bearer token)  
**Rate Limit:** 100 req/min

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "firebaseUid": "firebase-uid-123",
    "name": "John Doe",
    "phoneE164": "+8801712345678",
    "email": "john@example.com",
    "role": "FIELD_WORKER",
    "avatarUrl": "https://storage.mytree.space/avatars/user.jpg",
    "createdAt": "2026-04-15T10:30:00Z",
    "updatedAt": "2026-04-20T15:00:00Z"
  }
}
```

### PATCH /api/me
**Description:** Update current user profile  
**Auth:** ✅ Required  
**Rate Limit:** 30 req/min

**Request Body:**
```json
{
  "name": "Updated Name",
  "avatarUrl": "https://storage.mytree.space/avatars/new.jpg"
}
```

**Validation:**
| Field | Type | Required | Rules |
|-------|------|----------|-------|
| name | String | No | 1-255 characters |
| avatarUrl | String | No | Valid URL (http/https) |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Updated Name",
    "phoneE164": "+8801712345678",
    "role": "FIELD_WORKER",
    "avatarUrl": "https://storage.mytree.space/avatars/new.jpg",
    "updatedAt": "2026-04-23T20:00:00Z"
  }
}
```

### GET /api/me/role
**Description:** Get current user's role  
**Auth:** ✅ Required

**Response (200):**
```json
{
  "success": true,
  "data": "FIELD_WORKER"
}
```

**Possible Roles:** `ADMIN`, `VENDOR`, `FIELD_WORKER`, `PUBLIC`

---

## M3: Vendor/QR Endpoints

### POST /api/vendor/qr/single
**Description:** Create a single QR code for one plant  
**Auth:** ✅ Required  
**Roles:** VENDOR, ADMIN  
**Rate Limit:** 30 req/min

**Request Body:**
```json
{
  "plantName": "Mango Tree",
  "category": "FRUIT",
  "size": "MEDIUM",
  "referencePhotos": [
    "https://storage.mytree.space/vendor-photos/photo1.jpg"
  ]
}
```

**Validation:**
| Field | Type | Required | Rules |
|-------|------|----------|-------|
| plantName | String | Yes | 1-255 characters |
| category | Enum | Yes | FRUIT, TIMBER, MEDICINAL, ORNAMENTAL, SHADE, OTHER |
| size | Enum | Yes | SMALL, MEDIUM, LARGE |
| referencePhotos | String[] | No | Max 5 URLs, valid URLs |

**Response (201):**
```json
{
  "success": true,
  "data": {
    "recordId": "550e8400-e29b-41d4-a716-446655440000",
    "type": "SINGLE",
    "status": "ACTIVE",
    "qrUrl": "https://mytree.space/qr/550e8400-e29b-41d4-a716-446655440000",
    "qrPngUrl": "https://storage.mytree.space/qr/550e8400-e29b-41d4-a716-446655440000.png",
    "plant": {
      "id": "plant-uuid",
      "name": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM",
      "referencePhotos": [
        {
          "url": "https://storage.mytree.space/vendor-photos/photo1.jpg",
          "thumbnailUrl": "https://storage.mytree.space/vendor-photos/thumb_photo1.jpg"
        }
      ]
    },
    "createdAt": "2026-04-23T20:00:00Z"
  }
}
```

### POST /api/vendor/qr/batch
**Description:** Create batch QR code with multiple plant items  
**Auth:** ✅ Required  
**Roles:** VENDOR, ADMIN  
**Rate Limit:** 20 req/min

**Request Body:**
```json
{
  "batchName": "Spring Planting Batch 2026",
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

**Validation:**
| Field | Type | Required | Rules |
|-------|------|----------|-------|
| batchName | String | Yes | 1-255 characters |
| plants | Array | Yes | 2-100 items |
| plants[].plantName | String | Yes | 1-255 characters |
| plants[].category | Enum | Yes | Valid category |
| plants[].size | Enum | Yes | Valid size |
| plants[].referencePhotos | String[] | No | Max 5 per plant |

**Response (201):**
```json
{
  "success": true,
  "data": {
    "recordId": "550e8400-e29b-41d4-a716-446655440000",
    "type": "BATCH",
    "status": "ACTIVE",
    "batchName": "Spring Planting Batch 2026",
    "qrUrl": "https://mytree.space/qr/550e8400-e29b-41d4-a716-446655440000",
    "qrPngUrl": "https://storage.mytree.space/qr/550e8400-e29b-41d4-a716-446655440000.png",
    "plantCount": 2,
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
    ],
    "createdAt": "2026-04-23T20:00:00Z"
  }
}
```

### GET /api/vendor/qr/my
**Description:** Get my QR records (paginated)  
**Auth:** ✅ Required  
**Roles:** VENDOR, ADMIN

**Query Parameters:**
| Param | Type | Default | Description |
|-------|------|---------|-------------|
| page | int | 0 | Page number |
| size | int | 20 | Items per page (max 100) |
| status | String | ALL | ACTIVE, INACTIVE, ALL |
| type | String | ALL | SINGLE, BATCH, ALL |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "recordId": "uuid",
        "type": "SINGLE",
        "status": "ACTIVE",
        "plantCount": 1,
        "createdAt": "2026-04-23T20:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 50,
    "totalPages": 3
  }
}
```

### DELETE /api/vendor/qr/{recordId}
**Description:** Deactivate a QR record  
**Auth:** ✅ Required  
**Roles:** VENDOR, ADMIN

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| recordId | UUID | The QR record ID to deactivate |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "recordId": "uuid",
    "status": "INACTIVE",
    "deactivatedAt": "2026-04-23T20:00:00Z"
  }
}
```

### GET /api/qr/{recordId}
**Description:** Get QR info (public scan)  
**Auth:** ❌ Public

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| recordId | UUID | The QR record ID |

**Response (200) - Single:**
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

**Response (200) - Batch:**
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
      }
    ]
  }
}
```

### GET /api/qr/{recordId}/png
**Description:** Download QR PNG image  
**Auth:** ❌ Public

**Response:** PNG image file (image/png)

### GET /api/qr/{recordId}/details
**Description:** Get detailed QR info  
**Auth:** ✅ Required (Any role)

**Response (200):**
```json
{
  "success": true,
  "data": {
    "recordId": "uuid",
    "type": "SINGLE",
    "status": "ACTIVE",
    "vendor": {
      "id": "vendor-uuid",
      "name": "Green Nursery"
    },
    "plant": {...},
    "plantingCount": 5,
    "createdAt": "2026-04-23T20:00:00Z",
    "updatedAt": "2026-04-23T20:00:00Z"
  }
}
```

---

## M4: Planting Endpoints ✅ COMPLETE

### POST /api/plantings
**Description:** Submit a tree planting record  
**Auth:** ✅ Required  
**Roles:** FIELD_WORKER, VENDOR, ADMIN  
**Rate Limit:** 20 req/min  
**Idempotency:** Via `requestId` (unique)

**Request Body:**
```json
{
  "qrRecordId": "550e8400-e29b-41d4-a716-446655440000",
  "qrRecordPlantId": "plant-uuid-or-null",
  "lat": 23.8103,
  "lng": 90.4125,
  "plantedAt": "2026-04-23T09:30:00Z",
  "photos": [
    "https://storage.mytree.space/planting-photos/photo1.jpg",
    "https://storage.mytree.space/planting-photos/photo2.jpg"
  ],
  "requestId": "client-generated-uuid-for-idempotency",
  "notes": "Planted near the main gate"
}
```

**Validation:**
| Field | Type | Required | Rules |
|-------|------|----------|-------|
| qrRecordId | UUID | Yes | Must exist and be ACTIVE |
| qrRecordPlantId | UUID | Conditional | Required for BATCH type QR |
| lat | Decimal | Yes | -90 to 90 (Bangladesh bounds: 20.5-26.6) |
| lng | Decimal | Yes | 88.0-92.7 (Bangladesh bounds) |
| plantedAt | DateTime | Yes | Cannot be future date |
| photos | String[] | Yes | 1-10 URLs, valid image URLs |
| requestId | String | Yes | UUID format, unique per submission |
| notes | String | No | Max 500 characters |

**Response (201):**
```json
{
  "success": true,
  "data": {
    "treePlantingId": "550e8400-e29b-41d4-a716-446655440001",
    "verificationStatus": "PENDING",
    "location": {
      "lat": 23.8103,
      "lng": 90.4125,
      "district": "Dhaka"
    },
    "plant": {
      "name": "Mango Tree",
      "category": "FRUIT",
      "size": "MEDIUM"
    },
    "photoCount": 2,
    "mapUrl": "https://mytree.space/map?tree=550e8400-e29b-41d4-a716-446655440001",
    "message": "Tree planting submitted successfully. AI verification in progress.",
    "submittedAt": "2026-04-23T20:00:00Z"
  }
}
```

**Error Responses:**
| HTTP | Code | Description |
|------|------|-------------|
| 409 | PLANTING_002 | Duplicate submission (same requestId) |
| 404 | QR_001 | QR record not found |
| 410 | QR_003 | QR code is inactive |
| 400 | VALIDATION_001 | Invalid GPS coordinates |

### GET /api/plantings/{id}
**Description:** Get tree planting profile (privacy rules apply)  
**Auth:** ⚡ Optional (affects response data)

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| id | UUID | Tree planting ID |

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
    },
    "verificationStatus": "VERIFIED",
    "plantedAt": "2026-04-23T09:30:00Z",
    "photos": [
      {
        "url": "https://...",
        "thumbnailUrl": "https://..."
      }
    ],
    "aiVerification": {
      "similarityScore": 85,
      "verifiedAt": "2026-04-23T10:00:00Z"
    }
  }
}
```

**Response (200) - Logged in (verified tree):**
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
    "plantedAt": "2026-04-23T09:30:00Z",
    "planter": {
      "id": "user-uuid",
      "name": "John Doe"
    },
    "photos": [...],
    "aiVerification": {
      "similarityScore": 85,
      "justification": "Photos match with high confidence",
      "verifiedAt": "2026-04-23T10:00:00Z"
    }
  }
}
```

**Response (200) - Owner (pending/flagged tree):**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "verificationStatus": "PENDING",
    "location": {
      "lat": 23.8103,
      "lng": 90.4125,
      "district": "Dhaka"
    },
    "planter": {
      "id": "user-uuid",
      "name": "John Doe",
      "phoneE164": "+8801712345678"
    },
    "photos": [...],
    "aiVerification": null
  }
}
```

### GET /api/plantings/my
**Description:** Get my planted trees (paginated)  
**Auth:** ✅ Required
**Status:** ✅ COMPLETE

**Query Parameters:**
| Param | Type | Default | Description |
|-------|------|---------|-------------|
| page | int | 0 | Page number |
| size | int | 20 | Items per page |
| status | String | ALL | PENDING, VERIFIED, FLAGGED, REJECTED, ALL |
| sortBy | String | plantedAt | plantedAt, createdAt, verificationStatus |
| sortDir | String | desc | asc, desc |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid",
        "plant": {
          "name": "Mango Tree",
          "category": "FRUIT"
        },
        "location": {
          "district": "Dhaka"
        },
        "verificationStatus": "VERIFIED",
        "plantedAt": "2026-04-23T09:30:00Z"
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

## M5: Verification Endpoints (Partial - Admin Endpoints Complete)

### GET /api/admin/verifications/flagged
**Description:** Get flagged plantings for manual review  
**Auth:** ✅ Required  
**Roles:** ADMIN only
**Status:** ✅ COMPLETE

**Query Parameters:**
| Param | Type | Default | Description |
|-------|------|---------|-------------|
| page | int | 0 | Page number |
| size | int | 20 | Items per page |
| sortBy | String | createdAt | Sort field |
| sortDir | String | desc | Sort direction |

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
          "phoneE164": "+8801712345678"
        },
        "location": {
          "lat": 23.8103,
          "lng": 90.4125,
          "district": "Dhaka"
        },
        "plantedAt": "2026-04-23T09:30:00Z",
        "submittedPhotos": [
          {
            "url": "https://...",
            "thumbnailUrl": "https://..."
          }
        ],
        "vendorReferencePhotos": [
          {
            "url": "https://...",
            "thumbnailUrl": "https://..."
          }
        ],
        "aiVerification": {
          "similarityScore": 55,
          "justification": "Partial match. Leaf shape similar but different angle. Recommend manual review.",
          "model": "gemini-2.0",
          "verifiedAt": "2026-04-23T09:35:00Z"
        },
        "createdAt": "2026-04-23T09:31:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 45,
    "totalPages": 3
  }
}
```

### POST /api/admin/verifications/{id}/approve
**Description:** Approve a flagged planting  
**Auth:** ✅ Required  
**Roles:** ADMIN only
**Status:** ✅ COMPLETE

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| id | UUID | Tree planting ID |

**Request Body:**
```json
{
  "notes": "Verified manually. Photos match despite angle difference. Tree confirmed."
}
```

**Validation:**
| Field | Type | Required | Rules |
|-------|------|----------|-------|
| notes | String | No | Max 1000 characters |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "treePlantingId": "uuid",
    "previousStatus": "FLAGGED",
    "newStatus": "VERIFIED",
    "reviewedBy": "admin-user-id",
    "reviewedAt": "2026-04-23T20:00:00Z",
    "notes": "Verified manually. Photos match despite angle difference. Tree confirmed."
  }
}
```

### POST /api/admin/verifications/{id}/reject
**Description:** Reject a flagged planting  
**Auth:** ✅ Required  
**Roles:** ADMIN only
**Status:** ✅ COMPLETE

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| id | UUID | Tree planting ID |

**Request Body:**
```json
{
  "notes": "Photos do not match. Different plant species. Planting rejected."
}
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "treePlantingId": "uuid",
    "previousStatus": "FLAGGED",
    "newStatus": "REJECTED",
    "reviewedBy": "admin-user-id",
    "reviewedAt": "2026-04-23T20:00:00Z",
    "notes": "Photos do not match. Different plant species. Planting rejected."
  }
}
```

### GET /api/admin/verifications/stats
**Description:** Get verification statistics  
**Auth:** ✅ Required  
**Roles:** ADMIN only

**Response (200):**
```json
{
  "success": true,
  "data": {
    "pending": 125,
    "flagged": 45,
    "verified": 10800,
    "rejected": 230,
    "averageSimilarityScore": 72.5,
    "todayVerified": 150,
    "todayFlagged": 12
  }
}
```

---

## M6: Map & Stats Endpoints

### GET /api/map/trees
**Description:** Get verified trees for map display with bounding box filter  
**Auth:** ⚡ Optional (affects GPS precision)

**Query Parameters:**
| Param | Type | Required | Default | Description |
|-------|------|----------|---------|-------------|
| bbox | String | Yes | - | "minLng,minLat,maxLng,maxLat" |
| page | int | No | 0 | Page number |
| size | int | No | 100 | Items per page (max 500) |
| category | String | No | ALL | Filter by category |
| district | String | No | ALL | Filter by district |
| dateFrom | String | No | - | ISO date filter |
| dateTo | String | No | - | ISO date filter |

**Example:**
```
GET /api/map/trees?bbox=90.3,23.7,90.5,23.9&page=0&size=50&category=FRUIT
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "trees": [
      {
        "id": "uuid",
        "lat": 23.8103,
        "lng": 90.4125,
        "plantName": "Mango Tree",
        "category": "FRUIT",
        "verifiedAt": "2026-04-23T10:00:00Z"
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

### GET /api/stats/home
**Description:** Get dashboard statistics  
**Auth:** ❌ Public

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
    "flaggedCount": 450,
    "rejectedCount": 230,
    "lastUpdated": "2026-04-23T20:00:00Z"
  }
}
```

### GET /api/stats/districts
**Description:** Get tree counts by district  
**Auth:** ❌ Public

**Query Parameters:**
| Param | Type | Default | Description |
|-------|------|---------|-------------|
| limit | int | 10 | Top N districts |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "districts": [
      {
        "name": "Dhaka",
        "count": 15000,
        "percentage": 12.15,
        "verifiedCount": 13500
      },
      {
        "name": "Chittagong",
        "count": 12000,
        "percentage": 9.72,
        "verifiedCount": 10800
      },
      {
        "name": "Sylhet",
        "count": 9500,
        "percentage": 7.70,
        "verifiedCount": 8550
      }
    ],
    "totalDistricts": 64,
    "totalTrees": 123456,
    "lastUpdated": "2026-04-23T20:00:00Z"
  }
}
```

### GET /api/stats/categories
**Description:** Get tree counts by category  
**Auth:** ❌ Public

**Response (200):**
```json
{
  "success": true,
  "data": {
    "categories": [
      {
        "name": "FRUIT",
        "count": 45000,
        "percentage": 36.45
      },
      {
        "name": "TIMBER",
        "count": 30000,
        "percentage": 24.30
      },
      {
        "name": "MEDICINAL",
        "count": 20000,
        "percentage": 16.20
      }
    ],
    "totalTrees": 123456,
    "lastUpdated": "2026-04-23T20:00:00Z"
  }
}
```

---

## M7: Sync Endpoints

### POST /api/sync/pull
**Description:** Get server changes since last sync (delta sync)  
**Auth:** ✅ Required

**Request Body:**
```json
{
  "lastSyncAt": "2026-04-23T10:00:00Z",
  "entities": ["PLANTING", "QR_RECORD"],
  "pageSize": 100
}
```

**Validation:**
| Field | Type | Required | Rules |
|-------|------|----------|-------|
| lastSyncAt | DateTime | Yes | ISO 8601 format |
| entities | String[] | Yes | PLANTING, QR_RECORD, USER |
| pageSize | int | No | 1-500, default 100 |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "serverTime": "2026-04-23T20:00:00Z",
    "lastSyncAt": "2026-04-23T10:00:00Z",
    "changes": {
      "plantings": [
        {
          "id": "uuid",
          "_action": "CREATE",
          "data": {
            "treePlantingId": "uuid",
            "verificationStatus": "VERIFIED",
            "location": {...},
            "plantedAt": "2026-04-23T09:30:00Z"
          }
        },
        {
          "id": "uuid",
          "_action": "UPDATE",
          "data": {
            "treePlantingId": "uuid",
            "verificationStatus": "VERIFIED"
          }
        }
      ],
      "qrRecords": []
    },
    "hasMore": false,
    "totalChanges": 25
  }
}
```

### POST /api/sync/push
**Description:** Upload local changes to server  
**Auth:** ✅ Required

**Request Body:**
```json
{
  "changes": [
    {
      "entityType": "PLANTING",
      "entityId": "uuid",
      "action": "CREATE",
      "data": {
        "qrRecordId": "uuid",
        "lat": 23.8103,
        "lng": 90.4125,
        "plantedAt": "2026-04-23T09:30:00Z",
        "photos": ["https://..."],
        "requestId": "client-uuid"
      },
      "clientTimestamp": "2026-04-23T09:31:00Z"
    }
  ]
}
```

**Response (200):**
```json
{
  "success": true,
  "data": {
    "results": [
      {
        "entityType": "PLANTING",
        "entityId": "uuid",
        "status": "SUCCESS",
        "serverId": "server-uuid"
      },
      {
        "entityType": "PLANTING",
        "entityId": "uuid-2",
        "status": "CONFLICT",
        "conflict": {
          "resolution": "SERVER_WINS",
          "serverData": {...}
        }
      }
    ],
    "totalProcessed": 10,
    "successCount": 8,
    "conflictCount": 2,
    "serverTime": "2026-04-23T20:00:00Z"
  }
}
```

### GET /api/sync/status
**Description:** Get sync status for current user  
**Auth:** ✅ Required

**Response (200):**
```json
{
  "success": true,
  "data": {
    "lastSyncAt": "2026-04-23T10:00:00Z",
    "pendingLocalChanges": 5,
    "serverChangesSinceLastSync": 25,
    "syncHealth": "GOOD",
    "lastConflictAt": "2026-04-22T15:00:00Z"
  }
}
```

---

## M8: Certificate Endpoints

### POST /api/certificates/mint
**Description:** Mint NFT certificate for verified tree  
**Auth:** ✅ Required  
**Roles:** SYSTEM (internal service call)

**Request Body:**
```json
{
  "treePlantingId": "uuid",
  "certificateData": {
    "treeName": "Mango Tree",
    "planterName": "John Doe",
    "location": "Dhaka, Bangladesh",
    "plantedAt": "2026-04-23T09:30:00Z",
    "verifiedAt": "2026-04-23T10:00:00Z"
  }
}
```

**Response (201):**
```json
{
  "success": true,
  "data": {
    "certificateId": "cert-uuid",
    "treePlantingId": "planting-uuid",
    "blockchainTxId": "0x1234567890abcdef...",
    "certificateHash": "sha256:abc123...",
    "verificationUrl": "https://mytree.space/verify/sha256:abc123...",
    "pdfUrl": "https://storage.mytree.space/certs/cert-uuid.pdf",
    "mintedAt": "2026-04-23T20:00:00Z",
    "metadata": {
      "network": "mytree-network",
      "channel": "mytree-channel",
      "chaincode": "tree-planting-contract"
    }
  }
}
```

### GET /api/certificates/{id}
**Description:** Get certificate details  
**Auth:** ⚡ Optional

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| id | UUID | Certificate ID |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "cert-uuid",
    "treePlantingId": "planting-uuid",
    "blockchainTxId": "0x1234567890abcdef...",
    "certificateHash": "sha256:abc123...",
    "verificationUrl": "https://mytree.space/verify/sha256:abc123...",
    "pdfUrl": "https://storage.mytree.space/certs/cert-uuid.pdf",
    "mintedAt": "2026-04-23T20:00:00Z",
    "tree": {
      "name": "Mango Tree",
      "category": "FRUIT",
      "location": "Dhaka, Bangladesh",
      "plantedAt": "2026-04-23T09:30:00Z"
    },
    "planter": {
      "name": "John Doe"
    }
  }
}
```

### GET /api/certificates/verify/{hash}
**Description:** Verify certificate on blockchain (public)  
**Auth:** ❌ Public

**Path Parameters:**
| Param | Type | Description |
|-------|------|-------------|
| hash | String | Certificate hash (sha256:...) |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "isValid": true,
    "certificateHash": "sha256:abc123...",
    "blockchainTxId": "0x1234567890abcdef...",
    "blockNumber": 12345,
    "transactionIndex": 0,
    "timestamp": "2026-04-23T20:00:00Z",
    "tree": {
      "name": "Mango Tree",
      "location": "Dhaka, Bangladesh"
    },
    "verificationUrl": "https://mytree.space/verify/sha256:abc123..."
  }
}
```

### GET /api/me/certificates
**Description:** Get my certificates  
**Auth:** ✅ Required

**Query Parameters:**
| Param | Type | Default | Description |
|-------|------|---------|-------------|
| page | int | 0 | Page number |
| size | int | 20 | Items per page |

**Response (200):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "cert-uuid",
        "treePlantingId": "planting-uuid",
        "certificateHash": "sha256:abc123...",
        "pdfUrl": "https://storage.mytree.space/certs/cert-uuid.pdf",
        "mintedAt": "2026-04-23T20:00:00Z",
        "treeName": "Mango Tree",
        "verificationUrl": "https://mytree.space/verify/sha256:abc123..."
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 10,
    "totalPages": 1
  }
}
```

---

## 🔐 Error Code Reference

### Authentication Errors (AUTH_*)
| Code | HTTP | Description |
|------|------|-------------|
| AUTH_001 | 401 | Missing authentication token |
| AUTH_002 | 401 | Invalid authentication token |
| AUTH_003 | 401 | Expired authentication token |
| AUTH_004 | 403 | Insufficient permissions |

### User Errors (USER_*)
| Code | HTTP | Description |
|------|------|-------------|
| USER_001 | 404 | User not found |
| USER_002 | 400 | Invalid phone number format |

### QR Errors (QR_*)
| Code | HTTP | Description |
|------|------|-------------|
| QR_001 | 404 | QR record not found |
| QR_002 | 409 | QR code already used |
| QR_003 | 410 | QR code is inactive |

### Planting Errors (PLANTING_*)
| Code | HTTP | Description |
|------|------|-------------|
| PLANTING_001 | 404 | Tree planting not found |
| PLANTING_002 | 409 | Duplicate submission (requestId) |
| PLANTING_003 | 400 | Invalid GPS coordinates |
| PLANTING_004 | 400 | Invalid planting date (future) |

### Verification Errors (VERIFICATION_*)
| Code | HTTP | Description |
|------|------|-------------|
| VERIFICATION_001 | 404 | Verification record not found |
| VERIFICATION_002 | 400 | Already reviewed |
| VERIFICATION_003 | 503 | AI service unavailable |

### Media Errors (MEDIA_*)
| Code | HTTP | Description |
|------|------|-------------|
| MEDIA_001 | 400 | Invalid file type |
| MEDIA_002 | 413 | File size exceeds limit (10MB) |
| MEDIA_003 | 400 | Too many files (max 10) |

### Rate Limit Errors (RATE_*)
| Code | HTTP | Description |
|------|------|-------------|
| RATE_001 | 429 | Too many requests |

### System Errors (SYSTEM_*)
| Code | HTTP | Description |
|------|------|-------------|
| SYSTEM_001 | 500 | Internal server error |
| SYSTEM_002 | 503 | Service temporarily unavailable |
| SYSTEM_003 | 500 | Database error |

---

## 📊 Endpoint Summary by Milestone

| Milestone | Endpoints | Auth Required | Roles |
|-----------|-----------|---------------|-------|
| M1 | 2 | ❌ | - |
| M2 | 3 | ✅ | ALL |
| M3 | 7 | ✅/❌ | VENDOR, ADMIN, PUBLIC |
| M4 | 3 | ✅/⚡ | FIELD_WORKER, VENDOR |
| M5 | 4 | ✅ | ADMIN |
| M6 | 4 | ❌/⚡ | PUBLIC, ALL |
| M7 | 3 | ✅ | ALL |
| M8 | 4 | ✅/❌ | SYSTEM, ALL, PUBLIC |

**Total Endpoints:** 30

---

*Last Updated: April 23, 2026*