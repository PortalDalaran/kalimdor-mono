# 算管理员口令的 BCrypt 哈希，用于回填 system_users.password
#
#   ./scripts/hash-password.ps1 '你的口令'
#   UPDATE system_users SET password = '<输出>' WHERE username = 'admin';
#
# 依赖后端构建下载过的 spring-security-crypto（先跑一次 mvn clean install）。
# 哈希只打印到终端，不落盘、不进仓库。

param(
    [Parameter(Mandatory = $true, Position = 0)]
    [string]$Password
)

$ErrorActionPreference = "Stop"
$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")

# 定位本地 Maven 仓库：优先 settings.xml 的 localRepository，其次默认 ~/.m2/repository
$localRepo = "$env:USERPROFILE\.m2\repository"
$settings = "$env:USERPROFILE\.m2\settings.xml"
if (Test-Path $settings) {
    $configured = (Select-Xml -Path $settings -XPath "//*[local-name()='localRepository']" |
        Select-Object -First 1).Node.InnerText
    if ($configured) { $localRepo = $configured.Trim() }
}

$jar = Get-ChildItem (Join-Path $localRepo "org\springframework\security\spring-security-crypto") `
    -Recurse -Filter "spring-security-crypto-*.jar" -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notmatch 'sources|javadoc' } |
    Sort-Object Name -Descending | Select-Object -First 1

if (-not $jar) {
    Write-Error "未找到 spring-security-crypto jar（查找路径：$localRepo）。请先在 kalimdor-server 下执行 mvn clean install -DskipTests"
    exit 1
}

$jcl = Get-ChildItem (Join-Path $localRepo "org\springframework\spring-jcl") `
    -Recurse -Filter "spring-jcl-*.jar" -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notmatch 'sources|javadoc' } |
    Sort-Object Name -Descending | Select-Object -First 1

if (-not $jcl) {
    Write-Error "未找到 spring-jcl jar（BCrypt 依赖 commons-logging 门面）。请先在 kalimdor-server 下执行 mvn clean install -DskipTests"
    exit 1
}

java -cp "$($jar.FullName);$($jcl.FullName)" (Join-Path $repoRoot "scripts\tools\PasswordHash.java") $Password
