> **Branch note (stage 2):** 本 `single-source` 分支已迁移为 Stonecutter 单源码多版本布局，同一套根 `src/main/java` 承载 1.19.2 Forge / 1.20.1 Forge / 1.21.1 NeoForge（默认 active 节点 1.21.1）。目录结构、条件编译语法与完整脚本说明见 [`docs/stonecutter-skeleton.md`](docs/stonecutter-skeleton.md)。旧 `verify-content.py` / allowlist 已删除；jar 校验由 `scripts/verify-all.sh --jars` 完成。
>
> ```bash
> export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
> bash scripts/build-all.sh                       # 串行构建三个版本（默认 1.19.2 1.20.1 1.21.1）
> bash scripts/verify-all.sh --gradle             # JUnit + validateResources（默认阶段）
> bash scripts/verify-all.sh --gametests          # 三版本 GameTest（各 24/24，2026-12-29 实测通过）
> bash scripts/verify-all.sh --jars               # 三版本 jar 校验
> bash scripts/verify-all.sh --all                # 全部阶段
> ./gradlew :1.21.1:test :1.21.1:runGameTestServer --console=plain --no-parallel
> ```

# The Aurorian

> **Port notice:** This repository is a community port maintained by **PhantomDaze**. I am the porter/maintainer, not the original author of The Aurorian. The original mod, code, assets, and designs belong to **Shiroroku (Elise)** and the original project contributors. Please see [`upstream/`](upstream/) and [`upstream/LICENSE.txt`](upstream/LICENSE.txt) for the upstream source and attribution.

This port is based on the completed 1.19.2 → 1.20.1 content port (Phases 0–10 + G).  

The Aurorian is a Minecraft mod that adds a new dimension with new bosses, tools, and other items to use and explore.

### Major changes from 1.12 (via 1.19.2 / 1.20.1) to 1.21.1

- Custom in-game guide, the Mirror of Guidance
- Curios is a requirement, with new wearables
- Dungeons are randomly spread instead of placed on a grid axis
- Boss player-count and difficulty scaling
- New dungeon layouts and greater variety
- Umbra sword and Crystalline sword reworks
- Scrapper returns materials based on durability
- Mystical Barriers became Fog Walls
- Lush underground areas with mushroom caves and related features
- Chimneys reduce fuel use of Aurorian Furnaces
- New Aurorian Steel recipe
- Weeping Willow biome restored, including trees, drips, and bell
- Dungeon loot follows material lines (Runestone → Aurorianite, Darkstone → Umbra, Moon Temple → Crystalline)
- New rendering features, including auroras and moon movement
- **Platform:** Forge → **NeoForge**; datapack paths singularized (`loot_table`, `recipe`, `advancement`, `structure`); Common tags `c:`; Data Components for item state; datapack enchantments

### Verify / demo

```bash
# Java 21（Gradle launcher；节点 toolchain 由 Gradle 选择）
./gradlew :1.21.1:test                 # datapack integrity + unit tests
./gradlew :1.21.1:runGameTestServer    # 24 headless functional GameTests
# Or use the unified scripts (serial, foreground):
bash scripts/build-all.sh              # build 1.19.2 / 1.20.1 / 1.21.1
bash scripts/verify-all.sh --all       # Gradle tests/validators + GameTest + jar check
# In the client with cheats enabled:
/ta demo                               # 17 watchable cases in front of you
```

See [`README.zh-CN.md`](README.zh-CN.md) for the Chinese README.
