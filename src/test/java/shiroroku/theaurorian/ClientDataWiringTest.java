package shiroroku.theaurorian;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 无头静态接线一致性测试：校验粒子、音效、菜单界面、定位器网络与进度引用的资源/源码接线。
 * 不启动 Minecraft 运行时，仅检查当前节点裁剪后的源码与节点资源。
 */
class ClientDataWiringTest {

    private static final Path ROOT = findRoot();
    private static final Path MAIN = ROOT.resolve("src/main/resources");
    private static final Path GEN = ROOT.resolve("src/generated/resources");
    private static final Path JAVA = ROOT.resolve("src/main/java/shiroroku/theaurorian");
    private static final String MODID = "theaurorian";

    @Test
    void particleDefinitionsAndTexturesExist() throws Exception {
        Set<String> ids = parseRegisteredIds(JAVA.resolve("Registry/ParticleRegistry.java"), "PARTICLES.register");
        assertTrue(ids.size() >= 2, "粒子注册数量不足 2: " + ids);
        assertTrue(ids.containsAll(List.of("weeping_willow_drip", "aurorian_slime")),
                "ParticleRegistry 缺少必需的粒子 ID，实际: " + ids);

        for (String id : ids) {
            String definitionRel = "assets/" + MODID + "/particles/" + id + ".json";
            Path definitionPath = findResource(definitionRel);
            assertNotNull(definitionPath, "缺少粒子定义文件: " + definitionRel + " (id=" + id + ")");
            JsonObject definition = readObject(definitionPath);
            JsonArray textures = definition.getAsJsonArray("textures");
            assertNotNull(textures, definitionPath + " 缺少 textures 数组");
            for (JsonElement textureEl : textures) {
                String texture = textureEl.getAsString();
                if (!texture.startsWith(MODID + ":")) {
                    continue; // vanilla 或其他命名空间跳过
                }
                String texturePath = texture.substring(MODID.length() + 1);
                // Minecraft 粒子纹理加载会在 textures/ 下补 particle/ 前缀；
                // 同时兼容直接写在 textures/<path>.png 的内容，避免过严假设。
                List<String> candidates = List.of(
                        "assets/" + MODID + "/textures/particle/" + texturePath + ".png",
                        "assets/" + MODID + "/textures/" + texturePath + ".png"
                );
                boolean found = false;
                for (String candidate : candidates) {
                    if (findResource(candidate) != null) {
                        found = true;
                        break;
                    }
                }
                assertTrue(found, "粒子 " + id + " 的纹理不存在: " + texture
                        + "，已尝试 " + candidates + " (" + definitionPath + ")");
            }
        }
    }

    @Test
    void soundEventsResolveToOggAndLang() throws Exception {
        Path soundsJsonPath = findResource("assets/" + MODID + "/sounds.json");
        assertNotNull(soundsJsonPath, "缺少 assets/theaurorian/sounds.json");
        JsonObject soundsJson = readObject(soundsJsonPath);

        Set<String> registered = parseRegisteredIds(JAVA.resolve("Registry/SoundRegistry.java"), "SOUNDS.register");
        assertTrue(registered.containsAll(List.of("music", "weepingwillowbell")),
                "SoundRegistry 缺少必需的声音 ID，实际: " + registered);
        for (String id : registered) {
            assertTrue(soundsJson.has(id),
                    "SoundRegistry 注册的 " + id + " 不存在于 sounds.json (" + soundsJsonPath + ")");
        }

        Set<String> subtitles = new HashSet<>();
        int resolvedSoundCount = 0;
        for (String event : soundsJson.keySet()) {
            JsonObject eventObj = soundsJson.getAsJsonObject(event);
            if (eventObj.has("subtitle") && eventObj.get("subtitle").isJsonPrimitive()) {
                subtitles.add(eventObj.get("subtitle").getAsString());
            }
            JsonElement soundsEl = eventObj.get("sounds");
            if (soundsEl == null || !soundsEl.isJsonArray()) {
                continue;
            }
            for (JsonElement soundEl : soundsEl.getAsJsonArray()) {
                String name;
                if (soundEl.isJsonPrimitive()) {
                    name = soundEl.getAsString();
                } else {
                    JsonObject soundObj = soundEl.getAsJsonObject();
                    JsonElement nameEl = soundObj.get("name");
                    assertNotNull(nameEl, "音效事件 " + event + " 的 sound 条目缺少 name: " + soundObj);
                    name = nameEl.getAsString();
                }
                if (!name.startsWith(MODID + ":")) {
                    continue; // vanilla 或其他命名空间跳过
                }
                String path = name.substring(MODID.length() + 1);
                String oggRel = "assets/" + MODID + "/sounds/" + path + ".ogg";
                assertNotNull(findResource(oggRel),
                        "音效事件 " + event + " 引用的 " + name + " 缺少文件: " + oggRel);
                resolvedSoundCount++;
            }
        }
        assertTrue(resolvedSoundCount >= 6, "解析到的音效文件数不足 6: " + resolvedSoundCount);

        int oggCount = countFiles("assets/" + MODID + "/sounds", ".ogg");
        assertTrue(oggCount >= 6, "assets/theaurorian/sounds 下 ogg 文件数不足 6: " + oggCount);

        if (!subtitles.isEmpty()) {
            for (String lang : List.of("en_us", "zh_cn", "es_es")) {
                Path langPath = findResource("assets/" + MODID + "/lang/" + lang + ".json");
                assertNotNull(langPath, "缺少语言文件: " + lang);
                JsonObject langObj = readObject(langPath);
                for (String subtitle : subtitles) {
                    assertTrue(langObj.has(subtitle),
                            lang + " 缺少音效 subtitle 翻译键 " + subtitle + " (" + langPath + ")");
                }
            }
        }
    }

