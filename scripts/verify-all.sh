#!/usr/bin/env bash
# Stonecutter 单源码多版本自动化验证入口：串行（前台）运行跨版本静态校验、节点版 Gradle 测试/validator、GameTest 与 jar 校验。
# 所有 Gradle 任务均从仓库根以 :<版本>:<task> 调用；禁止后台/并发。
# 跨版本静态校验（--static）固定覆盖 1.19.2/1.20.1/1.21.1 三版本，不依赖 Gradle/JDK/c2mef。
# 用法：bash scripts/verify-all.sh [--static] [--gradle] [--gametests] [--jars] [--all] [--offline] [版本...]
set -euo pipefail

# 由脚本自身位置推导仓库根目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# Gradle daemon/launcher JDK（默认 JDK 21，可用环境变量 JAVA_HOME 覆盖）；
# 节点 toolchain（1.19.2/1.20.1=17，1.21.1=21）由 Gradle 自行选择。
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk}"

# 日志目录（可用环境变量覆盖）
LOG_DIR="${AURORIAN_VERIFY_LOG_DIR:-/tmp/aurorian-single-source-verify}"

# 1.20.1 的本地未跟踪依赖（被仓库根 .gitignore 的 versions/*/libs/ 规则忽略，不随仓库分发）
C2MEF_JAR_NAME="c2mef-0.2.0.jar"
C2MEF_DST="$ROOT/versions/1.20.1/libs/$C2MEF_JAR_NAME"
# 原 1.20.1 工作树中的同名 jar（仅作报错提示，不要求存在）
C2MEF_LOCAL_COPY_HINT="/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/$C2MEF_JAR_NAME"

