import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

const isDocker = process.env.DOCKER === 'true'

export default defineConfig({
  plugins: [react()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    allowedHosts: true,
    proxy: isDocker
        ? undefined
        : {
          '/chelas-poker-dice': {
            target: 'http://localhost:8080',
            changeOrigin: true
          }
        }
  }
})

