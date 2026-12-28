package shiroroku.theaurorian.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
//? if <1.21 {
import net.minecraft.world.InteractionResult;
//?} else {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import shiroroku.theaurorian.DataGen.DataGenItemsTags;
import shiroroku.theaurorian.Portal.AurorianPortalShape;

import java.util.Optional;

public class AurorianPortalFrame extends Block {

//? if <1.21 {
    public AurorianPortalFrame(Properties pProperties) {
        super(pProperties);
//?} else {
    public AurorianPortalFrame(Properties properties) {
        super(properties);
//?}
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        ItemStack usedItem = pPlayer.getItemInHand(pHand);
//?} else {
    protected ItemInteractionResult useItemOn(ItemStack usedItem, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
//?}
        if (usedItem.is(DataGenItemsTags.PORTAL_LIGHTERS)) {
//? if <1.21 {
            BlockPos placePos = pPos.relative(pHit.getDirection());
            Optional<AurorianPortalShape> optional = AurorianPortalShape.findEmptyPortalShape(pLevel, placePos, Direction.Axis.X);
//?} else {
            BlockPos placePos = pos.relative(hit.getDirection());
            Optional<AurorianPortalShape> optional = AurorianPortalShape.findEmptyPortalShape(level, placePos, Direction.Axis.X);
//?}
            if (optional.isPresent()) {
//? if <1.21 {
                pLevel.playSound(pPlayer, pPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, pLevel.getRandom().nextFloat() * 0.4F + 0.8F);
                //usedItem.hurtAndBreak(1, pPlayer, (player) -> player.broadcastBreakEvent(pHand));
//?} else {
                level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
//?}
                optional.get().createPortalBlocks();
//? if <1.21 {
                return InteractionResult.sidedSuccess(pLevel.isClientSide());
//?} else {
                return ItemInteractionResult.sidedSuccess(level.isClientSide());
//?}
            }
        }
//? if <1.21 {
        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
//?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
//?}
    }
}
