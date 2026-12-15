-- V5: Seed Multi-Campus Junior College Data (MPC, BiPC, MEC, CEC, HEC | English & Telugu Medium | State & Central Syllabus)
-- Demo user password hash corresponds to BCrypt("Merugu@2026") for demo accounts; documented in DEMO_ACCOUNTS_CREDENTIALS.md

INSERT INTO campuses (id, code, name, city, district, state, phone, email, deployment_mode) VALUES
('11111111-1111-1111-1111-111111111111', 'JCE-HYD', 'Merugu Junior College — Jubilee Hills', 'Hyderabad', 'Hyderabad', 'Telangana', '+91-40-23551234', 'hyd@merugujc.edu.in', 'AWS_CLOUD'),
('22222222-2222-2222-2222-222222222222', 'JCE-VIJ', 'Merugu Residential Junior College — Benz Circle', 'Vijayawada', 'NTR', 'Andhra Pradesh', '+91-866-2478900', 'vij@merugujc.edu.in', 'ON_PREM');

INSERT INTO roles (id, code, name, portal_type, description) VALUES
('a0000001-0000-0000-0000-000000000001', 'SUPER_ADMIN', 'Super Admin', 'ADMIN', 'Full multi-campus control, RBAC & settings'),
('a0000001-0000-0000-0000-000000000002', 'MANAGEMENT', 'Management / Chairman', 'ADMIN', 'Executive KPIs, financial & campus oversight'),
('a0000001-0000-0000-0000-000000000003', 'PRINCIPAL', 'Principal', 'ADMIN', 'Academics, exams, discipline, approvals & reports'),
('a0000001-0000-0000-0000-000000000004', 'ACCOUNTANT', 'Accountant', 'STAFF', 'Fees, installments, receipts, refunds & payroll'),
('a0000001-0000-0000-0000-000000000005', 'HR_ADMIN', 'HR & Admin Officer', 'STAFF', 'Faculty onboarding, leaves, payroll & certificates'),
('a0000001-0000-0000-0000-000000000006', 'FACULTY', 'Faculty / Lecturer', 'FACULTY', 'Assigned sections, attendance, marks, timetable & homework'),
('a0000001-0000-0000-0000-000000000007', 'ADMISSION_AGENT', 'Admission Agent / CRM', 'AGENT', 'Assigned leads, follow-ups, campaigns & applications'),
('a0000001-0000-0000-0000-000000000008', 'ASSET_MANAGER', 'Asset & Campus Ops Manager', 'STAFF', 'Assets, hostel, transport & library inventory'),
('a0000001-0000-0000-0000-000000000009', 'PARENT', 'Parent / Guardian', 'PARENT', 'Child attendance, marks, fees, receipts & notices'),
('a0000001-0000-0000-0000-000000000010', 'STUDENT', 'Student', 'STUDENT', 'Own profile, timetable, attendance, marks, fees & notices');

INSERT INTO permissions (code, module_name, action_name, description) VALUES
('students.view', 'students', 'view', 'View student records'),
('students.create', 'students', 'create', 'Create student records'),
('students.edit', 'students', 'edit', 'Edit student records'),
('students.delete', 'students', 'delete', 'Deactivate student records'),
('admissions.view', 'admissions', 'view', 'View admissions'),
('admissions.create', 'admissions', 'create', 'Create applications'),
('admissions.approve', 'admissions', 'approve', 'Approve or reject admissions'),
('fees.view', 'fees', 'view', 'View fees & installments'),
('fees.create', 'fees', 'create', 'Configure fee structures & assign fees'),
('payments.create', 'payments', 'create', 'Collect payments & issue receipts'),
('attendance.view', 'attendance', 'view', 'View attendance'),
('attendance.create', 'attendance', 'create', 'Mark or edit attendance'),
('marks.view', 'marks', 'view', 'View exam marks & mark lists'),
('marks.create', 'marks', 'create', 'Enter exam marks'),
('marks.edit', 'marks', 'edit', 'Edit exam marks with audit'),
('crm.view', 'crm', 'view', 'View CRM leads & follow-ups'),
('crm.create', 'crm', 'create', 'Create leads & follow-ups'),
('crm.assign', 'crm', 'assign', 'Assign leads & manage campaigns'),
('payroll.view', 'payroll', 'view', 'View teachers & payroll'),
('payroll.process', 'payroll', 'process', 'Process monthly payroll & payslips'),
('assets.manage', 'assets', 'manage', 'Manage college assets & campus ops'),
('reports.view', 'reports', 'view', 'View analytics dashboards & reports'),
('reports.export', 'reports', 'export', 'Export PDF, Excel & CSV reports'),
('ai.query', 'ai', 'query', 'Use permission-aware AI assistant'),
('admin.manage', 'admin', 'manage', 'Manage users, roles, permissions & audit logs');

