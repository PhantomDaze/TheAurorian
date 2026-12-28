#!/usr/bin/env bash
# 单分支多版本构建脚本：前台串行构建 1.19.2 / 1.20.1 / 1.21.1 三个版本的 jar。
# 用法：bash scripts/build-all.sh [--offline] [--skip-verify] [版本...]
set -euo pipefail

# 各版本默认使用的 JAVA_HOME（可用环境变量覆盖）
JAVA_HOME_1192="${JAVA_HOME_1192:-/usr/lib/jvm/zulu-17}"
JAVA_HOME_1201="${JAVA_HOME_1201:-/usr/lib/jvm/zulu-17}"
JAVA_HOME_1211="${JAVA_HOME_1211:-/usr/lib/jvm/java-21-openjdk}"

# 日志目录（可用环境变量覆盖）
LOG_DIR="${AURORIAN_BUILD_LOG_DIR:-/tmp/aurorian-multiversion-build}"
# 1.20.1 的本地未跟踪依赖（被 versions/1.20.1/.gitignore 的 /libs/ 规则忽略，不随仓库分发）
C2MEF_JAR_NAME="c2mef-0.2.0.jar"
# 原 1.20.1 工作树中的同名 jar（仅作报错提示，不要求存在）
C2MEF_LOCAL_COPY_HINT="/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/$C2MEF_JAR_NAME"

# 由脚本自身位置推导 worktree 根目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

usage() {
  cat <<'USAGE'
用法：bash scripts/build-all.sh [--offline] [--skip-verify] [版本...]

串行（前台阻塞）构建 TheAurorian 各版本的 jar；默认构建全部版本，任一版本失败即停止。
构建成功后默认调用 `bash scripts/verify-all.sh --jars [选定版本...]` 追加静态内容一致性验证
与 jar 校验；加 --skip-verify 可只构建。

参数：
  --offline      为每次 Gradle 调用追加 --offline（默认不加；1.19.2 首次构建需要联网）
  --skip-verify  构建成功后跳过静态一致性验证 + jar 校验（仅构建）
  -h, --help     打印本帮助并退出
  版本...        要构建的版本，可选：1.19.2 1.20.1 1.21.1；不指定时按 1.19.2 1.20.1 1.21.1 顺序构建全部

环境变量：
  JAVA_HOME_1192         1.19.2 使用的 JDK（默认 /usr/lib/jvm/zulu-17）
  JAVA_HOME_1201         1.20.1 使用的 JDK（默认 /usr/lib/jvm/zulu-17）
  JAVA_HOME_1211         1.21.1 使用的 JDK（默认 /usr/lib/jvm/java-21-openjdk）
  AURORIAN_BUILD_LOG_DIR 构建日志目录（默认 /tmp/aurorian-multiversion-build）
  AURORIAN_C2MEF_JAR     1.20.1 本地依赖 c2mef-0.2.0.jar 的路径；设置后构建前自动复制到
                         versions/1.20.1/libs/（该目录被 .gitignore 忽略，不会入库）

1.20.1 本地依赖：
  versions/1.20.1/libs/c2mef-0.2.0.jar 被 versions/1.20.1/.gitignore 的 /libs/ 忽略，
  属于本地未跟踪依赖，不随仓库分发。构建 1.20.1 前需自行放置：
    - 从本机原 1.20.1 工作树复制（TheAurorian-1.20.1f/libs/c2mef-0.2.0.jar），或
    - 从 Modrinth 获取 c2mef 0.2.0，或
    - 用环境变量 AURORIAN_C2MEF_JAR=/path/to/c2mef-0.2.0.jar 指定（脚本自动复制）。
  缺失时脚本会在调用 Gradle 前报错退出。

目录映射：
  1.19.2 -> versions/1.19.2
  1.20.1 -> versions/1.20.1
  1.21.1 -> 仓库根目录

示例：
  bash scripts/build-all.sh
  bash scripts/build-all.sh 1.19.2
  bash scripts/build-all.sh --offline 1.20.1 1.21.1
  bash scripts/build-all.sh --skip-verify 1.19.2
USAGE
}

