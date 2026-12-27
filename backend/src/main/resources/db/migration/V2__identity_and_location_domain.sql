-- ============================================================================
-- V2: Identity & Location domains (with PostGIS geography column)
-- ============================================================================

CREATE TABLE users (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone_number        VARCHAR(20) NOT NULL UNIQUE,
    full_name           VARCHAR(150),
    email               VARCHAR(180),
    preferred_language  VARCHAR(10) NOT NULL DEFAULT 'te',
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    phone_verified      BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at       TIMESTAMPTZ,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_users_language CHECK (preferred_language IN ('te', 'en')),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DEACTIVATED'))
);

CREATE INDEX idx_users_phone ON users (phone_number);
CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE user_roles (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_name   VARCHAR(40) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_user_roles_user_role UNIQUE (user_id, role_name),
    CONSTRAINT chk_user_roles_name CHECK (role_name IN ('ROLE_FARMER', 'ROLE_SHOP_OWNER', 'ROLE_ADMIN', 'ROLE_AGRI_EXPERT'))
);

CREATE INDEX idx_user_roles_user ON user_roles (user_id);

CREATE TABLE admin_users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    department      VARCHAR(100),
    designation     VARCHAR(100),
    specialization  VARCHAR(150),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_admin_users_updated_at
    BEFORE UPDATE ON admin_users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE user_sessions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    refresh_token_hash  VARCHAR(128) NOT NULL UNIQUE,
    device_info         VARCHAR(255),
    ip_address          VARCHAR(64),
    expires_at          TIMESTAMPTZ NOT NULL,
    revoked_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_sessions_user ON user_sessions (user_id);
CREATE INDEX idx_user_sessions_expires ON user_sessions (expires_at);

CREATE TABLE otp_challenges (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone_number    VARCHAR(20) NOT NULL,
    otp_hash        VARCHAR(128) NOT NULL,
    purpose         VARCHAR(30) NOT NULL DEFAULT 'LOGIN',
    attempts        INT NOT NULL DEFAULT 0,
    max_attempts    INT NOT NULL DEFAULT 5,
    expires_at      TIMESTAMPTZ NOT NULL,
    verified_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_otp_challenges_phone_created ON otp_challenges (phone_number, created_at DESC);

-- Location domain (Andhra Pradesh hierarchy)
CREATE TABLE districts (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    state_code  VARCHAR(10) NOT NULL DEFAULT 'AP',
    code        VARCHAR(30) NOT NULL UNIQUE,
    name_en     VARCHAR(120) NOT NULL,
    name_te     VARCHAR(160) NOT NULL,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_districts_updated_at
    BEFORE UPDATE ON districts
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE mandals (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    district_id UUID NOT NULL REFERENCES districts(id),
    code        VARCHAR(40) NOT NULL UNIQUE,
    name_en     VARCHAR(120) NOT NULL,
    name_te     VARCHAR(160) NOT NULL,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mandals_district ON mandals (district_id);
CREATE TRIGGER trg_mandals_updated_at
    BEFORE UPDATE ON mandals
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE villages (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    mandal_id   UUID NOT NULL REFERENCES mandals(id),
    code        VARCHAR(50) NOT NULL UNIQUE,
    name_en     VARCHAR(120) NOT NULL,
    name_te     VARCHAR(160) NOT NULL,
    pincode     VARCHAR(10),
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_villages_mandal ON villages (mandal_id);
CREATE TRIGGER trg_villages_updated_at
    BEFORE UPDATE ON villages
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE locations (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    district_id     UUID REFERENCES districts(id),
    mandal_id       UUID REFERENCES mandals(id),
    village_id      UUID REFERENCES villages(id),
    address_line    TEXT,
    landmark        VARCHAR(200),
    pincode         VARCHAR(10),
    latitude        NUMERIC(10, 7),
    longitude       NUMERIC(10, 7),
    geom            geography(Point, 4326),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION sync_location_geom()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.latitude IS NOT NULL AND NEW.longitude IS NOT NULL THEN
        NEW.geom = ST_SetSRID(ST_MakePoint(NEW.longitude::double precision, NEW.latitude::double precision), 4326)::geography;
    ELSE
        NEW.geom = NULL;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_locations_geom
    BEFORE INSERT OR UPDATE OF latitude, longitude ON locations
    FOR EACH ROW EXECUTE FUNCTION sync_location_geom();

CREATE TRIGGER trg_locations_updated_at
    BEFORE UPDATE ON locations
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE INDEX idx_locations_geom ON locations USING GIST (geom);
CREATE INDEX idx_locations_district_mandal ON locations (district_id, mandal_id, village_id);

CREATE TABLE farmer_profiles (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    farmer_code         VARCHAR(40) NOT NULL UNIQUE,
    full_name           VARCHAR(150) NOT NULL,
    preferred_language  VARCHAR(10) NOT NULL DEFAULT 'te',
    location_id         UUID REFERENCES locations(id),
    experience_years    INT,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_farmer_language CHECK (preferred_language IN ('te', 'en')),
    CONSTRAINT chk_farmer_experience CHECK (experience_years IS NULL OR experience_years >= 0)
);

CREATE INDEX idx_farmer_profiles_location ON farmer_profiles (location_id);
CREATE TRIGGER trg_farmer_profiles_updated_at
    BEFORE UPDATE ON farmer_profiles
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE shop_owners (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    owner_name      VARCHAR(150) NOT NULL,
    alternate_phone VARCHAR(20),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_shop_owners_updated_at
    BEFORE UPDATE ON shop_owners
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
