package shiroroku.theaurorian.Entities.AurorianArrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//? if <1.21 {
//?} else {
import net.minecraft.world.phys.Vec3;
//?}
import shiroroku.theaurorian.Registry.EntityRegistry;
import shiroroku.theaurorian.Registry.ItemRegistry;

public class CrystalArrowEntity extends AurorianArrowEntity {

    private static final Item item = ItemRegistry.crystal_arrow.get();
//? if 1.19.2 {
    private static final float damage = 2.0f;
    private static final float weight = 0f;
//?} else if 1.20.1 {
    private static final float damage = 2.0F;
    private static final float weight = 0.0F;
//?} else {
    // PR2 damage 2.0; PR3 KB 2; PR4 velocity 0.45
    private static final float damage = 2.0f;
    private static final float weight = 0f;
    /** Upstream setKnockbackStrength(2) — 1.21 arrows no longer expose setKnockback. */
    private static final double KNOCKBACK = 2.0D;
//?}

    public CrystalArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel) {
        super(pEntityType, pLevel, item, damage, weight);
//? if 1.20.1 {
        this.setKnockback(2);
//?} else {
//?}
    }

//? if 1.19.2 {
    {
        this.setKnockback(2);
//?} else if 1.20.1 {
    public CrystalArrowEntity(Level pLevel, double pX, double pY, double pZ) {
        super(EntityRegistry.crystal_arrow.get(), pLevel, pX, pY, pZ, item, damage, weight);
        this.setKnockback(2);
    }

    public CrystalArrowEntity(Level pLevel, LivingEntity pShooter) {
        super(EntityRegistry.crystal_arrow.get(), pLevel, pShooter, item, damage, weight);
        this.setKnockback(2);
//?} else {
    public CrystalArrowEntity(Level pLevel, double pX, double pY, double pZ) {
        super(EntityRegistry.crystal_arrow.get(), pLevel, pX, pY, pZ, item, damage, weight);
    }

    public CrystalArrowEntity(Level pLevel, LivingEntity pShooter) {
        super(EntityRegistry.crystal_arrow.get(), pLevel, pShooter, item, damage, weight);
//?}
    }

    @Override
    public float getShootVelocityMultiplier() {
//? if <1.21 {
        return 0.45F;
//?} else {
        return 0.45f;
    }

    @Override
    protected void doKnockback(LivingEntity entity, net.minecraft.world.damagesource.DamageSource damageSource) {
        double resist = Math.max(0.0, 1.0 - entity.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
        Vec3 push = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(KNOCKBACK * 0.6 * resist);
        if (push.lengthSqr() > 0.0) {
            entity.push(push.x, 0.1, push.z);
        }
//?}
    }

    @Override
//? if <1.21 {
    protected ItemStack getPickupItem() {
//?} else {
    protected ItemStack getDefaultPickupItem() {
//?}
        // 使用静态 item：1.21.1 的 AbstractArrow 构造期会调用本方法，实例字段尚未赋值。
        return new ItemStack(item);
    }
//? if 1.19.2 {

    public CrystalArrowEntity(Level pLevel, double pX, double pY, double pZ) {
        super(EntityRegistry.crystal_arrow.get(), pLevel, pX, pY, pZ, item, damage, weight);
    }

    public CrystalArrowEntity(Level pLevel, LivingEntity pShooter) {
        super(EntityRegistry.crystal_arrow.get(), pLevel, pShooter, item, damage, weight);
    }
//?} else {
//?}
}
