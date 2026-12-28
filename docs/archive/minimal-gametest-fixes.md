# 任务：最小修复 1.19.2 / 1.20.1 快照 GameTest 问题（已完成）

- 状态：已完成（2026-12-28）
- 分支/worktree：`multi-version` / `/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-multiversion`
- 版本映射：1.21.1=仓库根，1.19.2=`versions/1.19.2`，1.20.1=`versions/1.20.1`
- 约束：只做最小改动；不改版本号、不改玩法语义/生产逻辑；不触碰 `/opt/DEV/MDEV/minecraft-mods/aurorian` 下的三个原工作树（Aurorian、TheAurorian-1.19.2、TheAurorian-1.20.1f）；不 push/tag/merge；Gradle 调用串行前台执行
- 最终提交：`fix: minimal GameTest fixes for 1.19.2 and 1.20.1 snapshots`（首轮提交 `721c42937b2122affd4a865c31c2e3135ef1d6c1` 完成代码/脚本/allowlist 与提交后验证，随后仅把文档 amend 入同一提交，`versions/` 与 scripts 树不变；最终哈希以 `git log -1` 为准）

## 背景与问题

在 [`verify-content-automation.md`](verify-content-automation.md) 交付后，`--gametests` 实测暴露两处真实失败（1.21.1 已 22/22 通过）：

1. **1.19.2**：`agriculture_cropsNeedFarmTileAndSky` 失败，报错 `lavender should survive on aurorian farm tile with sky`（22 个测试中 1 个失败，两次复现）。
2. **1.20.1**：GameTest 服务端启动阶段崩溃，`MixinTransformerError`，`canary.mixins.json:chunk.replace_streams.DistanceManagerMixin.replaceStreams` 注入失败。

原约束为不改版本快照源码/`build.gradle`，因此首次验证保留了真实失败；本次任务在“最小改动、不改玩法语义”的前提下修复这两处问题，并把快照偏差纳入 provenance 精确登记。

## 根因

### 1.19.2：作物测试位置在地下，缺少天空可见/SkyLight

- `versions/1.19.2/src/main/java/shiroroku/theaurorian/Blocks/AurorianCropBlock.java` 的 `canSurvive` 要求 `pLevel.canSeeSky(pPos)`（即 SkyLight≥15）且下方为 `aurorian_farm_tile` 或 `FARMLAND`。
- GameTest 场地默认位于 y≈-60 的地下，测试原来把方块放在相对坐标 `(2, 1, 2)`，没有天空可见，也没有设置白天时间；1.20.1/1.21.1 的同类测试另有前置设置。
- 证据：失败断言消息 `lavender should survive on aurorian farm tile with sky` 两次复现；对照 `AurorianCropBlock.canSurvive` 源码确认 `canSeeSky` 是硬条件。

### 1.20.1：dev-only Canary 0.3.3 与 Forge 47.4.10 mixin 不兼容

- `versions/1.20.1/build.gradle` 原先声明 `runtimeOnly fg.deobf("curse.maven:canary-665658:5089991")`（Canary 0.3.3，仅 dev/test-client 优化用，从不打进 mod jar）。
- 在 Forge 47.4.10 上，`canary.mixins.json:chunk.replace_streams.DistanceManagerMixin.replaceStreams` 注入失败，导致 GameTest 服务端启动崩溃。
- 证据：原失败日志中的 `MixinTransformerError` 与 `canary.mixins.json:chunk.replace_streams.DistanceManagerMixin.replaceStreams`；c2mef 已就绪、eula 已写入，排除其它原因。

## 最小改动文件清单与要点

1. `versions/1.19.2/src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`
   - `agriculture_cropsNeedFarmTileAndSky`：`soil` 相对坐标 `y=1` 改为 `y=200`（模板原点 + 200 的同区块柱高处，获得天空可见/SkyLight 15），并调用 `helper.setDayTime(6000)`；附中文注释说明原因。
   - 未改动 `AurorianCropBlock` 或任何生产逻辑，作物玩法语义不变。
