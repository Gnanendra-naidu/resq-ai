import React, { useEffect, useRef, useState } from "react";
import { Radio, Send, Cpu, Info, X, CheckCircle2, RefreshCw, Smartphone } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { useTheme } from "../context/ThemeContext";
import { TRANSLATIONS } from "../i18n/translations";
import type { EmergencySeverity } from "../types/resq";

interface SimulatedPeer {
  id: string;
  name: string;
  distanceLabel: string;
  signalDbm: number;
  state: "Searching" | "Connected" | "Relaying SOS";
}

const DEMO_PEERS: SimulatedPeer[] = [
  { id: "peer-1", name: "Volunteer Phone #A4 (Sim)", distanceLabel: "~18 m", signalDbm: -58, state: "Connected" },
  { id: "peer-2", name: "Hostel Relay Node #B2 (Sim)", distanceLabel: "~34 m", signalDbm: -69, state: "Relaying SOS" },
  { id: "peer-3", name: "Campus Gate Hub #H1 (Sim)", distanceLabel: "~55 m", signalDbm: -77, state: "Searching" }
];

export function MeshPage() {
  const {
    meshMessages,
    queueMeshMessage,
    relayMeshPacket,
    meshRadioStatus,
    toggleMeshRadioMode,
    simNodes,
    simEdges,
    simStats,
    regenerateMeshSim,
    runMeshBroadcastSim,
    language
  } = useResqStore();
  const t = TRANSLATIONS[language];
  const { theme } = useTheme();

  const [tab, setTab] = useState<"sim" | "radio">("sim");
  const [showAboutMesh, setShowAboutMesh] = useState(true);
  const [outagePct, setOutagePct] = useState(10);
  const [msgText, setMsgText] = useState("");
  const [prio, setPrio] = useState<EmergencySeverity>("HIGH");
  const [formHint, setFormHint] = useState<string | null>(null);

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const containerRef = useRef<HTMLDivElement | null>(null);
  const [canvasTick, setCanvasTick] = useState(0);

  const webBluetoothAvailable = typeof navigator !== "undefined" && "bluetooth" in navigator;

  useEffect(() => {
    if (!containerRef.current) return;
    const ro = new ResizeObserver(() => setCanvasTick((t) => t + 1));
    ro.observe(containerRef.current);
    return () => ro.disconnect();
  }, [tab]);

  useEffect(() => {
    if (tab !== "sim" || !canvasRef.current || !containerRef.current) return;
    const canvas = canvasRef.current;
    const rect = containerRef.current.getBoundingClientRect();
    const cssWidth = Math.max(280, Math.floor(rect.width));
    const cssHeight = 300;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);

    canvas.width = cssWidth * dpr;
    canvas.height = cssHeight * dpr;
    canvas.style.width = `${cssWidth}px`;
    canvas.style.height = `${cssHeight}px`;

    const ctx = canvas.getContext("2d");
    if (!ctx) return;
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

    ctx.fillStyle = theme === "dark" ? "#06060A" : "#F8FAFC";
    ctx.fillRect(0, 0, cssWidth, cssHeight);

    for (const [aId, bId] of simEdges) {
      const a = simNodes[aId];
      const b = simNodes[bId];
      if (!a || !b) continue;
      const lit = a.hasReceivedPacket && b.hasReceivedPacket;
      ctx.strokeStyle = lit
        ? "rgba(236, 72, 153, 0.72)"
        : theme === "dark"
          ? "rgba(255, 255, 255, 0.09)"
          : "rgba(15, 23, 42, 0.11)";
      ctx.lineWidth = lit ? 2.2 : 1;
      ctx.beginPath();
      ctx.moveTo(a.xNorm * cssWidth, a.yNorm * cssHeight);
      ctx.lineTo(b.xNorm * cssWidth, b.yNorm * cssHeight);
      ctx.stroke();
    }

    for (const n of simNodes) {
      const x = n.xNorm * cssWidth;
      const y = n.yNorm * cssHeight;
      const radius = n.role === "HUB" ? 6.5 : n.hasReceivedPacket ? 5 : 4;

      if (n.hasReceivedPacket) {
        ctx.fillStyle = "rgba(16, 185, 129, 0.22)";
        ctx.beginPath();
        ctx.arc(x, y, radius + 4, 0, Math.PI * 2);
        ctx.fill();
      }

      ctx.fillStyle = !n.isOnline
        ? "rgba(244, 63, 94, 0.45)"
        : n.hasReceivedPacket
          ? "#10B981"
          : n.role === "HUB"
            ? "#F59E0B"
            : "#6366F1";
      ctx.beginPath();
      ctx.arc(x, y, radius, 0, Math.PI * 2);
      ctx.fill();
    }
  }, [tab, simNodes, simEdges, theme, canvasTick]);

  const statusBadgeClass =
    meshRadioStatus === "Relaying SOS"
      ? "bg-pink-500/15 text-pink-500 border-pink-500/30"
      : meshRadioStatus === "Connected"
        ? "bg-emerald-500/15 text-emerald-500 border-emerald-500/30"
        : "bg-amber-500/15 text-amber-500 border-amber-500/30";

  return (
    <div className="space-y-5">
      {/* Header + Node State + Reopen About Mesh Button */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-2.5">
          <h1 className="text-xl font-extrabold tracking-tight">{t.mesh.title}</h1>
          <button
            type="button"
            onClick={toggleMeshRadioMode}
            title="Click to cycle node state demo"
            className={`px-3 py-1 rounded-full border text-xs font-bold flex items-center gap-1.5 transition cursor-pointer ${statusBadgeClass}`}
          >
            <span className="w-2 h-2 rounded-full bg-current animate-pulse" />
            {meshRadioStatus}
          </button>
        </div>

        <button
          type="button"
          onClick={() => setShowAboutMesh((v) => !v)}
          className="px-3.5 py-1.5 rounded-full bg-white dark:bg-white/[0.06] border border-slate-200 dark:border-white/10 text-xs font-semibold flex items-center gap-1.5 hover:border-pink-500 transition cursor-pointer"
        >
          <Info className="w-4 h-4 text-pink-500" />
          <span>{showAboutMesh ? t.mesh.hideGuide : t.mesh.aboutMesh}</span>
        </button>
      </div>

      {/* Dismissible "About Mesh" Explanation Card shown on open */}
      {showAboutMesh && (
        <div className="animate-modal-pop resq-card p-5 sm:p-6 border-indigo-500/30 bg-gradient-to-br from-indigo-500/[0.08] via-pink-500/[0.05] to-transparent space-y-3">
          <div className="flex items-start justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-2xl resq-gradient flex items-center justify-center text-white shrink-0">
                <Radio className="w-4 h-4" />
              </div>
              <div>
                <h2 className="font-bold text-sm sm:text-base">About Mesh Networking (Offline Rescue Relay)</h2>
                <p className="text-[11px] text-slate-500 dark:text-slate-400">
                  Interactive web simulation + signed packet queue (native radio runs in the mobile app)
                </p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setShowAboutMesh(false)}
              aria-label="Dismiss About Mesh"
              className="p-1.5 rounded-full hover:bg-slate-200/70 dark:hover:bg-white/10 text-slate-500 transition cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          <div className="grid md:grid-cols-3 gap-3 text-xs leading-relaxed">
            <div className="p-3.5 rounded-2xl bg-white/80 dark:bg-white/[0.04] border border-slate-200/60 dark:border-white/[0.07]">
              <div className="font-bold text-indigo-500 mb-1">What it is</div>
              <p className="text-slate-600 dark:text-slate-300">
                Mesh networking connects nearby smartphones directly to each other without needing mobile data, Wi-Fi routers, or cell towers.
              </p>
            </div>
            <div className="p-3.5 rounded-2xl bg-white/80 dark:bg-white/[0.04] border border-slate-200/60 dark:border-white/[0.07]">
              <div className="font-bold text-pink-500 mb-1">How it works</div>
              <p className="text-slate-600 dark:text-slate-300">
                In our Flutter rescue app, SOS alerts and messages hop from one nearby device to another (peer-to-peer) until they reach rescuers or a device with internet access.
              </p>
            </div>
            <div className="p-3.5 rounded-2xl bg-white/80 dark:bg-white/[0.04] border border-slate-200/60 dark:border-white/[0.07]">
              <div className="font-bold text-emerald-500 mb-1">Why it matters</div>
              <p className="text-slate-600 dark:text-slate-300">
                During floods, earthquakes, or blackouts when telecom networks fail, Mesh keeps people connected.
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Mode Switch Tabs */}
      <div className="flex flex-wrap gap-2">
        <button
          type="button"
          onClick={() => setTab("sim")}
          className={`px-4 py-2 rounded-full text-xs font-bold transition cursor-pointer ${
            tab === "sim"
              ? "resq-gradient text-white shadow-md shadow-pink-500/20"
              : "bg-white dark:bg-white/[0.05] border border-slate-200 dark:border-white/10 text-slate-600 dark:text-slate-300"
          }`}
        >
          {t.mesh.simTab}
        </button>
        <button
          type="button"
          onClick={() => setTab("radio")}
          className={`px-4 py-2 rounded-full text-xs font-bold transition cursor-pointer ${
            tab === "radio"
              ? "resq-gradient text-white shadow-md shadow-pink-500/20"
              : "bg-white dark:bg-white/[0.05] border border-slate-200 dark:border-white/10 text-slate-600 dark:text-slate-300"
          }`}
        >
          {t.mesh.radioTab} ({meshMessages.length})
        </button>
      </div>

      {tab === "sim" ? (
        <div className="resq-card p-5 sm:p-6 space-y-5">
          <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
            <span className="font-semibold text-amber-600 dark:text-amber-400">
              Interactive Simulation: Browser cannot directly advertise BLE/Wi-Fi Direct GATT mesh; use this topology simulator to test multi-hop SOS flooding.
            </span>
          </div>

          <div ref={containerRef} className="w-full overflow-hidden rounded-2xl border border-slate-200 dark:border-white/10">
            <canvas ref={canvasRef} className="block w-full" />
          </div>

          {/* Node Legend */}
          <div className="flex flex-wrap gap-4 text-[11px] font-semibold text-slate-500 dark:text-slate-400">
            <span className="inline-flex items-center gap-1.5"><span className="w-2.5 h-2.5 rounded-full bg-indigo-500" /> Connected Node</span>
            <span className="inline-flex items-center gap-1.5"><span className="w-2.5 h-2.5 rounded-full bg-amber-500" /> Relief Hub Gateway</span>
            <span className="inline-flex items-center gap-1.5"><span className="w-2.5 h-2.5 rounded-full bg-emerald-500" /> Reached / Relaying SOS</span>
            <span className="inline-flex items-center gap-1.5"><span className="w-2.5 h-2.5 rounded-full bg-rose-500/60" /> Offline Outage</span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-5 gap-2.5 text-center">
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3">
              <div className="text-base font-extrabold text-indigo-500">{simStats.activeNodes}/{simStats.totalNodes}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">Connected</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3">
              <div className="text-base font-extrabold text-sky-500">{simStats.linkCount}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">Peer Links</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3">
              <div className="text-base font-extrabold text-emerald-500">{simStats.reached}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">Relaying SOS</div>
            </div>
            <div className="rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3">
              <div className="text-base font-extrabold text-pink-500">{simStats.hops}</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">Max Hops</div>
            </div>
            <div className="col-span-2 sm:col-span-1 rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] p-3">
              <div className="text-base font-extrabold">{simStats.latencyMs}ms</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">Est. Latency</div>
            </div>
          </div>

          <div>
            <div className="flex justify-between text-xs font-semibold text-slate-500 dark:text-slate-400 mb-1">
              <span>Simulated Telecom / Node Outage</span>
              <span>{outagePct}%</span>
            </div>
            <input
              type="range"
              min={0}
              max={50}
              value={outagePct}
              onChange={(e) => {
                const next = Number(e.target.value);
                setOutagePct(next);
                regenerateMeshSim(next);
              }}
              className="w-full accent-pink-500"
            />
          </div>

          <div className="flex flex-col sm:flex-row gap-3">
            <button
              type="button"
              onClick={() => regenerateMeshSim(outagePct)}
              className="flex-1 py-3 rounded-2xl bg-slate-100 dark:bg-white/[0.06] hover:bg-slate-200 dark:hover:bg-white/10 text-xs font-bold flex items-center justify-center gap-1.5 transition cursor-pointer"
            >
              <RefreshCw className="w-3.5 h-3.5" /> {t.mesh.resetTopology}
            </button>
            <button
              type="button"
              onClick={runMeshBroadcastSim}
              className="flex-1 py-3 rounded-2xl resq-gradient text-white text-xs font-bold shadow-md shadow-pink-500/20 hover:opacity-95 active:scale-[0.985] transition cursor-pointer"
            >
              {t.mesh.simulateFlood}
            </button>
          </div>
        </div>
      ) : (
        <div className="space-y-4">
          {/* Graceful Browser Capability & Simulated Nearby Nodes */}
          <div className="resq-card p-5 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2 font-bold text-sm">
                <Radio className="w-4 h-4 text-pink-500" /> Browser Radio Status
              </div>
              <span className="text-xs font-semibold text-amber-500">
                {webBluetoothAvailable
                  ? "Web Bluetooth detected (full GATT relay requires mobile app)"
                  : "Web Bluetooth unavailable in browser — showing safe peer simulation"}
              </span>
            </div>

            <div className="grid sm:grid-cols-3 gap-3">
              {DEMO_PEERS.map((peer) => {
                const badge =
                  peer.state === "Relaying SOS"
                    ? "bg-pink-500/15 text-pink-500"
                    : peer.state === "Connected"
                      ? "bg-emerald-500/15 text-emerald-500"
                      : "bg-amber-500/15 text-amber-500";
                return (
                  <div key={peer.id} className="p-3.5 rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] border border-slate-200/70 dark:border-white/[0.07] space-y-1.5">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-bold text-xs flex items-center gap-1.5">
                        <Smartphone className="w-3.5 h-3.5 text-indigo-500" /> {peer.name}
                      </span>
                    </div>
                    <div className="flex items-center justify-between text-[11px]">
                      <span className="text-slate-500 dark:text-slate-400">{peer.distanceLabel} • {peer.signalDbm} dBm</span>
                      <span className={`px-2 py-0.5 rounded-full font-bold ${badge}`}>{peer.state}</span>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          {/* Queue Signed Packet Form */}
          <form
            onSubmit={(e) => {
              e.preventDefault();
              if (!msgText.trim()) {
                setFormHint("Please enter a short emergency message before queuing.");
                return;
              }
              setFormHint(null);
              queueMeshMessage(msgText, prio);
              setMsgText("");
            }}
            className="resq-card p-5 space-y-3"
          >
            <div className="font-bold text-sm flex items-center gap-2">
              <Cpu className="w-4 h-4 text-indigo-500" /> Queue Signed Mesh Emergency Packet
            </div>
            <input
              value={msgText}
              onChange={(e) => {
                setMsgText(e.target.value);
                if (formHint) setFormHint(null);
              }}
              placeholder="Short emergency message (max 180 chars)"
              maxLength={180}
              className="w-full px-4 py-3 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-sm focus:outline-none focus:border-pink-500"
            />
            {formHint && <div className="text-xs text-amber-500 font-semibold">{formHint}</div>}
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex gap-2">
                {(["CRITICAL", "HIGH", "MODERATE"] as EmergencySeverity[]).map((s) => (
                  <button
                    key={s}
                    type="button"
                    onClick={() => setPrio(s)}
                    className={`px-3 py-1 rounded-full text-xs font-bold transition cursor-pointer ${
                      prio === s
                        ? "resq-gradient text-white"
                        : "bg-slate-100 dark:bg-white/[0.05] text-slate-600 dark:text-slate-300"
                    }`}
                  >
                    {s}
                  </button>
                ))}
              </div>
              <button
                type="submit"
                className="px-4 py-2 rounded-full resq-gradient text-white text-xs font-bold flex items-center gap-1.5 cursor-pointer"
              >
                <Send className="w-3.5 h-3.5" /> Sign & Queue
              </button>
            </div>
          </form>

          {/* Message Queue */}
          <div className="space-y-2.5">
            {meshMessages.length === 0 ? (
              <div className="resq-card p-6 text-center text-xs text-slate-500 dark:text-slate-400">
                No mesh packets queued yet. Send a test emergency packet above or trigger SOS with Mesh relay enabled.
              </div>
            ) : (
              meshMessages.map((m) => (
                <div key={m.messageId} className="resq-card p-4 text-xs space-y-2">
                  <div className="flex flex-wrap items-center justify-between gap-2 font-bold">
                    <span>{m.senderLabel} • #{m.messageId}</span>
                    <span className={m.status === "Peer Acknowledged" ? "text-emerald-500" : "text-amber-500"}>
                      {m.status}
                    </span>
                  </div>
                  <p className="text-sm font-medium">{m.payloadText}</p>
                  <div className="flex flex-wrap items-center justify-between gap-2 text-slate-400">
                    <span>Sig: {m.signatureHex} • Hops {m.hopCount}/{m.maxHops} • {new Date(m.createdAt).toLocaleTimeString()}</span>
                    {m.status === "Queued Locally" && (
                      <button
                        type="button"
                        onClick={() => relayMeshPacket(m.messageId)}
                        className="px-3 py-1 rounded-full bg-emerald-500/15 text-emerald-500 font-bold flex items-center gap-1 cursor-pointer"
                      >
                        <CheckCircle2 className="w-3.5 h-3.5" /> Simulate Peer Relay
                      </button>
                    )}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}
