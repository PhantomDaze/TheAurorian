package shiroroku.theaurorian.Blocks.Scrapper;

//? if <1.21 {
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
//?} else {
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
//?}
import net.minecraft.world.item.ItemStack;
//? if <1.21 {
import net.minecraft.world.item.crafting.*;
//?} else {
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
//?}
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.RecipeRegistry;

//? if <1.21 {
public record ScrapperRecipe(ResourceLocation id, Ingredient input, ItemStack output) implements Recipe<Container> {
//?} else {
/**
 * Scrapper recipe. JSON fields: input, output (same as 1.20.1).
 */
public record ScrapperRecipe(Ingredient input, ItemStack output) implements Recipe<RecipeInput> {
//?}

    @Override
//? if <1.21 {
    public boolean matches(Container pContainer, Level pLevel) {
//?} else {
    public boolean matches(RecipeInput input, Level level) {
//?}
        return true;
    }

    @Override
//? if 1.19.2 {
    public ItemStack assemble(Container pContainer) {
//?} else if 1.20.1 {
    public ItemStack assemble(Container pContainer, net.minecraft.core.RegistryAccess access) {
//?} else {
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
//?}
        return this.output.copy();
    }

    @Override
//? if <1.21 {
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
//?} else {
    public boolean canCraftInDimensions(int width, int height) {
//?}
        return true;
    }

    @Override
//? if 1.19.2 {
    public ItemStack getResultItem() {
//?} else if 1.20.1 {
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess access) {
//?} else {
    public ItemStack getResultItem(HolderLookup.Provider registries) {
//?}
        return this.output.copy();
//? if <1.21 {
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
//?} else {
//?}
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.scrapper_serializer.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.scrapper.get();
    }

    public static class Serializer implements RecipeSerializer<ScrapperRecipe> {
//? if <1.21 {
//?} else {
        public static final MapCodec<ScrapperRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(ScrapperRecipe::input),
                ItemStack.STRICT_CODEC.fieldOf("output").forGetter(ScrapperRecipe::output)
        ).apply(inst, ScrapperRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, ScrapperRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ScrapperRecipe::input,
                ItemStack.STREAM_CODEC, ScrapperRecipe::output,
                ScrapperRecipe::new
        );
//?}

        @Override
//? if <1.21 {
        public ScrapperRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));
            return new ScrapperRecipe(recipeId, input, output);
//?} else {
        public MapCodec<ScrapperRecipe> codec() {
            return CODEC;
//?}
        }

        @Override
//? if <1.21 {
        public ScrapperRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient input = Ingredient.fromNetwork(buffer);
            ItemStack output = buffer.readItem();
            return new ScrapperRecipe(id, input, output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ScrapperRecipe recipe) {
            recipe.input.toNetwork(buffer);
            buffer.writeItem(recipe.output);
//?} else {
        public StreamCodec<RegistryFriendlyByteBuf, ScrapperRecipe> streamCodec() {
            return STREAM_CODEC;
//?}
        }
    }
}
