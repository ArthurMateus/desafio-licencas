import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Configuração do Vite: habilita o React e fixa a porta 5173.
// O "proxy" repassa /licencas e /dashboard para o Spring na porta 8080.
// Para o navegador, tudo vem do mesmo endereço (localhost:5173), então não há
// bloqueio de CORS e o backend não precisa de nenhuma configuração extra.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/licencas': 'http://localhost:8080',
      '/dashboard': 'http://localhost:8080',
    },
  },
})
