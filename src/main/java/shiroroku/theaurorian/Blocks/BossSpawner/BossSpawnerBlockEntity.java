package shiroroku.theaurorian.Blocks.BossSpawner;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
//? if <1.21 {
import net.minecraftforge.registries.ForgeRegistries;
//?}
import shiroroku.theaurorian.Config.CommonConfig;
import shiroroku.theaurorian.Entities.Boss.MoonQueenEntity;
import shiroroku.theaurorian.Entities.DungeonKeeper.DungeonKeeperEntity;
import shiroroku.theaurorian.Registry.BlockEntityRegistry;
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.Util.ModUtil;

import java.util.Locale;

public class BossSpawnerBlockEntity extends BlockEntity {

    public EntityType<?> bossEntity = null;
    public static final int spawnDistance = 16;

    public BossSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.boss_spawner.get(), pos, state);
    }

    private boolean isNearPlayer() {
        return ModUtil.hasNearbyPlayerAbove(level,
                worldPosition.getX() + 0.5D,
                worldPosition.getY(),
                worldPosition.getZ() + 0.5D,
                spawnDistance,
                player -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
                        && EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(player));
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos,
                                                      BlockState blockState, T t) {
        if (level.isClientSide) {
            return;
        }
        if (t instanceof BossSpawnerBlockEntity spawner
                && spawner.bossEntity != null
                && spawner.isNearPlayer()) {
            spawner.spawnBoss();
        }
    }

//? if 1.20.1 {
    public void setBoss(EntityType<?> type) {
        this.bossEntity = type;
    }
//?} else {
    public void setBoss(EntityType<?> type) {
        bossEntity = type;
        setChanged();
    }
//?}

    public void spawnBoss() {
//? if 1.20.1 {
        if (bossEntity == null || level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
//?} else {
        if (bossEntity == null || level == null || level.isClientSide) {
            return;
        }
//?}

//? if 1.19.2 {
        int nearbyPlayers = level.getEntitiesOfClass(Player.class,
                new AABB(worldPosition, worldPosition.offset(1, 1, 1))
                        .inflate(spawnDistance * 2)).size();
        TheAurorian.LOGGER.debug("Boss spawn nearby players: {}", nearbyPlayers);
//?} else if 1.20.1 {
        int nearbyPlayers = level.getEntitiesOfClass(Player.class,
                new AABB(worldPosition).inflate(spawnDistance * 2)).size();
//?} else {
        int nearbyPlayers = level.getEntitiesOfClass(Player.class,
                new AABB(worldPosition.getCenter(), worldPosition.offset(1, 1, 1).getCenter())
                        .inflate(spawnDistance * 2)).size();
        TheAurorian.LOGGER.debug("Boss spawn nearby players: {}", nearbyPlayers);
//?}

//? if 1.19.2 {
        LivingEntity boss = (LivingEntity) bossEntity.spawn(
                (ServerLevel) level,
                null,
                null,
                null,
                worldPosition.above(),
                MobSpawnType.STRUCTURE,
                false,
                false);
//?} else if 1.20.1 {
        LivingEntity boss = (LivingEntity) bossEntity.spawn(serverLevel, (CompoundTag) null, null,
                worldPosition.above(), MobSpawnType.STRUCTURE, false, false);
//?} else {
        LivingEntity boss = (LivingEntity) bossEntity.spawn((ServerLevel) level, worldPosition.above(), MobSpawnType.STRUCTURE);
//?}
        if (boss == null) {
//? if 1.19.2 {
            TheAurorian.LOGGER.warn("Could not spawn boss {} at {}",
                    bossEntity,
                    worldPosition);
//?}
            return;
        }

        if (boss instanceof DungeonKeeperEntity keeper) {
            keeper.ensureBossEquipment();
        } else if (boss instanceof MoonQueenEntity queen) {
            queen.ensureBossEquipment();
        }

        if (nearbyPlayers > 1) {
//? if 1.19.2 {
            scaleAttribute(boss, Attributes.MOVEMENT_SPEED,
                    nearbyPlayers * CommonConfig.boss_speed_per_player.get() + 1.0D);
            scaleAttribute(boss, Attributes.ATTACK_DAMAGE,
                    nearbyPlayers * CommonConfig.boss_damage_per_player.get() + 1.0D);
            scaleAttribute(boss, Attributes.MAX_HEALTH,
                    nearbyPlayers * CommonConfig.boss_health_per_player.get() + 1.0D);
//?} else {
            boss.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(
                    boss.getAttribute(Attributes.MOVEMENT_SPEED).getValue()
                            * (nearbyPlayers * CommonConfig.boss_speed_per_player.get() + 1));
            boss.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
                    boss.getAttribute(Attributes.ATTACK_DAMAGE).getValue()
                            * (nearbyPlayers * CommonConfig.boss_damage_per_player.get() + 1));
            boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(
                    boss.getAttribute(Attributes.MAX_HEALTH).getValue()
                            * (nearbyPlayers * CommonConfig.boss_health_per_player.get() + 1));
//?}
            boss.setHealth(boss.getMaxHealth());
        }
        level.destroyBlock(worldPosition, false);
    }

