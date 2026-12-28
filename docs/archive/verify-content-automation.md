# 任务：跨版本内容一致性验证与自动化测试流程（已完成）

- 状态：已完成（2026-12-28）
- 分支/worktree：`multi-version` / `/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-multiversion`
- 版本映射：1.21.1=仓库根，1.19.2=`versions/1.19.2`，1.20.1=`versions/1.20.1`
- 约束：不改版本源码/版本号/`versions/*/build.gradle`；不 push/tag/merge；Gradle 串行前台

## 计划（已执行）

1. 只读实测三版本资源、脚本、语言 key、结构 NBT、构建/测试配置与 jar 基线。
2. 新增 `scripts/verify-content.py`（纯标准库、只读、静态检查 + 可选 `--jars`）与显式 allowlist。
3. 新增 `scripts/verify-all.sh`（静态 / `--gradle` / `--gametests` / `--jars` / `--all`，串行前台）。
4. `scripts/build-all.sh` 默认接入静态验证 + jar 校验，支持 `--skip-verify`。
5. 新增 `docs/verification.md` 并更新 `docs/build-multiversion.md`。
6. 实跑静态、Gradle、GameTest、jar、`--all`、失败路径验证，清理并提交。

## 交付文件

- `scripts/verify-content.py`（可执行，~1700 行，标准库）：allowlist 载入/校验、`validate_resources.py` 运行与统计基线、scripts sha256 一致性、语言 key parity、归一化资源路径清单、tags 命名空间、blockstates/贴图 md5、结构与 NBT 语义门禁、git 溯源、jar 校验。
- `scripts/verify-allowlist.json`：157 条精确条目（scripts 11、lang 1、resources 145），无通配符；`--strict-allowlist` 检查 active 未使用项。
- `scripts/verify-all.sh`（可执行）：串行前台入口；自动 eula（1.19.2/1.20.1 `run/gametest/eula.txt`；1.21.1 `run/eula.txt`）；校验 GameTest 成功日志。
- `scripts/build-all.sh`：构建后默认 `verify-all.sh --jars [选定版本...]`；新增 `--skip-verify`。
- `docs/verification.md`、`docs/build-multiversion.md`（新增“内容一致性验证与自动化测试”章节并链接）。

## 实测结果

### 静态验证

- 三树 `validate_resources.py`：exit 0，`0 warning(s)`；blocks 107 / items 137 / blockstates 107 / item_models 264 / structure_nbt 61；recipes 245/245/225；block_loot 99/99/103；tag_files 122/124/133；json_files 1266/1271/1304。
- 归一化资源路径数 1664/1673/1703；差异 145 条全部已登记（recipes 6、loot 4、tags 126、textures 4、enchantment 2、curios 1、worldgen 1、atlases 1）。
- 1.21.1 legacy `data/theaurorian/recipes/` 26 个 tconstruct 文件（inactive；合并归一化路径比较，不参与 validator recipes 统计）。
- blockstates 107/107/107 md5 全同；PNG 292/296/293，公共 292 md5 全同，4 条路径差异已登记。
- 结构 61/61/61，分布 `_root 1, darkstone 14, gametest 3, moontemple 11, ruins 3, runestone 22, umbratower 2, weepingwillow 5`；non-string Properties=0；三树 BE `minecraft:mob_spawner`=35、错误 id `minecraft:spawner`=0；raw 二进制差异 27 文件仅信息。
- git 溯源：`7ff07f47^{tree}` == `HEAD:versions/1.19.2`，`8cc661be^{tree}` == `HEAD:versions/1.20.1`。
- `--jars`：2202/2218/2253 条目，重复 0、pyc 0，metadata version 匹配（`META-INF/mods.toml` / `neoforge.mods.toml`）。
- `bash scripts/verify-all.sh` / `--jars` / `--strict-allowlist` 均 PASS；子集与参数错误（exit 2）验证通过。

### Gradle / JUnit / validator

- `bash scripts/verify-all.sh --gradle` PASS（静态 20s 左右 + 三版本 Gradle）：
  - 1.19.2：16s，XML tests=38 failures=0 errors=0；
  - 1.20.1：10s，XML tests=40 failures=0 errors=0；
  - 1.21.1：5s，XML tests=36 failures=0 errors=0；Runestone layout OK、Dungeon layout OK。
- 另手动 `cleanTest test validateResources ... --no-build-cache` 强制实跑：1.19.2 10s 38/0/0，1.20.1 8s 40/0/0，1.21.1 11s 36/0/0。

### GameTest（22 required）

