import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Em dev, o front (5173) conversa com a API (8080) via proxy — mesma origem,
// sem dor de cabeça com CORS.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': { target: 'http://localhost:8090', changeOrigin: true },
    },
  },
})
