#!/usr/bin/env bash
# Stonecutter 单源码多版本构建入口：从仓库根按节点串行（前台）构建 1.19.2 / 1.20.1 / 1.21.1。
# 用法：bash scripts/build-all.sh [--offline] [--skip-verify] [版本...]
set -euo pipefail

# 由脚本自身位置推导仓库根目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# Gradle daemon/launcher JDK（默认 JDK 21，可用环境变量 JAVA_HOME 覆盖）；
# 节点 toolchain（1.19.2/1.20.1=17，1.21.1=21）由 Gradle 自行选择。
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk}"

# 日志目录（可用环境变量覆盖）
LOG_DIR="${AURORIAN_BUILD_LOG_DIR:-/tmp/aurorian-single-source-build}"

# 1.20.1 的本地未跟踪依赖（被仓库根 .gitignore 的 versions/*/libs/ 规则忽略，不随仓库分发）
C2MEF_JAR_NAME="c2mef-0.2.0.jar"
C2MEF_DST="$ROOT/versions/1.20.1/libs/$C2MEF_JAR_NAME"
# 原 1.20.1 工作树中的同名 jar（仅作报错提示，不要求存在）
C2MEF_LOCAL_COPY_HINT="/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/$C2MEF_JAR_NAME"

usage() {
  cat <<'USAGE'
用法：bash scripts/build-all.sh [--offline] [--skip-verify] [版本...]

在仓库根通过 Stonecutter 节点任务串行（前台阻塞）构建 TheAurorian 各版本的 jar；
默认构建全部版本（顺序 1.19.2 1.20.1 1.21.1），任一版本失败即停止并打印日志路径与耗时。

每个版本的 Gradle 命令（在仓库根执行）：
  JAVA_HOME=<JDK21> ./gradlew :<版本>:clean :<版本>:build --console=plain --no-parallel [--offline]

参数：
  --offline      为每次 Gradle 调用追加 --offline（默认不加）
  --skip-verify  构建后跳过 jar 元数据校验，只输出基本 jar 信息（路径、大小、sha256）
  -h, --help     打印本帮助并退出
  版本...        要构建的版本，可选：1.19.2 1.20.1 1.21.1；不指定时按 1.19.2 1.20.1 1.21.1 顺序构建全部

环境变量：
  JAVA_HOME              Gradle daemon/launcher JDK（默认 /usr/lib/jvm/java-21-openjdk）；
                         节点 toolchain（17/21）由 Gradle 选择
  AURORIAN_BUILD_LOG_DIR 构建日志目录（默认 /tmp/aurorian-single-source-build）
  AURORIAN_C2MEF_JAR     1.20.1 本地依赖 c2mef-0.2.0.jar 的路径；设置后构建前自动复制到
                         versions/1.20.1/libs/（该目录被 .gitignore 忽略，不会入库）

1.20.1 本地依赖：
  versions/1.20.1/libs/c2mef-0.2.0.jar 属于本地未跟踪依赖，不随仓库分发。构建 1.20.1 前需自行放置：
    - 从本机原 1.20.1 工作树复制：
      mkdir -p versions/1.20.1/libs && cp /opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/c2mef-0.2.0.jar versions/1.20.1/libs/
    - 从 Modrinth 获取 c2mef 0.2.0，放到 versions/1.20.1/libs/ 下，或
    - 用环境变量 AURORIAN_C2MEF_JAR=/path/to/c2mef-0.2.0.jar 指定（脚本自动复制到上述位置）。
  缺失时脚本会在调用 Gradle 前报错退出；只对 1.20.1 生效，不会复制到其它版本。

构建产物：
  versions/1.19.2/build/libs/theaurorian-1.19.2-2.7.8-fix1.jar
  versions/1.20.1/build/libs/theaurorian-1.20.1-1.0.8-fix1.jar
  versions/1.21.1/build/libs/theaurorian-1.21.1-1.0.8-fix1.jar
  （完整版本字符串由节点/根 gradle.properties 的 minecraft_version 与 mod_version 推导）

默认（未加 --skip-verify）会校验 jar 内元数据：
  1.19.2 / 1.20.1：META-INF/mods.toml；1.21.1：META-INF/neoforge.mods.toml，
  要求含 modId="theaurorian" 且 version 与完整版本号一致。

示例：
  bash scripts/build-all.sh
  bash scripts/build-all.sh 1.19.2
  bash scripts/build-all.sh --offline 1.20.1 1.21.1
  bash scripts/build-all.sh --skip-verify 1.19.2
USAGE
}

