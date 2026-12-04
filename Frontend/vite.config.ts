import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Em desenvolvimento (npm run dev), o Vite faz o mesmo papel do nginx do
// container: o front chama só caminhos relativos (/api, fotos) e o Vite repassa.
// host: true publica o servidor na rede, para abrir no celular pelo IP.
const repassar = (destino: string) => ({ target: destino, xfwd: true })

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    host: true,
    proxy: {
      '/api': repassar('http://localhost:8080'),
      '/uploads': repassar('http://localhost:8080'),
      '/carshub-uploads/uploads': { target: 'http://localhost:9000', changeOrigin: true },
    },
  },
})
