# AgriConnect AI — System Architecture

## 1. Architectural Style

AgriConnect AI is implemented as a **Spring Boot 3.x Modular Monolith** (Java 21) backed by **PostgreSQL** (with **PostGIS** and **pgvector**) and **Redis**.

Reasons for starting as a modular monolith:
- Strong transactional integrity across farmer registration, field area validation, stock reservation, and order creation.
- Clear domain boundaries aligned with package structure so modules can be extracted into services later if throughput justifies it.
- Lower operational complexity during early product rollout across Andhra Pradesh.

## 2. Core Product Principle (Crop-Centric Domain)

```mermaid
flowchart LR
    Farmer["Farmer"] --> Farm["Farm"]
    Farm --> Field["Field"]
    Field --> FC["Crop Cultivation (field_crop_id)"]
    FC --> History["Stage / Activity / Fertilizer / Treatment History"]
    FC --> Consult["Consultation & AI Guidance"]
    Consult --> Rec["AI Recommendation"]
    Rec -. optional purchase .-> Shop["Nearby Shop"]
    Shop --> Order["Order & Delivery"]
    Order -. separate from application .-> FollowUp["Follow-up"]
```

- Every crop-specific record references `field_crop_id` (UUID primary key on `field_crops`).
- A single `Field` can host multiple concurrent `field_crops` records (e.g., 2 acres Paddy + 1 acre Groundnut inside a 3-acre field).
- Simultaneous active cultivation area is validated against the field's `usable_area_acres` inside `CultivationAreaValidator`.
- Re-cultivating the same crop in a future season creates a brand-new `field_crops` row with its own `field_crop_id`.
- Buying fertilizer through the marketplace never auto-creates a `fertilizer_application_history` record.

## 3. High-Level Deployment Topology

```mermaid
flowchart TB
    FarmerApp["Farmer App (Flutter, te/en)"]
    ShopApp["Shop App (Flutter, Phase 4)"]
    AdminPortal["Admin & Expert Portal (React + TS, Phase 8)"]
    Voice["Telephony / Voice Gateway (Phase 7)"]

    API["AgriConnect Backend (Spring Boot 3, Java 21)"]
    PG[("PostgreSQL 16 + PostGIS + pgvector")]
    Redis[("Redis 7 (OTP, rate limits, cache)")]
    ObjStore[("Object Storage (MinIO / Azure Blob / S3)")]
    Prom["Prometheus + Grafana (optional)"]

    FarmerApp -->|HTTPS / REST / JWT| API
    ShopApp -->|HTTPS / REST / JWT| API
    AdminPortal -->|HTTPS / REST / JWT| API
    Voice -->|Signed Webhooks| API

    API --> PG
    API --> Redis
    API --> ObjStore
    Prom -. scrape /actuator/prometheus .-> API
```

## 4. Backend Module Boundaries

Package root: `com.agriconnect`

| Module | Responsibility | Status |
|--------|---------------|--------|
| `auth` | OTP challenge/verification, JWT issuance & refresh rotation, sessions, `/users/me` | Phase 1 (Implemented) |
| `location` | AP districts, mandals, villages, PostGIS coordinates | Phase 1–2 (Implemented) |
| `farmer` | Farmer profile registration & management | Phase 2 (Implemented) |
| `farm` | Farms, soil types, irrigation types | Phase 2 (Implemented) |
| `field` | Fields belonging to farms, usable area management | Phase 2 (Implemented) |
| `crop` | Crops, varieties, cultivation seasons master data | Phase 2 (Implemented) |
| `cropstage` | Crop growth stage definitions & `field_crop_stage_history` | Phase 2 (Implemented) |
| `cultivation` | Central `field_crops` lifecycle, area validator, history aggregation, farmer dashboard | Phase 2 (Implemented) |
| `cropactivity` | Field/crop activity logging | Phase 2 (Implemented) |
| `fertilizerhistory` | Actual fertilizer applications & treatments (decoupled from orders) | Phase 2 (Implemented) |
| `common` | Config, JWT security, exception handler, `ApiResponse`, audit service, unit converters | Phase 1 (Implemented) |
| `consultation`, `recommendation`, `knowledge`, `ai/*` | RAG consultations, pgvector retrieval, LLM provider abstraction, voice orchestration | Phase 6–7 (Schema ready) |
| `shop`, `product`, `inventory`, `marketplace` | Retailers, licences, pricing, stock movements, favorite shops | Phase 4–5 (Schema ready) |
| `order`, `delivery`, `payment` | Order state machine, stock reservation, shop-managed delivery batches | Phase 5 (Schema ready) |
| `notification`, `admin` | Push/SMS notifications, verification, moderation, audit dashboards | Phase 8 (Schema ready) |

Each active module follows a layered internal structure:
`controller` → `service` → `repository` (+ `entity`, `dto`, `mapper`, `validator`).
Controllers never access repositories directly and never return JPA entities.

## 5. Security Architecture

- **Stateless JWT Access Tokens** (short-lived, HMAC-SHA256) + **rotating Refresh Tokens** (hashed with SHA-256 in `user_sessions`).
- **OTP Authentication**: SHA-256 hashed OTP codes stored in `otp_challenges` with expiry, max attempt cap, and Redis-backed per-phone rate limiting.
- **Role-Based Access Control (RBAC)**: `ROLE_FARMER`, `ROLE_SHOP_OWNER`, `ROLE_ADMIN`, `ROLE_AGRI_EXPERT`.
- **Resource Ownership Enforcement**: Every farm, field, cultivation, and history query/mutation verifies ownership via the authenticated user's `farmer_profile.id` (unless admin).
- **Secrets Management**: Environment variables only; `.env.example` provides placeholders; no real keys committed.
- **Audit Logging**: Important state changes (farmer registration, farm/field/cultivation mutations) record entries in `audit_logs`.

## 6. Localization Architecture

- Primary language: **Telugu (`te`)**
- Secondary language: **English (`en`)**
- Master data tables store both `name_en` and `name_te`.
- Backend error/validation messages use Spring `MessageSource` (`messages.properties` & `messages_te.properties`) honoring `Accept-Language` header.
- Flutter apps use official ARB localization (`app_te.arb`, `app_en.arb`) defaulting to `te`.

## 7. Future AI & Voice Guardrails

- Knowledge chunks store `source_id`, `version`, `verification_status`, and a `vector(1536)` pgvector embedding.
- Only `PUBLISHED` / expert-approved sources may be retrieved for farmer advice.
- AI provider, STT, TTS, and telephony gateways will sit behind interfaces so providers can change without rewriting domain logic.
- All voice orders require explicit farmer confirmation before invoking the same `OrderService` used by mobile apps.
