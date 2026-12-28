//? if <1.21 {
package shiroroku.theaurorian.Items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.ItemRegistry;

import java.awt.*;

public class BaseAurorianTea extends BaseAurorianItem {

    public final int color;

    public BaseAurorianTea(Color color, Properties pProperties) {
        super(pProperties);
        this.color = color.getRGB();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        // 对齐上游 1.12.2：16 tick = 0.8s（移植默认是 32）
        return 16;
    }

    public static FoodProperties.Builder foodProperties() {
        return new FoodProperties.Builder().nutrition(0).fast().saturationMod(0).alwaysEat();
    }

    public static Properties properties() {
        return ItemRegistry.defaultProp().stacksTo(16);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        Player player = pLivingEntity instanceof Player ? (Player) pLivingEntity : null;
        if (player != null) {
            player.getInventory().add(new ItemStack(ItemRegistry.cup.get()));
        }
        return super.finishUsingItem(pStack, pLevel, pLivingEntity);
    }
}
//?} else {
package shiroroku.theaurorian.Items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.ItemRegistry;

import java.awt.*;

public class BaseAurorianTea extends BaseAurorianItem {

    public final int color;

    public BaseAurorianTea(Color color, Properties pProperties) {
        super(pProperties);
        this.color = color.getRGB();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack pStack, LivingEntity pEntity) {
        // 对齐上游 1.12.2：16 tick = 0.8s
        return 16;
    }

    public static FoodProperties.Builder foodProperties() {
        // alwaysEdible：饥饿值已满时仍可饮用
        return new FoodProperties.Builder().nutrition(0).fast().saturationModifier(0).alwaysEdible();
    }

    public static Properties properties() {
        return ItemRegistry.defaultProp().stacksTo(16);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        Player player = pLivingEntity instanceof Player ? (Player) pLivingEntity : null;
        if (player != null) {
            player.getInventory().add(new ItemStack(ItemRegistry.cup.get()));
        }
        return super.finishUsingItem(pStack, pLevel, pLivingEntity);
    }
}
//?}
