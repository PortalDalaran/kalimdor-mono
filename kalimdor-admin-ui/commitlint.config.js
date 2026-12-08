// .commitlintrc.js
/** @type {import('cz-git').UserConfig} */
module.exports = {
  extends: ['@commitlint/config-conventional'],
  rules: {
    // @see: https://commitlint.js.org/#/reference-rules
    // type 类型定义，表示 git 提交的 type 必须在以下类型范围内
    'type-enum': [
      2,
      'always',
      [
        'feat', // 新增功能 feature
        'change', //需求变更
        'support', // 工具支持
        'fix', // 修复缺陷
        'docs', // 文档更新
        'style', // 代码格式(不影响代码运行的变动)
        'refactor', // 代码重构(既不增加新功能，也不是修复bug)
        'perf', // 性能优化
        'test', // 测试相关
        'build', // 构建相关
        'ci', // 持续集成
        'revert', // 回退代码
        'chore' // 构建过程或辅助工具的变动
      ]
    ],
    // subject 大小写不做校验
    'subject-case': [0]
  },
  prompt: {
    alias: { fd: 'docs: fix typos' },
    messages: {
      type: '选择你要提交的类型 :',
      scope: '选择一个提交范围（可选）:',
      customScope: '请输入自定义的提交范围 :',
      subject: '填写简短精炼的变更描述 :\n',
      body: '填写更加详细的变更描述（可选）。使用 "|" 换行 :\n',
      breaking: '列举非兼容性重大的变更（可选）。使用 "|" 换行 :\n',
      footerPrefixesSelect: '选择关联issue前缀（可选）:',
      customFooterPrefix: '输入自定义issue前缀 :',
      footer: '列举关联issue (可选) 例如: #31, #I3244 :\n',
      confirmCommit: '是否提交或修改commit ?'
    },
    // prettier-ignore
    types: [
      { value: 'feat',     name: 'feat:     新增功能 | A new feature' },
      { value: 'change',   name: 'change:   需求变更 | A change that affects the meaning of the code' },
      { value: 'support',  name: 'support:  工具支持 | A change that improves or adds functionality' },
      { value: 'fix',      name: 'fix:      修复缺陷 | A bug fix' },
      { value: 'docs',     name: 'docs:     文档更新 | Documentation only changes' },
      { value: 'style',    name: 'style:    代码格式 | Changes that do not affect the meaning of the code' },
      { value: 'refactor', name: 'refactor: 代码重构 | A code change that neither fixes a bug nor adds a feature' },
      { value: 'perf',     name: 'perf:     性能提升 | A code change that improves performance' },
      { value: 'test',     name: 'test:     测试相关 | Adding missing tests or correcting existing tests' },
      { value: 'build',    name: 'build:    构建相关 | Changes that affect the build system or external dependencies' },
      { value: 'ci',       name: 'ci:       持续集成 | Changes to our CI configuration files and scripts' },
      { value: 'revert',   name: 'revert:   回退代码 | Revert to a commit' },
      { value: 'chore',    name: 'chore:    其他修改 | Other changes that do not modify src or test files' },
    ],
    useEmoji: false, // 是否开启 commit message 带有 Emoji 字符。
    emojiAlign: 'center', // 设置 Emoji 字符 的 位于头部位置
    useAI: false,
    aiNumber: 1,
    themeColorCode: '', // 设置提示查询器主题颜色, cyan青色
    scopes: [], // 自定义选择 模块范围 命令行显示信息
    allowCustomScopes: true, // 是否在选择 模块范围 显示自定义选项(custom)
    allowEmptyScopes: true, // 是否在选择 模块范围 显示为空选项(empty)
    customScopesAlign: 'bottom', // 设置 选择范围 中 为空选项(empty) 和 自定义选项(custom) 的 位置
    customScopesAlias: 'custom', // 自定义 选择范围 中 自定义选项(custom) 在命令行中显示的 名称
    emptyScopesAlias: 'empty', // 自定义 选择范围 中 为空选项(empty) 在命令行中显示的 名称
    upperCaseSubject: false, // 是否自动将简短描述(subject)第一个字符进行大写处理
    markBreakingChangeMode: false, // 添加额外的问题重大变更(BREAKING CHANGES)提问，询问是否需要添加 "!" 标识于
    allowBreakingChanges: ['feat', 'fix'], // 允许出现 重大变更(BREAKING CHANGES)的特定 type
    breaklineNumber: 100, // 详细描述(body)和重大变更(BREAKING CHANGES)中根据字符超过该数值自动换行
    breaklineChar: '|', // 详细描述(body)和重大变更(BREAKING CHANGES)中换行字符
    skipQuestions: [], // 自定义选择指定的问题不显示
    issuePrefixes: [
      // 如果使用 gitee 作为开发管理
      { value: 'link', name: 'link:     链接 ISSUES 进行中' },
      { value: 'closed', name: 'closed:   标记 ISSUES 已完成' }
    ], // 自定义选择issue前缀
    customIssuePrefixAlign: 'top', // 设置 选择 issue 前缀 中 跳过选项(skip) 和 自定义选项(custom) 的 位置
    emptyIssuePrefixAlias: 'skip', // 自定义 选择 issue 前缀 中 跳过选项(skip) 在命令行中显示的 名称
    customIssuePrefixAlias: 'custom', // 自定义 选择 issue 前缀 中 自定义选项(custom) 在命令行中显示的 名称
    allowCustomIssuePrefix: true, // 是否在选择 ISSUE 前缀 显示自定义选项(custom)
    allowEmptyIssuePrefix: true, // 是否在选择 ISSUE 前缀 显示为跳过选项(skip)
    confirmColorize: true, // 确定提交中模板 commit message 是否着色
    maxHeaderLength: Infinity, // 定义commit message中的 header 长度, 给予在命令行中的校验信息
    maxSubjectLength: Infinity, // 定义commit message中的 subject 长度, 给予在命令行中的校验信息
    minSubjectLength: 0, // 定义commit message中的 subject 长度, 给予在命令行中的校验信息
    scopeOverrides: undefined, // 自定义选择了特定类型后 覆盖模块范围 命令行显示信息
    defaultBody: '', // 在 详细描述 中是否使用显示默认值
    defaultIssues: '', // 在 输入ISSUE 中是否使用显示默认值
    defaultScope: '', // 如果 defaultScope 与在选择范围列表项中的 value 相匹配就会进行星标置顶操作。
    defaultSubject: '' // 在 简短描述 中是否使用显示默认值
  }
}
