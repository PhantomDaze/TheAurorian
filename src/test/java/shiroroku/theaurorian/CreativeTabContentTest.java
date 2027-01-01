package shiroroku.theaurorian;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 无头静态测试：验证创造模式物品分类在各节点的注册方式、标题翻译和物品注册表覆盖。
 * 不引导 Minecraft 运行时，只读取物化测试工作区中的激活源码与语言文件。
 */
@DisplayName("Creative tab content")
class CreativeTabContentTest {

    private static final Path ROOT = projectRoot();
    private static final Path MAIN = ROOT.resolve("src/main/resources");
    private static final Path GEN = ROOT.resolve("src/generated/resources");
    private static final Path JAVA = ROOT.resolve("src/main/java/shiroroku/theaurorian");
    private static final String MODID = "theaurorian";
    private static final String TAB_TITLE_KEY = "itemGroup." + MODID;

    @Test
    void creativeTabTitlePresentAndTranslated() throws Exception {
        for (String locale : List.of("en_us", "zh_cn", "es_es")) {
            Path path = langPath(locale);
            JsonObject lang = readObject(path);
            String value = nonBlankString(lang, TAB_TITLE_KEY, path);
            if ("en_us".equals(locale)) {
                assertEquals("The Aurorian", value,
                        path + " key " + TAB_TITLE_KEY + " should be the English tab title");
            } else if ("zh_cn".equals(locale)) {
                assertEquals("极光幽境", value,
                        path + " key " + TAB_TITLE_KEY + " should be the Chinese tab title");
            }
        }
    }

    @Test
    void creativeTabRegistrationMatchesVersion() throws Exception {
        Path aurorianPath = JAVA.resolve("TheAurorian.java");
        Path itemRegistryPath = JAVA.resolve("Registry/ItemRegistry.java");
        Path fluidRegistryPath = JAVA.resolve("Registry/FluidRegistry.java");
        Path creativeTabPath = JAVA.resolve("Registry/CreativeTabRegistry.java");

        String aurorianSource = Files.readString(aurorianPath, StandardCharsets.UTF_8);
        String itemRegistrySource = Files.readString(itemRegistryPath, StandardCharsets.UTF_8);
        String fluidRegistrySource = Files.readString(fluidRegistryPath, StandardCharsets.UTF_8);

//? if 1.19.2 {
        assertTrue(aurorianSource.contains("CreativeModeTab CREATIVETAB"),
                aurorianPath + " must declare the legacy CREATIVETAB field");
        assertTrue(aurorianSource.contains("new CreativeModeTab(MODID)"),
                aurorianPath + " must construct CREATIVETAB with new CreativeModeTab(MODID)");
        assertTrue(itemRegistrySource.contains("applyTab"),
                itemRegistryPath + " must define the applyTab helper");
        assertTrue(itemRegistrySource.contains("properties.tab(TheAurorian.CREATIVETAB)"),
                itemRegistryPath + " applyTab must use TheAurorian.CREATIVETAB");
        assertTrue(fluidRegistrySource.contains(".tab(TheAurorian.CREATIVETAB)"),
                fluidRegistryPath + " bucket registration must use .tab(TheAurorian.CREATIVETAB)");
        assertTrue(Files.notExists(creativeTabPath),
                creativeTabPath + " must not be present in the 1.19.2 staged workspace");
//?} else {
        assertTrue(Files.isRegularFile(creativeTabPath),
                creativeTabPath + " must exist on 1.20.1+");
        String creativeTabSource = Files.readString(creativeTabPath, StandardCharsets.UTF_8);

        assertTrue(creativeTabSource.contains("TABS.register(\"main\""),
                creativeTabPath + " must register the \"main\" creative tab");
        assertTrue(creativeTabSource.contains("displayItems"),
                creativeTabPath + " must populate items in displayItems");
        assertTrue(creativeTabSource.contains("\"itemGroup.\" + TheAurorian.MODID"),
                creativeTabPath + " must use the itemGroup.<modid> translation key as title");
        assertTrue(aurorianSource.contains("CreativeTabRegistry.register(bus)"),
                aurorianPath + " must call CreativeTabRegistry.register(bus)");
        assertTrue(itemRegistrySource.contains("private static Item.Properties applyTab"),
                itemRegistryPath + " must keep the shared applyTab helper");
        assertFalse(itemRegistrySource.contains(".tab("),
                itemRegistryPath + " must not use the removed 1.19.2 Item.Properties.tab(...) API");
        assertTrue(creativeTabSource.contains(".icon("),
                creativeTabPath + " must define a creative tab icon");
        assertTrue(lineContaining(creativeTabSource, ".icon(", creativeTabPath).contains("silentwood_sapling"),
                creativeTabPath + " icon must reference BlockRegistry.silentwood_sapling");
//?}
    }

