# Stonecutter 单源码多版本布局与命令（阶段 2）

本分支（`single-source`）用 Stonecutter 0.6.2 把 1.19.2 Forge / 1.20.1 Forge / 1.21.1 NeoForge 收敛到同一套根 `src/`。阶段 2 已完成业务源码、资源/生成资源、节点脚本的迁移，并重写了根入口脚本。本文记录阶段 2 的目录布局、构建/验证命令与注意事项；实测结果见文末“验证结果”小节（待主会话补录）。

旧 `multi-version` 布局（根 1.21.1 + `versions/1.19.2`、`versions/1.20.1` 完整独立工程快照）仅作为历史参考保留在 `multi-version` 分支与 `/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-multiversion` 工作树。

## 目录结构

```text
settings.gradle.kts                 Stonecutter 节点注册（1.19.2 / 1.20.1 / 1.21.1）
stonecutter.gradle.kts              控制器（默认 active 节点 1.21.1，注册 chiseledBuild）
build.gradle                        中央 Groovy 构建脚本（按 mod_loader 应用 FG6 或 MDG）
gradle.properties                   共享 Gradle/模组属性（mod_version=1.0.8-fix1 等）
gradle/wrapper/                     Gradle 8.14.3 wrapper（仓库根 gradlew）
versions/<node>/gradle.properties   节点属性（loader、MC/loader 版本、Java、mapping、mod_version）
versions/<node>/src/main/java/      节点本地 Java 源码（单版本独有/无共享价值的类；不写 //? 条件）
versions/<node>/src/main/resources/ 节点本地资源（pack.mcmeta、theaurorian.mixins.json、AT 等）
versions/<node>/src/generated/resources/  节点本地生成资源（数据生成产物）
versions/<node>/scripts/            节点本地验证/结构脚本（见下）
versions/<node>/build/libs/         节点构建产物（被 .gitignore 忽略）
src/main/java/                      单源码共享 Java 源码并集（270 个文件，共享 + Stonecutter 条件分支）
src/test/java/                      单源码共享测试（7 个文件：5 个共享 + 2 个差异文件）
src/main/templates/META-INF/        mods.toml / neoforge.mods.toml 模板（Gradle expand）
scripts/build-all.sh                根构建入口（唯一构建脚本）
scripts/verify-all.sh               根验证入口（唯一验证脚本）
scripts/validate_cross_version.py   跨版本静态资源门禁（由 verify-all.sh --static 调用）
scripts/cross_version_allowlist.json 跨版本静态资源差异白名单（仅允许显式登记差异）
```

### 关键说明

