import crypto from "node:crypto";
import { createClient, type SupabaseClient } from "@supabase/supabase-js";
import { Router } from "express";
import type { DbAdapter } from "../db/adapter.js";
import {
  type AuthedRequest,
  hashPassword,
  issueToken,
  requireAuth,
  requireRoles,
  verifyPassword
} from "../security/auth.js";

function createSupabaseAdminClient(): SupabaseClient | null {
  const url = process.env.SUPABASE_URL?.trim();
  const serviceKey = process.env.SUPABASE_SERVICE_ROLE_KEY?.trim() || process.env.SUPABASE_ANON_KEY?.trim();
  if (!url || !serviceKey) return null;
  return createClient(url, serviceKey, { auth: { persistSession: false } });
}

const SYSTEM_PROMPT = `You are RESQ ASSIST, the AI Emergency & Rescue Assistant inside the RESQ AI platform.
Be clear, concise, accurate, and helpful across:
- Emergency & disaster safety (Floods, Fires, Earthquakes, Cyclones, Hostel/Campus evacuations)
- Conservative First Aid awareness (bleeding control, burns, CPR/choking awareness, advising 112/108 for serious emergencies)
- RESQ AI platform features (RESQ SOS offline queue, RESQ MESH peer-to-peer phone-to-phone relay when cellular towers fail, MapLibre Hubs, Digital Compass, Logistics, Academy)
- General helpful questions from the user.
For India emergencies, include emergency number 112. Never invent fake local shelter capacities, street escape routes, or diagnose medical conditions.`;

