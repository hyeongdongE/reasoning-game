import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./lib/**/*.{js,ts,jsx,tsx,mdx}"
  ],
  theme: {
    extend: {
      colors: {
        casefile: {
          bg: "#0B0B0C",
          bg2: "#111113",
          card: "#18181B",
          panel: "#171719",
          line: "#2E2E33",
          blood: "#A31D1D",
          deep: "#6E1313",
          text: "#F2F0EA",
          muted: "#B9B5AC",
          paper: "#D7CBB4",
          alert: "#C63A2B",
          amber: "#B89155"
        }
      },
      boxShadow: {
        evidence: "0 24px 80px rgba(0, 0, 0, 0.58)",
        redglow: "0 0 0 1px rgba(163, 29, 29, 0.45), 0 18px 60px rgba(110, 19, 19, 0.28)"
      },
      fontFamily: {
        sans: ["var(--font-sans)", "system-ui", "sans-serif"]
      }
    }
  },
  plugins: []
};

export default config;
