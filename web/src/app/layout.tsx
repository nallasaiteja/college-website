import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Merugu Junior College ERP — Multi-Campus Academic & Admissions Platform",
  description:
    "Cloud & On-Premise Junior College ERP for MPC, BiPC, MEC, CEC, HEC: Admissions CRM, Fees, Attendance, Exams, Entrance Coaching, Payroll, Assets & AI Assistant.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className="antialiased bg-slate-50 text-slate-900">{children}</body>
    </html>
  );
}
