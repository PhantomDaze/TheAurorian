package shiroroku.theaurorian.Registry;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
//? if <1.21 {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
//?} else {
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
//?}
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Blocks.*;
import shiroroku.theaurorian.Blocks.AurorianFurnace.AurorianFurnaceBlock;
import shiroroku.theaurorian.Blocks.AurorianFurnace.ChimneyBlock;
import shiroroku.theaurorian.Blocks.BossSpawner.BossSpawnerBlock;
import shiroroku.theaurorian.Blocks.Crystal.CrystalBlock;
import shiroroku.theaurorian.Blocks.MoonlightForge.MoonlightForgeBlock;
import shiroroku.theaurorian.Blocks.Scrapper.ScrapperBlock;
import shiroroku.theaurorian.Blocks.SilentwoodChest.SilentwoodChestBlock;
import shiroroku.theaurorian.Blocks.SilentwoodChest.SilentwoodChestBlockItem;
import shiroroku.theaurorian.Blocks.SilentwoodCraftingTable.SilentwoodCraftingTableBlock;
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.Util.TooltipUtil;
//? if <1.21 {
import shiroroku.theaurorian.World.Feature.MushroomTreeGrower;
import shiroroku.theaurorian.World.Feature.SilentwoodTreeFeature;
import shiroroku.theaurorian.World.Feature.WeepingWillowTreeGrower;
//?} else {
import shiroroku.theaurorian.World.Feature.AurorianTreeGrowers;
//?}

import java.util.List;
import java.util.function.Supplier;

public class BlockRegistry {

    public static final DeferredRegister<Block> BLOCKS = createBlockRegister(); // no datagen
    public static final DeferredRegister<Block> BLOCKS_GEN = createBlockRegister(); // basic block, all sided model which drops itself
    public static final DeferredRegister<Block> BLOCKS_GEN_NL = createBlockRegister(); // nl = generates model without loot table
    public static final DeferredRegister<Block> BLOCKS_GEN_NL_PLANT = createBlockRegister(); // plants, blocks with cross model

