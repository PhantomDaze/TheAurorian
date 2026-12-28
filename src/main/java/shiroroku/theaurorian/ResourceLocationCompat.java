package shiroroku.theaurorian;

import net.minecraft.resources.ResourceLocation;

/** 最小跨版本示例：验证 1.21 的 ResourceLocation 工厂与旧版构造器。 */
public final class ResourceLocationCompat {
    private ResourceLocationCompat() {
    }

    public static ResourceLocation id(String namespace, String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
        //?}
        //? if <1.21 {
        /*return new ResourceLocation(namespace, path);
        *///?}
    }
}
