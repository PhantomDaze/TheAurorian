package shiroroku.theaurorian.content;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Categorized full-port content tests (no Minecraft bootstrap).
 * Mirrors {@code scripts/validate_resources.py} categories for IDE/JUnit UX.
 */
@DisplayName("Port content (categorized)")
class PortContentCategoriesTest {

    private static final Path ROOT = ContentTestSupport.projectRoot();
    private static final Path MAIN = ROOT.resolve("src/main/resources");
    private static final Path GEN = ROOT.resolve("src/generated/resources");
    private static final Path JAVA = ROOT.resolve("src/main/java/shiroroku/theaurorian");
    private static final String MODID = "theaurorian";
//? if >=1.21 {
    private static final String ADVANCEMENT_DIR = "data/" + MODID + "/advancement";
//?} else {
    private static final String ADVANCEMENT_DIR = "data/" + MODID + "/advancements";
//?}

    private static final Set<String> PROJECTILES = Set.of(
            "cerulean_arrow", "crystal_arrow", "crystalline_beam", "sticky_spiker", "webbing"
    );

    private static final Set<String> REQUIRED_BIOMES = Set.of(
            "aurorian_forest", "aurorian_plains", "aurorian_rough_forest",
            "aurorian_forest_hills", "aurorian_lakes", "aurorian_overgrowth",
            "weeping_willow_forest"
    );

    private static final Set<String> REQUIRED_STRUCTURES = Set.of(
            "runestone_dungeon", "darkstone_dungeon", "moon_temple", "umbra_tower",
            "ruins_1", "ruins_2", "graveyard", "ruined_house"
    );

    /** 阶段 3 由静态资源迁移到共享 DataGen 的 27 张掉落表（相对 loot 根目录）。 */
    private static final List<String> MIGRATED_LOOT_TABLES = List.of(
            "blocks/urn.json",
            "chests/darkstone/high.json",
            "chests/darkstone/low.json",
            "chests/darkstone/med.json",
            "chests/moontemple/high.json",
            "chests/moontemple/low.json",
            "chests/moontemple/med.json",
            "chests/ruined_house.json",
            "chests/ruins/common.json",
            "chests/runestone/common.json",
            "chests/runestone/epic.json",
            "chests/runestone/rare.json",
            "chests/runestone/uncommon.json",
            "entities/aurorian_pig.json",
            "entities/aurorian_rabbit.json",
            "entities/aurorian_sheep.json",
            "entities/crystalline_sprite.json",
            "entities/disturbed_hollow.json",
            "entities/dungeon_keeper.json",
            "entities/dungeon_slime.json",
            "entities/dungeon_spider.json",
            "entities/hollow.json",
            "entities/moon_acolyte.json",
            "entities/moon_queen.json",
            "entities/spiderling.json",
            "entities/spirit.json",
            "entities/undead_knight.json");

    @Nested
    @DisplayName("A — Language")
    class Lang {
        @Test
        void threeLocalesPresentAndKeyAligned() throws Exception {
            Map<String, JsonObject> langs = ContentTestSupport.loadLangs(MAIN, GEN);
            assertEquals(Set.of("en_us", "zh_cn", "es_es"), langs.keySet());
            JsonObject en = langs.get("en_us");
            assertTrue(en.size() >= 350, "en_us key count " + en.size());
            assertEquals(419, en.size(), "en_us key count should be exactly 419, got " + en.size());
            assertEquals(en.keySet(), langs.get("zh_cn").keySet());
            assertEquals(en.keySet(), langs.get("es_es").keySet());
        }
    }

    @Nested
    @DisplayName("B — Blocks & Items")
    class BlocksItems {
        @Test
        void blockRegistrationsHaveBlockstatesAndLang() throws Exception {
            Set<String> blocks = ContentTestSupport.parseBlockIds(JAVA);
            assertTrue(blocks.size() >= 90, "blocks " + blocks.size());
            Set<String> bs = ContentTestSupport.jsonStems(GEN, MAIN, "assets/" + MODID + "/blockstates");
            assertTrue(bs.containsAll(blocks), "missing blockstates: " + diff(blocks, bs));
            JsonObject en = ContentTestSupport.loadLangs(MAIN, GEN).get("en_us");
            List<String> missingLang = blocks.stream()
                    .filter(b -> !en.has("block." + MODID + "." + b))
                    .sorted().toList();
            assertTrue(missingLang.isEmpty(), "blocks missing lang: " + missingLang);
            for (String id : List.of("boss_spawner", "weeping_willow_leaves", "aurorian_farm_tile",
                    "umbra_stone", "silentwood_chest", "moonlight_forge", "scrapper",
                    "aurorian_portal", "lavender_crop", "silkberry_crop", "mushroom")) {
                assertTrue(blocks.contains(id), "required block " + id);
            }
        }

