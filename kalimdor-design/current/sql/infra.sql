-- infra 模块建表脚本
-- 由 scripts/tools/DdlExporter.java 从 DO 源码生成，请勿手改；DO 变更后重跑
-- MySQL 8+

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `infra_area_district` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `parent_id` bigint DEFAULT NULL COMMENT '父ID',
  `abbr` varchar(255) DEFAULT NULL COMMENT '简称',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `code` varchar(64) DEFAULT NULL COMMENT '编码',
  `zone_code` varchar(64) DEFAULT NULL COMMENT '区号',
  `stats_code` varchar(64) DEFAULT NULL COMMENT '统计用区划代码',
  `town_code` varchar(64) DEFAULT NULL COMMENT '城乡分类代码',
  `postcode` varchar(64) DEFAULT NULL COMMENT '邮编',
  `spell` varchar(255) DEFAULT NULL COMMENT '拼音',
  `initial` varchar(255) DEFAULT NULL COMMENT '首字母',
  `logogram` varchar(255) DEFAULT NULL COMMENT '简拼',
  `english_name` varchar(255) DEFAULT NULL COMMENT '英文',
  `latitude` decimal(18,2) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(18,2) DEFAULT NULL COMMENT '经度',
  `has_child` bit(1) DEFAULT NULL COMMENT '包含子集',
  `deep` bigint DEFAULT NULL COMMENT '等级',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行政区划DO';

CREATE TABLE IF NOT EXISTS `infra_area_street` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `parent_id` bigint DEFAULT NULL COMMENT '父ID',
  `abbr` varchar(255) DEFAULT NULL COMMENT '简称',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `code` varchar(64) DEFAULT NULL COMMENT '编码',
  `zone_code` varchar(64) DEFAULT NULL COMMENT '区号',
  `stats_code` varchar(64) DEFAULT NULL COMMENT '统计用区划代码',
  `town_code` varchar(64) DEFAULT NULL COMMENT '城乡分类代码',
  `postcode` varchar(64) DEFAULT NULL COMMENT '邮编',
  `spell` varchar(255) DEFAULT NULL COMMENT '拼音',
  `initial` varchar(255) DEFAULT NULL COMMENT '首字母',
  `logogram` varchar(255) DEFAULT NULL COMMENT '简拼',
  `english_name` varchar(255) DEFAULT NULL COMMENT '英文',
  `latitude` decimal(18,2) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(18,2) DEFAULT NULL COMMENT '经度',
  `has_child` bit(1) DEFAULT NULL COMMENT '包含子集',
  `deep` bigint DEFAULT NULL COMMENT '等级',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='街道社区DO';

CREATE TABLE IF NOT EXISTS `infra_config_paging` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `user_nickname` varchar(500) DEFAULT NULL COMMENT '用户昵称',
  `model_name` varchar(255) DEFAULT NULL COMMENT '实体名称',
  `model_code` varchar(64) DEFAULT NULL COMMENT '实体编码',
  `type` int DEFAULT NULL COMMENT '类型',
  `config_data` varchar(255) DEFAULT NULL COMMENT '配置JSON',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分页查询配置DO';

CREATE TABLE IF NOT EXISTS `infra_config_parameter` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '参数主键',
  `category` varchar(255) DEFAULT NULL COMMENT '参数分组',
  `type` int DEFAULT NULL COMMENT '参数类型',
  `name` varchar(255) DEFAULT NULL COMMENT '参数名称',
  `config_key` varchar(255) DEFAULT NULL COMMENT '参数键名',
  `value` varchar(255) DEFAULT NULL COMMENT '参数键值',
  `visible` bit(1) DEFAULT NULL COMMENT '是否可见',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参数配置DO';

CREATE TABLE IF NOT EXISTS `infra_file_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置编号，数据库自增',
  `name` varchar(255) DEFAULT NULL COMMENT '配置名',
  `storage` int DEFAULT NULL COMMENT '存储器',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `master` bit(1) DEFAULT NULL COMMENT '是否为主配置',
  `config` varchar(1024) DEFAULT NULL COMMENT 'OSS客户端配置',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件配置表';

CREATE TABLE IF NOT EXISTS `infra_file_content` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库自增',
  `config_id` bigint DEFAULT NULL COMMENT '配置编号',
  `path` varchar(512) DEFAULT NULL COMMENT '路径，即文件名',
  `content` longblob DEFAULT NULL COMMENT '文件内容',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件内容表';

CREATE TABLE IF NOT EXISTS `infra_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库自增',
  `config_id` bigint DEFAULT NULL COMMENT '配置编号',
  `name` varchar(255) DEFAULT NULL COMMENT '原文件名',
  `path` varchar(512) DEFAULT NULL COMMENT '路径，即文件名',
  `url` varchar(512) DEFAULT NULL COMMENT '访问地址',
  `type` varchar(64) DEFAULT NULL COMMENT '文件的 MIME 类型，例如 "application/octet-stream"',
  `size` int DEFAULT NULL COMMENT '文件大小',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