- **单源码 Java（源码复用重构后，详见 `docs/source-reuse.md`）**：`src/main/java/` 共 **251** 个 Java 文件：40 个纯共享（无 `//?`）、208 个共享实现 + 局部条件、3 个两版本存在性守卫（已无三版本整文件复制）。单版本独有/无共享价值的 **20** 个类位于节点本地 `versions/<node>/src/main/java/`（1.20.1 的 11 个实体 Model，1.21.1 的 9 个网络/能力/树/结构辅助类）。共享适配 helper：`Util/ResourceUtil`。整体指标：仓库维护代码行 39,579→20,788（-47.5%），复用因子 1.196→2.364。
- **单源码测试**：`src/test/java/` 共 **11** 个源文件（10 个测试类 + 1 个测试支撑类），节点相关差异用局部 Stonecutter 条件处理，当前 JUnit 55/57/53（2026-12-29 实测）。
- **资源按节点保留**：根 `src/main/resources/` 已移除；各版本资源位于 `versions/<node>/src/main/resources/`，生成资源位于 `versions/<node>/src/generated/resources/`。`build.gradle` 会通过 `setupChiseledBuild` 将根 `src/main/java`、`src/test/java` 按节点预处理到 `versions/<node>/build/chiseledSrc/`，再与节点本地 `versions/<node>/src/main/java`、`src/test/java` 及节点本地资源一起加入对应节点的 sourceSet（同一 FQN 不允许同时存在于共享与节点本地）。
- **节点脚本**：`versions/1.19.2/scripts/` 与 `versions/1.20.1/scripts/` 保留 `validate_resources.py`、`scan_structure_property_types.py`、`remap_structure_nbt.py`、`sync_structures.sh`；`versions/1.21.1/scripts/` 另含 `validate_runestone_layout.py`、`validate_dungeon_layout.py`、`prepare_structure_layout_test.sh`、`run_structure_layout_test.sh`。它们由节点 Gradle 任务（如 `validateResources`、`validateRunestoneLayout`、`validateDungeonLayout`）或结构流程调用。
- **测试/校验物化工作区**：节点测试与 `validate_resources.py` / `validate_*_layout.py` 会读取相对项目根的 `src/main/java`（按版本激活的源码）、`src/main/resources`、`src/generated/resources`、`scripts/`。中央 `build.gradle` 注册 `prepareTestProject` 任务，在 `versions/<node>/build/testProject` 下生成只读工作区：资源/模板以符号链接指向节点与根模板，`scripts/` 复制为普通文件，源码从根单源码按当前节点版本剔除未激活分支（解析器支持嵌套条件与 `forge`/`neoforge` 常量）后生成，并原样收录节点本地 `src/main/java` 与 `src/test/java`（重复 FQN 直接报错）；`test`、`validateResources`、`validateRunestoneLayout`、`validateDungeonLayout` 的 `workingDir` 指向该目录。`runGameTestServer` 仍在节点目录下运行（1.19.2/1.20.1：`versions/<ver>/run/gametest`；1.21.1：`versions/1.21.1/run`）。
- **Stonecutter 0.6.2 词法注意**：条件文件中的 Java 字符字面量 `'\\'`（转义反斜杠）会被预处理器误判注释边界，导致激活分支错误。`PortContentCategoriesTest` 中 3 处已改为等价的八进制字符字面量 `'\134'`（仍为 `char` 类型、语义完全一致）；新增条件文件时请避免 `'\\'`，改用 `"\\"`、`'\134'` 或 `(char) 92`。
- **节点脚本适配**：`sync_structures.sh` 的 `upstream/` 路径已改为仓库根 `upstream/`；1.21.1 的 `run_structure_layout_test.sh` 已改为从仓库根调用 `./gradlew :1.21.1:runClientStructureLayout`（节点目录不再是独立 Gradle 工程）。
- **根 `scripts/` 包含两个入口脚本与跨版本静态门禁文件**：入口为 `build-all.sh` 与 `verify-all.sh`（均保留可执行位）；另有 `validate_cross_version.py`（只读、Python 3 标准库、不调用 Gradle）与 `cross_version_allowlist.json`（跨版本静态资源白名单），由 `verify-all.sh --static` 调用。
- **已移除的旧文件**：根 `scripts/build-all-stonecutter.sh`（功能并入 `build-all.sh`）、`migrate_neoforge_imports.py`、`verify-content.py`、`verify-allowlist.json`，以及已复制到各节点的根验证/结构脚本 `validate_resources.py`、`validate_runestone_layout.py`、`validate_dungeon_layout.py`、`scan_structure_property_types.py`、`remap_structure_nbt.py`、`sync_structures.sh`、`prepare_structure_layout_test.sh`、`run_structure_layout_test.sh` 均已删除。旧 `verify-content.py` / `verify-allowlist.json` 面向旧独立工程树的跨树静态一致性流程不再适用；跨版本静态资源门禁改由新脚本 `scripts/validate_cross_version.py` + `scripts/cross_version_allowlist.json`（`scripts/verify-all.sh --static`）承担，jar 校验改由 `scripts/verify-all.sh --jars` 完成。
- **`versions/1.20.1/libs/c2mef-0.2.0.jar`**：本地未跟踪依赖（1.20.1 dev runtime 需要，不随仓库分发，被 `.gitignore` 忽略），详见下文“1.20.1 本地依赖”。

## JDK 与 toolchain