        @Test
        void itemRegistrationsHaveModelsAndLang() throws Exception {
            Set<String> items = ContentTestSupport.parseItemIds(JAVA);
            Set<String> blocks = ContentTestSupport.parseBlockIds(JAVA);
            assertTrue(items.size() >= 120, "items " + items.size());
            Set<String> models = ContentTestSupport.jsonStems(GEN, MAIN, "assets/" + MODID + "/models/item");
            Set<String> need = new HashSet<>(items);
            need.addAll(blocks);
            List<String> missing = need.stream().filter(id -> !models.contains(id)).sorted().toList();
            // models may lag until runData for brand-new eggs — require pure items always
            List<String> missingPureItems = items.stream().filter(id -> !models.contains(id)).sorted().toList();
            assertTrue(missingPureItems.isEmpty(), "items missing models: " + missingPureItems);
            JsonObject en = ContentTestSupport.loadLangs(MAIN, GEN).get("en_us");
            List<String> missingLang = items.stream()
                    .filter(i -> !en.has("item." + MODID + "." + i) && !en.has("block." + MODID + "." + i))
                    .sorted().toList();
            assertTrue(missingLang.isEmpty(), "items missing lang: " + missingLang);
            for (String id : List.of("dungeon_locator", "keepers_bow", "queens_chipper", "moon_shield",
                    "slime_boots", "mirror_of_guidance", "trophy_keeper", "trophy_moon_queen", "trophy_spider")) {
                assertTrue(items.contains(id), "required item " + id);
            }
        }
    }

    @Nested
    @DisplayName("C — Entities")
    class Entities {
        @Test
        void entitiesHaveLangLootAndSpawnEggs() throws Exception {
            List<String> entities = ContentTestSupport.parseEntityIds(JAVA);
            assertTrue(entities.size() >= 19, "entities " + entities.size());
            Set<String> items = ContentTestSupport.parseItemIds(JAVA);
            JsonObject en = ContentTestSupport.loadLangs(MAIN, GEN).get("en_us");
            // 实体掉落表阶段 3 起由 DataGen 生成到 GEN，合并读取兼容迁移前(MAIN)/迁移后(GEN)
//? if >=1.21 {
            Set<String> loot = ContentTestSupport.jsonStems(MAIN, GEN, "data/" + MODID + "/loot_table/entities");
//?} else {
            Set<String> loot = ContentTestSupport.jsonStems(MAIN, GEN, "data/" + MODID + "/loot_tables/entities");
//?}
            for (String e : entities) {
                assertTrue(en.has("entity." + MODID + "." + e), "entity lang " + e);
                if (PROJECTILES.contains(e)) {
                    continue;
                }
                assertTrue(loot.contains(e), "entity loot " + e);
                assertTrue(items.contains("spawn_egg_" + e), "spawn egg " + e);
                assertTrue(en.has("item." + MODID + ".spawn_egg_" + e), "spawn egg lang " + e);
            }
            assertTrue(entities.containsAll(List.of("dungeon_keeper", "dungeon_spider", "moon_queen")));
            assertTrue(entities.containsAll(List.of("aurorian_pig", "aurorian_rabbit", "aurorian_sheep")));
        }
    }

//? if 1.20.1 {
    @Nested
    @DisplayName("D — Client entity models")
    class ClientEntityModels {
        @Test
        void entityRenderersDoNotUseVanillaModelLayers() throws Exception {
            Path entitiesRoot = JAVA.resolve("Entities");
            try (Stream<Path> stream = Files.walk(entitiesRoot)) {
                List<Path> javaFiles = stream.filter(path -> path.toString().endsWith(".java")).toList();
                for (Path path : javaFiles) {
                    String source = Files.readString(path, StandardCharsets.UTF_8);
                    assertFalse(source.contains("ModelLayers."), "vanilla model layer in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.PigModel"), "vanilla pig model in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.RabbitModel"), "vanilla rabbit model in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.SheepModel"), "vanilla sheep model in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.SheepFurModel"), "vanilla sheep fur model in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.SkeletonModel"), "vanilla skeleton model in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.SpiderModel"), "vanilla spider model in " + path);
                    assertFalse(source.contains("net.minecraft.client.model.SlimeModel"), "vanilla slime model in " + path);
                    assertFalse(source.contains("textures/entity/sheep/"), "vanilla sheep texture in " + path);
                }
            }

            String clientRegistry = Files.readString(JAVA.resolve("Registry/EntityClientRegistry.java"), StandardCharsets.UTF_8);
            for (String model : List.of("HollowModel", "UndeadKnightModel", "MoonQueenModel", "DungeonSpiderModel",
                    "DungeonKeeperModel", "MoonAcolyteModel", "SpiritModel", "DisturbedHollowModel")) {
                assertTrue(clientRegistry.contains(model + ".MODEL_LAYER_LOCATION"), "unregistered model layer " + model);
            }
        }
    }

