//? if <1.21 {
package shiroroku.theaurorian.Items;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * Keeper boss bow. A fully pulled shot fires three arrows with high spread.
 */
public class KeepersBowItem extends BaseAurorianBow {

    public KeepersBowItem(Properties pProperties) {
        super(pProperties);
    }

    // Keep vanilla bow use duration (72000). The use tick is restarted after a
    // full draw so holding right-click continues to fire volleys automatically.

    @Override
    public void onUseTick(Level pLevel, LivingEntity pEntityLiving, ItemStack pStack, int pRemainingUseDuration) {
        if (!(pEntityLiving instanceof Player player)) {
            return;
        }

        int charge = this.getUseDuration(pStack) - pRemainingUseDuration;
        if (charge < BowItem.MAX_DRAW_DURATION) {
            return;
        }

        float power = getPowerForTime(charge);
        if (power < 1.0F) {
            return;
        }

        // The item description promises three arrows after every full draw.
        for (int arrow = 0; arrow < 3; arrow++) {
            this.fireArrow(pStack, pLevel, player, power);
        }

        // A normal stop does not call releaseUsing, so the volley is not fired twice.
        player.stopUsingItem();
        if (player.getAbilities().instabuild || !player.getProjectile(pStack).isEmpty()) {
            player.startUsingItem(player.getUsedItemHand());
        }
    }

    @Override
    public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pEntityLiving, int pTimeLeft) {
        // Volleys are emitted by onUseTick; releasing before a full draw does nothing.
    }

    private void fireArrow(ItemStack pStack, Level pLevel, Player player, float f) {
        boolean flag = player.getAbilities().instabuild || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, pStack) > 0;
        ItemStack itemstack = player.getProjectile(pStack);
        if (!itemstack.isEmpty() || flag) {
            if (itemstack.isEmpty()) {
                itemstack = new ItemStack(Items.ARROW);
            }
            boolean flag1 = player.getAbilities().instabuild || (itemstack.getItem() instanceof ArrowItem arrowitem && arrowitem.isInfinite(itemstack, pStack, player));
            if (!pLevel.isClientSide) {
                ArrowItem arrowitem1 = (ArrowItem) (itemstack.getItem() instanceof ArrowItem ? itemstack.getItem() : Items.ARROW);
                AbstractArrow abstractarrow = arrowitem1.createArrow(pLevel, itemstack, player);
                abstractarrow = this.customArrow(abstractarrow);
                abstractarrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, f * 3.0F, 6.0F);
                if (f == 1.0F) {
                    abstractarrow.setCritArrow(true);
                }
                int j = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, pStack);
                if (j > 0) {
                    abstractarrow.setBaseDamage(abstractarrow.getBaseDamage() + (double) j * 0.5D + 0.5D);
                }
                int k = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, pStack);
                if (k > 0) {
                    abstractarrow.setKnockback(k);
                }
                if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, pStack) > 0) {
                    abstractarrow.setSecondsOnFire(100);
                }
                pStack.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(player.getUsedItemHand()));
                if (flag1 || player.getAbilities().instabuild && (itemstack.is(Items.SPECTRAL_ARROW) || itemstack.is(Items.TIPPED_ARROW))) {
                    abstractarrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                }
                pLevel.addFreshEntity(abstractarrow);
            }
            pLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (pLevel.getRandom().nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            if (!flag1 && !player.getAbilities().instabuild) {
                itemstack.shrink(1);
                if (itemstack.isEmpty()) {
                    player.getInventory().removeItem(itemstack);
                }
            }
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }
}
//?} else {
package shiroroku.theaurorian.Items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Keeper boss bow. A fully pulled shot fires three arrows with high spread.
 */
public class KeepersBowItem extends BaseAurorianBow {

    public KeepersBowItem(Properties properties) {
        super(properties);
    }

    // Keep vanilla bow use duration (72000). The use tick is restarted after a
    // full draw so holding right-click continues to fire volleys automatically.

    @Override
    public void onUseTick(Level level, LivingEntity entityLiving, ItemStack stack, int remainingUseDuration) {
        if (!(entityLiving instanceof Player player)) {
            return;
        }

        int charge = this.getUseDuration(stack, entityLiving) - remainingUseDuration;
        if (charge < BowItem.MAX_DRAW_DURATION) {
            return;
        }

        float power = getPowerForTime(charge);
        if (power < 1.0F) {
            return;
        }

        ItemStack projectile = player.getProjectile(stack);
        if (projectile.isEmpty()) {
            return;
        }

        // The item description promises three arrows after every full draw.
        List<ItemStack> drawn = draw(stack, projectile, player);
        if (level instanceof ServerLevel serverLevel && !drawn.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                this.shoot(serverLevel, player, player.getUsedItemHand(), stack, drawn, power * 3.0F, 6.0F, power == 1.0F, null);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
        player.awardStat(Stats.ITEM_USED.get(this));

        // A normal stop does not call releaseUsing, so the volley is not fired twice.
        player.stopUsingItem();
        if (player.getAbilities().instabuild || !player.getProjectile(stack).isEmpty()) {
            player.startUsingItem(player.getUsedItemHand());
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        // Volleys are emitted by onUseTick; releasing before a full draw does nothing.
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index,
                                   float velocity, float inaccuracy, float angle, @Nullable LivingEntity target) {
        // Extra base inaccuracy for the keeper triple-shot
        super.shootProjectile(shooter, projectile, index, velocity, inaccuracy + 5.0F, angle, target);
    }
}
//?}
