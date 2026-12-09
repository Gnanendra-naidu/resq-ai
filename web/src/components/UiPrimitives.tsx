import React from "react";
import { Globe, Moon, Sun } from "lucide-react";
import { useTheme } from "../context/ThemeContext";
import { useResqStore } from "../context/ResqStoreContext";
import type { AssistantLanguage } from "../types/resq";

export function LanguageSwitcher() {
  const { language, setLanguage } = useResqStore();
  const options: Array<{ code: AssistantLanguage; label: string }> = [
    { code: "en", label: "EN" },
    { code: "te", label: "తెలుగు" },
    { code: "hi", label: "हिन्दी" }
  ];
  return (
    <div
      role="group"
      aria-label="Language switcher"
      className="inline-flex items-center gap-0.5 p-1 rounded-full border border-slate-200 dark:border-white/10 bg-white/80 dark:bg-white/[0.05] backdrop-blur-md"
    >
      <Globe className="w-3.5 h-3.5 text-slate-400 ml-1.5 mr-0.5 hidden sm:block" />
      {options.map((opt) => {
        const active = language === opt.code;
        return (
          <button
            key={opt.code}
            type="button"
            aria-pressed={active}
            onClick={() => setLanguage(opt.code)}
            className={`px-2.5 py-1 rounded-full text-[11px] font-bold transition cursor-pointer ${
              active
                ? "resq-gradient text-white shadow-sm"
                : "text-slate-600 dark:text-slate-300 hover:text-pink-500"
            }`}
          >
            {opt.label}
          </button>
        );
      })}
    </div>
  );
}

export function ThemeToggleButton({ className = "" }: { className?: string }) {
  const { theme, toggleTheme } = useTheme();
  return (
    <button
      type="button"
      onClick={toggleTheme}
      title={theme === "dark" ? "Switch to Airy Light Mode" : "Switch to OLED Dark Mode"}
      className={`p-2.5 rounded-full border border-slate-200 dark:border-white/10 bg-white/80 dark:bg-white/5 hover:bg-slate-100 dark:hover:bg-white/10 text-slate-700 dark:text-slate-200 transition-all duration-200 active:scale-90 cursor-pointer ${className}`}
    >
      {theme === "dark" ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4 text-indigo-600" />}
    </button>
  );
}

export function FloatingInput({
  id,
  label,
  type = "text",
  value,
  onChange,
  required = false
}: {
  id: string;
  label: string;
  type?: string;
  value: string;
  onChange: (val: string) => void;
  required?: boolean;
}) {
  return (
    <div className="relative group">
      <input
        id={id}
        type={type}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        required={required}
        placeholder=" "
        className="peer w-full px-4 pt-5 pb-2 rounded-2xl bg-slate-50/80 dark:bg-white/[0.04] border border-slate-200 dark:border-white/10 text-sm text-slate-900 dark:text-white focus:outline-none focus:border-pink-500 dark:focus:border-pink-400 focus:ring-2 focus:ring-pink-500/15 transition-all"
      />
      <label
        htmlFor={id}
        className="pointer-events-none absolute left-4 top-3.5 text-xs text-slate-400 dark:text-slate-400 transition-all duration-200 peer-placeholder-shown:top-3.5 peer-placeholder-shown:text-sm peer-focus:top-1.5 peer-focus:text-[10px] peer-focus:font-semibold peer-focus:text-pink-500 peer-[:not(:placeholder-shown)]:top-1.5 peer-[:not(:placeholder-shown)]:text-[10px] peer-[:not(:placeholder-shown)]:font-semibold"
      >
        {label}
      </label>
    </div>
  );
}

export function DashboardSkeleton() {
  return (
    <div className="space-y-6 animate-page-enter">
      <div className="flex gap-3 overflow-hidden">
        {[1, 2, 3, 4, 5].map((i) => (
          <div key={i} className="resq-skeleton w-20 h-24 rounded-2xl shrink-0" />
        ))}
      </div>
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {[1, 2, 3, 4].map((i) => (
          <div key={i} className="resq-skeleton h-28 rounded-2xl" />
        ))}
      </div>
      <div className="grid lg:grid-cols-3 gap-4">
        <div className="lg:col-span-2 resq-skeleton h-44 rounded-2xl" />
        <div className="resq-skeleton h-44 rounded-2xl" />
      </div>
    </div>
  );
}
