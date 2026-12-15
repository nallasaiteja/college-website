"use client";

import { ErpSnapshot } from "@/lib/college-types";

export function AcademicMasterPanel({ data }: { data: ErpSnapshot }) {
  const groups = [
    { code: "MPC", title: "Mathematics, Physics & Chemistry", track: "JEE / EAMCET", mediums: "English / Telugu", syllabus: "State / Central" },
    { code: "BiPC", title: "Biology, Physics & Chemistry", track: "NEET / EAMCET", mediums: "English / Telugu", syllabus: "State / Central" },
    { code: "MEC", title: "Mathematics, Economics & Commerce", track: "CA-CPT / IPMAT", mediums: "English", syllabus: "State" },
    { code: "CEC", title: "Civics, Economics & Commerce", track: "CLAT / B.Com", mediums: "English / Telugu", syllabus: "State" },
    { code: "HEC", title: "History, Economics & Civics", track: "UPSC / Civils Foundation", mediums: "English / Telugu", syllabus: "State" },
  ];

  const timetable = [
    { day: "Mon - Sat", p1: "08:30 - 09:30 Maths IA / Botany", p2: "09:30 - 10:30 Physics", p3: "10:45 - 11:45 Chemistry", p4: "11:45 - 12:45 English", p5: "01:45 - 04:00 JEE / NEET Practice Lab" },
  ];

  return (
    <div className="space-y-6">
      <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {groups.map((g) => (
          <div key={g.code} className="rounded-2xl bg-white border border-slate-200 p-4 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="px-2.5 py-1 rounded-lg bg-indigo-50 text-indigo-700 font-bold text-xs">{g.code}</span>
              <span className="text-xs text-slate-500">{g.syllabus}</span>
            </div>
            <h3 className="font-semibold text-slate-900 mt-2">{g.title}</h3>
            <p className="text-xs text-slate-500 mt-1">Mediums: {g.mediums}</p>
            <p className="text-xs text-emerald-700 font-medium mt-1">Coaching: {g.track}</p>
          </div>
        ))}
      </div>

      <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
        <h3 className="font-semibold text-slate-900 mb-3">Junior College Bell & Period Timetable ({data.campus.code})</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-xs text-left">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="p-2.5">Days</th>
                <th className="p-2.5">Period 1</th>
                <th className="p-2.5">Period 2</th>
                <th className="p-2.5">Period 3</th>
                <th className="p-2.5">Period 4</th>
                <th className="p-2.5">Afternoon Coaching</th>
              </tr>
            </thead>
            <tbody>
              {timetable.map((t) => (
                <tr key={t.day} className="border-t border-slate-100">
                  <td className="p-2.5 font-semibold">{t.day}</td>
                  <td className="p-2.5">{t.p1}</td>
                  <td className="p-2.5">{t.p2}</td>
                  <td className="p-2.5">{t.p3}</td>
                  <td className="p-2.5">{t.p4}</td>
                  <td className="p-2.5 text-indigo-700 font-medium">{t.p5}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export function CampusOperationsPanel({ data }: { data: ErpSnapshot }) {
  return (
    <div className="space-y-6">
      <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
        <h3 className="font-semibold text-slate-900 mb-3">Asset Management (IT, Science Labs, Furniture & Vehicles)</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-xs text-left">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                <th className="p-2.5">Asset Code</th>
                <th className="p-2.5">Name</th>
                <th className="p-2.5">Category</th>
                <th className="p-2.5">Assigned To</th>
                <th className="p-2.5">Warranty</th>
                <th className="p-2.5">Next Maintenance</th>
                <th className="p-2.5">Status</th>
              </tr>
            </thead>
            <tbody>
              {data.assets.map((a) => (
                <tr key={a.id} className="border-t border-slate-100">
                  <td className="p-2.5 font-mono font-semibold">{a.assetCode}</td>
                  <td className="p-2.5">{a.name}</td>
                  <td className="p-2.5">{a.category}</td>
                  <td className="p-2.5">{a.assignedTo} ({a.location})</td>
                  <td className="p-2.5">{a.warrantyExpiry}</td>
                  <td className="p-2.5">{a.nextMaintenance}</td>
                  <td className="p-2.5"><span className="px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 font-medium">{a.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-6">
        <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
          <h3 className="font-semibold text-slate-900 mb-3">Residential Hostel & Mess Allocations</h3>
          {data.hostels.map((h) => (
            <div key={h.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 text-xs space-y-1">
              <div className="font-semibold text-slate-900">{h.studentName} — {h.blockName}</div>
              <div className="text-slate-600">Room/Bed: {h.roomBed} • Mess: {h.messPlan}</div>
              <div className="text-slate-500">Warden: {h.wardenName} • Monthly Fee: ₹{h.monthlyFee.toLocaleString("en-IN")}</div>
            </div>
          ))}
        </div>

        <div className="rounded-2xl bg-white border border-slate-200 p-5 shadow-sm">
          <h3 className="font-semibold text-slate-900 mb-3">College Bus & Transport Routes</h3>
          {data.transportRoutes.map((r) => (
            <div key={r.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 text-xs space-y-1">
              <div className="font-semibold text-slate-900">{r.routeCode}: {r.routeName}</div>
              <div className="text-slate-600">Vehicle: {r.vehicleNumber} • Driver: {r.driverName} ({r.driverMobile})</div>
              <div className="text-slate-500">Occupancy: {r.assignedStudents}/{r.capacity} • Monthly: ₹{r.monthlyFee.toLocaleString("en-IN")}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
