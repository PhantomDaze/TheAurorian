package shiroroku.theaurorian.World.Structure;
import shiroroku.theaurorian.Util.ResourceUtil;

import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.21 {
import com.mojang.serialization.MapCodec;
//?} else {
import com.mojang.serialization.Codec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.Registry.StructureRegistry;
import shiroroku.theaurorian.TheAurorian;

import java.util.Optional;

/**
 * Generic single-template structure placed on the surface, used for ruins and
 * the umbra tower. The template location is supplied by the structure JSON.
 */
public class SingleTemplateStructure extends Structure {

//? if >=1.21 {
    public static final MapCodec<SingleTemplateStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    settingsCodec(instance),
                    ResourceLocation.CODEC.fieldOf("template").forGetter(s -> s.template)
            ).apply(instance, SingleTemplateStructure::new));
//?} else {
    public static final Codec<SingleTemplateStructure> CODEC = RecordCodecBuilder.<SingleTemplateStructure>mapCodec(instance ->
            instance.group(
                    settingsCodec(instance),
                    ResourceLocation.CODEC.fieldOf("template").forGetter(s -> s.template)
            ).apply(instance, SingleTemplateStructure::new)).codec();
//?}

//? if 1.20.1 {
    private static final ResourceLocation UMBRA_TERRAIN = null;
    private static final int UMBRA_HEIGHT_OFFSET = 0;
//?} else {
    private static final ResourceLocation UMBRA_TERRAIN = ResourceUtil.id(TheAurorian.MODID, "umbratower/umbratowerterrain");
    private static final int UMBRA_HEIGHT_OFFSET = 3;
