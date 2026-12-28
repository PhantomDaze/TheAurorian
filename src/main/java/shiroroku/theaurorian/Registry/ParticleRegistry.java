package shiroroku.theaurorian.Registry;
//? if <1.21 {
//?} else {

import net.minecraft.core.registries.Registries;
//?}

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
//? if <1.21 {
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
//?} else {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
//?}
import shiroroku.theaurorian.TheAurorian;

public class ParticleRegistry {

//? if <1.21 {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, TheAurorian.MODID);
//?} else {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, TheAurorian.MODID);
//?}

//? if <1.21 {
    public static final RegistryObject<SimpleParticleType> WEEPING_WILLOW_DRIP = PARTICLES.register("weeping_willow_drip", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> AURORIAN_SLIME = PARTICLES.register("aurorian_slime", () -> new SimpleParticleType(false));
//?} else {
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WEEPING_WILLOW_DRIP = PARTICLES.register("weeping_willow_drip", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> AURORIAN_SLIME = PARTICLES.register("aurorian_slime", () -> new SimpleParticleType(false));
//?}

    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
    }
}
