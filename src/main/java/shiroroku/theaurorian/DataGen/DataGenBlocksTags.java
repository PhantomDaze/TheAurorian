package shiroroku.theaurorian.DataGen;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.19.2 {
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tags.TagsProvider;
//?} else {
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
//?}
//? if 1.20.1 {
import net.minecraftforge.common.data.BlockTagsProvider;
//?} else if 1.21.1 {
import net.neoforged.neoforge.common.data.BlockTagsProvider;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
//? if <1.21 {
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
//?} else {
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//?}
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.TheAurorian;

//? if >=1.20.1 {
import java.util.concurrent.CompletableFuture;
//?}

//? if 1.19.2 {
public class DataGenBlocksTags extends TagsProvider<Block> {
//?} else {
public class DataGenBlocksTags extends BlockTagsProvider {
//?}

    public static final TagKey<Block> CERULEAN_ORE = BlockTags.create(ResourceUtil.id(TheAurorian.MODID, "cerulean_ore"));
    public static final TagKey<Block> DUNGEON_BRICKS = BlockTags.create(ResourceUtil.id(TheAurorian.MODID, "dungeon_bricks"));
    public static final TagKey<Block> DUNGEON_GATES = BlockTags.create(ResourceUtil.id(TheAurorian.MODID, "dungeon_gates"));
    public static final TagKey<Block> AURORIAN_STONES = BlockTags.create(ResourceUtil.id(TheAurorian.MODID, "aurorian_stones"));
    public static final TagKey<Block> MOONSTONE_ORE = BlockTags.create(ResourceUtil.id(TheAurorian.MODID, "moonstone_ore"));
    // Forge 分类矿石子 tag（1.19.2 缺失）
//? if >=1.21 {
    public static final TagKey<Block> ORES_CERULEAN = BlockTags.create(ResourceUtil.id("c", "ores/cerulean"));
    public static final TagKey<Block> ORES_MOONSTONE = BlockTags.create(ResourceUtil.id("c", "ores/moonstone"));
//?} else {
    public static final TagKey<Block> ORES_CERULEAN = BlockTags.create(ResourceUtil.id("forge", "ores/cerulean"));
    public static final TagKey<Block> ORES_MOONSTONE = BlockTags.create(ResourceUtil.id("forge", "ores/moonstone"));
//?}
    // forge 命名空间下 mod 自定义材料的子 tag（forge 未提供常量，需手动声明）
//? if 1.20.1 {
    public static final TagKey<Block> STORAGE_BLOCKS_AURORIAN_STEEL = BlockTags.create(ResourceUtil.id("forge", "storage_blocks/aurorian_steel"));
    public static final TagKey<Block> STORAGE_BLOCKS_CERULEAN = BlockTags.create(ResourceUtil.id("forge", "storage_blocks/cerulean"));
    public static final TagKey<Block> STORAGE_BLOCKS_MOONSTONE = BlockTags.create(ResourceUtil.id("forge", "storage_blocks/moonstone"));
//?}

//? if 1.19.2 {
    @SuppressWarnings("deprecation")
    protected DataGenBlocksTags(DataGenerator pGenerator, @Nullable ExistingFileHelper existingFileHelper) {
        super(pGenerator, Registry.BLOCK, TheAurorian.MODID, existingFileHelper);
    }
//?} else {
    protected DataGenBlocksTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, TheAurorian.MODID, existingFileHelper);
    }
//?}

    @Override
//? if 1.19.2 {
    protected void addTags() {
//?} else {
    protected void addTags(HolderLookup.Provider provider) {
//?}
        addSharedTags();
//? if 1.19.2 {
        addCrossVersionTags();
        addLegacyOnlyTags();
//?} else if 1.20.1 {
        addForge120OnlyTags();
//?} else {
        addCrossVersionTags();
        addModernOnlyTags();
//?}
    }

    /**
     * 三个版本共用的 tag 集合；仅成员/顺序存在差异处用局部条件隔离。
     */
    private void addSharedTags() {
        this.tag(BlockTags.DEEPSLATE_ORE_REPLACEABLES).add(BlockRegistry.aurorian_deepslate.get());
        this.tag(BlockTags.DIRT).add(BlockRegistry.aurorian_dirt.get());
        this.tag(BlockTags.DIRT).add(BlockRegistry.aurorian_grass.get());
//? if >=1.20.1 {
        this.tag(BlockTags.DIRT).add(BlockRegistry.aurorian_grass_light.get());
//?}
        this.tag(BlockTags.FLOWERS).add(BlockRegistry.bright_bulb.get());
        this.tag(BlockTags.FLOWERS).add(BlockRegistry.petunia.get());
        this.tag(BlockTags.FLOWERS).add(BlockRegistry.lavender_block.get());
        this.tag(BlockTags.FLOWERS).add(BlockRegistry.silkberry_block.get());
        this.tag(BlockTags.SMALL_FLOWERS).add(BlockRegistry.bright_bulb.get());
        this.tag(BlockTags.SMALL_FLOWERS).add(BlockRegistry.lavender_block.get());
        this.tag(BlockTags.SMALL_FLOWERS).add(BlockRegistry.petunia.get());
        this.tag(BlockTags.SMALL_FLOWERS).add(BlockRegistry.silkberry_block.get());
        this.tag(BlockTags.LEAVES).add(BlockRegistry.silentwood_leaves.get());
        this.tag(BlockTags.LEAVES).add(BlockRegistry.weeping_willow_leaves.get());
        this.tag(BlockTags.LOGS_THAT_BURN).add(BlockRegistry.silentwood_log.get());
        this.tag(BlockTags.LOGS_THAT_BURN).add(BlockRegistry.weeping_willow_log.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_chest.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_crafting_table.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_fence.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_log.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_planks.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_slab.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_ladder.get());
//? if 1.19.2 {
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_leaves.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_sapling.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_leaves.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_sapling.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom_stem.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom_small.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_log.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_planks.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_stairs.get());
//?} else if 1.20.1 {
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_sapling.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.silentwood_torch.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_log.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_planks.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_sapling.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom_small.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom_stem.get());
//?} else {
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_log.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_planks.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.weeping_willow_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom_stem.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(BlockRegistry.mushroom_small.get());
//?}
        this.tag(BlockTags.CLIMBABLE).add(BlockRegistry.silentwood_ladder.get());
//? if 1.19.2 {
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(BlockRegistry.mushroom_small.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(
                BlockRegistry.aurorian_tallgrass.get(),
                BlockRegistry.aurorian_tallgrass_light.get(),
                BlockRegistry.bright_bulb.get(),
                BlockRegistry.lavender_block.get(),
                BlockRegistry.petunia.get(),
                BlockRegistry.silkberry_block.get());
//?}
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(BlockRegistry.silentwood_leaves.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(BlockRegistry.weeping_willow_leaves.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_coal_block.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_steel_block.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_stone_brick.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_stone_brick_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_stone_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_grass_light.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.cerulean_block.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moonstone_block.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.peridotite.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.peridotite_smooth.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.peridotite_smooth_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.umbra_stone.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.umbra_stone_cracked.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.umbra_stone_roof_tiles.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.umbra_stone_roof_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_cobblestone.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_cobblestone_slab.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_cobblestone_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_cobblestone_wall.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_deepslate.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_deepslate_slab.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_deepslate_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_deepslate_wall.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_furnace.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_portal_frame.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.aurorian_stone.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.cerulean_ore.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.chimney.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.deepslate_cerulean_ore.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.deepslate_moonstone_ore.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.geode.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_gem.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moonlight_forge.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moonstone_ore.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.scrapper.get());
//? if 1.19.2 {
        // Runestone 系列（不可破坏墙体，但仍归镐）
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockRegistry.runestone.get(),
                BlockRegistry.runestone_smooth.get(),
                BlockRegistry.runestone_bars.get(),
                BlockRegistry.runestone_gate.get(),
                BlockRegistry.runestone_gate_keyhole.get(),
                BlockRegistry.runestone_gate_loot_keyhole.get(),
                BlockRegistry.runestone_lamp.get(),
                BlockRegistry.runestone_stairs.get());
        // Darkstone 系列
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockRegistry.darkstone.get(),
                BlockRegistry.darkstone_chipped.get(),
                BlockRegistry.darkstone_gate.get(),
                BlockRegistry.darkstone_gate_keyhole.get(),
                BlockRegistry.darkstone_lamp.get(),
                BlockRegistry.darkstone_pillar.get(),
                BlockRegistry.darkstone_stairs.get());
        // Moon Temple 系列
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockRegistry.moon_temple_bricks.get(),
                BlockRegistry.moon_temple_bricks_smooth.get(),
                BlockRegistry.moon_temple_bars.get(),
                BlockRegistry.moon_temple_gate.get(),
                BlockRegistry.moon_temple_gate_keyhole.get(),
                BlockRegistry.moon_temple_interior_gate.get(),
                BlockRegistry.moon_temple_interior_gate_keyhole.get(),
                BlockRegistry.moon_temple_lamp.get(),
                BlockRegistry.moon_temple_stairs.get());
        // 玻璃/玻璃板（vanilla 玻璃归镐）
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockRegistry.aurorian_glass.get(),
                BlockRegistry.moon_glass.get(),
                BlockRegistry.aurorian_glass_pane.get(),
                BlockRegistry.moon_glass_pane.get());
        // 晶体/宝石/晶体蘑菇
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                BlockRegistry.crystal.get(),
                BlockRegistry.mushroom_crystal.get());
        // 陶罐（玻璃属性，归镐）
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.urn.get());
//?} else if 1.20.1 {
        // 水晶/装饰玻璃类也用镐
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.crystal.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.mushroom_crystal.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.urn.get());
//?} else {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.boss_spawner.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.crystal.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.fog_wall.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.mushroom_crystal.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_bars.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_gate.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_gate_keyhole.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_gate_loot_keyhole.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_lamp.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_smooth.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.runestone_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone_chipped.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone_gate.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone_gate_keyhole.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone_lamp.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone_pillar.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.darkstone_stairs.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_bricks.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_bars.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_bricks_smooth.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_gate.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_gate_keyhole.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_interior_gate.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_interior_gate_keyhole.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_lamp.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockRegistry.moon_temple_stairs.get());
//?}
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_dirt.get());
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_grass.get());
//? if 1.19.2 {
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_farm_tile.get());
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.moon_sand.get());
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_grass_light.get());
//?} else if 1.20.1 {
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_grass_light.get());
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_farm_tile.get());
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.moon_sand.get());
//?} else {
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.aurorian_farm_tile.get());
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockRegistry.moon_sand.get());
//?}
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.cerulean_ore.get());
//? if 1.19.2 {
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.geode.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.moonstone_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.deepslate_cerulean_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.deepslate_moonstone_ore.get());
        // 高强度石质方块（strength 5）需石镐
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.umbra_stone.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.peridotite.get());
        // 钢块复制自铁块，需石镐
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.aurorian_steel_block.get());
//?} else if 1.20.1 {
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.deepslate_cerulean_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.geode.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.moonstone_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.deepslate_moonstone_ore.get());
//?} else {
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.geode.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.moonstone_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.deepslate_cerulean_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.deepslate_moonstone_ore.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.aurorian_steel_block.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.cerulean_block.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(BlockRegistry.moonstone_block.get());
//?}
        this.tag(BlockTags.PLANKS).add(BlockRegistry.silentwood_planks.get());
        this.tag(BlockTags.PLANKS).add(BlockRegistry.weeping_willow_planks.get());
        this.tag(BlockTags.SAPLINGS).add(BlockRegistry.silentwood_sapling.get());
        this.tag(BlockTags.SAPLINGS).add(BlockRegistry.weeping_willow_sapling.get());
        this.tag(BlockTags.SLABS).add(BlockRegistry.aurorian_cobblestone_slab.get());
        this.tag(BlockTags.SLABS).add(BlockRegistry.aurorian_deepslate_slab.get());
        this.tag(BlockTags.SLABS).add(BlockRegistry.silentwood_slab.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.aurorian_cobblestone_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.aurorian_deepslate_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.aurorian_stone_brick_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.aurorian_stone_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.peridotite_smooth_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.runestone_stairs.get());
