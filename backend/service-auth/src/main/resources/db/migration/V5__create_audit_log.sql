CREATE TABLE audit_log (
    id           UUID PRIMARY KEY,
    entity_type  VARCHAR(128) NOT NULL,
    entity_id    VARCHAR(128) NOT NULL,
    action       VARCHAR(128) NOT NULL,
    actor_id     UUID,
    before_state JSONB,
    after_state  JSONB,
    ip_address   VARCHAR(64),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_log_entity ON audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_log_actor ON audit_log (actor_id);
