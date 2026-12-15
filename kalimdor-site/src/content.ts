/**
 * 介绍站中文文案。英文在 locales/en.ts，由 i18n.ts 按页面语言注入。
 *
 * 两个页面，首页是脚手架：
 * index.html（Kalimdor-Mono 脚手架）：我在什么情况下用它，含三类场景、五步走完、仓库、SCDD。
 * framework.html（Kalimdor 框架）：它替我做了什么，含介绍与规格、五层分层、三个支撑点（附九组功能名录与规模）、边界（范围与来源）。
 *
 * 事实以代码为准（server / admin-ui / miniapp）；本站不是事实源。改文案时同步改这里的数字。
 */

/**
 * 与管理端 `assets/imgs/logo.png` 同源，放在介绍站 public/。
 * 写成站点根相对路径而非拼 BASE_URL：预渲染（SSR）阶段 BASE_URL 会退回 '/'，
 * 拼出来的 /logo.png 在子路径部署时静态首屏会裂图。
 */
export const LOGO_SRC = './logo.png'

export const COMPANY = '重庆晓创数字科技有限公司'

export const SLOGAN = '托举代码质量，与Agent一起管理数字化世界'

/** 顶栏语言切换：指向另一语言的同一页。 */
export const LANG = {
  label: 'EN',
  aria: '切换到英文',
  hreflang: 'en',
  hrefs: {
    mono: './en/index.html',
    framework: './en/framework.html',
    coop: './en/cooperation.html'
  }
} as const

/** 写在组件模板里的界面词，不进各屏正文。 */
export const CHROME = {
  pageSwitch: '页面切换',
  pageSections: '页面区块',
  menu: '菜单',
  close: '关闭',
  contact: '联系我们',
  wechat: '微信',
  themeToDark: '当前浅色，切换为深色',
  themeToLight: '当前深色，切换为浅色',
  writeTo: '写信给',
  deliverable: '交付物',
  deliveryLabel: '交付 DELIVERY',
  boundaryLabel: '边界 BOUNDARY',
  limitsName: '边界',
  frameworkLimitsNote: '不含什么 · 源自哪里',
  sceneName: '场景',
  sceneNote: '三类场景 · 起项目 控代码 接 AI',
  scenePain: '处境',
  sceneFix: '解法',
  sceneGain: '收益',
  flowName: '如何使用',
  flowNote: '五步 · 从拉代码到第一个业务',
  scddNote: '规范驱动代码 · 代码回证规范',
  shapeName: '仓库',
  shapeNote: '六目录 · 各管一件事',
  calloutSep: '，'
} as const

export const PAGE_LINKS = [
  { key: 'mono', href: './index.html', label: '脚手架' },
  { key: 'framework', href: './framework.html', label: '框架' },
  { key: 'coop', href: './cooperation.html', label: '合作' }
] as const

export const FRAMEWORK_NAV = [
  { href: '#intro', label: '介绍' },
  { href: '#arch', label: '分层' },
  { href: '#proof', label: '支撑' },
  { href: '#start', label: '上手' },
  { href: '#limits', label: '边界' }
] as const

/** 屏 1：首屏。大字只留一句能被长期复用的主张，不报数字。 */
export const FRAMEWORK_INTRO = {
  brand: 'Kalimdor',
  tagLines: ['管理后台'],
  leadStrong: ['权限、租户、存储、短信、第三方登录与 MCP 工具，', '都已经在仓库里跑着。'],
  spec: {
    caption: '构成 COMPOSITION',
    rows: [
      {
        k: '版本',
        v: 'JDK 25 · Spring Boot 3.5',
        note: '管理端 Vue 3.5 · Element Plus 2.14\n小程序 原生 TS'
      },
      {
        k: '许可',
        v: 'MIT',
        note: '可商用、可改造，留版权声明即可'
      },
      {
        k: '仓库',
        v: '单仓',
        note: '服务端、管理端、小程序'
      }
    ]
  }
} as const