usage() {
  cat <<'USAGE'
用法：bash scripts/verify-all.sh [--static] [--gradle] [--gametests] [--jars] [--all] [--offline] [版本...]

串行（前台阻塞）运行 TheAurorian Stonecutter 节点版跨版本验证。
不指定任何阶段选项时默认执行 --gradle（JUnit 测试 + validateResources），并在输出中明确提示。
阶段顺序固定：跨版本静态校验（阶段 0）-> Gradle 测试/validator（阶段 1）
             -> GameTest（阶段 2）-> jar 校验（阶段 3）；任一步失败即停止。

阶段选项（可组合）：
  --static      运行跨版本静态校验（阶段 0）：无参数执行 scripts/validate_cross_version.py
                （python3，仅标准库，只读）；固定覆盖 1.19.2/1.20.1/1.21.1 全部三版本，
                不受版本参数子集限制（版本参数只影响 gradle/gametests/jars）；不依赖 Gradle/JDK/c2mef；
                与 --offline 可共存（--offline 只作用于 Gradle）；退出码非 0 即停止后续阶段。
  --gradle      串行运行各版本节点 Gradle 测试与 validator（均在仓库根执行）：
                  1.19.2/1.20.1: ./gradlew :<版本>:test :<版本>:validateResources \
                                   --console=plain --no-parallel
                  1.21.1:        ./gradlew :1.21.1:test :1.21.1:validateResources \
                                   :1.21.1:validateRunestoneLayout :1.21.1:validateDungeonLayout \
                                   --console=plain --no-parallel
                 （validateRunestoneLayout 已挂到 test/check；validateDungeonLayout 未挂到 test/check，必须显式执行）
                 成功后解析 versions/<版本>/build/test-results/test/TEST-*.xml 统计
                 tests/failures/errors/skipped；failures/errors 非 0 即失败；基线 55/57/53 仅提示。
                 validator 日志中的 0 warning(s) 仅作提示，以 Gradle 任务退出码为准。
  --gametests   串行运行各版本 GameTest dedicated server：
                  在仓库根执行 ./gradlew :<版本>:runGameTestServer --console=plain --no-parallel
                 自动写入 ignored 的 eula.txt：
                   1.19.2/1.20.1: versions/<版本>/run/gametest/eula.txt
                   1.21.1:        versions/1.21.1/run/eula.txt
                   （1.21.1 实测 MDG 运行目录即 versions/1.21.1/run）
                 校验 exit 0 且日志含 'GAME TESTS COMPLETE' 与 'All 28 required tests passed'，
                 并拒绝 'You need to agree to the EULA' / 'required tests failed' / 'Game test server crashed'。
  --jars        用内联 python3 检查各版本 jar（不依赖旧 verify-content.py / allowlist）：
                 versions/<版本>/build/libs/theaurorian-<完整版本>.jar 存在、zip 完整、无重复条目、
                 无 .pyc/.pyo/__pycache__、元数据路径正确（mods.toml / neoforge.mods.toml）、
                 modId="theaurorian"、version 与完整版本号一致。
  --all         等价于 --static --gradle --gametests --jars。
  --offline     为每次 Gradle 调用追加 --offline（默认不加）；对 --static 无影响，可与 --static 共存。
  -h, --help    打印本帮助并退出。
  版本...       要验证的版本，可选：1.19.2 1.20.1 1.21.1；不指定时按 1.19.2 1.20.1 1.21.1 顺序全部执行；
                重复版本自动去重。版本参数只影响 --gradle/--gametests/--jars，
                跨版本静态校验（--static）始终固定覆盖三版本，不因与版本参数同现而报错。

环境变量：
  JAVA_HOME              Gradle daemon/launcher JDK（默认 /usr/lib/jvm/java-21-openjdk）；
                         节点 toolchain（17/21）由 Gradle 选择
  AURORIAN_VERIFY_LOG_DIR 日志目录（默认 /tmp/aurorian-single-source-verify）
  AURORIAN_C2MEF_JAR     1.20.1 本地依赖 c2mef-0.2.0.jar 的路径；执行 --gradle/--gametests 时
                         若设置则自动复制到 versions/1.20.1/libs/（该目录被 .gitignore 忽略）

输出文件（默认目录下）：
  static.log            --static 阶段完整输出（同时 tee 到终端）
  <版本>-gradle.log     --gradle 阶段完整输出（同时 tee 到终端）
  <版本>-gametest.log   --gametests 阶段完整输出（同时 tee 到终端）
  jars.log              --jars 阶段输出（同时 tee 到终端）

说明：
  - 所有 Gradle 调用串行前台执行（--no-parallel）；不要并行或后台运行。
  - --static 前置检查独立于 Gradle/JDK/c2mef：要求 versions/1.19.2、versions/1.20.1、versions/1.21.1
    的节点目录与 gradle.properties 均存在，且 scripts/validate_cross_version.py 存在（缺失直接 exit 1）。
  - 所有任务从仓库根执行，节点任务使用 :<版本>:<task>；没有旧版独立工程目录假设。
  - 1.20.1 缺失 versions/1.20.1/libs/c2mef-0.2.0.jar 时，在执行 Gradle 前报错退出；
    可从本机 /opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/c2mef-0.2.0.jar
    复制或从 Modrinth 获取，或用 AURORIAN_C2MEF_JAR 指定。
  - 退出码：0 全部通过；1 检查/测试失败；2 参数错误。

示例：
  bash scripts/verify-all.sh
  bash scripts/verify-all.sh --static
  bash scripts/verify-all.sh --static --offline
  bash scripts/verify-all.sh --static 1.20.1        # 静态仍覆盖三版本，版本参数只影响 gradle/gametests/jars
  bash scripts/verify-all.sh --gradle
  bash scripts/verify-all.sh --gradle --offline 1.20.1 1.21.1
  bash scripts/verify-all.sh --gametests
  bash scripts/verify-all.sh --jars
  bash scripts/verify-all.sh --all
USAGE
}

# 版本合法性检查
is_valid_version() {
  case "$1" in
    1.19.2|1.20.1|1.21.1) return 0 ;;
    *) return 1 ;;
  esac
}

