# 生成基线种子 SQL：kalimdor-design/current/sql/00-baseline-seed.sql
#
# 菜单权限码取自后端 controller/admin 的 @PreAuthorize，避免手写漂移。
# 改了权限码或新增页面后重跑：./scripts/tools/gen-seed.ps1
#
# 本脚本不写入任何口令与密钥：管理员口令留空、OAuth2 secret 用占位符，
# 由使用者按生成结果文件头的「启用前必做」自行设置。

$ErrorActionPreference = "Stop"
$repo = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$out = Join-Path $repo "kalimdor-design\current\sql\00-baseline-seed.sql"

# 目录：id, name, path, icon, sort
$dirs = @(
  @{ id = 1; name = "系统管理"; path = "system"; icon = "ep:setting"; sort = 10 },
  @{ id = 2; name = "基础设施"; path = "infra"; icon = "ep:monitor"; sort = 20 },
  @{ id = 3; name = "金样例"; path = "sample"; icon = "ep:star"; sort = 5 }
)

# 页面菜单：id, p=父目录, name, path, c=组件, cn=组件名, perm=权限前缀, visible
$menus = @(
  @{ id = 100; p = 1; name = "用户管理"; path = "user"; c = "system/user/index"; cn = "SystemUser"; perm = "system:user" },
  @{ id = 101; p = 1; name = "角色管理"; path = "role"; c = "system/role/index"; cn = "SystemRole"; perm = "system:role" },
  @{ id = 102; p = 1; name = "菜单管理"; path = "menu"; c = "system/menu/index"; cn = "SystemMenu"; perm = "system:menu" },
  @{ id = 103; p = 1; name = "部门管理"; path = "dept"; c = "system/dept/index"; cn = "SystemDept"; perm = "system:dept" },
  @{ id = 104; p = 1; name = "岗位管理"; path = "post"; c = "system/post/index"; cn = "SystemPost"; perm = "system:post" },
  @{ id = 105; p = 1; name = "字典管理"; path = "dict"; c = "system/dict/index"; cn = "SystemDictType"; perm = "system:dict" },
  @{ id = 106; p = 1; name = "字典数据"; path = "dict/data"; c = "system/dict/data/index"; cn = "SystemDictData"; perm = ""; visible = 0 },
  @{ id = 107; p = 1; name = "通知公告"; path = "notice"; c = "system/notice/index"; cn = "SystemNotice"; perm = "system:notice" },
  @{ id = 108; p = 1; name = "操作日志"; path = "operate-log"; c = "system/operatelog/index"; cn = "SystemOperateLog"; perm = "system:operate-log" },
  @{ id = 109; p = 1; name = "租户管理"; path = "tenant"; c = "system/tenant/index"; cn = "SystemTenant"; perm = "system:tenant" },
  @{ id = 110; p = 1; name = "租户套餐"; path = "tenant-package"; c = "system/tenantPackage/index"; cn = "SystemTenantPackage"; perm = "system:tenant-package" },
  @{ id = 111; p = 1; name = "邮箱账号"; path = "mail-account"; c = "system/mail/account/index"; cn = "SystemMailAccount"; perm = "system:mail-account" },
  @{ id = 112; p = 1; name = "邮件模板"; path = "mail-template"; c = "system/mail/template/index"; cn = "SystemMailTemplate"; perm = "system:mail-template" },
  @{ id = 113; p = 1; name = "邮件记录"; path = "mail-log"; c = "system/mail/log/index"; cn = "SystemMailLog"; perm = "system:mail-log" },
  @{ id = 114; p = 1; name = "站内信模板"; path = "notify-template"; c = "system/notify/template/index"; cn = "SystemNotifyTemplate"; perm = "system:notify-template" },
  @{ id = 115; p = 1; name = "站内信消息"; path = "notify-message"; c = "system/notify/message/index"; cn = "SystemNotifyMessage"; perm = "system:notify-message" },
  @{ id = 116; p = 1; name = "我的站内信"; path = "my-notify"; c = "system/notify/my/index"; cn = "SystemMyNotifyMessage"; perm = "" },

  @{ id = 200; p = 2; name = "参数配置"; path = "config-parameter"; c = "infra/config/parameter/index"; cn = "InfraConfigParameter"; perm = "infra:config-parameter" },
  @{ id = 201; p = 2; name = "分页配置"; path = "config-paging"; c = "infra/config/paging/index"; cn = "InfraConfigPaging"; perm = "infra:config-paging" },
  @{ id = 202; p = 2; name = "文件列表"; path = "file"; c = "infra/file/index"; cn = "InfraFile"; perm = "infra:file" },
  @{ id = 203; p = 2; name = "文件配置"; path = "file-config"; c = "infra/fileConfig/index"; cn = "InfraFileConfig"; perm = "infra:file-config" },
  @{ id = 204; p = 2; name = "定时任务"; path = "job"; c = "infra/job/index"; cn = "InfraJob"; perm = "infra:job" },
  @{ id = 205; p = 2; name = "调度日志"; path = "job-log"; c = "infra/job/logger/index"; cn = "InfraJobLog"; perm = ""; visible = 0 },
  @{ id = 206; p = 2; name = "短信渠道"; path = "sms-channel"; c = "infra/sms/channel/index"; cn = "InfraSmsChannel"; perm = "infra:sms-channel" },
  @{ id = 207; p = 2; name = "短信模板"; path = "sms-template"; c = "infra/sms/template/index"; cn = "InfraSmsTemplate"; perm = "infra:sms-template" },
  @{ id = 208; p = 2; name = "短信日志"; path = "sms-log"; c = "infra/sms/log/index"; cn = "InfraSmsLog"; perm = "infra:sms-log" },
  @{ id = 209; p = 2; name = "访问日志"; path = "access-log"; c = "infra/apiAccessLog/index"; cn = "InfraApiAccessLog"; perm = "infra:access-log" },
  @{ id = 210; p = 2; name = "错误日志"; path = "error-log"; c = "infra/apiErrorLog/index"; cn = "InfraApiErrorLog"; perm = "infra:error-log" },
  @{ id = 211; p = 2; name = "区县管理"; path = "area-district"; c = "infra/area/district/index"; cn = "InfraAreaDistrict"; perm = "infra:area-district" },
  @{ id = 212; p = 2; name = "街道管理"; path = "area-street"; c = "infra/area/street/index"; cn = "InfraAreaStreet"; perm = "infra:area-street" },
  @{ id = 213; p = 2; name = "Redis 监控"; path = "redis"; c = "infra/redis/index"; cn = "InfraRedis"; perm = "infra:redis" },
  @{ id = 214; p = 2; name = "WebSocket"; path = "websocket"; c = "infra/webSocket/index"; cn = "InfraWebSocket"; perm = "" },

  @{ id = 300; p = 3; name = "示例内容"; path = "item"; c = "sample/item/index"; cn = "SampleItem"; perm = "sample:item" }
)

