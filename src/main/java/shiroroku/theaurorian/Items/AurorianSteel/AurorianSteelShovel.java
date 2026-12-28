package shiroroku.theaurorian.Items.AurorianSteel;
//? if <1.21 {
//?} else {

import net.minecraft.world.item.Item;
//?}

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
//? if <1.21 {
import net.minecraftforge.common.ForgeTier;
//?} else {
import net.neoforged.neoforge.common.SimpleTier;
//?}
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Items.BaseAurorianShovel;

import java.util.List;
import java.util.function.Consumer;

public class AurorianSteelShovel extends BaseAurorianShovel {

//? if <1.21 {
    public AurorianSteelShovel(ForgeTier pTier, float pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
//?} else {
    public AurorianSteelShovel(SimpleTier pTier, float pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
//?}
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
    }

    @Override
//? if <1.21 {
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?} else {
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?}
        super.appendHoverText(pStack, pLevel, AurorianSteel.appendHoverText(pTooltipComponents, pStack), pIsAdvanced);
    }

    @Override
//? if <1.21 {
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
//?} else {
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBroken) {
//?}
        return AurorianSteel.onItemDamage(stack, entity, amount);
    }
}