/** 屏 2：分层。五层表 + 三个入口 + 五条脚注。 */
export const ARCH = {
  no: '02',
  name: '分层',
  note: '源码结构，不是部署拓扑',
  caption: '表 2-1　五层结构，三个入口各走一条前缀',
  layers: [
    {
      id: 'entry',
      code: 'L1',
      label: '入口',
      small: '',
      text: '管理端 /admin-api · 小程序 /miniapp-api · Agent /mcp-api',
      impl: 'WebProperties 三条映射'
    },
    {
      id: 'band',
      code: 'L2',
      label: '安全切面',
      small: '横切各层',
      text: '令牌认证 → RBAC 权限 → 数据权限 → 租户上下文 → 四类日志',
      impl: 'TokenAuthenticationFilter · DeptDataPermissionRule'
    },
    {
      id: 'modules',
      code: 'L3',
      label: '业务模块',
      small: '只写这一层',
      text: 'system · infra · auth · sample — 只写这一层',
      impl: '只依赖 *-api，跨模块调用有契约'
    },
    {
      id: 'starters',
      code: 'L4',
      label: '能力组件',
      small: '12 个 starter，按需引入',
      text: '12 个 starter 按需引入：web · security · mybatis · redis · mq · job …',
      impl: 'kalimdor-starters'
    },
    {
      id: 'infra',
      code: 'L5',
      label: '基础设施',
      small: '可替换',
      text: 'MySQL · 达梦 · openGauss · 金仓 · Redis · 对象存储 · Quartz',
      impl: '换供应商只换实现'
    }
  ],
  entry: [
    { name: '管理端', path: '/admin-api' },
    { name: '小程序', path: '/miniapp-api' },
    { name: 'Agent', path: '/mcp-api' }
  ],
  bandText: '令牌认证　→　RBAC 权限　→　数据权限　→　租户上下文　→　四类日志',
  modules: [
    {
      no: '01',
      name: 'system',
      text: '用户 · 角色 · 菜单 · 部门 · 岗位 · 字典 · 租户',
      count: '19 个控制器'
    },
    {
      no: '02',
      name: 'infra',
      text: '文件 · 短信 · 邮件 · 任务 · 日志 · 配置',
      count: '16 个控制器'
    },
    { no: '03', name: 'auth', text: '登录 · OAuth2 · 社交 · 小程序会员', count: '11 个控制器' },
    { no: '04', name: 'sample', text: '范例 sample_item', count: '2 个控制器' }
  ],
  starters: [
    'web',
    'security',
    'mybatis',
    'redis',
    'mq',
    'job',
    'websocket',
    'sms',
    'crypt',
    'tenant',
    'dp',
    'mcp'
  ],
  infra:
    'MySQL · 达梦 · openGauss · 金仓 · TDengine　｜　Redis　｜　对象存储　｜　Quartz　｜　日志',
  callouts: [
    { no: '1', title: '前缀由包名决定', sub: '加接入端只加一个包', layer: 'entry' },
    { no: '2', title: '一次鉴权，四层共用', sub: '不在业务里重复写', layer: 'band' },
    { no: '3', title: '业务只依赖 *-api', sub: '跨模块有契约', layer: 'modules' },
    { no: '4', title: '引哪个 starter 用哪个', sub: '不引就不加载', layer: 'starters' },
    { no: '5', title: '换供应商只换实现', sub: '核心不动', layer: 'infra' }
  ],
  titleBlock: {
    name: 'Kalimdor 分层结构',
    scale: '1 : 1',
    version: 'v1.0.0',
    unit: 'mm',
    author: 'kalimdor-design',
    date: '2026.11.26'
  },
  hint: '悬停任一区块，看它的实现类与配置键。'
} as const