async function smartLocalAssistantReply(question: string, lang: string, db: DbAdapter): Promise<string> {
  const q = question.toLowerCase().trim();

  if (/^(hi|hello|hey|namaste|good morning|good evening|hii+)\b/.test(q) || q.includes("who are you") || q.includes("what can you do")) {
    return lang === "te"
      ? "నమస్కారం! నేను RESQ ASSIST. నేను విపత్తు భద్రత (వరదలు, అగ్ని, భూకంపం, తుఫాను), ప్రాథమిక చికిత్స, RESQ SOS మరియు RESQ MESH ఆఫ్‌లైన్ నెట్‌వర్క్ గురించి సహాయం చేయగలను. అత్యవసర పరిస్థితిలో 112 కు కాల్ చేయండి."
      : lang === "hi"
        ? "नमस्ते! मैं RESQ ASSIST हूं। मैं आपदा सुरक्षा (बाढ़, आग, भूकंप, चक्रवात), प्राथमिक चिकित्सा, RESQ SOS और RESQ MESH के बारे में मदद कर सकता हूं। आपातकाल में 112 पर कॉल करें।"
        : "Hello! I'm RESQ ASSIST, your Emergency & Rescue AI Assistant. Ask me about First Aid (CPR, burns, bleeding), Flood/Fire/Earthquake/Cyclone safety, how RESQ MESH & SOS work offline, or nearby relief hubs. (For live open-ended AI answers, configure GEMINI_API_KEY or OPENAI_API_KEY in backend/.env.)";
  }

  if (q.includes("mesh") || q.includes("bluetooth") || q.includes("no signal") || q.includes("no internet") || q.includes("peer")) {
    return "RESQ MESH connects nearby smartphones directly peer-to-peer over Bluetooth LE / Wi-Fi Direct without needing cell towers or Wi-Fi routers. Messages hop from phone to phone (up to 4 hops) until they reach rescuers or a gateway phone with internet. Open the Mesh tab to test the 100-node simulator or queue a signed packet.";
  }

  if (q.includes("sos") || q.includes("distress") || q.includes("panic")) {
    return "To trigger an alert, open the SOS tab (or tap the red SOS button at the top). Select your emergency type, add details, and confirm. If you are offline, RESQ saves it locally as 'QUEUED — NOT YET DELIVERED' and can relay it via RESQ MESH or sync automatically when internet returns. In urgent danger in India, dial 112.";
  }

  if (q.includes("shelter") || q.includes("camp") || q.includes("hub") || q.includes("ఆశ్రయం") || q.includes("शिविर")) {
    const hubs = await db.queryAll<{ name: string; hub_type: string; address: string; capacity_occupied: number; capacity_total: number }>(
      "SELECT name, hub_type, address, capacity_occupied, capacity_total FROM relief_centers ORDER BY name ASC LIMIT 4"
    );
    if (hubs.length > 0) {
      const list = hubs.map((h) => `• ${h.name} (${h.hub_type}) — ${h.address} [Cap ${h.capacity_occupied}/${h.capacity_total}]`).join("\n");
      return `Relief hubs in database (verify live occupancy on arrival):\n${list}\n\nFor urgent rescue in India, dial 112.`;
    }
  }

  if (q.includes("112") || q.includes("contact") || q.includes("number") || q.includes("helpline") || q.includes("నంబర్") || q.includes("नंबर")) {
    return lang === "te"
      ? "భారతదేశ అత్యవసర నంబర్లు:\n• 112 — జాతీయ అత్యవసరం (పోలీస్/ఫైర్/వైద్యం)\n• 108 — అంబులెన్స్\n• 101 — అగ్నిమాపక\n• 1070 / 1077 — విపత్తు నియంత్రణ"
      : lang === "hi"
        ? "भारत के आपातकालीन नंबर:\n• 112 — राष्ट्रीय आपातकालीन सेवा\n• 108 — एम्बुलेंस\n• 101 — अग्निशमन\n• 1070 / 1077 — आपदा नियंत्रण कक्ष"
        : "India Emergency Numbers:\n• 112 — National Emergency (Police / Fire / Medical)\n• 108 — Ambulance\n• 101 — Fire\n• 1070 / 1077 — State / District Disaster Control Room";
  }

  if (q.includes("cpr") || q.includes("chok") || q.includes("burn") || q.includes("snake") || q.includes("fracture") || q.includes("medical") || q.includes("bleed") || q.includes("first aid") || q.includes("వైద్య") || q.includes("चोट")) {
    if (q.includes("cpr") || q.includes("heart") || q.includes("breath")) {
      return "CPR & Breathing Emergency: Call 112 / 108 immediately. If an adult is unresponsive and not breathing normally, begin chest compressions in the center of the chest at 100–120 compressions/minute (about 5 cm deep) if trained, or follow dispatcher instructions on 112/108.";
    }
    if (q.includes("burn")) {
      return "Burn First Aid: Cool the burn under clean cool (not ice-cold) running water for 15–20 minutes. Remove tight rings/watches before swelling. Do NOT apply ice, butter, oil, or toothpaste. Call 112/108 for large, facial, electrical, or chemical burns.";
    }
    if (q.includes("chok")) {
      return "Choking Emergency: Call 112/108 if severe. Encourage coughing if the person can breathe/cough. If unable to breathe or speak, trained helpers perform 5 back blows followed by 5 abdominal thrusts (Heimlich) until the airway clears.";
    }
    return lang === "te"
      ? "వైద్య అత్యవసరానికి వెంటనే 112 లేదా 108 కు కాల్ చేయండి. రక్తస్రావం ఉంటే శుభ్రమైన గుడ్డతో ఒత్తిడి పెట్టండి. వెన్నెముక గాయం అనుమానం ఉంటే కదిలించకండి."
      : lang === "hi"
        ? "चिकित्सा आपातकाल में 112 या 108 पर कॉल करें। रक्तस्राव पर साफ कपड़े से सीधा दबाव डालें और रीढ़ की चोट के संदेह में व्यक्ति को न हिलाएं।"
        : "Call 112 or 108 immediately for serious injuries.\n• Keep the scene safe and apply firm direct pressure with a clean cloth for bleeding.\n• Do not move suspected spine/neck injuries unless in immediate danger.";
  }

  if (q.includes("fire") || q.includes("smoke") || q.includes("అగ్ని") || q.includes("మంట") || q.includes("आग")) {
    return lang === "te"
      ? "వెంటనే 112 లేదా 101 కు కాల్ చేయండి.\n• లిఫ్ట్ వాడకండి; మెట్ల ద్వారా బయటకు రండి.\n• పొగ ఉంటే నేలకు దగ్గరగా వంగి నడవండి."
      : lang === "hi"
        ? "तुरंत 112 या 101 पर कॉल करें।\n• लिफ्ट का उपयोग न करें; सीढ़ियों से निकलें और धुएं में झुककर चलें।"
        : "URGENT: Call 112 or 101 immediately.\n• Never use elevators; use stairs if clear of smoke.\n• Stay low under smoke and move to your verified assembly point.";
  }

  if (q.includes("flood") || q.includes("water") || q.includes("rain") || q.includes("వరద") || q.includes("నీరు") || q.includes("बाढ़")) {
    return lang === "te"
      ? "అత్యవసర సహాయం కోసం 112 కు కాల్ చేయండి.\n• ప్రవహించే వరద నీటిలో నడవకండి.\n• ఎత్తైన సురక్షిత ప్రదేశానికి వెళ్లండి మరియు విద్యుత్ వైర్లకు దూరంగా ఉండండి."
      : lang === "hi"
        ? "तुरंत सहायता के लिए 112 पर कॉल करें।\n• बहते पानी में न चलें और ऊंचे सुरक्षित स्थान पर जाएं।"
        : "Call 112 if water is rising or anyone is stranded.\n• Move to higher ground immediately.\n• Never walk or drive through moving floodwater; avoid downed power lines.";
  }

  if (q.includes("earthquake") || q.includes("quake") || q.includes("tremor") || q.includes("భూకంపం") || q.includes("भूकंप")) {
    return lang === "te"
      ? "భూకంప సమయంలో: DROP, COVER, HOLD ON. ప్రకంపనలు ఆగిన తర్వాత మెట్ల ద్వారా బహిరంగ ప్రదేశానికి రండి. సహాయం కోసం 112."
      : lang === "hi"
        ? "भूकंप के दौरान: झुकें (DROP), सिर ढकें (COVER), और पकड़े रहें (HOLD ON)। लिफ्ट का उपयोग न करें। आपातकाल में 112 पर कॉल करें।"
        : "Earthquake Protocol:\n• DROP to hands and knees, COVER head/neck under a sturdy desk away from glass, and HOLD ON until shaking stops.\n• Never use elevators; exit to open ground afterward. Call 112 if trapped.";
  }

  if (q.includes("hostel") || q.includes("evacuat") || q.includes("campus") || q.includes("హాస్టల్") || q.includes("हॉस्टल")) {
    return "Hostel Evacuation: Use stairs only—never elevators. Check admin-verified exits & assembly point in RESQ Academy -> Hostel Safety. Dial 112 if any route is blocked.";
  }

  if (q.includes("cyclone") || q.includes("storm") || q.includes("wind") || q.includes("తుఫాను") || q.includes("चक्रवात")) {
    return "Cyclone Safety: Stay inside a reinforced building away from glass windows. Do not exit during the calm 'eye' of the storm; wait for official all-clear updates. Dial 112 if shelter is compromised.";
  }

  if (q.includes("kit") || q.includes("go-bag") || q.includes("gobag") || q.includes("pack") || q.includes("supplies")) {
    return "Emergency Go-Bag Checklist:\n• Drinking water (at least 3L/person/day) & non-perishable dry food\n• Torch/flashlight, extra batteries & charged power bank\n• First-aid kit, prescription medicines & ORS packets\n• Copies of ID/medical records in a waterproof pouch, whistle & emergency cash";
  }

  if (q.includes("power") || q.includes("blackout") || q.includes("electricity") || q.includes("outage")) {
    return "Power Outage Safety:\n• Unplug sensitive appliances to avoid surge damage and keep one light switch on to know when power returns.\n• Never run fuel generators indoors (carbon monoxide risk).\n• Use RESQ MESH if cell towers also lose backup power; dial 112 for medical power emergencies.";
  }

  if (q.includes("gas") || q.includes("lpg") || q.includes("leak")) {
    return "Gas Leak Protocol: Do NOT flip electrical switches, light matches, or use phones inside the room. Open doors/windows, turn off the regulator if safe, evacuate immediately, and call 112 or LPG emergency 1906 from outside.";
  }

  if (q.includes("snake") || q.includes("bite")) {
    return "Snakebite First Aid: Call 112 / 108 immediately for anti-venom hospital care. Keep the victim calm and still with the bitten limb immobilized below heart level. Do NOT cut, suck the wound, or tie a tight tourniquet.";
  }

  if (q.includes("fracture") || q.includes("broken bone") || q.includes("sprain")) {
    return "Fracture / Suspected Broken Bone: Call 112 / 108. Keep the injured limb completely still (immobilize above and below if trained), apply a cold pack wrapped in cloth for swelling, and do NOT try to realign the bone.";
  }

  if (q.includes("lightning") || q.includes("thunder")) {
    return "Lightning Safety: Move indoors into a sturdy building or hard-top metal vehicle. Stay away from tall isolated trees, open fields, water bodies, and corded electronics until 30 minutes after the last thunder.";
  }

  if (q.includes("heat") || q.includes("dehydrat") || q.includes("sunstroke")) {
    return "Heatstroke / Dehydration: Move the person to shade/cool area, loosen clothing, apply cool wet cloths/fanning, and give sips of ORS/water only if fully conscious. Call 112 / 108 for confusion, fainting, or high fever.";
  }

  if (/^(thanks|thank you|ok|okay|got it|cool|great)\b/.test(q)) {
    return "Stay safe! Let me know anytime if you need First Aid steps, disaster guidance, or help with RESQ SOS and RESQ MESH.";
  }

  return `I'm currently running in local rule mode because no LLM API key (GEMINI_API_KEY or OPENAI_API_KEY) is set in backend/.env.\n\nFor "${question}", I can give instant local guidance on: Fire, Flood, Earthquake, Cyclone, Emergency Go-Bag Kit, Power Outage, Gas Leak, First Aid (CPR, Burns, Choking, Snakebite, Fractures, Heatstroke), Hostel Evacuation, RESQ MESH, SOS Queue, Saved Shelters, or India 112.\nTo unlock open-ended AI replies for any question, add GEMINI_API_KEY or OPENAI_API_KEY to RESQ-AI/backend/.env and restart the backend.`;
}

