"use client";

import { useEffect, useMemo, useState } from "react";
import { usePathname, useRouter } from "next/navigation";
import {
  LayoutDashboard, BookOpen, GraduationCap, ClipboardCheck, Target, IndianRupee,
  CalendarCheck, Award, Users, Package, BarChart3, Sparkles, ShieldCheck,
  Bell, LogOut, Search, Plus, Download, Printer, Menu, X, Cloud, Server
} from "lucide-react";
import { AuthSession, ErpSnapshot, RoleCode } from "@/lib/college-types";
import { getHomeRouteForRole, ROLE_PERMISSIONS } from "@/lib/college-store";
import { AcademicMasterPanel, CampusOperationsPanel } from "./AcademicAndOperationsPanels";

type NavKey =
  | "overview"
  | "academics"
  | "students"
  | "admissions"
  | "crm"
  | "fees"
  | "attendance"
  | "exams"
  | "payroll"
  | "operations"
  | "reports_ai"
  | "rbac_audit";

const NAV_ITEMS: { key: NavKey; label: string; icon: React.ComponentType<{ className?: string }>; perm: string }[] = [
  { key: "overview", label: "Dashboard", icon: LayoutDashboard, perm: "overview.view" },
  { key: "academics", label: "Academics & Timetable", icon: BookOpen, perm: "academics.view" },
  { key: "students", label: "Students & Certificates", icon: GraduationCap, perm: "students.view" },
  { key: "admissions", label: "Admissions Workflow", icon: ClipboardCheck, perm: "admissions.view" },
  { key: "crm", label: "CRM, Campaigns & Referrals", icon: Target, perm: "crm.view" },
  { key: "fees", label: "Fees & Payment Receipts", icon: IndianRupee, perm: "fees.view" },
  { key: "attendance", label: "Attendance & Alerts", icon: CalendarCheck, perm: "attendance.view" },
  { key: "exams", label: "Exams, Marks & Coaching", icon: Award, perm: "marks.view" },
  { key: "payroll", label: "Teachers & Payroll", icon: Users, perm: "payroll.view" },
  { key: "operations", label: "Assets, Hostel & Transport", icon: Package, perm: "assets.manage" },
  { key: "reports_ai", label: "Reports & AI Assistant", icon: Sparkles, perm: "reports.view" },
  { key: "rbac_audit", label: "RBAC, Notices & Audit", icon: ShieldCheck, perm: "admin.manage" },
];