    //? if <1.21 {
    public static final RegistryObject<Block> runestone;
    public static final RegistryObject<Block> runestone_bars;
    public static final RegistryObject<Block> runestone_gate;
    public static final RegistryObject<Block> runestone_gate_keyhole;
    public static final RegistryObject<Block> runestone_gate_loot_keyhole;
    public static final RegistryObject<Block> runestone_lamp;
    public static final RegistryObject<Block> runestone_smooth;
    public static final RegistryObject<Block> runestone_stairs;
    public static final RegistryObject<Block> darkstone;
    public static final RegistryObject<Block> darkstone_chipped;
    public static final RegistryObject<Block> darkstone_gate;
    public static final RegistryObject<Block> darkstone_gate_keyhole;
    public static final RegistryObject<Block> darkstone_lamp;
    public static final RegistryObject<Block> darkstone_pillar;
    public static final RegistryObject<Block> darkstone_stairs;
    public static final RegistryObject<Block> moon_temple_bricks;
    public static final RegistryObject<Block> moon_temple_bars;
    public static final RegistryObject<Block> moon_temple_bricks_smooth;
    public static final RegistryObject<Block> moon_temple_gate;
    public static final RegistryObject<Block> moon_temple_gate_keyhole;
    public static final RegistryObject<Block> moon_temple_interior_gate;
    public static final RegistryObject<Block> moon_temple_interior_gate_keyhole;
    public static final RegistryObject<Block> moon_temple_lamp;
    public static final RegistryObject<Block> moon_temple_stairs;
    public static final RegistryObject<Block> aurorian_cobblestone;
    public static final RegistryObject<Block> aurorian_cobblestone_slab;
    public static final RegistryObject<Block> aurorian_cobblestone_stairs;
    public static final RegistryObject<Block> aurorian_cobblestone_wall;
    public static final RegistryObject<Block> aurorian_deepslate;
    public static final RegistryObject<Block> aurorian_deepslate_slab;
    public static final RegistryObject<Block> aurorian_deepslate_stairs;
    public static final RegistryObject<Block> aurorian_deepslate_wall;
    public static final RegistryObject<Block> aurorian_dirt;
    public static final RegistryObject<Block> aurorian_grass;
    public static final RegistryObject<Block> aurorian_stone;
    public static final RegistryObject<Block> silentwood_fence;
    public static final RegistryObject<Block> silentwood_leaves;
    public static final RegistryObject<Block> silentwood_log;
    public static final RegistryObject<Block> silentwood_planks;
    public static final RegistryObject<Block> silentwood_sapling;
    public static final RegistryObject<Block> silentwood_slab;
    public static final RegistryObject<Block> silentwood_stairs;
    public static final RegistryObject<Block> weeping_willow_leaves;
    public static final RegistryObject<Block> weeping_willow_log;
    public static final RegistryObject<Block> weeping_willow_planks;
    public static final RegistryObject<Block> weeping_willow_sapling;
    public static final RegistryObject<Block> weeping_willow_stairs;
    public static final RegistryObject<Block> aurorian_tallgrass;
    public static final RegistryObject<Block> bright_bulb;
    public static final RegistryObject<Block> lavender_block;
    public static final RegistryObject<Block> petunia;
    public static final RegistryObject<Block> silkberry_block;
    public static final RegistryObject<Block> aurorian_coal_ore;
    public static final RegistryObject<Block> cerulean_ore;
    public static final RegistryObject<Block> deepslate_cerulean_ore;
    public static final RegistryObject<Block> moonstone_ore;
    public static final RegistryObject<Block> deepslate_moonstone_ore;
    public static final RegistryObject<Block> geode;
    public static final RegistryObject<Block> aurorian_furnace;
    public static final RegistryObject<Block> boss_spawner;
    public static final RegistryObject<Block> moonlight_forge;
    public static final RegistryObject<Block> scrapper;
    public static final RegistryObject<Block> silentwood_chest;
    public static final RegistryObject<Block> silentwood_crafting_table;
    public static final RegistryObject<Block> aurorian_portal;
    public static final RegistryObject<Block> aurorian_portal_frame;
    public static final RegistryObject<Block> chimney;
    public static final RegistryObject<Block> crystal;
    public static final RegistryObject<Block> fog_wall;
    public static final RegistryObject<Block> moon_gem;
    public static final RegistryObject<Block> umbra_stone;
    public static final RegistryObject<Block> umbra_stone_cracked;
    public static final RegistryObject<Block> umbra_stone_roof_tiles;
    public static final RegistryObject<Block> umbra_stone_roof_stairs;
    public static final RegistryObject<Block> urn;
    public static final RegistryObject<Block> mushroom_small;
    public static final RegistryObject<Block> mushroom;
    public static final RegistryObject<Block> mushroom_crystal;
    public static final RegistryObject<Block> mushroom_stem;
    public static final RegistryObject<Block> aurorian_coal_block;
    public static final RegistryObject<Block> aurorian_steel_block;
    public static final RegistryObject<Block> cerulean_block;
    public static final RegistryObject<Block> moonstone_block;
    public static final RegistryObject<Block> aurorian_glass;
    public static final RegistryObject<Block> moon_glass;
    public static final RegistryObject<Block> aurorian_glass_pane;
    public static final RegistryObject<Block> moon_glass_pane;
    public static final RegistryObject<Block> silentwood_wall_torch;
    public static final RegistryObject<Block> moon_wall_torch;
    public static final RegistryObject<Block> silentwood_torch;
    public static final RegistryObject<Block> moon_torch;
    public static final RegistryObject<Block> silentwood_ladder;
    public static final RegistryObject<Block> moon_sand;
    public static final RegistryObject<Block> peridotite;
    public static final RegistryObject<Block> peridotite_smooth;
    public static final RegistryObject<Block> peridotite_smooth_stairs;
    public static final RegistryObject<Block> aurorian_stone_brick;
    public static final RegistryObject<Block> aurorian_stone_brick_stairs;
    public static final RegistryObject<Block> aurorian_stone_stairs;
    public static final RegistryObject<Block> aurorian_grass_light;
    public static final RegistryObject<Block> aurorian_tallgrass_light;
    public static final RegistryObject<Block> aurorian_farm_tile;
    public static final RegistryObject<Block> lavender_crop;
    public static final RegistryObject<Block> silkberry_crop;
    //?} else {
    public static final DeferredHolder<Block, Block> runestone;
    public static final DeferredHolder<Block, Block> runestone_bars;
    public static final DeferredHolder<Block, Block> runestone_gate;
    public static final DeferredHolder<Block, Block> runestone_gate_keyhole;
    public static final DeferredHolder<Block, Block> runestone_gate_loot_keyhole;
    public static final DeferredHolder<Block, Block> runestone_lamp;
    public static final DeferredHolder<Block, Block> runestone_smooth;
    public static final DeferredHolder<Block, Block> runestone_stairs;
    public static final DeferredHolder<Block, Block> darkstone;
    public static final DeferredHolder<Block, Block> darkstone_chipped;
    public static final DeferredHolder<Block, Block> darkstone_gate;
    public static final DeferredHolder<Block, Block> darkstone_gate_keyhole;
    public static final DeferredHolder<Block, Block> darkstone_lamp;
    public static final DeferredHolder<Block, Block> darkstone_pillar;
    public static final DeferredHolder<Block, Block> darkstone_stairs;
    public static final DeferredHolder<Block, Block> moon_temple_bricks;
    public static final DeferredHolder<Block, Block> moon_temple_bars;
    public static final DeferredHolder<Block, Block> moon_temple_bricks_smooth;
    public static final DeferredHolder<Block, Block> moon_temple_gate;
    public static final DeferredHolder<Block, Block> moon_temple_gate_keyhole;
    public static final DeferredHolder<Block, Block> moon_temple_interior_gate;
    public static final DeferredHolder<Block, Block> moon_temple_interior_gate_keyhole;
    public static final DeferredHolder<Block, Block> moon_temple_lamp;
    public static final DeferredHolder<Block, Block> moon_temple_stairs;
    public static final DeferredHolder<Block, Block> aurorian_cobblestone;
    public static final DeferredHolder<Block, Block> aurorian_cobblestone_slab;
    public static final DeferredHolder<Block, Block> aurorian_cobblestone_stairs;
    public static final DeferredHolder<Block, Block> aurorian_cobblestone_wall;
    public static final DeferredHolder<Block, Block> aurorian_deepslate;
    public static final DeferredHolder<Block, Block> aurorian_deepslate_slab;
    public static final DeferredHolder<Block, Block> aurorian_deepslate_stairs;
    public static final DeferredHolder<Block, Block> aurorian_deepslate_wall;
    public static final DeferredHolder<Block, Block> aurorian_dirt;
    public static final DeferredHolder<Block, Block> aurorian_grass;
    public static final DeferredHolder<Block, Block> aurorian_stone;
    public static final DeferredHolder<Block, Block> silentwood_fence;
    public static final DeferredHolder<Block, Block> silentwood_leaves;
    public static final DeferredHolder<Block, Block> silentwood_log;
    public static final DeferredHolder<Block, Block> silentwood_planks;
    public static final DeferredHolder<Block, Block> silentwood_sapling;
    public static final DeferredHolder<Block, Block> silentwood_slab;
    public static final DeferredHolder<Block, Block> silentwood_stairs;
    public static final DeferredHolder<Block, Block> weeping_willow_leaves;
    public static final DeferredHolder<Block, Block> weeping_willow_log;
    public static final DeferredHolder<Block, Block> weeping_willow_planks;
    public static final DeferredHolder<Block, Block> weeping_willow_sapling;
    public static final DeferredHolder<Block, Block> weeping_willow_stairs;
    public static final DeferredHolder<Block, Block> aurorian_tallgrass;
    public static final DeferredHolder<Block, Block> bright_bulb;
    public static final DeferredHolder<Block, Block> lavender_block;
    public static final DeferredHolder<Block, Block> petunia;
    public static final DeferredHolder<Block, Block> silkberry_block;
    public static final DeferredHolder<Block, Block> aurorian_coal_ore;
    public static final DeferredHolder<Block, Block> cerulean_ore;
    public static final DeferredHolder<Block, Block> deepslate_cerulean_ore;
    public static final DeferredHolder<Block, Block> moonstone_ore;
    public static final DeferredHolder<Block, Block> deepslate_moonstone_ore;
    public static final DeferredHolder<Block, Block> geode;
    public static final DeferredHolder<Block, Block> aurorian_furnace;
    public static final DeferredHolder<Block, Block> boss_spawner;
    public static final DeferredHolder<Block, Block> moonlight_forge;
    public static final DeferredHolder<Block, Block> scrapper;
    public static final DeferredHolder<Block, Block> silentwood_chest;
    public static final DeferredHolder<Block, Block> silentwood_crafting_table;
    public static final DeferredHolder<Block, Block> aurorian_portal;
    public static final DeferredHolder<Block, Block> aurorian_portal_frame;
    public static final DeferredHolder<Block, Block> chimney;
    public static final DeferredHolder<Block, Block> crystal;
    public static final DeferredHolder<Block, Block> fog_wall;
    public static final DeferredHolder<Block, Block> moon_gem;
    public static final DeferredHolder<Block, Block> umbra_stone;
    public static final DeferredHolder<Block, Block> umbra_stone_cracked;
    public static final DeferredHolder<Block, Block> umbra_stone_roof_tiles;
    public static final DeferredHolder<Block, Block> umbra_stone_roof_stairs;
    public static final DeferredHolder<Block, Block> urn;
    public static final DeferredHolder<Block, Block> mushroom_small;
    public static final DeferredHolder<Block, Block> mushroom;
    public static final DeferredHolder<Block, Block> mushroom_crystal;
    public static final DeferredHolder<Block, Block> mushroom_stem;
    public static final DeferredHolder<Block, Block> aurorian_coal_block;
    public static final DeferredHolder<Block, Block> aurorian_steel_block;
    public static final DeferredHolder<Block, Block> cerulean_block;
    public static final DeferredHolder<Block, Block> moonstone_block;
    public static final DeferredHolder<Block, Block> aurorian_glass;
    public static final DeferredHolder<Block, Block> moon_glass;
    public static final DeferredHolder<Block, Block> aurorian_glass_pane;
    public static final DeferredHolder<Block, Block> moon_glass_pane;
    public static final DeferredHolder<Block, Block> silentwood_wall_torch;
    public static final DeferredHolder<Block, Block> moon_wall_torch;
    public static final DeferredHolder<Block, Block> silentwood_torch;
    public static final DeferredHolder<Block, Block> moon_torch;
    public static final DeferredHolder<Block, Block> silentwood_ladder;
    public static final DeferredHolder<Block, Block> moon_sand;
    public static final DeferredHolder<Block, Block> peridotite;
    public static final DeferredHolder<Block, Block> peridotite_smooth;
    public static final DeferredHolder<Block, Block> peridotite_smooth_stairs;
    public static final DeferredHolder<Block, Block> aurorian_stone_brick;
    public static final DeferredHolder<Block, Block> aurorian_stone_brick_stairs;
    public static final DeferredHolder<Block, Block> aurorian_stone_stairs;
    public static final DeferredHolder<Block, Block> aurorian_grass_light;
    public static final DeferredHolder<Block, Block> aurorian_tallgrass_light;
    public static final DeferredHolder<Block, Block> aurorian_farm_tile;
    public static final DeferredHolder<Block, Block> lavender_crop;
    public static final DeferredHolder<Block, Block> silkberry_crop;
    //?}

