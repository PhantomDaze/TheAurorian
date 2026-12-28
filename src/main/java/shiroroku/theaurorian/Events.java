package shiroroku.theaurorian;

//? if <1.21 {
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
//?}
import shiroroku.theaurorian.Registry.EntityRegistry;

//? if <1.21 {
@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
//?} else {
@EventBusSubscriber(modid = TheAurorian.MODID)
//?}
public class Events {

    @SubscribeEvent
    public static void entityAttributeCreation(EntityAttributeCreationEvent event) {
        EntityRegistry.entityAttributeCreation(event);
    }

    @SubscribeEvent
//? if <1.21 {
    public static void spawnPlacementRegister(SpawnPlacementRegisterEvent event) {
//?} else {
    public static void spawnPlacementRegister(RegisterSpawnPlacementsEvent event) {
//?}
        EntityRegistry.registerSpawnPlacements(event);
    }

}
