import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const isDevelopment = mode === 'development'
  
  return {
    plugins: [
      vue(),
      vueJsx(),
      // 仅在开发模式下启用 vueDevTools
      isDevelopment ? vueDevTools() : null,
    ].filter(Boolean),
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      },
    },
    // 开发服务器配置
    server: {
      proxy: {
        // 代理所有 /dolphinscheduler 路径的请求到实际的 API 服务器
        '/dolphinscheduler': {
          target: 'http://dolphinscheduler.5gfusion.com',
          changeOrigin: true,
          secure: false,
          // 开启携带凭证
          configure: (proxy) => {
            proxy.on('proxyReq', (proxyReq) => {
              console.log('代理请求:', proxyReq.path)
            })
          }
        }
      },
      // 配置 CORS
      cors: {
        origin: '*',
        methods: 'GET,HEAD,PUT,PATCH,POST,DELETE',
        credentials: true,
      }
    },
    // 生产构建配置
    build: {
      // 在生产环境中设置 base URL
      // base: isDevelopment ? '/' : '/app/',
      // 其他构建配置...
      rollupOptions: {
        // 输出配置
        output: {
          manualChunks: {
            // 将第三方库单独打包
            vendor: ['vue', 'vue-router', 'pinia', 'axios', 'js-cookie'],
            // 将 UI 库单独打包
            ui: ['element-plus', '@element-plus/icons-vue'],
          },
        },
      },
    },
    // 定义全局常量
    define: {
      // 可以添加一些全局常量，例如API地址等
      __APP_ENV__: JSON.stringify(mode),
    },
  }
})