//? if 1.19.2 {
        this.tag(BlockTags.STAIRS).add(BlockRegistry.darkstone_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.moon_temple_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.umbra_stone_roof_stairs.get());
//?} else if 1.20.1 {
        this.tag(BlockTags.STAIRS).add(BlockRegistry.darkstone_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.moon_temple_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.umbra_stone_roof_stairs.get());
//?} else {
        this.tag(BlockTags.STAIRS).add(BlockRegistry.umbra_stone_roof_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.darkstone_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.moon_temple_stairs.get());
//?}
        this.tag(BlockTags.STAIRS).add(BlockRegistry.silentwood_stairs.get());
        this.tag(BlockTags.STAIRS).add(BlockRegistry.weeping_willow_stairs.get());
        this.tag(BlockTags.STONE_ORE_REPLACEABLES).add(BlockRegistry.aurorian_stone.get());
        this.tag(BlockTags.WALLS).add(BlockRegistry.aurorian_cobblestone_wall.get());
        this.tag(BlockTags.WALLS).add(BlockRegistry.aurorian_deepslate_wall.get());
        this.tag(BlockTags.WOODEN_FENCES).add(BlockRegistry.silentwood_fence.get());
        this.tag(BlockTags.WOODEN_SLABS).add(BlockRegistry.silentwood_slab.get());
        this.tag(BlockTags.WOODEN_STAIRS).add(BlockRegistry.silentwood_stairs.get());
        this.tag(BlockTags.WOODEN_STAIRS).add(BlockRegistry.weeping_willow_stairs.get());
        this.tag(AURORIAN_STONES).add(BlockRegistry.aurorian_stone.get());
        this.tag(AURORIAN_STONES).add(BlockRegistry.aurorian_cobblestone.get());
        this.tag(AURORIAN_STONES).add(BlockRegistry.aurorian_deepslate.get());
        this.tag(AURORIAN_STONES).add(BlockRegistry.peridotite.get());
        this.tag(AURORIAN_STONES).add(BlockRegistry.peridotite_smooth.get());
        this.tag(CERULEAN_ORE).add(BlockRegistry.cerulean_ore.get());
        this.tag(CERULEAN_ORE).add(BlockRegistry.deepslate_cerulean_ore.get());