//? if 1.19.2 {
    private static void scaleAttribute(LivingEntity entity,
                                       net.minecraft.world.entity.ai.attributes.Attribute attribute,
                                       double multiplier) {
        var instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(instance.getValue() * multiplier);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        bossEntity = resolveBoss(readBossKey(tag));
    }

    private EntityType<?> resolveBoss(String rawId) {
        if (rawId == null || rawId.isEmpty()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(rawId);
        if (id == null) {
            TheAurorian.LOGGER.warn("Boss spawner at {} has malformed boss id: {}",
                    worldPosition,
                    rawId);
            return null;
        }
        EntityType<?> type = lookupBossType(id);
        if (type == null) {
            TheAurorian.LOGGER.warn("Boss spawner at {} has unknown boss id: {}",
                    worldPosition,
                    rawId);
        }
        return type;
    }
//?} else if 1.20.1 {
    @Override
    public void load(CompoundTag tag) {
        String bossKey = readBossKey(tag);
        this.bossEntity = null;
        loadBossFromKey(bossKey);
        super.load(tag);
    }
//?} else {
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadBossFromKey(readBossKey(tag));
    }
//?}

    private void loadBossFromKey(String bossKey) {
        if (bossKey == null || bossKey.isEmpty()) {
            return;
        }
        ResourceLocation id = ResourceLocation.tryParse(bossKey);
//? if 1.20.1 {
        EntityType<?> type = id == null ? null : lookupBossType(id);
        if (type != null && type != EntityType.PIG) {
            this.bossEntity = type;
        } else {
            TheAurorian.LOGGER.warn("Boss spawner at {} has unknown boss id: {}", worldPosition, bossKey);
        }
//?} else {
        if (id == null) {
            return;
        }
        EntityType<?> type = lookupBossType(id);
        if (type != null && type != EntityType.PIG) {
            this.bossEntity = type;
        } else {
            TheAurorian.LOGGER.warn("Boss spawner at {} has unknown boss id: {}", worldPosition, bossKey);
            this.bossEntity = null;
        }
//?}
    }

    private static String readBossKey(CompoundTag tag) {
        if (tag.contains("boss")) {
            return tag.getString("boss");
        } else if (tag.contains("containedboss")) {
            return mapLegacyBossName(tag.getString("containedboss"));
        }
        return null;
    }

    private static EntityType<?> lookupBossType(ResourceLocation id) {
//? if <1.21 {
        return ForgeRegistries.ENTITY_TYPES.getValue(id);
//?} else {
        return BuiltInRegistries.ENTITY_TYPE.get(id);
//?}
    }

    private static String mapLegacyBossName(String raw) {
        if (raw == null) {
            return null;
        }
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "spider", "spiderboss", "dungeon_spider" ->
                    "theaurorian:dungeon_spider";
            case "moonqueen", "moonqueenboss", "moon_queen" ->
                    "theaurorian:moon_queen";
            case "keeper", "runestonedungeonkeeper", "dungeon_keeper" ->
                    "theaurorian:dungeon_keeper";
            default -> raw.contains(":") ? raw : "theaurorian:" + raw;
        };
    }

    private static ResourceLocation getBossTypeId(EntityType<?> type) {
//? if <1.21 {
        return ForgeRegistries.ENTITY_TYPES.getKey(type);
//?} else {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type);
//?}
    }

    private void saveBossData(CompoundTag tag) {
        if (bossEntity != null) {
            ResourceLocation key = getBossTypeId(bossEntity);
            if (key != null) {
                tag.putString("boss", key.toString());
            }
        }
    }

    @Override
//? if <1.21 {
    protected void saveAdditional(CompoundTag tag) {
//?} else {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
//?}
//? if <1.21 {
        saveBossData(tag);
        super.saveAdditional(tag);
//?} else {
        super.saveAdditional(tag, registries);
        saveBossData(tag);
//?}
    }

    @Override
//? if <1.21 {
    public CompoundTag getUpdateTag() {
        CompoundTag nbt = super.getUpdateTag();
//?} else {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag nbt = super.getUpdateTag(registries);
//?}
//? if <1.21 {
        saveAdditional(nbt);
//?} else {
        this.saveAdditional(nbt, registries);
//?}
        return nbt;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
