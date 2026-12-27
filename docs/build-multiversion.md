# 单分支多版本构建说明

`multi-version` 分支在同一个分支内承载 TheAurorian 的三个 Minecraft 版本，便于统一检出与串行构建。

## 目录结构

| 版本 | 位置 | 来源 |
| --- | --- | --- |
| 1.21.1（NeoForge） | 仓库根目录 | 1.21.1 分支原样（`1db26d8b`） |
| 1.19.2（Forge） | `versions/1.19.2/` | `git archive` 导出的 1.19.2 分支已跟踪文件快照（`7ff07f47`） |
| 1.20.1（Forge） | `versions/1.20.1/` | `git archive` 导出的 1.20.1 分支已跟踪文件快照（`8cc661be`） |

- 根目录即完整的 1.21.1 工程，可照常独立构建。
- `versions/1.19.2`、`versions/1.20.1` 是版本分支已跟踪文件的原样快照（不含 `.git`，也不包含各原工作树中未跟踪的 `docs/` 草稿）。
- **本地未跟踪依赖**：`versions/1.20.1/libs/c2mef-0.2.0.jar` 不随仓库分发（被 `versions/1.20.1/.gitignore` 的 `/libs/` 规则忽略）。1.20.1 分支通过 `flatDir { dirs 'libs' }` 依赖这个 jar；干净检出后需在本地自行放置，才能构建 1.20.1（详见下文“已知注意事项”）。
- 构建产物位于各自工程的 `build/libs/`（已被 `.gitignore` 忽略，不入库）。

## 构建脚本

脚本路径：`scripts/build-all.sh`（前台阻塞、串行构建、失败即停）。

```bash
# 全部版本（默认顺序：1.19.2 -> 1.20.1 -> 1.21.1）
bash scripts/build-all.sh

# 指定版本（按给定顺序构建）
bash scripts/build-all.sh 1.19.2
bash scripts/build-all.sh 1.21.1 1.20.1

# 追加 --offline（默认不加；1.19.2 首次构建需要联网下载依赖）
bash scripts/build-all.sh --offline 1.20.1

# 查看用法
bash scripts/build-all.sh --help
```

可选环境变量：

- `AURORIAN_BUILD_LOG_DIR`：覆盖日志目录（默认 `/tmp/aurorian-multiversion-build`），每个版本写入 `<日志目录>/<版本>.log`，同时输出到终端。
- `AURORIAN_C2MEF_JAR`：指向本地 `c2mef-0.2.0.jar` 的路径；设置后脚本会在构建 1.20.1 前自动复制到
  `versions/1.20.1/libs/c2mef-0.2.0.jar`（该目录被 gitignore，不会入库）。不设置时则要求目标位置已存在该文件。

```bash
# 从别处指定本地 jar，自动复制到 versions/1.20.1/libs/ 后构建
AURORIAN_C2MEF_JAR=/path/to/c2mef-0.2.0.jar bash scripts/build-all.sh 1.20.1
```

脚本在构建前会检查版本目录、`gradlew`、`gradle.properties` 与 JDK；选择 1.20.1 时还会检查本地依赖
`versions/1.20.1/libs/c2mef-0.2.0.jar`（或由 `AURORIAN_C2MEF_JAR` 复制），缺失则立即报错退出（非零退出码），不会调用 Gradle。构建后会：

- 从该版本 `gradle.properties` 读取 `mod_version`，定位 `build/libs/theaurorian-<mod_version>.jar`（找不到时回退按文件名搜索 `build/libs`）；
- 打印 jar 路径、字节大小、可读大小与 `sha256sum`；
- 校验 jar 内元数据（1.19.2 / 1.20.1 为 `META-INF/mods.toml`，1.21.1 为 `META-INF/neoforge.mods.toml`）：`modId = "theaurorian"` 且 `version` 行包含字面 `mod_version`；
- 最后输出各版本汇总（耗时、jar、sha256、日志路径）。

## JDK 要求与覆盖变量

系统默认 JDK 不可用于这些构建，必须显式指定 `JAVA_HOME`：

| 版本 | 默认 `JAVA_HOME` | 覆盖变量 |
| --- | --- | --- |
| 1.19.2 | `/usr/lib/jvm/zulu-17` | `JAVA_HOME_1192` |
| 1.20.1 | `/usr/lib/jvm/zulu-17` | `JAVA_HOME_1201` |
| 1.21.1 | `/usr/lib/jvm/java-21-openjdk` | `JAVA_HOME_1211` |

