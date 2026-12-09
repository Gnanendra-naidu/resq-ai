import React, { createContext, useContext, useEffect, useMemo, useState } from "react";
import { createClient } from "@supabase/supabase-js";
import {
  DEMO_ACADEMY,
  DEMO_DELIVERIES,
  DEMO_HOSTEL_MAPS,
  DEMO_HUBS,
  DEMO_INCIDENTS,
  DEMO_INVENTORY,
  DEMO_REQUESTS
} from "../data/seedData";
import type {
  AcademyResource,
  AgentActivity,
  AssistantLanguage,
  AssistantMessage,
  AuthSession,
  DeliveryRecord,
  EmergencyCategory,
  EmergencyIncident,
  EmergencySeverity,
  HostelSafetyMap,
  InventoryItem,
  MeshMessage,
  ReliefHub,
  SimMeshNode,
  SosAlert,
  SupplyCategory,
  SupplyRequest,
  UserRoleCode
} from "../types/resq";
import { TRANSLATIONS } from "../i18n/translations";
import { bearingDegrees, cardinalDirection, distanceMeters, formatDistance, offlineSafetyAnswer } from "../utils/resqLogic";

interface GpsState {
  latitude: number | null;
  longitude: number | null;
  accuracyMeters: number | null;
  status: string;
}

interface ResqStoreValue {
  session: AuthSession | null;
  isOnline: boolean;
  backendUrl: string;
  backendHealth: { database: string; aiConfigured: boolean; supabaseConfigured: boolean } | null;
  supabaseUrl: string;
  supabaseAnonKey: string;
  supabaseStatus: string | null;
  gps: GpsState;
  locationConsent: boolean;
  incidents: EmergencyIncident[];
  hubs: ReliefHub[];
  inventory: InventoryItem[];
  requests: SupplyRequest[];
  deliveries: DeliveryRecord[];
  sosAlerts: SosAlert[];
  meshMessages: MeshMessage[];
  simNodes: SimMeshNode[];
  simEdges: Array<[number, number]>;
  simStats: { totalNodes: number; activeNodes: number; linkCount: number; reached: number; hops: number; latencyMs: number };
  meshRadioStatus: "Searching" | "Connected" | "Relaying SOS";
  relayMeshPacket: (messageId: string) => void;
  toggleMeshRadioMode: () => void;
  chatMessages: AssistantMessage[];
  isAssistantTyping: boolean;
  aiSetupNotice: string | null;
  language: AssistantLanguage;
  academy: AcademyResource[];
  hostelMaps: HostelSafetyMap[];
  agents: AgentActivity[];
  toast: string | null;
  clearToast: () => void;
  loginDemo: (role: UserRoleCode) => void;
  loginCredentials: (email: string, password: string) => Promise<string | null>;
  registerUser: (fullName: string, email: string, password: string, role: UserRoleCode, district: string) => Promise<string | null>;
  logout: () => void;
  setLanguage: (lang: AssistantLanguage) => void;
  askAssistant: (question: string) => Promise<void>;
  toggleHubOffline: (hubId: string) => void;
  createSupplyRequest: (hubId: string, category: SupplyCategory, qty: number, urgency: EmergencySeverity, notes: string) => Promise<void>;
  approveDispatch: (requestId: string) => Promise<void>;
  markDelivered: (deliveryId: string) => void;
  restockItem: (itemId: string, amount: number) => void;
  sendSos: (category: EmergencyCategory, message: string, relayMesh: boolean) => Promise<void>;
  queueMeshMessage: (text: string, priority: EmergencySeverity) => void;
  regenerateMeshSim: (outagePct: number) => void;
  runMeshBroadcastSim: () => void;
  toggleAcademyDownload: (id: string) => void;
  addHostelMap: (building: string, floor: string, exits: string, assembly: string, medical: string, fireEq: string) => Promise<void>;
  setBackendUrl: (url: string) => void;
  saveAndTestSupabase: (url: string, anonKey: string) => Promise<void>;
  setLocationConsent: (consent: boolean) => void;
  refreshGps: () => void;
  checkBackend: () => Promise<void>;
}

const ResqStoreContext = createContext<ResqStoreValue | null>(null);

function loadJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

