> **已过时（阶段 2 起）：** 本文主体描述 `multi-version` 分支的旧独立工程布局，仅作历史参考保留。`single-source` 分支阶段 2 已迁移到 Stonecutter 单源码布局，请以 [`stonecutter-skeleton.md`](stonecutter-skeleton.md) 为准：
> - 所有 Gradle 命令改为在仓库根执行 `./gradlew :<node>:<task>`（如 `./gradlew :1.21.1:test`、`./gradlew :1.19.2:build`），节点为 `1.19.2` / `1.20.1` / `1.21.1`；统一入口脚本为 `scripts/build-all.sh` 与 `scripts/verify-all.sh`。
> - 旧 `scripts/verify-content.py` 与 `scripts/verify-allowlist.json` 已删除；jar 校验改由 `bash scripts/verify-all.sh --jars` 完成，资源校验由节点 `validateResources` 任务完成。
> - 跨版本静态资源门禁已由新脚本 `scripts/validate_cross_version.py` + `scripts/cross_version_allowlist.json` 承担，通过 `bash scripts/verify-all.sh --static` 调用（固定覆盖 1.19.2/1.20.1/1.21.1 三版本）；旧 `verify-content.py` / `verify-allowlist.json` 流程不再适用（见下文 §1.5）。
> - GameTest 工作目录在节点项目下：1.19.2/1.20.1 为 `versions/<ver>/run/gametest/`，1.21.1 为 `versions/1.21.1/run/`（已实跑确认）。
> - 文中测试计数（如 JUnit 38/40/36、GameTest 22）为历史快照；截至 2027-01-02 现行值为 JUnit 55/57/53、GameTest 28×3（`b1b76edd` 新增 3 个 scrapper 回归 GameTest；2027-01-01 复测为 25×3，见 `/tmp/issue1-hollow-spawn-verify-all.log`），下方 §2.1 “实测结果”为 2026-12-28 旧快照。
> - 2027-01-01 文档同步（最小更新）：新增 §1.5“跨版本静态资源门禁（--static）”；§2 按当前 `scripts/verify-all.sh` 语义改写（`--static`、`--all` 等价式、阶段顺序、默认模式、日志、节点命令前缀、eula 路径）；§3 按当前 `scripts/build-all.sh` 行为改写（不调用 `verify-all.sh`）。§1、§2.1、§4 为旧流程/旧布局历史记录。

# 内容一致性验证与自动化测试流程

本页说明 `multi-version` 单分支多版本 worktree（1.19.2 / 1.20.1 / 1.21.1）的静态内容一致性验证与自动化测试入口。
构建本身见 [`build-multiversion.md`](build-multiversion.md)。

| 版本 | 工程目录 | 默认 JDK | JUnit 基线 | GameTest 基线 |
| --- | --- | --- | ---: | ---: |
| 1.19.2 | `versions/1.19.2/` | `/usr/lib/jvm/zulu-17`（`JAVA_HOME_1192`） | 55 | 28 |
| 1.20.1 | `versions/1.20.1/` | `/usr/lib/jvm/zulu-17`（`JAVA_HOME_1201`） | 57 | 28 |
| 1.21.1 | 仓库根目录 | `/usr/lib/jvm/java-21-openjdk`（`JAVA_HOME_1211`） | 53 | 28 |

> 所有 Gradle 调用必须**串行、前台**执行：三个工程共享 `~/.gradle`，三个 `gradle.properties` 均为 `org.gradle.daemon=false`。
> 不要使用 `nohup` / `&` / `setsid`，也不要同时运行多个版本。

## 1. 静态验证：`scripts/verify-content.py`（旧 multi-version 流程，已删除，仅作历史记录）

纯 Python 3 标准库、只读、可执行；不调用 Gradle，不写仓库文件。默认输出报告到 `/tmp/aurorian-multiversion-verify/`（`report.json`、`report.md`），可用 `--report-dir` 覆盖。

```bash
python3 scripts/verify-content.py
python3 scripts/verify-content.py --jars
python3 scripts/verify-content.py --versions 1.19.2 1.20.1 --strict-allowlist
python3 scripts/verify-content.py --report-dir /tmp/my-verify-report
python3 scripts/verify-content.py --help
```

- `--versions`：版本子集（空格或逗号分隔，默认 `1.19.2 1.20.1 1.21.1`）。
- `--jars`：额外校验三树 `build/libs/*.jar`。
- `--strict-allowlist`：当前所选版本下**生效但未被使用**的 allowlist 条目视为失败；因版本子集导致 inactive 的条目不算未使用。
- 退出码：`0` 全部通过，`1` 存在失败项，`2` 参数错误。