    static {
        // Runestone
        runestone = regBlockItem(BLOCKS_GEN, "runestone", () -> new Block(props(Blocks.STONE).strength(-1.0F, 3600000.0F)));
        runestone_bars = regBlockItem(BLOCKS, "runestone_bars", () -> new IronBarsBlock(props(runestone.get())));
        runestone_gate = regBlockItem(BLOCKS_GEN, "runestone_gate", () -> new Block(props(runestone.get())));
        runestone_gate_keyhole = regBlockItem(BLOCKS_GEN, "runestone_gate_keyhole", () -> new DungeonGateKeyHole(ItemRegistry.runestone_key, props(runestone.get()), true));
        runestone_gate_loot_keyhole = regBlockItem(BLOCKS_GEN, "runestone_gate_loot_keyhole", () -> new DungeonGateKeyHole(ItemRegistry.runestone_loot_key, props(runestone.get())));
        runestone_lamp = regBlockItem(BLOCKS_GEN, "runestone_lamp", () -> new Block(props(runestone.get()).lightLevel((state) -> 15)));
        runestone_smooth = regBlockItem(BLOCKS_GEN, "runestone_smooth", () -> new Block(props(runestone.get())));
        runestone_stairs = regBlockItem(BLOCKS, "runestone_stairs", () -> stair(runestone::get, props(runestone.get())));

        // Darkstone
        darkstone = regBlockItem(BLOCKS_GEN, "darkstone", () -> new Block(props(runestone.get())));
        darkstone_chipped = regBlockItem(BLOCKS_GEN, "darkstone_chipped", () -> new Block(props(darkstone.get())));
        darkstone_gate = regBlockItem(BLOCKS_GEN, "darkstone_gate", () -> new Block(props(darkstone.get())));
        darkstone_gate_keyhole = regBlockItem(BLOCKS_GEN, "darkstone_gate_keyhole", () -> new DungeonGateKeyHole(ItemRegistry.darkstone_key, props(darkstone.get())));
        darkstone_lamp = regBlockItem(BLOCKS_GEN, "darkstone_lamp", () -> new Block(props(darkstone.get()).lightLevel((state) -> 15)));
        darkstone_pillar = regBlockItem(BLOCKS_GEN, "darkstone_pillar", () -> new Block(props(darkstone.get())));
        darkstone_stairs = regBlockItem(BLOCKS, "darkstone_stairs", () -> stair(darkstone::get, props(darkstone.get())));

        // Moon Temple
        moon_temple_bricks = regBlockItem(BLOCKS_GEN, "moon_temple_bricks", () -> new Block(props(runestone.get())));
        moon_temple_bars = regBlockItem(BLOCKS, "moon_temple_bars", () -> new IronBarsBlock(props(moon_temple_bricks.get())));
        moon_temple_bricks_smooth = regBlockItem(BLOCKS_GEN, "moon_temple_bricks_smooth", () -> new Block(props(moon_temple_bricks.get())));
        moon_temple_gate = regBlockItem(BLOCKS_GEN, "moon_temple_gate", () -> new Block(props(moon_temple_bricks.get())));
        moon_temple_gate_keyhole = regBlockItem(BLOCKS_GEN, "moon_temple_gate_keyhole", () -> new DungeonGateKeyHole(ItemRegistry.moon_temple_key, props(moon_temple_bricks.get())));
        moon_temple_interior_gate = regBlockItem(BLOCKS_GEN, "moon_temple_interior_gate", () -> new Block(props(moon_temple_bricks.get())));
        moon_temple_interior_gate_keyhole = regBlockItem(BLOCKS_GEN, "moon_temple_interior_gate_keyhole", () -> new DungeonGateKeyHole(ItemRegistry.moon_temple_interior_key, props(moon_temple_bricks.get())));
        moon_temple_lamp = regBlockItem(BLOCKS_GEN, "moon_temple_lamp", () -> new Block(props(moon_temple_bricks.get()).lightLevel((state) -> 15)));
        moon_temple_stairs = regBlockItem(BLOCKS, "moon_temple_stairs", () -> stair(moon_temple_bricks::get, props(moon_temple_bricks.get())));

        // Natural
        aurorian_cobblestone = regBlockItem(BLOCKS_GEN, "aurorian_cobblestone", () -> new Block(props(Blocks.COBBLESTONE)));
        aurorian_cobblestone_slab = regBlockItem(BLOCKS, "aurorian_cobblestone_slab", () -> new SlabBlock(props(BlockRegistry.aurorian_cobblestone.get())));
        aurorian_cobblestone_stairs = regBlockItem(BLOCKS, "aurorian_cobblestone_stairs", () -> stair(aurorian_cobblestone::get, props(aurorian_cobblestone.get())));
        aurorian_cobblestone_wall = regBlockItem(BLOCKS, "aurorian_cobblestone_wall", () -> new WallBlock(props(BlockRegistry.aurorian_cobblestone.get())));
        aurorian_deepslate = regBlockItem(BLOCKS_GEN, "aurorian_deepslate", () -> new AurorianDeepslateBlock(props(Blocks.DEEPSLATE).randomTicks()));
        aurorian_deepslate_slab = regBlockItem(BLOCKS, "aurorian_deepslate_slab", () -> new SlabBlock(props(BlockRegistry.aurorian_deepslate.get())));
        aurorian_deepslate_stairs = regBlockItem(BLOCKS, "aurorian_deepslate_stairs", () -> stair(() -> Blocks.DEEPSLATE, props(aurorian_deepslate.get())));
        aurorian_deepslate_wall = regBlockItem(BLOCKS, "aurorian_deepslate_wall", () -> new WallBlock(props(BlockRegistry.aurorian_deepslate.get())));
        aurorian_dirt = regBlockItem(BLOCKS_GEN, "aurorian_dirt", () -> new Block(props(Blocks.DIRT)));
        aurorian_grass = regBlockItem(BLOCKS, "aurorian_grass", () -> new AurorianGrassBlock(props(Blocks.GRASS_BLOCK)));
        aurorian_stone = regBlockItem(BLOCKS_GEN_NL, "aurorian_stone", () -> new Block(props(Blocks.STONE)));
        silentwood_fence = regBlockItemWithBurntime(BLOCKS, "silentwood_fence", () -> new FenceBlock(props(BlockRegistry.silentwood_planks.get())), 300);
        silentwood_leaves = regBlockItem(BLOCKS_GEN_NL, "silentwood_leaves", () -> new LeavesBlock(props(Blocks.SPRUCE_LEAVES)));
        silentwood_log = regBlockItemWithBurntime(BLOCKS, "silentwood_log", () -> new RotatedPillarBlock(props(Blocks.SPRUCE_LOG)), 300);
        silentwood_planks = regBlockItemWithBurntime(BLOCKS_GEN, "silentwood_planks", () -> new Block(props(Blocks.SPRUCE_PLANKS)), 300);
        silentwood_sapling = regBlockItemWithBurntime(BLOCKS_GEN_NL_PLANT, "silentwood_sapling", () -> silentwoodSapling(props(Blocks.SPRUCE_SAPLING)), 100);
        silentwood_slab = regBlockItemWithBurntime(BLOCKS, "silentwood_slab", () -> new SlabBlock(props(BlockRegistry.silentwood_planks.get())), 150);
        silentwood_stairs = regBlockItemWithBurntime(BLOCKS, "silentwood_stairs", () -> stair(silentwood_planks::get, props(silentwood_planks.get())), 300);

        // Weeping willow (Phase 9)
        weeping_willow_leaves = regBlockItem(BLOCKS, "weeping_willow_leaves", () -> new WeepingWillowLeavesBlock(props(Blocks.JUNGLE_LEAVES)));
        weeping_willow_log = regBlockItemWithBurntime(BLOCKS, "weeping_willow_log", () -> new RotatedPillarBlock(props(Blocks.JUNGLE_LOG)), 300);
        weeping_willow_planks = regBlockItemWithBurntime(BLOCKS_GEN, "weeping_willow_planks", () -> new Block(props(Blocks.JUNGLE_PLANKS)), 300);
        weeping_willow_sapling = regBlockItemWithBurntime(BLOCKS_GEN_NL_PLANT, "weeping_willow_sapling", () -> weepingWillowSapling(props(Blocks.JUNGLE_SAPLING)), 100);
        weeping_willow_stairs = regBlockItemWithBurntime(BLOCKS, "weeping_willow_stairs", () -> stair(weeping_willow_planks::get, props(weeping_willow_planks.get())), 300);

        // Plants
        aurorian_tallgrass = regBlockItem(BLOCKS_GEN_NL_PLANT, "aurorian_tallgrass", () -> new TallGrassBlock(plantProps()));
        bright_bulb = regBlockItem(BLOCKS_GEN_NL_PLANT, "bright_bulb", () -> flower(plantProps().lightLevel((state) -> 10)));
        lavender_block = regBlockItem(BLOCKS_GEN_NL_PLANT, "lavender_block", () -> flower(plantProps()));
        petunia = regBlockItem(BLOCKS_GEN_NL_PLANT, "petunia", () -> flower(plantProps()));
        silkberry_block = regBlockItem(BLOCKS_GEN_NL_PLANT, "silkberry_block", () -> flower(plantProps()));

        // Ores
        aurorian_coal_ore = regBlockItem(BLOCKS_GEN_NL, "aurorian_coal_ore", () -> new Block(props(Blocks.COAL_ORE)));
        cerulean_ore = regBlockItem(BLOCKS_GEN, "cerulean_ore", () -> new Block(props(Blocks.IRON_ORE)));
        deepslate_cerulean_ore = regBlockItem(BLOCKS_GEN, "deepslate_cerulean_ore", () -> new Block(props(cerulean_ore.get())));
        moonstone_ore = regBlockItem(BLOCKS_GEN, "moonstone_ore", () -> new Block(props(Blocks.IRON_ORE)));
        deepslate_moonstone_ore = regBlockItem(BLOCKS_GEN, "deepslate_moonstone_ore", () -> new Block(props(moonstone_ore.get())));
        geode = regBlockItem(BLOCKS_GEN_NL, "geode", () -> new Block(props(Blocks.IRON_ORE)));

        // Machines
        aurorian_furnace = regBlockItem(BLOCKS, "aurorian_furnace", () -> new AurorianFurnaceBlock(props(Blocks.FURNACE)));
        boss_spawner = regBlockItem(BLOCKS, "boss_spawner", () -> new BossSpawnerBlock(props(Blocks.SPAWNER)));
        moonlight_forge = regBlockItem(BLOCKS, "moonlight_forge", () -> new MoonlightForgeBlock(props(Blocks.STONE).noOcclusion()));
        scrapper = regBlockItem(BLOCKS, "scrapper", () -> new ScrapperBlock(props(Blocks.STONE)));
        silentwood_chest = regBlockItemCustom(BLOCKS, "silentwood_chest", () -> new SilentwoodChestBlock(props(Blocks.CHEST)), SilentwoodChestBlockItem::new);
        silentwood_crafting_table = regBlockItemWithBurntime(BLOCKS, "silentwood_crafting_table", () -> new SilentwoodCraftingTableBlock(props(Blocks.CRAFTING_TABLE)), 300);

        // Other
        aurorian_portal = regBlockItem(BLOCKS, "aurorian_portal", () -> new AurorianPortal(props(Blocks.NETHER_PORTAL)));
        aurorian_portal_frame = regBlockItem(BLOCKS_GEN, "aurorian_portal_frame", () -> new AurorianPortalFrame(props(BlockRegistry.aurorian_cobblestone.get())));
        chimney = regBlockItem(BLOCKS, "chimney", () -> new ChimneyBlock(props(Blocks.STONE).noOcclusion()));
        crystal = regBlockItem(BLOCKS, "crystal", () -> new CrystalBlock(props(Blocks.STONE).noOcclusion().lightLevel((state) -> 15).sound(SoundType.GLASS)));
        fog_wall = regBlockItem(BLOCKS, "fog_wall", () -> new FogWallBlock(props(runestone.get()).noCollission().noOcclusion().lightLevel((state) -> 10)));
        moon_gem = regBlockItem(BLOCKS, "moon_gem", () -> new Block(props(Blocks.STONE).noOcclusion()));

        // Phase 1: Umbra stone set (Darkstone line)
        umbra_stone = regBlockItem(BLOCKS_GEN, "umbra_stone", () -> new Block(props(Blocks.STONE).strength(5.0F)));
        umbra_stone_cracked = regBlockItem(BLOCKS_GEN, "umbra_stone_cracked", () -> new Block(props(umbra_stone.get())));
        umbra_stone_roof_tiles = regBlockItem(BLOCKS_GEN, "umbra_stone_roof_tiles", () -> new Block(props(umbra_stone.get())));
        umbra_stone_roof_stairs = regBlockItem(BLOCKS, "umbra_stone_roof_stairs", () -> stair(umbra_stone_roof_tiles::get, props(umbra_stone_roof_tiles.get())));

        // Phase 1: Urn (ruins/dungeon decor, drops block loot)
        urn = regBlockItem(BLOCKS_GEN_NL, "urn", () -> new UrnBlock(props(Blocks.GLASS)));

        // Mushrooms (Phase 9): small mushroom grows into a full mushroom tree
        mushroom_small = regBlockItem(BLOCKS_GEN_NL_PLANT, "mushroom_small", () -> mushroomSapling(props(Blocks.BROWN_MUSHROOM)));
        mushroom = regBlockItem(BLOCKS, "mushroom", () -> new IndigoMushroomBlock(props(Blocks.MUSHROOM_STEM).strength(1.0F).sound(SoundType.SLIME_BLOCK)));
        mushroom_crystal = regBlockItem(BLOCKS_GEN, "mushroom_crystal", () -> new Block(props(Blocks.GLASS).strength(0.5F).sound(SoundType.STONE).lightLevel((state) -> 15)));
        mushroom_stem = regBlockItem(BLOCKS, "mushroom_stem", () -> new RotatedPillarBlock(props(Blocks.MUSHROOM_STEM).strength(1.0F).sound(SoundType.SLIME_BLOCK)));

        // Phase 1: Material storage blocks
        aurorian_coal_block = regBlockItemWithBurntime(BLOCKS_GEN, "aurorian_coal_block", () -> new Block(props(Blocks.COAL_BLOCK)), 16000);
        aurorian_steel_block = regBlockItem(BLOCKS_GEN, "aurorian_steel_block", () -> new Block(props(Blocks.IRON_BLOCK)));
        cerulean_block = regBlockItem(BLOCKS_GEN, "cerulean_block", () -> new Block(props(Blocks.IRON_BLOCK)));
        moonstone_block = regBlockItem(BLOCKS_GEN, "moonstone_block", () -> new Block(props(Blocks.IRON_BLOCK)));

        // Phase 1: Glass (no normal drops, silk touch only — datagen block loot)
        aurorian_glass = regBlockItem(BLOCKS_GEN_NL, "aurorian_glass", () -> glassBlock(props(Blocks.GLASS)));
        moon_glass = regBlockItem(BLOCKS_GEN_NL, "moon_glass", () -> glassBlock(props(Blocks.GLASS)));
        aurorian_glass_pane = regBlockItem(BLOCKS, "aurorian_glass_pane", () -> new IronBarsBlock(props(Blocks.GLASS_PANE)));
        moon_glass_pane = regBlockItem(BLOCKS, "moon_glass_pane", () -> new IronBarsBlock(props(Blocks.GLASS_PANE)));

        // Phase 1: Torches + ladder
        // 墙火把只注册 Block（无 BlockItem），站立火把的物品负责两种放置方式。
        silentwood_wall_torch = regBlockOnly(BLOCKS, "silentwood_wall_torch", () -> new AurorianWallTorchBlock(props(Blocks.WALL_TORCH).lightLevel((state) -> 15)));
        moon_wall_torch = regBlockOnly(BLOCKS, "moon_wall_torch", () -> new AurorianWallTorchBlock(props(Blocks.WALL_TORCH).lightLevel((state) -> 15)));
        silentwood_torch = regBlockItemCustom(BLOCKS, "silentwood_torch", () -> new AurorianTorchBlock(props(Blocks.TORCH).lightLevel((state) -> 15)), (block, itemProps) -> new AurorianTorchItem(block, silentwood_wall_torch.get(), itemProps));
        moon_torch = regBlockItemCustom(BLOCKS, "moon_torch", () -> new AurorianTorchBlock(props(Blocks.TORCH).lightLevel((state) -> 15)), (block, itemProps) -> new AurorianTorchItem(block, moon_wall_torch.get(), itemProps));
        silentwood_ladder = regBlockItemWithBurntime(BLOCKS, "silentwood_ladder", () -> new LadderBlock(props(Blocks.LADDER)), 300);

        // Phase 1: Moonsand + Peridotite
        moon_sand = regBlockItem(BLOCKS_GEN, "moon_sand", () -> moonSand(props(Blocks.SAND)));
        peridotite = regBlockItem(BLOCKS_GEN, "peridotite", () -> new Block(props(Blocks.STONE).strength(5.0F)));
        peridotite_smooth = regBlockItem(BLOCKS_GEN, "peridotite_smooth", () -> new Block(props(peridotite.get())));
        peridotite_smooth_stairs = regBlockItem(BLOCKS, "peridotite_smooth_stairs", () -> stair(peridotite_smooth::get, props(peridotite_smooth.get())));

        // Phase 1: Aurorian stone brick
        aurorian_stone_brick = regBlockItem(BLOCKS_GEN, "aurorian_stone_brick", () -> new Block(props(Blocks.STONE_BRICKS).strength(2.0F)));
        aurorian_stone_brick_stairs = regBlockItem(BLOCKS, "aurorian_stone_brick_stairs", () -> stair(aurorian_stone_brick::get, props(aurorian_stone_brick.get())));
        aurorian_stone_stairs = regBlockItem(BLOCKS, "aurorian_stone_stairs", () -> stair(aurorian_stone::get, props(aurorian_stone.get())));

        // Phase 1: Light grass variants
        //? if 1.19.2 {
        aurorian_grass_light = regBlockItem(BLOCKS_GEN, "aurorian_grass_light", () -> new Block(props(Blocks.GRASS_BLOCK)));
        //?} else {
        aurorian_grass_light = regBlockItem(BLOCKS, "aurorian_grass_light", () -> new Block(props(Blocks.GRASS_BLOCK).lightLevel((state) -> 5)));
        //?}
        aurorian_tallgrass_light = regBlockItem(BLOCKS_GEN_NL_PLANT, "aurorian_tallgrass_light", () -> tallgrassLightBlock());

        // Phase 1: Farm tile + Phase 7 crops (registered early so loot/remap stay valid).
        // Crops are registered WITHOUT a block item — the seed item plants them.
        aurorian_farm_tile = regBlockItem(BLOCKS_GEN, "aurorian_farm_tile", () -> new AurorianFarmTile(props(Blocks.FARMLAND)));
        lavender_crop = BLOCKS_GEN_NL_PLANT.register("lavender_crop", () -> new AurorianCropBlock(() -> ItemRegistry.lavender_seeds.get(), props(Blocks.WHEAT)));
        silkberry_crop = BLOCKS_GEN_NL_PLANT.register("silkberry_crop", () -> new AurorianCropBlock(() -> ItemRegistry.silkberry_seeds.get(), props(Blocks.WHEAT)));
    }

