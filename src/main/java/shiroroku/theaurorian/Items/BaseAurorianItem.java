package shiroroku.theaurorian.Items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if <1.21 {
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
//?} else {
//?}
import shiroroku.theaurorian.Util.TooltipUtil;

import java.util.List;

public class BaseAurorianItem extends Item {

//? if <1.21 {
    public BaseAurorianItem(Properties pProperties) {
        super(pProperties);
//?} else {
    public BaseAurorianItem(Properties properties) {
        super(properties);
//?}
    }

    @Override
//? if <1.21 {
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, TooltipUtil.tryAddDesc(pStack, pTooltipComponents), pIsAdvanced);
//?} else {
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        super.appendHoverText(stack, context, TooltipUtil.tryAddDesc(stack, tooltipComponents), flag);
//?}
    }

    @Override
//? if <1.21 {
    public int getBarColor(ItemStack pStack) {
//?} else {
    public int getBarColor(ItemStack stack) {
//?}
        return TooltipUtil.getBarColor();
    }
}
