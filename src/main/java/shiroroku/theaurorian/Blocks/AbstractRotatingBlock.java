package shiroroku.theaurorian.Blocks;

//? if <1.21 {
//?} else {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
//? if <1.21 {
import net.minecraft.world.level.block.*;
//?} else {
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
//?}
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

//? if <1.21 {
@SuppressWarnings("deprecation")
//?} else {
//?}
public abstract class AbstractRotatingBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

//? if <1.21 {
    protected AbstractRotatingBlock(Properties pProperties) {
        super(pProperties);
//?} else {
    protected AbstractRotatingBlock(Properties properties) {
        super(properties);
//?}
        this.registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
//? if <1.21 {
    public RenderShape getRenderShape(BlockState pState) {
//?} else {
    protected abstract MapCodec<? extends AbstractRotatingBlock> codec();

    @Override
    protected RenderShape getRenderShape(BlockState state) {
//?}
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
//? if <1.21 {
    public BlockState rotate(BlockState state, Rotation rotation) {
//?} else {
    protected BlockState rotate(BlockState state, Rotation rotation) {
//?}
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
//? if <1.21 {
    public BlockState mirror(BlockState state, Mirror mirror) {
//?} else {
    protected BlockState mirror(BlockState state, Mirror mirror) {
//?}
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> definition) {
        definition.add(FACING);
    }
}