# 版本 -> JUnit 测试数参考基线（仅提示，不用于失败判定）
test_baseline_for_version() {
  case "$1" in
    1.19.2) printf '%s' "55" ;;
    1.20.1) printf '%s' "57" ;;
    1.21.1) printf '%s' "53" ;;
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

# ---------- 参数解析 ----------
DO_STATIC=0
DO_GRADLE=0
DO_GAMETESTS=0
DO_JARS=0
OFFLINE=0
REQUESTED=()
for arg in "$@"; do
  case "$arg" in
    -h|--help)
      usage
      exit 0
      ;;
    --static)
      DO_STATIC=1
      ;;
    --gradle)
      DO_GRADLE=1
      ;;
    --gametests)
      DO_GAMETESTS=1
      ;;
    --jars)
      DO_JARS=1
      ;;
    --all)
      DO_STATIC=1
      DO_GRADLE=1
      DO_GAMETESTS=1
      DO_JARS=1
      ;;
    --offline)
      OFFLINE=1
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

# 无阶段选项时默认执行 --gradle（明确提示，避免静默什么都不做）
DEFAULTED_GRADLE=0
if [ "$DO_STATIC" -eq 0 ] && [ "$DO_GRADLE" -eq 0 ] && [ "$DO_GAMETESTS" -eq 0 ] && [ "$DO_JARS" -eq 0 ]; then
  DO_GRADLE=1
  DEFAULTED_GRADLE=1
fi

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

if [ "$DEFAULTED_GRADLE" -eq 1 ]; then
  echo "提示：未指定阶段选项，默认执行 --gradle（JUnit 测试 + validateResources）。"
  echo "      如需全部阶段请用 --all，仅跨版本静态校验用 --static，仅 GameTest 用 --gametests，仅 jar 校验用 --jars，详见 --help。"
fi

# 跨版本静态校验固定覆盖三版本：用户传了版本子集时明确提示版本参数只影响 gradle/gametests/jars
STATIC_VERSION_SUBSET=0
if [ "${#REQUESTED[@]}" -gt 0 ]; then
  has_119=0
  has_120=0
  has_121=0
  for ver in "${VERSIONS[@]}"; do
    case "$ver" in
      1.19.2) has_119=1 ;;
      1.20.1) has_120=1 ;;
      1.21.1) has_121=1 ;;
    esac
  done
  if [ "${#VERSIONS[@]}" -lt 3 ] || [ "$has_119" -eq 0 ] || [ "$has_120" -eq 0 ] || [ "$has_121" -eq 0 ]; then
    STATIC_VERSION_SUBSET=1
  fi
fi
if [ "$DO_STATIC" -eq 1 ] && [ "$STATIC_VERSION_SUBSET" -eq 1 ]; then
  echo "提示：已指定版本子集（${VERSIONS[*]}），但跨版本静态校验固定覆盖 1.19.2/1.20.1/1.21.1 全部三版本。"
  echo "      版本参数只影响 gradle/gametests/jars；跨版本静态校验与版本参数同现不视为错误。"
fi

# ---------- 前置检查 ----------
for ver in "${VERSIONS[@]}"; do
  if [ ! -d "$ROOT/versions/$ver" ]; then
    echo "错误：$ver 的节点目录不存在：$ROOT/versions/$ver" >&2
    exit 1
  fi
  if [ ! -f "$ROOT/versions/$ver/gradle.properties" ]; then
    echo "错误：$ver 缺少节点 gradle.properties：$ROOT/versions/$ver/gradle.properties" >&2
    exit 1
  fi
done

# 静态阶段前置检查：独立于 Gradle/JDK/c2mef，固定要求三版本节点齐全且校验脚本存在
if [ "$DO_STATIC" -eq 1 ]; then
  for ver in 1.19.2 1.20.1 1.21.1; do
    if [ ! -d "$ROOT/versions/$ver" ]; then
      echo "错误：跨版本静态校验需要 $ver 的节点目录：$ROOT/versions/$ver" >&2
      exit 1
    fi
    if [ ! -f "$ROOT/versions/$ver/gradle.properties" ]; then
      echo "错误：跨版本静态校验需要 $ver 的节点 gradle.properties：$ROOT/versions/$ver/gradle.properties" >&2
      exit 1
    fi
  done
  if [ ! -f "$ROOT/scripts/validate_cross_version.py" ]; then
    echo "错误：缺少跨版本静态校验脚本：$ROOT/scripts/validate_cross_version.py" >&2
    exit 1
  fi
