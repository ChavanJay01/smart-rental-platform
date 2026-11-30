export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        primary: "#7C3AED",
        primaryDark: "#6D28D9",
        secondary: "#1E1B3A",
        accentGreen: "#F59E0B",
        cyanGlow: "#22D3EE",
      },
      fontFamily: {
        display: ["Poppins", "system-ui", "sans-serif"],
      },
      boxShadow: {
        "3d": "0 2px 4px rgba(30,27,58,0.06), 0 12px 24px -6px rgba(124,58,237,0.18), 0 24px 48px -12px rgba(30,27,58,0.12)",
        "3d-hover": "0 4px 8px rgba(30,27,58,0.08), 0 20px 36px -8px rgba(124,58,237,0.28), 0 32px 64px -16px rgba(30,27,58,0.18)",
        "glow": "0 8px 24px -4px rgba(124,58,237,0.45)",
      },
    },
  },
  plugins: [],
};