//? if <1.21 {
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_chipped.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_lamp.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_pillar.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_stairs.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_bars.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone_cracked.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone_roof_tiles.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone_roof_stairs.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_bricks.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_bricks_smooth.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_interior_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_interior_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_lamp.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_stairs.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_bars.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_gate_loot_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_lamp.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_smooth.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_stairs.get());
//?} else {
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_chipped.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_lamp.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_pillar.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.darkstone_stairs.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_bars.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_bricks.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_bricks_smooth.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_interior_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_interior_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_lamp.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.moon_temple_stairs.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_bars.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_gate.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_gate_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_gate_loot_keyhole.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_lamp.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_smooth.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.runestone_stairs.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone_cracked.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone_roof_tiles.get());
        this.tag(DUNGEON_BRICKS).add(BlockRegistry.umbra_stone_roof_stairs.get());
//?}
        this.tag(DUNGEON_GATES).add(BlockRegistry.darkstone_gate.get());
        this.tag(DUNGEON_GATES).add(BlockRegistry.moon_temple_gate.get());
        this.tag(DUNGEON_GATES).add(BlockRegistry.moon_temple_interior_gate.get());
        this.tag(DUNGEON_GATES).add(BlockRegistry.runestone_gate.get());
        this.tag(MOONSTONE_ORE).add(BlockRegistry.deepslate_moonstone_ore.get());
        this.tag(MOONSTONE_ORE).add(BlockRegistry.moonstone_ore.get());
        this.tag(Tags.Blocks.CHESTS).add(BlockRegistry.silentwood_chest.get());
        this.tag(Tags.Blocks.CHESTS_WOODEN).add(BlockRegistry.silentwood_chest.get());
        this.tag(Tags.Blocks.FENCES_WOODEN).add(BlockRegistry.silentwood_fence.get());
        this.tag(Tags.Blocks.ORES).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(Tags.Blocks.ORES).add(BlockRegistry.geode.get());
        this.tag(Tags.Blocks.ORES).addTag(CERULEAN_ORE);
        this.tag(Tags.Blocks.ORES).addTag(MOONSTONE_ORE);
        this.tag(Tags.Blocks.ORES).addTag(ORES_CERULEAN);
        this.tag(Tags.Blocks.ORES).addTag(ORES_MOONSTONE);
        this.tag(ORES_CERULEAN).add(BlockRegistry.cerulean_ore.get(), BlockRegistry.deepslate_cerulean_ore.get());
        this.tag(ORES_MOONSTONE).add(BlockRegistry.moonstone_ore.get(), BlockRegistry.deepslate_moonstone_ore.get());
        this.tag(Tags.Blocks.ORES_COAL).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.cerulean_ore.get());
