-- V4: Teacher Management, Leave, Payroll, Assets, Hostel & Mess, Transport, Library, Timetable, Homework, Notifications & AI Logs

CREATE TABLE teachers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    user_id UUID REFERENCES users(id),
    employee_id VARCHAR(40) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    qualification VARCHAR(150) NOT NULL,
    experience_years NUMERIC(4,1) NOT NULL DEFAULT 0,
    department VARCHAR(80) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    joining_date DATE NOT NULL,
    mobile VARCHAR(25) NOT NULL,
    email VARCHAR(160),
    attendance_percent NUMERIC(5,2) NOT NULL DEFAULT 95.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE teacher_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    teacher_id UUID NOT NULL REFERENCES teachers(id) ON DELETE CASCADE,
    section_id UUID NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    subject_id UUID NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    is_class_teacher BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (teacher_id, section_id, subject_id)
);

CREATE TABLE teacher_leaves (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    teacher_id UUID NOT NULL REFERENCES teachers(id) ON DELETE CASCADE,
    leave_type VARCHAR(30) NOT NULL, -- CASUAL, SICK, EARNED, LOP
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    days_count INT NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    approved_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE salary_structures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    teacher_id UUID NOT NULL REFERENCES teachers(id) ON DELETE CASCADE UNIQUE,
    basic_pay NUMERIC(12,2) NOT NULL,
    hra NUMERIC(12,2) NOT NULL DEFAULT 0,
    conveyance NUMERIC(12,2) NOT NULL DEFAULT 0,
    special_allowance NUMERIC(12,2) NOT NULL DEFAULT 0,
    pf_deduction NUMERIC(12,2) NOT NULL DEFAULT 0,
    tds_deduction NUMERIC(12,2) NOT NULL DEFAULT 0,
    gross_salary NUMERIC(12,2) NOT NULL,
    net_salary NUMERIC(12,2) NOT NULL
);

CREATE TABLE payslips (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    teacher_id UUID NOT NULL REFERENCES teachers(id) ON DELETE CASCADE,
    pay_month VARCHAR(20) NOT NULL, -- e.g. 2026-11
    working_days INT NOT NULL DEFAULT 26,
    lop_days INT NOT NULL DEFAULT 0,
    bonus_amount NUMERIC(10,2) NOT NULL DEFAULT 0,
    gross_amount NUMERIC(12,2) NOT NULL,
    deductions_amount NUMERIC(12,2) NOT NULL,
    net_paid NUMERIC(12,2) NOT NULL,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PAID', -- PENDING, APPROVED, PAID
    paid_at TIMESTAMPTZ,
    UNIQUE (teacher_id, pay_month)
);

CREATE TABLE assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    asset_code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(60) NOT NULL, -- COMPUTERS, LAB_EQUIPMENT, FURNITURE, VEHICLES, BOOKS, NETWORKING, SPORTS
    serial_number VARCHAR(100),
    purchase_date DATE NOT NULL,
    purchase_cost NUMERIC(12,2) NOT NULL,
    vendor_name VARCHAR(150),
    warranty_expiry DATE,
    assigned_to VARCHAR(150),
    location VARCHAR(150) NOT NULL,
    next_maintenance_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED', -- AVAILABLE, ASSIGNED, MAINTENANCE, DISPOSED
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE hostel_allocations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    block_name VARCHAR(60) NOT NULL, -- Boys Hostel A, Girls Hostel B
    room_number VARCHAR(30) NOT NULL,
    bed_code VARCHAR(30) NOT NULL,
    mess_plan VARCHAR(60) NOT NULL DEFAULT 'VEG_NONVEG_STANDARD',
    warden_name VARCHAR(120) NOT NULL,
    monthly_fee NUMERIC(10,2) NOT NULL DEFAULT 6500,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE transport_routes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    route_code VARCHAR(30) NOT NULL UNIQUE,
    route_name VARCHAR(150) NOT NULL,
    vehicle_number VARCHAR(40) NOT NULL,
    driver_name VARCHAR(120) NOT NULL,
    driver_mobile VARCHAR(25) NOT NULL,
    stops_summary TEXT NOT NULL,
    capacity INT NOT NULL DEFAULT 45,
    assigned_students INT NOT NULL DEFAULT 0,
    monthly_fee NUMERIC(10,2) NOT NULL DEFAULT 2200
);

CREATE TABLE library_books (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    isbn VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    author VARCHAR(140) NOT NULL,
    category VARCHAR(60) NOT NULL, -- MPC, BiPC, JEE, NEET, REFERENCE
    total_copies INT NOT NULL DEFAULT 10,
    available_copies INT NOT NULL DEFAULT 10,
    shelf_location VARCHAR(60) NOT NULL
);

CREATE TABLE timetable_slots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    section_id UUID NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    day_of_week VARCHAR(20) NOT NULL, -- MONDAY..SATURDAY
    period_number INT NOT NULL,
    start_time VARCHAR(20) NOT NULL,
    end_time VARCHAR(20) NOT NULL,
    subject_id UUID NOT NULL REFERENCES subjects(id),
    teacher_id UUID NOT NULL REFERENCES teachers(id),
    room_number VARCHAR(40) NOT NULL
);

CREATE TABLE homework_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    section_id UUID NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    subject_id UUID NOT NULL REFERENCES subjects(id),
    teacher_id UUID NOT NULL REFERENCES teachers(id),
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    due_date DATE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    target_role VARCHAR(50), -- NULL = broadcast
    target_user_id UUID REFERENCES users(id),
    channel VARCHAR(30) NOT NULL, -- IN_APP, WHATSAPP, SMS, EMAIL
    title VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    delivery_status VARCHAR(30) NOT NULL DEFAULT 'SENT',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ai_query_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campus_id UUID NOT NULL REFERENCES campuses(id),
    user_id UUID NOT NULL REFERENCES users(id),
    user_role VARCHAR(50) NOT NULL,
    prompt_text TEXT NOT NULL,
    response_summary TEXT NOT NULL,
    data_sources TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