/** 屏 3：三个主张，每条给机制、证据、收益。 */
export const PILLARS = {
  no: '03',
  name: '支撑',
  note: '三个主张 · 附九组功能名录',
  /** 屏 4 清单撤掉后，九组与规模压成两行附注，跟在三组之后 */
  foot: [
    {
      k: '九组功能',
      v: '身份与账号 4 种登录 · 组织与权限 7 项 · 系统配置 6 项 · 消息通知 7 项 · 文件与存储 2 项 · 任务与通道 3 项 · 运维审计 8 项 · 多租户 2 项 · 开发支撑 9 个工具'
    },
    {
      k: '规模',
      v: '48 个接口：管理端 44 · 小程序 4　｜　44 个管理页　｜　4 类日志　｜　7 个掩码处理器　｜　5 个加密处理器'
    }
  ],
  groups: [
    {
      key: 'security',
      index: '01',
      name: '安全性',
      claim: '传输与存储都加密，每一步操作留痕可审计。',
      count: '7 项',
      rows: [
        {
          k: '传输加解密',
          v: '各端请求解密、响应加密，AES / RSA / SM4 / SM2 可选。'
        },
        {
          k: '存储加密',
          v: '预定义 5 个处理器按字段加解密，入库即密文。'
        },
        {
          k: '关键信息掩码',
          v: '7 个内置处理器，按注解对字段做掩码。'
        },
        {
          k: '登录认证',
          v: '账号密码、短信、社交、小程序微信四类入口；OAuth2 双令牌，MCP 独立令牌类型。'
        },
        {
          k: '访问控制',
          v: 'RBAC 权限 + 功能权限 + 数据权限 + 租户，四层一次判定。'
        },
        {
          k: '审计',
          v: '操作、登录、接口访问、错误四类日志；MCP 调用另记审计并脱敏。'
        },
        {
          k: '输入防护',
          v: 'XSS 等各类过滤器、参数校验；禁用注解 SQL 等规则。'
        }
      ]
    },
    {
      key: 'stability',
      index: '02',
      name: '稳定性',
      claim: '单个点出问题，不等于系统出问题。',
      count: '4 项',
      rows: [
        {
          k: '多实例部署',
          v: '会话只放 Redis，节点随时增减；定时任务由集群认领，一个任务只在一个节点跑，停机等它收尾。'
        },
        {
          k: '可靠消息',
          v: '消费确认才删，超时未确认的重投；消息流按容量截断，不会无限增长。'
        },
        {
          k: '隔离与限流',
          v: '按风险三级各用独立线程池与独立调用配额，一处堵满不外溢，登录态与租户照常透传。'
        },
        {
          k: '依赖与出口',
          v: '连接池校验、超时重试；统一响应与异常，堆栈不外露，慢 SQL 落日志。'
        }
      ]
    },
    {
      key: 'extension',
      index: '03',
      name: '弹性拓展',
      claim: '换供应商、加接入端、加模块，不动核心。',
      count: '4 项',
      rows: [
        {
          k: '换实现',
          v: '数据库五个驱动、对象存储与短信多通道、实时通道四个发送器；换供应商时调用方不动。'
        },
        {
          k: '加接入端',
          v: '三个前缀由 controller 包名决定：admin-api / miniapp-api / mcp-api，加一个接入端只加一个包。'
        },
        {
          k: '加模块',
          v: '12 个 starter 按需引入，业务模块只依赖别的模块的 *-api，跨模块契约由接口兜住。'
        },
        {
          k: '加 Agent 工具',
          v: '工具登记即生效：风险分级、限流、审计随登记一并挂上。'
        }
      ]
    }
  ]
} as const

