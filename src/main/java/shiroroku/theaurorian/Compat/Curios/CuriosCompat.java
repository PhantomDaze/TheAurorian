//? if <1.21 {
package shiroroku.theaurorian.Compat.Curios;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import shiroroku.theaurorian.TheAurorian;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;


@Mod.EventBusSubscriber(modid = TheAurorian.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CuriosCompat {

    @SubscribeEvent
    public static void enqueueIMC(InterModEnqueueEvent evt) {
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE, () -> SlotTypePreset.NECKLACE.getMessageBuilder().size(1).build());
    }

}
//?} else {
package shiroroku.theaurorian.Compat.Curios;

/**
 * Curios 9.x integration.
 * <p>
 * Necklace slot is declared via datapack:
 * {@code data/theaurorian/curios/slots/necklace.json} and
 * {@code data/curios/tags/item/necklace.json}.
 * IMC {@code SlotTypeMessage} is removed (deprecated/removed path on Curios 9).
 */
public final class CuriosCompat {
    private CuriosCompat() {
    }
}
//?}
