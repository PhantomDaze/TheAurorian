package shiroroku.theaurorian.DataGen;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.19.2 {
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tags.TagsProvider;
//?} else {
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
//?}
//? if 1.20.1 {
import net.minecraft.tags.BlockTags;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
//? if <1.21 {
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
//?} else {
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//?}
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.Registry.ItemRegistry;
import shiroroku.theaurorian.TheAurorian;

//? if >=1.20.1 {
import java.util.concurrent.CompletableFuture;
//?}
import java.util.function.Supplier;

//? if 1.19.2 {
public class DataGenItemsTags extends TagsProvider<Item> {
//?} else {
public class DataGenItemsTags extends ItemTagsProvider {
//?}

    public static final TagKey<Item> ABSORPTION_ORB_REPAIRABLE = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "absorption_orb_repairable"));
    public static final TagKey<Item> AURORIAN_STONES = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "aurorian_stones"));
    public static final TagKey<Item> CERULEAN_ORE = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "cerulean_ore"));
    public static final TagKey<Item> CRYSTALLINE_PICKAXE_TREASURE = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "crystalline_treasure"));
    public static final TagKey<Item> CRYSTALLINE_SHIELD_REPAIRABLE = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "crystalline_shield_repairable"));
    public static final TagKey<Item> KEYS = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "keys"));
    public static final TagKey<Item> LIGHTNING_IMMUNE = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "lightning_immune"));
    public static final TagKey<Item> MOONSTONE_ORE = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "moonstone_ore"));
    // Forge 分类矿石子 tag（1.19.2 缺失）
//? if >=1.21 {
    public static final TagKey<Item> ORES_CERULEAN = ItemTags.create(ResourceUtil.id("c", "ores/cerulean"));
    public static final TagKey<Item> ORES_MOONSTONE = ItemTags.create(ResourceUtil.id("c", "ores/moonstone"));
//?} else {
    public static final TagKey<Item> ORES_CERULEAN = ItemTags.create(ResourceUtil.id("forge", "ores/cerulean"));
    public static final TagKey<Item> ORES_MOONSTONE = ItemTags.create(ResourceUtil.id("forge", "ores/moonstone"));
//?}
    // 粘液球 tag：1.19.2/1.20.1 沿用 forge:slimeballs，1.21.1 使用 NeoForge 的 c:slime_balls
//? if <1.21 {
    public static final TagKey<Item> SLIME_BALLS = ItemTags.create(ResourceUtil.id("forge", "slimeballs"));
//?} else {
    public static final TagKey<Item> SLIME_BALLS = ItemTags.create(ResourceUtil.id("c", "slime_balls"));
//?}
    public static final TagKey<Item> PORTAL_LIGHTERS = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "portal_lighters"));
    public static final TagKey<Item> SCRAP = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "scrap"));
    public static final TagKey<Item> SPECTRAL_ARMOR = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "spectral_armor"));
    public static final TagKey<Item> TEA = ItemTags.create(ResourceUtil.id(TheAurorian.MODID, "tea"));

    // 材料子 tag 命名空间：1.21+ 使用 NeoForge 的 c，旧版使用 Forge 的 forge
//? if >=1.21 {
    public static final String MATERIAL_TAG_NAMESPACE = "c";
//?} else {
    public static final String MATERIAL_TAG_NAMESPACE = "forge";
//?}
    // mod 自定义材料的锭/粒/储存块子 tag（三版本统一由 DataGen 生成，父标签通过子标签引用聚合）
    public static final TagKey<Item> INGOTS_AURORIAN_STEEL = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "ingots/aurorian_steel"));
    public static final TagKey<Item> INGOTS_AURORIANITE = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "ingots/aurorianite"));
    public static final TagKey<Item> INGOTS_CERULEAN = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "ingots/cerulean"));
    public static final TagKey<Item> INGOTS_CRYSTALLINE = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "ingots/crystalline"));
    public static final TagKey<Item> INGOTS_MOONSTONE = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "ingots/moonstone"));
    public static final TagKey<Item> INGOTS_UMBRA = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "ingots/umbra"));
    public static final TagKey<Item> NUGGETS_AURORIAN_STEEL = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "nuggets/aurorian_steel"));
    public static final TagKey<Item> NUGGETS_CERULEAN = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "nuggets/cerulean"));
    public static final TagKey<Item> NUGGETS_MOONSTONE = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "nuggets/moonstone"));
    public static final TagKey<Item> STORAGE_BLOCKS_AURORIAN_STEEL = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "storage_blocks/aurorian_steel"));
    public static final TagKey<Item> STORAGE_BLOCKS_CERULEAN = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "storage_blocks/cerulean"));
    public static final TagKey<Item> STORAGE_BLOCKS_MOONSTONE = ItemTags.create(ResourceUtil.id(MATERIAL_TAG_NAMESPACE, "storage_blocks/moonstone"));
    // Curios 项链槽位 tag（三版本命名空间/路径一致，替代手写 JSON）
    public static final TagKey<Item> CURIOS_NECKLACE = ItemTags.create(ResourceUtil.id("curios", "necklace"));
