package shiroroku.theaurorian.Util;

import net.minecraft.resources.ResourceLocation;
import shiroroku.theaurorian.TheAurorian;

/**
 * 跨版本 ResourceLocation 构造适配。
 * 1.21 起移除了公开构造器，统一改用静态工厂，避免每个调用点重复条件分支。
 */
public final class ResourceUtil {

    private ResourceUtil() {
    }

    public static ResourceLocation id(String path) {
        return id(TheAurorian.MODID, path);
    }

    /** 等价于旧版 {@code new ResourceLocation(String)} / 1.21 的 {@link ResourceLocation#parse(String)}。 */
    public static ResourceLocation parse(String location) {
//? if >=1.21 {
        return ResourceLocation.parse(location);
//?} else {
        return new ResourceLocation(location);
//?}
    }

    public static ResourceLocation id(String namespace, String path) {
//? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
//?} else {
        return new ResourceLocation(namespace, path);
//?}
    }
}
