# 内容一致性验证与自动化测试流程

本页说明 `multi-version` 单分支多版本 worktree（1.19.2 / 1.20.1 / 1.21.1）的静态内容一致性验证与自动化测试入口。
构建本身见 [`build-multiversion.md`](build-multiversion.md)。

| 版本 | 工程目录 | 默认 JDK | JUnit 基线 | GameTest 基线 |
| --- | --- | --- | ---: | ---: |
| 1.19.2 | `versions/1.19.2/` | `/usr/lib/jvm/zulu-17`（`JAVA_HOME_1192`） | 38 | 22 |
| 1.20.1 | `versions/1.20.1/` | `/usr/lib/jvm/zulu-17`（`JAVA_HOME_1201`） | 40 | 22 |
| 1.21.1 | 仓库根目录 | `/usr/lib/jvm/java-21-openjdk`（`JAVA_HOME_1211`） | 36 | 22 |

> 所有 Gradle 调用必须**串行、前台**执行：三个工程共享 `~/.gradle`，三个 `gradle.properties` 均为 `org.gradle.daemon=false`。
> 不要使用 `nohup` / `&` / `setsid`，也不要同时运行多个版本。

## 1. 静态验证：`scripts/verify-content.py`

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
| `git.provenance` | 当 git 与对象可用时，验证 `HEAD:versions/1.19.2 == 7ff07f47^{tree}`、`HEAD:versions/1.20.1 == 8cc661be^{tree}`；对象缺失（fresh clone）WARN/SKIP，不失败。 |
| `jars.metadata` | 仅 `--jars`：定位 `build/libs/theaurorian-<mod_version>.jar`（回退按版本号搜索），检查 zip 完整性、条目数、重复条目=0、`.pyc/.pyo/__pycache__`=0、`mods.toml`/`neoforge.mods.toml` 路径、`modId=theaurorian`、`version == mod_version`。 |
| `allowlist.usage` | 统计 allowlist 使用情况；`--strict-allowlist` 下 active 且未使用的条目 FAIL，否则仅 WARN。 |

### 1.2 Allowlist

文件：`scripts/verify-allowlist.json`。当前共 **157** 条，全部是精确路径 / 精确版本集合，无通配符：

- `scripts.consistency`：11 条（9 个仅根 1.21.1 脚本，2 个允许 1.21.1 与旧线不同的共享脚本）。
- `lang.keys`：1 条（`item.theaurorian.keepers_amulet.desc` 仅 1.19.2）。
- `resources.normalized_paths`：145 条：recipes 6、loot 4、tags 126、textures 4、enchantment 2、curios 1、worldgen 1、assets_other/atlases 1。

每条包含 `id`、`check`、`path`、`versions`、`reason`、`ref`（scripts 条目另有 `kind`）。新增/未登记差异会使 `resources.normalized_paths` / `scripts.consistency` / `lang.keys` 失败；`--strict-allowlist` 还能发现已过期的 allowlist 条目。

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
- `git.provenance`：`7ff07f47^{tree}` 与 `HEAD:versions/1.19.2` 一致；`8cc661be^{tree}` 与 `HEAD:versions/1.20.1` 一致。
- `--jars`：三 jar 条目数 2202 / 2218 / 2253，重复条目 0、`.pyc` 0；metadata version 与 `mod_version` 一致。

### 1.4 已知可接受差异（Allowlist 原因摘要）

- **数据目录单复数**：旧线 `recipes`、`loot_tables`、`advancements`、`structures`、`tags/items` 对齐到 1.21.1 的 `recipe`、`loot_table`、`advancement`、`structure`、`tags/item`。
- **配方**：1.21.1 新增 6 个 active 配方；旧线多 26 个 TConstruct 配方（1.21.1 以 legacy `recipes/` 死数据形式保留）；因此归一化后 active/legacy 路径集合只出现 6 条 1.21.1-only 差异。1.19.2/1.20.1 的 245 个配方逐字节相同。
- **Loot**：1.21.1 block loot 多 4 个（`aurorian_portal`、`boss_spawner`、`fog_wall`、`moon_temple_stairs`）；1.20.1 另有 `worldgen/template_pool/ruined_house.json`。
- **标签**：旧线 `forge:` → 1.21.1 `c:`（路径比较时把 `data/forge/tags` 归一化为 `data/c/tags`）；平台标签在版本间非 1:1 重命名，126 条路径差异逐条登记；1.20.1 有额外 Forge 兼容标签，1.19.2 有 `forge:tools/*`、`forge:ore_bearing_ground/*` 等独有标签；1.21.1 有 main `c:` 材料标签与 `minecraft:tags/entity_type` 标签。
- **贴图路径（4 条）**：`entity/aurorian_sheep.png`、`entity/aurorian_sheep_fur.png`、`models/armor/aurorianslimeboots.png` 仅 1.20.1；`block/aurorian_grass_light_side.png` 仅 1.20.1+1.21.1（1.19.2 缺）。公共贴图 md5 全同。
- **其他资源**：`assets/theaurorian/atlases/blocks.json` 仅 1.20.1+1.21.1；`data/theaurorian/enchantment/{lightning,lightning_resistance}.json` 仅 1.21.1；`data/theaurorian/curios/slots/necklace.json` 仅 1.20.1+1.21.1。
- **语言 key**：唯一跨树 key 差异是 `item.theaurorian.keepers_amulet.desc` 仅 1.19.2（三语种均如此）。语言**值**存在已知差异（1.20.1 重译、1.19.2 西语旧文案等），未纳入自动化 equality 检查。
- **不比较的内容层差异（已知，非路径清单范围）**：1.21 的 recipe/loot/advancement schema 全量迁移、1.20.1 的 loot sheep/dungeon_keeper 语义差异、1.19.2/1.20.1/1.21.1 模型 JSON 归一化后的少量 loader/`gui_light`/`render_type` 差异、patchouli 4 页文案、NBT 二进制与 palette 细节。这些差异由各树 `validate_resources.py` + JUnit 内部一致性测试覆盖，不做跨树字节相等。
- **实测修正**：三树 BE id 实际全部是 `minecraft:mob_spawner`（35 个），错误 id `minecraft:spawner` 为 0；`minecraft:spawner` 只作为 palette 方块名出现（13 项）。贴图 PNG 实测数量为 292/296/293（不是 293/294/292）。

