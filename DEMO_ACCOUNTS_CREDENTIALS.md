# Demo Accounts — Merugu Junior College ERP

All seeded demo accounts in `V5__seed_junior_college_data.sql` and standalone Web preview use the development password configured by `DEMO_ACCOUNT_PASSWORD` (default dev seed: `Merugu@2026`). Change all passwords immediately before production deployment.

| Username | Role | Portal Route | Scope |
|---|---|---|---|
| `superadmin` | `SUPER_ADMIN` | `/dashboard` | Full multi-campus, RBAC, Settings, Audit Logs |
| `principal` | `PRINCIPAL` | `/dashboard` | Academics, Admissions Approval, Exams, Reports, AI |
| `accountant` | `ACCOUNTANT` | `/dashboard` | Fees, Receipts, Payment Webhooks, Payroll |
| `hr` | `HR_ADMIN` | `/dashboard` | Teachers, Leaves, Payroll |
| `faculty` | `FACULTY` | `/portal/faculty` | Assigned Sections, Attendance, Marks, Coaching |
| `agent` | `ADMISSION_AGENT` | `/portal/agent` | Assigned Leads, Follow-ups, Campaigns |
| `assets` | `ASSET_MANAGER` | `/dashboard` | Assets, Hostel, Transport, Library |
| `student` | `STUDENT` | `/portal/student` | Own Profile, Attendance, Mark List, Fees, Receipts |
| `parent` | `PARENT` | `/portal/student` | Linked Child Attendance, Marks, Fees, Notices |