# 版本合法性检查
is_valid_version() {
  case "$1" in
    1.19.2|1.20.1|1.21.1) return 0 ;;
    *) return 1 ;;
  esac
}

# 从 properties 文件读取键值（不 source，兼容 CRLF）
read_prop_from_file() {
  local file="$1" key="$2"
  if [ ! -f "$file" ]; then
    return 0
  fi
  tr -d '\r' < "$file" | sed -n "s/^${key}=//p" | tail -n 1
}

# 读取节点属性：优先 versions/<ver>/gradle.properties，缺失时回退根 gradle.properties
read_node_prop() {
  local ver="$1" key="$2" value
  value="$(read_prop_from_file "$ROOT/versions/$ver/gradle.properties" "$key")"
  if [ -z "$value" ]; then
    value="$(read_prop_from_file "$ROOT/gradle.properties" "$key")"
  fi
  printf '%s' "$value"
}

# 版本 -> jar 内 mod 元数据路径
metadata_file_for_version() {
  case "$1" in
    1.21.1) printf '%s' "META-INF/neoforge.mods.toml" ;;
    *) printf '%s' "META-INF/mods.toml" ;;
  esac
}

# ---------- 参数解析 ----------
OFFLINE=0
SKIP_VERIFY=0
REQUESTED=()
for arg in "$@"; do
  case "$arg" in
    -h|--help)
      usage
      exit 0
      ;;
    --offline)
      OFFLINE=1
      ;;
    --skip-verify)
      SKIP_VERIFY=1
      ;;
    -*)
      echo "错误：未知选项：$arg" >&2
      usage >&2
      exit 2
      ;;
    *)
      if ! is_valid_version "$arg"; then
        echo "错误：未知版本：$arg" >&2
        usage >&2
        exit 2
      fi
      REQUESTED+=("$arg")
      ;;
  esac
done

# 无版本参数 = 全部版本；重复版本去重并保持给定顺序
VERSIONS=()
if [ "${#REQUESTED[@]}" -eq 0 ]; then
  VERSIONS=(1.19.2 1.20.1 1.21.1)
else
  for ver in "${REQUESTED[@]}"; do
    already=0
    for existing in "${VERSIONS[@]+"${VERSIONS[@]}"}"; do
      if [ "$existing" = "$ver" ]; then
        already=1
        break
      fi
    done
    if [ "$already" -eq 0 ]; then
      VERSIONS+=("$ver")
    fi
  done
fi

# ---------- 构建前检查 ----------
if [ ! -f "$ROOT/gradlew" ] || [ ! -x "$ROOT/gradlew" ]; then
  echo "错误：仓库根缺少可执行的 gradlew：$ROOT/gradlew" >&2
  exit 1
fi
if [ ! -f "$ROOT/gradle.properties" ]; then
  echo "错误：仓库根缺少 gradle.properties：$ROOT/gradle.properties" >&2
  exit 1
fi
if [ ! -d "$JAVA_HOME" ]; then
  echo "错误：JAVA_HOME 目录不存在：$JAVA_HOME（可用环境变量 JAVA_HOME 覆盖，默认 /usr/lib/jvm/java-21-openjdk）" >&2
  exit 1
fi
if [ ! -x "$JAVA_HOME/bin/java" ]; then
  echo "错误：JAVA_HOME 不可用：$JAVA_HOME/bin/java 不存在或不可执行" >&2
  exit 1
fi

