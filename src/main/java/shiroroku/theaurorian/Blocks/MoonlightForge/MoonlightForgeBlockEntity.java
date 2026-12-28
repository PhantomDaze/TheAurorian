package shiroroku.theaurorian.Blocks.MoonlightForge;

import net.minecraft.core.BlockPos;
//? if <1.21 {
import net.minecraft.world.Container;
//?} else {
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
//? if <1.21 {
//?} else {
import net.minecraft.world.item.crafting.RecipeInput;
//?}
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21 {
import net.minecraftforge.items.ItemStackHandler;
//?} else {
import net.neoforged.neoforge.items.ItemStackHandler;
//?}
import shiroroku.theaurorian.Blocks.AbstractCrafterBlockEntity;
import shiroroku.theaurorian.Registry.BlockEntityRegistry;
import shiroroku.theaurorian.Registry.RecipeRegistry;
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.Util.ModUtil;

public class MoonlightForgeBlockEntity extends AbstractCrafterBlockEntity {

//? if <1.21 {
    public MoonlightForgeBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityRegistry.moonlight_forge.get(), pPos, pBlockState, RecipeRegistry.moonlight_forge::get);
//?} else {
    public MoonlightForgeBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.moonlight_forge.get(), pos, state, RecipeRegistry.moonlight_forge::get);
//?}
    }

    @Override
    public ItemStackHandler createItemHandler() {
        return new ItemStackHandler(3) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                tryStartCraft();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot != 2;
            }
        };
    }

    @Override
//? if <1.21 {
    public int getCraftingTime(Recipe<Container> cachedRecipe) {
        int heightMin = 0; // below is 1x
        int heightMax = 300; // above is 5x
//?} else {
    public int getCraftingTime(Recipe<RecipeInput> cachedRecipe) {
        int heightMin = 0;
        int heightMax = 300;
//?}
        int height = Math.max(heightMin, Math.min(heightMax, this.getBlockPos().getY()));
        float multiplier = ((float) height / heightMax) * 4f + 1;
        return (int) (800 / multiplier);
    }

    @Override
    public boolean isMissingPrerequisites() {
        return !canSeeMoon() || getItemHandler().getStackInSlot(0).isEmpty() || getItemHandler().getStackInSlot(1).isEmpty();
    }

    public boolean canSeeMoon() {
//? if <1.21 {
        return level.canSeeSky(this.getBlockPos().above()) && (level.getTimeOfDay(1) > 0.25 && level.getTimeOfDay(1) < 0.75);
//?} else {
        return level != null
                && level.canSeeSky(this.getBlockPos().above())
                && (level.getTimeOfDay(1) > 0.25 && level.getTimeOfDay(1) < 0.75);
//?}
    }

    @Override
//? if <1.21 {
    public boolean isRecipeValid(Recipe<Container> recipe) {
//?} else {
    public boolean isRecipeValid(Recipe<RecipeInput> recipe) {
//?}
        if (recipe instanceof MoonlightForgeRecipe forgeRecipe) {
            ItemStack inputSlot = getItemHandler().getStackInSlot(0);
            ItemStack catalystSlot = getItemHandler().getStackInSlot(1);
            ItemStack outputSlot = getItemHandler().getStackInSlot(2);
            // Check inputs
            if (!forgeRecipe.input().test(inputSlot) || !forgeRecipe.catalyst().test(catalystSlot)) {
                return false;
            }
            // Check if output can fit
            return ModUtil.canItemsStack(forgeRecipe.output(), outputSlot);
//? if <1.21 {
        } else {
            TheAurorian.LOGGER.error("Moonlight Forge recived non-forge recipe!");
            return false;
//?} else {
//?}
        }
//? if <1.21 {
//?} else {
        TheAurorian.LOGGER.error("Moonlight Forge received non-forge recipe!");
        return false;
//?}
    }

    @Override
//? if <1.21 {
    public void finishCraft(Recipe<Container> recipe) {
        // shrink inputs, and insert outputs
//?} else {
    public void finishCraft(Recipe<RecipeInput> recipe) {
//?}
        getItemHandler().getStackInSlot(0).shrink(1);
        getItemHandler().getStackInSlot(1).shrink(1);
//? if 1.19.2 {
        ModUtil.setAndMergeStack(getItemHandler(), 2, recipe.getResultItem());
//?} else {
        ModUtil.setAndMergeStack(getItemHandler(), 2, recipe.getResultItem(this.level.registryAccess()));
//?}
        resetCrafting();
    }
}
