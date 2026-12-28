package shiroroku.theaurorian.Enchantments;

//? if <1.21 {
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class LightningResistanceEnchant extends Enchantment {

    public LightningResistanceEnchant() {
        super(Enchantment.Rarity.COMMON, EnchantmentCategory.ARMOR, new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
    }
//?} else {
/**
 * Legacy stub. Lightning resistance is data-driven via datapack.
 * Logic handled in EventsForge using new EnchantmentHelper API.
 */
public class LightningResistanceEnchant {
    // no extends
//?}
}
