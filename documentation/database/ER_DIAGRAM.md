# AgriConnect AI — Database Entity-Relationship Diagram

The database uses **PostgreSQL 16** with **PostGIS** (spatial indexing for locations/shops/farms) and **pgvector** (embeddings for verified agricultural knowledge retrieval).

The central business entity is **`field_crops`** (`field_crop_id`).

```mermaid
erDiagram
    %% Identity Domain
    users ||--o{ user_roles : has
    users ||--o| farmer_profiles : "is farmer"
    users ||--o| shop_owners : "owns shops"
    users ||--o| admin_users : "is admin/expert"
    users ||--o{ user_sessions : authenticates
    users ||--o{ otp_challenges : verifies

    %% Location Domain
    districts ||--o{ mandals : contains
    mandals ||--o{ villages : contains
    districts ||--o{ locations : locates
    mandals ||--o{ locations : locates
    villages ||--o{ locations : locates
    locations ||--o{ farmer_profiles : resides_at
    locations ||--o{ farms : located_at
    locations ||--o{ shops : located_at

    %% Farm & Field Domain
    farmer_profiles ||--o{ farms : owns
    farms ||--o{ fields : contains
    soil_types ||--o{ fields : classifies
    irrigation_types ||--o{ fields : irrigates

    %% Central Crop Cultivation Domain
    fields ||--o{ field_crops : hosts
    crops ||--o{ crop_varieties : has_varieties
    crops ||--o{ crop_stages : defines_stages
    crops ||--o{ field_crops : grown_in
    crop_varieties ||--o{ field_crops : variety_used
    cultivation_seasons ||--o{ field_crops : planted_in
    crop_stages ||--o{ field_crops : current_stage

    field_crops ||--o{ field_crop_stage_history : tracks_stages
    crop_stages ||--o{ field_crop_stage_history : stage
    field_crops ||--o{ crop_activity_history : logs_activities
    field_crops ||--o{ fertilizer_application_history : logs_applications
    field_crops ||--o{ treatment_history : logs_treatments

    %% Consultation & AI Domain
    field_crops ||--o{ consultations : context_for
    farmer_profiles ||--o{ consultations : initiates
    consultations ||--o{ consultation_messages : contains
    consultations ||--o{ crop_symptoms : records
    consultations ||--o{ ai_recommendations : produces
    ai_recommendations ||--o{ recommendation_actions : suggests
    ai_recommendations ||--o{ recommendation_products : references
    ai_recommendations ||--o{ expert_reviews : reviewed_by
    knowledge_sources ||--o{ knowledge_chunks : chunked_into

    %% Marketplace Domain
    shop_owners ||--o{ shops : operates
    shops ||--o{ shop_licences : licensed_by
    product_categories ||--o{ products : categorizes
    products ||--o{ shop_products : stocked_as
    shops ||--o{ shop_products : lists
    shop_products ||--o{ inventory_movements : tracks_stock
    farmer_profiles ||--o{ farmer_shops : favorites
    shops ||--o{ farmer_shops : favorited_by

    %% Order & Delivery Domain
    farmer_profiles ||--o{ orders : places
    shops ||--o{ orders : fulfills
    orders ||--o{ order_items : contains
    shop_products ||--o{ order_items : snapshot_of
    orders ||--o{ order_status_history : audits
    shops ||--o{ shop_delivery_slots : configures
    shops ||--o{ delivery_batches : creates
    orders ||--o{ deliveries : delivered_via
    delivery_batches ||--o{ deliveries : groups
    orders ||--o{ payments : paid_by

    %% Communication Domain
    farmer_profiles ||--o{ ai_calls : participates
    ai_calls ||--o{ call_consents : records_consent
    ai_calls ||--o{ voice_sessions : runs
    field_crops ||--o{ voice_sessions : discusses
    voice_sessions ||--o{ voice_session_events : emits
    users ||--o{ notifications : receives
    users ||--o{ notification_preferences : configures

    %% Key Entities
    field_crops {
        uuid field_crop_id PK
        uuid field_id FK
        uuid crop_id FK
        uuid variety_id FK
        uuid season_id FK
        uuid current_stage_id FK
        numeric cultivated_area
        varchar area_unit
        numeric cultivated_area_acres
        date sowing_date
        date expected_harvest_date
        varchar status
        boolean is_active
    }

    fields {
        uuid id PK
        uuid farm_id FK
        varchar name
        numeric total_area
        numeric usable_area
        varchar area_unit
        numeric usable_area_acres
        uuid soil_type_id FK
        uuid irrigation_type_id FK
    }

    farms {
        uuid id PK
        uuid farmer_id FK
        varchar name
        uuid location_id FK
        numeric total_area_acres
        boolean is_active
    }

    fertilizer_application_history {
        uuid id PK
        uuid field_crop_id FK
        varchar product_name
        numeric quantity
        varchar quantity_unit
        date application_date
        varchar method
    }

    orders {
        uuid id PK
        varchar idempotency_key UK
        uuid farmer_id FK
        uuid shop_id FK
        varchar order_status
        varchar payment_status
        numeric total_amount
    }
```

## Key Design Rules

1. **Primary Keys**: UUIDs (`gen_random_uuid()`) for all externally exposed entities; `field_crops` uses explicit `field_crop_id` as its PK.
2. **Area Normalization**: Farms, fields, and cultivations store both user-entered unit/value and normalized `*_acres` (`NUMERIC(10,4)`) so overlap checks across mixed units (acres, hectares, cents, guntas) are exact.
3. **Purchase vs. Application Separation**: `order_items` has zero trigger or automatic link into `fertilizer_application_history`.
4. **Spatial Indexing**: `locations.geom` (`geography(Point, 4326)`) uses a GiST index maintained by a DB trigger from `latitude` and `longitude`.
5. **Vector Indexing**: `knowledge_chunks.embedding` uses `vector(1536)` (pgvector) ready for RAG retrieval.
6. **Financial Precision**: All prices, totals, and payments use `NUMERIC(14,2)`.
7. **Soft Deletion & Auditing**: Business records carry `is_active`, `deleted_at`, `created_at`, and `updated_at`.