### 1.1 检查项

| 检查 ID | 内容 |
| --- | --- |
| `allowlist.load` | 加载 `scripts/verify-allowlist.json`，校验字段、未知 check、重复项、通配符（禁止 `* ? [ ] { }`）。 |
| `validate_resources` | 在**各版本目录 cwd** 运行 `python3 scripts/validate_resources.py`，要求 exit 0、解析 warning/error 计数且为 0；记录统计基线并与参考值对比（`=`/`≠` 仅提示，不作硬失败）。 |
| `scripts.consistency` | 三树 `scripts/` 的 sha256 比对：共享脚本必须逐字节一致；`remap_structure_nbt.py`、`sync_structures.sh` 允许 1.21.1 与旧线不同但 1.19.2 必须等于 1.20.1；1.21.1 专有脚本只能仅存在于根；未登记增删/差异 FAIL。 |
| `lang.keys` | `assets/theaurorian/lang/{en_us,zh_cn,es_es}.json`：每树三语种内部 key 集合必须一致；跨树 key 差异必须精确匹配 allowlist。只比较 key 集合，**不比较文案值**。 |
| `resources.normalized_paths` | 合并 `src/main/resources` 与 `src/generated/resources` 的 `data/**`、`assets/**` 路径，归一化单复数目录、`tags/{items,blocks}`、`data/forge/tags -> data/c/tags` 后比较；差异必须精确匹配 allowlist。`src/generated/resources/.cache/**` 与 `pack.mcmeta`/`META-INF/` 等版本元数据不纳入本检查。 |
| `resources.tags_namespace` | 1.19.2/1.20.1 只允许 `data/forge/tags`、不允许 `data/c/tags`；1.21.1 只允许 `data/c/tags`、不允许 `data/forge/tags`。 |
| `resources.blockstates` | 三树 `assets/theaurorian/blockstates/**/*.json` 路径集合一致（107 个），公共路径 md5 一致。 |
| `resources.textures` | 三树 `assets/theaurorian/textures/**/*.png` 公共路径 md5 一致（当前公共 292 个）；非公共路径报告并由 `resources.normalized_paths` 对照 allowlist。 |
| `structures.semantics` | 结构数量 61、文件夹分布匹配基线；复用各树 `scripts/scan_structure_property_types.py` 且要求 `nonstring_palette_props=0`、`files_touched=0`、`apply=False`；内置只读 NBT 解析检查所有 `Properties` 非字符串值为 0、BE id `minecraft:mob_spawner` 数量、错误 id `minecraft:spawner` 为 0。NBT raw 二进制差异只作信息，不判 FAIL。 |
| `git.provenance` | 当 git 与对象可用时，比较 `HEAD:versions/1.19.2` 与 `7ff07f47^{tree}`、`HEAD:versions/1.20.1` 与 `8cc661be^{tree}`：完全相等视为 PASS；若有差异，仅当差异路径已被 allowlist 中 `check="git.provenance"` 的条目精确登记了对应版本 + 路径时才 PASS，任何其它路径 FAIL（并列出未登记路径）；git 对象缺失（fresh clone）时按 WARN/SKIP 处理、不使该项失败；但 `--strict-allowlist` 下 active 未使用的 `git.provenance` 条目会失败（需在含历史对象的完整 clone 下运行，才能正常记录 used），过期条目同样会因未使用而失败。 |
| `jars.metadata` | 仅 `--jars`：定位 `build/libs/theaurorian-<mod_version>.jar`（回退按版本号搜索），检查 zip 完整性、条目数、重复条目=0、`.pyc/.pyo/__pycache__`=0、`mods.toml`/`neoforge.mods.toml` 路径、`modId=theaurorian`、`version == mod_version`。 |
| `allowlist.usage` | 统计 allowlist 使用情况；`--strict-allowlist` 下 active 且未使用的条目 FAIL，否则仅 WARN。 |

### 1.2 Allowlist

文件：`scripts/verify-allowlist.json`。当前共 **159** 条，全部是精确路径 / 精确版本集合，无通配符：

