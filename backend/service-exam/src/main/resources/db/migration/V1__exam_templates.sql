CREATE TABLE exam_templates (
    id                  UUID PRIMARY KEY,
    course_id           UUID NOT NULL,
    question_bank_id    UUID NOT NULL,
    title               VARCHAR(255) NOT NULL,
    duration_minutes    INT NOT NULL,
    question_count      INT NOT NULL,
    scheduled_start     TIMESTAMPTZ NOT NULL,
    scheduled_end       TIMESTAMPTZ NOT NULL,
    published           BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
