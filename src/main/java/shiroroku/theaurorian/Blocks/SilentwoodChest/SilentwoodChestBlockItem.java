//? if <1.21 {
package shiroroku.theaurorian.Blocks.SilentwoodChest;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import shiroroku.theaurorian.Util.TooltipUtil;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/**
 * Block item for the silentwood chest. Uses the 3D chest renderer so the item
 * shows the actual chest model instead of a flat sprite.
 * <p>
 * Client renderer types are only referenced from {@link #initializeClient}, which
 * Forge invokes on the client distribution only.
 */
public class SilentwoodChestBlockItem extends BlockItem {

    public SilentwoodChestBlockItem(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
    }

    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return 300;
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(SilentwoodChestClientExt.INSTANCE);
    }
}
//?} else {
package shiroroku.theaurorian.Blocks.SilentwoodChest;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Util.TooltipUtil;

import java.util.List;

/**
 * Block item for the silentwood chest. Uses the 3D chest renderer so the item
 * shows the actual chest model instead of a flat sprite.
 * <p>
 * Client BEWLR is registered via {@code RegisterClientExtensionsEvent}
 * (see {@link shiroroku.theaurorian.EventsClient}).
 */
public class SilentwoodChestBlockItem extends BlockItem {

    public SilentwoodChestBlockItem(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
    }

    @Override
    public int getBurnTime(ItemStack pStack, @Nullable RecipeType<?> pRecipeType) {
        // 静木箱可燃：300 tick（对齐其它静木制品）
        return 300;
    }

    @Override
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
    }
}
//?}