- Gradle wrapper：8.14.3。
- **Gradle daemon/launcher JDK：JDK 21**，默认 `JAVA_HOME=/usr/lib/jvm/java-21-openjdk`，可用环境变量 `JAVA_HOME` 覆盖。
- **节点 toolchain**：1.19.2 / 1.20.1 使用 Java 17，1.21.1 使用 Java 21；由 Gradle toolchain 自动选择（`org.gradle.java.installations.auto-detect=true`、`auto-download=true`）。本机已装 `/usr/lib/jvm/zulu-17`，Gradle 也可能选择 `~/.gradle/jdks` 下的 JDK 17。
- 当前环境需在 `gradle.properties` 保留 `systemProp.net.minecraftforge.gradle.check.gradle=false` 与 `systemProp.net.minecraftforge.gradle.check.certs=false`（FG6 证书预检在本机 TLS/代理环境会误报）。
- `org.gradle.caching=false`：Mixin 注解处理器的 refmap 属于 `compileJava` 的旁路产物（未被声明为任务输出），Gradle build cache 命中时会丢失 `theaurorian.refmap.json`；禁用构建缓存以保证 clean 构建真实执行且 jar 含 refmap。
- 所有 Gradle 调用必须**串行、前台**执行（脚本已使用 `--no-parallel`）；不要并行、不要使用 `nohup`/`&`/`setsid`。

## 各节点构建配置

| 节点 | loader | MC / loader 版本 | Java | 版本号 `full_version` | 构建插件 / mapping | jar 产物 |
| --- | --- | --- | ---: | --- | --- | --- |
| 1.19.2 | Forge | 1.19.2 / Forge 43.4.6 | 17 | `1.19.2-2.7.8-fix1` | FG 6.0.54 + Librarian Parchment 1.2.0 + MixinGradle 0.7.38；Parchment `1.19.2-2022.11.27-1.19.2` | `versions/1.19.2/build/libs/theaurorian-1.19.2-2.7.8-fix1.jar` |
| 1.20.1 | Forge | 1.20.1 / Forge 47.4.10 | 17 | `1.20.1-1.0.8-fix1` | 同上；Parchment `2023.09.03-1.20.1` | `versions/1.20.1/build/libs/theaurorian-1.20.1-1.0.8-fix1.jar` |
| 1.21.1 | NeoForge | 1.21.1 / NeoForge 21.1.248 | 21 | `1.21.1-1.0.8-fix1` | ModDevGradle 2.0.143 + Parchment `2024.11.17` | `versions/1.21.1/build/libs/theaurorian-1.21.1-1.0.8-fix1.jar` |

- `full_version = <minecraft_version>-<mod_version>`。`mod_version` 优先读取 `versions/<node>/gradle.properties`（1.19.2 为 `2.7.8-fix1`），节点未定义时回退根 `gradle.properties`（`1.0.8-fix1`）。
- 1.19.2/1.20.1 的 `mapping_version` 沿用旧 Parchment 字符串（1.19.2 为 `1.19.2-2022.11.27-1.19.2`），阶段 1 已验证可解析。

## 直接调用 Gradle（节点任务）

所有任务都在**仓库根目录**执行，通过 Stonecutter 节点前缀选择版本：

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk

# 单节点构建（clean + build）
./gradlew :1.19.2:clean :1.19.2:build --console=plain --no-parallel
./gradlew :1.20.1:clean :1.20.1:build --console=plain --no-parallel
./gradlew :1.21.1:clean :1.21.1:build --console=plain --no-parallel

# 仅编译 / 打包
./gradlew :1.19.2:compileJava :1.20.1:compileJava :1.21.1:compileJava --console=plain
./gradlew :1.19.2:jar :1.20.1:jar :1.21.1:jar --console=plain

# 测试与 validator
./gradlew :1.19.2:test :1.19.2:validateResources --console=plain --no-parallel
./gradlew :1.20.1:test :1.20.1:validateResources --console=plain --no-parallel
./gradlew :1.21.1:test :1.21.1:validateResources \
  :1.21.1:validateRunestoneLayout :1.21.1:validateDungeonLayout --console=plain --no-parallel

