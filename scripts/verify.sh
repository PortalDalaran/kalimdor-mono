#!/usr/bin/env bash
# Kalimdor verify — 任务完成标准（与 scripts/verify.ps1 覆盖范围保持一致）
#
#   ./scripts/verify.sh          # 全量
#   ./scripts/verify.sh --quick  # 跳过 admin-ui 构建（只做类型检查）
#
# 任何一步失败即退出非 0，不允许用 || true 掩盖。
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
QUICK=0
[ "${1:-}" = "--quick" ] && QUICK=1

FAILED=()

step() {
  local name="$1" dir="$2"
  shift 2
  echo ""
  echo "==> ${name}"
  if (cd "$dir" && "$@"); then
    echo "    OK"
  else
    echo "    FAILED: ${name}"
    FAILED+=("$name")
  fi
}

# 1. 后端单测（含编译）。覆盖率只出报告，不设阈值。
step "server test" "$ROOT/kalimdor-server" mvn -B test

# 2. 基线 SQL 与 DO 是否同步：重跑生成器后内容应无变化
echo ""
echo "==> baseline sql drift"
sql_dir="$ROOT/kalimdor-design/current/sql"
generated=(system.sql infra.sql auth.sql)
before="$(mktemp)"
for f in "${generated[@]}"; do
  [ -f "${sql_dir}/${f}" ] && sha256sum "${sql_dir}/${f}" >> "$before"
done
if (cd "$ROOT" && java "$ROOT/scripts/tools/DdlExporter.java" > /dev/null); then
  if sha256sum -c --status "$before" 2>/dev/null; then
    echo "    OK"
  else
    echo "    FAILED: DO 已改但建表脚本未同步（文件已重新生成，请提交）"
    FAILED+=("baseline sql drift")
  fi
else
  echo "    FAILED: DdlExporter 执行失败"
  FAILED+=("baseline sql drift")
fi
rm -f "$before"

# 3. 管理端类型检查 + 构建
admin_ui="$ROOT/kalimdor-admin-ui"
[ -d "${admin_ui}/node_modules" ] || step "admin-ui install" "$admin_ui" pnpm install --frozen-lockfile
step "admin-ui ts:check" "$admin_ui" pnpm ts:check
step "admin-ui test" "$admin_ui" pnpm exec vitest run
[ "$QUICK" -eq 1 ] || step "admin-ui build" "$admin_ui" pnpm build:dev

# 4. 小程序类型检查 + 单测
mini="$ROOT/kalimdor-miniapp"
[ -d "${mini}/node_modules" ] || step "miniapp install" "$mini" npm install --silent
step "miniapp type-check" "$mini" npm run type-check
step "miniapp test" "$mini" npm test

echo ""
if [ "${#FAILED[@]}" -gt 0 ]; then
  echo "VERIFY FAILED: ${FAILED[*]}"
  exit 1
fi
echo "VERIFY PASSED"
echo "登录与 sample CRUD 冒烟需本地 MySQL/Redis，见 kalimdor-design/README.md 建库顺序。"
