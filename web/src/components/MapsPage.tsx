import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import maplibregl from "maplibre-gl";
import {
  Compass,
  Crosshair,
  Droplets,
  Flame,
  Hospital,
  Layers,
  Mountain,
  Navigation,
  RotateCcw,
  Route,
  Search,
  ShieldCheck,
  Tent,
  X,
  AlertTriangle
} from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { useTheme } from "../context/ThemeContext";
import { TRANSLATIONS } from "../i18n/translations";
import type { HubType, ReliefHub } from "../types/resq";
import { distanceMeters, formatDistance } from "../utils/resqLogic";

type EmergencyFilterGroup = "ALL" | "SHELTERS" | "HOSPITALS" | "HIGH_GROUND" | "WATER_FOOD" | "POLICE_FIRE";

const EMERGENCY_CATEGORIES: Array<{
  id: EmergencyFilterGroup;
  label: string;
  types: HubType[] | null;
  icon: React.ComponentType<{ className?: string }>;
}> = [
  { id: "ALL", label: "All Critical", types: null, icon: Layers },
  { id: "SHELTERS", label: "Shelters & Camps", types: ["SAFE_SHELTER", "RELIEF_CAMP"], icon: Tent },
  { id: "HOSPITALS", label: "Hospitals & Trauma", types: ["MEDICAL_CENTER"], icon: Hospital },
  { id: "HIGH_GROUND", label: "High-Ground & Evac", types: ["HIGH_GROUND"], icon: Mountain },
  { id: "WATER_FOOD", label: "Water & Food", types: ["WATER_POINT", "FOOD_CENTER"], icon: Droplets },
  { id: "POLICE_FIRE", label: "Police, Fire & Rescue", types: ["RESCUE_COORDINATION", "GOVERNMENT_CENTER"], icon: Flame }
];

function colorForHubType(type: HubType): string {
  switch (type) {
    case "MEDICAL_CENTER":
      return "#F43F5E";
    case "SAFE_SHELTER":
    case "RELIEF_CAMP":
      return "#8B5CF6";
    case "HIGH_GROUND":
      return "#10B981";
    case "WATER_POINT":
    case "FOOD_CENTER":
      return "#0EA5E9";
    case "RESCUE_COORDINATION":
    case "GOVERNMENT_CENTER":
      return "#F59E0B";
  }
}

function badgeForHubType(type: HubType): string {
  switch (type) {
    case "MEDICAL_CENTER":
      return "MED";
    case "SAFE_SHELTER":
    case "RELIEF_CAMP":
      return "CAMP";
    case "HIGH_GROUND":
      return "HIGH";
    case "WATER_POINT":
      return "H2O";
    case "FOOD_CENTER":
      return "FOOD";
    case "RESCUE_COORDINATION":
    case "GOVERNMENT_CENTER":
      return "RESQ";
  }
}

interface ActiveRouteInfo {
  hubId: string;
  hubName: string;
  distanceMeters: number;
  durationSeconds: number;
  stepsSummary: string[];
  originLabel: string;
}

const DEFAULT_CITY_ORIGIN = { lat: 16.5062, lon: 80.648, label: "Vijayawada Central Anchor" };

const OSM_FALLBACK_STYLE: maplibregl.StyleSpecification = {
  version: 8,
  sources: {
    osm: {
      type: "raster",
      tiles: ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
      tileSize: 256,
      attribution: "© OpenStreetMap contributors"
    }
  },
  layers: [{ id: "osm-tiles", type: "raster", source: "osm" }]
};

function matchesCategory(hub: ReliefHub, catId: EmergencyFilterGroup): boolean {
  const group = EMERGENCY_CATEGORIES.find((c) => c.id === catId);
  return !group?.types || group.types.includes(hub.type);
}

