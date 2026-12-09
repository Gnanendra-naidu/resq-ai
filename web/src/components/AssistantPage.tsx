import React, { useEffect, useRef, useState } from "react";
import { Mic, Send, Volume2, PhoneCall, Sparkles, KeyRound, X } from "lucide-react";
import { useResqStore } from "../context/ResqStoreContext";
import { TRANSLATIONS } from "../i18n/translations";
import type { AssistantLanguage } from "../types/resq";

export function AssistantPage() {
  const { chatMessages, isAssistantTyping, aiSetupNotice, language, setLanguage, askAssistant, isOnline, backendHealth } = useResqStore();
  const t = TRANSLATIONS[language];
  const [input, setInput] = useState("");
  const [listening, setListening] = useState(false);
  const [voiceNote, setVoiceNote] = useState<string | null>(null);
  const [hideSetupNotice, setHideSetupNotice] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [chatMessages, isAssistantTyping]);

  const speak = (text: string, lang: AssistantLanguage) => {
    if (!("speechSynthesis" in window)) {
      setVoiceNote("Text-to-Speech is not supported in this browser.");
      return;
    }
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = lang === "te" ? "te-IN" : lang === "hi" ? "hi-IN" : "en-IN";
    window.speechSynthesis.speak(utter);
  };

  const startVoice = () => {
    setVoiceNote(null);
    const SpeechRec =
      (window as unknown as { SpeechRecognition?: new () => unknown; webkitSpeechRecognition?: new () => unknown }).SpeechRecognition ||
      (window as unknown as { webkitSpeechRecognition?: new () => unknown }).webkitSpeechRecognition;

    if (!SpeechRec) {
      setVoiceNote("Voice input is supported in Chrome / Edge. Type your question below or tap a quick topic.");
      return;
    }

    try {
      const rec = new SpeechRec() as {
        lang: string;
        onstart: () => void;
        onend: () => void;
        onerror: () => void;
        onresult: (e: { results: ArrayLike<ArrayLike<{ transcript: string }>> }) => void;
        start: () => void;
      };
      rec.lang = language === "te" ? "te-IN" : language === "hi" ? "hi-IN" : "en-IN";
      rec.onstart = () => setListening(true);
      rec.onend = () => setListening(false);
      rec.onerror = () => {
        setListening(false);
        setVoiceNote("Microphone permission denied or unavailable. Please type your question.");
      };
      rec.onresult = (e) => {
        const spoken = e.results[0]?.[0]?.transcript;
        if (spoken) askAssistant(spoken);
      };
      rec.start();
    } catch {
      setListening(false);
      setVoiceNote("Could not start microphone in this browser.");
    }
  };

  return (
    <div className="max-w-4xl mx-auto flex flex-col h-[calc(100vh-11rem)] resq-card overflow-hidden p-0">
      <div className="p-5 border-b border-slate-200/80 dark:border-white/[0.08] space-y-3.5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-full resq-gradient flex items-center justify-center text-white shadow-md shadow-pink-500/20">
              <Sparkles className="w-4 h-4" />
            </div>
            <div>
              <h2 className="font-bold text-base">{t.assist.title}</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                {isOnline && backendHealth
                  ? backendHealth.aiConfigured
                    ? t.assist.onlineAi
                    : t.assist.backendRules
                  : t.assist.offlineKb}
              </p>
            </div>
          </div>
          <span className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-rose-500/10 border border-rose-500/25 text-rose-500 text-xs font-bold">
            <PhoneCall className="w-3.5 h-3.5" /> {t.assist.indiaSos}
          </span>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {(
            [
              ["en", "English"],
              ["te", "తెలుగు (Telugu)"],
              ["hi", "हिन्दी (Hindi)"]
            ] as Array<[AssistantLanguage, string]>
          ).map(([code, label]) => (
            <button
              key={code}
              type="button"
              onClick={() => setLanguage(code)}
              className={`px-3.5 py-1.5 rounded-full text-xs font-bold transition cursor-pointer ${
                language === code
                  ? "resq-gradient text-white shadow-sm"
                  : "bg-slate-100 dark:bg-white/[0.06] text-slate-600 dark:text-slate-300"
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap gap-1.5">
          {t.assist.quickTopics.map((topic) => (
            <button
              key={topic}
              type="button"
              onClick={() => askAssistant(topic)}
              className="px-3 py-1 rounded-full bg-slate-100/90 dark:bg-white/[0.05] hover:bg-pink-500/10 hover:text-pink-500 text-[11px] font-semibold text-slate-600 dark:text-slate-300 transition cursor-pointer"
            >
              {topic}
            </button>
          ))}
        </div>
      </div>

      {/* API Key / Mode Notice */}
      {aiSetupNotice && !hideSetupNotice && (
        <div className="px-5 py-2.5 bg-amber-500/10 border-b border-amber-500/20 flex items-center justify-between gap-3 text-xs text-amber-600 dark:text-amber-300">
          <div className="flex items-center gap-2">
            <KeyRound className="w-4 h-4 shrink-0" />
            <span>{aiSetupNotice}</span>
          </div>
          <button
            type="button"
            onClick={() => setHideSetupNotice(true)}
            aria-label="Dismiss setup notice"
            className="p-1 rounded-full hover:bg-amber-500/15 cursor-pointer"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        </div>
      )}

      {/* Chat Stream */}
      <div className="flex-1 overflow-y-auto p-5 space-y-3.5">
        {chatMessages.map((m) => (
          <div key={m.id} className={`flex ${m.isUser ? "justify-end" : "justify-start"} animate-page-enter`}>
            <div
              className={`max-w-[82%] rounded-3xl px-4 py-3 text-sm whitespace-pre-line shadow-sm ${
                m.isUser
                  ? "resq-gradient text-white rounded-br-md"
                  : "bg-slate-100/90 dark:bg-white/[0.06] border border-slate-200/70 dark:border-white/[0.08] rounded-bl-md"
              }`}
            >
              {!m.isUser && (
                <div className="flex items-center justify-between gap-2 mb-1.5">
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-indigo-500/15 text-indigo-500 dark:text-indigo-300">
                    {m.modeUsed}
                  </span>
                  <button
                    type="button"
                    onClick={() => speak(m.text, m.language)}
                    title="Speak answer"
                    className="text-pink-500 hover:scale-110 transition cursor-pointer"
                  >
                    <Volume2 className="w-4 h-4" />
                  </button>
                </div>
              )}
              <div className="leading-relaxed">{m.text}</div>
              {m.referenceNote && <div className="text-[11px] opacity-65 mt-2">{m.referenceNote}</div>}
            </div>
          </div>
        ))}

        {isAssistantTyping && (
          <div className="flex justify-start animate-page-enter">
            <div className="rounded-3xl rounded-bl-md px-4 py-3 bg-slate-100/90 dark:bg-white/[0.06] border border-slate-200/70 dark:border-white/[0.08] text-xs font-semibold text-slate-500 dark:text-slate-300 flex items-center gap-2">
              <span className="w-2 h-2 rounded-full bg-pink-500 animate-ping" />
              <span>{t.assist.thinking}</span>
            </div>
          </div>
        )}
        <div ref={messagesEndRef} />
      </div>

      {voiceNote && (
        <div className="px-4 py-1.5 text-[11px] text-amber-500 bg-amber-500/10 border-t border-amber-500/20">
          {voiceNote}
        </div>
      )}

      {/* Minimal Pill Input */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          const trimmed = input.trim();
          if (!trimmed) return;
          setInput("");
          askAssistant(trimmed);
        }}
        className="p-3.5 border-t border-slate-200/80 dark:border-white/[0.08] flex items-center gap-2.5"
      >
        <button
          type="button"
          onClick={startVoice}
          title={listening ? "Listening..." : "Voice Input"}
          className={`p-3 rounded-full transition cursor-pointer ${
            listening
              ? "bg-rose-500 text-white animate-pulse"
              : "bg-slate-100 dark:bg-white/[0.06] text-pink-500 hover:scale-105"
          }`}
        >
          <Mic className="w-4 h-4" />
        </button>
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder={listening ? t.assist.listening : t.assist.placeholder}
          className="flex-1 px-4 py-3 rounded-full bg-slate-100/80 dark:bg-white/[0.05] border border-slate-200 dark:border-white/10 text-sm focus:outline-none focus:border-pink-500"
        />
        <button
          type="submit"
          className="p-3 rounded-full resq-gradient text-white shadow-md shadow-pink-500/20 hover:opacity-95 active:scale-95 transition cursor-pointer"
        >
          <Send className="w-4 h-4" />
        </button>
      </form>
    </div>
  );
}
