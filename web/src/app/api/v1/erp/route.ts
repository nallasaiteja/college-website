import { NextRequest, NextResponse } from "next/server";
import { CAMPUSES, getErpStore, ROLE_PERMISSIONS } from "@/lib/college-store";
import { ErpSnapshot, RoleCode } from "@/lib/college-types";

const VALID_ROLES = new Set<RoleCode>(Object.keys(ROLE_PERMISSIONS) as RoleCode[]);

function resolveRole(req: NextRequest, fallbackRole?: string): RoleCode {
  const headerRole = (req.headers.get("x-role") || fallbackRole || "STUDENT").toUpperCase() as RoleCode;
  return VALID_ROLES.has(headerRole) ? headerRole : "STUDENT";
}

function getPerms(role: RoleCode): Set<string> {
  return new Set(ROLE_PERMISSIONS[role] || []);
}

function scopeSnapshotForRole(store: ErpSnapshot, campusCode: string, role: RoleCode): ErpSnapshot {
  const campus = CAMPUSES.find((c) => c.code === campusCode) || store.campus;
  const perms = getPerms(role);
  const isAdmin = role === "SUPER_ADMIN";
  const isStudentOrParent = role === "STUDENT" || role === "PARENT";
  const isAgent = role === "ADMISSION_AGENT";
  const can = (p: string) => isAdmin || perms.has(p);

  return {
    campus,
    lowAttendanceThreshold: store.lowAttendanceThreshold,
    students: can("students.view")
      ? isStudentOrParent
        ? store.students.filter((s) => s.admissionNumber === "ADM-2026-001")
        : store.students
      : [],
    admissions: can("admissions.view") ? store.admissions : [],
    leads: can("crm.view")
      ? isAgent
        ? store.leads.filter((l) => l.assignedAgent.toLowerCase().includes("kiran"))
        : store.leads
      : [],
    campaigns: can("crm.view") ? store.campaigns : [],
    referrals: can("crm.view") ? store.referrals : [],
    fees: can("fees.view")
      ? isStudentOrParent
        ? store.fees.filter((f) => f.admissionNumber === "ADM-2026-001")
        : store.fees
      : [],
    payments: can("fees.view")
      ? isStudentOrParent
        ? store.payments.filter((p) => p.admissionNumber === "ADM-2026-001")
        : store.payments
      : [],
    marks: can("marks.view") ? store.marks : [],
    coachingTests: can("marks.view")
      ? isStudentOrParent
        ? store.coachingTests.filter((ct) => ct.studentName === "Aarav Reddy")
        : store.coachingTests
      : [],
    teachers: can("payroll.view") ? store.teachers : [],
    assets: can("assets.manage") ? store.assets : [],
    hostels: can("assets.manage") ? store.hostels : [],
    transportRoutes: can("assets.manage") ? store.transportRoutes : [],
    notifications: can("notifications.view") ? store.notifications : [],
    auditLogs: can("admin.manage") ? store.auditLogs : [],
  };
}

function forbidden(action: string, role: RoleCode) {
  return NextResponse.json(
    { message: `Access denied: role ${role} is not authorized to perform ${action}.` },
    { status: 403 }
  );
}

export async function GET(req: NextRequest) {
  const store = getErpStore();
  const campusCode = req.headers.get("x-campus-id") || store.campus.code;
  const role = resolveRole(req);
  return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
}