//? if 1.20.1 {
    public static final TagKey<Item> COAL = ItemTags.create(ResourceUtil.id("forge", "coal"));
    public static final TagKey<Item> SEEDS_LAVENDER = ItemTags.create(ResourceUtil.id("forge", "seeds/lavender"));
    public static final TagKey<Item> SEEDS_SILKBERRY = ItemTags.create(ResourceUtil.id("forge", "seeds/silkberry"));
    public static final TagKey<Item> CROPS_LAVENDER = ItemTags.create(ResourceUtil.id("forge", "crops/lavender"));
    public static final TagKey<Item> CROPS_SILKBERRY = ItemTags.create(ResourceUtil.id("forge", "crops/silkberry"));
//?}

//? if 1.19.2 {
    @SuppressWarnings("deprecation")
    protected DataGenItemsTags(DataGenerator pGenerator, @Nullable ExistingFileHelper existingFileHelper) {
        super(pGenerator, Registry.ITEM, TheAurorian.MODID, existingFileHelper);
    }
//?} else {
    protected DataGenItemsTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, TheAurorian.MODID, existingFileHelper);
    }
//?}

    @SuppressWarnings("unchecked")
    @Override
//? if 1.19.2 {
    protected void addTags() {
//?} else {
    protected void addTags(HolderLookup.Provider provider) {
//?}
//? if 1.20.1 {
        copyBlockTags();
//?}
        addSharedItemTags();
//? if 1.19.2 {
        addCrossVersionItemTags();
        addLegacyOnlyItemTags();
//?} else if 1.20.1 {
        addForge120OnlyItemTags();
//?} else {
        addCrossVersionItemTags();
        addModernOnlyItemTags();
//?}
    }

//? if 1.20.1 {
    /**
     * 从方块 tag 复制到物品 tag（木制品衍生）。
     */
    private void copyBlockTags() {
        this.copy(BlockTags.LOGS, ItemTags.LOGS);
        this.copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        this.copy(BlockTags.PLANKS, ItemTags.PLANKS);
        this.copy(BlockTags.SLABS, ItemTags.SLABS);
        this.copy(BlockTags.STAIRS, ItemTags.STAIRS);
        this.copy(BlockTags.WALLS, ItemTags.WALLS);
        this.copy(BlockTags.FENCES, ItemTags.FENCES);
        this.copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
        this.copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        this.copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        this.copy(BlockTags.LEAVES, ItemTags.LEAVES);
        this.copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);
        this.copy(BlockTags.FLOWERS, ItemTags.FLOWERS);
        this.copy(BlockTags.SMALL_FLOWERS, ItemTags.SMALL_FLOWERS);
        this.copy(BlockTags.SAND, ItemTags.SAND);
        this.copy(BlockTags.DIRT, ItemTags.DIRT);
    }
