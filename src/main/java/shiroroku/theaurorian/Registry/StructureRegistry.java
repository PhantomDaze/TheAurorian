package shiroroku.theaurorian.Registry;

//? if 1.19.2 {
import net.minecraft.core.Registry;
//?} else if 1.20.1 {
import net.minecraft.core.registries.Registries;
//?} else {
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
//?}
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
//? if <1.21 {
//?} else {
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
//?}
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
//? if <1.21 {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
//?} else {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
//?}
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.World.Structure.DarkstoneDungeonStructure;
import shiroroku.theaurorian.World.Structure.IgnoreBlockStructureProcessor;
import shiroroku.theaurorian.World.Structure.MoonTempleStructure;
//? if 1.19.2 {
import shiroroku.theaurorian.World.Structure.RunestoneDungeonStructure;
//?} else {
//?}
import shiroroku.theaurorian.World.Structure.ReplaceAirStructureProcessor;
//? if 1.19.2 {
//?} else {
import shiroroku.theaurorian.World.Structure.RunestoneDungeonStructure;
//?}
import shiroroku.theaurorian.World.Structure.SingleTemplateStructure;

public class StructureRegistry {

//? if 1.19.2 {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registry.STRUCTURE_TYPE_REGISTRY, TheAurorian.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES = DeferredRegister.create(Registry.STRUCTURE_PIECE_REGISTRY, TheAurorian.MODID);
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSOR_TYPES = DeferredRegister.create(Registry.STRUCTURE_PROCESSOR_REGISTRY, TheAurorian.MODID);
//?} else if 1.20.1 {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, TheAurorian.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES = DeferredRegister.create(Registries.STRUCTURE_PIECE, TheAurorian.MODID);
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSOR_TYPES = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, TheAurorian.MODID);
//?} else {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, TheAurorian.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, TheAurorian.MODID);
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSOR_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, TheAurorian.MODID);
//?}

//? if <1.21 {
    public static final RegistryObject<StructureType<DarkstoneDungeonStructure>> DARKSTONE_DUNGEON_TYPE = STRUCTURE_TYPES.register("darkstone_dungeon", () -> () -> DarkstoneDungeonStructure.CODEC);
    public static final RegistryObject<StructurePieceType> DARKSTONE_DUNGEON_PIECE = PIECE_TYPES.register("darkstone_dungeon", () -> DarkstoneDungeonStructure.DarkstoneDungeonPiece::load);
//?} else {
    public static final DeferredHolder<StructureType<?>, StructureType<DarkstoneDungeonStructure>> DARKSTONE_DUNGEON_TYPE =
            STRUCTURE_TYPES.register("darkstone_dungeon", () -> type(DarkstoneDungeonStructure.CODEC));
    public static final DeferredHolder<StructurePieceType, StructurePieceType> DARKSTONE_DUNGEON_PIECE =
            PIECE_TYPES.register("darkstone_dungeon", () -> DarkstoneDungeonStructure.DarkstoneDungeonPiece::load);
//?}

//? if <1.21 {
    public static final RegistryObject<StructureType<MoonTempleStructure>> MOON_TEMPLE_TYPE = STRUCTURE_TYPES.register("moon_temple", () -> () -> MoonTempleStructure.CODEC);
    public static final RegistryObject<StructurePieceType> MOON_TEMPLE_PIECE = PIECE_TYPES.register("moon_temple", () -> MoonTempleStructure.MoonTemplePiece::load);
//?} else {
    public static final DeferredHolder<StructureType<?>, StructureType<MoonTempleStructure>> MOON_TEMPLE_TYPE =
            STRUCTURE_TYPES.register("moon_temple", () -> type(MoonTempleStructure.CODEC));
    public static final DeferredHolder<StructurePieceType, StructurePieceType> MOON_TEMPLE_PIECE =
            PIECE_TYPES.register("moon_temple", () -> MoonTempleStructure.MoonTemplePiece::load);
//?}

//? if <1.21 {
    public static final RegistryObject<StructureType<RunestoneDungeonStructure>> RUNESTONE_DUNGEON_TYPE = STRUCTURE_TYPES.register("runestone_dungeon", () -> () -> RunestoneDungeonStructure.CODEC);
    public static final RegistryObject<StructurePieceType> RUNESTONE_DUNGEON_PIECE = PIECE_TYPES.register("runestone_dungeon", () -> RunestoneDungeonStructure.RunestoneDungeonPiece::load);
//?} else {
    public static final DeferredHolder<StructureType<?>, StructureType<SingleTemplateStructure>> SINGLE_TEMPLATE_TYPE =
            STRUCTURE_TYPES.register("single_template", () -> type(SingleTemplateStructure.CODEC));
    public static final DeferredHolder<StructurePieceType, StructurePieceType> SINGLE_TEMPLATE_PIECE =
            PIECE_TYPES.register("single_template", () -> SingleTemplateStructure.SingleTemplatePiece::load);
//?}

//? if <1.21 {
    public static final RegistryObject<StructureType<SingleTemplateStructure>> SINGLE_TEMPLATE_TYPE = STRUCTURE_TYPES.register("single_template", () -> () -> SingleTemplateStructure.CODEC);
    public static final RegistryObject<StructurePieceType> SINGLE_TEMPLATE_PIECE = PIECE_TYPES.register("single_template", () -> SingleTemplateStructure.SingleTemplatePiece::load);
//?} else {
    public static final DeferredHolder<StructureType<?>, StructureType<RunestoneDungeonStructure>> RUNESTONE_DUNGEON_TYPE =
            STRUCTURE_TYPES.register("runestone_dungeon", () -> type(RunestoneDungeonStructure.CODEC));
    public static final DeferredHolder<StructurePieceType, StructurePieceType> RUNESTONE_DUNGEON_PIECE =
            PIECE_TYPES.register("runestone_dungeon", () -> RunestoneDungeonStructure.RunestoneDungeonPiece::load);
//?}

//? if <1.21 {
    public static final RegistryObject<StructureProcessorType<IgnoreBlockStructureProcessor>> IGNORE_BLOCK = PROCESSOR_TYPES.register("ignore_block", () -> () -> IgnoreBlockStructureProcessor.CODEC);
    public static final RegistryObject<StructureProcessorType<ReplaceAirStructureProcessor>> REPLACE_AIR = PROCESSOR_TYPES.register("replace_air", () -> () -> ReplaceAirStructureProcessor.CODEC);
//?} else {
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<IgnoreBlockStructureProcessor>> IGNORE_BLOCK =
            PROCESSOR_TYPES.register("ignore_block", () -> processor(IgnoreBlockStructureProcessor.CODEC));
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<ReplaceAirStructureProcessor>> REPLACE_AIR =
            PROCESSOR_TYPES.register("replace_air", () -> processor(ReplaceAirStructureProcessor.CODEC));

    private static <S extends Structure> StructureType<S> type(MapCodec<S> codec) {
        return () -> codec;
    }

    private static <P extends StructureProcessor> StructureProcessorType<P> processor(MapCodec<P> codec) {
        return () -> codec;
    }
//?}

    public static void register(IEventBus bus) {
        STRUCTURE_TYPES.register(bus);
        PIECE_TYPES.register(bus);
        PROCESSOR_TYPES.register(bus);
    }
}
