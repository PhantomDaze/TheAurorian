package shiroroku.theaurorian;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if 1.19.2 {
import net.minecraft.core.Registry;
//?} else if 1.20.1 {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//?} else {
import net.minecraft.core.registries.Registries;
//?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
//? if 1.19.2 {
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
//?} else {
//?}
import net.minecraft.world.level.Level;
//? if 1.19.2 {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import shiroroku.theaurorian.Compat.TinkersConstruct.TinkersCompat;
//?} else if 1.20.1 {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import shiroroku.theaurorian.Compat.TinkersConstruct.TinkersCompat;
//?} else {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?}
import shiroroku.theaurorian.Config.ClientConfig;
import shiroroku.theaurorian.Config.CommonConfig;
//? if <1.21 {
import shiroroku.theaurorian.Network.LocatorNetwork;
//?} else {
//?}
import shiroroku.theaurorian.Registry.*;
//? if <1.21 {
//?} else {
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
//?}

@Mod(TheAurorian.MODID)
public class TheAurorian {
    public static final String MODID = "theaurorian";
//? if <1.21 {
    public static final Logger LOGGER = LogManager.getLogger();
//?} else {
    public static final Logger LOGGER = LoggerFactory.getLogger(TheAurorian.class);
//?}

//? if 1.19.2 {
    public static final ResourceKey<Level> the_aurorian = ResourceKey.create(Registry.DIMENSION_REGISTRY, ResourceUtil.id(TheAurorian.MODID, "the_aurorian"));
    public static final CreativeModeTab CREATIVETAB = new CreativeModeTab(MODID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(BlockRegistry.silentwood_sapling.get());
        }
    };
//?} else if 1.20.1 {
    public static final ResourceKey<Level> the_aurorian = ResourceKey.create(Registries.DIMENSION, ResourceUtil.id(TheAurorian.MODID, "the_aurorian"));
//?} else {
    public static final ResourceKey<Level> the_aurorian = ResourceKey.create(
            Registries.DIMENSION,
            ResourceUtil.id(TheAurorian.MODID, "the_aurorian")
    );
//?}

//? if <1.21 {
    public TheAurorian() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.config);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.config);
//?} else {
    public TheAurorian(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CommonConfig.config);
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.config);
//?}
        BlockRegistry.register(bus);
        ItemRegistry.register(bus);
        FluidRegistry.register(bus);
//? if <1.21 {
//?} else {
        MaterialTiers.ARMOR_MATERIALS.register(bus);
//?}
        BlockEntityRegistry.BLOCK_ENTITIES.register(bus);
        MenuRegistry.MENUS.register(bus);
        RecipeRegistry.TYPES.register(bus);
        RecipeRegistry.SERIALIZERS.register(bus);
        EntityRegistry.ENTITIES.register(bus);
        // Enchantments are data-driven (datapack json); no DeferredRegister needed here
        // EnchantRegistry logic uses ResourceKeys + events
//? if <1.21 {
        EnchantRegistry.ENCHANTMENTS.register(bus);
//?} else {
//?}
        POIRegistry.POIS.register(bus);
        StructureRegistry.register(bus);
        FeatureRegistry.register(bus);
        SoundRegistry.register(bus);
        ParticleRegistry.register(bus);
//? if 1.19.2 {
//?} else if 1.20.1 {
        CreativeTabRegistry.register(bus);
//?} else {
        CreativeTabRegistry.register(bus);
        bus.addListener(RegisterCapabilitiesEvent.class, CapabilityRegistry::registerCapabilities);
//?}

        // Tinkers' Construct integration (parked until a 1.21.1 build of TConstruct exists).
        // The compat package is excluded from the default build, so register it via reflection
        // only when TConstruct is actually installed AND the class made it into the jar.
//? if <1.21 {
        LocatorNetwork.register();

//?} else {
//?}
        if (ModList.get().isLoaded("tconstruct")) {
//? if <1.21 {
            TinkersCompat.register(bus);
//?} else {
            try {
                Class.forName("shiroroku.theaurorian.Compat.TinkersConstruct.TinkersCompat")
                        .getMethod("register", IEventBus.class)
                        .invoke(null, bus);
            } catch (ReflectiveOperationException e) {
                LOGGER.warn("TConstruct is present but the Aurorian compat could not be loaded", e);
            }
//?}
        }
    }
//? if <1.21 {

//?} else {
//?}
}
