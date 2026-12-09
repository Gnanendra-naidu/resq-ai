import { hashPassword } from "../security/auth.js";
import { type DbAdapter, PostgresDbAdapter, SqliteDbAdapter } from "./adapter.js";

export async function createDatabase(
  sqlitePath = process.env.SQLITE_PATH || "./resq_backend.db",
  databaseUrl = process.env.DATABASE_URL?.trim() || ""
): Promise<DbAdapter> {
  const db: DbAdapter = databaseUrl
    ? new PostgresDbAdapter(databaseUrl)
    : new SqliteDbAdapter(sqlitePath);

  await db.exec(`
    CREATE TABLE IF NOT EXISTS roles (
      code TEXT PRIMARY KEY,
      display_name TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS users (
      id TEXT PRIMARY KEY,
      full_name TEXT NOT NULL,
      email TEXT NOT NULL UNIQUE,
      phone TEXT NOT NULL DEFAULT '',
      password_hash TEXT NOT NULL,
      role_code TEXT NOT NULL REFERENCES roles(code),
      district TEXT NOT NULL DEFAULT 'Vijayawada',
      is_demo BOOLEAN NOT NULL DEFAULT FALSE,
      created_at BIGINT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS emergency_reports (
      id TEXT PRIMARY KEY,
      title TEXT NOT NULL,
      category TEXT NOT NULL,
      severity TEXT NOT NULL,
      district TEXT NOT NULL,
      latitude DOUBLE PRECISION NOT NULL,
      longitude DOUBLE PRECISION NOT NULL,
      affected_count INTEGER NOT NULL DEFAULT 0,
      status TEXT NOT NULL,
      reported_at BIGINT NOT NULL,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS relief_centers (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      hub_type TEXT NOT NULL,
      latitude DOUBLE PRECISION NOT NULL,
      longitude DOUBLE PRECISION NOT NULL,
      address TEXT NOT NULL,
      food_packets INTEGER NOT NULL DEFAULT 0,
      water_liters INTEGER NOT NULL DEFAULT 0,
      medical_kits INTEGER NOT NULL DEFAULT 0,
      capacity_total INTEGER NOT NULL DEFAULT 0,
      capacity_occupied INTEGER NOT NULL DEFAULT 0,
      verified BOOLEAN NOT NULL DEFAULT TRUE,
      updated_at BIGINT NOT NULL,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS suppliers (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      contact_phone TEXT NOT NULL,
      city TEXT NOT NULL,
      verified BOOLEAN NOT NULL DEFAULT TRUE,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS inventory (
      id TEXT PRIMARY KEY,
      hub_id TEXT NOT NULL REFERENCES relief_centers(id),
      supplier_id TEXT NOT NULL REFERENCES suppliers(id),
      category TEXT NOT NULL,
      quantity_available INTEGER NOT NULL DEFAULT 0,
      reorder_threshold INTEGER NOT NULL DEFAULT 0,
      updated_at BIGINT NOT NULL,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS supply_requests (
      id TEXT PRIMARY KEY,
      requester_id TEXT NOT NULL,
      requester_name TEXT NOT NULL,
      target_hub_id TEXT NOT NULL,
      category TEXT NOT NULL,
      quantity_requested INTEGER NOT NULL,
      urgency TEXT NOT NULL,
      notes TEXT NOT NULL DEFAULT '',
      status TEXT NOT NULL,
      assigned_agent_note TEXT NOT NULL DEFAULT '',
      candidate_route_summary TEXT NOT NULL DEFAULT '',
      approved_by TEXT,
      created_at BIGINT NOT NULL,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS deliveries (
      id TEXT PRIMARY KEY,
      request_id TEXT NOT NULL,
      from_hub_name TEXT NOT NULL,
      to_location_name TEXT NOT NULL,
      category TEXT NOT NULL,
      quantity INTEGER NOT NULL,
      route_summary TEXT NOT NULL,
      status TEXT NOT NULL,
      approved_by_admin TEXT NOT NULL,
      created_at BIGINT NOT NULL,
      updated_at BIGINT NOT NULL,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS volunteers (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      district TEXT NOT NULL,
      skills TEXT NOT NULL,
      status TEXT NOT NULL,
      updated_at BIGINT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS notifications (
      id TEXT PRIMARY KEY,
      user_id TEXT,
      title TEXT NOT NULL,
      body TEXT NOT NULL,
      severity TEXT NOT NULL,
      created_at BIGINT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS saved_locations (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      label TEXT NOT NULL,
      latitude DOUBLE PRECISION NOT NULL,
      longitude DOUBLE PRECISION NOT NULL,
      notes TEXT NOT NULL DEFAULT '',
      saved_at BIGINT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS educational_resources (
      id TEXT PRIMARY KEY,
      category TEXT NOT NULL,
      media_type TEXT NOT NULL,
      title TEXT NOT NULL,
      description TEXT NOT NULL,
      source TEXT NOT NULL,
      language_code TEXT NOT NULL,
      duration_or_size TEXT NOT NULL,
      verification_date TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS hostel_safety_maps (
      id TEXT PRIMARY KEY,
      building_name TEXT NOT NULL,
      floor_label TEXT NOT NULL,
      emergency_exits TEXT NOT NULL,
      assembly_point TEXT NOT NULL,
      medical_room_location TEXT NOT NULL,
      fire_equipment_locations TEXT NOT NULL,
      verified_by_admin TEXT NOT NULL,
      updated_at BIGINT NOT NULL,
      is_demo BOOLEAN NOT NULL DEFAULT TRUE
    );

    CREATE TABLE IF NOT EXISTS agent_activity (
      id TEXT PRIMARY KEY,
      agent_type TEXT NOT NULL,
      action TEXT NOT NULL,
      outcome TEXT NOT NULL,
      mode_label TEXT NOT NULL,
      timestamp_ms BIGINT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS offline_sync_records (
      id TEXT PRIMARY KEY,
      idempotency_key TEXT NOT NULL UNIQUE,
      entity_type TEXT NOT NULL,
      entity_id TEXT NOT NULL,
      payload_json TEXT NOT NULL,
      resolution TEXT NOT NULL,
      synced_at BIGINT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS sos_alerts (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      category TEXT NOT NULL,
      message TEXT NOT NULL,
      latitude DOUBLE PRECISION,
      longitude DOUBLE PRECISION,
      accuracy_meters REAL,
      status TEXT NOT NULL,
      idempotency_key TEXT NOT NULL UNIQUE,
      created_at BIGINT NOT NULL,
      confirmed_at BIGINT NOT NULL
    );
  `);

  await seedInitialData(db);
  return db;
}

