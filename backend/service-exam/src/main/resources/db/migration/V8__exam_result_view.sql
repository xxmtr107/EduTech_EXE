CREATE TABLE exam_result_view (
    session_id          UUID PRIMARY KEY,
    student_id          UUID NOT NULL,
    course_id           UUID NOT NULL,
    exam_template_id    UUID NOT NULL,
    state               VARCHAR(32) NOT NULL,
    grading_result_json JSONB,
    letter_grade        VARCHAR(8),
    total_score         DOUBLE PRECISION NOT NULL DEFAULT 0,
    max_score           DOUBLE PRECISION NOT NULL DEFAULT 0,
    percentage          DOUBLE PRECISION NOT NULL DEFAULT 0,
    published_at        TIMESTAMPTZ,
    published           BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_exam_result_view_student ON exam_result_view (student_id);
