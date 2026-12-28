#!/usr/bin/env bash
# Stonecutter 单源码多版本骨架：前台串行构建三个节点。
# 用法：bash scripts/build-all-stonecutter.sh [--offline] [版本...]
# 说明：旧的 scripts/build-all.sh 面向 multi-version 分支的独立工程布局，本阶段尚未改写。
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk}"
OFFLINE=0
VERSIONS=()

usage() {
  cat <<'USAGE'
用法：bash scripts/build-all-stonecutter.sh [--offline] [版本...]

版本：1.19.2 1.20.1 1.21.1（不指定时构建全部）
环境变量：JAVA_HOME（默认 /usr/lib/jvm/java-21-openjdk；节点 Java 17/21 由 Gradle toolchain 选择）
USAGE
}

for arg in "$@"; do
  case "$arg" in
    -h|--help) usage; exit 0 ;;
    --offline) OFFLINE=1 ;;
    1.19.2|1.20.1|1.21.1) VERSIONS+=("$arg") ;;
    *) echo "错误：未知参数：$arg" >&2; usage >&2; exit 2 ;;
  esac
done
if [ "${#VERSIONS[@]}" -eq 0 ]; then
  VERSIONS=(1.19.2 1.20.1 1.21.1)
fi
if [ ! -x "$JAVA_HOME/bin/java" ]; then
  echo "错误：JAVA_HOME 不可用：$JAVA_HOME" >&2
  exit 1
fi

TASKS=()
for ver in "${VERSIONS[@]}"; do
  TASKS+=(":$ver:build")
done

ARGS=("${TASKS[@]}" --console=plain --no-parallel)
if [ "$OFFLINE" -eq 1 ]; then
  ARGS+=(--offline)
fi

echo "JAVA_HOME=$JAVA_HOME"
echo "Gradle tasks: ${TASKS[*]}"
cd "$ROOT"
JAVA_HOME="$JAVA_HOME" ./gradlew "${ARGS[@]}"