async function seedInitialData(db: DbAdapter): Promise<void> {
  const roles = [
    ["CITIZEN", "Citizen"],
    ["VOLUNTEER", "Volunteer"],
    ["SUPPLIER", "Supplier"],
    ["RELIEF_ADMIN", "Relief Center Administrator"],
    ["SUPER_ADMIN", "Super Administrator"]
  ];
  for (const [code, name] of roles) {
    await db.execute(
      "INSERT INTO roles (code, display_name) VALUES ($1, $2) ON CONFLICT (code) DO NOTHING",
      [code, name]
    );
  }

  const userRow = await db.queryOne<{ c: number | string }>("SELECT COUNT(*) AS c FROM users");
  if (Number(userRow?.c ?? 0) === 0) {
    const now = Date.now();
    const demoHash = hashPassword("ResqDemo#2026");
    const demoUsers = [
      ["demo-citizen", "Aarav Reddy (DEMO)", "citizen@demo.resq.ai", "+91-90000-00001", demoHash, "CITIZEN", "Vijayawada"],
      ["demo-volunteer", "Priya Sharma (DEMO)", "volunteer@demo.resq.ai", "+91-90000-00002", demoHash, "VOLUNTEER", "Guntur"],
      ["demo-supplier", "Kiran Logistics (DEMO)", "supplier@demo.resq.ai", "+91-90000-00003", demoHash, "SUPPLIER", "Vijayawada"],
      ["demo-admin", "Dr. Meena Rao (DEMO)", "admin@demo.resq.ai", "+91-90000-00004", demoHash, "RELIEF_ADMIN", "Vijayawada"],
      ["demo-superadmin", "Command HQ (DEMO)", "superadmin@demo.resq.ai", "+91-90000-00005", demoHash, "SUPER_ADMIN", "State Control"]
    ];
    for (const [id, fullName, email, phone, hash, roleCode, district] of demoUsers) {
      await db.execute(
        `INSERT INTO users (id, full_name, email, phone, password_hash, role_code, district, is_demo, created_at)
         VALUES ($1, $2, $3, $4, $5, $6, $7, TRUE, $8) ON CONFLICT (id) DO NOTHING`,
        [id, fullName, email, phone, hash, roleCode, district, now]
      );
    }
  }

  const hubRow = await db.queryOne<{ c: number | string }>("SELECT COUNT(*) AS c FROM relief_centers");
  if (Number(hubRow?.c ?? 0) === 0) {
    const now = Date.now();
    const hubs = [
      ["hub-food-1", "Central Food Distribution Hub (DEMO)", "FOOD_CENTER", 16.5062, 80.648, "Benz Circle Relief Yard, Vijayawada", 1850, 4200, 95, 500, 210],
      ["hub-water-1", "Krishna Bank Water Supply Point (DEMO)", "WATER_POINT", 16.5125, 80.618, "Prakasam Barrage East Tanker Bay", 320, 14500, 40, 300, 85],
      ["hub-med-1", "GGH Medical Emergency Center (DEMO)", "MEDICAL_CENTER", 16.517, 80.6305, "Government General Hospital Trauma Wing", 250, 2800, 440, 400, 265],
      ["hub-camp-1", "Indira Stadium Relief Camp (DEMO)", "RELIEF_CAMP", 16.5015, 80.6402, "MG Road Stadium Complex", 920, 6000, 130, 1200, 740]
    ];
    for (const h of hubs) {
      await db.execute(
        `INSERT INTO relief_centers (id, name, hub_type, latitude, longitude, address, food_packets, water_liters, medical_kits, capacity_total, capacity_occupied, verified, updated_at, is_demo)
         VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, TRUE, $12, TRUE) ON CONFLICT (id) DO NOTHING`,
        [...h, now]
      );
    }

    await db.execute(
      `INSERT INTO suppliers (id, name, contact_phone, city, verified, is_demo)
       VALUES ($1, $2, $3, $4, TRUE, TRUE) ON CONFLICT (id) DO NOTHING`,
      ["demo-supplier", "Kiran Logistics (DEMO)", "+91-90000-00003", "Vijayawada"]
    );

    const invItems = [
      ["inv-1", "hub-food-1", "demo-supplier", "FOOD_PACKETS", 1850, 300],
      ["inv-2", "hub-water-1", "demo-supplier", "DRINKING_WATER", 14500, 2000],
      ["inv-3", "hub-med-1", "demo-supplier", "MEDICAL_KITS", 440, 100],
      ["inv-5", "hub-camp-1", "demo-supplier", "HYGIENE_KITS", 95, 120]
    ];
    for (const inv of invItems) {
      await db.execute(
        `INSERT INTO inventory (id, hub_id, supplier_id, category, quantity_available, reorder_threshold, updated_at, is_demo)
         VALUES ($1, $2, $3, $4, $5, $6, $7, TRUE) ON CONFLICT (id) DO NOTHING`,
        [...inv, now]
      );
    }

    await db.execute(
      `INSERT INTO hostel_safety_maps (id, building_name, floor_label, emergency_exits, assembly_point, medical_room_location, fire_equipment_locations, verified_by_admin, updated_at, is_demo)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, TRUE) ON CONFLICT (id) DO NOTHING`,
      [
        "hmap-demo-1",
        "Hostel Block C — Demo Reference",
        "Ground & 1st Floor (DEMO)",
        "East Stairwell Exit A, West Fire Escape Stair B",
        "Central Cricket Ground — North Flagpole",
        "Ground Floor Room G-04",
        "ABC Extinguishers at Stairwell A & B",
        "Dr. Meena Rao (DEMO)",
        now
      ]
    );
  }
}
