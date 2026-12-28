package shiroroku.theaurorian.Compat.JEI;
import shiroroku.theaurorian.Util.ResourceUtil;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
//? if <1.21 {
//?} else {
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
//?}
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
//? if <1.21 {
//?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import shiroroku.theaurorian.Blocks.Scrapper.ScrapperRecipe;
import shiroroku.theaurorian.Registry.BlockRegistry;
import shiroroku.theaurorian.TheAurorian;

public class JEIScrapperCategory implements IRecipeCategory<ScrapperRecipe> {

//? if <1.21 {
//?} else {
    private static final int WIDTH = 129;
    private static final int HEIGHT = 66;

//?}
    private final IDrawable bg, icon;
    public static final ResourceLocation screen = ResourceUtil.id(TheAurorian.MODID, "textures/gui/scrapper.png");

    public JEIScrapperCategory(IGuiHelper guihelper) {
//? if <1.21 {
        this.bg = guihelper.createDrawable(screen, 22, 12, 129, 66);
//?} else {
        this.bg = guihelper.createDrawable(screen, 22, 12, WIDTH, HEIGHT);
//?}
        this.icon = guihelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(BlockRegistry.scrapper.get()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ScrapperRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 18, 25).addIngredients(Ingredient.of(BlockRegistry.crystal.get().asItem()));
        builder.addSlot(RecipeIngredientRole.INPUT, 58, 5).addIngredients(recipe.input());
//? if 1.19.2 {
        builder.addSlot(RecipeIngredientRole.OUTPUT, 58, 46).addIngredients(Ingredient.of(recipe.getResultItem()));
//?} else {
        builder.addSlot(RecipeIngredientRole.OUTPUT, 58, 46).addIngredients(Ingredient.of(recipe.getResultItem(net.minecraft.core.RegistryAccess.EMPTY)));
//?}
    }

    @Override
    public RecipeType<ScrapperRecipe> getRecipeType() {
        return JEIPlugin.scrapper;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.theaurorian.scrapper");
    }

    @Override
//? if <1.21 {
    public IDrawable getBackground() {
        return bg;
//?} else {
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void draw(ScrapperRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        bg.draw(guiGraphics);
//?}
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }
}
