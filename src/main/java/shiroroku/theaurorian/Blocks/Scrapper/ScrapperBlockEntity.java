package shiroroku.theaurorian.Blocks.Scrapper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import shiroroku.theaurorian.Config.CommonConfig;
import shiroroku.theaurorian.Registry.BlockEntityRegistry;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.Registry.RecipeRegistry;
import shiroroku.theaurorian.TheAurorian;
import shiroroku.theaurorian.Util.ModUtil;

public class ScrapperBlockEntity extends AbstractCrafterBlockEntity {

//? if <1.21 {
    public ScrapperBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntityRegistry.scrapper.get(), pPos, pBlockState, RecipeRegistry.scrapper::get);
//?} else {
    public ScrapperBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.scrapper.get(), pos, state, RecipeRegistry.scrapper::get);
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
                return switch (slot) {
                    default -> true;
                    case 0 -> stack.is(BlockRegistry.crystal.get().asItem());
                    case 2 -> false;
                };
            }
        };
    }

    // 熔炉式分面：上=输入、下=输出、其余=水晶/燃料
    @Override
    protected int[] getSlotsForFace(Direction side) {
        return switch (side) {
            case UP -> new int[]{1};
            case DOWN -> new int[]{2};
            default -> new int[]{0};
        };
    }

    @Override
    protected boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot != 2 && getItemHandler().isItemValid(slot, stack);
    }

    @Override
    protected boolean canTakeItemThroughFace(int slot, Direction side) {
        return slot == 2;
    }

    @Override
//? if <1.21 {
    public int getCraftingTime(Recipe<Container> cachedRecipe) {
        return (int) (CommonConfig.scrapper_base_craft_duration.get() * (level.getBlockState(getBlockPos().above()).is(BlockRegistry.crystal.get()) ? CommonConfig.scrapper_crystal_speed_discount.get() : 1));
//?} else {
    public int getCraftingTime(Recipe<RecipeInput> cachedRecipe) {
        return (int) (CommonConfig.scrapper_base_craft_duration.get()
                * (level.getBlockState(getBlockPos().above()).is(BlockRegistry.crystal.get())
                ? CommonConfig.scrapper_crystal_speed_discount.get() : 1));
//?}
    }

    @Override
    public boolean isMissingPrerequisites() {
//? if <1.21 {
        // Check crystals, and that there is an item to process
        return !getItemHandler().getStackInSlot(0).is(BlockRegistry.crystal.get().asItem()) || getItemHandler().getStackInSlot(1).isEmpty();
//?} else {
        return !getItemHandler().getStackInSlot(0).is(BlockRegistry.crystal.get().asItem())
                || getItemHandler().getStackInSlot(1).isEmpty();
//?}
    }

    @Override
//? if <1.21 {
    public boolean isRecipeValid(Recipe<Container> recipe) {
//?} else {
    public boolean isRecipeValid(Recipe<RecipeInput> recipe) {
//?}
        if (recipe instanceof ScrapperRecipe scrapperRecipe) {
            ItemStack inputSlot = getItemHandler().getStackInSlot(1);
            ItemStack outputSlot = getItemHandler().getStackInSlot(2);
            // Check input
            if (!scrapperRecipe.input().test(inputSlot)) {
                return false;
            }
            // Check if output can fit
            return ModUtil.canItemsStack(scrapperRecipe.output(), outputSlot);
//? if <1.21 {
        } else {
            TheAurorian.LOGGER.error("Scrapper recived non-scrapper recipe!");
            return false;
//?} else {
//?}
        }
//? if <1.21 {
//?} else {
        TheAurorian.LOGGER.error("Scrapper received non-scrapper recipe!");
        return false;
//?}
    }

    @Override
//? if <1.21 {
    public void finishCraft(Recipe<Container> recipe) {
        // chance to not output a result depending on damage
        // if item is more than 25% damaged, then that percent of the time itll output nothing
        // ex: 80% damaged = 80% that there will be no output, 15% damaged = 100% will output
//?} else {
    public void finishCraft(Recipe<RecipeInput> recipe) {
//?}
        ItemStack inputStack = getItemHandler().getStackInSlot(1);
//? if <1.21 {
        float discardChance = (float) inputStack.getDamageValue() / inputStack.getMaxDamage();
//?} else {
        float discardChance = (float) inputStack.getDamageValue() / Math.max(1, inputStack.getMaxDamage());
//?}
        discardChance = discardChance < 0.25f ? 0 : discardChance;

        // shrink inputs, and insert outputs
        getItemHandler().getStackInSlot(0).shrink(1);
        getItemHandler().getStackInSlot(1).shrink(1);
        if (discardChance == 0 || !ModUtil.randomChanceOf(this.level.getRandom(), (double) discardChance)) {
//? if 1.19.2 {
            ModUtil.setAndMergeStack(getItemHandler(), 2, cachedRecipe.getResultItem());
//?} else if 1.20.1 {
            ModUtil.setAndMergeStack(getItemHandler(), 2, cachedRecipe.getResultItem(this.level.registryAccess()));
//?} else {
            ModUtil.setAndMergeStack(getItemHandler(), 2, recipe.getResultItem(this.level.registryAccess()));
//?}
        }

//? if <1.21 {
        if(level.getBlockState(getBlockPos().above()).is(BlockRegistry.crystal.get()) && ModUtil.randomChanceOf(this.level.getRandom(), CommonConfig.scrapper_crystal_break_chance.get())){
//?} else {
        if (level.getBlockState(getBlockPos().above()).is(BlockRegistry.crystal.get())
                && ModUtil.randomChanceOf(this.level.getRandom(), CommonConfig.scrapper_crystal_break_chance.get())) {
//?}
            level.destroyBlock(getBlockPos().above(), false);
        }
    }
//? if <1.21 {

//?} else {
//?}
}