    public static void register(IEventBus bus) {
        // The order of these matter because some blocks copy from previous register.
        // BLOCKS must fire before BLOCKS_GEN_NL_PLANT because the sapling's
        // SilentwoodTreeFeature resolves silentwood_log/silentwood_leaves at class load,
        // and after BLOCKS_GEN_NL because e.g. aurorian_stone_stairs copies aurorian_stone.
        BLOCKS_GEN.register(bus);
        BLOCKS_GEN_NL.register(bus);
        BLOCKS.register(bus);
        BLOCKS_GEN_NL_PLANT.register(bus);
    }

    private static DeferredRegister<Block> createBlockRegister() {
//? if <1.21 {
        return DeferredRegister.create(ForgeRegistries.BLOCKS, TheAurorian.MODID);
//?} else {
        return DeferredRegister.create(Registries.BLOCK, TheAurorian.MODID);
//?}
    }

    /**
     * 复制现有方块的属性（1.21 起 API 由 copy 改名为 ofFullCopy）。
     */
    private static BlockBehaviour.Properties props(Block block) {
//? if <1.21 {
        return BlockBehaviour.Properties.copy(block);
//?} else {
        return BlockBehaviour.Properties.ofFullCopy(block);
//?}
    }

    // Plants — 非碰撞地表植物；1.21 起花朵改用 FlowerBlock。
    private static BlockBehaviour.Properties plantProps() {
//? if 1.19.2 {
        return props(Blocks.GRASS).noCollission();
//?} else if 1.20.1 {
        return props(Blocks.GRASS).noCollission().replaceable();
//?} else {
        return props(Blocks.TALL_GRASS);
//?}
    }

