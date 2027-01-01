package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;

/**
 * 把共享 canonical（1.20.1）世界生成 JSON 适配为 1.19.2 / 1.21.1 的结构。
 *
 * <p>纯 Gson 实现，不依赖 Minecraft 类，由 {@link DataGenWorldgen} 在输出前调用。
 * 输入不会被修改，返回全新的 JSON 树。</p>
 *
 * <p>1.19.2（{@link #toLegacy}）：仅 {@code worldgen/biome/*} 需要转换——</p>
 * <ul>
 *   <li>构造新对象，在遇到 {@code effects} 之前插入顶层 {@code precipitation}（由 canonical 的
 *       {@code has_precipitation} 决定：{@code false} → {@code "none"}，{@code true} → {@code "rain"}），
 *       并跳过 {@code has_precipitation}；</li>
 *   <li>{@code effects.music} 中的 {@code "sound"} 键转换为 {@code "event": {"sound": 原值}}，
 *       其余键（{@code replace_current_music} / {@code max_delay} / {@code min_delay} 等）保持原顺序与位置；</li>
 *   <li>biome 以外的条目以及其它字段均原样深拷贝。</li>
 * </ul>
 *
 * <p>1.21.1（{@link #toModern}）：对所有条目递归深拷贝——</p>
 * <ul>
 *   <li>遇到恰为 {@code {"type": "minecraft:uniform", "value": {...}}} 且 {@code value} 仅含
 *       {@code min_inclusive} / {@code max_inclusive} 的对象时，输出为
 *       {@code {"type": "minecraft:uniform", "min_inclusive": 原 min, "max_inclusive": 原 max}}
 *       （{@code type} 在最前，{@code value} 内键顺序保持不变）；</li>
 *   <li>没有 {@code value} 键的 uniform 对象（如 height_range 的
 *       {@code {"type": "minecraft:uniform", "min_inclusive": {"absolute": ...}, "max_inclusive": {...}}}）
 *       保持不变；</li>
 *   <li>其余节点原样深拷贝。</li>
 * </ul>
 */
public final class WorldgenAdapter {

    private static final String TYPE = "type";
    private static final String VALUE = "value";
    private static final String UNIFORM = "minecraft:uniform";
    private static final String MIN_INCLUSIVE = "min_inclusive";
    private static final String MAX_INCLUSIVE = "max_inclusive";
    private static final String WORLDGEN = "worldgen";
    private static final String BIOME_PREFIX = "biome/";
    private static final String PRECIPITATION = "precipitation";
    private static final String HAS_PRECIPITATION = "has_precipitation";
    private static final String NONE = "none";
    private static final String RAIN = "rain";
    private static final String EFFECTS = "effects";
    private static final String MUSIC = "music";
    private static final String SOUND = "sound";
    private static final String EVENT = "event";

    private WorldgenAdapter() {
    }

    /**
     * 把 canonical（1.20.1）JSON 转换为 1.19.2 结构。
     *
     * <p>仅当 {@code entry.dir()} 为 {@code "worldgen"} 且路径以 {@code "biome/"} 开头时转换 biome；
     * 其余条目直接深拷贝。</p>
     *
     * @param entry     世界生成条目（用于判断是否为 biome）
     * @param canonical canonical 的 1.20.1 JSON
     * @return 全新的 1.19.2 JSON 树，不修改 {@code canonical}
     */
    public static JsonObject toLegacy(WorldgenData.Entry entry, JsonObject canonical) {
        if (WORLDGEN.equals(entry.dir()) && entry.path().startsWith(BIOME_PREFIX)) {
            return convertLegacyBiome(canonical);
        }
        return canonical.deepCopy();
    }

    /**
     * 把 canonical（1.20.1）JSON 转换为 1.21.1 结构。
     *
     * <p>对所有条目一视同仁：递归深拷贝并拍平 uniform 包装（详见类注释）。</p>
     *
     * @param entry     世界生成条目
     * @param canonical canonical 的 1.20.1 JSON
     * @return 全新的 1.21.1 JSON 树，不修改 {@code canonical}
     */
    public static JsonObject toModern(WorldgenData.Entry entry, JsonObject canonical) {
        return convertModernObject(canonical);
    }

