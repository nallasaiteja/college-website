-- V2: Students, Parents, Admissions Workflow, Admissions CRM, Campaigns, Agents & Student Referrals

CREATE TABLE parents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    user_id UUID REFERENCES users(id),
    father_name VARCHAR(150) NOT NULL,
    mother_name VARCHAR(150),
    guardian_name VARCHAR(150),
    mobile VARCHAR(25) NOT NULL,
    whatsapp_number VARCHAR(25),
    email VARCHAR(160),
    occupation VARCHAR(100),
    address TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE students (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    user_id UUID REFERENCES users(id),
    parent_id UUID REFERENCES parents(id),
    admission_number VARCHAR(50) NOT NULL UNIQUE,
    application_number VARCHAR(50) UNIQUE,
    roll_number VARCHAR(40),
    full_name VARCHAR(150) NOT NULL,
    photo_url TEXT,
    date_of_birth DATE,
    gender VARCHAR(20) NOT NULL,
    mobile VARCHAR(25) NOT NULL,
    email VARCHAR(160),
    aadhaar_last4 VARCHAR(10),
    address_line TEXT,
    village VARCHAR(100),
    mandal VARCHAR(100),
    district VARCHAR(100),
    state VARCHAR(100) DEFAULT 'Andhra Pradesh',
    pin_code VARCHAR(15),
    previous_school VARCHAR(180),
    previous_marks_percent NUMERIC(5,2),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    group_id UUID NOT NULL REFERENCES academic_groups(id),
    medium_id UUID NOT NULL REFERENCES mediums(id),
    syllabus_id UUID NOT NULL REFERENCES syllabi(id),
    section_id UUID REFERENCES sections(id),
    coaching_track VARCHAR(60) DEFAULT 'REGULAR', -- EAMCET, JEE, NEET, CA_CPT, REGULAR
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, PROMOTED, TRANSFERRED, WITHDRAWN, GRADUATED
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ
);

CREATE TABLE student_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    doc_type VARCHAR(60) NOT NULL, -- SSC_MEMO, TRANSFER_CERT, BIRTH_CERT, AADHAAR, PHOTO, MEDICAL
    file_name VARCHAR(255) NOT NULL,
    storage_key TEXT NOT NULL,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, VERIFIED, REJECTED
    verified_by UUID REFERENCES users(id),
    verified_at TIMESTAMPTZ,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE campaigns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    name VARCHAR(160) NOT NULL,
    campaign_type VARCHAR(50) NOT NULL, -- FIELD_VISIT, SCHOOL_SEMINAR, DIGITAL, NEWSPAPER, REFERRAL_DRIVE
    location_village VARCHAR(100),
    location_town VARCHAR(100),
    location_city VARCHAR(100),
    location_mandal VARCHAR(100),
    location_district VARCHAR(100),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    target_leads INT NOT NULL DEFAULT 100,
    target_admissions INT NOT NULL DEFAULT 25,
    budget_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE agents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    user_id UUID NOT NULL REFERENCES users(id),
    agent_code VARCHAR(40) NOT NULL UNIQUE,
    assigned_areas TEXT NOT NULL, -- comma-separated villages/towns/mandals
    commission_per_admission NUMERIC(10,2) NOT NULL DEFAULT 2500,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE campaign_agents (
    campaign_id UUID NOT NULL REFERENCES campaigns(id) ON DELETE CASCADE,
    agent_id UUID NOT NULL REFERENCES agents(id) ON DELETE CASCADE,
    PRIMARY KEY (campaign_id, agent_id)
);

