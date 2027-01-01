package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 全版本共享的战利品表数据源（共 27 张：方块 1 + 箱子 12 + 实体 14）。
 *
 * <p>JSON 一律采用旧版（1.19.2 / 1.20.1）结构，并原样保留历史细节（显式 weight、pool 的 name、
 * bonus_rolls、被忽略的 set_damage.count 字段、未加命名空间前缀的函数名等）。
 * 1.21.1 在输出前由 {@link LootAdapter#toModern(JsonObject, String)} 转换格式。</p>
 */
public final class LootData {

    /** 一张战利品表：相对于 {@code data/theaurorian/loot_tables/} 的路径（不含 .json）、类别与旧版 JSON。 */
    public record Table(String path, String kind, JsonObject legacyJson) {
    }

    private static final String BLOCK = "block";
    private static final String CHEST = "chest";
    private static final String ENTITY = "entity";
    private static final String ITEM = "minecraft:item";
    private static final String RAW_ITEM = "item";

    private LootData() {
    }

    /**
     * 返回全部 27 张战利品表。每次调用都会重新构建一份 JSON，调用方可自由读取或修改。
     */
    public static List<Table> all() {
        List<Table> tables = new ArrayList<>(27);

        // ---------- blocks/（方块：1 张） ----------
        tables.add(new Table("blocks/urn", BLOCK, typedTable("minecraft:block",
                pool(range(2, 3),
                        itemWithWeight("theaurorian:runestone_key", 5, setCount("minecraft:set_count", 0, 1)),
                        itemWithWeight("theaurorian:cerulean_ingot", 10, setCount("minecraft:set_count", 1, 3)),
                        itemWithWeight("theaurorian:moonstone_ingot", 10, setCount("minecraft:set_count", 1, 2)),
                        itemWithWeight("theaurorian:silkberry_jam", 25, setCount("minecraft:set_count", 1, 4)),
                        itemWithWeight("minecraft:book", 15, fn("minecraft:enchant_randomly"))))));

        // ---------- chests/（箱子：12 张） ----------
        tables.add(new Table("chests/darkstone/high", CHEST, table(
                pool(range(1, 3),
                        itemFunctionsThenWeight("theaurorian:crystal", 10, setCount("minecraft:set_count", 1, 6)),
                        itemFunctionsThenWeight("theaurorian:moonstone_ingot", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:cerulean_ingot", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:spectral_silk", 5, setCount("minecraft:set_count", 1, 2))),
                pool(range(1, 3),
                        itemWithWeight("theaurorian:umbra_greatsword", 10),
                        itemWithWeight("theaurorian:umbra_pickaxe", 10),
                        itemWithWeight("theaurorian:umbra_shield", 10),
                        itemWithWeight("theaurorian:strange_meat", 10),
                        itemWithWeight("theaurorian:spiked_chestplate", 10)),
                pool(range(1, 1),
                        itemFunctionsThenWeight("minecraft:book", 10, setCount("minecraft:set_count", 1, 2), enchantWithLevels("minecraft:enchant_with_levels", 10, 20))),
                pool(range(1, 1),
                        itemFunctionsThenWeight("theaurorian:strange_meat", 5, setCount("minecraft:set_count", 1, 1)),
                        itemFunctionsThenWeight("theaurorian:moonstone_pickaxe", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 10, 20)),
                        itemFunctionsThenWeight("theaurorian:moonstone_sword", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 10, 20)),
                        itemFunctionsThenWeight("theaurorian:moonstone_axe", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 10, 20)),
                        itemFunctionsThenWeight("theaurorian:silentwood_bow", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 10, 20))))));

        tables.add(new Table("chests/darkstone/low", CHEST, table(
                pool(range(0, 1),
                        itemWithWeight("theaurorian:lavender_tea", 10),
                        itemWithWeight("theaurorian:petunia_tea", 10),
                        itemWithWeight("theaurorian:silkberry_tea", 10),
                        itemWithWeight("theaurorian:silkberry", 10)),
                pool(range(0, 2),
                        itemFunctionsThenWeight("theaurorian:aurorian_pork", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:lavender", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:mushroom_small", 10, setCount("minecraft:set_count", 1, 3))),
                pool(range(0, 3),
                        itemFunctionsThenWeight("theaurorian:silentwood_torch", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:weeping_willow_sap", 10, setCount("minecraft:set_count", 0, 1)),
                        itemFunctionsThenWeight("theaurorian:cerulean_arrow", 10, setCount("minecraft:set_count", 1, 4))),
                pool(range(1, 3),
                        itemFunctionsThenWeight("theaurorian:plant_fiber", 5, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:silentwood_stick", 5, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:aurorian_coal", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:moonstone_nugget", 15, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:umbra_scrap", 10, setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 1),
                        itemWithWeight("theaurorian:absorption_orb", 10)))));

        tables.add(new Table("chests/darkstone/med", CHEST, table(
                pool(range(0, 1),
                        itemWithWeight("theaurorian:lavender_tea", 10),
                        itemWithWeight("theaurorian:petunia_tea", 10),
                        itemWithWeight("theaurorian:silkberry_tea", 10),
                        itemWithWeight("theaurorian:silkberry", 10)),
                pool(range(0, 2),
                        itemFunctionsThenWeight("theaurorian:aurorian_bacon", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:silkberry_jam", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:silkshroom_stew", 5, setCount("minecraft:set_count", 0, 1))),
                pool(range(0, 3),
                        itemFunctionsThenWeight("theaurorian:silentwood_torch", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:weeping_willow_sap", 10, setCount("minecraft:set_count", 1, 1)),
                        itemFunctionsThenWeight("theaurorian:cerulean_arrow", 15, setCount("minecraft:set_count", 1, 4))),
                pool(range(1, 3),
                        itemFunctionsThenWeight("theaurorian:crystal", 10, setCount("minecraft:set_count", 1, 1)),
                        itemFunctionsThenWeight("theaurorian:moonstone_nugget", 15, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:umbra_scrap", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:spectral_silk", 5, setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 1),
                        itemWithWeight("theaurorian:spiked_chestplate", 10),
                        itemWithWeight("theaurorian:umbra_greatsword", 20),
                        itemWithWeight("theaurorian:umbra_shield", 10),
                        itemWithWeight("theaurorian:umbra_pickaxe", 20)))));

        tables.add(new Table("chests/moontemple/high", CHEST, table(
                pool(range(2, 3),
                        itemFunctionsThenWeight("theaurorian:crystal", 10, setCount("minecraft:set_count", 1, 6)),
                        itemFunctionsThenWeight("theaurorian:moonstone_ingot", 10, setCount("minecraft:set_count", 1, 4))),
                pool(range(2, 3),
                        itemWithWeight("theaurorian:crystalline_shield", 10),
                        itemWithWeight("theaurorian:crystalline_sword", 10),
                        itemWithWeight("theaurorian:crystalline_pickaxe", 10)),
                pool(range(1, 3),
                        itemFunctionsThenWeight("minecraft:book", 10, setCount("minecraft:set_count", 1, 2), enchantWithLevels("minecraft:enchant_with_levels", 10, 20))),
                pool(range(1, 4),
                        itemFunctionsThenWeight("theaurorian:strange_meat", 5, setCount("minecraft:set_count", 1, 1)),
                        itemFunctionsThenWeight("theaurorian:moonstone_pickaxe", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 20, 30)),
                        itemFunctionsThenWeight("theaurorian:moonstone_sword", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 20, 30)),
                        itemFunctionsThenWeight("theaurorian:moonstone_axe", 20, setCount("minecraft:set_count", 1, 1), enchantWithLevels("minecraft:enchant_with_levels", 20, 30))),
                pool(1,
                        itemWithWeight("theaurorian:moon_temple_key_fragment", 1)),
                pool(1,
                        itemFunctionsThenWeight("theaurorian:aurorian_steel_ingot", 10, setCount("minecraft:set_count", 1, 2))))));

        tables.add(new Table("chests/moontemple/low", CHEST, table(
                pool(range(0, 1),
                        itemWithWeight("theaurorian:lavender_tea", 10),
                        itemWithWeight("theaurorian:petunia_tea", 10),
                        itemWithWeight("theaurorian:silkberry_tea", 10),
                        itemWithWeight("theaurorian:silkberry", 10)),
                pool(range(0, 2),
                        itemFunctionsThenWeight("theaurorian:lavender_bread", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:silkberry_jam", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:aurorian_bacon", 10, setCount("minecraft:set_count", 1, 3))),
                pool(range(0, 3),
                        itemFunctionsThenWeight("theaurorian:silentwood_torch", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:sticky_spiker", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:cerulean_arrow", 10, setCount("minecraft:set_count", 1, 8))),
                pool(range(1, 3),
                        itemFunctionsThenWeight("theaurorian:moonstone_nugget", 15, setCount("minecraft:set_count", 1, 6)),
                        itemFunctionsThenWeight("theaurorian:cerulean_nugget", 10, setCount("minecraft:set_count", 1, 3)),
                        itemFunctionsThenWeight("theaurorian:crystalline_scrap", 10, setCount("minecraft:set_count", 1, 3)),
                        itemFunctionsThenWeight("theaurorian:crystal", 10, setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 1),
                        itemWithWeight("theaurorian:absorption_orb", 10),
                        itemWithWeight("theaurorian:strange_meat", 10),
                        itemWithWeight("theaurorian:crystalline_shield", 10)))));

        tables.add(new Table("chests/moontemple/med", CHEST, table(
                pool(range(0, 1),
                        itemWithWeight("theaurorian:lavender_tea", 10),
                        itemWithWeight("theaurorian:petunia_tea", 10),
                        itemWithWeight("theaurorian:silkberry_tea", 10),
                        itemWithWeight("theaurorian:silkberry", 10)),
                pool(range(0, 2),
                        itemFunctionsThenWeight("theaurorian:aurorian_bacon", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:silkberry_jam", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:lavender_bread", 10, setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 2),
                        itemFunctionsThenWeight("theaurorian:silentwood_torch", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:sticky_spiker", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:cerulean_arrow", 15, setCount("minecraft:set_count", 1, 8))),
                pool(range(1, 3),
                        itemFunctionsThenWeight("theaurorian:crystal", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:moonstone_nugget", 10, setCount("minecraft:set_count", 1, 4)),
                        itemFunctionsThenWeight("theaurorian:aurorian_coal_nugget", 5, setCount("minecraft:set_count", 1, 5)),
                        itemFunctionsThenWeight("theaurorian:cerulean_nugget", 15, setCount("minecraft:set_count", 1, 6)),
                        itemFunctionsThenWeight("theaurorian:crystalline_scrap", 10, setCount("minecraft:set_count", 1, 3))),
                pool(range(1, 1),
                        itemWithWeight("theaurorian:crystalline_pickaxe", 10),
                        itemWithWeight("theaurorian:absorption_orb", 5),
                        itemWithWeight("theaurorian:crystalline_shield", 10),
                        itemWithWeight("theaurorian:crystalline_sword", 10)))));

        tables.add(new Table("chests/ruined_house", CHEST, table(
                namedPool("main", range(2, 3),
                        rawItemFunctionsThenWeight("theaurorian:aurorian_stone_sword", 8, setCount("set_count", 0, 1), setDamage("set_damage", 0.1, 0.5)),
                        rawItemFunctionsThenWeight("theaurorian:silentwood_pickaxe", 8, setCount("set_count", 0, 1), setDamage("set_damage", 0.1, 0.5)),
                        rawItemFunctionsThenWeight("theaurorian:runestone_key", 8, setCount("set_count", 0, 1)),
                        rawItemFunctionsThenWeight("theaurorian:cerulean_ingot", 10, setCount("set_count", 1, 3)),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_ingot", 10, setCount("set_count", 1, 2)),
                        rawItemFunctionsThenWeight("theaurorian:silkberry_jam", 15, setCount("set_count", 1, 2)),
                        rawItemWithWeight("minecraft:book", 10, fn("enchant_randomly")),
                        rawItemWithWeight("theaurorian:silkberry", 10)))));

        tables.add(new Table("chests/ruins/common", CHEST, table(
                pool(range(2, 3),
                        itemFunctionsThenWeight("theaurorian:aurorian_stone_sword", 8, setDamageWithCount("minecraft:set_damage", 0, 1, 0.1, 0.5)),
                        itemFunctionsThenWeight("theaurorian:silentwood_pickaxe", 8, setDamageWithCount("minecraft:set_damage", 0, 1, 0.1, 0.5)),
                        itemFunctionsThenWeight("theaurorian:runestone_key", 2, setCount("minecraft:set_count", 0, 1)),
                        itemFunctionsThenWeight("theaurorian:cerulean_ingot", 10, setCount("minecraft:set_count", 1, 3)),
                        itemFunctionsThenWeight("theaurorian:moonstone_ingot", 10, setCount("minecraft:set_count", 1, 2)),
                        itemFunctionsThenWeight("theaurorian:silkberry_jam", 25, setCount("minecraft:set_count", 1, 2)),
                        itemWithWeight("minecraft:book", 10, fn("minecraft:enchant_randomly")),
                        itemWithWeight("theaurorian:silkberry", 20)))));

        tables.add(new Table("chests/runestone/common", CHEST, table(
                poolWithBonus(range(0, 1), 1,
                        itemWeightThenName(1, "theaurorian:lavender_tea"),
                        itemWeightThenName(1, "theaurorian:silkberry_tea"),
                        itemWeightThenName(1, "theaurorian:petunia_tea"),
                        itemWeightThenName(1, "theaurorian:bright_bulb_tea")),
                poolWithBonus(range(1, 2), 1,
                        itemWeightThenName(1, "theaurorian:lavender", setCount("minecraft:set_count", 1, 4)),
                        itemWeightThenName(1, "theaurorian:silkberry", setCount("minecraft:set_count", 1, 4))),
                pool(range(0, 3),
                        item("theaurorian:cerulean_arrow", setCount("minecraft:set_count", 1, 16))),
                pool(range(1, 3),
                        itemWeightThenName(1, "theaurorian:plant_fiber", setCount("minecraft:set_count", 1, 3)),
                        itemWeightThenName(1, "theaurorian:silentwood_stick", setCount("minecraft:set_count", 0, 4)),
                        itemWeightThenName(1, "theaurorian:aurorian_coal_nugget", setCount("minecraft:set_count", 1, 5)),
                        itemWeightThenName(1, "theaurorian:cerulean_nugget", setCount("minecraft:set_count", 1, 6)),
                        itemWeightThenName(1, "theaurorian:aurorianite_scrap", setCount("minecraft:set_count", 1, 3))),
                pool(range(0, 1),
                        itemWeightThenName(2, "theaurorian:living_divining_rod"),
                        itemWeightThenName(1, "theaurorian:aurorianite_shovel"),
                        itemWeightThenName(2, "theaurorian:cerulean_shield", setDamage("minecraft:set_damage", 0.1, 0.5)),
                        itemWeightThenName(1, "theaurorian:lockpicks", setDamage("minecraft:set_damage", 0.1, 0.3))))));

        tables.add(new Table("chests/runestone/epic", CHEST, table(
                poolWithBonus(range(0, 1), 1,
                        itemWeightThenName(1, "theaurorian:silkberry_jam", setCount("minecraft:set_count", 1, 2)),
                        itemWeightThenName(1, "theaurorian:lavender_bread", setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 1),
                        item("theaurorian:cerulean_arrow", setCount("minecraft:set_count", 1, 16)),
                        item("theaurorian:crystal_arrow", setCount("minecraft:set_count", 1, 16))),
                pool(range(1, 3),
                        itemWeightThenName(1, "theaurorian:moonstone_ingot", setCount("minecraft:set_count", 1, 3)),
                        itemWeightThenName(1, "theaurorian:cerulean_ingot", setCount("minecraft:set_count", 1, 3)),
                        itemWeightThenName(1, "theaurorian:aurorianite_scrap", setCount("minecraft:set_count", 3, 4)),
                        itemWeightThenName(1, "theaurorian:umbra_scrap", setCount("minecraft:set_count", 1, 2))),
                pool(range(1, 1),
                        itemWeightThenName(1, "theaurorian:living_divining_rod"),
                        itemWeightThenName(1, "theaurorian:aurorianite_sword"),
                        itemWeightThenName(1, "theaurorian:aurorianite_axe"),
                        itemWeightThenName(1, "theaurorian:aurorianite_pickaxe"),
                        itemWeightThenName(1, "theaurorian:aurorianite_shovel"),
                        itemWeightThenName(1, "theaurorian:sapphire_amulet")),
                poolWithBonus(range(1, 2), 1,
                        rawItemFunctionsThenWeight("minecraft:book", 1, enchantWithLevels("enchant_with_levels", 0, 10))),
                pool(range(0, 1),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_pickaxe", 1, enchantWithLevels("enchant_with_levels", 0, 10)),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_sword", 1, enchantWithLevels("enchant_with_levels", 0, 10)),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_axe", 1, enchantWithLevels("enchant_with_levels", 0, 10))))));

        tables.add(new Table("chests/runestone/rare", CHEST, table(
                poolWithBonus(range(0, 1), 1,
                        itemWeightThenName(1, "theaurorian:silkberry_jam", setCount("minecraft:set_count", 1, 2)),
                        itemWeightThenName(1, "theaurorian:lavender_bread", setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 1),
                        item("theaurorian:cerulean_arrow", setCount("minecraft:set_count", 1, 16)),
                        item("theaurorian:crystal_arrow", setCount("minecraft:set_count", 1, 16))),
                pool(range(1, 2),
                        itemWeightThenName(1, "theaurorian:moonstone_ingot", setCount("minecraft:set_count", 1, 3)),
                        itemWeightThenName(1, "theaurorian:cerulean_ingot", setCount("minecraft:set_count", 1, 3)),
                        itemWeightThenName(1, "theaurorian:aurorianite_scrap", setCount("minecraft:set_count", 3, 4))),
                pool(range(1, 1),
                        itemWeightThenName(1, "theaurorian:living_divining_rod"),
                        itemWeightThenName(1, "theaurorian:aurorianite_sword"),
                        itemWeightThenName(1, "theaurorian:aurorianite_axe"),
                        itemWeightThenName(1, "theaurorian:aurorianite_shovel"),
                        itemWeightThenName(1, "theaurorian:aurorianite_pickaxe"),
                        itemWeightThenName(1, "theaurorian:sapphire_amulet")),
                poolWithBonus(range(1, 1), 1,
                        rawItemFunctionsThenWeight("minecraft:book", 1, enchantWithLevels("enchant_with_levels", 0, 5))),
                pool(range(0, 1),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_pickaxe", 1, enchantWithLevels("enchant_with_levels", 0, 5)),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_sword", 1, enchantWithLevels("enchant_with_levels", 0, 5)),
                        rawItemFunctionsThenWeight("theaurorian:moonstone_axe", 1, enchantWithLevels("enchant_with_levels", 0, 5))))));

        tables.add(new Table("chests/runestone/uncommon", CHEST, table(
                poolWithBonus(range(0, 1), 1,
                        itemWeightThenName(1, "theaurorian:lavender_tea"),
                        itemWeightThenName(1, "theaurorian:silkberry_tea"),
                        itemWeightThenName(1, "theaurorian:petunia_tea"),
                        itemWeightThenName(1, "theaurorian:bright_bulb_tea")),
                poolWithBonus(range(0, 1), 1,
                        itemWeightThenName(1, "theaurorian:silkberry_jam", setCount("minecraft:set_count", 1, 2)),
                        itemWeightThenName(1, "theaurorian:lavender_bread", setCount("minecraft:set_count", 1, 2))),
                pool(range(0, 2),
                        item("theaurorian:cerulean_arrow", setCount("minecraft:set_count", 1, 16)),
                        item("theaurorian:crystal_arrow", setCount("minecraft:set_count", 1, 4))),
                pool(range(1, 3),
                        itemWeightThenName(1, "theaurorian:aurorian_coal_nugget", setCount("minecraft:set_count", 2, 10)),
                        itemWeightThenName(1, "theaurorian:cerulean_ingot", setCount("minecraft:set_count", 1, 3)),
                        itemWeightThenName(1, "theaurorian:aurorianite_scrap", setCount("minecraft:set_count", 1, 4))),
                pool(range(1, 1),
                        itemWeightThenName(1, "theaurorian:living_divining_rod"),
                        itemWeightThenName(1, "theaurorian:aurorianite_sword"),
                        itemWeightThenName(1, "theaurorian:aurorianite_axe"),
                        itemWeightThenName(1, "theaurorian:aurorianite_pickaxe")))));

        // ---------- entities/（实体：除 aurorian_sheep / dungeon_keeper 外的 12 张） ----------
        tables.add(new Table("entities/aurorian_pig", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:aurorian_pork", 1, setCount("minecraft:set_count", 1, 3), furnaceSmelt(), looting(0, 1))))));

        tables.add(new Table("entities/aurorian_rabbit", ENTITY, table(
                pool(1,
                        itemWithWeight("minecraft:rabbit_hide", 1, setCount("minecraft:set_count", 0, 1), looting(0, 1))),
                pool(1,
                        itemWithWeight("minecraft:rabbit", 1, setCount("minecraft:set_count", 0, 1), furnaceSmelt(), looting(0, 1))))));

        tables.add(new Table("entities/crystalline_sprite", ENTITY, table(
                conditionalPool(1, killedByPlayer(),
                        itemWithWeight("theaurorian:crystal", 1, setCount("minecraft:set_count", 0, 1), looting(0, 1))))));

        tables.add(new Table("entities/disturbed_hollow", ENTITY, typedTable("minecraft:entity",
                pool(1,
                        itemWithWeight("theaurorian:soulless_flesh", 1, setCount("minecraft:set_count", 0, 2), looting(0, 1))))));

        tables.add(new Table("entities/dungeon_slime", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:aurorian_slime_ball", 1, setCount("minecraft:set_count", 1, 2), looting(0, 1))))));

        tables.add(new Table("entities/dungeon_spider", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:dark_amulet", 100, setCount("minecraft:set_count", 1, 1))),
                pool(1,
                        itemWithWeight("theaurorian:trophy_spider", 100, setCount("minecraft:set_count", 1, 1))))));

        tables.add(new Table("entities/hollow", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:soulless_flesh", 1, setCount("minecraft:set_count", 0, 2), looting(0, 1))))));

        tables.add(new Table("entities/moon_acolyte", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:soulless_flesh", 1, setCount("minecraft:set_count", 0, 2), looting(0, 1))))));

        tables.add(new Table("entities/moon_queen", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:trophy_moon_queen", 100, setCount("minecraft:set_count", 1, 1))))));

        tables.add(new Table("entities/spiderling", ENTITY, table(
                pool(1,
                        itemWithWeight("minecraft:spider_eye", 1, setCount("minecraft:set_count", 0, 1), looting(0, 1))))));

        tables.add(new Table("entities/spirit", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:spectral_silk", 1, setCount("minecraft:set_count", 0, 2), looting(0, 1))))));

        tables.add(new Table("entities/undead_knight", ENTITY, table(
                pool(1,
                        itemWithWeight("theaurorian:soulless_flesh", 1, setCount("minecraft:set_count", 0, 2), looting(0, 1))))));

        // ---------- entities/（实体：绵羊与地牢守卫，含版本差异）----------
        tables.add(new Table("entities/aurorian_sheep", ENTITY, sheepTable()));

        tables.add(new Table("entities/dungeon_keeper", ENTITY, keeperTable()));

        return tables;
    }

    // ---------- 版本差异表构造 ----------

    /** 绵羊：羊肉池 + 16 色羊毛 alternatives 池。 */
    private static JsonObject sheepTable() {
        return table(
                pool(1, muttonEntry()),
                pool(1, alternatives(sheepChildren())));
    }

    /** 羊肉条目：仅 1.20.1 写显式 weight 1，其余版本省略 weight。 */
    private static JsonObject muttonEntry() {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", ITEM);
        entry.addProperty("name", "minecraft:mutton");
//? if 1.20.1 {
        entry.addProperty("weight", 1);
//?}
        entry.add("functions", list(
                setCount("minecraft:set_count", 1, 2),
                furnaceSmelt(),
                looting(0, 1)));
        return entry;
    }

    private static final String[] SHEEP_WOOLS = {
            "white_wool", "orange_wool", "magenta_wool", "light_blue_wool",
            "yellow_wool", "lime_wool", "pink_wool", "gray_wool",
            "light_gray_wool", "cyan_wool", "purple_wool", "blue_wool",
            "brown_wool", "green_wool", "red_wool", "black_wool"
    };

    /** 16 色羊毛子条目：每色按 NBT Color 匹配；1.20.1 / 1.21.1 末尾追加白色羊毛兜底。 */
    private static JsonArray sheepChildren() {
        JsonArray children = new JsonArray();
        for (int color = 0; color < SHEEP_WOOLS.length; color++) {
            children.add(woolChild("minecraft:" + SHEEP_WOOLS[color], color));
        }
//? if >=1.20.1 {
        // 颜色超出 0..15 时固定掉白色羊毛（1.19.2 无兜底条目）
        children.add(map("type", ITEM, "name", "minecraft:white_wool"));
//?}
        return children;
    }

    private static JsonObject woolChild(String name, int color) {
        return map("type", ITEM, "name", name,
                "conditions", list(entityProperties("minecraft:entity_properties", "this",
                        map("nbt", "{Color:" + color + "b}"))),
                "functions", list(
                        setCount("minecraft:set_count", 1, 1),
                        looting(0, 1)));
    }

    /** 地牢守卫：1.20.1 在 runestone_loot_key 之后多一个 darkstone_key 池。 */
    private static JsonObject keeperTable() {
        return typedTable("minecraft:entity",
                pool(1, item("theaurorian:keepers_amulet")),
                pool(1, item("theaurorian:runestone_loot_key")),
//? if 1.20.1 {
                pool(1, item("theaurorian:darkstone_key")),
//?}
                pool(1, itemWithWeight("theaurorian:trophy_keeper", 100,
                        setCount("minecraft:set_count", 1, 1))));
    }

    // ---------- 私有 JSON 构造辅助 ----------

    /** 无 type 字段的战利品表（箱子与多数实体）。 */
    private static JsonObject table(JsonElement... pools) {
        return map("pools", list(pools));
    }

    /** 带顶层 type 的战利品表（urn 与部分实体）。 */
    private static JsonObject typedTable(String type, JsonElement... pools) {
        return map("type", type, "pools", list(pools));
    }

    private static JsonObject pool(Object rolls, JsonElement... entries) {
        return map("rolls", rolls, "entries", list(entries));
    }

    private static JsonObject poolWithBonus(Object rolls, int bonusRolls, JsonElement... entries) {
        return map("rolls", rolls, "bonus_rolls", bonusRolls, "entries", list(entries));
    }

    private static JsonObject namedPool(String name, Object rolls, JsonElement... entries) {
        return map("name", name, "rolls", rolls, "entries", list(entries));
    }

    private static JsonObject conditionalPool(Object rolls, JsonArray conditions, JsonElement... entries) {
        return map("rolls", rolls, "entries", list(entries), "conditions", conditions);
    }

    private static JsonArray killedByPlayer() {
        JsonArray conditions = new JsonArray();
        conditions.add(map("condition", "killed_by_player"));
        return conditions;
    }

    private static JsonObject alternatives(JsonArray children) {
        return map("type", "minecraft:alternatives", "children", children);
    }

    // ---------- 条目辅助（保持旧版各字段顺序）----------

    /** type, name, functions。 */
    private static JsonObject item(String name, JsonElement... functions) {
        return withFunctions(map("type", ITEM, "name", name), functions);
    }

    /** type, name, weight, functions。 */
    private static JsonObject itemWithWeight(String name, int weight, JsonElement... functions) {
        return withFunctions(map("type", ITEM, "name", name, "weight", weight), functions);
    }

    /** type, name, functions, weight。 */
    private static JsonObject itemFunctionsThenWeight(String name, int weight, JsonElement... functions) {
        return map("type", ITEM, "name", name, "functions", list(functions), "weight", weight);
    }

    /** type, weight, name, functions。 */
    private static JsonObject itemWeightThenName(int weight, String name, JsonElement... functions) {
        return withFunctions(map("type", ITEM, "weight", weight, "name", name), functions);
    }

    /** type, name, functions（未加命名空间前缀的 "item"）。 */
    private static JsonObject rawItem(String name, JsonElement... functions) {
        return withFunctions(map("type", RAW_ITEM, "name", name), functions);
    }

    /** type, name, weight, functions（未加命名空间前缀的 "item"）。 */
    private static JsonObject rawItemWithWeight(String name, int weight, JsonElement... functions) {
        return withFunctions(map("type", RAW_ITEM, "name", name, "weight", weight), functions);
    }

    /** type, name, functions, weight（未加命名空间前缀的 "item"）。 */
    private static JsonObject rawItemFunctionsThenWeight(String name, int weight, JsonElement... functions) {
        return map("type", RAW_ITEM, "name", name, "functions", list(functions), "weight", weight);
    }

    private static JsonObject withFunctions(JsonObject entry, JsonElement... functions) {
        if (functions.length > 0) {
            entry.add("functions", list(functions));
        }
        return entry;
    }

    // ---------- 函数与条件辅助 ----------

    private static JsonObject fn(String function) {
        return map("function", function);
    }

    private static JsonObject setCount(String function, int min, int max) {
        return map("function", function, "count", range(min, max));
    }

    private static JsonObject setDamage(String function, double min, double max) {
        return map("function", function, "damage", range(min, max));
    }

    /** set_damage 中额外保留被游戏忽略的 count 字段（chests/ruins/common 历史数据）。 */
    private static JsonObject setDamageWithCount(String function, int countMin, int countMax, double min, double max) {
        return map("function", function, "count", range(countMin, countMax), "damage", range(min, max));
    }

    private static JsonObject enchantWithLevels(String function, int min, int max) {
        return map("function", function, "levels", range(min, max));
    }

    /** 旧版 looting_enchant 函数；1.21.1 由 LootAdapter 改名为 enchanted_count_increase。 */
    private static JsonObject looting(int min, int max) {
        return map("function", "minecraft:looting_enchant", "count", range(min, max));
    }

    /** 燃烧时熔炼（furnace_smelt 使用旧版未加前缀的 entity_properties 条件）。 */
    private static JsonObject furnaceSmelt() {
        return map("function", "minecraft:furnace_smelt",
                "conditions", list(entityProperties("entity_properties", "this",
                        map("flags", map("is_on_fire", true)))));
    }

    private static JsonObject entityProperties(String conditionId, String entity, JsonObject predicate) {
        return map("condition", conditionId, "entity", entity, "predicate", predicate);
    }

    /** 旧版数值范围写法 {"min": ..., "max": ...}；1.21.1 由 LootAdapter 转为 uniform。 */
    private static JsonObject range(Number min, Number max) {
        return map("min", min, "max", max);
    }

    /** 构造 JsonArray，逐个添加 JsonElement。 */
    private static JsonArray list(JsonElement... elements) {
        JsonArray array = new JsonArray();
        for (JsonElement element : elements) {
            array.add(element);
        }
        return array;
    }

    /** 构造 JsonObject：参数按 key, value 成对传入。 */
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
            } else {
                throw new IllegalArgumentException("不支持的 JSON 值类型: " + value);
            }
        }
        return json;
    }
}
