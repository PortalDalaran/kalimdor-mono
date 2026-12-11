---
name: update-design-docs
description: 维护 Kalimdor 设计文档库与代码一致性。改动后端或管理端/小程序后增量回写；用户说「更新整理文档」时全量校对。
---

# Kalimdor 设计文档维护

`kalimdor-design/current/` 是唯一事实源。规范见 `kalimdor-design/CONVENTIONS.md`。

## 模式

| 用户行为 | 模式 |
|---|---|
| 改代码 / 「同步文档」 | A 增量同步 |
| 「更新整理文档」 | B 全量整理 |
| 讨论新功能暂不写代码 | C 设计先行 |
| 样式/注释/格式化 | 不同步 |

## 模块映射

| 路径 | 文档 |
|---|---|
| `kalimdor-modules/kalimdor-auth/**` | `auth.md` |
| `kalimdor-modules/kalimdor-system/**` | `system.md` |
| `kalimdor-modules/kalimdor-infra/**` | `infra.md` |
| `kalimdor-modules/kalimdor-sample/**` | `sample.md` |
| `kalimdor-admin-ui/src/**/sample/**` | `sample.md` |
| `kalimdor-miniapp/**` | `sample.md` / `auth.md` |
| `kalimdor-framework/**/*{Utils,Helper}.java`、`kalimdor-starters/**/*{Utils,Util,Coder,Helper}.java`、`kalimdor-modules/**/*Utils.java` | `framework-utils.md`（补方法名） |

## F 编号

`F-{AUTH|SYS|INFRA|SAMPLE|MEMBER}-{三位序号}`。不复用、不重排。

## 章节回写

与 CONVENTIONS §6 硬约束一致：DO → sql+§3；接口 → §4§5；规则 → §2；端侧 → §5；错误码 → §6；§8 记 CH。
