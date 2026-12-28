//? if 1.19.2 {
package shiroroku.theaurorian.World.Structure;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.Registry.StructureRegistry;

import java.util.function.Supplier;

/** Skips Aurorian stone marker blocks while preserving the existing terrain. */
public class IgnoreBlockStructureProcessor extends StructureProcessor {

    public static final Codec<IgnoreBlockStructureProcessor> CODEC = Codec.unit(IgnoreBlockStructureProcessor::new);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE =
            new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), false);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE_CLEAR_FLUID =
            new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), true);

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
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos pos, BlockPos pivot,
                                                               StructureTemplate.StructureBlockInfo original,
                                                               StructureTemplate.StructureBlockInfo modified,
                                                               StructurePlaceSettings settings) {
        Block ignoredBlock = ignored.get();
        if (ignoredBlock != null && modified.state.is(ignoredBlock)) {
            if (replaceFluids && !level.getFluidState(modified.pos).isEmpty()) {
                return modified;
            }
            return null;
        }
        return modified;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureRegistry.IGNORE_BLOCK.get();
    }
}
//?} else if 1.20.1 {
package shiroroku.theaurorian.World.Structure;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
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

    public static final Codec<IgnoreBlockStructureProcessor> CODEC = Codec.unit(IgnoreBlockStructureProcessor::new);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE = new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get());
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE_CLEAR_FLUID = new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), true);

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
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader pLevel, BlockPos pPos, BlockPos pPivot, StructureTemplate.StructureBlockInfo pOriginalInfo, StructureTemplate.StructureBlockInfo pModifiedInfo, StructurePlaceSettings pSettings) {
        Block ignoredBlock = ignored.get();
        if (ignoredBlock != null && pModifiedInfo.state().is(ignoredBlock)) {
            if (replaceFluids && !pLevel.getFluidState(pModifiedInfo.pos()).isEmpty()) {
                return pModifiedInfo;
            }
            return null;
        }
        return pModifiedInfo;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureRegistry.IGNORE_BLOCK.get();
    }
}
//?} else {
package shiroroku.theaurorian.World.Structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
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
 *
 * The fluid-clearing variant is used by Darkstone Dungeon because an ignored
 * marker otherwise preserves modern aquifer or lake fluid inside the dungeon.
 */
public class IgnoreBlockStructureProcessor extends StructureProcessor {

    public static final MapCodec<IgnoreBlockStructureProcessor> CODEC = MapCodec.unit(IgnoreBlockStructureProcessor::new);
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE = new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get());
    public static final IgnoreBlockStructureProcessor AURORIAN_STONE_CLEAR_FLUID =
            new IgnoreBlockStructureProcessor(() -> BlockRegistry.aurorian_stone.get(), true);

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
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader pLevel, BlockPos pPos, BlockPos pPivot, StructureTemplate.StructureBlockInfo pOriginalInfo, StructureTemplate.StructureBlockInfo pModifiedInfo, StructurePlaceSettings pSettings) {
        Block ignoredBlock = ignored.get();
        if (ignoredBlock != null && pModifiedInfo.state().is(ignoredBlock)) {
            if (replaceFluids && !pLevel.getFluidState(pModifiedInfo.pos()).isEmpty()) {
                return pModifiedInfo;
            }
            return null;
        }
        return pModifiedInfo;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureRegistry.IGNORE_BLOCK.get();
    }
}
//?}