export default function ErpWorkspace({ initialTab = "overview", portalLabel }: { initialTab?: NavKey; portalLabel?: string }) {
  const router = useRouter();
  const pathname = usePathname();
  const [session, setSession] = useState<AuthSession | null>(null);
  const [data, setData] = useState<ErpSnapshot | null>(null);
  const [activeTab, setActiveTab] = useState<NavKey>(initialTab);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const [search, setSearch] = useState("");
  const [groupFilter, setGroupFilter] = useState("ALL");
  const [crmView, setCrmView] = useState<"KANBAN" | "TABLE">("KANBAN");
  const [showAddStudent, setShowAddStudent] = useState(false);
  const [showAddLead, setShowAddLead] = useState(false);
  const [showMarkList, setShowMarkList] = useState(false);
  const [toast, setToast] = useState("");
  const [aiPrompt, setAiPrompt] = useState("");
  const [aiMessages, setAiMessages] = useState<{ q: string; a: string; sources: string[] }[]>([]);
  const [studentForm, setStudentForm] = useState({ fullName: "", mobile: "", group: "MPC", medium: "English", syllabus: "State", village: "" });
  const [leadForm, setLeadForm] = useState({ studentName: "", parentName: "", mobile: "", village: "", district: "Medak", interestedGroup: "MPC", medium: "English" });

  async function refreshErp(user: AuthSession["user"]) {
    const res = await fetch("/api/v1/erp", {
      headers: {
        "X-Campus-ID": user.campusCode,
        "X-Role": user.role,
        "X-Actor": user.username || user.fullName || user.role,
      },
      cache: "no-store",
    });
    if (res.ok) {
      setData((await res.json()) as ErpSnapshot);
    }
  }

  useEffect(() => {
    const raw = localStorage.getItem("jce_session");
    if (!raw) {
      router.replace("/");
      return;
    }
    const parsed = JSON.parse(raw) as AuthSession;
    const expectedRoute = getHomeRouteForRole(parsed.user.role);
    if (pathname && pathname !== expectedRoute) {
      router.replace(expectedRoute);
      return;
    }
    setSession(parsed);
    refreshErp(parsed.user);
  }, [router, pathname]);

  const effectivePerms = useMemo(() => {
    if (!session) return new Set<string>();
    const rolePerms = ROLE_PERMISSIONS[session.user.role] || session.user.permissions || [];
    return new Set(rolePerms);
  }, [session]);

  const hasPerm = (perm: string) => {
    if (!session) return false;
    return session.user.role === "SUPER_ADMIN" || effectivePerms.has(perm);
  };

  function notify(msg: string) {
    setToast(msg);
    setTimeout(() => setToast(""), 2800);
  }

  async function runAction(action: string, payload: Record<string, unknown>, message?: string) {
    const res = await fetch("/api/v1/erp", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-Actor": session?.user.username || session?.user.fullName || "unknown",
        "X-Role": session?.user.role || "STUDENT",
        "X-Campus-ID": session?.user.campusCode || "JCE-HYD",
      },
      body: JSON.stringify({ action, payload }),
    });
    if (res.ok) {
      const updated = await res.json();
      if (action === "AI_QUERY") {
        return updated as { answer: string; sources: string[] };
      }
      setData(updated as ErpSnapshot);
      if (message) notify(message);
    } else {
      try {
        const err = (await res.json()) as { message?: string };
        notify(err.message || "Access denied for your role.");
      } catch {
        notify("Access denied for your role.");
      }
    }
    return null;
  }

  const allowedNav = useMemo(() => {
    if (!session) return [];
    const role: RoleCode = session.user.role;
    if (role === "SUPER_ADMIN") return NAV_ITEMS;
    return NAV_ITEMS.filter((item) => effectivePerms.has(item.perm));
  }, [session, effectivePerms]);

  useEffect(() => {
    if (!session || allowedNav.length === 0) return;
    if (!allowedNav.some((item) => item.key === activeTab)) {
      setActiveTab(allowedNav[0].key);
    }
  }, [session, allowedNav, activeTab]);

  const isStudentOrParent = session?.user.role === "STUDENT" || session?.user.role === "PARENT";
  const canViewTab = (key: NavKey) => allowedNav.some((item) => item.key === key);

  const filteredStudents = useMemo(() => {
    if (!data) return [];
    const scoped = isStudentOrParent
      ? data.students.filter((s) => s.admissionNumber === "ADM-2026-001")
      : data.students;
    return scoped.filter((s) => {
      const matchesGroup = groupFilter === "ALL" || s.group === groupFilter;
      const matchesSearch =
        !search ||
        [s.fullName, s.admissionNumber, s.village, s.district, s.mobile]
          .join(" ")
          .toLowerCase()
          .includes(search.toLowerCase());
      return matchesGroup && matchesSearch;
    });
  }, [data, isStudentOrParent, groupFilter, search]);

  const scopedFees = useMemo(() => {
    if (!data) return [];
    return isStudentOrParent ? data.fees.filter((f) => f.admissionNumber === "ADM-2026-001") : data.fees;
  }, [data, isStudentOrParent]);

  const scopedPayments = useMemo(() => {
    if (!data) return [];
    return isStudentOrParent ? data.payments.filter((p) => p.admissionNumber === "ADM-2026-001") : data.payments;
  }, [data, isStudentOrParent]);

  const scopedCoachingTests = useMemo(() => {
    if (!data) return [];
    return isStudentOrParent ? data.coachingTests.filter((ct) => ct.studentName === "Aarav Reddy") : data.coachingTests;
  }, [data, isStudentOrParent]);

  const scopedLeads = useMemo(() => {
    if (!data) return [];
    if (session?.user.role === "ADMISSION_AGENT") {
      return data.leads.filter((l) => l.assignedAgent.toLowerCase().includes("kiran"));
    }
    return data.leads;
  }, [data, session]);

  function exportStudentsCsv() {
    if (!data) return;
    const rows = [
      ["Admission No", "Name", "Group", "Medium", "Syllabus", "Section", "Village", "District", "Attendance %"],
      ...filteredStudents.map((s) => [
        s.admissionNumber, s.fullName, s.group, s.medium, s.syllabus, s.section, s.village, s.district, String(s.attendancePercent),
      ]),
    ];
    const blob = new Blob([rows.map((r) => r.join(",")).join("\n")], { type: "text/csv;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "junior_college_students_report.csv";
    a.click();
    URL.revokeObjectURL(url);
    notify("Exported CSV report");
  }

  async function submitAiQuery(e: React.FormEvent) {
    e.preventDefault();
    if (!aiPrompt.trim()) return;
    const q = aiPrompt.trim();
    setAiPrompt("");
    const result = await runAction("AI_QUERY", { prompt: q, role: session?.user.role || "ADMIN" });
    if (result) {
      setAiMessages((prev) => [{ q, a: result.answer, sources: result.sources }, ...prev]);
    }
  }

  if (!session || !data) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-50 text-slate-600 text-sm">
        Loading Junior College ERP Workspace...
      </div>
    );
  }

  const feesCollected = data.fees.reduce((a, b) => a + b.paidAmount, 0);
  const feesPending = data.fees.reduce((a, b) => a + b.pendingAmount, 0);
  const lowAttStudents = data.students.filter((s) => s.attendancePercent < data.lowAttendanceThreshold);

  return (
    <div className="min-h-screen flex bg-slate-50 text-slate-900">
      {/* Sidebar */}
      <aside
        className={`no-print fixed inset-y-0 left-0 z-40 w-64 bg-slate-950 text-slate-100 flex flex-col transition-transform md:static md:translate-x-0 ${
          sidebarOpen ? "translate-x-0" : "-translate-x-full"
        }`}
      >
        <div className="p-4 border-b border-slate-800 flex items-center justify-between">
          <div>
            <div className="font-bold text-sm tracking-tight text-white">Merugu Junior College</div>
            <div className="text-[11px] text-indigo-300">{portalLabel || session.user.roleName}</div>
          </div>
          <button onClick={() => setSidebarOpen(false)} className="md:hidden text-slate-400">
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto p-3 space-y-1">
          {allowedNav.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.key;
            return (
              <button
                key={item.key}
                onClick={() => {
                  setActiveTab(item.key);
                  setSidebarOpen(false);
                }}
                className={`w-full flex items-center gap-2.5 px-3 py-2 rounded-xl text-xs font-medium transition ${
                  active ? "bg-indigo-600 text-white shadow-sm" : "text-slate-300 hover:bg-slate-800/80"
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span className="truncate">{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="p-3 border-t border-slate-800 text-xs space-y-2">
          <div className="rounded-xl bg-slate-900 p-2.5 border border-slate-800">
            <div className="font-semibold text-white truncate">{session.user.fullName}</div>
            <div className="text-[11px] text-slate-400 truncate">{session.user.campusCode} • {session.user.role}</div>
          </div>
          <button
            onClick={() => {
              localStorage.removeItem("jce_session");
              router.push("/");
            }}
            className="w-full flex items-center justify-center gap-2 rounded-xl bg-slate-800 hover:bg-rose-600/90 py-2 text-xs font-medium transition"
          >
            <LogOut className="w-3.5 h-3.5" /> Sign Out
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0">
        <header className="no-print bg-white border-b border-slate-200 px-4 lg:px-6 py-3 flex flex-wrap items-center justify-between gap-3 sticky top-0 z-30">
          <div className="flex items-center gap-3">
            <button onClick={() => setSidebarOpen(true)} className="md:hidden p-1.5 rounded-lg border border-slate-200">
              <Menu className="w-5 h-5" />
            </button>
            <div>
              <h1 className="text-sm lg:text-base font-bold text-slate-900">
                {NAV_ITEMS.find((n) => n.key === activeTab)?.label}
              </h1>
              <p className="text-[11px] text-slate-500">{data.campus.name}</p>
            </div>
          </div>

          <div className="flex items-center gap-2.5">
            <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-semibold bg-slate-100 text-slate-700 border border-slate-200">
              {session.user.deploymentMode === "AWS_CLOUD" ? <Cloud className="w-3.5 h-3.5 text-sky-600" /> : <Server className="w-3.5 h-3.5 text-amber-600" />}
              {session.user.deploymentMode === "AWS_CLOUD" ? "AWS Cloud" : "On-Premises Server"}
            </span>
            {!isStudentOrParent && (
              <div className="relative hidden sm:block">
                <Search className="w-3.5 h-3.5 text-slate-400 absolute left-2.5 top-2.5" />
                <input
                  type="text"
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  placeholder="Search students, leads..."
                  className="pl-8 pr-3 py-1.5 rounded-xl border border-slate-200 text-xs bg-slate-50 focus:outline-none focus:ring-2 focus:ring-indigo-500"
                />
              </div>
            )}
            <div className="relative">
              <button
                onClick={() => setShowNotifications((v) => !v)}
                className="relative p-2 rounded-xl border border-slate-200 hover:bg-slate-50"
                title="Notifications"
              >
                <Bell className="w-4 h-4 text-slate-600" />
                <span className="absolute -top-1 -right-1 w-4 h-4 rounded-full bg-rose-600 text-white text-[10px] flex items-center justify-center">
                  {data.notifications.length}
                </span>
              </button>
              {showNotifications && (
                <div className="absolute right-0 mt-2 w-80 rounded-2xl bg-white border border-slate-200 shadow-xl p-3 z-50 space-y-2">
                  <div className="flex items-center justify-between border-b border-slate-100 pb-2">
                    <span className="text-xs font-bold text-slate-900">Campus Notices</span>
                    <button onClick={() => setShowNotifications(false)} className="text-slate-400 hover:text-slate-600">
                      <X className="w-3.5 h-3.5" />
                    </button>
                  </div>
                  <div className="space-y-2 max-h-60 overflow-y-auto">
                    {data.notifications.map((n) => (
                      <div key={n.id} className="p-2.5 rounded-xl bg-slate-50 border border-slate-100 text-xs">
                        <div className="font-semibold text-slate-900">[{n.channel}] {n.title}</div>
                        <div className="text-slate-600 mt-0.5">{n.message}</div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </header>

        {toast && (
          <div className="no-print fixed bottom-5 right-5 z-50 rounded-xl bg-slate-900 text-white px-4 py-2.5 text-xs font-medium shadow-xl">
            {toast}
          </div>
        )}

        <main className="flex-1 p-4 lg:p-6 space-y-6">
          {activeTab === "overview" && canViewTab("overview") && (
            <div className="space-y-6">
              <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
                {hasPerm("students.view") && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
                    <div className="text-xs text-slate-500">Total Enrolled Students</div>
                    <div className="text-2xl font-bold mt-1">{data.students.length}</div>
                    <div className="text-[11px] text-emerald-600 mt-1">MPC, BiPC, MEC, CEC</div>
                  </div>
                )}
                {hasPerm("fees.view") && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
                    <div className="text-xs text-slate-500">Fees Collected / Pending</div>
                    <div className="text-xl font-bold mt-1 text-emerald-700">₹{feesCollected.toLocaleString("en-IN")}</div>
                    <div className="text-[11px] text-amber-600 mt-1">Pending: ₹{feesPending.toLocaleString("en-IN")}</div>
                  </div>
                )}
                {hasPerm("attendance.view") && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
                    <div className="text-xs text-slate-500">Low Attendance (&lt;{data.lowAttendanceThreshold}%)</div>
                    <div className="text-2xl font-bold mt-1 text-rose-600">{lowAttStudents.length}</div>
                    <div className="text-[11px] text-slate-500 mt-1">Auto SMS/WhatsApp Ready</div>
                  </div>
                )}
                {(hasPerm("crm.view") || hasPerm("admissions.view")) && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
                    <div className="text-xs text-slate-500">CRM Leads & Pending Apps</div>
                    <div className="text-2xl font-bold mt-1 text-indigo-700">{data.leads.length} / {data.admissions.length}</div>
                    <div className="text-[11px] text-slate-500 mt-1">{data.campaigns.length} Active Campaigns</div>
                  </div>
                )}
                {hasPerm("payroll.view") && !hasPerm("crm.view") && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
                    <div className="text-xs text-slate-500">Active Faculty & Staff</div>
                    <div className="text-2xl font-bold mt-1 text-indigo-700">{data.teachers.length}</div>
                    <div className="text-[11px] text-slate-500 mt-1">
                      Payroll: ₹{data.teachers.reduce((sum, t) => sum + t.netSalary, 0).toLocaleString("en-IN")}
                    </div>
                  </div>
                )}
                {hasPerm("assets.manage") && !hasPerm("students.view") && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
                    <div className="text-xs text-slate-500">Campus Assets & Transport</div>
                    <div className="text-2xl font-bold mt-1 text-indigo-700">{data.assets.length} Assets</div>
                    <div className="text-[11px] text-slate-500 mt-1">{data.hostels.length} Hostel • {data.transportRoutes.length} Bus Routes</div>
                  </div>
                )}
              </div>

              <div className="grid lg:grid-cols-2 gap-6">
                {hasPerm("students.view") && (hasPerm("admissions.view") || hasPerm("marks.view")) && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
                    <h3 className="font-semibold text-sm mb-3">Admissions by Group (Intermediate Streams)</h3>
                    <div className="space-y-2.5">
                      {(["MPC", "BiPC", "MEC", "CEC", "HEC"] as const).map((grp) => {
                        const count = data.students.filter((s) => s.group === grp).length;
                        const pct = Math.round((count / Math.max(1, data.students.length)) * 100);
                        return (
                          <div key={grp} className="space-y-1">
                            <div className="flex justify-between text-xs">
                              <span className="font-medium">{grp}</span>
                              <span className="text-slate-500">{count} students ({pct}%)</span>
                            </div>
                            <div className="h-2 rounded-full bg-slate-100 overflow-hidden">
                              <div className="h-full bg-indigo-600 rounded-full" style={{ width: `${Math.max(8, pct)}%` }} />
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                )}

                {hasPerm("marks.view") && (
                  <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
                    <h3 className="font-semibold text-sm mb-3">Entrance Coaching Top Ranks (JEE / NEET / EAMCET)</h3>
                    <div className="space-y-2.5">
                      {data.coachingTests.map((ct) => (
                        <div key={ct.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 flex items-center justify-between text-xs">
                          <div>
                            <div className="font-semibold text-slate-900">{ct.studentName} — {ct.track}</div>
                            <div className="text-slate-500">{ct.testName} • Focus: {ct.weakSubject}</div>
                          </div>
                          <div className="text-right">
                            <div className="font-bold text-indigo-700">Rank #{ct.campusRank}</div>
                            <div className="text-slate-500">{ct.score}/{ct.maxScore} ({ct.percentile}%ile)</div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}

          {activeTab === "academics" && canViewTab("academics") && <AcademicMasterPanel data={data} />}

          {activeTab === "students" && canViewTab("students") && (
            <div className="space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                {!isStudentOrParent ? (
                  <div className="flex flex-wrap gap-2">
                    {["ALL", "MPC", "BiPC", "MEC", "CEC"].map((g) => (
                      <button
                        key={g}
                        onClick={() => setGroupFilter(g)}
                        className={`px-3 py-1.5 rounded-xl text-xs font-medium border ${
                          groupFilter === g ? "bg-indigo-600 text-white border-indigo-600" : "bg-white border-slate-200 text-slate-600"
                        }`}
                      >
                        {g}
                      </button>
                    ))}
                  </div>
                ) : (
                  <div className="text-xs font-semibold text-slate-600">Student Profile & Certificates</div>
                )}
                <div className="flex gap-2">
                  {hasPerm("reports.export") && (
                    <button onClick={exportStudentsCsv} className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl border border-slate-200 bg-white text-xs font-medium hover:bg-slate-50">
                      <Download className="w-3.5 h-3.5" /> Export CSV
                    </button>
                  )}
                  {hasPerm("students.create") && (
                    <button onClick={() => setShowAddStudent((v) => !v)} className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-indigo-600 text-white text-xs font-medium">
                      <Plus className="w-3.5 h-3.5" /> Add Student
                    </button>
                  )}
                </div>
              </div>

              {showAddStudent && hasPerm("students.create") && (
                <form
                  onSubmit={async (e) => {
                    e.preventDefault();
                    await runAction("ADD_STUDENT", studentForm, "Student enrolled successfully");
                    setStudentForm({ fullName: "", mobile: "", group: "MPC", medium: "English", syllabus: "State", village: "" });
                    setShowAddStudent(false);
                  }}
                  className="rounded-2xl bg-white border border-indigo-200 p-4 grid sm:grid-cols-3 gap-3 text-xs"
                >
                  <input required placeholder="Full Name" value={studentForm.fullName} onChange={(e) => setStudentForm({ ...studentForm, fullName: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <input required placeholder="Mobile" value={studentForm.mobile} onChange={(e) => setStudentForm({ ...studentForm, mobile: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <input placeholder="Village / Town" value={studentForm.village} onChange={(e) => setStudentForm({ ...studentForm, village: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <select value={studentForm.group} onChange={(e) => setStudentForm({ ...studentForm, group: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2">
                    <option value="MPC">MPC</option><option value="BiPC">BiPC</option><option value="MEC">MEC</option><option value="CEC">CEC</option>
                  </select>
                  <select value={studentForm.medium} onChange={(e) => setStudentForm({ ...studentForm, medium: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2">
                    <option value="English">English Medium</option><option value="Telugu">Telugu Medium</option>
                  </select>
                  <button type="submit" className="rounded-lg bg-indigo-600 text-white font-semibold py-2">Save Student</button>
                </form>
              )}

              <div className="rounded-2xl bg-white border border-slate-200 overflow-x-auto shadow-sm">
                <table className="w-full text-xs text-left">
                  <thead className="bg-slate-50 text-slate-600">
                    <tr>
                      <th className="p-3">Admission No</th>
                      <th className="p-3">Student Name</th>
                      <th className="p-3">Combination</th>
                      <th className="p-3">Origin (Village/District)</th>
                      <th className="p-3">Coaching</th>
                      <th className="p-3">Attendance</th>
                      {(hasPerm("certificates.issue") || isStudentOrParent) && <th className="p-3">Certificates</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {filteredStudents.map((s) => (
                      <tr key={s.id} className="border-t border-slate-100">
                        <td className="p-3 font-mono font-semibold">{s.admissionNumber}</td>
                        <td className="p-3 font-medium">{s.fullName}<div className="text-[11px] text-slate-400">{s.mobile}</div></td>
                        <td className="p-3">{s.group} • {s.medium} • {s.syllabus}</td>
                        <td className="p-3">{s.village}, {s.district}</td>
                        <td className="p-3"><span className="px-2 py-0.5 rounded-full bg-indigo-50 text-indigo-700 font-medium">{s.coachingTrack}</span></td>
                        <td className="p-3">
                          <span className={`font-semibold ${s.attendancePercent < data.lowAttendanceThreshold ? "text-rose-600" : "text-emerald-700"}`}>
                            {s.attendancePercent}%
                          </span>
                        </td>
                        {(hasPerm("certificates.issue") || isStudentOrParent) && (
                          <td className="p-3">
                            <button onClick={() => notify(`Generated Bonafide & Hall Ticket for ${s.admissionNumber}`)} className="text-indigo-600 hover:underline font-medium">
                              Hall Ticket / Bonafide
                            </button>
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {activeTab === "admissions" && canViewTab("admissions") && (
            <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="font-semibold text-sm">Admission Workflow (Application → Verification → Approval → Confirmed)</h3>
              </div>
              <div className="space-y-3">
                {data.admissions.map((adm) => (
                  <div key={adm.id} className="p-4 rounded-xl border border-slate-200 flex flex-wrap items-center justify-between gap-3 text-xs">
                    <div>
                      <div className="font-semibold text-slate-900">{adm.applicationNumber} — {adm.studentName}</div>
                      <div className="text-slate-500">Parent: {adm.parentName} • {adm.group} ({adm.medium} / {adm.syllabus}) • Mode: {adm.mode}</div>
                      {adm.admissionNumber && <div className="text-emerald-700 font-semibold mt-0.5">Confirmed Admission No: {adm.admissionNumber}</div>}
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="px-2.5 py-1 rounded-full bg-amber-50 text-amber-800 font-semibold">{adm.stage}</span>
                      {adm.stage !== "ADMISSION_CONFIRMED" && hasPerm("admissions.approve") && (
                        <button
                          onClick={() => runAction("ADVANCE_ADMISSION", { id: adm.id, stage: "ADMISSION_CONFIRMED" }, `Confirmed admission for ${adm.studentName}`)}
                          className="px-3 py-1.5 rounded-lg bg-emerald-600 text-white font-medium"
                        >
                          Approve & Confirm
                        </button>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {activeTab === "crm" && canViewTab("crm") && (
            <div className="space-y-6">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex gap-2">
                  <button onClick={() => setCrmView("KANBAN")} className={`px-3 py-1.5 rounded-xl text-xs font-medium border ${crmView === "KANBAN" ? "bg-indigo-600 text-white" : "bg-white border-slate-200"}`}>Kanban Pipeline</button>
                  <button onClick={() => setCrmView("TABLE")} className={`px-3 py-1.5 rounded-xl text-xs font-medium border ${crmView === "TABLE" ? "bg-indigo-600 text-white" : "bg-white border-slate-200"}`}>Table & Area View</button>
                </div>
                {(hasPerm("crm.edit") || hasPerm("crm.assign")) && (
                  <button onClick={() => setShowAddLead((v) => !v)} className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-indigo-600 text-white text-xs font-medium">
                    <Plus className="w-3.5 h-3.5" /> Add Lead
                  </button>
                )}
              </div>

              {showAddLead && (hasPerm("crm.edit") || hasPerm("crm.assign")) && (
                <form
                  onSubmit={async (e) => {
                    e.preventDefault();
                    await runAction("ADD_LEAD", { ...leadForm, assignedAgent: session.user.role === "ADMISSION_AGENT" ? "Kiran Babu" : "Kiran Babu" }, "New admission lead registered");
                    setLeadForm({ studentName: "", parentName: "", mobile: "", village: "", district: "Medak", interestedGroup: "MPC", medium: "English" });
                    setShowAddLead(false);
                  }}
                  className="rounded-2xl bg-white border border-indigo-200 p-4 grid sm:grid-cols-3 gap-3 text-xs"
                >
                  <input required placeholder="Student Name" value={leadForm.studentName} onChange={(e) => setLeadForm({ ...leadForm, studentName: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <input required placeholder="Parent Name" value={leadForm.parentName} onChange={(e) => setLeadForm({ ...leadForm, parentName: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <input required placeholder="Mobile" value={leadForm.mobile} onChange={(e) => setLeadForm({ ...leadForm, mobile: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <input placeholder="Village / Town" value={leadForm.village} onChange={(e) => setLeadForm({ ...leadForm, village: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2" />
                  <select value={leadForm.interestedGroup} onChange={(e) => setLeadForm({ ...leadForm, interestedGroup: e.target.value })} className="rounded-lg border border-slate-300 px-3 py-2">
                    <option value="MPC">MPC</option><option value="BiPC">BiPC</option><option value="MEC">MEC</option><option value="CEC">CEC</option><option value="HEC">HEC</option>
                  </select>
                  <button type="submit" className="rounded-lg bg-indigo-600 text-white font-semibold py-2">Save Lead</button>
                </form>
              )}

              {crmView === "KANBAN" ? (
                <div className="grid md:grid-cols-3 gap-4">
                  {(["NEW_LEAD", "COUNSELLING", "APPLICATION_SUBMITTED"] as const).map((col) => (
                    <div key={col} className="rounded-2xl bg-slate-100 p-3 space-y-2.5">
                      <div className="text-xs font-bold text-slate-700">{col.replace("_", " ")}</div>
                      {scopedLeads.filter((l) => l.stage === col || (col === "COUNSELLING" && l.stage === "CAMPUS_VISIT")).map((lead) => (
                        <div key={lead.id} className="rounded-xl bg-white p-3 border border-slate-200 text-xs space-y-1.5 shadow-sm">
                          <div className="font-semibold text-slate-900">{lead.studentName} ({lead.interestedGroup})</div>
                          <div className="text-slate-500">{lead.village || lead.town}, {lead.district} • {lead.source}</div>
                          <div className="text-[11px] text-indigo-700">Agent: {lead.assignedAgent} • Follow-up: {lead.nextFollowupDate}</div>
                          {(hasPerm("crm.edit") || hasPerm("crm.assign")) && lead.stage !== "APPLICATION_SUBMITTED" && (
                            <button
                              onClick={() => runAction("MOVE_LEAD", { id: lead.id, stage: "APPLICATION_SUBMITTED" }, `Updated ${lead.studentName} stage`)}
                              className="text-[11px] text-emerald-700 font-semibold hover:underline"
                            >
                              Advance Stage →
                            </button>
                          )}
                        </div>
                      ))}
                    </div>
                  ))}
                </div>
              ) : (
                <div className="rounded-2xl bg-white border border-slate-200 overflow-x-auto">
                  <table className="w-full text-xs text-left">
                    <thead className="bg-slate-50">
                      <tr><th className="p-3">Student</th><th className="p-3">Group</th><th className="p-3">Village/Town/District</th><th className="p-3">Agent</th><th className="p-3">Stage</th><th className="p-3">Follow-up</th></tr>
                    </thead>
                    <tbody>
                      {scopedLeads.map((l) => (
                        <tr key={l.id} className="border-t border-slate-100">
                          <td className="p-3 font-medium">{l.studentName}</td>
                          <td className="p-3">{l.interestedGroup}</td>
                          <td className="p-3">{l.village || l.town}, {l.mandal}, {l.district}</td>
                          <td className="p-3">{l.assignedAgent}</td>
                          <td className="p-3">{l.stage}</td>
                          <td className="p-3">{l.nextFollowupDate}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              <div className="grid md:grid-cols-2 gap-4">
                {data.campaigns.map((c) => (
                  <div key={c.id} className="rounded-2xl bg-white border border-slate-200 p-4 text-xs space-y-1.5">
                    <div className="font-semibold text-slate-900">{c.name}</div>
                    <div className="text-slate-500">Area: {c.location} • Agents: {c.assignedAgents.join(", ")}</div>
                    <div className="flex justify-between pt-1 font-medium text-indigo-700">
                      <span>Leads: {c.actualLeads}/{c.targetLeads}</span>
                      <span>Admissions: {c.actualAdmissions}/{c.targetAdmissions}</span>
                      <span>₹{c.feesCollected.toLocaleString("en-IN")}</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {activeTab === "fees" && canViewTab("fees") && (
            <div className="space-y-6">
              <div className="rounded-2xl bg-white border border-slate-200 overflow-x-auto shadow-sm">
                <table className="w-full text-xs text-left">
                  <thead className="bg-slate-50 text-slate-600">
                    <tr>
                      <th className="p-3">Student</th><th className="p-3">Plan</th><th className="p-3">Total</th><th className="p-3">Scholarship/Disc</th><th className="p-3">Paid</th><th className="p-3">Pending</th><th className="p-3">{hasPerm("payments.create") ? "Action" : "Status"}</th>
                    </tr>
                  </thead>
                  <tbody>
                    {scopedFees.map((f) => (
                      <tr key={f.id} className="border-t border-slate-100">
                        <td className="p-3 font-medium">{f.studentName} <span className="text-slate-400">({f.admissionNumber})</span></td>
                        <td className="p-3">{f.schedulePlan}</td>
                        <td className="p-3">₹{f.totalFee.toLocaleString("en-IN")}</td>
                        <td className="p-3 text-emerald-700">₹{(f.discount + f.scholarship).toLocaleString("en-IN")}</td>
                        <td className="p-3 font-semibold">₹{f.paidAmount.toLocaleString("en-IN")}</td>
                        <td className="p-3 font-semibold text-rose-600">₹{f.pendingAmount.toLocaleString("en-IN")}</td>
                        <td className="p-3">
                          {f.pendingAmount > 0 && hasPerm("payments.create") ? (
                            <button
                              onClick={() => runAction("COLLECT_FEE", { feeId: f.id, amount: Math.min(10000, f.pendingAmount), mode: "UPI" }, `Recorded ₹${Math.min(10000, f.pendingAmount).toLocaleString("en-IN")} payment`)}
                              className="px-2.5 py-1 rounded-lg bg-indigo-600 text-white font-medium"
                            >
                              Collect ₹{Math.min(10000, f.pendingAmount).toLocaleString("en-IN")}
                            </button>
                          ) : (
                            <span className="text-emerald-700 font-semibold">{f.status}</span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
                <h3 className="font-semibold text-sm mb-3">Payment Receipts</h3>
                <div className="space-y-2 text-xs">
                  {scopedPayments.map((p) => (
                    <div key={p.id} className="flex items-center justify-between p-2.5 rounded-xl bg-slate-50 border border-slate-100">
                      <div><span className="font-mono font-semibold">{p.receiptNumber}</span> — {p.studentName} ({p.mode})</div>
                      <div className="font-bold text-emerald-700">₹{p.amount.toLocaleString("en-IN")} • {p.paidAt}</div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {activeTab === "attendance" && canViewTab("attendance") && (
            <div className="space-y-4">
              <div className="rounded-2xl bg-white border border-slate-200 p-4 flex flex-wrap items-center justify-between gap-3 text-xs">
                <div>
                  <span className="font-semibold">Low Attendance Alert Threshold:</span>{" "}
                  <span className="text-rose-600 font-bold">{data.lowAttendanceThreshold}%</span>
                </div>
                {hasPerm("attendance.threshold") ? (
                  <div className="flex gap-2">
                    {[75, 70, 65].map((th) => (
                      <button
                        key={th}
                        onClick={() => runAction("UPDATE_ATTENDANCE_THRESHOLD", { threshold: th }, `Updated threshold to ${th}%`)}
                        className={`px-3 py-1 rounded-lg border font-medium ${data.lowAttendanceThreshold === th ? "bg-slate-900 text-white" : "bg-white border-slate-200"}`}
                      >
                        {th}%
                      </button>
                    ))}
                  </div>
                ) : (
                  <span className="text-[11px] text-slate-400">Configured by Principal / Admin</span>
                )}
              </div>

              <div className="rounded-2xl bg-white border border-slate-200 overflow-x-auto shadow-sm">
                <table className="w-full text-xs text-left">
                  <thead className="bg-slate-50">
                    <tr>
                      <th className="p-3">Student</th>
                      <th className="p-3">Section</th>
                      <th className="p-3">Attendance %</th>
                      {hasPerm("attendance.create") && <th className="p-3">Mark Today</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {filteredStudents.map((s) => (
                      <tr key={s.id} className="border-t border-slate-100">
                        <td className="p-3 font-medium">{s.fullName} ({s.admissionNumber})</td>
                        <td className="p-3">{s.section}</td>
                        <td className="p-3">
                          <span className={`font-bold ${s.attendancePercent < data.lowAttendanceThreshold ? "text-rose-600" : "text-emerald-700"}`}>
                            {s.attendancePercent}% {s.attendancePercent < data.lowAttendanceThreshold ? "(LOW ALERT)" : ""}
                          </span>
                        </td>
                        {hasPerm("attendance.create") && (
                          <td className="p-3 flex gap-2">
                            <button onClick={() => runAction("MARK_ATTENDANCE", { studentId: s.id, present: true }, `Marked ${s.fullName} Present`)} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 font-semibold">Present</button>
                            <button onClick={() => runAction("MARK_ATTENDANCE", { studentId: s.id, present: false }, `Marked ${s.fullName} Absent`)} className="px-2.5 py-1 rounded-lg bg-rose-50 text-rose-700 font-semibold">Absent</button>
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {activeTab === "exams" && canViewTab("exams") && (
            <div className="space-y-6">
              <div className="flex justify-between items-center">
                <h3 className="font-semibold text-sm">Examinations, Subject Marks & Official Mark List</h3>
                <button onClick={() => setShowMarkList((v) => !v)} className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-indigo-600 text-white text-xs font-medium">
                  <Printer className="w-3.5 h-3.5" /> {showMarkList ? "Hide Mark List" : "View Printable Mark List"}
                </button>
              </div>

              {showMarkList && (
                <div className="rounded-2xl bg-white border-2 border-indigo-200 p-6 shadow-md space-y-4">
                  <div className="flex justify-between items-start border-b border-slate-200 pb-3">
                    <div>
                      <div className="text-lg font-bold text-indigo-900">MERUGU JUNIOR COLLEGE — OFFICIAL MARK LIST</div>
                      <div className="text-xs text-slate-500">Academic Year 2026-27 • Quarterly Examination • State Syllabus (English Medium)</div>
                    </div>
                    <button onClick={() => window.print()} className="no-print px-3 py-1.5 rounded-lg bg-slate-900 text-white text-xs font-medium">Print / Save PDF</button>
                  </div>
                  <div className="text-xs grid sm:grid-cols-3 gap-2">
                    <div><span className="text-slate-500">Student:</span> <strong>Aarav Reddy</strong></div>
                    <div><span className="text-slate-500">Admission No:</span> <strong>ADM-2026-001</strong></div>
                    <div><span className="text-slate-500">Group:</span> <strong>MPC (JEE Batch)</strong></div>
                  </div>
                  <table className="w-full text-xs text-left border border-slate-200">
                    <thead className="bg-slate-50"><tr><th className="p-2">Subject</th><th className="p-2">Max Marks</th><th className="p-2">Obtained</th><th className="p-2">Grade</th><th className="p-2">Result</th></tr></thead>
                    <tbody>
                      {data.marks.map((m) => (
                        <tr key={m.id} className="border-t border-slate-200">
                          <td className="p-2">{m.subjectName}</td><td className="p-2">{m.maxMarks}</td><td className="p-2 font-semibold">{m.obtainedMarks}</td><td className="p-2">{m.grade}</td><td className="p-2 text-emerald-700 font-semibold">{m.result}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
                <h4 className="font-semibold text-sm mb-3">EAMCET / JEE / NEET Mock Test & Campus Rank Analytics</h4>
                <div className="grid md:grid-cols-2 gap-3">
                  {scopedCoachingTests.map((ct) => (
                    <div key={ct.id} className="p-3.5 rounded-xl bg-slate-50 border border-slate-200 text-xs flex justify-between">
                      <div>
                        <div className="font-semibold">{ct.studentName} ({ct.track})</div>
                        <div className="text-slate-500">{ct.testName} • {ct.testDate}</div>
                        <div className="text-amber-700 mt-1">Focus Area: {ct.weakSubject}</div>
                      </div>
                      <div className="text-right">
                        <div className="text-base font-bold text-indigo-700">#{ct.campusRank}</div>
                        <div>{ct.score}/{ct.maxScore}</div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {activeTab === "payroll" && canViewTab("payroll") && (
            <div className="rounded-2xl bg-white border border-slate-200 overflow-x-auto shadow-sm">
              <table className="w-full text-xs text-left">
                <thead className="bg-slate-50">
                  <tr>
                    <th className="p-3">Emp ID</th>
                    <th className="p-3">Lecturer</th>
                    <th className="p-3">Department</th>
                    <th className="p-3">Assigned</th>
                    <th className="p-3">Attendance</th>
                    <th className="p-3">Net Salary</th>
                    <th className="p-3">Leave / Status</th>
                    {hasPerm("payroll.process") && <th className="p-3">Action</th>}
                  </tr>
                </thead>
                <tbody>
                  {data.teachers.map((t) => (
                    <tr key={t.id} className="border-t border-slate-100">
                      <td className="p-3 font-mono font-semibold">{t.employeeId}</td>
                      <td className="p-3 font-medium">{t.fullName}<div className="text-[11px] text-slate-400">{t.qualification}</div></td>
                      <td className="p-3">{t.department} ({t.designation})</td>
                      <td className="p-3">{t.assignedClasses}</td>
                      <td className="p-3 text-emerald-700 font-semibold">{t.attendancePercent}%</td>
                      <td className="p-3 font-semibold">₹{t.netSalary.toLocaleString("en-IN")}</td>
                      <td className="p-3">{t.leaveStatus}</td>
                      {hasPerm("payroll.process") && (
                        <td className="p-3">
                          <button
                            onClick={() => runAction("PROCESS_PAYROLL", { teacherId: t.id }, `Processed payroll & cleared leave for ${t.fullName}`)}
                            className="px-2.5 py-1 rounded-lg bg-indigo-600 text-white font-medium hover:bg-indigo-700"
                          >
                            Process Payroll
                          </button>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {activeTab === "operations" && canViewTab("operations") && <CampusOperationsPanel data={data} />}

          {activeTab === "reports_ai" && canViewTab("reports_ai") && (
            <div className="grid lg:grid-cols-2 gap-6">
              <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm space-y-4">
                <div className="flex items-center justify-between">
                  <h3 className="font-semibold text-sm flex items-center gap-2"><BarChart3 className="w-4 h-4 text-indigo-600" /> Reports & Exports</h3>
                  {hasPerm("reports.export") && hasPerm("students.view") && (
                    <button onClick={exportStudentsCsv} className="px-3 py-1.5 rounded-lg bg-indigo-600 text-white text-xs font-medium">Download CSV / Excel</button>
                  )}
                </div>
                <div className="grid grid-cols-2 gap-3 text-xs">
                  {hasPerm("students.view") && (
                    <div className="p-3 rounded-xl bg-slate-50 border border-slate-200">Group-wise Students: MPC ({data.students.filter((s) => s.group === "MPC").length}), BiPC ({data.students.filter((s) => s.group === "BiPC").length})</div>
                  )}
                  {hasPerm("fees.view") && (
                    <div className="p-3 rounded-xl bg-slate-50 border border-slate-200">Pending Fees: ₹{feesPending.toLocaleString("en-IN")}</div>
                  )}
                  {hasPerm("attendance.view") && (
                    <div className="p-3 rounded-xl bg-slate-50 border border-slate-200">Low Attendance Alerts: {lowAttStudents.length}</div>
                  )}
                  {hasPerm("crm.view") && (
                    <div className="p-3 rounded-xl bg-slate-50 border border-slate-200">Assigned Leads & Referrals: {scopedLeads.length} / {data.referrals.length}</div>
                  )}
                  {hasPerm("payroll.view") && (
                    <div className="p-3 rounded-xl bg-slate-50 border border-slate-200">Faculty Payroll: {data.teachers.length} Staff (₹{data.teachers.reduce((sum, t) => sum + t.netSalary, 0).toLocaleString("en-IN")})</div>
                  )}
                  {hasPerm("assets.manage") && (
                    <div className="p-3 rounded-xl bg-slate-50 border border-slate-200">Assets / Hostel / Bus: {data.assets.length} / {data.hostels.length} / {data.transportRoutes.length}</div>
                  )}
                </div>
              </div>

              {hasPerm("ai.query") && (
                <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm space-y-4">
                  <h3 className="font-semibold text-sm flex items-center gap-2"><Sparkles className="w-4 h-4 text-indigo-600" /> Permission-Aware AI Assistant</h3>
                  <form onSubmit={submitAiQuery} className="flex gap-2">
                    <input
                      value={aiPrompt}
                      onChange={(e) => setAiPrompt(e.target.value)}
                      placeholder='Ask about modules authorized for your role...'
                      className="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-xs"
                    />
                    <button type="submit" className="px-4 py-2 rounded-xl bg-indigo-600 text-white text-xs font-semibold">Ask AI</button>
                  </form>
                  <div className="space-y-2.5 max-h-64 overflow-y-auto">
                    {aiMessages.map((m, idx) => (
                      <div key={idx} className="p-3 rounded-xl bg-slate-50 border border-slate-200 text-xs space-y-1">
                        <div className="font-semibold text-indigo-700">Q: {m.q}</div>
                        <div className="text-slate-800">{m.a}</div>
                        <div className="text-[11px] text-slate-400">Sources: {m.sources.join(", ")}</div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          {activeTab === "rbac_audit" && canViewTab("rbac_audit") && (
            <div className="grid lg:grid-cols-2 gap-6">
              <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm space-y-3">
                <h3 className="font-semibold text-sm">Notifications & Gateway Channels (WhatsApp / SMS / Email)</h3>
                {data.notifications.map((n) => (
                  <div key={n.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 text-xs">
                    <div className="font-semibold text-slate-900">[{n.channel}] {n.title}</div>
                    <div className="text-slate-600 mt-0.5">{n.message}</div>
                  </div>
                ))}
              </div>
              <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm space-y-3">
                <h3 className="font-semibold text-sm">Immutable Audit Logs</h3>
                {data.auditLogs.map((a) => (
                  <div key={a.id} className="p-2.5 rounded-xl bg-slate-50 border border-slate-100 text-xs">
                    <div className="font-semibold">{a.module} • {a.action} <span className="text-slate-400 font-normal">({a.timestamp})</span></div>
                    <div className="text-slate-600">{a.summary}</div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}
