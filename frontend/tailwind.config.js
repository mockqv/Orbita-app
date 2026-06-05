/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        // Acento muda por perfil (ver index.css): violeta (lazer) / ciano (trabalho)
        accent: 'rgb(var(--accent) / <alpha-value>)',
        ink: '#0B0B12',
        surface: '#FFFFFF',
        'surface-2': '#F5F5F8',
        line: '#E7E7EE',
      },
      fontFamily: {
        display: ['"Space Grotesk"', 'ui-sans-serif', 'system-ui', 'sans-serif'],
        sans: ['Inter', 'ui-sans-serif', 'system-ui', 'sans-serif'],
      },
      borderRadius: { xl2: '1rem' },
      boxShadow: {
        soft: '0 1px 2px rgba(11,11,18,.04), 0 8px 24px -12px rgba(11,11,18,.12)',
        lift: '0 2px 8px rgba(11,11,18,.06), 0 18px 40px -16px rgba(11,11,18,.22)',
      },
      keyframes: {
        'fade-up': { '0%': { opacity: 0, transform: 'translateY(6px)' }, '100%': { opacity: 1, transform: 'none' } },
      },
      animation: { 'fade-up': 'fade-up .25s ease both' },
    },
  },
  plugins: [],
};
