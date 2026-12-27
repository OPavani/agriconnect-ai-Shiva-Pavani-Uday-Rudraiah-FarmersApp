# AgriConnect AI

Crop-centric agriculture technology platform built for farmers and agricultural input retailers in **Andhra Pradesh, India**, with **Telugu (`te`)** as the primary language and **English (`en`)** as an additional language.

> **Core Product Principle:** `Farmer → Farm → Field → Crop Cultivation (field_crop_id) → Crop History → Consultation → AI Guidance → Recommendation → Shop → Order → Delivery → Follow-up`
>
> `field_crop_id` is the central business entity. Fertilizers are never the root entity, and purchasing a fertilizer never automatically records a fertilizer application.

---

## Implementation Status

| Phase | Scope | Status |
|-------|-------|--------|
| **Phase 1 — Foundation** | Repo structure, architecture, ER diagram, PostgreSQL (PostGIS + pgvector) Flyway migrations, Spring Boot modular monolith, Redis, JWT/OTP auth, exception handling, OpenAPI/Swagger, Docker Compose, GitHub Actions CI | **Implemented** |
| **Phase 2 — Agricultural Data Foundation** | Locations (AP sample master data), farmer profiles, farms, fields, crop master, varieties, seasons, stages, `field_crops` cultivation management, area validation, stage/activity/fertilizer/treatment history, farmer dashboard | **Implemented** |
| **Phase 3 — Farmer Mobile App (Core Workflow)** | Flutter app (Riverpod, Dio, GoRouter, Secure Storage, Telugu/English l10n) integrated with real Phase 1–2 REST APIs (Onboarding → Login/OTP → Farmer Registration → Dashboard → Farms → Fields → Crop Cultivation → History) | **Core screens implemented** |
| Phase 4 — Shop App & Inventory | Shop registration, licences, catalogue, inventory | Schema ready; app/services planned |
| Phase 5 — Marketplace & Orders | Nearby shops, favorites, cart, orders, delivery | Schema ready; services planned |
| Phase 6 — Agricultural AI (RAG) | Knowledge ingestion, pgvector RAG, consultations, expert review | Schema ready; services planned |
| Phase 7 — Telugu Voice Assistant | Telephony, STT/TTS abstractions, call sessions | Schema ready; services planned |
| Phase 8 — Admin & Expert Portal | React/TypeScript admin & expert web app | Planned |
| Phase 9 — Integration & Deployment | Full E2E, perf, staging/prod Azure deployment | Planned |

---

## Repository Structure

```text
agriconnect-ai/
├── backend/                  # Spring Boot 3.3.5 (Java 21) modular monolith
├── farmer-app/               # Flutter Android-first farmer application (Telugu default)
├── shop-app/                 # Flutter retailer application (Phase 4)
├── admin-portal/             # React + TypeScript admin & expert portal (Phase 8)
├── infrastructure/           # PostgreSQL+PostGIS+pgvector image, monitoring, deployment
├── api-contracts/            # OpenAPI 3.0 specification
├── documentation/            # Architecture, ER diagram, API overview, workflows
├── docker-compose.yml        # Single-command local development stack
└── .github/workflows/ci.yml  # CI workflow
```

---

## Quick Start (Local Development)

### Prerequisites
- Docker & Docker Compose (for one-command backend + PostgreSQL + Redis)
- Optional for direct local builds: Java 21, Maven 3.9+, Flutter 3.22+

### 1. Start Backend, PostgreSQL (PostGIS + pgvector) & Redis

```bash
cp .env.example .env
docker compose up --build
```

Optional profiles:
```bash
# Include local S3-compatible object storage (MinIO)
docker compose --profile storage up --build

# Include Prometheus & Grafana
docker compose --profile monitoring up --build
```

### 2. Verify Services
- Backend Health: `http://localhost:8080/actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Prometheus metrics: `http://localhost:8080/actuator/prometheus`

> **Dev OTP Note:** When `OTP_PROVIDER=logging` (the default in `dev` profile), OTP codes are written to the backend application logs and are **never** sent via SMS. Set `OTP_PROVIDER` and provide SMS gateway credentials for staging/production.

### 3. Run the Flutter Farmer App

```bash
cd farmer-app
flutter pub get
flutter gen-l10n
# Android emulator reaches host localhost via 10.0.2.2
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080/api/v1
```

---

## Running Tests

### Backend
```bash
cd backend
mvn test          # Unit tests (no Docker needed)
mvn verify        # Includes Testcontainers integration tests (Docker required)
```

### Farmer App
```bash
cd farmer-app
flutter analyze
flutter test
```

---

## Sample Master Data Notice

`V4__seed_master_data.sql` seeds **clearly labeled sample master data** for development and testing:
- A representative subset of Andhra Pradesh districts, mandals, and villages (Telugu + English)
- Common soil types and irrigation types
- Common Andhra Pradesh crops, public cultivar names, seasons, and generic crop growth stages

It intentionally does **not** contain fabricated official agricultural recommendations, chemical dosages, or invented university/ICAR documents.

---

## External Credentials & Incomplete Integrations

The following require external provider selection/credentials before production use:
- **SMS / OTP Provider** (`SMS_API_KEY`, `SMS_SENDER_ID`) — currently backed by `LoggingDevOtpSender` for development.
- **Firebase Cloud Messaging** (`FCM_CREDENTIALS_PATH`) — notifications module scheduled in later phases.
- **Object Storage** (Azure Blob Storage or S3 credentials) — optional local MinIO profile is included.
- **LLM / Embedding Provider** (`OPENAI_API_KEY` or Azure OpenAI) — Phase 6.
- **Telephony / Telugu STT / TTS Providers** — Phase 7.
