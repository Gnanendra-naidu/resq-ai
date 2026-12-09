/** @type {import('tailwindcss').Config} */
export default {
  darkMode: "class",
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  theme: {
    extend: {
      fontFamily: {
        sans: ["'Plus Jakarta Sans'", "Inter", "system-ui", "-apple-system", "sans-serif"]
      },
      animation: {
        "mesh-slow": "meshFloat 16s ease-in-out infinite",
        "page-enter": "pageEnter 0.28s cubic-bezier(0.16, 1, 0.3, 1) forwards",
        "modal-pop": "modalPop 0.24s cubic-bezier(0.16, 1, 0.3, 1) forwards"
      },
      keyframes: {
        meshFloat: {
          "0%, 100%": { transform: "translate(0px, 0px) scale(1)" },
          "33%": { transform: "translate(28px, -24px) scale(1.06)" },
          "66%": { transform: "translate(-22px, 18px) scale(0.96)" }
        },
        pageEnter: {
          "0%": { opacity: "0", transform: "translateY(8px)" },
          "100%": { opacity: "1", transform: "translateY(0)" }
        },
        modalPop: {
          "0%": { opacity: "0", transform: "scale(0.94)" },
          "100%": { opacity: "1", transform: "scale(1)" }
        }
      }
    }
  },
  plugins: []
};
