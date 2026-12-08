-- sample 模块建表（金样例）
-- MySQL 8+

CREATE TABLE IF NOT EXISTS `sample_item` (
  `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
  `title`       varchar(100) NOT NULL COMMENT '标题',
  `summary`     varchar(500)          DEFAULT NULL COMMENT '摘要',
  `content`     text                  DEFAULT NULL COMMENT '正文',
  `cover_url`   varchar(512)          DEFAULT NULL COMMENT '封面 URL',
  `sort`        int          NOT NULL DEFAULT 0 COMMENT '排序',
  `status`      tinyint      NOT NULL DEFAULT 0 COMMENT '状态 0启用 1停用',
  `creator`     varchar(64)           DEFAULT '' COMMENT '创建者',
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`     varchar(64)           DEFAULT '' COMMENT '更新者',
  `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`   bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_sample_item_tenant_status` (`tenant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='示例内容（金样例）';

CREATE TABLE IF NOT EXISTS `member_info` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
  `phone`           varchar(256)          DEFAULT NULL COMMENT '手机号 SM4',
  `password`        varchar(100)          DEFAULT NULL COMMENT 'BCrypt 密码',
  `nickname`        varchar(64)           DEFAULT NULL COMMENT '昵称',
  `avatar_url`      varchar(512)          DEFAULT NULL COMMENT '头像',
  `wx_openid`       varchar(64)           DEFAULT NULL COMMENT '微信 openid',
  `wx_unionid`      varchar(64)           DEFAULT NULL COMMENT '微信 unionid',
  `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '状态',
  `phone_bind_time` datetime              DEFAULT NULL COMMENT '绑手机时间',
  `last_login_time` datetime              DEFAULT NULL COMMENT '最近登录',
  `last_login_ip`   varchar(64)           DEFAULT NULL COMMENT '最近登录 IP',
  `creator`         varchar(64)           DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)           DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_openid` (`tenant_id`, `wx_openid`),
  KEY `idx_member_phone` (`tenant_id`, `phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员（小程序账号）';

-- 菜单示例（按实际 system_menu 结构手工调整后执行）：
-- INSERT INTO system_menu (name, permission, type, sort, parent_id, path, component, status, ...)
-- VALUES ('示例内容', '', 2, 100, <父ID>, 'item', 'sample/item/index', 0, ...);
-- 按钮权限：sample:item:query / create / update / delete