    /**
     * 花朵类植物：1.21 前用 TallGrassBlock，1.21 起改用 FlowerBlock。
     */
    private static Block flower(BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new TallGrassBlock(properties);
//?} else {
        return new FlowerBlock(MobEffects.LUCK, 0.0F, properties);
//?}
    }

    private static Block tallgrassLightBlock() {
//? if <1.21 {
        return new TallGrassBlock(plantProps().lightLevel((state) -> 5));
//?} else {
        return new TallGrassBlock(plantProps());
//?}
    }

    /**
     * 1.21 前楼梯接收 BlockState 提供器，1.21 起直接接收 BlockState。
     */
    private static StairBlock stair(Supplier<? extends Block> base, BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new StairBlock(() -> base.get().defaultBlockState(), properties);
//?} else {
        return new StairBlock(base.get().defaultBlockState(), properties);
//?}
    }

    private static SaplingBlock silentwoodSapling(BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new SaplingBlock(new SilentwoodTreeFeature(), properties);
//?} else {
        return new SaplingBlock(AurorianTreeGrowers.SILENTWOOD, properties);
//?}
    }

    private static SaplingBlock weepingWillowSapling(BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new SaplingBlock(new WeepingWillowTreeGrower(), properties);
//?} else {
        return new SaplingBlock(AurorianTreeGrowers.WEEPING_WILLOW, properties);
//?}
    }

