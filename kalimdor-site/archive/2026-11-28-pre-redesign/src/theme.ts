export type SiteTheme = 'light' | 'dark'

export const THEME_STORAGE_KEY = 'kalimdor-site-theme'

/** 读已存主题；没有则跟系统深浅色 */
export function readTheme(): SiteTheme {
  try {
    const stored = localStorage.getItem(THEME_STORAGE_KEY)
    if (stored === 'light' || stored === 'dark') return stored
  } catch {
    /* 无存储时跟系统 */
  }
  if (typeof window !== 'undefined' && window.matchMedia('(prefers-color-scheme: dark)').matches) {
    return 'dark'
  }
  return 'light'
}

/** 把主题写到 <html data-theme>，供 CSS 变量切换 */
export function applyTheme(theme: SiteTheme) {
  const root = document.documentElement
  root.dataset.theme = theme
  root.style.colorScheme = theme
}

export function persistTheme(theme: SiteTheme) {
  try {
    localStorage.setItem(THEME_STORAGE_KEY, theme)
  } catch {
    /* 忽略隐私模式写入失败 */
  }
}
