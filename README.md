# 🌳 MyTree Backend

> QR + GPS + Photo + AI Verification দিয়ে গাছ লাগানোর verifiable record তৈরি

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Firebase Project (for Phone OTP)
- Gemini API Key

### Setup

1. **Clone & Navigate**
```bash
cd mytree-backend
```

2. **Start PostgreSQL**
```bash
docker-compose -f docker/docker-compose.yml up -d
```

3. **Configure Environment**
```bash
cp .env.example .env
# Edit .env with your credentials
```

4. **Run Application**
```bash
./gradlew bootRun
# or
./mvnw spring-boot:run
```

5. **Test Health**
```bash
curl http://localhost:8080/health
```

## 📚 Documentation

| Document | Description |
|----------|-------------|
| [PROJECT_PLAN.md](docs/PROJECT_PLAN.md) | 6-milestone development roadmap |
| [API_DOCS.md](docs/API_DOCS.md) | Complete API documentation |
| [Postman Collection](docs/postman/) | Import-ready API collection |

## 🗺️ Project Structure

```
mytree-backend/
├── src/main/java/com/mytree/
│   ├── config/         # Security, Firebase, Async configs
│   ├── common/         # Shared utilities, exceptions, DTOs
│   ├── auth/           # Firebase authentication
│   ├── users/          # User management
│   ├── vendors/        # Vendor management
│   ├── qr/             # QR code generation
│   ├── media/          # Photo upload/storage
│   ├── planting/       # Tree planting submissions
│   ├── verification/   # AI verification + Admin review
│   ├── map/            # Map queries
│   ├── stats/          # Dashboard statistics
│   └── jobs/           # Async job processing
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/   # Flyway migrations
├── docs/
│   ├── PROJECT_PLAN.md
│   ├── API_DOCS.md
│   └── postman/
└── docker/
```

## 🎯 Milestones

| Week | Milestone | Description |
|------|-----------|-------------|
| 1 | Foundation | Project setup, DB, security base |
| 2 | Auth | Firebase Auth + RBAC + Users |
| 3 | QR | QR generation + Vendor photos |
| 4 | Planting | Submission flow + Privacy |
| 5 | Verification | Gemini AI + Admin review |
| 6 | Map & Stats | Map queries + Dashboard |

## 🔐 Roles

| Role | Permissions |
|------|-------------|
| ADMIN | Full access, manual review |
| VENDOR | QR generation, reference photos |
| FIELD_WORKER | QR scan, planting submission |
| PUBLIC | View verified trees |

## 🧪 Testing with Postman

1. Import `docs/postman/MyTree_API.postman_collection.json`
2. Set `baseUrl` variable: `http://localhost:8080`
3. Get Firebase ID Token from your app
4. Set `authToken` variable
5. Start testing endpoints!

## 📝 License

MIT License
