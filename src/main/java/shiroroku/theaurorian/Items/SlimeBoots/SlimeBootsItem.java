package shiroroku.theaurorian.Items.SlimeBoots;

//? if <1.21 {
//?} else {
import net.minecraft.core.Holder;
//?}
import net.minecraft.sounds.SoundEvents;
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
//? if <1.21 {
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
//?} else {
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
//?}
import shiroroku.theaurorian.Config.CommonConfig;
import shiroroku.theaurorian.Items.BaseAurorianArmor;
import shiroroku.theaurorian.Registry.ItemRegistry;

/**
 * Aurorian slime boots. Falls over 3 blocks are absorbed into a bounce, and
 * sneaking while jumping does an extra high jump on a configurable cooldown.
 */
public class SlimeBootsItem extends BaseAurorianArmor {

//? if 1.19.2 {
    public SlimeBootsItem(ArmorMaterial pMaterial, Properties pProperties) {
        super(pMaterial, EquipmentSlot.FEET, pProperties);
//?} else if 1.20.1 {
    public SlimeBootsItem(ArmorMaterial pMaterial, Properties pProperties) {
        super(pMaterial, ArmorItem.Type.BOOTS, pProperties);
//?} else {
    public SlimeBootsItem(Holder<ArmorMaterial> pMaterial, Properties pProperties) {
        super(pMaterial, ArmorItem.Type.BOOTS, pProperties);
//?}
    }

    public static void handleFallEvent(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            for (ItemStack s : player.getArmorSlots()) {
                if (s.getItem() instanceof SlimeBootsItem) {
                    if (event.getDistance() > 3f) {
                        player.push(0, 0.75, 0);
//? if 1.19.2 {
                        if (player.level.isClientSide) {
//?} else {
                        if (player.level().isClientSide) {
//?}
                            player.playSound(SoundEvents.SLIME_SQUISH, 1f, 1f);
                        }
                        event.setCanceled(true);
                    }
                    return;
                }
            }
        }
    }

//? if <1.21 {
    public static void handleJumpEvent(LivingJumpEvent event) {
//?} else {
    public static void handleJumpEvent(LivingEvent.LivingJumpEvent event) {
//?}
        if (event.getEntity() instanceof Player player) {
//? if 1.19.2 {
            if (player.isShiftKeyDown() && player.isOnGround() && !player.getCooldowns().isOnCooldown(ItemRegistry.slime_boots.get())) {
//?} else {
            if (player.isShiftKeyDown() && player.onGround() && !player.getCooldowns().isOnCooldown(ItemRegistry.slime_boots.get())) {
//?}
                for (ItemStack s : player.getArmorSlots()) {
                    if (s.getItem() instanceof SlimeBootsItem) {
                        player.push(0, 1.25D, 0);
//? if 1.19.2 {
                        if (player.level.isClientSide) {
//?} else {
                        if (player.level().isClientSide) {
//?}
                            player.playSound(SoundEvents.SLIME_JUMP, 1f, 1f);
                        }
                        player.getCooldowns().addCooldown(ItemRegistry.slime_boots.get(), CommonConfig.slime_boots_cooldown.get());
                        return;
                    }
                }
            }
        }
    }
}