- `1.21.1`：**PASS 22/22**，`========= 22 GAME TESTS COMPLETE IN 857.4 ms` + `All 22 required tests passed :)`；单版本脚本耗时 444s（首次启动/构建开销）。日志 `/tmp/aurorian-multiversion-verify/1.21.1-gametest.log`。
- `1.19.2`：**FAIL**（两次复现）：`agriculture_cropsneedfarmtileandsky` — `lavender should survive on aurorian farm tile with sky`；22 个测试中 1 个失败。1.19.2 的 `AurorianCropBlock.canSurvive` 要求 `canSeeSky`，其 GameTest 未像 1.20.1/1.21.1 那样设置当天时间/环境；按约束不改版本源码。日志 `/tmp/aurorian-multiversion-verify/1.19.2-gametest.log`。
- `1.20.1`：**FAIL**：服务端启动崩溃 `MixinTransformerError`，`canary.mixins.json:chunk.replace_streams.DistanceManagerMixin` 的 `replaceStreams` 注入失败（47.4.10 + Canary 0.3.3，Canary 为 1.20.1 build.gradle 的 dev runtimeOnly 优化 mod）；c2mef 已就绪、eula 已写入。按约束不改 build.gradle。日志 `/tmp/aurorian-multiversion-verify/1.20.1-gametest.log`。
- `--all` 集成实跑：静态+jars+Gradle 三版本 PASS，随后在 1.19.2 GameTest fail-fast 退出 1（总耗时约 3m51s）。

### build-all 集成

- `bash scripts/build-all.sh 1.21.1`：构建 + 自动 `verify-all.sh --jars 1.21.1` PASS（约 9s）。
- `bash scripts/build-all.sh --skip-verify 1.21.1`：跳过验证仅构建 PASS（约 7s）。
- 两次帮助输出正常（`build-all --help` 38 行；`verify-all --help` 53 行）；`bash -n`、`py_compile`、`git diff --check` 通过。

### 失败路径验证

- 临时在 `versions/1.19.2/scripts/` 放未登记脚本 + 在 `versions/1.20.1/src/main/resources/assets/theaurorian/textures/block/` 放未登记 PNG；`verify-content.py` 返回 exit 1，分别报 `scripts.consistency` 与 `resources.normalized_paths` 未登记差异；删除探针后恢复 PASS（临时文件已清理）。

## 实测修正与重要发现

- 提示中的贴图数量 293/294/292 与实际不符：实际 PNG 为 1.19.2=292、1.20.1=296、1.21.1=293（公共 292）。
- 三树 BE id 实际全部是 `minecraft:mob_spawner`（35 个），错误 id `minecraft:spawner` 为 0；`minecraft:spawner` 仅作为 palette 方块名出现（13 项），不能把该字符串全局判错。
- 1.21.1 同时存在 active `recipe/`（225）与 legacy `recipes/`（26 tconstruct）；路径比较把 legacy 并入归一化 recipe，因此 1.19/1.20 的 26 个 TConstruct 路径与 legacy 抵消，仅 6 个新增 active 配方显示为 1.21.1-only。
- 跨版本 recipe/loot/advancement schema 与部分语义（如 1.20 sheep 只掉白羊毛、1.21 tallgrass 掉落变化）存在真实差异；本验证只做路径清单与 NBT/贴图/blockstate/语言 key 等轻量门禁，不做全量语义相等。
- 1.21.1 `validateDungeonLayout` 未挂到 `test/check`，verify-all 显式调用；旧线没有该任务/脚本，不可复制。
- 1.19.2 无历史 GameTest 日志；实测失败。1.20.1 历史曾通过但当前依赖组合在 GameTest 启动崩溃。

## 未决事项

- 1.19.2 GameTest `agriculture_cropsneedfarmtileandsky` 失败（需版本源码/测试修复，超出本次不改源码约束）。
- 1.20.1 GameTest Canary mixin 注入崩溃（需调整 dev runtime 依赖或 Canary 版本，超出本次不改 build.gradle 约束）。
- 跨树文本/模型/战利品语义的自动 equality 检查未实现（按任务允许范围仅做路径与轻量语义门禁）。

## 清理

- 报告/日志/强制测试输出均在 `/tmp/aurorian-multiversion-verify`、`/tmp/aurorian-verify-*`。
- `run/`、`versions/*/run/`、eula、crash-reports、pycache 均被 gitignore；接口探针已删除；`scripts/__pycache__` 已清理。
- 未修改 `versions/*` 源码/build.gradle/gradle.properties；未触碰其它工作树；未 push/tag/merge。
