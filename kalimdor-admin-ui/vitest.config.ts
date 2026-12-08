import { defineConfig } from 'vitest/config'
import { resolve } from 'node:path'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'

// 独立配置：不复用 vite.config.ts 的全套插件（AutoImport / UnoCSS / PurgeIcons 等）。
// 只保留 Vue / JSX 编译，后续挂载 .vue 时不用再改一套配置。
// Windows 下 resolve() 返回反斜杠，统一归一化，避免 alias 拼接后匹配不上。
const srcDir = resolve(process.cwd(), 'src').replace(/\\/g, '/')

export default defineConfig({
  plugins: [vue(), vueJsx()],
  resolve: {
    alias: [
      { find: /^@\//, replacement: `${srcDir}/` },
      { find: 'vue-i18n', replacement: 'vue-i18n/dist/vue-i18n.cjs.js' }
    ]
  },
  test: {
    environment: 'jsdom',
    include: ['src/**/__tests__/**/*.{test,spec}.ts'],
    setupFiles: ['./src/tests/setup.ts'],
    maxWorkers: 4,
    minWorkers: 1,
    // 阶段 0 不设 thresholds：首份报告是基线，不是门禁。
    coverage: {
      provider: 'v8',
      reporter: ['text', 'html', 'json-summary', 'lcov'],
      reportsDirectory: './coverage',
      all: true,
      include: ['src/utils/**/*.ts'],
      exclude: ['**/__tests__/**', '**/*.d.ts', 'src/utils/formCreate.ts', 'src/utils/tsxHelper.ts']
    }
  }
})
