package shiroroku.theaurorian.Blocks.BossSpawner;

//? if <1.21 {
//?} else {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
//? if <1.21 {
import net.minecraft.world.InteractionResult;
//?} else {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
//? if <1.21 {
import net.minecraft.world.level.BlockGetter;
//?} else {
//?}
import net.minecraft.world.level.Level;
//? if <1.21 {
//?} else {
import net.minecraft.world.level.LevelReader;
//?}
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Registry.BlockEntityRegistry;

public class BossSpawnerBlock extends BaseEntityBlock {

//? if <1.21 {
    public BossSpawnerBlock(Properties pProperties) {
        super(pProperties);
//?} else {
    public static final MapCodec<BossSpawnerBlock> CODEC = simpleCodec(BossSpawnerBlock::new);

    public BossSpawnerBlock(Properties properties) {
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
        if (pPlayer.getItemInHand(pHand).getItem() instanceof SpawnEggItem eggItem) {
            BossSpawnerBlockEntity spawner = (BossSpawnerBlockEntity) pLevel.getBlockEntity(pPos);
            spawner.setBoss(eggItem.getType(pPlayer.getItemInHand(pHand).getTag()));
            return InteractionResult.SUCCESS;
//?} else {
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof SpawnEggItem eggItem) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof BossSpawnerBlockEntity spawner) {
                spawner.setBoss(eggItem.getType(stack));
            }
            return ItemInteractionResult.SUCCESS;
//?}
        }
//? if <1.21 {

        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
//?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
//?}
    }

    @Nullable
    @Override
//? if <1.21 {
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new BossSpawnerBlockEntity(pPos, pState);
//?} else {
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BossSpawnerBlockEntity(pos, state);
//?}
    }

    @Nullable
    @Override
//? if <1.21 {
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> blockEntity) {
//?} else {
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntity) {
//?}
        return blockEntity == BlockEntityRegistry.boss_spawner.get() ? BossSpawnerBlockEntity::tick : null;
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public ItemStack getCloneItemStack(BlockGetter pLevel, BlockPos pPos, BlockState pState) {
//?} else {
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
//?}
        return ItemStack.EMPTY;
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public RenderShape getRenderShape(BlockState pState) {
//?} else {
    protected RenderShape getRenderShape(BlockState state) {
//?}
        return RenderShape.MODEL;
    }
//? if <1.21 {

//?} else {
//?}
}
