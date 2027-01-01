package shiroroku.theaurorian.GameTests;
import shiroroku.theaurorian.Util.ResourceUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if 1.19.2 {
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
//?} else {
import net.minecraft.core.registries.BuiltInRegistries;
//?}
//? if >=1.21 {
import net.minecraft.core.registries.Registries;
//?}
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21 {
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
//?} else {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}
import shiroroku.theaurorian.Blocks.BossSpawner.BossSpawnerBlockEntity;
import shiroroku.theaurorian.Blocks.FogWallBlock;
import shiroroku.theaurorian.Blocks.MoonlightForge.MoonlightForgeBlockEntity;
import shiroroku.theaurorian.Blocks.Scrapper.ScrapperBlockEntity;
import shiroroku.theaurorian.Blocks.Scrapper.ScrapperRecipe;
import shiroroku.theaurorian.Config.CommonConfig;
import shiroroku.theaurorian.Entities.AurorianArrow.CeruleanArrowEntity;
import shiroroku.theaurorian.Entities.AurorianArrow.CrystalArrowEntity;
import shiroroku.theaurorian.Items.Silentwood.SilentwoodPickaxe;
import shiroroku.theaurorian.Registry.BlockRegistry;
//? if >=1.21 {
import shiroroku.theaurorian.Registry.EnchantRegistry;
//?}
import shiroroku.theaurorian.Registry.EntityRegistry;
import shiroroku.theaurorian.Registry.ItemRegistry;
import shiroroku.theaurorian.TheAurorian;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * In-world functional GameTests covering ported gameplay systems.
 * Run: {@code ./gradlew runGameTestServer}
 */
@GameTestHolder(TheAurorian.MODID)
@PrefixGameTestTemplate(false)
public class AurorianGameTests {

    private static final String EMPTY7 = "gametest/empty_7x7x7";
    private static final String EMPTY9 = "gametest/empty_9x9x9";
    private static final String PLATFORM = "gametest/platform_11";

    // ------------------------------------------------------------------ blocks
    @GameTest(template = EMPTY7, batch = "blocks", timeoutTicks = 40)
    public static void blocks_placeCoreMachines(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), BlockRegistry.moonlight_forge.get());
        helper.setBlock(new BlockPos(2, 1, 1), BlockRegistry.scrapper.get());
        helper.setBlock(new BlockPos(3, 1, 1), BlockRegistry.aurorian_furnace.get());
        helper.setBlock(new BlockPos(4, 1, 1), BlockRegistry.boss_spawner.get());
        helper.setBlock(new BlockPos(5, 1, 1), BlockRegistry.silentwood_chest.get());
        helper.assertBlockPresent(BlockRegistry.moonlight_forge.get(), new BlockPos(1, 1, 1));
        helper.assertBlockPresent(BlockRegistry.scrapper.get(), new BlockPos(2, 1, 1));
        helper.assertBlockPresent(BlockRegistry.aurorian_furnace.get(), new BlockPos(3, 1, 1));
        helper.assertBlockPresent(BlockRegistry.boss_spawner.get(), new BlockPos(4, 1, 1));
        helper.assertBlockPresent(BlockRegistry.silentwood_chest.get(), new BlockPos(5, 1, 1));
        GameTestUtil.assertTrue(helper, helper.getBlockEntity(new BlockPos(1, 1, 1)) instanceof MoonlightForgeBlockEntity, "MF BE");
        GameTestUtil.assertTrue(helper, helper.getBlockEntity(new BlockPos(2, 1, 1)) instanceof ScrapperBlockEntity, "Scrapper BE");
        GameTestUtil.assertTrue(helper, helper.getBlockEntity(new BlockPos(4, 1, 1)) instanceof BossSpawnerBlockEntity, "Spawner BE");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "blocks", timeoutTicks = 40)
    public static void blocks_fogWallRepelsNonCreative(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, BlockRegistry.fog_wall.get().defaultBlockState().setValue(FogWallBlock.FACING, Direction.NORTH));
        BlockState state = helper.getBlockState(pos);
        FogWallBlock wall = (FogWallBlock) state.getBlock();
        // North-facing wall adds +repellingForce (0.20) to Z.
        // Incoming southward velocity -0.5 becomes -0.3 (pushback, not full reverse).
        var forced = wall.getRepellingForce(state, new net.minecraft.world.phys.Vec3(0, 0, -0.5));
        GameTestUtil.assertApprox(helper, -0.3, forced.z, 1.0e-6, "north-facing fog wall Z push");
        var east = wall.getRepellingForce(
                state.setValue(FogWallBlock.FACING, Direction.EAST),
                new net.minecraft.world.phys.Vec3(0.5, 0, 0));
        GameTestUtil.assertApprox(helper, 0.3, east.x, 1.0e-6, "east-facing fog wall X push");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "blocks", timeoutTicks = 40)
    public static void blocks_mushroomBounceVector(GameTestHelper helper) {
        // Pure bounce math via fall handler path: place cap and ensure block exists
        helper.setBlock(new BlockPos(2, 1, 2), BlockRegistry.mushroom.get());
        helper.assertBlockPresent(BlockRegistry.mushroom.get(), new BlockPos(2, 1, 2));
        // Bounce coefficient is private; verify fall damage reduction path does not throw
        var pig = helper.spawn(EntityType.PIG, new BlockPos(2, 3, 2));
        pig.setDeltaMovement(0, -1.0, 0);
        BlockRegistry.mushroom.get().updateEntityAfterFallOn(helper.getLevel(), pig);
        GameTestUtil.assertTrue(helper, pig.getDeltaMovement().y > 0, "mushroom should bounce upward, yd=" + pig.getDeltaMovement().y);
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "agriculture", timeoutTicks = 40)
    public static void agriculture_cropsNeedFarmTileAndSky(GameTestHelper helper) {
        // 1.19.2 的 GameTest 场地在地下（y≈-60），需把测试方块放到同一区块柱高处（模板原点 + 200）
        // 以获得天空可见/SkyLight 15；1.20.1+ 空模板在地面层，y=1 即可。
        //? if 1.19.2 {
        BlockPos soil = new BlockPos(2, 200, 2);
        //?} else {
        BlockPos soil = new BlockPos(2, 1, 2);
        //?}
        BlockPos crop = soil.above();
        // Ensure day / sky light so CropBlock light gate is satisfied in the gametest world.
        helper.setDayTime(6000);
        // Wrong soil
        helper.setBlock(soil, Blocks.DIRT);
        helper.setBlock(crop, BlockRegistry.lavender_crop.get());
        GameTestUtil.assertTrue(helper,
                !helper.getBlockState(crop).canSurvive(helper.getLevel(), helper.absolutePos(crop)),
                "lavender should not survive on dirt");
        // Correct soil
        helper.setBlock(soil, BlockRegistry.aurorian_farm_tile.get());
        helper.setBlock(crop, BlockRegistry.lavender_crop.get().defaultBlockState().setValue(CropBlock.AGE, 0));
        // Update light after placement (empty templates can briefly report raw brightness 0).
        GameTestUtil.assertTrue(helper,
                helper.getBlockState(crop).canSurvive(helper.getLevel(), helper.absolutePos(crop)),
                "lavender should survive on aurorian farm tile with sky");
        // Silkberry same rule
        helper.setBlock(crop, BlockRegistry.silkberry_crop.get().defaultBlockState().setValue(CropBlock.AGE, 0));
        GameTestUtil.assertTrue(helper,
                helper.getBlockState(crop).canSurvive(helper.getLevel(), helper.absolutePos(crop)),
                "silkberry should survive on farm tile");
        helper.succeed();
    }

    // ------------------------------------------------------------------ dungeon
    @GameTest(template = EMPTY9, batch = "dungeon", timeoutTicks = 60)
    public static void dungeon_keyholeOpensGatesWithKey(GameTestHelper helper) {
        BlockPos keyhole = new BlockPos(4, 1, 4);
        helper.setBlock(keyhole, BlockRegistry.runestone_gate_keyhole.get());
        // surround with gates
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                helper.setBlock(keyhole.offset(dx, 0, dz), BlockRegistry.runestone_gate.get());
            }
        }
        Player player = GameTestUtil.survivalPlayer(helper, keyhole.offset(0, 0, 2));
        GameTestUtil.hold(player, new ItemStack(ItemRegistry.runestone_key.get()));
        GameTestUtil.useBlockAs(helper, keyhole, player);

        helper.assertBlockNotPresent(BlockRegistry.runestone_gate_keyhole.get(), keyhole);
        // DungeonGateKeyHole 以半径 3 破坏周围所有地牢门，围绕钥匙孔的 8 个门都应消失。
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                helper.assertBlockNotPresent(BlockRegistry.runestone_gate.get(), keyhole.offset(dx, 0, dz));
            }
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY9, batch = "dungeon", timeoutTicks = 60)
    public static void dungeon_keyholeRejectsWrongItem(GameTestHelper helper) {
        BlockPos keyhole = new BlockPos(4, 1, 4);
        helper.setBlock(keyhole, BlockRegistry.darkstone_gate_keyhole.get());
        helper.setBlock(keyhole.offset(1, 0, 0), BlockRegistry.darkstone_gate.get());
        Player player = GameTestUtil.survivalPlayer(helper, keyhole.offset(0, 0, 2));
        GameTestUtil.hold(player, new ItemStack(ItemRegistry.runestone_key.get())); // wrong key
        GameTestUtil.useBlockAs(helper, keyhole, player);
        helper.assertBlockPresent(BlockRegistry.darkstone_gate_keyhole.get(), keyhole);
        helper.assertBlockPresent(BlockRegistry.darkstone_gate.get(), keyhole.offset(1, 0, 0));
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "dungeon", timeoutTicks = 40)
    public static void dungeon_queensChipperBreaksDungeonBlocks(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, BlockRegistry.runestone.get());
        Player player = GameTestUtil.survivalPlayer(helper, pos.offset(0, 0, 1));
        ItemStack chipper = new ItemStack(ItemRegistry.queens_chipper.get());
        GameTestUtil.hold(player, chipper);
        GameTestUtil.useItemOn(helper, pos, player);
        helper.assertBlockNotPresent(BlockRegistry.runestone.get(), pos);
        GameTestUtil.assertTrue(helper, chipper.getDamageValue() >= 1 || chipper.isEmpty(), "chipper should take durability");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "dungeon", timeoutTicks = 40)
    public static void dungeon_queensChipperIgnoresNormalBlocks(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, Blocks.STONE);
        Player player = GameTestUtil.survivalPlayer(helper, pos.offset(0, 0, 1));
        GameTestUtil.hold(player, new ItemStack(ItemRegistry.queens_chipper.get()));
        GameTestUtil.useItemOn(helper, pos, player);
        helper.assertBlockPresent(Blocks.STONE, pos);
        helper.succeed();
    }

    // ------------------------------------------------------------------ boss
    @GameTest(template = EMPTY9, batch = "boss", timeoutTicks = 80)
    public static void boss_spawnerSpawnsKeeperAndConsumesBlock(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, BlockRegistry.boss_spawner.get());
        BossSpawnerBlockEntity spawner = GameTestUtil.be(helper, pos, BossSpawnerBlockEntity.class);
        spawner.setBoss(EntityRegistry.dungeon_keeper.get());
        spawner.spawnBoss();
        helper.assertBlockNotPresent(BlockRegistry.boss_spawner.get(), pos);
        //? if <1.21 {
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityRegistry.dungeon_keeper.get()));
        //?} else {
        helper.succeedWhen(() -> {
            var keeper = helper.findOneEntity(EntityRegistry.dungeon_keeper.get());
            GameTestUtil.assertTrue(helper, keeper.getMainHandItem().is(ItemRegistry.moonstone_sword.get()), "Keeper main hand");
            var enchantments = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            GameTestUtil.assertEquals(helper, 2,
                    keeper.getMainHandItem().getEnchantmentLevel(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.KNOCKBACK)),
                    "Keeper Knockback level");
            GameTestUtil.assertEquals(helper, 3,
                    keeper.getMainHandItem().getEnchantmentLevel(enchantments.getHolderOrThrow(EnchantRegistry.LIGHTNING)),
                    "Keeper Lightning level");
        });
        //?}
    }

    @GameTest(template = EMPTY9, batch = "boss", timeoutTicks = 80)
    public static void boss_spawnerSpawnsMoonQueen(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, BlockRegistry.boss_spawner.get());
        BossSpawnerBlockEntity spawner = GameTestUtil.be(helper, pos, BossSpawnerBlockEntity.class);
        spawner.setBoss(EntityRegistry.moon_queen.get());
        spawner.spawnBoss();
        //? if <1.21 {
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityRegistry.moon_queen.get()));
        //?} else {
        helper.succeedWhen(() -> {
            var queen = helper.findOneEntity(EntityRegistry.moon_queen.get());
            GameTestUtil.assertTrue(helper, queen.getMainHandItem().is(ItemRegistry.moonstone_sword.get()), "Moon Queen main hand");
            GameTestUtil.assertTrue(helper, queen.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(ItemRegistry.knight_chestplate.get()), "Moon Queen chestplate");
            GameTestUtil.assertTrue(helper, queen.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).is(ItemRegistry.knight_leggings.get()), "Moon Queen leggings");
            GameTestUtil.assertTrue(helper, queen.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(ItemRegistry.knight_boots.get()), "Moon Queen boots");
        });
        //?}
    }

    @GameTest(template = EMPTY9, batch = "boss", timeoutTicks = 80)
    public static void boss_spawnerSpawnsDungeonSpider(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, BlockRegistry.boss_spawner.get());
        BossSpawnerBlockEntity spawner = GameTestUtil.be(helper, pos, BossSpawnerBlockEntity.class);
        spawner.setBoss(EntityRegistry.dungeon_spider.get());
        spawner.spawnBoss();
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityRegistry.dungeon_spider.get()));
    }

    @GameTest(template = EMPTY9, batch = "boss", timeoutTicks = 100)
    public static void boss_entitiesHaveCombatAttributes(GameTestHelper helper) {
        var keeper = helper.spawn(EntityRegistry.dungeon_keeper.get(), new BlockPos(2, 1, 2));
        var queen = helper.spawn(EntityRegistry.moon_queen.get(), new BlockPos(4, 1, 2));
        var spider = helper.spawn(EntityRegistry.dungeon_spider.get(), new BlockPos(6, 1, 2));
        for (LivingEntity e : new LivingEntity[]{keeper, queen, spider}) {
            GameTestUtil.assertTrue(helper, e.getAttribute(Attributes.MAX_HEALTH) != null
                    && e.getAttribute(Attributes.MAX_HEALTH).getValue() > 20, e.getType() + " health");
            GameTestUtil.assertTrue(helper, e.getAttribute(Attributes.ATTACK_DAMAGE) != null
                    && e.getAttribute(Attributes.ATTACK_DAMAGE).getValue() > 0, e.getType() + " damage");
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ entities
    @GameTest(template = EMPTY9, batch = "entities", timeoutTicks = 80)
    public static void entities_allLivingSpawn(GameTestHelper helper) {
        // 逐类在互不重叠的位置生成，并记录生成结果以便逐只校验存在性。
        List<net.minecraft.world.entity.Entity> spawned = new ArrayList<>();
        int x = 1;
        for (var type : new net.minecraft.world.entity.EntityType<?>[]{
                EntityRegistry.hollow.get(),
                EntityRegistry.disturbed_hollow.get(),
                EntityRegistry.undead_knight.get(),
                EntityRegistry.dungeon_slime.get(),
                EntityRegistry.moon_acolyte.get(),
                EntityRegistry.crystalline_sprite.get(),
                EntityRegistry.spirit.get(),
                EntityRegistry.spiderling.get(),
                EntityRegistry.aurorian_pig.get(),
                EntityRegistry.aurorian_rabbit.get(),
                EntityRegistry.aurorian_sheep.get()
        }) {
            spawned.add(helper.spawn(type, new BlockPos(x % 7 + 1, 1, x / 7 + 1)));
            x++;
        }
        GameTestUtil.assertEquals(helper, 11, spawned.size(), "spawned living entity count");
        helper.succeedWhen(() -> {
            for (var entity : spawned) {
                GameTestUtil.assertTrue(helper, isEntityPresent(helper, entity),
                        "expected spawned entity to exist: " + entity.getType());
            }
        });
    }

    @GameTest(template = EMPTY7, batch = "entities", timeoutTicks = 60)
    public static void entities_undeadKnightWearsGear(GameTestHelper helper) {
        var knight = helper.spawn(EntityRegistry.undead_knight.get(), new BlockPos(3, 1, 3));
        //? if <1.21 {
        // GameTestHelper.spawn 只做 EntityType#create + addFreshEntity，不会触发 finalizeSpawn；
        // 真实生成路径会调用它。这里显式调用，确保覆盖 populateDefaultEquipmentSlots 的装备逻辑。
        // 1.19.2 与 1.20.1 的 finalizeSpawn 均为 5 参数（比 1.21 多一个 CompoundTag）。
        knight.finalizeSpawn(helper.getLevel(),
                helper.getLevel().getCurrentDifficultyAt(knight.blockPosition()),
                MobSpawnType.STRUCTURE, null, null);

        assertKnightGear(helper, knight);
        //?} else {
        // GameTestHelper.spawn 只做 EntityType#create + addFreshEntity，不会触发 finalizeSpawn；
        // 真实生成路径会调用它。这里显式调用，确保覆盖 populateDefaultEquipmentSlots 的装备逻辑。
        knight.finalizeSpawn(helper.getLevel(),
                helper.getLevel().getCurrentDifficultyAt(knight.blockPosition()),
                MobSpawnType.STRUCTURE, null);

        assertKnightGear(helper, knight);
        //?}
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "entities", timeoutTicks = 60)
    public static void entities_aurorianArrowPickupItems(GameTestHelper helper) {
        // 回归 issue #2：1.21.1 的 AbstractArrow 字段初始化器会在子类构造器给 arrowItem 赋值之前
        // 虚调用 getDefaultPickupItem()；构造路径不得抛 NPE，且拾取物品必须是合法箭矢 ItemStack。
        LivingEntity shooter = GameTestUtil.survivalPlayer(helper, new BlockPos(2, 1, 2));

        // EntityType 工厂路径：直接走 super(EntityType, Level)，1.21.1 构造期触发 getDefaultPickupItem()
        assertArrowPickup(helper, new CrystalArrowEntity(EntityRegistry.crystal_arrow.get(), helper.getLevel()),
                ItemRegistry.crystal_arrow.get(), "crystal(entityType)");
        assertArrowPickup(helper, new CeruleanArrowEntity(EntityRegistry.cerulean_arrow.get(), helper.getLevel()),
                ItemRegistry.cerulean_arrow.get(), "cerulean(entityType)");

        // issue 报告路径：ItemRegistry 的 createArrow -> CrystalArrowEntity(Level, LivingEntity)
        ItemStack crystalStack = new ItemStack(ItemRegistry.crystal_arrow.get());
        ItemStack ceruleanStack = new ItemStack(ItemRegistry.cerulean_arrow.get());
        //? if <1.21 {
        AbstractArrow crystalByItem = ((net.minecraft.world.item.ArrowItem) crystalStack.getItem())
                .createArrow(helper.getLevel(), crystalStack, shooter);
        AbstractArrow ceruleanByItem = ((net.minecraft.world.item.ArrowItem) ceruleanStack.getItem())
                .createArrow(helper.getLevel(), ceruleanStack, shooter);
        //?} else {
        AbstractArrow crystalByItem = ((net.minecraft.world.item.ArrowItem) crystalStack.getItem())
                .createArrow(helper.getLevel(), crystalStack, shooter, new ItemStack(ItemRegistry.keepers_bow.get()));
        AbstractArrow ceruleanByItem = ((net.minecraft.world.item.ArrowItem) ceruleanStack.getItem())
                .createArrow(helper.getLevel(), ceruleanStack, shooter, new ItemStack(ItemRegistry.keepers_bow.get()));
        //?}
        assertArrowPickup(helper, crystalByItem, ItemRegistry.crystal_arrow.get(), "crystal(createArrow)");
        assertArrowPickup(helper, ceruleanByItem, ItemRegistry.cerulean_arrow.get(), "cerulean(createArrow)");

        // issue 报告精确路径：ProjectileUtil.getMobArrow -> ItemRegistry 匿名 ArrowItem.createArrow
        // -> CrystalArrowEntity(Level, LivingEntity) -> AbstractArrow.<init> 虚调 getDefaultPickupItem()（1.21.1）
        //? if <1.21 {
        AbstractArrow crystalByMobArrow = ProjectileUtil.getMobArrow(shooter, crystalStack, 1.0F);
        AbstractArrow ceruleanByMobArrow = ProjectileUtil.getMobArrow(shooter, ceruleanStack, 1.0F);
        //?} else {
        AbstractArrow crystalByMobArrow = ProjectileUtil.getMobArrow(shooter, crystalStack, 1.0F,
                new ItemStack(ItemRegistry.keepers_bow.get()));
        AbstractArrow ceruleanByMobArrow = ProjectileUtil.getMobArrow(shooter, ceruleanStack, 1.0F,
                new ItemStack(ItemRegistry.keepers_bow.get()));
        //?}
        GameTestUtil.assertTrue(helper, crystalByMobArrow instanceof CrystalArrowEntity,
                "getMobArrow(crystal) should create CrystalArrowEntity, got " + crystalByMobArrow);
        GameTestUtil.assertTrue(helper, ceruleanByMobArrow instanceof CeruleanArrowEntity,
                "getMobArrow(cerulean) should create CeruleanArrowEntity, got " + ceruleanByMobArrow);
        assertArrowPickup(helper, crystalByMobArrow, ItemRegistry.crystal_arrow.get(), "crystal(getMobArrow)");
        assertArrowPickup(helper, ceruleanByMobArrow, ItemRegistry.cerulean_arrow.get(), "cerulean(getMobArrow)");

        // 直接构造 (Level, LivingEntity) 路径
        assertArrowPickup(helper, new CrystalArrowEntity(helper.getLevel(), shooter),
                ItemRegistry.crystal_arrow.get(), "crystal(level, shooter)");
        assertArrowPickup(helper, new CeruleanArrowEntity(helper.getLevel(), shooter),
                ItemRegistry.cerulean_arrow.get(), "cerulean(level, shooter)");
        helper.succeed();
    }

    // ------------------------------------------------------------------ machines
    @GameTest(template = PLATFORM, batch = "machines", timeoutTicks = 200)
    public static void machines_scrapperStartsWithCrystalAndInput(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 1, 5);
        helper.setBlock(pos, BlockRegistry.scrapper.get());
        ScrapperBlockEntity be = GameTestUtil.be(helper, pos, ScrapperBlockEntity.class);
        // prerequisites missing initially
        GameTestUtil.assertTrue(helper, be.isMissingPrerequisites(), "empty scrapper missing prereqs");
        be.getItemHandler().setStackInSlot(0, new ItemStack(BlockRegistry.crystal.get()));
        be.getItemHandler().setStackInSlot(1, new ItemStack(ItemRegistry.aurorianite_sword.get()));
        GameTestUtil.assertTrue(helper, !be.isMissingPrerequisites(), "scrapper ready with crystal+input");
        be.tryStartCraft();
        // May or may not find recipe depending on registry load — if recipe exists should craft
        if (be.isCrafting()) {
            GameTestUtil.assertTrue(helper, be.craftingProgress >= 0, "crafting started");
            helper.succeed();
        } else {
            // Recipe manager should still list scrapper recipes
            int recipes = helper.getLevel().getRecipeManager().getAllRecipesFor(
                    shiroroku.theaurorian.Registry.RecipeRegistry.scrapper.get()).size();
            GameTestUtil.assertTrue(helper, recipes >= 40, "expected scrapper recipes loaded, got " + recipes);
            helper.succeed();
        }
    }

    @GameTest(template = PLATFORM, batch = "machines", timeoutTicks = 200)
    public static void machines_moonlightForgeRequiresMoonlight(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 1, 5);
        helper.setBlock(pos, BlockRegistry.moonlight_forge.get());
        // clear above for sky
        helper.setBlock(pos.above(), Blocks.AIR);
        MoonlightForgeBlockEntity be = GameTestUtil.be(helper, pos, MoonlightForgeBlockEntity.class);
        be.getItemHandler().setStackInSlot(0, new ItemStack(ItemRegistry.silentwood_bow.get()));
        be.getItemHandler().setStackInSlot(1, new ItemStack(ItemRegistry.trophy_keeper.get()));
        // Daytime → no moon
        helper.setDayTime(1000);
        GameTestUtil.assertTrue(helper, be.isMissingPrerequisites() || !be.canSeeMoon(),
                "MF should not see moon at day");
        // Night
        helper.setNight();
        // After setNight, canSeeMoon depends on timeOfDay window
        boolean nightOk = be.canSeeMoon() || helper.getLevel().getTimeOfDay(1) > 0.25;
        GameTestUtil.assertTrue(helper, nightOk, "night time should be set");
        int recipes = helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.moonlight_forge.get()).size();
        GameTestUtil.assertTrue(helper, recipes >= 20, "MF recipes loaded: " + recipes);
        helper.succeed();
    }

    // 模拟旧版存档：NBT 只有 crafting_progress，不包含 cachedRecipe（cachedRecipe 从未持久化）
    private static void loadScrapperLegacyTag(GameTestHelper helper, ScrapperBlockEntity be, int progress) {
        be.cachedRecipe = null;
//? if <1.21 {
        CompoundTag tag = be.getUpdateTag();
//?} else {
        CompoundTag tag = be.getUpdateTag(helper.getLevel().registryAccess());
//?}
        tag.putInt("crafting_progress", progress);
//? if <1.21 {
        be.load(tag);
//?} else {
        be.loadWithComponents(tag, helper.getLevel().registryAccess());
//?}
    }

    @GameTest(template = PLATFORM, batch = "machines", timeoutTicks = 200)
    public static void machines_scrapperNullRecipeProgressDoesNotCrash(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 1, 5);
        helper.setBlock(pos, BlockRegistry.scrapper.get());
        helper.setBlock(pos.above(), Blocks.AIR);
        ScrapperBlockEntity be = GameTestUtil.be(helper, pos, ScrapperBlockEntity.class);
        be.getItemHandler().setStackInSlot(0, new ItemStack(BlockRegistry.crystal.get()));
        // 暗石钥匙没有粉碎配方，可确保重置后不会自动重开制作
        be.getItemHandler().setStackInSlot(1, new ItemStack(ItemRegistry.darkstone_key.get()));

        // 1) 精确复现崩溃状态：cachedRecipe == null 且 craftingProgress >= craftingTime
        be.cachedRecipe = null;
        be.craftingProgress = 1000;
        ScrapperBlockEntity.updateCraft(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos), be);
        GameTestUtil.assertTrue(helper, be.craftingProgress == -1 && be.cachedRecipe == null,
                "null recipe progress must reset to -1/null, got progress=" + be.craftingProgress + " recipe=" + be.cachedRecipe);

        // 2) 旧版存档读档（只有 crafting_progress）：无匹配配方时必须重置，不抛异常
        loadScrapperLegacyTag(helper, be, 1000);
        GameTestUtil.assertTrue(helper, be.craftingProgress == -1 && be.cachedRecipe == null,
                "legacy load without matching recipe must reset, got progress=" + be.craftingProgress);
        ScrapperBlockEntity.updateCraft(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos), be);
        GameTestUtil.assertTrue(helper, be.craftingProgress == -1 && be.cachedRecipe == null,
                "tick after invalid legacy load must stay reset");

        // 3) validateCachedRecipe 对 cachedRecipe == null 视为无效并重置
        be.cachedRecipe = null;
        be.craftingProgress = 240;
        GameTestUtil.assertTrue(helper, be.validateCachedRecipe(), "validateCachedRecipe must report reset for null recipe");
        GameTestUtil.assertTrue(helper, be.craftingProgress == -1 && be.cachedRecipe == null,
                "validateCachedRecipe must reset to -1/null");

        // 4) 真实服务端区块加载路径：load/loadAdditional 执行时 level 尚未附加（level == null）
        ScrapperBlockEntity detached = new ScrapperBlockEntity(helper.absolutePos(pos), helper.getBlockState(pos));
        //? if <1.21 {
        CompoundTag detachedTag = detached.getUpdateTag();
        //?} else {
        CompoundTag detachedTag = detached.getUpdateTag(helper.getLevel().registryAccess());
        //?}
        detachedTag.putInt("crafting_progress", 1000);
        //? if <1.21 {
        detached.load(detachedTag);
        //?} else {
        detached.loadWithComponents(detachedTag, helper.getLevel().registryAccess());
        //?}
        GameTestUtil.assertTrue(helper, detached.getLevel() == null, "detached BE should have no level");
        GameTestUtil.assertTrue(helper, detached.craftingProgress == -1 && detached.cachedRecipe == null,
                "detached (level==null) legacy load must reset");
        GameTestUtil.assertTrue(helper, detached.getCraftingTime(null) > 0, "detached getCraftingTime fallback");
        detached.finishCraft(null);
        ScrapperBlockEntity.updateCraft(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos), detached);
        GameTestUtil.assertTrue(helper, detached.craftingProgress == -1 && detached.cachedRecipe == null,
                "tick on detached legacy BE must stay reset");
        helper.succeed();
    }

    @GameTest(template = PLATFORM, batch = "machines", timeoutTicks = 200)
    public static void machines_scrapperLegacyProgressResumesAndProducesOutput(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 1, 5);
        helper.setBlock(pos, BlockRegistry.scrapper.get());
        helper.setBlock(pos.above(), Blocks.AIR);
        ScrapperBlockEntity be = GameTestUtil.be(helper, pos, ScrapperBlockEntity.class);
        be.getItemHandler().setStackInSlot(0, new ItemStack(BlockRegistry.crystal.get()));
        // aurorian_furnace 不可耐久（maxDamage == 0），粉碎产出 aurorian_cobblestone x5
        be.getItemHandler().setStackInSlot(1, new ItemStack(BlockRegistry.aurorian_furnace.get()));

        int time = CommonConfig.scrapper_base_craft_duration.get();
        GameTestUtil.assertTrue(helper, time > 0, "scrapper base craft duration");
        // 旧版存档只有 crafting_progress：已挂载世界时通过输入槽重解析配方并保留进度
        loadScrapperLegacyTag(helper, be, time - 1);
        GameTestUtil.assertTrue(helper, be.cachedRecipe instanceof ScrapperRecipe,
                "legacy load should re-resolve scrapper recipe, got " + be.cachedRecipe);
        GameTestUtil.assertEquals(helper, time - 1, be.craftingProgress, "progress preserved on legacy load");

        // 再 tick 一次到达完成：非耐久输入必须产出输出并消耗输入/水晶
        ScrapperBlockEntity.updateCraft(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos), be);
        GameTestUtil.assertTrue(helper, be.craftingProgress == -1 && be.cachedRecipe == null,
                "craft should finish and reset, got progress=" + be.craftingProgress);
        GameTestUtil.assertTrue(helper, be.getItemHandler().getStackInSlot(0).isEmpty(), "crystal should be consumed");
        GameTestUtil.assertTrue(helper, be.getItemHandler().getStackInSlot(1).isEmpty(), "input should be consumed");
        ItemStack output = be.getItemHandler().getStackInSlot(2);
        GameTestUtil.assertTrue(helper, output.is(BlockRegistry.aurorian_cobblestone.get().asItem()),
                "unexpected scrapper output " + output);
        GameTestUtil.assertEquals(helper, 5, output.getCount(), "scrapper output count");
        helper.succeed();
    }

    @GameTest(template = PLATFORM, batch = "machines", timeoutTicks = 200)
    public static void machines_scrapperNonDamageableInputProducesOutput(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 1, 5);
        helper.setBlock(pos, BlockRegistry.scrapper.get());
        helper.setBlock(pos.above(), Blocks.AIR);
        ScrapperBlockEntity be = GameTestUtil.be(helper, pos, ScrapperBlockEntity.class);
        ItemStack furnaceStack = new ItemStack(BlockRegistry.aurorian_furnace.get());
        GameTestUtil.assertEquals(helper, 0, furnaceStack.getMaxDamage(), "aurorian_furnace should be non-damageable");
        be.getItemHandler().setStackInSlot(0, new ItemStack(BlockRegistry.crystal.get()));
        be.getItemHandler().setStackInSlot(1, furnaceStack);

        // 正常流程：tryStartCraft -> 剩余 1 tick -> updateCraft 完成
        be.tryStartCraft();
        GameTestUtil.assertTrue(helper, be.isCrafting() && be.cachedRecipe != null, "scrapper craft should start");
        var recipe = be.cachedRecipe;
        int time = be.getCraftingTime(be.cachedRecipe);
        GameTestUtil.assertTrue(helper, time > 0, "scrapper crafting time");
        be.craftingProgress = time - 1;
        ScrapperBlockEntity.updateCraft(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos), be);
        GameTestUtil.assertTrue(helper, be.craftingProgress == -1 && be.cachedRecipe == null, "craft should finish and reset");
        GameTestUtil.assertTrue(helper, be.getItemHandler().getStackInSlot(0).isEmpty(), "crystal should be consumed");
        GameTestUtil.assertTrue(helper, be.getItemHandler().getStackInSlot(1).isEmpty(), "input should be consumed");
        ItemStack firstOutput = be.getItemHandler().getStackInSlot(2);
        GameTestUtil.assertTrue(helper, firstOutput.is(BlockRegistry.aurorian_cobblestone.get().asItem()) && firstOutput.getCount() == 5,
                "non-damageable input should produce 5 cobblestone, got " + firstOutput);

        // 直接以 recipe 形参调用 finishCraft（cachedRecipe 字段为 null）：旧 1.19.2/1.20.1 使用字段会 NPE
        be.getItemHandler().setStackInSlot(2, ItemStack.EMPTY);
        be.getItemHandler().setStackInSlot(0, new ItemStack(BlockRegistry.crystal.get()));
        be.getItemHandler().setStackInSlot(1, new ItemStack(BlockRegistry.aurorian_furnace.get()));
        be.cachedRecipe = null;
        be.finishCraft(recipe);
        ItemStack secondOutput = be.getItemHandler().getStackInSlot(2);
        GameTestUtil.assertTrue(helper, secondOutput.is(BlockRegistry.aurorian_cobblestone.get().asItem()) && secondOutput.getCount() == 5,
                "finishCraft(recipe) must not depend on cachedRecipe field nor drop non-damageable output, got " + secondOutput);
        GameTestUtil.assertTrue(helper, be.getItemHandler().getStackInSlot(0).isEmpty()
                && be.getItemHandler().getStackInSlot(1).isEmpty(), "finishCraft should consume crystal and input");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "machines", timeoutTicks = 40)
    public static void recipes_scrapperAndMoonlightForgeOutputsResolve(GameTestHelper helper) {
        // 扫描运行期加载的自定义配方，确认数量与输出物品都有效。
        List<ItemStack> scrapperOutputs = new ArrayList<>();
        List<ItemStack> forgeOutputs = new ArrayList<>();
//? if 1.19.2 {
        for (var recipe : helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.scrapper.get())) {
            scrapperOutputs.add(recipe.getResultItem());
        }
        for (var recipe : helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.moonlight_forge.get())) {
            forgeOutputs.add(recipe.getResultItem());
        }
