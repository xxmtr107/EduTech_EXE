CREATE TABLE roles (
    id   UUID PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE permissions (
    id   UUID PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id       UUID NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions (id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

INSERT INTO roles (id, name) VALUES
    ('00000000-0000-0000-0001-000000000001', 'STUDENT'),
    ('00000000-0000-0000-0001-000000000002', 'LECTURER'),
    ('00000000-0000-0000-0001-000000000003', 'ADMIN'),
    ('00000000-0000-0000-0001-000000000004', 'SUPER_ADMIN');

INSERT INTO permissions (id, name) VALUES
    ('00000000-0000-0000-0002-000000000001', 'GRADE_READ'),
    ('00000000-0000-0000-0002-000000000002', 'GRADE_WRITE'),
    ('00000000-0000-0000-0002-000000000003', 'EXAM_READ'),
    ('00000000-0000-0000-0002-000000000004', 'EXAM_WRITE'),
    ('00000000-0000-0000-0002-000000000005', 'COURSE_READ'),
    ('00000000-0000-0000-0002-000000000006', 'COURSE_WRITE'),
    ('00000000-0000-0000-0002-000000000007', 'REPORT_EXPORT'),
    ('00000000-0000-0000-0002-000000000008', 'USER_MANAGE'),
    ('00000000-0000-0000-0002-000000000009', 'ADMIN_PANEL');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'STUDENT' AND p.name IN ('COURSE_READ', 'EXAM_READ', 'GRADE_READ');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'LECTURER' AND p.name IN (
    'COURSE_READ', 'COURSE_WRITE', 'EXAM_READ', 'EXAM_WRITE',
    'GRADE_READ', 'GRADE_WRITE', 'REPORT_EXPORT'
);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'ADMIN';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SUPER_ADMIN';