# 版本 -> 工程目录
dir_for_version() {
  case "$1" in
    1.19.2) printf '%s' "$ROOT/versions/1.19.2" ;;
    1.20.1) printf '%s' "$ROOT/versions/1.20.1" ;;
    1.21.1) printf '%s' "$ROOT" ;;
    *) return 1 ;;
  esac
}

# 版本 -> 默认/覆盖后的 JAVA_HOME
java_home_for_version() {
  case "$1" in
    1.19.2) printf '%s' "$JAVA_HOME_1192" ;;
    1.20.1) printf '%s' "$JAVA_HOME_1201" ;;
    1.21.1) printf '%s' "$JAVA_HOME_1211" ;;
  esac
}

# 版本 -> 产物内 mod 元数据路径
metadata_file_for_version() {
  case "$1" in
    1.21.1) printf '%s' "META-INF/neoforge.mods.toml" ;;
    *) printf '%s' "META-INF/mods.toml" ;;
  esac
}

# 从 gradle.properties 读取 mod_version（不 source 整个文件，兼容 CRLF）
read_mod_version() {
  tr -d '\r' < "$1" | sed -n 's/^mod_version=//p' | tail -n 1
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
      REQUESTED+=("$arg")
      ;;
  esac
done

# 无参数 = 全部版本，默认顺序 1.19.2 1.20.1 1.21.1
if [ "${#REQUESTED[@]}" -eq 0 ]; then
  VERSIONS=(1.19.2 1.20.1 1.21.1)
else
  VERSIONS=("${REQUESTED[@]}")
fi

# 校验版本名
for ver in "${VERSIONS[@]}"; do
  if ! dir_for_version "$ver" >/dev/null; then
    echo "错误：未知版本：$ver" >&2
    usage >&2
    exit 2
  fi
done

# ---------- 构建前检查 ----------
for ver in "${VERSIONS[@]}"; do
  dir="$(dir_for_version "$ver")"
  jh="$(java_home_for_version "$ver")"
  if [ ! -d "$dir" ]; then
    echo "错误：$ver 的版本目录不存在：$dir" >&2
    exit 1
  fi
  if [ ! -f "$dir/gradlew" ]; then
    echo "错误：$ver 缺少 gradlew：$dir/gradlew" >&2
    exit 1
  fi
  if [ ! -f "$dir/gradle.properties" ]; then
    echo "错误：$ver 缺少 gradle.properties：$dir/gradle.properties" >&2
    exit 1
  fi
  if [ ! -d "$jh" ]; then
    echo "错误：$ver 的 JAVA_HOME 目录不存在：$jh（可用 JAVA_HOME_1192/JAVA_HOME_1201/JAVA_HOME_1211 覆盖）" >&2
    exit 1
  fi
  if [ ! -x "$jh/bin/java" ]; then
    echo "错误：$ver 的 JAVA_HOME 不可用：$jh/bin/java 不存在或不可执行" >&2
    exit 1
  fi
  # 1.20.1 的 flatDir 本地依赖不随仓库分发：可选从环境变量复制，随后必须存在
  if [ "$ver" = "1.20.1" ]; then
    c2mef_dst="$dir/libs/$C2MEF_JAR_NAME"
    if [ -n "${AURORIAN_C2MEF_JAR:-}" ]; then
      if [ ! -f "$AURORIAN_C2MEF_JAR" ]; then
        echo "错误：AURORIAN_C2MEF_JAR 指向的文件不存在：$AURORIAN_C2MEF_JAR" >&2
        exit 1
      fi
      if ! { mkdir -p "$dir/libs" && cp -f "$AURORIAN_C2MEF_JAR" "$c2mef_dst"; }; then
        echo "错误：无法把 AURORIAN_C2MEF_JAR 复制到 $c2mef_dst" >&2
        exit 1
      fi
      echo "提示：已从 AURORIAN_C2MEF_JAR 复制 1.20.1 本地依赖到 $c2mef_dst"
    fi
    if [ ! -f "$c2mef_dst" ]; then
      cat >&2 <<EOF
错误：1.20.1 缺少本地依赖：$c2mef_dst
  该文件被 versions/1.20.1/.gitignore 的 /libs/ 规则忽略，属于本地未跟踪依赖，不随仓库分发。
  build.gradle 通过 flatDir { dirs 'libs' } 引用 $C2MEF_JAR_NAME；缺失时 fg.deobf 依赖解析会失败。
  请任选一种方式提供（文件不会入库）：
    1) 从本机原 1.20.1 工作树复制：
       mkdir -p versions/1.20.1/libs && cp "$C2MEF_LOCAL_COPY_HINT" versions/1.20.1/libs/
    2) 通过环境变量指定本地 jar（脚本构建前自动复制到 versions/1.20.1/libs/）：
       AURORIAN_C2MEF_JAR=/path/to/$C2MEF_JAR_NAME bash scripts/build-all.sh 1.20.1
    3) 从 Modrinth 获取 c2mef 0.2.0（$C2MEF_JAR_NAME），放到 versions/1.20.1/libs/ 下。
