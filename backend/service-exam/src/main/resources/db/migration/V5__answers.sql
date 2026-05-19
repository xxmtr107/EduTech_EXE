CREATE TABLE answers (
    id              UUID PRIMARY KEY,
    session_id      UUID NOT NULL REFERENCES exam_sessions(id),
    question_id     UUID NOT NULL,
    student_id      UUID NOT NULL,
    student_answer  TEXT,
    saved_at        TIMESTAMPTZ,
    idempotency_key VARCHAR(255),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_answer_session_question UNIQUE (session_id, question_id)
);
