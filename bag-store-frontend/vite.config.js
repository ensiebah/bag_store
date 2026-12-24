import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Port is fixed to 3000 on purpose: the backend's SecurityConfig
// (CorsConfigurationSource) only allows http://localhost:3000 as an
// origin. If you change this port, you must also update the
// `allowedOrigins` list in SecurityConfig.java on the backend.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
  },
});
