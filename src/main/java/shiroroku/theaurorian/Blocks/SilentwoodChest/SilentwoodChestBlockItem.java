package shiroroku.theaurorian.Blocks.SilentwoodChest;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
//? if <1.21 {
//?} else {
import net.minecraft.world.item.Item;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
//? if <1.21 {
import net.minecraft.world.level.Level;
//?} else {
//?}
import net.minecraft.world.level.block.Block;
//? if <1.21 {
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
//?} else {
import org.jetbrains.annotations.Nullable;
//?}
import shiroroku.theaurorian.Util.TooltipUtil;

//? if <1.21 {
import javax.annotation.Nullable;
//?} else {
//?}
import java.util.List;
//? if <1.21 {
import java.util.function.Consumer;
//?} else {
//?}

/**
 * Block item for the silentwood chest. Uses the 3D chest renderer so the item
 * shows the actual chest model instead of a flat sprite.
 * <p>
//? if <1.21 {
 * Client renderer types are only referenced from {@link #initializeClient}, which
 * Forge invokes on the client distribution only.
//?} else {
 * Client BEWLR is registered via {@code RegisterClientExtensionsEvent}
 * (see {@link shiroroku.theaurorian.EventsClient}).
//?}
 */
public class SilentwoodChestBlockItem extends BlockItem {

    public SilentwoodChestBlockItem(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
    }

    @Override
//? if <1.21 {
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
//?} else {
    public int getBurnTime(ItemStack pStack, @Nullable RecipeType<?> pRecipeType) {
        // 静木箱可燃：300 tick（对齐其它静木制品）
//?}
        return 300;
    }

    @Override
//? if <1.21 {
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?} else {
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?}
        super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
    }
//? if <1.21 {

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(SilentwoodChestClientExt.INSTANCE);
    }
//?} else {
//?}
}
