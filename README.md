# The Aurorian

> **Port notice:** This repository is a community port maintained by **Coishi-C261**. I am the porter/maintainer, not the original author of The Aurorian. The original mod, code, assets, and designs belong to **Shiroroku (Elise)** and the original project contributors. Please see the [upstream repository](https://github.com/shiroroku/TheAurorian) and the [upstream `LICENSE.txt`](https://github.com/shiroroku/TheAurorian/blob/1.12.2/LICENSE.txt) for the upstream source and attribution. For feedback and bug reports about this port, please use the [issue tracker](https://github.com/PhantomDaze/TheAurorian/issues); the port's source code is hosted at [PhantomDaze/TheAurorian](https://github.com/PhantomDaze/TheAurorian).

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
./gradlew :1.21.1:runGameTestServer    # 28 headless functional GameTests
# Or use the unified scripts (serial, foreground):
bash scripts/build-all.sh              # build 1.19.2 / 1.20.1 / 1.21.1
bash scripts/verify-all.sh --all       # Gradle tests/validators + GameTest + jar check
# In the client with cheats enabled:
/ta demo                               # 17 watchable cases in front of you
```

## Documentation

- [Custom Scrapper recipes](docs/scrapper-recipes.md) — datapack JSON format, per-version paths, and CraftTweaker support
- [Stonecutter multi-version layout](docs/stonecutter-skeleton.md) — repository layout and build/verify commands

See [`README.zh-CN.md`](README.zh-CN.md) for the Chinese README.
