# 范例（kalimdor-sample）设计文档

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-11 |
| 实现状态 | 已实现 |
| 代码基线 | kalimdor-sample + admin-ui sample + miniapp sample |

## 0. 阅读指引

**AI 新增任何业务实体前必读本文与代码范例。** 只许抄本模块写法。

## 1. 模块职责与边界

- `sample_item`：示例内容 CRUD（管理端）+ 已发布列表/详情（小程序）
- `member_info`：C 端会员，供 auth 经 `MemberAuthApi` 调用
- 不承载真实业务语义

## 2. 功能需求说明

### 2.1 角色

运营（管理端）、访客/会员（小程序）

### 2.2 功能清单

| 编号 | 功能 | 角色 | 端 | 状态 |
|---|---|---|---|---|
| F-SAMPLE-001 | 示例内容管理 CRUD | 运营 | 管理端 | 已实现 |
| F-SAMPLE-002 | 已发布列表示例 | 访客 | 小程序 | 已实现 |
| F-SAMPLE-003 | 已发布详情 | 访客 | 小程序 | 已实现 |
| F-MEMBER-001 | 会员账号（手机/微信） | 系统 | — | 已实现 |

### 2.3 业务规则

- `status=0`（`CommonStatusEnum.ENABLE`）才对小程序可见
- 手机号 SM4 存储；按手机号查询须先加密

### 2.4 状态机

| 状态 | 含义 |
|---|---|
| 0 | 启用 / 已发布（小程序可见） |
| 1 | 停用 / 草稿（小程序不可见） |

## 3. 领域模型

### 3.1 表清单

| 表 | 说明 |
|---|---|
| sample_item | 示例内容 |
| member_info | 会员 |

### 3.2 字段（sample_item）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint | PK |
| title | varchar(100) | 标题 |
| summary | varchar(500) | 摘要 |
| content | text | 正文 |
| cover_url | varchar(512) | 封面 |
| sort | int | 排序 |
| status | tinyint | 状态 |
| + TenantBaseDO 审计字段 | | |

详见 `current/sql/sample.sql`。

## 4. 接口设计

### admin（F-SAMPLE-001）

| 方法 | 路径 | 权限 |
|---|---|---|
| POST | /admin-api/sample/item/create | sample:item:create |
| PUT | /admin-api/sample/item/update | sample:item:update |
| DELETE | /admin-api/sample/item/delete | sample:item:delete |
| GET | /admin-api/sample/item/get | sample:item:query |
| GET | /admin-api/sample/item/page | sample:item:query |

### miniapp

| 方法 | 路径 | F |
|---|---|---|
| GET | /miniapp-api/sample/item/list | F-SAMPLE-002 |
| GET | /miniapp-api/sample/item/get | F-SAMPLE-003 |

## 5. 端侧实现

| 端 | 路径 | 状态 |
|---|---|---|
| admin-ui | views/sample/item/index.vue + SampleItemForm.vue | 已实现 |
| admin-ui | api/sample/item/index.ts（导出 entity） | 已实现 |
| miniapp | pages/sample/list + detail；services/sample.ts | 已实现 |

本模块同时是 codegen 的模板来源：改这里的写法等于改生成结果，命名务必保持
`SampleItem` / `sample_item` / `sample:item` / `示例内容` 一致，详见 [codegen.md](codegen.md) §3.2。

## 6. 字典与错误码

| 错误码 | 含义 |
|---|---|
| 1_001_001_001 | 示例内容不存在 |
| 1_001_002_001 | 会员不存在 |
| 1_001_002_002 | 手机号已被占用 |
| 1_001_002_003 | 账号禁用 |

## 7. 已知缺口

无。

## 8. 变更记录

### CH-20261208-01（2026-12-08）

**新增**：公开基线。`sample_item` / `member_info` 金样例三端竖切与代码一致。

### CH-20261214-07（2026-12-14）

**变更**：中文专名改为「范例」。种子菜单目录、表注释与三端注释同步。英文仍称 Golden Sample，模块名 `sample`、表 `sample_item`、显示名「示例内容」不变。已写入的变更记录不改写。