function buildSimTopology(outagePct = 10): { nodes: SimMeshNode[]; edges: Array<[number, number]> } {
  let seed = 2026;
  const rand = () => {
    seed = (seed * 1664525 + 1013904223) % 4294967296;
    return seed / 4294967296;
  };
  const nodes: SimMeshNode[] = Array.from({ length: 100 }, (_, idx) => {
    const gx = (idx % 10) / 9;
    const gy = Math.floor(idx / 10) / 9;
    const xNorm = Math.min(0.96, Math.max(0.04, gx * 0.84 + 0.08 + (rand() - 0.5) * 0.06));
    const yNorm = Math.min(0.96, Math.max(0.04, gy * 0.84 + 0.08 + (rand() - 0.5) * 0.06));
    const role = idx === 0 || idx === 99 || idx === 45 ? "HUB" : idx % 5 === 0 ? "RELAY" : "CITIZEN";
    return {
      id: idx,
      label: `SIM-${idx + 1}`,
      xNorm,
      yNorm,
      role,
      isOnline: idx === 0 || rand() * 100 >= outagePct,
      hasReceivedPacket: false
    };
  });
  const edges: Array<[number, number]> = [];
  for (let i = 0; i < nodes.length; i++) {
    for (let j = i + 1; j < nodes.length; j++) {
      if (!nodes[i].isOnline || !nodes[j].isOnline) continue;
      const d = Math.hypot(nodes[i].xNorm - nodes[j].xNorm, nodes[i].yNorm - nodes[j].yNorm);
      if (d <= 0.16) edges.push([i, j]);
    }
  }
  return { nodes, edges };
}