fi

if [ "$DO_GRADLE" -eq 1 ] || [ "$DO_GAMETESTS" -eq 1 ]; then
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

  # 1.20.1 的 flatDir 本地依赖不随仓库分发：可选从环境变量复制，随后必须存在
  for ver in "${VERSIONS[@]}"; do
    if [ "$ver" != "1.20.1" ]; then
      continue
    fi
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
    2) 通过环境变量指定本地 jar（脚本执行 Gradle 前自动复制到 versions/1.20.1/libs/）：
       AURORIAN_C2MEF_JAR=/path/to/$C2MEF_JAR_NAME bash scripts/verify-all.sh --gradle 1.20.1
    3) 从 Modrinth 获取 c2mef 0.2.0（$C2MEF_JAR_NAME），放到 versions/1.20.1/libs/ 下。
C2MEF_EOF
      exit 1
    fi
  done
fi

if ! mkdir -p "$LOG_DIR"; then
  echo "错误：无法创建日志目录：$LOG_DIR" >&2
  exit 1
fi

GRADLE_COMMON_ARGS=(--console=plain --no-parallel)
if [ "$OFFLINE" -eq 1 ]; then
  GRADLE_COMMON_ARGS+=(--offline)
fi

# ---------- 0. 跨版本静态校验（python3，仅标准库，只读；固定覆盖三版本） ----------
if [ "$DO_STATIC" -eq 1 ]; then
  log="$LOG_DIR/static.log"
  echo "================================================================================"
  echo ">>> 阶段 0：跨版本静态校验 — 1.19.2 1.20.1 1.21.1（固定覆盖三版本）"
  echo "    目录：$ROOT"
  echo "    脚本：$ROOT/scripts/validate_cross_version.py"
  echo "    命令：PYTHONDONTWRITEBYTECODE=1 python3 scripts/validate_cross_version.py"
  echo "    日志：$log"
  echo "================================================================================"
  start_ts=$(date +%s)
  set +e
  ( cd "$ROOT" && PYTHONDONTWRITEBYTECODE=1 python3 "$ROOT/scripts/validate_cross_version.py" ) 2>&1 | tee "$log"
  static_rc=${PIPESTATUS[0]}
  set -e
  end_ts=$(date +%s)
  duration=$((end_ts - start_ts))
  if [ "$static_rc" -ne 0 ]; then
    echo "错误：跨版本静态校验失败（exit $static_rc，耗时 ${duration}s），详见：$log" >&2
    exit "$static_rc"
  fi
  echo ">>> 跨版本静态校验通过，耗时 ${duration}s"
fi

# ---------- 1. Gradle 测试 + validator（串行前台） ----------
if [ "$DO_GRADLE" -eq 1 ]; then
  for ver in "${VERSIONS[@]}"; do
    log="$LOG_DIR/$ver-gradle.log"
    if [ "$ver" = "1.21.1" ]; then
      TASKS=(":1.21.1:test" ":1.21.1:validateResources" ":1.21.1:validateRunestoneLayout" ":1.21.1:validateDungeonLayout")
    else
      TASKS=(":$ver:test" ":$ver:validateResources")
    fi
    GRADLE_ARGS=("${TASKS[@]}" "${GRADLE_COMMON_ARGS[@]}")

    echo "================================================================================"
    echo ">>> 阶段 1：Gradle 测试与 validator — $ver"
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
      echo "错误：$ver Gradle 测试/validator 失败（exit $gradle_rc，耗时 ${duration}s），详见：$log" >&2
      exit "$gradle_rc"
    fi
    echo ">>> $ver Gradle 测试/validator 完成，耗时 ${duration}s"

    # 解析 versions/<ver>/build/test-results/test/TEST-*.xml 并打印摘要
    test_summary="$(PYTHONDONTWRITEBYTECODE=1 python3 - "$ROOT/versions/$ver" <<'PY'
