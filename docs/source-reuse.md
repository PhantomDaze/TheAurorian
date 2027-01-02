# 源码复用重构（single-source 分支）

本文记录 `single-source` 分支从“整文件条件分支”到“共享实现 + 局部条件 + 节点本地源码”的重构策略、指标与验证结果。
基线提交：`82e96891`（阶段 2 单源码迁移）；重构完成提交见文末。

## 目标与约束

- 用户目标：**源码尽量重用**，共享源码以真正共用的逻辑为主，仅在不可避免的局部差异处使用 Stonecutter 条件；不为“单文件”把三份原文塞进条件块。
- 硬约束：三版本（1.19.2 Forge / 1.20.1 Forge / 1.21.1 NeoForge）行为、资源、测试断言、测试数量与 GameTest 结果完全一致；版本号保持 `1.19.2-2.7.8-fix1` / `1.20.1-1.0.8-fix1` / `1.21.1-1.0.8-fix1`。

## 复用分层与边界

| 层 | 位置 | 规则 |
| --- | --- | --- |
| 纯共享源码 | `src/main/java`（无 `//?`） | 三版逐行共用，不写条件。 |
| 共享实现 + 局部条件 | `src/main/java`（含 `//?` 但 package/import/类主体在条件外） | 只有 API 差异的 import、字段/方法签名、小语句/表达式用局部 `//? if`；共享逻辑/数据/helper 只维护一份。 |
| 单版本/无共享价值源码 | `versions/<node>/src/main/java` | 只在对应节点编译（1.20.1 的 11 个实体 Model、1.21.1 的 9 个网络/能力/树/结构辅助类）；不写任何 `//?`。 |
| 两版本存在性守卫 | `src/main/java`（3 个文件） | 文件在第三版本不存在时的最小守卫，内部已是共享体 + 局部条件（见“已知遗留”）。 |
| 共享适配 helper | `src/main/java/shiroroku/theaurorian/Util/ResourceUtil.java` | 统一 `ResourceLocation` 构造语义。 |

### 关键实践

- **自动三路对齐（小/中差异）**：对差异 ≤60 行的三版本文件，用临时脚本把三版激活体按行对齐为“共享行 + 仅差异行的局部条件”，并在生成后按版本展开校验代码等价。共自动转换 194 个文件（差异 ≤20 行 148 个、21–60 行 46 个）。
- **纯注释分支陷阱**：Stonecutter 0.6.2 的 stitcher 会把“分支内全是注释或为空”的分支视为被注释掉的代码，剥离注释符（`//`、`/** */`），导致编译失败。重构中统一把纯注释提升为共享注释，条件分支内至少保留一行代码。
- **条件链折叠**：对三版本激活内容完全相同的条件链自动折叠（共 21 处）；引入 `ResourceUtil` 后又消除了 35 处纯 `ResourceLocation` API 差异块。
- **公开注册表字段类型保持**：`ItemRegistry` / `BlockRegistry` 的公开字段类型必须保持 `<1.21` 的 `RegistryObject<T>` 与 1.21.1 的 `DeferredHolder<T, T>`。做法是字段按版本成组声明为 blank final，注册表达式/注册顺序在共享 `static` 块中只维护一份；`ItemRegistry` 134 个物品注册表达式全部单份（条件指令 439→52，文件 920→684 行）。
- **同文件 helper 提取**：大型差异文件优先提取共享数据表、工厂、私有方法（如 `ItemRegistry.createItemRegistry/applyTab/armorProp/foodBuilder/spawnEgg`、`BlockRegistry.createBlockRegister/stair/glassBlock`、`MaterialTiers.TierData/buildTier`、`DataGen*` 的 tag/loot helper、结构类的 `posOf/nbtOf/setChestLoot`、`EventsClient` 的渲染层数据表、`AurorianGameTests` 的 3 个测试 helper 等），仅让局部条件包住版本 API 调用。
- **节点本地源集**：20 个单版本独有文件迁入 `versions/<node>/src/main/java`（1.20.1 11 个 Model，1.21.1 9 个文件），使用 Stonecutter 节点本地源集正常编译，不再以 `//? if` 包装空分支。
- **测试源码**：`DatapackSmokeTest`（830→487 行）与 `PortContentCategoriesTest`（1817→687 行）合并为共享测试类 + 局部条件；所有 `@Test`/`@Nested` 方法与断言保持原样（当时 JUnit 38/40/36；2026-12-29 新增测试后为 55/57/53）。

## 构建/测试基础设施改动（`build.gradle`）

