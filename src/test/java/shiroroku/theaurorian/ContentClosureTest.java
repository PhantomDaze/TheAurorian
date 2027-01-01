package shiroroku.theaurorian;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 无头 JUnit 内容闭包测试：只读取当前节点的激活源码与资源，不启动 Minecraft。
 * 工作目录为 versions/&lt;node&gt;/build/testProject，向上查找含 build.gradle 与 scripts/ 的目录作为 root。
 */
class ContentClosureTest {

    private static final String MODID = "theaurorian";

    private static final Path ROOT = findRoot();
    private static final Path JAVA = ROOT.resolve("src/main/java/shiroroku/theaurorian");
    private static final Path MAIN = ROOT.resolve("src/main/resources");
    private static final Path GEN = ROOT.resolve("src/generated/resources");

    private static final Path BLOCK_REGISTRY = JAVA.resolve("Registry/BlockRegistry.java");
    private static final Path ITEM_REGISTRY = JAVA.resolve("Registry/ItemRegistry.java");
    private static final Path FLUID_REGISTRY = JAVA.resolve("Registry/FluidRegistry.java");
    private static final Path ENTITY_REGISTRY = JAVA.resolve("Registry/EntityRegistry.java");
    private static final Path EN_US = langPath("en_us");

//? if >=1.21 {
    private static final String RECIPE_DIR = "data/theaurorian/recipe";
    private static final String LOOT_BLOCK_DIR = "data/theaurorian/loot_table/blocks";
    private static final String ITEM_TAG_DIR = "tags/item";
    private static final String BLOCK_TAG_DIR = "tags/block";
    private static final String LOADER_TAG_NAMESPACE = "c";
//?} else {
    private static final String RECIPE_DIR = "data/theaurorian/recipes";
    private static final String LOOT_BLOCK_DIR = "data/theaurorian/loot_tables/blocks";
    private static final String ITEM_TAG_DIR = "tags/items";
    private static final String BLOCK_TAG_DIR = "tags/blocks";
    private static final String LOADER_TAG_NAMESPACE = "forge";
//?}

    /** 1.21 起 datagen 会为这些技术方块生成空掉落表；1.19.2/1.20.1 现有内容不含对应文件。 */
    private static final Set<String> NO_LOOT_TABLE_ALLOWED = Set.of(
            "aurorian_portal", "boss_spawner", "fog_wall");

    /** 投射物 / 效果实体，没有刷怪蛋。 */
    private static final Set<String> PROJECTILE_OR_EFFECT_ENTITIES = Set.of(
            "cerulean_arrow", "crystal_arrow", "crystalline_beam", "sticky_spiker", "webbing");

    private static final Pattern BLOCK_ITEM_REG = Pattern.compile(
            "regBlockItem\\w*\\(\\s*\\w+\\s*,\\s*\"([a-z0-9_]+)\"");
    private static final Pattern BLOCK_ONLY_REG = Pattern.compile(
            "regBlockOnly\\(\\s*\\w+\\s*,\\s*\"([a-z0-9_]+)\"");
    private static final Pattern BLOCKS_DIRECT_REG = Pattern.compile(
            "\\bBLOCKS\\w*\\.register\\(\\s*\"([a-z0-9_]+)\"");
    private static final Pattern FLUID_BLOCK_REG = Pattern.compile(
            "BlockRegistry\\.BLOCKS\\.register\\(\\s*\"([a-z0-9_]+)\"");
    private static final Pattern ITEM_REG = Pattern.compile(
            "\\.register\\(\\s*\"([a-z0-9_]+)\"");
    private static final Pattern FLUID_BUCKET_REG = Pattern.compile(
            "ItemRegistry\\.ITEMS\\.register\\(\\s*\"([a-z0-9_]+)\"");
    private static final Pattern ENTITY_FIELD_REG = Pattern.compile(
            "\\b([a-z][a-z0-9_]*)\\s*=\\s*ENTITIES\\.register\\(\\s*\"([a-z0-9_]+)\"");
    private static final Pattern SPAWN_EGG_REG = Pattern.compile(
            "\"spawn_egg_([a-z0-9_]+)\"\\s*,\\s*spawnEgg\\(\\s*EntityRegistry\\.([a-z0-9_]+)");

