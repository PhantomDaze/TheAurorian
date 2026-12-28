package shiroroku.theaurorian.Blocks.Crystal;

//? if <1.21 {
//?} else {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
//? if <1.21 {
//?} else {
import net.minecraft.world.level.block.RenderShape;
//?}
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if <1.21 {
//?} else {
import org.jetbrains.annotations.Nullable;
//?}

public class CrystalBlock extends BaseEntityBlock {

//? if <1.21 {
//?} else {
    public static final MapCodec<CrystalBlock> CODEC = simpleCodec(CrystalBlock::new);
//?}
    private static final VoxelShape SHAPE = Block.box(7.0D, 0.0D, 7.0D, 9.0D, 16.0D, 9.0D);

//? if <1.21 {
    public CrystalBlock(Properties pProperties) {
        super(pProperties);
//?} else {
    public CrystalBlock(Properties properties) {
        super(properties);
//?}
    }

    @Override
//? if <1.21 {
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new CrystalBlockEntity(pPos, pState);

//?} else {
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
//?}
    }

//? if <1.21 {
    @SuppressWarnings("deprecation")
//?} else {
    @Nullable
//?}
    @Override
//? if <1.21 {
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
//?} else {
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrystalBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
//?}
        return SHAPE;
    }
}