1. `prepareTestProject` 条件解析器重写为支持**嵌套条件**、`forge`/`neoforge` 常量、`&&`/`||`/`!`/括号，以及 `//?} else if ... {` 链；与 chiseled 激活结果一致。
2. `prepareTestProject` 现在同时收录：
   - 根共享源码按当前节点激活后的文件（`src/main/java`）；
   - 节点本地 `versions/<node>/src/main/java`（原样复制）；
   - 节点本地 `versions/<node>/src/test/java`（复制到物化工作区 `src/test/java`）。
3. 增加**重复 FQN 守卫**：同一相对路径不得同时存在于共享 `src/main/java` 与节点本地 `src/main/java`，否则 `prepareTestProject` 直接抛错。
4. 源集显式化：`sourceSets.main.java = [build/chiseledSrc/main/java, versions/<node>/src/main/java]`，test 同理；并校验节点本地目录不会误指向根共享源码。

## 共享 helper

- `shiroroku.theaurorian.Util.ResourceUtil`
  - `id(path)` / `id(namespace, path)`：等价两参 `new ResourceLocation(ns, path)` / 1.21 `ResourceLocation.fromNamespaceAndPath(ns, path)`；`id(path)` 使用 `TheAurorian.MODID` 命名空间。
  - `parse(location)`：等价单参 `new ResourceLocation(location)` / 1.21 `ResourceLocation.parse(...)` / `withDefaultNamespace(...)`（注意不带冒号时为 `minecraft` 命名空间）。
  - 已用于 60 个共享源码文件，替换原 `new ResourceLocation(...)` 与 `fromNamespaceAndPath(...)`。
- 同文件 helper（不新增跨文件类，避免并行写入冲突与隐式耦合）：
  - `ItemRegistry`：`createItemRegistry`、`applyTab`、`armorProp`、`foodBuilder`、`meat`、`spawnEgg`、`OP_ADD/OP_MULTIPLY_BASE`、`SLOT_*`、盔甲耐久常量；
  - `BlockRegistry`：`createBlockRegister`、`props`、`flower`、`stair`、`silentwoodSapling/weepingWillowSapling/mushroomSapling`、`glassBlock`、`moonSand`、`AurorianBlockItem/AurorianTorchItem`；
  - `MaterialTiers`：`TierData` + `buildTier`；`MaterialTiers`/`CreativeTabRegistry`/`StructureRegistry`/`FluidRegistry` 等保留局部 API 条件；
  - `DataGenBlocksLoot/Tags`、`DataGenItemsTags`：loot/tag 分组与 copy helper；
  - `Runestone/Darkstone/MoonTemple/SingleTemplate` 结构类：`posOf/nbtOf/maySetLoot/setChestLoot/boundingBoxOf` 等共享布局/序列化 helper；
  - `EventsClient`：渲染层数据表 `RenderLayerEntry/RENDER_LAYERS` 与颜色/时长 helper；
  - `AurorianPortal`/`AurorianPortalTeleporter`：等级/维度/坐标缩放/PortalInfo helper；
  - `LevelRendererMixin`：旋转/顶点/GL 状态 helper；
  - `AurorianGameTests`：`assertKnightGear`、`mineBlockAsMockPlayer`、`locatorDungeon`。

## 指标 before / after

口径（见 `/tmp/metrics2.py`，同一脚本对比 HEAD 快照与本工作树）：
- “维护源码非空代码行”= 仓库内实际保存的非空代码行（去注释，不含 `//?` 指令）；
- “三版本激活编译行数之和”= 各节点共享激活体 + 该节点本地源集的行数之和；
- “复用因子”= 三版本激活行数之和 / 维护源码行数（越大表示同一份维护源码被更多版本复用）；
- 条件指令行 = 以 `//?` 开头的控制行（局部条件标记比整文件条件多，属预期）。

| 指标 | Before (82e96891) | After |
| --- | ---: | ---: |
| `src/main/java` 共享文件总数 | 270 | 251 |
| 纯共享（无 `//?`）文件 | 34 | 40 |
| **整文件条件包装文件** | **236** | **3**（均为两版本存在性守卫，见下） |
| 共享 + 局部条件文件 | 0 | 208 |
| 节点本地文件（`versions/*/src/main/java`） | 0 | 20（1.20.1: 11，1.21.1: 9） |
| 条件指令行 | 797 | 4055 |
| 仓库维护源码原始行数 | 48,682 | 27,676（-43.1%） |
| 维护源码非空代码行（含节点本地） | 39,579 | 20,788（-47.5%） |
| 三版本激活编译行数之和 | 47,344 | 49,147（+3.8%，来自新增 import 与 helper 脚手架） |
| **复用因子（激活行/维护行）** | **1.196** | **2.364** |
| 复用带来的额外编译行（激活行 - 维护行） | 7,765 | 28,359 |
| 1.19.2 激活文件 / 行 | 249 / 15,341 | 250 / 15,980 |
| 1.20.1 激活文件 / 行 | 261 / 16,069 | 262 / 16,695 |
| 1.21.1 激活文件 / 行 | 257 / 15,934 | 258 / 16,472 |
| Test 条件文件（整文件 → 局部条件） | 2（整文件） | 2（局部条件，0 整文件） |