CREATE TABLE IF NOT EXISTS `infra_job` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务编号',
  `name` varchar(255) DEFAULT NULL COMMENT '任务名称',
  `status` int DEFAULT NULL COMMENT '任务状态',
  `handler_name` text DEFAULT NULL COMMENT '处理器的名字',
  `handler_param` text DEFAULT NULL COMMENT '处理器的参数',
  `cron_expression` varchar(255) DEFAULT NULL COMMENT 'CRON 表达式',
  `retry_count` int DEFAULT NULL COMMENT '重试次数',
  `retry_interval` int DEFAULT NULL COMMENT '重试间隔，单位：毫秒',
  `monitor_timeout` int DEFAULT NULL COMMENT '监控超时时间，单位：毫秒',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务 DO';

CREATE TABLE IF NOT EXISTS `infra_job_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志编号',
  `job_id` bigint DEFAULT NULL COMMENT '任务编号',
  `handler_name` text DEFAULT NULL COMMENT '处理器的名字',
  `handler_param` text DEFAULT NULL COMMENT '处理器的参数',
  `execute_index` int DEFAULT NULL COMMENT '第几次执行',
  `begin_time` datetime DEFAULT NULL COMMENT '开始执行时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束执行时间',
  `duration` int DEFAULT NULL COMMENT '执行时长，单位：毫秒',
  `status` int DEFAULT NULL COMMENT '状态',
  `result` text DEFAULT NULL COMMENT '结果数据',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务的执行日志';

CREATE TABLE IF NOT EXISTS `infra_access_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '的最大长度',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪编号',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `application_name` varchar(255) DEFAULT NULL COMMENT '应用名',
  `request_method` varchar(255) DEFAULT NULL COMMENT '请求方法名',
  `request_url` varchar(512) DEFAULT NULL COMMENT '访问地址',
  `request_params` text DEFAULT NULL COMMENT '请求参数',
  `response_body` text DEFAULT NULL COMMENT '响应结果',
  `user_ip` varchar(64) DEFAULT NULL COMMENT '用户 IP',
  `user_agent` varchar(255) DEFAULT NULL COMMENT '浏览器 UA',
  `operate_module` varchar(255) DEFAULT NULL COMMENT '操作模块',
  `operate_name` varchar(255) DEFAULT NULL COMMENT '操作名',
  `operate_type` int DEFAULT NULL COMMENT '操作分类',
  `begin_time` datetime DEFAULT NULL COMMENT '开始请求时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束请求时间',
  `duration` int DEFAULT NULL COMMENT '执行时长，单位：毫秒',
  `result_code` int DEFAULT NULL COMMENT '结果码',
  `result_msg` text DEFAULT NULL COMMENT '结果提示',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问日志';

CREATE TABLE IF NOT EXISTS `infra_error_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '的最大长度',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `application_name` varchar(255) DEFAULT NULL COMMENT '应用名',
  `request_method` varchar(255) DEFAULT NULL COMMENT '请求方法名',
  `request_url` varchar(512) DEFAULT NULL COMMENT '访问地址',
  `request_params` text DEFAULT NULL COMMENT '请求参数',
  `user_ip` varchar(64) DEFAULT NULL COMMENT '用户 IP',
  `user_agent` varchar(255) DEFAULT NULL COMMENT '浏览器 UA',
  `exception_time` datetime DEFAULT NULL COMMENT '异常发生时间',
  `exception_name` varchar(255) DEFAULT NULL COMMENT '异常名',
  `exception_message` varchar(500) DEFAULT NULL COMMENT '异常导致的消息',
  `exception_root_cause_message` varchar(500) DEFAULT NULL COMMENT '异常导致的根消息',
  `exception_stack_trace` text DEFAULT NULL COMMENT '异常的栈轨迹',
  `exception_class_name` varchar(255) DEFAULT NULL COMMENT '异常发生的类全名',
  `exception_file_name` varchar(255) DEFAULT NULL COMMENT '异常发生的类文件',
  `exception_method_name` varchar(255) DEFAULT NULL COMMENT '异常发生的方法名',
  `exception_line_number` int DEFAULT NULL COMMENT '异常发生的方法所在行',
  `process_status` int DEFAULT NULL COMMENT '处理状态',
  `process_time` datetime DEFAULT NULL COMMENT '处理时间',
  `process_user_id` bigint DEFAULT NULL COMMENT '处理用户编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API 异常数据';

CREATE TABLE IF NOT EXISTS `infra_sms_channel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '渠道编号',
  `signature` varchar(255) DEFAULT NULL COMMENT '短信签名',
  `code` varchar(64) DEFAULT NULL COMMENT '渠道编码',
  `status` int DEFAULT NULL COMMENT '启用状态',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `api_key` varchar(255) DEFAULT NULL COMMENT '短信 API 的账号',
  `api_secret` varchar(256) DEFAULT NULL COMMENT '短信 API 的密钥',
  `callback_url` varchar(512) DEFAULT NULL COMMENT '短信发送回调 URL',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信渠道 DO';

