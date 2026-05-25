-- V3: Tenant Admin, Notifications & Faculties Module
-- Run manually after application startup (ddl-auto:update handles entity columns).

-- ─── New Columns (handled by Hibernate ddl-auto:update) ───────────────────────
-- events.status          VARCHAR(30) DEFAULT 'DRAFT'
-- events.tenant_id       UUID REFERENCES tenants(id)
-- organizer_profiles.approval_status VARCHAR(30) DEFAULT 'PENDING'
-- NOTE: After adding columns, run the following data migrations:
--   UPDATE events SET status = 'PUBLISHED' WHERE deleted_at IS NULL;
--   UPDATE events SET tenant_id = (
--       SELECT t.id FROM tenants t
--       INNER JOIN organizers o ON o.tenant_id = t.id::text
--       WHERE o.id = events.organizer_id LIMIT 1
--   ) WHERE tenant_id IS NULL;
--   UPDATE organizer_profiles SET approval_status = 'APPROVED' WHERE approval_status IS NULL;

-- ─── Table: faculties ─────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS faculties (
    id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id  UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name       VARCHAR(255) NOT NULL,
    code       VARCHAR(50),
    active     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, name)
);

-- ─── Table: notifications ─────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS notifications (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id      UUID NOT NULL,
    title        VARCHAR(255) NOT NULL,
    message      TEXT NOT NULL,
    type         VARCHAR(50) NOT NULL,
    reference_id UUID,
    is_read      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_notifications_user_id ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user_unread ON notifications(user_id, is_read);

-- ─── Table: organizer_disputes ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS organizer_disputes (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id     UUID NOT NULL REFERENCES tenants(id),
    organizer_id  UUID NOT NULL REFERENCES organizers(id),
    reporter_id   UUID NOT NULL,
    subject       VARCHAR(255) NOT NULL,
    description   TEXT,
    status        VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_disputes_tenant_id ON organizer_disputes(tenant_id);
