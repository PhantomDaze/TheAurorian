#!/usr/bin/env bash
# 单分支多版本自动化验证入口：静态内容一致性检查 +（可选）JUnit/validator/GameTest/jar 校验。
# 所有 Gradle 调用串行、前台执行，禁止并发（三版本共享 ~/.gradle）。
# 用法：bash scripts/verify-all.sh [--gradle] [--gametests] [--jars] [--all] [--offline] [版本...]
set -euo pipefail

# 各版本默认使用的 JAVA_HOME（可用环境变量覆盖）
JAVA_HOME_1192="${JAVA_HOME_1192:-/usr/lib/jvm/zulu-17}"
JAVA_HOME_1201="${JAVA_HOME_1201:-/usr/lib/jvm/zulu-17}"
JAVA_HOME_1211="${JAVA_HOME_1211:-/usr/lib/jvm/java-21-openjdk}"

# 日志与报告目录（可用环境变量覆盖）
LOG_DIR="${AURORIAN_VERIFY_LOG_DIR:-/tmp/aurorian-multiversion-verify}"
# 1.20.1 的本地未跟踪依赖（被 versions/1.20.1/.gitignore 的 /libs/ 规则忽略，不随仓库分发）
C2MEF_JAR_NAME="c2mef-0.2.0.jar"
# 原 1.20.1 工作树中的同名 jar（仅作报错提示，不要求存在）
C2MEF_LOCAL_COPY_HINT="/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/$C2MEF_JAR_NAME"

# 由脚本自身位置推导 worktree 根目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

usage() {
  cat <<'USAGE'
用法：bash scripts/verify-all.sh [--gradle] [--gametests] [--jars] [--all] [--offline] [版本...]

串行（前台阻塞）运行 TheAurorian 跨版本验证。默认只执行静态内容一致性检查
（scripts/verify-content.py，不调用 Gradle、不需要 JDK）；指定阶段选项则按
静态 -> Gradle 测试 -> GameTest -> jar 校验 的顺序串行执行，任一步失败即停止。

阶段选项（可组合）：
  --gradle      串行运行各版本 Gradle 测试与 validator：
                  1.19.2/1.20.1: sh ./gradlew test validateResources --console=plain
                  1.21.1:        sh ./gradlew test validateResources \
                                   validateRunestoneLayout validateDungeonLayout --console=plain
                 （validateDungeonLayout 未挂到 test/check，必须显式执行）
  --gametests   串行运行各版本 GameTest dedicated server：sh ./gradlew runGameTestServer --console=plain
                 自动写入 ignored 的 eula.txt（1.19.2/1.20.1: run/gametest/eula.txt；1.21.1: run/eula.txt），
                 并校验退出码与日志中的 22 GAME TESTS COMPLETE / All 22 required tests passed。
  --jars        静态阶段附带 jar 产物校验（verify-content.py --jars）：三树 build/libs jar 存在、
                 mod_version 与 jar 文件名/mod 元数据版本一致、无重复条目、无 .pyc。
  --all         等价于 --gradle --gametests --jars（静态 + Gradle 测试 + GameTest + jar）。
  --offline     为每次 Gradle 调用追加 --offline（默认不加；1.19.2 首次构建可能需要联网）。
  -h, --help    打印本帮助并退出。
  版本...       要验证的版本，可选：1.19.2 1.20.1 1.21.1；不指定时按 1.19.2 1.20.1 1.21.1 顺序全部执行。

环境变量：
  JAVA_HOME_1192         1.19.2 使用的 JDK（默认 /usr/lib/jvm/zulu-17）
  JAVA_HOME_1201         1.20.1 使用的 JDK（默认 /usr/lib/jvm/zulu-17）
  JAVA_HOME_1211         1.21.1 使用的 JDK（默认 /usr/lib/jvm/java-21-openjdk）
  AURORIAN_VERIFY_LOG_DIR 日志与报告目录（默认 /tmp/aurorian-multiversion-verify）
  AURORIAN_C2MEF_JAR     1.20.1 本地依赖 c2mef-0.2.0.jar 的路径；执行 --gradle/--gametests 时
                         若设置则自动复制到 versions/1.20.1/libs/（该目录被 .gitignore 忽略）

输出文件（默认目录下）：
  report.json / report.md            verify-content.py 报告
  <版本>-gradle.log                  --gradle 阶段完整输出
  <版本>-gametest.log                --gametests 阶段完整输出（同时输出到终端）

说明：
  - 所有 Gradle 调用串行前台执行；三版本共享 ~/.gradle，禁止并行或后台运行。
  - 1.19.2 的 gradlew 无执行位，脚本统一用 sh ./gradlew；本脚本不会修改 gradlew 权限。
  - 1.20.1 缺失 versions/1.20.1/libs/c2mef-0.2.0.jar 时，在执行 Gradle 前报错退出。
  - 三个版本 org.gradle.daemon=false；1.21.1 的 test 可能命中 build cache，
    测试结果 XML 为 Gradle 正常产物，脚本打印其 tests/failures/errors 统计并给出基线提示。
  - GameTest 工作目录：1.19.2/1.20.1 为 versions/<ver>/run/gametest；1.21.1 为根 run/。
    脚本自动创建对应目录并写入 eula=true；这些目录均被 .gitignore 忽略。
  - GameTestServer 不监听服务端口；仍要求串行执行以避免共享状态/世界目录冲突。
  - 退出码：0 全部通过；1 检查/测试失败；2 参数错误。

示例：
  bash scripts/verify-all.sh
  bash scripts/verify-all.sh --jars
  bash scripts/verify-all.sh --gradle
  bash scripts/verify-all.sh --gradle --offline 1.20.1 1.21.1
  bash scripts/verify-all.sh --gametests
  bash scripts/verify-all.sh --all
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

# 版本 -> JUnit 测试数参考基线（仅提示，不用于失败判定）
test_baseline_for_version() {
  case "$1" in
    1.19.2) printf '%s' "38" ;;
    1.20.1) printf '%s' "40" ;;
    1.21.1) printf '%s' "36" ;;
  esac
}

