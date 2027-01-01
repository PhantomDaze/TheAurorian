# 任务：1.19.2 与 1.20.1 各 +0.0.1 并出正式构建

状态：进行中
开始：2026-11-27

## 用户授权范围
- 仅：两个分支版本号 patch +1、各编译一份 release 构建（含测试）、jar 复制到 /home/antom/Downloads/。
- 未授权：commit / push / tag。版本号改动保留为工作区未提交修改。

## 计划（严格串行）
1. 1.19.2（/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.19.2）
   - 预检 HEAD 7ff07f47，工作区干净（仅 docs/ 未跟踪）
   - gradle.properties:16  mod_version=1.19.2-2.7.6 → 1.19.2-2.7.7
   - JAVA_HOME=/usr/lib/jvm/zulu-17 sh ./gradlew build --offline --console=plain（禁止 -x test）
   - 校验 build/libs/theaurorian-1.19.2-2.7.7.jar、mods.toml 版本、内容抽检
   - 复制到 /home/antom/Downloads 并校验 sha256
2. 1.20.1（/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f）
   - 预检 HEAD 8cc661be
   - gradle.properties:16  mod_version=1.20.1-1.0.6 → 1.20.1-1.0.7
   - 同上构建，额外校验：mushroom_tree 配置、两个盔甲贴图 sha256、weeping_willow_forest features 10 [0,9]
   - 复制并校验

## 待办/搁置
- 无（执行中遇到问题追加于此）

## 记录
