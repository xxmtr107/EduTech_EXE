CREATE TABLE attendance_overrides_audit (
    id              UUID PRIMARY KEY,
    record_id       UUID NOT NULL,
    student_id      UUID NOT NULL,
    actor_id        UUID,
    previous_status VARCHAR(32),
    new_status      VARCHAR(32) NOT NULL,
    reason          TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_attendance_overrides_record ON attendance_overrides_audit (record_id);