    @Test
    void blockStatesAndBlockLangCoverEveryRegisteredBlock() throws Exception {
        Set<String> blocks = parseBlockIds(JAVA);
        assertFalse(blocks.isEmpty(), "no blocks parsed from " + BLOCK_REGISTRY + " and " + FLUID_REGISTRY);
        assertTrue(blocks.size() >= 100, "expected at least 100 registered blocks, got " + blocks.size());

        Set<String> blockstates = jsonIds(MAIN, GEN, "assets/theaurorian/blockstates");
        List<String> missingStates = new ArrayList<>();
        for (String id : blocks) {
            if (!blockstates.contains(id)) {
                String rel = "assets/theaurorian/blockstates/" + id + ".json";
                missingStates.add(id + " -> expected " + MAIN.resolve(rel) + " or " + GEN.resolve(rel));
            }
        }
        assertTrue(missingStates.isEmpty(), "missing blockstate files:\n" + String.join("\n", missingStates));

        JsonObject en = readObject(EN_US);
        List<String> missingLang = new ArrayList<>();
        for (String id : blocks) {
            String key = "block.theaurorian." + id;
            if (!en.has(key)) {
                missingLang.add(id + " (" + key + " missing in " + EN_US + ")");
            }
        }
        assertTrue(missingLang.isEmpty(), "blocks missing en_us lang:\n" + String.join("\n", missingLang));
    }

    @Test
    void itemModelsCoverEveryRegisteredItem() throws Exception {
        Set<String> items = parseItemIds(JAVA);
        assertFalse(items.isEmpty(), "no items parsed from " + ITEM_REGISTRY + ", " + BLOCK_REGISTRY + " and " + FLUID_REGISTRY);
        assertTrue(items.size() >= 230, "expected at least 230 registered items, got " + items.size());
        for (String required : new String[]{
                "moon_temple_stairs", "spawn_egg_dungeon_keeper",
                "molten_cerulean_bucket", "molten_moonstone_bucket", "molten_aurorian_steel_bucket"}) {
            assertTrue(items.contains(required), "item parser missed registered item '" + required + "' (sources: "
                    + ITEM_REGISTRY + ", " + BLOCK_REGISTRY + ", " + FLUID_REGISTRY + ")");
        }

        Set<String> models = jsonIds(MAIN, GEN, "assets/theaurorian/models/item");
        List<String> missingModels = new ArrayList<>();
        for (String id : items) {
            if (!models.contains(id)) {
                String rel = "assets/theaurorian/models/item/" + id + ".json";
                missingModels.add(id + " -> expected " + MAIN.resolve(rel) + " or " + GEN.resolve(rel));
            }
        }
        assertTrue(missingModels.isEmpty(), "items missing item models:\n" + String.join("\n", missingModels));

        JsonObject en = readObject(EN_US);
        List<String> missingLang = new ArrayList<>();
        for (String id : items) {
            if (!en.has("item.theaurorian." + id) && !en.has("block.theaurorian." + id)) {
                missingLang.add(id + " (no item.theaurorian." + id + " or block.theaurorian." + id + " in " + EN_US + ")");
            }
        }
        assertTrue(missingLang.isEmpty(), "items missing en_us lang:\n" + String.join("\n", missingLang));
    }