- `scripts.consistency`：11 条（9 个仅根 1.21.1 脚本，2 个允许 1.21.1 与旧线不同的共享脚本）。
- `lang.keys`：1 条（`item.theaurorian.keepers_amulet.desc` 仅 1.19.2）。
- `resources.normalized_paths`：145 条：recipes 6、loot 4、tags 126、textures 4、enchantment 2、curios 1、worldgen 1、assets_other/atlases 1。
- `git.provenance`：2 条：1.19.2 的 `src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`（`git-provenance-1192-gametest`）、1.20.1 的 `build.gradle`（`git-provenance-1201-build-gradle`）。

每条包含 `id`、`check`、`path`、`versions`、`reason`、`ref`（scripts 条目另有 `kind`）。`git.provenance` 条目在所选版本包含其 `versions` 时视为 active，对应差异路径被命中时记为 used。新增/未登记差异会使 `resources.normalized_paths` / `scripts.consistency` / `lang.keys` / `git.provenance` 失败；`--strict-allowlist` 还能发现已过期的 allowlist 条目。

### 1.3 当前静态基线（2026-12-28 实测，全 PASS / 0 warning）

`validate_resources.py` 关键统计：

| 统计项 | 1.19.2 | 1.20.1 | 1.21.1 |
| --- | ---: | ---: | ---: |
| blocks / items / blockstates / item_models | 107 / 137 / 107 / 264 | 107 / 137 / 107 / 264 | 107 / 137 / 107 / 264 |
| entities / entity_loot | 19 / 14 | 19 / 14 | 19 / 14 |
| structure_nbt | 61 | 61 | 61 |
| configured_features / placed_features / biomes | 15 / 14 / 7 | 15 / 14 / 7 | 15 / 14 / 7 |
| recipes | 245 | 245 | 225 |
| block_loot | 99 | 99 | 103 |
| tag_files（validator 仅统计 generated） | 122 | 124 | 133 |
| json_files | 1266 | 1271 | 1304 |
| lang_en_keys | 419 | 418 | 418 |

其他静态结果：

- 三树 `validate_resources.py` 均 exit 0，`0 warning(s)`。
- 归一化资源路径数：1.19.2=1664、1.20.1=1673、1.21.1=1703；跨树差异 145 条，全部已登记。
- 1.21.1 另有 inactive legacy `data/theaurorian/recipes/` 26 个 `tconstruct:*` 文件；路径比较时归一化并入 `recipe`，`validate_resources.py` 的 `recipes=225` 不包含它们。
- blockstates：107/107/107，公共路径 md5 全部一致。
- 贴图 PNG：1.19.2=292、1.20.1=296、1.21.1=293；公共 292 个 md5 全部一致；4 条非公共路径为已登记差异（见下）。
- 标签命名空间：1.19.2 forge=74 / c=0，1.20.1 forge=59 / c=0，1.21.1 forge=0 / c=67。
- 结构：每树 61 个，分布 `_root 1, darkstone 14, gametest 3, moontemple 11, ruins 3, runestone 22, umbratower 2, weepingwillow 5`；三树均 non-string Properties=0、`minecraft:mob_spawner` BE=35、错误 spawner id `minecraft:spawner`=0；raw 二进制差异 27 个文件（仅信息）。
- `git.provenance`：`HEAD:versions/1.19.2` 与 `7ff07f47^{tree}` 仅登记路径 `src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java` 不同，其它路径 0；`HEAD:versions/1.20.1` 与 `8cc661be^{tree}` 仅登记路径 `build.gradle` 不同，其它路径 0；两版本 `issues=0, warnings=0`，已登记差异路径共 2。
- `--jars`：三 jar 条目数 2202 / 2218 / 2253，重复条目 0、`.pyc` 0；metadata version 与 `mod_version` 一致。

### 1.4 已知可接受差异（Allowlist 原因摘要）