代表性文件前后（原始行数 / 条件指令数）：

| 文件 | Before | After |
| --- | --- | --- |
| `Blocks/AurorianTorchBlock.java` | 73 行 / 3 | 39 行 / 3 |
| `Items/BaseAurorianSword.java` | 87 行 / 3 | 68 行 / 18 |
| `Registry/BlockRegistry.java` | 787 行 / 4 | 644 行 / 74（104 个方块注册表达式单份，按版本声明字段类型 + 共享 static 块） |
| `Registry/ItemRegistry.java` | 806 行 / 4 | 684 行 / 52（134 个物品注册表达式单份） |
| `DataGen/DataGenBlocksTags.java` | 851 行 / 4 | 598 行 / 77 |
| `World/Structure/RunestoneDungeonStructure.java` | 972 行 / 4 | 395 行 / 26 |
| `GameTests/AurorianGameTests.java` | 1253 行 / 4 | 517 行 / 31 |
| `src/test/.../DatapackSmokeTest.java` | 830 行 / 4 | 487 行 / 25 |
| `src/test/.../PortContentCategoriesTest.java` | 1817 行 / 4 | 687 行 / 45 |
| `Blocks/EmptyRecipeInput.java` | 31 行 / 2（共享条件） | 29 行 / 0（迁至 `versions/1.21.1/src/main/java`） |
| `Entities/AurorianHumanoidModel.java` | 83 行 / 2（共享条件） | 81 行 / 0（迁至 `versions/1.20.1/src/main/java`） |

### 自动转换与并行重构拆分

- 自动阶段：194 个 ≤60 行差异文件（含 6 个 import-only），三路行对齐 + 激活体等价校验；21 处等价条件链折叠；`ResourceUtil` 替换 60 个文件。
- 并行阶段（Workflow，11 个 agent，文件写入范围互不重叠）：`ItemRegistry`、`BlockRegistry`、`MaterialTiers`+`CreativeTabRegistry`、3 个 DataGen、Runestone+Darkstone、MoonTemple+SingleTemplate、Portal/BossSpawner、EventsClient/KeepersBow/LevelRendererMixin、DungeonSlime/ RabbitModel/DungeonLocator/LocatorNetwork、AurorianGameTests、2 个测试源文件。
- 语义等价验证：对自动转换/局部化文件运行 `equiv_check.py` 对比 HEAD 激活源码（去注释/空白/import，并规范化 `ResourceUtil` 调用）；提取 helper 的文件由 agent 以展开 helper、比较注册顺序/字段顺序/字符串字面量多重集、javac 解析等方式验证；集成后再由三版本编译、JUnit、GameTest、validator 全量兜底。

## 构建与验证（最终状态实测）

环境：`JAVA_HOME=/usr/lib/jvm/java-21-openjdk`（Gradle 8.14.3；节点 toolchain 17/17/21）；全部 Gradle 调用前台串行（`--console=plain --no-parallel`）。

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
AURORIAN_BUILD_LOG_DIR=/tmp/aurorian-single-source-build \
  bash scripts/build-all.sh
AURORIAN_VERIFY_LOG_DIR=/tmp/aurorian-single-source-verify \
  bash scripts/verify-all.sh --all
