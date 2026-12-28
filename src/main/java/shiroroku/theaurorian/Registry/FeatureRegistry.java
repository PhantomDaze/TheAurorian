package shiroroku.theaurorian.Registry;

//? if 1.19.2 {
import net.minecraft.core.Registry;
//?} else {
import net.minecraft.core.registries.Registries;
//?}
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
//? if <1.21 {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
//?} else {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
//?}
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.World.Feature.MushroomCaveFeature;
import shiroroku.theaurorian.World.Feature.MushroomTreeFeature;
import shiroroku.theaurorian.World.Feature.WeepingWillowTreeFeature;

public class FeatureRegistry {

//? if 1.19.2 {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registry.FEATURE_REGISTRY, TheAurorian.MODID);
//?} else {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TheAurorian.MODID);
//?}

//? if <1.21 {
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> WEEPING_WILLOW_TREE = FEATURES.register("weeping_willow_tree", () -> new WeepingWillowTreeFeature());
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> MUSHROOM_TREE = FEATURES.register("mushroom_tree", () -> new MushroomTreeFeature());
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> MUSHROOM_CAVE = FEATURES.register("mushroom_cave", () -> new MushroomCaveFeature());
//?} else {
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> WEEPING_WILLOW_TREE = FEATURES.register("weeping_willow_tree", () -> new WeepingWillowTreeFeature());
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> MUSHROOM_TREE = FEATURES.register("mushroom_tree", () -> new MushroomTreeFeature());
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> MUSHROOM_CAVE = FEATURES.register("mushroom_cave", () -> new MushroomCaveFeature());
//?}

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }
}