- **数据目录单复数**：旧线 `recipes`、`loot_tables`、`advancements`、`structures`、`tags/items` 对齐到 1.21.1 的 `recipe`、`loot_table`、`advancement`、`structure`、`tags/item`。
- **配方**：1.21.1 新增 6 个 active 配方；旧线多 26 个 TConstruct 配方（1.21.1 以 legacy `recipes/` 死数据形式保留）；因此归一化后 active/legacy 路径集合只出现 6 条 1.21.1-only 差异。1.19.2/1.20.1 的 245 个配方逐字节相同。
- **Loot**：1.21.1 block loot 多 4 个（`aurorian_portal`、`boss_spawner`、`fog_wall`、`moon_temple_stairs`）；1.20.1 另有 `worldgen/template_pool/ruined_house.json`。
- **标签**：旧线 `forge:` → 1.21.1 `c:`（路径比较时把 `data/forge/tags` 归一化为 `data/c/tags`）；平台标签在版本间非 1:1 重命名，126 条路径差异逐条登记；1.20.1 有额外 Forge 兼容标签，1.19.2 有 `forge:tools/*`、`forge:ore_bearing_ground/*` 等独有标签；1.21.1 有 main `c:` 材料标签与 `minecraft:tags/entity_type` 标签。
- **贴图路径（4 条）**：`entity/aurorian_sheep.png`、`entity/aurorian_sheep_fur.png`、`models/armor/aurorianslimeboots.png` 仅 1.20.1；`block/aurorian_grass_light_side.png` 仅 1.20.1+1.21.1（1.19.2 缺）。公共贴图 md5 全同。
- **其他资源**：`assets/theaurorian/atlases/blocks.json` 仅 1.20.1+1.21.1；`data/theaurorian/enchantment/{lightning,lightning_resistance}.json` 仅 1.21.1；`data/theaurorian/curios/slots/necklace.json` 仅 1.20.1+1.21.1。
- **git provenance 快照差异（2 条）**：
  - 1.19.2 `src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`：最小修复 GameTest 前置条件——`AurorianCropBlock.canSurvive` 要求 `canSeeSky`（SkyLight≥15），而 GameTest 场地在 y≈-60 地下；测试方块改放到模板原点相对 y+200 的天空位置并 `setDayTime(6000)`，未改生产逻辑/玩法语义。
  - 1.20.1 `build.gradle`：移除 dev-only 的 Canary 0.3.3 依赖（其 `canary.mixins.json:chunk.replace_streams.DistanceManagerMixin.replaceStreams` 在 Forge 47.4.10 上注入失败，导致 GameTest 启动崩溃）；c2mef/geckolib 等其它依赖保留，发布 jar 不包含该 dev mod。
  - 两处均为相对原始快照提交的刻意偏差，精确路径登记在 `scripts/verify-allowlist.json`，详见 [`archive/minimal-gametest-fixes.md`](archive/minimal-gametest-fixes.md)。
- **语言 key**：唯一跨树 key 差异是 `item.theaurorian.keepers_amulet.desc` 仅 1.19.2（三语种均如此）。语言**值**存在已知差异（1.20.1 重译、1.19.2 西语旧文案等），未纳入自动化 equality 检查。
- **不比较的内容层差异（已知，非路径清单范围）**：1.21 的 recipe/loot/advancement schema 全量迁移、1.20.1 的 loot sheep/dungeon_keeper 语义差异、1.19.2/1.20.1/1.21.1 模型 JSON 归一化后的少量 loader/`gui_light`/`render_type` 差异、patchouli 4 页文案、NBT 二进制与 palette 细节。这些差异由各树 `validate_resources.py` + JUnit 内部一致性测试覆盖，不做跨树字节相等。
- **实测修正**：三树 BE id 实际全部是 `minecraft:mob_spawner`（35 个），错误 id `minecraft:spawner` 为 0；`minecraft:spawner` 只作为 palette 方块名出现（13 项）。贴图 PNG 实测数量为 292/296/293（不是 293/294/292）。

## 1.5 跨版本静态资源门禁（--static，`single-source` 当前）

> 本节对应 `single-source` 当前脚本；上方 §1.1–§1.4 的 `verify-content.py` / `verify-allowlist.json` 已删除，仅作历史快照保留。

- 脚本与 manifest：`scripts/validate_cross_version.py`（只读、仅 Python 3 标准库、不调用 Gradle、exit `0/1/2`）与 `scripts/cross_version_allowlist.json`（显式差异白名单）。
- 入口命令：

```bash
bash scripts/verify-all.sh --static     # 单独运行跨版本静态校验（固定三版本，不调用 Gradle）
```

- 固定覆盖 1.19.2 / 1.20.1 / 1.21.1 三版本，不受版本子集参数影响；日志写入 `<日志目录>/static.log`（默认 `/tmp/aurorian-single-source-verify`）。
- 检查项：
  - 三版本 `versions/<ver>/src/main/resources` 按类别 sha256 比较；只允许 `scripts/cross_version_allowlist.json` 中显式登记的差异（当前 19 个内容差异 + 8 个版本特有 + 27 个结构 NBT remap）。
  - 节点主资源中已迁移 DataGen 类别无残留。
  - 生成资源（`versions/<ver>/src/generated/resources`）存在/最小数量；loot 无 `components` 坏谓词；generated `.cache` 新鲜度。
