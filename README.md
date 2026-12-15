# Kalimdor

托举代码质量，与 Agent 一起管理数字化世界。

网站：<https://www.kalimdor.top/>

[中文](#中文) · [给 AI 的启动](#给-ai-的启动) · [English](#english) · [Start for an agent](#start-for-an-agent) · [网站](https://www.kalimdor.top/)

---

# 中文

Kalimdor 是一套已经能跑的管理后台框架。Kalimdor-Mono 是建在它上面的 AI 协同开发脚手架。本仓库两者都在：框架负责权限、租户、存储与审计，脚手架负责让人和 Agent 按同一套规范把业务做完。

把仓库交给 AI 时，把下面这段原样贴给它。

## 给 AI 的启动

你拿到的是仓库根目录。目标是把后端和管理端在本机跑起来，并用 `sample_item` 的增删改查证明。先读再改。这一节做完之前不要改业务代码，不要提交口令或密钥。

可以贴给 Agent 的原话：

> 按仓库根 README 的「给 AI 的启动」把 Kalimdor 跑起来。工作目录是仓库根。跑通的标准是：后端 10101、管理端 10100、账号 admin 能登录、`sample_item` 能增删改查。不要改业务代码，不要提交口令。进程留着，不要在结束时关掉。Windows 上先提示用户安装 WSL2，优先 WSL 3.0.5.0，离线包用本节的直链；装好并重开终端后，再用 WSL2 后端装 Docker。不要静默安装。

先读这四份，再执行命令：

- [AGENTS.md](AGENTS.md)、[CLAUDE.md](CLAUDE.md)
- [kalimdor-design/README.md](kalimdor-design/README.md)、[kalimdor-design/CONVENTIONS.md](kalimdor-design/CONVENTIONS.md)

环境：Java 25、Maven、pnpm、Docker。`java -version` 必须是 25。缺 Java、Maven 或 pnpm 就停下来说明缺什么，不要换一套运行时。

Windows 上初始化时，先提示用户安装 WSL2，优先用 WSL 3。在 PowerShell 执行 `wsl --status` 和 `wsl --version`。没有 WSL、默认版本不是 2、`wsl --version` 跑不了，或版本低于 3.0 时，停下来把离线包交给用户：[wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi)（367788032 字节）。安装需要管理员权限，可能要重启，不要静默安装。请用户装完并重开终端后再继续。已经有能用的 WSL2、版本低于 3 时，同样给出这个离线包，提示换成 3.0.5.0；用户明确说沿用当前版本，再继续。Mac 不装这份 WSL。WSL 就绪后安装 Docker Desktop，后端用 WSL2。没有 `docker`，或 `docker compose` 拉不到镜像时，再按 [CLAUDE.md](CLAUDE.md)「国内环境：Docker 与镜像」处理。

1. **对齐数据库，不要新造第三套配置。** 先读 `kalimdor-server/kalimdor-launcher/src/main/resources/application-local.yaml` 里的数据源和 Redis，试连。连得上就用它，不要改。连不上再在仓库根执行 `docker compose up -d`，等到 `kalimdor-mysql`、`kalimdor-redis` 都是 healthy，然后把 yaml 改成与 `docker-compose.yml` 一致：MySQL `localhost:8106`、库 `kalimdor`、用户 `root`、密码 `kalimdor`；Redis `localhost:8100`、无密码。无密码时删掉或注释 `spring.data.redis.password`，并注释 Redisson 的 `password` 行，不要写成空字符串。`application.yaml` 的 profile 已是 `local`，不要再加一套 profile。口令只留在本地 yaml，不要写进提交说明。
2. **空库才导入。** 库里已有 `system_users` 就跳过。否则按这个顺序导入 `kalimdor-design/current/sql/`，脚本是 `CREATE TABLE IF NOT EXISTS`，可以重跑：

   ```powershell
   $files = @("system.sql","infra.sql","auth.sql","sample.sql","quartz.sql","00-baseline-seed.sql")
   foreach ($f in $files) {
     Get-Content "kalimdor-design/current/sql/$f" -Raw |
       docker exec -i kalimdor-mysql mysql -uroot -pkalimdor --default-character-set=utf8mb4 kalimdor
   }
   ```

   若第 1 步连的不是 compose 里的库，把命令里的主机、库名、账号换成 yaml 里的那一套。
3. **编译，再设口令。** 在 `kalimdor-server` 执行 `mvn clean install -DskipTests`。口令长度 4–16 位（登录接口会拒更长的）。然后在仓库根：

   ```powershell
   ./scripts/hash-password.ps1 'admin1234'
   ```

   把打印出的哈希写进库，不要写进文件：

   ```sql
   UPDATE system_users SET password = '<哈希>' WHERE username = 'admin';
   UPDATE auth_oauth2_client SET secret = '<强随机值>' WHERE client_id IN ('default','mcp');
   ```

   种子里的 `secret` 是占位符 `CHANGE-ME-BEFORE-USE`，不换的话登录发令牌会失败。
4. **要自己用接口冒烟，就关掉本地验证码。** 仓库默认 `kalimdor.captcha.enable: true`，滑块验证码过不了无头请求。只在 `application-local.yaml` 把该项改为 `false`，并在 `kalimdor-admin-ui/.env.local` 写 `VITE_APP_CAPTCHA_ENABLE = false`。`.env.local` 不入库。人要用浏览器点滑块时，两处都保持 `true`。
5. **启动两个进程，留着。** 后端在 `kalimdor-server/kalimdor-launcher` 执行 `mvn spring-boot:run`，等到 `10101` 可连。管理端：没有 `.env.local` 时才 `cp .env.example .env.local`（已有就不要覆盖），然后 `pnpm install && pnpm local`，端口 `10100`。不要 `cd` 进 `target` 再 `java -jar`。小程序和介绍站这一步不要起，除非用户另外要求。
6. **用接口证明，不要只看端口。** 登录不带 `tenant-id`。之后的业务请求带 `Authorization: Bearer <accessToken>` 和 `tenant-id: 1`。

   ```http
   POST http://localhost:10101/admin-api/auth/login
   {"username":"admin","password":"admin1234"}
   ```

   响应里取出 `data.accessToken`，再：

   ```http
   POST http://localhost:10101/admin-api/sample/item/create
   {"title":"ai-smoke","status":0}

   GET http://localhost:10101/admin-api/sample/item/page?pageNo=1&pageSize=10
   ```

   两条都返回成功码 `0`，分页里能看到刚建的记录，才算跑通。然后向用户报告：两个地址、登录账号、验证码是否被你关掉、进程没有关。

改业务代码之后的完成线才是 `scripts/verify.ps1`（或 `scripts/verify.sh`）。四步任一失败即非 0。验收不覆盖介绍站。

## Kalimdor-Mono

**AI 协同开发脚手架。Agent 时代的代码底座。**

在 Kalimdor 管理后台做完 Vibe Coding 实践之后，结合 SCDD 闭环开发范式，以稳定和可信为目标搭出来的开发脚手架。

三件事把它和其他模板分开：

| | |
|---|---|
| **SCDD 闭环开发范式**（自创） | Spec-Code Dual-loop Development：规范驱动代码，代码回证规范。方案、文档、代码保持一致，AI 的产出约束在规范内。 |
| **协作共享上下文** | 需求、设计与代码按规范落到指定目录，随变更提交 Git。人和 Agent 从同一份上下文取事实，不各写各的写法。 |
| **系统开放 Agent 入口** | Agent 经 MCP 接入，按权限收窄到模块、资源、动作；风险分级，数据留在业务系统。 |

### 三类使用场景

不管你是程序员、产品经理，还是刚上手 Vibe Coding 的人，落到手上都是三件事：把项目起起来，让代码可控，把系统接给 AI。

**从 0 起一个全栈项目。** 新建项目时，后端骨架、管理端页面、小程序入口往往要分别搭建，端口、接口前缀、鉴权方式各定一套，三端还没联通，业务还没开始写。这里一个仓库同时拉起三端：后端 `10101`，管理端 `10100`，小程序走 `/miniapp-api`。登录、权限、租户与审计由 starter 提供，接入即用。代价是代码按既定分层存放，越层调用过不了验收。项目从第一天起进入业务开发。

**生成的代码可控。** 同一项目里并存 AI 生成与手写两种写法时，命名、分层、错误码对不齐，评审很难判断哪一处差异是合理的。这里把一份能跑通的代码当模板：范例 `kalimdor-sample` 三端齐备，接口、页面、错误码照它走。新实体由 `scripts/tools/Codegen.java` 出骨架，写完跑验收。模板管骨架和写法，业务逻辑还得自己写。新成员与 AI 的产出有共同参照。

**给系统插上 AI 的翅膀。** 数据若只留在业务页面里，运营取一个数要提需求、等排期、再核对口径，合同与表格只能逐条录入。这里把实体的读与写开放为 MCP 接口，沿用同一套权限码：Agent 取数时当场组合、计算并写回，资料按字段抽取后落库。权限范围与审计规则对 Agent 与员工一致，越权访问会被拦下。员工与 Agent 使用同一套数据、同一套权限。

### 如何使用

从仓库拉下来算起，五步走完第一个业务。前三步把环境和理解对齐，后两步交给 Agent 往前推。

```bash
git clone <repo> kalimdor-mono          # 拉下来
# Windows：先装 WSL2，优先 WSL 3.0.5.0
# 离线包 https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi
docker compose up -d                     # MySQL 8106 · Redis 8100
scripts/verify.ps1                       # 四步任一失败即非 0
```

1. **拉下来。** 克隆仓库。Windows 先装 WSL2，优先 WSL 3，离线包 [wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi)（367788032 字节），Docker Desktop 用 WSL2 后端。然后起 MySQL 与 Redis，先跑一次验收。四步都过，环境就是干净的；哪一步红，先修环境，再写代码。本地能编译、能建库。
2. **交给 Agent。** 把仓库根目录开进一个能读文件的 Agent，把上文「给 AI 的启动」里那段原话贴给它。它会先读 [AGENTS.md](AGENTS.md)、[CLAUDE.md](CLAUDE.md) 与 [kalimdor-design/README.md](kalimdor-design/README.md)，再把后端和管理端拉起来。Agent 手里有同一份规范。
3. **跑通 demo。** 起后端 `10101`、管理端 `10100`，把 sample 模块点开，列表、新增、编辑走一遍。`sample_item` 能增删改查，说明环境和理解对得上。登录后左侧应能看到「系统管理」「基础设施」「范例」。
4. **讲场景。** 用人话告诉它：谁、在什么情况下、要做什么、想拿到什么结果。例如「采购员月底要把一批合同录进系统，编号在扫描件上」。它写进 `kalimdor-design/topics`，出带版本的需求、原型、设计文档与实施计划，你拍板。
5. **照着做。** 按计划往下：用 `scripts/tools/Codegen.java` 生成骨架、补业务逻辑、挂菜单建表、跑验收四步。每一步都由验收收口，改完的东西回证到文档，版本跟着升。得到一个能上线的实体。

验收不覆盖介绍站。改 `kalimdor-site` 要单独跑 `vue-tsc --noEmit` 与 `vite build`。任务未跑通 `scripts/verify` 不算完成。

### 仓库

一个仓库，六个目录，端口固定。

```
kalimdor-mono/
├── kalimdor-server/     # 四层：framework / starters / modules / launcher
├── kalimdor-admin-ui/   # 管理端，10100
├── kalimdor-miniapp/    # 原生微信小程序
├── kalimdor-site/       # 介绍站，10102
├── kalimdor-design/     # 设计事实源与基线 SQL
└── scripts/             # verify / create-module / hash-password / tools
```

| | |
|---|---|
| 入口 | `/admin-api` · `/miniapp-api` · `/mcp-api` |
| 验收 | `scripts/verify.ps1`，四步 |
| 规范 | `kalimdor-design/current` |

介绍站不接登录、不调业务 API，也不是事实源；线上地址 <https://www.kalimdor.top/>。端口和模块边界以 [kalimdor-design/current/00-overview.md](kalimdor-design/current/00-overview.md) 为准。文档与代码冲突时以代码为准。

### SCDD 闭环开发范式

Spec-Code Dual-loop Development（自创）。规范驱动代码，代码回证规范；方案、文档、代码保持一致，AI 的产出约束在规范内。

1. **成方案。** 与 AI 多轮会话形成 topic，拍板后生成带版本的需求、原型、设计文档与实施计划。
2. **按计划编码。** 结合编码规范严格按计划执行；需求、设计与代码落到指定目录，随变更提交 Git。
3. **回证与补细则。** 测试后修复问题、完善需求再改代码，反向补充需求与设计细则。人和 Agent 取同一份上下文。
4. **版本归档。** 大变更升大版本号并保留历史文档，小变更升小版本号。版本号与 Git 提交说明、代码框架版号对齐。

## Kalimdor 框架

权限、租户、存储、短信、第三方登录与 MCP 工具，都已经在仓库里跑着。

| | | |
|---|---|---|
| 版本 | JDK 25 · Spring Boot 3.5 | 管理端 Vue 3.5 · Element Plus 2.14；小程序原生 TypeScript |
| 许可 | MIT | 可商用、可改造，留版权声明即可 |
| 仓库 | 单仓 | 服务端、管理端、小程序 |

### 分层

下面是源码结构，不是部署拓扑。五层结构，三个入口各走一条前缀。

| 层 | | |
|---|---|---|
| L1 入口 | 管理端 `/admin-api` · 小程序 `/miniapp-api` · Agent `/mcp-api` | 前缀由包名决定，加接入端只加一个包 |
| L2 安全切面 | 令牌认证 → RBAC 权限 → 数据权限 → 租户上下文 → 四类日志 | 一次鉴权，四层共用，不在业务里重复写 |
| L3 业务模块 | system · infra · auth · sample，只写这一层 | 业务只依赖 `*-api`，跨模块调用有契约 |
| L4 能力组件 | 12 个 starter 按需引入 | 引哪个用哪个，不引就不加载 |
| L5 基础设施 | MySQL · 达梦 · openGauss · 金仓 · Redis · 对象存储 · Quartz | 换供应商只换实现，核心不动 |

四个业务模块：

| 模块 | 做什么 |
|---|---|
| system | 用户 · 角色 · 菜单 · 部门 · 岗位 · 字典 · 租户（19 个控制器） |
| infra | 文件 · 短信 · 邮件 · 任务 · 日志 · 配置（16 个控制器） |
| auth | 登录 · OAuth2 · 社交 · 小程序会员（11 个控制器） |
| sample | 范例 `sample_item`（2 个控制器） |

12 个 starter：web、security、mybatis、redis、mq、job、websocket、sms、crypt、tenant、dp、mcp。

基础设施还可换到 TDengine，并带对象存储、Quartz 与日志。数据库五个驱动、对象存储与短信多通道、实时通道四个发送器，换供应商时调用方不动。

### 三个支撑

**安全性。** 传输与存储都加密，每一步操作留痕可审计。

- 传输加解密：各端请求解密、响应加密，AES / RSA / SM4 / SM2 可选。
- 存储加密：预定义 5 个处理器按字段加解密，入库即密文。
- 关键信息掩码：7 个内置处理器，按注解对字段做掩码。
- 登录认证：账号密码、短信、社交、小程序微信四类入口；OAuth2 双令牌，MCP 独立令牌类型。
- 访问控制：RBAC 权限、功能权限、数据权限、租户，四层一次判定。
- 审计：操作、登录、接口访问、错误四类日志；MCP 调用另记审计并脱敏。
- 输入防护：XSS 等过滤器与参数校验；禁用注解 SQL。

**稳定性。** 单个点出问题，不等于系统出问题。

- 多实例部署：会话只放 Redis，节点随时增减；定时任务由集群认领，一个任务只在一个节点跑，停机等它收尾。
- 可靠消息：消费确认才删，超时未确认的重投；消息流按容量截断，不会无限增长。
- 隔离与限流：按风险三级各用独立线程池与独立调用配额，一处堵满不外溢，登录态与租户照常透传。
- 依赖与出口：连接池校验、超时重试；统一响应与异常，堆栈不外露，慢 SQL 落日志。

**弹性拓展。** 换供应商、加接入端、加模块，不动核心。

- 换实现：数据库、对象存储、短信、实时通道都可替换，调用方不动。
- 加接入端：三个前缀由 controller 包名决定，加一个接入端只加一个包。
- 加模块：starter 按需引入，业务模块只依赖别的模块的 `*-api`。
- 加 Agent 工具：工具登记即生效，风险分级、限流、审计随登记一并挂上。

九组功能已经在库里：身份与账号（4 种登录）、组织与权限（7 项）、系统配置（6 项）、消息通知（7 项）、文件与存储（2 项）、任务与通道（3 项）、运维审计（8 项）、多租户（2 项）、开发支撑（9 个工具）。

规模：48 个接口（管理端 44、小程序 4），44 个管理页，4 类日志，7 个掩码处理器，5 个加密处理器。数字以代码为准，改实现时同步改介绍站 `src/content.ts`。

### 本地启动

装环境、起依赖、初始化、改配置、启动。五步之后三端都在本地跑起来。

1. **装环境。** Java 25、MySQL 8.0.44、Redis 8.10.2、Maven、pnpm。`java -version` 显示 25。
2. **起依赖。** Windows 先安装 WSL2，优先用 WSL 3。执行 `wsl --status` 和 `wsl --version`。没有 WSL，或版本低于 3，就下载离线包 [wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi)（367788032 字节），装好并重开终端。Docker Desktop 用 WSL2 后端安装。然后在仓库根执行 `docker compose up -d`。MySQL 在 `8106`，Redis 在 `8100`，库名 `kalimdor`。两个容器是 running。
3. **初始化。** 按顺序导入 `kalimdor-design/current/sql/`：`system.sql` → `infra.sql` → `auth.sql` → `sample.sql` → `quartz.sql` → `00-baseline-seed.sql`。表建完后设管理员口令（脚手架不内置任何口令）：

   ```powershell
   ./scripts/hash-password.ps1 '你的口令'
   ```

   把输出填进 `UPDATE system_users SET password = '<哈希>' WHERE username = 'admin';`，并把 `auth_oauth2_client.secret` 的占位符换成强随机值。管理员账号可以登录。
4. **改配置。** 改 `kalimdor-server/kalimdor-launcher/src/main/resources/application-local.yaml` 里的数据库、Redis 与存储。启动无报错。
5. **启动。**

   ```bash
   cd kalimdor-server && mvn clean install -DskipTests
   cd kalimdor-launcher && mvn spring-boot:run          # 10101
   cd kalimdor-admin-ui && cp .env.example .env.local && pnpm install && pnpm local   # 10100
   ```

   微信开发者工具打开 `kalimdor-miniapp`。介绍站不接后端：`cd kalimdor-site && pnpm install && pnpm dev`，浏览器打开 <http://localhost:10102>。三端都能打开即完成。

`system.sql` / `infra.sql` / `auth.sql` 由 `scripts/tools/DdlExporter.java` 从 DO 生成，`00-baseline-seed.sql` 由 `scripts/tools/gen-seed.ps1` 生成，都不要手改。

### 边界

- **不含行业业务逻辑。** 行业规则、业务流程自己写，框架只提供通用能力。
- **不给页面设计稿。** 管理端骨架由 Element Plus 提供，业务页面自己写；框架不替你做交互设计。
- **不锁部署形态。** Jar 直接跑，或打成 Java 25 镜像，交到自己的环境。

它不替你写业务、不替你设计页面。需要工程文档或私有化评估，写信到 [aohee@163.com](mailto:aohee@163.com)。

### 许可

本项目以 MIT License 授权：可使用、复制、修改、合并、发布、再分发与销售，只需在所有副本或实质部分中保留版权与许可声明。Copyright (c) 2026 Kalimdor。原文见 [`LICENSE`](LICENSE)。

本框架基于芋道源码的 [ruoyi-vue-pro](https://gitee.com/zhijiantianya/ruoyi-vue-pro)（Copyright © 2021 ruoyi-vue-pro）与 [yudao-ui-admin-vue3](https://gitee.com/yudaocode/yudao-ui-admin-vue3)（Copyright © 2021-present Archer）扩展而来，两项目均为 MIT License。归属声明见 [`NOTICE`](NOTICE)，管理端许可原文见 [`kalimdor-admin-ui/LICENSE`](kalimdor-admin-ui/LICENSE)。

重庆晓创数字科技有限公司

---

# English

Website: <https://www.kalimdor.top/>

Kalimdor is a management-backend framework that already runs. Kalimdor-Mono is the AI co-development scaffold built on top of it. This repository holds both: the framework covers auth, tenants, storage, and audit; the scaffold keeps people and agents on one spec until the business work is done.

When you hand the repository to an agent, paste the block below as-is.

## Start for an agent

You are at the repository root. Bring the backend and the admin UI up on this machine, and prove it with create, read, update, and delete on `sample_item`. Read first. Until this section is done, do not change business code, and do not commit passwords or secrets.

Paste this to the agent:

> Follow "Start for an agent" in the repository root README and bring Kalimdor up. The working directory is the repository root. Done means: backend on 10101, admin UI on 10100, user admin can log in, and `sample_item` supports create, read, update, and delete. Do not change business code. Do not commit passwords. Leave the processes running. On Windows, first tell the user to install WSL2, preferably WSL 3.0.5.0, using the offline link in this section. After they install it and open a new terminal, install Docker Desktop with the WSL2 backend. Do not install it silently.

Read these four files before any command:

- [AGENTS.md](AGENTS.md), [CLAUDE.md](CLAUDE.md)
- [kalimdor-design/README.md](kalimdor-design/README.md), [kalimdor-design/CONVENTIONS.md](kalimdor-design/CONVENTIONS.md)

Toolchain: Java 25, Maven, pnpm, Docker. `java -version` must report 25. If Java, Maven, or pnpm is missing, stop and say which. Do not switch runtimes.

On Windows, before Docker, tell the user to install WSL2, preferably WSL 3. In PowerShell run `wsl --status` and `wsl --version`. If WSL is missing, the default version is not 2, `wsl --version` does not run, or the version is below 3.0, stop and give the user the offline package: [wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi) (367788032 bytes). Installing needs an administrator and may reboot. Do not install it silently. Continue only after the user installs it and opens a new terminal. If WSL2 already works and only the version is below 3, still give this package and ask them to move to 3.0.5.0. Continue on the current version only if they say so. Do not install this WSL package on macOS. After WSL is ready, install Docker Desktop with the WSL2 backend. If `docker` is missing, or `docker compose` cannot pull images, follow 「国内环境：Docker 与镜像」 in [CLAUDE.md](CLAUDE.md).

1. **Align the database. Do not invent a third config.** Read the datasource and Redis in `kalimdor-server/kalimdor-launcher/src/main/resources/application-local.yaml` and try to connect. If it connects, use it and do not edit it. If it does not, run `docker compose up -d` from the repository root, wait until `kalimdor-mysql` and `kalimdor-redis` are healthy, then change the yaml to match `docker-compose.yml`: MySQL `localhost:8106`, database `kalimdor`, user `root`, password `kalimdor`; Redis `localhost:8100` with no password. With no Redis password, delete or comment out `spring.data.redis.password` and comment out the Redisson `password` line. An empty string is not the same as no password. `application.yaml` already sets the profile to `local`. Do not add another profile. Keep passwords in the local yaml only. Do not put them in a commit message.
2. **Import only an empty database.** Skip this if `system_users` already exists. Otherwise import `kalimdor-design/current/sql/` in order. The scripts use `CREATE TABLE IF NOT EXISTS` and can be run again:

   ```powershell
   $files = @("system.sql","infra.sql","auth.sql","sample.sql","quartz.sql","00-baseline-seed.sql")
   foreach ($f in $files) {
     Get-Content "kalimdor-design/current/sql/$f" -Raw |
       docker exec -i kalimdor-mysql mysql -uroot -pkalimdor --default-character-set=utf8mb4 kalimdor
   }
   ```

   If step 1 did not use the Compose database, point the client at the host, database, and account in the yaml.
3. **Build, then set the password.** In `kalimdor-server` run `mvn clean install -DskipTests`. The login API rejects passwords outside 4–16 characters. From the repository root:

   ```powershell
   ./scripts/hash-password.ps1 'admin1234'
   ```

   Write the printed hash into the database, not into a file:

   ```sql
   UPDATE system_users SET password = '<hash>' WHERE username = 'admin';
   UPDATE auth_oauth2_client SET secret = '<strong-random>' WHERE client_id IN ('default','mcp');
   ```

   The seed secret is the placeholder `CHANGE-ME-BEFORE-USE`. Login cannot issue a token until it is replaced.
4. **Turn the local captcha off if you will smoke-test through HTTP.** The repo default is `kalimdor.captcha.enable: true`, and a headless client cannot pass the slider. Set that flag to `false` in `application-local.yaml` only, and set `VITE_APP_CAPTCHA_ENABLE = false` in `kalimdor-admin-ui/.env.local`. `.env.local` is not committed. Leave both `true` when a person will log in through the browser.
5. **Start two processes and leave them up.** In `kalimdor-server/kalimdor-launcher` run `mvn spring-boot:run` and wait until `10101` accepts connections. For the admin UI, copy `.env.example` to `.env.local` only when `.env.local` is missing, then `pnpm install && pnpm local`. The UI port is `10100`. Do not `cd` into `target` and run `java -jar`. Do not start the mini program or the intro site unless the user asks.
6. **Prove it with HTTP, not with an open port.** Login does not send `tenant-id`. Later calls send `Authorization: Bearer <accessToken>` and `tenant-id: 1`.

   ```http
   POST http://localhost:10101/admin-api/auth/login
   {"username":"admin","password":"admin1234"}
   ```

   Take `data.accessToken` from the response, then:

   ```http
   POST http://localhost:10101/admin-api/sample/item/create
   {"title":"ai-smoke","status":0}

   GET http://localhost:10101/admin-api/sample/item/page?pageNo=1&pageSize=10
   ```

   Both responses use success code `0`, and the page contains the row you just created. Then tell the user the two URLs, the login account, whether you disabled captcha, and that the processes are still running.

`scripts/verify.ps1` (or `scripts/verify.sh`) is the bar after business code changes, not the bar for boot. Any of the four steps failing exits non-zero. Verification does not cover the intro site.

## Kalimdor-Mono

**An AI co-development scaffold. A code base for the agent era.**

It was built after practicing vibe coding on the Kalimdor admin console, then shaped by the SCDD closed loop, with stability and trust as the goal.

Three things set it apart from a template:

| | |
|---|---|
| **SCDD** (original) | Spec-Code Dual-loop Development: the spec drives the code, and the code proves the spec. Plan, docs, and code stay aligned. Agent output stays inside the spec. |
| **Shared context** | Requirements, design, and code land in fixed directories and go into Git with the change. People and agents read the same facts. They do not invent a second style. |
| **An agent entry on the system** | Agents connect through MCP. Permission narrows them to a module, a resource, and an action. Risk is graded. Data stays in the business system. |

### Three situations

Whether you write code, write product, or just started vibe coding, the work on the table is the same three jobs: stand the project up, keep the code in check, and hand the system to an AI.

**Start a full-stack project from zero.** A new project usually means building the backend skeleton, the admin pages, and the mini-program entry separately, each with its own port, API prefix, and auth. The three sides are still not talking, and the business code has not started. Here one repository brings all three up: backend on `10101`, admin UI on `10100`, mini program on `/miniapp-api`. Login, permission, tenant, and audit come from starters and are ready to use. The cost is that code stays in the given layers; a call that skips a layer fails verification. Business work starts on day one.

**Keep generated code under control.** When AI-written and hand-written code sit in the same project, names, layers, and error codes drift, and a review cannot tell which difference is intentional. Here one working slice is the template: the `kalimdor-sample` golden example covers all three clients, and APIs, pages, and error codes follow it. A new entity starts from `scripts/tools/Codegen.java`; verification runs when the slice is done. The template owns the skeleton and the style. Business logic is still yours. New people and agents share one reference.

**Give the system an AI wing.** If data only lives on screens, every number is a ticket, a wait, and a second check, and contracts and spreadsheets are typed in row by row. Here read and write on an entity are exposed as MCP tools under the same permission codes. An agent composes, calculates, and writes back in place; documents are extracted field by field and stored. Scope and audit rules are the same for agents and staff. An over-reach is blocked. Staff and agents use one data set and one permission set.

### How to use it

From the clone to the first business entity is five steps. The first three line up the machine and the understanding. The last two hand the work to an agent.

```bash
git clone <repo> kalimdor-mono          # clone
# Windows: install WSL2 first, preferably WSL 3.0.5.0
# offline package https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi
docker compose up -d                     # MySQL 8106 · Redis 8100
scripts/verify.ps1                       # any of the four steps failing exits non-zero
```

1. **Clone it.** Clone the repo. On Windows, install WSL2 first, preferably WSL 3, from the offline package [wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi) (367788032 bytes), and install Docker Desktop with the WSL2 backend. Then start MySQL and Redis, and run verification once. If all four steps pass, the environment is clean. If one is red, fix the environment before writing code. The project compiles and the schema loads.
2. **Hand it to an agent.** Open the repository root in an agent that can read files, and paste the prompt from "Start for an agent" above. It reads [AGENTS.md](AGENTS.md), [CLAUDE.md](CLAUDE.md), and [kalimdor-design/README.md](kalimdor-design/README.md), then brings the backend and the admin UI up. The agent holds the same spec you do.
3. **Run the demo.** Start the backend on `10101` and the admin UI on `10100`, open the sample module, and walk list, create, and edit. If `sample_item` supports create, read, update, and delete, the environment and the reading of the spec match. After login the sidebar shows System, Infrastructure, and the golden example.
4. **Describe the scene.** Say it in plain language: who, in what situation, does what, and wants which result. For example, "At month end a buyer has to file a batch of contracts, and the numbers are on the scans." The agent writes a topic under `kalimdor-design/topics` and produces a versioned requirement, prototype, design, and implementation plan. You sign off.
5. **Follow the plan.** Run `scripts/tools/Codegen.java` for the skeleton, fill in the business logic, attach the menu and the table, and run the four verification steps. Each step closes on verification. What changed is written back into the docs, and the version moves with it. You get an entity that can ship.

Verification does not cover the intro site. Changes under `kalimdor-site` need their own `vue-tsc --noEmit` and `vite build`. A task is not done until `scripts/verify` passes.

### The repository

One repository, six directories, fixed ports.

```
kalimdor-mono/
├── kalimdor-server/     # four layers: framework / starters / modules / launcher
├── kalimdor-admin-ui/   # admin UI, port 10100
├── kalimdor-miniapp/    # native WeChat mini program
├── kalimdor-site/       # intro site, port 10102
├── kalimdor-design/     # design source of truth and baseline SQL
└── scripts/             # verify / create-module / hash-password / tools
```

| | |
|---|---|
| Entries | `/admin-api` · `/miniapp-api` · `/mcp-api` |
| Verification | `scripts/verify.ps1`, four steps |
| Spec | `kalimdor-design/current` |

The intro site has no login and calls no business API. It is not the source of truth. Live site: <https://www.kalimdor.top/>. Ports and module boundaries follow [kalimdor-design/current/00-overview.md](kalimdor-design/current/00-overview.md). When docs and code disagree, the code wins.

### SCDD

Spec-Code Dual-loop Development (original). The spec drives the code, and the code proves the spec. Plan, docs, and code stay aligned. Agent output stays inside the spec.

1. **Make the plan.** Multi-turn conversation with an AI becomes a topic. After sign-off it becomes a versioned requirement, prototype, design, and implementation plan.
2. **Code to the plan.** Follow the coding spec and the plan. Requirements, design, and code land in fixed directories and are committed with the change.
3. **Prove it and fill the gaps.** After tests, fix defects, tighten the requirement, and change the code again. Write the missing requirement and design detail back. People and agents read one context.
4. **Archive the version.** A large change bumps the major version and keeps the old docs. A small change bumps the minor version. The version lines up with the Git message and the framework version.

## The Kalimdor framework

Permission, tenants, storage, SMS, third-party login, and MCP tools are already running in this repository.

| | | |
|---|---|---|
| Versions | JDK 25 · Spring Boot 3.5 | Admin UI: Vue 3.5 · Element Plus 2.14. Mini program: native TypeScript |
| License | MIT | Commercial use and modification are allowed. Keep the copyright notice. |
| Repository | One repo | Server, admin UI, mini program |

### Layers

This is the source layout, not a deployment diagram. Five layers. Each of the three entries uses its own prefix.

| Layer | | |
|---|---|---|
| L1 Entry | Admin `/admin-api` · mini program `/miniapp-api` · agent `/mcp-api` | The prefix follows the package. A new client is one new package. |
| L2 Security | Token auth → RBAC → data permission → tenant context → four audit logs | One authentication pass, shared by all four checks. Business code does not repeat it. |
| L3 Modules | system · infra · auth · sample. This is the only layer you write. | A module depends only on another module's `*-api`. Cross-module calls have a contract. |
| L4 Starters | 12 starters, pulled in as needed | What you depend on is what loads. |
| L5 Infrastructure | MySQL · Dameng · openGauss · Kingbase · Redis · object storage · Quartz | Swap the vendor by swapping the implementation. The core stays. |

The four business modules:

| Module | What it holds |
|---|---|
| system | Users, roles, menus, departments, posts, dictionaries, tenants (19 controllers) |
| infra | Files, SMS, mail, jobs, logs, config (16 controllers) |
| auth | Login, OAuth2, social login, mini-program members (11 controllers) |
| sample | The golden example, `sample_item` (2 controllers) |

The 12 starters: web, security, mybatis, redis, mq, job, websocket, sms, crypt, tenant, dp, mcp.

Infrastructure can also use TDengine, and includes object storage, Quartz, and logging. Five database drivers, multiple object-storage and SMS channels, and four realtime senders are swappable. Callers do not change.

### Three supports

**Security.** Traffic and storage are encrypted. Every step leaves an audit trail.

- Transport: request decryption and response encryption, with AES, RSA, SM4, or SM2.
- Storage: 5 predefined field encryptors. Values are ciphertext in the database.
- Masking: 7 built-in processors mask fields by annotation.
- Login: password, SMS, social, and WeChat mini program. OAuth2 uses a dual-token pair. MCP has its own token type.
- Access: RBAC, feature permission, data permission, and tenant, decided in one pass.
- Audit: operation, login, API access, and error logs. MCP calls are audited separately and redacted.
- Input: XSS filters and parameter validation. Annotated SQL on mappers is disallowed.

**Stability.** One failing point is not a failing system.

- More than one instance: sessions live only in Redis, so nodes come and go. The cluster claims scheduled jobs; a job runs on one node and a shutdown waits for it to finish.
- Reliable messages: a message is deleted only after the consumer acknowledges it. Unacknowledged messages are redelivered. Streams are capped and do not grow without bound.
- Isolation and limits: three risk levels use separate thread pools and separate quotas. One saturated pool does not spill. Login and tenant context still propagate.
- Dependencies and the edge: pool checks, timeouts, and retries. One response and exception shape. Stack traces stay inside. Slow SQL is logged.

**Room to extend.** Swap a vendor, add a client, or add a module without moving the core.

- Swap an implementation: database, object storage, SMS, and realtime channels are replaceable. Callers stay put.
- Add a client: the three prefixes follow the controller package. A new client is one new package.
- Add a module: pull in the starters you need. A business module depends only on another module's `*-api`.
- Add an agent tool: registering the tool turns it on. Risk grade, rate limit, and audit attach with the registration.

Nine groups already ship: identity and accounts (4 login methods), organization and permission (7), system config (6), messaging (7), files and storage (2), jobs and channels (3), operations audit (8), multi-tenant (2), and developer support (9 tools).

Scale: 48 APIs (44 admin, 4 mini program), 44 admin pages, 4 log types, 7 mask processors, and 5 field encryptors. Counts follow the code. When the implementation changes, update `kalimdor-site/src/content.ts` and `kalimdor-site/src/locales/en.ts` with it.

### Run it locally

Install the toolchain, start the dependencies, initialize, edit config, start. After five steps all three clients run locally.

1. **Install.** Java 25, MySQL 8.0.44, Redis 8.10.2, Maven, and pnpm. `java -version` reports 25.
2. **Start dependencies.** On Windows, install WSL2 first, preferably WSL 3. Run `wsl --status` and `wsl --version`. If WSL is missing, or the version is below 3, download the offline package [wsl.3.0.5.0.x64.msi](https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi) (367788032 bytes), install it, and open a new terminal. Install Docker Desktop with the WSL2 backend. Then, from the repository root, run `docker compose up -d`. MySQL is on `8106`, Redis on `8100`, database name `kalimdor`. Both containers are running.
3. **Initialize.** Import `kalimdor-design/current/sql/` in order: `system.sql` → `infra.sql` → `auth.sql` → `sample.sql` → `quartz.sql` → `00-baseline-seed.sql`. Then set the admin password. The scaffold ships with none:

   ```powershell
   ./scripts/hash-password.ps1 'your-password'
   ```

   Put the hash in `UPDATE system_users SET password = '<hash>' WHERE username = 'admin';`, and replace the placeholder in `auth_oauth2_client.secret` with a strong random value. The admin account can log in.
4. **Configure.** Edit database, Redis, and storage in `kalimdor-server/kalimdor-launcher/src/main/resources/application-local.yaml`. Startup reports no errors.
5. **Start.**

   ```bash
   cd kalimdor-server && mvn clean install -DskipTests
   cd kalimdor-launcher && mvn spring-boot:run          # 10101
   cd kalimdor-admin-ui && cp .env.example .env.local && pnpm install && pnpm local   # 10100
   ```

   Open `kalimdor-miniapp` in WeChat DevTools. The intro site has no backend: `cd kalimdor-site && pnpm install && pnpm dev`, then open <http://localhost:10102>. Done when all three open.

`system.sql`, `infra.sql`, and `auth.sql` are generated from the data objects by `scripts/tools/DdlExporter.java`. `00-baseline-seed.sql` is generated by `scripts/tools/gen-seed.ps1`. Do not edit them by hand.

### Limits

- **No industry business logic.** Domain rules and processes are yours. The framework provides shared capabilities.
- **No page mockups.** The admin shell is Element Plus. Business pages are yours. The framework does not design the interaction.
- **No locked deploy shape.** Run the jar, or ship a Java 25 image into your own environment.

It does not write your business logic and it does not design your pages. For engineering docs or a private deployment review, write to [aohee@163.com](mailto:aohee@163.com).

### License

MIT License: use, copy, modify, merge, publish, distribute, and sell, provided the copyright and permission notice stay with every copy or substantial portion. Copyright (c) 2026 Kalimdor. See [`LICENSE`](LICENSE).

The framework extends two MIT projects from 芋道源码: [ruoyi-vue-pro](https://gitee.com/zhijiantianya/ruoyi-vue-pro) (Copyright © 2021 ruoyi-vue-pro) and [yudao-ui-admin-vue3](https://gitee.com/yudaocode/yudao-ui-admin-vue3) (Copyright © 2021-present Archer). Attribution is in [`NOTICE`](NOTICE). The admin UI license text is in [`kalimdor-admin-ui/LICENSE`](kalimdor-admin-ui/LICENSE).

Chongqing Xiaochuang Digital Technology Co., Ltd.