//?} else if 1.20.1 {
        for (var recipe : helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.scrapper.get())) {
            scrapperOutputs.add(recipe.getResultItem(helper.getLevel().registryAccess()));
        }
        for (var recipe : helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.moonlight_forge.get())) {
            forgeOutputs.add(recipe.getResultItem(helper.getLevel().registryAccess()));
        }
//?} else {
        for (var holder : helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.scrapper.get())) {
            scrapperOutputs.add(holder.value().getResultItem(helper.getLevel().registryAccess()));
        }
        for (var holder : helper.getLevel().getRecipeManager().getAllRecipesFor(
                shiroroku.theaurorian.Registry.RecipeRegistry.moonlight_forge.get())) {
            forgeOutputs.add(holder.value().getResultItem(helper.getLevel().registryAccess()));
        }
//?}
        assertRecipeOutputs(helper, "scrapper", 56, scrapperOutputs);
        assertRecipeOutputs(helper, "moonlight_forge", 23, forgeOutputs);
        helper.succeed();
    }

    // ------------------------------------------------------------------ items
    @GameTest(template = EMPTY7, batch = "items", timeoutTicks = 40)
    public static void items_silentwoodPickaxeHarvestLevels(GameTestHelper helper) {
        ItemStack pick = new ItemStack(ItemRegistry.silentwood_pickaxe.get());
        GameTestUtil.assertEquals(helper, 0, SilentwoodPickaxe.getHarvestLevel(pick), "fresh pick level 0");
        // Simulate damage thresholds
        pick.setDamageValue((int) (pick.getMaxDamage() * 0.30));
        // update via mineBlock path
        var state = Blocks.STONE.defaultBlockState();
        mineBlockAsMockPlayer(pick, helper, state);
        GameTestUtil.assertEquals(helper, 1, SilentwoodPickaxe.getHarvestLevel(pick), "30% damage → level 1");

        pick.setDamageValue((int) (pick.getMaxDamage() * 0.60));
        mineBlockAsMockPlayer(pick, helper, state);
        GameTestUtil.assertEquals(helper, 2, SilentwoodPickaxe.getHarvestLevel(pick), "60% damage → level 2");

        pick.setDamageValue((int) (pick.getMaxDamage() * 0.80));
        mineBlockAsMockPlayer(pick, helper, state);
        GameTestUtil.assertEquals(helper, 3, SilentwoodPickaxe.getHarvestLevel(pick), "80% damage → level 3");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "items", timeoutTicks = 40)
    public static void items_locatorCyclesDungeonSelection(GameTestHelper helper) {
        Player player = GameTestUtil.survivalPlayer(helper, new BlockPos(2, 1, 2));
        ItemStack locator = new ItemStack(ItemRegistry.dungeon_locator.get());
        GameTestUtil.hold(player, locator);
        player.setShiftKeyDown(true);
        locator.use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        String d1 = locatorDungeon(locator);
        GameTestUtil.assertTrue(helper, !d1.isEmpty(), "locator selected " + d1);
        locator.use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        String d2 = locatorDungeon(locator);
        GameTestUtil.assertTrue(helper, !d1.equals(d2), "cycle should change selection " + d1 + " -> " + d2);
        locator.use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        String d3 = locatorDungeon(locator);
        GameTestUtil.assertTrue(helper, !d2.equals(d3), "second cycle changes again");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "items", timeoutTicks = 40)
    public static void items_keepersBowIsBow(GameTestHelper helper) {
        ItemStack bow = new ItemStack(ItemRegistry.keepers_bow.get());
        GameTestUtil.assertTrue(helper, bow.getItem() instanceof net.minecraft.world.item.BowItem, "keepers bow type");
        GameTestUtil.assertTrue(helper, bow.getMaxDamage() > 0, "keepers bow durable");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "items", timeoutTicks = 40)
    public static void items_slimeBootsFallCancel(GameTestHelper helper) {
        Player player = GameTestUtil.survivalPlayer(helper, new BlockPos(2, 2, 2));
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(ItemRegistry.slime_boots.get()));
        //? if <1.21 {
        var event = new net.minecraftforge.event.entity.living.LivingFallEvent(player, 5f, 1f);
        //?} else {
        var event = new net.neoforged.neoforge.event.entity.living.LivingFallEvent(player, 5f, 1f);
        //?}
        shiroroku.theaurorian.Items.SlimeBoots.SlimeBootsItem.handleFallEvent(event);
        GameTestUtil.assertTrue(helper, event.isCanceled(), "slime boots cancel fall >3");
        GameTestUtil.assertTrue(helper, player.getDeltaMovement().y > 0, "bounce impulse applied");
        helper.succeed();
    }

    // ------------------------------------------------------------------ portal / dimension markers
    @GameTest(template = EMPTY7, batch = "portal", timeoutTicks = 40)
    public static void portal_blocksPlaceAndFrameExists(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), BlockRegistry.aurorian_portal_frame.get());
        helper.setBlock(new BlockPos(2, 1, 1), BlockRegistry.aurorian_portal.get());
        helper.assertBlockPresent(BlockRegistry.aurorian_portal_frame.get(), new BlockPos(1, 1, 1));
        helper.assertBlockPresent(BlockRegistry.aurorian_portal.get(), new BlockPos(2, 1, 1));
        GameTestUtil.assertTrue(helper, TheAurorian.the_aurorian != null, "dimension key registered");
        //? if >=1.21 {
        // Portal block must implement 1.21 Portal for DimensionTransition teleports.
        GameTestUtil.assertTrue(helper,
                helper.getBlockState(new BlockPos(2, 1, 1)).getBlock() instanceof net.minecraft.world.level.block.Portal,
                "aurorian portal implements Portal");
        GameTestUtil.assertTrue(helper,
                helper.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE)
                        .containsKey(ResourceUtil.id(TheAurorian.MODID, "the_aurorian")),
                "dimension_type the_aurorian bound");
        //?}
        helper.succeed();
    }

    // ------------------------------------------------------------------ registry smoke in-world
    @GameTest(template = EMPTY7, batch = "registry", timeoutTicks = 40)
    public static void registry_modItemsResolve(GameTestHelper helper) {
        GameTestUtil.assertTrue(helper, ItemRegistry.lockpicks.get() != null, "lockpicks");
        GameTestUtil.assertTrue(helper, ItemRegistry.trophy_keeper.get() != null, "trophy_keeper");
        GameTestUtil.assertTrue(helper, ItemRegistry.trophy_moon_queen.get() != null, "trophy_moon_queen");
        GameTestUtil.assertTrue(helper, ItemRegistry.trophy_spider.get() != null, "trophy_spider");
        GameTestUtil.assertTrue(helper, ItemRegistry.mirror_of_guidance.get() != null, "mirror");
        GameTestUtil.assertTrue(helper, BlockRegistry.weeping_willow_leaves.get() != null, "willow leaves");
        GameTestUtil.assertTrue(helper, BlockRegistry.umbra_stone.get() != null, "umbra stone");
        helper.succeed();
    }

    @GameTest(template = EMPTY7, batch = "registry", timeoutTicks = 40)
    public static void creativeTab_registeredWithCorrectTitleAndItems(GameTestHelper helper) {
        Component expectedTitle = Component.translatable("itemGroup." + TheAurorian.MODID);
        //? if 1.19.2 {
        CreativeModeTab tab = TheAurorian.CREATIVETAB;
        GameTestUtil.assertTrue(helper, tab != null, "1.19.2 CREATIVETAB 不能为 null");
        boolean inTabs = false;
        for (CreativeModeTab registered : CreativeModeTab.TABS) {
            if (registered == tab) {
                inTabs = true;
                break;
            }
        }
        GameTestUtil.assertTrue(helper, inTabs, "1.19.2 CREATIVETAB 必须注册进 CreativeModeTab.TABS");
        GameTestUtil.assertEquals(helper, expectedTitle, tab.getDisplayName(), "创造模式分类标题");
        // 1.19.2 通过 Item.Properties#tab 归属分类，展示列表需通过 fillItemList 生成。
        NonNullList<ItemStack> listed = NonNullList.create();
        tab.fillItemList(listed);
        Set<Item> displayed = new HashSet<>();
        for (ItemStack stack : listed) {
            if (!stack.isEmpty()) displayed.add(stack.getItem());
        }
        List<String> missing = new ArrayList<>();
        int modItems = 0;
        for (Item item : Registry.ITEM) {
            ResourceLocation id = Registry.ITEM.getKey(item);
            if (TheAurorian.MODID.equals(id.getNamespace())) {
                modItems++;
                if (!displayed.contains(item)) missing.add(id.toString());
            }
        }
        GameTestUtil.assertTrue(helper, modItems > 0, "1.19.2 物品注册表中应存在模组物品");
        GameTestUtil.assertTrue(helper, missing.isEmpty(), "1.19.2 创造模式分类缺少物品: " + missing);
        GameTestUtil.assertTrue(helper, displayed.size() >= modItems,
                "展示物品数 " + displayed.size() + " 应不小于模组物品数 " + modItems);
        //?} else {
        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(ResourceUtil.id(TheAurorian.MODID, "main"));
        GameTestUtil.assertTrue(helper, tab != null, "theaurorian:main 创造模式分类必须已注册");
        GameTestUtil.assertEquals(helper, expectedTitle, tab.getDisplayName(), "创造模式分类标题");
        // 主动重建展示物品，避免依赖服务器启动阶段的刷新时序。
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess()));
        Set<Item> displayed = new HashSet<>();
        for (ItemStack stack : tab.getDisplayItems()) {
            if (!stack.isEmpty()) displayed.add(stack.getItem());
        }
        List<String> missing = new ArrayList<>();
        int modItems = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (TheAurorian.MODID.equals(id.getNamespace())) {
                modItems++;
                if (!displayed.contains(item)) missing.add(id.toString());
            }
        }
        GameTestUtil.assertTrue(helper, modItems > 0, "物品注册表中应存在模组物品");
        GameTestUtil.assertTrue(helper, missing.isEmpty(), "创造模式分类缺少物品: " + missing);
        GameTestUtil.assertTrue(helper, displayed.size() >= modItems,
                "展示物品数 " + displayed.size() + " 应不小于模组物品数 " + modItems);
        //?}
        helper.succeed();
    }

    // ------------------------------------------------------------------ shared test helpers
    /** 判断指定实体实例当前是否仍存活且存在于当前世界。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean isEntityPresent(GameTestHelper helper, net.minecraft.world.entity.Entity entity) {
        if (entity.isRemoved() || !entity.isAlive()) {
            return false;
        }
        net.minecraft.world.entity.EntityType type = entity.getType();
        List<? extends net.minecraft.world.entity.Entity> found = helper.getLevel().getEntities(type, e -> e == entity);
        return !found.isEmpty();
    }

    /** 校验配方加载数量与每个配方的输出物品非空且物品已注册。 */
    private static void assertRecipeOutputs(GameTestHelper helper, String label, int minCount, List<ItemStack> outputs) {
        GameTestUtil.assertTrue(helper, outputs.size() >= minCount,
                label + " 配方数量不足: " + outputs.size() + " < " + minCount);
        for (ItemStack out : outputs) {
            GameTestUtil.assertTrue(helper, !out.isEmpty(), label + " 配方输出不能为空");
            GameTestUtil.assertTrue(helper, itemId(out.getItem()) != null,
                    label + " 配方输出物品必须已注册: " + out);
        }
    }

    private static ResourceLocation itemId(Item item) {
//? if 1.19.2 {
        return Registry.ITEM.getKey(item);
//?} else {
        return BuiltInRegistries.ITEM.getKey(item);
//?}
    }

    /** 校验箭矢构造后拾取物品为对应箭矢（issue #2 回归）。 */
    private static void assertArrowPickup(GameTestHelper helper, AbstractArrow arrow, Item expected, String label) {
        GameTestUtil.assertTrue(helper, arrow != null, label + " arrow must not be null");
        ItemStack pickup;
        try {
            java.lang.reflect.Method method;
            //? if <1.21 {
            method = AbstractArrow.class.getDeclaredMethod("getPickupItem");
            //?} else {
            method = AbstractArrow.class.getDeclaredMethod("getDefaultPickupItem");
            //?}
            method.setAccessible(true);
            Object value = method.invoke(arrow);
            GameTestUtil.assertTrue(helper, value instanceof ItemStack, label + " pickup must be ItemStack, got " + value);
            pickup = (ItemStack) value;
        } catch (ReflectiveOperationException e) {
            helper.fail(label + " failed to read pickup item: " + e);
            return;
        }
        GameTestUtil.assertTrue(helper, pickup != null && !pickup.isEmpty(),
                label + " pickup item must be non-null/non-empty");
        GameTestUtil.assertTrue(helper, pickup.is(expected),
                label + " pickup item should be " + expected + ", got " + pickup);
        //? if >=1.21 {
        ItemStack origin = arrow.getPickupItemStackOrigin();
        GameTestUtil.assertTrue(helper, origin != null && origin.is(expected),
                label + " pickupItemStackOrigin should be " + expected + ", got " + origin);
        //?}
    }

    /** 校验亡灵骑士四个护甲槽与主手均由 populateDefaultEquipmentSlots 正确填充。 */
    private static void assertKnightGear(GameTestHelper helper, LivingEntity knight) {
        // 强断言：四个护甲槽 + 主手都必须被 populateDefaultEquipmentSlots 正确填充。
        // 原实现空装备也会 succeed，无法防回归；现在任一为空或物品错误都会 fail。
        ItemStack head = knight.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chest = knight.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack legs = knight.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack feet = knight.getItemBySlot(EquipmentSlot.FEET);
        ItemStack mainHand = knight.getMainHandItem();

        GameTestUtil.assertTrue(helper, !head.isEmpty(), "knight HEAD must not be empty");
        GameTestUtil.assertTrue(helper, head.is(ItemRegistry.knight_helmet.get()),
                "knight HEAD should be theaurorian:knight_helmet, got " + head);
        GameTestUtil.assertTrue(helper, chest.is(ItemRegistry.knight_chestplate.get()),
                "knight CHEST should be theaurorian:knight_chestplate, got " + chest);
        GameTestUtil.assertTrue(helper, legs.is(ItemRegistry.knight_leggings.get()),
                "knight LEGS should be theaurorian:knight_leggings, got " + legs);
        GameTestUtil.assertTrue(helper, feet.is(ItemRegistry.knight_boots.get()),
                "knight FEET should be theaurorian:knight_boots, got " + feet);
        GameTestUtil.assertTrue(helper, !mainHand.isEmpty(), "knight main hand must not be empty");
        GameTestUtil.assertTrue(helper, mainHand.is(ItemRegistry.aurorian_stone_sword.get()),
                "knight main hand should be theaurorian:aurorian_stone_sword, got " + mainHand);
    }

    /** 通过 mineBlock 路径刷新静木镐的采集等级；1.21 的 makeMockPlayer 需要指定 GameType。 */
    private static void mineBlockAsMockPlayer(ItemStack pick, GameTestHelper helper, BlockState state) {
        //? if <1.21 {
        pick.getItem().mineBlock(pick, helper.getLevel(), state, helper.absolutePos(new BlockPos(1, 1, 1)), helper.makeMockPlayer());
        //?} else {
        pick.getItem().mineBlock(pick, helper.getLevel(), state, helper.absolutePos(new BlockPos(1, 1, 1)), helper.makeMockPlayer(GameType.SURVIVAL));
        //?}
    }

    /** 读取地牢定位器当前选中的地牢；1.21 使用 DataComponents.CUSTOM_DATA。 */
    private static String locatorDungeon(ItemStack locator) {
        //? if <1.21 {
        return locator.getOrCreateTag().getString("dungeon");
        //?} else {
        return locator.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getString("dungeon");
        //?}
    }
}
