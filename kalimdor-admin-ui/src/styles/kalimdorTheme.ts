import type { ThemeTypes } from '@/types/theme'

/**
 * 星光之地默认主题：小程序 `--km-*` 映射到 classic 壳。
 * 色值与 `kalimdor-design/current/ui-visual-miniapp.md` 保持一致。
 */
export const KALIMDOR_THEME_DEFAULT: ThemeTypes = {
  elColorPrimary: '#4A5FA8',
  leftMenuBorderColor: 'inherit',
  leftMenuBgColor: '#12172A',
  leftMenuBgLightColor: '#1C2440',
  leftMenuBgActiveColor: 'var(--el-color-primary)',
  leftMenuCollapseBgActiveColor: 'var(--el-color-primary)',
  leftMenuTextColor: '#A8B4D4',
  leftMenuTextActiveColor: '#fff',
  logoTitleTextColor: '#fff',
  logoBorderColor: 'inherit',
  topHeaderBgColor: '#fff',
  topHeaderTextColor: 'inherit',
  topHeaderHoverColor: '#EEF0F8',
  topToolBorderColor: '#D5D9E6'
}