for ver in "${VERSIONS[@]}"; do
  node_dir="$ROOT/versions/$ver"
  if [ ! -d "$node_dir" ]; then
    echo "错误：$ver 的节点目录不存在：$node_dir" >&2
    exit 1
  fi
  if [ ! -f "$node_dir/gradle.properties" ]; then
    echo "错误：$ver 缺少节点 gradle.properties：$node_dir/gradle.properties" >&2
    exit 1
  fi
  mc_version="$(read_node_prop "$ver" minecraft_version)"
  mod_version="$(read_node_prop "$ver" mod_version)"
  if [ -z "$mc_version" ] || [ -z "$mod_version" ]; then
    echo "错误：无法从节点/根 gradle.properties 推导 $ver 的完整版本号（minecraft_version=$mc_version mod_version=$mod_version）" >&2
    exit 1
  fi
  # 1.20.1 的 flatDir 本地依赖不随仓库分发：可选从环境变量复制，随后必须存在
  if [ "$ver" = "1.20.1" ]; then
    if [ -n "${AURORIAN_C2MEF_JAR:-}" ]; then
      if [ ! -f "$AURORIAN_C2MEF_JAR" ]; then
        echo "错误：AURORIAN_C2MEF_JAR 指向的文件不存在：$AURORIAN_C2MEF_JAR" >&2
        exit 1
      fi
      if [ "$AURORIAN_C2MEF_JAR" -ef "$C2MEF_DST" ] 2>/dev/null; then
        echo "提示：AURORIAN_C2MEF_JAR 与 $C2MEF_DST 为同一文件，无需复制"
      elif ! { mkdir -p "$(dirname "$C2MEF_DST")" && cp -f "$AURORIAN_C2MEF_JAR" "$C2MEF_DST"; }; then
        echo "错误：无法把 AURORIAN_C2MEF_JAR 复制到 $C2MEF_DST" >&2
        exit 1
      else
        echo "提示：已从 AURORIAN_C2MEF_JAR 复制 1.20.1 本地依赖到 $C2MEF_DST"
      fi
    fi
    if [ ! -f "$C2MEF_DST" ]; then
      cat >&2 <<C2MEF_EOF