# ---------- 参数解析 ----------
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
      REQUESTED+=("$arg")
      ;;
  esac
done

# 无参数 = 全部版本，默认顺序 1.19.2 1.20.1 1.21.1；重复版本去重
VERSIONS=()
if [ "${#REQUESTED[@]}" -eq 0 ]; then
  VERSIONS=(1.19.2 1.20.1 1.21.1)
else
  for ver in "${REQUESTED[@]}"; do
    if ! dir_for_version "$ver" >/dev/null; then
      echo "错误：未知版本：$ver" >&2
      usage >&2
      exit 2
    fi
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

# ---------- 静态验证工具检查 ----------
if [ ! -f "$ROOT/scripts/verify-content.py" ]; then
  echo "错误：缺少 scripts/verify-content.py" >&2
  exit 1
fi
if [ ! -f "$ROOT/scripts/verify-allowlist.json" ]; then
  echo "错误：缺少 scripts/verify-allowlist.json" >&2
  exit 1
fi
for ver in "${VERSIONS[@]}"; do
  dir="$(dir_for_version "$ver")"
  if [ ! -d "$dir" ]; then
    echo "错误：$ver 的版本目录不存在：$dir" >&2
    exit 1
  fi
done

# ---------- Gradle / GameTest 前置检查 ----------
if [ "$DO_GRADLE" -eq 1 ] || [ "$DO_GAMETESTS" -eq 1 ]; then
  for ver in "${VERSIONS[@]}"; do
    dir="$(dir_for_version "$ver")"
    jh="$(java_home_for_version "$ver")"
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
        if [ "$AURORIAN_C2MEF_JAR" -ef "$c2mef_dst" ] 2>/dev/null; then
          echo "提示：AURORIAN_C2MEF_JAR 与 $c2mef_dst 为同一文件，无需复制"
        elif ! { mkdir -p "$dir/libs" && cp -f "$AURORIAN_C2MEF_JAR" "$c2mef_dst"; }; then
          echo "错误：无法把 AURORIAN_C2MEF_JAR 复制到 $c2mef_dst" >&2
          exit 1
        else
          echo "提示：已从 AURORIAN_C2MEF_JAR 复制 1.20.1 本地依赖到 $c2mef_dst"
        fi
      fi
      if [ ! -f "$c2mef_dst" ]; then
        cat >&2 <<EOF
