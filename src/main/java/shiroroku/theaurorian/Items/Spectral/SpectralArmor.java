package shiroroku.theaurorian.Items.Spectral;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if <1.21 {
//?} else {
import net.minecraft.world.item.Item;

import net.minecraft.core.Holder;
//?}
import net.minecraft.network.chat.Component;
//? if <1.21 {
//?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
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
import shiroroku.theaurorian.TheAurorian;

import java.util.List;

public class SpectralArmor extends BaseAurorianArmor {

//? if 1.19.2 {
    public SpectralArmor(ArmorMaterial pMaterial, EquipmentSlot pSlot, Properties pProperties) {
        super(pMaterial, pSlot, pProperties);
//?} else if 1.20.1 {
    public SpectralArmor(ArmorMaterial pMaterial, ArmorItem.Type pType, Properties pProperties) {
        super(pMaterial, pType, pProperties);
//?} else {
    public SpectralArmor(Holder<ArmorMaterial> pMaterial, ArmorItem.Type pType, Properties pProperties) {
        super(pMaterial, pType, pProperties);
//?}
    }

    /**
     * Spectral armor is rendered by {@link SpectralArmorLayer} with a translucent
     * render type. Pointing the vanilla armor layer at a fully transparent
     * texture stops it from double-rendering the piece opaque.
     */
    @Override
//? if <1.21 {
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return TheAurorian.MODID + ":textures/models/armor/spectral_transparent.png";
//?} else {
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, net.minecraft.world.item.ArmorMaterial.Layer layer, boolean innerModel) {
        return ResourceUtil.id(TheAurorian.MODID, "textures/models/armor/spectral_transparent.png");
//?}
    }

    @Override
//? if <1.21 {
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?} else {
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
//?}
        super.appendHoverText(pStack, pLevel, Spectral.appendHoverText(pTooltipComponents), pIsAdvanced);
    }
}
