"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { GraduationCap, Cloud, Server, ShieldCheck, KeyRound, ArrowRight, CheckCircle2 } from "lucide-react";
import { CAMPUSES } from "@/lib/college-store";
import { AuthSession } from "@/lib/college-types";

const SANDBOX_ROLES = [
  { username: "superadmin", label: "Super Admin" },
  { username: "principal", label: "Principal" },
  { username: "accountant", label: "Accountant" },
  { username: "hr", label: "HR Admin" },
  { username: "faculty", label: "Faculty" },
  { username: "agent", label: "Admission Agent" },
  { username: "student", label: "Student" },
  { username: "parent", label: "Parent" },
  { username: "assets", label: "Asset Manager" },
];

export default function LoginPage() {
  const router = useRouter();
  const [campusCode, setCampusCode] = useState(CAMPUSES[0].code);
  const [username, setUsername] = useState("superadmin");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [showForgot, setShowForgot] = useState(false);
  const [resetEmail, setResetEmail] = useState("");
  const [resetNotice, setResetNotice] = useState("");

  async function handleLogin(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError("");
    try {
      const res = await fetch("/api/v1/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password, campusCode }),
      });
      const data = await res.json();
      if (!res.ok) {
        setError(data.message || "Authentication failed");
        return;
      }
      const session = data as AuthSession;
      localStorage.setItem("jce_session", JSON.stringify(session));
      router.push(session.targetRoute || "/dashboard");
    } catch {
      setError("Unable to reach authentication server.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-950 via-indigo-950 to-slate-900 text-white flex items-center justify-center p-4">
      <div className="max-w-5xl w-full grid md:grid-cols-2 gap-6 items-stretch">
        <div className="rounded-3xl bg-white/5 border border-white/10 p-8 flex flex-col justify-between backdrop-blur-md">
          <div>
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/20 border border-indigo-400/30 text-indigo-200 text-xs font-medium mb-6">
              <GraduationCap className="w-4 h-4" />
              Merugu Junior College ERP • MPC / BiPC / MEC / CEC / HEC
            </div>
            <h1 className="text-3xl font-bold tracking-tight leading-tight">
              Unified Cloud & On-Premise Junior College Platform
            </h1>
            <p className="text-slate-300 mt-3 text-sm leading-relaxed">
              Built for Web, Windows Desktop (Tauri 2), Android & iOS (Kotlin Multiplatform) with Spring Boot 3.4, React 19, and PostgreSQL.
            </p>

            <div className="mt-6 space-y-3 text-sm text-slate-200">
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-4 h-4 text-emerald-400 mt-0.5 shrink-0" />
                <span>Admissions CRM Kanban + Field Campaigns & Village/Mandal Analytics</span>
              </div>
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-4 h-4 text-emerald-400 mt-0.5 shrink-0" />
                <span>Fees, Scholarships, Installments, Receipts & Payment Webhooks</span>
              </div>
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-4 h-4 text-emerald-400 mt-0.5 shrink-0" />
                <span>Attendance Alerts (75%/70%/65%), IPE Mark Lists & JEE/NEET/EAMCET Coaching</span>
              </div>
              <div className="flex items-start gap-3">
                <CheckCircle2 className="w-4 h-4 text-emerald-400 mt-0.5 shrink-0" />
                <span>Teacher Payroll, Assets, Hostel, Transport, Library & Permission-Aware AI</span>
              </div>
            </div>
          </div>

          <div className="mt-8 pt-6 border-t border-white/10 grid grid-cols-2 gap-3 text-xs">
            <div className="rounded-xl bg-white/5 p-3 border border-white/10">
              <div className="flex items-center gap-1.5 text-sky-300 font-semibold">
                <Cloud className="w-4 h-4" /> AWS Cloud Ready
              </div>
              <p className="text-slate-400 mt-1">ECS Fargate + RDS PostgreSQL + S3 + CloudFront</p>
            </div>
            <div className="rounded-xl bg-white/5 p-3 border border-white/10">
              <div className="flex items-center gap-1.5 text-amber-300 font-semibold">
                <Server className="w-4 h-4" /> College On-Premises
              </div>
              <p className="text-slate-400 mt-1">Docker Compose + MinIO + Local LAN TLS + Backups</p>
            </div>
          </div>
        </div>

        <div className="rounded-3xl bg-white text-slate-900 p-8 shadow-2xl">
          <div className="flex items-center justify-between mb-6">
            <div>
              <h2 className="text-2xl font-bold text-slate-900">Campus Sign In</h2>
              <p className="text-xs text-slate-500 mt-0.5">Role-based portal routing for all 10 college roles</p>
            </div>
            <ShieldCheck className="w-8 h-8 text-indigo-600" />
          </div>

          <form onSubmit={handleLogin} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1">Campus & Deployment</label>
              <select
                value={campusCode}
                onChange={(e) => setCampusCode(e.target.value)}
                className="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm bg-slate-50 focus:outline-none focus:ring-2 focus:ring-indigo-500"
              >
                {CAMPUSES.map((c) => (
                  <option key={c.code} value={c.code}>
                    {c.name} ({c.deploymentMode === "AWS_CLOUD" ? "AWS Cloud" : "On-Premises"})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1">Username or Email</label>
              <input
                type="text"
                required
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder="e.g. superadmin, principal, faculty, agent, student"
                className="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
            </div>

            <div>
              <div className="flex items-center justify-between mb-1">
                <label className="block text-xs font-semibold text-slate-600">Password</label>
                <button
                  type="button"
                  onClick={() => setShowForgot((v) => !v)}
                  className="text-xs text-indigo-600 hover:underline font-medium"
                >
                  Forgot password?
                </button>
              </div>
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter account password (see DEMO_ACCOUNTS_CREDENTIALS.md)"
                className="w-full rounded-xl border border-slate-300 px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
            </div>

            {error && <div className="rounded-xl bg-rose-50 border border-rose-200 text-rose-700 text-xs px-3 py-2">{error}</div>}

            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-semibold py-2.5 text-sm flex items-center justify-center gap-2 transition disabled:opacity-60"
            >
              {loading ? "Signing in..." : "Sign In to Campus ERP"}
              <ArrowRight className="w-4 h-4" />
            </button>
          </form>

          {showForgot && (
            <div className="mt-4 p-3 rounded-xl bg-slate-50 border border-slate-200 space-y-2">
              <div className="flex items-center gap-1.5 text-xs font-semibold text-slate-700">
                <KeyRound className="w-3.5 h-3.5" /> Reset Password
              </div>
              <div className="flex gap-2">
                <input
                  type="text"
                  value={resetEmail}
                  onChange={(e) => setResetEmail(e.target.value)}
                  placeholder="Registered email or username"
                  className="flex-1 rounded-lg border border-slate-300 px-2.5 py-1.5 text-xs"
                />
                <button
                  type="button"
                  onClick={() => setResetNotice("If the account exists, reset instructions have been sent.")}
                  className="rounded-lg bg-slate-800 text-white px-3 py-1.5 text-xs font-medium"
                >
                  Send Link
                </button>
              </div>
              {resetNotice && <p className="text-xs text-emerald-700">{resetNotice}</p>}
            </div>
          )}

          <div className="mt-6 pt-5 border-t border-slate-200">
            <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-400 mb-2">
              Quick Select Role Username
            </p>
            <div className="flex flex-wrap gap-1.5">
              {SANDBOX_ROLES.map((r) => (
                <button
                  key={r.username}
                  type="button"
                  onClick={() => setUsername(r.username)}
                  className={`px-2.5 py-1 rounded-lg text-xs border transition ${
                    username === r.username
                      ? "bg-indigo-50 border-indigo-300 text-indigo-700 font-semibold"
                      : "bg-white border-slate-200 text-slate-600 hover:bg-slate-50"
                  }`}
                >
                  {r.label}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