-- Super Admin & Principal & Management receive full/executive permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000001', id FROM permissions;

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000002', id FROM permissions WHERE code <> 'admin.manage';

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000003', id FROM permissions WHERE code <> 'admin.manage';

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000004', id FROM permissions WHERE code IN ('students.view','fees.view','fees.create','payments.create','payroll.view','payroll.process','reports.view','reports.export','ai.query');

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000005', id FROM permissions WHERE code IN ('students.view','students.create','students.edit','admissions.view','admissions.create','payroll.view','payroll.process','reports.view','ai.query');

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000006', id FROM permissions WHERE code IN ('students.view','attendance.view','attendance.create','marks.view','marks.create','marks.edit','reports.view','ai.query');

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000007', id FROM permissions WHERE code IN ('admissions.view','admissions.create','crm.view','crm.create','reports.view','ai.query');

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000008', id FROM permissions WHERE code IN ('assets.manage','reports.view','ai.query');

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000009', id FROM permissions WHERE code IN ('students.view','attendance.view','marks.view','fees.view');

INSERT INTO role_permissions (role_id, permission_id)
SELECT 'a0000001-0000-0000-0000-000000000010', id FROM permissions WHERE code IN ('students.view','attendance.view','marks.view','fees.view');

-- BCrypt hash for "Merugu@2026"
INSERT INTO users (id, campus_id, username, email, mobile, password_hash, full_name, role_id) VALUES
('b0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'superadmin', 'superadmin@merugujc.edu.in', '9000000001', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Raghavendra Rao (Chairman & Super Admin)', 'a0000001-0000-0000-0000-000000000001'),
('b0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'principal', 'principal@merugujc.edu.in', '9000000002', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Dr. Padmavathi Devi (Principal)', 'a0000001-0000-0000-0000-000000000003'),
('b0000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'accountant', 'accounts@merugujc.edu.in', '9000000003', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Srinivasa Murthy (Chief Accountant)', 'a0000001-0000-0000-0000-000000000004'),
('b0000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'faculty', 'suresh.maths@merugujc.edu.in', '9000000004', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Dr. Suresh Kumar (Sr. Maths Lecturer)', 'a0000001-0000-0000-0000-000000000006'),
('b0000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'agent', 'kiran.agent@merugujc.edu.in', '9000000005', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Kiran Babu (Field Admission Officer)', 'a0000001-0000-0000-0000-000000000007'),
('b0000001-0000-0000-0000-000000000006', '11111111-1111-1111-1111-111111111111', 'student', 'aarav.mpc@merugujc.edu.in', '9876543210', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Aarav Reddy', 'a0000001-0000-0000-0000-000000000010'),
('b0000001-0000-0000-0000-000000000007', '11111111-1111-1111-1111-111111111111', 'parent', 'parent.reddy@merugujc.edu.in', '9876543200', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Venkat Reddy (Parent)', 'a0000001-0000-0000-0000-000000000009'),
('b0000001-0000-0000-0000-000000000008', '11111111-1111-1111-1111-111111111111', 'hr', 'hr@merugujc.edu.in', '9000000008', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Anitha Sharma (HR Officer)', 'a0000001-0000-0000-0000-000000000005'),
('b0000001-0000-0000-0000-000000000009', '11111111-1111-1111-1111-111111111111', 'assets', 'assets@merugujc.edu.in', '9000000009', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Mahesh Varma (Campus Ops & Assets)', 'a0000001-0000-0000-0000-000000000008');

-- Academic Setup for JCE-HYD
INSERT INTO academic_years (id, campus_id, name, start_date, end_date, is_current, status) VALUES
('c0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '2025-26', '2025-06-01', '2026-04-30', FALSE, 'COMPLETED'),
('c0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '2026-27', '2026-06-01', '2027-04-30', TRUE, 'ACTIVE');

INSERT INTO courses (id, campus_id, code, name, duration_years) VALUES
('c1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'INTER_1', 'Intermediate 1st Year (Junior)', 1),
('c1000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'INTER_2', 'Intermediate 2nd Year (Senior)', 1);

INSERT INTO academic_groups (id, campus_id, code, name, stream_category) VALUES
('c2000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'MPC', 'Mathematics, Physics & Chemistry', 'Science'),
('c2000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'BiPC', 'Biology, Physics & Chemistry', 'Science'),
('c2000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'MEC', 'Mathematics, Economics & Commerce', 'Commerce'),
('c2000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'CEC', 'Civics, Economics & Commerce', 'Commerce'),
('c2000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'HEC', 'History, Economics & Civics', 'Humanities');

INSERT INTO mediums (id, campus_id, code, name) VALUES
('c3000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'ENG', 'English Medium'),
('c3000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'TEL', 'Telugu Medium');

INSERT INTO syllabi (id, campus_id, code, name, board_name) VALUES
('c4000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'STATE', 'State Syllabus', 'Board of Intermediate Education (TSBIE / BIEAP)'),
('c4000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'CENTRAL', 'Central Syllabus', 'CBSE / NCERT Senior Secondary');

INSERT INTO sections (id, campus_id, academic_year_id, course_id, group_id, medium_id, syllabus_id, name, batch_code, room_number, capacity) VALUES
('c5000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000001', 'c3000001-0000-0000-0000-000000000001', 'c4000001-0000-0000-0000-000000000001', 'MPC-A (IIT/EAMCET)', 'MORNING-JEE', 'LH-101', 60),
('c5000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000002', 'c3000001-0000-0000-0000-000000000001', 'c4000001-0000-0000-0000-000000000001', 'BiPC-A (NEET)', 'MED-NEET', 'LH-102', 60),
('c5000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000003', 'c3000001-0000-0000-0000-000000000001', 'c4000001-0000-0000-0000-000000000001', 'MEC-A (CA-CPT)', 'COM-CPT', 'LH-201', 55),
('c5000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000002', 'c2000001-0000-0000-0000-000000000004', 'c3000001-0000-0000-0000-000000000002', 'c4000001-0000-0000-0000-000000000001', 'CEC-TM-A', 'REGULAR', 'LH-202', 55);

INSERT INTO subjects (id, campus_id, code, name, subject_type, max_marks, pass_marks) VALUES
('c6000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'MATH-1A', 'Mathematics IA & IB', 'THEORY', 150, 53),
('c6000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'PHY-1', 'Physics', 'THEORY', 100, 35),
('c6000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'CHEM-1', 'Chemistry', 'THEORY', 100, 35),
('c6000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'BIO-1', 'Botany & Zoology', 'THEORY', 120, 42),
('c6000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'ECON-1', 'Economics', 'THEORY', 100, 35),
('c6000001-0000-0000-0000-000000000006', '11111111-1111-1111-1111-111111111111', 'COMM-1', 'Commerce & Accountancy', 'THEORY', 100, 35),
('c6000001-0000-0000-0000-000000000007', '11111111-1111-1111-1111-111111111111', 'ENG-1', 'English', 'LANGUAGE', 100, 35);

INSERT INTO parents (id, campus_id, user_id, father_name, mother_name, mobile, whatsapp_number, email, occupation, address) VALUES
('d0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'b0000001-0000-0000-0000-000000000007', 'Venkat Reddy', 'Sujatha Reddy', '9876543200', '9876543200', 'parent.reddy@merugujc.edu.in', 'Agri Business', 'Narsapur Village, Medak District'),
('d0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', NULL, 'Ramesh Rao', 'Kavitha Rao', '9848012340', '9848012340', 'ramesh.rao@example.in', 'Bank Manager', 'Kukatpally, Hyderabad');

INSERT INTO students (id, campus_id, user_id, parent_id, admission_number, application_number, roll_number, full_name, gender, mobile, email, village, mandal, district, state, pin_code, previous_school, previous_marks_percent, academic_year_id, course_id, group_id, medium_id, syllabus_id, section_id, coaching_track, status) VALUES
('d1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'b0000001-0000-0000-0000-000000000006', 'd0000001-0000-0000-0000-000000000001', 'ADM-2026-001', 'APP-2026-1001', 'MPC-101', 'Aarav Reddy', 'Male', '9876543210', 'aarav.mpc@merugujc.edu.in', 'Narsapur', 'Narsapur', 'Medak', 'Telangana', '502313', 'ZP High School Narsapur', 96.40, 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000001', 'c3000001-0000-0000-0000-000000000001', 'c4000001-0000-0000-0000-000000000001', 'c5000001-0000-0000-0000-000000000001', 'JEE', 'ACTIVE'),
('d1000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', NULL, 'd0000001-0000-0000-0000-000000000002', 'ADM-2026-002', 'APP-2026-1002', 'BIPC-101', 'Ananya Rao', 'Female', '9848012345', 'ananya.bipc@merugujc.edu.in', 'Kukatpally', 'Balanagar', 'Medchal', 'Telangana', '500072', 'Bhashyam High School', 94.80, 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000002', 'c3000001-0000-0000-0000-000000000001', 'c4000001-0000-0000-0000-000000000001', 'c5000001-0000-0000-0000-000000000002', 'NEET', 'ACTIVE'),
('d1000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', NULL, NULL, 'ADM-2026-003', 'APP-2026-1003', 'MEC-101', 'Vikram Kumar', 'Male', '9988776655', 'vikram.mec@merugujc.edu.in', 'Gajwel', 'Gajwel', 'Siddipet', 'Telangana', '502278', 'Siddhartha High School', 89.20, 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000003', 'c3000001-0000-0000-0000-000000000001', 'c4000001-0000-0000-0000-000000000001', 'c5000001-0000-0000-0000-000000000003', 'CA_CPT', 'ACTIVE'),
('d1000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', NULL, NULL, 'ADM-2026-004', 'APP-2026-1004', 'CEC-201', 'Saanvi Priya', 'Female', '9123456780', 'saanvi.cec@merugujc.edu.in', 'Shadnagar', 'Shadnagar', 'Rangareddy', 'Telangana', '509216', 'Model School Shadnagar', 84.50, 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000002', 'c2000001-0000-0000-0000-000000000004', 'c3000001-0000-0000-0000-000000000002', 'c4000001-0000-0000-0000-000000000001', 'c5000001-0000-0000-0000-000000000004', 'REGULAR', 'ACTIVE');

INSERT INTO campaigns (id, campus_id, name, campaign_type, location_village, location_town, location_mandal, location_district, start_date, end_date, target_leads, target_admissions, budget_amount, status) VALUES
('e0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Medak & Siddipet Rural Science Drive 2026', 'FIELD_VISIT', 'Narsapur', 'Gajwel', 'Narsapur', 'Medak', '2026-03-01', '2026-07-15', 250, 60, 85000, 'ACTIVE');

INSERT INTO agents (id, campus_id, user_id, agent_code, assigned_areas, commission_per_admission) VALUES
('e1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'b0000001-0000-0000-0000-000000000005', 'AGT-2026-01', 'Narsapur, Gajwel, Medak, Sangareddy', 2500);

INSERT INTO leads (campus_id, student_name, parent_name, mobile, whatsapp, village, town, mandal, district, previous_school, ssc_gpa_or_marks, interested_group, interested_medium, interested_syllabus, lead_source, campaign_id, assigned_agent_id, pipeline_stage, next_followup_date, remarks) VALUES
('11111111-1111-1111-1111-111111111111', 'Karthikeya Goud', 'Narsaiah Goud', '9849011223', '9849011223', 'Toopran', 'Toopran', 'Toopran', 'Medak', 'ZPHS Toopran', '9.5 GPA', 'MPC', 'English', 'State', 'Village', 'e0000001-0000-0000-0000-000000000001', 'e1000001-0000-0000-0000-000000000001', 'COUNSELLING', CURRENT_DATE, 'Interested in JEE + Hostel'),
('11111111-1111-1111-1111-111111111111', 'Harshitha Devi', 'Srinivas', '9701122334', '9701122334', NULL, 'Gajwel', 'Gajwel', 'Siddipet', 'Kakatiya Concept School', '548/600', 'BiPC', 'English', 'State', 'Agent', 'e0000001-0000-0000-0000-000000000001', 'e1000001-0000-0000-0000-000000000001', 'APPLICATION_SUBMITTED', CURRENT_DATE + 1, 'NEET batch scholarship requested');

INSERT INTO fee_categories (id, campus_id, code, name) VALUES
('f0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'ADMISSION', 'Admission Fee'),
('f0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'TUITION', 'Tuition & Coaching Fee'),
('f0000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'EXAM', 'Examination & Board Fee');

INSERT INTO fee_assignments (id, campus_id, student_id, academic_year_id, total_fee, discount_amount, scholarship_amount, scholarship_name, paid_amount, pending_amount, schedule_plan, status) VALUES
('f1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000001', 'c0000001-0000-0000-0000-000000000002', 78000, 3000, 5000, 'SSC 95% Merit Scholarship', 50000, 20000, 'QUARTERLY', 'PARTIAL'),
('f1000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000002', 'c0000001-0000-0000-0000-000000000002', 74000, 0, 4000, 'NEET Merit Grant', 70000, 0, 'ANNUAL', 'PAID');

INSERT INTO payments (campus_id, student_id, fee_assignment_id, receipt_number, amount, payment_mode, gateway_status, collected_by, remarks) VALUES
('11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000001', 'f1000001-0000-0000-0000-000000000001', 'RCP-2026-0001', 50000, 'UPI', 'SUCCESS', 'b0000001-0000-0000-0000-000000000003', 'Term 1 & Admission Fee'),
('11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000002', 'f1000001-0000-0000-0000-000000000002', 'RCP-2026-0002', 70000, 'ONLINE_GATEWAY', 'SUCCESS', 'b0000001-0000-0000-0000-000000000003', 'Full Annual Fee');

INSERT INTO attendance_settings (campus_id, low_attendance_threshold, sms_alert_on_absent, biometric_sync_enabled) VALUES
('11111111-1111-1111-1111-111111111111', 75, TRUE, TRUE);

INSERT INTO teachers (id, campus_id, user_id, employee_id, full_name, qualification, experience_years, department, designation, joining_date, mobile, email, attendance_percent) VALUES
('70000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'b0000001-0000-0000-0000-000000000004', 'EMP-1001', 'Dr. Suresh Kumar', 'M.Sc, Ph.D (Mathematics)', 12.5, 'Mathematics', 'Senior Lecturer', '2020-06-15', '9000000004', 'suresh.maths@merugujc.edu.in', 96.5),
('70000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', NULL, 'EMP-1002', 'Mrs. Lakshmi Devi', 'M.Sc (Physics)', 8.0, 'Physics', 'Lecturer', '2022-07-01', '9000000012', 'lakshmi.phy@merugujc.edu.in', 94.0);

INSERT INTO salary_structures (teacher_id, basic_pay, hra, conveyance, special_allowance, pf_deduction, tds_deduction, gross_salary, net_salary) VALUES
('70000001-0000-0000-0000-000000000001', 50000, 15000, 4000, 8000, 3600, 2400, 77000, 71000),
('70000001-0000-0000-0000-000000000002', 42000, 12000, 3500, 6000, 3000, 1500, 63500, 59000);

INSERT INTO exams (id, campus_id, academic_year_id, course_id, group_id, name, exam_type, start_date, end_date, published) VALUES
('80000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'c0000001-0000-0000-0000-000000000002', 'c1000001-0000-0000-0000-000000000001', 'c2000001-0000-0000-0000-000000000001', 'Quarterly Examination — Nov 2026', 'QUARTERLY', '2026-11-10', '2026-11-18', TRUE);

INSERT INTO marks (campus_id, exam_id, student_id, subject_id, max_marks, obtained_marks, grade, result_status, entered_by) VALUES
('11111111-1111-1111-1111-111111111111', '80000001-0000-0000-0000-000000000001', 'd1000001-0000-0000-0000-000000000001', 'c6000001-0000-0000-0000-000000000001', 150, 141, 'A+', 'PASS', 'b0000001-0000-0000-0000-000000000004'),
('11111111-1111-1111-1111-111111111111', '80000001-0000-0000-0000-000000000001', 'd1000001-0000-0000-0000-000000000001', 'c6000001-0000-0000-0000-000000000002', 100, 92, 'A+', 'PASS', 'b0000001-0000-0000-0000-000000000004'),
('11111111-1111-1111-1111-111111111111', '80000001-0000-0000-0000-000000000001', 'd1000001-0000-0000-0000-000000000001', 'c6000001-0000-0000-0000-000000000003', 100, 88, 'A', 'PASS', 'b0000001-0000-0000-0000-000000000004');

INSERT INTO entrance_coaching_tests (campus_id, student_id, exam_track, test_name, test_date, max_score, obtained_score, campus_rank, percentile, weak_subject) VALUES
('11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000001', 'JEE_MAIN', 'JEE Main Grand Test #08', '2026-12-06', 300, 248, 3, 98.40, 'Organic Chemistry'),
('11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000002', 'NEET', 'NEET Cumulative Mock #07', '2026-12-06', 720, 645, 2, 99.10, 'Optics');

INSERT INTO assets (campus_id, asset_code, name, category, serial_number, purchase_date, purchase_cost, vendor_name, warranty_expiry, assigned_to, location, next_maintenance_date, status) VALUES
('11111111-1111-1111-1111-111111111111', 'AST-2026-001', 'Dell OptiPlex Physics Sim Lab PC', 'COMPUTERS', 'SN-DELL-9910', '2025-06-10', 58000, 'Sri Sai IT Systems', '2028-06-10', 'Computer Lab 1', 'Block A - Floor 2', '2027-01-15', 'ASSIGNED'),
('11111111-1111-1111-1111-111111111111', 'AST-2026-002', 'Olympus Binocular Microscope Set (10x)', 'LAB_EQUIPMENT', 'SN-OLY-4421', '2025-07-01', 120000, 'BioMed Instruments', '2027-07-01', 'Mrs. Priyanka Rao', 'BiPC Zoology Lab', '2027-02-01', 'ASSIGNED');

INSERT INTO hostel_allocations (campus_id, student_id, block_name, room_number, bed_code, mess_plan, warden_name, monthly_fee) VALUES
('11111111-1111-1111-1111-111111111111', 'd1000001-0000-0000-0000-000000000001', 'Boys Hostel A (Vikram Sarabhai Block)', 'B-204', 'B-204-2', 'VEG_NONVEG_STANDARD', 'Mr. Koteswara Rao', 6500);

INSERT INTO transport_routes (campus_id, route_code, route_name, vehicle_number, driver_name, driver_mobile, stops_summary, capacity, assigned_students, monthly_fee) VALUES
('11111111-1111-1111-1111-111111111111', 'RT-01', 'Kukatpally - JNTU - Jubilee Hills', 'TS-09-UC-4411', 'Raju Goud', '9848112233', 'KPHB -> JNTU -> Madhapur -> Jubilee Hills Campus', 45, 38, 2200);

INSERT INTO library_books (campus_id, isbn, title, author, category, total_copies, available_copies, shelf_location) VALUES
('11111111-1111-1111-1111-111111111111', '978-9352831234', 'Concepts of Physics Vol 1 & 2', 'H.C. Verma', 'JEE', 40, 29, 'Rack S-12'),
('11111111-1111-1111-1111-111111111111', '978-8177091878', 'NCERT Biology Class XI & XII Master', 'NCERT', 'NEET', 50, 41, 'Rack B-04');
