# 源码复用重构（single-source 分支）

## 目标
- 将 236 个“整文件条件分支”Java 源码重构为真正共享实现 + 局部条件；
- 单版本独有/无共享价值代码移至节点本地 `versions/<node>/src/main/java`；
- 保持三版本 build / test / validator / GameTest 全绿，版本语义与测试断言不变。

## 基线（HEAD 82e96891）
- `src/main/java` 270 文件：34 共享（无 `//?`，1896 行）、236 整文件条件文件（条件指令 797 行，三分支源码行合计 45153）。
- 单版本独有：20（9 个仅 1.21.1 + 11 个仅 1.20.1）；两版本共享：3（2 个 1.19+1.20、1 个 1.20+1.21）。
- 三版本文件 213：pair 相同 104（1-5 行差 61 / 6-20 行 32 / 21-60 行 10 / 61-150 行 1），三树互异 109（1-5 行 9 / 6-20 行 46 / 21-60 行 36 / 61-150 行 12 / 151+ 行 6）。
- `src/test/java` 7 文件：5 共享 + 2 整文件条件（DatapackSmokeTest、PortContentCategoriesTest）。
- 构建：`build.gradle` 的 `prepareTestProject` 仅收录根共享源码、只支持单层版本谓词；节点本地 java 源集通过 `file('src/main/java')` 隐式接入但未纳入 testProject。

## 步骤
1. [x] 构建配置：prepareTestProject 支持嵌套条件与 forge/neoforge 常量、收录节点本地 main/test java 并检测与共享源码的重复 FQN；显式化节点本地源集。
2. [x] 自动转换：对三版本 1-20 行差异（含 import-only）文件用三路行对齐生成“共享行 + 局部条件”，并用激活内容等价校验。
3. [x] 节点本地迁移：20 个单版本独有文件移入 `versions/<node>/src/main/java`；3 个两版本文件按共享价值决定（保留共享 + 版本谓词）。
4. [x] 并行分片人工重构（Workflow 11 agents）：21-60/61-150/151+ 差异文件按目录分组，提取共享逻辑/私有方法、仅必要处加条件；大差异且结构完全不同的评估节点本地。
5. [x] 测试源码复用（2 个条件测试文件）。
6. [x] 全量验证：`scripts/build-all.sh`、`scripts/verify-all.sh --all`；指标 before/after。
7. [x] 文档 `docs/source-reuse.md`、归档本计划、提交。

## 未决/风险
- Stonecutter 0.6.2 对嵌套局部条件的 chiseled 输出需实测；若嵌套有问题，自动转换仅生成平铺条件（已按平铺设计）。
- prepareTestProject 解析器需与 Stonecutter 条件语义严格一致。
- 1.20.1 本地 c2mef 不入库。

## 进展记录（自动阶段）
- 自动转换：194 个 ≤60 行差异三版本文件（148 ≤20 行 + 46 ≤60 行）转为共享体+局部条件；纯注释分支提升为共享注释（规避 stitcher 剥离注释符）。
- 共享 helper：`Util/ResourceUtil`（`id(ns,path)` / `parse(location)`），替换 `new ResourceLocation(...)` 与 `fromNamespaceAndPath(...)`，collapse 掉 21 个等价条件链。
- 节点本地：20 个单版本独有文件迁入 `versions/<node>/src/main/java`；build.gradle 的 prepareTestProject 支持嵌套条件/forge/neoforge 并收录节点本地 main/test java + 重复 FQN 检查。
- 自动阶段后指标：共享无整文件条件 40 文件 / 局部条件 189 / 整文件条件 22（main）/ 节点本地 20；仓库源码行 48682→34193；语义等价校验全通过（270/270 旧文件去注释规范化等价）。
- 剩余待办：22 个 main 大差异文件 + 2 个 test 文件并行重构；之后全量 build/verify。

## 最终结果（已完成并归档）

- 指标（同口径 before → after）：共享文件 270→251；纯共享 34→40；整文件条件 236→3（仅两版本存在性守卫）；局部条件 0→208；节点本地 0→20；维护代码行 39,579→20,788（-47.5%）；仓库源码原始行 48,682→27,676（-43.1%）；复用因子 1.196→2.364；条件指令 797→4055。
- 自动阶段：194 个 ≤60 行差异文件自动转换（含 6 import-only）、21 处条件链折叠、ResourceUtil 替换 60 文件；修正 Stonecutter stitcher 纯注释分支剥离注释符问题（纯注释提升为共享注释）。
- 并行阶段：11 个 Workflow agents，文件范围互不重叠；额外将 ItemRegistry 134 个物品字段合并为“按版本声明 blank final + 共享 static 块注册”（920→684 行，指令 439→52）。
- 构建配置：prepareTestProject 支持嵌套条件/forge/neoforge；收录节点本地 main/test java；重复 FQN 守卫；节点本地源集显式化。
- 验证（最终状态）：`scripts/build-all.sh` 三节点成功（25s/26s/17s，jar 元数据与版本号通过）；`scripts/verify-all.sh --all` 通过（JUnit 38/40/36，validator 0 warning，1.21.1 两个 layout 任务 OK，GameTest 22/22×3，jar 校验通过，refmap 1.19.2/1.20.1 存在）。日志：`/tmp/aurorian-single-source-build`、`/tmp/aurorian-single-source-verify`、`/tmp/final-build-all-2.log`、`/tmp/final-verify-all-2.log`。
- 已知遗留详见 `docs/source-reuse.md`：3 个两版本存在性守卫；公开注册表字段类型需逐字段声明；AurorianRabbitEntityModel 1.20.1 自定义 EntityModel 保留局部条件；DataGen/结构的版本 API/命名空间差异保留局部条件；PortContentCategoriesTest 1.19.2 helper 声明顺序不同但代码多重集一致。
- 提交：`single-source` 分支，message `refactor: maximize Java source reuse across versions`（不 push/tag）。
