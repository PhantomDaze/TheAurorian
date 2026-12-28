package shiroroku.theaurorian.Registry;
import shiroroku.theaurorian.Util.ResourceUtil;

//? if <1.21 {
//?} else {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.enchantment.Enchantment;
//? if <1.21 {
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import shiroroku.theaurorian.Enchantments.LightningEnchant;
import shiroroku.theaurorian.Enchantments.LightningResistanceEnchant;
//?} else {
//?}
import shiroroku.theaurorian.TheAurorian;

public class EnchantRegistry {

//? if <1.21 {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, TheAurorian.MODID);
//?} else {
    public static final ResourceKey<Enchantment> LIGHTNING = ResourceKey.create(Registries.ENCHANTMENT, ResourceUtil.id(TheAurorian.MODID, "lightning"));
    public static final ResourceKey<Enchantment> LIGHTNING_RESISTANCE = ResourceKey.create(Registries.ENCHANTMENT, ResourceUtil.id(TheAurorian.MODID, "lightning_resistance"));
//?}

    // Note: enchantments are now data-driven via datapack json under data/theaurorian/enchantment/
    // Effects applied via event handlers (see EventsForge and custom logic ported from old subclasses)
//? if <1.21 {
    public static final RegistryObject<Enchantment> lightning = ENCHANTMENTS.register("lightning", LightningEnchant::new);
    public static final RegistryObject<Enchantment> lightning_resistance = ENCHANTMENTS.register("lightning_resistance", LightningResistanceEnchant::new);
//?} else {
//?}

}