    private static SaplingBlock mushroomSapling(BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new SaplingBlock(new MushroomTreeGrower(), properties);
//?} else {
        return new SaplingBlock(AurorianTreeGrowers.MUSHROOM, properties);
//?}
    }

    private static Block glassBlock(BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new GlassBlock(properties);
//?} else {
        return new HalfTransparentBlock(properties);
//?}
    }

    private static Block moonSand(BlockBehaviour.Properties properties) {
//? if <1.21 {
        return new FallingBlock(properties);
//?} else {
        return new ColoredFallingBlock(new net.minecraft.util.ColorRGBA(0xDBD3A0), properties);
//?}
    }

    /**
     * 带燃烧时间与悬浮说明的方块物品；burnTime 为 0 时沿用原版逻辑。
     */
    private static final class AurorianBlockItem extends BlockItem {
        private final int burnTime;

        AurorianBlockItem(Block block, Item.Properties properties, int burnTime) {
            super(block, properties);
            this.burnTime = burnTime;
        }

        @Override
        public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
            return burnTime == 0 ? super.getBurnTime(itemStack, recipeType) : burnTime;
        }

//? if <1.21 {
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
        }
//?} else {
        @Override
        public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
        }
//?}
    }

    /**
     * 站立/墙火把物品（燃烧时间 100），同时负责客户端悬浮说明。
     */
    private static final class AurorianTorchItem extends StandingAndWallBlockItem {
        AurorianTorchItem(Block block, Block wallTorch, Item.Properties properties) {
//? if 1.19.2 {
            super(block, wallTorch, properties);
//?} else {
            super(block, wallTorch, properties, Direction.DOWN);
//?}
        }

        @Override
        public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
            return 100;
        }