CREATE TABLE IF NOT EXISTS `infra_sms_code` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `mobile` varchar(64) DEFAULT NULL COMMENT '手机号',
  `code` varchar(64) DEFAULT NULL COMMENT '验证码',
  `scene` int DEFAULT NULL COMMENT '发送场景',
  `create_ip` varchar(64) DEFAULT NULL COMMENT '创建 IP',
  `today_index` int DEFAULT NULL COMMENT '今日发送的第几条',
  `used` bit(1) DEFAULT NULL COMMENT '是否使用',
  `used_time` datetime DEFAULT NULL COMMENT '使用时间',
  `used_ip` varchar(64) DEFAULT NULL COMMENT '使用 IP',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='手机验证码 DO';

CREATE TABLE IF NOT EXISTS `infra_sms_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增编号',
  `channel_id` bigint DEFAULT NULL COMMENT '短信渠道编号',
  `channel_code` varchar(64) DEFAULT NULL COMMENT '短信渠道编码',
  `template_id` bigint DEFAULT NULL COMMENT '模板编号',
  `template_code` varchar(64) DEFAULT NULL COMMENT '模板编码',
  `template_type` int DEFAULT NULL COMMENT '短信类型',
  `template_content` text DEFAULT NULL COMMENT '基于  格式化后的内容',
  `template_params` varchar(1024) DEFAULT NULL COMMENT '基于  输入后的参数',
  `api_template_id` varchar(255) DEFAULT NULL COMMENT '短信 API 的模板编号',
  `mobile` varchar(64) DEFAULT NULL COMMENT '手机号',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `send_status` int DEFAULT NULL COMMENT '发送状态',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `api_send_code` varchar(64) DEFAULT NULL COMMENT '短信 API 发送结果的编码',
  `api_send_msg` varchar(255) DEFAULT NULL COMMENT '短信 API 发送失败的提示',
  `api_request_id` varchar(255) DEFAULT NULL COMMENT '短信 API 发送返回的唯一请求 ID',
  `api_serial_no` varchar(255) DEFAULT NULL COMMENT '短信 API 发送返回的序号',
  `receive_status` int DEFAULT NULL COMMENT '接收状态',
  `receive_time` datetime DEFAULT NULL COMMENT '接收时间',
  `api_receive_code` varchar(64) DEFAULT NULL COMMENT '短信 API 接收结果的编码',
  `api_receive_msg` varchar(255) DEFAULT NULL COMMENT '短信 API 接收结果的提示',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信日志 DO';

CREATE TABLE IF NOT EXISTS `infra_sms_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增编号',
  `type` int DEFAULT NULL COMMENT '短信类型',
  `status` int DEFAULT NULL COMMENT '启用状态',
  `code` varchar(64) DEFAULT NULL COMMENT '模板编码，保证唯一',
  `name` varchar(255) DEFAULT NULL COMMENT '模板名称',
  `content` text DEFAULT NULL COMMENT '模板内容',
  `params` varchar(1024) DEFAULT NULL COMMENT '参数数组(自动根据内容生成)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `api_template_id` varchar(255) DEFAULT NULL COMMENT '短信 API 的模板编号',
  `channel_id` bigint DEFAULT NULL COMMENT '短信渠道编号',
  `channel_code` varchar(64) DEFAULT NULL COMMENT '短信渠道编码',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信模板 DO';