/** 屏 4：上手。本地五步 + 每步的完成标准，来自脚手架页的「开始」。 */
export const QUICKSTART = {
  no: '04',
  name: '上手',
  note: '五步 · 三端端口固定',
  caption: '表 4-1　本地五步，每步都有可验证的结果',
  lead: '装环境、起依赖、初始化、改配置、启动，五步之后三端都在本地跑起来。',
  steps: [
    {
      n: '1',
      title: '装环境',
      body: 'Java 25、MySQL 8.0.44、Redis 8.10.2、Maven、pnpm。',
      done: 'java -version 显示 25'
    },
    {
      n: '2',
      title: '起依赖',
      body: 'Windows 先装 WSL2，优先 WSL 3，离线包 https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi 。Docker Desktop 用 WSL2 后端，再执行 docker compose up -d。MySQL 在 8106，Redis 在 8100，库名 kalimdor。',
      done: 'WSL2 可用，两个容器是 running'
    },
    {
      n: '3',
      title: '初始化',
      body: '按 system → infra → auth → sample → quartz → 00-baseline-seed 顺序导入。',
      done: '表建完，管理员账号可登录'
    },
    {
      n: '4',
      title: '改配置',
      body: '改本地 application 配置里的数据库、Redis 与存储。',
      done: '启动无报错'
    },
    {
      n: '5',
      title: '启动',
      body: '后端 10101，管理端 10100，介绍站 10102。',
      done: '三端都能打开'
    }
  ],
  closing: '它不替你写业务、不替你设计页面；需要工程文档或私有化评估，联系我们。'
} as const

/** 屏 5：边界。 */
export const LIMITS = {
  title: '边界：不含什么、源自哪里',
  limits: [
    { title: '不含行业业务逻辑', body: '行业规则、业务流程自己写，框架只提供通用能力。' },
    {
      title: '不给页面设计稿',
      body: '管理端骨架由 Element Plus 提供，业务页面自己写；框架不替你做交互设计。'
    },
    { title: '不锁部署形态', body: 'Jar 直接跑，或打成 Java 25 镜像，交到客户自己的环境。' }
  ],
  license: {
    label: '授权',
    origin:
      '本项目以 MIT License 授权：可使用、复制、修改、合并、发布、再分发与销售，只需在所有副本或实质部分中保留版权与许可声明。Copyright (c) 2026 Kalimdor。',
    note: '本框架基于芋道源码的 ruoyi-vue-pro 与 yudao-ui-admin-vue3 扩展而来，两项目均为 MIT License，在此致谢。'
  }
} as const

/* ------------------------------------------------------------------ *
 * 02 Kalimdor-Mono 脚手架页
 *
 * 这一页读作「工作台」：首屏给三端与端口，场景是卡片，四步是轨道，
 * 仓库是目录树，理念压成一段深色收束带。与框架页的白皮书版式分开。
 * ------------------------------------------------------------------ */

/** 脚手架页顶栏：五屏锚点 */
export const MONO_NAV = [
  { href: '#intro', label: '介绍' },
  { href: '#scene', label: '场景' },
  { href: '#usage', label: '如何使用' },
  { href: '#shape', label: '仓库' },
  { href: '#scdd', label: 'SCDD' }
] as const

/** 屏 1：工作台首屏。主定位大字，一句主张，三个关键词通栏 */
export const MONO_INTRO = {
  brand: 'Kalimdor-Mono',
  tag: 'AI 协同开发脚手架',
  claim: ['Agent 时代的代码底座'],
  lede: '在 Kalimdor 管理后台进行 Vibe Coding 实践后，结合 SCDD 双环开发范式，以稳定和可信为目标搭建的开发脚手架。',
  points: [
    {
      k: 'SCDD 双环开发范式',
      tag: '自创',
      v: 'Spec-Code Dual-loop Development：规范驱动代码，代码回证规范；方案、文档、代码保持一致，AI 的产出约束在规范内。'
    },
    {
      k: '协作共享上下文',
      v: '需求、设计与代码按规范落到指定目录，随变更提交 Git；人和 Agent 从同一份上下文取事实，不各写各的写法。'
    },
    {
      k: '系统开放 Agent 入口',
      v: 'Agent 经 MCP 接入，按权限收窄到模块、资源、动作；风险分级，数据留在业务系统。'
    }
  ]
} as const

