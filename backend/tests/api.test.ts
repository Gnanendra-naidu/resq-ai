import assert from "node:assert/strict";
import test from "node:test";
import type { AddressInfo } from "node:net";
import { createApp } from "../src/server.js";

test("RESQ AI Backend End-to-End API & RBAC Workflow (SQLite / Supabase-compatible SQL)", async () => {
  const { app, db } = await createApp(":memory:", "");
  const server = app.listen(0);
  const { port } = server.address() as AddressInfo;
  const baseUrl = `http://127.0.0.1:${port}/api`;

  try {
    // 1. Health check
    const healthRes = await fetch(`${baseUrl}/health`);
    assert.equal(healthRes.status, 200);
    const health = (await healthRes.json()) as {
      status: string;
      aiConfigured: boolean;
      supabaseConfigured: boolean;
      database: string;
    };
    assert.equal(health.status, "ok");
    assert.equal(health.database, "sqlite");
    assert.equal(typeof health.aiConfigured, "boolean");
    assert.equal(typeof health.supabaseConfigured, "boolean");

    // 2. Register new Citizen (role escalation attempt to SUPER_ADMIN must be downgraded to CITIZEN)
    const regRes = await fetch(`${baseUrl}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        fullName: "Test Citizen",
        email: "test.citizen@example.com",
        password: "Password#123",
        phone: "9999999999",
        roleCode: "SUPER_ADMIN",
        district: "Vijayawada"
      })
    });
    assert.equal(regRes.status, 201);
    const regBody = (await regRes.json()) as { token: string; user: { roleCode: string } };
    assert.equal(regBody.user.roleCode, "CITIZEN");

    // 3. Citizen creates a supply request
    const reqRes = await fetch(`${baseUrl}/requests`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${regBody.token}`
      },
      body: JSON.stringify({
        targetHubId: "hub-camp-1",
        category: "FOOD_PACKETS",
        quantityRequested: 50,
        urgency: "HIGH",
        notes: "Urgent evening packs"
      })
    });
    assert.equal(reqRes.status, 201);
    const reqData = (await reqRes.json()) as { id: string; status: string };
    assert.equal(reqData.status, "AWAITING_ADMIN_APPROVAL");

    // 4. Citizen cannot approve their own dispatch (RBAC enforcement -> 403)
    const forbidRes = await fetch(`${baseUrl}/requests/${reqData.id}/approve`, {
      method: "POST",
      headers: { Authorization: `Bearer ${regBody.token}` }
    });
    assert.equal(forbidRes.status, 403);

    // 5. Demo Relief Admin logs in and approves dispatch -> inventory decremented & delivery created
    const adminLogin = await fetch(`${baseUrl}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email: "admin@demo.resq.ai", password: "ResqDemo#2026" })
    });
    assert.equal(adminLogin.status, 200);
    const adminAuth = (await adminLogin.json()) as { token: string; user: { roleCode: string } };
    assert.equal(adminAuth.user.roleCode, "RELIEF_ADMIN");

    const approveRes = await fetch(`${baseUrl}/requests/${reqData.id}/approve`, {
      method: "POST",
      headers: { Authorization: `Bearer ${adminAuth.token}` }
    });
    assert.equal(approveRes.status, 200);
    const approveData = (await approveRes.json()) as { approved: boolean; deliveryId: string };
    assert.equal(approveData.approved, true);

    // 6. Idempotent SOS submission & offline sync deduplication
    const sosRes1 = await fetch(`${baseUrl}/sos`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${regBody.token}`
      },
      body: JSON.stringify({
        id: "sos-test-1",
        category: "FLOOD",
        message: "Water rising near ground floor",
        latitude: 16.51,
        longitude: 80.64,
        accuracyMeters: 12,
        idempotencyKey: "sos-sos-test-1"
      })
    });
    assert.equal(sosRes1.status, 201);

    const sosRes2 = await fetch(`${baseUrl}/sos`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${regBody.token}`
      },
      body: JSON.stringify({
        id: "sos-test-1",
        category: "FLOOD",
        message: "Water rising near ground floor",
        idempotencyKey: "sos-sos-test-1"
      })
    });
    assert.equal(sosRes2.status, 200);

    // 7. Assistant multi-topic fallback & setupHint when API keys are unset
    const assistRes = await fetch(`${baseUrl}/assistant/query`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${regBody.token}`
      },
      body: JSON.stringify({ question: "There is fire smoke in corridor", language: "en" })
    });
    assert.equal(assistRes.status, 200);
    const assist = (await assistRes.json()) as { aiConnected: boolean; missingApiKey: boolean; setupHint: string; answer: string };
    assert.equal(assist.aiConnected, false);
    assert.equal(assist.missingApiKey, true);
    assert.ok(assist.setupHint.includes("GEMINI_API_KEY"));
    assert.ok(assist.answer.includes("112"));

    const hiRes = await fetch(`${baseUrl}/assistant/query`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${regBody.token}`
      },
      body: JSON.stringify({ question: "hi", language: "en" })
    });
    const hiBody = (await hiRes.json()) as { answer: string };
    assert.ok(hiBody.answer.includes("RESQ ASSIST"));
    assert.notEqual(hiBody.answer, assist.answer);

    const meshRes = await fetch(`${baseUrl}/assistant/query`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${regBody.token}`
      },
      body: JSON.stringify({ question: "how does mesh work?", language: "en" })
    });
    const meshBody = (await meshRes.json()) as { answer: string };
    assert.ok(meshBody.answer.includes("peer-to-peer"));
    assert.notEqual(meshBody.answer, hiBody.answer);
  } finally {
    server.close();
    await db.close();
  }
});