# 权限码后缀 -> 按钮中文名
$labels = @{
  "query" = "查询"; "create" = "新增"; "update" = "修改"; "delete" = "删除"; "export" = "导出"
  "import" = "导入"; "config" = "配置"; "trigger" = "执行"; "send-sms" = "发送短信"
  "send-mail" = "发送邮件"; "send-notify" = "发送站内信"; "update-status" = "更新状态"
  "update-password" = "重置密码"; "get-monitor-info" = "监控查看"
  "assign-role-menu" = "分配菜单"; "assign-role-data-scope" = "分配数据权限"; "assign-user-role" = "分配角色"
}

# 从后端 @PreAuthorize 抽取权限码
Push-Location (Join-Path $repo "kalimdor-server")
try {
  $files = Get-ChildItem -Recurse -File -Filter "*.java" |
    Where-Object { $_.FullName -notmatch 'target' -and $_.FullName -match '\\controller\\admin\\' } |
    ForEach-Object FullName
  $perms = Select-String -Path $files -Pattern "hasPermission\('([^']+)'\)|hasAnyPermissions\(([^)]+)\)" -AllMatches |
    ForEach-Object { [regex]::Matches($_.Line, "'([a-z0-9:_\-]+)'") } |
    ForEach-Object { $_.Groups[1].Value } | Sort-Object -Unique
} finally { Pop-Location }