export const SCENES = {
  title: '三类使用场景',
  lead: '不管你是程序员、产品经理，还是刚上手 Vibe Coding 的人，落到手上都是三件事：把项目起起来，让代码可控，把系统接给 AI。',
  items: [
    {
      title: '从 0 起一个全栈项目',
      pain: '新建项目时，后端骨架、管理端页面、小程序入口要分别搭建。端口、接口前缀、鉴权方式各定一套，等三端联通，业务还没开始写。',
      fix: '一个仓库同时拉起三端：后端 10101，管理端 10100，小程序走 /miniapp-api。登录、权限、租户与审计由 starter 提供，接入即用。代价是代码需按既定分层存放，越层调用过不了 verify。',
      gain: '项目从第一天起，进入业务开发。',
      tags: ['admin-api', 'miniapp-api', 'starter']
    },
    {
      title: '生成的代码可控',
      pain: '同一项目里并存两种写法：AI 生成的与手写的，在命名、分层、错误码上并不一致。评审时很难判断哪一处差异是合理的。',
      fix: '把一份能跑通的代码当模板：范例三端齐备，接口、页面、错误码照它走。新实体由 scripts/tools/Codegen.java 出骨架，写完跑验收四步。模板管骨架和写法，业务逻辑还得自己写。',
      gain: '新成员与 AI 的产出有共同参照，不必另行约定写法。',
      tags: ['范例', 'Codegen', '验收']
    },
    {
      title: '给系统插上 AI 的翅膀',
      pain: '数据留在业务页面里。运营取一个数，要提需求、等排期、再核对口径；合同与表格类资料，只能逐条录入。',
      fix: '把实体的读与写开放为 MCP 接口，沿用同一套权限码：Agent 取数时当场组合、计算并写回，资料按字段抽取后落库。权限范围与审计规则对 Agent 与员工一致，越权访问会被拦下。',
      gain: '员工与 Agent 使用同一套数据、同一套权限。',
      tags: ['mcp', 'scope', 'audit']
    }
  ]
} as const

export const FLOW = {
  title: '如何使用',
  lead: '从仓库拉下来算起，五步走完第一个业务。前三步把环境和理解对齐，后两步交给 Agent 往前推。',
  repos: [
    { name: 'GitHub', href: 'https://github.com/PortalDalaran/kalimdor-mono' },
    { name: 'Gitee', href: 'https://gitee.com/aohee/kalimdor-mono' }
  ],
  command: {
    lines: [
      { bin: 'docker compose up -d', comment: '# MySQL 8106 · Redis 8100' },
      { bin: 'scripts/verify.ps1', comment: '# 四步任一失败即非 0' }
    ]
  },
  steps: [
    {
      n: '1',
      title: '拉下来',
      body: '克隆仓库。Windows 先装 WSL2，优先 WSL 3，离线包 https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi 。然后起 MySQL 与 Redis，先跑一次验收。四步都过，环境就是干净的；哪一步红，先修环境，别急着写代码。',
      result: '本地能编译、能建库'
    },
    {
      n: '2',
      title: '交给 Agent',
      body: '把仓库根目录开进一个能读文件的 Agent。第一件事让它读 AGENTS.md 与 kalimdor-design 的 README、topics：规范、分层、验收口径都在里头。',
      result: 'Agent 手里有同一份规范'
    },
    {
      n: '3',
      title: '跑通 demo',
      body: '起后端 10101、管理端 10100，把 sample 模块点开，列表、新增、编辑走一遍。跑得起来，说明环境和理解都对得上。',
      result: 'sample_item 能增删改查'
    },
    {
      n: '4',
      title: '讲场景',
      body: '用人话告诉它：谁、在什么情况下、要做什么、想拿到什么结果。比如「采购员月底要把一批合同录进系统，编号在扫描件上」。它写进 topics，出带版本的需求、原型、设计文档与实施计划，你拍板。',
      result: '一份能执行的方案'
    },
    {
      n: '5',
      title: '照着做',
      body: '按计划往下：用 scripts/tools/Codegen.java 生成骨架、补业务逻辑、挂菜单建表、跑验收四步。每一步都由验收收口，改完的东西回证到文档，版本跟着升。',
      result: '一个能上线的实体'
    }
  ],
  note: '验收不覆盖介绍站，改 kalimdor-site 要单独跑 vue-tsc --noEmit 与 vite build。'
} as const