2. `versions/1.20.1/build.gradle`
   - 删除 `runtimeOnly fg.deobf("curse.maven:canary-665658:5089991")`，替换为中文注释说明移除原因（Canary 0.3.3 在 Forge 47.4.10 上 mixin 注入失败）。
   - 保留 c2mef（`runtimeOnly fg.deobf("c2mef:c2mef:0.2.0")`）、geckolib 等其它依赖；该 dev mod 本就不包含在发布 jar 中。
3. `scripts/verify-content.py`
   - `git.provenance` 支持 `check="git.provenance"`：比较 `HEAD:versions/<ver>` 与快照提交 tree，完全相等 PASS；有差异时逐个路径匹配 allowlist 中该版本 + 路径的 `git.provenance` 条目，全部命中 PASS，任一其它路径 FAIL 并列出未登记路径；对象缺失（fresh clone）仍 WARN/SKIP。
   - `allowed_paths_total` / `changed_paths` / `allowed_paths` / `unregistered_paths` / `allowed_ids` 写入报告；被命中的条目计入 allowlist usage。
4. `scripts/verify-allowlist.json`
   - 157 → 159 条，新增 2 条 `git.provenance`：
     - `git-provenance-1192-gametest`：`src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`（versions `["1.19.2"]`）
     - `git-provenance-1201-build-gradle`：`build.gradle`（versions `["1.20.1"]`）
5. 文档：`docs/verification.md`、`docs/build-multiversion.md`、本归档文档。

## provenance / allowlist 更新方式

- 基线快照提交：1.19.2 = `7ff07f47`，1.20.1 = `8cc661be`（比较 `^{tree}` 与 `HEAD:versions/<ver>`）。
- 用 `git diff --name-only --no-renames <expected_tree> <actual_tree>` 得到实际差异路径，仅把这两条路径以 `check="git.provenance"` 精确登记对应版本 + 路径，不用通配符、不整树放行。
- 当前 allowlist 统计：159 条 = `scripts.consistency` 11 + `lang.keys` 1 + `resources.normalized_paths` 145 + `git.provenance` 2。
- 严格模式：`--strict-allowlist` 下 active 但未使用的条目会失败；`git.provenance` 条目在所选版本包含其 `versions` 时即 active，因此代码/快照改动与 allowlist 更新必须在同一提交中。提交后实测 `entries=159 active=159 used=159 unused_active=0 strict=True`。
- fresh clone / 浅克隆缺少历史对象时，`git.provenance` 仍按 WARN/SKIP 处理；此时两条 provenance 条目可能被记为 unused，在 `--strict-allowlist` 下会失败，需要在完整 clone（含对应历史对象）下运行。

## 验证结果

### 提交前（工作区 4 个改动文件，未 commit）

- 前置：`git status --porcelain` 仅 4 个预期文件；`bash -n scripts/verify-all.sh scripts/build-all.sh` rc=0；`python3 compile()` 检查 `scripts/verify-content.py` OK（未产生 `__pycache__`）。
- `python3 scripts/verify-content.py`：rc=0，耗时 7s，PASS。`allowlist.usage` 为 WARN：`entries=159 active=159 used=157 unused_active=2`（两条新增 `git.provenance` 条目因快照改动尚未提交而未被使用，属预期）。
- `bash scripts/build-all.sh 1.19.2 1.20.1`：rc=0，耗时 83s（1.19.2 42s、1.20.1 36s）：
  - 1.19.2：`theaurorian-1.19.2-2.7.6.jar`，18MB（18786693 字节），sha256 `57d23e3a156967fbe04005180dcaec46975a0824350d8364ce50c9a6b951631a`，entries=2202 dups=0 pyc=0，metadata version=1.19.2-2.7.6。
  - 1.20.1：`theaurorian-1.20.1-1.0.6.jar`，18MB（18819896 字节），sha256 `1e9772a28dedb5b7624c2a6896139a5a183d414e7d6cf90b53b8eba55bc5529e`，entries=2218 dups=0 pyc=0，metadata version=1.20.1-1.0.6。
  - 构建后自动 `verify-all.sh --jars 1.19.2 1.20.1` PASS（exit 0）。
  - 日志：`/tmp/aurorian-multiversion-build/1.19.2.log`、`/tmp/aurorian-multiversion-build/1.20.1.log`。