    @Test
    void creativeTabCoversAllItemRegisterFamilies() throws Exception {
        Path itemRegistryPath = JAVA.resolve("Registry/ItemRegistry.java");
        String itemRegistrySource = Files.readString(itemRegistryPath, StandardCharsets.UTF_8);

        Set<String> families = new LinkedHashSet<>();
        Matcher matcher = Pattern.compile("DeferredRegister<Item>\\s+(\\w+)\\s*=")
                .matcher(itemRegistrySource);
        while (matcher.find()) {
            families.add(matcher.group(1));
        }
        assertTrue(families.size() >= 7,
                itemRegistryPath + " should declare at least 7 DeferredRegister<Item> families, found " + families);
        for (String expected : List.of("ITEMS", "ITEMS_GEN", "ITEMS_GEN_HANDHELD",
                "ITEMS_GEN_SHIELD", "ITEMS_SPAWN_EGGS", "ITEMS_GEN_KEY", "ITEMS_GEN_TEA")) {
            assertTrue(families.contains(expected),
                    itemRegistryPath + " is missing expected item registry family " + expected);
        }

//? if 1.19.2 {
        // 1.19.2 没有 CreativeTabRegistry：物品通过 Item.Properties.tab(CREATIVETAB) 进入创造标签页，
        // 因此要求每个物品 family 都真实注册条目，且所有属性都经由 applyTab 的统一入口创建。
        for (String family : families) {
            assertTrue(itemRegistrySource.contains(family + ".register(\""),
                    itemRegistryPath + " family " + family + " must register at least one item");
        }
        assertTrue(itemRegistrySource.contains("private static Item.Properties applyTab"),
                itemRegistryPath + " must define the applyTab helper");
        assertTrue(itemRegistrySource.contains("return applyTab(new Item.Properties());"),
                itemRegistryPath + " defaultProp() must route through applyTab so items land in the creative tab");
        assertEquals(1, countOccurrences(itemRegistrySource, "new Item.Properties()"),
                itemRegistryPath + " must create Item.Properties only through defaultProp() -> applyTab()");
        assertTrue(itemRegistrySource.contains("properties.tab(TheAurorian.CREATIVETAB)"),
                itemRegistryPath + " applyTab must attach items to TheAurorian.CREATIVETAB");
//?} else {
        Path creativeTabPath = JAVA.resolve("Registry/CreativeTabRegistry.java");
        String creativeTabSource = Files.readString(creativeTabPath, StandardCharsets.UTF_8);

        int displayStart = creativeTabSource.indexOf(".displayItems(");
        assertTrue(displayStart >= 0, creativeTabPath + " is missing .displayItems(");
        int displayEnd = creativeTabSource.indexOf(".build()", displayStart);
        assertTrue(displayEnd > displayStart, creativeTabPath + " is missing .build() after displayItems");
        String displayBlock = creativeTabSource.substring(displayStart, displayEnd);

        for (String family : families) {
            String call = "ItemRegistry." + family + ".getEntries()";
            assertTrue(displayBlock.contains(call),
                    creativeTabPath + " displayItems must include " + call + " (declared in " + itemRegistryPath + ")");
        }
//?}
    }

    private static int countOccurrences(String haystack, String needle) {
        int count = 0;
        for (int index = haystack.indexOf(needle); index >= 0; index = haystack.indexOf(needle, index + needle.length())) {
            count++;
        }
        return count;
    }

    /** 语言文件路径：datagen 生成物(GEN)优先，不存在时回退静态资源(MAIN)。 */
    private static Path langPath(String locale) {
        String rel = "assets/" + MODID + "/lang/" + locale + ".json";
        Path gen = GEN.resolve(rel);
        return Files.isRegularFile(gen) ? gen : MAIN.resolve(rel);
    }

    private static JsonObject readObject(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (element == null || !element.isJsonObject()) {
                throw new IOException(path + " is not a JSON object");
            }
            return element.getAsJsonObject();
        }
    }

    private static String nonBlankString(JsonObject object, String key, Path path) {
        assertTrue(object.has(key), path + " is missing key " + key);
        JsonElement element = object.get(key);
        assertTrue(element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString(),
                path + " key " + key + " must be a JSON string but was " + element);
        String value = element.getAsString();
        assertTrue(!value.trim().isEmpty(), path + " key " + key + " must not be blank");
        return value;
    }

    private static String lineContaining(String source, String needle, Path path) {
        for (String line : source.split("\\R")) {
            if (line.contains(needle)) {
                return line;
            }
        }
        fail(path + " has no line containing " + needle);
        return "";
    }

    private static Path projectRoot() {
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i < 6; i++) {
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