# GameTest（先按需写入 eula）
./gradlew :1.19.2:runGameTestServer --console=plain --no-parallel
./gradlew :1.20.1:runGameTestServer --console=plain --no-parallel
./gradlew :1.21.1:runGameTestServer --console=plain --no-parallel

# 一次 chiseled 构建全部节点（注册于 stonecutter.gradle.kts）
./gradlew chiseledBuild --console=plain --no-parallel
```

- `validateRunestoneLayout` 已挂到 `test`/`check`（与参考一致）；`validateDungeonLayout` 未挂到 `test`/`check`，1.21.1 需显式执行。
- 不再有 `cd versions/<node> && ./gradlew test` 之类的独立工程用法；节点目录不是独立 Gradle 工程。

## 根入口脚本：`scripts/build-all.sh`

```bash
bash scripts/build-all.sh                      # 默认顺序构建全部版本：1.19.2 -> 1.20.1 -> 1.21.1
bash scripts/build-all.sh 1.19.2               # 指定单个版本
bash scripts/build-all.sh 1.20.1 1.21.1        # 指定多个版本（按给定顺序，重复去重）
bash scripts/build-all.sh --offline 1.20.1     # 追加 --offline
bash scripts/build-all.sh --skip-verify 1.19.2 # 仅构建，跳过 jar 元数据校验
bash scripts/build-all.sh --help
```

- 串行前台执行：对每个选定版本依次在仓库根运行
  `JAVA_HOME="$JAVA_HOME" ./gradlew ":<ver>:clean" ":<ver>:build" --console=plain --no-parallel`（`--offline` 时追加 `--offline`）。
- 日志目录：`AURORIAN_BUILD_LOG_DIR`（默认 `/tmp/aurorian-single-source-build`），每个版本写 `<ver>.log` 并 tee 到终端；任一版本失败立即停止并打印日志路径与耗时。
- 构建后输出每个版本的耗时、jar 路径、大小与 `sha256`，并校验 jar 内元数据：
  - 1.19.2 / 1.20.1：`META-INF/mods.toml`；1.21.1：`META-INF/neoforge.mods.toml`；
  - 要求包含 `modId="theaurorian"` 且 `version` 等于 `full_version`。
- `--skip-verify`：跳过上述 jar 元数据校验，只输出基本 jar 信息（路径、大小、sha256，以及校验状态标注），不会调用旧 `verify-content.py`。
- 环境变量：`JAVA_HOME`（默认 `/usr/lib/jvm/java-21-openjdk`）、`AURORIAN_BUILD_LOG_DIR`、`AURORIAN_C2MEF_JAR`。
- 退出码：`0` 成功；`1` 构建/校验/前置检查失败；`2` 参数错误。

## 根入口脚本：`scripts/verify-all.sh`

```bash
bash scripts/verify-all.sh                 # 未指定阶段时默认执行 --gradle（会明确提示）
bash scripts/verify-all.sh --static        # 跨版本静态资源门禁（固定 1.19.2/1.20.1/1.21.1 三版本，不调用 Gradle）
bash scripts/verify-all.sh --gradle        # JUnit + validateResources（1.21.1 另加两个 layout 校验）
bash scripts/verify-all.sh --gametests     # 三版本 GameTest
bash scripts/verify-all.sh --jars          # 三版本 jar 校验（不调用 Gradle）
bash scripts/verify-all.sh --all           # 等价于 --static --gradle --gametests --jars
bash scripts/verify-all.sh --gradle --offline 1.20.1 1.21.1
bash scripts/verify-all.sh --help
```

- 阶段顺序固定：跨版本静态校验（`--static`）-> Gradle 测试/validator -> GameTest -> jar 校验；任一步失败即停止。版本参数可放在任意位置，默认 `1.19.2 1.20.1 1.21.1`，重复版本自动去重；`--static` 固定覆盖 1.19.2/1.20.1/1.21.1 三版本，不受版本子集参数影响。
- 默认模式不变：未指定阶段选项时仍只执行 `--gradle`（并明确提示）。`--all` 等价于 `--static --gradle --gametests --jars`。
- 日志目录：`AURORIAN_VERIFY_LOG_DIR`（默认 `/tmp/aurorian-single-source-verify`），输出 `static.log`、`<ver>-gradle.log`、`<ver>-gametest.log`、`jars.log`（同时 tee 到终端）。
- `--static`：调用 `python3 scripts/validate_cross_version.py`（只读、Python 3 标准库、不调用 Gradle，退出码 0/1/2），固定三版本执行跨版本静态资源门禁（检查项与基线详见 `docs/verification.md` 的“跨版本静态资源门禁（--static）”小节）：
  - 三版本 `versions/<ver>/src/main/resources` 按类别 sha256 比较；只允许 `scripts/cross_version_allowlist.json` 中显式登记的差异（当前 19 个内容差异 + 8 个版本特有 + 27 个结构 NBT remap）；
  - 节点主资源中已迁移 DataGen 类别无残留；生成资源（`versions/<ver>/src/generated/resources`）存在/最小数量、loot 无 `components` 坏谓词、generated `.cache` 新鲜度；
  - 当前脚本基线：静态文件 635/641/640（1.19.2/1.20.1/1.21.1）；规范化后公共一致 589、白名单差异 46（19 内容 + 27 结构 remap）、版本特有 8；结构 61/61/61（34 同、27 remap）。新门禁实跑结果待后续补录。
- `--gradle`：串行在仓库根运行 `./gradlew :<ver>:test :<ver>:validateResources`（1.21.1 追加 `:1.21.1:validateRunestoneLayout :1.21.1:validateDungeonLayout`）`--console=plain --no-parallel`；解析 `versions/<ver>/build/test-results/test/TEST-*.xml` 统计 `tests/failures/errors/skipped`，`failures/errors` 非 0 即失败；JUnit 测试数参考基线 **55 / 57 / 53** 仅提示、不作失败条件；validator 日志中的 `0 warning(s)` 也仅提示，以 Gradle 任务退出码为主。
- `--gametests`：串行运行 `./gradlew :<ver>:runGameTestServer --console=plain --no-parallel`；自动写入 ignored 的 `eula.txt`：
  - 1.19.2 / 1.20.1：`versions/<ver>/run/gametest/eula.txt`（节点项目 `gameTestServer` 运行目录配置）；
  - 1.21.1：`versions/1.21.1/run/eula.txt`（MDG 实测运行目录即 `versions/1.21.1/run`）。
  - 校验退出码为 0 且日志含 `GAME TESTS COMPLETE` 与 `All 28 required tests passed`，并拒绝 `You need to agree to the EULA`、`required tests failed`、`Game test server crashed`。
- `--jars`：使用内联 `python3` 检查各版本 `versions/<ver>/build/libs/theaurorian-<full_version>.jar`：存在、zip 完整、无重复条目、无 `.pyc`/`.pyo`/`__pycache__`、元数据路径正确（`META-INF/mods.toml` 或 `META-INF/neoforge.mods.toml`）、`modId="theaurorian"`、`version` 与 `full_version` 一致。不依赖已删除的 `verify-content.py` / allowlist。
- 环境变量：`JAVA_HOME`（默认 `/usr/lib/jvm/java-21-openjdk`）、`AURORIAN_VERIFY_LOG_DIR`、`AURORIAN_C2MEF_JAR`。
- 退出码：`0` 通过；`1` 检查/测试失败；`2` 参数错误。

## 1.20.1 本地依赖（c2mef）

`versions/1.20.1/libs/c2mef-0.2.0.jar` 是 1.20.1 Forge dev runtime 的 flatDir 本地依赖（C2ME 的 Forge 移植，仅 Modrinth 发布），被仓库根 `.gitignore` 的 `versions/*/libs/` 规则忽略，**不随仓库分发、也不要 `git add -f`**。

- 目标位置：`versions/1.20.1/libs/c2mef-0.2.0.jar`。
- 提供方式（任选其一）：
  1. 从本机原 1.20.1 工作树复制：
     `mkdir -p versions/1.20.1/libs && cp /opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/c2mef-0.2.0.jar versions/1.20.1/libs/`
  2. 从 Modrinth 获取 `c2mef 0.2.0` 放到上述位置；
  3. 用 `AURORIAN_C2MEF_JAR=/path/to/c2mef-0.2.0.jar` 指定，脚本在调用 Gradle 前自动复制到目标位置。
- 两个入口脚本在选定 1.20.1 时会先检查该文件（或复制）；缺失则在调用 Gradle **之前**报错退出并打印上述指引。该逻辑只作用于 1.20.1，不会复制到其它版本。

## Stonecutter 条件语法

> 源码复用重构后的条件书写约定（局部条件、纯注释分支陷阱、`ResourceUtil` 语义、指标与已知遗留）见 `docs/source-reuse.md`。

- 版本谓词与平台常量：`//? if >=1.21 {`、`//?} else {`、`//?}`；`build.gradle` 中 `consts(modLoader, 'forge', 'neoforge')` 提供 `forge` / `neoforge` 布尔常量（如 `//? if forge {`、`//? if neoforge {`）。Stonecutter 0.6.2 中 `#?`、`endif` 无效。
- **整文件分支可直接写未注释分支**（阶段 2 实测确认）：

  ```java
  //? if forge {
  // ... 1.19.2 / 1.20.1 版本内容 ...
  //?} else if neoforge {
  // ... 1.21.1 版本内容 ...
  //?} else {
  // ... 其它情况 ...
  //?}
  ```

  `setupChiseledBuild` 会自动注释非激活分支并转义嵌套块注释（`/^` `^/`），激活分支的输出与原文一致；`else if` 可用。整文件分支**不要**再手写 `/* ... *///?}` 包裹。
