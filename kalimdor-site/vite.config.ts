import { resolve } from 'node:path'
import { fileURLToPath } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

const root = fileURLToPath(new URL('.', import.meta.url))

/** 对外介绍站：三个静态页（脚手架 = 首页 / 框架 / 商务合作），端口避开管理端 10100 / 后端 10101 */
export default defineConfig({
  plugins: [vue()],
  base: './',
  build: {
    rollupOptions: {
      input: {
        main: resolve(root, 'index.html'),
        framework: resolve(root, 'framework.html'),
        cooperation: resolve(root, 'cooperation.html'),
        enMain: resolve(root, 'en/index.html'),
        enFramework: resolve(root, 'en/framework.html'),
        enCooperation: resolve(root, 'en/cooperation.html')
      }
    }
  },
  server: {
    host: '0.0.0.0',
    port: 10102
  },
  preview: {
    host: '0.0.0.0',
    port: 10102
  }
})
