# Kalimdor 总体设计

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-11 |
| 代码基线 | kalimdor-mono |
| 文档覆盖 | auth / system / infra / sample |

## 0. 阅读指引

- 人：读 §1–§5 了解边界  
- AI：改模块前读对应 `modules/*.md`；新功能只许抄 `sample`；写辅助逻辑前读 [framework-utils.md](framework-utils.md)

## 1. 产品定位

面向 AI coding 的可信全栈脚手架，不含具体行业业务。

## 2. 仓库与运行时

- 仓库目录：`kalimdor-mono`
- 本地端口约定：

| 端 | 端口 | 说明 |
|---|---|---|
| 管理后台 `kalimdor-admin-ui` | **10100** | Vite `VITE_PORT` |
| 后端 `kalimdor-server` | **10101** | `application-local` / `application-dev` |
| 介绍站 `kalimdor-site` | **10102** | 对外静态 H5，不接 API |

- `kalimdor-admin-ui` → `/admin-api`（`VITE_BASE_URL` → `http://localhost:10101`）
- `kalimdor-miniapp` → `/miniapp-api`（默认 `http://localhost:10101/miniapp-api`）

## 3. 技术栈

Java 25 / Spring Boot 3.5 / MyBatis-Plus / Redis / Vue3 / Element Plus / 原生微信小程序

## 4. 后端模块

| 模块 | 职责 | 文档 |
|---|---|---|
| auth | 登录 / OAuth2 / 小程序会员登录 | auth.md |
| system | 用户角色菜单字典租户 | system.md |
| infra | 文件短信配置日志 | infra.md |
| sample | 范例 + member_info | sample.md |
| codegen | 按范例产出新实体三端源码，入口 `scripts/tools/Codegen.java`，不进运行时 | codegen.md |

## 5. 端

管理端 + 小程序 + 对外介绍站（`kalimdor-site`，纯静态，不进入三个 API 面）。  
API 面只有三个，由 `WebProperties` 按 controller 包映射：

| 前缀 | controller 包 | 用户类型 |
|---|---|---|
| `/admin-api` | `**.controller.admin.**` | ADMIN |
| `/miniapp-api` | `**.controller.miniapp.**` | MINI_APP |
| `/mcp-api` | `**.controller.mcp.**` | MCP |

新增第四个 API 面前先改本表与 `WebProperties`，不要另起 controller 包。

## 6. 跨模块约定

auth 通过 `sample.api.member.MemberAuthApi` 读写会员；业务模块只依赖 `*-api`。

后端工具类（framework、starters、业务模块里的 Utils / Helper / Coder）见 [framework-utils.md](framework-utils.md)。写辅助逻辑前先查这张表，签名以类源码为准。

## 7. 核心链路

管理端登录 → 系统管理；小程序短信登录 → sample 列表/详情。

## 8. 已定决策

- 新功能范例是 `sample_item`，不是 system/notice  
- Mapper 禁止注解 SQL  
- API 前缀由 WebProperties 按 controller 包映射
- 对外介绍站独立为 `kalimdor-site/`，不复用管理端布局、不调业务 API
- 界面视觉以 `current/ui-visual.md` 为准：品牌 **星光之地**；小程序令牌源；管理端 classic 壳；介绍站 H5 长页同色
- 本地依赖镜像以仓库根 `docker-compose.yml` 为准：MySQL `8.0.44`、Redis `8.10.2`

## 9. 尚未建设

- 覆盖率数字门禁（前后端都只出报告）——暂缓

## 10. 变更记录

### CH-20261214-08（2026-12-14）

**变更**：仓库根 `docker-compose.yml` 的镜像固定为 `mysql:8.0.44` 与 `redis:8.10.2`。README、AGENTS.md、CLAUDE.md 与介绍站起手步骤与此一致。

### CH-20261214-07（2026-12-14）

**变更**：中文专名由「金样例」改为「范例」。菜单目录与现行文档同步。见 [sample.md](modules/sample.md) CH-20261214-07。

### CH-20261214-06（2026-12-14）

**变更**：代码生成 CLI 改名为 `scripts/tools/Codegen.java`。介绍站中英文文案与页面说明改为同一入口。见 [codegen.md](modules/codegen.md) CH-20261214-06。

### CH-20261214-05（2026-12-14）

**删除**：代码生成不再提供 MCP。launcher 去掉 `kalimdor-codegen` 依赖。生成只走 CLI。当时文件名是 `scripts/tools/CodegenPreview.java`，后改名为 `Codegen.java`，见 CH-20261214-06 与 [codegen.md](modules/codegen.md)。

### CH-20261213-01（2026-12-13）

**变更**：管理端可签发自己的智能体令牌。列表打码，明文只在签发时出现一次。详见 [auth.md](modules/auth.md) F-AUTH-004。

### CH-20261211-01（2026-12-11）

**新增**：后端工具类索引 [framework-utils.md](framework-utils.md)。framework、starters 与业务模块里的 Utils / Helper / Coder 只记场景、类和方法名，签名以源码为准。

### CH-20261208-01（2026-12-08）

**新增**：公开基线。总设计、五份模块文档、视觉令牌与建表脚本与仓库代码一致。
