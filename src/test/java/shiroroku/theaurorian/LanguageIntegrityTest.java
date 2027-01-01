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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 无头静态测试：检查三个语系文件的键值完整性和关键翻译键。
 */
@DisplayName("Language integrity")
class LanguageIntegrityTest {

    private static final Path ROOT = projectRoot();
    private static final Path MAIN = ROOT.resolve("src/main/resources");
    private static final Path GEN = ROOT.resolve("src/generated/resources");
    private static final List<String> LOCALES = List.of("en_us", "zh_cn", "es_es");

    @Test
    void languageValuesAreNonBlankStrings() throws Exception {
        // en_us 作为三语种键集基准；精确 419 键与键集一致由本测试统一把关。
        JsonObject en = readObject(langPath("en_us"));
        for (String locale : LOCALES) {
            Path path = langPath(locale);
            JsonObject lang = readObject(path);
            List<String> invalid = new ArrayList<>();
            for (String key : lang.keySet()) {
                JsonElement element = lang.get(key);
                if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                    invalid.add(key + " (not a string: " + element + ")");
                } else if (element.getAsString().trim().isEmpty()) {
                    invalid.add(key + " (blank)");
                }
            }
            System.out.println(path + " has " + lang.size() + " keys; invalid=" + invalid);
            assertTrue(invalid.isEmpty(),
                    path + " has " + invalid.size() + " invalid language entries: " + invalid);
            if ("en_us".equals(locale)) {
                assertTrue(lang.size() >= 350,
                        path + " should contain at least 350 keys, found " + lang.size());
                assertEquals(419, lang.size(),
                        path + " should contain exactly 419 keys, found " + lang.size());
            } else {
                assertEquals(en.keySet(), lang.keySet(), path + " key set differs from en_us");
            }
        }
    }

    @Test
    void keepersAmuletDescriptionPresentInEveryLocale() throws Exception {
        String key = "item.theaurorian.keepers_amulet.desc";
        for (String locale : LOCALES) {
            Path path = langPath(locale);
            JsonObject lang = readObject(path);
            assertTrue(lang.has(key), path + " is missing key " + key);
            JsonElement element = lang.get(key);
            assertTrue(element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString(),
                    path + " key " + key + " must be a JSON string but was " + element);
            assertTrue(!element.getAsString().trim().isEmpty(),
                    path + " key " + key + " must not be blank");
        }
    }

    @Test
    void itemGroupTranslationsExistInEveryLocale() throws Exception {
        Path enPath = langPath("en_us");
        JsonObject en = readObject(enPath);
        List<String> groupKeys = en.keySet().stream()
                .filter(key -> key.startsWith("itemGroup."))
                .sorted()
                .toList();
        assertFalse(groupKeys.isEmpty(), enPath + " has no itemGroup.* translation keys");
        for (String locale : LOCALES) {
            Path path = langPath(locale);
            JsonObject lang = readObject(path);
            for (String key : groupKeys) {
                assertTrue(lang.has(key), path + " is missing key " + key + " present in " + enPath);
            }
        }
    }

    /** 语言文件路径：datagen 生成物(GEN)优先，不存在时回退静态资源(MAIN)。 */
    private static Path langPath(String locale) {
        String rel = "assets/theaurorian/lang/" + locale + ".json";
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
