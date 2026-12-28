package shiroroku.theaurorian.Registry;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if <1.21 {
import net.minecraft.resources.ResourceLocation;
//?} else {
import net.minecraft.core.registries.Registries;
//?}
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
//? if <1.21 {
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
//?} else {
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
//?}
import shiroroku.theaurorian.Blocks.MoonlightForge.MoonlightForgeRecipe;
import shiroroku.theaurorian.Blocks.Scrapper.ScrapperRecipe;
import shiroroku.theaurorian.TheAurorian;

public class RecipeRegistry {

//? if <1.21 {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TheAurorian.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, TheAurorian.MODID);
//?} else {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, TheAurorian.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, TheAurorian.MODID);
//?}

//? if <1.21 {
    public static final RegistryObject<RecipeSerializer<MoonlightForgeRecipe>> moonlight_forge_serializer = SERIALIZERS.register("moonlight_forge", MoonlightForgeRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<ScrapperRecipe>> scrapper_serializer = SERIALIZERS.register("scrapper", ScrapperRecipe.Serializer::new);
    public static final RegistryObject<RecipeType<MoonlightForgeRecipe>> moonlight_forge = TYPES.register("moonlight_forge", () -> RecipeType.simple(ResourceUtil.id(TheAurorian.MODID, "moonlight_forge")));
    public static final RegistryObject<RecipeType<ScrapperRecipe>> scrapper = TYPES.register("scrapper", () -> RecipeType.simple(ResourceUtil.id(TheAurorian.MODID, "scrapper")));
//?} else {
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MoonlightForgeRecipe>> moonlight_forge_serializer =
            SERIALIZERS.register("moonlight_forge", MoonlightForgeRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ScrapperRecipe>> scrapper_serializer =
            SERIALIZERS.register("scrapper", ScrapperRecipe.Serializer::new);
//?}

//? if <1.21 {
//?} else {
    public static final DeferredHolder<RecipeType<?>, RecipeType<MoonlightForgeRecipe>> moonlight_forge =
            TYPES.register("moonlight_forge", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return TheAurorian.MODID + ":moonlight_forge";
                }
            });
    public static final DeferredHolder<RecipeType<?>, RecipeType<ScrapperRecipe>> scrapper =
            TYPES.register("scrapper", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return TheAurorian.MODID + ":scrapper";
                }
            });
//?}
}