export const SHAPE = {
  title: '仓库长什么样',
  lead: '一个仓库，六个目录，端口固定。',
  root: 'kalimdor-mono',
  dirs: [
    { name: 'kalimdor-server', body: '四层：framework / starters / modules / launcher' },
    { name: 'kalimdor-admin-ui', body: '管理端，10100' },
    { name: 'kalimdor-miniapp', body: '原生微信小程序' },
    { name: 'kalimdor-site', body: '介绍站，10102' },
    { name: 'kalimdor-design', body: '设计事实源与基线 SQL' },
    { name: 'scripts', body: 'verify / create-module / hash-password / tools' }
  ],
  exit: [
    { k: '入口', v: '/admin-api\n/miniapp-api\n/mcp-api' },
    { k: '验收', v: 'scripts/verify.ps1 · 四步' },
    { k: '规范', v: 'kalimdor-design/current' }
  ]
} as const

export const SCDD = {
  title: 'SCDD 双环开发范式',
  tag: '自创',
  full: 'Spec-Code Dual-loop Development',
  lead: '规范驱动代码，代码回证规范；方案、文档、代码保持一致，AI 的产出约束在规范内。',
  loop: [
    {
      k: '成方案',
      v: '与 AI 多轮会话形成 topic，拍板后生成带版本的需求、原型、设计文档与实施计划。'
    },
    {
      k: '按计划编码',
      v: '结合编码规范严格按计划执行；需求、设计与代码落到指定目录，随变更提交 Git。'
    },
    {
      k: '回证与补细则',
      v: '测试后修复 BUG、完善需求再改代码，反向补充需求与设计细则，人和 Agent 取同一份上下文。'
    },
    {
      k: '版本归档',
      v: '大变更升大版本号并保留历史文档，小变更升小版本号；版本号与 Git 提交说明、代码框架版号对齐。'
    }
  ]
} as const

/* ------------------------------------------------------------------ *
 * 03 商务合作页（cooperation.html）
 *
 * 读作「一次整体替换的说明书」：只讲换完能多出什么，不讲现状有多糟。
 * 整体替换是手段，提升是目的；风险只出现在切换节奏里，用演练与对账顶住。
 * ------------------------------------------------------------------ */

/** 商务合作页顶栏：五屏锚点 */
export const COOP_NAV = [
  { href: '#coop', label: '概览' },
  { href: '#gains', label: '提升' },
  { href: '#steps', label: '替换' },
  { href: '#scope', label: '交付' },
  { href: '#faq', label: '问答' }
] as const

/** 屏 1：首屏。主张落在人身上：日常交给 AI，人去做增长。三条事实交代换法、入口与见效节奏。 */
export const COOP_INTRO = {
  claim: ['系统升级完，日常由 AI 接管', '人就专注做增长'],
  lede: '录单、对账、分析数据，这些日常由 AI 来做，过的还是同一套权限和审计，动过的都留痕。人从这些活里退出来，时间挪到增长上：哪条线值得加投入、哪个客户该追、哪个口径得改。',
  facts: [
    {
      k: '换法',
      v: '用脚手架重搭，不靠人肉重写：范例定写法，codegen 出骨架，verify 判完成。同一套活重复十遍，出来的东西一样。'
    },
    {
      k: 'AI 怎么进来',
      v: '新系统第一天就带 /mcp-api：读、写、导出先过权限和审计，工具登记时风险分级、限流一并挂上。'
    },
    {
      k: '什么时候见效',
      v: '切换那天起就见效：日常操作、指标偏差、巡检处置，一件件移到 AI 手里。哪几件先移，你们定。'
    }
  ]
} as const