- 文件内局部条件分支仍按 Stonecutter 常规写法：`//? if <谓词> {` / `//?} else {` / `//?}`；非 active 分支需按需用块注释包裹，避免当前激活节点编译到不适用代码。
- 默认 active 节点是 1.21.1（`stonecutter.gradle.kts`，可用 Gradle 属性 `stonecutter.active` 覆盖），但根构建脚本的 `afterEvaluate` 会强制所有节点执行 `setupChiseledBuild` 并把 sourceSet 指向 `build/chiseledSrc`。
- 资源文件默认不经过 Stonecutter 预处理；版本差异资源直接放节点本地 `versions/<node>/src/main/resources/` 或 `src/generated/resources/`。

## 元数据模板、Maven 与生成资源

- **元数据模板**：根 `src/main/templates/META-INF/mods.toml`（Forge 1.19.2/1.20.1）与 `src/main/templates/META-INF/neoforge.mods.toml`（NeoForge 1.21.1）。中央 `build.gradle` 注册 `generateModMetadata`（`ProcessResources`）执行属性展开：注入 `mod_id`、`mod_name`、`mod_license`、`mod_version`、`mod_authors`、`mod_description`、`mod_link`、`minecraft_version*`、`forge_version*`、`neo_version`、`loader_version_range`，以及可选的 `curios_version`、`jei_version`、`geckolib_version`、`tconstruct_version`、`mantle_version`、`crafttweaker_version`、`crafttweaker_annotation_version`、`patchouli_version` 和各 `*_version_range`（通过 `optProp` 读取，缺失为空串）；按 `mod_loader` 排除另一 loader 的模板；输出到 `versions/<node>/build/generated/sources/modMetadata` 并加入该节点资源集。
- **版本号来源**：`version = <minecraft_version>-<mod_version>`、`archivesName = mod_id`（`theaurorian`），产物名 `theaurorian-<full_version>.jar`。
- **生成资源**：各节点 `versions/<node>/src/generated/resources/` 作为资源源目录（排除 `**/*.bbmodel` 与 `.cache`）；data run 配置输出到节点 `src/generated/resources/`，并读取节点 `src/main/resources/`。
- **Maven 仓库**：`settings.gradle.kts` 的 `pluginManagement` 配置 `mavenCentral()`、`gradlePluginPortal()`、NeoForged、MinecraftForge、ParchmentMC、SpongePowered 仓库；`build.gradle` 的 `repositories` 覆盖 `mavenCentral`、MinecraftForge、ParchmentMC、SpongePowered、NeoForged、TheIllusiveC4（Curios）、BlameJared（CraftTweaker）、TinkersConstruct、CurseForge（cursemaven）与 GeckoLib（Forge 旧线优先走 Forge 官方仓库以避免 neo 仓库 TLS 抖动）；1.20.1 另加 `flatDir { dirs 'libs' }` 解析节点 `versions/1.20.1/libs/` 下的 c2mef。`maven-publish` 配置了本地 `mcmodsrepo` 发布目标（Forge 发布 `jar`，NeoForge 发布 `java` 组件）。