export function createApiRouter(db: DbAdapter): Router {
  const router = Router();
  const supabase = createSupabaseAdminClient();

  router.get("/health", (_req, res) => {
    const aiConfigured = Boolean(process.env.GEMINI_API_KEY?.trim() || process.env.OPENAI_API_KEY?.trim());
    const weatherConfigured = Boolean(process.env.OPENWEATHER_API_KEY?.trim());
    const supabaseConfigured = Boolean(
      process.env.DATABASE_URL?.trim() || (process.env.SUPABASE_URL?.trim() && (process.env.SUPABASE_SERVICE_ROLE_KEY?.trim() || process.env.SUPABASE_ANON_KEY?.trim()))
    );
    res.json({
      status: "ok",
      aiConfigured,
      weatherConfigured,
      supabaseConfigured,
      missingAiEnvVars: aiConfigured ? [] : ["GEMINI_API_KEY", "OPENAI_API_KEY"],
      database: db.driverName,
      timestamp: new Date().toISOString()
    });
  });

  router.post("/auth/register", async (req, res) => {
    const { fullName, email, password, phone, roleCode, district } = req.body ?? {};
    if (!fullName || !email || typeof password !== "string" || password.length < 6) {
      res.status(400).json({ error: "fullName, valid email, and password (min 6 chars) required" });
      return;
    }
    const cleanEmail = String(email).trim().toLowerCase();
    const existing = await db.queryOne("SELECT id FROM users WHERE email = $1", [cleanEmail]);
    if (existing) {
      res.status(409).json({ error: "Email already registered" });
      return;
    }

    const allowedSelfRegister = ["CITIZEN", "VOLUNTEER", "SUPPLIER"];
    const requestedRole = String(roleCode || "CITIZEN").toUpperCase();
    const safeRole = allowedSelfRegister.includes(requestedRole) ? requestedRole : "CITIZEN";

    const id = `usr-${crypto.randomUUID().slice(0, 8)}`;
    const now = Date.now();
    await db.execute(
      `INSERT INTO users (id, full_name, email, phone, password_hash, role_code, district, is_demo, created_at)
       VALUES ($1, $2, $3, $4, $5, $6, $7, FALSE, $8)`,
      [id, String(fullName).trim(), cleanEmail, String(phone || ""), hashPassword(password), safeRole, String(district || "Vijayawada"), now]
    );

    const token = issueToken({ sub: id, email: cleanEmail, fullName: String(fullName).trim(), roleCode: safeRole });
    res.status(201).json({
      token,
      user: { id, fullName: String(fullName).trim(), email: cleanEmail, phone: String(phone || ""), roleCode: safeRole, district: String(district || "Vijayawada") }
    });
  });

  router.post("/auth/login", async (req, res) => {
    const { email, password } = req.body ?? {};
    if (!email || !password) {
      res.status(400).json({ error: "Email and password required" });
      return;
    }
    const row = await db.queryOne<{
      id: string; full_name: string; email: string; phone: string; password_hash: string; role_code: string; district: string;
    }>(
      "SELECT id, full_name, email, phone, password_hash, role_code, district FROM users WHERE email = $1",
      [String(email).trim().toLowerCase()]
    );

    if (!row || !verifyPassword(String(password), row.password_hash)) {
      res.status(401).json({ error: "Invalid credentials" });
      return;
    }

    const token = issueToken({ sub: row.id, email: row.email, fullName: row.full_name, roleCode: row.role_code });
    res.json({
      token,
      user: {
        id: row.id,
        fullName: row.full_name,
        email: row.email,
        phone: row.phone,
        roleCode: row.role_code,
        district: row.district
      }
    });
  });

  router.get("/hubs", async (_req, res) => {
    const hubs = await db.queryAll("SELECT * FROM relief_centers ORDER BY name ASC");
    res.json({ hubs });
  });

  router.get("/inventory", async (_req, res) => {
    const items = await db.queryAll("SELECT * FROM inventory ORDER BY updated_at DESC");
    res.json({ items });
  });

  router.patch("/inventory/:id", requireAuth, requireRoles("SUPPLIER", "RELIEF_ADMIN", "SUPER_ADMIN"), async (req, res) => {
    const qty = Number(req.body?.quantityAvailable);
    if (!Number.isFinite(qty) || qty < 0) {
      res.status(400).json({ error: "Valid non-negative quantityAvailable required" });
      return;
    }
    const result = await db.execute(
      "UPDATE inventory SET quantity_available = $1, updated_at = $2 WHERE id = $3",
      [Math.floor(qty), Date.now(), String(req.params.id)]
    );
    if (result.changes === 0) {
      res.status(404).json({ error: "Inventory item not found" });
      return;
    }
    res.json({ updated: true });
  });

  router.get("/requests", requireAuth, async (_req, res) => {
    const requests = await db.queryAll("SELECT * FROM supply_requests ORDER BY created_at DESC");
    res.json({ requests });
  });

  router.post("/requests", requireAuth, async (req: AuthedRequest, res) => {
    const { targetHubId, category, quantityRequested, urgency, notes } = req.body ?? {};
    const qty = Number(quantityRequested);
    if (!targetHubId || !category || !Number.isFinite(qty) || qty <= 0) {
      res.status(400).json({ error: "targetHubId, category, and positive quantityRequested required" });
      return;
    }

    const inv = await db.queryOne<{ hub_id: string; hub_name: string; quantity_available: number }>(
      "SELECT i.*, r.name AS hub_name FROM inventory i JOIN relief_centers r ON i.hub_id = r.id WHERE i.category = $1 ORDER BY i.quantity_available DESC LIMIT 1",
      [String(category)]
    );

    const id = `req-${crypto.randomUUID().slice(0, 8)}`;
    const now = Date.now();
    const agentNote = inv
      ? `Supply Agent verified ${inv.quantity_available} units at ${inv.hub_name}. Awaiting Admin approval.`
      : "Supply Agent flagged insufficient stock; awaiting Admin triage.";
    const routeSummary = inv
      ? `Candidate corridor: ${inv.hub_name} -> ${targetHubId} (UNVERIFIED ROAD STATUS)`
      : "Route pending source hub allocation";

    await db.execute(
      `INSERT INTO supply_requests (id, requester_id, requester_name, target_hub_id, category, quantity_requested, urgency, notes, status, assigned_agent_note, candidate_route_summary, approved_by, created_at, is_demo)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, 'AWAITING_ADMIN_APPROVAL', $9, $10, NULL, $11, FALSE)`,
      [id, req.user!.sub, req.user!.fullName, String(targetHubId), String(category), Math.floor(qty), String(urgency || "HIGH"), String(notes || ""), agentNote, routeSummary, now]
    );

    res.status(201).json({ id, status: "AWAITING_ADMIN_APPROVAL", agentNote, routeSummary });
  });

  router.post("/requests/:id/approve", requireAuth, requireRoles("RELIEF_ADMIN", "SUPER_ADMIN"), async (req: AuthedRequest, res) => {
    const requestRow = await db.queryOne<{
      id: string; target_hub_id: string; category: string; quantity_requested: number; candidate_route_summary: string; status: string;
    }>("SELECT * FROM supply_requests WHERE id = $1", [String(req.params.id)]);

    if (!requestRow) {
      res.status(404).json({ error: "Supply request not found" });
      return;
    }
    if (requestRow.status !== "AWAITING_ADMIN_APPROVAL") {
      res.status(409).json({ error: `Request is already ${requestRow.status}` });
      return;
    }

    const now = Date.now();
    const inv = await db.queryOne<{ id: string; quantity_available: number; hub_name: string }>(
      "SELECT i.id, i.quantity_available, r.name AS hub_name FROM inventory i JOIN relief_centers r ON i.hub_id = r.id WHERE i.category = $1 ORDER BY i.quantity_available DESC LIMIT 1",
      [requestRow.category]
    );

    if (inv) {
      const remaining = Math.max(0, Number(inv.quantity_available) - Number(requestRow.quantity_requested));
      await db.execute("UPDATE inventory SET quantity_available = $1, updated_at = $2 WHERE id = $3", [remaining, now, inv.id]);
    }

    await db.execute("UPDATE supply_requests SET status = 'IN_TRANSIT', approved_by = $1 WHERE id = $2", [req.user!.fullName, requestRow.id]);

    const deliveryId = `del-${crypto.randomUUID().slice(0, 8)}`;
    await db.execute(
      `INSERT INTO deliveries (id, request_id, from_hub_name, to_location_name, category, quantity, route_summary, status, approved_by_admin, created_at, updated_at, is_demo)
       VALUES ($1, $2, $3, $4, $5, $6, $7, 'DISPATCHED', $8, $9, $10, FALSE)`,
      [deliveryId, requestRow.id, inv?.hub_name || "Central Hub", requestRow.target_hub_id, requestRow.category, requestRow.quantity_requested, requestRow.candidate_route_summary, req.user!.fullName, now, now]
    );

    res.json({ approved: true, deliveryId, status: "DISPATCHED" });
  });

  router.get("/deliveries", requireAuth, async (_req, res) => {
    const deliveries = await db.queryAll("SELECT * FROM deliveries ORDER BY created_at DESC");
    res.json({ deliveries });
  });

  router.post("/sos", requireAuth, async (req: AuthedRequest, res) => {
    const { id, category, message, latitude, longitude, accuracyMeters, idempotencyKey } = req.body ?? {};
    if (!category || !message || !idempotencyKey) {
      res.status(400).json({ error: "category, message, and idempotencyKey are required" });
      return;
    }

    const existing = await db.queryOne<{ id: string; status: string; confirmed_at: number | string }>(
      "SELECT id, status, confirmed_at FROM sos_alerts WHERE idempotency_key = $1",
      [String(idempotencyKey)]
    );
    if (existing) {
      res.json({ id: existing.id, status: existing.status, confirmedAt: new Date(Number(existing.confirmed_at)).toISOString() });
      return;
    }

    const sosId = String(id || `sos-${crypto.randomUUID().slice(0, 8)}`);
    const now = Date.now();
    await db.execute(
      `INSERT INTO sos_alerts (id, user_id, category, message, latitude, longitude, accuracy_meters, status, idempotency_key, created_at, confirmed_at)
       VALUES ($1, $2, $3, $4, $5, $6, $7, 'DELIVERED_ONLINE', $8, $9, $10)`,
      [sosId, req.user!.sub, String(category), String(message), latitude ?? null, longitude ?? null, accuracyMeters ?? null, String(idempotencyKey), now, now]
    );

    // Optional mirror into Supabase JS client if DATABASE_URL wasn't used
    if (supabase && db.driverName === "sqlite") {
      await supabase.from("sos_alerts").upsert({
        id: sosId,
        user_id: req.user!.sub,
        category: String(category),
        message: String(message),
        latitude: latitude ?? null,
        longitude: longitude ?? null,
        accuracy_meters: accuracyMeters ?? null,
        status: "DELIVERED_ONLINE",
        idempotency_key: String(idempotencyKey),
        created_at: now,
        confirmed_at: now
      }, { onConflict: "idempotency_key" });
    }

    res.status(201).json({
      id: sosId,
      status: "DELIVERED_ONLINE",
      confirmedAt: new Date(now).toISOString()
    });
  });

  router.post("/assistant/query", requireAuth, async (req, res) => {
    const { question, language, history } = req.body ?? {};
    if (!question || typeof question !== "string") {
      res.status(400).json({ error: "question is required" });
      return;
    }
    const lang = String(language || "en");
    const safeHistory = Array.isArray(history)
      ? history
          .filter((h): h is { role: string; text: string } => Boolean(h && typeof h.text === "string"))
          .slice(-10)
      : [];

    const geminiKey = process.env.GEMINI_API_KEY?.trim();
    const openaiKey = process.env.OPENAI_API_KEY?.trim();

    if (!geminiKey && !openaiKey) {
      console.warn("[RESQ ASSIST] Missing GEMINI_API_KEY or OPENAI_API_KEY in backend/.env — using multi-topic local responder.");
      res.json({
        answer: await smartLocalAssistantReply(question, lang, db),
        modeUsed: "LOCAL SMART SAFETY MODE",
        aiConnected: false,
        missingApiKey: true,
        setupHint: "Add GEMINI_API_KEY or OPENAI_API_KEY in RESQ-AI/backend/.env and restart the backend for live AI.",
        references: ["India National Emergency 112", "NDMA Safety Reference"]
      });
      return;
    }

    const langInstruction = `Respond in language code '${lang}' (${lang === "te" ? "Telugu" : lang === "hi" ? "Hindi" : "English"}).`;

    // 1. Try OpenAI Chat Completions if OPENAI_API_KEY is configured
    if (openaiKey) {
      try {
        const messages = [
          { role: "system", content: `${SYSTEM_PROMPT}\n${langInstruction}` },
          ...safeHistory.map((h) => ({
            role: h.role === "user" ? "user" : "assistant",
            content: h.text
          })),
          { role: "user", content: question }
        ];
        const apiResp = await fetch("https://api.openai.com/v1/chat/completions", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${openaiKey}`
          },
          body: JSON.stringify({
            model: process.env.OPENAI_MODEL?.trim() || "gpt-4o-mini",
            messages,
            temperature: 0.4
          })
        });
        if (!apiResp.ok) throw new Error(`OpenAI HTTP ${apiResp.status}`);
        const json = (await apiResp.json()) as {
          choices?: Array<{ message?: { content?: string } }>;
        };
        const text = json.choices?.[0]?.message?.content?.trim();
        if (!text) throw new Error("Empty OpenAI response");
        res.json({
          answer: text,
          modeUsed: "ONLINE BACKEND AI (OPENAI)",
          aiConnected: true,
          missingApiKey: false,
          references: ["India National Emergency 112", "OpenAI via RESQ Backend"]
        });
        return;
      } catch (err) {
        console.error("[RESQ ASSIST] OpenAI request failed:", (err as Error).message);
      }
    }

    // 2. Try Gemini API if GEMINI_API_KEY is configured
    if (geminiKey) {
      try {
        const contents = [
          ...safeHistory.map((h) => ({
            role: h.role === "user" ? "user" : "model",
            parts: [{ text: h.text }]
          })),
          { role: "user", parts: [{ text: question }] }
        ];
        const model = process.env.GEMINI_MODEL?.trim() || "gemini-2.0-flash";
        const apiResp = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(geminiKey)}`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              systemInstruction: { parts: [{ text: `${SYSTEM_PROMPT}\n${langInstruction}` }] },
              contents
            })
          }
        );
        if (!apiResp.ok) throw new Error(`Gemini HTTP ${apiResp.status}`);
        const json = (await apiResp.json()) as {
          candidates?: Array<{ content?: { parts?: Array<{ text?: string }> } }>;
        };
        const text = json.candidates?.[0]?.content?.parts?.[0]?.text?.trim();
        if (!text) throw new Error("Empty Gemini response");
        res.json({
          answer: text,
          modeUsed: "ONLINE BACKEND AI (GEMINI)",
          aiConnected: true,
          missingApiKey: false,
          references: ["India National Emergency 112", "Gemini API via RESQ Backend"]
        });
        return;
      } catch (err) {
        console.error("[RESQ ASSIST] Gemini request failed:", (err as Error).message);
      }
    }

    res.json({
      answer: await smartLocalAssistantReply(question, lang, db),
      modeUsed: "BACKEND FALLBACK SMART MODE",
      aiConnected: false,
      missingApiKey: false,
      references: ["India National Emergency 112"]
    });
  });

  router.get("/hostel-maps", async (_req, res) => {
    const maps = await db.queryAll("SELECT * FROM hostel_safety_maps ORDER BY updated_at DESC");
    res.json({ maps });
  });

  router.post("/hostel-maps", requireAuth, requireRoles("RELIEF_ADMIN", "SUPER_ADMIN"), async (req: AuthedRequest, res) => {
    const { buildingName, floorLabel, emergencyExits, assemblyPoint, medicalRoomLocation, fireEquipmentLocations } = req.body ?? {};
    if (!buildingName || !emergencyExits || !assemblyPoint) {
      res.status(400).json({ error: "buildingName, emergencyExits, and assemblyPoint are required" });
      return;
    }
    const id = `hmap-${crypto.randomUUID().slice(0, 8)}`;
    await db.execute(
      `INSERT INTO hostel_safety_maps (id, building_name, floor_label, emergency_exits, assembly_point, medical_room_location, fire_equipment_locations, verified_by_admin, updated_at, is_demo)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, FALSE)`,
      [
        id,
        String(buildingName),
        String(floorLabel || "All Floors"),
        String(emergencyExits),
        String(assemblyPoint),
        String(medicalRoomLocation || "See Warden Office"),
        String(fireEquipmentLocations || "Stairwell Landings"),
        req.user!.fullName,
        Date.now()
      ]
    );
    res.status(201).json({ id, verifiedBy: req.user!.fullName });
  });

  router.post("/sync", requireAuth, async (req, res) => {
    const { idempotencyKey, entityType, entityId, payloadJson } = req.body ?? {};
    if (!idempotencyKey || !entityType || !entityId) {
      res.status(400).json({ error: "idempotencyKey, entityType, and entityId required" });
      return;
    }

    const existing = await db.queryOne("SELECT id FROM offline_sync_records WHERE idempotency_key = $1", [String(idempotencyKey)]);
    if (existing) {
      res.json({ accepted: true, idempotencyKey, resolution: "DUPLICATE_IGNORED" });
      return;
    }

    await db.execute(
      `INSERT INTO offline_sync_records (id, idempotency_key, entity_type, entity_id, payload_json, resolution, synced_at)
       VALUES ($1, $2, $3, $4, $5, 'SYNCED', $6)`,
      [`sync-${crypto.randomUUID().slice(0, 8)}`, String(idempotencyKey), String(entityType), String(entityId), String(payloadJson || "{}"), Date.now()]
    );

    res.status(201).json({ accepted: true, idempotencyKey, resolution: "SYNCED" });
  });

  router.get("/weather", (req, res) => {
    const city = String(req.query.city || "Vijayawada");
    const weatherConfigured = Boolean(process.env.OPENWEATHER_API_KEY?.trim());
    res.json({
      locationName: city,
      condition: "Coastal Squall / Rain Watch (DEMO)",
      temperatureCelsius: 29.4,
      windKmh: 38.0,
      rainfallMmHr: 18.5,
      sourceLabel: weatherConfigured ? "CONFIGURED" : "DEMO"
    });
  });

  return router;
}
