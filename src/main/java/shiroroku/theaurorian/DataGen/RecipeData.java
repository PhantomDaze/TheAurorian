package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 全版本共享的配方数据源（共 274 条）。
 *
 * <p>JSON 一律采用旧版（1.19.2 / 1.20.1）的配方结构，1.21+ 在输出前由
 * {@link RecipeAdapter#toModern(JsonObject)} 转换。Tinkers 配方仅在 1.19.2 / 1.20.1 输出。</p>
 */
public final class RecipeData {

    /** 一条配方：相对于 {@code data/theaurorian/recipes/} 的路径（不含 .json）、旧版 JSON 与是否仅 Tinkers。 */
    public record Recipe(String path, JsonObject legacyJson, boolean tinkersOnly) {
    }

    private static final String CRAFTING_SHAPED = "minecraft:crafting_shaped";
    private static final String CRAFTING_SHAPELESS = "minecraft:crafting_shapeless";
    private static final String SCRAPPER = "theaurorian:scrapper";
    private static final String MOONLIGHT_FORGE = "theaurorian:moonlight_forge";

    private RecipeData() {
    }

    /**
     * 返回全部 274 条配方。每次调用都会重新构建一份 JSON，调用方可自由读取或修改。
     */
    public static List<Recipe> all() {
        List<Recipe> recipes = new ArrayList<>(274);

        // ---------- blasting/（高炉配方：minecraft:blasting × 8，共 8 条）----------
        recipes.add(cooking("minecraft:blasting", "blasting/aurorian_coal",
                item("theaurorian:aurorian_coal_ore"), "theaurorian:aurorian_coal",
                1.0, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/aurorian_stone",
                item("theaurorian:aurorian_cobblestone"), "theaurorian:aurorian_stone",
                0.1, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/cerulean_ingot",
                item("theaurorian:cerulean_ore"), "theaurorian:cerulean_ingot",
                1.0, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/cerulean_ingot_deepslate",
                item("theaurorian:deepslate_cerulean_ore"), "theaurorian:cerulean_ingot",
                1.0, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/crystal", item("theaurorian:geode"), "theaurorian:crystal", 1.0, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/moon_sand",
                item("theaurorian:moon_sand"), "theaurorian:moon_glass",
                0.1, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/moonstone_ingot",
                item("theaurorian:moonstone_ore"), "theaurorian:moonstone_ingot",
                1.0, 100));
        recipes.add(cooking("minecraft:blasting", "blasting/moonstone_ingot_deepslate",
                item("theaurorian:deepslate_moonstone_ore"), "theaurorian:moonstone_ingot",
                1.0, 100));

        // ---------- campfire/（营火烹饪配方：minecraft:campfire_cooking × 1，共 1 条）----------
        recipes.add(cooking("minecraft:campfire_cooking", "campfire/cooked_aurorian_pork",
                item("theaurorian:aurorian_pork"), "theaurorian:cooked_aurorian_pork",
                0.35, 600));

        // ---------- moonlight_forge/（月光熔炉配方：theaurorian:moonlight_forge × 23，共 23 条）----------
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_axe",
                "theaurorian:moonstone_axe",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_axe"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_boots",
                "theaurorian:cerulean_boots",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_boots"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_chestplate",
                "theaurorian:cerulean_chestplate",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_chestplate"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_helmet",
                "theaurorian:cerulean_helmet",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_helmet"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_hoe",
                "theaurorian:moonstone_hoe",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_hoe"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_leggings",
                "theaurorian:cerulean_leggings",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_leggings"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_pickaxe",
                "theaurorian:moonstone_pickaxe",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_pickaxe"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_shovel",
                "theaurorian:moonstone_shovel",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_shovel"));
        recipes.add(moonlightForge("moonlight_forge/aurorian_steel_sword",
                "theaurorian:moonstone_sword",
                "theaurorian:aurorian_steel_ingot", "theaurorian:aurorian_steel_sword"));
        recipes.add(moonlightForge("moonlight_forge/aurorianite_axe",
                "theaurorian:moonstone_axe",
                "theaurorian:aurorianite_ingot", "theaurorian:aurorianite_axe"));
        recipes.add(moonlightForge("moonlight_forge/aurorianite_pickaxe",
                "theaurorian:moonstone_pickaxe",
                "theaurorian:aurorianite_ingot", "theaurorian:aurorianite_pickaxe"));
        recipes.add(moonlightForge("moonlight_forge/aurorianite_shovel",
                "theaurorian:moonstone_shovel",
                "theaurorian:aurorianite_ingot", "theaurorian:aurorianite_shovel"));
        recipes.add(moonlightForge("moonlight_forge/aurorianite_sword",
                "theaurorian:moonstone_sword",
                "theaurorian:aurorianite_ingot", "theaurorian:aurorianite_sword"));
        recipes.add(moonlightForge("moonlight_forge/crystalline_pickaxe",
                "theaurorian:moonstone_pickaxe",
                "theaurorian:crystalline_ingot", "theaurorian:crystalline_pickaxe"));
        recipes.add(moonlightForge("moonlight_forge/crystalline_shield",
                "theaurorian:moonstone_shield",
                "theaurorian:crystalline_ingot", "theaurorian:crystalline_shield"));
        recipes.add(moonlightForge("moonlight_forge/crystalline_sword",
                "theaurorian:moonstone_sword",
                "theaurorian:crystalline_ingot", "theaurorian:crystalline_sword"));
        recipes.add(moonlightForge("moonlight_forge/keepers_bow",
                "theaurorian:silentwood_bow",
                "theaurorian:trophy_keeper", "theaurorian:keepers_bow"));
        recipes.add(moonlightForge("moonlight_forge/moon_shield",
                "theaurorian:moonstone_shield",
                "theaurorian:trophy_moon_queen", "theaurorian:moon_shield"));
        recipes.add(moonlightForge("moonlight_forge/queens_chipper",
                "theaurorian:aurorian_steel_pickaxe",
                "theaurorian:trophy_moon_queen", "theaurorian:queens_chipper"));
        recipes.add(moonlightForge("moonlight_forge/umbra_chestplate",
                "theaurorian:cerulean_chestplate",
                "theaurorian:umbra_ingot", "theaurorian:umbra_chestplate"));
        recipes.add(moonlightForge("moonlight_forge/umbra_greatsword",
                "theaurorian:moonstone_sword",
                "theaurorian:umbra_ingot", "theaurorian:umbra_greatsword"));
        recipes.add(moonlightForge("moonlight_forge/umbra_pickaxe",
                "theaurorian:moonstone_pickaxe",
                "theaurorian:umbra_ingot", "theaurorian:umbra_pickaxe"));
        recipes.add(moonlightForge("moonlight_forge/umbra_shield",
                "theaurorian:moonstone_shield",
                "theaurorian:umbra_ingot", "theaurorian:umbra_shield"));

        // ---------- scrapper/（回收器配方：theaurorian:scrapper × 74，共 74 条）----------
        recipes.add(scrapper("scrapper/absorption_orb", "theaurorian:absorption_orb", "theaurorian:crystalline_scrap", 8));
        recipes.add(scrapper("scrapper/amulet_of_chroma", "theaurorian:amulet_of_chroma", "theaurorian:crystalline_scrap", 8));
        recipes.add(scrapper("scrapper/aurorian_furnace", "theaurorian:aurorian_furnace", "theaurorian:aurorian_cobblestone", 5));
        recipes.add(scrapper("scrapper/aurorian_steel_axe", "theaurorian:aurorian_steel_axe", "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_boots", "theaurorian:aurorian_steel_boots",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_chestplate", "theaurorian:aurorian_steel_chestplate",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_helmet", "theaurorian:aurorian_steel_helmet",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_hoe", "theaurorian:aurorian_steel_hoe", "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_leggings", "theaurorian:aurorian_steel_leggings",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_pickaxe", "theaurorian:aurorian_steel_pickaxe",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_shovel", "theaurorian:aurorian_steel_shovel",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_steel_sword", "theaurorian:aurorian_steel_sword",
                "theaurorian:aurorian_steel_nugget", 6));
        recipes.add(scrapper("scrapper/aurorian_stone_axe", "theaurorian:aurorian_stone_axe", "theaurorian:aurorian_cobblestone", 2));
        recipes.add(scrapper("scrapper/aurorian_stone_hoe", "theaurorian:aurorian_stone_hoe", "theaurorian:aurorian_cobblestone", 1));
        recipes.add(scrapper("scrapper/aurorian_stone_pickaxe", "theaurorian:aurorian_stone_pickaxe",
                "theaurorian:aurorian_cobblestone", 2));
        recipes.add(scrapper("scrapper/aurorian_stone_shovel", "theaurorian:aurorian_stone_shovel",
                "theaurorian:aurorian_cobblestone", 1));
        recipes.add(scrapper("scrapper/aurorian_stone_sickle", "theaurorian:aurorian_stone_sickle",
                "theaurorian:aurorian_cobblestone", 2));
        recipes.add(scrapper("scrapper/aurorian_stone_sword", "theaurorian:aurorian_stone_sword", "theaurorian:aurorian_cobblestone", 1));
        recipes.add(scrapper("scrapper/aurorianite_axe", "theaurorian:aurorianite_axe", "theaurorian:aurorianite_scrap", 6));
        recipes.add(scrapper("scrapper/aurorianite_pickaxe", "theaurorian:aurorianite_pickaxe", "theaurorian:aurorianite_scrap", 6));
        recipes.add(scrapper("scrapper/aurorianite_shovel", "theaurorian:aurorianite_shovel", "theaurorian:aurorianite_scrap", 6));
        recipes.add(scrapper("scrapper/aurorianite_sword", "theaurorian:aurorianite_sword", "theaurorian:aurorianite_scrap", 6));
        recipes.add(scrapper("scrapper/cerulean_arrow", "theaurorian:cerulean_arrow", "theaurorian:cerulean_nugget", 1));
        recipes.add(scrapper("scrapper/cerulean_boots", "theaurorian:cerulean_boots", "theaurorian:cerulean_nugget", 24));
        recipes.add(scrapper("scrapper/cerulean_chestplate", "theaurorian:cerulean_chestplate", "theaurorian:cerulean_nugget", 48));
        recipes.add(scrapper("scrapper/cerulean_helmet", "theaurorian:cerulean_helmet", "theaurorian:cerulean_nugget", 30));
        recipes.add(scrapper("scrapper/cerulean_leggings", "theaurorian:cerulean_leggings", "theaurorian:cerulean_nugget", 42));
        recipes.add(scrapper("scrapper/cerulean_shield", "theaurorian:cerulean_shield", "theaurorian:cerulean_nugget", 36));
        recipes.add(scrapper("scrapper/chimney", "theaurorian:chimney", "theaurorian:cerulean_nugget", 18));
        recipes.add(scrapper("scrapper/crystal_arrow", "theaurorian:crystal_arrow", "theaurorian:umbra_scrap", 8));
        recipes.add(scrapper("scrapper/crystalline_pickaxe", "theaurorian:crystalline_pickaxe", "theaurorian:crystalline_scrap", 6));
        recipes.add(scrapper("scrapper/crystalline_shield", "theaurorian:crystalline_shield", "theaurorian:crystalline_scrap", 6));
        recipes.add(scrapper("scrapper/crystalline_sword", "theaurorian:crystalline_sword", "theaurorian:crystalline_scrap", 6));
        recipes.add(scrapper("scrapper/dark_amulet", "theaurorian:dark_amulet", "theaurorian:umbra_scrap", 8));
        recipes.add(scrapper("scrapper/diamond_horse_armor", "minecraft:diamond_horse_armor", "minecraft:diamond", 5));
        recipes.add(scrapper("scrapper/emerald_amulet", "theaurorian:emerald_amulet", "minecraft:emerald", 1));
        recipes.add(scrapper("scrapper/golden_axe", "minecraft:golden_axe", "minecraft:gold_nugget", 18));
        recipes.add(scrapper("scrapper/golden_boots", "minecraft:golden_boots", "minecraft:gold_nugget", 24));
        recipes.add(scrapper("scrapper/golden_chestplate", "minecraft:golden_chestplate", "minecraft:gold_nugget", 48));
        recipes.add(scrapper("scrapper/golden_helmet", "minecraft:golden_helmet", "minecraft:gold_nugget", 30));
        recipes.add(scrapper("scrapper/golden_hoe", "minecraft:golden_hoe", "minecraft:gold_nugget", 12));
        recipes.add(scrapper("scrapper/golden_horse_armor", "minecraft:golden_horse_armor", "minecraft:gold_nugget", 48));
        recipes.add(scrapper("scrapper/golden_leggings", "minecraft:golden_leggings", "minecraft:gold_nugget", 42));
        recipes.add(scrapper("scrapper/golden_pickaxe", "minecraft:golden_pickaxe", "minecraft:gold_nugget", 18));
        recipes.add(scrapper("scrapper/golden_shovel", "minecraft:golden_shovel", "minecraft:gold_nugget", 6));
        recipes.add(scrapper("scrapper/golden_sword", "minecraft:golden_sword", "minecraft:gold_nugget", 12));
        recipes.add(scrapper("scrapper/iron_axe", "minecraft:iron_axe", "minecraft:iron_nugget", 18));
        recipes.add(scrapper("scrapper/iron_boots", "minecraft:iron_boots", "minecraft:iron_nugget", 24));
        recipes.add(scrapper("scrapper/iron_chestplate", "minecraft:iron_chestplate", "minecraft:iron_nugget", 48));
        recipes.add(scrapper("scrapper/iron_helmet", "minecraft:iron_helmet", "minecraft:iron_nugget", 30));
        recipes.add(scrapper("scrapper/iron_hoe", "minecraft:iron_hoe", "minecraft:iron_nugget", 12));
        recipes.add(scrapper("scrapper/iron_horse_armor", "minecraft:iron_horse_armor", "minecraft:iron_nugget", 48));
        recipes.add(scrapper("scrapper/iron_leggings", "minecraft:iron_leggings", "minecraft:iron_nugget", 42));
        recipes.add(scrapper("scrapper/iron_pickaxe", "minecraft:iron_pickaxe", "minecraft:iron_nugget", 18));
        recipes.add(scrapper("scrapper/iron_shovel", "minecraft:iron_shovel", "minecraft:iron_nugget", 6));
        recipes.add(scrapper("scrapper/iron_sword", "minecraft:iron_sword", "minecraft:iron_nugget", 12));
        recipes.add(scrapper("scrapper/keepers_amulet", "theaurorian:keepers_amulet", "theaurorian:aurorianite_scrap", 8));
        recipes.add(scrapper("scrapper/living_divining_rod", "theaurorian:living_divining_rod", "theaurorian:aurorianite_scrap", 4));
        recipes.add(scrapper("scrapper/lockpicks", "theaurorian:lockpicks", "theaurorian:cerulean_nugget", 16));
        recipes.add(scrapper("scrapper/moonstone_axe", "theaurorian:moonstone_axe", "theaurorian:moonstone_nugget", 18));
        recipes.add(scrapper("scrapper/moonstone_hoe", "theaurorian:moonstone_hoe", "theaurorian:moonstone_nugget", 12));
        recipes.add(scrapper("scrapper/moonstone_pickaxe", "theaurorian:moonstone_pickaxe", "theaurorian:moonstone_nugget", 18));
        recipes.add(scrapper("scrapper/moonstone_shield", "theaurorian:moonstone_shield", "theaurorian:moonstone_nugget", 36));
        recipes.add(scrapper("scrapper/moonstone_shovel", "theaurorian:moonstone_shovel", "theaurorian:moonstone_nugget", 6));
        recipes.add(scrapper("scrapper/moonstone_sickle", "theaurorian:moonstone_sickle", "theaurorian:moonstone_nugget", 24));
        recipes.add(scrapper("scrapper/moonstone_sword", "theaurorian:moonstone_sword", "theaurorian:moonstone_nugget", 12));
        recipes.add(scrapper("scrapper/ruby_amulet", "theaurorian:ruby_amulet", "minecraft:redstone", 1));
        recipes.add(scrapper("scrapper/saddle", "minecraft:saddle", "minecraft:iron_nugget", 9));
        recipes.add(scrapper("scrapper/sapphire_amulet", "theaurorian:sapphire_amulet", "minecraft:lapis_lazuli", 1));
        recipes.add(scrapper("scrapper/spiked_chestplate", "theaurorian:spiked_chestplate", "theaurorian:umbra_scrap", 8));
        recipes.add(scrapper("scrapper/umbra_chestplate", "theaurorian:umbra_chestplate", "theaurorian:umbra_scrap", 6));
        recipes.add(scrapper("scrapper/umbra_greatsword", "theaurorian:umbra_greatsword", "theaurorian:umbra_scrap", 6));
        recipes.add(scrapper("scrapper/umbra_pickaxe", "theaurorian:umbra_pickaxe", "theaurorian:umbra_scrap", 6));
        recipes.add(scrapper("scrapper/umbra_shield", "theaurorian:umbra_shield", "theaurorian:umbra_scrap", 6));

        // ---------- shaped/（有序/无序合成配方（旧路径）：minecraft:crafting_shaped × 84，minecraft:crafting_shapeless × 4，共 88 条）----------
        recipes.add(shaped("shaped/anvil_from_cerulean", "minecraft:anvil",
                pattern("###", " I ", "III"),
                key("#", item("theaurorian:cerulean_block"), "I", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/aurorian_cobblestone_slab", "theaurorian:aurorian_cobblestone_slab", 6,
                pattern("SSS"),
                key("S", item("theaurorian:aurorian_cobblestone"))));
        recipes.add(shaped("shaped/aurorian_cobblestone_stairs", "theaurorian:aurorian_cobblestone_stairs", 4,
                pattern("S  ", "SS ", "SSS"),
                key("S", item("theaurorian:aurorian_cobblestone"))));
        recipes.add(shaped("shaped/aurorian_cobblestone_wall", "theaurorian:aurorian_cobblestone_wall", 6,
                pattern("SSS", "SSS"),
                key("S", item("theaurorian:aurorian_cobblestone"))));
        recipes.add(shaped("shaped/aurorian_deepslate_slab", "theaurorian:aurorian_deepslate_slab", 6,
                pattern("SSS"),
                key("S", item("theaurorian:aurorian_deepslate"))));
        recipes.add(shaped("shaped/aurorian_deepslate_stairs", "theaurorian:aurorian_deepslate_stairs", 4,
                pattern("S  ", "SS ", "SSS"),
                key("S", item("theaurorian:aurorian_deepslate"))));
        recipes.add(shaped("shaped/aurorian_deepslate_wall", "theaurorian:aurorian_deepslate_wall", 6,
                pattern("SSS", "SSS"),
                key("S", item("theaurorian:aurorian_deepslate"))));
        recipes.add(shaped("shaped/aurorian_furnace", "theaurorian:aurorian_furnace",
                pattern("III", "I I", "III"),
                key("I", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/aurorian_portal_frame", "theaurorian:aurorian_portal_frame", 14,
                pattern("AAA", "A A", "AAA"),
                key("A", item("theaurorian:aurorian_stone"))));
        recipes.add(shaped("shaped/aurorianite_ingot", "theaurorian:aurorianite_ingot",
                pattern("III", "III", "III"),
                key("I", item("theaurorian:aurorianite_scrap"))));
        recipes.add(shaped("shaped/bowl_from_silentwood", "minecraft:bowl",
                pattern("# #", " # "),
                key("#", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/cerulean_arrow", "theaurorian:cerulean_arrow",
                pattern("I", "S", "L"),
                key(
                        "I", item("theaurorian:cerulean_nugget"),
                        "S", tag("forge:rods/wooden"),
                        "L", item("theaurorian:silentwood_leaves"))));
        recipes.add(shaped("shaped/cerulean_ingot", "theaurorian:cerulean_ingot",
                pattern("III", "III", "III"),
                key("I", item("theaurorian:cerulean_nugget"))));
        recipes.add(shaped("shaped/chimney", "theaurorian:chimney",
                pattern("ISI", "ISI", "ISI"),
                key("I", tag("theaurorian:aurorian_stones"), "S", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/coal_from_aurorian_coal", "minecraft:coal", 4,
                pattern("##", "##"),
                key("#", item("theaurorian:aurorian_coal"))));
        recipes.add(shaped("shaped/crystal_arrow", "theaurorian:crystal_arrow", 6,
                pattern("I", "S", "L"),
                key(
                        "I", item("theaurorian:crystal"),
                        "S", tag("forge:rods/wooden"),
                        "L", item("theaurorian:silentwood_leaves"))));
        recipes.add(shaped("shaped/crystalline_ingot", "theaurorian:crystalline_ingot",
                pattern("III", "III", "III"),
                key("I", item("theaurorian:crystalline_scrap"))));
        recipes.add(shaped("shaped/cup", "theaurorian:cup",
                pattern("SI"),
                key("I", item("theaurorian:silentwood_stick"), "S", tag("forge:rods/wooden"))));
        recipes.add(shaped("shaped/dungeon_locator", "theaurorian:dungeon_locator",
                pattern("IOI", "OXO", "IOI"),
                key(
                        "I", item("theaurorian:cerulean_nugget"),
                        "O", item("theaurorian:moonstone_nugget"),
                        "X", item("theaurorian:aurorian_glass"))));
        recipes.add(shaped("shaped/lavender_bread", "theaurorian:lavender_bread", 1,
                pattern("###"),
                key("#", item("theaurorian:lavender"))));
        recipes.add(shaped("shaped/lockpicks", "theaurorian:lockpicks",
                pattern("I I", "SS ", "SSI"),
                key("I", item("theaurorian:cerulean_ingot"), "S", tag("forge:rods/wooden"))));
        recipes.add(shaped("shaped/mirror_of_guidance", "theaurorian:mirror_of_guidance",
                pattern(" A ", "ASA", " A "),
                key("A", item("theaurorian:aurorian_portal_frame"), "S", tag("forge:glass"))));
        recipes.add(shaped("shaped/moonlight_forge", "theaurorian:moonlight_forge",
                pattern(" S ", "IOI", "OOO"),
                key(
                        "S", item("theaurorian:moon_gem"),
                        "I", item("theaurorian:moonstone_ingot"),
                        "O", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/moonstone_ingot", "theaurorian:moonstone_ingot",
                pattern("III", "III", "III"),
                key("I", item("theaurorian:moonstone_nugget"))));
        recipes.add(shaped("shaped/scrapper", "theaurorian:scrapper",
                pattern("III", "ISI", "CCC"),
                key(
                        "I", item("theaurorian:cerulean_ingot"),
                        "S", item("theaurorian:aurorian_furnace"),
                        "C", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/silentwood_chest", "theaurorian:silentwood_chest",
                pattern("SSS", "S S", "SSS"),
                key("S", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood_crafting_table", "theaurorian:silentwood_crafting_table",
                pattern("II", "II"),
                key("I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood_fence", "theaurorian:silentwood_fence", 3,
                pattern("SAS", "SAS"),
                key("S", item("theaurorian:silentwood_planks"), "A", tag("forge:rods/wooden"))));
        recipes.add(shaped("shaped/silentwood_slab", "theaurorian:silentwood_slab", 6,
                pattern("SSS"),
                key("S", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood_stairs", "theaurorian:silentwood_stairs", 4,
                pattern("S  ", "SS ", "SSS"),
                key("S", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood_stick", "theaurorian:silentwood_stick", 4,
                pattern("S", "S"),
                key("S", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silkberry_jam", "theaurorian:silkberry_jam",
                pattern("II", "II"),
                key("I", item("theaurorian:silkberry"))));
        recipes.add(shaped("shaped/slime_boots", "theaurorian:slime_boots",
                pattern("I I", "O O"),
                key("I", item("theaurorian:aurorian_slime_ball"), "O", item("theaurorian:moon_gem"))));
        recipes.add(shaped("shaped/smithing_table", "minecraft:smithing_table",
                pattern("II", "SS", "SS"),
                key("S", item("theaurorian:silentwood_planks"), "I", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/string_from_plant_fiber", "minecraft:string",
                pattern("III", "III", "III"),
                key("I", item("theaurorian:plant_fiber"))));
        recipes.add(shaped("shaped/umbra_ingot", "theaurorian:umbra_ingot",
                pattern("III", "III", "III"),
                key("I", item("theaurorian:umbra_scrap"))));
        recipes.add(shaped("shaped/weeping_willow_stairs", "theaurorian:weeping_willow_stairs", 4,
                pattern("S  ", "SS ", "SSS"),
                key("S", item("theaurorian:weeping_willow_planks"))));

        // -- shaped/aurorian_stone/ --
        recipes.add(shaped("shaped/aurorian_stone/aurorian_stone_axe", "theaurorian:aurorian_stone_axe",
                pattern("II", "IS", " S"),
                key("S", tag("forge:rods/wooden"), "I", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/aurorian_stone/aurorian_stone_hoe", "theaurorian:aurorian_stone_hoe",
                pattern("II", " S", " S"),
                key("S", tag("forge:rods/wooden"), "I", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/aurorian_stone/aurorian_stone_pickaxe", "theaurorian:aurorian_stone_pickaxe",
                pattern("III", " S ", " S "),
                key("S", tag("forge:rods/wooden"), "I", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/aurorian_stone/aurorian_stone_shovel", "theaurorian:aurorian_stone_shovel",
                pattern("I", "S", "S"),
                key("S", tag("forge:rods/wooden"), "I", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/aurorian_stone/aurorian_stone_sickle", "theaurorian:aurorian_stone_sickle",
                pattern("III", "I S", "  S"),
                key("S", tag("forge:rods/wooden"), "I", tag("theaurorian:aurorian_stones"))));
        recipes.add(shaped("shaped/aurorian_stone/aurorian_stone_sword", "theaurorian:aurorian_stone_sword",
                pattern("I", "I", "S"),
                key("S", tag("forge:rods/wooden"), "I", tag("theaurorian:aurorian_stones"))));

        // -- shaped/cerulean/ --
        recipes.add(shaped("shaped/cerulean/cerulean_boots", "theaurorian:cerulean_boots",
                pattern("I I", "I I"),
                key("I", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/cerulean/cerulean_chestplate", "theaurorian:cerulean_chestplate",
                pattern("I I", "III", "III"),
                key("I", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/cerulean/cerulean_helmet", "theaurorian:cerulean_helmet",
                pattern("III", "I I"),
                key("I", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/cerulean/cerulean_leggings", "theaurorian:cerulean_leggings",
                pattern("III", "I I", "I I"),
                key("I", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/cerulean/cerulean_shield", "theaurorian:cerulean_shield",
                pattern("ISI", "III", " I "),
                key("I", item("theaurorian:cerulean_ingot"), "S", item("theaurorian:plant_fiber"))));

        // -- shaped/glass/ --
        recipes.add(shapeless("shaped/glass/aurorian_glass", "theaurorian:aurorian_glass", 3,
                item("theaurorian:moon_glass"),
                item("theaurorian:moon_glass"),
                item("theaurorian:moon_glass"),
                item("theaurorian:plant_fiber")));
        recipes.add(shaped("shaped/glass/aurorian_glass_pane", "theaurorian:aurorian_glass_pane", 16,
                pattern("###", "###"),
                key("#", item("theaurorian:aurorian_glass"))));
        recipes.add(shaped("shaped/glass/moon_glass_pane", "theaurorian:moon_glass_pane", 16,
                pattern("###", "###"),
                key("#", item("theaurorian:moon_glass"))));

        // -- shaped/material_blocks/ --
        recipes.add(shaped("shaped/material_blocks/aurorian_coal_block", "theaurorian:aurorian_coal_block", 1,
                pattern("###", "###", "###"),
                key("#", item("theaurorian:aurorian_coal"))));
        recipes.add(shaped("shaped/material_blocks/aurorian_steel_block", "theaurorian:aurorian_steel_block", 1,
                pattern("###", "###", "###"),
                key("#", item("theaurorian:aurorian_steel_ingot"))));
        recipes.add(shaped("shaped/material_blocks/cerulean_block", "theaurorian:cerulean_block", 1,
                pattern("###", "###", "###"),
                key("#", item("theaurorian:cerulean_ingot"))));
        recipes.add(shaped("shaped/material_blocks/moonstone_block", "theaurorian:moonstone_block", 1,
                pattern("###", "###", "###"),
                key("#", item("theaurorian:moonstone_ingot"))));

        // -- shaped/moonstone/ --
        recipes.add(shaped("shaped/moonstone/moonstone_axe", "theaurorian:moonstone_axe",
                pattern("II", "IS", " S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:moonstone_ingot"))));
        recipes.add(shaped("shaped/moonstone/moonstone_hoe", "theaurorian:moonstone_hoe",
                pattern("II", " S", " S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:moonstone_ingot"))));
        recipes.add(shaped("shaped/moonstone/moonstone_pickaxe", "theaurorian:moonstone_pickaxe",
                pattern("III", " S ", " S "),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:moonstone_ingot"))));
        recipes.add(shaped("shaped/moonstone/moonstone_shield", "theaurorian:moonstone_shield",
                pattern("ISI", "III", " I "),
                key("S", item("theaurorian:plant_fiber"), "I", item("theaurorian:moonstone_ingot"))));
        recipes.add(shaped("shaped/moonstone/moonstone_shovel", "theaurorian:moonstone_shovel",
                pattern("I", "S", "S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:moonstone_ingot"))));
        recipes.add(shaped("shaped/moonstone/moonstone_sickle", "theaurorian:moonstone_sickle",
                pattern("III", "I S", "  S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:moonstone_ingot"))));
        recipes.add(shaped("shaped/moonstone/moonstone_sword", "theaurorian:moonstone_sword",
                pattern("I", "I", "S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:moonstone_ingot"))));

        // -- shaped/silentwood/ --
        recipes.add(shaped("shaped/silentwood/silentwood_axe", "theaurorian:silentwood_axe",
                pattern("II", "IS", " S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood/silentwood_bow", "theaurorian:silentwood_bow",
                pattern(" IS", "I S", " IS"),
                key("I", tag("forge:rods/wooden"), "S", item("theaurorian:plant_fiber"))));
        recipes.add(shaped("shaped/silentwood/silentwood_hoe", "theaurorian:silentwood_hoe",
                pattern("II", " S", " S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood/silentwood_ladder", "theaurorian:silentwood_ladder", 3,
                pattern("I#I", "I#I", "I#I"),
                key("#", item("theaurorian:plant_fiber"), "I", item("theaurorian:silentwood_stick"))));
        recipes.add(shaped("shaped/silentwood/silentwood_pickaxe", "theaurorian:silentwood_pickaxe",
                pattern("III", " S ", " S "),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood/silentwood_shovel", "theaurorian:silentwood_shovel",
                pattern("I", "S", "S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood/silentwood_sickle", "theaurorian:silentwood_sickle",
                pattern("III", "I S", "  S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood/silentwood_sword", "theaurorian:silentwood_sword",
                pattern("I", "I", "S"),
                key("S", tag("forge:rods/wooden"), "I", item("theaurorian:silentwood_planks"))));
        recipes.add(shaped("shaped/silentwood/silentwood_torch", "theaurorian:silentwood_torch", 4,
                pattern("C", "I"),
                key("C", item("theaurorian:aurorian_coal"), "I", item("theaurorian:silentwood_stick"))));

        // -- shaped/spectral/ --
        recipes.add(shaped("shaped/spectral/spectral_boots", "theaurorian:spectral_boots",
                pattern("I I", "I I"),
                key("I", item("theaurorian:spectral_silk"))));
        recipes.add(shaped("shaped/spectral/spectral_chestplate", "theaurorian:spectral_chestplate",
                pattern("I I", "III", "III"),
                key("I", item("theaurorian:spectral_silk"))));
        recipes.add(shaped("shaped/spectral/spectral_helmet", "theaurorian:spectral_helmet",
                pattern("III", "I I"),
                key("I", item("theaurorian:spectral_silk"))));
        recipes.add(shaped("shaped/spectral/spectral_leggings", "theaurorian:spectral_leggings",
                pattern("III", "I I", "I I"),
                key("I", item("theaurorian:spectral_silk"))));

        // -- shaped/umbra/ --
        recipes.add(shapeless("shaped/umbra/umbra_stone", "theaurorian:umbra_stone", 1, item("theaurorian:umbra_stone_cracked")));
        recipes.add(shapeless("shaped/umbra/umbra_stone_cracked", "theaurorian:umbra_stone_cracked", 1, item("theaurorian:umbra_stone")));
        recipes.add(shapeless("shaped/umbra/umbra_stone_from_coal", "theaurorian:umbra_stone", 18,
                item("theaurorian:aurorian_coal_block"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone"),
                item("theaurorian:aurorian_stone")));
        recipes.add(shaped("shaped/umbra/umbra_stone_roof_stairs", "theaurorian:umbra_stone_roof_stairs", 4,
                pattern("#  ", "## ", "###"),
                key("#", item("theaurorian:umbra_stone_roof_tiles"))));
        recipes.add(shaped("shaped/umbra/umbra_stone_roof_tiles", "theaurorian:umbra_stone_roof_tiles", 6,
                pattern("###", "###"),
                key("#", item("theaurorian:umbra_stone"))));

        // -- shaped/world_deco/ --
        recipes.add(shaped("shaped/world_deco/aurorian_farm_tile", "theaurorian:aurorian_farm_tile", 4,
                pattern("DD", "DD"),
                key("D", item("theaurorian:aurorian_dirt"))));
        recipes.add(shaped("shaped/world_deco/aurorian_stone_brick", "theaurorian:aurorian_stone_brick", 4,
                pattern("##", "##"),
                key("#", item("theaurorian:aurorian_cobblestone"))));
        recipes.add(shaped("shaped/world_deco/aurorian_stone_brick_stairs", "theaurorian:aurorian_stone_brick_stairs", 4,
                pattern("#  ", "## ", "###"),
                key("#", item("theaurorian:aurorian_stone_brick"))));
        recipes.add(shaped("shaped/world_deco/aurorian_stone_stairs", "theaurorian:aurorian_stone_stairs", 4,
                pattern("#  ", "## ", "###"),
                key("#", item("theaurorian:aurorian_stone"))));
        recipes.add(shaped("shaped/world_deco/moon_torch", "theaurorian:moon_torch", 4,
                pattern("C", "I"),
                key("C", item("theaurorian:moon_gem"), "I", item("theaurorian:silentwood_stick"))));
        recipes.add(shaped("shaped/world_deco/peridotite", "theaurorian:peridotite", 4,
                pattern("##", "##"),
                key("#", item("theaurorian:peridotite_smooth"))));
        recipes.add(shaped("shaped/world_deco/peridotite_smooth", "theaurorian:peridotite_smooth", 4,
                pattern("##", "##"),
                key("#", item("theaurorian:peridotite"))));
        recipes.add(shaped("shaped/world_deco/peridotite_smooth_stairs", "theaurorian:peridotite_smooth_stairs", 4,
                pattern("#  ", "## ", "###"),
                key("#", item("theaurorian:peridotite_smooth"))));

        // ---------- shapeless/（无序合成配方：minecraft:crafting_shapeless × 41，共 41 条）----------
        recipes.add(shapeless("shapeless/amulet_of_chroma", "theaurorian:amulet_of_chroma",
                item("theaurorian:sapphire_amulet"),
                item("theaurorian:ruby_amulet"),
                item("theaurorian:emerald_amulet")));
        recipes.add(shapeless("shapeless/aurorian_bacon", "theaurorian:aurorian_bacon", 4, item("theaurorian:cooked_aurorian_pork")));
        recipes.add(shapeless("shapeless/aurorian_coal", "theaurorian:aurorian_coal", 1,
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget"),
                item("theaurorian:aurorian_coal_nugget")));
        recipes.add(shapeless("shapeless/aurorian_coal_from_block", "theaurorian:aurorian_coal", 9,
                item("theaurorian:aurorian_coal_block")));
        recipes.add(shapeless("shapeless/aurorian_coal_nugget", "theaurorian:aurorian_coal_nugget", 9,
                item("theaurorian:aurorian_coal")));
        recipes.add(shapeless("shapeless/aurorian_portal_frame", "theaurorian:aurorian_portal_frame",
                item("minecraft:stone"),
                item("minecraft:white_dye"),
                item("minecraft:blue_dye"),
                item("minecraft:black_dye")));
        recipes.add(shapeless("shapeless/aurorian_steel_ingot", "theaurorian:aurorian_steel_ingot", 2,
                item("theaurorian:aurorianite_ingot"),
                item("theaurorian:crystalline_ingot"),
                item("theaurorian:umbra_ingot"),
                item("theaurorian:moonstone_ingot"),
                item("theaurorian:cerulean_ingot")));
        recipes.add(shapeless("shapeless/aurorian_steel_ingot_from_block", "theaurorian:aurorian_steel_ingot", 9,
                item("theaurorian:aurorian_steel_block")));
        recipes.add(shapeless("shapeless/aurorian_steel_ingot_from_nuggets", "theaurorian:aurorian_steel_ingot",
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget"),
                item("theaurorian:aurorian_steel_nugget")));
        recipes.add(shapeless("shapeless/aurorian_steel_nugget", "theaurorian:aurorian_steel_nugget", 9,
                item("theaurorian:aurorian_steel_ingot")));
        recipes.add(shapeless("shapeless/aurorianite_scrap", "theaurorian:aurorianite_scrap", 9, item("theaurorian:aurorianite_ingot")));
        recipes.add(shapeless("shapeless/blue_dye_from_silkberry", "minecraft:blue_dye", item("theaurorian:silkberry")));
        recipes.add(shapeless("shapeless/bright_bulb_tea", "theaurorian:bright_bulb_tea",
                item("theaurorian:cup"),
                item("theaurorian:bright_bulb"),
                item("theaurorian:bright_bulb"),
                item("theaurorian:bright_bulb"),
                item("theaurorian:bright_bulb")));
        recipes.add(shapeless("shapeless/cerulean_ingot_from_block", "theaurorian:cerulean_ingot", 9,
                item("theaurorian:cerulean_block")));
        recipes.add(shapeless("shapeless/cerulean_nugget", "theaurorian:cerulean_nugget", 9, item("theaurorian:cerulean_ingot")));
        recipes.add(shapeless("shapeless/crafting_table_from_silentwood", "minecraft:crafting_table",
                item("theaurorian:silentwood_crafting_table")));
        recipes.add(shapeless("shapeless/crystalline_scrap", "theaurorian:crystalline_scrap", 9, item("theaurorian:crystalline_ingot")));
        recipes.add(shapeless("shapeless/darkstone_key", "theaurorian:darkstone_key",
                item("theaurorian:keepers_amulet"),
                item("theaurorian:crystal"),
                item("theaurorian:cerulean_nugget")));
        recipes.add(shapeless("shapeless/glowstone_dust", "minecraft:glowstone_dust", item("theaurorian:bright_bulb")));
        recipes.add(shapeless("shapeless/lavender_seeds", "theaurorian:lavender_seeds", 1, item("theaurorian:lavender")));
        recipes.add(shapeless("shapeless/lavender_tea", "theaurorian:lavender_tea",
                item("theaurorian:cup"),
                item("theaurorian:lavender"),
                item("theaurorian:lavender"),
                item("theaurorian:lavender"),
                item("theaurorian:lavender")));
        recipes.add(shapeless("shapeless/moon_temple_interior_key", "theaurorian:moon_temple_interior_key",
                item("theaurorian:moon_temple_key_fragment"),
                item("theaurorian:moon_temple_key_fragment"),
                item("theaurorian:moon_gem")));
        recipes.add(shapeless("shapeless/moon_temple_key", "theaurorian:moon_temple_key",
                item("theaurorian:dark_amulet"),
                item("theaurorian:crystal"),
                item("theaurorian:moon_gem")));
        recipes.add(shapeless("shapeless/moonstone_ingot_from_block", "theaurorian:moonstone_ingot", 9,
                item("theaurorian:moonstone_block")));
        recipes.add(shapeless("shapeless/moonstone_nugget", "theaurorian:moonstone_nugget", 9, item("theaurorian:moonstone_ingot")));
        recipes.add(shapeless("shapeless/orange_dye_from_bright_bulb", "minecraft:orange_dye", item("theaurorian:bright_bulb")));
        recipes.add(shapeless("shapeless/petunia_tea", "theaurorian:petunia_tea",
                item("theaurorian:cup"),
                item("theaurorian:petunia"),
                item("theaurorian:petunia"),
                item("theaurorian:petunia"),
                item("theaurorian:petunia")));
        recipes.add(shapeless("shapeless/pink_dye_from_petunia", "minecraft:pink_dye", item("theaurorian:petunia")));
        recipes.add(shapeless("shapeless/purple_dye_from_lavender", "minecraft:purple_dye", item("theaurorian:lavender")));
        recipes.add(shapeless("shapeless/silentwood_planks", "theaurorian:silentwood_planks", 4, item("theaurorian:silentwood_log")));
        recipes.add(shapeless("shapeless/silentwood_torch_from_aurorian_coal_nugget", "theaurorian:silentwood_torch",
                item("theaurorian:aurorian_coal_nugget")));
        recipes.add(shapeless("shapeless/silentwood_torch_from_weeping_willow_sap", "theaurorian:silentwood_torch", 2,
                item("theaurorian:weeping_willow_sap")));
        recipes.add(shapeless("shapeless/silkberry_jam", "theaurorian:silkberry_jam", 1,
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry")));
        recipes.add(shapeless("shapeless/silkberry_jam_sandwich", "theaurorian:silkberry_jam_sandwich", 1,
                item("theaurorian:silkberry_jam"),
                item("theaurorian:lavender_bread")));
        recipes.add(shapeless("shapeless/silkberry_seeds", "theaurorian:silkberry_seeds", 1, item("theaurorian:silkberry")));
        recipes.add(shapeless("shapeless/silkberry_tea", "theaurorian:silkberry_tea",
                item("theaurorian:cup"),
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry")));
        recipes.add(shapeless("shapeless/silkshroom_stew", "theaurorian:silkshroom_stew",
                item("theaurorian:silkberry"),
                item("theaurorian:silkberry"),
                item("theaurorian:mushroom_small"),
                item("theaurorian:mushroom_small"),
                item("minecraft:bowl")));
        recipes.add(shapeless("shapeless/soulless_flesh", "minecraft:rotten_flesh", item("theaurorian:soulless_flesh")));
        recipes.add(shapeless("shapeless/sticky_spiker", "theaurorian:sticky_spiker",
                item("theaurorian:crystal"),
                item("theaurorian:crystal"),
                item("theaurorian:aurorian_slime_ball")));
        recipes.add(shapeless("shapeless/umbra_scrap", "theaurorian:umbra_scrap", 9, item("theaurorian:umbra_ingot")));
        recipes.add(shapeless("shapeless/weeping_willow_planks", "theaurorian:weeping_willow_planks", 4,
                item("theaurorian:weeping_willow_log")));

        // ---------- smelting/（熔炉配方：minecraft:smelting × 11，共 11 条）----------
        recipes.add(cooking("minecraft:smelting", "smelting/aurorian_coal",
                item("theaurorian:aurorian_coal_ore"), "theaurorian:aurorian_coal",
                1.0, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/aurorian_stone",
                item("theaurorian:aurorian_cobblestone"), "theaurorian:aurorian_stone",
                0.1, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/cerulean_ingot",
                item("theaurorian:cerulean_ore"), "theaurorian:cerulean_ingot",
                1.0, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/cerulean_ingot_deepslate",
                item("theaurorian:deepslate_cerulean_ore"), "theaurorian:cerulean_ingot",
                1.0, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/cooked_aurorian_pork",
                item("theaurorian:aurorian_pork"), "theaurorian:cooked_aurorian_pork",
                0.35, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/crystal", item("theaurorian:geode"), "theaurorian:crystal", 1.0, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/moon_sand",
                item("theaurorian:moon_sand"), "theaurorian:moon_glass",
                0.1, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/moonstone_ingot",
                item("theaurorian:moonstone_ore"), "theaurorian:moonstone_ingot",
                1.0, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/moonstone_ingot_deepslate",
                item("theaurorian:deepslate_moonstone_ore"), "theaurorian:moonstone_ingot",
                1.0, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/silentwood_charcoal",
                item("theaurorian:silentwood_log"), "minecraft:charcoal",
                0.15, 200));
        recipes.add(cooking("minecraft:smelting", "smelting/weeping_willow_charcoal",
                item("theaurorian:weeping_willow_log"), "minecraft:charcoal",
                0.15, 200));

        // ---------- smoking/（烟熏炉配方：minecraft:smoking × 1，共 1 条）----------
        recipes.add(cooking("minecraft:smoking", "smoking/cooked_aurorian_pork",
                item("theaurorian:aurorian_pork"), "theaurorian:cooked_aurorian_pork",
                0.35, 100));

        // ---------- smeltery/（Tinkers 冶炼配方，仅 1.19.2/1.20.1：tconstruct:casting_table × 6，tconstruct:melting × 9，共 15 条）----------

        // -- smeltery/casting/auroriansteel/ --
        recipes.add(tinkers("smeltery/casting/auroriansteel/ingot", map(
                "type", "tconstruct:casting_table",
                "cast", tag("tconstruct:casts/single_use/ingot"),
                "cast_consumed", true,
                "fluid", map("fluid", "theaurorian:molten_aurorian_steel", "amount", 1000),
                "result", "theaurorian:aurorian_steel_ingot",
                "cooling_time", 60)));
        recipes.add(tinkers("smeltery/casting/auroriansteel/nugget", map(
                "type", "tconstruct:casting_table",
                "cast", tag("tconstruct:casts/single_use/nugget"),
                "cast_consumed", true,
                "fluid", map("fluid", "theaurorian:molten_aurorian_steel", "amount", 111),
                "result", "theaurorian:aurorian_steel_nugget",
                "cooling_time", 30)));

        // -- smeltery/casting/cerulean/ --
        recipes.add(tinkers("smeltery/casting/cerulean/ingot", map(
                "type", "tconstruct:casting_table",
                "cast", tag("tconstruct:casts/single_use/ingot"),
                "cast_consumed", true,
                "fluid", map("fluid", "theaurorian:molten_cerulean", "amount", 1000),
                "result", "theaurorian:cerulean_ingot",
                "cooling_time", 60)));
        recipes.add(tinkers("smeltery/casting/cerulean/nugget", map(
                "type", "tconstruct:casting_table",
                "cast", tag("tconstruct:casts/single_use/nugget"),
                "cast_consumed", true,
                "fluid", map("fluid", "theaurorian:molten_cerulean", "amount", 111),
                "result", "theaurorian:cerulean_nugget",
                "cooling_time", 30)));

        // -- smeltery/casting/moonstone/ --
        recipes.add(tinkers("smeltery/casting/moonstone/ingot", map(
                "type", "tconstruct:casting_table",
                "cast", tag("tconstruct:casts/single_use/ingot"),
                "cast_consumed", true,
                "fluid", map("fluid", "theaurorian:molten_moonstone", "amount", 1000),
                "result", "theaurorian:moonstone_ingot",
                "cooling_time", 60)));
        recipes.add(tinkers("smeltery/casting/moonstone/nugget", map(
                "type", "tconstruct:casting_table",
                "cast", tag("tconstruct:casts/single_use/nugget"),
                "cast_consumed", true,
                "fluid", map("fluid", "theaurorian:molten_moonstone", "amount", 111),
                "result", "theaurorian:moonstone_nugget",
                "cooling_time", 30)));

        // -- smeltery/melting/auroriansteel/ --
        recipes.add(tinkers("smeltery/melting/auroriansteel/block", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:storage_blocks/aurorian_steel"),
                "result", map("amount", 9000, "fluid", "theaurorian:molten_aurorian_steel"),
                "temperature", 800,
                "time", 150)));
        recipes.add(tinkers("smeltery/melting/auroriansteel/ingot", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:ingots/aurorian_steel"),
                "result", map("amount", 1000, "fluid", "theaurorian:molten_aurorian_steel"),
                "temperature", 800,
                "time", 60)));
        recipes.add(tinkers("smeltery/melting/auroriansteel/nugget", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:nuggets/aurorian_steel"),
                "result", map("amount", 111, "fluid", "theaurorian:molten_aurorian_steel"),
                "temperature", 800,
                "time", 17)));

        // -- smeltery/melting/cerulean/ --
        recipes.add(tinkers("smeltery/melting/cerulean/block", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:storage_blocks/cerulean"),
                "result", map("amount", 9000, "fluid", "theaurorian:molten_cerulean"),
                "temperature", 800,
                "time", 150)));
        recipes.add(tinkers("smeltery/melting/cerulean/ingot", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:ingots/cerulean"),
                "result", map("amount", 1000, "fluid", "theaurorian:molten_cerulean"),
                "temperature", 800,
                "time", 60)));
        recipes.add(tinkers("smeltery/melting/cerulean/nugget", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:nuggets/cerulean"),
                "result", map("amount", 111, "fluid", "theaurorian:molten_cerulean"),
                "temperature", 800,
                "time", 17)));

        // -- smeltery/melting/moonstone/ --
        recipes.add(tinkers("smeltery/melting/moonstone/block", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:storage_blocks/moonstone"),
                "result", map("amount", 9000, "fluid", "theaurorian:molten_moonstone"),
                "temperature", 800,
                "time", 150)));
        recipes.add(tinkers("smeltery/melting/moonstone/ingot", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:ingots/moonstone"),
                "result", map("amount", 1000, "fluid", "theaurorian:molten_moonstone"),
                "temperature", 800,
                "time", 60)));
        recipes.add(tinkers("smeltery/melting/moonstone/nugget", map(
                "type", "tconstruct:melting",
                "ingredient", tag("forge:nuggets/moonstone"),
                "result", map("amount", 111, "fluid", "theaurorian:molten_moonstone"),
                "temperature", 800,
                "time", 17)));

        // ---------- tools/（Tinkers 材料配方，仅 1.19.2/1.20.1：tconstruct:material × 5，tconstruct:material_fluid × 3，tconstruct:material_melting × 3，共 11 条）----------

        // -- tools/materials/aurorianstone/ --
        recipes.add(tinkers("tools/materials/aurorianstone/cobblestone", map(
                "type", "tconstruct:material",
                "ingredient", item("theaurorian:aurorian_cobblestone"),
                "value", 1,
                "needed", 1,
                "material", "theaurorian:aurorianstone")));
        recipes.add(tinkers("tools/materials/aurorianstone/stone", map(
                "type", "tconstruct:material",
                "ingredient", item("theaurorian:aurorian_stone"),
                "value", 1,
                "needed", 1,
                "material", "theaurorian:aurorianstone")));

        // -- tools/materials/casting/ --
        recipes.add(tinkers("tools/materials/casting/auroriansteel", map(
                "type", "tconstruct:material_fluid",
                "fluid", map("fluid", "theaurorian:molten_aurorian_steel", "amount", 1000),
                "temperature", 800,
                "output", "theaurorian:auroriansteel")));
        recipes.add(tinkers("tools/materials/casting/cerulean", map(
                "type", "tconstruct:material_fluid",
                "fluid", map("fluid", "theaurorian:molten_cerulean", "amount", 1000),
                "temperature", 800,
                "output", "theaurorian:cerulean")));
        recipes.add(tinkers("tools/materials/casting/moonstone", map(
                "type", "tconstruct:material_fluid",
                "fluid", map("fluid", "theaurorian:molten_moonstone", "amount", 1000),
                "temperature", 800,
                "output", "theaurorian:moonstone")));

        // -- tools/materials/melting/ --
        recipes.add(tinkers("tools/materials/melting/auroriansteel", map(
                "type", "tconstruct:material_melting",
                "input", "theaurorian:auroriansteel",
                "temperature", 800,
                "result", map("fluid", "theaurorian:molten_aurorian_steel", "amount", 1000))));
        recipes.add(tinkers("tools/materials/melting/cerulean", map(
                "type", "tconstruct:material_melting",
                "input", "theaurorian:cerulean",
                "temperature", 800,
                "result", map("fluid", "theaurorian:molten_cerulean", "amount", 1000))));
        recipes.add(tinkers("tools/materials/melting/moonstone", map(
                "type", "tconstruct:material_melting",
                "input", "theaurorian:moonstone",
                "temperature", 800,
                "result", map("fluid", "theaurorian:molten_moonstone", "amount", 1000))));

        // -- tools/materials/silentwood/ --
        recipes.add(tinkers("tools/materials/silentwood/log", map(
                "type", "tconstruct:material",
                "ingredient", item("theaurorian:silentwood_log"),
                "value", 4,
                "needed", 1,
                "material", "theaurorian:silentwood",
                "leftover", item("theaurorian:silentwood_planks"))));
        recipes.add(tinkers("tools/materials/silentwood/planks", map(
                "type", "tconstruct:material",
                "ingredient", item("theaurorian:silentwood_planks"),
                "value", 1,
                "needed", 1,
                "material", "theaurorian:silentwood")));
        recipes.add(tinkers("tools/materials/silentwood/stick", map(
                "type", "tconstruct:material",
                "ingredient", item("theaurorian:silentwood_stick"),
                "value", 1,
                "needed", 2,
                "material", "theaurorian:silentwood")));

        // ---------- 根目录（自定义配方：theaurorianguide，共 1 条）----------
        recipes.add(custom("theaurorianguide", map(
                "type", "minecraft:crafting_shapeless",
                "ingredients", list(item("minecraft:book"), item("minecraft:lapis_lazuli"), tag("minecraft:saplings")),
                "result", map("item", "patchouli:guide_book", "nbt", map("patchouli:book", "theaurorian:the_aurorian_guide")),
                "conditions", list(map("type", "forge:mod_loaded", "modid", "patchouli")))));

        return List.copyOf(recipes);
    }

    // ---------- 配方构造辅助 ----------

    /** 物品 ingredient：{@code {"item": id}}。 */
    public static JsonObject item(String id) {
        return ingredient("item", id);
    }

    /** 标签 ingredient：{@code {"tag": id}}。 */
    public static JsonObject tag(String id) {
        return ingredient("tag", id);
    }

    /** 有序合成配方（不写 count，使用默认值 1）。 */
    public static Recipe shaped(String path, String result, String[] pattern, JsonObject key) {
        return shapedWithCount(path, result, null, pattern, key);
    }

    /** 有序合成配方（显式写入 count，包括 count=1 的情况）。 */
    public static Recipe shaped(String path, String result, int count, String[] pattern, JsonObject key) {
        return shapedWithCount(path, result, Integer.valueOf(count), pattern, key);
    }

    /** 无序合成配方（不写 count，使用默认值 1）。 */
    public static Recipe shapeless(String path, String result, JsonObject... ingredients) {
        return shapelessWithCount(path, result, null, ingredients);
    }

    /** 无序合成配方（显式写入 count，包括 count=1 的情况）。 */
    public static Recipe shapeless(String path, String result, int count, JsonObject... ingredients) {
        return shapelessWithCount(path, result, Integer.valueOf(count), ingredients);
    }

    /** 熔炼 / 高炉 / 烟熏 / 营火烹饪配方。 */
    public static Recipe cooking(String type, String path, JsonObject ingredient, String result, double experience, int cookingtime) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.addProperty("cookingtime", cookingtime);
        json.addProperty("experience", experience);
        json.add("ingredient", ingredient);
        json.addProperty("result", result);
        return new Recipe(path, json, false);
    }

    /** 回收器（scrapper）配方：输入物品 + 输出物品及数量。 */
    public static Recipe scrapper(String path, String input, String output, int count) {
        JsonObject json = new JsonObject();
        json.addProperty("type", SCRAPPER);
        json.add("input", item(input));
        JsonObject out = new JsonObject();
        out.addProperty("item", output);
        out.addProperty("count", count);
        json.add("output", out);
        return new Recipe(path, json, false);
    }

    /** 月光熔炉（moonlight_forge）配方：输入物品 + 触媒 + 输出物品。 */
    public static Recipe moonlightForge(String path, String input, String catalyst, String output) {
        JsonObject json = new JsonObject();
        json.addProperty("type", MOONLIGHT_FORGE);
        json.add("input", item(input));
        json.add("catalyst", item(catalyst));
        json.add("output", item(output));
        return new Recipe(path, json, false);
    }

    /** 自定义原始配方（非 Tinkers），例如指南书（含 nbt 与 forge:mod_loaded 条件）。 */
    public static Recipe custom(String path, JsonObject legacyJson) {
        return new Recipe(path, legacyJson, false);
    }

    /** Tinkers 原始配方（沿用旧版 schema 与 forge: 标签；1.21+ 不输出）。 */
    public static Recipe tinkers(String path, JsonObject legacyJson) {
        return new Recipe(path, legacyJson, true);
    }

    // ---------- 私有 JSON 构造辅助 ----------

    private static Recipe shapedWithCount(String path, String result, Integer count, String[] pattern, JsonObject key) {
        JsonObject json = new JsonObject();
        json.addProperty("type", CRAFTING_SHAPED);
        json.add("pattern", strings(pattern));
        json.add("key", key);
        json.add("result", stack(result, count));
        return new Recipe(path, json, false);
    }

    private static Recipe shapelessWithCount(String path, String result, Integer count, JsonObject... ingredients) {
        JsonObject json = new JsonObject();
        json.addProperty("type", CRAFTING_SHAPELESS);
        json.add("ingredients", list(ingredients));
        json.add("result", stack(result, count));
        return new Recipe(path, json, false);
    }

    /** 由若干字符串构造 pattern / 字符串数组。 */
    private static String[] pattern(String... rows) {
        return rows;
    }

    /** 构造 shaped 的 key 映射，参数按 key, ingredient 成对传入。 */
    private static JsonObject key(Object... keyPairs) {
        if (keyPairs.length % 2 != 0) {
            throw new IllegalArgumentException("key() 需要成对参数");
        }
        JsonObject json = new JsonObject();
        for (int i = 0; i < keyPairs.length; i += 2) {
            json.add((String) keyPairs[i], (JsonElement) keyPairs[i + 1]);
        }
        return json;
    }

    /** 构造 JsonArray，逐个添加 JsonElement。 */
    private static JsonArray list(JsonElement... elements) {
        JsonArray array = new JsonArray();
        for (JsonElement element : elements) {
            array.add(element);
        }
        return array;
    }

    /** 构造 JsonObject：参数按 key, value 成对传入（value 支持 String / Number / Boolean / JsonElement / null）。 */
    private static JsonObject map(Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("map() 需要成对参数");
        }
        JsonObject json = new JsonObject();
        for (int i = 0; i < pairs.length; i += 2) {
            String entryKey = (String) pairs[i];
            Object value = pairs[i + 1];
            if (value instanceof JsonElement element) {
                json.add(entryKey, element);
            } else if (value instanceof String str) {
                json.addProperty(entryKey, str);
            } else if (value instanceof Number number) {
                json.addProperty(entryKey, number);
            } else if (value instanceof Boolean bool) {
                json.addProperty(entryKey, bool);
            } else if (value == null) {
                json.add(entryKey, JsonNull.INSTANCE);
            } else {
                throw new IllegalArgumentException("不支持的 JSON 值类型: " + value.getClass());
            }
        }
        return json;
    }

    private static JsonObject ingredient(String key, String value) {
        JsonObject json = new JsonObject();
        json.addProperty(key, value);
        return json;
    }

    private static JsonArray strings(String... values) {
        JsonArray array = new JsonArray();
        for (String value : values) {
            array.add(value);
        }
        return array;
    }

    private static JsonObject stack(String itemId, Integer count) {
        JsonObject json = new JsonObject();
        json.addProperty("item", itemId);
        if (count != null) {
            json.addProperty("count", count.intValue());
        }
        return json;
    }
}