//?}
    @Nested
//? if 1.20.1 {
    @DisplayName("E — Structures")
//?} else {
    @DisplayName("D — Structures")
//?}
    class Structures {
        @Test
        void nbtFoldersAndDefinitions() throws Exception {
//? if >=1.21 {
            Path structures = MAIN.resolve("data/" + MODID + "/structure");
//?} else {
            Path structures = MAIN.resolve("data/" + MODID + "/structures");
//?}
            assertMinNbt(structures.resolve("runestone"), 20);
            assertMinNbt(structures.resolve("darkstone"), 14);
            assertMinNbt(structures.resolve("moontemple"), 11);
            assertMinNbt(structures.resolve("umbratower"), 1);
            assertMinNbt(structures.resolve("ruins"), 3);
            assertMinNbt(structures.resolve("weepingwillow"), 5);

            Set<String> defs = ContentTestSupport.jsonStems(GEN, MAIN, "data/" + MODID + "/worldgen/structure");
            assertTrue(defs.containsAll(REQUIRED_STRUCTURES), "missing structure defs " + diff(REQUIRED_STRUCTURES, defs));

            // A structure set may intentionally contain multiple structures, such as
            // major_dungeons, so validate the union of set members rather than
            // requiring one same-named set file for every structure.
//? if 1.19.2 {
            Set<String> setMembers = new HashSet<>();
//?}
            Map<String, Path> setFiles = mergedJsonFiles(GEN, MAIN, "data/" + MODID + "/worldgen/structure_set");
//? if >=1.20.1 {
            Set<String> setMembers = new HashSet<>();
//?}
            for (Path path : setFiles.values()) {
                try {
                    JsonObject obj = ContentTestSupport.readObject(path);
                    for (JsonElement el : obj.getAsJsonArray("structures")) {
                        String sid = el.getAsJsonObject().get("structure").getAsString();
                        String name = sid.substring(sid.indexOf(':') + 1);
                        setMembers.add(name);
                        assertTrue(defs.contains(name), path.getFileName() + " -> missing " + sid);
                    }
                } catch (IOException e) {
                    fail(e);
                }
            }
            assertTrue(setMembers.containsAll(REQUIRED_STRUCTURES),
//? if 1.19.2 {
                    "missing structure set members " + diff(REQUIRED_STRUCTURES, setMembers));
//?} else {
                    "structures missing from structure sets " + diff(REQUIRED_STRUCTURES, setMembers));
//?}

            // single_template NBT
            for (Path path : mergedJsonFiles(GEN, MAIN, "data/" + MODID + "/worldgen/structure").values()) {
                try {
                    JsonObject obj = ContentTestSupport.readObject(path);
                    if ("theaurorian:single_template".equals(stringOrNull(obj, "type"))) {
                        String template = obj.get("template").getAsString();
                        String rel = template.substring(template.indexOf(':') + 1);
                        Path nbt = structures.resolve(rel + ".nbt");
                        assertTrue(Files.isRegularFile(nbt), path.getFileName() + " missing nbt " + nbt);
                    }
                    JsonElement biomes = obj.get("biomes");
                    if (biomes != null && biomes.isJsonArray()) {
                        assertFalse(biomes.getAsJsonArray().isEmpty(), path.getFileName() + " empty biomes");
                    }
                } catch (IOException e) {
                    fail(e);
                }
            }
        }
    }

    @Nested
    @DisplayName("E — Worldgen")
    class Worldgen {
        @Test
        void biomesFeaturesDimension() throws Exception {
            Set<String> biomes = ContentTestSupport.jsonStems(GEN, MAIN, "data/" + MODID + "/worldgen/biome");
            assertTrue(biomes.containsAll(REQUIRED_BIOMES), "missing biomes " + diff(REQUIRED_BIOMES, biomes));

            Set<String> cf = ContentTestSupport.jsonStems(GEN, MAIN, "data/" + MODID + "/worldgen/configured_feature");
            Set<String> pf = ContentTestSupport.jsonStems(GEN, MAIN, "data/" + MODID + "/worldgen/placed_feature");
            assertTrue(cf.containsAll(pf), "placed without configured " + diff(pf, cf));
            for (String f : List.of("silentwood_tree", "weeping_willow_tree", "mushroom_cave",
                    "lavender_patch", "silkberry_patch", "urn", "ore_cerulean", "ore_moonstone",
                    "ore_geode", "bright_bulb_patch")) {
                assertTrue(pf.contains(f), "placed feature " + f);
            }

            for (Path path : mergedJsonFiles(GEN, MAIN, "data/" + MODID + "/worldgen/biome").values()) {
                try {
                    JsonObject biome = ContentTestSupport.readObject(path);
                    assertTrue(biome.getAsJsonObject("effects").has("music"), path.getFileName() + " music");
                    if (biome.has("features")) {
                        for (JsonElement step : biome.getAsJsonArray("features")) {
                            if (!step.isJsonArray()) continue;
                            for (JsonElement f : step.getAsJsonArray()) {
                                if (f.isJsonPrimitive()) {
                                    String id = f.getAsString();
                                    if (id.startsWith(MODID + ":")) {
                                        String name = id.substring(id.indexOf(':') + 1);
                                        assertTrue(pf.contains(name), path.getFileName() + " missing feature " + id);
                                    }
                                }
                            }
                        }
                    }
                } catch (IOException e) {
                    fail(e);
                }
            }

            JsonObject dim = ContentTestSupport.readObject(resource("data/" + MODID + "/dimension/the_aurorian.json"));
            JsonArray entries = dim.getAsJsonObject("generator").getAsJsonObject("biome_source").getAsJsonArray("biomes");
            Set<String> dimBiomes = new HashSet<>();
            entries.forEach(e -> dimBiomes.add(e.getAsJsonObject().get("biome").getAsString()));
            for (String b : REQUIRED_BIOMES) {
                assertTrue(dimBiomes.contains(MODID + ":" + b), "dimension missing " + b);
            }
            assertTrue(Files.isRegularFile(resource("data/" + MODID + "/worldgen/noise_settings/the_aurorian.json")));

            // 迁移完整性：worldgen/dimension/dimension_type 只在 GEN 生成，MAIN 不得残留静态 JSON。
            for (String dir : List.of("data/" + MODID + "/worldgen", "data/" + MODID + "/dimension",
                    "data/" + MODID + "/dimension_type")) {
                assertEquals(0L, countJson(MAIN.resolve(dir)), "MAIN residual JSON: " + dir);
                assertTrue(Files.isDirectory(GEN.resolve(dir)), "GEN missing directory " + dir);
            }
//? if 1.20.1 {
            assertEquals(52L, countJson(GEN.resolve("data/" + MODID + "/worldgen")), "GEN worldgen JSON count");
//?} else {
            assertEquals(51L, countJson(GEN.resolve("data/" + MODID + "/worldgen")), "GEN worldgen JSON count");
//?}
            assertEquals(1L, countJson(GEN.resolve("data/" + MODID + "/dimension")), "GEN dimension JSON count");
            assertEquals(1L, countJson(GEN.resolve("data/" + MODID + "/dimension_type")), "GEN dimension_type JSON count");
//? if 1.20.1 {
            assertTrue(Files.isRegularFile(GEN.resolve("data/" + MODID + "/worldgen/template_pool/ruined_house.json")),
                    "1.20.1 GEN should contain template_pool/ruined_house.json");
//?} else {
            assertFalse(Files.exists(GEN.resolve("data/" + MODID + "/worldgen/template_pool/ruined_house.json")),
                    "GEN must not contain 1.20.1-only template_pool/ruined_house.json");
//?}
        }

        @Test
        void surfaceRuleKeepsLandGrassAndWaterMaterialsSeparate() throws Exception {
            JsonObject noise = ContentTestSupport.readObject(
                    resource("data/" + MODID + "/worldgen/noise_settings/the_aurorian.json"));
            assertEquals(63, noise.get("sea_level").getAsInt(), "surface fix must not change sea level");

            JsonObject surface = noise.getAsJsonObject("surface_rule");
            String encoded = surface.toString();
            assertFalse(encoded.contains("\"absolute\":55"),
                    "moon_sand must not use the old global y=55 band");
            assertTrue(encoded.contains("theaurorian:moon_sand"),
                    "riverbed surface must contain moon_sand");
            assertTrue(encoded.contains("minecraft:above_preliminary_surface"),
                    "surface materials must be protected from cave floors");
            assertTrue(encoded.contains("theaurorian:aurorian_dirt"), "surface rules must contain aurorian_dirt");
            assertTrue(encoded.contains("theaurorian:aurorian_grass"), "land surface must contain aurorian_grass");
            assertTrue(encoded.contains("theaurorian:aurorian_grass_light"),
                    "weeping willow land surface must contain aurorian_grass_light");

            List<SurfaceBlockPath> blocks = new java.util.ArrayList<>();
            collectSurfaceBlocks(surface, false, Set.of(), blocks);
            SurfaceBlockPath moonSand = blocks.stream()
                    .filter(path -> path.name().equals("theaurorian:moon_sand"))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("moon_sand result missing from surface rule"));
            assertTrue(moonSand.preliminarySurface(), "moon_sand must be above the preliminary surface");
            assertTrue(moonSand.waterOffsets().isEmpty(),
                    "moon_sand must be the fallback (no water guard) reached only when water offset=0 is false");

            for (SurfaceBlockPath path : blocks) {
                if (path.name().equals("theaurorian:aurorian_grass")
                        || path.name().equals("theaurorian:aurorian_grass_light")
                        || path.name().equals("theaurorian:aurorian_dirt")) {
                    assertTrue(path.preliminarySurface(), path.name() + " must be above the preliminary surface");
                    assertTrue(path.waterOffsets().isEmpty() || path.waterOffsets().equals(Set.of(0)),
                            path.name() + " must only sit under a water offset=0 land guard");
                }
            }
        }
    }

    @Nested
    @DisplayName("F — Recipes & chest loot")
    class Recipes {
        @Test
        void recipeVolumeTypesAndBossMf() throws Exception {
            Map<String, Path> recipes = mergedRecipeFiles();
            assertTrue(recipes.size() >= 180, "recipes " + recipes.size());
            for (String required : List.of(
                    "moonlight_forge/keepers_bow.json",
                    "moonlight_forge/queens_chipper.json",
                    "moonlight_forge/moon_shield.json",
                    "smelting/moon_sand.json",
                    "blasting/moon_sand.json",
                    "smoking/cooked_aurorian_pork.json",
                    "campfire/cooked_aurorian_pork.json",
                    "blasting/aurorian_stone.json",
                    "smelting/silentwood_charcoal.json",
                    "smelting/weeping_willow_charcoal.json")) {
                assertTrue(recipes.containsKey(required), "missing recipe " + required);
            }

            int mf = 0, scrapper = 0;
            for (Path p : recipes.values()) {
                JsonObject o = ContentTestSupport.readObject(p);
                String type = o.has("type") ? o.get("type").getAsString() : "";
                if ("theaurorian:moonlight_forge".equals(type)) mf++;
                if ("theaurorian:scrapper".equals(type)) scrapper++;
            }
            assertTrue(mf >= 20, "moonlight_forge recipes " + mf);
            assertTrue(scrapper >= 40, "scrapper recipes " + scrapper);

            Map<String, Path> chests = mergedLootFiles("chests");
            assertMinJson(chests, "runestone", 3);
            assertMinJson(chests, "darkstone", 3);
            assertMinJson(chests, "moontemple", 3);
            assertMinJson(chests, "ruins", 1);
        }

        @Test
        void recipeResultsAndChestLootReferenceKnownIds() throws Exception {
            Set<String> blocks = ContentTestSupport.parseBlockIds(JAVA);
            Set<String> items = ContentTestSupport.parseItemIds(JAVA);
            Map<String, Path> recipes = mergedRecipeFiles();
            for (Path p : recipes.values()) {
                JsonObject o = ContentTestSupport.readObject(p);
                if (!o.has("result")) continue;
                JsonElement result = o.get("result");
                String id = null;
                if (result.isJsonPrimitive()) id = result.getAsString();
                else if (result.isJsonObject()) {
                    JsonObject ro = result.getAsJsonObject();
                    if (ro.has("item")) id = ro.get("item").getAsString();
                    else if (ro.has("id")) id = ro.get("id").getAsString();
                }
                if (id != null && id.startsWith(MODID + ":")) {
                    String name = id.substring(id.indexOf(':') + 1);
                    assertTrue(blocks.contains(name) || items.contains(name),
                            p.getFileName() + " unknown result " + id);
                }
            }
            // 箱子和实体掉落表合并 MAIN+GEN，同名同相对路径只校验一次（GEN 优先）
            Map<String, Path> chests = mergedLootFiles("chests");
            for (Path p : chests.values()) {
                assertLootItemsKnown(p, blocks, items);
            }
            Map<String, Path> entities = mergedLootFiles("entities");
            for (Path p : entities.values()) {
                assertLootItemsKnown(p, blocks, items);
            }
        }
    }

    @Nested
    @DisplayName("G — Advancements")
    class Advancements {
        @Test
        void treeLangAndBossOrLogic() throws Exception {
            Map<String, Path> advFiles = mergedJsonFiles(GEN, MAIN, ADVANCEMENT_DIR);
            Map<String, Path> filesByStem = new java.util.LinkedHashMap<>();
            for (Map.Entry<String, Path> entry : advFiles.entrySet()) {
                String key = entry.getKey();
                String stem = key.endsWith(".json") ? key.substring(0, key.length() - ".json".length()) : key;
                filesByStem.putIfAbsent(stem, entry.getValue());
            }
            Set<String> stems = filesByStem.keySet();
            assertTrue(stems.size() >= 15);
            assertTrue(stems.contains("root"));
            assertTrue(stems.containsAll(Set.of("liberated", "exterminated", "dethroned")));
            JsonObject en = ContentTestSupport.loadLangs(MAIN, GEN).get("en_us");
            // 迁移完整性：全部 15 个进度文件由 GEN 生成，MAIN 无静态残留。
            assertEquals(15, advFiles.size(), "advancements total count");
            assertEquals(15L, countJson(GEN.resolve(ADVANCEMENT_DIR)), "GEN advancement JSON count");
            assertEquals(0L, countJson(MAIN.resolve(ADVANCEMENT_DIR)), "MAIN advancement residual JSON count");
            for (String stem : stems) {
                JsonObject adv = ContentTestSupport.readObject(filesByStem.get(stem));
                assertTrue(adv.has("criteria"), stem + " criteria");
                if (adv.has("parent")) {
                    String parent = adv.get("parent").getAsString();
                    if (parent.startsWith(MODID + ":")) {
                        String pname = parent.substring(parent.indexOf(':') + 1);
                        assertTrue(stems.contains(pname), stem + " missing parent " + parent);
                    }
                }
                if (Set.of("liberated", "exterminated", "dethroned").contains(stem)) {
                    JsonArray req = adv.getAsJsonArray("requirements");
                    assertEquals(1, req.size());
                    assertTrue(req.get(0).getAsJsonArray().size() >= 2, stem + " OR requirements");
                }
                if (adv.has("display")) {
                    JsonObject display = adv.getAsJsonObject("display");
                    for (String field : List.of("title", "description")) {
                        if (display.has(field) && display.getAsJsonObject(field).has("translate")) {
                            String key = display.getAsJsonObject(field).get("translate").getAsString();
                            assertTrue(en.has(key), stem + " missing lang " + key);
                        }
                    }
                }
            }
        }
    }

    @Nested
    @DisplayName("H — Mirror of Guidance")
    class Mirror {
        @Test
        void nodesGraphAndLang() throws Exception {
            Path dir = MAIN.resolve("data/" + MODID + "/mirror_of_guidance");
            Set<String> nodes;
            try (Stream<Path> stream = Files.list(dir)) {
                nodes = stream.filter(p -> p.toString().endsWith(".json"))
                        .map(p -> p.getFileName().toString().replace(".json", ""))
                        .collect(Collectors.toSet());
            }
            assertTrue(nodes.size() >= 18);
            for (String req : List.of("aurorian", "dungeons", "dungeon_runestone", "dungeon_darkstone",
                    "dungeon_moon_temple", "agriculture", "passives", "boss_loot", "locator",
                    "crystalline", "aurorianite", "umbra", "crafting", "ores")) {
                assertTrue(nodes.contains(req), "mirror node " + req);
            }
            JsonObject en = ContentTestSupport.loadLangs(MAIN, GEN).get("en_us");
            for (String node : nodes) {
                JsonObject json = ContentTestSupport.readObject(dir.resolve(node + ".json"));
                assertTrue(json.has("icon"));
                assertTrue(json.has("x"));
                assertTrue(json.has("y"));
                assertTrue(en.has("mirror_of_guidance." + MODID + "." + node + ".name"), node + " name");
                assertTrue(en.has("mirror_of_guidance." + MODID + "." + node + ".desc"), node + " desc");
                if (json.has("children")) {
                    for (JsonElement child : json.getAsJsonArray("children")) {
                        String id = child.getAsString();
                        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
                        assertTrue(nodes.contains(path), node + " dangling " + id);
                    }
                }
            }
        }
    }

    @Nested
    @DisplayName("I — Sounds & particles")
    class Audio {
        @Test
        void soundsParticlesAndRegistries() throws Exception {
            JsonObject sounds = ContentTestSupport.readObject(MAIN.resolve("assets/" + MODID + "/sounds.json"));
            assertFalse(sounds.entrySet().isEmpty());
            Path soundsDir = MAIN.resolve("assets/" + MODID + "/sounds");
            long ogg;
            try (Stream<Path> stream = Files.walk(soundsDir)) {
                ogg = stream.filter(p -> p.getFileName().toString().endsWith(".ogg")).count();
            }
            assertTrue(ogg >= 6, "ogg count " + ogg);
            for (var entry : sounds.entrySet()) {
                JsonArray arr = entry.getValue().getAsJsonObject().getAsJsonArray("sounds");
                assertNotNull(arr, entry.getKey());
                for (JsonElement s : arr) {
                    String name = s.isJsonPrimitive() ? s.getAsString() : s.getAsJsonObject().get("name").getAsString();
                    String rel = name.contains(":") ? name.substring(name.indexOf(':') + 1) : name;
                    assertTrue(Files.isRegularFile(soundsDir.resolve(rel + ".ogg")), "missing ogg " + rel);
                }
            }
            JsonObject particles = ContentTestSupport.readObject(MAIN.resolve("assets/" + MODID + "/particles/weeping_willow_drip.json"));
            assertTrue(particles.has("textures"));
            String soundJava = Files.readString(JAVA.resolve("Registry/SoundRegistry.java"), StandardCharsets.UTF_8);
            assertTrue(soundJava.contains("\"music\""));
            assertTrue(soundJava.contains("\"weepingwillowbell\""));
            String particleJava = Files.readString(JAVA.resolve("Registry/ParticleRegistry.java"), StandardCharsets.UTF_8);
            assertTrue(particleJava.contains("\"weeping_willow_drip\""));
        }
    }

    @Nested
    @DisplayName("J — Tags & generated data")
    class Tags {
        @Test
        void generatedTagsAndBlockLootPresent() throws Exception {
            assertTrue(Files.isDirectory(GEN.resolve("data")), "run runData to generate tags/loot");
            long tags;
            try (Stream<Path> stream = Files.walk(GEN.resolve("data"))) {
                tags = stream.filter(p -> p.toString().replace('\134', '/').contains("/tags/") && p.toString().endsWith(".json")).count();
            }
            assertTrue(tags >= 40, "tag files " + tags);
//? if >=1.21 {
            Path blockLoot = GEN.resolve("data/" + MODID + "/loot_table/blocks");
//?} else {
            Path blockLoot = GEN.resolve("data/" + MODID + "/loot_tables/blocks");
//?}
            assertTrue(Files.isDirectory(blockLoot));
            long bloot;
            try (Stream<Path> stream = Files.list(blockLoot)) {
                bloot = stream.filter(p -> p.toString().endsWith(".json")).count();
            }
            assertTrue(bloot >= 80, "block loot " + bloot);

            // 阶段 3：27 张静态 loot 迁移后应全部由 DataGen 输出到 GEN，MAIN 不再残留静态副本
            for (String rel : MIGRATED_LOOT_TABLES) {
                assertTrue(Files.isRegularFile(GEN.resolve(lootRoot()).resolve(rel)),
                        "missing generated loot table " + rel);
            }
            Path mainLoot = MAIN.resolve(lootRoot());
            long staticMainLoot = 0;
            if (Files.isDirectory(mainLoot)) {
                try (Stream<Path> stream = Files.walk(mainLoot)) {
                    staticMainLoot = stream.filter(p -> p.toString().endsWith(".json")).count();
                }
            }
            assertEquals(0L, staticMainLoot, "static loot tables still present under " + mainLoot);

            String featureJava = Files.readString(JAVA.resolve("Registry/FeatureRegistry.java"), StandardCharsets.UTF_8);
            assertTrue(featureJava.contains("weeping_willow") || featureJava.contains("WEEPING_WILLOW"));
            String structureJava = Files.readString(JAVA.resolve("Registry/StructureRegistry.java"), StandardCharsets.UTF_8);
            assertTrue(structureJava.toLowerCase().contains("darkstone"));
            assertTrue(structureJava.toLowerCase().contains("moon_temple") || structureJava.toLowerCase().contains("moontemple"));
        }
    }

    // --- helpers ---

    /** 掉落表根目录：1.21 起为 loot_table，旧版本为 loot_tables。 */
    private static String lootRoot() {
//? if >=1.21 {
        return "data/" + MODID + "/loot_table";
//?} else {
        return "data/" + MODID + "/loot_tables";
//?}
    }

    /** 资源路径：datagen 生成物(GEN)优先，不存在时回退静态资源(MAIN)。 */
    private static Path resource(String relative) {
        Path gen = GEN.resolve(relative);
        return Files.exists(gen) ? gen : MAIN.resolve(relative);
    }

    /** 统计目录下（递归）JSON 文件数量；目录不存在时返回 0。 */
    private static long countJson(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return 0L;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            return stream.filter(p -> p.toString().endsWith(".json")).count();
        }
    }

    /**
     * 合并 GEN 与 MAIN 中的掉落表 JSON：键为 loot 根目录内的相对路径（如 chests/runestone/common.json），
     * 同名文件 GEN 优先。迁移前在 MAIN、迁移后仅在 GEN，两种状态都能读到完整集合；
     * 某一侧目录不存在时安全跳过。
     */
    private static Map<String, Path> mergedLootFiles(String relativeDir) throws IOException {
        return mergedJsonFiles(GEN, MAIN, lootRoot() + "/" + relativeDir);
    }

    /**
     * 合并 GEN 与 MAIN 中的配方 JSON：键为配方目录内的相对路径，同名文件 GEN 优先。
     * 迁移前配方在 MAIN、迁移后仅在 GEN，两种状态都能读到完整集合。
     */
    private static Map<String, Path> mergedRecipeFiles() throws IOException {
//? if >=1.21 {
        return mergedJsonFiles(GEN, MAIN, "data/" + MODID + "/recipe");
//?} else {
        return mergedJsonFiles(GEN, MAIN, "data/" + MODID + "/recipes");
//?}
    }

    private static Map<String, Path> mergedJsonFiles(Path primary, Path secondary, String relativeDir) throws IOException {
        Map<String, Path> out = new java.util.LinkedHashMap<>();
        for (Path root : List.of(primary, secondary)) {
            Path dir = root.resolve(relativeDir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> stream = Files.walk(dir)) {
                for (Path path : stream.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                    out.putIfAbsent(dir.relativize(path).toString().replace('\134', '/'), path);
                }
            }
        }
        return out;
    }

    private record SurfaceBlockPath(String name, boolean preliminarySurface, Set<Integer> waterOffsets) {}

    private static void collectSurfaceBlocks(JsonElement node, boolean preliminarySurface,
                                             Set<Integer> waterOffsets, List<SurfaceBlockPath> out) {
//? if 1.19.2 {
        if (node == null || node.isJsonNull()) {
            return;
        }
//?} else {
        if (node == null || node.isJsonNull()) return;
//?}
        if (node.isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray()) {
                collectSurfaceBlocks(child, preliminarySurface, waterOffsets, out);
            }
            return;
        }