## 旧流程迁移说明

- 旧 `scripts/verify-content.py` 与 `scripts/verify-allowlist.json` 已删除：它们面向“三棵独立工程树 + 逐路径 allowlist”的旧布局，在单源码布局下不再适用。jar 校验由 `scripts/verify-all.sh --jars` 承担；节点内资源校验由各节点 `validateResources`（内部调用 `versions/<node>/scripts/validate_resources.py`）承担；跨版本静态资源门禁改由新脚本 `scripts/validate_cross_version.py` + `scripts/cross_version_allowlist.json`（`scripts/verify-all.sh --static`）承担；版本差异资源仍通过节点本地资源与 Stonecutter 条件分支表达。
- 旧根脚本 `build-all-stonecutter.sh` 已并入 `scripts/build-all.sh`；旧根验证/结构脚本已删除，对应文件只保留在各节点的 `versions/<node>/scripts/` 下。
- 旧 `docs/build-multiversion.md`、`docs/testing.md` 主体仅作历史参考；`docs/verification.md` 顶部已标注过时，其 §1.5 与 §2/§3 已按当前跨版本静态门禁和 `verify-all.sh` / `build-all.sh` 语义最小更新，其余主体为历史参考。

## 验证结果（阶段 2 实测，2026-12-28；2026-12-29 自动化测试扩展后复测；源码复用重构后的指标见 `docs/source-reuse.md`）

