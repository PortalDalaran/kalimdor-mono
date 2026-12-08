import { renderToString } from '@vue/server-renderer'
import { createSSRApp } from 'vue'
import CooperationPage from './pages/CooperationPage.vue'
import FrameworkPage from './pages/FrameworkPage.vue'
import MonoPage from './pages/MonoPage.vue'

/** 构建期预渲染的三个页面，文件名与 key 对齐（cooperation → cooperation.html） */
const PAGES = {
  index: MonoPage,
  framework: FrameworkPage,
  cooperation: CooperationPage
}

export type PageName = keyof typeof PAGES

/**
 * 构建期预渲染入口：只渲染正文 HTML，不接事件、不读浏览器状态。
 * locale 决定中英文。由 scripts/prerender.mjs 注入到 dist 的 #app 里。
 */
export async function renderPage(page: PageName, locale: 'zh' | 'en' = 'zh'): Promise<string> {
  const app = createSSRApp(PAGES[page], { locale })
  return renderToString(app)
}
