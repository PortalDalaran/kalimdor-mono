import { onMounted, ref } from 'vue'
import { applyTheme, persistTheme, type SiteTheme } from '../theme'

/** 以各页面 index.html 里内联脚本写好的 data-theme 为准，不在挂载时再跟系统覆盖 */
function bootTheme(): SiteTheme {
  if (typeof document === 'undefined') return 'light'
  const current = document.documentElement.dataset.theme
  if (current === 'light' || current === 'dark') return current
  return 'light'
}

const theme = ref<SiteTheme>(bootTheme())

/** 介绍站浅色 / 深色主题，选择写入 localStorage */
export function useTheme() {
  onMounted(() => {
    theme.value = bootTheme()
    applyTheme(theme.value)
  })

  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
    persistTheme(theme.value)
    applyTheme(theme.value)
  }

  return { theme, toggleTheme }
}
