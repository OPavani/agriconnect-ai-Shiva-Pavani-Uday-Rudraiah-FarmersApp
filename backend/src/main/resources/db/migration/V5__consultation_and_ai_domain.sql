-- ============================================================================
-- V5: Consultation & AI Domain (with pgvector for RAG knowledge retrieval)
--     All crop consultations anchor to field_crop_id.
-- ============================================================================

CREATE TABLE knowledge_sources (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title               VARCHAR(255) NOT NULL,
    authority_name      VARCHAR(180) NOT NULL,
    source_url          TEXT,
    document_version    VARCHAR(40) NOT NULL DEFAULT '1.0',
    language            VARCHAR(10) NOT NULL DEFAULT 'te',
    publication_date    DATE,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    approved_by         UUID REFERENCES users(id),
    published_at        TIMESTAMPTZ,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_knowledge_status CHECK (verification_status IN ('DRAFT', 'UNDER_REVIEW', 'PUBLISHED', 'ARCHIVED'))
);

CREATE TRIGGER trg_knowledge_sources_updated_at
    BEFORE UPDATE ON knowledge_sources
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE knowledge_chunks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id       UUID NOT NULL REFERENCES knowledge_sources(id) ON DELETE CASCADE,
    crop_id         UUID REFERENCES crops(id),
    chunk_index     INT NOT NULL,
    content_text    TEXT NOT NULL,
    metadata_json   JSONB,
    embedding       vector(1536),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_knowledge_chunks_source ON knowledge_chunks (source_id, chunk_index);
CREATE INDEX idx_knowledge_chunks_crop ON knowledge_chunks (crop_id);

CREATE TABLE consultations (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    field_crop_id       UUID NOT NULL REFERENCES field_crops(field_crop_id),
    farmer_id           UUID NOT NULL REFERENCES farmer_profiles(id),
    channel             VARCHAR(20) NOT NULL DEFAULT 'APP_TEXT',
    language            VARCHAR(10) NOT NULL DEFAULT 'te',
    status              VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    summary             TEXT,
    escalated_to_expert BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_consultation_channel CHECK (channel IN ('APP_TEXT', 'APP_VOICE', 'APP_IMAGE', 'PHONE_VOICE')),
    CONSTRAINT chk_consultation_status CHECK (status IN ('OPEN', 'AWAITING_FARMER_INFO', 'RECOMMENDED', 'ESCALATED', 'CLOSED'))
);

CREATE INDEX idx_consultations_field_crop ON consultations (field_crop_id, created_at DESC);
CREATE INDEX idx_consultations_farmer ON consultations (farmer_id, created_at DESC);
CREATE TRIGGER trg_consultations_updated_at
    BEFORE UPDATE ON consultations
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE consultation_messages (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consultation_id     UUID NOT NULL REFERENCES consultations(id) ON DELETE CASCADE,
    sender_type         VARCHAR(30) NOT NULL,
    message_type        VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    content_text        TEXT,
    media_storage_key   TEXT,
    detected_language   VARCHAR(10),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_msg_sender CHECK (sender_type IN ('FARMER', 'AI', 'EXPERT', 'SYSTEM')),
    CONSTRAINT chk_msg_type CHECK (message_type IN ('TEXT', 'AUDIO', 'IMAGE'))
);

CREATE INDEX idx_consultation_messages_consult ON consultation_messages (consultation_id, created_at ASC);

CREATE TABLE crop_symptoms (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consultation_id UUID NOT NULL REFERENCES consultations(id) ON DELETE CASCADE,
    field_crop_id   UUID NOT NULL REFERENCES field_crops(field_crop_id),
    symptom_text    VARCHAR(255) NOT NULL,
    severity        VARCHAR(20),
    observed_part   VARCHAR(80),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_crop_symptoms_field_crop ON crop_symptoms (field_crop_id);

CREATE TABLE ai_recommendations (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consultation_id         UUID NOT NULL REFERENCES consultations(id),
    field_crop_id           UUID NOT NULL REFERENCES field_crops(field_crop_id),
    summary_text            TEXT NOT NULL,
    possible_causes_json    JSONB,
    follow_up_questions_json JSONB,
    fertilizer_needed       BOOLEAN,
    confidence_score        NUMERIC(4, 3),
    source_ids_json         JSONB,
    source_version          VARCHAR(60),
    model_identifier        VARCHAR(120),
    safety_checked          BOOLEAN NOT NULL DEFAULT FALSE,
    requires_expert_review  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ai_recommendations_field_crop ON ai_recommendations (field_crop_id, created_at DESC);

CREATE TABLE recommendation_actions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recommendation_id   UUID NOT NULL REFERENCES ai_recommendations(id) ON DELETE CASCADE,
    action_order        INT NOT NULL,
    action_text         TEXT NOT NULL,
    action_type         VARCHAR(40) NOT NULL DEFAULT 'ADVISORY',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE recommendation_products (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recommendation_id   UUID NOT NULL REFERENCES ai_recommendations(id) ON DELETE CASCADE,
    product_name        VARCHAR(180) NOT NULL,
    category_hint       VARCHAR(80),
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE expert_reviews (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recommendation_id   UUID NOT NULL REFERENCES ai_recommendations(id),
    consultation_id     UUID NOT NULL REFERENCES consultations(id),
    expert_user_id      UUID REFERENCES users(id),
    decision            VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    expert_notes        TEXT,
    reviewed_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_expert_decision CHECK (decision IN ('PENDING', 'APPROVED', 'REVISED', 'REJECTED'))
);

CREATE TRIGGER trg_expert_reviews_updated_at
    BEFORE UPDATE ON expert_reviews
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
