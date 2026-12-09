import React, { useState } from "react";
import { BookOpen, Building2, CheckCircle2, Download } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { TRANSLATIONS } from "../i18n/translations";

const CATEGORIES = ["All", "Hostel & College Safety", "Flood Safety", "Earthquake Safety", "Fire Safety", "First Aid Awareness", "Cyclone Safety"];

export function AcademyPage() {
  const { academy, hostelMaps, session, toggleAcademyDownload, addHostelMap, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [cat, setCat] = useState("All");
  const [openId, setOpenId] = useState<string | null>(null);
  const [showAdminForm, setShowAdminForm] = useState(false);

  const [building, setBuilding] = useState("");
  const [floor, setFloor] = useState("");
  const [exits, setExits] = useState("");
  const [assembly, setAssembly] = useState("");
  const [medical, setMedical] = useState("");
  const [fireEq, setFireEq] = useState("");

  const canManageHostel = session?.role === "RELIEF_ADMIN" || session?.role === "SUPER_ADMIN";
  const filtered = cat === "All" ? academy : academy.filter((r) => r.category === cat);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap gap-2">
        {CATEGORIES.map((c) => (
          <button
            key={c}
            onClick={() => setCat(c)}
            className={`px-3.5 py-1.5 rounded-full text-xs font-bold transition cursor-pointer ${
              cat === c
                ? "resq-gradient text-white shadow-md shadow-pink-500/20"
                : "bg-white dark:bg-white/[0.05] border border-slate-200 dark:border-white/10 text-slate-600 dark:text-slate-300"
            }`}
          >
            {c}
          </button>
        ))}
      </div>

      {/* Verified Hostel Safety Maps */}
      <div className="resq-card p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-2xl bg-indigo-500/15 flex items-center justify-center">
              <Building2 className="w-5 h-5 text-indigo-500" />
            </div>
            <div>
              <h2 className="font-bold text-base">{t.academy.hostelTitle}</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                Only authorized administrators may publish verified exits and assembly points.
              </p>
            </div>
          </div>
          {canManageHostel && (
            <button
              onClick={() => setShowAdminForm(!showAdminForm)}
              className="px-4 py-2 rounded-full resq-gradient text-white text-xs font-bold cursor-pointer"
            >
              {showAdminForm ? "Close Form" : "+ Add Verified Map"}
            </button>
          )}
        </div>

        {showAdminForm && canManageHostel && (
          <form
            onSubmit={async (e) => {
              e.preventDefault();
              await addHostelMap(building, floor, exits, assembly, medical, fireEq);
              setBuilding("");
              setFloor("");
              setExits("");
              setAssembly("");
              setMedical("");
              setFireEq("");
              setShowAdminForm(false);
            }}
            className="animate-modal-pop grid md:grid-cols-2 gap-3 p-4 rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10"
          >
            <input required value={building} onChange={(e) => setBuilding(e.target.value)} placeholder="Building Name" className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#0A0B10] border border-slate-200 dark:border-white/10 text-xs" />
            <input value={floor} onChange={(e) => setFloor(e.target.value)} placeholder="Floor Label" className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#0A0B10] border border-slate-200 dark:border-white/10 text-xs" />
            <input required value={exits} onChange={(e) => setExits(e.target.value)} placeholder="Verified Emergency Exits" className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#0A0B10] border border-slate-200 dark:border-white/10 text-xs" />
            <input required value={assembly} onChange={(e) => setAssembly(e.target.value)} placeholder="Verified Assembly Point" className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#0A0B10] border border-slate-200 dark:border-white/10 text-xs" />
            <input value={medical} onChange={(e) => setMedical(e.target.value)} placeholder="Medical Room Location" className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#0A0B10] border border-slate-200 dark:border-white/10 text-xs" />
            <input value={fireEq} onChange={(e) => setFireEq(e.target.value)} placeholder="Fire Equipment Locations" className="px-3.5 py-2.5 rounded-xl bg-white dark:bg-[#0A0B10] border border-slate-200 dark:border-white/10 text-xs" />
            <button type="submit" className="md:col-span-2 py-2.5 rounded-xl bg-emerald-500 text-white font-bold text-xs cursor-pointer">
              Save Verified Hostel Safety Map
            </button>
          </form>
        )}

        <div className="grid md:grid-cols-2 gap-3">
          {hostelMaps.map((hm) => (
            <div key={hm.id} className="rounded-2xl bg-slate-100/70 dark:bg-white/[0.04] border border-slate-200/70 dark:border-white/[0.07] p-4 text-xs space-y-1.5">
              <div className="flex justify-between font-bold text-sm">
                <span>{hm.buildingName} ({hm.floorLabel})</span>
                <span className="text-emerald-500 text-[11px]">{hm.isDemo ? "DEMO MAP" : "VERIFIED"}</span>
              </div>
              <p><strong>Exits:</strong> {hm.emergencyExits}</p>
              <p><strong>Assembly Point:</strong> {hm.assemblyPoint}</p>
              <p><strong>Medical Room:</strong> {hm.medicalRoomLocation}</p>
              <p><strong>Fire Equipment:</strong> {hm.fireEquipmentLocations}</p>
              <p className="text-slate-400">Verified by {hm.verifiedByAdmin}</p>
            </div>
          ))}
        </div>
      </div>

      {/* Educational Library */}
      <div className="grid md:grid-cols-2 gap-4">
        {filtered.map((res) => {
          const isOpen = openId === res.id;
          return (
            <div key={res.id} className="resq-card p-5 space-y-2.5">
              <div className="flex justify-between items-start gap-2">
                <div className="font-bold text-sm flex items-center gap-2">
                  <BookOpen className="w-4 h-4 text-pink-500 shrink-0" /> {res.title}
                </div>
                <span className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-indigo-500/10 text-indigo-500 dark:text-indigo-300">
                  {res.language.toUpperCase()}
                </span>
              </div>
              <div className="text-xs font-semibold text-pink-500">{res.category} • {res.mediaType} • {res.durationOrSize}</div>
              <p className="text-xs text-slate-500 dark:text-slate-300">{res.description}</p>
              <div className="text-[11px] text-slate-400">Source: {res.source} • Verified {res.verificationDate}</div>
              <div className="flex items-center justify-between pt-2 border-t border-slate-200/70 dark:border-white/[0.07]">
                <button
                  onClick={() => toggleAcademyDownload(res.id)}
                  className="px-3 py-1.5 rounded-full bg-slate-100 dark:bg-white/[0.06] text-xs font-semibold flex items-center gap-1.5 cursor-pointer"
                >
                  {res.isDownloaded ? <CheckCircle2 className="w-3.5 h-3.5 text-emerald-500" /> : <Download className="w-3.5 h-3.5 text-pink-500" />}
                  {res.isDownloaded ? t.academy.savedOffline : t.academy.saveOffline}
                </button>
                <button onClick={() => setOpenId(isOpen ? null : res.id)} className="text-xs font-bold text-pink-500 hover:underline cursor-pointer">
                  {isOpen ? t.academy.hideGuide : t.academy.readGuide}
                </button>
              </div>
              {isOpen && (
                <div className="mt-2 pt-2.5 border-t border-slate-200/70 dark:border-white/[0.07] text-xs whitespace-pre-line leading-relaxed">
                  {res.content}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