错误：1.20.1 缺少本地依赖：$C2MEF_DST
  该文件被仓库根 .gitignore 的 versions/*/libs/ 规则忽略，属于本地未跟踪依赖，不随仓库分发。
  请任选一种方式提供（文件不会入库）：
    1) 从本机原 1.20.1 工作树复制：
       mkdir -p versions/1.20.1/libs && cp "$C2MEF_LOCAL_COPY_HINT" versions/1.20.1/libs/
    2) 通过环境变量指定本地 jar（脚本构建前自动复制到 versions/1.20.1/libs/）：
       AURORIAN_C2MEF_JAR=/path/to/$C2MEF_JAR_NAME bash scripts/build-all.sh 1.20.1
    3) 从 Modrinth 获取 c2mef 0.2.0（$C2MEF_JAR_NAME），放到 versions/1.20.1/libs/ 下。
C2MEF_EOF
      exit 1
    fi
  fi
done

if ! mkdir -p "$LOG_DIR"; then
  echo "错误：无法创建日志目录：$LOG_DIR" >&2
  exit 1
fi

GRADLE_COMMON_ARGS=(--console=plain --no-parallel)
if [ "$OFFLINE" -eq 1 ]; then
  GRADLE_COMMON_ARGS+=(--offline)
fi

# 汇总行格式：版本|耗时|jar路径|大小|字节数|sha256|日志路径
SUMMARY=()

# ---------- 串行前台构建 ----------
for ver in "${VERSIONS[@]}"; do
  log="$LOG_DIR/$ver.log"
  mc_version="$(read_node_prop "$ver" minecraft_version)"
  mod_version="$(read_node_prop "$ver" mod_version)"
  full_version="${mc_version}-${mod_version}"
  jar="$ROOT/versions/$ver/build/libs/theaurorian-${full_version}.jar"
  GRADLE_ARGS=(":$ver:clean" ":$ver:build" "${GRADLE_COMMON_ARGS[@]}")

  echo "================================================================================"
  echo ">>> 开始构建 $ver（节点工程：versions/$ver，完整版本：$full_version）"
  echo "    目录：$ROOT"
  echo "    JAVA_HOME：$JAVA_HOME"
  echo "    命令：JAVA_HOME=\"$JAVA_HOME\" ./gradlew ${GRADLE_ARGS[*]}"
  echo "    日志：$log"
  echo "================================================================================"

  start_ts=$(date +%s)
  set +e
  ( cd "$ROOT" && JAVA_HOME="$JAVA_HOME" ./gradlew "${GRADLE_ARGS[@]}" ) 2>&1 | tee "$log"
  gradle_rc=${PIPESTATUS[0]}
  set -e
  end_ts=$(date +%s)
  duration=$((end_ts - start_ts))
  if [ "$gradle_rc" -ne 0 ]; then
    echo "错误：$ver 构建失败（exit $gradle_rc，耗时 ${duration}s），详见日志：$log" >&2
    exit "$gradle_rc"
  fi
  echo ">>> $ver 构建完成，耗时 ${duration}s"

  if [ ! -f "$jar" ]; then
    echo "错误：$ver 未找到预期产物：$jar" >&2
    ls -la "$ROOT/versions/$ver/build/libs" >&2 || true
    exit 1
  fi

  jar_bytes="$(stat -c '%s' "$jar")"
  if command -v numfmt >/dev/null 2>&1; then
    jar_human="$(numfmt --to=iec --suffix=B "$jar_bytes")"
  else
    jar_human="${jar_bytes}B"
  fi
  jar_sha="$(sha256sum "$jar" | awk '{print $1}')"

  echo "    jar：$jar"
  echo "    大小：$jar_human ($jar_bytes 字节)"
  echo "    sha256：$jar_sha"

  meta_status="已跳过（--skip-verify）"
  if [ "$SKIP_VERIFY" -eq 0 ]; then
    meta_path="$(metadata_file_for_version "$ver")"
    meta_version="$(PYTHONDONTWRITEBYTECODE=1 python3 - "$jar" "$meta_path" "theaurorian" "$full_version" <<'PY'
import re
import sys
import zipfile

jar_path, meta_path, expected_mod_id, expected_version = sys.argv[1:5]
try:
    with zipfile.ZipFile(jar_path) as zf:
        bad = zf.testzip()
        if bad is not None:
            print(f"ERROR: zip 损坏，首个坏条目：{bad}", file=sys.stderr)
            sys.exit(1)
        try:
            text = zf.read(meta_path).decode("utf-8")
        except KeyError:
            print(f"ERROR: jar 内缺少 {meta_path}", file=sys.stderr)
            sys.exit(1)
except zipfile.BadZipFile as exc:
    print(f"ERROR: 不是有效 zip：{exc}", file=sys.stderr)
    sys.exit(1)

mod_ids = re.findall(r'^\s*modId\s*=\s*"([^"]*)"', text, re.M)
if expected_mod_id not in mod_ids:
    lines = [ln for ln in text.splitlines() if re.match(r'^\s*(modId|version)\s*=', ln)]
    print(f"ERROR: {meta_path} 中未找到 modId=\"{expected_mod_id}\"；实际：{lines}", file=sys.stderr)
    sys.exit(1)

versions = re.findall(r'^\s*version\s*=\s*"([^"]*)"', text, re.M)
if expected_version not in versions:
    lines = [ln for ln in text.splitlines() if re.match(r'^\s*(modId|version)\s*=', ln)]
    print(f"ERROR: {meta_path} 中 version 与期望 {expected_version} 不一致；实际：{lines}", file=sys.stderr)
    sys.exit(1)
print(expected_version)
PY
)" || {
      echo "错误：$ver 的 jar 元数据校验失败：$jar（元数据：$meta_path）" >&2
      exit 1
    }
    echo "    元数据：$meta_path -> modId=theaurorian、version=$meta_version（校验通过）"
    meta_status="通过（$meta_path）"
  else
    echo "    元数据校验：已按 --skip-verify 跳过，仅输出基本 jar 信息"
  fi

  SUMMARY+=("$ver|$duration|$jar|$jar_human|$jar_bytes|$jar_sha|$log|$meta_status")
done

# ---------- 汇总 ----------
echo
echo "============================== 构建汇总 =============================="
for row in "${SUMMARY[@]}"; do
  IFS='|' read -r s_ver s_dur s_jar s_human s_bytes s_sha s_log s_meta <<<"$row"
  echo "[$s_ver] 耗时 ${s_dur}s  $s_human ($s_bytes 字节)"
  echo "    jar：$s_jar"
  echo "    sha256：$s_sha"
  echo "    元数据校验：$s_meta"
  echo "    日志：$s_log"
done
if [ "$SKIP_VERIFY" -eq 0 ]; then
  echo "全部版本构建成功并通过 jar 元数据校验。"
else
  echo "全部版本构建成功（已按 --skip-verify 跳过 jar 元数据校验）。"
fi
exit 0
