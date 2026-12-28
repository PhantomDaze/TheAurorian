//? if 1.19.2 {
package shiroroku.theaurorian.Entities.AurorianArrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AurorianArrowEntity extends AbstractArrow {

    private final Item arrowItem;
    private final Float weight;

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pLevel);
        this.arrowItem = arrowItem;
        this.weight = weight;
        this.setBaseDamage(damage);
    }

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, double pX, double pY, double pZ, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pX, pY, pZ, pLevel);
        this.arrowItem = arrowItem;
        this.weight = weight;
        this.setBaseDamage(damage);
    }

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, LivingEntity pShooter, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pShooter, pLevel);
        this.arrowItem = arrowItem;
        this.weight = weight;
        this.setBaseDamage(damage);
    }

    /** Per-arrow launch-speed adjustment used by the upstream projectile tuning. */
    public float getShootVelocityMultiplier() {
        return 1.0F;
    }

    @Override
    public void shoot(double pX, double pY, double pZ, float pVelocity, float pInaccuracy) {
        super.shoot(pX, pY, pZ, pVelocity * getShootVelocityMultiplier(), pInaccuracy);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoGravity() && !this.isNoPhysics()) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, vel.y - weight, vel.z);
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(arrowItem);
    }
}
//?} else if 1.20.1 {
package shiroroku.theaurorian.Entities.AurorianArrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AurorianArrowEntity extends AbstractArrow {

    private final Item arrowItem;
    private final Float weight;

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pLevel);
        this.arrowItem = arrowItem;
        this.weight = weight;
        this.setBaseDamage(damage);
    }

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, double pX, double pY, double pZ, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pX, pY, pZ, pLevel);
        this.arrowItem = arrowItem;
        this.weight = weight;
        this.setBaseDamage(damage);
    }

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, LivingEntity pShooter, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pShooter, pLevel);
        this.arrowItem = arrowItem;
        this.weight = weight;
        this.setBaseDamage(damage);
    }

    public float getShootVelocityMultiplier() {
        return 1.0F;
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity * this.getShootVelocityMultiplier(), inaccuracy);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoGravity() && !this.isNoPhysics()) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, vel.y - weight, vel.z);
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(arrowItem);
    }
}
//?} else {
package shiroroku.theaurorian.Entities.AurorianArrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AurorianArrowEntity extends AbstractArrow {

    private final Item arrowItem;
    private final float weight;

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> type, Level level, Item arrowItem, float damage, Float weight) {
        super(type, level);
        this.arrowItem = arrowItem;
        this.weight = weight == null ? 0f : weight;
        this.setBaseDamage(damage);
    }

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> type, Level level, double x, double y, double z, Item arrowItem, float damage, Float weight) {
        super(type, x, y, z, level, new ItemStack(arrowItem), null);
        this.arrowItem = arrowItem;
        this.weight = weight == null ? 0f : weight;
        this.setBaseDamage(damage);
    }

    public AurorianArrowEntity(EntityType<? extends AbstractArrow> type, Level level, LivingEntity shooter, Item arrowItem, float damage, Float weight) {
        super(type, shooter, level, new ItemStack(arrowItem), null);
        this.arrowItem = arrowItem;
        this.weight = weight == null ? 0f : weight;
        this.setBaseDamage(damage);
    }

    /** Upstream multiplies shoot velocity (Cerulean 1.5, Crystal 0.45). */
    public float getShootVelocityMultiplier() {
        return 1.0f;
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity * getShootVelocityMultiplier(), inaccuracy);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoGravity() && !this.isNoPhysics()) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, vel.y - weight, vel.z);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(arrowItem);
    }
}
//?}
