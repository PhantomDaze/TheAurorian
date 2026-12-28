package shiroroku.theaurorian.Blocks.AurorianFurnace;

//? if <1.21 {
//?} else {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21 {
//?} else {
import org.jetbrains.annotations.Nullable;
//?}
import shiroroku.theaurorian.Registry.BlockEntityRegistry;

public class AurorianFurnaceBlock extends AbstractFurnaceBlock {

//? if <1.21 {
    public AurorianFurnaceBlock(Properties pProperties) {
        super(pProperties);
//?} else {
    public static final MapCodec<AurorianFurnaceBlock> CODEC = simpleCodec(AurorianFurnaceBlock::new);

    public AurorianFurnaceBlock(Properties properties) {
        super(properties);
//?}
    }

    @Override
//? if <1.21 {
    protected void openContainer(Level pLevel, BlockPos pPos, Player pPlayer) {
        pPlayer.openMenu((MenuProvider) pLevel.getBlockEntity(pPos));
//?} else {
    protected MapCodec<? extends AbstractFurnaceBlock> codec() {
        return CODEC;
//?}
    }

    @Override
//? if <1.21 {
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new AurorianFurnaceBlockEntity(pPos, pState);
//?} else {
    protected void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof MenuProvider provider) {
            player.openMenu(provider);
        }
//?}
    }

    @Override
//? if <1.21 {
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        return createFurnaceTicker(pLevel, pBlockEntityType, BlockEntityRegistry.aurorian_furnace.get());
//?} else {
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AurorianFurnaceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createFurnaceTicker(level, type, BlockEntityRegistry.aurorian_furnace.get());
//?}
    }
}
