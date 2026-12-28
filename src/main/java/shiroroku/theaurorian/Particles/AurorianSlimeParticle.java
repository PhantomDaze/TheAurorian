package shiroroku.theaurorian.Particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.ItemStack;
import shiroroku.theaurorian.Registry.ItemRegistry;

/**
 * Landing/squish particles for dungeon slime (upstream AurorianSlimeParticle).
 * Subclass so the protected BreakingItemParticle ctor is accessible.
 */
public class AurorianSlimeParticle extends BreakingItemParticle {

    protected AurorianSlimeParticle(ClientLevel level, double x, double y, double z, ItemStack stack) {
        super(level, x, y, z, stack);
    }

//? if 1.19.2 {
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        public Provider(SpriteSet sprites) {
        }

//?} else {
    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
//?}
        @Override
//? if <1.21 {
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new AurorianSlimeParticle(level, x, y, z,
                    new ItemStack(ItemRegistry.aurorian_slime_ball.get()));
//?} else {
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new AurorianSlimeParticle(level, x, y, z, new ItemStack(ItemRegistry.aurorian_slime_ball.get()));
//?}
        }
    }
}
