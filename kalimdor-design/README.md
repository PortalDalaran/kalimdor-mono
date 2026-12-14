# Kalimdor 设计文档

**版本**：v1.0  
**日期**：2026-09-11

本库是 Kalimdor 脚手架的唯一事实源。入口：

- [CONVENTIONS.md](CONVENTIONS.md) — 写法与 AI 操作步骤
- [current/00-overview.md](current/00-overview.md) — 总设计
- [current/framework-utils.md](current/framework-utils.md) — 后端工具类索引
- [current/ui-visual.md](current/ui-visual.md) — 界面视觉（星光之地；小程序令牌源，管理端映射）
- [current/modules/](current/modules/) — 模块文档
- [current/sql/](current/sql/) — 建表脚本与基线种子
- [topics/](topics/) — 方案草案。谈定之前不算数。公开基线不附带过程稿
- `history/` — 只读留档，不再改

阅读顺序：运行代码 → `current/` → `topics/` → `history/`；文档与代码冲突时以代码为准，再把 `current/` 改回来。详见 [CONVENTIONS.md](CONVENTIONS.md) 第 1、2 节。

## 建库顺序

```
system.sql -> infra.sql -> auth.sql -> sample.sql -> quartz.sql -> 00-baseline-seed.sql
```

`system/infra/auth.sql` 由 `scripts/tools/DdlExporter.java` 从 DO 源码生成，
`00-baseline-seed.sql` 由 `scripts/tools/gen-seed.ps1` 生成（菜单权限码取自后端 `@PreAuthorize`），
两者都不要手改，改了 DO 或权限码就重跑。`sample.sql` 是手写的范例脚本。

种子不含任何口令与密钥：管理员口令用 `scripts/hash-password.ps1` 自行生成后回填，
OAuth2 客户端 secret 需替换占位符，详见种子文件头。

| 模块 | 文档 | 代码 |
|---|---|---|
| auth | [auth.md](current/modules/auth.md) | `kalimdor-auth` |
| system | [system.md](current/modules/system.md) | `kalimdor-system` |
| infra | [infra.md](current/modules/infra.md) | `kalimdor-infra` |
| sample | [sample.md](current/modules/sample.md) | `kalimdor-sample`（范例） |
| codegen | [codegen.md](current/modules/codegen.md) | `kalimdor-codegen`，入口 `scripts/tools/Codegen.java` |