import glob
import sys
import xml.etree.ElementTree as ET

base = sys.argv[1]
files = sorted(glob.glob(base + "/build/test-results/test/TEST-*.xml"))
tests = failures = errors = skipped = 0
parse_errors = 0
for path in files:
    try:
        root = ET.parse(path).getroot()
    except Exception:
        parse_errors += 1
        continue
    tests += int(root.attrib.get("tests", 0) or 0)
    failures += int(root.attrib.get("failures", 0) or 0)
    errors += int(root.attrib.get("errors", 0) or 0)
    skipped += int(root.attrib.get("skipped", 0) or 0)
print(f"files={len(files)} tests={tests} failures={failures} errors={errors} skipped={skipped} parse_errors={parse_errors}")
PY
)"
    echo "    测试结果 XML：$test_summary"
    xml_files="$(sed -n 's/^files=\([0-9]*\).*/\1/p' <<<"$test_summary")"
    tests_n="$(sed -n 's/.* tests=\([0-9]*\).*/\1/p' <<<"$test_summary")"
    failures_n="$(sed -n 's/.* failures=\([0-9]*\).*/\1/p' <<<"$test_summary")"
    errors_n="$(sed -n 's/.* errors=\([0-9]*\).*/\1/p' <<<"$test_summary")"
    parse_errors_n="$(sed -n 's/.* parse_errors=\([0-9]*\).*/\1/p' <<<"$test_summary")"
    baseline="$(test_baseline_for_version "$ver")"
    if [ "${parse_errors_n:-0}" -ne 0 ]; then
      echo "错误：$ver 测试结果 XML 解析失败 parse_errors=$parse_errors_n，详见：$log" >&2
      exit 1
    fi
    if [ "${xml_files:-0}" -eq 0 ]; then
      echo "    警告：未找到 versions/$ver/build/test-results/test/TEST-*.xml；Gradle 退出码为 0，仅打印提示" >&2
    else
      if [ "${failures_n:-0}" -ne 0 ] || [ "${errors_n:-0}" -ne 0 ]; then
        echo "错误：$ver 测试结果 XML 报告 failures=$failures_n errors=$errors_n，详见：$log" >&2
        exit 1
      fi
      if [ "${tests_n:-0}" -eq "$baseline" ]; then
        echo "    基线：tests=$baseline（匹配）"
      else
        echo "    提示：tests=${tests_n:-0}，参考基线=$baseline（仅提示，不作为失败条件）"
      fi
    fi

    # validator 日志仅作提示，不强制；以 Gradle 任务退出码为主
    if grep -qE '0 warning\(s\)' "$log"; then
      echo "    validator 日志：检测到 0 warning(s)（仅提示，以 Gradle 任务退出码为准）"
    else
      echo "    提示：日志未匹配到 0 warning(s)（仅提示，以 Gradle 任务退出码为准）"
    fi
  done
fi

# ---------- 2. GameTest（串行前台） ----------
ensure_eula() {
  local ver="$1" eula
  case "$ver" in
    1.21.1) eula="$ROOT/versions/1.21.1/run/eula.txt" ;;
    *) eula="$ROOT/versions/$ver/run/gametest/eula.txt" ;;
  esac
  mkdir -p "$(dirname "$eula")"
  if [ -f "$eula" ] && grep -qiE '^[[:space:]]*eula[[:space:]]*=[[:space:]]*true' "$eula"; then
    echo "    eula：$eula（已存在 eula=true）"
  else
    printf 'eula=true\n' > "$eula"
    echo "    提示：已写入 $eula（eula=true；该目录被 .gitignore 忽略）"
  fi
}