$sb = [System.Text.StringBuilder]::new()
function W($s) { [void]$sb.AppendLine($s) }
$MENU_COLS = "INSERT INTO ``system_menu`` (``id``, ``name``, ``permission``, ``type``, ``sort``, ``parent_id``, ``path``, ``icon``, ``component``, ``component_name``, ``status``, ``visible``, ``keep_alive``, ``always_show``)"

W "-- Kalimdor 基线种子数据（租户 / 角色 / 管理员 / 菜单 / 字典 / OAuth2 客户端）"
W "-- 由 scripts/tools/gen-seed.ps1 生成；权限码取自后端 @PreAuthorize，改动后重跑"
W "-- 执行顺序：system.sql -> infra.sql -> auth.sql -> sample.sql -> 本文件"
W "--"
W "-- 启用前必做（脚手架不内置任何口令与密钥）："
W "--   1. 生成管理员口令哈希并回填："
W "--        ./scripts/hash-password.ps1 '你的口令'"
W "--        UPDATE system_users SET password = '<粘贴哈希>' WHERE username = 'admin';"
W "--   2. 把 auth_oauth2_client.secret 换成强随机值"
W "-- MySQL 8+"
W ""
W "SET NAMES utf8mb4;"
W ""
W "-- 1. 租户套餐与租户（多租户开关见 application.yaml kalimdor.tenant.enable）"
W "INSERT INTO ``system_tenant_package`` (``id``, ``name``, ``status``, ``remark``, ``menu_ids``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``)"
W "VALUES (1, '系统套餐', 0, '脚手架默认套餐', '[]', '1', NOW(), '1', NOW(), b'0')"
W "ON DUPLICATE KEY UPDATE ``update_time`` = NOW();"
W ""
W "INSERT INTO ``system_tenant`` (``id``, ``name``, ``contact_user_id``, ``contact_name``, ``contact_mobile``, ``status``, ``websites``, ``package_id``, ``expire_time``, ``account_count``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``)"
W "VALUES (1, '默认租户', 1, '管理员', NULL, 0, '[]', 1, '2099-12-31 23:59:59', 9999, '1', NOW(), '1', NOW(), b'0')"
W "ON DUPLICATE KEY UPDATE ``update_time`` = NOW();"
W ""
W "-- 2. 超级管理员角色（code=super_admin 时后端放行全部菜单与权限，无需 system_role_menu）"
W "INSERT INTO ``system_role`` (``id``, ``name``, ``code``, ``sort``, ``status``, ``type``, ``remark``, ``data_scope``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``, ``tenant_id``)"
W "VALUES (1, '超级管理员', 'super_admin', 1, 0, 1, '拥有全部权限，请勿删除', 1, '1', NOW(), '1', NOW(), b'0', 1)"
W "ON DUPLICATE KEY UPDATE ``update_time`` = NOW();"
W ""
W "-- 3. 管理员账号（password 故意留空，见文件头「启用前必做」）"
W "INSERT INTO ``system_users`` (``id``, ``username``, ``password``, ``nickname``, ``remark``, ``dept_id``, ``post_ids``, ``email``, ``mobile``, ``sex``, ``avatar``, ``status``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``, ``tenant_id``)"
W "VALUES (1, 'admin', NULL, '管理员', '初始账号，口令需自行设置', NULL, '[]', NULL, NULL, 1, NULL, 0, '1', NOW(), '1', NOW(), b'0', 1)"
W "ON DUPLICATE KEY UPDATE ``update_time`` = NOW();"
W ""
W "INSERT INTO ``system_user_role`` (``user_id``, ``role_id``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``, ``tenant_id``)"
W "SELECT 1, 1, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL"
W "WHERE NOT EXISTS (SELECT 1 FROM (SELECT user_id, role_id FROM ``system_user_role``) t WHERE t.user_id = 1 AND t.role_id = 1);"
W ""
W "-- 4. 菜单：目录"
$rows = foreach ($d in $dirs) {
  "($($d.id), '$($d.name)', '', 1, $($d.sort), 0, '/$($d.path)', '$($d.icon)', NULL, NULL, 0, b'1', b'1', b'1')"
}
W $MENU_COLS
W "VALUES"
W ($rows -join ",`n")
W "ON DUPLICATE KEY UPDATE ``name`` = VALUES(``name``);"
W ""
W "-- 5. 菜单：页面"
$sort = 1
$rows = foreach ($m in $menus) {
  $vis = if ($m.ContainsKey("visible") -and $m.visible -eq 0) { "b'0'" } else { "b'1'" }
  $perm = if ($m.perm) { "$($m.perm):query" } else { "" }
  $row = "($($m.id), '$($m.name)', '$perm', 2, $sort, $($m.p), '$($m.path)', '', '$($m.c)', '$($m.cn)', 0, $vis, b'1', b'0')"
  $sort++
  $row
}
W $MENU_COLS
W "VALUES"
W ($rows -join ",`n")
W "ON DUPLICATE KEY UPDATE ``name`` = VALUES(``name``), ``component`` = VALUES(``component``);"
W ""
W "-- 6. 菜单：按钮（权限码与后端 @PreAuthorize 一一对应）"
$id = 1000
$skipped = New-Object System.Collections.ArrayList
$rows = New-Object System.Collections.ArrayList
foreach ($perm in $perms) {
  $idx = $perm.LastIndexOf(':')
  $prefix = $perm.Substring(0, $idx)
  $suffix = $perm.Substring($idx + 1)
  $owner = $menus | Where-Object { $_.perm -eq $prefix } | Select-Object -First 1
  # 角色页承载 system:permission:* 的分配类权限
  if (-not $owner -and $prefix -eq "system:permission") {
    $owner = $menus | Where-Object { $_.id -eq 101 } | Select-Object -First 1
  }
  if (-not $owner) { [void]$skipped.Add($perm); continue }
  $label = if ($labels.ContainsKey($suffix)) { $labels[$suffix] } else { $suffix }
  [void]$rows.Add("($id, '$($owner.name)$label', '$perm', 3, $($id % 100), $($owner.id), '', '', NULL, NULL, 0, b'1', b'1', b'0')")
  $id++
}
W $MENU_COLS
W "VALUES"
W ($rows -join ",`n")
W "ON DUPLICATE KEY UPDATE ``permission`` = VALUES(``permission``);"
W ""
if ($skipped.Count -gt 0) {
  W "-- 下列权限码后端有接口、管理端暂无页面，故未建按钮菜单（需要时自行补页面与菜单）："
  foreach ($s in $skipped) { W "--   $s" }
  W ""
}
W "-- 7. 字典（仅脚手架页面实际用到的）"
$dictTypes = @(
  @{ id = 1; name = "系统状态"; type = "common_status" },
  @{ id = 2; name = "用户性别"; type = "system_user_sex" },
  @{ id = 3; name = "菜单类型"; type = "system_menu_type" },
  @{ id = 4; name = "角色类型"; type = "system_role_type" },
  @{ id = 5; name = "数据范围"; type = "system_data_scope" },
  @{ id = 6; name = "通知类型"; type = "system_notice_type" },
  @{ id = 7; name = "布尔字符串"; type = "infra_boolean_string" },
  @{ id = 8; name = "任务状态"; type = "infra_job_status" },
  @{ id = 9; name = "参数类型"; type = "infra_config_type" },
  @{ id = 10; name = "文件存储器"; type = "infra_file_storage" }
)
$rows = foreach ($d in $dictTypes) { "($($d.id), '$($d.name)', '$($d.type)', 0, '', '1', NOW(), '1', NOW(), b'0')" }
W "INSERT INTO ``system_dict_type`` (``id``, ``name``, ``type``, ``status``, ``remark``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``)"
W "VALUES"
W ($rows -join ",`n")
W "ON DUPLICATE KEY UPDATE ``name`` = VALUES(``name``);"
W ""
$dictData = @(
  @{ t = "common_status"; v = "0"; l = "启用"; c = "success" }, @{ t = "common_status"; v = "1"; l = "停用"; c = "danger" },
  @{ t = "system_user_sex"; v = "1"; l = "男"; c = "" }, @{ t = "system_user_sex"; v = "2"; l = "女"; c = "" },
  @{ t = "system_menu_type"; v = "1"; l = "目录"; c = "" }, @{ t = "system_menu_type"; v = "2"; l = "菜单"; c = "" },
  @{ t = "system_menu_type"; v = "3"; l = "按钮"; c = "" },
  @{ t = "system_role_type"; v = "1"; l = "内置角色"; c = "danger" }, @{ t = "system_role_type"; v = "2"; l = "自定义角色"; c = "primary" },
  @{ t = "system_data_scope"; v = "1"; l = "全部数据权限"; c = "" }, @{ t = "system_data_scope"; v = "2"; l = "指定部门数据权限"; c = "" },
  @{ t = "system_data_scope"; v = "3"; l = "本部门数据权限"; c = "" }, @{ t = "system_data_scope"; v = "4"; l = "本部门及以下数据权限"; c = "" },
  @{ t = "system_data_scope"; v = "5"; l = "仅本人数据权限"; c = "" },
  @{ t = "system_notice_type"; v = "1"; l = "通知"; c = "success" }, @{ t = "system_notice_type"; v = "2"; l = "公告"; c = "info" },
  @{ t = "infra_boolean_string"; v = "true"; l = "是"; c = "success" }, @{ t = "infra_boolean_string"; v = "false"; l = "否"; c = "info" },
  @{ t = "infra_job_status"; v = "1"; l = "开启"; c = "success" }, @{ t = "infra_job_status"; v = "2"; l = "暂停"; c = "danger" },
  @{ t = "infra_config_type"; v = "1"; l = "系统内置"; c = "danger" }, @{ t = "infra_config_type"; v = "2"; l = "自定义"; c = "primary" },
  @{ t = "infra_file_storage"; v = "1"; l = "本地磁盘"; c = "" }, @{ t = "infra_file_storage"; v = "10"; l = "数据库"; c = "" },
  @{ t = "infra_file_storage"; v = "11"; l = "FTP 服务器"; c = "" }, @{ t = "infra_file_storage"; v = "12"; l = "SFTP 服务器"; c = "" },
  @{ t = "infra_file_storage"; v = "20"; l = "S3 对象存储"; c = "" }
)
$id = 1
$rows = foreach ($d in $dictData) {
  $row = "($id, $id, '$($d.l)', '$($d.v)', '$($d.t)', 0, '$($d.c)', '', '', '1', NOW(), '1', NOW(), b'0')"
  $id++
  $row
}
W "INSERT INTO ``system_dict_data`` (``id``, ``sort``, ``label``, ``value``, ``dict_type``, ``status``, ``color_type``, ``css_class``, ``remark``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``)"
W "VALUES"
W ($rows -join ",`n")
W "ON DUPLICATE KEY UPDATE ``label`` = VALUES(``label``);"
W ""
W "-- 8. OAuth2 客户端：default 供管理端登录发令牌，mcp 供 AI Agent 访问 /mcp-api/**"
W "--    secret 必须替换为强随机值后再启用"
W "INSERT INTO ``auth_oauth2_client`` (``id``, ``client_id``, ``secret``, ``name``, ``logo``, ``description``, ``status``, ``access_token_validity_seconds``, ``refresh_token_validity_seconds``, ``redirect_uris``, ``authorized_grant_types``, ``scopes``, ``auto_approve_scopes``, ``authorities``, ``resource_ids``, ``additional_information``, ``creator``, ``create_time``, ``updater``, ``update_time``, ``deleted``)"
W "VALUES"
W "(1, 'default', 'CHANGE-ME-BEFORE-USE', '管理后台', '', '管理端登录使用的默认客户端', 0, 1800, 2592000, '[]', '[""password"",""refresh_token""]', '[]', '[]', '[]', '[]', '{}', '1', NOW(), '1', NOW(), b'0'),"
W "(2, 'mcp', 'CHANGE-ME-BEFORE-USE', 'AI Agent (MCP)', '', 'MCP 智能体客户端，仅可访问 /mcp-api/**', 0, 7200, 2592000, '[""http://127.0.0.1:8765/oauth/callback""]', '[""authorization_code"",""refresh_token"",""client_credentials""]', '[""system:dict:query""]', '[""system:dict:query""]', '[]', '[]', '{""mcpClient"":true,""mcpTenantId"":1}', '1', NOW(), '1', NOW(), b'0')"
W "ON DUPLICATE KEY UPDATE ``update_time`` = NOW();"
W ""

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($out, $sb.ToString(), $utf8NoBom)
Write-Host "wrote $out"
Write-Host "dirs=$($dirs.Count) menus=$($menus.Count) buttons=$($rows.Count) skipped=$($skipped.Count)"
