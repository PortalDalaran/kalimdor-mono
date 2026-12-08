-- Kalimdor 基线种子数据（租户 / 角色 / 管理员 / 菜单 / 字典 / OAuth2 客户端）
-- 由 scripts/tools/gen-seed.ps1 生成；权限码取自后端 @PreAuthorize，改动后重跑
-- 执行顺序：system.sql -> infra.sql -> auth.sql -> sample.sql -> 本文件
--
-- 启用前必做（脚手架不内置任何口令与密钥）：
--   1. 生成管理员口令哈希并回填：
--        ./scripts/hash-password.ps1 '你的口令'
--        UPDATE system_users SET password = '<粘贴哈希>' WHERE username = 'admin';
--   2. 把 auth_oauth2_client.secret 换成强随机值
-- MySQL 8+

SET NAMES utf8mb4;

-- 1. 租户套餐与租户（多租户开关见 application.yaml kalimdor.tenant.enable）
INSERT INTO `system_tenant_package` (`id`, `name`, `status`, `remark`, `menu_ids`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '系统套餐', 0, '脚手架默认套餐', '[]', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `update_time` = NOW();

INSERT INTO `system_tenant` (`id`, `name`, `contact_user_id`, `contact_name`, `contact_mobile`, `status`, `websites`, `package_id`, `expire_time`, `account_count`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '默认租户', 1, '管理员', NULL, 0, '[]', 1, '2099-12-31 23:59:59', 9999, '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `update_time` = NOW();

-- 2. 超级管理员角色（code=super_admin 时后端放行全部菜单与权限，无需 system_role_menu）
INSERT INTO `system_role` (`id`, `name`, `code`, `sort`, `status`, `type`, `remark`, `data_scope`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, '超级管理员', 'super_admin', 1, 0, 1, '拥有全部权限，请勿删除', 1, '1', NOW(), '1', NOW(), b'0', 1)
ON DUPLICATE KEY UPDATE `update_time` = NOW();

-- 3. 管理员账号（password 故意留空，见文件头「启用前必做」）
INSERT INTO `system_users` (`id`, `username`, `password`, `nickname`, `remark`, `dept_id`, `post_ids`, `email`, `mobile`, `sex`, `avatar`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (1, 'admin', NULL, '管理员', '初始账号，口令需自行设置', NULL, '[]', NULL, NULL, 1, NULL, 0, '1', NOW(), '1', NOW(), b'0', 1)
ON DUPLICATE KEY UPDATE `update_time` = NOW();

INSERT INTO `system_user_role` (`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 1, 1, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT user_id, role_id FROM `system_user_role`) t WHERE t.user_id = 1 AND t.role_id = 1);

-- 4. 菜单：目录
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`)
VALUES
(1, '系统管理', '', 1, 10, 0, '/system', 'ep:setting', NULL, NULL, 0, b'1', b'1', b'1'),
(2, '基础设施', '', 1, 20, 0, '/infra', 'ep:monitor', NULL, NULL, 0, b'1', b'1', b'1'),
(3, '金样例', '', 1, 5, 0, '/sample', 'ep:star', NULL, NULL, 0, b'1', b'1', b'1')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 5. 菜单：页面
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`)
VALUES
(100, '用户管理', 'system:user:query', 2, 1, 1, 'user', '', 'system/user/index', 'SystemUser', 0, b'1', b'1', b'0'),
(101, '角色管理', 'system:role:query', 2, 2, 1, 'role', '', 'system/role/index', 'SystemRole', 0, b'1', b'1', b'0'),
(102, '菜单管理', 'system:menu:query', 2, 3, 1, 'menu', '', 'system/menu/index', 'SystemMenu', 0, b'1', b'1', b'0'),
(103, '部门管理', 'system:dept:query', 2, 4, 1, 'dept', '', 'system/dept/index', 'SystemDept', 0, b'1', b'1', b'0'),
(104, '岗位管理', 'system:post:query', 2, 5, 1, 'post', '', 'system/post/index', 'SystemPost', 0, b'1', b'1', b'0'),
(105, '字典管理', 'system:dict:query', 2, 6, 1, 'dict', '', 'system/dict/index', 'SystemDictType', 0, b'1', b'1', b'0'),
(106, '字典数据', '', 2, 7, 1, 'dict/data', '', 'system/dict/data/index', 'SystemDictData', 0, b'0', b'1', b'0'),
(107, '通知公告', 'system:notice:query', 2, 8, 1, 'notice', '', 'system/notice/index', 'SystemNotice', 0, b'1', b'1', b'0'),
(108, '操作日志', 'system:operate-log:query', 2, 9, 1, 'operate-log', '', 'system/operatelog/index', 'SystemOperateLog', 0, b'1', b'1', b'0'),
(109, '租户管理', 'system:tenant:query', 2, 10, 1, 'tenant', '', 'system/tenant/index', 'SystemTenant', 0, b'1', b'1', b'0'),
(110, '租户套餐', 'system:tenant-package:query', 2, 11, 1, 'tenant-package', '', 'system/tenantPackage/index', 'SystemTenantPackage', 0, b'1', b'1', b'0'),
(111, '邮箱账号', 'system:mail-account:query', 2, 12, 1, 'mail-account', '', 'system/mail/account/index', 'SystemMailAccount', 0, b'1', b'1', b'0'),
(112, '邮件模板', 'system:mail-template:query', 2, 13, 1, 'mail-template', '', 'system/mail/template/index', 'SystemMailTemplate', 0, b'1', b'1', b'0'),
(113, '邮件记录', 'system:mail-log:query', 2, 14, 1, 'mail-log', '', 'system/mail/log/index', 'SystemMailLog', 0, b'1', b'1', b'0'),
(114, '站内信模板', 'system:notify-template:query', 2, 15, 1, 'notify-template', '', 'system/notify/template/index', 'SystemNotifyTemplate', 0, b'1', b'1', b'0'),
(115, '站内信消息', 'system:notify-message:query', 2, 16, 1, 'notify-message', '', 'system/notify/message/index', 'SystemNotifyMessage', 0, b'1', b'1', b'0'),
(116, '我的站内信', '', 2, 17, 1, 'my-notify', '', 'system/notify/my/index', 'SystemMyNotifyMessage', 0, b'1', b'1', b'0'),
(200, '参数配置', 'infra:config-parameter:query', 2, 18, 2, 'config-parameter', '', 'infra/config/parameter/index', 'InfraConfigParameter', 0, b'1', b'1', b'0'),
(201, '分页配置', 'infra:config-paging:query', 2, 19, 2, 'config-paging', '', 'infra/config/paging/index', 'InfraConfigPaging', 0, b'1', b'1', b'0'),
(202, '文件列表', 'infra:file:query', 2, 20, 2, 'file', '', 'infra/file/index', 'InfraFile', 0, b'1', b'1', b'0'),
(203, '文件配置', 'infra:file-config:query', 2, 21, 2, 'file-config', '', 'infra/fileConfig/index', 'InfraFileConfig', 0, b'1', b'1', b'0'),
(204, '定时任务', 'infra:job:query', 2, 22, 2, 'job', '', 'infra/job/index', 'InfraJob', 0, b'1', b'1', b'0'),
(205, '调度日志', '', 2, 23, 2, 'job-log', '', 'infra/job/logger/index', 'InfraJobLog', 0, b'0', b'1', b'0'),
(206, '短信渠道', 'infra:sms-channel:query', 2, 24, 2, 'sms-channel', '', 'infra/sms/channel/index', 'InfraSmsChannel', 0, b'1', b'1', b'0'),
(207, '短信模板', 'infra:sms-template:query', 2, 25, 2, 'sms-template', '', 'infra/sms/template/index', 'InfraSmsTemplate', 0, b'1', b'1', b'0'),
(208, '短信日志', 'infra:sms-log:query', 2, 26, 2, 'sms-log', '', 'infra/sms/log/index', 'InfraSmsLog', 0, b'1', b'1', b'0'),
(209, '访问日志', 'infra:access-log:query', 2, 27, 2, 'access-log', '', 'infra/apiAccessLog/index', 'InfraApiAccessLog', 0, b'1', b'1', b'0'),
(210, '错误日志', 'infra:error-log:query', 2, 28, 2, 'error-log', '', 'infra/apiErrorLog/index', 'InfraApiErrorLog', 0, b'1', b'1', b'0'),
(211, '区县管理', 'infra:area-district:query', 2, 29, 2, 'area-district', '', 'infra/area/district/index', 'InfraAreaDistrict', 0, b'1', b'1', b'0'),
(212, '街道管理', 'infra:area-street:query', 2, 30, 2, 'area-street', '', 'infra/area/street/index', 'InfraAreaStreet', 0, b'1', b'1', b'0'),
(213, 'Redis 监控', 'infra:redis:query', 2, 31, 2, 'redis', '', 'infra/redis/index', 'InfraRedis', 0, b'1', b'1', b'0'),
(214, 'WebSocket', '', 2, 32, 2, 'websocket', '', 'infra/webSocket/index', 'InfraWebSocket', 0, b'1', b'1', b'0'),
(300, '示例内容', 'sample:item:query', 2, 33, 3, 'item', '', 'sample/item/index', 'SampleItem', 0, b'1', b'1', b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `component` = VALUES(`component`);

-- 6. 菜单：按钮（权限码与后端 @PreAuthorize 一一对应）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`)
VALUES
(1000, '访问日志导出', 'infra:access-log:export', 3, 0, 209, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1001, '访问日志查询', 'infra:access-log:query', 3, 1, 209, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1002, '区县管理新增', 'infra:area-district:create', 3, 2, 211, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1003, '区县管理删除', 'infra:area-district:delete', 3, 3, 211, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1004, '区县管理查询', 'infra:area-district:query', 3, 4, 211, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1005, '区县管理修改', 'infra:area-district:update', 3, 5, 211, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1006, '街道管理新增', 'infra:area-street:create', 3, 6, 212, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1007, '街道管理删除', 'infra:area-street:delete', 3, 7, 212, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1008, '街道管理查询', 'infra:area-street:query', 3, 8, 212, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1009, '街道管理修改', 'infra:area-street:update', 3, 9, 212, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1010, '分页配置配置', 'infra:config-paging:config', 3, 10, 201, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1011, '分页配置新增', 'infra:config-paging:create', 3, 11, 201, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1012, '分页配置删除', 'infra:config-paging:delete', 3, 12, 201, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1013, '分页配置查询', 'infra:config-paging:query', 3, 13, 201, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1014, '分页配置修改', 'infra:config-paging:update', 3, 14, 201, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1015, '参数配置新增', 'infra:config-parameter:create', 3, 15, 200, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1016, '参数配置删除', 'infra:config-parameter:delete', 3, 16, 200, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1017, '参数配置导出', 'infra:config-parameter:export', 3, 17, 200, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1018, '参数配置导入', 'infra:config-parameter:import', 3, 18, 200, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1019, '参数配置查询', 'infra:config-parameter:query', 3, 19, 200, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1020, '参数配置修改', 'infra:config-parameter:update', 3, 20, 200, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1021, '错误日志导出', 'infra:error-log:export', 3, 21, 210, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1022, '错误日志查询', 'infra:error-log:query', 3, 22, 210, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1023, '错误日志更新状态', 'infra:error-log:update-status', 3, 23, 210, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1024, '文件配置新增', 'infra:file-config:create', 3, 24, 203, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1025, '文件配置删除', 'infra:file-config:delete', 3, 25, 203, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1026, '文件配置查询', 'infra:file-config:query', 3, 26, 203, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1027, '文件配置修改', 'infra:file-config:update', 3, 27, 203, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1028, '文件列表删除', 'infra:file:delete', 3, 28, 202, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1029, '文件列表查询', 'infra:file:query', 3, 29, 202, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1030, '定时任务新增', 'infra:job:create', 3, 30, 204, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1031, '定时任务删除', 'infra:job:delete', 3, 31, 204, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1032, '定时任务导出', 'infra:job:export', 3, 32, 204, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1033, '定时任务查询', 'infra:job:query', 3, 33, 204, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1034, '定时任务执行', 'infra:job:trigger', 3, 34, 204, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1035, '定时任务修改', 'infra:job:update', 3, 35, 204, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1036, 'Redis 监控监控查看', 'infra:redis:get-monitor-info', 3, 36, 213, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1037, '短信渠道新增', 'infra:sms-channel:create', 3, 37, 206, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1038, '短信渠道删除', 'infra:sms-channel:delete', 3, 38, 206, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1039, '短信渠道查询', 'infra:sms-channel:query', 3, 39, 206, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1040, '短信渠道修改', 'infra:sms-channel:update', 3, 40, 206, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1041, '短信日志导出', 'infra:sms-log:export', 3, 41, 208, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1042, '短信日志查询', 'infra:sms-log:query', 3, 42, 208, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1043, '短信模板新增', 'infra:sms-template:create', 3, 43, 207, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1044, '短信模板删除', 'infra:sms-template:delete', 3, 44, 207, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1045, '短信模板导出', 'infra:sms-template:export', 3, 45, 207, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1046, '短信模板查询', 'infra:sms-template:query', 3, 46, 207, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1047, '短信模板发送短信', 'infra:sms-template:send-sms', 3, 47, 207, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1048, '短信模板修改', 'infra:sms-template:update', 3, 48, 207, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1049, '示例内容新增', 'sample:item:create', 3, 49, 300, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1050, '示例内容删除', 'sample:item:delete', 3, 50, 300, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1051, '示例内容查询', 'sample:item:query', 3, 51, 300, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1052, '示例内容修改', 'sample:item:update', 3, 52, 300, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1053, '部门管理新增', 'system:dept:create', 3, 53, 103, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1054, '部门管理删除', 'system:dept:delete', 3, 54, 103, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1055, '部门管理查询', 'system:dept:query', 3, 55, 103, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1056, '部门管理修改', 'system:dept:update', 3, 56, 103, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1057, '字典管理新增', 'system:dict:create', 3, 57, 105, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1058, '字典管理删除', 'system:dict:delete', 3, 58, 105, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1059, '字典管理导出', 'system:dict:export', 3, 59, 105, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1060, '字典管理查询', 'system:dict:query', 3, 60, 105, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1061, '字典管理修改', 'system:dict:update', 3, 61, 105, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1062, '邮箱账号新增', 'system:mail-account:create', 3, 62, 111, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1063, '邮箱账号删除', 'system:mail-account:delete', 3, 63, 111, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1064, '邮箱账号查询', 'system:mail-account:query', 3, 64, 111, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1065, '邮箱账号修改', 'system:mail-account:update', 3, 65, 111, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1066, '邮件记录查询', 'system:mail-log:query', 3, 66, 113, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1067, '邮件模板新增', 'system:mail-template:create', 3, 67, 112, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1068, '邮件模板删除', 'system:mail-template:delete', 3, 68, 112, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1069, '邮件模板查询', 'system:mail-template:query', 3, 69, 112, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1070, '邮件模板发送邮件', 'system:mail-template:send-mail', 3, 70, 112, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1071, '邮件模板修改', 'system:mail-template:update', 3, 71, 112, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1072, '菜单管理新增', 'system:menu:create', 3, 72, 102, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1073, '菜单管理删除', 'system:menu:delete', 3, 73, 102, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1074, '菜单管理查询', 'system:menu:query', 3, 74, 102, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1075, '菜单管理修改', 'system:menu:update', 3, 75, 102, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1076, '通知公告新增', 'system:notice:create', 3, 76, 107, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1077, '通知公告删除', 'system:notice:delete', 3, 77, 107, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1078, '通知公告查询', 'system:notice:query', 3, 78, 107, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1079, '通知公告修改', 'system:notice:update', 3, 79, 107, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1080, '站内信消息查询', 'system:notify-message:query', 3, 80, 115, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1081, '站内信模板新增', 'system:notify-template:create', 3, 81, 114, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1082, '站内信模板删除', 'system:notify-template:delete', 3, 82, 114, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1083, '站内信模板查询', 'system:notify-template:query', 3, 83, 114, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1084, '站内信模板发送站内信', 'system:notify-template:send-notify', 3, 84, 114, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1085, '站内信模板修改', 'system:notify-template:update', 3, 85, 114, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1086, '操作日志导出', 'system:operate-log:export', 3, 86, 108, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1087, '操作日志查询', 'system:operate-log:query', 3, 87, 108, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1088, '角色管理分配数据权限', 'system:permission:assign-role-data-scope', 3, 88, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1089, '角色管理分配菜单', 'system:permission:assign-role-menu', 3, 89, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1090, '角色管理分配角色', 'system:permission:assign-user-role', 3, 90, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1091, '岗位管理新增', 'system:post:create', 3, 91, 104, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1092, '岗位管理删除', 'system:post:delete', 3, 92, 104, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1093, '岗位管理导出', 'system:post:export', 3, 93, 104, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1094, '岗位管理查询', 'system:post:query', 3, 94, 104, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1095, '岗位管理修改', 'system:post:update', 3, 95, 104, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1096, '角色管理新增', 'system:role:create', 3, 96, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1097, '角色管理删除', 'system:role:delete', 3, 97, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1098, '角色管理导出', 'system:role:export', 3, 98, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1099, '角色管理查询', 'system:role:query', 3, 99, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1100, '角色管理修改', 'system:role:update', 3, 0, 101, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1101, '租户套餐新增', 'system:tenant-package:create', 3, 1, 110, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1102, '租户套餐删除', 'system:tenant-package:delete', 3, 2, 110, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1103, '租户套餐查询', 'system:tenant-package:query', 3, 3, 110, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1104, '租户套餐修改', 'system:tenant-package:update', 3, 4, 110, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1105, '租户管理新增', 'system:tenant:create', 3, 5, 109, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1106, '租户管理删除', 'system:tenant:delete', 3, 6, 109, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1107, '租户管理导出', 'system:tenant:export', 3, 7, 109, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1108, '租户管理查询', 'system:tenant:query', 3, 8, 109, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1109, '租户管理修改', 'system:tenant:update', 3, 9, 109, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1110, '用户管理新增', 'system:user:create', 3, 10, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1111, '用户管理删除', 'system:user:delete', 3, 11, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1112, '用户管理导出', 'system:user:export', 3, 12, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1113, '用户管理导入', 'system:user:import', 3, 13, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1114, '用户管理查询', 'system:user:query', 3, 14, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1115, '用户管理修改', 'system:user:update', 3, 15, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
(1116, '用户管理重置密码', 'system:user:update-password', 3, 16, 100, '', '', NULL, NULL, 0, b'1', b'1', b'0')
ON DUPLICATE KEY UPDATE `permission` = VALUES(`permission`);

-- 下列权限码后端有接口、管理端暂无页面，故未建按钮菜单（需要时自行补页面与菜单）：
--   auth:login-log:export
--   auth:login-log:query
--   auth:oauth2-client:create
--   auth:oauth2-client:delete
--   auth:oauth2-client:query
--   auth:oauth2-client:update
--   auth:oauth2-mcp-token:create
--   auth:oauth2-mcp-token:delete
--   auth:oauth2-mcp-token:page
--   auth:oauth2-token:delete
--   auth:oauth2-token:page
--   auth:social-client:create
--   auth:social-client:delete
--   auth:social-client:query
--   auth:social-client:update
--   auth:social-user:query
--   common:config
--   common:query
--   common:update

-- 7. 字典（仅脚手架页面实际用到的）
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, '系统状态', 'common_status', 0, '', '1', NOW(), '1', NOW(), b'0'),
(2, '用户性别', 'system_user_sex', 0, '', '1', NOW(), '1', NOW(), b'0'),
(3, '菜单类型', 'system_menu_type', 0, '', '1', NOW(), '1', NOW(), b'0'),
(4, '角色类型', 'system_role_type', 0, '', '1', NOW(), '1', NOW(), b'0'),
(5, '数据范围', 'system_data_scope', 0, '', '1', NOW(), '1', NOW(), b'0'),
(6, '通知类型', 'system_notice_type', 0, '', '1', NOW(), '1', NOW(), b'0'),
(7, '布尔字符串', 'infra_boolean_string', 0, '', '1', NOW(), '1', NOW(), b'0'),
(8, '任务状态', 'infra_job_status', 0, '', '1', NOW(), '1', NOW(), b'0'),
(9, '参数类型', 'infra_config_type', 0, '', '1', NOW(), '1', NOW(), b'0'),
(10, '文件存储器', 'infra_file_storage', 0, '', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

INSERT INTO `system_dict_data` (`id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, 1, '启用', '0', 'common_status', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(2, 2, '停用', '1', 'common_status', 0, 'danger', '', '', '1', NOW(), '1', NOW(), b'0'),
(3, 3, '男', '1', 'system_user_sex', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(4, 4, '女', '2', 'system_user_sex', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(5, 5, '目录', '1', 'system_menu_type', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(6, 6, '菜单', '2', 'system_menu_type', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(7, 7, '按钮', '3', 'system_menu_type', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(8, 8, '内置角色', '1', 'system_role_type', 0, 'danger', '', '', '1', NOW(), '1', NOW(), b'0'),
(9, 9, '自定义角色', '2', 'system_role_type', 0, 'primary', '', '', '1', NOW(), '1', NOW(), b'0'),
(10, 10, '全部数据权限', '1', 'system_data_scope', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(11, 11, '指定部门数据权限', '2', 'system_data_scope', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(12, 12, '本部门数据权限', '3', 'system_data_scope', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(13, 13, '本部门及以下数据权限', '4', 'system_data_scope', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(14, 14, '仅本人数据权限', '5', 'system_data_scope', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(15, 15, '通知', '1', 'system_notice_type', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(16, 16, '公告', '2', 'system_notice_type', 0, 'info', '', '', '1', NOW(), '1', NOW(), b'0'),
(17, 17, '是', 'true', 'infra_boolean_string', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(18, 18, '否', 'false', 'infra_boolean_string', 0, 'info', '', '', '1', NOW(), '1', NOW(), b'0'),
(19, 19, '开启', '1', 'infra_job_status', 0, 'success', '', '', '1', NOW(), '1', NOW(), b'0'),
(20, 20, '暂停', '2', 'infra_job_status', 0, 'danger', '', '', '1', NOW(), '1', NOW(), b'0'),
(21, 21, '系统内置', '1', 'infra_config_type', 0, 'danger', '', '', '1', NOW(), '1', NOW(), b'0'),
(22, 22, '自定义', '2', 'infra_config_type', 0, 'primary', '', '', '1', NOW(), '1', NOW(), b'0'),
(23, 23, '本地磁盘', '1', 'infra_file_storage', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(24, 24, '数据库', '10', 'infra_file_storage', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(25, 25, 'FTP 服务器', '11', 'infra_file_storage', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(26, 26, 'SFTP 服务器', '12', 'infra_file_storage', 0, '', '', '', '1', NOW(), '1', NOW(), b'0'),
(27, 27, 'S3 对象存储', '20', 'infra_file_storage', 0, '', '', '', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `label` = VALUES(`label`);

-- 8. OAuth2 客户端：default 供管理端登录发令牌，mcp 供 AI Agent 访问 /mcp-api/**
--    secret 必须替换为强随机值后再启用
INSERT INTO `auth_oauth2_client` (`id`, `client_id`, `secret`, `name`, `logo`, `description`, `status`, `access_token_validity_seconds`, `refresh_token_validity_seconds`, `redirect_uris`, `authorized_grant_types`, `scopes`, `auto_approve_scopes`, `authorities`, `resource_ids`, `additional_information`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(1, 'default', 'CHANGE-ME-BEFORE-USE', '管理后台', '', '管理端登录使用的默认客户端', 0, 1800, 2592000, '[]', '["password","refresh_token"]', '[]', '[]', '[]', '[]', '{}', '1', NOW(), '1', NOW(), b'0'),
(2, 'mcp', 'CHANGE-ME-BEFORE-USE', 'AI Agent (MCP)', '', 'MCP 智能体客户端，仅可访问 /mcp-api/**', 0, 7200, 2592000, '["http://127.0.0.1:8765/oauth/callback"]', '["authorization_code","refresh_token","client_credentials"]', '["system:dict:query"]', '["system:dict:query"]', '[]', '[]', '{"mcpClient":true,"mcpTenantId":1}', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `update_time` = NOW();

