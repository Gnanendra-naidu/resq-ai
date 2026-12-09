import React, { useEffect, useState } from "react";
import {
  Home,
  Map,
  Bot,
  Radio,
  User,
  Compass,
  BookOpen,
  Truck,
  ShieldAlert,
  Shield,
  Wifi,
  WifiOff
} from "lucide-react";
import { ResqStoreProvider, useResqStore } from "./context/ResqStoreContext";
import { ThemeProvider } from "./context/ThemeContext";
import { AuthGate } from "./components/AuthGate";
import { DashboardPage } from "./components/DashboardPage";
import { MapsPage } from "./components/MapsPage";
import { CompassPage } from "./components/CompassPage";
import { MeshPage } from "./components/MeshPage";
import { AssistantPage } from "./components/AssistantPage";
import { AcademyPage } from "./components/AcademyPage";
import { LogisticsPage } from "./components/LogisticsPage";
import { ProfileSettingsPage, SosPage } from "./components/SosAndProfilePages";
import { DashboardSkeleton, LanguageSwitcher, ThemeToggleButton } from "./components/UiPrimitives";
import { TRANSLATIONS } from "./i18n/translations";

function ResqShell() {
  const { session, isOnline, toast, clearToast, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [activeTab, setActiveTab] = useState("home");
  const [isTransitioning, setIsTransitioning] = useState(false);

  const navItems = [
    { id: "home", label: t.nav.home, icon: Home },
    { id: "maps", label: t.nav.maps, icon: Map },
    { id: "assist", label: t.nav.assist, icon: Bot },
    { id: "mesh", label: t.nav.mesh, icon: Radio },
    { id: "compass", label: t.nav.compass, icon: Compass },
    { id: "logistics", label: t.nav.logistics, icon: Truck },
    { id: "academy", label: t.nav.academy, icon: BookOpen },
    { id: "sos", label: t.nav.sos, icon: ShieldAlert },
    { id: "profile", label: t.nav.profile, icon: User }
  ];

  const navigateTab = (tab: string) => {
    if (tab === activeTab) return;
    setIsTransitioning(true);
    setActiveTab(tab);
    setTimeout(() => setIsTransitioning(false), 180);
  };

  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(clearToast, 3200);
    return () => clearTimeout(t);
  }, [toast, clearToast]);

  if (!session) {
    return <AuthGate />;
  }

  return (
    <div className="min-h-screen bg-[#FAFAFC] dark:bg-[#050508] text-slate-900 dark:text-white flex flex-col md:flex-row transition-colors duration-300">
      {/* Sleek Minimal Desktop Rail (Instagram-inspired) */}
      <aside className="hidden md:flex md:w-64 md:flex-col bg-white/85 dark:bg-[#0A0B10]/90 backdrop-blur-2xl border-r border-slate-200/80 dark:border-white/[0.08] p-5 shrink-0">
        <div className="flex items-center gap-3 px-2 pb-6">
          <div className="w-9 h-9 rounded-xl resq-gradient p-[1.5px] shadow-md shadow-pink-500/20">
            <div className="w-full h-full rounded-[10px] bg-white dark:bg-[#0A0B10] flex items-center justify-center">
              <Shield className="w-4 h-4 text-pink-500" />
            </div>
          </div>
          <div>
            <div className="font-extrabold tracking-tight text-base leading-none">RESQ AI</div>
            <div className="text-[11px] font-medium text-slate-500 dark:text-slate-400 mt-0.5">{t.appTagline}</div>
          </div>
        </div>

        <nav className="space-y-1.5 flex-1">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => navigateTab(item.id)}
                className={`w-full flex items-center gap-3.5 px-3.5 py-2.5 rounded-2xl text-sm font-semibold transition-all duration-200 cursor-pointer active:scale-[0.98] ${
                  active
                    ? "resq-gradient text-white shadow-md shadow-pink-500/20"
                    : "text-slate-600 dark:text-slate-300 hover:bg-slate-100/80 dark:hover:bg-white/[0.06]"
                }`}
              >
                <Icon className={`w-4 h-4 ${!active && item.id === "sos" ? "text-rose-500" : ""}`} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Sleek Avatar Footer */}
        <button
          onClick={() => navigateTab("profile")}
          className="mt-4 p-3 rounded-2xl bg-slate-100/80 dark:bg-white/[0.04] border border-slate-200/70 dark:border-white/[0.06] flex items-center gap-3 text-left hover:border-pink-500/40 transition cursor-pointer"
        >
          <div className="w-9 h-9 rounded-full resq-gradient p-[2px] shrink-0">
            <div className="w-full h-full rounded-full bg-white dark:bg-[#0A0B10] flex items-center justify-center text-xs font-extrabold">
              {session.fullName.slice(0, 2).toUpperCase()}
            </div>
          </div>
          <div className="min-w-0">
            <div className="text-xs font-bold truncate">{session.fullName}</div>
            <div className="text-[10px] font-semibold text-pink-500 truncate">{session.role}</div>
          </div>
        </button>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Frosted Top Navigation */}
        <header className="bg-white/75 dark:bg-[#050508]/75 backdrop-blur-2xl border-b border-slate-200/70 dark:border-white/[0.07] px-5 py-3.5 flex items-center justify-between gap-3 sticky top-0 z-30">
          <div className="flex items-center gap-3">
            <span className="md:hidden font-extrabold text-base resq-gradient-text">RESQ AI</span>
            <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-slate-100 dark:bg-white/[0.06] text-xs font-semibold">
              {isOnline ? (
                <>
                  <Wifi className="w-3.5 h-3.5 text-emerald-500" />
                  <span className="text-emerald-600 dark:text-emerald-400">{t.online}</span>
                </>
              ) : (
                <>
                  <WifiOff className="w-3.5 h-3.5 text-amber-500" />
                  <span className="text-amber-600 dark:text-amber-400">{t.offlineFirst}</span>
                </>
              )}
            </div>
            {session.isDemoMode && (
              <span className="hidden lg:inline-block px-2.5 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/25 text-indigo-600 dark:text-indigo-300 text-[10px] font-bold tracking-wide">
                {t.demoMode}
              </span>
            )}
          </div>

          <div className="flex items-center gap-2">
            <LanguageSwitcher />
            <ThemeToggleButton />
            <button
              onClick={() => navigateTab("sos")}
              className="px-4 py-2 rounded-full bg-gradient-to-r from-rose-500 to-pink-600 text-white text-xs font-extrabold shadow-md shadow-rose-500/25 hover:opacity-95 active:scale-95 transition flex items-center gap-1.5 cursor-pointer"
            >
              <ShieldAlert className="w-3.5 h-3.5" />
              <span>{t.sos}</span>
            </button>
          </div>
        </header>

        <main className="flex-1 w-full max-w-6xl mx-auto p-4 sm:p-6 lg:p-8 pb-24 md:pb-8 overflow-y-auto">
          {isTransitioning ? (
            <DashboardSkeleton />
          ) : (
            <div key={activeTab} className="animate-page-enter">
              {activeTab === "home" && <DashboardPage onNavigate={navigateTab} />}
              {activeTab === "maps" && <MapsPage onOpenCompass={() => navigateTab("compass")} />}
              {activeTab === "assist" && <AssistantPage />}
              {activeTab === "mesh" && <MeshPage />}
              {activeTab === "compass" && <CompassPage />}
              {activeTab === "logistics" && <LogisticsPage />}
              {activeTab === "academy" && <AcademyPage />}
              {activeTab === "sos" && <SosPage />}
              {activeTab === "profile" && <ProfileSettingsPage />}
            </div>
          )}
        </main>

        {/* Sleek Frosted Mobile Bottom Navigation */}
        <nav className="md:hidden fixed bottom-0 left-0 right-0 bg-white/85 dark:bg-[#0A0B10]/90 backdrop-blur-2xl border-t border-slate-200/80 dark:border-white/[0.08] flex justify-around py-2 z-30">
          {navItems.slice(0, 5).map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => navigateTab(item.id)}
                className={`flex flex-col items-center text-[10px] font-semibold transition active:scale-90 ${
                  active ? "text-pink-500" : "text-slate-500 dark:text-slate-400"
                }`}
              >
                <Icon className="w-5 h-5 mb-0.5" />
                {item.label}
              </button>
            );
          })}
        </nav>
      </div>

      {toast && (
        <div className="animate-modal-pop fixed bottom-20 md:bottom-6 right-6 bg-slate-900/95 dark:bg-white/95 text-white dark:text-slate-900 text-xs font-bold px-4 py-3 rounded-2xl shadow-2xl z-50 backdrop-blur-xl">
          {toast}
        </div>
      )}
    </div>
  );
}

export default function App() {
  return (
    <ThemeProvider>
      <ResqStoreProvider>
        <ResqShell />
      </ResqStoreProvider>
    </ThemeProvider>
  );
}
