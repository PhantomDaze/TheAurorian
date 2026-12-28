package shiroroku.theaurorian.Items.Loot;

//? if <1.21 {
//?} else {
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
//?}
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
//? if 1.19.2 {
import net.minecraft.world.entity.EquipmentSlot;
//?} else {
//?}
import net.minecraft.world.entity.player.Player;
//? if 1.19.2 {
//?} else {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Items.BaseAurorianArmor;

//? if <1.21 {
import java.util.Map;

//?} else {
//?}
/**
 * Spiked chestplate. While crouching it is treated as having Thorns III but
 * slows you down; stand up and the Thorns enchantment is removed again.
 */
public class SpikedChestplate extends BaseAurorianArmor {

//? if 1.19.2 {
    public SpikedChestplate(ArmorMaterial pMaterial, Properties pProperties) {
        super(pMaterial, EquipmentSlot.CHEST, pProperties);
//?} else if 1.20.1 {
    public SpikedChestplate(ArmorMaterial pMaterial, Properties pProperties) {
        super(pMaterial, ArmorItem.Type.CHESTPLATE, pProperties);
//?} else {
    public SpikedChestplate(Holder<ArmorMaterial> material, Properties properties) {
        super(material, ArmorItem.Type.CHESTPLATE, properties);
//?}
    }

    @Override
//? if <1.21 {
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
//?} else {
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {
        if (!(entity instanceof Player player) || level.isClientSide || !(level instanceof ServerLevel sl)) {
            return;
        }
        // only when worn in chest slot roughly - inventoryTick fires always; check armor slot
        if (player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST) != stack) {
            return;
        }
        Holder<Enchantment> thorns = sl.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.THORNS);
        int hasThorns = stack.getEnchantmentLevel(thorns);
//?}
        if (player.isCrouching()) {
//? if <1.21 {
            if (!enchants.containsKey(Enchantments.THORNS)) {
                enchants.put(Enchantments.THORNS, 3);
                EnchantmentHelper.setEnchantments(enchants, stack);
//?} else {
            if (hasThorns < 3) {
                EnchantmentHelper.updateEnchantments(stack, m -> m.set(thorns, 3));
//?}
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10));
//? if <1.21 {
        } else if (enchants.containsKey(Enchantments.THORNS)) {
            enchants.remove(Enchantments.THORNS);
            EnchantmentHelper.setEnchantments(enchants, stack);
//?} else {
        } else if (hasThorns > 0) {
            EnchantmentHelper.updateEnchantments(stack, m -> m.removeIf(h -> h.is(Enchantments.THORNS)));
//?}
        }
    }
//? if <1.21 {

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment != Enchantments.THORNS && super.canApplyAtEnchantingTable(stack, enchantment);
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return EnchantmentHelper.getEnchantments(book).entrySet().stream().noneMatch(e -> e.getKey() == Enchantments.THORNS) && super.isBookEnchantable(stack, book);
    }
//?} else {
//?}
}
