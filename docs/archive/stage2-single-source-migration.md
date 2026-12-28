# 任务：Stonecutter 单源码多版本阶段 2（全量业务源码迁移）

- 状态：已完成（2026-12-28）
- worktree：`/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-singlesource`，分支 `single-source`
- 基线：HEAD `72c02b75`（阶段 1 骨架）
- 参考（只读）：`/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-multiversion`（根=1.21.1，`versions/1.19.2`、`versions/1.20.1`）

## 已确认事实/决策
- Java 源码并集 270 个文件：32 三树相同、92 仅 1.21.1 不同、1 仅 1.20.1 不同、12 仅 1.19.2 不同、110 三树互异；2 个 1.19+1.20 独有、1 个 1.20+1.21 独有、11 个 1.20 独有、9 个 1.21 独有。另有 2 个差异 GameTest 主源码文件与 2 个差异 test 文件；5 个共享测试文件。
- Stonecutter 0.6.2 实测：整文件分支可直接写未注释分支（`//? if x { ... //?} else if y { ... //?} else { ... //?}`），setupChiseledBuild 会自动注释非激活分支并转义嵌套块注释（`/^` `^/`），激活分支输出与原文一致；`else if` 可用。避免手写 `/* ... *///?}` 包裹整文件分支。
- 资源/生成数据/scripts 按节点本地保留在 `versions/<node>/...`；根 `src/main/resources` 移除；元数据模板放根 `src/main/templates/META-INF/`。
- 旧 `verify-content.py`/allowlist 不再适用；改用节点版 `scripts/verify-all.sh`。

## 执行计划
1. [x] Java 源码迁移（根 `src/main/java`、`src/test/java`），移除骨架 compat 示例。270 main + 7 test；静态校验 256/268/264 激活文件与参考 0 差异。
2. [x] 资源/生成资源/节点 scripts 复制到 `versions/<node>`，c2mef 本地 jar 复制（不入库）。
3. [x] 中央 build.gradle / gradle.properties / 节点 gradle.properties / templates / .gitignore 恢复。
4. [x] 入口脚本 rewrite（build-all.sh、verify-all.sh）与文档更新。
5. [x] 静态校验 chiseled 输出 vs 参考源（三版本 0 mismatch，`ALL_OK True`）。
6. [x] 三版本 clean build、test（38/40/36）、validateResources（0 warning）、1.21.1 layout 校验、GameTest 22/22（串行前台），全部通过。
7. [x] 修复问题、更新文档实测结果、提交到 single-source（不 push/tag）。

## 问题与解决记录
- Workflow JS 模板字符串误插值 `${mcVersion}` 导致首轮 `ReferenceError`；转义 `\${mcVersion}` 后 resume 成功（8 个 agent 完成）。
- ForgeGradle 解析 mappings_parchment 远程卡住数分钟：中央 `repositories` 位于 FG mapping 设置之前，远程仓库先于 FG 本地 MCPRepo；将 `repositories` 块后移到 loader/mapping 配置之后，1.20.1 编译降至 19s。
- 1.20.1 `PortContentCategoriesTest` 错走 1.21.1 分支：Stonecutter 0.6.2 扫描器对 Java 字符字面量 `'\\'` 词法误判注释边界；将 3 处 `replace('\\', '/')` 改为语义等价 `replace('\134', '/')`，40 测试全过。
- 1.21.1 JUnit 在根工程 cwd 运行找不到 `src/main/resources`/`scripts`：MDG `unitTest` 在 afterEvaluate 中覆盖 workingDir；新增 `prepareTestProject` 生成 `build/testProject` 暂存工作区（含激活源码、脚本、资源/模板/生成元数据软链），并统一 `tasks.withType(Test)` workingDir。
- 测试/validator 通过 `build.gradle` + `scripts` 识别工程根，节点工程无 `src/main/java`：同上 `prepareTestProject` 输出激活源码，校验任务 workingDir 指向暂存区。
- Clean 构建 Forge jar 缺 `theaurorian.refmap.json`（条目少 1）：Mixin AP 写入 refmap 属未声明副作用，Gradle build cache 命中 `compileJava` 时丢失；设置 `org.gradle.caching=false` 并中文注释说明，clean 构建条目数与参考一致（2202/2218/2253）。
- Forge jar `Implementation-Title` 曾改为 modId，对比参考 jar 后发现参考为 `project.name`（1.19.2/1.20.1），已回退。

## 待办/风险（后续阶段）
- `runClient` / `runClientStructureLayout` 未在自动化中运行，客户端渲染/结构布局人工验证待后续。
- 1.21.1 `tconstruct_version`/`mantle_version` 留空并按条件排除 `Compat/TinkersConstruct/**`；若后续引入 1.21.1 TConstruct 需恢复依赖并移除排除。
- 1.20.1 `c2mef-0.2.0.jar` 为本地未入库依赖（`versions/1.20.1/libs/`，已 gitignore）；新环境需手动准备。
- Stonecutter 0.6.2 `'\\'` 词法 bug 的 `'\134'` 等价写法保留；升级 Stonecutter 后可评估还原。
- `org.gradle.caching=false` 为规避 Mixin AP refmap 副作用丢失而关闭；若上游修复后可重新评估。
