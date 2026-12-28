package shiroroku.theaurorian.World.Structure;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if >=1.21 {
import com.mojang.serialization.MapCodec;
//?} else {
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Moon Temple: floating island temple with a spiral path to the surface.
 * Replicates the 1.12 MoonTempleWorldGenerator layout (center, two towers,
 * courtyard, back parkour room, terrain, islands and spiral path).
 */
public class MoonTempleStructure extends Structure {

//? if >=1.21 {
    public static final MapCodec<MoonTempleStructure> CODEC = simpleCodec(MoonTempleStructure::new);
//?} else {
    public static final Codec<MoonTempleStructure> CODEC = RecordCodecBuilder.<MoonTempleStructure>mapCodec(instance ->
            instance.group(settingsCodec(instance)).apply(instance, MoonTempleStructure::new)).codec();
//?}

    private static final int TEMPLE_HEIGHT = 200;
    private static final int FLOATING_ISLAND_DROP = 27;

    public MoonTempleStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!shiroroku.theaurorian.Config.CommonConfig.enable_moon_temple.get()) {
            return Optional.empty();
        }
        BlockPos center = new BlockPos(context.chunkPos().getMinBlockX() + 8, TEMPLE_HEIGHT, context.chunkPos().getMinBlockZ() + 8);
        List<Slot> slots = computeSlots(center, RandomSource.create(context.seed()));
        return Optional.of(new GenerationStub(center, builder -> builder.addPiece(new MoonTemplePiece(context.structureTemplateManager(), slots))));
    }

    @Override
    public StructureType<?> type() {
        return StructureRegistry.MOON_TEMPLE_TYPE.get();
    }

    private static List<Slot> computeSlots(BlockPos center, RandomSource random) {
        List<Slot> slots = new ArrayList<>();
        int cx = center.getX();
        int cy = center.getY();
        int cz = center.getZ();

        // Source offsets are converted from the upstream anchor convention.
        // Therefore source world origins are anchor - offset * 16; template
        // names such as left/right must not be interpreted as screen sides.
        add(slots, "moontemple/moontemplev2_center", Rotation.NONE, cx, cy, cz);
        add(slots, "moontemple/moontemplev2_left", Rotation.NONE, cx + 16, cy, cz); // offset (-1,0)
        add(slots, "moontemple/moontemplev2_right", Rotation.NONE, cx - 16, cy, cz); // offset (1,0)
        add(slots, "moontemple/moontemplev2_courtyard", Rotation.NONE, cx, cy, cz - 16); // offset (0,1)
        add(slots, "moontemple/moontemplev2_courtyardl", Rotation.NONE, cx + 16, cy, cz - 16); // offset (-1,1)
        add(slots, "moontemple/moontemplev2_courtyardr", Rotation.NONE, cx - 16, cy, cz - 16); // offset (1,1)
        add(slots, "moontemple/moontemplev2_room", Rotation.NONE, cx, cy, cz + 16); // offset (0,-1)

        // Terrain exists below the center, both towers, courtyard, and room.
        add(slots, "moontemple/moontemple_terrain", Rotation.NONE, cx, cy - 12, cz);
        add(slots, "moontemple/moontemple_terrain", Rotation.NONE, cx + 16, cy - 12, cz);
        add(slots, "moontemple/moontemple_terrain", Rotation.NONE, cx - 16, cy - 12, cz);
        add(slots, "moontemple/moontemple_terrain", Rotation.NONE, cx, cy - 12, cz - 16);
        add(slots, "moontemple/moontemple_terrain", Rotation.NONE, cx, cy - 12, cz + 16);

        // floating islands
        int[][] islands = {{16, 48}, {-16, 48}, {16, -48}, {-16, -48}, {48, 16}, {48, -16}, {-48, 16}, {-48, -16}};
        for (int[] island : islands) {
            slots.add(new Slot(ResourceUtil.parse("theaurorian:moontemple/moontemple_island"), Rotation.NONE,
                    new BlockPos(cx + island[0], cy - FLOATING_ISLAND_DROP - random.nextInt(10), cz + island[1])));
        }

        // Exact upstream spiral path, with source offsets converted to anchor
        // world coordinates. The +15 coordinates are rotation compensation.
        int yoffset = 7;
        int h = cy - 1;
        add(slots, "moontemple/moontemple_path_turn", Rotation.NONE, cx, h - yoffset, cz - 32);
        add(slots, "moontemple/moontemple_path_straight", Rotation.NONE, cx, h - yoffset * 17, cz - 32);
        add(slots, "moontemple/moontemple_path_straight", Rotation.NONE, cx - 16, h - yoffset * 2, cz - 32);
        add(slots, "moontemple/moontemple_path_straight", Rotation.NONE, cx - 16, h - yoffset * 18, cz - 32);
        add(slots, "moontemple/moontemple_path_turn", Rotation.COUNTERCLOCKWISE_90, cx - 32, h - yoffset * 3, cz - 17);
        add(slots, "moontemple/moontemple_path_straight", Rotation.COUNTERCLOCKWISE_90, cx - 32, h - yoffset * 4, cz - 1);
        add(slots, "moontemple/moontemple_path_straight", Rotation.COUNTERCLOCKWISE_90, cx - 32, h - yoffset * 5, cz + 15);
        add(slots, "moontemple/moontemple_path_straight", Rotation.COUNTERCLOCKWISE_90, cx - 32, h - yoffset * 6, cz + 31);
        add(slots, "moontemple/moontemple_path_turn", Rotation.CLOCKWISE_180, cx - 17, h - yoffset * 7, cz + 47);
        add(slots, "moontemple/moontemple_path_straight", Rotation.CLOCKWISE_180, cx - 1, h - yoffset * 8, cz + 47);
        add(slots, "moontemple/moontemple_path_straight", Rotation.CLOCKWISE_180, cx + 15, h - yoffset * 9, cz + 47);
        add(slots, "moontemple/moontemple_path_straight", Rotation.CLOCKWISE_180, cx + 31, h - yoffset * 10, cz + 47);
        add(slots, "moontemple/moontemple_path_turn", Rotation.CLOCKWISE_90, cx + 47, h - yoffset * 11, cz + 32);
        add(slots, "moontemple/moontemple_path_straight", Rotation.CLOCKWISE_90, cx + 47, h - yoffset * 12, cz + 16);
        add(slots, "moontemple/moontemple_path_straight", Rotation.CLOCKWISE_90, cx + 47, h - yoffset * 13, cz);
        add(slots, "moontemple/moontemple_path_straight", Rotation.CLOCKWISE_90, cx + 47, h - yoffset * 14, cz - 16);
        add(slots, "moontemple/moontemple_path_turn", Rotation.NONE, cx + 32, h - yoffset * 15, cz - 32);
        add(slots, "moontemple/moontemple_path_straight", Rotation.NONE, cx + 16, h - yoffset * 16, cz - 32);

        return slots;
    }

    private static void add(List<Slot> slots, String name, Rotation rot, int ax, int ay, int az) {
        slots.add(new Slot(ResourceUtil.parse("theaurorian:" + name), rot, new BlockPos(ax, ay, az)));
    }

    private static BoundingBox boundingBoxOf(StructureTemplateManager manager, List<Slot> slots) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (Slot slot : slots) {
            StructureTemplate template = manager.get(slot.templateId).orElse(null);
            BoundingBox box = template == null
                    ? new BoundingBox(slot.pos.getX(), slot.pos.getY(), slot.pos.getZ(), slot.pos.getX() + 16, slot.pos.getY() + 16, slot.pos.getZ() + 16)
                    : template.getBoundingBox(new StructurePlaceSettings().setRotation(slot.rotation), slot.pos);
            minX = Math.min(minX, box.minX());
            minY = Math.min(minY, box.minY());
            minZ = Math.min(minZ, box.minZ());
            maxX = Math.max(maxX, box.maxX());
            maxY = Math.max(maxY, box.maxY());
            maxZ = Math.max(maxZ, box.maxZ());
        }
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static class MoonTemplePiece extends StructurePiece {
        private final List<Slot> slots;

        public MoonTemplePiece(StructureTemplateManager manager, List<Slot> slots) {
            super(StructureRegistry.MOON_TEMPLE_PIECE.get(), 0, boundingBoxOf(manager, slots));
            this.slots = slots;
            for (Slot slot : slots) {
                slot.template = manager.get(slot.templateId).orElse(null);
            }
        }

        public static MoonTemplePiece load(StructurePieceSerializationContext context, CompoundTag tag) {
            List<Slot> slots = new ArrayList<>();
            for (int i = 0; tag.contains("slot" + i); i++) {
                CompoundTag st = tag.getCompound("slot" + i);
                Slot slot = new Slot(ResourceUtil.parse(st.getString("template")), Rotation.valueOf(st.getString("rot")),
                        new BlockPos(st.getInt("posX"), st.getInt("posY"), st.getInt("posZ")));
                slots.add(slot);
            }
            return new MoonTemplePiece(context.structureTemplateManager(), slots);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            for (int i = 0; i < slots.size(); i++) {
                Slot slot = slots.get(i);
                CompoundTag st = new CompoundTag();
                st.putString("template", slot.templateId.toString());
                st.putString("rot", slot.rotation.name());
                st.putInt("posX", slot.pos.getX());
                st.putInt("posY", slot.pos.getY());
                st.putInt("posZ", slot.pos.getZ());
                tag.put("slot" + i, st);
            }
        }

        @Override
        public void postProcess(WorldGenLevel level, net.minecraft.world.level.StructureManager structureManager, ChunkGenerator chunkGen, RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
            for (Slot slot : slots) {
                if (slot.template == null) {
                    continue;
                }
                // Clip to current chunk BB — origin-chunk gating left half of multi-chunk templates empty.
                StructurePlaceSettings settings = new StructurePlaceSettings()
                        .setRotation(slot.rotation)
                        .setRandom(random)
                        .setBoundingBox(box)
                        .addProcessor(IgnoreBlockStructureProcessor.AURORIAN_STONE);
                BoundingBox templateBox = slot.template.getBoundingBox(settings, slot.pos);
                if (!templateBox.intersects(box)) {
                    continue;
                }
                slot.template.placeInWorld(level, slot.pos, slot.pos, settings, random, 2);
                populateChests(level, slot, settings, random, box);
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

        private void populateChests(WorldGenLevel level, Slot slot, StructurePlaceSettings settings, RandomSource random, BoundingBox box) {
            if (slot.template == null) {
                return;
            }
//? if <1.21 {
            Set<BlockPos> looted = new HashSet<>();
//?}
            for (StructureTemplate.StructureBlockInfo info : slot.template.filterBlocks(slot.pos, settings, Blocks.STRUCTURE_BLOCK)) {
                if (!box.isInside(infoPos(info))) {
                    continue;
                }
                CompoundTag infoTag = infoNbt(info);
                String metadata = infoTag != null ? infoTag.getString("metadata") : "";
                String loot = switch (metadata) {
                    case "chest_low" -> "theaurorian:chests/moontemple/low";
                    case "chest_med" -> "theaurorian:chests/moontemple/med";
//? if >=1.21 {
                    case "chest" -> "theaurorian:chests/moontemple/med";
//?}
                    case "chest_high" -> "theaurorian:chests/moontemple/high";
                    default -> null;
                };
                if (loot == null) {
                    continue;
                }
                level.setBlock(infoPos(info), Blocks.AIR.defaultBlockState(), 3);
//? if >=1.21 {
                var lootKey = net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.LOOT_TABLE,
                        ResourceUtil.parse(loot));
//?} else {
                ResourceLocation lootKey = ResourceUtil.parse(loot);
//?}
                BlockEntity below = level.getBlockEntity(infoPos(info).below());
                if (below instanceof ChestBlockEntity chest) {
                    chest.setLootTable(lootKey, random.nextLong());
//? if <1.21 {
                    looted.add(infoPos(info).below());
//?}
                } else if (level.getBlockEntity(infoPos(info)) instanceof ChestBlockEntity chest) {
                    chest.setLootTable(lootKey, random.nextLong());
//? if <1.21 {
                    looted.add(infoPos(info));
//?}
                }
            }
            // 结构里的箱子已改为静木箱，过滤时两种箱子都要匹配
            for (Block chestBlock : new Block[]{Blocks.CHEST, BlockRegistry.silentwood_chest.get()}) {
                for (StructureTemplate.StructureBlockInfo info : slot.template.filterBlocks(slot.pos, settings, chestBlock)) {
//? if >=1.21 {
                    if (box.isInside(infoPos(info)) && level.getBlockEntity(infoPos(info)) instanceof ChestBlockEntity chest && chest.getLootTable() == null) {
                        chest.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, ResourceUtil.parse("theaurorian:chests/moontemple/med")), random.nextLong());
                    }
//?} else {
                    if (box.isInside(infoPos(info)) && !looted.contains(infoPos(info)) && level.getBlockEntity(infoPos(info)) instanceof ChestBlockEntity chest) {
                        chest.setLootTable(ResourceUtil.parse("theaurorian:chests/moontemple/med"), random.nextLong());
                    }
//?}
                }
            }
//? if >=1.21 {
            // Join adjacent single chests into large (double) chests (template states are single).
            StructureChests.connectChests(level, StructureChests.templateBox(slot.template, slot.rotation, slot.pos));
//?}
        }
    }

    private static class Slot {
        final ResourceLocation templateId;
        final Rotation rotation;
        final BlockPos pos;
        StructureTemplate template;

        Slot(ResourceLocation templateId, Rotation rotation, BlockPos pos) {
            this.templateId = templateId;
            this.rotation = rotation;
            this.pos = pos;
        }
    }
}
