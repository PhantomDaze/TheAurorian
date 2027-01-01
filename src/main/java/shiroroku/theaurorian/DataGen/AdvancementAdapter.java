package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.Map;

/**
 * 把 canonical（1.20.1 结构）的进度 JSON 适配为 1.19.2 与 1.21.1 的结构。
 *
 * <p>纯 Gson 实现，不依赖 Minecraft 类：1.19.2 输出前由
 * {@link DataGenAdvancements} 调用 {@link #toLegacy(String, JsonObject)}，
 * 1.21.1 输出前调用 {@link #toModern(String, JsonObject)}。</p>
 *
 * <p>两个方法都会深拷贝输入并返回全新的 JSON 树，绝不修改入参。Gson 的
 * {@link JsonObject} 内部使用 LinkedTreeMap 维护键顺序，这里一律通过
 * {@code entrySet()} 遍历、再用 {@code add} 按原顺序写入，从而保留键顺序。</p>
 */
public final class AdvancementAdapter {

    private static final String ROOT = "root";
    private static final String TEA = "tea";
    private static final String CHANGED_DIMENSION = "changed_dimension";
    private static final String ARRIVED = "arrived";
    private static final String ENTERED = "entered";
    private static final String DISPLAY = "display";
    private static final String ICON = "icon";
    private static final String ITEM = "item";
    private static final String ID = "id";
    private static final String CRITERIA = "criteria";
    private static final String REQUIREMENTS = "requirements";
    private static final String INV = "inv";
    private static final String CONDITIONS = "conditions";
    private static final String ITEMS = "items";
    private static final String TAG = "tag";
    private static final String LOCATED = "located";
    private static final String PLAYER = "player";
    private static final String PREDICATE = "predicate";
    private static final String SHOW_TOAST = "show_toast";
    private static final String ANNOUNCE_TO_CHAT = "announce_to_chat";

    /** 1.19.2 中 tea 进度直接列举的四种茶物品，顺序与旧版静态文件一致。 */
    private static final List<String> LEGACY_TEA_ITEMS = List.of(
            "theaurorian:silkberry_tea",
            "theaurorian:lavender_tea",
            "theaurorian:bright_bulb_tea",
            "theaurorian:petunia_tea");

    private AdvancementAdapter() {
    }

