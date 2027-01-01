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
//? if <1.21 {
    private final Float weight;
//?} else {
    private final float weight;
//?}

//? if <1.21 {
    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pLevel);
//?} else {
    public AurorianArrowEntity(EntityType<? extends AbstractArrow> type, Level level, Item arrowItem, float damage, Float weight) {
        super(type, level);
//?}
        this.arrowItem = arrowItem;
//? if <1.21 {
        this.weight = weight;
//?} else {
        this.weight = weight == null ? 0f : weight;
//?}
        this.setBaseDamage(damage);
    }

//? if <1.21 {
    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, double pX, double pY, double pZ, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pX, pY, pZ, pLevel);
//?} else {
    public AurorianArrowEntity(EntityType<? extends AbstractArrow> type, Level level, double x, double y, double z, Item arrowItem, float damage, Float weight) {
        super(type, x, y, z, level, new ItemStack(arrowItem), null);
//?}
        this.arrowItem = arrowItem;
//? if <1.21 {
        this.weight = weight;
//?} else {
        this.weight = weight == null ? 0f : weight;
//?}
        this.setBaseDamage(damage);
    }

//? if <1.21 {
    public AurorianArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel, LivingEntity pShooter, Item arrowItem, float damage, Float weight) {
        super(pEntityType, pShooter, pLevel);
//?} else {
    public AurorianArrowEntity(EntityType<? extends AbstractArrow> type, Level level, LivingEntity shooter, Item arrowItem, float damage, Float weight) {
        super(type, shooter, level, new ItemStack(arrowItem), null);
//?}
        this.arrowItem = arrowItem;
//? if <1.21 {
        this.weight = weight;
//?} else {
        this.weight = weight == null ? 0f : weight;
//?}
        this.setBaseDamage(damage);
    }

    /** Upstream multiplies shoot velocity (Cerulean 1.5, Crystal 0.45). */
    public float getShootVelocityMultiplier() {
//? if <1.21 {
        return 1.0F;
//?} else {
        return 1.0f;
//?}
    }

    @Override
//? if 1.19.2 {
    public void shoot(double pX, double pY, double pZ, float pVelocity, float pInaccuracy) {
        super.shoot(pX, pY, pZ, pVelocity * getShootVelocityMultiplier(), pInaccuracy);
//?} else if 1.20.1 {
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity * this.getShootVelocityMultiplier(), inaccuracy);
//?} else {
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity * getShootVelocityMultiplier(), inaccuracy);
//?}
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
//? if <1.21 {
    protected ItemStack getPickupItem() {
//?} else {
    protected ItemStack getDefaultPickupItem() {
//?}
        // 1.21.1 的 AbstractArrow 字段初始化器会在子类构造器给 arrowItem 赋值之前调用本方法，
        // 此时实例字段仍为 null；兜底返回 EMPTY，具体箭矢由子类用静态物品字段覆盖。
        return arrowItem == null ? ItemStack.EMPTY : new ItemStack(arrowItem);
    }
}
