# 任务：统一三棵版本树的 Python 字节码策略

状态：已完成（2026-11-21）

## 背景
三个分支对 `.pyc` / `__pycache__/` 是否入库标准不一致。统一为：一律忽略、不纳入版本控制；历史上已入库的从索引移除（保留磁盘文件）。

## 侦察结果（2026-11-21）
| 树 | 分支 | 已跟踪 .pyc | 未跟踪 .pyc | .gitignore 现状 |
|---|---|---|---|---|
| Aurorian | 1.21.1 | remap_structure_nbt / validate_resources / validate_runestone_layout | 无 | 无 `__pycache__/`、`*.pyc` |
| TheAurorian-1.19.2 | 1.19.2 | remap_structure_nbt | scan_structure_property_types / validate_resources | 无 |
| TheAurorian-1.20.1f | 1.20.1 | remap_structure_nbt | validate_resources | 无 |

注：1.19.2 与 1.20.1 属同一仓库（worktree），git 操作需顺序执行；Aurorian 是独立仓库。

## 执行计划
1. 每个分支：`.gitignore` 追加 `__pycache__/` 与 `*.pyc`（保留原规则）。
2. 对已跟踪 .pyc 执行 `git rm --cached`（保留磁盘文件）。
3. 显式路径 `git add .gitignore`，commit（英文 message），push 到对应 origin 分支。
4. 顺序：1.19.2 → 1.20.1 → 1.21.1。
5. 每个分支做 5 项验证。

## 未决/搁置
- 无