```

### 三节点 clean build（`scripts/build-all.sh`）

| 版本 | 耗时 | jar | 大小 | sha256 | 元数据 |
| --- | ---: | --- | ---: | --- | --- |
| 1.19.2 | 31s | `versions/1.19.2/build/libs/theaurorian-1.19.2-2.7.8.jar` | 18MB / 18,810,992 B | `0f5b5a90e2db2b8e24be8fe326df13a972b0369df84cb7b0c2388e2d7fc54264` | `META-INF/mods.toml` 通过 |
| 1.20.1 | 31s | `versions/1.20.1/build/libs/theaurorian-1.20.1-1.0.8.jar` | 18MB / 18,841,866 B | `0d092f8f488967ae4940d21a038d8bb98de654d6338c3505ca4e249f1e6f2c4b` | `META-INF/mods.toml` 通过 |
| 1.21.1 | 19s | `versions/1.21.1/build/libs/theaurorian-1.21.1-1.0.8.jar` | 18MB / 18,785,405 B | `138e233c7badfd844e834f31907bc8ba6e3422524f4130b82e6000a4d4bac35d` | `META-INF/neoforge.mods.toml` 通过 |

日志：`/tmp/issue1-hollow-spawn-build.log`（2027-01-01 Hollow `checkSpawn` 改为地表条件后 clean build；节点日志 `/tmp/aurorian-single-source-build/<ver>.log`）。

### `scripts/verify-all.sh --all`

| 检查 | 1.19.2 | 1.20.1 | 1.21.1 |
| --- | --- | --- | --- |
| JUnit（XML 统计） | 55 tests / 19 files，0 fail/error/skip | 57 / 20，0 fail | 53 / 19，0 fail |
| `validateResources` | PASS，0 warning(s) | PASS，0 warning(s) | PASS，0 warning(s) |
| layout 校验 | — | — | Runestone OK（20 templates）、Dungeon OK（Darkstone/Moon offsets） |
| GameTest | 28/28 | 28/28 | 28/28 |
| jar 校验 | entries=2239, dups=0, refmap 存在 | entries=2246, dups=0, refmap 存在 | entries=2281, dups=0（NeoForge 无 refmap） |

日志：`/tmp/aurorian-single-source-verify/`（`<ver>-gradle.log`、`<ver>-gametest.log`、`jars.log`），完整输出 `/tmp/issue1-hollow-spawn-verify-all.log`。退出码 0，全部验证通过；本轮 `:test` 为 UP-TO-DATE（由本轮 clean build 执行并生成 XML，JUnit 统计与上表一致）。

## 已知遗留与“不宜再共用”说明

1. **3 个两版本存在性守卫文件**（统计中的“3 个整文件条件”）：
   - `Items/DungeonLocatorClient.java`、`Network/LocatorNetwork.java`：仅 1.19.2/1.20.1 存在（1.21.1 网络 API 已重写为 `Network/*` 新类）；保留 `//? if <1.21 {` 最小守卫，内部两版共享体无复制。
   - `Registry/CreativeTabRegistry.java`：仅 1.20.1/1.21.1 存在（1.19.2 无该类）；保留 `//? if >=1.20.1 {` 守卫，内部共享体 + 局部条件。
   - 这 3 个不是“三份原文塞条件块”，且无更优共享边界（除重复到两个节点本地外）。
2. **公开注册表字段类型**：`ItemRegistry`/`BlockRegistry` 的字段公开类型因 Forge/NeoForge 的 holder 类型不同必须逐字段声明类型；当前用版本成组声明 + 共享 static 块把注册数据/表达式单份化。只要仍需保持公开字段类型，字段声明处无法完全消除版本条件。
3. **`Entities/Passive/AurorianRabbitEntityModel.java`**：1.19.2/1.21.1 共享 vanilla `RabbitModel` 实现；1.20.1 是继承 `EntityModel` 的完整自定义网格/渲染实现，继承体系与渲染逻辑结构性不同，保留为局部 1.20.1 条件块（未迁节点本地，因共享 FQN 不能与节点本地并存，且类壳/常量仍可共享）。
4. **`MaterialTiers`**：tier 数据表三版共享；1.21.1 的 `DeferredRegister`/`Holder<ArmorMaterial>` 接线方式与 Forge 差异较大，保留 1.21.1 分支块。
5. **DataGen/结构类**：仍有版本专属 tag 命名空间（forge vs c）、`Codec`/`MapCodec`、结构生成/序列化 API 差异，均以平铺局部条件隔离；布局算法与数据表已共享。1.21.1 layout 校验脚本依赖的标识/偏移/模板名保持不变。
6. **测试 `PortContentCategoriesTest` 1.19.2**：私有 helper 声明顺序与 1.20.1/1.21.1 统一后，1.19.2 激活代码行多重集与原版一致（545=545），测试方法与断言数量/顺序不变；属无语义差异。
7. **条件指令行增加（797→4055）**：整文件 3 份复制被拆成大量局部条件标记，指令行增加是预期代价；仓库维护代码行减少 43%–47%、复用因子 1.20→2.36。
8. **`ResourceUtil` 语义**：单参调用必须用 `parse(...)`（旧 `new ResourceLocation(String)` / 1.21 `withDefaultNamespace`），两参调用用 `id(ns, path)`；后续新增源码请遵循此规则。
9. **`'\\'` 字面量**：Stonecutter 0.6.2 词法问题仍在，条件文件中请继续使用 `'\134'` 或 `(char) 92`。