> 所有 Gradle 调用均为仓库根前台串行（`--console=plain --no-parallel`，`JAVA_HOME=/usr/lib/jvm/java-21-openjdk`，daemon JDK 21；节点 toolchain 17/17/21）；`org.gradle.caching=false`，clean 构建会真实执行编译/注解处理/测试。

### 1. 三版本 clean build（`bash scripts/build-all.sh`）

命令等价于逐节点 `./gradlew :<ver>:clean :<ver>:build --console=plain --no-parallel`。2026-12-29 复测总耗时 77s，退出码 0；日志：`/tmp/aurorian-single-source-build/<ver>.log`，完整输出 `/tmp/aurorian-test-integration/build-all.log`。

| 版本 | 耗时（Gradle） | jar（`versions/<ver>/build/libs/`） | 大小 | 条目数 | refmap | sha256 |
| --- | ---: | --- | --- | ---: | --- | --- |
| 1.19.2 | 27s | `theaurorian-1.19.2-2.7.6.jar` | 18MB / 18,798,394 B | 2205 | `theaurorian.refmap.json` | `d990f5ea797ab0acad1203ef728acde578e9adee923b866719f8bcc2bebafce1` |
| 1.20.1 | 29s | `theaurorian-1.20.1-1.0.6.jar` | 18MB / 18,831,266 B | 2221 | `theaurorian.refmap.json` | `ef7c970930af39f99e735a0d9a3c3d8f6a53b3733d992c600f1fc4aa50ba95dc` |
| 1.21.1 | 18s | `theaurorian-1.21.1-1.0.6.jar` | 18MB / 18,775,421 B | 2255 | —（NeoForge） | `f4373cc7128b7d0bf60d76dd17e3420047e738719b6c3c30219ed8e2c48daaec` |

