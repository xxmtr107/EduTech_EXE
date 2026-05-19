CREATE TABLE students (
    id              UUID PRIMARY KEY,
    auth_user_id    UUID NOT NULL UNIQUE,
    full_name       VARCHAR(255) NOT NULL,
    student_code    VARCHAR(32) NOT NULL UNIQUE,
    major           VARCHAR(128),
    faculty         VARCHAR(128),
    current_semester VARCHAR(16) NOT NULL,
    semester_year   INT NOT NULL,
    gpa             NUMERIC(3, 2) NOT NULL DEFAULT 0.00,
    status          VARCHAR(32) NOT NULL,
    phone           VARCHAR(32),
    avatar_url      VARCHAR(2048),
    enrollment_count INT NOT NULL DEFAULT 0,
    attendance_present INT NOT NULL DEFAULT 0,
    attendance_total INT NOT NULL DEFAULT 0,
    subject_scores  JSONB NOT NULL DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version         BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_students_full_name ON students (LOWER(full_name));
CREATE INDEX idx_students_major ON students (major);
CREATE INDEX idx_students_faculty ON students (faculty);
CREATE INDEX idx_students_gpa ON students (gpa);

CREATE TABLE lecturers (
    id              UUID PRIMARY KEY,
    auth_user_id    UUID NOT NULL UNIQUE,
    full_name       VARCHAR(255) NOT NULL,
    staff_code      VARCHAR(32) NOT NULL UNIQUE,
    department      VARCHAR(128),
    academic_rank   VARCHAR(32) NOT NULL,
    teaching_subjects JSONB NOT NULL DEFAULT '[]',
    bio             TEXT,
    office_hours    VARCHAR(500),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version         BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE user_profile_audit (
    id              UUID PRIMARY KEY,
    entity_type     VARCHAR(64) NOT NULL,
    entity_id       UUID NOT NULL,
    action          VARCHAR(64) NOT NULL,
    actor_id        UUID,
    before_state    JSONB,
    after_state     JSONB,
    ip_address      VARCHAR(64),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_profile_audit_entity ON user_profile_audit (entity_type, entity_id);
