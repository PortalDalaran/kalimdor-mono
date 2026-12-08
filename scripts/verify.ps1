# Kalimdor verify — 任务完成标准（与 scripts/verify.sh 覆盖范围保持一致）
#
#   ./scripts/verify.ps1          # 全量
#   ./scripts/verify.ps1 -Quick   # 跳过 admin-ui 构建（只做类型检查）
#
# 任何一步失败即退出非 0，不允许用 || true 掩盖。
[CmdletBinding()]
param(
    [switch]$Quick
)

$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..")
$failed = @()

function Invoke-Step {
    param(
        [string]$Name,
        [string]$WorkDir,
        [scriptblock]$Body
    )
    Write-Host ""
    Write-Host "==> $Name" -ForegroundColor Cyan
    Push-Location $WorkDir
    try {
        & $Body
        if ($LASTEXITCODE -ne 0) { throw "$Name 失败（exit $LASTEXITCODE）" }
        Write-Host "    OK" -ForegroundColor Green
    } catch {
        Write-Host "    FAILED: $_" -ForegroundColor Red
        $script:failed += $Name
    } finally {
        Pop-Location
    }
}

# 1. 后端单测（含编译）。覆盖率只出报告，不设阈值。
Invoke-Step "server test" (Join-Path $Root "kalimdor-server") {
    mvn -B test
}

# 2. 基线 SQL 与 DO 是否同步：重跑生成器后内容应无变化
Write-Host ""
Write-Host "==> baseline sql drift" -ForegroundColor Cyan
try {
    $sqlDir = Join-Path $Root "kalimdor-design\current\sql"
    $generated = @("system.sql", "infra.sql", "auth.sql")
    $before = @{}
    foreach ($f in $generated) {
        $p = Join-Path $sqlDir $f
        $before[$f] = if (Test-Path $p) { (Get-FileHash $p -Algorithm SHA256).Hash } else { "" }
    }
    Push-Location $Root
    try { java (Join-Path $Root "scripts\tools\DdlExporter.java") | Out-Null } finally { Pop-Location }
    $drift = @()
    foreach ($f in $generated) {
        $after = (Get-FileHash (Join-Path $sqlDir $f) -Algorithm SHA256).Hash
        if ($before[$f] -ne $after) { $drift += $f }
    }
    if ($drift.Count -gt 0) {
        throw "DO 已改但建表脚本未同步：$($drift -join ', ')（文件已重新生成，请提交）"
    }
    Write-Host "    OK" -ForegroundColor Green
} catch {
    Write-Host "    FAILED: $_" -ForegroundColor Red
    $failed += "baseline sql drift"
}

# 3. 管理端类型检查 + 构建
$adminUi = Join-Path $Root "kalimdor-admin-ui"
if (-not (Test-Path (Join-Path $adminUi "node_modules"))) {
    Invoke-Step "admin-ui install" $adminUi { pnpm install --frozen-lockfile }
}
Invoke-Step "admin-ui ts:check" $adminUi { pnpm ts:check }
Invoke-Step "admin-ui test" $adminUi { pnpm exec vitest run }
if (-not $Quick) {
    Invoke-Step "admin-ui build" $adminUi { pnpm build:dev }
}

# 4. 小程序类型检查 + 单测
$mini = Join-Path $Root "kalimdor-miniapp"
if (-not (Test-Path (Join-Path $mini "node_modules"))) {
    Invoke-Step "miniapp install" $mini { npm install --silent }
}
Invoke-Step "miniapp type-check" $mini { npm run type-check }
Invoke-Step "miniapp test" $mini { npm test }

Write-Host ""
if ($failed.Count -gt 0) {
    Write-Host "VERIFY FAILED: $($failed -join ', ')" -ForegroundColor Red
    exit 1
}
Write-Host "VERIFY PASSED" -ForegroundColor Green
Write-Host "登录与 sample CRUD 冒烟需本地 MySQL/Redis，见 kalimdor-design/README.md 建库顺序。"
