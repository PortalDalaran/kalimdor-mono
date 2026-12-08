import { defineConfig, type Plugin } from 'vitest/config'

/**
 * 小程序源码是 CommonJS（require / module.exports）混着 TypeScript export。
 * Vitest 按 ESM 加载，这里只在测试转换里把相对 require 改成 import，不改仓库里的源码。
 */
function miniappCjs(): Plugin {
  return {
    name: 'miniapp-cjs',
    enforce: 'pre',
    transform(code, id) {
      const file = id.replace(/\\/g, '/')
      if (!file.includes('/kalimdor-miniapp/') || file.includes('/node_modules/')) return null
      if (!file.endsWith('.ts')) return null
      if (!code.includes('require(') && !code.includes('module.exports')) return null
      let out = code.replace(
        /const\s+\{\s*([^}]+)\s*\}\s*=\s*require\(\s*(['"])(\.[^'"]+)\2\s*\);/g,
        "import { $1 } from '$3';"
      )
      out = out.replace(
        /const\s+(\w+)\s*=\s*require\(\s*(['"])(\.[^'"]+)\2\s*\);/g,
        "import $1 from '$3';"
      )
      if (/\bexport\s/.test(out)) {
        out = out.replace(/module\.exports\s*=\s*\{[^}]*\};?\s*/g, '')
      } else if (out.includes('module.exports')) {
        out = out.replace('module.exports =', 'export default')
      }
      return { code: out, map: null }
    }
  }
}

export default defineConfig({
  plugins: [miniappCjs()],
  test: {
    environment: 'node',
    include: ['tests/**/*.test.ts'],
    maxWorkers: 4,
    minWorkers: 1
  }
})
