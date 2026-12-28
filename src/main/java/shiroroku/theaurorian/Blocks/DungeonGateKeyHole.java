package shiroroku.theaurorian.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
//? if <1.21 {
//?} else {
import net.minecraft.server.level.ServerLevel;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
//? if <1.21 {
import net.minecraft.world.InteractionResult;
//?} else {
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import shiroroku.theaurorian.DataGen.DataGenBlocksTags;
import shiroroku.theaurorian.Registry.ItemRegistry;
import shiroroku.theaurorian.Util.ModUtil;

import java.util.function.Supplier;

public class DungeonGateKeyHole extends Block {

    private static final int radius = 3;
    private static final double pick_failure_chance = 0.66;
    private final Supplier<Item> key;
    private final boolean can_lockpick;

//? if <1.21 {
    public DungeonGateKeyHole(Supplier<Item> key, Properties pProperties) {
        this(key, pProperties, false);
//?} else {
    public DungeonGateKeyHole(Supplier<Item> key, Properties properties) {
        this(key, properties, false);
//?}
    }

//? if <1.21 {
    public DungeonGateKeyHole(Supplier<Item> key, Properties pProperties, Boolean can_lockpick) {
        super(pProperties);
//?} else {
    public DungeonGateKeyHole(Supplier<Item> key, Properties properties, Boolean can_lockpick) {
        super(properties);
//?}
        this.can_lockpick = can_lockpick;
        this.key = key;
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        ItemStack usedItem = pPlayer.getItemInHand(InteractionHand.MAIN_HAND);
//?} else {
    protected ItemInteractionResult useItemOn(ItemStack usedItem, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
//?}
        boolean hasItem = (can_lockpick && usedItem.is(ItemRegistry.lockpicks.get())) || usedItem.is(key.get());
        if (!hasItem) {
            if (can_lockpick) {
//? if <1.21 {
                pPlayer.displayClientMessage(Component.translatable("string.theaurorian.gate_key_lockpick"), true);
//?} else {
                player.displayClientMessage(Component.translatable("string.theaurorian.gate_key_lockpick"), true);
//?}
            } else {
//? if <1.21 {
                pPlayer.displayClientMessage(Component.translatable("string.theaurorian.gate_key"), true);
//?} else {
                player.displayClientMessage(Component.translatable("string.theaurorian.gate_key"), true);
//?}
            }
//? if <1.21 {
            return InteractionResult.PASS;
//?} else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
//?}
        }

//? if <1.21 {
        if (!pLevel.isClientSide()) {
            usedItem.hurtAndBreak(1, pPlayer, (player) -> player.broadcastBreakEvent(InteractionHand.MAIN_HAND));
//?} else {
        if (!level.isClientSide()) {
            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            usedItem.hurtAndBreak(1, player, slot);
//?}

            // Pick chance
            if (can_lockpick && usedItem.is(ItemRegistry.lockpicks.get())) {
//? if <1.21 {
                if (ModUtil.randomChanceOf(pPlayer.getRandom(), pick_failure_chance)) {
                    return InteractionResult.FAIL;
//?} else {
                if (ModUtil.randomChanceOf(player.getRandom(), pick_failure_chance)) {
                    return ItemInteractionResult.FAIL;
//?}
                }
            }

            // Break gates
            for (int y = -radius; y <= radius; y++) {
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
//? if <1.21 {
                        BlockPos posx = pPos.offset(x, y, z);
                        if (pLevel.getBlockState(posx).is(DataGenBlocksTags.DUNGEON_GATES)) {
                            pLevel.destroyBlock(posx, false);
//?} else {
                        BlockPos p = pos.offset(x, y, z);
                        if (level.getBlockState(p).is(DataGenBlocksTags.DUNGEON_GATES)) {
                            level.destroyBlock(p, false);
//?}
                        }
                    }
                }
            }

//? if <1.21 {
            pLevel.playSound(null, pPos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 1);
            pLevel.destroyBlock(pPos, false);
//?} else {
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 1);
            level.destroyBlock(pos, false);
//?}
        }
//? if <1.21 {
        return InteractionResult.sidedSuccess(pLevel.isClientSide());
//?} else {
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
//?}
    }
}
