-- auth 模块建表脚本
-- 由 scripts/tools/DdlExporter.java 从 DO 源码生成，请勿手改；DO 变更后重跑
-- MySQL 8+

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `auth_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `log_type` int DEFAULT NULL COMMENT '日志类型',
  `trace_id` varchar(255) DEFAULT NULL COMMENT '链路追踪编号',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `username` varchar(255) DEFAULT NULL COMMENT '用户账号',
  `result` int DEFAULT NULL COMMENT '登录结果',
  `user_ip` varchar(64) DEFAULT NULL COMMENT '用户 IP',
  `user_agent` varchar(255) DEFAULT NULL COMMENT '浏览器 UA',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

CREATE TABLE IF NOT EXISTS `auth_oauth2_access_token` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库递增',
  `access_token` varchar(256) DEFAULT NULL COMMENT '访问令牌',
  `refresh_token` varchar(256) DEFAULT NULL COMMENT '刷新令牌',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `user_info` varchar(1024) DEFAULT NULL COMMENT '用户信息',
  `client_id` varchar(255) DEFAULT NULL COMMENT '客户端编号',
  `scopes` varchar(1024) DEFAULT NULL COMMENT '授权范围',
  `expires_time` datetime DEFAULT NULL COMMENT '过期时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 访问令牌 DO';

CREATE TABLE IF NOT EXISTS `auth_oauth2_approve` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库自增',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `client_id` varchar(255) DEFAULT NULL COMMENT '客户端编号',
  `scope` varchar(255) DEFAULT NULL COMMENT '授权范围',
  `approved` bit(1) DEFAULT NULL COMMENT '是否接受',
  `expires_time` datetime DEFAULT NULL COMMENT '过期时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 批准 DO';

CREATE TABLE IF NOT EXISTS `auth_oauth2_client` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库自增',
  `client_id` varchar(255) DEFAULT NULL COMMENT '客户端编号',
  `secret` varchar(256) DEFAULT NULL COMMENT '客户端密钥',
  `name` varchar(255) DEFAULT NULL COMMENT '应用名',
  `logo` varchar(255) DEFAULT NULL COMMENT '应用图标',
  `description` varchar(500) DEFAULT NULL COMMENT '应用描述',
  `status` int DEFAULT NULL COMMENT '状态',
  `access_token_validity_seconds` int DEFAULT NULL COMMENT '访问令牌的有效期',
  `refresh_token_validity_seconds` int DEFAULT NULL COMMENT '刷新令牌的有效期',
  `redirect_uris` varchar(1024) DEFAULT NULL COMMENT '可重定向的 URI 地址',
  `authorized_grant_types` varchar(1024) DEFAULT NULL COMMENT '授权类型（模式）',
  `scopes` varchar(1024) DEFAULT NULL COMMENT '授权范围',
  `auto_approve_scopes` varchar(1024) DEFAULT NULL COMMENT '自动授权的 Scope',
  `authorities` varchar(1024) DEFAULT NULL COMMENT '权限',
  `resource_ids` varchar(1024) DEFAULT NULL COMMENT '资源',
  `additional_information` varchar(255) DEFAULT NULL COMMENT '附加信息，JSON 格式',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 客户端 DO';

CREATE TABLE IF NOT EXISTS `auth_oauth2_code` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库递增',
  `code` varchar(64) DEFAULT NULL COMMENT '授权码',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `client_id` varchar(255) DEFAULT NULL COMMENT '客户端编号',
  `scopes` varchar(1024) DEFAULT NULL COMMENT '授权范围',
  `redirect_uri` varchar(255) DEFAULT NULL COMMENT '重定向地址',
  `state` varchar(255) DEFAULT NULL COMMENT '状态',
  `expires_time` datetime DEFAULT NULL COMMENT '过期时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 授权码 DO';

CREATE TABLE IF NOT EXISTS `auth_oauth2_refresh_token` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，数据库字典',
  `refresh_token` varchar(256) DEFAULT NULL COMMENT '刷新令牌',
  `user_id` bigint DEFAULT NULL COMMENT '用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `client_id` varchar(255) DEFAULT NULL COMMENT '客户端编号',
  `scopes` varchar(1024) DEFAULT NULL COMMENT '授权范围',
  `expires_time` datetime DEFAULT NULL COMMENT '过期时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 刷新令牌';

CREATE TABLE IF NOT EXISTS `auth_social_client` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号，自增',
  `name` varchar(255) DEFAULT NULL COMMENT '应用名',
  `social_type` int DEFAULT NULL COMMENT '社交类型',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `status` int DEFAULT NULL COMMENT '状态',
  `client_id` varchar(255) DEFAULT NULL COMMENT '客户端 id',
  `client_secret` varchar(256) DEFAULT NULL COMMENT '客户端 Secret',
  `agent_id` varchar(255) DEFAULT NULL COMMENT '代理编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社交客户端 DO';

CREATE TABLE IF NOT EXISTS `auth_social_user_bind` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `user_id` bigint DEFAULT NULL COMMENT '关联的用户编号',
  `user_type` int DEFAULT NULL COMMENT '用户类型',
  `social_user_id` bigint DEFAULT NULL COMMENT '社交平台的用户编号',
  `social_type` int DEFAULT NULL COMMENT '社交平台的类型',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社交用户的绑定';

CREATE TABLE IF NOT EXISTS `auth_social_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `type` int DEFAULT NULL COMMENT '社交平台的类型',
  `openid` varchar(255) DEFAULT NULL COMMENT '社交 openid',
  `token` varchar(256) DEFAULT NULL COMMENT '社交 token',
  `raw_token_info` varchar(256) DEFAULT NULL COMMENT '原始 Token 数据，一般是 JSON 格式',
  `nickname` varchar(500) DEFAULT NULL COMMENT '用户昵称',
  `avatar` varchar(512) DEFAULT NULL COMMENT '用户头像',
  `raw_user_info` varchar(255) DEFAULT NULL COMMENT '原始用户数据，一般是 JSON 格式',
  `code` varchar(64) DEFAULT NULL COMMENT '最后一次的认证 code',
  `state` varchar(255) DEFAULT NULL COMMENT '最后一次的认证 state',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社交（三方）用户';
