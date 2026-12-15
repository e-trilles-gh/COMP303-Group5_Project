import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, '.', '')

  return {
    devtools: {
      // Remove this `apply` property to enable devtools for build as well
      apply: 'serve',
    },
    plugins: [react()],
    server: {
      port: 5173,
      proxy: {
        '/api': {
<<<<<<< Updated upstream
          target: env.VITE_GATEWAY_URL || 'http://192.168.214.10:8084',
=======
          target: 'http://192.168.214.10:8084',
>>>>>>> Stashed changes
          changeOrigin: true,
        },
      },
    },
  }
})
