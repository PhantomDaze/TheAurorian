//? if 1.19.2 {
package shiroroku.theaurorian.Blocks.Scrapper;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.RecipeRegistry;

public record ScrapperRecipe(ResourceLocation id, Ingredient input, ItemStack output) implements Recipe<Container> {

    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        return true;
    }

    @Override
    public ItemStack assemble(Container pContainer) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem() {
        return this.output.copy();
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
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

        @Override
        public ScrapperRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));
            return new ScrapperRecipe(recipeId, input, output);
        }

        @Override
        public ScrapperRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient input = Ingredient.fromNetwork(buffer);
            ItemStack output = buffer.readItem();
            return new ScrapperRecipe(id, input, output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ScrapperRecipe recipe) {
            recipe.input.toNetwork(buffer);
            buffer.writeItem(recipe.output);
        }
    }
}
//?} else if 1.20.1 {
package shiroroku.theaurorian.Blocks.Scrapper;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.RecipeRegistry;

public record ScrapperRecipe(ResourceLocation id, Ingredient input, ItemStack output) implements Recipe<Container> {

    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        return true;
    }

    @Override
    public ItemStack assemble(Container pContainer, net.minecraft.core.RegistryAccess access) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(net.minecraft.core.RegistryAccess access) {
        return this.output.copy();
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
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

        @Override
        public ScrapperRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));
            return new ScrapperRecipe(recipeId, input, output);
        }

        @Override
        public ScrapperRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            Ingredient input = Ingredient.fromNetwork(buffer);
            ItemStack output = buffer.readItem();
            return new ScrapperRecipe(id, input, output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ScrapperRecipe recipe) {
            recipe.input.toNetwork(buffer);
            buffer.writeItem(recipe.output);
        }
    }
}
//?} else {
package shiroroku.theaurorian.Blocks.Scrapper;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.RecipeRegistry;

/**
 * Scrapper recipe. JSON fields: input, output (same as 1.20.1).
 */
public record ScrapperRecipe(Ingredient input, ItemStack output) implements Recipe<RecipeInput> {

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return true;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.output.copy();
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
        public static final MapCodec<ScrapperRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(ScrapperRecipe::input),
                ItemStack.STRICT_CODEC.fieldOf("output").forGetter(ScrapperRecipe::output)
        ).apply(inst, ScrapperRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, ScrapperRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, ScrapperRecipe::input,
                ItemStack.STREAM_CODEC, ScrapperRecipe::output,
                ScrapperRecipe::new
        );

        @Override
        public MapCodec<ScrapperRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ScrapperRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
//?}