//?}

    /**
     * 三个版本共用的 tag 集合；仅成员/顺序存在差异处用局部条件隔离。
     */
    private void addSharedItemTags() {
//? if <1.21 {
        ItemRegistry.ITEMS_GEN_SHIELD.getEntries().stream().map(Supplier::get).forEach(shield -> this.tag(Tags.Items.TOOLS_SHIELDS).add(shield));
//?} else {
        ItemRegistry.ITEMS_GEN_SHIELD.getEntries().stream().map(Supplier::get).forEach(shield -> this.tag(Tags.Items.TOOLS_SHIELD).add(shield));
//?}
        ItemRegistry.ITEMS_GEN_KEY.getEntries().stream().map(Supplier::get).forEach(key -> this.tag(KEYS).add(key));
        addRepairableTags();
        this.tag(AURORIAN_STONES).add(BlockRegistry.aurorian_cobblestone.get().asItem());
        this.tag(AURORIAN_STONES).add(BlockRegistry.aurorian_deepslate.get().asItem());
        this.tag(CERULEAN_ORE).add(BlockRegistry.cerulean_ore.get().asItem());
        this.tag(CERULEAN_ORE).add(BlockRegistry.deepslate_cerulean_ore.get().asItem());
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(BlockRegistry.cerulean_ore.get().asItem());
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(BlockRegistry.crystal.get().asItem());
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(BlockRegistry.moonstone_ore.get().asItem());
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(Items.AMETHYST_SHARD);
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(Items.FLINT);
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(Items.RAW_GOLD);
        this.tag(CRYSTALLINE_PICKAXE_TREASURE).add(Items.RAW_IRON);
        this.tag(ItemTags.ARROWS).add(ItemRegistry.cerulean_arrow.get(), ItemRegistry.crystal_arrow.get());
        this.tag(ItemTags.COALS).add(ItemRegistry.aurorian_coal.get());
        this.tag(LIGHTNING_IMMUNE).add(Items.LEATHER_BOOTS, Items.LEATHER_CHESTPLATE, Items.LEATHER_HELMET, Items.LEATHER_LEGGINGS);
        this.tag(MOONSTONE_ORE).add(BlockRegistry.deepslate_moonstone_ore.get().asItem());
        this.tag(MOONSTONE_ORE).add(BlockRegistry.moonstone_ore.get().asItem());
        this.tag(PORTAL_LIGHTERS).add(Items.FLINT_AND_STEEL);
        this.tag(PORTAL_LIGHTERS).add(ItemRegistry.silentwood_stick.get());
        this.tag(SCRAP).add(ItemRegistry.aurorianite_scrap.get());
        this.tag(SCRAP).add(ItemRegistry.crystalline_scrap.get());
        this.tag(SCRAP).add(ItemRegistry.umbra_scrap.get());
        this.tag(SPECTRAL_ARMOR).add(ItemRegistry.spectral_helmet.get(), ItemRegistry.spectral_chestplate.get(), ItemRegistry.spectral_leggings.get(), ItemRegistry.spectral_boots.get());
        this.tag(TEA).add(ItemRegistry.bright_bulb_tea.get(), ItemRegistry.lavender_tea.get(), ItemRegistry.petunia_tea.get(), ItemRegistry.silkberry_tea.get());
        this.tag(CURIOS_NECKLACE).add(
                ItemRegistry.keepers_amulet.get(),
                ItemRegistry.sapphire_amulet.get(),
                ItemRegistry.ruby_amulet.get(),
                ItemRegistry.emerald_amulet.get(),
                ItemRegistry.amulet_of_chroma.get());
//? if <1.21 {
        this.tag(Tags.Items.ARMORS_BOOTS).add(ItemRegistry.cerulean_boots.get(), ItemRegistry.spectral_boots.get(), ItemRegistry.aurorian_steel_boots.get(), ItemRegistry.slime_boots.get());
        this.tag(Tags.Items.ARMORS_CHESTPLATES).add(ItemRegistry.cerulean_chestplate.get(), ItemRegistry.spectral_chestplate.get(), ItemRegistry.umbra_chestplate.get(), ItemRegistry.aurorian_steel_chestplate.get(), ItemRegistry.spiked_chestplate.get());
        this.tag(Tags.Items.ARMORS_HELMETS).add(ItemRegistry.cerulean_helmet.get(), ItemRegistry.spectral_helmet.get(), ItemRegistry.spectral_helmet.get());
        this.tag(Tags.Items.ARMORS_LEGGINGS).add(ItemRegistry.cerulean_leggings.get(), ItemRegistry.spectral_leggings.get(), ItemRegistry.aurorian_steel_leggings.get());
//?}
        this.tag(Tags.Items.CHESTS).add(BlockRegistry.silentwood_chest.get().asItem());
        this.tag(Tags.Items.CHESTS_WOODEN).add(BlockRegistry.silentwood_chest.get().asItem());
        this.tag(Tags.Items.GEMS).add(BlockRegistry.crystal.get().asItem());
        // 父标签统一通过材料子标签引用聚合（三版本结构一致）
        this.tag(Tags.Items.INGOTS).addTags(INGOTS_AURORIAN_STEEL, INGOTS_AURORIANITE, INGOTS_CERULEAN, INGOTS_CRYSTALLINE, INGOTS_MOONSTONE, INGOTS_UMBRA);
        this.tag(Tags.Items.NUGGETS).addTags(NUGGETS_AURORIAN_STEEL, NUGGETS_CERULEAN, NUGGETS_MOONSTONE);
        this.tag(Tags.Items.NUGGETS).add(ItemRegistry.aurorian_coal_nugget.get());
//? if 1.20.1 {
        this.tag(Tags.Items.ORES).addTags(ORES_CERULEAN, ORES_MOONSTONE);
        this.tag(Tags.Items.ORES).add(BlockRegistry.geode.get().asItem(), BlockRegistry.aurorian_coal_ore.get().asItem());
//?} else {
        this.tag(Tags.Items.ORES).add(BlockRegistry.geode.get().asItem(), BlockRegistry.aurorian_coal_ore.get().asItem());
        this.tag(Tags.Items.ORES).addTags(CERULEAN_ORE, MOONSTONE_ORE);
        this.tag(Tags.Items.ORES).addTags(ORES_CERULEAN, ORES_MOONSTONE);
//?}
        this.tag(ORES_CERULEAN).add(BlockRegistry.cerulean_ore.get().asItem(), BlockRegistry.deepslate_cerulean_ore.get().asItem());
        this.tag(ORES_MOONSTONE).add(BlockRegistry.moonstone_ore.get().asItem(), BlockRegistry.deepslate_moonstone_ore.get().asItem());
        this.tag(Tags.Items.ORES_COAL).add(BlockRegistry.aurorian_coal_ore.get().asItem());
//? if 1.19.2 {
        this.tag(Tags.Items.ORES_IN_GROUND_STONE).add(
                BlockRegistry.aurorian_coal_ore.get().asItem(),
                BlockRegistry.cerulean_ore.get().asItem(),
                BlockRegistry.moonstone_ore.get().asItem(),
                BlockRegistry.geode.get().asItem());
//?} else if 1.20.1 {
        this.tag(Tags.Items.ORES_IN_GROUND_STONE).add(BlockRegistry.aurorian_coal_ore.get().asItem(), BlockRegistry.cerulean_ore.get().asItem(), BlockRegistry.moonstone_ore.get().asItem(), BlockRegistry.geode.get().asItem());
//?} else {
        this.tag(Tags.Items.ORES_IN_GROUND_STONE).add(BlockRegistry.aurorian_coal_ore.get().asItem(), BlockRegistry.cerulean_ore.get().asItem(), BlockRegistry.geode.get().asItem(), BlockRegistry.moonstone_ore.get().asItem());
//?}
        this.tag(Tags.Items.ORES_IN_GROUND_DEEPSLATE).add(BlockRegistry.deepslate_cerulean_ore.get().asItem(), BlockRegistry.deepslate_moonstone_ore.get().asItem());
        // mod 自定义材料子 tag（替代手写 JSON，三版本共用）
        this.tag(INGOTS_AURORIAN_STEEL).add(ItemRegistry.aurorian_steel_ingot.get());
        this.tag(INGOTS_AURORIANITE).add(ItemRegistry.aurorianite_ingot.get());
        this.tag(INGOTS_CERULEAN).add(ItemRegistry.cerulean_ingot.get());
        this.tag(INGOTS_CRYSTALLINE).add(ItemRegistry.crystalline_ingot.get());
        this.tag(INGOTS_MOONSTONE).add(ItemRegistry.moonstone_ingot.get());
        this.tag(INGOTS_UMBRA).add(ItemRegistry.umbra_ingot.get());
        this.tag(NUGGETS_AURORIAN_STEEL).add(ItemRegistry.aurorian_steel_nugget.get());
        this.tag(NUGGETS_CERULEAN).add(ItemRegistry.cerulean_nugget.get());
        this.tag(NUGGETS_MOONSTONE).add(ItemRegistry.moonstone_nugget.get());
        this.tag(STORAGE_BLOCKS_AURORIAN_STEEL).add(BlockRegistry.aurorian_steel_block.get().asItem());
        this.tag(STORAGE_BLOCKS_CERULEAN).add(BlockRegistry.cerulean_block.get().asItem());
        this.tag(STORAGE_BLOCKS_MOONSTONE).add(BlockRegistry.moonstone_block.get().asItem());
        this.tag(Tags.Items.STORAGE_BLOCKS).addTags(STORAGE_BLOCKS_AURORIAN_STEEL, STORAGE_BLOCKS_CERULEAN, STORAGE_BLOCKS_MOONSTONE);
        this.tag(Tags.Items.STORAGE_BLOCKS).addTag(Tags.Items.STORAGE_BLOCKS_COAL);
        this.tag(Tags.Items.STORAGE_BLOCKS_COAL).add(BlockRegistry.aurorian_coal_block.get().asItem());
//? if <1.21 {
        this.tag(Tags.Items.GLASS).add(BlockRegistry.aurorian_glass.get().asItem(), BlockRegistry.moon_glass.get().asItem());
//?}
        this.tag(Tags.Items.GLASS_PANES).add(BlockRegistry.aurorian_glass_pane.get().asItem(), BlockRegistry.moon_glass_pane.get().asItem());
        this.tag(Tags.Items.RODS_WOODEN).add(ItemRegistry.silentwood_stick.get());
        this.tag(SLIME_BALLS).add(ItemRegistry.aurorian_slime_ball.get());
//? if <1.21 {
        this.tag(Tags.Items.SHEARS).add(ItemRegistry.aurorian_stone_sickle.get());
        this.tag(Tags.Items.SHEARS).add(ItemRegistry.moonstone_sickle.get());
        this.tag(Tags.Items.SHEARS).add(ItemRegistry.silentwood_sickle.get());
        this.tag(Tags.Items.STRING).add(ItemRegistry.plant_fiber.get());
        this.tag(Tags.Items.TOOLS_BOWS).add(ItemRegistry.silentwood_bow.get());
//?}
//? if >=1.20.1 {
        this.tag(ItemTags.AXES).add(ItemRegistry.aurorian_steel_axe.get());
        this.tag(ItemTags.AXES).add(ItemRegistry.aurorian_stone_axe.get());
        this.tag(ItemTags.AXES).add(ItemRegistry.aurorianite_axe.get());
        this.tag(ItemTags.AXES).add(ItemRegistry.moonstone_axe.get());
        this.tag(ItemTags.AXES).add(ItemRegistry.silentwood_axe.get());
        this.tag(ItemTags.HOES).add(ItemRegistry.aurorian_steel_hoe.get());
        this.tag(ItemTags.HOES).add(ItemRegistry.aurorian_stone_hoe.get());
        this.tag(ItemTags.HOES).add(ItemRegistry.moonstone_hoe.get());
        this.tag(ItemTags.HOES).add(ItemRegistry.silentwood_hoe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.aurorian_steel_pickaxe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.aurorian_stone_pickaxe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.aurorianite_pickaxe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.crystalline_pickaxe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.moonstone_pickaxe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.silentwood_pickaxe.get());
        this.tag(ItemTags.PICKAXES).add(ItemRegistry.umbra_pickaxe.get());
        this.tag(ItemTags.SHOVELS).add(ItemRegistry.aurorian_steel_shovel.get());
        this.tag(ItemTags.SHOVELS).add(ItemRegistry.aurorian_stone_shovel.get());
        this.tag(ItemTags.SHOVELS).add(ItemRegistry.moonstone_shovel.get());
        this.tag(ItemTags.SHOVELS).add(ItemRegistry.silentwood_shovel.get());
        this.tag(ItemTags.SHOVELS).add(ItemRegistry.aurorianite_shovel.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.aurorian_steel_sword.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.aurorian_stone_sword.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.aurorianite_sword.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.crystalline_sword.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.moonstone_sword.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.silentwood_sword.get());
        this.tag(ItemTags.SWORDS).add(ItemRegistry.umbra_greatsword.get());
//?}
    }

    private void addRepairableTags() {
//? if <1.21 {
        this.tag(ABSORPTION_ORB_REPAIRABLE).addTags(Tags.Items.TOOLS, Tags.Items.ARMORS, Tags.Items.SHEARS);
        this.tag(CRYSTALLINE_SHIELD_REPAIRABLE).addTags(Tags.Items.TOOLS, Tags.Items.ARMORS, Tags.Items.SHEARS);
//?} else {
        this.tag(ABSORPTION_ORB_REPAIRABLE).addTags(Tags.Items.TOOLS, Tags.Items.ARMORS, Tags.Items.TOOLS_SHEAR);
        this.tag(CRYSTALLINE_SHIELD_REPAIRABLE).addTags(Tags.Items.TOOLS, Tags.Items.ARMORS, Tags.Items.TOOLS_SHEAR);
//?}
    }

    /**
     * 1.19.2 与 1.21.1 共用的 tag（1.20.1 由方块 tag 复制或使用 forge 子 tag）。
     */
    private void addCrossVersionItemTags() {
        this.tag(ItemTags.LEAVES).add(
                BlockRegistry.silentwood_leaves.get().asItem(),
                BlockRegistry.weeping_willow_leaves.get().asItem());
        this.tag(Tags.Items.GLASS_PANES_COLORLESS).add(BlockRegistry.aurorian_glass_pane.get().asItem(), BlockRegistry.moon_glass_pane.get().asItem());
        this.tag(Tags.Items.SEEDS).add(ItemRegistry.lavender_seeds.get(), ItemRegistry.silkberry_seeds.get());
        // 与 1.20.1 的 copyBlockTags 对齐（1.20.1 由方块 tag 复制，1.19.2/1.21.1 在此显式列出）
        this.tag(ItemTags.WALLS).add(
                BlockRegistry.aurorian_cobblestone_wall.get().asItem(),
                BlockRegistry.aurorian_deepslate_wall.get().asItem());
        this.tag(ItemTags.FLOWERS).add(
                BlockRegistry.bright_bulb.get().asItem(),
                BlockRegistry.petunia.get().asItem(),
                BlockRegistry.lavender_block.get().asItem(),
                BlockRegistry.silkberry_block.get().asItem());
        this.tag(ItemTags.SMALL_FLOWERS).add(
                BlockRegistry.bright_bulb.get().asItem(),
                BlockRegistry.lavender_block.get().asItem(),
                BlockRegistry.petunia.get().asItem(),
                BlockRegistry.silkberry_block.get().asItem());
        this.tag(ItemTags.SLABS).add(
                BlockRegistry.aurorian_cobblestone_slab.get().asItem(),
                BlockRegistry.aurorian_deepslate_slab.get().asItem(),
                BlockRegistry.silentwood_slab.get().asItem());
        this.tag(ItemTags.STAIRS).add(
                BlockRegistry.aurorian_cobblestone_stairs.get().asItem(),
                BlockRegistry.aurorian_deepslate_stairs.get().asItem(),
                BlockRegistry.aurorian_stone_brick_stairs.get().asItem(),
                BlockRegistry.aurorian_stone_stairs.get().asItem(),
                BlockRegistry.peridotite_smooth_stairs.get().asItem(),
                BlockRegistry.runestone_stairs.get().asItem(),
                BlockRegistry.darkstone_stairs.get().asItem(),
                BlockRegistry.moon_temple_stairs.get().asItem(),
                BlockRegistry.umbra_stone_roof_stairs.get().asItem(),
                BlockRegistry.silentwood_stairs.get().asItem(),
                BlockRegistry.weeping_willow_stairs.get().asItem());
    }

