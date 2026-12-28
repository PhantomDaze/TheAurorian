package shiroroku.theaurorian.World.Structure;

//? if <1.21 {
import com.mojang.serialization.Codec;
//?} else {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
//? if 1.20.1 {
import net.minecraft.world.level.block.state.BlockState;
//?} else {
//?}
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.Registry.StructureRegistry;

import java.util.function.Supplier;

/**
 * Skips template blocks that equal the ignored block, leaving existing terrain
 * in place. Replicates 1.12 {@code PlacementSettings.setReplacedBlock}.
 */
public class IgnoreBlockStructureProcessor extends StructureProcessor {

//? if 1.19.2 {
    public static final Codec<IgnoreBlockStructureProcessor> CODEC = Codec.unit(IgnoreBlockStructureProcessor::new);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE =
            new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), false);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE_CLEAR_FLUID =
            new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), true);
//?} else if 1.20.1 {
    public static final Codec<IgnoreBlockStructureProcessor> CODEC = Codec.unit(IgnoreBlockStructureProcessor::new);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE = new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get());
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE_CLEAR_FLUID = new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), true);
//?} else {
    public static final MapCodec<IgnoreBlockStructureProcessor> CODEC = MapCodec.unit(IgnoreBlockStructureProcessor::new);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE = new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get());
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE_CLEAR_FLUID =
            new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), true);
//?}

    private final Supplier<Block> ignored;
    private final boolean replaceFluids;

    public IgnoreBlockStructureProcessor() {
        this(() -> null, false);
    }

    public IgnoreBlockStructureProcessor(Supplier<Block> ignored) {
        this(ignored, false);
    }

    private IgnoreBlockStructureProcessor(Supplier<Block> ignored, boolean replaceFluids) {
        this.ignored = ignored;
        this.replaceFluids = replaceFluids;
    }

    @Nullable
    @Override
//? if 1.19.2 {
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos pos, BlockPos pivot,
                                                               StructureTemplate.StructureBlockInfo original,
                                                               StructureTemplate.StructureBlockInfo modified,
                                                               StructurePlaceSettings settings) {
//?} else {
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader pLevel, BlockPos pPos, BlockPos pPivot, StructureTemplate.StructureBlockInfo pOriginalInfo, StructureTemplate.StructureBlockInfo pModifiedInfo, StructurePlaceSettings pSettings) {
//?}
        Block ignoredBlock = ignored.get();
//? if 1.19.2 {
        if (ignoredBlock != null && modified.state.is(ignoredBlock)) {
            if (replaceFluids && !level.getFluidState(modified.pos).isEmpty()) {
                return modified;
//?} else {
        if (ignoredBlock != null && pModifiedInfo.state().is(ignoredBlock)) {
            if (replaceFluids && !pLevel.getFluidState(pModifiedInfo.pos()).isEmpty()) {
                return pModifiedInfo;
//?}
            }
            return null;
        }
//? if 1.19.2 {
        return modified;
//?} else {
        return pModifiedInfo;
//?}
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureRegistry.IGNORE_BLOCK.get();
    }
}