- `bash scripts/verify-all.sh --gradle`：rc=0，耗时 35s，全部验证通过：
  - 1.19.2：8s，XML files=15 tests=38 failures=0 errors=0 skipped=0 parse_errors=0（基线 38 匹配）
  - 1.20.1：15s，XML files=16 tests=40 failures=0 errors=0 skipped=0 parse_errors=0（基线 40 匹配）
  - 1.21.1：5s，XML files=15 tests=36 failures=0 errors=0 skipped=0 parse_errors=0（基线 36 匹配）
  - 日志：`/tmp/aurorian-step3-gradle.log`、`/tmp/aurorian-multiversion-verify/<ver>-gradle.log`。
- `bash scripts/verify-all.sh --gametests 1.19.2`：rc=0，耗时 31s；`>>> 1.19.2 GameTest 通过（22/22），耗时 28s`；日志 `22 GAME TESTS COMPLETE` + `All 22 required tests passed :)`（13:56:03）。日志：`/tmp/aurorian-step4-gt1192.log`、`/tmp/aurorian-multiversion-verify/1.19.2-gametest.log`。
- `bash scripts/verify-all.sh --gametests 1.20.1`：rc=0，耗时 39s；`>>> 1.20.1 GameTest 通过（22/22），耗时 36s`；日志 `22 GAME TESTS COMPLETE` + `All 22 required tests passed :)`（13:56:49）；`MixinTransformerError` 出现 0 次，仅有无害提示 `canary (version 0.3.3 -> MISSING)` 与 `Missing data pack mod:canary`。日志：`/tmp/aurorian-step5-gt1201.log`、`/tmp/aurorian-multiversion-verify/1.20.1-gametest.log`。
- `bash scripts/verify-all.sh --gametests 1.21.1`：rc=0，耗时 18s；`>>> 1.21.1 GameTest 通过（22/22），耗时 16s`；日志 `22 GAME TESTS COMPLETE IN 953.5 ms` + `All 22 required tests passed :)`（13:57:11）。日志：`/tmp/aurorian-step6-gt1211.log`、`/tmp/aurorian-multiversion-verify/1.21.1-gametest.log`。
- 结论：步骤 0-6 全部 rc=0，无失败；`verify-all.sh --all` 按要求未在提交前运行。

### 提交后（验证执行时为首轮提交 `721c4293`；文档 amend 后 `versions/` 与 scripts 树不变）

- `python3 scripts/verify-content.py --strict-allowlist`：exit 0（PASS），耗时 7.37s（7.373831739s）：
  - `allowlist.load`：159 条，路径无通配符。
  - `git.provenance`：2 个版本，已登记差异路径 2，`issues=0, warnings=0`；1.19.2 `changed_paths` 仅 `src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`，1.20.1 `changed_paths` 仅 `build.gradle`，`allowed_paths_total=2`。
  - `allowlist.usage: entries=159 active=159 used=159 unused_active=0 inactive=0 strict=True`。
  - 报告：`/tmp/aurorian-multiversion-verify/report.json`、`/tmp/aurorian-multiversion-verify/report.md`；完整输出 `/tmp/verify-content-strict.log`。
