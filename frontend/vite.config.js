import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// Vite 配置
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5195,
    open: true,
    // 代理后端API请求
    proxy: {
      '/api': {
        target: 'http://localhost:8095',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8095',
        changeOrigin: true
      }
    }
  }
})
