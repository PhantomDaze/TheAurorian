package shiroroku.theaurorian;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

//? if >=1.20 {
import net.minecraft.core.registries.BuiltInRegistries;
//?}
//? if <1.20 {
/*import net.minecraftforge.registries.ForgeRegistries;
*///?}

/** 最小跨版本示例：验证 1.19.2 与 1.20+ 的注册表 API 分支。 */
public final class RegistryCompat {
    private RegistryCompat() {
    }

    public static ResourceLocation diamondId() {
        //? if >=1.20 {
        return BuiltInRegistries.ITEM.getKey(Items.DIAMOND);
        //?}
        //? if <1.20 {
        /*return ForgeRegistries.ITEMS.getKey(Items.DIAMOND);
        *///?}
    }
}