## 2. 自动化测试流程：`scripts/verify-all.sh`

```bash
bash scripts/verify-all.sh                    # 默认：仅静态
bash scripts/verify-all.sh --gradle           # 静态 + Gradle 测试/validator
bash scripts/verify-all.sh --gametests        # 静态 + GameTest
bash scripts/verify-all.sh --jars             # 静态 + jar 校验
bash scripts/verify-all.sh --all              # 静态 + Gradle + GameTest + jar
bash scripts/verify-all.sh --offline 1.20.1 1.21.1
bash scripts/verify-all.sh --help
```

- 版本参数可放在任意位置，默认 `1.19.2 1.20.1 1.21.1`；重复版本会去重。
- 阶段顺序固定：静态（含 `--jars` 时）→ Gradle 测试/validator → GameTest。**任一步失败即停止并退出非零**。
- `--gradle` 命令：
  - 1.19.2 / 1.20.1：`JAVA_HOME=<...> sh ./gradlew test validateResources --console=plain`
  - 1.21.1：`JAVA_HOME=<...> sh ./gradlew test validateResources validateRunestoneLayout validateDungeonLayout --console=plain`
  - `validateDungeonLayout` 未挂到 `test`/`check`/`build`，必须显式调用。
  - 成功后解析 `build/test-results/test/TEST-*.xml` 打印 `files/tests/failures/errors/skipped`，并与基线 38/40/36 对比（仅提示，不把计数不匹配作为失败条件；Gradle exit 非 0 或 XML 中 failures/errors 非 0 才失败）。
- `--gametests`：
  - 自动创建 ignored 的 eula 文件：1.19.2/1.20.1 为 `versions/<ver>/run/gametest/eula.txt`，1.21.1 为根 `run/eula.txt`；写入 `eula=true`。
  - 命令：`sh ./gradlew runGameTestServer --console=plain`（选择 `--offline` 时追加）。
  - 除 exit 0 外还校验日志包含 `GAME TESTS COMPLETE` 与 `All 22 required tests passed`，并拒绝 EULA 未接受/`required tests failed`/`Game test server crashed` 的假绿。
  - 工作目录：1.19.2/1.20.1 为 `versions/<ver>/run/gametest/`；1.21.1 为根 `run/`（MDG 默认，所有 run 共用）。这些目录均被 `.gitignore` 忽略。
  - GameTestServer 不是 DedicatedServer，不监听服务端口；仍要求串行执行，避免共享世界/日志目录冲突，脚本不修改 `build.gradle`，也不改 `server.properties`。
- JDK 默认/覆盖变量见上表（`JAVA_HOME_1192/1201/1211`）。
- 1.20.1 在执行 `--gradle`/`--gametests` 前检查 `versions/1.20.1/libs/c2mef-0.2.0.jar`，支持 `AURORIAN_C2MEF_JAR` 自动复制（与 `build-all.sh` 语义一致）；缺失时报错退出。
- 1.19.2 统一用 `sh ./gradlew`（`gradlew` 无执行位）；默认不加 `--offline`（首次可能需要联网）。
- 日志/报告目录：`AURORIAN_VERIFY_LOG_DIR`，默认 `/tmp/aurorian-multiversion-verify/`：
  - `report.json`、`report.md`：静态验证报告。
  - `<ver>-gradle.log`、`<ver>-gametest.log`：完整终端输出（同时 tee 到终端）。
- 退出码：`0` 通过；`1` 检查/测试失败；`2` 参数错误。

### 2.1 实测结果（2026-12-28，前台串行）

