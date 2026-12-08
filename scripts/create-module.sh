#!/usr/bin/env bash
# 生成业务模块骨架 + 空设计文档 §0–§8
# 用法: ./scripts/create-module.sh demo
set -euo pipefail
NAME="${1:-}"
if [[ -z "$NAME" ]]; then
  echo "Usage: $0 <module-name>   e.g. demo"
  exit 1
fi
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PKG="io.github.portaldalaran.kalimdor"
MOD="kalimdor-${NAME}"
BASE="$ROOT/kalimdor-server/kalimdor-modules/$MOD"
UPPER=$(echo "$NAME" | tr '[:lower:]' '[:upper:]')

mkdir -p "$BASE/${MOD}-api/src/main/java/${PKG//.//}/${NAME}/constants"
mkdir -p "$BASE/${MOD}-biz/src/main/java/${PKG//.//}/${NAME}/controller/admin"
mkdir -p "$BASE/${MOD}-biz/src/main/resources/mapper/${NAME}"

cat > "$BASE/pom.xml" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>io.github.portaldalaran</groupId>
    <artifactId>kalimdor-modules</artifactId>
    <version>\${revision}</version>
  </parent>
  <artifactId>${MOD}</artifactId>
  <packaging>pom</packaging>
  <modules>
    <module>${MOD}-api</module>
    <module>${MOD}-biz</module>
  </modules>
</project>
EOF

DOC="$ROOT/kalimdor-design/current/modules/${NAME}.md"
cat > "$DOC" <<EOF
# ${NAME}（${MOD}）设计文档

| 项 | 值 |
|---|---|
| 版本 | 0.1.0 |
| 日期 | $(date +%F) |
| 实现状态 | 待实现 |

## 0. 阅读指引
## 1. 模块职责与边界
## 2. 功能需求说明
### 2.2 功能清单
| 编号 | 功能 | 状态 |
|---|---|---|
| F-${UPPER}-001 | （待填） | 待实现 |

## 3. 领域模型
## 4. 接口设计
## 5. 端侧实现
## 6. 字典与错误码
## 7. 已知缺口
## 8. 变更记录

### CH-$(date +%Y%m%d)-01（$(date +%F)）

**新增**：模块骨架与空文档（create-module）。
EOF

echo "Created $BASE and $DOC"
echo "三端代码不要手抄：用 codegen 按金样例生成（会覆盖上面的 pom 骨架）"
echo "  java -cp kalimdor-server/kalimdor-modules/kalimdor-codegen/target/classes \\"
echo "       scripts/tools/CodegenPreview.java ${NAME} <Entity> ${NAME}_item item '显示名' 1_00X_001"
echo "Next: add module to kalimdor-modules/pom.xml and launcher."
