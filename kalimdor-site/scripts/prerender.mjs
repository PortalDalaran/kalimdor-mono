import { readFile, writeFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'
import { renderPage } from '../dist-ssr/entry-server.js'

const root = fileURLToPath(new URL('..', import.meta.url))
const pages = ['index', 'framework', 'cooperation']

/** 中文在 dist 根目录，英文在 dist/en，正文按 locale 分别渲染。 */
async function fill(file, page, locale) {
  const template = await readFile(file, 'utf8')
  const placeholder = '<div id="app"></div>'
  if (!template.includes(placeholder)) {
    throw new Error(`${file} 里找不到 ${placeholder}，跳过会静默丢正文，直接报错`)
  }
  const html = await renderPage(page, locale)
  await writeFile(file, template.replace(placeholder, `<div id="app">${html}</div>`))
  console.log(`${file} 预渲染 ${html.length} 字符`)
}

for (const page of pages) {
  await fill(`${root}dist/${page}.html`, page, 'zh')
  await fill(`${root}dist/en/${page}.html`, page, 'en')
}
