package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;

/**
 * 把旧版（1.19.2 / 1.20.1）战利品表 JSON 转换为 1.21+（NeoForge）结构。
 *
 * <p>纯 Gson 实现，不依赖 Minecraft 类，由 {@link DataGenLootTables} 在 1.21.1 输出前调用。
 * 输入不会被修改，返回全新的 JSON 树。</p>
 *
 * <p>转换规则：</p>
 * <ul>
 *   <li>顶层写入按类别决定的 {@code type}：block → {@code minecraft:block}，
 *       chest → {@code minecraft:chest}，entity → {@code minecraft:entity}；</li>
 *   <li>函数 {@code minecraft:looting_enchant} 改为 {@code minecraft:enchanted_count_increase}，
 *       并在同一函数对象末尾加入 {@code "enchantment": "minecraft:looting"}；</li>
 *   <li>任意仅含 {@code min}/{@code max} 且两值均为数字的对象转为
 *       {@code {"type": "minecraft:uniform", "min": <double>, "max": <double>}}；</li>
 *   <li>条件 {@code entity_properties} 改为 {@code minecraft:entity_properties}；</li>
 *   <li>其余内容（未加前缀的 set_count/set_damage/enchant_randomly、entry type "item"、
 *       predicate.nbt 字符串以及被忽略字段）一律保持原样。</li>
 * </ul>
 */
public final class LootAdapter {

    private static final String LOOTING_ENCHANT = "minecraft:looting_enchant";
    private static final String ENCHANTED_COUNT_INCREASE = "minecraft:enchanted_count_increase";
    private static final String LOOTING = "minecraft:looting";
    private static final String LEGACY_ENTITY_PROPERTIES = "entity_properties";
    private static final String MODERN_ENTITY_PROPERTIES = "minecraft:entity_properties";
    private static final String UNIFORM = "minecraft:uniform";

    private LootAdapter() {
    }

    /**
     * 深拷贝旧版战利品表并按 1.21+ 规则转换。
     *
     * @param legacy 旧版战利品表 JSON
     * @param kind   表类别："block" / "chest" / "entity"
     */
    public static JsonObject toModern(JsonObject legacy, String kind) {
        JsonObject modern = new JsonObject();
        modern.addProperty("type", modernType(kind));
        for (Map.Entry<String, JsonElement> entry : legacy.entrySet()) {
            // 顶层 type 统一由类别决定，忽略旧值
            if ("type".equals(entry.getKey())) {
                continue;
            }
            modern.add(entry.getKey(), convert(entry.getValue()));
        }
        return modern;
    }

    private static String modernType(String kind) {
        if ("block".equals(kind)) {
            return "minecraft:block";
        }
        if ("chest".equals(kind)) {
            return "minecraft:chest";
        }
        if ("entity".equals(kind)) {
            return "minecraft:entity";
        }
        throw new IllegalArgumentException("未知的战利品表类别: " + kind);
    }

    /** 递归深拷贝并转换任意 JSON 节点。 */
    private static JsonElement convert(JsonElement element) {
        if (element.isJsonObject()) {
            return convertObject(element.getAsJsonObject());
        }
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                out.add(convert(item));
            }
            return out;
        }
        return element.deepCopy();
    }

    private static JsonObject convertObject(JsonObject source) {
        if (isNumberRange(source)) {
            return convertNumberRange(source);
        }
        if (isLootingEnchant(source)) {
            return convertLootingEnchant(source);
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if ("condition".equals(key) && isLegacyEntityProperties(value)) {
                out.addProperty(key, MODERN_ENTITY_PROPERTIES);
            } else {
                out.add(key, convert(value));
            }
        }
        return out;
    }

    /** 判断是否为仅含 min / max 且两值均为数字的数值范围对象。 */
    private static boolean isNumberRange(JsonObject source) {
        if (source.size() != 2 || !source.has("min") || !source.has("max")) {
            return false;
        }
        return isNumberPrimitive(source.get("min")) && isNumberPrimitive(source.get("max"));
    }

    private static boolean isNumberPrimitive(JsonElement element) {
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
    }

    /** {"min": a, "max": b} 转为 {"type": "minecraft:uniform", "min": a.0, "max": b.0}。 */
    private static JsonObject convertNumberRange(JsonObject source) {
        JsonObject out = new JsonObject();
        out.addProperty("type", UNIFORM);
        out.addProperty("min", source.get("min").getAsDouble());
        out.addProperty("max", source.get("max").getAsDouble());
        return out;
    }

    private static boolean isLootingEnchant(JsonObject source) {
        if (!source.has("function")) {
            return false;
        }
        JsonElement function = source.get("function");
        return function.isJsonPrimitive() && function.getAsJsonPrimitive().isString()
                && LOOTING_ENCHANT.equals(function.getAsString());
    }

    /** looting_enchant → enchanted_count_increase，并在函数对象末尾追加 looting 附魔。 */
    private static JsonObject convertLootingEnchant(JsonObject source) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            String key = entry.getKey();
            if ("function".equals(key)) {
                out.addProperty(key, ENCHANTED_COUNT_INCREASE);
            } else {
                out.add(key, convert(entry.getValue()));
            }
        }
        out.addProperty("enchantment", LOOTING);
        return out;
    }

    private static boolean isLegacyEntityProperties(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                && LEGACY_ENTITY_PROPERTIES.equals(value.getAsString());
    }
}