| 阶段 | 结果 | 备注 / 耗时 |
| --- | --- | --- |
| `bash scripts/verify-all.sh` | PASS | 静态 11 项 PASS（未指定 `--jars` 时 `jars.metadata` 为 SKIP），报告 `/tmp/aurorian-multiversion-verify/report.md` |
| `--jars` | PASS | 2202 / 2218 / 2253 条目；重复 0、pyc 0、metadata version 匹配 |
| `--gradle` | PASS | 1.19.2 16s（38）、1.20.1 10s（40）、1.21.1 5s（36）；三版本 validator 均 exit 0（1.21.1 含 Runestone/Dungeon layout）。另手动 `cleanTest ... --no-build-cache` 强制实跑：1.19.2 10s 38/0/0，1.20.1 8s 40/0/0，1.21.1 11s 36/0/0。 |
| `--gametests 1.21.1` | PASS | 22/22，`GAME TESTS COMPLETE` + `All 22 required tests passed`；脚本单版本耗时 444s（含首次启动/构建开销）。 |
| `--gametests 1.19.2` | **FAIL（实测遗留）** | GameTest 跑完 22 个，1 个失败：`agriculture_cropsneedfarmtileandsky` — `lavender should survive on aurorian farm tile with sky`（两次复现）。1.19.2 快照的 `AurorianCropBlock.canSurvive` 要求 `canSeeSky`，其 GameTest 未像 1.20.1/1.21.1 那样先 `setDayTime`/更新环境；按任务约束不改版本源码，保留真实失败。 |
| `--gametests 1.20.1` | **FAIL（实测遗留）** | 服务端启动阶段崩溃：`MixinTransformerError` / `canary.mixins.json:chunk.replace_streams.DistanceManagerMixin` 的 `replaceStreams` 注入失败（47.4.10 + `canary-665658:5089991`，Canary 为 1.20.1 `build.gradle` 的 dev runtimeOnly 优化 mod；c2mef 已就绪、eula 已写入）。按约束不改 `versions/1.20.1/build.gradle`，保留真实失败。 |
| `--all` | 见阶段说明 | 静态+jars+Gradle 均可通过；默认全量会在 1.19.2 GameTest 按 fail-fast 停止。可分别用单版本参数复现上述结果。 |

- `--all` 集成实跑（默认三版本）：静态+jars+Gradle 三版本全部 PASS，随后按 fail-fast 在 1.19.2 GameTest 停止并退出 1（总耗时约 3m51s）。
- `build-all.sh` 集成实跑（1.21.1）：`bash scripts/build-all.sh 1.21.1` 构建后自动调用 `verify-all.sh --jars 1.21.1` 并 PASS（约 9s）；`--skip-verify` 实测为仅构建路径（约 7s）。

> 失败日志位置：`/tmp/aurorian-multiversion-verify/1.19.2-gametest.log`、
> `/tmp/aurorian-multiversion-verify/1.20.1-gametest.log`。
> 1.19.2 的 NBT/资源/单元测试均通过；上述为 GameTest 层遗留问题，脚本会如实返回非零而不是伪造通过。

## 3. `build-all.sh` 集成

`bash scripts/build-all.sh` 构建成功后在原有汇总之后默认执行：

```bash
bash scripts/verify-all.sh --jars [选定版本...]
```

即静态一致性验证 + jar 校验；只验证本次选中的版本子集。任一版本验证失败则 `build-all.sh` 非零退出。仅构建可加 `--skip-verify`：

```bash
bash scripts/build-all.sh --skip-verify 1.19.2
```

原有 `--offline`、版本参数、`JAVA_HOME_*`、`AURORIAN_BUILD_LOG_DIR`、`AURORIAN_C2MEF_JAR` 行为保持不变。

## 4. 失败路径自测

验证器做过临时负向探针（执行后已清理，最终工作区干净）：

1. 在 `versions/1.19.2/scripts/` 放入未登记脚本 `__verify_probe_unexpected.py` → `scripts.consistency` FAIL；
2. 在 `versions/1.20.1/src/main/resources/assets/theaurorian/textures/block/` 放入未登记 PNG → `resources.normalized_paths` FAIL。

两种情况下 `verify-content.py` 均返回 exit 1；删除探针后恢复 PASS。也可通过版本子集 + `--strict-allowlist` 检查 allowlist 是否有未使用条目。

## 5. 使用提示

```bash
# 仅静态（CI 快速门禁；strict 直接传给 verify-content.py）
python3 scripts/verify-content.py --strict-allowlist

# 单版本 Gradle 测试
bash scripts/verify-all.sh --gradle 1.19.2
bash scripts/verify-all.sh --gradle --offline 1.20.1

# 单版本 GameTest（当前仅 1.21.1 实测通过；其余见上）
bash scripts/verify-all.sh --gametests 1.21.1

# 所有阶段（需已有 jar；否则先 build-all --skip-verify 或去掉 --all 的 --jars 分阶段）
bash scripts/verify-all.sh --all
```
