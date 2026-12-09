import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

// En desarrollo, /api se redirige al backend de Spring Boot.
// En producción, nginx hace el mismo trabajo (ver nginx.conf).
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  return {
    // En prod se sirve bajo /front2/ (VITE_BASE_PATH); en local, desde la raíz.
    base: env.VITE_BASE_PATH || '/',
    plugins: [react()],
    server: {
      port: 5173,
      proxy: { '/api': env.CRONOS_API_URL || 'http://localhost:8080' },
    },
    build: {
      chunkSizeWarningLimit: 900,
    },
  };
});
