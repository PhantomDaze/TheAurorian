package shiroroku.theaurorian.Items.Moonstone;
//? if <1.21 {
//?} else {

import net.minecraft.world.item.Item;
//?}

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Items.BaseAurorianShield;

import java.util.List;
import java.util.function.Consumer;

public class MoonstoneShield extends BaseAurorianShield {

    public MoonstoneShield(Tier pTier, Properties pProperties) {
        super(pTier, pProperties);
    }

    @Override
//? if <1.21 {
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?} else {
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?}
        super.appendHoverText(pStack, pLevel, Moonstone.appendHoverText(pTooltipComponents), pIsAdvanced);
    }

    @Override
//? if <1.21 {
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
//?} else {
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBroken) {
//?}
        return Moonstone.onItemDamage(stack, entity, amount);
    }
}
