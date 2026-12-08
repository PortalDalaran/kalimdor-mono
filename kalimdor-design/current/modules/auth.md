# 认证（kalimdor-auth）设计文档

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-11 |
| 实现状态 | 已实现（管理端 + 小程序登录） |

## 0. 阅读指引

AI 改登录/令牌前读 §2、§4。

## 1. 模块职责与边界

登录、登出、刷新令牌、验证码、OAuth2、小程序会员认证。不存业务实体；会员数据经 `MemberAuthApi`（sample）。

## 2. 功能需求说明

### 2.2 功能清单

| 编号 | 功能 | 端 | 状态 |
|---|---|---|---|
| F-AUTH-001 | 管理端账号密码登录 | 管理端 | 已实现 |
| F-AUTH-002 | 小程序短信登录/注册 | 小程序 | 已实现 |
| F-AUTH-003 | 小程序微信登录 | 小程序 | 已实现 |

### 2.3 业务规则

- 小程序令牌用户类型 `MINI_APP`
- 短信场景码 11–14

## 3. 领域模型

无自有业务表。OAuth2 与登录日志共 9 张内部表，见 `current/sql/auth.sql`；
管理端登录发令牌依赖 `auth_oauth2_client` 中 `client_id = default` 的记录（基线种子已建）。

## 4. 接口设计

### admin

| 路径 | 说明 | F |
|---|---|---|
| POST /admin-api/auth/login | 登录 | F-AUTH-001 |

### miniapp

| 路径 | 说明 | F |
|---|---|---|
| POST /miniapp-api/member/auth/send-sms-code | 发短信 | F-AUTH-002 |
| POST /miniapp-api/member/auth/login-sms | 短信登录 | F-AUTH-002 |
| POST /miniapp-api/member/auth/login-wechat | 微信登录 | F-AUTH-003 |
| POST /miniapp-api/member/auth/logout | 登出 | F-AUTH-002 |

## 5. 端侧实现

| 端 | 页面 | 状态 |
|---|---|---|
| admin-ui | Login | 已实现 |
| miniapp | pages/auth/login | 已实现 |

## 6. 字典与错误码

见 auth `ErrorCodeConstants`。

## 7. 已知缺口

基地端 MerchantAuth 已从脚手架移除。

## 8. 变更记录

### CH-20261208-01（2026-12-08）

**新增**：公开基线。登录、OAuth2 与小程序会员登录与代码一致。种子里的 OAuth2 客户端 secret 是占位符，启用前必须替换。