示例：

```bash
JAVA_HOME_1192=/path/to/jdk17 bash scripts/build-all.sh 1.19.2
```

## 单独构建某版本

方式一（推荐，复用脚本的检查与校验）：

```bash
bash scripts/build-all.sh 1.19.2
```

方式二（直接进入对应目录执行 Gradle）：

```bash
# 1.19.2
cd versions/1.19.2
JAVA_HOME=/usr/lib/jvm/zulu-17 PATH="$JAVA_HOME/bin:$PATH" sh ./gradlew clean build --console=plain

# 1.20.1（需先确保本地存在未跟踪的 versions/1.20.1/libs/c2mef-0.2.0.jar，见“已知注意事项”）
cd versions/1.20.1
JAVA_HOME=/usr/lib/jvm/zulu-17 PATH="$JAVA_HOME/bin:$PATH" sh ./gradlew clean build --console=plain

# 1.21.1（仓库根目录）
JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH="$JAVA_HOME/bin:$PATH" sh ./gradlew clean build --console=plain
```

## 已知注意事项

- **1.19.2 需要联网**：ForgeGradle 依赖（含 Forge 映射产物）本地缓存不完整，不要默认加 `--offline`；若 `maven.minecraftforge.net` 下载超时可能导致失败，可重试。
- **1.20.1 本地未跟踪依赖 `versions/1.20.1/libs/c2mef-0.2.0.jar`（不入库）**：`versions/1.20.1/build.gradle` 声明了 `flatDir { dirs 'libs' }` 与 `runtimeOnly fg.deobf("c2mef:c2mef:0.2.0")`（C2ME 的 Forge 移植，仅发布在 Modrinth，不在 Maven 仓库）。该 jar 被 `versions/1.20.1/.gitignore` 的 `/libs/` 规则忽略，**不随本仓库分发、也不在本分支任何提交/历史中**；干净检出后它是缺失的。构建 1.20.1 前需自行在本地提供（任选其一）：
  - 从本机原 1.20.1 工作树复制：`mkdir -p versions/1.20.1/libs && cp /opt/DEV/MDEV/minecraft-mods/aurorian/TheAurorian-1.20.1f/libs/c2mef-0.2.0.jar versions/1.20.1/libs/`（该文件 sha1 `ad44f615a4b15afd1d6a4d907ccab1c3855451a1`，1,843,942 字节）；
  - 从 Modrinth 获取 c2mef 0.2.0 的 jar，放到 `versions/1.20.1/libs/c2mef-0.2.0.jar`；
  - 构建时用 `AURORIAN_C2MEF_JAR=/path/to/c2mef-0.2.0.jar bash scripts/build-all.sh 1.20.1`，脚本会自动复制到上述位置。
  `scripts/build-all.sh` 在选择构建 1.20.1 且该文件缺失时会立即报错退出并打印上述指引；缺少它时 `:compileJava` 会因 `Could not find c2mef:c2mef:0.2.0` 连带导致所有 `fg.deobf` 依赖解析失败。请勿 `git add -f` 把它加入仓库。注意：`versions/1.20.1/.gitignore` 保留原快照的 `/libs/` 规则；若日后重新导出 1.20.1 快照，本地仍需重新放置该 jar。
- **gradlew 统一用 `sh ./gradlew` 调用**：1.19.2 快照中的 `gradlew` 无执行位（`100644`），用 `sh` 调用无需 `chmod`。
- **必须串行前台运行**：不要同时运行多个 Gradle 构建（共享 `~/.gradle` 缓存），也不要使用 `nohup` / `&` / `setsid` 放到后台。
- **日志位置**：默认 `/tmp/aurorian-multiversion-build/<版本>.log`，可用 `AURORIAN_BUILD_LOG_DIR` 覆盖。
- **产物位置**：各版本工程的 `build/libs/theaurorian-<mod_version>.jar`（1.19.2 / 1.20.1 分别位于 `versions/<版本>/build/libs/`，1.21.1 位于根目录 `build/libs/`）。
- **不推送**：本分支仅用于本地整合与构建验证，不要 push / tag / merge；也不要为凑构建成功修改任一版本的源码或 `mod_version`。
