import { useState } from "react";
import { Cloud, Server, GraduationCap, IndianRupee, CalendarCheck, Award, Users, ShieldCheck } from "lucide-react";

type ServerProfile = "AWS_CLOUD" | "ON_PREM";

const PROFILES: Record<ServerProfile, { label: string; apiUrl: string; campus: string }> = {
  AWS_CLOUD: {
    label: "AWS Cloud (Production ALB)",
    apiUrl: "https://api.college-erp.merugu.edu.in",
    campus: "JCE-HYD — Jubilee Hills Junior College",
  },
  ON_PREM: {
    label: "College On-Premises LAN Server",
    apiUrl: "http://192.168.1.50:8080",
    campus: "JCE-VIJ — Benz Circle Residential Campus",
  },
};

export default function App() {
  const [profile, setProfile] = useState<ServerProfile>("ON_PREM");
  const [customUrl, setCustomUrl] = useState(PROFILES.ON_PREM.apiUrl);
  const [tab, setTab] = useState<"counter" | "admissions" | "attendance" | "exams">("counter");
  const [healthStatus, setHealthStatus] = useState("Ready (Desktop Offline-Safe Shell)");

  async function probeServer() {
    setHealthStatus("Checking backend /actuator/health...");
    try {
      const res = await fetch(`${customUrl}/actuator/health`);
      setHealthStatus(res.ok ? `Connected (HTTP ${res.status})` : `Server responded HTTP ${res.status}`);
    } catch {
      setHealthStatus("Offline / Server unreachable — switch profile or start Docker backend");
    }
  }

  return (
    <div className="min-h-screen flex bg-slate-100 text-slate-900">
      <aside className="w-64 bg-slate-950 text-slate-100 p-4 flex flex-col justify-between">
        <div className="space-y-6">
          <div className="flex items-center gap-2.5">
            <GraduationCap className="w-6 h-6 text-indigo-400" />
            <div>
              <div className="font-bold text-sm">Merugu Junior College</div>
              <div className="text-[11px] text-slate-400">Windows Desktop Workstation</div>
            </div>
          </div>

          <nav className="space-y-1 text-xs">
            <button onClick={() => setTab("counter")} className={`w-full flex items-center gap-2 px-3 py-2 rounded-xl ${tab === "counter" ? "bg-indigo-600 text-white" : "text-slate-300 hover:bg-slate-800"}`}>
              <IndianRupee className="w-4 h-4" /> Fee Counter & Receipts
            </button>
            <button onClick={() => setTab("admissions")} className={`w-full flex items-center gap-2 px-3 py-2 rounded-xl ${tab === "admissions" ? "bg-indigo-600 text-white" : "text-slate-300 hover:bg-slate-800"}`}>
              <Users className="w-4 h-4" /> Walk-in Admissions Desk
            </button>
            <button onClick={() => setTab("attendance")} className={`w-full flex items-center gap-2 px-3 py-2 rounded-xl ${tab === "attendance" ? "bg-indigo-600 text-white" : "text-slate-300 hover:bg-slate-800"}`}>
              <CalendarCheck className="w-4 h-4" /> Biometric & Attendance
            </button>
            <button onClick={() => setTab("exams")} className={`w-full flex items-center gap-2 px-3 py-2 rounded-xl ${tab === "exams" ? "bg-indigo-600 text-white" : "text-slate-300 hover:bg-slate-800"}`}>
              <Award className="w-4 h-4" /> Mark Lists & Hall Tickets
            </button>
          </nav>
        </div>

        <div className="rounded-xl bg-slate-900 border border-slate-800 p-3 text-[11px] space-y-1">
          <div className="flex items-center gap-1.5 font-semibold text-emerald-400">
            <ShieldCheck className="w-3.5 h-3.5" /> Tauri 2 Native Shell
          </div>
          <div className="text-slate-400">{PROFILES[profile].campus}</div>
        </div>
      </aside>

      <main className="flex-1 p-6 space-y-5">
        <div className="rounded-2xl bg-white border border-slate-200 p-4 flex flex-wrap items-center justify-between gap-3 shadow-sm">
          <div className="flex items-center gap-2">
            <button
              onClick={() => { setProfile("AWS_CLOUD"); setCustomUrl(PROFILES.AWS_CLOUD.apiUrl); }}
              className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold border ${profile === "AWS_CLOUD" ? "bg-sky-50 border-sky-300 text-sky-800" : "bg-white border-slate-200"}`}
            >
              <Cloud className="w-3.5 h-3.5" /> AWS Cloud
            </button>
            <button
              onClick={() => { setProfile("ON_PREM"); setCustomUrl(PROFILES.ON_PREM.apiUrl); }}
              className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold border ${profile === "ON_PREM" ? "bg-amber-50 border-amber-300 text-amber-800" : "bg-white border-slate-200"}`}
            >
              <Server className="w-3.5 h-3.5" /> College On-Premises
            </button>
          </div>

          <div className="flex items-center gap-2 text-xs">
            <input
              value={customUrl}
              onChange={(e) => setCustomUrl(e.target.value)}
              className="w-64 rounded-lg border border-slate-300 px-2.5 py-1.5 font-mono text-xs"
            />
            <button onClick={probeServer} className="px-3 py-1.5 rounded-lg bg-slate-900 text-white font-medium">
              Test Connection
            </button>
          </div>
        </div>

        <div className="text-xs text-slate-600 px-1">Status: <strong>{healthStatus}</strong></div>

        <div className="rounded-2xl bg-white border border-slate-200 p-6 shadow-sm space-y-3">
          <h2 className="text-base font-bold text-slate-900">
            {tab === "counter" && "Cash / UPI Fee Counter & Thermal Receipt Workstation"}
            {tab === "admissions" && "Front-Desk Walk-in Admission & Document Scanner"}
            {tab === "attendance" && "Biometric Device Sync & Daily Attendance Monitor"}
            {tab === "exams" && "Batch Print Hall Tickets & Official IPE Mark Lists"}
          </h2>
          <p className="text-xs text-slate-600 leading-relaxed">
            Connected to <span className="font-mono">{customUrl}</span>. Windows staff workstations use Tauri 2 native printing and dual-profile failover between AWS Cloud and local College LAN PostgreSQL servers.
          </p>
        </div>
      </main>
    </div>
  );
}