    @Test
    void menuTypesHaveClientScreenRegistration() throws Exception {
        Set<String> menuIds = parseRegisteredIds(JAVA.resolve("Registry/MenuRegistry.java"), "MENUS.register");
        assertTrue(menuIds.size() >= 2, "菜单注册数量不足 2: " + menuIds);
        assertTrue(menuIds.containsAll(List.of("moonlight_forge", "scrapper")),
                "MenuRegistry 缺少必需的菜单 ID，实际: " + menuIds);

        List<Path> registrationFiles = new ArrayList<>();
        StringBuilder registrationText = new StringBuilder();
        try (Stream<Path> stream = Files.walk(JAVA)) {
            List<Path> candidateFiles = new ArrayList<>();
            stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".java"))
                    .forEach(candidateFiles::add);
            for (Path file : candidateFiles) {
                String source = Files.readString(file, StandardCharsets.UTF_8);
                if (source.contains("MenuScreens.register") || source.contains("RegisterMenuScreensEvent")) {
                    registrationFiles.add(file);
                    registrationText.append(source).append('\n');
                }
            }
        }
        assertFalse(registrationFiles.isEmpty(),
                "激活源码中未找到菜单客户端注册 (MenuScreens.register / RegisterMenuScreensEvent)");
        String registration = registrationText.toString();

        for (String id : List.of("moonlight_forge", "scrapper")) {
            assertTrue(registration.contains(id),
                    "菜单客户端注册文件 " + registrationFiles + " 未绑定菜单 ID " + id);
        }
        for (String screen : List.of("MoonlightForgeScreen", "ScrapperScreen")) {
            assertTrue(registration.contains(screen),
                    "菜单客户端注册文件 " + registrationFiles + " 未引用 " + screen);
            Path screenFile = findJavaFile(screen + ".java");
            assertNotNull(screenFile, "激活源码中缺少 screen 类文件: " + screen + ".java");
            String screenSource = Files.readString(screenFile, StandardCharsets.UTF_8);
            assertTrue(Pattern.compile("(?:class|interface|record)[^A-Za-z0-9_]+" + Pattern.quote(screen) + "[^A-Za-z0-9_]")
                            .matcher(screenSource).find(),
                    screenFile + " 未声明 " + screen + " 类");
        }
    }

//? if <1.21 {
    @Test
    void locatorNetworkRegistrationMatchesVersion() throws Exception {
        Path locatorFile = JAVA.resolve("Network/LocatorNetwork.java");
        assertTrue(Files.isRegularFile(locatorFile),
                "1.19/1.20 应存在 Network/LocatorNetwork.java: " + locatorFile);
        String locator = Files.readString(locatorFile, StandardCharsets.UTF_8);
        assertTrue(locator.contains("NetworkRegistry.newSimpleChannel"),
                locatorFile + " 应使用 NetworkRegistry.newSimpleChannel");
        assertTrue(locator.contains("SimpleChannel"), locatorFile + " 应区分/使用 SimpleChannel");
        assertTrue(locator.contains("registerMessage"), locatorFile + " 应调用 registerMessage 注册消息");
        assertTrue(Pattern.compile("(?:class|record)[^A-Za-z0-9_]+DungeonDirectionMessage[^A-Za-z0-9_]")
                        .matcher(locator).find(),
                locatorFile + " 应包含 DungeonDirectionMessage 消息类/记录");

        Path mainFile = JAVA.resolve("TheAurorian.java");
        assertTrue(Files.isRegularFile(mainFile), "缺少主类源码: " + mainFile);
        String mainSource = Files.readString(mainFile, StandardCharsets.UTF_8);
        assertTrue(mainSource.contains("LocatorNetwork.register"),
                mainFile + " 应调用 LocatorNetwork.register()");

        Path clientFile = findJavaFile("DungeonLocatorClient.java");
        assertNotNull(clientFile, "缺少 DungeonLocatorClient.java");
    }