- 当前脚本基线（`single-source`）：静态文件 635 / 641 / 640（1.19.2 / 1.20.1 / 1.21.1）；规范化后公共一致 589、白名单差异 46（19 内容 + 27 结构 NBT remap）、版本特有 8；结构 61/61/61（34 同、27 remap）。
- 实测结果：待验证（本次仅文档同步，未运行新门禁）。

## 2. 自动化测试流程：`scripts/verify-all.sh`

```bash
bash scripts/verify-all.sh                    # 默认：仅 --gradle（会明确提示）
bash scripts/verify-all.sh --static           # 仅跨版本静态资源门禁（固定三版本）
bash scripts/verify-all.sh --gradle           # 仅 Gradle 测试/validator
bash scripts/verify-all.sh --gametests        # 仅 GameTest
bash scripts/verify-all.sh --jars             # 仅 jar 校验（不调用 Gradle）
bash scripts/verify-all.sh --all              # 等价 --static --gradle --gametests --jars
bash scripts/verify-all.sh --gradle --offline 1.20.1 1.21.1
bash scripts/verify-all.sh --help
```

- 版本参数可放在任意位置，默认 `1.19.2 1.20.1 1.21.1`；重复版本会去重。`--static` 固定覆盖三版本，不受版本子集参数影响。
- 默认模式不变：未指定阶段选项时仍只执行 `--gradle`（并明确提示）。`--all` 等价于 `--static --gradle --gametests --jars`。
- 阶段顺序固定：跨版本静态校验（`--static`）→ Gradle 测试/validator → GameTest → jar 校验。**任一步失败即停止并退出非零**。
- `--static`：调用 `scripts/validate_cross_version.py`（只读、Python 3 标准库、不调用 Gradle、exit 0/1/2），固定三版本覆盖；检查项与基线见 §1.5。
- `--gradle` 命令（全部在仓库根执行）：
  - 1.19.2 / 1.20.1：`JAVA_HOME=<...> ./gradlew :<ver>:test :<ver>:validateResources --console=plain --no-parallel`
  - 1.21.1：`JAVA_HOME=<...> ./gradlew :1.21.1:test :1.21.1:validateResources :1.21.1:validateRunestoneLayout :1.21.1:validateDungeonLayout --console=plain --no-parallel`
  - `validateDungeonLayout` 未挂到 `test`/`check`/`build`，必须显式调用。
  - 成功后解析 `versions/<ver>/build/test-results/test/TEST-*.xml` 打印 `files/tests/failures/errors/skipped`，并与基线 55/57/53 对比（仅提示，不把计数不匹配作为失败条件；Gradle exit 非 0 或 XML 中 failures/errors 非 0 才失败）。
- `--gametests`：
  - 自动创建 ignored 的 eula 文件：1.19.2/1.20.1 为 `versions/<ver>/run/gametest/eula.txt`，1.21.1 为 `versions/1.21.1/run/eula.txt`；写入 `eula=true`。
  - 命令（仓库根）：`JAVA_HOME=<...> ./gradlew :<ver>:runGameTestServer --console=plain --no-parallel`（选择 `--offline` 时追加 `--offline`）。
  - 除 exit 0 外还校验日志包含 `GAME TESTS COMPLETE` 与 `All 28 required tests passed`，并拒绝 EULA 未接受/`required tests failed`/`Game test server crashed` 的假绿。
  - 工作目录：1.19.2/1.20.1 为 `versions/<ver>/run/gametest/`；1.21.1 为 `versions/1.21.1/run/`（MDG 实测运行目录，所有 run 共用）。这些目录均被 `.gitignore` 忽略。
  - GameTestServer 不是 DedicatedServer，不监听服务端口；仍要求串行执行，避免共享世界/日志目录冲突，脚本不修改 `build.gradle`，也不改 `server.properties`。
