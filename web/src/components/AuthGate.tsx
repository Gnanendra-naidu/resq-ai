import React, { useState } from "react";
import { Shield, Sparkles, ArrowRight, Radio, Compass, Bot } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import type { UserRoleCode } from "../types/resq";
import { FloatingInput, LanguageSwitcher, ThemeToggleButton } from "./UiPrimitives";
import { TRANSLATIONS } from "../i18n/translations";

const ROLES: Array<{ code: UserRoleCode; short: string; label: string; ring: string }> = [
  { code: "CITIZEN", short: "Citizen", label: "Citizen", ring: "from-pink-500 to-rose-500" },
  { code: "VOLUNTEER", short: "Volunteer", label: "Volunteer", ring: "from-indigo-500 to-cyan-400" },
  { code: "SUPPLIER", short: "Supplier", label: "Supplier", ring: "from-amber-400 to-pink-500" },
  { code: "RELIEF_ADMIN", short: "Admin", label: "Relief Admin", ring: "from-violet-500 to-fuchsia-500" },
  { code: "SUPER_ADMIN", short: "HQ", label: "Super Admin", ring: "from-blue-500 to-teal-400" }
];

export function AuthGate() {
  const { loginDemo, loginCredentials, registerUser, language } = useResqStore();
  const t = TRANSLATIONS[language];
  const [isRegister, setIsRegister] = useState(false);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [district, setDistrict] = useState("Vijayawada");
  const [role, setRole] = useState<UserRoleCode>("CITIZEN");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    const err = isRegister
      ? await registerUser(fullName, email, password, role, district)
      : await loginCredentials(email, password);
    setSubmitting(false);
    if (err) setError(err);
  };

  return (
    <div className="relative min-h-screen overflow-hidden bg-[#FAFAFC] dark:bg-[#050508] text-slate-900 dark:text-white flex flex-col">
      {/* Slow-moving ambient mesh gradient background */}
      <div className="pointer-events-none fixed inset-0 overflow-hidden">
        <div className="animate-mesh-slow absolute -top-32 -left-32 w-[34rem] h-[34rem] rounded-full bg-gradient-to-tr from-indigo-500/25 via-pink-500/20 to-sky-400/20 blur-3xl dark:from-indigo-600/25 dark:via-pink-500/20 dark:to-blue-500/20" />
        <div
          className="animate-mesh-slow absolute -bottom-40 -right-24 w-[36rem] h-[36rem] rounded-full bg-gradient-to-bl from-fuchsia-500/20 via-purple-500/20 to-cyan-400/20 blur-3xl"
          style={{ animationDelay: "-7s" }}
        />
      </div>

      {/* Minimal Header */}
      <header className="relative z-10 w-full max-w-6xl mx-auto px-6 py-5 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl resq-gradient p-[1.5px] shadow-lg shadow-pink-500/20">
            <div className="w-full h-full rounded-[14px] bg-white dark:bg-[#0B0C12] flex items-center justify-center">
              <Shield className="w-5 h-5 text-pink-500" />
            </div>
          </div>
          <div>
            <span className="font-extrabold text-lg tracking-tight">RESQ AI</span>
            <span className="hidden sm:inline-block ml-2 text-xs font-medium text-slate-500 dark:text-slate-400">
              {t.appTagline}
            </span>
          </div>
        </div>
        <div className="flex items-center gap-2.5">
          <LanguageSwitcher />
          <ThemeToggleButton />
        </div>
      </header>

      {/* Split-Screen Landing & Glassmorphism Auth */}
      <main className="relative z-10 flex-1 w-full max-w-6xl mx-auto px-6 py-6 grid lg:grid-cols-12 gap-10 items-center">
        {/* Left Visual Showcase */}
        <div className="lg:col-span-7 space-y-7 animate-page-enter">
          <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-white/80 dark:bg-white/[0.06] border border-slate-200/80 dark:border-white/10 backdrop-blur-md text-xs font-semibold shadow-sm">
            <Sparkles className="w-3.5 h-3.5 text-pink-500" />
            <span>Autonomous Emergency & Logistics Swarm</span>
          </div>

          <h1 className="text-4xl sm:text-5xl font-extrabold tracking-tight leading-[1.08]">
            {t.auth.heroTitlePrefix}
            <span className="resq-gradient-text">{t.auth.heroTitleHighlight}</span>
            {t.auth.heroTitleSuffix}
          </h1>

          <p className="text-base text-slate-600 dark:text-slate-300 max-w-xl leading-relaxed">
            {t.auth.heroSubtitle}
          </p>

          {/* Instagram-Story Style Quick Role Demo Rings */}
          <div className="space-y-3">
            <div className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
              {t.auth.instantDemo}
            </div>
            <div className="flex flex-wrap gap-4">
              {ROLES.map((r) => (
                <button
                  key={r.code}
                  type="button"
                  onClick={() => loginDemo(r.code)}
                  className="group flex flex-col items-center gap-1.5 cursor-pointer focus:outline-none"
                >
                  <div className={`w-14 h-14 rounded-full bg-gradient-to-tr ${r.ring} p-[2.5px] transition-transform duration-200 group-hover:scale-105 group-active:scale-95 shadow-md`}>
                    <div className="w-full h-full rounded-full bg-white dark:bg-[#0A0B10] flex items-center justify-center text-xs font-extrabold text-slate-800 dark:text-white">
                      {r.short.slice(0, 2).toUpperCase()}
                    </div>
                  </div>
                  <span className="text-[11px] font-semibold text-slate-600 dark:text-slate-300 group-hover:text-pink-500 transition-colors">
                    {r.label}
                  </span>
                </button>
              ))}
            </div>
          </div>

          {/* Sleek Preview Highlights */}
          <div className="grid sm:grid-cols-3 gap-3 pt-2">
            <div className="resq-card p-4">
              <Bot className="w-5 h-5 text-indigo-500 mb-2" />
              <div className="font-bold text-xs">7-Agent Swarm</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400 mt-0.5">Human-approved dispatch</div>
            </div>
            <div className="resq-card p-4">
              <Radio className="w-5 h-5 text-pink-500 mb-2" />
              <div className="font-bold text-xs">RESQ Mesh</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400 mt-0.5">100-node offline relay sim</div>
            </div>
            <div className="resq-card p-4">
              <Compass className="w-5 h-5 text-sky-500 mb-2" />
              <div className="font-bold text-xs">Live Maps & SOS</div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400 mt-0.5">Cached hubs & queued alerts</div>
            </div>
          </div>
        </div>

        {/* Right Frosted Glassmorphism Sign-In Card */}
        <div className="lg:col-span-5 animate-page-enter">
          <form
            onSubmit={handleSubmit}
            className="resq-card p-7 sm:p-8 rounded-3xl space-y-5 border-white/60 dark:border-white/[0.12] bg-white/75 dark:bg-[#0D0E14]/75 backdrop-blur-2xl"
          >
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-2xl font-extrabold tracking-tight">
                  {isRegister ? t.auth.createAccount : t.auth.welcomeBack}
                </h2>
                <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                  {isRegister ? "Join the RESQ responder network" : "Sign in to your command workspace"}
                </p>
              </div>
            </div>

            {error && (
              <div className="p-3.5 rounded-2xl bg-rose-500/10 border border-rose-500/30 text-rose-500 text-xs font-semibold animate-modal-pop">
                {error}
              </div>
            )}

            <div className="space-y-3.5">
              {isRegister && (
                <>
                  <FloatingInput id="reg-name" label={t.auth.fullNameLabel} value={fullName} onChange={setFullName} required />
                  <div className="grid grid-cols-2 gap-3">
                    <FloatingInput id="reg-district" label={t.auth.districtLabel} value={district} onChange={setDistrict} />
                    <select
                      value={role}
                      onChange={(e) => setRole(e.target.value as UserRoleCode)}
                      className="px-4 py-3 rounded-2xl bg-slate-50/80 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-xs font-semibold focus:outline-none focus:border-pink-500"
                    >
                      <option value="CITIZEN">Citizen</option>
                      <option value="VOLUNTEER">Volunteer</option>
                      <option value="SUPPLIER">Supplier</option>
                    </select>
                  </div>
                </>
              )}

              <FloatingInput id="auth-email" label={t.auth.emailLabel} type="email" value={email} onChange={setEmail} required />
              <FloatingInput id="auth-pass" label={t.auth.passwordLabel} type="password" value={password} onChange={setPassword} required />
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full py-3.5 rounded-2xl resq-gradient text-white font-bold text-sm shadow-lg shadow-pink-500/25 hover:opacity-95 active:scale-[0.985] transition-all flex items-center justify-center gap-2 cursor-pointer disabled:opacity-60"
            >
              <span>{submitting ? t.auth.connecting : isRegister ? t.auth.createAccount : t.auth.signIn}</span>
              <ArrowRight className="w-4 h-4" />
            </button>

            <div className="flex items-center justify-between pt-2 border-t border-slate-200/70 dark:border-white/[0.08] text-xs">
              <span className="text-slate-500 dark:text-slate-400">
                {isRegister ? t.auth.alreadyHaveAccount : t.auth.newToResq}
              </span>
              <button
                type="button"
                onClick={() => {
                  setError(null);
                  setIsRegister(!isRegister);
                }}
                className="font-bold text-pink-500 hover:text-pink-400 transition cursor-pointer"
              >
                {isRegister ? t.auth.signIn : t.auth.createAccount}
              </button>
            </div>

            <p className="text-[11px] text-slate-400 dark:text-slate-500 text-center">
              Demo credentials: <code className="font-semibold text-slate-600 dark:text-slate-300">admin@demo.resq.ai</code> / <code className="font-semibold text-slate-600 dark:text-slate-300">ResqDemo#2026</code>
            </p>
          </form>
        </div>
      </main>
    </div>
  );
}