export function MapsPage({ onOpenCompass }: { onOpenCompass: () => void }) {
  const { hubs, gps, refreshGps, isOnline, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const { theme } = useTheme();

  const [category, setCategory] = useState<EmergencyFilterGroup>("ALL");
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedHub, setSelectedHub] = useState<ReliefHub | null>(hubs[0] || null);
  const [is3dTilt, setIs3dTilt] = useState(true);
  const [mapReadyTick, setMapReadyTick] = useState(0);
  const [mapStatus, setMapStatus] = useState("Connecting to online vector map...");
  const [routeLoading, setRouteLoading] = useState(false);
  const [activeRoute, setActiveRoute] = useState<ActiveRouteInfo | null>(null);
  const [routeError, setRouteError] = useState<string | null>(null);

  const mapContainerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const markersRef = useRef<maplibregl.Marker[]>([]);
  const userMarkerRef = useRef<maplibregl.Marker | null>(null);
  const fallbackAppliedRef = useRef(false);

  const filteredHubs = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return hubs.filter((h) => {
      const matchType = matchesCategory(h, category);
      const matchSearch =
        !q ||
        h.name.toLowerCase().includes(q) ||
        h.typeLabel.toLowerCase().includes(q) ||
        h.address.toLowerCase().includes(q);
      return matchType && matchSearch;
    });
  }, [hubs, category, searchQuery]);

  const categoryCounts = useMemo(() => {
    const counts: Record<EmergencyFilterGroup, number> = {
      ALL: hubs.length,
      SHELTERS: 0,
      HOSPITALS: 0,
      HIGH_GROUND: 0,
      WATER_FOOD: 0,
      POLICE_FIRE: 0
    };
    for (const h of hubs) {
      for (const cat of EMERGENCY_CATEGORIES) {
        if (cat.id !== "ALL" && cat.types?.includes(h.type)) {
          counts[cat.id] += 1;
        }
      }
    }
    return counts;
  }, [hubs]);

  const styleUrl =
    theme === "dark"
      ? "https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json"
      : "https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json";

  const frameHubsOnMap = useCallback(
    (targetHubs: ReliefHub[], tilt: boolean) => {
      const map = mapRef.current;
      if (!map || targetHubs.length === 0) return;
      if (targetHubs.length === 1) {
        map.flyTo({
          center: [targetHubs[0].longitude, targetHubs[0].latitude],
          zoom: 13.8,
          pitch: tilt ? 44 : 0,
          duration: 750
        });
        return;
      }
      const bounds = targetHubs.reduce(
        (b, h) => b.extend([h.longitude, h.latitude]),
        new maplibregl.LngLatBounds(
          [targetHubs[0].longitude, targetHubs[0].latitude],
          [targetHubs[0].longitude, targetHubs[0].latitude]
        )
      );
      map.fitBounds(bounds, { padding: 64, maxZoom: 13.6, duration: 750, pitch: tilt ? 40 : 0 });
    },
    []
  );

  const clearRoute = useCallback(() => {
    const map = mapRef.current;
    if (map) {
      if (map.getLayer("resq-route-line")) map.removeLayer("resq-route-line");
      if (map.getLayer("resq-route-casing")) map.removeLayer("resq-route-casing");
      if (map.getSource("resq-route-source")) map.removeSource("resq-route-source");
    }
    setActiveRoute(null);
    setRouteError(null);
  }, []);

  const handleSelectCategory = (nextCat: EmergencyFilterGroup) => {
    // Clear previous search query & route errors cleanly when switching categories or resetting to ALL
    setCategory(nextCat);
    setSearchQuery("");
    setRouteError(null);

    const nextHubs = hubs.filter((h) => matchesCategory(h, nextCat));
    if (selectedHub && !nextHubs.some((h) => h.id === selectedHub.id)) {
      setSelectedHub(nextHubs[0] || null);
    }
    if (activeRoute && !nextHubs.some((h) => h.id === activeRoute.hubId)) {
      clearRoute();
    }
    frameHubsOnMap(nextHubs, is3dTilt);
  };

  useEffect(() => {
    refreshGps();
  }, []);

  // Initialize sleek Apple/Google-inspired MapLibre GL online map
  useEffect(() => {
    if (!mapContainerRef.current) return;
    fallbackAppliedRef.current = false;

    const map = new maplibregl.Map({
      container: mapContainerRef.current,
      style: styleUrl,
      center: [80.635, 16.492],
      zoom: 12.0,
      pitch: is3dTilt ? 42 : 0,
      bearing: is3dTilt ? -12 : 0,
      attributionControl: false
    });

    map.addControl(new maplibregl.NavigationControl({ visualizePitch: true }), "top-right");
    map.addControl(new maplibregl.AttributionControl({ compact: true }), "bottom-left");

    map.on("load", () => {
      setMapStatus(isOnline ? "Online HD Vector Map Ready" : "Internet connection needed for live tiles");
      const layers = map.getStyle().layers || [];
      for (const layer of layers) {
        if (layer.id.toLowerCase().includes("poi") && !layer.id.toLowerCase().includes("hospital")) {
          try {
            map.setLayoutProperty(layer.id, "visibility", "none");
          } catch {
            // Ignore non-toggleable layers
          }
        }
      }
      setMapReadyTick((t) => t + 1);
    });

    map.on("error", () => {
      if (!fallbackAppliedRef.current && isOnline) {
        fallbackAppliedRef.current = true;
        setMapStatus("Switched to OpenStreetMap Online Tiles");
        map.setStyle(OSM_FALLBACK_STYLE);
      } else if (!isOnline) {
        setMapStatus("Offline — Connect to internet for live map & routing");
      }
    });

    mapRef.current = map;
    setMapReadyTick((t) => t + 1);

    return () => {
      markersRef.current.forEach((m) => m.remove());
      markersRef.current = [];
      userMarkerRef.current?.remove();
      userMarkerRef.current = null;
      map.remove();
      mapRef.current = null;
    };
  }, [styleUrl, isOnline]);

  // Smoothly toggle 3D camera pitch/tilt
  useEffect(() => {
    mapRef.current?.easeTo({
      pitch: is3dTilt ? 42 : 0,
      bearing: is3dTilt ? -12 : 0,
      duration: 500
    });
  }, [is3dTilt]);

  // Sync filtered high-utility emergency markers onto map (keeping Marker root element transform untouched for MapLibre)
  useEffect(() => {
    const map = mapRef.current;
    if (!map) return;

    markersRef.current.forEach((m) => m.remove());
    markersRef.current = [];

    filteredHubs.forEach((hub) => {
      const accent = colorForHubType(hub.type);
      const isSelected = selectedHub?.id === hub.id;

      const wrapper = document.createElement("div");
      wrapper.style.cursor = "pointer";

      const badge = document.createElement("button");
      badge.type = "button";
      badge.title = `${hub.name} (${hub.typeLabel})`;
      badge.textContent = badgeForHubType(hub.type);
      badge.style.cssText = `
        display:flex;align-items:center;justify-content:center;
        padding:5px 10px;border-radius:9999px;
        background:${accent};color:#fff;font-size:10px;font-weight:800;
        border:2.5px solid #fff;
        box-shadow:0 8px 20px rgba(0,0,0,0.38);
        transform:scale(${isSelected ? 1.2 : 1});
        transition:transform 0.18s ease, box-shadow 0.18s ease;
        cursor:pointer;
      `;
      badge.onclick = (ev) => {
        ev.stopPropagation();
        setSelectedHub(hub);
        map.flyTo({
          center: [hub.longitude, hub.latitude],
          zoom: 14.2,
          pitch: is3dTilt ? 46 : 0,
          duration: 750
        });
      };

      wrapper.appendChild(badge);
      const marker = new maplibregl.Marker({ element: wrapper, anchor: "center" })
        .setLngLat([hub.longitude, hub.latitude])
        .addTo(map);
      markersRef.current.push(marker);
    });
  }, [filteredHubs, selectedHub, is3dTilt, mapReadyTick]);

  // Render pulsing blue dot for user's live GPS location
  useEffect(() => {
    const map = mapRef.current;
    if (!map || gps.latitude == null || gps.longitude == null) return;
    userMarkerRef.current?.remove();
    const wrapper = document.createElement("div");
    const dot = document.createElement("div");
    dot.style.cssText = `
      width:16px;height:16px;border-radius:9999px;
      background:#3B82F6;border:3px solid #fff;
      box-shadow:0 0 0 6px rgba(59,130,246,0.28);
    `;
    wrapper.appendChild(dot);
    userMarkerRef.current = new maplibregl.Marker({ element: wrapper })
      .setLngLat([gps.longitude, gps.latitude])
      .addTo(map);
  }, [gps.latitude, gps.longitude, mapReadyTick]);

  const drawRouteOnMap = (coords: Array<[number, number]>) => {
    const map = mapRef.current;
    if (!map) return;

    const geojson: GeoJSON.Feature<GeoJSON.LineString> = {
      type: "Feature",
      properties: {},
      geometry: { type: "LineString", coordinates: coords }
    };

    const existingSource = map.getSource("resq-route-source") as maplibregl.GeoJSONSource | undefined;
    if (existingSource) {
      existingSource.setData(geojson);
    } else {
      map.addSource("resq-route-source", { type: "geojson", data: geojson });
      map.addLayer({
        id: "resq-route-casing",
        type: "line",
        source: "resq-route-source",
        layout: { "line-join": "round", "line-cap": "round" },
        paint: { "line-color": "#1E3A8A", "line-width": 8, "line-opacity": 0.45 }
      });
      map.addLayer({
        id: "resq-route-line",
        type: "line",
        source: "resq-route-source",
        layout: { "line-join": "round", "line-cap": "round" },
        paint: { "line-color": "#38BDF8", "line-width": 4.5, "line-opacity": 0.95 }
      });
    }

    const bounds = coords.reduce(
      (b, c) => b.extend(c as [number, number]),
      new maplibregl.LngLatBounds(coords[0], coords[0])
    );
    map.fitBounds(bounds, { padding: 70, duration: 900, pitch: is3dTilt ? 40 : 0 });
  };

  const calculateLiveRoute = async (hub: ReliefHub) => {
    setSelectedHub(hub);
    setRouteError(null);

    if (!isOnline) {
      setRouteError("Internet connection is required for real-time road routing.");
      return;
    }

    const originLat = gps.latitude ?? DEFAULT_CITY_ORIGIN.lat;
    const originLon = gps.longitude ?? DEFAULT_CITY_ORIGIN.lon;
    const originLabel = gps.latitude != null ? "Your Live GPS" : DEFAULT_CITY_ORIGIN.label;

    setRouteLoading(true);
    try {
      const url = `https://router.project-osrm.org/route/v1/driving/${originLon},${originLat};${hub.longitude},${hub.latitude}?overview=full&geometries=geojson&steps=true`;
      const resp = await fetch(url);
      if (!resp.ok) throw new Error(`Routing HTTP ${resp.status}`);
      const data = (await resp.json()) as {
        code: string;
        routes?: Array<{
          distance: number;
          duration: number;
          geometry: { coordinates: Array<[number, number]> };
          legs?: Array<{ steps?: Array<{ name?: string; maneuver?: { type?: string; modifier?: string } }> }>;
        }>;
      };
      const best = data.routes?.[0];
      if (!best || !best.geometry?.coordinates?.length) {
        throw new Error("No drivable route returned");
      }

      drawRouteOnMap(best.geometry.coordinates);

      const stepsSummary = (best.legs?.[0]?.steps || [])
        .slice(0, 5)
        .map((s) => {
          const action = [s.maneuver?.type, s.maneuver?.modifier].filter(Boolean).join(" ");
          return s.name ? `${action || "Continue"} onto ${s.name}` : action || "Continue";
        });

      setActiveRoute({
        hubId: hub.id,
        hubName: hub.name,
        distanceMeters: best.distance,
        durationSeconds: best.duration,
        stepsSummary,
        originLabel
      });
    } catch {
      setRouteError("Could not reach live OSRM routing service right now. Showing destination pin instead.");
      mapRef.current?.flyTo({ center: [hub.longitude, hub.latitude], zoom: 14 });
    } finally {
      setRouteLoading(false);
    }
  };

  const recenterUser = () => {
    refreshGps();
    const targetLat = gps.latitude ?? DEFAULT_CITY_ORIGIN.lat;
    const targetLon = gps.longitude ?? DEFAULT_CITY_ORIGIN.lon;
    mapRef.current?.flyTo({ center: [targetLon, targetLat], zoom: 13.5, pitch: is3dTilt ? 42 : 0, duration: 800 });
  };

  return (
    <div className="space-y-5">
      {/* Apple / Google Maps Inspired Top Search + Emergency Category Bar */}
      <div className="resq-card p-3.5 sm:p-4 space-y-3 relative z-20">
        <div className="flex flex-wrap items-center gap-2.5">
          <div className="relative flex-1 min-w-[220px]">
            <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder={t.maps.searchPlaceholder}
              className="w-full pl-10 pr-9 py-2.5 rounded-full bg-slate-100/80 dark:bg-white/[0.05] border border-slate-200/80 dark:border-white/10 text-xs sm:text-sm focus:outline-none focus:border-pink-500"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={() => setSearchQuery("")}
                aria-label="Clear search"
                className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-pink-500 cursor-pointer"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>

          <button
            type="button"
            onClick={() => setIs3dTilt((v) => !v)}
            className="px-3.5 py-2.5 rounded-full bg-slate-100 dark:bg-white/[0.06] text-xs font-bold hover:border-pink-500 border border-transparent transition cursor-pointer"
          >
            {is3dTilt ? "3D Tilt" : "2D Flat"}
          </button>

          <button
            type="button"
            onClick={recenterUser}
            className="px-3.5 py-2.5 rounded-full bg-slate-100 dark:bg-white/[0.06] text-xs font-bold flex items-center gap-1.5 hover:text-pink-500 transition cursor-pointer"
          >
            <Crosshair className="w-3.5 h-3.5" /> {t.maps.locate}
          </button>

          <button
            type="button"
            onClick={onOpenCompass}
            className="px-4 py-2.5 rounded-full resq-gradient text-white text-xs font-bold flex items-center gap-1.5 shadow-md shadow-pink-500/20 cursor-pointer"
          >
            <Compass className="w-3.5 h-3.5" /> {t.maps.compass}
          </button>
        </div>

        {/* High-Utility Survival Quick Filters (Minor clutter POIs excluded) */}
        <div className="flex flex-wrap items-center gap-2">
          {EMERGENCY_CATEGORIES.map((cat) => {
            const Icon = cat.icon;
            const active = category === cat.id;
            const count = categoryCounts[cat.id];
            const localizedLabel =
              cat.id === "ALL" ? t.maps.allCritical :
              cat.id === "SHELTERS" ? t.maps.shelters :
              cat.id === "HOSPITALS" ? t.maps.hospitals :
              cat.id === "HIGH_GROUND" ? t.maps.highGround :
              cat.id === "WATER_FOOD" ? t.maps.waterFood : t.maps.policeFire;
            return (
              <button
                key={cat.id}
                type="button"
                aria-pressed={active}
                onClick={() => handleSelectCategory(cat.id)}
                className={`px-3.5 py-1.5 rounded-full text-xs font-bold flex items-center gap-1.5 transition cursor-pointer select-none ${
                  active
                    ? "resq-gradient text-white shadow-md shadow-pink-500/20"
                    : "bg-slate-100/80 dark:bg-white/[0.05] text-slate-600 dark:text-slate-300 hover:bg-slate-200/80 dark:hover:bg-white/10"
                }`}
              >
                <Icon className="w-3.5 h-3.5" />
                <span>{localizedLabel}</span>
                <span className={`px-1.5 py-0.2 rounded-full text-[10px] ${active ? "bg-white/20 text-white" : "bg-slate-200/80 dark:bg-white/10"}`}>
                  {count}
                </span>
              </button>
            );
          })}

          {(category !== "ALL" || searchQuery) && (
            <button
              type="button"
              onClick={() => handleSelectCategory("ALL")}
              className="px-3 py-1.5 rounded-full text-xs font-semibold text-pink-500 hover:bg-pink-500/10 flex items-center gap-1 transition cursor-pointer"
            >
              <RotateCcw className="w-3 h-3" /> {t.maps.reset}
            </button>
          )}
        </div>
      </div>

      {/* Main Map Viewport + Floating Apple-Style Route Card */}
      <div className="resq-card overflow-hidden p-0 relative z-10">
        <div className="relative h-[420px] sm:h-[480px] w-full bg-slate-200 dark:bg-[#0D0E14]">
          <div ref={mapContainerRef} className="w-full h-full" />

          {/* Floating Map Status + Active Marker Count Pill */}
          <div className="pointer-events-none absolute top-3 left-3 bg-white/85 dark:bg-[#0A0B10]/85 backdrop-blur-xl border border-slate-200/70 dark:border-white/10 rounded-2xl px-3.5 py-2 text-xs shadow-lg max-w-xs">
            <div className="font-bold text-indigo-600 dark:text-sky-400 flex items-center gap-1.5">
              <ShieldCheck className="w-3.5 h-3.5 text-emerald-500" />
              <span>{mapStatus}</span>
            </div>
            <div className="text-[11px] text-slate-500 dark:text-slate-400 mt-0.5">
              Showing {filteredHubs.length} of {hubs.length} critical markers •{" "}
              {gps.latitude != null ? "Live GPS" : "City Anchor"}
            </div>
          </div>

          {/* Floating Active Route ETA Card */}
          {activeRoute && (
            <div className="animate-modal-pop absolute bottom-4 left-4 right-4 sm:right-auto sm:w-96 bg-white/95 dark:bg-[#0B0C12]/95 backdrop-blur-2xl border border-slate-200 dark:border-white/15 rounded-3xl p-4 shadow-2xl space-y-2.5">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <div className="text-[11px] font-bold uppercase tracking-wider text-sky-500 flex items-center gap-1">
                    <Route className="w-3.5 h-3.5" /> Live Road Route ({activeRoute.originLabel})
                  </div>
                  <div className="font-extrabold text-sm mt-0.5">{activeRoute.hubName}</div>
                </div>
                <button
                  type="button"
                  onClick={clearRoute}
                  className="p-1.5 rounded-full hover:bg-slate-200/70 dark:hover:bg-white/10 cursor-pointer"
                >
                  <X className="w-4 h-4" />
                </button>
              </div>
              <div className="flex items-center gap-4 text-xs">
                <span className="font-extrabold text-lg text-emerald-500">
                  {Math.max(1, Math.round(activeRoute.durationSeconds / 60))} min
                </span>
                <span className="font-bold text-slate-600 dark:text-slate-300">
                  {formatDistance(activeRoute.distanceMeters)}
                </span>
              </div>
              {activeRoute.stepsSummary.length > 0 && (
                <div className="text-[11px] text-slate-500 dark:text-slate-400 space-y-0.5 pt-1 border-t border-slate-200/70 dark:border-white/[0.08]">
                  {activeRoute.stepsSummary.map((st, idx) => (
                    <div key={idx} className="truncate">• {st}</div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      {routeError && (
        <div className="resq-card p-3.5 border-amber-500/30 bg-amber-500/10 text-xs text-amber-600 dark:text-amber-400 flex items-center gap-2">
          <AlertTriangle className="w-4 h-4 shrink-0" />
          <span>{routeError}</span>
        </div>
      )}

      {/* Critical Emergency Locations List */}
      <div className="grid md:grid-cols-2 gap-4">
        {filteredHubs.map((hub) => {
          const originLat = gps.latitude ?? DEFAULT_CITY_ORIGIN.lat;
          const originLon = gps.longitude ?? DEFAULT_CITY_ORIGIN.lon;
          const straightDist = formatDistance(distanceMeters(originLat, originLon, hub.latitude, hub.longitude));
          const isSelected = selectedHub?.id === hub.id;
          const accent = colorForHubType(hub.type);

          return (
            <div
              key={hub.id}
              onClick={() => {
                setSelectedHub(hub);
                mapRef.current?.flyTo({
                  center: [hub.longitude, hub.latitude],
                  zoom: 14.2,
                  pitch: is3dTilt ? 46 : 0,
                  duration: 750
                });
              }}
              className={`resq-card-interactive p-5 space-y-2.5 ${isSelected ? "ring-2 ring-pink-500/50" : ""}`}
            >
              <div className="flex items-start justify-between gap-2">
                <div className="flex items-start gap-2.5">
                  <span
                    className="mt-0.5 px-2 py-0.5 rounded-full text-[10px] font-extrabold text-white shrink-0"
                    style={{ backgroundColor: accent }}
                  >
                    {badgeForHubType(hub.type)}
                  </span>
                  <div>
                    <div className="font-bold text-sm">{hub.name}</div>
                    <div className="text-xs font-semibold text-indigo-500 dark:text-indigo-300">{hub.typeLabel}</div>
                  </div>
                </div>
                <span className="text-[11px] font-bold text-slate-500 dark:text-slate-400 shrink-0">{straightDist}</span>
              </div>

              <p className="text-xs text-slate-500 dark:text-slate-400">{hub.address}</p>
              <p className="text-xs text-slate-600 dark:text-slate-300">
                Supplies: Food {hub.foodPackets} • Water {hub.waterLiters}L • Med {hub.medicalKits} • Cap {hub.capacityOccupied}/{hub.capacityTotal}
              </p>

              <div className="pt-2 border-t border-slate-200/70 dark:border-white/[0.07] flex items-center justify-between gap-2">
                <span className="text-[11px] text-emerald-500 font-semibold">
                  {hub.verified ? "Verified Emergency Hub" : "Unverified Staging Point"}
                </span>
                <button
                  type="button"
                  disabled={routeLoading}
                  onClick={(e) => {
                    e.stopPropagation();
                    calculateLiveRoute(hub);
                  }}
                  className="px-3.5 py-1.5 rounded-full resq-gradient text-white text-xs font-bold flex items-center gap-1.5 shadow-sm hover:opacity-95 active:scale-95 transition cursor-pointer disabled:opacity-60"
                >
                  <Navigation className="w-3.5 h-3.5" />
                  <span>{routeLoading && isSelected ? t.maps.routing : t.maps.directions}</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
