-- ============================================================================
-- RESQ AI — Supabase PostgreSQL Schema & Seed Data
-- Run this script inside Supabase Dashboard -> SQL Editor -> New Query
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS public.roles (
  code TEXT PRIMARY KEY,
  display_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.users (
  id TEXT PRIMARY KEY,
  full_name TEXT NOT NULL,
  email TEXT NOT NULL UNIQUE,
  phone TEXT NOT NULL DEFAULT '',
  password_hash TEXT NOT NULL,
  role_code TEXT NOT NULL REFERENCES public.roles(code),
  district TEXT NOT NULL DEFAULT 'Vijayawada',
  is_demo BOOLEAN NOT NULL DEFAULT FALSE,
  created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.emergency_reports (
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

CREATE TABLE IF NOT EXISTS public.relief_centers (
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

CREATE TABLE IF NOT EXISTS public.suppliers (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  contact_phone TEXT NOT NULL,
  city TEXT NOT NULL,
  verified BOOLEAN NOT NULL DEFAULT TRUE,
  is_demo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS public.inventory (
  id TEXT PRIMARY KEY,
  hub_id TEXT NOT NULL REFERENCES public.relief_centers(id) ON DELETE CASCADE,
  supplier_id TEXT NOT NULL REFERENCES public.suppliers(id) ON DELETE CASCADE,
  category TEXT NOT NULL,
  quantity_available INTEGER NOT NULL DEFAULT 0,
  reorder_threshold INTEGER NOT NULL DEFAULT 0,
  updated_at BIGINT NOT NULL,
  is_demo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS public.supply_requests (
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

CREATE TABLE IF NOT EXISTS public.deliveries (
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

CREATE TABLE IF NOT EXISTS public.volunteers (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  district TEXT NOT NULL,
  skills TEXT NOT NULL,
  status TEXT NOT NULL,
  updated_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.notifications (
  id TEXT PRIMARY KEY,
  user_id TEXT,
  title TEXT NOT NULL,
  body TEXT NOT NULL,
  severity TEXT NOT NULL,
  created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.saved_locations (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  label TEXT NOT NULL,
  latitude DOUBLE PRECISION NOT NULL,
  longitude DOUBLE PRECISION NOT NULL,
  notes TEXT NOT NULL DEFAULT '',
  saved_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.educational_resources (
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

CREATE TABLE IF NOT EXISTS public.hostel_safety_maps (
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

CREATE TABLE IF NOT EXISTS public.agent_activity (
  id TEXT PRIMARY KEY,
  agent_type TEXT NOT NULL,
  action TEXT NOT NULL,
  outcome TEXT NOT NULL,
  mode_label TEXT NOT NULL,
  timestamp_ms BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.offline_sync_records (
  id TEXT PRIMARY KEY,
  idempotency_key TEXT NOT NULL UNIQUE,
  entity_type TEXT NOT NULL,
  entity_id TEXT NOT NULL,
  payload_json TEXT NOT NULL,
  resolution TEXT NOT NULL,
  synced_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.sos_alerts (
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

-- Indexes for fast query performance
CREATE INDEX IF NOT EXISTS idx_supply_requests_status ON public.supply_requests(status);
CREATE INDEX IF NOT EXISTS idx_sos_alerts_created ON public.sos_alerts(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_inventory_category ON public.inventory(category);

-- ============================================================================
-- Row Level Security (RLS) Policies
-- Backend uses DATABASE_URL / service_role safely on server;
-- Public/Anon client (if enabled) can read hubs/maps and insert idempotent SOS/sync safely.
-- ============================================================================
ALTER TABLE public.relief_centers ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.hostel_safety_maps ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.sos_alerts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.offline_sync_records ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public read relief centers" ON public.relief_centers;
CREATE POLICY "Public read relief centers" ON public.relief_centers
  FOR SELECT USING (true);

DROP POLICY IF EXISTS "Public read hostel safety maps" ON public.hostel_safety_maps;
CREATE POLICY "Public read hostel safety maps" ON public.hostel_safety_maps
  FOR SELECT USING (true);

DROP POLICY IF EXISTS "Insert SOS alerts via anon key" ON public.sos_alerts;
CREATE POLICY "Insert SOS alerts via anon key" ON public.sos_alerts
  FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "Insert offline sync records via anon key" ON public.offline_sync_records;
CREATE POLICY "Insert offline sync records via anon key" ON public.offline_sync_records
  FOR INSERT WITH CHECK (true);

-- Explicit Data API role grants so publishable/anon key works cleanly with RLS
GRANT USAGE ON SCHEMA public TO anon, authenticated;
GRANT SELECT ON public.relief_centers, public.hostel_safety_maps TO anon, authenticated;
GRANT INSERT ON public.sos_alerts, public.offline_sync_records TO anon, authenticated;

-- ============================================================================
-- Seed Reference Roles & Demo Relief Centers
-- ============================================================================
INSERT INTO public.roles (code, display_name) VALUES
  ('CITIZEN', 'Citizen'),
  ('VOLUNTEER', 'Volunteer'),
  ('SUPPLIER', 'Supplier'),
  ('RELIEF_ADMIN', 'Relief Center Administrator'),
  ('SUPER_ADMIN', 'Super Administrator')
ON CONFLICT (code) DO NOTHING;

INSERT INTO public.relief_centers (
  id, name, hub_type, latitude, longitude, address,
  food_packets, water_liters, medical_kits, capacity_total, capacity_occupied,
  verified, updated_at, is_demo
) VALUES
  ('hub-food-1', 'Central Food Distribution Hub (DEMO)', 'FOOD_CENTER', 16.5062, 80.6480, 'Benz Circle Relief Yard, Vijayawada', 1850, 4200, 95, 500, 210, TRUE, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE),
  ('hub-water-1', 'Krishna Bank Water Supply Point (DEMO)', 'WATER_POINT', 16.5125, 80.6180, 'Prakasam Barrage East Tanker Bay', 320, 14500, 40, 300, 85, TRUE, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE),
  ('hub-med-1', 'GGH Medical Emergency Center (DEMO)', 'MEDICAL_CENTER', 16.5170, 80.6305, 'Government General Hospital Trauma Wing', 250, 2800, 440, 400, 265, TRUE, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE),
  ('hub-camp-1', 'Indira Stadium Relief Camp (DEMO)', 'RELIEF_CAMP', 16.5015, 80.6402, 'MG Road Stadium Complex', 920, 6000, 130, 1200, 740, TRUE, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.suppliers (id, name, contact_phone, city, verified, is_demo) VALUES
  ('demo-supplier', 'Kiran Logistics (DEMO)', '+91-90000-00003', 'Vijayawada', TRUE, TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.inventory (id, hub_id, supplier_id, category, quantity_available, reorder_threshold, updated_at, is_demo) VALUES
  ('inv-1', 'hub-food-1', 'demo-supplier', 'FOOD_PACKETS', 1850, 300, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE),
  ('inv-2', 'hub-water-1', 'demo-supplier', 'DRINKING_WATER', 14500, 2000, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE),
  ('inv-3', 'hub-med-1', 'demo-supplier', 'MEDICAL_KITS', 440, 100, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE),
  ('inv-5', 'hub-camp-1', 'demo-supplier', 'HYGIENE_KITS', 95, 120, (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT, TRUE)
ON CONFLICT (id) DO NOTHING;