//?} else {
    @Test
    void locatorNetworkRegistrationMatchesVersion() throws Exception {
        Path handlerFile = JAVA.resolve("Network/NetworkHandler.java");
        assertTrue(Files.isRegularFile(handlerFile),
                "1.21 应存在 Network/NetworkHandler.java: " + handlerFile);
        String handler = Files.readString(handlerFile, StandardCharsets.UTF_8);
        assertTrue(handler.contains("LocatorDungeonDirectionPayload.TYPE"),
                handlerFile + " 应注册 LocatorDungeonDirectionPayload.TYPE");
        assertTrue(handler.contains("playToClient"), handlerFile + " 应调用 playToClient");

        Path payloadFile = JAVA.resolve("Network/LocatorDungeonDirectionPayload.java");
        assertTrue(Files.isRegularFile(payloadFile),
                "1.21 应存在 Network/LocatorDungeonDirectionPayload.java: " + payloadFile);
        String payload = Files.readString(payloadFile, StandardCharsets.UTF_8);
        Pattern typeIdPattern = Pattern.compile(
                "TYPE.*?=[^;]*?(?:TheAurorian[.]MODID|\"theaurorian\").*?\"locator_direction\"",
                Pattern.DOTALL);
        assertTrue(typeIdPattern.matcher(payload).find(),
                payloadFile + " 的 TYPE 应使用 theaurorian:locator_direction 作为 ResourceLocation");

        Path clientFile = findJavaFile("DungeonLocatorClient.java");
        assertNotNull(clientFile, "缺少 DungeonLocatorClient.java");
        String clientSource = Files.readString(clientFile, StandardCharsets.UTF_8);
        assertTrue(Pattern.compile("(?:class|record)[^A-Za-z0-9_]+DungeonLocatorClient[^A-Za-z0-9_]")
                        .matcher(clientSource).find(),
                clientFile + " 应声明 DungeonLocatorClient 类");
    }
