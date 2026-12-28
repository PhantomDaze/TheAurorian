package shiroroku.theaurorian.Items.AurorianSteel;

//? if <1.21 {
//?} else {
import net.minecraft.world.item.Item;

import net.minecraft.core.Holder;
//?}
import net.minecraft.network.chat.Component;
//? if 1.19.2 {
import net.minecraft.world.entity.EquipmentSlot;
//?} else {
//?}
import net.minecraft.world.entity.LivingEntity;
//? if 1.19.2 {
//?} else {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import shiroroku.theaurorian.Items.BaseAurorianArmor;

import java.util.List;
import java.util.function.Consumer;

public class AurorianSteelArmor extends BaseAurorianArmor {

//? if 1.19.2 {
    public AurorianSteelArmor(ArmorMaterial pMaterial, EquipmentSlot pSlot, Properties pProperties) {
        super(pMaterial, pSlot, pProperties);
//?} else if 1.20.1 {
    public AurorianSteelArmor(ArmorMaterial pMaterial, ArmorItem.Type pType, Properties pProperties) {
        super(pMaterial, pType, pProperties);
//?} else {
    public AurorianSteelArmor(Holder<ArmorMaterial> pMaterial, ArmorItem.Type pType, Properties pProperties) {
        super(pMaterial, pType, pProperties);
//?}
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