/** 屏 2：六项提升。每条都落到仓库里已经在跑的东西，不当口号用。 */
export const COOP_GAINS = {
  no: '02',
  name: '提升',
  note: '六件事 · 换完就能用上',
  rows: [
    {
      no: '01',
      k: '性能',
      v: '运行环境与前端整体换代：JDK 25、Spring Boot 3.5、管理端 Vue 3。首屏、列表、表单按现在的手感重画一遍，不再迁就十年前的交互。',
      anchor: 'JDK 25 · Vue 3'
    },
    {
      no: '02',
      k: '安全',
      v: '报文与落库都能加密，7 个脱敏处理器按注解挂字段；权限走 RBAC 加数据权限和租户，操作、登录、接口、错误四类日志留痕。等保要的材料，系统里有记录。',
      anchor: 'RBAC · 四类日志'
    },
    {
      no: '03',
      k: '扩展',
      v: '加一个接入端只加一个包：/admin-api、/miniapp-api、/mcp-api 三条前缀按 controller 包名分派。加一个业务模块，挂上需要的 starter，不引就不加载。',
      anchor: 'starter · 三条前缀'
    },
    {
      no: '04',
      k: '数据',
      v: '一套模型、一套字典，报表口径定在一个地方。旧库每个字段怎么落到新模型，映射表随代码一起入库，谁接手都查得到。',
      anchor: '字典 · 字段映射'
    },
    {
      no: '05',
      k: '协同',
      v: 'Agent 从 /mcp-api 进来，日常的录单、查数、导出、跑报表先从这里过；取数与写回走同一套权限和审计，工具登记时风险分级、限流一并挂上，越权会被拦下。',
      anchor: 'MCP · 审计'
    },
    {
      no: '06',
      k: '运维',
      v: 'Agent 参与巡检与异常定位，按预案处置，处置记录进同一条审计；换供应商只改实现，不动业务代码。',
      anchor: '巡检 · 回滚'
    }
  ]
} as const

/** 屏 3：替换四步 + 为什么不做局部缝补 */
export const COOP_STEPS = {
  no: '03',
  name: '替换',
  note: '四步 · 每步有交付物',
  lead: '整体替换最怕两件事：搬到一半发现漏了一堆功能，切完发现数据对不上。这四步各堵一个口子。',
  steps: [
    {
      n: '01',
      title: '盘清',
      body: '把在用的功能、数据表、对外对接列成清单。没人用的功能单独标出来：砍掉比搬过去省事，也省钱。',
      out: '功能清单 · 数据字典 · 搬与不搬的结论'
    },
    {
      n: '02',
      title: '对齐',
      body: '旧字段逐个映射到新模型，权限、字典、编码规则先定死。这一步谈完，工作量才估得准，报价也才有依据。',
      out: '字段映射表 · 接口与页面清单'
    },
    {
      n: '03',
      title: '重建与演练',
      body: '新系统按 JDK 25 + Spring Boot 3.5 + Vue 3 整套搭起来，范例定写法、scripts/tools/Codegen.java 出骨架，迁移脚本跑两轮以上，新旧双轨并行，逐表对账到差异清零。这段时间最费人，也最省后面的事。',
      out: '可运行的新系统 · 迁移脚本 · 对账报告'
    },
    {
      n: '04',
      title: '切换',
      body: '挑一个窗口切流量，旧系统转只读留档。回滚预案先写好再动手，切完再守一段时间。',
      out: '上线记录 · 回滚预案 · 交接文档'
    }
  ],
  whyTitle: '为什么整体换，不一块块补',
  whyLede:
    '一块块补看起来稳，实际是两套系统长期并存：接口要兼容、测试跑两遍、同一个需求改两个地方。整体换把成本压在几周里，换完只剩一份代码。',
  why: [
    { k: '一次接上', v: '老架构里开一个 Agent 入口，要在旧代码上再打一层补丁；换完入口是现成的。' },
    { k: '一次验收', v: '新旧并存的每一天，两个系统都要人盯，测试要跑两遍。' },
    { k: '一次培训', v: '账号、权限、菜单一次换过来，不用让员工学两套后台。' },
    { k: '一次收敛', v: '复杂度集中在替换的那几周，往后只有一份代码要维护。' }
  ]
} as const

