/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        surface: {
          950: '#050816',
          900: '#0A1120',
          850: '#101A2E',
          800: '#111D35',
          700: '#182847',
        },
        accent: {
          blue: '#2F7DF6',
          cyan: '#36D0FF',
          green: '#4ADE80',
          lime: '#8FF7A7',
        },
      },
      boxShadow: {
        glow: '0 0 0 1px rgba(54, 208, 255, 0.2), 0 12px 32px rgba(3, 12, 29, 0.45)',
        neon: '0 0 30px rgba(47, 125, 246, 0.18)',
      },
      backgroundImage: {
        'panel-gradient': 'linear-gradient(135deg, rgba(17, 29, 53, 0.95), rgba(10, 17, 32, 0.92))',
        'accent-gradient': 'linear-gradient(135deg, rgba(47, 125, 246, 0.28), rgba(74, 222, 128, 0.18))',
      },
      animation: {
        float: 'float 6s ease-in-out infinite',
        pulseGlow: 'pulseGlow 2.8s ease-in-out infinite',
        slideUp: 'slideUp 0.45s ease-out',
      },
      keyframes: {
        float: {
          '0%, 100%': { transform: 'translateY(0px)' },
          '50%': { transform: 'translateY(-8px)' },
        },
        pulseGlow: {
          '0%, 100%': { boxShadow: '0 0 0 0 rgba(54, 208, 255, 0.22)' },
          '50%': { boxShadow: '0 0 0 12px rgba(54, 208, 255, 0.0)' },
        },
        slideUp: {
          '0%': { opacity: '0', transform: 'translateY(12px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
      },
    },
  },
  plugins: [],
}