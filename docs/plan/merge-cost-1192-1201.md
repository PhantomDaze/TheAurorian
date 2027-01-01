# 任务：量化 The Aurorian 1.19.2 + 1.20.1 合并成本

## 状态
进行中（2026-11-18）

## 目标
只读侦察两条 Forge 版本线（`TheAurorian-1.19.2/`、`TheAurorian-1.20.1f/`，同一 git 仓库的两个分支 worktree），量化合并为「一套源码出两个 jar」的成本。1.21.1 NeoForge 线不参与。

## 约束
- 只读：不改/建/删仓库内文件；不跑 gradle；不 git 写操作。
- 以两棵树**当前工作树内容**为准（1.19.2 有 70 个未提交改动，1.20.1 有 94 个，含缺陷修复 + 实体模型改动）。
- 临时脚本放 /tmp。

## 执行计划
1. 分片 1：Java 源码集合运算 + 归一化 sha1 + 差异分级（L1_API / L2_STRUCTURAL / L3_LOGIC / L?）+ 抽样验证。
2. 分片 2：资源文件 sha1 比对（main + generated）+ 资源 schema 变化点检查。
3. 分片 3：构建配置逐段对照（build.gradle/settings/gradle.properties/mods.toml/pack.mcmeta/datagen/jar）。
4. 分片 4：合并方案可行性（共享资源、common 源集、Stonecutter、PoC、风险）。
5. 输出报告 + 一句话结论。

## 已知数据（预扫）
- Java：1.19.2 = 249 main + 7 test；1.20.1 = 261 main + 7 test。归一化后 BOTH=249, IDENTICAL=130, DIFF=119；ONLY_1192=0，ONLY_1201=12。
- 资源：main 983 vs 988；generated 691 vs 693。
- build/libs：1.19.2 有 2.7.5 / 2.7.6 jar；1.20.1 有 1.0.5 / 1.0.6 jar（均约 19MB）。

## 未决事项
- （待填）
