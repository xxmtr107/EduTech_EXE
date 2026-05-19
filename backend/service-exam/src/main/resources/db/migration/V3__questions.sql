CREATE TABLE questions (
    id              UUID PRIMARY KEY,
    bank_id         UUID NOT NULL REFERENCES question_banks(id),
    question_type   VARCHAR(32) NOT NULL,
    difficulty      VARCHAR(16) NOT NULL,
    question_text   TEXT NOT NULL,
    options_json    JSONB NOT NULL DEFAULT '[]',
    correct_answer  TEXT,
    points          DOUBLE PRECISION NOT NULL DEFAULT 1,
    encrypted_stem  JSONB,
    encrypted_opts  JSONB,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_questions_bank ON questions (bank_id);