//? if 1.20.1 {
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
        }
//?}
//? if 1.21.1 {
        @Override
        public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
        }
//?}
    }

    /**
     * Registers a BlockItem while registering the block.
     */
//? if <1.21 {
    private static <I extends Block> RegistryObject<I> regBlockItem(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier) {
//?} else {
    private static <I extends Block> DeferredHolder<Block, I> regBlockItem(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier) {
//?}
        return regBlockItemWithBurntime(registry, id, supplier, 0);
    }

    /**
     * 只注册方块、不注册 BlockItem（用于墙火把这类没有独立物品的方块）。
     */
//? if <1.21 {
    private static <I extends Block> RegistryObject<I> regBlockOnly(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier) {
//?} else {
    private static <I extends Block> DeferredHolder<Block, I> regBlockOnly(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier) {
//?}
        return registry.register(id, supplier);
    }

    /**
     * Registers a BlockItem built by the given factory (e.g. a subclass with a custom client renderer).
     */
//? if <1.21 {
    private static <I extends Block> RegistryObject<I> regBlockItemCustom(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier, java.util.function.BiFunction<Block, Item.Properties, Item> itemFactory) {
//?} else {
    private static <I extends Block> DeferredHolder<Block, I> regBlockItemCustom(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier, java.util.function.BiFunction<Block, Item.Properties, Item> itemFactory) {
//?}
//? if <1.21 {
        RegistryObject<I> createdBlock = registry.register(id, supplier);
//?} else {
        DeferredHolder<Block, I> createdBlock = registry.register(id, supplier);
//?}
        ItemRegistry.ITEMS.register(id, () -> itemFactory.apply(createdBlock.get(), ItemRegistry.defaultProp()));
        return createdBlock;
    }

//? if <1.21 {
    private static <I extends Block> RegistryObject<I> regBlockItemWithBurntime(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier, int burnTime) {
//?} else {
    private static <I extends Block> DeferredHolder<Block, I> regBlockItemWithBurntime(DeferredRegister<Block> registry, final String id, final Supplier<? extends I> supplier, int burnTime) {
//?}
//? if <1.21 {
        RegistryObject<I> createdBlock = registry.register(id, supplier);
//?} else {
        DeferredHolder<Block, I> createdBlock = registry.register(id, supplier);
//?}
        ItemRegistry.ITEMS.register(id, () -> new AurorianBlockItem(createdBlock.get(), ItemRegistry.defaultProp(), burnTime));
        return createdBlock;
    }
}
