#!/usr/bin/env bash
# 算管理员口令的 BCrypt 哈希，用于回填 system_users.password
#
#   ./scripts/hash-password.sh '你的口令'
#   UPDATE system_users SET password = '<输出>' WHERE username = 'admin';
#
# 依赖后端构建下载过的 spring-security-crypto（先跑一次 mvn clean install）。
# 哈希只打印到终端，不落盘、不进仓库。
set -euo pipefail

if [ $# -ne 1 ] || [ -z "$1" ]; then
  echo "用法: ./scripts/hash-password.sh '<明文口令>'" >&2
  exit 1
fi

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

# 定位本地 Maven 仓库：优先 settings.xml 的 localRepository，其次默认 ~/.m2/repository
local_repo="${HOME}/.m2/repository"
settings="${HOME}/.m2/settings.xml"
if [ -f "$settings" ]; then
  configured="$(sed -n 's:.*<localRepository>\(.*\)</localRepository>.*:\1:p' "$settings" | head -n 1 || true)"
  if [ -n "$configured" ]; then
    local_repo="$configured"
  fi
fi

jar="$(find "${local_repo}/org/springframework/security/spring-security-crypto" -name 'spring-security-crypto-*.jar' \
  ! -name '*sources*' ! -name '*javadoc*' 2>/dev/null | sort -V | tail -n 1 || true)"

if [ -z "$jar" ]; then
  echo "未找到 spring-security-crypto jar（查找路径：${local_repo}）。请先在 kalimdor-server 下执行 mvn clean install -DskipTests" >&2
  exit 1
fi

jcl="$(find "${local_repo}/org/springframework/spring-jcl" -name 'spring-jcl-*.jar' \
  ! -name '*sources*' ! -name '*javadoc*' 2>/dev/null | sort -V | tail -n 1 || true)"

if [ -z "$jcl" ]; then
  echo "未找到 spring-jcl jar（BCrypt 依赖 commons-logging 门面）。请先在 kalimdor-server 下执行 mvn clean install -DskipTests" >&2
  exit 1
fi

java -cp "${jar}:${jcl}" "${repo_root}/scripts/tools/PasswordHash.java" "$1"