- `bash scripts/verify-all.sh --all`：
  - **第一次执行失败**（exit 1，耗时 166.56s）：静态（含 `--jars`）与 1.19.2 Gradle（tests=38）通过；1.20.1 Gradle 在 `versions/1.20.1/build.gradle` 第 5 行应用 `net.minecraftforge.gradle` 时报 `Failed to validate certificate for host 'https://maven.minecraftforge.net/'`（`BUILD FAILED in 2m 27s`），脚本因 `set -e` 中止。同时 `curl -I https://maven.minecraftforge.net/` 返回 HTTP/2 200，判定为瞬时证书校验/网络问题，与本次改动无关。日志：`/tmp/verify-all-run.log`。
  - **第二次重试全部 PASS**（exit 0，总耗时 128.88s）：
    - 静态 + `--jars`：全部 PASS；jar entries 2202 / 2218 / 2253（dups=0、pyc=0、metadata version 匹配）；`allowlist.usage: entries=159 active=159 used=159 unused_active=0 strict=False`。
    - Gradle：1.19.2 22s（`BUILD SUCCESSFUL in 21s`，tests=38）、1.20.1 8s（`in 7s`，tests=40）、1.21.1 5s（`in 4s`，tests=36；Runestone/Dungeon layout OK）；三版本 `OK — full content validation passed (0 warning(s))`。
    - GameTest：1.19.2 30s（`in 29s`，14:02:21）、1.20.1 41s（`in 40s`，14:03:06）、1.21.1 15s（`in 15s`，`IN 918.6 ms`，14:03:20）；均 22/22，`MixinTransformerError` 0 次；汇总输出 `全部验证通过。`。
    - 日志：`/tmp/verify-all-run2.log`，以及 `/tmp/aurorian-multiversion-verify/{1.19.2,1.20.1,1.21.1}-{gradle,gametest}.log`。
- Git 状态：根仓库 `git status --porcelain` 空；嵌套快照 `versions/1.19.2`、`versions/1.20.1` 干净；无意外未跟踪文件（仅有被 ignore 的 `.gradle/`、`build/`、`run/`、`logs/`、`libs/`、`scripts/__pycache__/`）。未 push/tag/merge。

## 遗留风险与说明

- **1.19.2 测试依赖相对 y+200 天空位置**：该位置基于当前 GameTest 模板原点/测试场地高度；若模板原点或世界高度上限变化，需要复核偏移后仍满足 `canSeeSky`/SkyLight≥15。它只解决测试前置条件，不改变作物在真实地下的生存规则。
- **Canary 仅从 dev runtime 移除**：GameTest 不再加载 Canary；受影响仅为 1.20.1 dev/test-client 的优化，发布 jar 从未包含该 mod，无分发影响。若日后需要 dev 优化，应换用与 Forge 47.4.10 兼容的版本。
- **fresh clone 下 provenance skip**：完整 clone 才具备 `7ff07f47` / `8cc661be` 历史对象；对象缺失时 `git.provenance` 为 WARN/SKIP，`--strict-allowlist` 会因 2 条 provenance 条目 unused 而失败，需在完整历史对象可用时执行严格检查。
- **首次 `--all` 瞬时失败**：1.20.1 ForgeGradle 的 maven 证书校验可能偶发失败，与代码无关，重试即可；日志已保留在 `/tmp/verify-all-run.log`。
- **语义边界**：本次只做最小修复与验证，不改其它快照内容/差异；跨树语义 equality 检查仍不在范围内。

## 提交说明

- 最终提交为 `fix: minimal GameTest fixes for 1.19.2 and 1.20.1 snapshots`（文档 amend 后哈希以 `git log -1` 为准），包含 7 个文件：
  - `scripts/verify-allowlist.json`
  - `scripts/verify-content.py`
  - `versions/1.19.2/src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`
  - `versions/1.20.1/build.gradle`
  - `docs/verification.md`
  - `docs/build-multiversion.md`
  - `docs/archive/minimal-gametest-fixes.md`
- 未执行 push/tag/merge；提交后 `git status --porcelain` 为空，`git diff --name-only 7ff07f47^{tree} HEAD:versions/1.19.2` 仅 `src/main/java/shiroroku/theaurorian/GameTests/AurorianGameTests.java`，`git diff --name-only 8cc661be^{tree} HEAD:versions/1.20.1` 仅 `build.gradle`，`python3 scripts/verify-content.py --strict-allowlist` PASS（159 条 / used=159 / unused=0）。
