# Stonecutter 单源码多版本骨架（阶段 1）

本分支（`single-source`）用 Stonecutter 0.6.2 把 1.19.2 Forge / 1.20.1 Forge / 1.21.1 NeoForge 收敛到同一套根 `src/`，业务源码迁移留到下一阶段。本文件记录阶段 1 已验证的构建事实。

## 目录结构

```text
settings.gradle.kts        Stonecutter 节点注册（1.19.2 / 1.20.1 / 1.21.1）
stonecutter.gradle.kts     控制器（默认 active 节点 1.21.1，注册 chiseledBuild）
build.gradle               中央 Groovy 构建脚本（按 mod_loader 应用 FG6 或 MDG）
gradle.properties          共享 Gradle/模组属性
gradle/wrapper/            Gradle 8.14.3 wrapper
src/main/java/             共享条件源码（当前仅 3 个最小兼容示例）
src/main/templates/        mods.toml / neoforge.mods.toml 模板（Gradle expand）
versions/<node>/gradle.properties   节点属性（loader、MC/loader 版本、Java、mapping）
versions/<node>/src/main/resources/ 节点本地资源（pack.mcmeta、theaurorian.mixins.json）
```

- 旧 `versions/1.19.2`、`versions/1.20.1` 完整独立工程快照、根旧 1.21.1 源码与旧 `build.gradle`/`settings.gradle` 已移除；历史保留在 `multi-version` 分支及 `/opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-multiversion` 工作树。
- `scripts/build-all.sh`、`scripts/verify-*.{sh,py}` 以及其他引用旧 `versions/<node>` 独立工程或根 `src/main/resources` 的脚本（含 `validate_*_layout.py`、`sync_structures.sh`、`remap_structure_nbt.py`、`prepare_structure_layout_test.sh`、`run_structure_layout_test.sh`）仍是 `multi-version` 布局，**在本骨架分支上已失效，下一阶段需统一重写**。阶段 1 可用 `scripts/build-all-stonecutter.sh`（单次 Gradle 调用、`--no-parallel` 串行）或直接调用 Gradle。
- `versions/1.20.1/libs/c2mef-0.2.0.jar` 属于下一阶段 1.20.1 dev runtime 依赖，本阶段未使用、未入库。

## 构建

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./gradlew :1.19.2:compileJava :1.20.1:compileJava :1.21.1:compileJava --console=plain
./gradlew :1.19.2:jar :1.20.1:jar :1.21.1:jar --console=plain
bash scripts/build-all-stonecutter.sh
```

- Gradle 8.14.3，daemon/launcher JDK 21；节点 toolchain 17（1.19.2/1.20.1）与 21（1.21.1）。本机已装 `/usr/lib/jvm/zulu-17`，Gradle 也可能按 auto-download 选择 `~/.gradle/jdks` 下的 JDK 17；两者均可。
- 1.19.2：Forge 43.4.6，ForgeGradle 6.0.54，Librarian Parchment 1.2.0，MixinGradle 0.7.38，Parchment `1.19.2-2022.11.27-1.19.2`。
- 1.20.1：Forge 47.4.10，同上插件，Parchment `2023.09.03-1.20.1`。
- 1.21.1：NeoForge 21.1.248，ModDevGradle 2.0.143，Parchment `2024.11.17`。
- 当前环境需在 `gradle.properties` 保留 `systemProp.net.minecraftforge.gradle.check.gradle=false` 与 `systemProp.net.minecraftforge.gradle.check.certs=false`（FG6 证书预检在本机 TLS/代理环境误报；curl 访问仓库正常）。

## 条件编译注意

- 共享 Java 源码保持 Java 17 语法。条件语法：`//? if >=1.21 {`、`//?} else {`、`//?}`；非 active 分支用 `/* ... *///?}` 包住。Stonecutter 0.6.2 中 `#?`、`endif` 无效。
- 默认 active 节点是 1.21.1（`stonecutter.gradle.kts`），所以对当前节点为假的条件分支写成注释块（见 `ResourceLocationCompat` 与 `RegistryCompat`）。
- `consts(modLoader, 'forge', 'neoforge')` 提供 `forge` / `neoforge` 布尔常量。
- 资源文件默认不经过 Stonecutter 预处理（`.json`/`.mcmeta` 等）。共享资源仍可放根 `src/main/resources/`，由 `setupChiseledBuild` 复制进各节点 `build/chiseledSrc` 后进入资源集；版本差异资源放 `versions/<node>/src/main/resources/`（当前 `pack.mcmeta`、`theaurorian.mixins.json`、`META-INF/accesstransformer.cfg` 在此）；元数据用 `src/main/templates/` + Gradle `expand`。
- Stonecutter 0.6 只给 active 节点挂根 `src`；中央 `build.gradle` 的 `afterEvaluate` 强制所有节点执行 `setupChiseledBuild` 并把 sourceSet 指向 `build/chiseledSrc`，再追加节点本地 `src/main/{java,resources}`。
- 本阶段已验证：三节点 `compileJava`、`jar`、`processResources`、`generateModMetadata`、`build`、`chiseledBuild` 均通过；`setupChiseledBuild` 生成的条件源码在 1.19.2/1.20.1/1.21.1 分别选择正确分支。

## 已恢复与下一阶段待办（防遗漏）

本阶段已配置：ForgeGradle 6 + Parchment + MixinGradle 0.7.38（含 `annotationProcessor 'org.spongepowered:mixin:0.8.5:processor'`）、NeoForge MDG 2.0.143 + Parchment；三节点 AT 文件与 `[[accessTransformers]]` / `[[mixins]]` 声明；`pack.mcmeta` 沿用旧格式（1.19.2: 8/8/9，1.20.1: 15/15/15，1.21.1: 34–48）。

下一阶段迁移时仍需恢复/处理（当前骨架只保留最小示例）：

- 旧业务源码/资源/数据包/结构/语言/贴图/test；旧 `banner.png`、`logoFile`、`issueTrackerURL`。
- 旧 `mods.toml` / `neoforge.mods.toml` 中的 Curios/CraftTweaker/Patchouli/TConstruct/Mantle 依赖条目与版本 pin；1.20.1 `c2mef-0.2.0.jar`（本地未跟踪）及 dev runtime 依赖。
- `theaurorian.mixins.json` 目前 mixin 列表为空，包名保持旧 `shiroroku.theaurorian.Mixin`；迁移 Mixin 类时同步检查 refmap（Forge AP 已就绪；1.21.1 `refmap` 字段是否保留按运行时验证决定）。
- 旧线脚本/验证脚本（`scripts/build-all.sh`、`verify-*`、资源/结构校验脚本）按 Stonecutter 布局重写；`scripts/verify-allowlist.json` 的 `git.provenance` 硬编码需移除或改写。
- 旧 `docs/testing.md`、`docs/verification.md`、`docs/diff.md`、`README` 命令仍按旧根工程书写，已加过时提示或待更新；以本文件为准。
- 1.19.2/1.20.1 `mapping_version` 沿用旧 Parchment 字符串（1.19.2 为 `1.19.2-2022.11.27-1.19.2`），实测可解析；若后续统一格式需回归验证。
- `gradle.properties` 中 `org.gradle.daemon=true` 与 `org.gradle.parallel=false`：daemon JVM 由 `JAVA_HOME` 决定；跨节点任务串行执行。
