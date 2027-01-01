package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;

/**
 * 把旧版（1.19.2 / 1.20.1）配方 JSON 转换为 1.21+（NeoForge）配方的结构。
 *
 * <p>纯 Gson 实现，不依赖 Minecraft 类，由 {@link DataGenRecipes} 在 1.21+ 输出前调用。
 * 输入不会被修改，返回全新的 JSON 树。</p>
 */
public final class RecipeAdapter {

    private static final String FORGE_PREFIX = "forge:";
    private static final String C_PREFIX = "c:";
    private static final String FORGE_MOD_LOADED = "forge:mod_loaded";
    private static final String NEOFORGE_MOD_LOADED = "neoforge:mod_loaded";
    private static final String FORGE_GLASS = "forge:glass";
    private static final String C_GLASS_BLOCKS = "c:glass_blocks";
    private static final String FORGE_RODS_WOODEN = "forge:rods/wooden";
    private static final String C_RODS_WOODEN = "c:rods/wooden";

    private RecipeAdapter() {
    }

    /**
     * 深拷贝旧版配方并转换为 1.21+ 结构：
     * <ul>
     *   <li>顶层 {@code result}/{@code output}：字符串包装为 {@code {"id": ...}}；
     *       对象中的 {@code item} 改为 {@code id}、{@code nbt} 改为 {@code components}；</li>
     *   <li>{@code conditions} 中的 {@code forge:mod_loaded} 改为 {@code neoforge:mod_loaded}；</li>
     *   <li>{@code tag} 值：{@code forge:glass} 改为 {@code c:glass_blocks}，
     *       {@code forge:rods/wooden} 改为 {@code c:rods/wooden}，其余 {@code forge:*} 改为 {@code c:*}；</li>
     *   <li>{@code ingredient}/{@code input}/{@code catalyst} 中的 {@code item} 键保持不变。</li>
     * </ul>
     */
    public static JsonObject toModern(JsonObject legacy) {
        JsonObject modern = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : legacy.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if ("result".equals(key) || "output".equals(key)) {
                modern.add(key, convertOutput(value));
            } else if ("conditions".equals(key)) {
                modern.add(key, convertConditions(value));
            } else {
                modern.add(key, copy(value));
            }
        }
        return modern;
    }

    /** 转换顶层的 result / output：字符串结果与带 item/nbt 的对象结果。 */
    private static JsonElement convertOutput(JsonElement value) {
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            JsonObject out = new JsonObject();
            out.addProperty("id", value.getAsString());
            return out;
        }
        if (value.isJsonObject()) {
            JsonObject out = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : value.getAsJsonObject().entrySet()) {
                String key = entry.getKey();
                JsonElement field = entry.getValue();
                if ("item".equals(key)) {
                    out.add("id", copy(field));
                } else if ("nbt".equals(key)) {
                    out.add("components", copy(field));
                } else {
                    out.add(key, copy(field));
                }
            }
            return out;
        }
        return copy(value);
    }

    /** 转换 conditions 数组：仅更新 forge:mod_loaded 条件类型，其余字段深拷贝。 */
    private static JsonElement convertConditions(JsonElement value) {
        if (!value.isJsonArray()) {
            return copy(value);
        }
        JsonArray out = new JsonArray();
        for (JsonElement condition : value.getAsJsonArray()) {
            if (condition.isJsonObject()) {
                JsonObject converted = new JsonObject();
                for (Map.Entry<String, JsonElement> entry : condition.getAsJsonObject().entrySet()) {
                    String key = entry.getKey();
                    JsonElement field = entry.getValue();
                    if ("type".equals(key) && field.isJsonPrimitive() && field.getAsJsonPrimitive().isString()
                            && FORGE_MOD_LOADED.equals(field.getAsString())) {
                        converted.addProperty(key, NEOFORGE_MOD_LOADED);
                    } else {
                        converted.add(key, copy(field));
                    }
                }
                out.add(converted);
            } else {
                out.add(copy(condition));
            }
        }
        return out;
    }

    /** 深拷贝任意 JSON 节点，并递归改写 {@code tag} 字段中的命名空间。 */
    private static JsonElement copy(JsonElement element) {
        if (element.isJsonObject()) {
            JsonObject out = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                String key = entry.getKey();
                JsonElement value = entry.getValue();
                if ("tag".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    out.addProperty(key, modernTag(value.getAsString()));
                } else {
                    out.add(key, copy(value));
                }
            }
            return out;
        }
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                out.add(copy(item));
            }
            return out;
        }
        return element.deepCopy();
    }

    /** 把旧版 Forge 标签名映射为 1.21+ 的 c 命名空间标签名。 */
    private static String modernTag(String tag) {
        if (FORGE_GLASS.equals(tag)) {
            return C_GLASS_BLOCKS;
        }
        if (FORGE_RODS_WOODEN.equals(tag)) {
            return C_RODS_WOODEN;
        }
        if (tag.startsWith(FORGE_PREFIX)) {
            return C_PREFIX + tag.substring(FORGE_PREFIX.length());
        }
        return tag;
    }
}
