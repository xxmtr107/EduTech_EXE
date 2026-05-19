CREATE TABLE exam_sessions (
    id                  UUID PRIMARY KEY,
    exam_template_id    UUID NOT NULL,
    course_id           UUID NOT NULL,
    student_id          UUID NOT NULL,
    scheduled_start     TIMESTAMPTZ NOT NULL,
    scheduled_end       TIMESTAMPTZ NOT NULL,
    actual_start        TIMESTAMPTZ,
    actual_submit       TIMESTAMPTZ,
    tab_switch_count    INT NOT NULL DEFAULT 0,
    state               VARCHAR(32) NOT NULL,
    violations_json     JSONB NOT NULL DEFAULT '[]',
    grading_result_json JSONB,
    device_id           VARCHAR(128),
    locked              BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version             BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_exam_sessions_student ON exam_sessions (student_id);
CREATE INDEX idx_exam_sessions_state ON exam_sessions (state);
