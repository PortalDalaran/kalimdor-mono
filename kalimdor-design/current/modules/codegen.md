# 代码生成（kalimdor-codegen）设计文档

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-15 |
| 实现状态 | 已实现 |
| 代码基线 | kalimdor-server/kalimdor-modules/kalimdor-codegen |

## 0. 阅读指引

改生成逻辑前读 §2 与 §3。**模板就是金样例本身**，所以改 `kalimdor-sample` 的写法等于改模板，
不要在本模块里另存一份代码模板。

## 1. 模块职责与边界

按 `kalimdor-sample` 的三端竖切产出新业务实体的源码文本：后端模块（含 pom）、
管理端 api/views、小程序 services/pages，外加菜单权限 SQL 与待办清单。

不落盘、不改数据库、不碰 Git：产物只是 `路径 → 源码` 的映射，由调用方（Agent 或 CLI）自行写入。

## 2. 功能需求说明

### 2.2 功能清单

| 编号 | 功能 | 入口 | 状态 |
|---|---|---|---|
| F-CODEGEN-001 | 列出金样例模板文件清单 | MCP `codegen_list_golden_sample` | 已实现 |
| F-CODEGEN-002 | 生成新实体三端源码 | MCP `codegen_scaffold_entity` | 已实现 |
| F-CODEGEN-003 | 不启服务预览产物 | `scripts/tools/CodegenPreview.java` | 已实现 |

### 2.3 业务规则

- 入参不合约定直接抛异常，不做静默兜底（`CodegenSpec` 的紧凑构造器校验）
- `module` 不允许叫 `sample`
- 生成前必须能读到仓库源码：`kalimdor.codegen.repo-root`，留空则从工作目录向上探测

## 3. 领域模型

无表。核心类型：

| 类型 | 职责 |
|---|---|
| `CodegenSpec` | 入参与校验，派生 `permissionPrefix` / `urlPath` / 大小写变体 |
| `GoldenSampleCodegen` | 收集模板文件、重写路径与内容、产出菜单 SQL 与待办；仅用 JDK API |
| `CodegenResult` | `files` / `menuSql` / `nextSteps` |

### 3.1 模板文件收集范围

| 来源 | 规则 |
|---|---|
| `kalimdor-sample/**` | 文件名含 `SampleItem`、或 `pom.xml`、或 `ErrorCodeConstants.java` |
| `admin-ui/src/{api,views}/sample/**` | 整棵树 |
| `miniapp/pages/sample/**`、`miniapp/services/sample.ts` | 整棵树 |

`member_*` 相关文件属于金样例与 auth 的联动示例，不参与实体生成；
`ErrorCodeConstants` 会剔除 `MEMBER_` 三条只留实体自己那条。

### 3.2 替换规则

顺序敏感，先长后短：`kalimdor-sample` → `kalimdor-{module}`、`kalimdor.sample` → 包名、
`SampleItem` → `{Entity}`（含 camel 与 UPPER_SNAKE 变体）、`sample_item` → `{table}`、
`sample:item` → 权限前缀、`/sample/item` → URL、`示例内容` → `{displayName}`、
`1_001_001` → `{errorCodeGroup}`，最后才把词边界上的裸 `sample` 换成模块名。
含「金样例」的整段括注会被删掉——那种提示只在样例里成立。

## 4. 接口设计

MCP 工具（`/mcp-api`，`@McpModule("codegen")`，风险等级 SAFE，要求已认证）：

| 工具 | 说明 |
|---|---|
| `codegen_list_golden_sample` | 返回模板文件的仓库相对路径列表 |
| `codegen_scaffold_entity` | 入参 module / entity / table / resource / displayName / errorCodeGroup |

## 5. 端侧实现

无页面。CLI：`scripts/tools/CodegenPreview.java`（`--out <目录>` 可落盘到仓库外比对）。

## 6. 字典与错误码

无。

## 7. 已知缺口

- 生成的 Java import 顺序按金样例原样搬运，新包名可能不在字母序位置上，交给 IDE 整理
- 字段集固定跟随 `SampleItemDO`（title/summary/content/coverUrl/sort/status），
  业务字段需生成后自行增删，再跑 `DdlExporter` 出建表脚本

## 8. 变更记录

### CH-20261208-01（2026-12-08）

**新增**：公开基线。按金样例做标识符替换，一次产出三端竖切。生成规则以代码为准。