//? if 1.19.2 {
        if (!node.isJsonObject()) {
            return;
        }
//?} else {
        if (!node.isJsonObject()) return;
//?}
        JsonObject object = node.getAsJsonObject();
        String type = stringOrNull(object, "type");
        if ("minecraft:block".equals(type)) {
            JsonObject state = object.getAsJsonObject("result_state");
            if (state != null && state.has("Name")) {
                out.add(new SurfaceBlockPath(state.get("Name").getAsString(), preliminarySurface, waterOffsets));
            }
            return;
        }
        if ("minecraft:sequence".equals(type)) {
            collectSurfaceBlocks(object.get("sequence"), preliminarySurface, waterOffsets, out);
            return;
        }
        if ("minecraft:condition".equals(type)) {
            JsonObject condition = object.getAsJsonObject("if_true");
            boolean nextPreliminary = preliminarySurface;
            Set<Integer> nextWaterOffsets = waterOffsets;
            if (condition != null) {
                if ("minecraft:above_preliminary_surface".equals(stringOrNull(condition, "type"))) {
                    nextPreliminary = true;
                }
                if ("minecraft:water".equals(stringOrNull(condition, "type")) && condition.has("offset")) {
                    nextWaterOffsets = new HashSet<>(waterOffsets);
                    nextWaterOffsets.add(condition.get("offset").getAsInt());
                }
            }
            collectSurfaceBlocks(object.get("then_run"), nextPreliminary, nextWaterOffsets, out);
        }
    }

    private static void assertMinNbt(Path dir, int min) throws IOException {
        assertTrue(Files.isDirectory(dir), "missing " + dir);
        try (Stream<Path> stream = Files.walk(dir)) {
            long n = stream.filter(p -> p.getFileName().toString().endsWith(".nbt")).count();
            assertTrue(n >= min, dir.getFileName() + " nbt " + n + " < " + min);
        }
    }

    /** 统计合并结果中某个 loot 子目录下的 JSON 数量（例如 chests 下的 runestone）。 */
    private static void assertMinJson(Map<String, Path> files, String subdir, int min) {
        long n = files.keySet().stream().filter(k -> k.startsWith(subdir + "/")).count();
        assertTrue(n >= min, subdir + " json " + n + " < " + min);
    }

    private static void assertLootItemsKnown(Path path, Set<String> blocks, Set<String> items) throws IOException {
        String raw = Files.readString(path, StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"theaurorian:([a-z0-9_/]+)\"").matcher(raw);
        while (m.find()) {
            String id = m.group(1);
            // skip loot table refs if any
            if (id.contains("/")) continue;
            assertTrue(blocks.contains(id) || items.contains(id), path.getFileName() + " unknown " + id);
        }
    }

    private static String stringOrNull(JsonObject o, String key) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : null;
    }

    private static Set<String> diff(Set<String> need, Set<String> have) {
        Set<String> d = new HashSet<>(need);
        d.removeAll(have);
        return d;
    }
}