//? if 1.19.2 {
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.moonstone_ore.get());
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.geode.get());
//?} else if 1.20.1 {
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.moonstone_ore.get());
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.geode.get());
//?} else {
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.geode.get());
        this.tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(BlockRegistry.moonstone_ore.get());
//?}
        this.tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(BlockRegistry.deepslate_cerulean_ore.get(), BlockRegistry.deepslate_moonstone_ore.get());
        this.tag(Tags.Blocks.GLASS_PANES).add(BlockRegistry.aurorian_glass_pane.get(), BlockRegistry.moon_glass_pane.get());
//? if 1.20.1 {
        this.tag(Tags.Blocks.STORAGE_BLOCKS).addTags(STORAGE_BLOCKS_AURORIAN_STEEL, STORAGE_BLOCKS_CERULEAN, STORAGE_BLOCKS_MOONSTONE);
        this.tag(Tags.Blocks.STORAGE_BLOCKS).addTag(Tags.Blocks.STORAGE_BLOCKS_COAL);
//?} else {
        this.tag(Tags.Blocks.STORAGE_BLOCKS).add(
                BlockRegistry.aurorian_coal_block.get(),
                BlockRegistry.aurorian_steel_block.get(),
                BlockRegistry.cerulean_block.get(),
                BlockRegistry.moonstone_block.get());
