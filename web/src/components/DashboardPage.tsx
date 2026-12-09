import React, { useState } from "react";
import { AlertTriangle, CloudRain, Compass, Truck, BookOpen, ShieldAlert, Bot, ChevronDown, ChevronUp, Sparkles } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { TRANSLATIONS } from "../i18n/translations";

export function DashboardPage({ onNavigate }: { onNavigate: (tab: string) => void }) {
  const { incidents, hubs, requests, deliveries, agents, backendHealth, isOnline, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [expandedAgent, setExpandedAgent] = useState<string | null>(null);

  const totalFood = hubs.reduce((s, h) => s + h.foodPackets, 0);
  const totalWater = hubs.reduce((s, h) => s + h.waterLiters, 0);
  const totalMedical = hubs.reduce((s, h) => s + h.medicalKits, 0);
  const pendingReqs = requests.filter((r) => r.status === "AWAITING_ADMIN_APPROVAL").length;
  const activeDeliveries = deliveries.filter((d) => d.status !== "DELIVERED").length;

  const stories = [
    { id: "sos", title: "SOS Queue", tag: "112", ring: "from-rose-500 to-pink-500", tab: "sos" },
    { id: "maps", title: `${hubs.length} Hubs`, tag: "LIVE", ring: "from-indigo-500 to-cyan-400", tab: "maps" },
    { id: "logistics", title: `${pendingReqs} Pending`, tag: "REQ", ring: "from-amber-400 to-pink-500", tab: "logistics" },
    { id: "mesh", title: "100 Nodes", tag: "SIM", ring: "from-violet-500 to-fuchsia-500", tab: "mesh" },
    { id: "assist", title: "EN/TE/HI", tag: "AI", ring: "from-blue-500 to-teal-400", tab: "assist" }
  ];

  return (
    <div className="space-y-7">
      {/* Instagram-inspired Live Status Story Strip */}
      <div className="flex gap-4 overflow-x-auto pb-1">
        {stories.map((st) => (
          <button
            key={st.id}
            onClick={() => onNavigate(st.tab)}
            className="group flex flex-col items-center gap-1.5 shrink-0 cursor-pointer"
          >
            <div className={`w-16 h-16 rounded-full bg-gradient-to-tr ${st.ring} p-[2.5px] transition-transform duration-200 group-hover:scale-105 group-active:scale-95`}>
              <div className="w-full h-full rounded-full bg-white dark:bg-[#0A0B10] flex flex-col items-center justify-center">
                <span className="text-xs font-extrabold text-slate-900 dark:text-white">{st.tag}</span>
              </div>
            </div>
            <span className="text-[11px] font-semibold text-slate-600 dark:text-slate-300">{st.title}</span>
          </button>
        ))}
      </div>

      {/* Clutter-Free Action Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <button onClick={() => onNavigate("compass")} className="resq-card-interactive p-5 text-left">
          <div className="w-10 h-10 rounded-2xl bg-sky-500/10 flex items-center justify-center mb-3">
            <Compass className="w-5 h-5 text-sky-500" />
          </div>
          <div className="font-bold text-sm">{t.dashboard.compassTitle}</div>
          <div className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">{t.dashboard.compassSub}</div>
        </button>

        <button onClick={() => onNavigate("logistics")} className="resq-card-interactive p-5 text-left">
          <div className="w-10 h-10 rounded-2xl bg-indigo-500/10 flex items-center justify-center mb-3">
            <Truck className="w-5 h-5 text-indigo-500" />
          </div>
          <div className="font-bold text-sm">{t.dashboard.logisticsTitle}</div>
          <div className="text-xs text-amber-500 font-semibold mt-0.5">{pendingReqs} {t.dashboard.pending}</div>
        </button>

        <button onClick={() => onNavigate("academy")} className="resq-card-interactive p-5 text-left">
          <div className="w-10 h-10 rounded-2xl bg-emerald-500/10 flex items-center justify-center mb-3">
            <BookOpen className="w-5 h-5 text-emerald-500" />
          </div>
          <div className="font-bold text-sm">{t.dashboard.academyTitle}</div>
          <div className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">{t.dashboard.academySub}</div>
        </button>

        <button onClick={() => onNavigate("sos")} className="resq-card-interactive p-5 text-left border-rose-500/30 bg-rose-500/[0.06] dark:bg-rose-500/[0.08]">
          <div className="w-10 h-10 rounded-2xl bg-rose-500/15 flex items-center justify-center mb-3">
            <ShieldAlert className="w-5 h-5 text-rose-500" />
          </div>
          <div className="font-bold text-sm text-rose-600 dark:text-rose-400">{t.dashboard.sosTitle}</div>
          <div className="text-xs text-rose-500/80 mt-0.5">{t.dashboard.sosSub}</div>
        </button>
      </div>

      {/* Supply Metrics + Weather */}
      <div className="grid lg:grid-cols-3 gap-5">
        <div className="lg:col-span-2 resq-card p-6">
          <div className="flex items-center justify-between mb-5">
            <div>
              <h2 className="font-bold text-base">{t.dashboard.supplyPulse}</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">{t.dashboard.supplySub}</p>
            </div>
            <span className="px-3 py-1 rounded-full text-[10px] font-bold bg-indigo-500/10 text-indigo-500 dark:text-indigo-300">
              DEMO TELEMETRY
            </span>
          </div>
          <div className="grid grid-cols-3 sm:grid-cols-6 gap-3 text-center">
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3.5">
              <div className="text-lg font-extrabold text-emerald-500">{totalFood}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">{t.dashboard.food}</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3.5">
              <div className="text-lg font-extrabold text-sky-500">{totalWater}L</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">{t.dashboard.water}</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3.5">
              <div className="text-lg font-extrabold text-indigo-500">{totalMedical}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">{t.dashboard.medKits}</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3.5">
              <div className="text-lg font-extrabold">{hubs.length}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">{t.dashboard.hubs}</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3.5">
              <div className="text-lg font-extrabold text-amber-500">{pendingReqs}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">{t.dashboard.pending}</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3.5">
              <div className="text-lg font-extrabold text-pink-500">{activeDeliveries}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">{t.dashboard.deliveries}</div>
            </div>
          </div>
        </div>

        <div className="resq-card p-6 flex flex-col justify-between bg-gradient-to-br from-amber-500/[0.07] via-transparent to-pink-500/[0.05]">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 font-bold text-sm">
              <CloudRain className="w-5 h-5 text-amber-500" />
              <span>{t.dashboard.weatherWatch}</span>
            </div>
            <span className="px-2.5 py-0.5 rounded-full text-[10px] font-bold bg-amber-500/15 text-amber-500">
              DEMO
            </span>
          </div>
          <div className="my-4">
            <div className="text-base font-extrabold">Vijayawada-Guntur</div>
            <div className="text-xs text-slate-500 dark:text-slate-300 mt-0.5">Coastal Squall / Heavy Rain Watch</div>
          </div>
          <div className="text-xs text-slate-500 dark:text-slate-400 font-medium">
            29.4°C • Wind 38 km/h • Rain 18.5 mm/h • 42 Volunteers
          </div>
        </div>
      </div>

      {/* Active Emergencies */}
      <div>
        <div className="flex items-center justify-between mb-3.5">
          <h2 className="font-bold text-lg">{t.dashboard.activeEmergencies} ({incidents.length})</h2>
          <button onClick={() => onNavigate("maps")} className="text-xs font-bold text-pink-500 hover:text-pink-400 cursor-pointer">
            {t.dashboard.exploreMap}
          </button>
        </div>
        <div className="grid md:grid-cols-3 gap-4">
          {incidents.map((inc) => {
            const pill =
              inc.severity === "CRITICAL" ? "bg-rose-500/15 text-rose-500" :
              inc.severity === "HIGH" ? "bg-amber-500/15 text-amber-500" : "bg-sky-500/15 text-sky-500";
            return (
              <div key={inc.id} className="resq-card p-5 space-y-2.5">
                <div className="flex items-start justify-between gap-2">
                  <div className="flex items-center gap-2 font-bold text-sm">
                    <AlertTriangle className="w-4 h-4 shrink-0 text-amber-500" />
                    <span>{inc.title}</span>
                  </div>
                  <span className={`text-[10px] font-bold px-2.5 py-0.5 rounded-full ${pill}`}>{inc.severity}</span>
                </div>
                <p className="text-xs text-slate-500 dark:text-slate-400">
                  {inc.category} • {inc.district} • Est. affected: {inc.affectedCount} • {inc.status}
                </p>
              </div>
            );
          })}
        </div>
      </div>

      {/* 7-Agent Autonomous Swarm */}
      <div>
        <div className="flex flex-wrap items-center justify-between gap-2 mb-3.5">
          <div className="flex items-center gap-2">
            <Sparkles className="w-5 h-5 text-pink-500" />
            <h2 className="font-bold text-lg">{t.dashboard.aiSwarmTitle}</h2>
          </div>
          <span className="text-xs text-slate-500 dark:text-slate-400">
            {backendHealth?.aiConfigured && isOnline
              ? "Connected to Backend AI Coordinator"
              : "Deterministic LOCAL DEMO LOGIC • Human approval required"}
          </span>
        </div>

        <div className="grid md:grid-cols-2 gap-4">
          {agents.map((ag) => {
            const open = expandedAgent === ag.id;
            return (
              <div key={ag.id} onClick={() => setExpandedAgent(open ? null : ag.id)} className="resq-card-interactive p-5">
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2 font-bold text-sm">
                    <Bot className="w-4 h-4 text-indigo-500" />
                    <span>{ag.agentName}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-indigo-500/10 text-indigo-500 dark:text-indigo-300">
                      {ag.modeLabel}
                    </span>
                    {open ? <ChevronUp className="w-4 h-4 text-slate-400" /> : <ChevronDown className="w-4 h-4 text-slate-400" />}
                  </div>
                </div>
                <p className="text-xs text-slate-500 dark:text-slate-400 mt-1.5">{ag.purpose}</p>
                <p className="text-xs font-medium mt-2">Task: {ag.currentTask}</p>
                <p className="text-xs font-semibold text-pink-500 dark:text-pink-400 mt-1">{ag.resultSummary}</p>
                {ag.requiresHumanApproval && (
                  <span className="inline-block mt-2.5 text-[10px] font-bold px-3 py-1 rounded-full bg-amber-500/15 text-amber-500">
                    {t.dashboard.needsApproval}
                  </span>
                )}
                {open && (
                  <div className="mt-3 pt-2.5 border-t border-slate-200/70 dark:border-white/[0.08] text-[11px] text-slate-500 dark:text-slate-400">
                    Status: {ag.status} • Last updated {new Date(ag.timestamp).toLocaleTimeString()}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
