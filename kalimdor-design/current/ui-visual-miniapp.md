# Kalimdor 小程序视觉（星光之地 · 令牌源）

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-22 |
| 代码 | `kalimdor-miniapp/theme/default.wxss` |
| 关系 | 本文件是色与字的唯一来源；管理端见 [ui-visual-admin.md](ui-visual-admin.md) |

## 1. 主题

**星光之地**：夜空、星尘、远星。页面浅、壳深。交互用暮蓝星辉，点缀用远星金，不用森林绿、不用 Element 蓝。

## 2. 令牌

只许 `var(--km-*)`，禁止页面里写死色值。`--km-muted` / `--km-border` 是旧名别名，新代码用 `--km-text-2` / `--km-divider`。

| Token | 色 | 角色 |
|---|---|---|
| `--km-bg` | `#F2F3F8` | 页面底（星雾） |
| `--km-bg-section` | `#E6E8F0` | 分段底 |
| `--km-surface` | `#FFFFFF` | 卡片 / 白底 |
| `--km-divider` | `#D5D9E6` | 线、描边 |
| `--km-text` | `#1A1E2E` | 正文（墨） |
| `--km-text-2` | `#5A6178` | 次文 |
| `--km-text-3` | `#8A91A8` | 占位、说明，不作正文 |
| `--km-primary` | `#4A5FA8` | 主按钮填色、选中（星辉） |
| `--km-primary-dk` | `#343F78` | 链、标题强调 |
| `--km-primary-lt` | `#EEF0F8` | 选中行、浅芯片 |
| `--km-accent` | `#C4B07A` | 星金，仅装饰 |
| `--km-accent-dk` | `#8A7848` | 大号星金字（≥18px） |
| `--km-danger` | `#B54747` | 破坏操作 |
| `--km-danger-lt` | `#F7EEEE` | 危险浅底 |
| `--km-success` | `#3D7A6A` | 成功（青绿，不是森绿） |
| `--km-night` | `#12172A` | 导航 / 深壳（夜幕） |
| `--km-night-lift` | `#1C2440` | 夜幕悬停 |
| `--km-night-text` | `#A8B4D4` | 夜幕上的菜单字 |

系统窗体（`app.json`）：导航底 `--km-night`，窗底 `--km-bg`，Tab 选中 `--km-primary`。

## 3. 对比度

- 正文、次文、主按钮白字：WCAG AA ≥ 4.5:1
- 星金 `--km-accent` 不作小字、不作按钮填色
- `--km-text-3` 不作连续阅读

## 4. 字与间距

| 角色 | 尺寸 | 字重 |
|---|---|---|
| 页标题 | 40–44rpx | 700 |
| 卡片标题 | 32rpx | 600 |
| 正文 | ≥ 28rpx（约 14px） | 400 |
| 次文 | 24rpx | 400 |
| 注释 | 22rpx | 400 |

页面左右 **32rpx**，卡片圆角 **16rpx**，卡片间距 **24rpx**。单位用 **rpx**。

## 5. 组件

- 主按钮：`--km-primary` 底、白字、圆角 12rpx
- 次按钮：白底、`--km-divider` 边、`--km-primary-dk` 字
- 卡片：`--km-surface` + 1rpx `--km-divider`，无重阴影
- Tab 选中：`--km-primary`，未选：`--km-text-2`
- 链接与标题强调：`--km-primary-dk`

## 6. 不要

- 抄其它项目的品牌色
- 页面写 `#409eff`、`#2563eb`、`#1f2937`
- 渐变紫、玻璃拟态、装饰当正文色

### CH-20261208-01

**新增**：公开基线。星光之地令牌源。