- `--jars`：使用内联 `python3` 检查各版本 jar（不依赖已删除的 `verify-content.py` / allowlist）：存在、zip 完整、无重复条目、无 `.pyc`/`.pyo`/`__pycache__`、元数据路径正确（`META-INF/mods.toml` / `META-INF/neoforge.mods.toml`）、`modId="theaurorian"`、`version` 与 `full_version` 一致。
- JDK：Gradle daemon/launcher 使用 `JAVA_HOME`（默认 `/usr/lib/jvm/java-21-openjdk`）；节点 toolchain（1.19.2/1.20.1=17，1.21.1=21）由 Gradle 自动选择。
- 选定 1.20.1 时，在执行 `--gradle`/`--gametests` 前检查 `versions/1.20.1/libs/c2mef-0.2.0.jar`，支持 `AURORIAN_C2MEF_JAR` 自动复制（与 `build-all.sh` 语义一致）；缺失时报错退出。
- 所有 Gradle 调用均在仓库根使用 `./gradlew :<ver>:<task>`；默认不加 `--offline`（首次可能需要联网）。
- 日志目录：`AURORIAN_VERIFY_LOG_DIR`，默认 `/tmp/aurorian-single-source-verify`：
  - `static.log`：`--static` 阶段输出（同时 tee 到终端）。
  - `<ver>-gradle.log`、`<ver>-gametest.log`：完整终端输出（同时 tee 到终端）。
  - `jars.log`：`--jars` 阶段输出（同时 tee 到终端）。
- 退出码：`0` 通过；`1` 检查/测试失败；`2` 参数错误。

### 2.1 实测结果（旧快照：2026-12-28 multi-version 布局；不含 `--static` 新门禁，最新实测见 `stonecutter-skeleton.md`）

> 下表为旧 `multi-version` 布局 / 旧脚本（含已删除的 `verify-content.py`）的历史实测快照，保留作对照。当前 `single-source` 布局的新门禁（`--static`）与 `--all` 实测结果待验证。

| 阶段 | 结果 | 备注 / 耗时 |
| --- | --- | --- |
| `python3 scripts/verify-content.py --strict-allowlist` | PASS | 159 条，`used=159 unused=0 strict=True`；`git.provenance` 已登记差异路径 2、issues=0；耗时 7.37s；日志 `/tmp/verify-content-strict.log` |
| `--jars`（随 `--all` 静态阶段执行） | PASS | 2202 / 2218 / 2253 条目；重复 0、pyc 0、metadata version 匹配；未单独计时（`--all` 静态阶段含 `--jars`，纯静态单独计时 7s / 7.37s） |
| `bash scripts/build-all.sh 1.19.2 1.20.1` | PASS | 总耗时 83s（1.19.2 42s、1.20.1 36s）；构建后自动 `verify-all.sh --jars 1.19.2 1.20.1` PASS；jar 见下 |
| `bash scripts/verify-all.sh --gradle` | PASS | 总耗时 35s；1.19.2 8s（tests=38）、1.20.1 15s（tests=40）、1.21.1 5s（tests=36）；三版本 validator `0 warning(s)`，1.21.1 显式执行 Runestone/Dungeon layout；日志 `/tmp/aurorian-step3-gradle.log` |
| `bash scripts/verify-all.sh --gametests 1.19.2` | PASS | 22/22，脚本耗时 28s（总 31s），日志时间 13:56:03；日志 `/tmp/aurorian-multiversion-verify/1.19.2-gametest.log` |
| `bash scripts/verify-all.sh --gametests 1.20.1` | PASS | 22/22，脚本耗时 36s（总 39s），日志时间 13:56:49；`MixinTransformerError` 0 次；日志 `/tmp/aurorian-multiversion-verify/1.20.1-gametest.log` |
| `bash scripts/verify-all.sh --gametests 1.21.1` | PASS | 22/22，脚本耗时 16s（总 18s），`GAME TESTS COMPLETE IN 953.5 ms`；日志 `/tmp/aurorian-multiversion-verify/1.21.1-gametest.log` |
| `bash scripts/verify-all.sh --all` | PASS | 重试后 exit 0，总耗时 128.88s；日志 `/tmp/verify-all-run2.log`；首次因 maven 证书校验瞬时失败，见下 |

