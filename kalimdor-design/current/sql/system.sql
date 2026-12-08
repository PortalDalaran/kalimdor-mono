-- system 模块建表脚本
-- 由 scripts/tools/DdlExporter.java 从 DO 源码生成，请勿手改；DO 变更后重跑
-- MySQL 8+

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `system_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `name` varchar(255) DEFAULT NULL COMMENT '部门名称',
  `parent_id` bigint DEFAULT NULL COMMENT '父部门ID',
  `sort` int DEFAULT NULL COMMENT '显示顺序',
  `leader_user_id` bigint DEFAULT NULL COMMENT '负责人',
  `phone` varchar(64) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(255) DEFAULT NULL COMMENT '邮箱',
  `status` int DEFAULT NULL COMMENT '部门状态',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

CREATE TABLE IF NOT EXISTS `system_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位序号',
  `name` varchar(255) DEFAULT NULL COMMENT '岗位名称',
  `code` varchar(64) DEFAULT NULL COMMENT '岗位编码',
  `sort` int DEFAULT NULL COMMENT '岗位排序',
  `status` int DEFAULT NULL COMMENT '状态',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

CREATE TABLE IF NOT EXISTS `system_user_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint DEFAULT NULL COMMENT '用户 ID',
  `post_id` bigint DEFAULT NULL COMMENT '角色 ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和岗位关联';

CREATE TABLE IF NOT EXISTS `system_dict_data` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典数据编号',
  `sort` int DEFAULT NULL COMMENT '字典排序',
  `label` varchar(255) DEFAULT NULL COMMENT '字典标签',
  `value` varchar(255) DEFAULT NULL COMMENT '字典值',
  `dict_type` varchar(64) DEFAULT NULL COMMENT '字典类型',
  `status` int DEFAULT NULL COMMENT '状态',
  `color_type` varchar(64) DEFAULT NULL COMMENT '颜色类型',
  `css_class` varchar(255) DEFAULT NULL COMMENT 'css 样式',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

CREATE TABLE IF NOT EXISTS `system_dict_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典主键',
  `name` varchar(255) DEFAULT NULL COMMENT '字典名称',
  `type` varchar(64) DEFAULT NULL COMMENT '字典类型',
  `status` int DEFAULT NULL COMMENT '状态',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `deleted_time` datetime DEFAULT NULL COMMENT '删除时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

CREATE TABLE IF NOT EXISTS `system_operate_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪编号',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `type` varchar(64) DEFAULT NULL COMMENT '操作模块类型',
  `sub_type` varchar(64) DEFAULT NULL COMMENT '操作名',
  `biz_id` bigint DEFAULT NULL COMMENT '操作模块业务编号',
  `action` varchar(255) DEFAULT NULL COMMENT '日志内容，记录整个操作的明细',
  `extra` varchar(255) DEFAULT NULL COMMENT '拓展字段，有些复杂的业务，需要记录一些字段 ( JSON 格式 )',
  `request_method` varchar(255) DEFAULT NULL COMMENT '请求方法名',
  `request_url` varchar(512) DEFAULT NULL COMMENT '请求地址',
  `user_ip` varchar(64) DEFAULT NULL COMMENT '用户 IP',
  `user_agent` varchar(255) DEFAULT NULL COMMENT '浏览器 UA',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS `system_mail_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `mail` varchar(255) DEFAULT NULL COMMENT '邮箱',
  `username` varchar(255) DEFAULT NULL COMMENT '用户名',
  `password` varchar(256) DEFAULT NULL COMMENT '密码',
  `host` varchar(255) DEFAULT NULL COMMENT 'SMTP 服务器域名',
  `port` int DEFAULT NULL COMMENT 'SMTP 服务器端口',
  `ssl_enable` bit(1) DEFAULT NULL COMMENT '是否开启 SSL',
  `starttls_enable` bit(1) DEFAULT NULL COMMENT '是否开启 STARTTLS',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱账号 DO';

