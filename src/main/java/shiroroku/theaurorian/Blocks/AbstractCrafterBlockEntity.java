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
        cachedRecipe = recipe.get();
        craftingProgress = 0;
        updateClient();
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
                // 防御：绝不让 cachedRecipe == null 的状态进入计时/完成路径
                if (crafter.cachedRecipe == null) {
                    crafter.resetCrafting();
                    return;
                }
                crafter.craftingProgress++;
                int craftingTime = crafter.getCraftingTime(crafter.cachedRecipe);
                if (craftingTime <= 0) {
                    crafter.resetCrafting();
                    return;
                }
                if (crafter.craftingProgress >= craftingTime) {
                    // we check that our cached recipe still is valid
                    // and we only want the server to set stacks
                    if (crafter.validateCachedRecipe() || level.isClientSide) {
                        return;
                    }
                    // 二次保护：validateCachedRecipe 之后仍必须持有有效配方，绝不以 null 调用 finishCraft
                    if (crafter.cachedRecipe == null) {
                        crafter.resetCrafting();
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
        if (!isCrafting()) {
            cachedRecipe = null;
            return false;
        }
        // 读档后 cachedRecipe 不会持久化；为空即视为无效并清理，避免 finishCraft 空指针
        if (cachedRecipe == null) {
            resetCrafting();
            return true;
        }
        if (isMissingPrerequisites() || !isRecipeValid(cachedRecipe)) {
            resetCrafting();
            return true;
        }
        return false;
    }

//? if <1.21 {
    private Optional<Recipe<Container>> tryGetRecipe() {
        if (level == null || isMissingPrerequisites()) {
//?} else {
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Optional<Recipe<RecipeInput>> tryGetRecipe() {
        if (level == null || isMissingPrerequisites()) {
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
//? if <1.21 {
        super.load(tag);
//?} else {
        super.loadAdditional(tag, registries);
//?}
        if (tag.contains("crafting_progress")) {
            craftingProgress = tag.getInt("crafting_progress");
        }
        restoreCachedRecipeAfterLoad();
    }

    /**
     * 读档后 cachedRecipe 不会持久化（旧存档只有 crafting_progress）。
     * 若存在制作进度，尝试用已加载的输入槽重新解析配方（tryGetRecipe 在 level 未就绪时返回 empty）；
     * 无法解析时清理为未制作状态，避免 craftingProgress >= 0 且 cachedRecipe == null 进入 finishCraft。
     */
    private void restoreCachedRecipeAfterLoad() {
        if (craftingProgress < 0) {
            // 归一化非法负值，并清掉可能残留的旧配方（客户端 BE 会被数据包复用）
            craftingProgress = -1;
            cachedRecipe = null;
            return;
        }
        cachedRecipe = tryGetRecipe().orElse(null);
        if (cachedRecipe == null) {
            craftingProgress = -1;
        }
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