EOF
      exit 1
    fi
  fi
done

if [ "$SKIP_VERIFY" -eq 0 ]; then
  for verify_file in verify-all.sh verify-content.py verify-allowlist.json; do
    if [ ! -f "$SCRIPT_DIR/$verify_file" ]; then
      echo "错误：缺少构建后验证文件：$SCRIPT_DIR/$verify_file（仅构建请加 --skip-verify）" >&2
      exit 1
    fi
  done
fi

if ! mkdir -p "$LOG_DIR"; then
  echo "错误：无法创建日志目录：$LOG_DIR" >&2
  exit 1
fi

GRADLE_ARGS=(clean build --console=plain)
if [ "$OFFLINE" -eq 1 ]; then
  GRADLE_ARGS+=(--offline)
fi

# 汇总行格式：版本|耗时|jar路径|大小|字节数|sha256|日志路径
SUMMARY=()

# ---------- 串行构建 ----------
for ver in "${VERSIONS[@]}"; do
  dir="$(dir_for_version "$ver")"
  jh="$(java_home_for_version "$ver")"
  log="$LOG_DIR/$ver.log"

  echo "================================================================================"
  echo ">>> 开始构建 $ver"
  echo "    目录：$dir"
  echo "    JAVA_HOME：$jh"
  echo "    命令：sh ./gradlew ${GRADLE_ARGS[*]}"
  echo "    日志：$log"
  echo "================================================================================"

  start_ts=$(date +%s)
  if ! ( cd "$dir" && JAVA_HOME="$jh" PATH="$jh/bin:$PATH" sh ./gradlew "${GRADLE_ARGS[@]}" ) 2>&1 | tee "$log"; then
    end_ts=$(date +%s)
    echo "错误：$ver 构建失败（耗时 $((end_ts - start_ts))s），详见日志：$log" >&2
    exit 1
  fi
  end_ts=$(date +%s)
  duration=$((end_ts - start_ts))
  echo ">>> $ver 构建完成，耗时 ${duration}s"

  # 读取 mod_version
  mod_version="$(read_mod_version "$dir/gradle.properties")"
  if [ -z "$mod_version" ]; then
    echo "错误：无法从 $dir/gradle.properties 读取 mod_version" >&2
    exit 1
  fi
  echo "    mod_version：$mod_version"

  # 定位 jar：优先按预期文件名，找不到则在 build/libs 下回退搜索
  jar="$dir/build/libs/theaurorian-$mod_version.jar"
  if [ ! -f "$jar" ]; then
    echo "提示：预期 jar 不存在：$jar，回退按文件名搜索 build/libs" >&2
    found=()
    while IFS= read -r candidate; do
      found+=("$candidate")
    done < <(find "$dir/build/libs" -maxdepth 1 -type f -name '*.jar' \
               ! -name '*-sources.jar' ! -name '*-dev.jar' \
               -name "*${mod_version}*" 2>/dev/null | sort)
    if [ "${#found[@]}" -eq 0 ]; then
      echo "错误：$ver 在 $dir/build/libs 下未找到文件名包含 $mod_version 的 jar，目录内容：" >&2
      ls -la "$dir/build/libs" >&2 || true
      exit 1
    fi
    if [ "${#found[@]}" -gt 1 ]; then
      echo "警告：找到多个候选 jar，取第一个：" >&2
      printf '    %s\n' "${found[@]}" >&2
    fi
    jar="${found[0]}"
  fi

  # 产物大小与校验和
  jar_bytes="$(stat -c '%s' "$jar")"
  if command -v numfmt >/dev/null 2>&1; then
    jar_human="$(numfmt --to=iec --suffix=B "$jar_bytes")"
  else
    jar_human="${jar_bytes}B"
  fi
  jar_sha="$(sha256sum "$jar" | awk '{print $1}')"

  # 元数据校验：mods.toml / neoforge.mods.toml
  meta_path="$(metadata_file_for_version "$ver")"
  if ! meta="$(unzip -p "$jar" "$meta_path" 2>/dev/null)"; then
    echo "错误：$ver 无法从 $jar 读取 $meta_path（unzip -p 失败）" >&2
    exit 1
  fi
  if [ -z "$meta" ]; then
    echo "错误：$ver 的 $meta_path 为空：$jar" >&2
    exit 1
  fi

  if ! grep -Eq '^[[:space:]]*modId[[:space:]]*=[[:space:]]*"theaurorian"' <<<"$meta"; then
    echo "错误：$ver 的 $meta_path 中未找到 modId = \"theaurorian\"，相关行：" >&2
    grep -nE '^[[:space:]]*(modId|version)[[:space:]]*=' <<<"$meta" >&2 || true
    exit 1
  fi

  version_line="$(awk '/^[[:space:]]*version[[:space:]]*=/{ print; exit }' <<<"$meta")"
  if [ -z "$version_line" ]; then
    echo "错误：$ver 的 $meta_path 中未找到 version 行" >&2
    exit 1
  fi
  if [[ "$version_line" != *"$mod_version"* ]]; then
    echo "错误：$ver 的 $meta_path 中 version 行不包含字面版本号 $mod_version，实际：$version_line" >&2
    exit 1
  fi

  echo "    jar：$jar"
  echo "    大小：$jar_human ($jar_bytes 字节)"
  echo "    sha256：$jar_sha"
  echo "    元数据：$meta_path -> ${version_line#"${version_line%%[![:space:]]*}"}（modId=theaurorian、version=$mod_version 校验通过）"

  SUMMARY+=("$ver|$duration|$jar|$jar_human|$jar_bytes|$jar_sha|$log")
