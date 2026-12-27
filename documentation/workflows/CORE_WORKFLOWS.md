# AgriConnect AI — Core Workflows

## 1. Phase 1–2 Implemented Workflow: Farmer → Farm → Field → Crop Cultivation → History

```mermaid
sequenceDiagram
    actor F as Farmer (Flutter App)
    participant API as Spring Boot API
    participant R as Redis
    participant DB as PostgreSQL

    F->>API: POST /api/v1/auth/send-otp {phoneNumber}
    API->>R: Check rate limit
    API->>DB: Store hashed OTP challenge
    API-->>F: 200 OK (expiresInSeconds)

    F->>API: POST /api/v1/auth/verify-otp {phoneNumber, otp}
    API->>DB: Verify OTP, upsert user + ROLE_FARMER, create session
    API-->>F: 200 OK {accessToken, refreshToken, profileCompleted}

    F->>API: POST /api/v1/farmers {fullName, location, preferredLanguage}
    API->>DB: Create farmer_profiles + audit log
    API-->>F: 201 Created

    F->>API: POST /api/v1/farms {name, totalAreaAcres, location}
    API->>DB: Create farm
    API-->>F: 201 Created

    F->>API: POST /api/v1/farms/{farmId}/fields {name, totalArea, usableArea, unit}
    API->>DB: Validate usableArea <= totalArea, save field
    API-->>F: 201 Created

    F->>API: POST /api/v1/fields/{fieldId}/cultivations (Paddy 2 acres)
    API->>DB: Lock field row, validate active area + 2 <= usableArea
    API->>DB: Insert field_crops (returns field_crop_id) + initial stage history
    API-->>F: 201 Created {fieldCropId}

    F->>API: POST /api/v1/fields/{fieldId}/cultivations (Groundnut 1 acre)
    API->>DB: Validate 2 + 1 <= 3 usable acres -> OK
    API-->>F: 201 Created {new fieldCropId}

    F->>API: POST /api/v1/cultivations/{fieldCropId}/activities
    F->>API: POST /api/v1/cultivations/{fieldCropId}/fertilizer-applications
    F->>API: GET /api/v1/cultivations/{fieldCropId}/history
    API-->>F: Unified chronological crop history
```

## 2. Planned Order State Machine (Phase 5)

```mermaid
stateDiagram-v2
    [*] --> PENDING_SHOP_CONFIRMATION
    PENDING_SHOP_CONFIRMATION --> ACCEPTED
    PENDING_SHOP_CONFIRMATION --> REJECTED
    PENDING_SHOP_CONFIRMATION --> CANCELLED
    ACCEPTED --> PREPARING
    ACCEPTED --> CANCELLED
    PREPARING --> READY_FOR_DISPATCH
    READY_FOR_DISPATCH --> OUT_FOR_DELIVERY
    OUT_FOR_DELIVERY --> DELIVERED
    OUT_FOR_DELIVERY --> DELIVERY_FAILED
    DELIVERED --> COMPLETED
    DELIVERY_FAILED --> OUT_FOR_DELIVERY
    REJECTED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
```

Payment status is tracked independently from order status. Stock is reserved transactionally on order creation and released on `REJECTED` / `CANCELLED`.
