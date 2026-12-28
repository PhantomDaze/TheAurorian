package shiroroku.theaurorian.Blocks;

import net.minecraft.core.BlockPos;
//? if <1.21 {
//?} else {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.nbt.CompoundTag;
//? if <1.21 {
import net.minecraft.world.Container;
//?} else {
//?}
import net.minecraft.world.item.crafting.Recipe;
//? if <1.21 {
//?} else {
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
//?}
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

//? if <1.21 {
//?} else {
import java.util.List;
//?}
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Simple inventory with a single timer and single recipe type.
 */
public abstract class AbstractCrafterBlockEntity extends AbstractInventoryBlockEntity {

    public int craftingProgress = -1;
//? if <1.21 {
    public Recipe<Container> cachedRecipe = null;
    public final Supplier<RecipeType<? extends Recipe<Container>>> recipeType;
//?} else {
    public Recipe<RecipeInput> cachedRecipe = null;
    public final Supplier<RecipeType<? extends Recipe<RecipeInput>>> recipeType;
//?}

//? if <1.21 {
    public AbstractCrafterBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState, Supplier<RecipeType<? extends Recipe<Container>>> recipeType) {
        super(pType, pPos, pBlockState);
//?} else {
    public AbstractCrafterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                      Supplier<RecipeType<? extends Recipe<RecipeInput>>> recipeType) {
        super(type, pos, state);
//?}
        this.recipeType = recipeType;
    }

    /**
     * Checks this before checking recipes, stuff like block position or empty slots should check here.
     */
    public abstract boolean isMissingPrerequisites();

//? if <1.21 {
    /**
     * How many total ticks until the current craft is finished. if you use the recipe, be sure to validateCachedRecipe() before using it. returning 0 resets the craft
     */
    public abstract int getCraftingTime(Recipe<Container> cachedRecipe);
//?} else {
    public abstract int getCraftingTime(Recipe<RecipeInput> cachedRecipe);
//?}

//? if <1.21 {
    /**
     * Consume inputs and set outputs here, the recipe is already validated beforehand
     */
    public abstract void finishCraft(Recipe<Container> recipe);
//?} else {
    public abstract void finishCraft(Recipe<RecipeInput> recipe);
//?}

//? if <1.21 {
    /**
     * Check If this recipe can be crafted. Stuff like input matching and if outputs can stack.
     */
    public abstract boolean isRecipeValid(Recipe<Container> recipe);
//?} else {
    public abstract boolean isRecipeValid(Recipe<RecipeInput> recipe);
//?}

    public boolean isCrafting() {
        return craftingProgress != -1;
    }

    /**
     * Stops crafting, clears cached recipe
     */
    public void resetCrafting() {
        craftingProgress = -1;
        cachedRecipe = null;
        updateClient();
    }

    /**
     * Attempts to begin crafting, does nothing if we are already crafting
     */
    public void tryStartCraft() {
        // if we are already crafting, we cant start again
        if (isCrafting()) {
            return;
        }
//? if <1.21 {

        // try to get a recipe, then start the craft
        Optional<Recipe<Container>> recipe = tryGetRecipe();
//?} else {
        Optional<Recipe<RecipeInput>> recipe = tryGetRecipe();
//?}
        if (recipe.isEmpty()) {
            return;
        }
        updateClient();
        cachedRecipe = recipe.get();
        craftingProgress = 0;
    }

    /**
     * Register this to getTicker in your block. handles timers, recipe validation and final crafting
     */
    public static <T extends BlockEntity> void updateCraft(Level level, BlockPos pos, BlockState blockState, T t) {
        if (t instanceof AbstractCrafterBlockEntity crafter) {
            // check if the current cached recipe is valid, if we are crafting then increment until finish.
            // if we are not crafting, try to craft every 1 second
            crafter.validateCachedRecipe();
            if (crafter.isCrafting()) {
                crafter.craftingProgress++;
                int craftingTime = crafter.getCraftingTime(crafter.cachedRecipe);
                if (craftingTime == 0) {
                    crafter.resetCrafting();
                }
                if (crafter.craftingProgress >= craftingTime) {
                    // we check that our cached recipe still is valid
                    // and we only want the server to set stacks
                    if (crafter.validateCachedRecipe() || level.isClientSide) {
                        return;
                    }
                    crafter.finishCraft(crafter.cachedRecipe);
                    crafter.resetCrafting();
                }
            } else {
                if (level.getGameTime() % 20 == 0) {
                    crafter.tryStartCraft();
                }
            }
        }
    }

    /**
     * Checks if the cached recipe is still valid, if not then stop crafting, returns true if crafting was stopped
     */
    public boolean validateCachedRecipe() {
        if (isCrafting() && cachedRecipe != null) {
            if (isMissingPrerequisites() || !isRecipeValid(cachedRecipe)) {
                resetCrafting();
                return true;
            }
        }
        return false;
    }

//? if <1.21 {
    private Optional<Recipe<Container>> tryGetRecipe() {
        if (isMissingPrerequisites()) {
//?} else {
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Optional<Recipe<RecipeInput>> tryGetRecipe() {
        if (isMissingPrerequisites() || level == null) {
//?}
            return Optional.empty();
        }
//? if <1.21 {

        for (final Recipe<Container> recipe : level.getRecipeManager().getAllRecipesFor(recipeType.get())) {
            if (isRecipeValid(recipe)) {
                return Optional.of(recipe);
//?} else {
        RecipeType<? extends Recipe<RecipeInput>> type = recipeType.get();
        List<RecipeHolder<?>> holders = (List) level.getRecipeManager().getAllRecipesFor((RecipeType) type);
        for (RecipeHolder<?> holder : holders) {
            Recipe<?> recipe = holder.value();
            if (isRecipeValid((Recipe<RecipeInput>) recipe)) {
                return Optional.of((Recipe<RecipeInput>) recipe);
//?}
            }
        }
        return Optional.empty();
    }

    @Override
//? if <1.21 {
    public void load(CompoundTag tag) {
//?} else {
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
//?}
        if (tag.contains("crafting_progress")) {
            craftingProgress = tag.getInt("crafting_progress");
        }
//? if <1.21 {
        super.load(tag);
//?} else {
        super.loadAdditional(tag, registries);
//?}
    }

    @Override
//? if <1.21 {
    public void saveAdditional(CompoundTag tag) {
//?} else {
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
//?}
        tag.putInt("crafting_progress", craftingProgress);
//? if <1.21 {
        super.saveAdditional(tag);
//?} else {
        super.saveAdditional(tag, registries);
//?}
    }
}