done

# ---------- 汇总 ----------
echo
echo "============================== 构建汇总 =============================="
for row in "${SUMMARY[@]}"; do
  IFS='|' read -r s_ver s_dur s_jar s_human s_bytes s_sha s_log <<<"$row"
  echo "[$s_ver] 耗时 ${s_dur}s  $s_human ($s_bytes 字节)"
  echo "    jar：$s_jar"
  echo "    sha256：$s_sha"
  echo "    日志：$s_log"
done
if [ "$SKIP_VERIFY" -eq 0 ]; then
  echo
  echo "============================== 构建后验证 =============================="
  echo ">>> 调用：bash scripts/verify-all.sh --jars ${VERSIONS[*]}"
  if bash "$SCRIPT_DIR/verify-all.sh" --jars "${VERSIONS[@]}"; then
    echo ">>> 构建后验证通过"
  else
    verify_rc=$?
    echo "错误：构建后静态一致性验证/jar 校验失败（exit $verify_rc）；仅构建可加 --skip-verify" >&2
    exit "$verify_rc"
  fi
  echo "全部版本构建成功并通过构建后验证。"
else
  echo ">>> 已按 --skip-verify 跳过构建后静态一致性验证与 jar 校验"
  echo "全部版本构建成功。"
fi
exit 0
