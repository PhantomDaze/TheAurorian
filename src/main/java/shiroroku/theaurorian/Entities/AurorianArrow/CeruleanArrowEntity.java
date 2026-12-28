package shiroroku.theaurorian.Entities.AurorianArrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import shiroroku.theaurorian.Registry.EntityRegistry;
import shiroroku.theaurorian.Registry.ItemRegistry;

public class CeruleanArrowEntity extends AurorianArrowEntity {

    private static final Item item = ItemRegistry.cerulean_arrow.get();
    // PR1: upstream damage 1.0; PR4 velocity handled via shoot multiplier 1.5 in AurorianArrowEntity
    private static final float damage = 1.0f;
    private static final float weight = 0f;

    public CeruleanArrowEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel) {
        super(pEntityType, pLevel, item, damage, weight);
    }

//? if 1.19.2 {
    @Override
    public float getShootVelocityMultiplier() {
        return 1.5F;
    }

//?} else {
//?}
    public CeruleanArrowEntity(Level pLevel, double pX, double pY, double pZ) {
        super(EntityRegistry.cerulean_arrow.get(), pLevel, pX, pY, pZ, item, damage, weight);
    }

    public CeruleanArrowEntity(Level pLevel, LivingEntity pShooter) {
        super(EntityRegistry.cerulean_arrow.get(), pLevel, pShooter, item, damage, weight);
    }
//? if 1.19.2 {
//?} else if 1.20.1 {

    @Override
    public float getShootVelocityMultiplier() {
        return 1.5F;
    }
//?} else {

    @Override
    public float getShootVelocityMultiplier() {
        return 1.5f;
    }
//?}
}
