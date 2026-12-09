import React, { useState } from "react";
import { PackagePlus, CheckCircle2 } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { TRANSLATIONS } from "../i18n/translations";
import type { EmergencySeverity, SupplyCategory } from "../types/resq";

const SUPPLY_CATEGORIES: SupplyCategory[] = [
  "FOOD_PACKETS",
  "DRINKING_WATER",
  "MEDICAL_KITS",
  "BLANKETS",
  "CLOTHING",
  "HYGIENE_KITS",
  "EMERGENCY_ESSENTIALS"
];

export function LogisticsPage() {
  const { hubs, inventory, requests, deliveries, session, createSupplyRequest, approveDispatch, markDelivered, restockItem, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [tab, setTab] = useState<"requests" | "inventory" | "deliveries">("requests");
  const [hubId, setHubId] = useState(hubs[3]?.id || hubs[0]?.id || "");
  const [category, setCategory] = useState<SupplyCategory>("FOOD_PACKETS");
  const [qty, setQty] = useState(50);
  const [urgency, setUrgency] = useState<EmergencySeverity>("HIGH");
  const [notes, setNotes] = useState("");

  const canApprove = session?.role === "RELIEF_ADMIN" || session?.role === "SUPER_ADMIN";
  const canRestock = canApprove || session?.role === "SUPPLIER";

  return (
    <div className="space-y-6">
      <form
        onSubmit={async (e) => {
          e.preventDefault();
          await createSupplyRequest(hubId, category, qty, urgency, notes);
          setNotes("");
        }}
        className="resq-card p-6 space-y-4"
      >
        <div className="flex items-center gap-2.5 font-bold text-base">
          <div className="w-9 h-9 rounded-2xl bg-indigo-500/15 flex items-center justify-center">
            <PackagePlus className="w-5 h-5 text-indigo-500" />
          </div>
          <span>{t.logistics.createTitle}</span>
        </div>
        <div className="grid md:grid-cols-4 gap-3">
          <select value={hubId} onChange={(e) => setHubId(e.target.value)} className="px-3.5 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs font-medium">
            {hubs.map((h) => (
              <option key={h.id} value={h.id}>{h.name}</option>
            ))}
          </select>
          <select value={category} onChange={(e) => setCategory(e.target.value as SupplyCategory)} className="px-3.5 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs font-medium">
            {SUPPLY_CATEGORIES.map((c) => (
              <option key={c} value={c}>{c.replace("_", " ")}</option>
            ))}
          </select>
          <input type="number" min={1} value={qty} onChange={(e) => setQty(Number(e.target.value) || 1)} className="px-3.5 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs font-medium" />
          <select value={urgency} onChange={(e) => setUrgency(e.target.value as EmergencySeverity)} className="px-3.5 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs font-medium">
            <option value="CRITICAL">CRITICAL</option>
            <option value="HIGH">HIGH</option>
            <option value="MODERATE">MODERATE</option>
          </select>
        </div>
        <div className="flex flex-col sm:flex-row gap-3">
          <input value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Notes (e.g. families affected, shelter ward)" className="flex-1 px-4 py-2.5 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs focus:outline-none focus:border-pink-500" />
          <button type="submit" className="px-5 py-2.5 rounded-2xl resq-gradient text-white text-xs font-bold shadow-md shadow-pink-500/20 hover:opacity-95 active:scale-95 transition cursor-pointer">
            {t.logistics.submitSwarm}
          </button>
        </div>
      </form>

      <div className="flex flex-wrap gap-2">
        {(
          [
            ["requests", `${t.logistics.requestsTab} (${requests.length})`],
            ["inventory", `${t.logistics.inventoryTab} (${inventory.length})`],
            ["deliveries", `${t.logistics.deliveriesTab} (${deliveries.length})`]
          ] as const
        ).map(([key, label]) => (
          <button
            key={key}
            onClick={() => setTab(key)}
            className={`px-4 py-2 rounded-full text-xs font-bold transition cursor-pointer ${
              tab === key
                ? "resq-gradient text-white shadow-md shadow-pink-500/20"
                : "bg-white dark:bg-white/[0.05] border border-slate-200 dark:border-white/10 text-slate-600 dark:text-slate-300"
            }`}
          >
            {label}
          </button>
        ))}
      </div>

      {tab === "requests" && (
        <div className="space-y-3">
          {requests.map((r) => (
            <div key={r.id} className="resq-card p-5 space-y-2">
              <div className="flex justify-between items-center">
                <div className="font-bold text-sm">{r.category.replace("_", " ")} x{r.quantityRequested}</div>
                <span className="text-[11px] font-bold px-3 py-0.5 rounded-full bg-amber-500/15 text-amber-500">{r.status}</span>
              </div>
              <div className="text-xs text-slate-500 dark:text-slate-400">Target: {r.targetHubName} • Requested by {r.requesterName}</div>
              <div className="text-xs font-medium text-indigo-500 dark:text-indigo-300">{r.assignedAgentNote}</div>
              <div className="text-[11px] text-amber-500">{r.candidateRouteSummary}</div>
              {r.status === "AWAITING_ADMIN_APPROVAL" && (
                <div className="pt-2">
                  {canApprove ? (
                    <button onClick={() => approveDispatch(r.id)} className="px-4 py-2 rounded-full bg-emerald-500 text-white font-bold text-xs shadow-md shadow-emerald-500/20 hover:opacity-95 active:scale-95 transition cursor-pointer">
                      {t.logistics.approveDispatch}
                    </button>
                  ) : (
                    <span className="text-[11px] text-slate-400">Sign in as Relief Center Admin or Super Admin to approve dispatch.</span>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {tab === "inventory" && (
        <div className="grid md:grid-cols-2 gap-4">
          {inventory.map((item) => {
            const low = item.quantityAvailable <= item.reorderThreshold;
            return (
              <div key={item.id} className={`resq-card p-5 ${low ? "border-rose-500/50" : ""}`}>
                <div className="flex justify-between items-center">
                  <div className="font-bold text-sm">{item.category.replace("_", " ")}</div>
                  <span className={`text-[10px] font-bold px-2.5 py-0.5 rounded-full ${low ? "bg-rose-500/15 text-rose-500" : "bg-emerald-500/15 text-emerald-500"}`}>
                    {low ? "LOW STOCK ALERT" : "STOCKED"}
                  </span>
                </div>
                <div className="text-xs text-slate-500 dark:text-slate-400 mt-1">{item.hubName}</div>
                <div className="text-lg font-extrabold mt-2">{item.quantityAvailable} units <span className="text-xs font-normal text-slate-400">(threshold {item.reorderThreshold})</span></div>
                {canRestock && (
                  <button onClick={() => restockItem(item.id, 100)} className="mt-3 px-3.5 py-1.5 rounded-full bg-slate-100 dark:bg-white/[0.06] text-xs font-bold hover:bg-slate-200 dark:hover:bg-white/10 transition cursor-pointer">
                    +100 Restock
                  </button>
                )}
              </div>
            );
          })}
        </div>
      )}

      {tab === "deliveries" && (
        <div className="space-y-3">
          {deliveries.map((d) => (
            <div key={d.id} className="resq-card p-5 space-y-2">
              <div className="flex justify-between items-center">
                <div className="font-bold text-sm">{d.category.replace("_", " ")} x{d.quantity}</div>
                <span className="text-[11px] font-bold px-3 py-0.5 rounded-full bg-indigo-500/15 text-indigo-500 dark:text-indigo-300">{d.status}</span>
              </div>
              <div className="text-xs text-slate-500 dark:text-slate-300">{d.fromHubName} → {d.toLocationName}</div>
              <div className="text-xs text-pink-500 font-medium">Route: {d.routeSummary}</div>
              <div className="text-[11px] text-amber-500">{d.routeSafetyDisclaimer}</div>
              <div className="flex justify-between items-center pt-1 text-[11px] text-slate-400">
                <span>Approved by {d.approvedByAdmin}</span>
                {d.status !== "DELIVERED" && (canApprove || session?.role === "VOLUNTEER") && (
                  <button onClick={() => markDelivered(d.id)} className="px-3.5 py-1.5 rounded-full bg-emerald-500/15 text-emerald-500 font-bold flex items-center gap-1 cursor-pointer">
                    <CheckCircle2 className="w-3.5 h-3.5" /> Confirm Arrival
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