/** 屏 4：交付方式与边界。钱和"不含什么"写在前头，比写在合同里省事。 */
export const COOP_SCOPE = {
  no: '04',
  name: '交付',
  note: '按阶段付 · 按阶段验收',
  lead: '按里程碑走，每个阶段都有能摆到桌上的东西。不满意，就停在这一步。',
  deliver: [
    {
      k: '按阶段结算',
      v: '盘清、对齐、重建、切换四个阶段单独计价。每一段都能验收，停下来损失有边界。'
    },
    {
      k: '源码与文档同步给',
      v: '每个阶段结束就给一份：映射表、迁移脚本、部署脚本都进仓库，不用等最后打包。'
    }
  ],
  bounds: [
    {
      k: '不含业务规则',
      v: '怎么审批、怎么算费用，是你们行业里的事。你给规则，我们实现。'
    },
    {
      k: '不含视觉设计',
      v: '管理端界面按既有组件体系出，够用但不惊艳；要专门的品牌设计，另算一份。'
    },
    {
      k: '不含脏数据清洗',
      v: '历史数据的口径得你们定。清洗规则可以一起商量，但哪些数据算对，得业务点头。'
    },
    {
      k: 'AI 接管多少，看口径',
      v: '口径乱、字段对不上的地方，它只能报异常，接不了活。先把口径理清，接管才谈得上。'
    },
    {
      k: '不做局部缝补',
      v: '只改几个页面的活一般不建议接：改完还是在老架构里，过两年还得换一次。'
    }
  ]
} as const

/** 屏 5：问答 + 联系。问题都是真正会拦住签单的那几个。 */
export const COOP_FAQ = {
  no: '05',
  name: '问答',
  note: '六条 · 问得最多的',
  items: [
    {
      q: '一定要停服吗？',
      a: '切流量那一下要停，通常放在夜里或周末。迁移、对账、联调都在测试环境跑完，窗口里只做切换和验证，尽量压到几个小时。'
    },
    {
      q: '数据会不会丢？',
      a: '迁移前全量备份，脚本可重跑；切完旧库转只读留档一段时间。真出问题，按回滚预案退回去，旧系统还在。'
    },
    {
      q: '要多久？',
      a: '看三件事：多少张表、几个对外对接、有没有小程序。盘清和对齐做完，能给一版按阶段的时间表；第一次见面不拍脑袋报工期。'
    },
    {
      q: '大概多少钱？',
      a: '按阶段报。盘清阶段的费用单列，也最小；谈不拢就停在这里，双方都不亏。'
    },
    {
      q: 'AI 接管之后，人还剩什么活？',
      a: '判断和对外。看清单、定跟不跟、谈客户、写规则；录单、对数、跑报表、巡检这些它接。哪几件先接哪几件不接，切换前一起定。'
    },
    {
      q: '上线之后谁维护？',
      a: '两种都行：交接给你们团队，源码、文档、部署脚本都在仓库里；或者继续由我们按年托管，含例行巡检和紧急修复。'
    }
  ]
} as const

export const COOP_CONTACT = {
  title: '带着系统现状来聊',
  lede: '不用先写需求文档。把下面三样说清楚，我们就能给一页判断：哪些能整体换，哪些得先把数据补齐。',
  items: [
    '系统大致规模：多少张表、几个端、几台机器',
    '技术栈与部署方式：什么语言、什么框架、跑在哪',
    '最想解决的两三件事：加端、过等保、换数据库，以及想让 AI 先接管哪几件日常'
  ],
  note: '第一次聊不用签什么，判断不准你也不吃亏。'
} as const

/** 页脚联系方式。邮箱可点开写信，微信号供复制。 */
export const FOOTER = {
  contact: 'aohee@163.com',
  wechat: 'kenaohee'
} as const
