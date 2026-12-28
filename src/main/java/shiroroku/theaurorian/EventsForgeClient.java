package shiroroku.theaurorian;

//? if <1.21 {
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
//?}
import shiroroku.theaurorian.Renderers.AurorianiteShovelBlockOutline;
import shiroroku.theaurorian.Renderers.UmbraPickaxeBlockOutline;

//? if <1.21 {
@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
//?} else {
@EventBusSubscriber(modid = TheAurorian.MODID, value = Dist.CLIENT)
//?}
public class EventsForgeClient {

    @SubscribeEvent
    public static void onRenderOutline(RenderHighlightEvent.Block event) {
        UmbraPickaxeBlockOutline.onRenderOutline(event);
        AurorianiteShovelBlockOutline.onRenderOutline(event);
    }

}