if [ "$DO_GAMETESTS" -eq 1 ]; then
  for ver in "${VERSIONS[@]}"; do
    log="$LOG_DIR/$ver-gametest.log"
    GRADLE_ARGS=(":$ver:runGameTestServer" "${GRADLE_COMMON_ARGS[@]}")

    echo "================================================================================"
    echo ">>> 阶段 2：GameTest — $ver"
    echo "    目录：$ROOT"
    echo "    JAVA_HOME：$JAVA_HOME"
    echo "    命令：JAVA_HOME=\"$JAVA_HOME\" ./gradlew ${GRADLE_ARGS[*]}"
    echo "    日志：$log"
    echo "================================================================================"
    ensure_eula "$ver"
    start_ts=$(date +%s)
    set +e
    ( cd "$ROOT" && JAVA_HOME="$JAVA_HOME" ./gradlew "${GRADLE_ARGS[@]}" ) 2>&1 | tee "$log"
    gradle_rc=${PIPESTATUS[0]}
    set -e
    end_ts=$(date +%s)
    duration=$((end_ts - start_ts))
    if [ "$gradle_rc" -ne 0 ]; then
      echo "错误：$ver GameTest 失败（exit $gradle_rc，耗时 ${duration}s），详见：$log" >&2
      exit "$gradle_rc"
    fi

    gametest_ok=1
    if grep -Fq 'You need to agree to the EULA' "$log"; then
      echo "错误：$ver GameTest 日志显示 eula 未被接受（节点目录：versions/$ver）；exit 0 不代表测试通过，详见：$log" >&2
      gametest_ok=0
    fi
    if ! grep -Fq 'GAME TESTS COMPLETE' "$log"; then
      echo "错误：$ver GameTest 日志缺少 'GAME TESTS COMPLETE'，详见：$log" >&2
      gametest_ok=0
    fi
    if ! grep -Fq 'All 28 required tests passed' "$log"; then
      echo "错误：$ver GameTest 日志缺少 'All 28 required tests passed'，详见：$log" >&2
      gametest_ok=0
    fi
    if grep -Eq 'required tests failed|Game test server crashed' "$log"; then
      echo "错误：$ver GameTest 日志显示测试失败/崩溃，详见：$log" >&2
      gametest_ok=0
    fi
    if [ "$gametest_ok" -ne 1 ]; then
      exit 1
    fi
    echo ">>> $ver GameTest 通过（28/28），耗时 ${duration}s"
    grep -E 'GAME TESTS COMPLETE|All 28 required tests passed' "$log" | tail -n 4 | sed 's/^/    日志：/'
  done
fi

# ---------- 3. jar 校验（内联 python3，不依赖旧 verify-content.py） ----------
if [ "$DO_JARS" -eq 1 ]; then
  log="$LOG_DIR/jars.log"
  echo "================================================================================"
  echo ">>> 阶段 3：jar 校验"
  echo "    目录：$ROOT"
  echo "    版本：${VERSIONS[*]}"
  echo "    日志：$log"
  echo "================================================================================"
  set +e
  PYTHONDONTWRITEBYTECODE=1 python3 - "$ROOT" "${VERSIONS[@]}" 2>&1 <<'PY' | tee "$log"
import re
import sys
import zipfile
from pathlib import Path

root = Path(sys.argv[1])
versions = sys.argv[2:]


def read_props(path):
    props = {}
    if not path.is_file():
        return props
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        props[key.strip()] = value.strip()
    return props


root_props = read_props(root / "gradle.properties")
errors = []
summary = []