    @Test
    void blockItemLootTablesExist() throws Exception {
        Set<String> blockItems = parseBlockItemIds(JAVA);
        assertFalse(blockItems.isEmpty(), "no BlockItem blocks parsed from " + BLOCK_REGISTRY);
        assertTrue(blockItems.size() >= 95, "expected at least 95 BlockItem blocks, got " + blockItems.size());

        Set<String> lootIds = jsonIds(MAIN, GEN, LOOT_BLOCK_DIR);
        List<String> missingLoot = new ArrayList<>();
        for (String id : blockItems) {
            if (!lootIds.contains(id) && !NO_LOOT_TABLE_ALLOWED.contains(id)) {
                String rel = LOOT_BLOCK_DIR + "/" + id + ".json";
                missingLoot.add(id + " -> expected " + MAIN.resolve(rel) + " or " + GEN.resolve(rel));
            }
        }
        assertTrue(missingLoot.isEmpty(), "BlockItem blocks missing loot tables:\n" + String.join("\n", missingLoot));

        JsonObject en = readObject(EN_US);
        Set<String> knownItems = langItemIds(en);
        Set<String> knownBlocks = langBlockIds(en);
        List<String> unknownRefs = new ArrayList<>();
        for (String id : lootIds) {
            // 与阶段 2 一致：GEN 生成物优先，不存在时回退 MAIN 静态资源
            Path genFile = GEN.resolve(LOOT_BLOCK_DIR).resolve(id + ".json");
            Path mainFile = MAIN.resolve(LOOT_BLOCK_DIR).resolve(id + ".json");
            Path file = Files.isRegularFile(genFile) ? genFile : (Files.isRegularFile(mainFile) ? mainFile : null);
            if (file == null) {
                continue;
            }
            List<String> itemRefs = new ArrayList<>();
            List<String> blockRefs = new ArrayList<>();
            collectLootReferences(readObject(file), itemRefs, blockRefs);
            for (String ref : itemRefs) {
                if (!ref.startsWith(MODID + ":")) {
                    continue;
                }
                String refId = pathOf(ref);
                if (!knownItems.contains(refId)) {
                    unknownRefs.add(file + ": unknown item reference '" + ref + "' (no en_us item/block lang key)");
                }
            }
            for (String ref : blockRefs) {
                if (!ref.startsWith(MODID + ":")) {
                    continue;
                }
                String refId = pathOf(ref);
                if (!knownBlocks.contains(refId)) {
                    unknownRefs.add(file + ": unknown block reference '" + ref + "' (no en_us block lang key)");
                }
            }
        }
        assertTrue(unknownRefs.isEmpty(), "unresolved theaurorian references in block loot tables:\n"
                + String.join("\n", unknownRefs));
    }

    @Test
    void recipeIngredientsAndResultsResolve() throws Exception {
        JsonObject en = readObject(EN_US);
        Set<String> knownItems = langItemIds(en);
        List<Path> recipeFiles = new ArrayList<>();
        recipeFiles.addAll(jsonFiles(MAIN.resolve(RECIPE_DIR)));
        recipeFiles.addAll(jsonFiles(GEN.resolve(RECIPE_DIR)));
        assertTrue(recipeFiles.size() >= 180, "expected at least 180 active recipes, found " + recipeFiles.size()
                + " under " + MAIN.resolve(RECIPE_DIR) + " and " + GEN.resolve(RECIPE_DIR));

        List<String> problems = new ArrayList<>();
        for (Path file : recipeFiles) {
            JsonObject recipe = readObject(file);
            if (recipe.has("ingredient")) {
                processRecipeIngredient(recipe.get("ingredient"), "ingredient", file, knownItems, problems);
            }
            if (recipe.has("ingredients")) {
                processRecipeIngredient(recipe.get("ingredients"), "ingredients", file, knownItems, problems);
            }
            if (recipe.has("result")) {
                processRecipeResult(recipe.get("result"), "result", file, knownItems, problems);
            }
        }
        assertTrue(problems.isEmpty(), "unresolved recipe references:\n" + String.join("\n", problems));
    }

    @Test
    void tagMembersResolve() throws Exception {
        Set<String> knownBlocks = parseBlockIds(JAVA);
        Set<String> knownItems = parseItemIds(JAVA);
        assertFalse(knownBlocks.isEmpty(), "no blocks parsed from " + BLOCK_REGISTRY + " and " + FLUID_REGISTRY);
        assertFalse(knownItems.isEmpty(), "no items parsed from " + ITEM_REGISTRY + ", " + BLOCK_REGISTRY + " and " + FLUID_REGISTRY);

        List<String> problems = new ArrayList<>();
        List<String> unparsed = new ArrayList<>();
        int scanned = 0;
        for (Path resourceRoot : new Path[]{MAIN, GEN}) {
            for (String namespace : new String[]{MODID, LOADER_TAG_NAMESPACE}) {
                Path namespaceRoot = resourceRoot.resolve("data").resolve(namespace);
                scanned += scanTagEntries(namespaceRoot, ITEM_TAG_DIR, true, knownBlocks, knownItems, problems, unparsed);
                scanned += scanTagEntries(namespaceRoot, BLOCK_TAG_DIR, false, knownBlocks, knownItems, problems, unparsed);
            }
        }
        assertTrue(scanned > 0, "no tag files found under " + MAIN.resolve("data") + " or " + GEN.resolve("data"));
        assertTrue(unparsed.isEmpty(), "unsupported tag entries:\n" + String.join("\n", unparsed));
        assertTrue(problems.isEmpty(), "unresolved tag members:\n" + String.join("\n", problems));
    }

