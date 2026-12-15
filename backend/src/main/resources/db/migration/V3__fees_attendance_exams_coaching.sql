-- V3: Fees, Installments, Scholarships, Payments, Webhooks, Attendance, Exams, Mark Lists, Entrance Coaching & Certificates

CREATE TABLE fee_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    code VARCHAR(40) NOT NULL, -- ADMISSION, TUITION, EXAM, HOSTEL, TRANSPORT, BOOKS, UNIFORM, LAB, COACHING
    name VARCHAR(120) NOT NULL,
    mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (campus_id, code)
);

CREATE TABLE fee_structures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    group_id UUID NOT NULL REFERENCES academic_groups(id),
    medium_id UUID NOT NULL REFERENCES mediums(id),
    syllabus_id UUID NOT NULL REFERENCES syllabi(id),
    fee_category_id UUID NOT NULL REFERENCES fee_categories(id),
    amount NUMERIC(12,2) NOT NULL,
    schedule_type VARCHAR(30) NOT NULL DEFAULT 'ANNUAL', -- FULL, MONTHLY, QUARTERLY, SEMESTER, CUSTOM, ONE_TIME
    late_fee_per_day NUMERIC(8,2) NOT NULL DEFAULT 0,
    UNIQUE (campus_id, academic_year_id, course_id, group_id, medium_id, syllabus_id, fee_category_id)
);

CREATE TABLE fee_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    total_fee NUMERIC(12,2) NOT NULL,
    discount_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    scholarship_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    scholarship_name VARCHAR(120),
    late_fee_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    paid_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    pending_amount NUMERIC(12,2) NOT NULL,
    schedule_plan VARCHAR(30) NOT NULL DEFAULT 'QUARTERLY',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PAID, PARTIAL, PENDING, OVERDUE
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE fee_installments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    fee_assignment_id UUID NOT NULL REFERENCES fee_assignments(id) ON DELETE CASCADE,
    installment_no INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    due_date DATE NOT NULL,
    amount_due NUMERIC(12,2) NOT NULL,
    amount_paid NUMERIC(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING' -- PAID, PARTIAL, PENDING, OVERDUE
);

CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_id UUID NOT NULL REFERENCES students(id),
    fee_assignment_id UUID NOT NULL REFERENCES fee_assignments(id),
    receipt_number VARCHAR(50) NOT NULL UNIQUE,
    amount NUMERIC(12,2) NOT NULL,
    payment_mode VARCHAR(30) NOT NULL, -- CASH, UPI, BANK_TRANSFER, CARD, ONLINE_GATEWAY, CHEQUE
    gateway_order_id VARCHAR(100),
    gateway_payment_id VARCHAR(100),
    gateway_status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS', -- CREATED, VERIFIED, SUCCESS, FAILED, REFUNDED
    collected_by UUID REFERENCES users(id),
    remarks VARCHAR(255),
    paid_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE fee_refunds (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id UUID NOT NULL REFERENCES payments(id),
    student_id UUID NOT NULL REFERENCES students(id),
    refund_amount NUMERIC(12,2) NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'APPROVED',
    processed_by UUID REFERENCES users(id),
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE attendance_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id) UNIQUE,
    low_attendance_threshold INT NOT NULL DEFAULT 75, -- configurable: 75, 70, 65
    sms_alert_on_absent BOOLEAN NOT NULL DEFAULT TRUE,
    biometric_sync_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE student_attendance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    section_id UUID NOT NULL REFERENCES sections(id),
    subject_id UUID REFERENCES subjects(id), -- NULL means Daily session attendance
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL, -- PRESENT, ABSENT, LEAVE, LATE
    source VARCHAR(30) NOT NULL DEFAULT 'FACULTY_WEB', -- FACULTY_WEB, MOBILE_APP, BIOMETRIC
    marked_by UUID REFERENCES users(id),
    remarks VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (student_id, attendance_date, subject_id)
);

CREATE TABLE exams (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    group_id UUID REFERENCES academic_groups(id),
    name VARCHAR(150) NOT NULL, -- Unit Test 1, Quarterly, Half-Yearly, Pre-Final, IPE Board Mock
    exam_type VARCHAR(40) NOT NULL, -- UNIT_TEST, QUARTERLY, HALF_YEARLY, PRE_FINAL, PRACTICAL, BOARD_MOCK
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE exam_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    exam_id UUID NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    subject_id UUID NOT NULL REFERENCES subjects(id),
    exam_date DATE NOT NULL,
    start_time VARCHAR(20) NOT NULL,
    end_time VARCHAR(20) NOT NULL,
    max_marks INT NOT NULL DEFAULT 100,
    pass_marks INT NOT NULL DEFAULT 35,
    room_number VARCHAR(40)
);

CREATE TABLE marks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    exam_id UUID NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    subject_id UUID NOT NULL REFERENCES subjects(id),
    max_marks NUMERIC(6,2) NOT NULL,
    obtained_marks NUMERIC(6,2) NOT NULL,
    is_absent BOOLEAN NOT NULL DEFAULT FALSE,
    grade VARCHAR(10) NOT NULL,
    result_status VARCHAR(20) NOT NULL, -- PASS, FAIL
    entered_by UUID REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (exam_id, student_id, subject_id)
);

CREATE TABLE entrance_coaching_tests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    exam_track VARCHAR(30) NOT NULL, -- EAMCET, JEE_MAIN, NEET, CA_FOUNDATION
    test_name VARCHAR(150) NOT NULL,
    test_date DATE NOT NULL,
    max_score INT NOT NULL,
    obtained_score INT NOT NULL,
    campus_rank INT NOT NULL,
    percentile NUMERIC(5,2) NOT NULL,
    weak_subject VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE student_certificates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    certificate_type VARCHAR(40) NOT NULL, -- BONAFIDE, TRANSFER_CERTIFICATE, STUDY_CONDUCT, HALL_TICKET
    certificate_number VARCHAR(60) NOT NULL UNIQUE,
    issued_date DATE NOT NULL DEFAULT CURRENT_DATE,
    issued_by UUID REFERENCES users(id),
    remarks VARCHAR(255)
);

CREATE INDEX idx_fee_assignments_student ON fee_assignments(student_id, status);
CREATE INDEX idx_attendance_student_date ON student_attendance(student_id, attendance_date);
CREATE INDEX idx_marks_exam_student ON marks(exam_id, student_id);
CREATE INDEX idx_coaching_student_track ON entrance_coaching_tests(student_id, exam_track);