- 提交前（工作区修改、未 commit）验证：`verify-content.py`（非 strict）耗时 7s PASS；`build-all.sh 1.19.2 1.20.1` 耗时 83s PASS（1.19.2 42s、1.20.1 36s），自动 `verify-all.sh --jars 1.19.2 1.20.1` PASS；`--gradle` 35s PASS（8s/15s/5s，tests 38/40/36）；三版本 `--gametests` 分别 31s/39s/18s（脚本内 28s/36s/16s，均 22/22）PASS。当时 `allowlist.usage` 为 WARN（`entries=159 active=159 used=157 unused_active=2`：新增的两条 `git.provenance` 条目尚未被未提交的快照改动使用），属预期；提交后两条即被使用。日志：`/tmp/aurorian-step3-gradle.log`、`/tmp/aurorian-step4-gt1192.log`、`/tmp/aurorian-step5-gt1201.log`、`/tmp/aurorian-step6-gt1211.log`。
- 提交后（验证在首轮提交 `721c4293` 上执行；随后仅把文档 amend 入同一提交，`versions/` 与 scripts 树不变，最终提交哈希以 `git log -1` 为准）`--strict-allowlist`：exit 0，PASS，7.37s（7.373831739s）；`allowlist.load` 159 条；`git.provenance`：2 个版本，已登记差异路径 2（`allowed_paths_total=2`），`issues=0, warnings=0`；`allowlist.usage: entries=159 active=159 used=159 unused_active=0 inactive=0 strict=True`。报告 `/tmp/aurorian-multiversion-verify/report.json`、`/tmp/aurorian-multiversion-verify/report.md`。
- `--jars` 实测（`--all` 静态阶段，与 `--all` 一起计时，未单独计时）：
  - 1.19.2：`theaurorian-1.19.2-2.7.6.jar`，entries=2202，dups=0，pyc=0，metadata `META-INF/mods.toml` version=1.19.2-2.7.6。
  - 1.20.1：`theaurorian-1.20.1-1.0.6.jar`，entries=2218，dups=0，pyc=0，metadata `META-INF/mods.toml` version=1.20.1-1.0.6。
  - 1.21.1：`theaurorian-1.21.1-1.0.6.jar`，entries=2253，dups=0，pyc=0，metadata `META-INF/neoforge.mods.toml` version=1.21.1-1.0.6。
  - `build-all.sh 1.19.2 1.20.1` 产物实测：1.19.2 18MB（18786693 字节，sha256 `57d23e3a156967fbe04005180dcaec46975a0824350d8364ce50c9a6b951631a`）；1.20.1 18MB（18819896 字节，sha256 `1e9772a28dedb5b7624c2a6896139a5a183d414e7d6cf90b53b8eba55bc5529e`）。构建日志 `/tmp/aurorian-multiversion-build/1.19.2.log`、`/tmp/aurorian-multiversion-build/1.20.1.log`。
- `--gradle` 测试明细（提交前 `--gradle` 实测，35s）：1.19.2 8s，XML files=15 tests=38 failures=0 errors=0 skipped=0 parse_errors=0（基线 38 匹配）；1.20.1 15s，files=16 tests=40 failures=0 errors=0 skipped=0 parse_errors=0（基线 40 匹配）；1.21.1 5s，files=15 tests=36 failures=0 errors=0 skipped=0 parse_errors=0（基线 36 匹配）。提交后 `--all` 内 Gradle 阶段：1.19.2 22s（`BUILD SUCCESSFUL in 21s`）、1.20.1 8s（`in 7s`）、1.21.1 5s（`in 4s`），三版本均 `OK — full content validation passed (0 warning(s))`；1.21.1 显式执行 `validateRunestoneLayout`（`Runestone layout: OK (20 templates, upstream same-name, outward L-edges)`）与 `validateDungeonLayout`（`Dungeon layout: OK (Darkstone/Moon upstream offsets, templates, and path records)`）。日志 `/tmp/aurorian-multiversion-verify/<ver>-gradle.log`。
- `--gametests`：三版本均输出 `22 GAME TESTS COMPLETE` + `All 22 required tests passed :)`；1.20.1 日志 `MixinTransformerError` 出现 0 次（提交前日志仅有无害的 `canary (version 0.3.3 -> MISSING)` 与 `Missing data pack mod:canary` 提示——Canary 已从 dev runtime 移除，不再加载）。提交后 `--all` 内 GameTest：1.19.2 30s（`BUILD SUCCESSFUL in 29s`，日志时间 14:02:21）、1.20.1 41s（`in 40s`，14:03:06）、1.21.1 15s（`in 15s`，`IN 918.6 ms`，14:03:20）。日志 `/tmp/aurorian-multiversion-verify/<ver>-gametest.log`。
- `--all`：`bash scripts/verify-all.sh --all` 第二次重试 exit 0、总耗时 128.88s，输出 `全部验证通过。`；首次执行在 1.20.1 Gradle 阶段失败（exit 1，总耗时 166.56s）：`versions/1.20.1/build.gradle` 第 5 行应用 `net.minecraftforge.gradle` 时报 `Failed to validate certificate for host 'https://maven.minecraftforge.net/'`（`BUILD FAILED in 2m 27s`），脚本因 `set -e` 中止；当时 `curl -I https://maven.minecraftforge.net/` 返回 HTTP/2 200，判定为瞬时证书/网络问题，与代码改动无关，重试即通过（日志 `/tmp/verify-all-run.log`，重试日志 `/tmp/verify-all-run2.log`）。
- 修复记录（详见 [`archive/minimal-gametest-fixes.md`](archive/minimal-gametest-fixes.md)）：
  - 1.19.2：`agriculture_cropsNeedFarmTileAndSky` 失败根因是 `AurorianCropBlock.canSurvive` 要求 `canSeeSky`（SkyLight≥15），而 GameTest 场地在 y≈-60 地下；最小改动仅把测试方块移到模板原点相对 y+200 的天空位置并 `setDayTime(6000)`，未改生产代码/玩法语义。
  - 1.20.1：GameTest 启动崩溃根因是 dev-only 的 Canary 0.3.3（`canary.mixins.json:chunk.replace_streams.DistanceManagerMixin.replaceStreams`）在 Forge 47.4.10 上注入失败（`MixinTransformerError`）；最小改动仅移除 `runtimeOnly` Canary 依赖，保留 c2mef/geckolib 等其它依赖；发布 jar 本身不包含该 dev mod。
  - 两处改动精确登记在 `scripts/verify-allowlist.json`（`git.provenance` 2 条），`verify-content.py` 据此确认快照其它路径零偏差。