错误：1.20.1 缺少本地依赖：$c2mef_dst
  该文件被 versions/1.20.1/.gitignore 的 /libs/ 规则忽略，属于本地未跟踪依赖，不随仓库分发。
  build.gradle 通过 flatDir { dirs 'libs' } 引用 $C2MEF_JAR_NAME；缺失时 fg.deobf 依赖解析会失败。
  请任选一种方式提供（文件不会入库）：
    1) 从本机原 1.20.1 工作树复制：
       mkdir -p versions/1.20.1/libs && cp "$C2MEF_LOCAL_COPY_HINT" versions/1.20.1/libs/
    2) 通过环境变量指定本地 jar（脚本执行 Gradle 前自动复制到 versions/1.20.1/libs/）：
       AURORIAN_C2MEF_JAR=/path/to/$C2MEF_JAR_NAME bash scripts/verify-all.sh --gradle 1.20.1
    3) 从 Modrinth 获取 c2mef 0.2.0（$C2MEF_JAR_NAME），放到 versions/1.20.1/libs/ 下。
EOF
        exit 1
      fi
    fi
  done
fi

if ! mkdir -p "$LOG_DIR"; then
  echo "错误：无法创建日志目录：$LOG_DIR" >&2
  exit 1
fi

# ---------- 1. 静态验证 ----------
echo "================================================================================"
echo ">>> 阶段 1：静态内容一致性验证"
echo "    目录：$ROOT"
echo "    版本：${VERSIONS[*]}"
echo "    报告目录：$LOG_DIR"
echo "================================================================================"
VERIFY_ARGS=(--report-dir "$LOG_DIR" --versions "${VERSIONS[@]}")
if [ "$DO_JARS" -eq 1 ]; then
  VERIFY_ARGS+=(--jars)
fi
set +e
PYTHONDONTWRITEBYTECODE=1 python3 "$ROOT/scripts/verify-content.py" "${VERIFY_ARGS[@]}"
static_rc=$?
set -e
if [ "$static_rc" -ne 0 ]; then
  echo "错误：静态内容一致性验证失败（exit $static_rc），日志/报告目录：$LOG_DIR" >&2
  exit "$static_rc"
fi
echo ">>> 静态验证通过"

# ---------- 2. Gradle 测试 + validator（串行前台） ----------
if [ "$DO_GRADLE" -eq 1 ]; then
  for ver in "${VERSIONS[@]}"; do
    dir="$(dir_for_version "$ver")"
    jh="$(java_home_for_version "$ver")"
    log="$LOG_DIR/$ver-gradle.log"
    if [ "$ver" = "1.21.1" ]; then
      TASKS=(test validateResources validateRunestoneLayout validateDungeonLayout)
    else
      TASKS=(test validateResources)
    fi
    GRADLE_ARGS=("${TASKS[@]}" --console=plain)
    if [ "$OFFLINE" -eq 1 ]; then
      GRADLE_ARGS+=(--offline)
    fi

    echo "================================================================================"
    echo ">>> 阶段 2：Gradle 测试与 validator — $ver"
    echo "    目录：$dir"
    echo "    JAVA_HOME：$jh"
    echo "    命令：sh ./gradlew ${GRADLE_ARGS[*]}"
    echo "    日志：$log"
    echo "================================================================================"
    start_ts=$(date +%s)
    set +e
    ( cd "$dir" && JAVA_HOME="$jh" PATH="$jh/bin:$PATH" sh ./gradlew "${GRADLE_ARGS[@]}" ) 2>&1 | tee "$log"
    gradle_rc=${PIPESTATUS[0]}
    set -e
    end_ts=$(date +%s)
    duration=$((end_ts - start_ts))
    if [ "$gradle_rc" -ne 0 ]; then
      echo "错误：$ver Gradle 测试/validator 失败（exit $gradle_rc，耗时 ${duration}s），详见：$log" >&2
      exit "$gradle_rc"
    fi
    echo ">>> $ver Gradle 测试/validator 完成，耗时 ${duration}s"

    # 解析 build/test-results/test/*.xml 并打印摘要（XML 不存在时仅提示，不改变退出码）
    test_summary="$(python3 - "$dir" <<'PY'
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
    baseline="$(test_baseline_for_version "$ver")"
    if [ "${xml_files:-0}" -eq 0 ]; then
      echo "    警告：未找到 build/test-results/test/TEST-*.xml；Gradle 退出码为 0，仅打印提示" >&2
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
  done