export async function POST(req: NextRequest) {
  const store = getErpStore();
  const body = (await req.json()) as { action: string; payload?: Record<string, unknown> };
  const p = body.payload || {};
  const actor = req.headers.get("x-actor") || "unknown";
  const campusCode = req.headers.get("x-campus-id") || store.campus.code;
  const role = resolveRole(req, typeof p.role === "string" ? p.role : undefined);
  const perms = getPerms(role);
  const can = (perm: string) => role === "SUPER_ADMIN" || perms.has(perm);

  switch (body.action) {
    case "ADD_STUDENT": {
      if (!can("students.create")) return forbidden(body.action, role);
      const admNo = `ADM-2026-${String(store.students.length + 1).padStart(3, "0")}`;
      const newStudent = {
        id: `stu-${Date.now()}`,
        admissionNumber: admNo,
        applicationNumber: `APP-2026-${1000 + store.students.length + 1}`,
        rollNumber: `${String(p.group || "MPC")}-${100 + store.students.length + 1}`,
        fullName: String(p.fullName || "New Student"),
        gender: String(p.gender || "Male"),
        mobile: String(p.mobile || "9876543210"),
        parentName: String(p.parentName || "Parent"),
        village: String(p.village || "Hyderabad"),
        mandal: String(p.mandal || "Shaikpet"),
        district: String(p.district || "Hyderabad"),
        previousSchool: String(p.previousSchool || "High School"),
        previousMarksPercent: Number(p.previousMarksPercent || 90),
        academicYear: "2026-27",
        course: String(p.course || "Intermediate 1st Year"),
        group: (p.group as "MPC" | "BiPC" | "MEC" | "CEC" | "HEC") || "MPC",
        medium: (p.medium as "English" | "Telugu") || "English",
        syllabus: (p.syllabus as "State" | "Central") || "State",
        section: `${String(p.group || "MPC")}-A`,
        coachingTrack: (p.coachingTrack as "JEE" | "NEET" | "EAMCET" | "CA_CPT" | "REGULAR") || "REGULAR",
        attendancePercent: 100,
        status: "ACTIVE" as const,
      };
      store.students.unshift(newStudent);
      store.auditLogs.unshift({
        id: `aud-${Date.now()}`,
        timestamp: new Date().toISOString().slice(0, 16).replace("T", " "),
        actor,
        role,
        module: "STUDENTS",
        action: "CREATE",
        summary: `Enrolled ${newStudent.fullName} (${admNo})`,
      });
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "ADD_LEAD": {
      if (!can("crm.edit") && !can("crm.assign")) return forbidden(body.action, role);
      store.leads.unshift({
        id: `lead-${Date.now()}`,
        studentName: String(p.studentName || "Prospective Student"),
        parentName: String(p.parentName || "Parent"),
        mobile: String(p.mobile || "9848000000"),
        village: String(p.village || ""),
        town: String(p.town || ""),
        mandal: String(p.mandal || ""),
        district: String(p.district || "Medak"),
        previousSchool: String(p.previousSchool || ""),
        interestedGroup: (p.interestedGroup as "MPC" | "BiPC" | "MEC" | "CEC" | "HEC") || "MPC",
        medium: (p.medium as "English" | "Telugu") || "English",
        source: (p.source as "Village" | "Agent" | "Website") || "Agent",
        assignedAgent: String(p.assignedAgent || "Kiran Babu"),
        campaignName: String(p.campaignName || "Medak Rural Science Drive 2026"),
        stage: "NEW_LEAD",
        nextFollowupDate: new Date().toISOString().slice(0, 10),
        remarks: String(p.remarks || "Enquiry registered"),
      });
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "MOVE_LEAD": {
      if (!can("crm.edit") && !can("crm.assign")) return forbidden(body.action, role);
      const lead = store.leads.find((l) => l.id === p.id);
      if (lead && role === "ADMISSION_AGENT" && !lead.assignedAgent.toLowerCase().includes("kiran")) {
        return forbidden(body.action, role);
      }
      if (lead && p.stage) {
        lead.stage = p.stage as typeof lead.stage;
      }
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "ADVANCE_ADMISSION": {
      if (!can("admissions.approve")) return forbidden(body.action, role);
      const adm = store.admissions.find((a) => a.id === p.id);
      if (adm && p.stage) {
        adm.stage = p.stage as typeof adm.stage;
        if (p.stage === "DOCUMENT_VERIFICATION" || p.stage === "ADMISSION_APPROVAL" || p.stage === "ADMISSION_CONFIRMED") {
          adm.documentsVerified = true;
        }
        if (p.stage === "ADMISSION_CONFIRMED" && !adm.admissionNumber) {
          adm.admissionNumber = `ADM-2026-${String(store.students.length + 1).padStart(3, "0")}`;
        }
        store.auditLogs.unshift({
          id: `aud-${Date.now()}`,
          timestamp: new Date().toISOString().slice(0, 16).replace("T", " "),
          actor,
          role,
          module: "ADMISSIONS",
          action: "ADVANCE",
          summary: `Moved ${adm.applicationNumber} to ${adm.stage}`,
        });
      }
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "COLLECT_FEE": {
      if (!can("payments.create")) return forbidden(body.action, role);
      const fee = store.fees.find((f) => f.id === p.feeId);
      const amount = Number(p.amount || 0);
      if (fee && amount > 0) {
        fee.paidAmount += amount;
        fee.pendingAmount = Math.max(0, fee.totalFee - fee.discount - fee.scholarship - fee.paidAmount);
        fee.status = fee.pendingAmount === 0 ? "PAID" : "PARTIAL";
        const receiptNumber = `RCP-2026-${String(store.payments.length + 1).padStart(4, "0")}`;
        store.payments.unshift({
          id: `pay-${Date.now()}`,
          receiptNumber,
          studentName: fee.studentName,
          admissionNumber: fee.admissionNumber,
          amount,
          mode: (p.mode as "UPI" | "CASH" | "ONLINE_GATEWAY") || "UPI",
          paidAt: new Date().toISOString().slice(0, 10),
          remarks: String(p.remarks || "Installment Payment"),
        });
        store.auditLogs.unshift({
          id: `aud-${Date.now()}`,
          timestamp: new Date().toISOString().slice(0, 16).replace("T", " "),
          actor,
          role,
          module: "FEES",
          action: "PAYMENT",
          summary: `Collected ₹${amount.toLocaleString("en-IN")} (${receiptNumber}) for ${fee.admissionNumber}`,
        });
      }
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "UPDATE_ATTENDANCE_THRESHOLD": {
      if (!can("attendance.threshold")) return forbidden(body.action, role);
      store.lowAttendanceThreshold = Number(p.threshold || 75);
      store.auditLogs.unshift({
        id: `aud-${Date.now()}`,
        timestamp: new Date().toISOString().slice(0, 16).replace("T", " "),
        actor,
        role,
        module: "ATTENDANCE",
        action: "THRESHOLD",
        summary: `Updated low attendance alert threshold to ${store.lowAttendanceThreshold}%`,
      });
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "MARK_ATTENDANCE": {
      if (!can("attendance.create")) return forbidden(body.action, role);
      const stu = store.students.find((s) => s.id === p.studentId);
      if (stu) {
        stu.attendancePercent = p.present ? Math.min(100, stu.attendancePercent + 1) : Math.max(0, stu.attendancePercent - 2);
      }
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "PROCESS_PAYROLL": {
      if (!can("payroll.process")) return forbidden(body.action, role);
      const teacher = store.teachers.find((t) => t.id === p.teacherId);
      if (teacher) {
        if (teacher.leaveStatus === "PENDING") {
          teacher.leaveStatus = "APPROVED";
        }
        store.auditLogs.unshift({
          id: `aud-${Date.now()}`,
          timestamp: new Date().toISOString().slice(0, 16).replace("T", " "),
          actor,
          role,
          module: "PAYROLL",
          action: "PROCESS",
          summary: `Processed ₹${teacher.netSalary.toLocaleString("en-IN")} payroll for ${teacher.fullName} (${teacher.employeeId})`,
        });
      }
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
    }

    case "AI_QUERY": {
      if (!can("ai.query")) return forbidden(body.action, role);
      const prompt = String(p.prompt || "").toLowerCase();
      if (["delete", "modify", "change marks", "waive"].some((k) => prompt.includes(k))) {
        return NextResponse.json({
          answer:
            "Blocked by RBAC Guardrail: The AI Assistant cannot directly modify fees, marks, attendance, or student records without explicit confirmation inside an authorized module.",
          sources: ["Security Guardrail"],
        });
      }
      const scoped = scopeSnapshotForRole(store, campusCode, role);
      const mpcCount = scoped.students.filter((s) => s.group === "MPC").length;
      const bipcCount = scoped.students.filter((s) => s.group === "BiPC").length;
      const pendingFees = scoped.fees.reduce((acc, f) => acc + f.pendingAmount, 0);
      const lowAtt = scoped.students.filter((s) => s.attendancePercent < scoped.lowAttendanceThreshold);
      const today = new Date().toISOString().slice(0, 10);
      const dueToday = scoped.leads.filter((l) => l.nextFollowupDate <= today).length;

      const parts: string[] = [];
      const sources: string[] = [];
      if (prompt.includes("mpc") || prompt.includes("bipc") || prompt.includes("admission") || prompt.includes("village")) {
        if (!can("students.view") && !can("admissions.view")) {
          parts.push("Access restricted: Your role does not include student/admission records.");
        } else {
          const villageCount = scoped.students.filter((s) => s.village && s.village.length > 0).length;
          parts.push(`Admissions summary: ${scoped.students.length} enrolled (${mpcCount} MPC, ${bipcCount} BiPC); ${villageCount} students from village/mandal regions; ${scoped.admissions.length} admission applications.`);
          sources.push("students", "admissions");
        }
      }
      if (prompt.includes("fee") || prompt.includes("pending")) {
        if (!can("fees.view")) {
          parts.push("Access restricted: Your role does not include fee records.");
        } else {
          parts.push(`Pending fee balance across authorized accounts: ₹${pendingFees.toLocaleString("en-IN")}.`);
          sources.push("fee_assignments");
        }
      }
      if (prompt.includes("attendance") || prompt.includes("75")) {
        if (!can("attendance.view")) {
          parts.push("Access restricted: Your role does not include attendance records.");
        } else {
          parts.push(`Low attendance (<${scoped.lowAttendanceThreshold}%): ${lowAtt.length} student(s) flagged (${lowAtt.map((s) => `${s.fullName} ${s.attendancePercent}%`).join(", ") || "None"}).`);
          sources.push("student_attendance");
        }
      }
      if (prompt.includes("follow") || prompt.includes("lead") || prompt.includes("crm")) {
        if (!can("crm.view")) {
          parts.push("Access restricted: Your role does not include CRM leads.");
        } else {
          parts.push(`CRM Follow-ups: ${dueToday} follow-up(s) due today or overdue across ${scoped.leads.length} authorized leads.`);
          sources.push("leads");
        }
      }
      if (prompt.includes("payroll") || prompt.includes("salary") || prompt.includes("teacher")) {
        if (!can("payroll.view")) {
          parts.push("Access restricted: Your role does not include faculty payroll records.");
        } else {
          const totalPay = scoped.teachers.reduce((sum, t) => sum + t.netSalary, 0);
          parts.push(`Payroll summary: ${scoped.teachers.length} faculty members, total net payroll ₹${totalPay.toLocaleString("en-IN")}.`);
          sources.push("teachers_payroll");
        }
      }
      if (prompt.includes("asset") || prompt.includes("hostel") || prompt.includes("bus") || prompt.includes("transport")) {
        if (!can("assets.manage")) {
          parts.push("Access restricted: Your role does not include campus operations/assets.");
        } else {
          parts.push(`Campus Ops: ${scoped.assets.length} assets, ${scoped.hostels.length} hostel allocations, ${scoped.transportRoutes.length} transport routes.`);
          sources.push("campus_operations");
        }
      }
      if (parts.length === 0) {
        const summaryBits: string[] = [];
        if (can("students.view")) summaryBits.push(`${scoped.students.length} students`);
        if (can("fees.view")) summaryBits.push(`₹${pendingFees.toLocaleString("en-IN")} pending fees`);
        if (can("attendance.view")) summaryBits.push(`${lowAtt.length} low-attendance alerts`);
        if (can("crm.view")) summaryBits.push(`${dueToday} CRM follow-ups due`);
        if (can("payroll.view")) summaryBits.push(`${scoped.teachers.length} staff on payroll`);
        if (can("assets.manage")) summaryBits.push(`${scoped.assets.length} campus assets`);
        parts.push(`Authorized Snapshot (${role}): ${summaryBits.join(", ") || "No data modules assigned"}.`);
        sources.push("rbac_scoped_overview");
      }
      return NextResponse.json({ answer: parts.join(" "), sources });
    }

    default:
      return NextResponse.json(scopeSnapshotForRole(store, campusCode, role));
  }
}
