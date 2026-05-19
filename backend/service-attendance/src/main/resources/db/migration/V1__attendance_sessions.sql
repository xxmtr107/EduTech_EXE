CREATE TABLE attendance_sessions (
    session_id          UUID PRIMARY KEY,
    course_id           UUID NOT NULL,
    session_date        DATE NOT NULL,
    start_time          TIME NOT NULL,
    end_time            TIME NOT NULL,
    allowed_ssids       JSONB NOT NULL DEFAULT '[]',
    campus_ip_range     VARCHAR(64) NOT NULL,
    boundary_polygon    JSONB NOT NULL,
    total_enrolled      INT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_attendance_sessions_course_date ON attendance_sessions (course_id, session_date);
