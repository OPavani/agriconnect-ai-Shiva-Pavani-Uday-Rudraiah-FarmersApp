-- ============================================================================
-- V6: Marketplace, Order, Delivery, Payment & Communication Domains
--     IMPORTANT: Orders never auto-create fertilizer_application_history rows.
-- ============================================================================

-- Marketplace domain
CREATE TABLE shops (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_owner_id       UUID NOT NULL REFERENCES shop_owners(id),
    name                VARCHAR(180) NOT NULL,
    description         TEXT,
    phone_number        VARCHAR(20) NOT NULL,
    location_id         UUID REFERENCES locations(id),
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    verified_at         TIMESTAMPTZ,
    verified_by         UUID REFERENCES users(id),
    rejection_reason    TEXT,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_shop_verification CHECK (verification_status IN ('PENDING_VERIFICATION', 'APPROVED', 'REJECTED', 'SUSPENDED'))
);

CREATE INDEX idx_shops_owner ON shops (shop_owner_id);
CREATE INDEX idx_shops_status ON shops (verification_status) WHERE deleted_at IS NULL;
CREATE TRIGGER trg_shops_updated_at
    BEFORE UPDATE ON shops
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE shop_licences (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id             UUID NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    licence_type        VARCHAR(60) NOT NULL,
    licence_number      VARCHAR(100) NOT NULL,
    issuing_authority   VARCHAR(150),
    valid_from          DATE,
    valid_until         DATE,
    document_storage_key TEXT,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE product_categories (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50) NOT NULL UNIQUE,
    name_en     VARCHAR(120) NOT NULL,
    name_te     VARCHAR(160) NOT NULL,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Sample product categories
INSERT INTO product_categories (code, name_en, name_te) VALUES
    ('SEEDS', 'Seeds', 'విత్తనాలు'),
    ('FERTILIZERS', 'Fertilizers', 'ఎరువులు'),
    ('MICRONUTRIENTS', 'Micronutrients', 'సూక్ష్మ పోషకాలు'),
    ('CROP_PROTECTION', 'Crop Protection', 'సస్య రక్షణ'),
    ('BIO_INPUTS', 'Bio Inputs', 'జీవ ఎరువులు / మందులు'),
    ('EQUIPMENT', 'Farm Equipment & Tools', 'వ్యవసాయ పరికరాలు');

CREATE TABLE products (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id     UUID NOT NULL REFERENCES product_categories(id),
    sku             VARCHAR(80) NOT NULL UNIQUE,
    name_en         VARCHAR(180) NOT NULL,
    name_te         VARCHAR(220) NOT NULL,
    brand           VARCHAR(120),
    unit_label      VARCHAR(40) NOT NULL,
    description     TEXT,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE shop_products (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id             UUID NOT NULL REFERENCES shops(id),
    product_id          UUID NOT NULL REFERENCES products(id),
    unit_price          NUMERIC(14, 2) NOT NULL,
    mrp                 NUMERIC(14, 2),
    stock_quantity      INT NOT NULL DEFAULT 0,
    reserved_quantity   INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 5,
    is_available        BOOLEAN NOT NULL DEFAULT TRUE,
    version             BIGINT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_shop_products_shop_product UNIQUE (shop_id, product_id),
    CONSTRAINT chk_shop_products_price CHECK (unit_price >= 0),
    CONSTRAINT chk_shop_products_stock CHECK (stock_quantity >= 0 AND reserved_quantity >= 0 AND reserved_quantity <= stock_quantity)
);

CREATE INDEX idx_shop_products_shop ON shop_products (shop_id);
CREATE TRIGGER trg_shop_products_updated_at
    BEFORE UPDATE ON shop_products
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE inventory_movements (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_product_id     UUID NOT NULL REFERENCES shop_products(id),
    movement_type       VARCHAR(30) NOT NULL,
    quantity_delta      INT NOT NULL,
    reference_type      VARCHAR(40),
    reference_id        UUID,
    notes               TEXT,
    created_by          UUID REFERENCES users(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_inventory_movements_sp ON inventory_movements (shop_product_id, created_at DESC);

CREATE TABLE farmer_shops (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    farmer_id   UUID NOT NULL REFERENCES farmer_profiles(id) ON DELETE CASCADE,
    shop_id     UUID NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    is_default  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_farmer_shops UNIQUE (farmer_id, shop_id)
);

-- Order and Delivery domain
CREATE TABLE shop_delivery_slots (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id         UUID NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    slot_label      VARCHAR(100) NOT NULL,
    day_of_week     INT,
    start_time      TIME NOT NULL,
    end_time        TIME NOT NULL,
    max_orders      INT NOT NULL DEFAULT 20,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE orders (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number        VARCHAR(40) NOT NULL UNIQUE,
    idempotency_key     VARCHAR(100) NOT NULL UNIQUE,
    farmer_id           UUID NOT NULL REFERENCES farmer_profiles(id),
    shop_id             UUID NOT NULL REFERENCES shops(id),
    delivery_slot_id    UUID REFERENCES shop_delivery_slots(id),
    delivery_location_id UUID REFERENCES locations(id),
    order_status        VARCHAR(40) NOT NULL DEFAULT 'PENDING_SHOP_CONFIRMATION',
    payment_status      VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    subtotal_amount     NUMERIC(14, 2) NOT NULL,
    delivery_fee        NUMERIC(14, 2) NOT NULL DEFAULT 0,
    total_amount        NUMERIC(14, 2) NOT NULL,
    cancellation_reason TEXT,
    placed_via          VARCHAR(20) NOT NULL DEFAULT 'APP',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_orders_status CHECK (order_status IN (
        'PENDING_SHOP_CONFIRMATION', 'ACCEPTED', 'PREPARING', 'READY_FOR_DISPATCH',
        'OUT_FOR_DELIVERY', 'DELIVERED', 'COMPLETED', 'REJECTED', 'CANCELLED', 'DELIVERY_FAILED'
    )),
    CONSTRAINT chk_orders_payment_status CHECK (payment_status IN ('PENDING', 'AUTHORIZED', 'PAID', 'FAILED', 'REFUNDED', 'COD_PENDING')),
    CONSTRAINT chk_orders_amounts CHECK (subtotal_amount >= 0 AND delivery_fee >= 0 AND total_amount >= 0)
);

CREATE INDEX idx_orders_farmer ON orders (farmer_id, created_at DESC);
CREATE INDEX idx_orders_shop ON orders (shop_id, order_status, created_at DESC);
CREATE TRIGGER trg_orders_updated_at
    BEFORE UPDATE ON orders
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE order_items (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id                UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    shop_product_id         UUID NOT NULL REFERENCES shop_products(id),
    product_name_snapshot   VARCHAR(180) NOT NULL,
    unit_price_snapshot     NUMERIC(14, 2) NOT NULL,
    quantity                INT NOT NULL,
    line_total              NUMERIC(14, 2) NOT NULL,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_order_items_qty CHECK (quantity > 0)
);

CREATE TABLE order_status_history (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id        UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    from_status     VARCHAR(40),
    to_status       VARCHAR(40) NOT NULL,
    changed_by      UUID REFERENCES users(id),
    notes           TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_order_status_history_order ON order_status_history (order_id, created_at DESC);

CREATE TABLE delivery_batches (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id         UUID NOT NULL REFERENCES shops(id),
    batch_code      VARCHAR(50) NOT NULL UNIQUE,
    driver_name     VARCHAR(120),
    driver_phone    VARCHAR(20),
    status          VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
    dispatched_at   TIMESTAMPTZ,
    completed_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE deliveries (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id            UUID NOT NULL UNIQUE REFERENCES orders(id),
    shop_id             UUID NOT NULL REFERENCES shops(id),
    delivery_batch_id   UUID REFERENCES delivery_batches(id),
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    dispatched_at       TIMESTAMPTZ,
    delivered_at        TIMESTAMPTZ,
    failure_reason      TEXT,
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE payments (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id            UUID NOT NULL REFERENCES orders(id),
    payment_method      VARCHAR(30) NOT NULL,
    provider_reference  VARCHAR(120),
    amount              NUMERIC(14, 2) NOT NULL,
    currency            VARCHAR(10) NOT NULL DEFAULT 'INR',
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    paid_at             TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_payments_amount CHECK (amount >= 0)
);

-- Communication domain
CREATE TABLE ai_calls (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    farmer_id           UUID REFERENCES farmer_profiles(id),
    phone_number        VARCHAR(20) NOT NULL,
    direction           VARCHAR(20) NOT NULL,
    provider_name       VARCHAR(50),
    provider_call_id    VARCHAR(120),
    status              VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
    language            VARCHAR(10) NOT NULL DEFAULT 'te',
    started_at          TIMESTAMPTZ,
    ended_at            TIMESTAMPTZ,
    duration_seconds    INT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_ai_calls_dir CHECK (direction IN ('INCOMING', 'OUTGOING'))
);

CREATE TABLE call_consents (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    call_id             UUID NOT NULL REFERENCES ai_calls(id) ON DELETE CASCADE,
    recording_disclosed BOOLEAN NOT NULL DEFAULT FALSE,
    consent_granted     BOOLEAN NOT NULL DEFAULT FALSE,
    opt_out_requested   BOOLEAN NOT NULL DEFAULT FALSE,
    captured_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE voice_sessions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    call_id         UUID NOT NULL REFERENCES ai_calls(id) ON DELETE CASCADE,
    field_crop_id   UUID REFERENCES field_crops(field_crop_id),
    session_state   VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    context_json    JSONB,
    started_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ended_at        TIMESTAMPTZ
);

CREATE TABLE voice_session_events (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id      UUID NOT NULL REFERENCES voice_sessions(id) ON DELETE CASCADE,
    event_type      VARCHAR(50) NOT NULL,
    payload_json    JSONB,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    channel         VARCHAR(20) NOT NULL,
    title           VARCHAR(180) NOT NULL,
    body            TEXT NOT NULL,
    reference_type  VARCHAR(50),
    reference_id    UUID,
    read_at         TIMESTAMPTZ,
    sent_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user ON notifications (user_id, created_at DESC);

CREATE TABLE notification_preferences (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    push_enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    sms_enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    voice_enabled   BOOLEAN NOT NULL DEFAULT FALSE,
    language        VARCHAR(10) NOT NULL DEFAULT 'te',
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