for ver in versions:
    node_props = read_props(root / "versions" / ver / "gradle.properties")
    mc_version = node_props.get("minecraft_version") or root_props.get("minecraft_version", "")
    mod_version = node_props.get("mod_version") or root_props.get("mod_version", "")
    mod_id = node_props.get("mod_id") or root_props.get("mod_id", "theaurorian")
    mod_loader = node_props.get("mod_loader", "")
    full_version = f"{mc_version}-{mod_version}"
    jar_path = root / "versions" / ver / "build" / "libs" / f"theaurorian-{full_version}.jar"
    meta_path = "META-INF/neoforge.mods.toml" if (ver == "1.21.1" or mod_loader == "neoforge") else "META-INF/mods.toml"

    ver_errors = []
    if not mc_version or not mod_version:
        ver_errors.append(f"无法推导完整版本号（minecraft_version={mc_version!r}, mod_version={mod_version!r}）")
    if not jar_path.is_file():
        ver_errors.append(f"jar 不存在：{jar_path}")
    else:
        entries = []
        try:
            with zipfile.ZipFile(jar_path) as zf:
                bad = zf.testzip()
                if bad is not None:
                    ver_errors.append(f"zip 完整性失败，首个坏条目：{bad}")
                entries = zf.namelist()
                names_set = set(entries)
                if len(entries) != len(names_set):
                    dups = sorted({n for n in entries if entries.count(n) > 1})
                    ver_errors.append(f"存在重复条目 {len(dups)} 个：{dups[:10]}")
                pyc_entries = [
                    n for n in entries
                    if n.endswith((".pyc", ".pyo")) or "__pycache__" in n.split("/")
                ]
                if pyc_entries:
                    ver_errors.append(f"存在 Python 缓存条目 {len(pyc_entries)} 个：{pyc_entries[:10]}")
                if meta_path not in names_set:
                    ver_errors.append(f"缺少元数据：{meta_path}")
                else:
                    text = zf.read(meta_path).decode("utf-8")
                    mod_ids = re.findall(r'^\s*modId\s*=\s*"([^"]*)"', text, re.M)
                    if mod_id not in mod_ids:
                        ver_errors.append(f"{meta_path} 中未找到 modId=\"{mod_id}\"（实际：{mod_ids}）")
                    meta_versions = re.findall(r'^\s*version\s*=\s*"([^"]*)"', text, re.M)
                    if full_version not in meta_versions:
                        ver_errors.append(f"{meta_path} 中 version 与期望 {full_version} 不一致（实际：{meta_versions}）")
        except zipfile.BadZipFile as exc:
            ver_errors.append(f"不是有效 zip：{exc}")

    if ver_errors:
        for msg in ver_errors:
            errors.append(f"[{ver}] {msg}")
            print(f"[{ver}] FAIL: {msg}", file=sys.stderr)
    else:
        line = (
            f"[{ver}] OK: {jar_path}  [{full_version}]  entries={len(entries)}  "
            f"dups=0  pyc=0  metadata={meta_path} modId={mod_id} version={full_version}"
        )
        summary.append(line)
        print(line)

if errors:
    print(f"jar 校验失败：{len(errors)} 项错误", file=sys.stderr)
    sys.exit(1)
print(f"jar 校验通过：{len(summary)} 个版本")
PY
  jars_rc=${PIPESTATUS[0]}
  set -e
  if [ "$jars_rc" -ne 0 ]; then
    echo "错误：jar 校验失败（exit $jars_rc），详见：$log" >&2
    exit "$jars_rc"
  fi
  echo ">>> jar 校验完成"
fi

# ---------- 汇总 ----------
echo
echo "============================== 验证汇总 =============================="
echo "版本：${VERSIONS[*]}"
stages=""
if [ "$DO_STATIC" -eq 1 ]; then
  stages+=" 跨版本静态校验"
fi
if [ "$DO_GRADLE" -eq 1 ]; then
  stages+=" + Gradle 测试/validator"
fi
if [ "$DO_GAMETESTS" -eq 1 ]; then
  stages+=" + GameTest"
fi
if [ "$DO_JARS" -eq 1 ]; then
  stages+=" + jar 校验"
fi
echo "阶段：${stages# }"
if [ "$DO_STATIC" -eq 1 ]; then
  echo "静态校验版本：1.19.2 1.20.1 1.21.1（跨版本静态校验覆盖三版本（固定），不受版本参数子集限制）"
fi
echo "日志目录：$LOG_DIR"
echo "全部验证通过。"
exit 0
