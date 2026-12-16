import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue(), tailwindcss()],
  server: {
    // Same relative /api URLs in dev as behind nginx in production, so no CORS anywhere.
    proxy: { '/api': 'http://localhost:8080' },
  },
})