    /**
     * 把 1.20.1 的 biome 转换为 1.19.2 结构：
     * 跳过 {@code has_precipitation}，在 {@code effects} 之前插入 {@code precipitation}，
     * 并把 {@code effects.music.sound} 包装为 {@code event}。
     */
    private static JsonObject convertLegacyBiome(JsonObject canonical) {
        JsonObject legacy = new JsonObject();
        boolean precipitationAdded = false;
        for (Map.Entry<String, JsonElement> field : canonical.entrySet()) {
            String key = field.getKey();
            JsonElement value = field.getValue();
            if (HAS_PRECIPITATION.equals(key)) {
                continue;
            }
            if (EFFECTS.equals(key)) {
                // 1.19.2 的 precipitation 位于 effects 之前
                legacy.addProperty(PRECIPITATION, legacyPrecipitation(canonical));
                precipitationAdded = true;
                legacy.add(key, convertLegacyEffects(value));
            } else {
                legacy.add(key, value.deepCopy());
            }
        }
        // 防御：canonical 缺少 effects 时仍保留 precipitation
        if (!precipitationAdded) {
            legacy.addProperty(PRECIPITATION, legacyPrecipitation(canonical));
        }
        return legacy;
    }

    /** 由 canonical 的 has_precipitation 决定 1.19.2 的 precipitation 字符串：false → none，true → rain。 */
    private static String legacyPrecipitation(JsonObject canonical) {
        JsonElement hasPrecipitation = canonical.get(HAS_PRECIPITATION);
        if (hasPrecipitation != null && hasPrecipitation.isJsonPrimitive()
                && hasPrecipitation.getAsJsonPrimitive().isBoolean() && hasPrecipitation.getAsBoolean()) {
            return RAIN;
        }
        return NONE;
    }

    /** 深拷贝 effects 对象，并把其中的 music 转换为 1.19.2 结构。 */
    private static JsonElement convertLegacyEffects(JsonElement effects) {
        if (!effects.isJsonObject()) {
            return effects.deepCopy();
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> field : effects.getAsJsonObject().entrySet()) {
            if (MUSIC.equals(field.getKey())) {
                out.add(field.getKey(), convertLegacyMusic(field.getValue()));
            } else {
                out.add(field.getKey(), field.getValue().deepCopy());
            }
        }
        return out;
    }

    /** 把 music 对象中的 sound 键转换为 event 对象（event 内含 sound 原值），其余键顺序不变。 */
    private static JsonElement convertLegacyMusic(JsonElement music) {
        if (!music.isJsonObject()) {
            return music.deepCopy();
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> field : music.getAsJsonObject().entrySet()) {
            if (SOUND.equals(field.getKey())) {
                JsonObject event = new JsonObject();
                event.add(SOUND, field.getValue().deepCopy());
                out.add(EVENT, event);
            } else {
                out.add(field.getKey(), field.getValue().deepCopy());
            }
        }
        return out;
    }

    /** 递归深拷贝任意 JSON 节点，并拍平 uniform 包装。 */
    private static JsonElement convertModern(JsonElement element) {
        if (element.isJsonObject()) {
            return convertModernObject(element.getAsJsonObject());
        }
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                out.add(convertModern(item));
            }
            return out;
        }
        return element.deepCopy();
    }

    /** 转换单个 JSON 对象：遇到可拍平的 uniform 包装则拍平，否则递归深拷贝各字段。 */
    private static JsonObject convertModernObject(JsonObject source) {
        if (isFlattenableUniform(source)) {
            return flattenUniform(source);
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> field : source.entrySet()) {
            out.add(field.getKey(), convertModern(field.getValue()));
        }
        return out;
    }

    /**
     * 判断对象是否为可拍平的 1.20.1 uniform 包装：
     * 恰含 {@code type} 与 {@code value} 两键，{@code type} 为 {@code "minecraft:uniform"}，
     * 且 {@code value} 为仅含 {@code min_inclusive} / {@code max_inclusive} 的对象。
     */
    private static boolean isFlattenableUniform(JsonObject source) {
        if (source.size() != 2 || !source.has(TYPE) || !source.has(VALUE)) {
            return false;
        }
        JsonElement type = source.get(TYPE);
        if (!type.isJsonPrimitive() || !type.getAsJsonPrimitive().isString()
                || !UNIFORM.equals(type.getAsString())) {
            return false;
        }
        JsonElement value = source.get(VALUE);
        if (!value.isJsonObject()) {
            return false;
        }
        JsonObject range = value.getAsJsonObject();
        return range.size() == 2 && range.has(MIN_INCLUSIVE) && range.has(MAX_INCLUSIVE);
    }

    /** 把 uniform 包装拍平：type 在最前，随后按原顺序保留 value 内的 min_inclusive / max_inclusive。 */
    private static JsonObject flattenUniform(JsonObject source) {
        JsonObject out = new JsonObject();
        out.add(TYPE, source.get(TYPE).deepCopy());
        JsonObject range = source.get(VALUE).getAsJsonObject();
        for (Map.Entry<String, JsonElement> field : range.entrySet()) {
            out.add(field.getKey(), convertModern(field.getValue()));
        }
        return out;
    }
}
