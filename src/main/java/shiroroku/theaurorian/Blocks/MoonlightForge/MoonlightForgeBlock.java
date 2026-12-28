package shiroroku.theaurorian.Blocks.MoonlightForge;

//? if <1.21 {
//?} else {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
//? if <1.21 {
import net.minecraft.world.InteractionHand;
//?} else {
//?}
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
//? if <1.21 {
import net.minecraft.world.level.block.EntityBlock;
//?} else {
//?}
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if <1.21 {
import net.minecraftforge.network.NetworkHooks;
//?} else {
//?}
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Blocks.AbstractRotatingBlock;
import shiroroku.theaurorian.Registry.BlockEntityRegistry;
import shiroroku.theaurorian.Util.ModUtil;

//? if <1.21 {
public class MoonlightForgeBlock extends AbstractRotatingBlock implements EntityBlock {
//?} else {
public class MoonlightForgeBlock extends AbstractRotatingBlock {
//?}

//? if <1.21 {
//?} else {
    public static final MapCodec<MoonlightForgeBlock> CODEC = simpleCodec(MoonlightForgeBlock::new);
//?}
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 10, 16);

//? if <1.21 {
    public MoonlightForgeBlock(Properties pProperties) {
        super(pProperties);
//?} else {
    public MoonlightForgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends AbstractRotatingBlock> codec() {
        return CODEC;
//?}
    }

    @Nullable
    @Override
//? if <1.21 {
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new MoonlightForgeBlockEntity(pPos, pState);
//?} else {
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MoonlightForgeBlockEntity(pos, state);
//?}
    }

//? if <1.21 {
//?} else {
    @Nullable
//?}
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> blockEntity) {
        return blockEntity == BlockEntityRegistry.moonlight_forge.get() ? MoonlightForgeBlockEntity::updateCraft : null;
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState state2, boolean b) {
        if (!state.is(state2.getBlock())) {
//?} else {
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
//?}
            ModUtil.dropItemHandlerInWorld(level.getBlockEntity(pos));
//? if <1.21 {
            super.onRemove(state, level, pos, state2, b);
//?} else {
            super.onRemove(state, level, pos, newState, movedByPiston);
//?}
        }
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof MoonlightForgeBlockEntity block) {
                MenuProvider menuProvider = new MenuProvider() {
                    @Override
                    public Component getDisplayName() {
                        return Component.translatable("block.theaurorian.moonlight_forge");
                    }
//?} else {
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MoonlightForgeBlockEntity block) {
            MenuProvider menuProvider = new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("block.theaurorian.moonlight_forge");
                }
//?}

//? if <1.21 {
                    @Override
                    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
                        return new MoonlightForgeMenu(id, pos, playerInventory, player);
                    }
                };
                block.updateClient();
                NetworkHooks.openScreen((ServerPlayer) player, menuProvider, block.getBlockPos());
//?} else {
                @Override
                public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player p) {
                    return new MoonlightForgeMenu(id, pos, playerInventory, p);
                }
            };
            block.updateClient();
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(menuProvider, buf -> buf.writeBlockPos(pos));
//?}
            }
        }
        return InteractionResult.SUCCESS;
    }

//? if <1.21 {

    @SuppressWarnings("deprecation")
//?} else {
//?}
    @Override
//? if <1.21 {
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
//?} else {
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
//?}
        return SHAPE;
    }
//? if <1.21 {

//?} else {
//?}
}