CREATE TABLE IF NOT EXISTS `system_mail_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志编号，自增',
  `user_id` bigint DEFAULT NULL COMMENT '用户编码',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `to_mails` varchar(1024) DEFAULT NULL COMMENT '接收邮箱地址',
  `cc_mails` varchar(1024) DEFAULT NULL COMMENT '接收邮箱地址',
  `bcc_mails` varchar(1024) DEFAULT NULL COMMENT '密送邮箱地址',
  `account_id` bigint DEFAULT NULL COMMENT '邮箱账号编号',
  `from_mail` varchar(255) DEFAULT NULL COMMENT '发送邮箱地址',
  `template_id` bigint DEFAULT NULL COMMENT '模版编号',
  `template_code` varchar(64) DEFAULT NULL COMMENT '模版编码',
  `template_nickname` varchar(500) DEFAULT NULL COMMENT '模版发送人名称',
  `template_title` varchar(500) DEFAULT NULL COMMENT '模版标题',
  `template_content` text DEFAULT NULL COMMENT '模版内容',
  `template_params` varchar(1024) DEFAULT NULL COMMENT '模版参数',
  `send_status` int DEFAULT NULL COMMENT '发送状态',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `send_message_id` varchar(500) DEFAULT NULL COMMENT '发送返回的消息 ID',
  `send_exception` varchar(255) DEFAULT NULL COMMENT '发送异常',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱日志 DO';

CREATE TABLE IF NOT EXISTS `system_mail_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(255) DEFAULT NULL COMMENT '模版名称',
  `code` varchar(64) DEFAULT NULL COMMENT '模版编号',
  `account_id` bigint DEFAULT NULL COMMENT '发送的邮箱账号编号',
  `nickname` varchar(500) DEFAULT NULL COMMENT '发送人名称',
  `title` varchar(500) DEFAULT NULL COMMENT '标题',
  `content` text DEFAULT NULL COMMENT '内容',
  `params` varchar(1024) DEFAULT NULL COMMENT '参数数组(自动根据内容生成)',
  `status` int DEFAULT NULL COMMENT '状态',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件模版 DO';

CREATE TABLE IF NOT EXISTS `system_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(500) DEFAULT NULL COMMENT '公告标题',
  `type` int DEFAULT NULL COMMENT '公告类型',
  `content` text DEFAULT NULL COMMENT '公告内容',
  `status` int DEFAULT NULL COMMENT '公告状态',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

CREATE TABLE IF NOT EXISTS `system_notify_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '站内信编号，自增',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `template_id` bigint DEFAULT NULL COMMENT '模版编号',
  `template_code` varchar(64) DEFAULT NULL COMMENT '模版编码',
  `template_type` int DEFAULT NULL COMMENT '模版类型',
  `template_nickname` varchar(500) DEFAULT NULL COMMENT '模版发送人名称',
  `template_content` text DEFAULT NULL COMMENT '模版内容',
  `template_params` varchar(1024) DEFAULT NULL COMMENT '模版参数',
  `read_status` bit(1) DEFAULT NULL COMMENT '是否已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内信 DO';

CREATE TABLE IF NOT EXISTS `system_notify_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) DEFAULT NULL COMMENT '模版名称',
  `code` varchar(64) DEFAULT NULL COMMENT '模版编码',
  `type` int DEFAULT NULL COMMENT '模版类型',
  `nickname` varchar(500) DEFAULT NULL COMMENT '发送人名称',
  `content` text DEFAULT NULL COMMENT '模版内容',
  `params` varchar(1024) DEFAULT NULL COMMENT '参数数组',
  `status` int DEFAULT NULL COMMENT '状态',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内信模版 DO';

CREATE TABLE IF NOT EXISTS `system_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单编号',
  `name` varchar(255) DEFAULT NULL COMMENT '菜单名称',
  `permission` varchar(255) DEFAULT NULL COMMENT '权限标识',
  `type` int DEFAULT NULL COMMENT '菜单类型',
  `sort` int DEFAULT NULL COMMENT '显示顺序',
  `parent_id` bigint DEFAULT NULL COMMENT '父菜单ID',
  `path` varchar(512) DEFAULT NULL COMMENT '路由地址',
  `icon` varchar(512) DEFAULT NULL COMMENT '菜单图标',
  `component` varchar(512) DEFAULT NULL COMMENT '组件路径',
  `component_name` varchar(512) DEFAULT NULL COMMENT '组件名',
  `status` int DEFAULT NULL COMMENT '状态',
  `visible` bit(1) DEFAULT NULL COMMENT '是否可见',
  `keep_alive` bit(1) DEFAULT NULL COMMENT '是否缓存',
  `always_show` bit(1) DEFAULT NULL COMMENT '是否总是显示',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单 DO';