- `build-all.sh` 集成实测（此前实测）：`bash scripts/build-all.sh 1.21.1` 构建后自动调用 `verify-all.sh --jars 1.21.1` 并 PASS（约 9s）；`--skip-verify` 实测为仅构建路径（约 7s）。

## 3. `build-all.sh` 与 `verify-all.sh` 的关系（当前行为）

- 当前 `bash scripts/build-all.sh` **不调用** `scripts/verify-all.sh`；它在每个选定版本 `./gradlew :<ver>:clean :<ver>:build` 成功后自行内联校验 jar 元数据（`mods.toml` / `neoforge.mods.toml`、`modId="theaurorian"`、`version == full_version`），并输出 jar 路径、大小与 sha256。
- `--skip-verify` 跳过上述 jar 元数据校验，只输出基本 jar 信息（路径、大小、sha256）。
- 跨版本资源门禁、Gradle 测试/validator、GameTest 与 jar 校验由 `scripts/verify-all.sh` 承担：`--static`、`--gradle`、`--gametests`、`--jars` 或 `--all`（等价 `--static --gradle --gametests --jars`）。
- 环境变量：`JAVA_HOME`（默认 `/usr/lib/jvm/java-21-openjdk`）、`AURORIAN_BUILD_LOG_DIR`（默认 `/tmp/aurorian-single-source-build`）、`AURORIAN_VERIFY_LOG_DIR`（默认 `/tmp/aurorian-single-source-verify`）、`AURORIAN_C2MEF_JAR`。

旧 multi-version 布局下 `build-all.sh` 构建后自动调用 `verify-all.sh --jars [选定版本...]` 的行为已不再适用（历史记录）。

## 4. 失败路径自测（旧 `verify-content.py` 历史记录）

验证器做过临时负向探针（执行后已清理，最终工作区干净）：

1. 在 `versions/1.19.2/scripts/` 放入未登记脚本 `__verify_probe_unexpected.py` → `scripts.consistency` FAIL；
2. 在 `versions/1.20.1/src/main/resources/assets/theaurorian/textures/block/` 放入未登记 PNG → `resources.normalized_paths` FAIL。

两种情况下 `verify-content.py` 均返回 exit 1；删除探针后恢复 PASS。也可通过版本子集 + `--strict-allowlist` 检查 allowlist 是否有未使用条目。

> 以上为旧 `verify-content.py` 的负向探针历史记录；当前 `--static` 门禁的失败路径自测待验证。

## 5. 使用提示

```bash
# 跨版本静态资源门禁（快速，不调用 Gradle；固定三版本）
bash scripts/verify-all.sh --static

# 单版本 Gradle 测试
bash scripts/verify-all.sh --gradle 1.19.2
bash scripts/verify-all.sh --gradle --offline 1.20.1

# 单版本 GameTest
bash scripts/verify-all.sh --gametests 1.21.1

# 所有阶段（等价 --static --gradle --gametests --jars；需已有 jar，否则先 build-all.sh 或分阶段执行）
bash scripts/verify-all.sh --all
```

> 旧 `python3 scripts/verify-content.py --strict-allowlist` 命令已随脚本删除而失效。
