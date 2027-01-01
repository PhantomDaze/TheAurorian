package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * 全版本共享的进度（advancement）数据源（共 15 条）。
 *
 * <p>canonical JSON 取自 1.20.1 的静态数据，原样嵌入下方的 text block 中。
 * 1.19.2 在输出前由 {@link AdvancementAdapter#toLegacy(String, JsonObject)} 转换，
 * 1.21.1 在输出前由 {@link AdvancementAdapter#toModern(String, JsonObject)} 转换。</p>
 */
public final class AdvancementData {

    /** 一条进度：相对于 {@code data/theaurorian/advancements/}（1.21+ 为 {@code advancement/}）
     * 的路径（不含 .json）与 canonical JSON。 */
    public record Advancement(String path, JsonObject json) {
    }

    private AdvancementData() {
    }

    /**
     * 返回全部 15 条进度。每次调用都会重新解析一份 JSON，调用方可自由读取或修改。
     */
    public static List<Advancement> all() {
        List<Advancement> advancements = new ArrayList<>(15);

        // 按路径字母序排列，与 1.19.2 / 1.20.1 的 advancements/ 目录一致
        advancements.add(advancement("auroriansteel", """
{
  "parent": "theaurorian:scrapper",
  "display": {
    "icon": {
      "item": "theaurorian:aurorian_steel_ingot"
    },
    "title": {
      "translate": "advancement.theaurorian.auroriansteel.title"
    },
    "description": {
      "translate": "advancement.theaurorian.auroriansteel.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:aurorian_steel_ingot"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("darkstonekey", """
{
  "parent": "theaurorian:liberated",
  "display": {
    "icon": {
      "item": "theaurorian:darkstone_key"
    },
    "title": {
      "translate": "advancement.theaurorian.darkstonekey.title"
    },
    "description": {
      "translate": "advancement.theaurorian.darkstonekey.description"
    },
    "frame": "goal"
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:darkstone_key"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("dethroned", """
{
  "parent": "theaurorian:moontemplekey",
  "display": {
    "icon": {
      "item": "theaurorian:trophy_moon_queen"
    },
    "title": {
      "translate": "advancement.theaurorian.dethroned.title"
    },
    "description": {
      "translate": "advancement.theaurorian.dethroned.description"
    },
    "frame": "challenge"
  },
  "criteria": {
    "kill": {
      "trigger": "minecraft:player_killed_entity",
      "conditions": {
        "entity": {
          "type": "theaurorian:moon_queen"
        }
      }
    },
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:trophy_moon_queen"
            ]
          }
        ]
      }
    }
  },
  "requirements": [
    [
      "kill",
      "inv"
    ]
  ]
}
"""));
        advancements.add(advancement("exterminated", """
{
  "parent": "theaurorian:darkstonekey",
  "display": {
    "icon": {
      "item": "theaurorian:dark_amulet"
    },
    "title": {
      "translate": "advancement.theaurorian.exterminated.title"
    },
    "description": {
      "translate": "advancement.theaurorian.exterminated.description"
    },
    "frame": "goal"
  },
  "criteria": {
    "kill": {
      "trigger": "minecraft:player_killed_entity",
      "conditions": {
        "entity": {
          "type": "theaurorian:dungeon_spider"
        }
      }
    },
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:dark_amulet"
            ]
          }
        ]
      }
    }
  },
  "requirements": [
    [
      "kill",
      "inv"
    ]
  ]
}
"""));
        advancements.add(advancement("geologist", """
{
  "parent": "theaurorian:root",
  "display": {
    "icon": {
      "item": "theaurorian:moonstone_pickaxe"
    },
    "title": {
      "translate": "advancement.theaurorian.geologist.title"
    },
    "description": {
      "translate": "advancement.theaurorian.geologist.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:cerulean_ingot"
            ]
          },
          {
            "items": [
              "theaurorian:aurorian_coal"
            ]
          },
          {
            "items": [
              "theaurorian:moonstone_ingot"
            ]
          },
          {
            "items": [
              "theaurorian:crystal"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("lavenderbread", """
{
  "parent": "theaurorian:sickle",
  "display": {
    "icon": {
      "item": "theaurorian:lavender_bread"
    },
    "title": {
      "translate": "advancement.theaurorian.lavenderbread.title"
    },
    "description": {
      "translate": "advancement.theaurorian.lavenderbread.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:lavender_bread"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("liberated", """
{
  "parent": "theaurorian:lockpicks",
  "display": {
    "icon": {
      "item": "theaurorian:keepers_amulet"
    },
    "title": {
      "translate": "advancement.theaurorian.liberated.title"
    },
    "description": {
      "translate": "advancement.theaurorian.liberated.description"
    },
    "frame": "goal"
  },
  "criteria": {
    "kill": {
      "trigger": "minecraft:player_killed_entity",
      "conditions": {
        "entity": {
          "type": "theaurorian:dungeon_keeper"
        }
      }
    },
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:keepers_amulet"
            ]
          }
        ]
      }
    }
  },
  "requirements": [
    [
      "kill",
      "inv"
    ]
  ]
}
"""));
        advancements.add(advancement("lockpicks", """
{
  "parent": "theaurorian:root",
  "display": {
    "icon": {
      "item": "theaurorian:lockpicks"
    },
    "title": {
      "translate": "advancement.theaurorian.lockpicks.title"
    },
    "description": {
      "translate": "advancement.theaurorian.lockpicks.description"
    },
    "frame": "goal"
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:lockpicks"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("moonlightforge", """
{
  "parent": "theaurorian:scrapper",
  "display": {
    "icon": {
      "item": "theaurorian:moonlight_forge"
    },
    "title": {
      "translate": "advancement.theaurorian.moonlightforge.title"
    },
    "description": {
      "translate": "advancement.theaurorian.moonlightforge.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:moonlight_forge"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("moontemplekey", """
{
  "parent": "theaurorian:exterminated",
  "display": {
    "icon": {
      "item": "theaurorian:moon_temple_key"
    },
    "title": {
      "translate": "advancement.theaurorian.moontemplekey.title"
    },
    "description": {
      "translate": "advancement.theaurorian.moontemplekey.description"
    },
    "frame": "goal"
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:moon_temple_key"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("root", """
{
  "display": {
    "icon": {
      "item": "theaurorian:silentwood_sapling"
    },
    "title": {
      "translate": "advancement.theaurorian.root.title"
    },
    "description": {
      "translate": "advancement.theaurorian.root.description"
    },
    "background": "theaurorian:textures/block/aurorian_stone.png"
  },
  "criteria": {
    "changed_dimension": {
      "trigger": "minecraft:changed_dimension",
      "conditions": {
        "to": "theaurorian:the_aurorian"
      }
    },
    "located": {
      "trigger": "minecraft:location",
      "conditions": {
        "player": [
          {
            "condition": "minecraft:entity_properties",
            "entity": "this",
            "predicate": {
              "location": {
                "dimension": "theaurorian:the_aurorian"
              }
            }
          }
        ]
      }
    }
  },
  "requirements": [
    [
      "changed_dimension",
      "located"
    ]
  ]
}
"""));
        advancements.add(advancement("scrapper", """
{
  "parent": "theaurorian:geologist",
  "display": {
    "icon": {
      "item": "theaurorian:aurorianite_ingot"
    },
    "title": {
      "translate": "advancement.theaurorian.scrapper.title"
    },
    "description": {
      "translate": "advancement.theaurorian.scrapper.description"
    },
    "frame": "goal"
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:aurorianite_ingot",
              "theaurorian:crystalline_ingot",
              "theaurorian:umbra_ingot"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("sickle", """
{
  "parent": "theaurorian:root",
  "display": {
    "icon": {
      "item": "theaurorian:aurorian_stone_sickle"
    },
    "title": {
      "translate": "advancement.theaurorian.sickle.title"
    },
    "description": {
      "translate": "advancement.theaurorian.sickle.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:aurorian_stone_sickle",
              "theaurorian:silentwood_sickle",
              "theaurorian:moonstone_sickle"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("silkberryjam", """
{
  "parent": "theaurorian:sickle",
  "display": {
    "icon": {
      "item": "theaurorian:silkberry_jam"
    },
    "title": {
      "translate": "advancement.theaurorian.silkberryjam.title"
    },
    "description": {
      "translate": "advancement.theaurorian.silkberryjam.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "items": [
              "theaurorian:silkberry_jam"
            ]
          }
        ]
      }
    }
  }
}
"""));
        advancements.add(advancement("tea", """
{
  "parent": "theaurorian:sickle",
  "display": {
    "icon": {
      "item": "theaurorian:lavender_tea"
    },
    "title": {
      "translate": "advancement.theaurorian.tea.title"
    },
    "description": {
      "translate": "advancement.theaurorian.tea.description"
    }
  },
  "criteria": {
    "inv": {
      "trigger": "minecraft:inventory_changed",
      "conditions": {
        "items": [
          {
            "tag": "theaurorian:tea"
          }
        ]
      }
    }
  }
}
"""));

        return advancements;
    }

    /** 把 canonical JSON 文本解析为一条新的进度数据。 */
    private static Advancement advancement(String path, String json) {
        return new Advancement(path, JsonParser.parseString(json).getAsJsonObject());
    }
}
