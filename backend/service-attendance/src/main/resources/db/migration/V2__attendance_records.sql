CREATE TABLE attendance_records (
    id              UUID PRIMARY KEY,
    student_id      UUID NOT NULL,
    course_id       UUID NOT NULL,
    session_id      UUID NOT NULL REFERENCES attendance_sessions(session_id),
    session_date    DATE NOT NULL,
    status          VARCHAR(32) NOT NULL,
    ssid            VARCHAR(128),
    bssid           VARCHAR(64),
    client_ip       VARCHAR(64),
    wifi_captured_at TIMESTAMPTZ,
    gps_lat         DOUBLE PRECISION,
    gps_lng         DOUBLE PRECISION,
    gps_accuracy    DOUBLE PRECISION,
    checked_in_at   TIMESTAMPTZ NOT NULL,
    override_reason TEXT,
    device_id       VARCHAR(128),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_attendance_session_student UNIQUE (session_id, student_id)
);

CREATE INDEX idx_attendance_records_course_date ON attendance_records (course_id, session_date);
CREATE INDEX idx_attendance_records_student_course ON attendance_records (student_id, course_id);
