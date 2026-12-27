-- ============================================================================
-- V3: Farm, Field & Crop-Centric Cultivation Domain
--     Central business entity: field_crops (PK = field_crop_id)
-- ============================================================================

CREATE TABLE soil_types (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(40) NOT NULL UNIQUE,
    name_en     VARCHAR(100) NOT NULL,
    name_te     VARCHAR(140) NOT NULL,
    description TEXT,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE irrigation_types (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(40) NOT NULL UNIQUE,
    name_en     VARCHAR(100) NOT NULL,
    name_te     VARCHAR(140) NOT NULL,
    description TEXT,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE farms (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    farmer_id           UUID NOT NULL REFERENCES farmer_profiles(id),
    name                VARCHAR(150) NOT NULL,
    location_id         UUID REFERENCES locations(id),
    total_area          NUMERIC(10, 4) NOT NULL,
    area_unit           VARCHAR(20) NOT NULL DEFAULT 'ACRE',
    total_area_acres    NUMERIC(10, 4) NOT NULL,
    survey_number       VARCHAR(80),
    ownership_type      VARCHAR(40) NOT NULL DEFAULT 'OWNED',
    notes               TEXT,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_farms_total_area CHECK (total_area > 0 AND total_area_acres > 0),
    CONSTRAINT chk_farms_area_unit CHECK (area_unit IN ('ACRE', 'HECTARE', 'CENT', 'GUNTA')),
    CONSTRAINT chk_farms_ownership CHECK (ownership_type IN ('OWNED', 'LEASED', 'SHARED'))
);

CREATE INDEX idx_farms_farmer ON farms (farmer_id) WHERE deleted_at IS NULL;
CREATE TRIGGER trg_farms_updated_at
    BEFORE UPDATE ON farms
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE fields (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    farm_id             UUID NOT NULL REFERENCES farms(id),
    name                VARCHAR(150) NOT NULL,
    total_area          NUMERIC(10, 4) NOT NULL,
    usable_area         NUMERIC(10, 4) NOT NULL,
    area_unit           VARCHAR(20) NOT NULL DEFAULT 'ACRE',
    total_area_acres    NUMERIC(10, 4) NOT NULL,
    usable_area_acres   NUMERIC(10, 4) NOT NULL,
    soil_type_id        UUID REFERENCES soil_types(id),
    irrigation_type_id  UUID REFERENCES irrigation_types(id),
    survey_subdivision  VARCHAR(80),
    notes               TEXT,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_fields_area CHECK (total_area > 0 AND usable_area > 0 AND usable_area <= total_area),
    CONSTRAINT chk_fields_area_acres CHECK (total_area_acres > 0 AND usable_area_acres > 0 AND usable_area_acres <= total_area_acres),
    CONSTRAINT chk_fields_area_unit CHECK (area_unit IN ('ACRE', 'HECTARE', 'CENT', 'GUNTA'))
);

CREATE INDEX idx_fields_farm ON fields (farm_id) WHERE deleted_at IS NULL;
CREATE TRIGGER trg_fields_updated_at
    BEFORE UPDATE ON fields
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Crop master data
CREATE TABLE crops (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code                VARCHAR(40) NOT NULL UNIQUE,
    name_en             VARCHAR(120) NOT NULL,
    name_te             VARCHAR(160) NOT NULL,
    scientific_name     VARCHAR(160),
    category            VARCHAR(50) NOT NULL,
    typical_duration_days INT,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE crop_varieties (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crop_id         UUID NOT NULL REFERENCES crops(id),
    code            VARCHAR(60) NOT NULL UNIQUE,
    name_en         VARCHAR(150) NOT NULL,
    name_te         VARCHAR(180) NOT NULL,
    duration_days   INT,
    is_sample_data  BOOLEAN NOT NULL DEFAULT TRUE,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_crop_varieties_crop ON crop_varieties (crop_id);

CREATE TABLE cultivation_seasons (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(30) NOT NULL UNIQUE,
    name_en     VARCHAR(80) NOT NULL,
    name_te     VARCHAR(120) NOT NULL,
    start_month INT,
    end_month   INT,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE crop_stages (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crop_id         UUID NOT NULL REFERENCES crops(id),
    code            VARCHAR(60) NOT NULL,
    name_en         VARCHAR(120) NOT NULL,
    name_te         VARCHAR(160) NOT NULL,
    sequence_order  INT NOT NULL,
    typical_day_from INT,
    typical_day_to  INT,
    description_en  TEXT,
    description_te  TEXT,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_crop_stages_crop_code UNIQUE (crop_id, code),
    CONSTRAINT uk_crop_stages_crop_seq UNIQUE (crop_id, sequence_order)
);

CREATE INDEX idx_crop_stages_crop ON crop_stages (crop_id, sequence_order);

-- CENTRAL BUSINESS ENTITY: field_crops
CREATE TABLE field_crops (
    field_crop_id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    field_id                UUID NOT NULL REFERENCES fields(id),
    crop_id                 UUID NOT NULL REFERENCES crops(id),
    variety_id              UUID REFERENCES crop_varieties(id),
    season_id               UUID REFERENCES cultivation_seasons(id),
    season_year             INT,
    current_stage_id        UUID REFERENCES crop_stages(id),
    cultivated_area         NUMERIC(10, 4) NOT NULL,
    area_unit               VARCHAR(20) NOT NULL DEFAULT 'ACRE',
    cultivated_area_acres   NUMERIC(10, 4) NOT NULL,
    sowing_date             DATE NOT NULL,
    expected_harvest_date   DATE,
    actual_harvest_date     DATE,
    status                  VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    notes                   TEXT,
    is_active               BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at              TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_field_crops_area CHECK (cultivated_area > 0 AND cultivated_area_acres > 0),
    CONSTRAINT chk_field_crops_area_unit CHECK (area_unit IN ('ACRE', 'HECTARE', 'CENT', 'GUNTA')),
    CONSTRAINT chk_field_crops_status CHECK (status IN ('PLANNED', 'ACTIVE', 'HARVESTED', 'FAILED', 'CANCELLED')),
    CONSTRAINT chk_field_crops_dates CHECK (expected_harvest_date IS NULL OR expected_harvest_date >= sowing_date)
);

CREATE INDEX idx_field_crops_field_status ON field_crops (field_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_field_crops_crop ON field_crops (crop_id);
CREATE INDEX idx_field_crops_season ON field_crops (season_id, season_year);
CREATE TRIGGER trg_field_crops_updated_at
    BEFORE UPDATE ON field_crops
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Crop history tables — all anchored to field_crop_id
CREATE TABLE field_crop_stage_history (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    field_crop_id   UUID NOT NULL REFERENCES field_crops(field_crop_id),
    stage_id        UUID NOT NULL REFERENCES crop_stages(id),
    observed_date   DATE NOT NULL,
    notes           TEXT,
    recorded_by     UUID REFERENCES users(id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_stage_history_field_crop ON field_crop_stage_history (field_crop_id, observed_date DESC);

CREATE TABLE crop_activity_history (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    field_crop_id   UUID NOT NULL REFERENCES field_crops(field_crop_id),
    activity_type   VARCHAR(50) NOT NULL,
    activity_date   DATE NOT NULL,
    description     TEXT NOT NULL,
    cost_amount     NUMERIC(14, 2),
    recorded_by     UUID REFERENCES users(id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_activity_cost CHECK (cost_amount IS NULL OR cost_amount >= 0)
);

CREATE INDEX idx_activity_history_field_crop ON crop_activity_history (field_crop_id, activity_date DESC);
CREATE TRIGGER trg_crop_activity_history_updated_at
    BEFORE UPDATE ON crop_activity_history
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Actual fertilizer applications (completely decoupled from marketplace orders/purchases)
CREATE TABLE fertilizer_application_history (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    field_crop_id       UUID NOT NULL REFERENCES field_crops(field_crop_id),
    fertilizer_name     VARCHAR(160) NOT NULL,
    brand_name          VARCHAR(160),
    quantity            NUMERIC(10, 3) NOT NULL,
    quantity_unit       VARCHAR(30) NOT NULL,
    application_method  VARCHAR(60),
    application_date    DATE NOT NULL,
    notes               TEXT,
    recorded_by         UUID REFERENCES users(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_fert_qty CHECK (quantity > 0),
    CONSTRAINT chk_fert_unit CHECK (quantity_unit IN ('KG', 'GRAM', 'LITRE', 'ML', 'BAG', 'TONNE'))
);

CREATE INDEX idx_fert_history_field_crop ON fertilizer_application_history (field_crop_id, application_date DESC);
CREATE TRIGGER trg_fert_history_updated_at
    BEFORE UPDATE ON fertilizer_application_history
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE treatment_history (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    field_crop_id       UUID NOT NULL REFERENCES field_crops(field_crop_id),
    treatment_type      VARCHAR(60) NOT NULL,
    product_name        VARCHAR(160) NOT NULL,
    target_issue        VARCHAR(200),
    quantity            NUMERIC(10, 3),
    quantity_unit       VARCHAR(30),
    application_method  VARCHAR(60),
    treatment_date      DATE NOT NULL,
    outcome_notes       TEXT,
    recorded_by         UUID REFERENCES users(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_treat_qty CHECK (quantity IS NULL OR quantity > 0)
);

CREATE INDEX idx_treatment_history_field_crop ON treatment_history (field_crop_id, treatment_date DESC);
CREATE TRIGGER trg_treatment_history_updated_at
    BEFORE UPDATE ON treatment_history
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