CREATE TABLE IF NOT EXISTS `system_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` varchar(255) DEFAULT NULL COMMENT '角色名称',
  `code` varchar(64) DEFAULT NULL COMMENT '角色标识',
  `sort` int DEFAULT NULL COMMENT '角色排序',
  `status` int DEFAULT NULL COMMENT '角色状态',
  `type` int DEFAULT NULL COMMENT '角色类型',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `data_scope` int DEFAULT NULL COMMENT '数据范围',
  `data_scope_dept_ids` varchar(1024) DEFAULT NULL COMMENT '数据范围(指定部门数组)',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色DO';

CREATE TABLE IF NOT EXISTS `system_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint DEFAULT NULL COMMENT '菜单ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和菜单关联';

CREATE TABLE IF NOT EXISTS `system_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint DEFAULT NULL COMMENT '用户 ID',
  `role_id` bigint DEFAULT NULL COMMENT '角色 ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联';

CREATE TABLE IF NOT EXISTS `system_tenant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '套餐编号 - 系统',
  `name` varchar(255) DEFAULT NULL COMMENT '租户名，唯一',
  `contact_user_id` bigint DEFAULT NULL COMMENT '联系人的用户编号',
  `contact_name` varchar(255) DEFAULT NULL COMMENT '联系人',
  `contact_mobile` varchar(64) DEFAULT NULL COMMENT '联系手机',
  `status` int DEFAULT NULL COMMENT '租户状态',
  `websites` varchar(1024) DEFAULT NULL COMMENT '绑定域名列表',
  `package_id` bigint DEFAULT NULL COMMENT '租户套餐编号',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `account_count` int DEFAULT NULL COMMENT '账号数量',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户 DO';

CREATE TABLE IF NOT EXISTS `system_tenant_package` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '套餐编号，自增',
  `name` varchar(255) DEFAULT NULL COMMENT '套餐名，唯一',
  `status` int DEFAULT NULL COMMENT '租户套餐状态',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `menu_ids` varchar(1024) DEFAULT NULL COMMENT '关联的菜单编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户套餐 DO';

CREATE TABLE IF NOT EXISTS `system_users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(255) DEFAULT NULL COMMENT '用户账号',
  `password` varchar(256) DEFAULT NULL COMMENT '加密后的密码',
  `nickname` varchar(500) DEFAULT NULL COMMENT '用户昵称',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `dept_id` bigint DEFAULT NULL COMMENT '部门 ID',
  `post_ids` varchar(1024) DEFAULT NULL COMMENT '岗位编号数组',
  `email` varchar(255) DEFAULT NULL COMMENT '用户邮箱',
  `mobile` varchar(64) DEFAULT NULL COMMENT '手机号码',
  `sex` int DEFAULT NULL COMMENT '用户性别',
  `avatar` varchar(512) DEFAULT NULL COMMENT '用户头像',
  `status` int DEFAULT NULL COMMENT '帐号状态',
  `login_ip` varchar(64) DEFAULT NULL COMMENT '最后登录IP',
  `login_date` datetime DEFAULT NULL COMMENT '最后登录时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理后台的用户 DO';