    @Test
    void spawnEggItemsMapToLivingEntityTypes() throws Exception {
        Map<String, String> entityIdByField = parseEntityFields(JAVA);
        assertFalse(entityIdByField.isEmpty(), "no ENTITIES.register(...) found in " + ENTITY_REGISTRY);
        Set<String> entityIds = new TreeSet<>(entityIdByField.values());
        Set<String> spawnable = new TreeSet<>(entityIds);
        spawnable.removeAll(PROJECTILE_OR_EFFECT_ENTITIES);
        assertEquals(14, spawnable.size(), "expected 14 living/spawnable entity types in " + ENTITY_REGISTRY
                + " (excluding " + PROJECTILE_OR_EFFECT_ENTITIES + "), got " + spawnable);

        Map<String, String> eggSuffixToField = parseSpawnEggs(JAVA);
        assertFalse(eggSuffixToField.isEmpty(), "no spawn egg registrations found in " + ITEM_REGISTRY);
        Map<String, String> eggSuffixToEntityId = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : eggSuffixToField.entrySet()) {
            String eggSuffix = entry.getKey();
            String field = entry.getValue();
            assertTrue(entityIdByField.containsKey(field), "spawn egg spawn_egg_" + eggSuffix
                    + " references unknown EntityRegistry field '" + field + "' in " + ITEM_REGISTRY);
            String entityId = entityIdByField.get(field);
            eggSuffixToEntityId.put(eggSuffix, entityId);
            assertEquals(entityId, eggSuffix, "spawn egg spawn_egg_" + eggSuffix + " maps through EntityRegistry." + field
                    + " to entity id '" + entityId + "' in " + ENTITY_REGISTRY);
        }

