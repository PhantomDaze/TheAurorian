# Custom Scrapper Recipes

The Scrapper processes an input item into an output item. Recipes are ordinary
datapack recipes with the type `theaurorian:scrapper`, so packs can add new
recipes or override the built-in ones. CraftTweaker users can also register
recipes at runtime.

## Recipe JSON

| Field | Required | Description |
| --- | --- | --- |
| `type` | yes | Always `"theaurorian:scrapper"`. |
| `input` | yes | A vanilla ingredient object: `{"item": "namespace:id"}` or `{"tag": "namespace:tag"}`. A JSON array of ingredient objects (any-of) is also accepted by the vanilla ingredient parser. |
| `output` | yes | An item stack object. Format differs between 1.19.2/1.20.1 and 1.21.1 (see below). |

`count` is optional and defaults to `1`.

### Output format by version

- **1.19.2 / 1.20.1 (Forge):** `{"item": "namespace:id", "count": N}`
- **1.21.1 (NeoForge):** `{"id": "namespace:id", "count": N}` — the 1.21.1 item
  stack codec uses `id` instead of `item`, and also accepts an optional
  `components` object for data components. `item` and `nbt` are not valid on
  1.21.1.

## Datapack paths

| Minecraft version | Recipe path inside a datapack |
| --- | --- |
| 1.19.2 | `data/<namespace>/recipes/scrapper/<name>.json` |
| 1.20.1 | `data/<namespace>/recipes/scrapper/<name>.json` |
| 1.21.1 | `data/<namespace>/recipe/scrapper/<name>.json` |

Built-in recipes live in the `theaurorian` namespace (74 recipes per version).
Custom recipes should normally use your own namespace, e.g.
`data/mypack/recipes/scrapper/iron_sword_scrap.json`. To replace a built-in
recipe, use the same namespace, directory, and file name as the built-in file.
Note that 1.21.1 uses the singular `recipe` directory, while 1.19.2 and 1.20.1
use `recipes`.

## Examples

### 1.19.2 / 1.20.1

```json
{
  "type": "theaurorian:scrapper",
  "input": {
    "item": "minecraft:iron_sword"
  },
  "output": {
    "item": "minecraft:iron_nugget",
    "count": 12
  }
}
```

### 1.21.1

```json
{
  "type": "theaurorian:scrapper",
  "input": {
    "item": "minecraft:iron_sword"
  },
  "output": {
    "id": "minecraft:iron_nugget",
    "count": 12
  }
}
```

### Tag input

```json
{
  "type": "theaurorian:scrapper",
  "input": {
    "tag": "minecraft:planks"
  },
  "output": {
    "item": "minecraft:stick",
    "count": 4
  }
}
```

(On 1.21.1, change `"item"` in `output` to `"id"`.)

## Recipe behaviour

- A craft consumes one input item and one crystal item from the Scrapper's
  crystal slot.
- Durability-based discard: if the input item is damageable, a damage fraction
  below 25% always produces the output; otherwise there is a chance equal to
  the damage fraction that the craft consumes the input without producing any
  output (for example, an item at 80% damage yields nothing 80% of the time).
- Craft time defaults to 240 ticks (`scrapper_base_craft_duration` in the common
  config). A crystal block placed above the Scrapper reduces craft time to 25%
  (`scrapper_crystal_speed_discount`) and has a 25% chance to break after each
  craft (`scrapper_crystal_break_chance`).

## CraftTweaker

When CraftTweaker is installed, the Scrapper recipe manager is exposed as
`mods.theaurorian.Scrapper`. CraftTweaker is an optional dependency.

```zenscript
import mods.theaurorian.Scrapper;

// addRecipe(String name, IItemStack output, IIngredient input)
Scrapper.addRecipe("iron_sword_scrap", <item:minecraft:iron_nugget> * 12, <item:minecraft:iron_sword>);
```

The argument order is **name, output, input**. The recipe id is placed in the
CraftTweaker namespace (for example `crafttweaker:iron_sword_scrap`).