//?}
    private static final int UMBRA_TERRAIN_LAYERS = 16;

    private final ResourceLocation template;

    public SingleTemplateStructure(StructureSettings settings, ResourceLocation template) {
        super(settings);
        this.template = template;
    }

    private static boolean isUmbraTower(ResourceLocation template) {
        String path = template.getPath();
        return path.contains("umbratower") && !path.contains("terrain");
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (template.getPath().startsWith("umbratower") && !shiroroku.theaurorian.Config.CommonConfig.enable_umbra_tower.get()) {
            return Optional.empty();
        }
        if (!template.getPath().startsWith("umbratower") && !shiroroku.theaurorian.Config.CommonConfig.enable_ruins.get()) {
            return Optional.empty();
        }
        BlockPos center = new BlockPos(context.chunkPos().getMinBlockX() + 8, 0, context.chunkPos().getMinBlockZ() + 8);
        if (StructurePlacementChecks.isWaterCovered(context, center.getX(), center.getZ())) {
            return Optional.empty();
        }
        int y = context.chunkGenerator().getBaseHeight(center.getX(), center.getZ(), Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        // Upstream Umbra tower sits a few blocks above surface grass
        if (isUmbraTower(template)) {
            y += UMBRA_HEIGHT_OFFSET;
        }
        BlockPos pos = new BlockPos(center.getX(), y, center.getZ());
        Rotation rotation = Rotation.getRandom(context.random());
        return Optional.of(new GenerationStub(pos, builder -> builder.addPiece(new SingleTemplatePiece(context.structureTemplateManager(), pos, template, rotation))));
    }

    @Override
    public StructureType<?> type() {
        return StructureRegistry.SINGLE_TEMPLATE_TYPE.get();
    }

    public static class SingleTemplatePiece extends StructurePiece {

        private final BlockPos pos;
        private final ResourceLocation template;
        private final Rotation rotation;
        private StructureTemplate loaded;
        private StructureTemplate terrain;

        public SingleTemplatePiece(StructureTemplateManager manager, BlockPos pos, ResourceLocation template, Rotation rotation) {
            super(StructureRegistry.SINGLE_TEMPLATE_PIECE.get(), 0, makeBox(pos, template, manager, rotation));
            this.pos = pos;
            this.template = template;
            this.rotation = rotation;
            this.loaded = manager.get(template).orElse(null);
            this.terrain = loadTerrain(manager, template);
        }

        private static StructureTemplate loadTerrain(StructureTemplateManager manager, ResourceLocation template) {
//? if 1.20.1 {
            return null;
//?} else {
            return isUmbraTower(template) ? manager.get(UMBRA_TERRAIN).orElse(null) : null;
//?}
        }

        private static BoundingBox makeBox(BlockPos pos, ResourceLocation template, StructureTemplateManager manager, Rotation rotation) {
            StructureTemplate loaded = manager.get(template).orElse(null);
//? if 1.20.1 {
            if (loaded == null) {
                return new BoundingBox(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 16, pos.getY() + 32, pos.getZ() + 16);
            }
            BoundingBox box = loaded.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), pos);
            return new BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
//?} else {
            int minY = isUmbraTower(template) ? pos.getY() - UMBRA_TERRAIN_LAYERS : pos.getY();
            if (loaded == null) {
                return new BoundingBox(pos.getX(), minY, pos.getZ(), pos.getX() + 16, pos.getY() + 32, pos.getZ() + 16);
            }
            BoundingBox box = loaded.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), pos);
            return new BoundingBox(box.minX(), Math.min(box.minY(), minY), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
//?}
        }

        public static SingleTemplatePiece load(StructurePieceSerializationContext context, CompoundTag tag) {
            BlockPos pos = new BlockPos(tag.getInt("posX"), tag.getInt("posY"), tag.getInt("posZ"));
            ResourceLocation template = ResourceUtil.parse(tag.getString("template"));
            Rotation rotation = Rotation.valueOf(tag.getString("rot"));
            return new SingleTemplatePiece(context.structureTemplateManager(), pos, template, rotation);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putInt("posX", pos.getX());
            tag.putInt("posY", pos.getY());
            tag.putInt("posZ", pos.getZ());
            tag.putString("template", template.toString());
            tag.putString("rot", rotation.name());
        }

        @Override
        public void postProcess(WorldGenLevel level, net.minecraft.world.level.StructureManager structureManager, ChunkGenerator chunkGen, RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            if (loaded == null) {
                return;
            }
            // Clip to the generating chunk BB so multi-chunk templates place fully.
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(rotation)
                    .setRandom(random)
                    .setBoundingBox(box)
                    .addProcessor(IgnoreBlockStructureProcessor.AURORIAN_STONE);
            BoundingBox templateBox = loaded.getBoundingBox(settings, this.pos);
            if (templateBox.intersects(box)) {
                loaded.placeInWorld(level, this.pos, this.pos, settings, random, 2);
                populateChests(level, settings, random, box);
            }

            // Umbra: stack terrain filler under the tower (upstream 16 layers, replace air only via empty processors)
            if (terrain != null) {
                StructurePlaceSettings terrainSettings = new StructurePlaceSettings()
                        .setRotation(Rotation.NONE)
                        .setRandom(random)
                        .setBoundingBox(box);
                for (int i = 1; i <= UMBRA_TERRAIN_LAYERS; i++) {
                    BlockPos at = this.pos.below(i);
                    BoundingBox terrainBox = terrain.getBoundingBox(terrainSettings, at);
                    if (terrainBox.intersects(box)) {
                        terrain.placeInWorld(level, at, at, terrainSettings, random, 2);
                    }
                }
            }
        }

        private static BlockPos infoPos(StructureTemplate.StructureBlockInfo info) {
//? if 1.19.2 {
            return info.pos;
//?} else {
            return info.pos();
//?}
        }

        private static CompoundTag infoNbt(StructureTemplate.StructureBlockInfo info) {
//? if 1.19.2 {
            return info.nbt;
//?} else {
            return info.nbt();
//?}
        }

        private void populateChests(WorldGenLevel level, StructurePlaceSettings settings, RandomSource random, BoundingBox box) {
//? if >=1.21 {
            var lootKey = net.minecraft.resources.ResourceKey.create(
                    net.minecraft.core.registries.Registries.LOOT_TABLE,
                    ResourceUtil.id(TheAurorian.MODID, "chests/ruins/common"));
//?} else {
            ResourceLocation lootKey = ResourceUtil.id(TheAurorian.MODID, "chests/ruins/common");
//?}
            for (StructureTemplate.StructureBlockInfo info : loaded.filterBlocks(this.pos, settings, Blocks.STRUCTURE_BLOCK)) {
                if (!box.isInside(infoPos(info))) {
                    continue;
                }
                CompoundTag infoTag = infoNbt(info);
                String metadata = infoTag == null ? "" : infoTag.getString("metadata");
                if (!metadata.isEmpty() && !metadata.startsWith("chest")) {
                    continue;
                }
                level.setBlock(infoPos(info), Blocks.AIR.defaultBlockState(), 3);
                BlockEntity below = level.getBlockEntity(infoPos(info).below());
                if (below instanceof ChestBlockEntity chest) {
                    chest.setLootTable(lootKey, random.nextLong());
                } else if (level.getBlockEntity(infoPos(info)) instanceof ChestBlockEntity chest) {
                    chest.setLootTable(lootKey, random.nextLong());
                }
            }
            // 结构里的箱子已改为静木箱，过滤时两种箱子都要匹配
            for (Block chestBlock : new Block[]{Blocks.CHEST, BlockRegistry.silentwood_chest.get()}) {
                for (StructureTemplate.StructureBlockInfo info : loaded.filterBlocks(this.pos, settings, chestBlock)) {
//? if >=1.21 {
                    if (box.isInside(infoPos(info)) && level.getBlockEntity(infoPos(info)) instanceof ChestBlockEntity chest && chest.getLootTable() == null) {
//?} else {
                    if (box.isInside(infoPos(info)) && level.getBlockEntity(infoPos(info)) instanceof ChestBlockEntity chest) {
//?}
                        chest.setLootTable(lootKey, random.nextLong());
                    }
                }
            }
//? if >=1.21 {
            // Join adjacent single chests into large (double) chests (template states are single).
            StructureChests.connectChests(level, StructureChests.templateBox(loaded, rotation, this.pos));
//?}
        }
    }
}