        Map<String, Integer> eggCountByEntity = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : eggSuffixToEntityId.entrySet()) {
            String eggSuffix = entry.getKey();
            String entityId = entry.getValue();
            eggCountByEntity.put(entityId, eggCountByEntity.getOrDefault(entityId, 0) + 1);
            assertTrue(spawnable.contains(entityId), "spawn egg spawn_egg_" + eggSuffix + " maps to non-spawnable entity '"
                    + entityId + "' in " + ITEM_REGISTRY);
        }

        Set<String> items = parseItemIds(JAVA);
        JsonObject en = readObject(EN_US);
        List<String> problems = new ArrayList<>();
        for (String entityId : spawnable) {
            String eggId = "spawn_egg_" + entityId;
            int count = eggCountByEntity.getOrDefault(entityId, 0);
            if (count != 1) {
                problems.add("entity '" + entityId + "' expected exactly 1 spawn egg spawn_egg_" + entityId
                        + " mapped in " + ITEM_REGISTRY + ", found " + count);
            }
            if (!items.contains(eggId)) {
                problems.add("missing registered item '" + eggId + "' (sources: " + ITEM_REGISTRY + ", "
                        + BLOCK_REGISTRY + ", " + FLUID_REGISTRY + ")");
            }
            if (!en.has("entity.theaurorian." + entityId)) {
                problems.add("missing lang key 'entity.theaurorian." + entityId + "' in " + EN_US);
            }
            if (!en.has("item.theaurorian." + eggId)) {
                problems.add("missing lang key 'item.theaurorian." + eggId + "' in " + EN_US);
            }
        }
        assertTrue(problems.isEmpty(), "spawn egg/entity mapping issues:\n" + String.join("\n", problems));
    }

    // ---- 源码解析 ----

    private static Set<String> parseBlockIds(Path javaRoot) throws IOException {
        String blockSource = readSource(javaRoot.resolve("Registry/BlockRegistry.java"));
        String fluidSource = readSource(javaRoot.resolve("Registry/FluidRegistry.java"));
        Set<String> ids = new TreeSet<>();
        collectMatches(BLOCK_ITEM_REG, blockSource, ids);
        collectMatches(BLOCK_ONLY_REG, blockSource, ids);
        collectMatches(BLOCKS_DIRECT_REG, blockSource, ids);
        collectMatches(FLUID_BLOCK_REG, fluidSource, ids);
        return ids;
    }

    private static Set<String> parseBlockItemIds(Path javaRoot) throws IOException {
        String blockSource = readSource(javaRoot.resolve("Registry/BlockRegistry.java"));
        Set<String> ids = new TreeSet<>();
        collectMatches(BLOCK_ITEM_REG, blockSource, ids);
        return ids;
    }

    private static Set<String> parseItemIds(Path javaRoot) throws IOException {
        Set<String> ids = new TreeSet<>(parseBlockItemIds(javaRoot));
        String itemSource = readSource(javaRoot.resolve("Registry/ItemRegistry.java"));
        collectMatches(ITEM_REG, itemSource, ids);
        String fluidSource = readSource(javaRoot.resolve("Registry/FluidRegistry.java"));
        collectMatches(FLUID_BUCKET_REG, fluidSource, ids);
        return ids;
    }

    private static Map<String, String> parseEntityFields(Path javaRoot) throws IOException {
        String source = readSource(javaRoot.resolve("Registry/EntityRegistry.java"));
        Map<String, String> fields = new LinkedHashMap<>();
        Matcher matcher = ENTITY_FIELD_REG.matcher(source);
        while (matcher.find()) {
            fields.put(matcher.group(1), matcher.group(2));
        }
        return fields;
    }

    private static Map<String, String> parseSpawnEggs(Path javaRoot) throws IOException {
        String source = readSource(javaRoot.resolve("Registry/ItemRegistry.java"));
        Map<String, String> eggs = new LinkedHashMap<>();
        Matcher matcher = SPAWN_EGG_REG.matcher(source);
        while (matcher.find()) {
            eggs.put(matcher.group(1), matcher.group(2));
        }
        return eggs;
    }

    private static void collectMatches(Pattern pattern, String source, Set<String> out) {
        Matcher matcher = pattern.matcher(source);
        while (matcher.find()) {
            out.add(matcher.group(1));
        }
    }

    // ---- 配方引用解析 ----

    private static void processRecipeIngredient(JsonElement element, String context, Path file,
                                                Set<String> knownItems, List<String> problems) throws IOException {
        if (element == null) {
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                processRecipeIngredient(child, context, file, knownItems, problems);
            }
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String raw = element.getAsString();
            if (raw.startsWith("#")) {
                checkRecipeTagReference(raw.substring(1), context, file, problems);
            } else {
                checkRecipeItemReference(raw, context, file, knownItems, problems);
            }
        } else if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("item")) {
                processRecipeIngredient(obj.get("item"), context + ".item", file, knownItems, problems);
            }
            if (obj.has("id")) {
                JsonElement id = obj.get("id");
                if (id.isJsonPrimitive() && id.getAsJsonPrimitive().isString() && id.getAsString().startsWith("#")) {
                    checkRecipeTagReference(id.getAsString().substring(1), context + ".id", file, problems);
                } else {
                    processRecipeIngredient(id, context + ".id", file, knownItems, problems);
                }
            }
            if (obj.has("tag")) {
                JsonElement tag = obj.get("tag");
                if (tag.isJsonPrimitive() && tag.getAsJsonPrimitive().isString()) {
                    checkRecipeTagReference(tag.getAsString(), context + ".tag", file, problems);
                }
            }
            if (obj.has("children")) {
                processRecipeIngredient(obj.get("children"), context + ".children", file, knownItems, problems);
            }
        }
    }

    private static void processRecipeResult(JsonElement element, String context, Path file,
                                            Set<String> knownItems, List<String> problems) {
        if (element == null) {
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                processRecipeResult(child, context, file, knownItems, problems);
            }
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            checkRecipeItemReference(element.getAsString(), context, file, knownItems, problems);
        } else if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("item")) {
                processRecipeResult(obj.get("item"), context + ".item", file, knownItems, problems);
            }
            if (obj.has("id")) {
                processRecipeResult(obj.get("id"), context + ".id", file, knownItems, problems);
            }
        }
    }

    private static void checkRecipeItemReference(String raw, String context, Path file,
                                                 Set<String> knownItems, List<String> problems) {
        if (!raw.startsWith(MODID + ":")) {
            return;
        }
        String id = pathOf(raw);
        if (!knownItems.contains(id)) {
            problems.add(file + " [" + context + "] unknown item '" + raw + "' (no item.theaurorian." + id
                    + " or block.theaurorian." + id + " key in " + EN_US + ")");
        }
    }

    private static void checkRecipeTagReference(String tagId, String context, Path file,
                                                List<String> problems) throws IOException {
        if (!MODID.equals(namespaceOf(tagId))) {
            return;
        }
        String path = pathOf(tagId);
        if (!theaurorianTagExists(true, path)) {
            String rel = ITEM_TAG_DIR + "/" + path + ".json";
            problems.add(file + " [" + context + "] missing item tag '" + tagId + "' (expected "
                    + MAIN.resolve("data/theaurorian").resolve(rel) + " or "
                    + GEN.resolve("data/theaurorian").resolve(rel) + ")");
        }
    }

    // ---- 标签解析 ----

    private static int scanTagEntries(Path namespaceRoot, String tagDir, boolean itemTag,
                                      Set<String> knownBlocks, Set<String> knownItems,
                                      List<String> problems, List<String> unparsed) throws IOException {
        Path dir = namespaceRoot.resolve(tagDir);
        int count = 0;
        for (Path file : jsonFiles(dir)) {
            count++;
            JsonObject tag = readObject(file);
            JsonElement values = tag.get("values");
            if (values == null) {
                continue;
            }
            if (!values.isJsonArray()) {
                unparsed.add(file + ": 'values' is not an array: " + values);
                continue;
            }
            for (JsonElement value : values.getAsJsonArray()) {
                String raw = null;
                if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    raw = value.getAsString();
                } else if (value.isJsonObject()) {
                    JsonObject obj = value.getAsJsonObject();
                    if (obj.has("id") && obj.get("id").isJsonPrimitive() && obj.get("id").getAsJsonPrimitive().isString()) {
                        raw = obj.get("id").getAsString();
                    }
                }
                if (raw == null) {
                    unparsed.add(file + ": unsupported tag entry " + value);
                    continue;
                }
                validateTagMember(raw, itemTag, file, knownBlocks, knownItems, problems);
            }
        }
        return count;
    }

    private static void validateTagMember(String raw, boolean itemTag, Path file,
                                          Set<String> knownBlocks, Set<String> knownItems,
                                          List<String> problems) {
        boolean tagRef = raw.startsWith("#");
        String ref = tagRef ? raw.substring(1) : raw;
        if (!MODID.equals(namespaceOf(ref))) {
            return;
        }
        String path = pathOf(ref);
        String kind = itemTag ? "item" : "block";
        if (tagRef) {
            if (!theaurorianTagExists(itemTag, path)) {
                String rel = (itemTag ? ITEM_TAG_DIR : BLOCK_TAG_DIR) + "/" + path + ".json";
                problems.add(file + ": missing " + kind + " tag '" + ref + "' (expected "
                        + MAIN.resolve("data/theaurorian").resolve(rel) + " or "
                        + GEN.resolve("data/theaurorian").resolve(rel) + ")");
            }
            return;
        }
        Set<String> known = itemTag ? knownItems : knownBlocks;
        if (!known.contains(path)) {
            problems.add(file + ": unknown " + kind + " member '" + raw + "'");
        }
    }

    private static boolean theaurorianTagExists(boolean itemTag, String path) {
        String dir = itemTag ? ITEM_TAG_DIR : BLOCK_TAG_DIR;
        return Files.isRegularFile(MAIN.resolve("data/theaurorian").resolve(dir).resolve(path + ".json"))
                || Files.isRegularFile(GEN.resolve("data/theaurorian").resolve(dir).resolve(path + ".json"));
    }

    // ---- 掉落表引用 ----

    private static void collectLootReferences(JsonElement element, List<String> itemRefs, List<String> blockRefs) {
        if (element == null) {
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectLootReferences(child, itemRefs, blockRefs);
            }
        } else if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            for (String key : obj.keySet()) {
                JsonElement value = obj.get(key);
                if ("items".equals(key) && value.isJsonArray()) {
                    for (JsonElement child : value.getAsJsonArray()) {
                        if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
                            itemRefs.add(child.getAsString());
                        }
                    }
                } else if (("name".equals(key) || "item".equals(key))
                        && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    itemRefs.add(value.getAsString());
                } else if ("block".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    blockRefs.add(value.getAsString());
                } else {
                    collectLootReferences(value, itemRefs, blockRefs);
                }
            }
        }
    }

    // ---- 通用工具 ----

    private static Set<String> langItemIds(JsonObject en) {
        Set<String> ids = new TreeSet<>();
        String itemPrefix = "item.theaurorian.";
        String blockPrefix = "block.theaurorian.";
        for (String key : en.keySet()) {
            if (key.startsWith(itemPrefix)) {
                String suffix = key.substring(itemPrefix.length());
                if (!suffix.contains(".")) {
                    ids.add(suffix);
                }
            } else if (key.startsWith(blockPrefix)) {
                String suffix = key.substring(blockPrefix.length());
                if (!suffix.contains(".")) {
                    ids.add(suffix);
                }
            }
        }
        return ids;
    }

    private static Set<String> langBlockIds(JsonObject en) {
        Set<String> ids = new TreeSet<>();
        String prefix = "block.theaurorian.";
        for (String key : en.keySet()) {
            if (key.startsWith(prefix)) {
                String suffix = key.substring(prefix.length());
                if (!suffix.contains(".")) {
                    ids.add(suffix);
                }
            }
        }
        return ids;
    }

    private static String namespaceOf(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? "minecraft" : id.substring(0, colon);
    }

    private static String pathOf(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? id : id.substring(colon + 1);
    }

    private static Set<String> jsonIds(Path primaryRoot, Path secondaryRoot, String relativeDir) throws IOException {
        Set<String> ids = new TreeSet<>();
        addJsonIds(ids, primaryRoot.resolve(relativeDir));
        addJsonIds(ids, secondaryRoot.resolve(relativeDir));
        return ids;
    }

    private static void addJsonIds(Set<String> ids, Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.list(dir)) {
            stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".json"))
                    .forEach(p -> {
                        String name = p.getFileName().toString();
                        ids.add(name.substring(0, name.length() - ".json".length()));
                    });
        }
    }

    private static List<Path> jsonFiles(Path dir) throws IOException {
        List<Path> files = new ArrayList<>();
        if (!Files.isDirectory(dir)) {
            return files;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .forEach(files::add);
        }
        return files;
    }

    private static String readSource(Path path) throws IOException {
        assertTrue(Files.isRegularFile(path), "missing Java source: " + path);
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    private static JsonObject readObject(Path path) throws IOException {
        assertTrue(Files.isRegularFile(path), "missing JSON file: " + path);
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (element == null || !element.isJsonObject()) {
                throw new IOException("not a JSON object: " + path);
            }
            return element.getAsJsonObject();
        }
    }

    /** 语言文件路径：datagen 生成物(GEN)优先，不存在时回退静态资源(MAIN)。 */
    private static Path langPath(String locale) {
        String rel = "assets/theaurorian/lang/" + locale + ".json";
        Path gen = GEN.resolve(rel);
        return Files.isRegularFile(gen) ? gen : MAIN.resolve(rel);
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
        throw new IllegalStateException("Cannot locate Stonecutter test workspace root (directory containing "
                + "build.gradle and scripts/) starting from " + Path.of("").toAbsolutePath());
    }
}