//? if 1.19.2 {
    /**
     * 仅 1.19.2 存在或成员不同的 tag。
     */
    private void addLegacyOnlyItemTags() {
        // 矿石产出地层（物品端）
        this.tag(Tags.Items.ORE_BEARING_GROUND_STONE).add(BlockRegistry.aurorian_stone.get().asItem());
        this.tag(Tags.Items.ORE_BEARING_GROUND_DEEPSLATE).add(BlockRegistry.aurorian_deepslate.get().asItem());
        this.tag(Tags.Items.STORAGE_BLOCKS_IRON).add(BlockRegistry.aurorian_steel_block.get().asItem());
        // 石/圆石/沙/玻璃
        this.tag(Tags.Items.STONE).add(BlockRegistry.aurorian_stone.get().asItem(), BlockRegistry.peridotite.get().asItem());
        this.tag(Tags.Items.COBBLESTONE).add(BlockRegistry.aurorian_cobblestone.get().asItem());
        this.tag(Tags.Items.COBBLESTONE_NORMAL).add(BlockRegistry.aurorian_cobblestone.get().asItem());
        this.tag(Tags.Items.COBBLESTONE_DEEPSLATE).add(BlockRegistry.aurorian_deepslate.get().asItem());
        this.tag(Tags.Items.SAND).add(BlockRegistry.moon_sand.get().asItem());
        this.tag(Tags.Items.GLASS_COLORLESS).add(BlockRegistry.aurorian_glass.get().asItem(), BlockRegistry.moon_glass.get().asItem());
        // 原版 SAPLINGS 物品端（仅两种树苗，与三版本 block saplings 及 1.20.1/1.21.1 对齐）
        this.tag(ItemTags.SAPLINGS).add(
                BlockRegistry.silentwood_sapling.get().asItem(),
                BlockRegistry.weeping_willow_sapling.get().asItem());
        // 木制品物品 tag（与方块 tag 及 1.20.1/1.21.1 对齐）
        this.tag(ItemTags.PLANKS).add(BlockRegistry.silentwood_planks.get().asItem(), BlockRegistry.weeping_willow_planks.get().asItem());
        this.tag(ItemTags.LOGS_THAT_BURN).add(BlockRegistry.silentwood_log.get().asItem(), BlockRegistry.weeping_willow_log.get().asItem());
        this.tag(ItemTags.LOGS).addTag(ItemTags.LOGS_THAT_BURN);
        this.tag(ItemTags.WOODEN_SLABS).add(BlockRegistry.silentwood_slab.get().asItem());
        this.tag(ItemTags.WOODEN_STAIRS).add(BlockRegistry.silentwood_stairs.get().asItem(), BlockRegistry.weeping_willow_stairs.get().asItem());
        this.tag(ItemTags.WOODEN_FENCES).add(BlockRegistry.silentwood_fence.get().asItem());
        this.tag(ItemTags.FENCES).add(BlockRegistry.silentwood_fence.get().asItem());
        // 木棍总称
        this.tag(Tags.Items.RODS).add(ItemRegistry.silentwood_stick.get());
        this.tag(Tags.Items.TOOLS_AXES).add(ItemRegistry.aurorian_steel_axe.get());
        this.tag(Tags.Items.TOOLS_AXES).add(ItemRegistry.aurorian_stone_axe.get());
        this.tag(Tags.Items.TOOLS_AXES).add(ItemRegistry.aurorianite_axe.get());
        this.tag(Tags.Items.TOOLS_AXES).add(ItemRegistry.moonstone_axe.get());
        this.tag(Tags.Items.TOOLS_AXES).add(ItemRegistry.silentwood_axe.get());
        this.tag(Tags.Items.TOOLS_HOES).add(ItemRegistry.aurorian_steel_hoe.get());
        this.tag(Tags.Items.TOOLS_HOES).add(ItemRegistry.aurorian_stone_hoe.get());
        this.tag(Tags.Items.TOOLS_HOES).add(ItemRegistry.moonstone_hoe.get());
        this.tag(Tags.Items.TOOLS_HOES).add(ItemRegistry.silentwood_hoe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.aurorian_steel_pickaxe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.aurorian_stone_pickaxe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.aurorianite_pickaxe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.crystalline_pickaxe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.moonstone_pickaxe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.silentwood_pickaxe.get());
        this.tag(Tags.Items.TOOLS_PICKAXES).add(ItemRegistry.umbra_pickaxe.get());
        this.tag(Tags.Items.TOOLS_SHOVELS).add(ItemRegistry.aurorian_steel_shovel.get());
        this.tag(Tags.Items.TOOLS_SHOVELS).add(ItemRegistry.aurorian_stone_shovel.get());
        this.tag(Tags.Items.TOOLS_SHOVELS).add(ItemRegistry.moonstone_shovel.get());
        this.tag(Tags.Items.TOOLS_SHOVELS).add(ItemRegistry.silentwood_shovel.get());
        this.tag(Tags.Items.TOOLS_SHOVELS).add(ItemRegistry.aurorianite_shovel.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.aurorian_steel_sword.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.aurorian_stone_sword.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.aurorianite_sword.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.crystalline_sword.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.moonstone_sword.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.silentwood_sword.get());
        this.tag(Tags.Items.TOOLS_SWORDS).add(ItemRegistry.umbra_greatsword.get());
    }
