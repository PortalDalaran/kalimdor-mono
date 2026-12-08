import { createApp, type Component } from 'vue'
import { localeFromDocument } from './i18n'

/** 清掉构建期预渲染的正文再挂载，避免页面上出现两份。语言跟 html lang。 */
export function mountPage(page: Component) {
  const root = document.getElementById('app')
  if (!root) return
  root.replaceChildren()
  createApp(page, { locale: localeFromDocument() }).mount(root)
}