- 三 jar 元数据校验通过：`modId="theaurorian"`，版本分别 `1.19.2-2.7.6` / `1.20.1-1.0.6` / `1.21.1-1.0.6`；新增 `moon_temple_stairs` loot 与 `keepers_amulet.desc` lang 后条目数为 2205/2221/2255。

### 2. `bash scripts/verify-all.sh --all`

> 历史快照：本轮实测早于跨版本静态门禁（`--static`）接入，当时 `--all` 等价于 `--gradle --gametests --jars`。当前 `--all` 已等价于 `--static --gradle --gametests --jars`，新增首阶段 `static.log` 的实跑结果待验证（见 `docs/verification.md`）。

2027-01-01 复测退出码 0，完整输出 `/tmp/issue1-hollow-spawn-verify-all.log`（对应 clean build 完整输出 `/tmp/issue1-hollow-spawn-build.log`，三版本耗时 31s/31s/19s、jar `2.7.8`/`1.0.8`/`1.0.8`，当前构建指标见 `docs/source-reuse.md`），明细日志 `/tmp/aurorian-single-source-verify/{<ver>-gradle,<ver>-gametest,jars}.log`。本轮 `:test` 为 UP-TO-DATE（由本轮 clean build 实际执行并生成 XML），XML 统计 JUnit 55/57/53（0 failures/errors/skipped），与基线一致。

| 阶段 | 1.19.2 | 1.20.1 | 1.21.1 |
| --- | --- | --- | --- |
| Gradle 测试/validator 耗时 | 2s | 1s | 2s |
| JUnit（XML files / tests / failures / errors / skipped） | 19 / 55 / 0 / 0 / 0（匹配基线 55） | 20 / 57 / 0 / 0 / 0（匹配基线 57） | 19 / 53 / 0 / 0 / 0（匹配基线 53） |
| `validateResources` | exit 0，`OK — full content validation passed (0 warning(s))` | 同左 | 同左 |
| `validateRunestoneLayout` | — | — | `Runestone layout: OK (20 templates, upstream same-name, outward L-edges)` |
| `validateDungeonLayout` | — | — | `Dungeon layout: OK (Darkstone/Moon upstream offsets, templates, and path records)` |
| GameTest 耗时 / 结果 | 28s / 28/28 | 24s / 28/28 | 14s / 28/28（`IN 1.116 s`） |
| jar 校验 | entries=2239 dups=0 pyc=0 | entries=2246 dups=0 pyc=0 | entries=2281 dups=0 pyc=0 |

- GameTest eula：1.19.2 / 1.20.1 位于 `versions/<ver>/run/gametest/eula.txt`；1.21.1 位于 `versions/1.21.1/run/eula.txt`（实测 MDG 运行目录为 `versions/1.21.1/run`）。
- 三版本 `runClient` / `runClientStructureLayout` 未在本次自动化中运行（客户端人工验证待后续）。

### 3. 静态迁移校验

- 根单源码并集：`src/main/java` 270 文件（32 三树字节一致共享 + 2 换行统一共享 + 236 条件文件）；`src/test/java` 11 文件（10 个测试类 + 1 个测试支撑类）。
- 逐版本重建激活分支并与参考源文件对比：1.19.2 256 个激活文件、1.20.1 268 个、1.21.1 264 个，0 内容差异；三版本 `build/chiseledSrc` 输出均包含对应激活分支且无遗漏（0 差异）。唯一文本差异为 `PortContentCategoriesTest` 的 `'\\'` → `'\134'` 等价字符字面量（语义一致，见上文 Stonecutter 0.6.2 词法注意）。
- 节点资源/生成资源/脚本逐文件 sha256 与参考一致（1.19.2/1.20.1 仅排除由模板生成的 `META-INF/mods.toml`）；`bash -n` 覆盖根与节点 `.sh` 脚本；节点 `.py` 语法检查通过。

