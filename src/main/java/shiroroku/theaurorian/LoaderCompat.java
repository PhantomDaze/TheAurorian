package shiroroku.theaurorian;

//? if neoforge {
import net.neoforged.fml.ModList;
//?}
//? if forge {
/*import net.minecraftforge.fml.ModList;
*///?}

/** 最小跨加载器示例：验证 consts(modLoader, forge, neoforge)。 */
public final class LoaderCompat {
    private LoaderCompat() {
    }

    public static String loaderName() {
        //? if neoforge {
        return "neoforge";
        //?}
        //? if forge {
        /*return "forge";
        *///?}
    }

    public static boolean isSelfLoaded() {
        return ModList.get().isLoaded("theaurorian");
    }
}
