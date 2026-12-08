import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

/**
 * 预渲染专用配置：把 src/entry-server.ts 打成 Node 可 import 的 ESM，产物在 dist-ssr（不入库）。
 * 只有构建期用它，浏览器端仍走 vite.config.ts 的多页配置。
 */
export default defineConfig({
  plugins: [vue()],
  build: {
    ssr: 'src/entry-server.ts',
    outDir: 'dist-ssr',
    emptyOutDir: true
  }
})
