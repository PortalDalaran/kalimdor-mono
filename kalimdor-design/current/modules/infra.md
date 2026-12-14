# 基础设施（kalimdor-infra）设计文档

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-11 |
| 实现状态 | 已实现 |

## 1. 模块职责

文件、配置、短信、API 访问日志、错误日志、WebSocket 等。

## 2. 功能清单（摘要）

| 编号 | 功能 | 状态 |
|---|---|---|
| F-INFRA-001 | 文件上传下载 | 已实现 |
| F-INFRA-002 | 短信验证码 | 已实现 |

## 4. 接口

访问日志、错误日志的管理端接口：

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/admin-api/infra/access-log/page` | `infra:access-log:query` |
| GET | `/admin-api/infra/access-log/export-excel` | `infra:access-log:export` |
| GET | `/admin-api/infra/error-log/page` | `infra:error-log:query` |
| PUT | `/admin-api/infra/error-log/update-status` | `infra:error-log:update-status` |
| GET | `/admin-api/infra/error-log/export-excel` | `infra:error-log:export` |

## 5. 端侧实现

| 菜单 | 页面 | 客户端 |
|---|---|---|
| 访问日志 | `views/infra/apiAccessLog/index.vue` | `api/infra/apiAccessLog` |
| 错误日志 | `views/infra/apiErrorLog/index.vue` | `api/infra/apiErrorLog` |

## 8. 变更记录

### CH-20261214-01（2026-12-14）

**变更**：管理端访问日志、错误日志改为请求 `/infra/access-log`、`/infra/error-log`，权限码与 `AccessLogController`、`ErrorLogController` 一致。原先请求 `/infra/api-access-log`、`/infra/api-error-log`，后端没有这两个映射，分页被当成静态资源。

### CH-20261208-01（2026-12-08）

**新增**：公开基线。文件、短信、配置与定时任务与代码一致。建表脚本见 `current/sql/infra.sql`。