//?}
        this.tag(Tags.Blocks.STORAGE_BLOCKS_COAL).add(BlockRegistry.aurorian_coal_block.get());
//? if <1.21 {
        this.tag(Tags.Blocks.COBBLESTONE_NORMAL).add(BlockRegistry.aurorian_cobblestone.get());
        this.tag(Tags.Blocks.SAND).add(BlockRegistry.moon_sand.get());
        this.tag(Tags.Blocks.GLASS).add(BlockRegistry.aurorian_glass.get(), BlockRegistry.moon_glass.get());
//?}
        this.tag(BlockTags.FENCES).add(BlockRegistry.silentwood_fence.get());
//? if >=1.20.1 {
        this.tag(BlockTags.SAND).add(BlockRegistry.moon_sand.get());
//?}
    }

    /**
     * 1.19.2 与 1.21.1 共用的 tag（1.20.1 无对应条目）。
     */
    private void addCrossVersionTags() {
        this.tag(BlockTags.CROPS).add(BlockRegistry.lavender_crop.get(), BlockRegistry.silkberry_crop.get());
        this.tag(Tags.Blocks.GLASS_PANES_COLORLESS).add(BlockRegistry.aurorian_glass_pane.get(), BlockRegistry.moon_glass_pane.get());
    }

//? if 1.19.2 {
    /**
     * 仅 1.19.2 存在或成员不同的 tag。
     */
    private void addLegacyOnlyTags() {
        // 地牢核心方块不可被世界生成覆盖、不可被龙/凋灵破坏
        this.tag(BlockTags.FEATURES_CANNOT_REPLACE).add(
                BlockRegistry.runestone.get(),
                BlockRegistry.runestone_smooth.get(),
                BlockRegistry.runestone_bars.get(),
                BlockRegistry.darkstone.get(),
                BlockRegistry.moon_temple_bricks.get(),
                BlockRegistry.moon_temple_bricks_smooth.get(),
                BlockRegistry.moon_temple_bars.get(),
                BlockRegistry.umbra_stone.get());
        this.tag(BlockTags.DRAGON_IMMUNE).add(
                BlockRegistry.runestone.get(),
                BlockRegistry.runestone_smooth.get(),
                BlockRegistry.runestone_bars.get());
        this.tag(BlockTags.WITHER_IMMUNE).add(
                BlockRegistry.runestone.get(),
                BlockRegistry.runestone_smooth.get(),
                BlockRegistry.runestone_bars.get());
        // 蘑菇可种植其上
        this.tag(BlockTags.MUSHROOM_GROW_BLOCK).add(BlockRegistry.mushroom.get(), BlockRegistry.mushroom_stem.get());
        this.tag(BlockTags.REPLACEABLE_PLANTS).add(
                BlockRegistry.aurorian_tallgrass.get(),
                BlockRegistry.aurorian_tallgrass_light.get(),
                BlockRegistry.bright_bulb.get(),
                BlockRegistry.lavender_block.get(),
                BlockRegistry.petunia.get(),
                BlockRegistry.silkberry_block.get());
        // 矿石产出地层（与原版铁/煤矿同义）
        this.tag(Tags.Blocks.ORE_BEARING_GROUND_STONE).add(BlockRegistry.aurorian_stone.get());
        this.tag(Tags.Blocks.ORE_BEARING_GROUND_DEEPSLATE).add(BlockRegistry.aurorian_deepslate.get());
        // 矿石产出密度
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(
                BlockRegistry.cerulean_ore.get(),
                BlockRegistry.deepslate_cerulean_ore.get(),
                BlockRegistry.moonstone_ore.get(),
                BlockRegistry.deepslate_moonstone_ore.get());
        // 石质类别
        this.tag(Tags.Blocks.STONE).add(BlockRegistry.aurorian_stone.get(), BlockRegistry.peridotite.get());
        this.tag(Tags.Blocks.COBBLESTONE).add(BlockRegistry.aurorian_cobblestone.get());
        this.tag(Tags.Blocks.COBBLESTONE_DEEPSLATE).add(BlockRegistry.aurorian_deepslate.get());
        // 玻璃/玻璃板
        this.tag(Tags.Blocks.GLASS_COLORLESS).add(BlockRegistry.aurorian_glass.get(), BlockRegistry.moon_glass.get());
        // 储物方块
        this.tag(Tags.Blocks.STORAGE_BLOCKS_IRON).add(BlockRegistry.aurorian_steel_block.get());
    }
