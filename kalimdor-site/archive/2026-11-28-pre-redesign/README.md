# kalimdor-site

Kalimdor 对外介绍站：静态 H5，拆成两个页面。

- `index.html` — **Kalimdor 框架**：六件事已做完、12 块能力、三类入口、管理端与小程序、9 个 MCP 工具、边界。
- `mono.html` — **Kalimdor-Mono 脚手架**：六类使用场景、四步走完、仓库、设计理念、上手。

顶栏提供「框架 / 脚手架」页面切换，每页保留自己的锚点导航。

不接登录、不调业务 API，也不是事实源。端口和模块边界以 [`kalimdor-design/current/00-overview.md`](../kalimdor-design/current/00-overview.md) 为准。

文案集中在 `src/content.ts`，两个页面入口在 `src/pages/`（`FrameworkPage.vue` / `MonoPage.vue`）。

```bash
pnpm install
pnpm dev
# http://localhost:10102
```

构建：

```bash
pnpm build
pnpm preview
```

这是改版前的留档。当前站的视觉以 [`kalimdor-design/current/ui-visual.md`](../../../kalimdor-design/current/ui-visual.md) 为准。
