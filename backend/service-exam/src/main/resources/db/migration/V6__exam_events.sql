CREATE TABLE exam_events (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id      UUID NOT NULL REFERENCES exam_sessions(id),
    sequence_num    BIGINT NOT NULL,
    event_type      VARCHAR(128) NOT NULL,
    payload         JSONB NOT NULL,
    occurred_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_exam_events_session_seq UNIQUE (session_id, sequence_num)
);

CREATE INDEX idx_exam_events_session ON exam_events (session_id, sequence_num);
