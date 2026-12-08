# kalimdor-site

Kalimdor 对外介绍站：静态 H5，拆成三个页面。

- `index.html` — **Kalimdor-Mono 脚手架**（站点首页）：首屏主张、三类场景、五步用法、仓库目录树、SCDD 收束。
- `framework.html` — **Kalimdor 框架**：六件事已做完、12 块能力、三类入口、管理端与小程序、9 个 MCP 工具、边界。
- `cooperation.html` — **商务合作**：承接旧系统整体替换。首屏一条主张、六项提升、替换四步与交付物、按阶段交付与边界、五条问答与联系。

三页共用顶栏与页脚，皮肤分两套：框架页与脚手架页同用一套纸面配色（暖白纸 `--f-paper`、石墨字、赭石 `--f-accent` 作记号），差别在字体与排布——框架页宋体标题、通栏表，脚手架页黑体标题、等宽编号与命令。合作页沿用框架页那套纸面皮肤（根类 `page--frame page--coop`），只把栏宽收到 1080，读起来更像一份报价说明。

顶栏提供「脚手架 / 框架 / 合作」页面切换，每页保留自己的锚点导航。英文版在 `en/` 下，顶栏「EN / 中文」切到同一页：

- `en/index.html` — scaffold
- `en/framework.html` — framework
- `en/cooperation.html` — partnership

不接登录、不调业务 API，也不是事实源。端口和模块边界以 [`kalimdor-design/current/00-overview.md`](../kalimdor-design/current/00-overview.md) 为准。

中文文案在 `src/content.ts`，英文在 `src/locales/en.ts`。三个页面入口在 `src/pages/`（`MonoPage.vue` 对应 `index.html` / `main.ts`，`FrameworkPage.vue` 对应 `framework.html` / `framework.ts`，`CooperationPage.vue` 对应 `cooperation.html` / `cooperation.ts`）。`html lang` 决定渲染哪一套。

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

`pnpm build` 分三步：`vite build` 出三页与静态资源 → `vite build --config vite.config.ssr.ts` 把
`src/entry-server.ts` 打成 `dist-ssr/entry-server.js`（中间产物，不入库）→ `scripts/prerender.mjs`
用 `@vue/server-renderer` 渲染整页正文，写进 `dist/` 与 `dist/en/` 下六个 HTML 的 `#app`。

所以产物 HTML 里直接带正文与 `h1/h2`，不执行 JS 的爬虫也能读到全部文案；浏览器端脚本挂载时先清空
`#app` 再接管交互。要单独重跑第三步：`pnpm prerender`（需先有 `dist-ssr` 产物）。

视觉以 [`kalimdor-design/current/ui-visual.md`](../kalimdor-design/current/ui-visual.md) 为准。
