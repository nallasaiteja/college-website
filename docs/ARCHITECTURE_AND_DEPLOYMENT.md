# Merugu Junior College ERP — Architecture, ERD, API & Dual Deployment Guide

## 1. Academic & Database Architecture (PostgreSQL 16 + Flyway)
Migrations live in `backend/src/main/resources/db/migration/`:
- `V1__init_core_rbac_and_academics.sql`: `campuses`, `roles`, `permissions`, `role_permissions`, `users`, `user_module_overrides`, `academic_years`, `courses`, `academic_groups` (MPC, BiPC, MEC, CEC, HEC), `mediums` (English, Telugu), `syllabi` (State, Central), `sections`, `subjects`, `group_subjects`, `audit_logs`, `system_settings`.
- `V2__students_admissions_crm_campaigns.sql`: `parents`, `students`, `student_documents`, `campaigns`, `agents`, `campaign_agents`, `leads`, `lead_followups`, `admissions`, `referrals`.
- `V3__fees_attendance_exams_coaching.sql`: `fee_categories`, `fee_structures`, `fee_assignments`, `fee_installments`, `payments`, `fee_refunds`, `attendance_settings`, `student_attendance`, `exams`, `exam_schedules`, `marks`, `entrance_coaching_tests`, `student_certificates`.
- `V4__teachers_payroll_assets_campus_ops.sql`: `teachers`, `teacher_assignments`, `teacher_leaves`, `salary_structures`, `payslips`, `assets`, `hostel_allocations`, `transport_routes`, `library_books`, `timetable_slots`, `homework_assignments`, `notifications`, `ai_query_logs`.
- `V5__seed_junior_college_data.sql`: Complete seed dataset across 2 campuses (`JCE-HYD` AWS Cloud, `JCE-VIJ` On-Premises), 10 RBAC roles, Intermediate streams, students, CRM leads, fees, exams, entrance coaching ranks, teachers, assets, hostel, transport, and library.

## 2. Core REST API Endpoints (Spring Boot 3.4)
- `POST /api/v1/auth/login`, `POST /api/v1/auth/forgot-password`, `POST /api/v1/auth/reset-password`, `GET /api/v1/auth/me`
- `GET /api/v1/campuses/public`, `GET /api/v1/overview`, `GET /api/v1/academics/master`
- `GET/POST /api/v1/students`, `GET/POST /api/v1/admissions`, `PATCH /api/v1/admissions/{id}/advance`, `GET/POST /api/v1/certificates`
- `GET/POST /api/v1/crm/leads`, `PATCH /api/v1/crm/leads/{id}/stage`, `POST /api/v1/crm/leads/{id}/followups`, `GET /api/v1/campaigns`, `GET /api/v1/agents`, `GET /api/v1/referrals`
- `GET /api/v1/fees`, `GET/POST /api/v1/payments`, `POST /api/v1/payments/orders`, `POST /api/v1/payments/webhook`
- `GET /api/v1/attendance`, `POST /api/v1/attendance/bulk`, `PATCH /api/v1/attendance/threshold`
- `GET /api/v1/exams`, `GET/POST /api/v1/marks`, `GET /api/v1/mark-lists/{studentId}`, `GET /api/v1/coaching/tests`
- `GET /api/v1/teachers`, `GET /api/v1/payroll/payslips`, `POST /api/v1/payroll/run`
- `GET/POST /api/v1/assets`, `GET /api/v1/hostel`, `GET /api/v1/transport`, `GET /api/v1/library`, `GET/POST /api/v1/notifications`
- `POST /api/v1/ai/query`, `GET /api/v1/admin/rbac`, `GET /api/v1/admin/audit-logs`

## 3. Dual Deployment Guide
### Option A: AWS Cloud (`infra/terraform/`)
1. Configure `terraform.tfvars` with `db_password`, `jwt_secret`, and `payment_webhook_secret`.
2. Run `terraform init && terraform apply` inside `infra/terraform/`.
3. Push `backend` and `web` Docker images to ECR and deploy on ECS Fargate behind ALB + HTTPS ACM.

### Option B: College On-Premises Servers (`infra/docker-compose.yml`)
1. Copy `.env.example` to `.env` and set production secrets.
2. Run `docker compose -f infra/docker-compose.yml up -d --build`.
3. Access Web at `http://<college-server-ip>` (via Nginx) and MinIO Console at `:9001`.
4. Schedule daily PostgreSQL backups with `infra/onprem/backup-postgres.ps1` and restore via `infra/onprem/restore-postgres.sh`.
