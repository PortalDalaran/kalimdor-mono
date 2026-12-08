const fs = require('fs')
const path = require('path')
const { spawnSync } = require('child_process')

// Only install Husky when it makes sense:
// - allow opt-out via HUSKY=0
// - skip in CI
// - skip when not in a git working tree (e.g. source zip)
const isCI = Boolean(process.env.CI)
const huskyDisabled = process.env.HUSKY === '0'
const gitDirExists = fs.existsSync(path.join(process.cwd(), '.git'))

if (isCI || huskyDisabled || !gitDirExists) {
  process.exit(0)
}

const result = spawnSync(
  process.platform === 'win32' ? 'npx.cmd' : 'npx',
  ['--no-install', 'husky', 'install'],
  { stdio: 'inherit' }
)

process.exit(result.status ?? 0)