fi

# ---------- 3. GameTest（串行前台） ----------
ensure_eula() {
  local ver="$1" dir="$2" eula
  case "$ver" in
    1.21.1) eula="$dir/run/eula.txt" ;;
    *) eula="$dir/run/gametest/eula.txt" ;;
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
    dir="$(dir_for_version "$ver")"
    jh="$(java_home_for_version "$ver")"
    log="$LOG_DIR/$ver-gametest.log"
    GRADLE_ARGS=(runGameTestServer --console=plain)
    if [ "$OFFLINE" -eq 1 ]; then
      GRADLE_ARGS+=(--offline)
    fi

    echo "================================================================================"
    echo ">>> 阶段 3：GameTest — $ver"
    echo "    目录：$dir"
    echo "    JAVA_HOME：$jh"
    echo "    命令：sh ./gradlew ${GRADLE_ARGS[*]}"
    echo "    日志：$log"
    echo "================================================================================"
    ensure_eula "$ver" "$dir"
    start_ts=$(date +%s)
    set +e
    ( cd "$dir" && JAVA_HOME="$jh" PATH="$jh/bin:$PATH" sh ./gradlew "${GRADLE_ARGS[@]}" ) 2>&1 | tee "$log"
    gradle_rc=${PIPESTATUS[0]}
    set -e
    end_ts=$(date +%s)
    duration=$((end_ts - start_ts))
    if [ "$gradle_rc" -ne 0 ]; then
      echo "错误：$ver GameTest 失败（exit $gradle_rc，耗时 ${duration}s），详见：$log" >&2
      exit "$gradle_rc"
    fi

    gametest_ok=1
    if grep -q 'You need to agree to the EULA' "$log"; then
      echo "错误：$ver GameTest 日志显示 eula 未被接受（目录：$dir）；exit 0 不代表测试通过，详见：$log" >&2
      gametest_ok=0
    fi
    if ! grep -Eq 'GAME TESTS COMPLETE' "$log"; then
      echo "错误：$ver GameTest 日志缺少 'GAME TESTS COMPLETE'，详见：$log" >&2
      gametest_ok=0
    fi
    if ! grep -Eq 'All 22 required tests passed' "$log"; then
      echo "错误：$ver GameTest 日志缺少 'All 22 required tests passed'，详见：$log" >&2
      gametest_ok=0
    fi
    if grep -Eq 'required tests failed|Game test server crashed' "$log"; then
      echo "错误：$ver GameTest 日志显示测试失败/崩溃，详见：$log" >&2
      gametest_ok=0
    fi
    if [ "$gametest_ok" -ne 1 ]; then
      exit 1
    fi
    echo ">>> $ver GameTest 通过（22/22），耗时 ${duration}s"
    grep -E 'GAME TESTS COMPLETE|All 22 required tests passed' "$log" | tail -n 4 | sed 's/^/    日志：/'
  done
fi

# ---------- 汇总 ----------
echo
echo "============================== 验证汇总 =============================="
echo "版本：${VERSIONS[*]}"
echo "阶段：静态验证$( [ "$DO_GRADLE" -eq 1 ] && printf ' + Gradle 测试/validator' )$( [ "$DO_GAMETESTS" -eq 1 ] && printf ' + GameTest' )$( [ "$DO_JARS" -eq 1 ] && printf ' + jar 校验' )"
echo "日志/报告目录：$LOG_DIR"
echo "全部验证通过。"
exit 0
