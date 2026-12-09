import React, { useEffect, useState } from "react";
import { Compass, AlertCircle } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { TRANSLATIONS } from "../i18n/translations";
import { bearingDegrees, cardinalDirection, distanceMeters, formatDistance } from "../utils/resqLogic";

export function CompassPage() {
  const { hubs, gps, refreshGps, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [selectedHubId, setSelectedHubId] = useState(hubs[0]?.id || "");
  const [heading, setHeading] = useState<number | null>(null);
  const [sensorAvailable, setSensorAvailable] = useState<boolean>(false);

  useEffect(() => {
    refreshGps();
    const handler = (event: DeviceOrientationEvent) => {
      const webkitHeading = (event as DeviceOrientationEvent & { webkitCompassHeading?: number }).webkitCompassHeading;
      if (typeof webkitHeading === "number" && !Number.isNaN(webkitHeading)) {
        setSensorAvailable(true);
        setHeading(webkitHeading);
      } else if (typeof event.alpha === "number" && !Number.isNaN(event.alpha)) {
        setSensorAvailable(true);
        setHeading((360 - event.alpha) % 360);
      }
    };
    window.addEventListener("deviceorientation", handler);
    return () => window.removeEventListener("deviceorientation", handler);
  }, []);

  const targetHub = hubs.find((h) => h.id === selectedHubId) || hubs[0];
  const destBearing =
    gps.latitude != null && gps.longitude != null && targetHub
      ? bearingDegrees(gps.latitude, gps.longitude, targetHub.latitude, targetHub.longitude)
      : null;
  const destDistance =
    gps.latitude != null && gps.longitude != null && targetHub
      ? formatDistance(distanceMeters(gps.latitude, gps.longitude, targetHub.latitude, targetHub.longitude))
      : "GPS fix required";

  return (
    <div className="max-w-3xl mx-auto space-y-5">
      <div className="resq-card p-6">
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <Compass className="w-5 h-5 text-pink-500" />
            <h2 className="font-bold text-lg">{t.compass.title}</h2>
          </div>
          <span className="text-xs font-semibold text-slate-500 dark:text-slate-400">
            {sensorAvailable ? "Orientation Sensor Active" : "Sensor Unavailable (Desktop)"}
          </span>
        </div>

        <label className="block text-xs font-semibold text-slate-500 dark:text-slate-400 mb-1.5">{t.compass.destinationLabel}</label>
        <select
          value={selectedHubId}
          onChange={(e) => setSelectedHubId(e.target.value)}
          className="w-full px-4 py-3 rounded-2xl bg-slate-50 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-sm font-medium focus:outline-none focus:border-pink-500"
        >
          {hubs.map((h) => (
            <option key={h.id} value={h.id}>
              {h.name} ({h.typeLabel})
            </option>
          ))}
        </select>

        <div className="mt-7 flex flex-col items-center">
          {!sensorAvailable || heading == null ? (
            <div className="p-6 rounded-2xl bg-rose-500/[0.07] border border-rose-500/25 text-center max-w-md">
              <AlertCircle className="w-8 h-8 text-rose-500 mx-auto mb-2" />
              <div className="font-bold text-sm">{t.compass.unavailableTitle}</div>
              <p className="text-xs text-slate-600 dark:text-slate-300 mt-1.5 leading-relaxed">
                Desktop browsers do not expose a physical magnetometer. Open RESQ AI on a mobile browser with orientation permissions or the native Android app. RESQ AI never generates random compass headings.
              </p>
            </div>
          ) : (
            <>
              <div className="text-4xl font-extrabold resq-gradient-text">
                {Math.round(heading)}° {cardinalDirection(heading)}
              </div>
              <svg viewBox="0 0 220 220" className="w-60 h-60 mt-5">
                <circle cx="110" cy="110" r="96" fill="none" stroke="currentColor" className="text-slate-200 dark:text-white/10" strokeWidth="3" />
                <g transform={`rotate(${-heading} 110 110)`}>
                  <text x="110" y="28" textAnchor="middle" fill="#F43F5E" fontSize="14" fontWeight="bold">N</text>
                  <text x="192" y="115" textAnchor="middle" fill="#94A3B8" fontSize="12">E</text>
                  <text x="110" y="200" textAnchor="middle" fill="#94A3B8" fontSize="12">S</text>
                  <text x="28" y="115" textAnchor="middle" fill="#94A3B8" fontSize="12">W</text>
                  <polygon points="110,40 102,110 118,110" fill="#EC4899" />
                  <polygon points="110,180 102,110 118,110" fill="#64748B" />
                  {destBearing != null && (
                    <g transform={`rotate(${destBearing} 110 110)`}>
                      <circle cx="110" cy="46" r="7" fill="#10B981" />
                    </g>
                  )}
                </g>
                <circle cx="110" cy="110" r="5" fill="#EC4899" />
              </svg>
            </>
          )}
        </div>
      </div>

      <div className="resq-card p-5 space-y-1.5 text-sm">
        <div className="font-bold">{t.compass.bearingTitle}</div>
        <div className="text-pink-500 font-semibold">{targetHub?.name}</div>
        <div className="text-xs text-slate-600 dark:text-slate-300">Distance: {destDistance}</div>
        <div className="text-xs text-slate-600 dark:text-slate-300">
          Target Bearing: {destBearing != null ? `${Math.round(destBearing)}° (${cardinalDirection(destBearing)})` : "Unavailable until browser GPS is granted"}
        </div>
        <div className="text-[11px] text-slate-400">GPS Status: {gps.status}</div>
      </div>
    </div>
  );
}
