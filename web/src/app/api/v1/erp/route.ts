import { NextRequest, NextResponse } from "next/server";
import { CAMPUSES, getErpStore } from "@/lib/college-store";

export async function GET(req: NextRequest) {
  const store = getErpStore();
  const campusCode = req.headers.get("x-campus-id") || store.campus.code;
  const campus = CAMPUSES.find((c) => c.code === campusCode) || store.campus;
  return NextResponse.json({ ...store, campus });
}

export async function POST(req: NextRequest) {
  const store = getErpStore();
  const body = (await req.json()) as { action: string; payload?: Record<string, unknown> };
  const p = body.payload || {};
  const actor = req.headers.get("x-actor") || "admin";

  switch (body.action) {
    case "ADD_STUDENT": {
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
        role: "ADMIN",
        module: "STUDENTS",
        action: "CREATE",
        summary: `Enrolled ${newStudent.fullName} (${admNo})`,
      });
      return NextResponse.json(store);
    }

    case "ADD_LEAD": {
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
      return NextResponse.json(store);
    }

    case "MOVE_LEAD": {
      const lead = store.leads.find((l) => l.id === p.id);
      if (lead && p.stage) {
        lead.stage = p.stage as typeof lead.stage;
      }
      return NextResponse.json(store);
    }

    case "ADVANCE_ADMISSION": {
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
          role: "ADMIN",
          module: "ADMISSIONS",
          action: "ADVANCE",
          summary: `Moved ${adm.applicationNumber} to ${adm.stage}`,
        });
      }
      return NextResponse.json(store);
    }

    case "COLLECT_FEE": {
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
          role: "ACCOUNTANT",
          module: "FEES",
          action: "PAYMENT",
          summary: `Collected ₹${amount.toLocaleString("en-IN")} (${receiptNumber}) for ${fee.admissionNumber}`,
        });
      }
      return NextResponse.json(store);
    }

    case "UPDATE_ATTENDANCE_THRESHOLD": {
      store.lowAttendanceThreshold = Number(p.threshold || 75);
      return NextResponse.json(store);
    }

    case "MARK_ATTENDANCE": {
      const stu = store.students.find((s) => s.id === p.studentId);
      if (stu) {
        stu.attendancePercent = p.present ? Math.min(100, stu.attendancePercent + 1) : Math.max(0, stu.attendancePercent - 2);
      }
      return NextResponse.json(store);
    }

    case "AI_QUERY": {
      const prompt = String(p.prompt || "").toLowerCase();
      const role = String(p.role || "ADMIN");
      if (["delete", "modify", "change marks", "waive"].some((k) => prompt.includes(k))) {
        return NextResponse.json({
          answer:
            "Blocked by RBAC Guardrail: The AI Assistant cannot directly modify fees, marks, attendance, or student records without explicit confirmation inside an authorized module.",
          sources: ["Security Guardrail"],
        });
      }
      const mpcCount = store.students.filter((s) => s.group === "MPC").length;
      const bipcCount = store.students.filter((s) => s.group === "BiPC").length;
      const pendingFees = store.fees.reduce((acc, f) => acc + f.pendingAmount, 0);
      const lowAtt = store.students.filter((s) => s.attendancePercent < store.lowAttendanceThreshold);
      const today = new Date().toISOString().slice(0, 10);
      const dueToday = store.leads.filter((l) => l.nextFollowupDate <= today).length;

      const parts: string[] = [];
      const sources: string[] = [];
      if (prompt.includes("mpc") || prompt.includes("bipc") || prompt.includes("admission") || prompt.includes("village")) {
        const villageCount = store.students.filter((s) => s.village && s.village.length > 0).length;
        parts.push(`Admissions summary: ${store.students.length} enrolled (${mpcCount} MPC, ${bipcCount} BiPC); ${villageCount} students from village/mandal regions.`);
        sources.push("students", "admissions");
      }
      if (prompt.includes("fee") || prompt.includes("pending")) {
        if (role === "ADMISSION_AGENT" || role === "FACULTY") {
          parts.push("Access restricted: Your role does not include campus-wide fee collection totals.");
        } else {
          parts.push(`Pending fee balance across active accounts: ₹${pendingFees.toLocaleString("en-IN")}.`);
          sources.push("fee_assignments");
        }
      }
      if (prompt.includes("attendance") || prompt.includes("75")) {
        parts.push(`Low attendance (<${store.lowAttendanceThreshold}%): ${lowAtt.length} student(s) flagged (${lowAtt.map((s) => `${s.fullName} ${s.attendancePercent}%`).join(", ") || "None"}).`);
        sources.push("student_attendance");
      }
      if (prompt.includes("follow") || prompt.includes("lead") || prompt.includes("crm")) {
        parts.push(`CRM Follow-ups: ${dueToday} follow-up(s) due today or overdue across ${store.leads.length} leads.`);
        sources.push("leads");
      }
      if (parts.length === 0) {
        parts.push(`Campus Snapshot (${role}): ${store.students.length} active students, ₹${pendingFees.toLocaleString("en-IN")} pending fees, ${lowAtt.length} low-attendance alerts, and ${dueToday} CRM follow-ups due.`);
        sources.push("overview");
      }
      return NextResponse.json({ answer: parts.join(" "), sources });
    }

    default:
      return NextResponse.json(store);
  }
}
