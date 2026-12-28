package shiroroku.theaurorian.Registry;
import shiroroku.theaurorian.Util.ResourceUtil;
//? if <1.21 {
//?} else {

import net.minecraft.core.registries.Registries;
//?}

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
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

public class SoundRegistry {

//? if <1.21 {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TheAurorian.MODID);
//?} else {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TheAurorian.MODID);
//?}

//? if 1.19.2 {
    public static final RegistryObject<SoundEvent> MUSIC = SOUNDS.register("music", () -> new SoundEvent(ResourceUtil.id(TheAurorian.MODID, "music")));
    public static final RegistryObject<SoundEvent> WEEPING_WILLOW_BELL = SOUNDS.register("weepingwillowbell", () -> new SoundEvent(ResourceUtil.id(TheAurorian.MODID, "weepingwillowbell")));
//?} else if 1.20.1 {
    public static final RegistryObject<SoundEvent> MUSIC = SOUNDS.register("music", () -> SoundEvent.createVariableRangeEvent(ResourceUtil.id(TheAurorian.MODID, "music")));
    public static final RegistryObject<SoundEvent> WEEPING_WILLOW_BELL = SOUNDS.register("weepingwillowbell", () -> SoundEvent.createVariableRangeEvent(ResourceUtil.id(TheAurorian.MODID, "weepingwillowbell")));
//?} else {
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC = SOUNDS.register("music", () -> SoundEvent.createVariableRangeEvent(ResourceUtil.id(TheAurorian.MODID, "music")));
    public static final DeferredHolder<SoundEvent, SoundEvent> WEEPING_WILLOW_BELL = SOUNDS.register("weepingwillowbell", () -> SoundEvent.createVariableRangeEvent(ResourceUtil.id(TheAurorian.MODID, "weepingwillowbell")));
//?}

    /**
     * Aurorian background music (min 1200t / max 3600t delay, matching upstream).
     */
    public static Music getMusic() {
//? if 1.19.2 {
        return new Music(MUSIC.get(), 1200, 3600, false);
//?} else if 1.20.1 {
        return new Music(MUSIC.getHolder().orElseThrow(), 1200, 3600, false);
//?} else {
        return new Music(MUSIC, 1200, 3600, false);
//?}
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
