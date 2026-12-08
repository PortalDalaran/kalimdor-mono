/**
 * 介绍站文案（唯一文案来源）。
 *
 * 页面分两大块：
 * 01 Kalimdor 框架 —— 它替我做了什么：定位与规格、分层剖面、三个支撑点、九组基础功能、图注（边界与来源）。
 * 02 Kalimdor-Mono 脚手架 —— 我在什么情况下用它：六类场景、四步走完、仓库、理念、上手。
 *
 * 事实以代码为准（server / admin-ui / miniapp）；本站不是事实源。改文案时同步改这里的数字。
 */

/** 与管理端 `assets/imgs/logo.png` 同源，放在介绍站 public/ */
export const LOGO_SRC = `${import.meta.env.BASE_URL}logo.png`

export const COMPANY = '重庆晓创数字科技有限公司'

export const SLOGAN = '托举代码质量，与Agent一起管理数字化世界'

export const PAGE_LINKS = [
  { key: 'framework', href: './index.html', label: '框架' },
  { key: 'mono', href: './mono.html', label: '脚手架' }
] as const

export const FRAMEWORK_NAV = [
  { href: '#intro', label: '介绍' },
  { href: '#arch', label: '剖面' },
  { href: '#proof', label: '支撑' },
  { href: '#features', label: '清单' },
  { href: '#limits', label: '图注' }
] as const

/** 屏 1：图签。大字只留一句能被长期复用的主张，不报数字。 */
export const FRAMEWORK_INTRO = {
  brand: 'Kalimdor',
  eyebrow: '后端框架 · 工程图纸',
  tagLines: ['基础模块已经写完，', '你从业务开始'],
  lead: '登录、权限、租户、审计、文件、短信、任务、消息，最常返工的那几件事已经落在仓库里。',
  leadStrong: '数据库、对象存储、短信通道、加密算法都能换。',
  spec: {
    caption: '规格 SPEC',
    date: '2026.11',
    rows: [
      {
        k: '接口',
        v: '管理端 + 小程序',
        note: '三个 API 前缀，按包名分派'
      },
      {
        k: '能力组件',
        v: 'Starter 模块',
        note: '按需引入，业务只依赖 *-api'
      },
      { k: 'Agent', v: 'MCP 工具', note: '风险三级，限流与审计自带' },
      {
        k: '管理页',
        v: 'Vue 3.5 + Element Plus',
        note: '系统 / 运维 / 认证 / 示例'
      }
    ],
    tech: ['JDK 25', 'Spring Boot 3.5', 'MyBatis-Plus', 'Redis', 'Quartz', 'MIT'],
    foot: '规格取自仓库当前代码，随代码同步维护。'
  }
} as const

