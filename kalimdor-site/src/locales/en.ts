import type { SiteCopy } from '../i18n'

/**
 * 介绍站英文文案。事实与中文包对齐，措辞与仓库根 README 的 English 一节一致。
 * 数字、端口、命令、模块名不译。
 */
export const en: SiteCopy = {
  LOGO_SRC: '../logo.png',
  COMPANY: 'Chongqing Xiaochuang Digital Technology Co., Ltd.',
  SLOGAN: 'Lift code quality. Run the digital world with agents.',
  LANG: {
    label: '中文',
    aria: 'Switch to Chinese',
    hreflang: 'zh-CN',
    hrefs: {
      mono: '../index.html',
      framework: '../framework.html',
      coop: '../cooperation.html'
    }
  },
  CHROME: {
    pageSwitch: 'Pages',
    pageSections: 'On this page',
    menu: 'Menu',
    close: 'Close',
    contact: 'Contact',
    wechat: 'WeChat',
    themeToDark: 'Light theme, switch to dark',
    themeToLight: 'Dark theme, switch to light',
    writeTo: 'Write to',
    deliverable: 'Output',
    deliveryLabel: 'DELIVERY',
    boundaryLabel: 'BOUNDARY',
    limitsName: 'Limits',
    frameworkLimitsNote: 'Out of scope · where it comes from',
    sceneName: 'Scenes',
    sceneNote: 'Three scenes · stand up, control, connect',
    scenePain: 'Now',
    sceneFix: 'Fix',
    sceneGain: 'Gain',
    flowName: 'Usage',
    flowNote: 'Five steps · clone to first entity',
    scddNote: 'Spec drives code · code proves the spec',
    shapeName: 'Repo',
    shapeNote: 'Six directories · one job each',
    calloutSep: ', '
  },
  PAGE_LINKS: [
    { key: 'mono', href: './index.html', label: 'Scaffold' },
    { key: 'framework', href: './framework.html', label: 'Framework' },
    { key: 'coop', href: './cooperation.html', label: 'Partner' }
  ],
  FRAMEWORK_NAV: [
    { href: '#intro', label: 'Intro' },
    { href: '#arch', label: 'Layers' },
    { href: '#proof', label: 'Supports' },
    { href: '#start', label: 'Start' },
    { href: '#limits', label: 'Limits' }
  ],
  FRAMEWORK_INTRO: {
    brand: 'Kalimdor',
    tagLines: ['Admin'],
    leadStrong: [
      'Permission, tenants, storage, SMS, third-party login, and MCP tools are already running in this repository.'
    ],
    spec: {
      caption: 'COMPOSITION',
      rows: [
        {
          k: 'Build',
          v: 'JDK 25 · Spring Boot 3.5',
          note: 'Admin UI: Vue 3.5 · Element Plus 2.14\nMini program: native TypeScript'
        },
        {
          k: 'License',
          v: 'MIT',
          note: 'Commercial use and modification are allowed. Keep the copyright notice.'
        },
        {
          k: 'Repo',
          v: 'One repo',
          note: 'Server, admin UI, mini program'
        }
      ]
    }
  },
  ARCH: {
    no: '02',
    name: 'Layers',
    note: 'Source layout, not a deployment diagram',
    caption: 'Table 2-1  Five layers. Each entry has its own prefix.',
    layers: [
      {
        id: 'entry',
        code: 'L1',
        label: 'Entry',
        small: '',
        text: 'Admin /admin-api · mini program /miniapp-api · agent /mcp-api',
        impl: 'Three mappings on WebProperties'
      },
      {
        id: 'band',
        code: 'L2',
        label: 'Security',
        small: 'cuts across layers',
        text: 'Token auth → RBAC → data permission → tenant context → four audit logs',
        impl: 'TokenAuthenticationFilter · DeptDataPermissionRule'
      },
      {
        id: 'modules',
        code: 'L3',
        label: 'Modules',
        small: 'the only layer you write',
        text: 'system · infra · auth · sample — write only here',
        impl: 'Depend only on *-api. Cross-module calls have a contract.'
      },
      {
        id: 'starters',
        code: 'L4',
        label: 'Starters',
        small: '12 starters, opt in',
        text: '12 starters, pulled in as needed: web · security · mybatis · redis · mq · job …',
        impl: 'kalimdor-starters'
      },
      {
        id: 'infra',
        code: 'L5',
        label: 'Infrastructure',
        small: 'swappable',
        text: 'MySQL · Dameng · openGauss · Kingbase · Redis · object storage · Quartz',
        impl: 'Swap the vendor by swapping the implementation'
      }
    ],
    entry: [
      { name: 'Admin', path: '/admin-api' },
      { name: 'Mini program', path: '/miniapp-api' },
      { name: 'Agent', path: '/mcp-api' }
    ],
    bandText: 'Token auth  →  RBAC  →  data permission  →  tenant context  →  four audit logs',
    modules: [
      {
        no: '01',
        name: 'system',
        text: 'Users · roles · menus · departments · posts · dictionaries · tenants',
        count: '19 controllers'
      },
      {
        no: '02',
        name: 'infra',
        text: 'Files · SMS · mail · jobs · logs · config',
        count: '16 controllers'
      },
      {
        no: '03',
        name: 'auth',
        text: 'Login · OAuth2 · social · mini-program members',
        count: '11 controllers'
      },
      { no: '04', name: 'sample', text: 'Golden example, sample_item', count: '2 controllers' }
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
      'MySQL · Dameng · openGauss · Kingbase · TDengine　｜　Redis　｜　object storage　｜　Quartz　｜　logs',
    callouts: [
      {
        no: '1',
        title: 'The prefix follows the package',
        sub: 'a new client is one new package',
        layer: 'entry'
      },
      {
        no: '2',
        title: 'One auth pass, shared by all four checks',
        sub: 'business code does not repeat it',
        layer: 'band'
      },
      {
        no: '3',
        title: 'Modules depend only on *-api',
        sub: 'cross-module calls have a contract',
        layer: 'modules'
      },
      {
        no: '4',
        title: 'A starter loads only if you depend on it',
        sub: 'leave it out and it stays out',
        layer: 'starters'
      },
      {
        no: '5',
        title: 'Swap the vendor, swap the implementation',
        sub: 'the core stays',
        layer: 'infra'
      }
    ],
    titleBlock: {
      name: 'Kalimdor layers',
      scale: '1 : 1',
      version: 'v1.0.0',
      unit: 'mm',
      author: 'kalimdor-design',
      date: '2026.11.26'
    },
    hint: 'Hover a block to see its class and config key.'
  },
  PILLARS: {
    no: '03',
    name: 'Supports',
    note: 'Three claims · nine groups attached',
    foot: [
      {
        k: 'Nine groups',
        v: 'Identity and accounts, 4 login methods · organization and permission, 7 · system config, 6 · messaging, 7 · files and storage, 2 · jobs and channels, 3 · operations audit, 8 · multi-tenant, 2 · developer support, 9 tools'
      },
      {
        k: 'Scale',
        v: '48 APIs: admin 44 · mini program 4　｜　44 admin pages　｜　4 log types　｜　7 mask processors　｜　5 field encryptors'
      }
    ],
    groups: [
      {
        key: 'security',
        index: '01',
        name: 'Security',
        claim: 'Traffic and storage are encrypted. Every step leaves an audit trail.',
        count: '7 items',
        rows: [
          {
            k: 'Transport',
            v: 'Request decryption and response encryption. AES, RSA, SM4, or SM2.'
          },
          {
            k: 'Storage',
            v: '5 predefined field encryptors. Values are ciphertext in the database.'
          },
          { k: 'Masking', v: '7 built-in processors mask fields by annotation.' },
          {
            k: 'Login',
            v: 'Password, SMS, social, and WeChat mini program. OAuth2 uses a dual-token pair. MCP has its own token type.'
          },
          {
            k: 'Access',
            v: 'RBAC, feature permission, data permission, and tenant, decided in one pass.'
          },
          {
            k: 'Audit',
            v: 'Operation, login, API access, and error logs. MCP calls are audited separately and redacted.'
          },
          {
            k: 'Input',
            v: 'XSS filters and parameter validation. Annotated SQL on mappers is disallowed.'
          }
        ]
      },
      {
        key: 'stability',
        index: '02',
        name: 'Stability',
        claim: 'One failing point is not a failing system.',
        count: '4 items',
        rows: [
          {
            k: 'Instances',
            v: 'Sessions live only in Redis, so nodes come and go. The cluster claims scheduled jobs. A job runs on one node, and a shutdown waits for it to finish.'
          },
          {
            k: 'Messages',
            v: 'A message is deleted only after the consumer acknowledges it. Unacknowledged messages are redelivered. Streams are capped and do not grow without bound.'
          },
          {
            k: 'Isolation',
            v: 'Three risk levels use separate thread pools and separate quotas. One saturated pool does not spill. Login and tenant context still propagate.'
          },
          {
            k: 'Edge',
            v: 'Pool checks, timeouts, and retries. One response and exception shape. Stack traces stay inside. Slow SQL is logged.'
          }
        ]
      },
      {
        key: 'extension',
        index: '03',
        name: 'Extension',
        claim: 'Swap a vendor, add a client, or add a module without moving the core.',
        count: '4 items',
        rows: [
          {
            k: 'Swap',
            v: 'Five database drivers, multiple object-storage and SMS channels, and four realtime senders. Callers stay put when the vendor changes.'
          },
          {
            k: 'Clients',
            v: 'Three prefixes follow the controller package: admin-api, miniapp-api, mcp-api. A new client is one new package.'
          },
          {
            k: 'Modules',
            v: '12 starters, pulled in as needed. A business module depends only on another module’s *-api. The interface holds the contract.'
          },
          {
            k: 'Agent tools',
            v: 'Registering a tool turns it on. Risk grade, rate limit, and audit attach with the registration.'
          }
        ]
      }
    ]
  },
  QUICKSTART: {
    no: '04',
    name: 'Start',
    note: 'Five steps · fixed ports',
    caption: 'Table 4-1  Five local steps, each with a result you can check.',
    lead: 'Install the toolchain, start the dependencies, initialize, edit config, start. After five steps all three clients run locally.',
    steps: [
      {
        n: '1',
        title: 'Install',
        body: 'Java 25, MySQL 8.0.44, Redis 8.10.2, Maven, and pnpm.',
        done: 'java -version shows 25'
      },
      {
        n: '2',
        title: 'Compose',
        body: 'On Windows, install WSL2 first, preferably WSL 3, from https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi . Then install Docker Desktop with the WSL2 backend and run docker compose up -d. MySQL on 8106, Redis on 8100, database name kalimdor.',
        done: 'WSL2 is available and both containers are running'
      },
      {
        n: '3',
        title: 'Import',
        body: 'Import in order: system → infra → auth → sample → quartz → 00-baseline-seed.',
        done: 'Tables exist, admin can log in'
      },
      {
        n: '4',
        title: 'Config',
        body: 'Edit database, Redis, and storage in the local application config.',
        done: 'Startup reports no errors'
      },
      {
        n: '5',
        title: 'Start',
        body: 'Backend 10101, admin UI 10100, intro site 10102.',
        done: 'All three open'
      }
    ],
    closing:
      'It does not write your business logic or design your pages. For engineering docs or a private deployment review, write to us.'
  },
  LIMITS: {
    title: 'Limits: what is out, and where it comes from',
    limits: [
      {
        title: 'No domain logic',
        body: 'Domain rules and processes are yours. The framework provides shared capabilities.'
      },
      {
        title: 'No page mockups',
        body: 'The admin shell is Element Plus. Business pages are yours. The framework does not design the interaction.'
      },
      {
        title: 'No fixed deploy',
        body: 'Run the jar, or ship a Java 25 image into your own environment.'
      }
    ],
    license: {
      label: 'License',
      origin:
        'MIT License: use, copy, modify, merge, publish, distribute, and sell, provided the copyright and permission notice stay with every copy or substantial portion. Copyright (c) 2026 Kalimdor.',
      note: 'This framework extends ruoyi-vue-pro and yudao-ui-admin-vue3 from 芋道源码. Both are MIT. Thank you.'
    }
  },
  MONO_NAV: [
    { href: '#intro', label: 'Intro' },
    { href: '#scene', label: 'Scenes' },
    { href: '#usage', label: 'Usage' },
    { href: '#shape', label: 'Repo' },
    { href: '#scdd', label: 'SCDD' }
  ],
  MONO_INTRO: {
    brand: 'Kalimdor-Mono',
    tag: 'AI co-development scaffold',
    claim: ['The code base', 'for the agent era'],
    lede: 'Built after practicing vibe coding on the Kalimdor admin console, then shaped by the SCDD dual loop, with stability and trust as the goal.',
    points: [
      {
        k: 'SCDD dual loop',
        tag: 'Original',
        v: 'Spec-Code Dual-loop Development: the spec drives the code, and the code proves the spec. Plan, docs, and code stay aligned. Agent output stays inside the spec.'
      },
      {
        k: 'Shared context',
        v: 'Requirements, design, and code land in fixed directories and go into Git with the change. People and agents read the same facts. They do not invent a second style.'
      },
      {
        k: 'An agent entry',
        v: 'Agents connect through MCP. Permission narrows them to a module, a resource, and an action. Risk is graded. Data stays in the business system.'
      }
    ]
  },
  SCENES: {
    title: 'Three situations',
    lead: 'Whether you write code, write product, or just started vibe coding, the work on the table is the same three jobs: stand the project up, keep the code in check, and hand the system to an AI.',
    items: [
      {
        title: 'Start a full-stack project from zero',
        pain: 'A new project usually means building the backend skeleton, the admin pages, and the mini-program entry separately. Each side picks its own port, API prefix, and auth. The three sides are still not talking, and the business code has not started.',
        fix: 'One repository brings all three up: backend on 10101, admin UI on 10100, mini program on /miniapp-api. Login, permission, tenant, and audit come from starters and are ready to use. The cost is that code stays in the given layers; a call that skips a layer fails verification.',
        gain: 'Business work starts on day one.',
        tags: ['admin-api', 'miniapp-api', 'starter']
      },
      {
        title: 'Keep generated code under control',
        pain: 'When AI-written and hand-written code sit in the same project, names, layers, and error codes drift. A review cannot tell which difference is intentional.',
        fix: 'One working slice is the template. The golden example covers all three clients, and APIs, pages, and error codes follow it. A new entity starts from scripts/tools/Codegen.java, then verification runs. The template owns the skeleton and the style. Business logic is still yours.',
        gain: 'New people and agents share one reference.',
        tags: ['Sample', 'Codegen', 'Verify']
      },
      {
        title: 'Give the system an AI wing',
        pain: 'If data only lives on screens, every number is a ticket, a wait, and a second check. Contracts and spreadsheets are typed in row by row.',
        fix: 'Read and write on an entity are exposed as MCP tools under the same permission codes. An agent composes, calculates, and writes back in place. Documents are extracted field by field and stored. Scope and audit rules are the same for agents and staff. An over-reach is blocked.',
        gain: 'Staff and agents use one data set and one permission set.',
        tags: ['mcp', 'scope', 'audit']
      }
    ]
  },
  FLOW: {
    title: 'How to use it',
    lead: 'From the clone to the first business entity is five steps. The first three line up the machine and the understanding. The last two hand the work to an agent.',
    repos: [
      { name: 'GitHub', href: 'https://github.com/PortalDalaran/kalimdor-mono' },
      { name: 'Gitee', href: 'https://gitee.com/aohee/kalimdor-mono' }
    ],
    command: {
      lines: [
        { bin: 'docker compose up -d', comment: '# MySQL 8106 · Redis 8100' },
        { bin: 'scripts/verify.ps1', comment: '# any of the four steps failing exits non-zero' }
      ]
    },
    steps: [
      {
        n: '1',
        title: 'Clone',
        body: 'Clone the repo. On Windows, install WSL2 first, preferably WSL 3, from https://f-mono.kalimdor.top/wsl.3.0.5.0.x64.msi . Then start MySQL and Redis, and run verification once. If all four steps pass, the environment is clean. If one is red, fix the environment before writing code.',
        result: 'It compiles and the schema loads'
      },
      {
        n: '2',
        title: 'Hand it over',
        body: 'Open the repository root in an agent that can read files. First, have it read AGENTS.md and the README and topics under kalimdor-design. The spec, the layers, and the definition of done are in there.',
        result: 'The agent holds the same spec'
      },
      {
        n: '3',
        title: 'Run the demo',
        body: 'Start the backend on 10101 and the admin UI on 10100, open the sample module, and walk list, create, and edit. If it runs, the environment and the reading of the spec match.',
        result: 'sample_item supports create, read, update, delete'
      },
      {
        n: '4',
        title: 'Describe the scene',
        body: 'Say it in plain language: who, in what situation, does what, and wants which result. For example, “At month end a buyer has to file a batch of contracts, and the numbers are on the scans.” The agent writes a topic and produces a versioned requirement, prototype, design, and implementation plan. You sign off.',
        result: 'A plan you can execute'
      },
      {
        n: '5',
        title: 'Follow the plan',
        body: 'Run scripts/tools/Codegen.java for the skeleton, fill in the business logic, attach the menu and the table, and run the four verification steps. Each step closes on verification. What changed is written back into the docs, and the version moves with it.',
        result: 'An entity that can ship'
      }
    ],
    note: 'Verification does not cover the intro site. Changes under kalimdor-site need their own vue-tsc --noEmit and vite build.'
  },
  SHAPE: {
    title: 'The repository',
    lead: 'One repository, six directories, fixed ports.',
    root: 'kalimdor-mono',
    dirs: [
      { name: 'kalimdor-server', body: 'Four layers: framework / starters / modules / launcher' },
      { name: 'kalimdor-admin-ui', body: 'Admin UI, port 10100' },
      { name: 'kalimdor-miniapp', body: 'Native WeChat mini program' },
      { name: 'kalimdor-site', body: 'Intro site, port 10102' },
      { name: 'kalimdor-design', body: 'Design source of truth and baseline SQL' },
      { name: 'scripts', body: 'verify / create-module / hash-password / tools' }
    ],
    exit: [
      { k: 'Entry', v: '/admin-api\n/miniapp-api\n/mcp-api' },
      { k: 'Verify', v: 'scripts/verify.ps1 · four steps' },
      { k: 'Spec', v: 'kalimdor-design/current' }
    ]
  },
  SCDD: {
    title: 'SCDD dual loop',
    tag: 'Original',
    full: 'Spec-Code Dual-loop Development',
    lead: 'The spec drives the code, and the code proves the spec. Plan, docs, and code stay aligned. Agent output stays inside the spec.',
    loop: [
      {
        k: 'Make the plan',
        v: 'Multi-turn conversation with an AI becomes a topic. After sign-off it becomes a versioned requirement, prototype, design, and implementation plan.'
      },
      {
        k: 'Code to the plan',
        v: 'Follow the coding spec and the plan. Requirements, design, and code land in fixed directories and are committed with the change.'
      },
      {
        k: 'Prove it',
        v: 'After tests, fix defects, tighten the requirement, and change the code again. Write the missing detail back. People and agents read one context.'
      },
      {
        k: 'Archive',
        v: 'A large change bumps the major version and keeps the old docs. A small change bumps the minor version. The version lines up with the Git message and the framework version.'
      }
    ]
  },
  COOP_NAV: [
    { href: '#coop', label: 'Overview' },
    { href: '#gains', label: 'Gains' },
    { href: '#steps', label: 'Replace' },
    { href: '#scope', label: 'Delivery' },
    { href: '#faq', label: 'FAQ' }
  ],
  COOP_INTRO: {
    claim: ['After the upgrade, the agent takes the daily work', 'People focus on growth'],
    lede: 'Order entry, reconciliation, data analysis: this daily work is done by the agent now, through the same permissions and the same audit trail, with every action booked. People step out of it and put their hours on growth: which line deserves more investment, which customer deserves a call, which definition needs changing.',
    facts: [
      {
        k: 'How it is built',
        v: 'Rebuilt on the scaffold, not hand-rewritten: the example sets the pattern, codegen emits the skeleton, verify decides done. Run the same job ten times, get the same thing.'
      },
      {
        k: 'How the agent gets in',
        v: '/mcp-api ships on day one: reads, writes and exports pass permissions and audit first, with risk tiers and rate limits wired at tool registration.'
      },
      {
        k: 'When it shows',
        v: 'From cutover day: daily operations, metric deviations and inspection move into the agent one piece at a time. Which pieces go first is your call.'
      }
    ]
  },
  COOP_GAINS: {
    no: '02',
    name: 'Gains',
    note: 'Six things · ready when the system moves',
    rows: [
      {
        no: '01',
        k: 'Runtime',
        v: 'The runtime and the UI move together: JDK 25, Spring Boot 3.5, admin UI on Vue 3. First screen, lists, and forms are drawn for how people work now.',
        anchor: 'JDK 25 · Vue 3'
      },
      {
        no: '02',
        k: 'Safety',
        v: 'Payloads and stored fields can be encrypted. Seven mask processors attach by annotation. Permission is RBAC plus data permission and tenant. Operation, login, API, and error logs stay. The records an MLPS review asks for are in the system.',
        anchor: 'RBAC · four logs'
      },
      {
        no: '03',
        k: 'Reach',
        v: 'A new client is one package. /admin-api, /miniapp-api, and /mcp-api are dispatched by controller package. A new business module pulls in the starters it needs. What you do not depend on does not load.',
        anchor: 'starter · three prefixes'
      },
      {
        no: '04',
        k: 'Data',
        v: 'One model and one dictionary. Report definitions live in one place. How each old column lands in the new model is a mapping checked in with the code.',
        anchor: 'dictionary · field map'
      },
      {
        no: '05',
        k: 'Agents',
        v: 'Agents come in through /mcp-api, and the daily work of order entry, lookups, exports and reports goes through there first. Reads and writes use the same permission and audit. Risk grade, rate limit, and audit attach when a tool is registered. An over-reach is blocked.',
        anchor: 'MCP · audit'
      },
      {
        no: '06',
        k: 'Keeping it up',
        v: 'The agent joins inspection and triage, acts on playbooks, and its actions land in the same audit trail. Swap a vendor by changing the implementation, not the business code.',
        anchor: 'inspection · rollback'
      }
    ]
  },
  COOP_STEPS: {
    no: '03',
    name: 'Replace',
    note: 'Four steps · each with an output',
    lead: 'A full replacement fails in two ways: halfway through, a pile of features was never listed, or after cutover the data does not match. Each step closes one of those.',
    steps: [
      {
        n: '01',
        title: 'Inventory',
        body: 'List the features in use, the tables, and the external integrations. Mark what nobody uses. Dropping it is cheaper than moving it.',
        out: 'Feature list · data dictionary · move or drop'
      },
      {
        n: '02',
        title: 'Align',
        body: 'Map each old field onto the new model. Freeze permission, dictionaries, and coding rules first. Effort and price are real only after this conversation.',
        out: 'Field map · API and page list'
      },
      {
        n: '03',
        title: 'Rebuild',
        body: 'Stand the new system up on JDK 25 + Spring Boot 3.5 + Vue 3. The example sets the style and scripts/tools/Codegen.java produces the skeleton. Run the migration at least twice. Keep old and new side by side and reconcile table by table until the diff is zero. This stretch costs the most people and saves the most later.',
        out: 'A running system · migration scripts · reconciliation'
      },
      {
        n: '04',
        title: 'Cut over',
        body: 'Pick a window and switch traffic. The old system becomes read-only and stays as the archive. Write the rollback before you touch the switch, then watch it for a while.',
        out: 'Cutover log · rollback · handover'
      }
    ],
    whyTitle: 'Why the whole system, not a patch at a time',
    whyLede:
      'Patching looks safer. In practice two systems live side by side: APIs stay compatible, tests run twice, and one requirement is changed in two places. A full replacement keeps that cost inside a few weeks. Afterward there is one codebase.',
    why: [
      {
        k: 'One entry',
        v: 'Opening an agent entry inside the old architecture means another patch on old code. After the rebuild the entry is already there.'
      },
      {
        k: 'One acceptance',
        v: 'Every day the two systems coexist, someone watches both, and tests run twice.'
      },
      {
        k: 'One training',
        v: 'Accounts, permission, and menus move once. Staff do not learn two consoles.'
      },
      {
        k: 'One codebase',
        v: 'The complexity sits in those weeks. After that, one codebase is maintained.'
      }
    ]
  },
  COOP_SCOPE: {
    no: '04',
    name: 'Delivery',
    note: 'Pay by phase · accept by phase',
    lead: 'Work follows milestones. Each phase leaves something you can put on the table. If it is not right, stop there.',
    deliver: [
      {
        k: 'Pay by phase',
        v: 'Inventory, alignment, rebuild, and cutover are priced separately. Each one can be accepted. Stopping has a bound.'
      },
      {
        k: 'Source as you go',
        v: 'Each phase ends with a set: the mapping, the migration scripts, and the deploy scripts in the repository. No single archive at the end.'
      }
    ],
    bounds: [
      {
        k: 'No business rules',
        v: 'How approval works and how fees are calculated belong to your domain. You give the rules. We implement them.'
      },
      {
        k: 'No visual design',
        v: 'The admin UI uses the existing component set. It is usable, not a brand piece. A separate visual design is a separate engagement.'
      },
      {
        k: 'No dirty-data cleanup',
        v: 'You decide what historical data means. Cleanup rules can be discussed. Which rows count as correct is a business call.'
      },
      {
        k: 'How much AI takes on depends on definitions',
        v: 'Where definitions are messy or fields do not line up, the agent can only flag anomalies, not take the work. Sort the definitions first; then taking over is a real conversation.'
      },
      {
        k: 'No local patches',
        v: 'A job that only changes a few screens is usually a poor fit. The result is still the old architecture, and it has to be replaced again.'
      }
    ]
  },
  COOP_FAQ: {
    no: '05',
    name: 'FAQ',
    note: 'Six questions · the ones that decide',
    items: [
      {
        q: 'Does the service have to stop?',
        a: 'The traffic switch itself stops the service, usually at night or over a weekend. Migration, reconciliation, and integration finish in a test environment. The window is only the switch and the check, kept to a few hours.'
      },
      {
        q: 'Can data be lost?',
        a: 'A full backup is taken before migration, and the scripts can be rerun. After cutover the old database stays read-only for a while. If something is wrong, the rollback returns to the old system, which is still there.'
      },
      {
        q: 'How long does it take?',
        a: 'Three things decide it: how many tables, how many external integrations, and whether there is a mini program. After inventory and alignment we can give a phased schedule. The first meeting does not guess a duration.'
      },
      {
        q: 'What does it cost?',
        a: 'Priced by phase. The inventory phase is listed on its own, and it is the smallest. If that conversation does not hold, both sides stop there.'
      },
      {
        q: 'What is left for people once the agent takes over?',
        a: 'Judgement and the outside world: reading the list, deciding whether to chase it, talking to customers, writing the rules. Order entry, reconciliation, reports and inspection go to the agent. Which pieces move first, and which never do, is settled before cutover.'
      },
      {
        q: 'Who maintains it afterward?',
        a: 'Either way. Hand it to your team: source, docs, and deploy scripts are in the repository. Or we keep it on a yearly retainer, with routine checks and emergency fixes.'
      }
    ]
  },
  COOP_CONTACT: {
    title: 'Bring the system as it is',
    lede: 'You do not need a requirements document first. Tell us the three things below and we can answer on one page: what can move as a whole, and what data has to be filled in first.',
    items: [
      'Rough scale: how many tables, how many clients, how many machines',
      'Stack and deploy: language, framework, and where it runs',
      'The two or three things you most want: a new client, MLPS, a database change, and which daily jobs the agent should take first'
    ],
    note: 'The first conversation signs nothing. A wrong read does not cost you.'
  },
  FOOTER: {
    contact: 'aohee@163.com',
    wechat: 'kenaohee'
  }
}