//?}

//? if 1.20.1 {
    /**
     * 仅 1.20.1 存在或成员不同的 tag。
     */
    private void addForge120OnlyItemTags() {
        // 煤（forge:coal，便于合成袋/燃料配方识别）
        this.tag(COAL).add(ItemRegistry.aurorian_coal.get());
        // 种子（forge:seeds/<crop>，便于动物繁殖/合成识别）
        this.tag(SEEDS_LAVENDER).add(ItemRegistry.lavender_seeds.get());
        this.tag(SEEDS_SILKBERRY).add(ItemRegistry.silkberry_seeds.get());
        // 作物（forge:crops/<crop>）
        this.tag(CROPS_LAVENDER).add(ItemRegistry.lavender.get());
        this.tag(CROPS_SILKBERRY).add(ItemRegistry.silkberry.get());
    }
//?}

//? if >=1.21 {
    /**
     * 仅 1.21.1 存在或成员不同的 tag。
     */
    private void addModernOnlyItemTags() {
        this.tag(net.minecraft.tags.ItemTags.FOOT_ARMOR).add(ItemRegistry.cerulean_boots.get(), ItemRegistry.spectral_boots.get(), ItemRegistry.aurorian_steel_boots.get(), ItemRegistry.slime_boots.get());
        this.tag(net.minecraft.tags.ItemTags.CHEST_ARMOR).add(ItemRegistry.cerulean_chestplate.get(), ItemRegistry.spectral_chestplate.get(), ItemRegistry.umbra_chestplate.get(), ItemRegistry.aurorian_steel_chestplate.get(), ItemRegistry.spiked_chestplate.get());
        this.tag(net.minecraft.tags.ItemTags.HEAD_ARMOR).add(ItemRegistry.cerulean_helmet.get(), ItemRegistry.spectral_helmet.get(), ItemRegistry.spectral_helmet.get());
        this.tag(net.minecraft.tags.ItemTags.LEG_ARMOR).add(ItemRegistry.cerulean_leggings.get(), ItemRegistry.spectral_leggings.get(), ItemRegistry.aurorian_steel_leggings.get());
        this.tag(Tags.Items.TOOLS_SHEAR).add(ItemRegistry.aurorian_stone_sickle.get());
        this.tag(Tags.Items.TOOLS_SHEAR).add(ItemRegistry.moonstone_sickle.get());
        this.tag(Tags.Items.TOOLS_SHEAR).add(ItemRegistry.silentwood_sickle.get());
        this.tag(Tags.Items.STRINGS).add(ItemRegistry.plant_fiber.get());
        this.tag(Tags.Items.TOOLS_BOW).add(ItemRegistry.silentwood_bow.get());
        // --- Wood family item tags (mirror block tags for crafting compat) ---
        this.tag(ItemTags.PLANKS).add(BlockRegistry.silentwood_planks.get().asItem(), BlockRegistry.weeping_willow_planks.get().asItem());
        this.tag(ItemTags.LOGS_THAT_BURN).add(BlockRegistry.silentwood_log.get().asItem(), BlockRegistry.weeping_willow_log.get().asItem());
        this.tag(ItemTags.SAPLINGS).add(BlockRegistry.silentwood_sapling.get().asItem(), BlockRegistry.weeping_willow_sapling.get().asItem());
        this.tag(ItemTags.WOODEN_SLABS).add(BlockRegistry.silentwood_slab.get().asItem());
        this.tag(ItemTags.WOODEN_STAIRS).add(BlockRegistry.silentwood_stairs.get().asItem(), BlockRegistry.weeping_willow_stairs.get().asItem());
        this.tag(ItemTags.WOODEN_FENCES).add(BlockRegistry.silentwood_fence.get().asItem());
        this.tag(ItemTags.FENCES).add(BlockRegistry.silentwood_fence.get().asItem());
        // --- Stone / sand / dirt block items ---
        this.tag(Tags.Items.STONES).add(BlockRegistry.aurorian_stone.get().asItem(), BlockRegistry.aurorian_deepslate.get().asItem(), BlockRegistry.aurorian_stone_brick.get().asItem(), BlockRegistry.peridotite.get().asItem(), BlockRegistry.peridotite_smooth.get().asItem(), BlockRegistry.umbra_stone.get().asItem(), BlockRegistry.umbra_stone_cracked.get().asItem());
        this.tag(Tags.Items.COBBLESTONES).add(BlockRegistry.aurorian_cobblestone.get().asItem());
        this.tag(Tags.Items.COBBLESTONES_NORMAL).add(BlockRegistry.aurorian_cobblestone.get().asItem());
        this.tag(Tags.Items.SANDS).add(BlockRegistry.moon_sand.get().asItem());
        this.tag(Tags.Items.SANDS_COLORLESS).add(BlockRegistry.moon_sand.get().asItem());
        this.tag(ItemTags.SAND).add(BlockRegistry.moon_sand.get().asItem());
        this.tag(ItemTags.DIRT).add(BlockRegistry.aurorian_dirt.get().asItem(), BlockRegistry.aurorian_grass.get().asItem(), BlockRegistry.aurorian_grass_light.get().asItem());
        // --- Glass block items ---
        this.tag(Tags.Items.GLASS_BLOCKS).add(BlockRegistry.aurorian_glass.get().asItem(), BlockRegistry.moon_glass.get().asItem());
        this.tag(Tags.Items.GLASS_BLOCKS_COLORLESS).add(BlockRegistry.aurorian_glass.get().asItem(), BlockRegistry.moon_glass.get().asItem());
        // --- Ore item categorisation ---
        this.tag(ItemTags.COAL_ORES).add(BlockRegistry.aurorian_coal_ore.get().asItem());
        this.tag(Tags.Items.ORE_RATES_SINGULAR).add(BlockRegistry.aurorian_coal_ore.get().asItem(), BlockRegistry.cerulean_ore.get().asItem(), BlockRegistry.deepslate_cerulean_ore.get().asItem(), BlockRegistry.deepslate_moonstone_ore.get().asItem(), BlockRegistry.geode.get().asItem(), BlockRegistry.moonstone_ore.get().asItem());
        // --- Crops / seeds / mushrooms ---
        this.tag(Tags.Items.CROPS).add(ItemRegistry.lavender.get(), ItemRegistry.silkberry.get());
        this.tag(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(ItemRegistry.lavender_seeds.get(), ItemRegistry.silkberry_seeds.get());
        this.tag(Tags.Items.MUSHROOMS).add(BlockRegistry.mushroom.get().asItem(), BlockRegistry.mushroom_stem.get().asItem(), BlockRegistry.mushroom_crystal.get().asItem(), BlockRegistry.mushroom_small.get().asItem());
        // --- Foods ---
        this.tag(Tags.Items.FOODS).add(ItemRegistry.lavender_bread.get(), ItemRegistry.silkberry.get(), ItemRegistry.silkberry_jam.get(), ItemRegistry.silkberry_jam_sandwich.get(), ItemRegistry.strange_meat.get(), ItemRegistry.aurorian_pork.get(), ItemRegistry.aurorian_bacon.get(), ItemRegistry.cooked_aurorian_pork.get(), ItemRegistry.aurorian_slime_ball.get(), ItemRegistry.silkshroom_stew.get(), ItemRegistry.soulless_flesh.get(), ItemRegistry.bright_bulb_tea.get(), ItemRegistry.lavender_tea.get(), ItemRegistry.petunia_tea.get(), ItemRegistry.silkberry_tea.get());
        this.tag(Tags.Items.FOODS_BERRY).add(ItemRegistry.silkberry.get());
        // --- Tool subclass tags (c:tools is already covered via #minecraft:swords/axes/... but these lists are hand-written) ---
        this.tag(Tags.Items.MELEE_WEAPON_TOOLS).add(ItemRegistry.aurorian_steel_sword.get(), ItemRegistry.aurorian_stone_sword.get(), ItemRegistry.aurorianite_sword.get(), ItemRegistry.crystalline_sword.get(), ItemRegistry.moonstone_sword.get(), ItemRegistry.silentwood_sword.get(), ItemRegistry.umbra_greatsword.get(), ItemRegistry.queens_chipper.get());
        this.tag(Tags.Items.MELEE_WEAPON_TOOLS).add(ItemRegistry.aurorian_steel_axe.get(), ItemRegistry.aurorian_stone_axe.get(), ItemRegistry.aurorianite_axe.get(), ItemRegistry.moonstone_axe.get(), ItemRegistry.silentwood_axe.get());
        this.tag(Tags.Items.MINING_TOOL_TOOLS).add(ItemRegistry.aurorian_steel_pickaxe.get(), ItemRegistry.aurorian_stone_pickaxe.get(), ItemRegistry.aurorianite_pickaxe.get(), ItemRegistry.crystalline_pickaxe.get(), ItemRegistry.moonstone_pickaxe.get(), ItemRegistry.silentwood_pickaxe.get(), ItemRegistry.umbra_pickaxe.get());
        this.tag(Tags.Items.MINING_TOOL_TOOLS).add(ItemRegistry.aurorian_steel_shovel.get(), ItemRegistry.aurorian_stone_shovel.get(), ItemRegistry.moonstone_shovel.get(), ItemRegistry.silentwood_shovel.get(), ItemRegistry.aurorianite_shovel.get());
        this.tag(Tags.Items.MINING_TOOL_TOOLS).add(ItemRegistry.aurorian_steel_hoe.get(), ItemRegistry.aurorian_stone_hoe.get(), ItemRegistry.moonstone_hoe.get(), ItemRegistry.silentwood_hoe.get());
        this.tag(Tags.Items.MINING_TOOL_TOOLS).add(ItemRegistry.aurorian_steel_axe.get(), ItemRegistry.aurorian_stone_axe.get(), ItemRegistry.aurorianite_axe.get(), ItemRegistry.moonstone_axe.get(), ItemRegistry.silentwood_axe.get());
        this.tag(Tags.Items.RANGED_WEAPON_TOOLS).add(ItemRegistry.silentwood_bow.get(), ItemRegistry.keepers_bow.get());
    }
//?}
}