/** 屏 2：剖面图。五层带 + 尺寸标记 + 引线注记 + 图签。 */
export const ARCH = {
  no: '02',
  name: '剖面',
  note: 'A—A · 单位 mm · 未按比例',
  layers: [
    {
      id: 'entry',
      code: 'L1',
      label: '入口',
      text: '管理端 /admin-api · 小程序 /miniapp-api · Agent /mcp-api',
      impl: 'WebProperties 三条映射'
    },
    {
      id: 'band',
      code: 'L2',
      label: '安全横切',
      text: '令牌认证 → RBAC 权限 → 数据权限 → 租户上下文 → 四类日志',
      impl: 'TokenAuthenticationFilter · DeptDataPermissionRule'
    },
    {
      id: 'modules',
      code: 'L3',
      label: '业务模块',
      text: 'system · infra · auth · sample — 只写这一层',
      impl: '只依赖 *-api，跨模块调用有契约'
    },
    {
      id: 'starters',
      code: 'L4',
      label: '能力组件',
      text: '12 个 starter 按需引入：web · security · mybatis · redis · mq · job …',
      impl: 'kalimdor-starters'
    },
    {
      id: 'infra',
      code: 'L5',
      label: '基础设施',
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
    { no: '01', name: 'system', text: '用户 · 角色 · 菜单 · 部门 · 岗位 · 字典 · 租户', count: '19 controllers' },
    { no: '02', name: 'infra', text: '文件 · 短信 · 邮件 · 任务 · 日志 · 配置', count: '16 controllers' },
    { no: '03', name: 'auth', text: '登录 · OAuth2 · 社交 · 小程序会员', count: '11 controllers' },
    { no: '04', name: 'sample', text: '金样例 sample_item', count: '2 controllers' }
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
  infra: 'MySQL · 达梦 · openGauss · 金仓 · TDengine　｜　Redis　｜　对象存储　｜　Quartz　｜　日志',
  callouts: [
    { no: '1', title: '前缀由包名决定', sub: '加端只加一个包', layer: 'entry' },
    { no: '2', title: '一次鉴权，四层共用', sub: '不在业务里重复写', layer: 'band' },
    { no: '3', title: '业务只依赖 *-api', sub: '跨模块有契约', layer: 'modules' },
    { no: '4', title: '引哪个 starter 用哪个', sub: '不引就不加载', layer: 'starters' },
    { no: '5', title: '换供应商只换实现', sub: '核心不动', layer: 'infra' }
  ],
  titleBlock: {
    name: 'Kalimdor 分层剖面 A—A',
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
  note: '三个主张 · 每条落到类名与配置键',
  groups: [
    {
      key: 'security',
      index: '01',
      name: '安全性',
      claim: '进得来、出得去，但每一步都能拦、能查。',
      count: '7 条',
      rows: [
        {
          k: '报文加解密',
          tag: '开关',
          v: '请求解密、响应加密，AES / RSA / SM4 / SM2 可选，@ApiEncryptIgnore 排除例外。',
          ev: 'ApiEncryptFilter · kalimdor.api-encrypt.*'
        },
        {
          k: '字段级落库加密',
          v: '5 个处理器按字段加解密，入库即密文；密码走 BCrypt / SCrypt。',
          ev: 'AESCryptHandler · DES · RSA256 · SM2 · SM4'
        },
        {
          k: '输出脱敏',
          v: '注解式脱敏，7 个内置处理器，另加邮箱与正则两类规则。',
          ev: '@Desensitize · BankCard / IdCard / Mobile / CarLicense'
        },
        {
          k: '认证',
          v: '账号密码、短信、社交、小程序微信四类入口；OAuth2 双令牌，MCP 独立令牌类型。',
          ev: 'AuthController · OAuth2TokenController · OAuth2McpTokenController'
        },
        {
          k: '授权',
          v: '方法级注解 + RBAC 菜单角色 + 部门数据规则 + 租户上下文，四层一次判定。',
          ev: 'TokenAuthenticationFilter · DeptDataPermissionRule · TenantDatabaseInterceptor'
        },
        {
          k: '审计',
          v: '操作、登录、接口访问、错误四类日志都带 traceId；MCP 调用另记审计并脱敏。',
          ev: 'OperateLogDO · AccessLogDO · McpAuditService'
        },
        {
          k: '输入侧',
          v: 'XSS 过滤器、参数校验；Mapper 禁注解 SQL 写在约定里。',
          ev: 'web/xss · GlobalExceptionHandler'
        }
      ]
    },
    {
      key: 'stability',
      index: '02',
      name: '稳定性',
      claim: '单个点出问题，不等于系统出问题。',
      count: '8 条',
      rows: [
        {
          k: '无状态会话',
          v: '令牌只落 Redis，节点不存会话，加机器即分担流量。',
          ev: 'auth/redis/oauth2 · Redisson 连接池'
        },
        {
          k: '消息不丢',
          v: 'Redis Stream 消费确认，未确认自动重发，已消费定时清理。',
          ev: 'AbstractRedisStreamMessageListener · RedisPendingMessageResendJob'
        },
        {
          k: '定时任务不重跑',
          v: 'Quartz JDBC JobStore 集群模式，25 线程，misfire 阈值 60 秒。',
          ev: 'isClustered: true · threadCount: 25'
        },
        {
          k: '停机不硬切',
          v: '关机前等待在跑的定时任务结束，不把任务丢在半路。',
          ev: 'wait-for-jobs-to-complete-on-shutdown: true'
        },
        {
          k: '舱壁隔离',
          v: 'MCP 三档线程池与超时：4~16 / 2~8 / 1~2，30 / 120 / 300 秒。',
          ev: 'kalimdor.mcp.executor.*'
        },
        {
          k: '上下文不串',
          v: '登录态与租户跨线程池透传，异步里也拿得到人和租户。',
          ev: 'TransmittableThreadLocalSecurityContextHolderStrategy'
        },
        {
          k: '统一出口',
          v: '统一响应与异常处理，异常不裸露堆栈。',
          ev: 'GlobalResponseBodyHandler · GlobalExceptionHandler'
        },
        {
          k: '可观测',
          v: '慢 SQL 超过 100ms 记日志；Druid、Redis、服务器、SkyWalking 都有页面。',
          ev: 'slow-sql-millis: 100 · infra/views'
        }
      ]
    },
    {
      key: 'extension',
      index: '03',
      name: '弹性拓展',
      claim: '换供应商、加端、加模块，不动核心。',
      count: '9 条',
      rows: [
        {
          k: '加端不改分发',
          v: '三条前缀按 controller 包映射，接口放哪个包，前缀就定了。',
          ev: 'WebProperties'
        },
        {
          k: '模块化',
          v: '12 个 starter 按需引入，业务模块只依赖 *-api。',
          ev: 'kalimdor-starters'
        },
        {
          k: '换数据库',
          v: '多数据源可配；驱动已含 MySQL、达梦 DM8、openGauss、金仓、TDengine。',
          ev: 'spring.datasource.dynamic · kalimdor-dependencies'
        },
        {
          k: '换对象存储',
          v: '本地 / FTP / SFTP / S3 四类客户端；S3 覆盖 MinIO、阿里云、腾讯云、七牛、京东云。',
          ev: 'Local · Ftp · Sftp · S3 OSSClient'
        },
        {
          k: '换短信',
          v: '阿里云、腾讯云、华为云、七牛、京东云五个通道，另带钉钉调试。',
          ev: 'AliyunSmsClient 等 5 个'
        },
        {
          k: '换实时通道',
          v: 'WebSocket 四种发送器：本地、Redis、RabbitMQ、Kafka。',
          ev: 'Local / Redis / RabbitMQ / Kafka Sender'
        },
        {
          k: '换算法',
          v: 'AES、DES、RSA、MD5、SHA、HMAC、SM2、SM3、SM4 共 9 类。',
          ev: 'kalimdor-crypt-starter'
        },
        {
          k: '加 Agent 工具',
          v: '@McpMapping 登记，风险三级，限流 600 / 60 / 10 rpm，调用留审计。',
          ev: 'kalimdor.mcp.rate-limit.* · McpAuditService'
        },
        {
          k: '多租户',
          v: '租户上下文进数据库、Redis、Web、定时任务、RabbitMQ、Kafka。',
          ev: 'TenantDatabaseInterceptor · TenantRedisCacheManager · TenantJobAspect'
        }
      ]
    }
  ]
} as const

/** 屏 4：物料清单。九组功能，点名到页面与接口。 */
export const FEATURES = {
  no: '04',
  name: '清单',
  note: '物料清单 BOM · 九组功能',
  columns: ['组', '条目', '数量'],
  rows: [
    {
      group: '身份与账号',
      items: '账号密码 · 短信 · 社交 · 小程序微信 · 注册 · 找回密码 · 刷新令牌 · OAuth2 客户端与令牌 · MCP 令牌',
      count: '4 种登录'
    },
    {
      group: '组织与权限',
      items: '用户 · 角色 · 菜单 · 权限 · 部门 · 岗位 · 数据权限',
      count: '7 项'
    },
    {
      group: '系统配置',
      items: '字典类型 · 字典数据 · 参数 · 通知公告 · 站内信 · 站内信模板',
      count: '6 项'
    },
    {
      group: '消息通知',
      items: '邮件账号 / 模板 / 日志 · 短信渠道 / 模板 / 日志 / 回调',
      count: '7 项'
    },
    { group: '文件与存储', items: '文件 · 存储配置', count: '2 项' },
    { group: '任务与通道', items: '定时任务 · 执行日志 · WebSocket', count: '3 项' },
    {
      group: '运维审计',
      items: '操作日志 · 登录日志 · 接口访问日志 · 错误日志 · Druid · Redis · 服务器 · SkyWalking',
      count: '8 项'
    },
    { group: '多租户', items: '租户 · 租户套餐', count: '2 项' },
    {
      group: '开发支撑',
      items: 'sample_item 金样例 · codegen 生成 · MCP 登记 9 个工具',
      count: '9 个工具'
    }
  ],
  foot: '48 个接口：管理端 44 · 小程序 4　｜　44 个管理页　｜　4 类日志　｜　7 类脱敏　｜　5 种落库加密算法'
} as const
export const LIMITS = {
  title: '图注：边界、来源与下一步',
  limits: [
    { title: '不含行业业务逻辑', body: '行业规则、业务流程自己写，框架只提供通用能力。' },
    {
      title: '不给页面设计稿',
      body: '管理端骨架由 Element Plus 提供，业务页面自己写；框架不替你做交互设计。'
    },
    { title: '不锁部署形态', body: 'Jar 直接跑，或打成 Java 25 镜像，交到客户自己的环境。' }
  ],
  next: [
    { label: '看剖面', body: '五层结构与三个入口的关系。', href: '#arch' },
    { label: '看怎么用', body: '脚手架页：金样例 → codegen → verify。', href: './mono.html' },
    { label: '要工程文档或私有化评估', body: '联系我们。', href: '' }
  ],
  license: {
    label: '来源与授权',
    origin:
      '框架扩展自芋道源码（yudao / ruoyi-vue-pro）：模块划分、starter 命名与基础类沿用其体系；三端竖切与 Agent 入口是在此之上的扩展。',
    items: [
      {
        name: '服务端 · ruoyi-vue-pro',
        body: 'MIT License（Copyright © 2021 ruoyi-vue-pro）。源码文件保留原 @author 芋道源码 注释。',
        href: 'https://gitee.com/zhijiantianya/ruoyi-vue-pro'
      },
      {
        name: '管理端 · yudao-ui-admin-vue3',
        body: 'MIT License（Copyright © 2021-present Archer）。许可原文随仓库放在 kalimdor-admin-ui/LICENSE。',
        href: 'https://gitee.com/yudaocode/yudao-ui-admin-vue3'
      }
    ],
    note: 'MIT 允许商用、修改、再分发与销售；条件是在软件的所有副本或实质部分中保留版权与许可声明。'
  }
} as const

/* ------------------------------------------------------------------ *
 * 02 Kalimdor-Mono 脚手架页
 * ------------------------------------------------------------------ */

/** 脚手架页顶栏：六屏锚点 */
export const MONO_NAV = [
  { href: '#orient', label: '首页' },
  { href: '#scene', label: '场景' },
  { href: '#flow', label: '四步' },
  { href: '#shape', label: '仓库' },
  { href: '#idea', label: '理念' },
  { href: '#start', label: '上手' }
] as const

/** 屏 1：脚手架首屏，props 形状对齐 HeroSection 的 points / snippet / actions */
export const MONO_HERO = {
  kicker: '',
  brand: 'Kalimdor-Mono',
  tag: '一个仓库，三端竖切',
  lead: '后端、管理端、小程序、介绍站同仓同规范。加一个实体：照 sample_item 抄一遍，codegen 出骨架，verify 判完成。',
  points: [
    {
      title: '双环开发',
      body: 'SCDD（Spec-Code Dual-loop Development）：规范驱动代码，代码回证规范。'
    },
    { title: '一套接口规范', body: '同一个实体在三端各落一份，路径与命名固定。' },
    { title: '金样例就是写法', body: '照 sample_item 抄，不用重新发明页面骨架。' },
    { title: '一条命令判完成', body: 'verify 四步，任一失败即非 0。' }
  ],
  snippet: {
    title: '一条命令验收',
    lines: ['scripts/verify.ps1   # server compile → sql diff → admin-ui → miniapp'],
    note: 'verify 不覆盖 kalimdor-site，介绍站要单独 vue-tsc --noEmit 与 vite build。'
  },
  actions: [
    { href: '#scene', label: '看使用场景', ghost: false },
    { href: './index.html', label: '看框架', ghost: true }
  ]
} as const

export const SCENES = {
  title: '六类使用场景',
  lead: '先看处境，再看解法。日常开发三件，交付形态三件。',
  groups: [
    {
      name: '日常开发',
      items: [
        {
          title: '从零起一个全栈项目',
          pain: '后端脚手架、管理端骨架、小程序入口各搭一遍，一周过去还没写业务。',
          fix: '一个仓库拉起三端，接口规范与端口固定。',
          tags: ['admin-api', 'miniapp-api']
        },
        {
          title: '让 AI 写的代码能维护',
          pain: '风格漂移、越层调用、一次性代码。',
          fix: 'sample_item 是金样例，三端各一份；codegen_scaffold_entity 照着改名生成。',
          tags: ['金样例', 'codegen']
        },
        {
          title: '给代码生成一个基准',
          pain: '生成器各写各的模板，产出没人敢上线。',
          fix: '生成结果只是文本，落盘后必须过 verify 四步。',
          tags: ['verify']
        }
      ]
    },
    {
      name: '交付形态',
      items: [
        {
          title: '政企私有化交付',
          pain: '每个项目重做权限、审计、私有化。',
          fix: '权限、数据范围、租户隔离、审计都在 starter 里；Jar 或镜像直接交付。',
          tags: ['security', 'dp', 'tenant']
        },
        {
          title: '一个系统服务多个组织',
          pain: '隔离靠业务代码自觉，越权靠人盯。',
          fix: 'tenant 把租户上下文带进 DB、Redis、MQ、Web、Job，dp 再按部门收。',
          tags: ['tenant', 'dp']
        },
        {
          title: 'Agent 读业务数据',
          pain: '不给数据不行，直连库更不行。',
          fix: '9 个工具走 /mcp-api，有风险分级、限流、审计、脱敏。',
          tags: ['mcp']
        }
      ]
    }
  ]
} as const

export const FLOW = {
  title: '一遍走完',
  lead: '拿 sample_item 当样板，四步走完一个新实体。',
  columns: ['步', '做什么', '看得见的结果'],
  steps: [
    {
      n: '1',
      title: '金样例',
      body: '读 sample_item：后端 2 个接口（管理端 / 小程序各一）、管理端 1 页、小程序列表与详情 2 页。',
      result: '三端可运行的样板'
    },
    {
      n: '2',
      title: '生成',
      body: '调 codegen_scaffold_entity，传 module / entity / table / resource / displayName / errorCodeGroup。',
      result: '路径到源码，附菜单 SQL 与待办；只产文本'
    },
    {
      n: '3',
      title: '挂载与建表',
      body: '挂进 kalimdor-launcher 和管理端路由；改字段后跑 scripts/tools/DdlExporter.java。',
      result: '基线 SQL 自动同步，不手改'
    },
    {
      n: '4',
      title: '验收',
      body: '跑 scripts/verify.ps1：server compile → baseline sql diff → admin-ui → miniapp。',
      result: '任一失败即非 0'
    }
  ],
  note: 'verify 不覆盖 kalimdor-site，介绍站要单独 vue-tsc --noEmit 与 vite build。'
} as const

export const SHAPE = {
  title: '仓库长什么样',
  lead: '一个仓库，六个目录，端口固定。',
  dirs: [
    { name: 'kalimdor-server', body: '四层：framework / starters / modules / launcher' },
    { name: 'kalimdor-admin-ui', body: '管理端' },
    { name: 'kalimdor-miniapp', body: '原生微信小程序' },
    { name: 'kalimdor-site', body: '介绍站' },
    { name: 'kalimdor-design', body: '设计事实源与基线 SQL' },
    { name: 'scripts', body: 'verify / create-module / hash-password / tools' }
  ],
  ports: '后端 10101 · 管理端 10100 · 介绍站 10102'
} as const

export const IDEA = {
  title: '为什么这么设计',
  lead: '三条主张，每条都落在代码上。',
  points: [
    {
      title: '基本面先守住',
      body: '权限、数据范围、租户隔离、审计先到位，收益来自稳定可信的底盘。'
    },
    {
      title: '让 AI 有个下限',
      body: '金样例给写法，codegen 给结构，verify 给验收——三条都对着代码，不对着口号。'
    },
    {
      title: '再谈超预期',
      body: 'Agent 经 /mcp-api 读受控数据找异常；数据仍留在业务系统。'
    }
  ]
} as const

export const START = {
  title: '上手',
  lead: '本地五步，三端端口固定。',
  columns: ['步', '做什么', '怎么算完成'],
  steps: [
    {
      n: '1',
      title: '装环境',
      body: 'Java 25、MySQL 8.4、Redis 7、Maven、pnpm。',
      done: 'java -version 显示 25'
    },
    {
      n: '2',
      title: '起依赖',
      body: 'docker compose up -d，MySQL 在 8106，Redis 在 8100，库名 kalimdor。',
      done: '两个容器是 running'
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

export const FOOTER = {
  line: 'Kalimdor 框架 · Kalimdor-Mono 脚手架',
  slogan: SLOGAN,
  note: `${COMPANY}。本页为静态介绍，不连接业务接口。`
} as const