//?}

//? if 1.20.1 {
    /**
     * 仅 1.20.1 存在或成员不同的 tag。
     */
    private void addForge120OnlyTags() {
        // logs 父标签：让 logs_that_burn 也归入 logs（影响掉落、配方、不能当燃料的判定等）
        this.tag(BlockTags.LOGS).addTag(BlockTags.LOGS_THAT_BURN);
        this.tag(BlockTags.REPLACEABLE).add(BlockRegistry.aurorian_tallgrass.get(), BlockRegistry.aurorian_tallgrass_light.get(), BlockRegistry.bright_bulb.get(), BlockRegistry.lavender_block.get(), BlockRegistry.petunia.get(), BlockRegistry.silkberry_block.get());
        // 存储块子标签 + 父标签引用
        this.tag(STORAGE_BLOCKS_AURORIAN_STEEL).add(BlockRegistry.aurorian_steel_block.get());
        this.tag(STORAGE_BLOCKS_CERULEAN).add(BlockRegistry.cerulean_block.get());
        this.tag(STORAGE_BLOCKS_MOONSTONE).add(BlockRegistry.moonstone_block.get());
    }
//?}

//? if >=1.21 {
    /**
     * 仅 1.21.1 存在或成员不同的 tag。
     */
    private void addModernOnlyTags() {
        this.tag(BlockTags.SMELTS_TO_GLASS).add(BlockRegistry.moon_sand.get());
        this.tag(Tags.Blocks.SANDS).add(BlockRegistry.moon_sand.get());
        this.tag(Tags.Blocks.SANDS_COLORLESS).add(BlockRegistry.moon_sand.get());
        this.tag(BlockTags.COAL_ORES).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(BlockTags.BEACON_BASE_BLOCKS).add(BlockRegistry.aurorian_steel_block.get());
        this.tag(BlockTags.BEACON_BASE_BLOCKS).add(BlockRegistry.cerulean_block.get());
        this.tag(BlockTags.BEACON_BASE_BLOCKS).add(BlockRegistry.moonstone_block.get());
        this.tag(BlockTags.IMPERMEABLE).add(BlockRegistry.aurorian_glass.get());
        this.tag(BlockTags.IMPERMEABLE).add(BlockRegistry.moon_glass.get());
        this.tag(Tags.Blocks.GLASS_BLOCKS).add(BlockRegistry.aurorian_glass.get());
        this.tag(Tags.Blocks.GLASS_BLOCKS).add(BlockRegistry.moon_glass.get());
        this.tag(Tags.Blocks.GLASS_BLOCKS_COLORLESS).add(BlockRegistry.aurorian_glass.get());
        this.tag(Tags.Blocks.GLASS_BLOCKS_COLORLESS).add(BlockRegistry.moon_glass.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.aurorian_stone.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.aurorian_deepslate.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.aurorian_stone_brick.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.peridotite.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.peridotite_smooth.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.umbra_stone.get());
        this.tag(Tags.Blocks.STONES).add(BlockRegistry.umbra_stone_cracked.get());
        this.tag(Tags.Blocks.COBBLESTONES).add(BlockRegistry.aurorian_cobblestone.get());
        this.tag(Tags.Blocks.COBBLESTONES_NORMAL).add(BlockRegistry.aurorian_cobblestone.get());
        this.tag(BlockTags.REPLACEABLE).add(BlockRegistry.aurorian_tallgrass.get(), BlockRegistry.aurorian_tallgrass_light.get(), BlockRegistry.bright_bulb.get(), BlockRegistry.lavender_block.get(), BlockRegistry.petunia.get(), BlockRegistry.silkberry_block.get());
        this.tag(BlockTags.REPLACEABLE).add(BlockRegistry.mushroom_small.get(), BlockRegistry.lavender_crop.get(), BlockRegistry.silkberry_crop.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.aurorian_tallgrass.get(), BlockRegistry.aurorian_tallgrass_light.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.bright_bulb.get(), BlockRegistry.lavender_block.get(), BlockRegistry.petunia.get(), BlockRegistry.silkberry_block.get());
        this.tag(BlockTags.REPLACEABLE_BY_TREES).add(BlockRegistry.mushroom_small.get());
        this.tag(BlockTags.SWORD_EFFICIENT).add(BlockRegistry.aurorian_tallgrass.get());
        this.tag(BlockTags.SWORD_EFFICIENT).add(BlockRegistry.aurorian_tallgrass_light.get());
        this.tag(BlockTags.SWORD_EFFICIENT).add(BlockRegistry.mushroom_small.get());
        this.tag(BlockTags.MAINTAINS_FARMLAND).add(BlockRegistry.lavender_crop.get());
        this.tag(BlockTags.MAINTAINS_FARMLAND).add(BlockRegistry.silkberry_crop.get());
        this.tag(Tags.Blocks.FENCES).add(BlockRegistry.silentwood_fence.get());
        this.tag(BlockTags.GUARDED_BY_PIGLINS).add(BlockRegistry.silentwood_chest.get());
        this.tag(BlockTags.FALL_DAMAGE_RESETTING).add(BlockRegistry.silentwood_ladder.get());
        this.tag(BlockTags.WALL_POST_OVERRIDE).add(BlockRegistry.silentwood_torch.get());
        this.tag(BlockTags.WALL_POST_OVERRIDE).add(BlockRegistry.moon_torch.get());
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(BlockRegistry.aurorian_coal_ore.get());
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(BlockRegistry.cerulean_ore.get());
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(BlockRegistry.deepslate_cerulean_ore.get());
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(BlockRegistry.deepslate_moonstone_ore.get());
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(BlockRegistry.geode.get());
        this.tag(Tags.Blocks.ORE_RATES_SINGULAR).add(BlockRegistry.moonstone_ore.get());
    }
//?}
}