CREATE TABLE leads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_name VARCHAR(150) NOT NULL,
    parent_name VARCHAR(150) NOT NULL,
    mobile VARCHAR(25) NOT NULL,
    whatsapp VARCHAR(25),
    village VARCHAR(100),
    town VARCHAR(100),
    city VARCHAR(100),
    mandal VARCHAR(100),
    district VARCHAR(100),
    previous_school VARCHAR(180),
    ssc_gpa_or_marks VARCHAR(40),
    interested_course VARCHAR(60) DEFAULT 'Intermediate 1st Year',
    interested_group VARCHAR(30) NOT NULL, -- MPC, BiPC, MEC, CEC
    interested_medium VARCHAR(30) NOT NULL DEFAULT 'English',
    interested_syllabus VARCHAR(30) NOT NULL DEFAULT 'State',
    lead_source VARCHAR(50) NOT NULL, -- Village, Town, City, School, Agent, Staff Referral, Website, Social Media, Walk-in, Phone, Campaign
    campaign_id UUID REFERENCES campaigns(id),
    assigned_agent_id UUID REFERENCES agents(id),
    assigned_staff_id UUID REFERENCES users(id),
    pipeline_stage VARCHAR(40) NOT NULL DEFAULT 'NEW_LEAD',
    -- NEW_LEAD, CONTACTED, COUNSELLING, CAMPUS_VISIT, APPLICATION_STARTED, APPLICATION_SUBMITTED, ADMISSION_APPROVED, FEE_PAID, ADMISSION_CONFIRMED, NOT_INTERESTED, FOLLOWUP_LATER, LOST, INVALID
    next_followup_date DATE,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE lead_followups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    actor_user_id UUID REFERENCES users(id),
    channel VARCHAR(30) NOT NULL, -- CALL, WHATSAPP, HOME_VISIT, CAMPUS_VISIT, SMS
    outcome VARCHAR(60) NOT NULL,
    notes TEXT NOT NULL,
    next_followup_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE admissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    application_number VARCHAR(50) NOT NULL UNIQUE,
    admission_number VARCHAR(50) UNIQUE,
    lead_id UUID REFERENCES leads(id),
    student_id UUID REFERENCES students(id),
    student_name VARCHAR(150) NOT NULL,
    parent_name VARCHAR(150) NOT NULL,
    mobile VARCHAR(25) NOT NULL,
    application_mode VARCHAR(20) NOT NULL DEFAULT 'OFFLINE', -- ONLINE, OFFLINE
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    group_id UUID NOT NULL REFERENCES academic_groups(id),
    medium_id UUID NOT NULL REFERENCES mediums(id),
    syllabus_id UUID NOT NULL REFERENCES syllabi(id),
    workflow_stage VARCHAR(40) NOT NULL DEFAULT 'APPLICATION',
    -- LEAD, ENQUIRY, COUNSELLING, APPLICATION, DOCUMENT_VERIFICATION, ADMISSION_APPROVAL, FEE_PAYMENT, ADMISSION_CONFIRMED, REJECTED
    documents_verified BOOLEAN NOT NULL DEFAULT FALSE,
    approved_by UUID REFERENCES users(id),
    approved_at TIMESTAMPTZ,
    remarks TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE referrals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    referred_student_name VARCHAR(150) NOT NULL,
    parent_name VARCHAR(150) NOT NULL,
    contact_mobile VARCHAR(25) NOT NULL,
    referrer_type VARCHAR(40) NOT NULL, -- STUDENT, PARENT, TEACHER, STAFF, ALUMNI, CONSULTANT, WEBSITE
    referrer_name VARCHAR(150) NOT NULL,
    interested_group VARCHAR(30) NOT NULL,
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    pipeline_stage VARCHAR(30) NOT NULL DEFAULT 'NEW', -- NEW, CONTACTED, INTERESTED, APPLICATION, ADMISSION, CONVERTED, LOST
    incentive_eligible BOOLEAN NOT NULL DEFAULT TRUE,
    incentive_amount NUMERIC(10,2) NOT NULL DEFAULT 2000,
    incentive_status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, PAID
    lead_id UUID REFERENCES leads(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_students_academic ON students(campus_id, academic_year_id, group_id, medium_id, syllabus_id, section_id);
CREATE INDEX idx_leads_agent_stage ON leads(campus_id, assigned_agent_id, pipeline_stage, next_followup_date);
CREATE INDEX idx_admissions_stage ON admissions(campus_id, workflow_stage);
