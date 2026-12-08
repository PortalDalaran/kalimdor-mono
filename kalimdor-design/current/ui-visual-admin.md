# Kalimdor 管理端视觉（映射小程序）

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-22 |
| 代码 | `kalimdor-admin-ui/src/styles/kalimdorTheme.ts`、`src/styles/var.css` |
| 令牌源 | [ui-visual-miniapp.md](ui-visual-miniapp.md) |

管理端不另定品牌色。classic 壳的尺寸、金样例 `ContentWrap` 不变；颜色从 `--km-*` 翻译成 Element / 布局变量。

## 1. 映射

| 小程序 | 管理端 | 默认值 |
|---|---|---|
| `--km-primary` | `theme.elColorPrimary`、`--el-color-primary` | `#4A5FA8` |
| `--km-night` | `leftMenuBgColor`、`--left-menu-bg-color` | `#12172A` |
| `--km-night-lift` | `leftMenuBgLightColor` | `#1C2440` |
| `--km-night-text` | `leftMenuTextColor` | `#A8B4D4` |
| （白） | `leftMenuTextActiveColor` | `#fff` |
| `--km-surface` | `topHeaderBgColor` | `#fff` |
| `--km-primary-lt` | `topHeaderHoverColor` | `#EEF0F8` |
| `--km-divider` | `topToolBorderColor` | `#D5D9E6` |
| `--km-bg` | `--app-content-bg-color` | `#F2F3F8` |
| `--km-danger` | 危险按钮 / 校验 | `#B54747` |

改色：先改小程序令牌与 `ui-visual-miniapp.md`，再改 `kalimdorTheme.ts` 与 `var.css`。本地若已缓存旧主题，清站点存储后才看得到默认星辉。

## 2. 壳（尺寸不变）

classic：侧栏 **200px**，顶栏 **50px**，标签 **35px**，工作区内边距 **20px**，页脚 **50px**。  
选中菜单：星辉底白字。标签选中条：星辉。

## 3. 内容卡

`ContentWrap` = `ElCard`、`shadow="never"`、body padding `10px`、卡片间距 `15px`。  
查询 inline；主按钮实心星辉；次按钮白底描边；行内 `link`。表头浅底 `#F7F8FB`。圆角 **4px**，标题 **16px / 700**。

## 4. 介绍站

`kalimdor-site` 用同一套 `--km-*`，**布局是 H5 长页**（顶栏锚点；浅色星雾首屏，深色整页夜幕），不套本文件的 classic 壳，不引入 Element Plus。

## 5. 不要

在管理端发明第二套主色；把设置面板里的 Element 预设（`#409eff` 等）当成品牌；把登录页光斑铺到业务页。

### CH-20261208-01

**新增**：公开基线。管理端主题映射星光之地令牌。