    /**
     * 把 canonical（1.20.1）进度转换为 1.19.2 结构：
     * <ul>
     *   <li>{@code id == "root"}：顶层其它键（display 等）原样深拷贝；
     *       criteria 只输出 {@code arrived}（内容为 canonical 的
     *       {@code criteria.changed_dimension} 的深拷贝），不输出 {@code located}
     *       与 {@code requirements}；</li>
     *   <li>{@code id == "tea"}：在 {@code criteria.inv.conditions.items[0]} 中，
     *       把 {@code tag} 替换为 {@code items} 数组，顺序为 silkberry_tea、
     *       lavender_tea、bright_bulb_tea、petunia_tea 四种茶物品；</li>
     *   <li>其余 id：深拷贝不变（{@code display.icon} 仍使用 {@code item} 键）。</li>
     * </ul>
     */
    public static JsonObject toLegacy(String id, JsonObject canonical) {
        JsonObject legacy = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : canonical.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (ROOT.equals(id) && REQUIREMENTS.equals(key)) {
                // 1.19.2 的 root 没有 requirements
                continue;
            }
            if (ROOT.equals(id) && CRITERIA.equals(key)) {
                // 1.19.2 的 root 只有 arrived 一个准则（也不再包含 located）
                legacy.add(key, legacyRootCriteria(value));
            } else if (TEA.equals(id) && CRITERIA.equals(key)) {
                // 1.19.2 的 tea 用 items 数组代替 tag
                legacy.add(key, legacyTeaCriteria(value));
            } else {
                legacy.add(key, copy(value));
            }
        }
        return legacy;
    }

    /**
     * 把 canonical（1.20.1）进度转换为 1.21.1 结构：
     * <ul>
     *   <li>所有 {@code display.icon} 对象把 {@code item} 改名为 {@code id}；</li>
     *   <li>{@code id == "root"}：display 末尾追加 {@code show_toast=false} 与
     *       {@code announce_to_chat=false}；criteria 中的 {@code changed_dimension}
     *       键改名为 {@code entered}（保持原位置）；{@code located.conditions.player}
     *       由数组改为对象，取该数组首元素里的 {@code predicate} 的深拷贝；
     *       {@code requirements} 内所有 {@code changed_dimension} 字符串替换为
     *       {@code entered}；</li>
     *   <li>{@code id == "tea"}：{@code items[0]} 中的 {@code tag} 替换为
     *       {@code items: "#" + tag}；</li>
     *   <li>其余 id：只做 icon 的 {@code item} → {@code id} 改名。</li>
     * </ul>
     */
    public static JsonObject toModern(String id, JsonObject canonical) {
        JsonObject modern = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : canonical.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (DISPLAY.equals(key) && value.isJsonObject()) {
                modern.add(key, modernDisplay(id, value.getAsJsonObject()));
            } else if (ROOT.equals(id) && CRITERIA.equals(key)) {
                modern.add(key, modernRootCriteria(value));
            } else if (ROOT.equals(id) && REQUIREMENTS.equals(key)) {
                modern.add(key, replaceString(value, CHANGED_DIMENSION, ENTERED));
            } else if (TEA.equals(id) && CRITERIA.equals(key)) {
                modern.add(key, modernTeaCriteria(value));
            } else {
                modern.add(key, copy(value));
            }
        }
        return modern;
    }

    // ---------- 1.19.2 适配 ----------

    /** 1.19.2 的 root criteria：只保留 arrived，值取 canonical 的 changed_dimension。 */
    private static JsonElement legacyRootCriteria(JsonElement criteriaElement) {
        JsonObject criteria = new JsonObject();
        if (criteriaElement.isJsonObject()) {
            JsonElement changed = criteriaElement.getAsJsonObject().get(CHANGED_DIMENSION);
            if (changed != null) {
                criteria.add(ARRIVED, copy(changed));
            }
        }
        return criteria;
    }

    /** 1.19.2 的 tea criteria：沿 inv → conditions → items 逐层重建并替换 tag。 */
    private static JsonElement legacyTeaCriteria(JsonElement criteriaElement) {
        if (!criteriaElement.isJsonObject()) {
            return copy(criteriaElement);
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : criteriaElement.getAsJsonObject().entrySet()) {
            if (INV.equals(entry.getKey()) && entry.getValue().isJsonObject()) {
                out.add(entry.getKey(), legacyTeaInv(entry.getValue().getAsJsonObject()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonObject legacyTeaInv(JsonObject inv) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : inv.entrySet()) {
            if (CONDITIONS.equals(entry.getKey()) && entry.getValue().isJsonObject()) {
                out.add(entry.getKey(), legacyTeaConditions(entry.getValue().getAsJsonObject()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonObject legacyTeaConditions(JsonObject conditions) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : conditions.entrySet()) {
            if (ITEMS.equals(entry.getKey()) && entry.getValue().isJsonArray()) {
                out.add(entry.getKey(), legacyTeaItems(entry.getValue().getAsJsonArray()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonArray legacyTeaItems(JsonArray items) {
        JsonArray out = new JsonArray();
        for (int i = 0; i < items.size(); i++) {
            JsonElement item = items.get(i);
            if (i == 0 && item.isJsonObject()) {
                out.add(legacyTeaCondition(item.getAsJsonObject()));
            } else {
                out.add(copy(item));
            }
        }
        return out;
    }

    /** 把 items[0] 的 tag 字段替换为 1.19.2 的 items 数组，其余键保持原顺序。 */
    private static JsonObject legacyTeaCondition(JsonObject condition) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : condition.entrySet()) {
            if (TAG.equals(entry.getKey())) {
                JsonArray teaItems = new JsonArray();
                for (String tea : LEGACY_TEA_ITEMS) {
                    teaItems.add(tea);
                }
                out.add(ITEMS, teaItems);
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    // ---------- 1.21.1 适配 ----------

    /** display：icon 的 item 改名为 id；root 在末尾追加 show_toast / announce_to_chat。 */
    private static JsonObject modernDisplay(String id, JsonObject display) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : display.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (ICON.equals(key) && value.isJsonObject()) {
                out.add(key, modernIcon(value.getAsJsonObject()));
            } else {
                out.add(key, copy(value));
            }
        }
        if (ROOT.equals(id)) {
            out.addProperty(SHOW_TOAST, false);
            out.addProperty(ANNOUNCE_TO_CHAT, false);
        }
        return out;
    }

    /** icon 对象：把 item 键改名为 id，保持键位置与其它字段不变。 */
    private static JsonObject modernIcon(JsonObject icon) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : icon.entrySet()) {
            if (ITEM.equals(entry.getKey())) {
                out.add(ID, copy(entry.getValue()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    /** root criteria：changed_dimension 键改名为 entered，located 的 player 改为 predicate 对象。 */
    private static JsonElement modernRootCriteria(JsonElement criteriaElement) {
        if (!criteriaElement.isJsonObject()) {
            return copy(criteriaElement);
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : criteriaElement.getAsJsonObject().entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (CHANGED_DIMENSION.equals(key)) {
                out.add(ENTERED, copy(value));
            } else if (LOCATED.equals(key)) {
                out.add(LOCATED, modernLocated(value));
            } else {
                out.add(key, copy(value));
            }
        }
        return out;
    }

    private static JsonElement modernLocated(JsonElement locatedElement) {
        if (!locatedElement.isJsonObject()) {
            return copy(locatedElement);
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : locatedElement.getAsJsonObject().entrySet()) {
            if (CONDITIONS.equals(entry.getKey()) && entry.getValue().isJsonObject()) {
                out.add(entry.getKey(), modernLocatedConditions(entry.getValue().getAsJsonObject()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonObject modernLocatedConditions(JsonObject conditions) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : conditions.entrySet()) {
            if (PLAYER.equals(entry.getKey()) && entry.getValue().isJsonArray()) {
                out.add(PLAYER, extractPlayerPredicate(entry.getValue().getAsJsonArray()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    /** 1.21.1 的 location 条件直接使用 predicate 对象：取 player 数组首元素中的 predicate 深拷贝。 */
    private static JsonElement extractPlayerPredicate(JsonArray playerArray) {
        if (!playerArray.isEmpty() && playerArray.get(0).isJsonObject()) {
            JsonElement predicate = playerArray.get(0).getAsJsonObject().get(PREDICATE);
            if (predicate != null) {
                return copy(predicate);
            }
        }
        return copy(playerArray);
    }

    /** 1.21.1 的 tea criteria：沿 inv → conditions → items 逐层重建并把 items[0] 的 tag 改为 "#" + tag。 */
    private static JsonElement modernTeaCriteria(JsonElement criteriaElement) {
        if (!criteriaElement.isJsonObject()) {
            return copy(criteriaElement);
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : criteriaElement.getAsJsonObject().entrySet()) {
            if (INV.equals(entry.getKey()) && entry.getValue().isJsonObject()) {
                out.add(entry.getKey(), modernTeaInv(entry.getValue().getAsJsonObject()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonObject modernTeaInv(JsonObject inv) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : inv.entrySet()) {
            if (CONDITIONS.equals(entry.getKey()) && entry.getValue().isJsonObject()) {
                out.add(entry.getKey(), modernTeaConditions(entry.getValue().getAsJsonObject()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonObject modernTeaConditions(JsonObject conditions) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : conditions.entrySet()) {
            if (ITEMS.equals(entry.getKey()) && entry.getValue().isJsonArray()) {
                out.add(entry.getKey(), modernTeaItems(entry.getValue().getAsJsonArray()));
            } else {
                out.add(entry.getKey(), copy(entry.getValue()));
            }
        }
        return out;
    }

    private static JsonArray modernTeaItems(JsonArray items) {
        JsonArray out = new JsonArray();
        for (int i = 0; i < items.size(); i++) {
            JsonElement item = items.get(i);
            if (i == 0 && item.isJsonObject()) {
                out.add(modernTeaCondition(item.getAsJsonObject()));
            } else {
                out.add(copy(item));
            }
        }
        return out;
    }

    /** 把 items[0] 的 tag 字段替换为 items 字符串 "#" + tag，其余键保持原顺序。 */
    private static JsonObject modernTeaCondition(JsonObject condition) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : condition.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if (TAG.equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                out.addProperty(ITEMS, "#" + value.getAsString());
            } else {
                out.add(key, copy(value));
            }
        }
        return out;
    }

    // ---------- 通用深拷贝工具 ----------

    /** 递归深拷贝任意 JSON 节点，并保持对象键顺序。 */
    private static JsonElement copy(JsonElement element) {
        if (element.isJsonObject()) {
            JsonObject out = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                out.add(entry.getKey(), copy(entry.getValue()));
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

    /** 递归复制 JSON 树，并把等于 from 的字符串值替换为 to（用于 requirements 中的准则名）。 */
    private static JsonElement replaceString(JsonElement element, String from, String to) {
        if (element.isJsonObject()) {
            JsonObject out = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                out.add(entry.getKey(), replaceString(entry.getValue(), from, to));
            }
            return out;
        }
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                out.add(replaceString(item, from, to));
            }
            return out;
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
                && from.equals(element.getAsString())) {
            return new JsonPrimitive(to);
        }
        return element.deepCopy();
    }
}