//?}

    @Test
    void advancementItemEntityAndIconReferencesResolve() throws Exception {
        Path enPath = findResource("assets/" + MODID + "/lang/en_us.json");
        assertNotNull(enPath, "缺少 en_us 语言文件");
        JsonObject en = readObject(enPath);
        Set<String> knownItems = parseKnownIds(en, "item." + MODID + ".", "block." + MODID + ".");
        Set<String> knownEntities = parseKnownIds(en, "entity." + MODID + ".");
        assertTrue(knownItems.size() >= 200, "en_us 提取的物品/方块 ID 过少: " + knownItems.size());
        assertTrue(knownEntities.size() >= 15, "en_us 提取的实体 ID 过少: " + knownEntities.size());

        String advancementDir;
//? if >=1.21 {
        advancementDir = "data/" + MODID + "/advancement";
//?} else {
        advancementDir = "data/" + MODID + "/advancements";
//?}

        List<Path> files = new ArrayList<>();
        for (Path root : List.of(MAIN, GEN)) {
            Path dir = root.resolve(advancementDir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> stream = Files.walk(dir)) {
                stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".json"))
                        .forEach(files::add);
            }
        }
        files.sort((a, b) -> a.toString().compareTo(b.toString()));
        assertTrue(files.size() >= 15, "活跃进度 JSON 数量不足 15: " + files.size());

        List<String> errors = new ArrayList<>();
        int[] counts = new int[3]; // 0 = display.icon，1 = criteria 物品，2 = criteria 实体
        for (Path file : files) {
            JsonObject advancement = readObject(file);
            if (advancement.has("display") && advancement.get("display").isJsonObject()) {
                JsonObject display = advancement.getAsJsonObject("display");
                if (display.has("icon")) {
                    String iconId = extractIconId(display.get("icon"));
                    if (iconId != null) {
                        checkItemReference(iconId, "display.icon", file, knownItems, errors, counts, 0);
                    }
                }
            }
            if (advancement.has("criteria") && advancement.get("criteria").isJsonObject()) {
                walkCriteria(advancement.getAsJsonObject("criteria"), file, knownItems, knownEntities, errors, counts);
            }
        }

        assertTrue(errors.isEmpty(),
                "进度引用校验失败 (" + files.size() + " 个文件):\n" + String.join("\n", errors));
        assertTrue(counts[0] >= 10, "有效校验的 display.icon 数量过少: " + counts[0]);
        assertTrue(counts[1] >= 10, "有效校验的 criteria 物品引用数量过少: " + counts[1]);
        assertTrue(counts[2] >= 1, "有效校验的 criteria 实体引用数量过少: " + counts[2]);
    }

    private static void walkCriteria(JsonElement criteria, Path file,
                                     Set<String> knownItems, Set<String> knownEntities,
                                     List<String> errors, int[] counts) {
        walkNode(criteria, file, knownItems, knownEntities, errors, counts, false);
    }

    private static void walkNode(JsonElement node, Path file,
                                 Set<String> knownItems, Set<String> knownEntities,
                                 List<String> errors, int[] counts, boolean entityContext) {
        if (node == null || node.isJsonNull()) {
            return;
        }
        if (node.isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray()) {
                walkNode(child, file, knownItems, knownEntities, errors, counts, entityContext);
            }
            return;
        }
        if (!node.isJsonObject()) {
            return;
        }
        JsonObject obj = node.getAsJsonObject();
        for (String key : obj.keySet()) {
            JsonElement value = obj.get(key);
            if (key.equals("item")) {
                checkItemValue(value, file, key, knownItems, errors, counts, 1);
            } else if (key.equals("items")) {
                checkItemsValue(value, file, key, knownItems, errors, counts);
            } else if (key.equals("entity") || key.equals("entity_type")) {
                checkEntityValue(value, file, key, knownEntities, errors, counts);
            } else if (key.equals("type") && entityContext) {
                checkEntityValue(value, file, key, knownEntities, errors, counts);
            }
            boolean childEntityContext = entityContext || key.equals("entity") || key.equals("entity_type");
            walkNode(value, file, knownItems, knownEntities, errors, counts, childEntityContext);
        }
    }

    private static void checkItemValue(JsonElement value, Path file, String context,
                                       Set<String> knownItems, List<String> errors, int[] counts,
                                       int counterIndex) {
        if (value == null) {
            return;
        }
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            checkItemReference(value.getAsString(), context, file, knownItems, errors, counts, counterIndex);
        } else if (value.isJsonObject()) {
            JsonObject obj = value.getAsJsonObject();
            if (obj.has("id") && obj.get("id").isJsonPrimitive()) {
                checkItemReference(obj.get("id").getAsString(), context + ".id",
                        file, knownItems, errors, counts, counterIndex);
            }
        }
    }

    private static void checkItemsValue(JsonElement value, Path file, String context,
                                        Set<String> knownItems, List<String> errors, int[] counts) {
        if (value == null) {
            return;
        }
        if (value.isJsonArray()) {
            for (JsonElement child : value.getAsJsonArray()) {
                if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
                    checkItemReference(child.getAsString(), context + "[]", file,
                            knownItems, errors, counts, 1);
                }
                // 对象元素由 walkNode 递归继续检查其中的 item/items 键
            }
        } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            checkItemReference(value.getAsString(), context, file, knownItems, errors, counts, 1);
        }
    }

    private static void checkEntityValue(JsonElement value, Path file, String context,
                                         Set<String> knownEntities, List<String> errors, int[] counts) {
        if (value == null) {
            return;
        }
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            checkEntityReference(value.getAsString(), context, file, knownEntities, errors, counts);
        } else if (value.isJsonObject()) {
            JsonObject obj = value.getAsJsonObject();
            if (obj.has("id") && obj.get("id").isJsonPrimitive()) {
                checkEntityReference(obj.get("id").getAsString(), context + ".id",
                        file, knownEntities, errors, counts);
            }
            // 实体谓词中的 type 字段由 walkNode 在 entityContext 下继续检查
        }
    }

    private static void checkItemReference(String reference, String context, Path file,
                                           Set<String> knownItems, List<String> errors, int[] counts,
                                           int counterIndex) {
        if (reference == null || reference.startsWith("#")) {
            return; // 标签引用不是具体物品 ID
        }
        String path = locatedPath(reference);
        if (path == null) {
            return; // 非 theaurorian 命名空间跳过
        }
        counts[counterIndex]++;
        if (!knownItems.contains(path)) {
            errors.add(file + ": " + context + " 引用了未知物品 " + reference);
        }
    }

    private static void checkEntityReference(String reference, String context, Path file,
                                             Set<String> knownEntities, List<String> errors, int[] counts) {
        if (reference == null) {
            return;
        }
        String path = locatedPath(reference);
        if (path == null) {
            return; // 非 theaurorian 命名空间跳过
        }
        counts[2]++;
        if (!knownEntities.contains(path)) {
            errors.add(file + ": " + context + " 引用了未知实体 " + reference);
        }
    }

    private static String extractIconId(JsonElement iconEl) {
        if (iconEl == null || iconEl.isJsonNull()) {
            return null;
        }
        if (iconEl.isJsonPrimitive()) {
            return iconEl.getAsString();
        }
        if (iconEl.isJsonObject()) {
            JsonObject icon = iconEl.getAsJsonObject();
            if (icon.has("id") && icon.get("id").isJsonPrimitive()) {
                return icon.get("id").getAsString();
            }
            if (icon.has("item")) {
                JsonElement item = icon.get("item");
                if (item.isJsonPrimitive()) {
                    return item.getAsString();
                }
                if (item.isJsonObject() && item.getAsJsonObject().has("id")) {
                    return item.getAsJsonObject().get("id").getAsString();
                }
            }
        }
        return null;
    }

    private static String locatedPath(String reference) {
        if (reference == null) {
            return null;
        }
        String prefix = MODID + ":";
        if (!reference.startsWith(prefix)) {
            return null;
        }
        String path = reference.substring(prefix.length());
        if (path.isEmpty() || path.startsWith("#")) {
            return null;
        }
        return path;
    }

    private static Set<String> parseKnownIds(JsonObject lang, String... prefixes) {
        Set<String> ids = new HashSet<>();
        for (String key : lang.keySet()) {
            for (String prefix : prefixes) {
                if (key.startsWith(prefix)) {
                    String id = key.substring(prefix.length());
                    // 排除 item.theaurorian.foo.desc / block.theaurorian.foo.no_moon 等翻译子键
                    if (!id.isEmpty() && id.indexOf('.') < 0) {
                        ids.add(id);
                    }
                }
            }
        }
        return ids;
    }

    private static Set<String> parseRegisteredIds(Path source, String registerCall) throws IOException {
        assertTrue(Files.isRegularFile(source), "缺少源码文件: " + source);
        String text = Files.readString(source, StandardCharsets.UTF_8);
        Pattern pattern = Pattern.compile(
                Pattern.quote(registerCall) + "[(][^\"A-Za-z0-9_]*\"([a-z0-9_]+)\"");
        Matcher matcher = pattern.matcher(text);
        Set<String> ids = new HashSet<>();
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return ids;
    }

    /** 资源路径：datagen 生成物(GEN)优先，不存在时回退静态资源(MAIN)。 */
    private static Path findResource(String relative) {
        Path inGenerated = GEN.resolve(relative);
        if (Files.isRegularFile(inGenerated)) {
            return inGenerated;
        }
        Path inMain = MAIN.resolve(relative);
        if (Files.isRegularFile(inMain)) {
            return inMain;
        }
        return null;
    }

    private static Path findJavaFile(String fileName) throws IOException {
        List<Path> matches = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(JAVA)) {
            stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().equals(fileName))
                    .forEach(matches::add);
        }
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static int countFiles(String relativeDir, String suffix) throws IOException {
        int count = 0;
        for (Path root : List.of(MAIN, GEN)) {
            Path dir = root.resolve(relativeDir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> stream = Files.walk(dir)) {
                count += (int) stream
                        .filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(suffix))
                        .count();
            }
        }
        return count;
    }

    private static JsonObject readObject(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement el = JsonParser.parseReader(reader);
            if (!el.isJsonObject()) {
                throw new IOException(path + " 不是 JSON 对象");
            }
            return el.getAsJsonObject();
        }
    }

    private static Path findRoot() {
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i < 8; i++) {
            if (Files.isRegularFile(dir.resolve("build.gradle")) && Files.isDirectory(dir.resolve("scripts"))) {
                return dir;
            }
            Path parent = dir.getParent();
            if (parent == null) {
                break;
            }
            dir = parent;
        }
        return Path.of("").toAbsolutePath();
    }
}