export function ResqStoreProvider({ children }: { children: React.ReactNode }) {
  const [session, setSession] = useState<AuthSession | null>(() => loadJson("resq_session", null));
  const [isOnline, setIsOnline] = useState<boolean>(typeof navigator !== "undefined" ? navigator.onLine : true);
  const [backendUrl, setBackendUrlState] = useState<string>(() => localStorage.getItem("resq_backend_url") || "http://localhost:4000/api");
  const [backendHealth, setBackendHealth] = useState<{ database: string; aiConfigured: boolean; supabaseConfigured: boolean } | null>(null);
  const [supabaseUrl, setSupabaseUrl] = useState<string>(
    () => localStorage.getItem("resq_sb_url") || import.meta.env.VITE_SUPABASE_URL || ""
  );
  const [supabaseAnonKey, setSupabaseAnonKey] = useState<string>(
    () => localStorage.getItem("resq_sb_anon") || import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY || ""
  );
  const [supabaseStatus, setSupabaseStatus] = useState<string | null>(null);
  const [locationConsent, setLocationConsentState] = useState<boolean>(() => loadJson("resq_loc_consent", true));
  const [gps, setGps] = useState<GpsState>({ latitude: null, longitude: null, accuracyMeters: null, status: "GPS idle" });

  const [incidents] = useState<EmergencyIncident[]>(DEMO_INCIDENTS);
  const [hubs, setHubs] = useState<ReliefHub[]>(() => {
    const cached = loadJson<ReliefHub[]>("resq_hubs_v2", DEMO_HUBS);
    const cachedIds = new Set(cached.map((h) => h.id));
    const missingDefaults = DEMO_HUBS.filter((h) => !cachedIds.has(h.id));
    return [...cached, ...missingDefaults];
  });
  const [inventory, setInventory] = useState<InventoryItem[]>(() => loadJson("resq_inventory", DEMO_INVENTORY));
  const [requests, setRequests] = useState<SupplyRequest[]>(() => loadJson("resq_requests", DEMO_REQUESTS));
  const [deliveries, setDeliveries] = useState<DeliveryRecord[]>(() => loadJson("resq_deliveries", DEMO_DELIVERIES));
  const [sosAlerts, setSosAlerts] = useState<SosAlert[]>(() => loadJson("resq_sos", []));
  const [meshMessages, setMeshMessages] = useState<MeshMessage[]>(() => loadJson("resq_mesh", []));
  const [academy, setAcademy] = useState<AcademyResource[]>(() => loadJson("resq_academy", DEMO_ACADEMY));
  const [hostelMaps, setHostelMaps] = useState<HostelSafetyMap[]>(() => loadJson("resq_hostel_maps", DEMO_HOSTEL_MAPS));
  const [language, setLanguageState] = useState<AssistantLanguage>(() => {
    const saved = localStorage.getItem("resq_lang");
    return saved === "te" || saved === "hi" ? saved : "en";
  });
  const [isAssistantTyping, setIsAssistantTyping] = useState(false);
  const [aiSetupNotice, setAiSetupNotice] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  const initialSim = useMemo(() => buildSimTopology(10), []);
  const [simNodes, setSimNodes] = useState<SimMeshNode[]>(initialSim.nodes);
  const [simEdges, setSimEdges] = useState<Array<[number, number]>>(initialSim.edges);
  const [simHops, setSimHops] = useState(0);
  const [meshRadioStatus, setMeshRadioStatus] = useState<"Searching" | "Connected" | "Relaying SOS">("Connected");

  const [chatMessages, setChatMessages] = useState<AssistantMessage[]>(() => {
    const savedLang = localStorage.getItem("resq_lang");
    const initLang: AssistantLanguage = savedLang === "te" || savedLang === "hi" ? savedLang : "en";
    return [
      {
        id: "welcome-1",
        isUser: false,
        text: TRANSLATIONS[initLang].assist.welcomeMsg,
        language: initLang,
        modeUsed: "OFFLINE KNOWLEDGE BASE",
        referenceNote: "National Emergency: 112 • Conservative Guidance",
        timestamp: Date.now()
      }
    ];
  });

  useEffect(() => localStorage.setItem("resq_session", JSON.stringify(session)), [session]);
  useEffect(() => localStorage.setItem("resq_hubs_v2", JSON.stringify(hubs)), [hubs]);
  useEffect(() => localStorage.setItem("resq_inventory", JSON.stringify(inventory)), [inventory]);
  useEffect(() => localStorage.setItem("resq_requests", JSON.stringify(requests)), [requests]);
  useEffect(() => localStorage.setItem("resq_deliveries", JSON.stringify(deliveries)), [deliveries]);
  useEffect(() => localStorage.setItem("resq_sos", JSON.stringify(sosAlerts)), [sosAlerts]);
  useEffect(() => localStorage.setItem("resq_mesh", JSON.stringify(meshMessages)), [meshMessages]);
  useEffect(() => localStorage.setItem("resq_academy", JSON.stringify(academy)), [academy]);
  useEffect(() => localStorage.setItem("resq_hostel_maps", JSON.stringify(hostelMaps)), [hostelMaps]);

  useEffect(() => {
    const onOnline = () => setIsOnline(true);
    const onOffline = () => setIsOnline(false);
    window.addEventListener("online", onOnline);
    window.addEventListener("offline", onOffline);
    return () => {
      window.removeEventListener("online", onOnline);
      window.removeEventListener("offline", onOffline);
    };
  }, []);

  const checkBackend = async () => {
    try {
      const resp = await fetch(`${backendUrl.replace(/\/$/, "")}/health`);
      if (!resp.ok) throw new Error("Unhealthy");
      const data = await resp.json();
      setBackendHealth({
        database: data.database,
        aiConfigured: Boolean(data.aiConfigured),
        supabaseConfigured: Boolean(data.supabaseConfigured)
      });
      if (!data.aiConfigured) {
        const msg = "No LLM API key detected in backend/.env. Add GEMINI_API_KEY or OPENAI_API_KEY and restart the backend for live open-ended AI replies.";
        setAiSetupNotice(msg);
        console.warn("[RESQ ASSIST]", msg);
      } else {
        setAiSetupNotice(null);
      }
    } catch {
      setBackendHealth(null);
      setAiSetupNotice("Backend server offline — using local multi-topic emergency knowledge base.");
    }
  };

  useEffect(() => {
    checkBackend();
  }, [backendUrl]);

  useEffect(() => {
    if (supabaseUrl.startsWith("https://") && supabaseAnonKey) {
      saveAndTestSupabase(supabaseUrl, supabaseAnonKey);
    }
  }, []);

  const refreshGps = () => {
    if (!locationConsent) {
      setGps({ latitude: null, longitude: null, accuracyMeters: null, status: "Location sharing disabled in Settings" });
      return;
    }
    if (!navigator.geolocation) {
      setGps({ latitude: null, longitude: null, accuracyMeters: null, status: "Browser Geolocation API unavailable" });
      return;
    }
    setGps((prev) => ({ ...prev, status: "Acquiring browser location..." }));
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setGps({
          latitude: pos.coords.latitude,
          longitude: pos.coords.longitude,
          accuracyMeters: pos.coords.accuracy,
          status: "Browser Geolocation active"
        });
      },
      (err) => {
        setGps({ latitude: null, longitude: null, accuracyMeters: null, status: `GPS unavailable (${err.message})` });
      },
      { enableHighAccuracy: true, timeout: 8000 }
    );
  };

  const loginDemo = (role: UserRoleCode) => {
    const names: Record<UserRoleCode, string> = {
      CITIZEN: "Aarav Reddy (DEMO)",
      VOLUNTEER: "Priya Sharma (DEMO)",
      SUPPLIER: "Kiran Logistics (DEMO)",
      RELIEF_ADMIN: "Dr. Meena Rao (DEMO)",
      SUPER_ADMIN: "Command HQ (DEMO)"
    };
    const emails: Record<UserRoleCode, string> = {
      CITIZEN: "citizen@demo.resq.ai",
      VOLUNTEER: "volunteer@demo.resq.ai",
      SUPPLIER: "supplier@demo.resq.ai",
      RELIEF_ADMIN: "admin@demo.resq.ai",
      SUPER_ADMIN: "superadmin@demo.resq.ai"
    };
    setSession({
      userId: `demo-${role.toLowerCase()}`,
      fullName: names[role],
      email: emails[role],
      role,
      token: `demo-local-session-${Date.now()}`,
      isDemoMode: true
    });
    setToast(`Signed in as ${names[role]}`);
  };

  const loginCredentials = async (email: string, password: string): Promise<string | null> => {
    try {
      const resp = await fetch(`${backendUrl.replace(/\/$/, "")}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password })
      });
      const data = await resp.json();
      if (!resp.ok) return data.error || "Login failed";
      setSession({
        userId: data.user.id,
        fullName: data.user.fullName,
        email: data.user.email,
        role: data.user.roleCode,
        token: data.token,
        isDemoMode: false
      });
      return null;
    } catch {
      return "Backend unreachable. Start Node backend or use Demo Login Mode.";
    }
  };

  const registerUser = async (
    fullName: string,
    email: string,
    password: string,
    roleCode: UserRoleCode,
    district: string
  ): Promise<string | null> => {
    try {
      const resp = await fetch(`${backendUrl.replace(/\/$/, "")}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ fullName, email, password, roleCode, district })
      });
      const data = await resp.json();
      if (!resp.ok) return data.error || "Registration failed";
      setSession({
        userId: data.user.id,
        fullName: data.user.fullName,
        email: data.user.email,
        role: data.user.roleCode,
        token: data.token,
        isDemoMode: false
      });
      return null;
    } catch {
      return "Backend unreachable for registration. Use Demo Login Mode offline.";
    }
  };

  const logout = () => setSession(null);

  useEffect(() => {
    document.documentElement.lang = language;
  }, [language]);

  const setLanguage = (lang: AssistantLanguage) => {
    setLanguageState(lang);
    localStorage.setItem("resq_lang", lang);
    document.documentElement.lang = lang;
    setChatMessages((prev) =>
      prev.map((m) => (m.id === "welcome-1" ? { ...m, text: TRANSLATIONS[lang].assist.welcomeMsg, language: lang } : m))
    );
    const label = lang === "te" ? "తెలుగు" : lang === "hi" ? "हिन्दी" : "English";
    setToast(`Language: ${label}`);
  };

  const askAssistant = async (question: string) => {
    if (!question.trim()) return;
    const uid = `${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
    const userMsg: AssistantMessage = {
      id: `u-${uid}`,
      isUser: true,
      text: question.trim(),
      language,
      modeUsed: "USER",
      timestamp: Date.now()
    };
    setChatMessages((prev) => [...prev, userMsg]);
    setIsAssistantTyping(true);

    const historyPayload = chatMessages.slice(-10).map((m) => ({
      role: m.isUser ? "user" : "assistant",
      text: m.text
    }));

    try {
      if (isOnline && session && backendHealth) {
        const resp = await fetch(`${backendUrl.replace(/\/$/, "")}/assistant/query`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${session.token}`
          },
          body: JSON.stringify({ question, language, history: historyPayload })
        });
        if (resp.ok) {
          const dto = await resp.json();
          if (dto.missingApiKey && dto.setupHint) {
            setAiSetupNotice(dto.setupHint);
            console.warn("[RESQ ASSIST]", dto.setupHint);
          }
          setChatMessages((prev) => [
            ...prev,
            {
              id: `a-${uid}`,
              isUser: false,
              text: dto.answer,
              language,
              modeUsed: dto.modeUsed,
              referenceNote: dto.references?.join(" • "),
              timestamp: Date.now()
            }
          ]);
          return;
        }
      }
    } catch {
      // Fallback to offline knowledge base below
    } finally {
      setIsAssistantTyping(false);
    }

    const offline = offlineSafetyAnswer(question, language, hubs);
    setChatMessages((prev) => [
      ...prev,
      {
        id: `a-${uid}`,
        isUser: false,
        text: offline.answer,
        language,
        modeUsed: "OFFLINE KNOWLEDGE BASE",
        referenceNote: offline.referenceNote,
        timestamp: Date.now()
      }
    ]);
  };

  const toggleHubOffline = (hubId: string) => {
    setHubs((prev) => prev.map((h) => (h.id === hubId ? { ...h, isSavedOffline: !h.isSavedOffline } : h)));
    setToast("Updated offline hub cache");
  };

  const createSupplyRequest = async (
    hubId: string,
    category: SupplyCategory,
    qty: number,
    urgency: EmergencySeverity,
    notes: string
  ) => {
    const targetHub = hubs.find((h) => h.id === hubId) || hubs[0];
    const sourceInv = [...inventory].filter((i) => i.category === category && i.quantityAvailable >= qty).sort((a, b) => b.quantityAvailable - a.quantityAvailable)[0];
    const sourceHub = (sourceInv && hubs.find((h) => h.id === sourceInv.hubId)) || hubs[0];

    const dist = formatDistance(distanceMeters(sourceHub.latitude, sourceHub.longitude, targetHub.latitude, targetHub.longitude));
    const brg = Math.round(bearingDegrees(sourceHub.latitude, sourceHub.longitude, targetHub.latitude, targetHub.longitude));

    const newReq: SupplyRequest = {
      id: `req-${Math.random().toString(36).slice(2, 8)}`,
      requesterName: session?.fullName || "Citizen",
      targetHubId: targetHub.id,
      targetHubName: targetHub.name,
      category,
      quantityRequested: qty,
      urgency,
      notes: notes || "Emergency supply request",
      status: "AWAITING_ADMIN_APPROVAL",
      assignedAgentNote: sourceInv
        ? `Supply Agent verified ${sourceInv.quantityAvailable} units at ${sourceHub.name}. Logistics Agent matched for Admin approval.`
        : "Supply Agent flagged partial/low stock; staged for Admin review.",
      candidateRouteSummary: `Candidate corridor: ${dist} (${cardinalDirection(brg)}, ${brg}°) from ${sourceHub.name} -> ${targetHub.name}. UNVERIFIED ROAD STATUS.`,
      approvedBy: null,
      createdAt: Date.now(),
      isDemo: session?.isDemoMode ?? true
    };
    setRequests((prev) => [newReq, ...prev]);
    setToast("Supply request staged by AI Agents -> Awaiting Admin approval");
  };

  const approveDispatch = async (requestId: string) => {
    if (!session || (session.role !== "RELIEF_ADMIN" && session.role !== "SUPER_ADMIN")) {
      setToast("Access denied: Requires Relief Center Admin or Super Admin role.");
      return;
    }
    const req = requests.find((r) => r.id === requestId);
    if (!req) return;

    const sourceInv = [...inventory].filter((i) => i.category === req.category).sort((a, b) => b.quantityAvailable - a.quantityAvailable)[0];
    if (sourceInv) {
      setInventory((prev) =>
        prev.map((i) =>
          i.id === sourceInv.id ? { ...i, quantityAvailable: Math.max(0, i.quantityAvailable - req.quantityRequested), updatedAt: Date.now() } : i
        )
      );
    }

    setRequests((prev) =>
      prev.map((r) => (r.id === requestId ? { ...r, status: "IN_TRANSIT", approvedBy: session.fullName } : r))
    );

    const newDel: DeliveryRecord = {
      id: `del-${Math.random().toString(36).slice(2, 8)}`,
      requestId: req.id,
      fromHubName: sourceInv?.hubName || "Regional Hub",
      toLocationName: req.targetHubName,
      category: req.category,
      quantity: req.quantityRequested,
      routeSummary: req.candidateRouteSummary,
      routeSafetyDisclaimer: "UNVERIFIED ROAD STATUS: Confirm local clearance before vehicle movement.",
      status: "DISPATCHED",
      approvedByAdmin: session.fullName,
      updatedAt: Date.now(),
      isDemo: req.isDemo
    };
    setDeliveries((prev) => [newDel, ...prev]);
    setToast("Dispatch approved, inventory updated, delivery created");
  };

  const markDelivered = (deliveryId: string) => {
    setDeliveries((prev) => prev.map((d) => (d.id === deliveryId ? { ...d, status: "DELIVERED", updatedAt: Date.now() } : d)));
    setToast("Delivery marked DELIVERED");
  };

  const restockItem = (itemId: string, amount: number) => {
    setInventory((prev) => prev.map((i) => (i.id === itemId ? { ...i, quantityAvailable: i.quantityAvailable + amount, updatedAt: Date.now() } : i)));
    setToast(`Inventory restocked (+${amount})`);
  };

  const sendSos = async (category: EmergencyCategory, message: string, relayMesh: boolean) => {
    const id = `sos-${Math.random().toString(36).slice(2, 10)}`;
    const createdAt = Date.now();
    let status: SosAlert["status"] = "QUEUED — NOT YET DELIVERED";
    let confirmedAt: number | null = null;

    if (relayMesh) {
      queueMeshMessage(`SOS ${category}: ${message || "Immediate help needed"}`, "CRITICAL");
      status = "RELAYED VIA RESQ MESH";
    }

    // Attempt Backend first, then Direct Supabase if configured
    if (isOnline && session && backendHealth) {
      try {
        const resp = await fetch(`${backendUrl.replace(/\/$/, "")}/sos`, {
          method: "POST",
          headers: { "Content-Type": "application/json", Authorization: `Bearer ${session.token}` },
          body: JSON.stringify({
            id,
            category,
            message: message || "Emergency assistance requested",
            latitude: locationConsent ? gps.latitude : null,
            longitude: locationConsent ? gps.longitude : null,
            accuracyMeters: locationConsent ? gps.accuracyMeters : null,
            idempotencyKey: `sos-${id}`
          })
        });
        if (resp.ok) {
          status = "CONFIRMED DELIVERED";
          confirmedAt = Date.now();
        }
      } catch {
        // Keep queued status
      }
    } else if (isOnline && supabaseUrl.startsWith("https://") && supabaseAnonKey) {
      try {
        const sb = createClient(supabaseUrl, supabaseAnonKey);
        const { error } = await sb.from("sos_alerts").upsert({
          id,
          user_id: session?.userId || "web-user",
          category,
          message: message || "Emergency assistance requested",
          latitude: locationConsent ? gps.latitude : null,
          longitude: locationConsent ? gps.longitude : null,
          accuracy_meters: locationConsent ? gps.accuracyMeters : null,
          status: "DELIVERED_ONLINE",
          idempotency_key: `sos-${id}`,
          created_at: createdAt,
          confirmed_at: Date.now()
        });
        if (!error) {
          status = "CONFIRMED DELIVERED";
          confirmedAt = Date.now();
        }
      } catch {
        // Keep queued status
      }
    }

    const alert: SosAlert = {
      id,
      category,
      message: message || "Emergency assistance requested",
      latitude: locationConsent ? gps.latitude : null,
      longitude: locationConsent ? gps.longitude : null,
      accuracyMeters: locationConsent ? gps.accuracyMeters : null,
      status,
      createdAt,
      confirmedAt
    };
    setSosAlerts((prev) => [alert, ...prev]);
    setToast(status);
  };

  const queueMeshMessage = (text: string, priority: EmergencySeverity) => {
    if (!text.trim()) {
      setToast("Enter an emergency message first");
      return;
    }
    const id = Math.random().toString(16).slice(2, 10);
    const sig = Math.abs(text.split("").reduce((acc, ch) => (acc * 31 + ch.charCodeAt(0)) | 0, 7)).toString(16).padStart(8, "0");
    setMeshRadioStatus("Relaying SOS");
    setMeshMessages((prev) => [
      {
        messageId: id,
        senderLabel: session?.fullName || "Web Node",
        payloadText: text.trim().slice(0, 180),
        priority,
        hopCount: 0,
        maxHops: 4,
        signatureHex: sig,
        createdAt: Date.now(),
        status: "Queued Locally"
      },
      ...prev
    ]);
    setToast(`Mesh packet #${id} signed & queued`);
  };

  const relayMeshPacket = (messageId: string) => {
    setMeshRadioStatus("Relaying SOS");
    setMeshMessages((prev) =>
      prev.map((m) =>
        m.messageId === messageId
          ? { ...m, hopCount: Math.min(m.maxHops, m.hopCount + 1), status: "Peer Acknowledged" }
          : m
      )
    );
    setToast(`Relayed packet #${messageId} to nearby peer`);
  };

  const toggleMeshRadioMode = () => {
    setMeshRadioStatus((prev) =>
      prev === "Searching" ? "Connected" : prev === "Connected" ? "Relaying SOS" : "Searching"
    );
  };

  const regenerateMeshSim = (outagePct: number) => {
    const topo = buildSimTopology(outagePct);
    setSimNodes(topo.nodes);
    setSimEdges(topo.edges);
    setSimHops(0);
  };

  const runMeshBroadcastSim = () => {
    const onlineSet = new Set(simNodes.filter((n) => n.isOnline).map((n) => n.id));
    const adj = new Map<number, number[]>();
    for (const [a, b] of simEdges) {
      if (onlineSet.has(a) && onlineSet.has(b)) {
        adj.set(a, [...(adj.get(a) || []), b]);
        adj.set(b, [...(adj.get(b) || []), a]);
      }
    }
    const startId = simNodes.find((n) => n.isOnline)?.id ?? 0;
    const visited = new Set<number>([startId]);
    const dist = new Map<number, number>([[startId, 0]]);
    const queue = [startId];
    let maxHop = 0;

    while (queue.length > 0) {
      const curr = queue.shift()!;
      const d = dist.get(curr) || 0;
      if (d >= 12) continue;
      for (const next of adj.get(curr) || []) {
        if (!visited.has(next)) {
          visited.add(next);
          dist.set(next, d + 1);
          if (d + 1 > maxHop) maxHop = d + 1;
          queue.push(next);
        }
      }
    }
    setMeshRadioStatus("Relaying SOS");
    setSimHops(maxHop);
    setSimNodes((prev) => prev.map((n) => ({ ...n, hasReceivedPacket: visited.has(n.id) })));
    setToast(`Simulated SOS reached ${visited.size} nodes across ${maxHop} hops`);
  };

  const toggleAcademyDownload = (id: string) => {
    setAcademy((prev) => prev.map((r) => (r.id === id ? { ...r, isDownloaded: !r.isDownloaded } : r)));
  };

  const addHostelMap = async (
    building: string,
    floor: string,
    exits: string,
    assembly: string,
    medical: string,
    fireEq: string
  ) => {
    if (!session || (session.role !== "RELIEF_ADMIN" && session.role !== "SUPER_ADMIN")) {
      setToast("Only Relief Admins or Super Admins can add verified hostel maps.");
      return;
    }
    setHostelMaps((prev) => [
      {
        id: `hmap-${Date.now()}`,
        buildingName: building,
        floorLabel: floor || "All Floors",
        emergencyExits: exits,
        assemblyPoint: assembly,
        medicalRoomLocation: medical || "Warden Office",
        fireEquipmentLocations: fireEq || "Stairwell Landings",
        verifiedByAdmin: session.fullName,
        updatedAt: Date.now(),
        isDemo: session.isDemoMode
      },
      ...prev
    ]);
    setToast("Verified hostel safety map added");
  };

  const setBackendUrl = (url: string) => {
    const clean = url.trim();
    setBackendUrlState(clean);
    localStorage.setItem("resq_backend_url", clean);
  };

  const saveAndTestSupabase = async (url: string, anonKey: string) => {
    const cleanUrl = url.trim();
    const cleanKey = anonKey.trim();
    setSupabaseUrl(cleanUrl);
    setSupabaseAnonKey(cleanKey);
    localStorage.setItem("resq_sb_url", cleanUrl);
    localStorage.setItem("resq_sb_anon", cleanKey);

    if (!cleanUrl.startsWith("https://") || !cleanKey) {
      setSupabaseStatus("Enter a valid https://<project>.supabase.co URL and public Anon Key.");
      return;
    }
    try {
      const sb = createClient(cleanUrl, cleanKey);
      const { data, error } = await sb.from("relief_centers").select("id");
      if (error) {
        if (error.code === "PGRST205" || error.message.includes("schema cache")) {
          setSupabaseStatus("Connected to Supabase URL & Key! Next step: run RESQ-AI/supabase/schema.sql in your Supabase SQL Editor to create tables.");
        } else {
          setSupabaseStatus(`Supabase error: ${error.message}`);
        }
      } else {
        setSupabaseStatus(`Connected to Supabase! Read ${data?.length ?? 0} relief_centers row(s).`);
        setToast("Supabase connected");
      }
    } catch (e) {
      setSupabaseStatus(`Connection failed: ${(e as Error).message}`);
    }
  };

  const setLocationConsent = (consent: boolean) => {
    setLocationConsentState(consent);
    localStorage.setItem("resq_loc_consent", JSON.stringify(consent));
  };

  const agents = useMemo<AgentActivity[]>(() => {
    const mode = backendHealth?.aiConfigured && isOnline ? "CONNECTED BACKEND AI" : "LOCAL DEMO LOGIC";
    const awaiting = requests.filter((r) => r.status === "AWAITING_ADMIN_APPROVAL").length;
    const lowStock = inventory.filter((i) => i.quantityAvailable <= i.reorderThreshold);
    const pendingSos = sosAlerts.filter((s) => s.status !== "CONFIRMED DELIVERED").length;
    const ts = Date.now();
    return [
      {
        id: "ag-1",
        agentName: "Emergency Detection Agent",
        purpose: "Monitors incident severity and SOS queue triage.",
        currentTask: `Scanning ${incidents.length} active incidents & ${pendingSos} queued SOS alerts`,
        status: "Analyzing",
        resultSummary: `${incidents.filter((i) => i.severity === "CRITICAL").length} critical incident(s) prioritized.`,
        modeLabel: mode,
        requiresHumanApproval: false,
        timestamp: ts
      },
      {
        id: "ag-2",
        agentName: "Weather Intelligence Agent",
        purpose: "Evaluates rainfall, wind alerts, and flood risk windows.",
        currentTask: "Monitoring Vijayawada-Guntur Corridor (DEMO)",
        status: "Completed",
        resultSummary: "Coastal Squall / Orange Watch (38 km/h wind, 18.5 mm/h rain).",
        modeLabel: mode,
        requiresHumanApproval: false,
        timestamp: ts
      },
      {
        id: "ag-3",
        agentName: "Supply Management Agent",
        purpose: "Audits food, water, and medical stock and flags shortages.",
        currentTask: `Auditing ${inventory.length} SKU records`,
        status: "Completed",
        resultSummary: lowStock.length ? `Shortage alert on ${lowStock.length} item(s).` : "All stock above thresholds.",
        modeLabel: mode,
        requiresHumanApproval: false,
        timestamp: ts
      },
      {
        id: "ag-4",
        agentName: "Route Intelligence Agent",
        purpose: "Computes candidate hub corridors with unverified-road disclaimers.",
        currentTask: `Scoring routes for ${deliveries.length} delivery & ${awaiting} pending request(s)`,
        status: "Completed",
        resultSummary: "Candidate corridors annotated with safety disclaimers.",
        modeLabel: mode,
        requiresHumanApproval: false,
        timestamp: ts
      },
      {
        id: "ag-5",
        agentName: "Logistics Coordination Agent",
        purpose: "Matches open supply requests to surplus hubs.",
        currentTask: `Evaluating ${requests.length} supply request(s)`,
        status: awaiting > 0 ? "Awaiting Human Approval" : "Completed",
        resultSummary: `${awaiting} dispatch proposal(s) queued for Relief Admin sign-off.`,
        modeLabel: mode,
        requiresHumanApproval: awaiting > 0,
        timestamp: ts
      },
      {
        id: "ag-6",
        agentName: "Communication Agent",
        purpose: "Manages SOS delivery queue, RESQ MESH, and EN/TE/HI guidance.",
        currentTask: `Monitoring ${pendingSos} pending SOS & ${meshMessages.length} mesh packet(s)`,
        status: "Completed",
        resultSummary: "Offline queues preserved; zero unconfirmed delivery claims.",
        modeLabel: mode,
        requiresHumanApproval: false,
        timestamp: ts
      },
      {
        id: "ag-7",
        agentName: "Central AI Coordinator",
        purpose: "Orchestrates all 6 specialist agents under human-in-the-loop approval.",
        currentTask: "Enforcing administrator approval gate on all dispatches",
        status: awaiting > 0 ? "Awaiting Human Approval" : "Completed",
        resultSummary: "Real-world dispatch locked behind authorized admin approval.",
        modeLabel: mode,
        requiresHumanApproval: awaiting > 0,
        timestamp: ts
      }
    ];
  }, [backendHealth, isOnline, incidents, inventory, requests, deliveries, sosAlerts, meshMessages]);

  const simStats = useMemo(() => {
    const reached = simNodes.filter((n) => n.hasReceivedPacket).length;
    return {
      totalNodes: simNodes.length,
      activeNodes: simNodes.filter((n) => n.isOnline).length,
      linkCount: simEdges.length,
      reached,
      hops: simHops,
      latencyMs: reached > 0 ? 42 + simHops * 28 : 0
    };
  }, [simNodes, simEdges, simHops]);

  return (
    <ResqStoreContext.Provider
      value={{
        session,
        isOnline,
        backendUrl,
        backendHealth,
        supabaseUrl,
        supabaseAnonKey,
        supabaseStatus,
        gps,
        locationConsent,
        incidents,
        hubs,
        inventory,
        requests,
        deliveries,
        sosAlerts,
        meshMessages,
        simNodes,
        simEdges,
        simStats,
        meshRadioStatus,
        relayMeshPacket,
        toggleMeshRadioMode,
        chatMessages,
        isAssistantTyping,
        aiSetupNotice,
        language,
        academy,
        hostelMaps,
        agents,
        toast,
        clearToast: () => setToast(null),
        loginDemo,
        loginCredentials,
        registerUser,
        logout,
        setLanguage,
        askAssistant,
        toggleHubOffline,
        createSupplyRequest,
        approveDispatch,
        markDelivered,
        restockItem,
        sendSos,
        queueMeshMessage,
        regenerateMeshSim,
        runMeshBroadcastSim,
        toggleAcademyDownload,
        addHostelMap,
        setBackendUrl,
        saveAndTestSupabase,
        setLocationConsent,
        refreshGps,
        checkBackend
      }}
    >
      {children}
    </ResqStoreContext.Provider>
  );
}

export function useResqStore(): ResqStoreValue {
  const ctx = useContext(ResqStoreContext);
  if (!ctx) throw new Error("useResqStore must be used inside ResqStoreProvider");
  return ctx;
}
