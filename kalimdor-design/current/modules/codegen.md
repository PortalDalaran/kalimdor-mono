# 代码生成（kalimdor-codegen）设计文档

| 项 | 值 |
|---|---|
| 版本 | 1.0.0 |
| 日期 | 2026-09-15 |
| 实现状态 | 已实现 |
| 代码基线 | kalimdor-server/kalimdor-modules/kalimdor-codegen |

## 0. 阅读指引

改生成逻辑前读 §2 与 §3。**模板就是范例本身**，所以改 `kalimdor-sample` 的写法等于改模板，
不要在本模块里另存一份代码模板。

## 1. 模块职责与边界

按 `kalimdor-sample` 的三端竖切产出新业务实体的源码文本：后端模块（含 pom）、
管理端 api/views、小程序 services/pages，外加菜单权限 SQL 与待办清单。

不落盘、不改数据库、不碰 Git：产物只是 `路径 → 源码` 的映射，由 CLI 调用方自行写入。
本模块不进 launcher，运行中的服务没有代码生成接口。

## 2. 功能需求说明

### 2.2 功能清单

| 编号 | 功能 | 入口 | 状态 |
|---|---|---|---|
| F-CODEGEN-001 | 列出范例模板文件清单 | MCP `codegen_list_golden_sample` | 已删除 |
| F-CODEGEN-002 | 经 MCP 生成新实体三端源码 | MCP `codegen_scaffold_entity` | 已删除 |
| F-CODEGEN-003 | 按范例生成三端源码 | `scripts/tools/Codegen.java` | 已实现 |

### 2.3 业务规则

- 入参不合约定直接抛异常，不做静默兜底（`CodegenSpec` 的紧凑构造器校验）
- `module` 不允许叫 `sample`
- 生成前必须能读到仓库源码：从进程工作目录向上探测，直到同时存在 `kalimdor-server` 与 `kalimdor-admin-ui`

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

`member_*` 相关文件属于范例与 auth 的联动示例，不参与实体生成；
`ErrorCodeConstants` 会剔除 `MEMBER_` 三条只留实体自己那条。

### 3.2 替换规则

顺序敏感，先长后短：`kalimdor-sample` → `kalimdor-{module}`、`kalimdor.sample` → 包名、
`SampleItem` → `{Entity}`（含 camel 与 UPPER_SNAKE 变体）、`sample_item` → `{table}`、
`sample:item` → 权限前缀、`/sample/item` → URL、`示例内容` → `{displayName}`、
`1_001_001` → `{errorCodeGroup}`，最后才把词边界上的裸 `sample` 换成模块名。
含「范例」的整段括注会被删掉——那种提示只在样例里成立。

## 4. 接口设计

无 HTTP、无 MCP。唯一入口是 CLI。先在仓库根执行 `mvn -q -DskipTests install`，再：

```text
java -cp kalimdor-server/kalimdor-modules/kalimdor-codegen/target/classes \
     scripts/tools/Codegen.java <module> <Entity> <table> <resource> <显示名> <errorCodeGroup> [--out <目录>]
```

默认打印文件清单、菜单 SQL 与待办。`--out` 把源码写到给定目录，不写进仓库源码树。

## 5. 端侧实现

管理端没有代码生成菜单和页面。生成见 §4。

## 6. 字典与错误码

无。

## 7. 已知缺口

- 生成的 Java import 顺序按范例原样搬运，新包名可能不在字母序位置上，交给 IDE 整理
- 字段集固定跟随 `SampleItemDO`（title/summary/content/coverUrl/sort/status），
  业务字段需生成后自行增删，再跑 `DdlExporter` 出建表脚本

## 8. 变更记录

### CH-20261214-07（2026-12-14）

**变更**：生成时删掉的括注由含「金样例」改为含「范例」。`kalimdor-sample` 父 pom 的范例说明放进该括注，新模块描述不再带这个词。

### CH-20261214-06（2026-12-14）

**变更**：CLI 由 `scripts/tools/CodegenPreview.java` 改名为 `scripts/tools/Codegen.java`。行为未改：默认打印清单、菜单 SQL 与待办，`--out` 写到仓库外。§4 写明命令与参数。介绍站中英文改为同一入口。

### CH-20261214-05（2026-12-14）

**删除**：MCP 模块 `codegen` 及工具 `codegen_list_golden_sample`、`codegen_scaffold_entity`。`CodegenMcpAction`、`CodegenProperties` 与对应测试已删除。`.cursor/mcp.json` 去掉 `kalimdor-codegen`。launcher 不再依赖本模块。生成只走 CLI。

### CH-20261208-01（2026-12-08）

**新增**：公开基线。按金样例做标识符替换，一次产出三端竖切。生成规则以代码为准。
