-- V1: Core Multi-Campus, RBAC, Academic Hierarchy (Year -> Course -> Group -> Medium -> Syllabus -> Section -> Subject), Audit Logs & Settings

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE campuses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(180) NOT NULL,
    city VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    board_affiliation VARCHAR(120) NOT NULL DEFAULT 'BIEAP / TSBIE / CBSE',
    phone VARCHAR(30),
    email VARCHAR(160),
    deployment_mode VARCHAR(30) NOT NULL DEFAULT 'ON_PREM',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    portal_type VARCHAR(30) NOT NULL, -- ADMIN, STAFF, FACULTY, AGENT, STUDENT, PARENT
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(80) NOT NULL UNIQUE,
    module_name VARCHAR(60) NOT NULL,
    action_name VARCHAR(40) NOT NULL, -- view, create, edit, delete, approve, export, print
    description VARCHAR(255)
);

CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    username VARCHAR(80) NOT NULL UNIQUE,
    email VARCHAR(160) NOT NULL UNIQUE,
    mobile VARCHAR(25),
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role_id UUID NOT NULL REFERENCES roles(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    reset_token VARCHAR(120),
    reset_token_expires_at TIMESTAMPTZ,
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ
);

CREATE TABLE user_module_overrides (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    permission_code VARCHAR(80) NOT NULL,
    granted BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (user_id, permission_code)
);

CREATE TABLE academic_years (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    name VARCHAR(30) NOT NULL, -- e.g. 2025-26, 2026-27
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (campus_id, name)
);

CREATE TABLE courses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    code VARCHAR(30) NOT NULL, -- INTER_1, INTER_2
    name VARCHAR(120) NOT NULL, -- Intermediate 1st Year, Intermediate 2nd Year
    duration_years INT NOT NULL DEFAULT 1,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, code)
);

CREATE TABLE academic_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    code VARCHAR(30) NOT NULL, -- MPC, BiPC, MEC, CEC, HEC
    name VARCHAR(140) NOT NULL,
    stream_category VARCHAR(60) NOT NULL, -- Science, Commerce, Humanities
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, code)
);

CREATE TABLE mediums (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    code VARCHAR(30) NOT NULL, -- ENG, TEL, HIN
    name VARCHAR(80) NOT NULL, -- English Medium, Telugu Medium
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, code)
);

CREATE TABLE syllabi (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    code VARCHAR(30) NOT NULL, -- STATE, CENTRAL
    name VARCHAR(120) NOT NULL, -- State Syllabus (BIE), Central Syllabus (CBSE)
    board_name VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, code)
);

CREATE TABLE sections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    group_id UUID NOT NULL REFERENCES academic_groups(id),
    medium_id UUID NOT NULL REFERENCES mediums(id),
    syllabus_id UUID NOT NULL REFERENCES syllabi(id),
    name VARCHAR(40) NOT NULL, -- e.g. MPC-A, BiPC-B
    batch_code VARCHAR(40), -- e.g. MORNING-IIT, REGULAR
    room_number VARCHAR(40),
    capacity INT NOT NULL DEFAULT 60,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, academic_year_id, course_id, group_id, medium_id, syllabus_id, name)
);

CREATE TABLE subjects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    code VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    subject_type VARCHAR(30) NOT NULL DEFAULT 'THEORY', -- THEORY, PRACTICAL, LANGUAGE, COACHING
    max_marks INT NOT NULL DEFAULT 100,
    pass_marks INT NOT NULL DEFAULT 35,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, code)
);

CREATE TABLE group_subjects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    group_id UUID NOT NULL REFERENCES academic_groups(id) ON DELETE CASCADE,
    syllabus_id UUID NOT NULL REFERENCES syllabi(id) ON DELETE CASCADE,
    subject_id UUID NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    UNIQUE (course_id, group_id, syllabus_id, subject_id)
);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID REFERENCES campuses(id),
    actor_user_id UUID REFERENCES users(id),
    actor_name VARCHAR(150),
    actor_role VARCHAR(50),
    module_name VARCHAR(60) NOT NULL,
    action_name VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(80),
    summary TEXT NOT NULL,
    ip_address VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE system_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    setting_key VARCHAR(100) NOT NULL,
    setting_value TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (campus_id, setting_key)
);

CREATE INDEX idx_users_campus_role ON users(campus_id, role_id);
CREATE INDEX idx_sections_lookup ON sections(campus_id, academic_year_id, group_id, medium_id, syllabus_id);
CREATE INDEX idx_audit_logs_campus_created ON audit_logs(campus_id, created_at DESC);
