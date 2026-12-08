# 生成业务模块骨架 + 空设计文档
# 用法: .\scripts\create-module.ps1 -Name demo
param(
  [Parameter(Mandatory = $true)][string]$Name
)
$Root = Resolve-Path (Join-Path $PSScriptRoot "..")
$Mod = "kalimdor-$Name"
$Base = Join-Path $Root "kalimdor-server\kalimdor-modules\$Mod"
$Upper = $Name.ToUpperInvariant()
$Date = Get-Date -Format "yyyy-MM-dd"
$Ch = "CH-" + (Get-Date -Format "yyyyMMdd") + "-01"

New-Item -ItemType Directory -Force -Path "$Base\$Mod-api\src\main\java\io\github\portaldalaran\kalimdor\$Name\constants" | Out-Null
New-Item -ItemType Directory -Force -Path "$Base\$Mod-biz\src\main\java\io\github\portaldalaran\kalimdor\$Name\controller\admin" | Out-Null
New-Item -ItemType Directory -Force -Path "$Base\$Mod-biz\src\main\resources\mapper\$Name" | Out-Null

@"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>io.github.portaldalaran</groupId>
    <artifactId>kalimdor-modules</artifactId>
    <version>`${revision}</version>
  </parent>
  <artifactId>$Mod</artifactId>
  <packaging>pom</packaging>
  <modules>
    <module>$Mod-api</module>
    <module>$Mod-biz</module>
  </modules>
</project>
"@ | Set-Content -Encoding UTF8 "$Base\pom.xml"

$Doc = Join-Path $Root "kalimdor-design\current\modules\$Name.md"
@"
# $Name（$Mod）设计文档

| 项 | 值 |
|---|---|
| 版本 | 0.1.0 |
| 日期 | $Date |
| 实现状态 | 待实现 |

## 0. 阅读指引
## 1. 模块职责与边界
## 2. 功能需求说明
### 2.2 功能清单
| 编号 | 功能 | 状态 |
|---|---|---|
| F-$Upper-001 | （待填） | 待实现 |

## 3. 领域模型
## 4. 接口设计
## 5. 端侧实现
## 6. 字典与错误码
## 7. 已知缺口
## 8. 变更记录

### $Ch（$Date）

**新增**：模块骨架与空文档（create-module）。
"@ | Set-Content -Encoding UTF8 $Doc

Write-Host "Created $Base and $Doc"
Write-Host "Next: wire into kalimdor-modules/pom.xml + launcher."
Write-Host "三端代码不要手抄：用 codegen 按金样例生成（会覆盖上面的 pom 骨架）"
Write-Host "  java -cp kalimdor-server/kalimdor-modules/kalimdor-codegen/target/classes \"
Write-Host "       scripts/tools/CodegenPreview.java $Name <Entity> ${Name}_item item '显示名' 1_00X_001"
