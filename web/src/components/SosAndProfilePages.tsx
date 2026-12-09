import React, { useEffect, useState } from "react";
import { ShieldAlert, Database, Server, LogOut } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { TRANSLATIONS } from "../i18n/translations";
import type { EmergencyCategory } from "../types/resq";

const SOS_CATEGORIES: EmergencyCategory[] = ["Flood", "Fire", "Earthquake", "Medical Emergency", "Cyclone", "Hostel Evacuation", "Other"];

export function SosPage() {
  const { gps, refreshGps, sosAlerts, isOnline, sendSos, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [cat, setCat] = useState<EmergencyCategory>("Flood");
  const [msg, setMsg] = useState("");
  const [relayMesh, setRelayMesh] = useState(true);
  const [confirmOpen, setConfirmOpen] = useState(false);

  useEffect(() => {
    refreshGps();
  }, []);

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div className="resq-card p-8 flex flex-col items-center text-center border-rose-500/30 bg-gradient-to-b from-rose-500/[0.07] to-transparent">
        <button
          onClick={() => setConfirmOpen(true)}
          className="w-40 h-40 rounded-full bg-gradient-to-tr from-rose-600 via-rose-500 to-pink-500 shadow-2xl shadow-rose-500/35 flex flex-col items-center justify-center font-extrabold text-white transition-all duration-200 hover:scale-105 active:scale-95 cursor-pointer"
        >
          <ShieldAlert className="w-11 h-11 mb-1" />
          <span className="tracking-wide">{t.sosPage.sendSos}</span>
        </button>
        <p className="text-xs text-amber-500 font-medium mt-4 max-w-md">
          {isOnline
            ? "Online mode: Attempts backend/Supabase delivery; queues locally if unconfirmed."
            : "Offline mode: Saved locally as QUEUED — NOT YET DELIVERED until confirmed."}
        </p>
      </div>

      <div className="resq-card p-6 space-y-4">
        <div className="font-bold text-sm">{t.sosPage.emergencyDetails}</div>
        <div className="flex flex-wrap gap-2">
          {SOS_CATEGORIES.map((c) => (
            <button
              key={c}
              onClick={() => setCat(c)}
              className={`px-3.5 py-1.5 rounded-full text-xs font-bold transition cursor-pointer ${
                cat === c
                  ? "bg-gradient-to-r from-rose-500 to-pink-500 text-white shadow-sm"
                  : "bg-slate-100 dark:bg-white/[0.05] text-slate-600 dark:text-slate-300"
              }`}
            >
              {c}
            </button>
          ))}
        </div>
        <textarea
          value={msg}
          onChange={(e) => setMsg(e.target.value)}
          placeholder="Describe situation, injuries, and people needing assistance..."
          rows={3}
          className="w-full px-4 py-3 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-sm focus:outline-none focus:border-rose-500"
        />
        <div className="text-xs font-semibold text-pink-500">
          {gps.latitude != null ? `Attached GPS: ${gps.latitude.toFixed(4)}, ${gps.longitude?.toFixed(4)}` : `GPS: ${gps.status}`}
        </div>
        <label className="flex items-center gap-2 text-xs text-slate-600 dark:text-slate-300 cursor-pointer">
          <input type="checkbox" checked={relayMesh} onChange={(e) => setRelayMesh(e.target.checked)} className="accent-pink-500" />
          {t.sosPage.meshRelayCheck}
        </label>
      </div>

      <div className="space-y-3">
        <h3 className="font-bold text-base">{t.sosPage.queueTitle} ({sosAlerts.length})</h3>
        {sosAlerts.map((a) => (
          <div key={a.id} className="resq-card p-4 text-xs space-y-1">
            <div className="flex justify-between font-bold">
              <span>{a.category}</span>
              <span className={a.status === "CONFIRMED DELIVERED" ? "text-emerald-500" : "text-amber-500"}>{a.status}</span>
            </div>
            <p className="text-sm font-medium">{a.message}</p>
            <div className="text-slate-400">{new Date(a.createdAt).toLocaleString()}</div>
          </div>
        ))}
      </div>

      {confirmOpen && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4 z-50">
          <div className="animate-modal-pop resq-card p-6 max-w-md w-full space-y-4 rounded-3xl">
            <h3 className="font-extrabold text-lg text-rose-500">{t.sosPage.confirmTitle}</h3>
            <p className="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
              Send {cat} SOS alert? If offline or unconfirmed, it will be saved locally as <strong>QUEUED — NOT YET DELIVERED</strong>. For urgent danger in India, dial <strong>112</strong>.
            </p>
            <div className="flex justify-end gap-3">
              <button onClick={() => setConfirmOpen(false)} className="px-4 py-2 rounded-full bg-slate-100 dark:bg-white/[0.08] text-xs font-bold cursor-pointer">
                {t.sosPage.cancel}
              </button>
              <button
                onClick={async () => {
                  await sendSos(cat, msg, relayMesh);
                  setMsg("");
                  setConfirmOpen(false);
                }}
                className="px-5 py-2 rounded-full bg-gradient-to-r from-rose-500 to-pink-600 text-white text-xs font-bold cursor-pointer"
              >
                {t.sosPage.confirmSend}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export function ProfileSettingsPage() {
  const {
    session,
    logout,
    backendUrl,
    setBackendUrl,
    backendHealth,
    checkBackend,
    supabaseUrl,
    supabaseAnonKey,
    supabaseStatus,
    saveAndTestSupabase,
    locationConsent,
    setLocationConsent,
    language
  } = useResqStore();
  const t = TRANSLATIONS[language];

  const [urlInput, setUrlInput] = useState(backendUrl);
  const [sbUrl, setSbUrl] = useState(supabaseUrl);
  const [sbAnon, setSbAnon] = useState(supabaseAnonKey);

  return (
    <div className="max-w-3xl mx-auto space-y-5">
      <div className="resq-card p-6 flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <div className="w-14 h-14 rounded-full resq-gradient p-[2.5px]">
            <div className="w-full h-full rounded-full bg-white dark:bg-[#0A0B10] flex items-center justify-center text-base font-extrabold">
              {session?.fullName.slice(0, 2).toUpperCase()}
            </div>
          </div>
          <div>
            <h2 className="font-extrabold text-lg">{session?.fullName}</h2>
            <p className="text-xs text-slate-500 dark:text-slate-400">{session?.email}</p>
            <div className="flex gap-2 mt-2">
              <span className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-indigo-500/15 text-indigo-500 dark:text-indigo-300">{session?.role}</span>
              {session?.isDemoMode && (
                <span className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-amber-500/15 text-amber-500">DEMO SESSION</span>
              )}
            </div>
          </div>
        </div>
        <button onClick={logout} className="px-4 py-2 rounded-full bg-rose-500/10 border border-rose-500/30 text-rose-500 text-xs font-bold flex items-center gap-1.5 hover:bg-rose-500/15 transition cursor-pointer">
          <LogOut className="w-4 h-4" /> {t.profile.signOut}
        </button>
      </div>

      <div className="resq-card p-6 space-y-3">
        <div className="flex items-center gap-2 font-bold text-sm">
          <Server className="w-4 h-4 text-indigo-500" /> {t.profile.backendTitle}
        </div>
        <div className="flex gap-2">
          <input
            value={urlInput}
            onChange={(e) => setUrlInput(e.target.value)}
            className="flex-1 px-4 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs focus:outline-none focus:border-pink-500"
          />
          <button
            onClick={() => {
              setBackendUrl(urlInput);
              setTimeout(checkBackend, 50);
            }}
            className="px-5 py-2.5 rounded-2xl resq-gradient text-white text-xs font-bold cursor-pointer"
          >
            {t.profile.testBtn}
          </button>
        </div>
        <div className={`text-xs font-semibold ${backendHealth ? "text-emerald-500" : "text-amber-500"}`}>
          {backendHealth
            ? `Connected: DB=${backendHealth.database}, Supabase=${backendHealth.supabaseConfigured}, AI=${backendHealth.aiConfigured}`
            : "Backend offline — running in Offline-First local storage mode."}
        </div>
      </div>

      <div className="resq-card p-6 space-y-3 border-pink-500/25">
        <div className="flex items-center gap-2 font-bold text-sm">
          <Database className="w-4 h-4 text-pink-500" /> {t.profile.supabaseTitle}
        </div>
        <p className="text-xs text-slate-500 dark:text-slate-400">
          Paste your Supabase Project URL and public Anon Key to read relief centers and persist SOS alerts directly to Supabase.
        </p>
        <input
          value={sbUrl}
          onChange={(e) => setSbUrl(e.target.value)}
          placeholder="https://<project-ref>.supabase.co"
          className="w-full px-4 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs focus:outline-none focus:border-pink-500"
        />
        <input
          value={sbAnon}
          onChange={(e) => setSbAnon(e.target.value)}
          placeholder="Supabase Public Anon Key"
          className="w-full px-4 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs focus:outline-none focus:border-pink-500"
        />
        <button
          onClick={() => saveAndTestSupabase(sbUrl, sbAnon)}
          className="px-5 py-2.5 rounded-2xl resq-gradient text-white text-xs font-bold cursor-pointer"
        >
          {t.profile.saveSupabaseBtn}
        </button>
        {supabaseStatus && <div className="text-xs font-semibold text-pink-500">{supabaseStatus}</div>}
      </div>

      <div className="resq-card p-6 flex items-center justify-between">
        <div>
          <div className="font-bold text-sm">{t.profile.geoConsent}</div>
          <div className="text-xs text-slate-500 dark:text-slate-400">Never transmits coordinates without your awareness and consent.</div>
        </div>
        <input type="checkbox" checked={locationConsent} onChange={(e) => setLocationConsent(e.target.checked)} className="w-4 h-4 accent-pink-500 cursor-pointer" />
      </div>
    </div>
  );
}
