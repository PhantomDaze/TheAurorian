package shiroroku.theaurorian.DataGen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * 全版本共享的世界生成数据源（canonical 取自 1.20.1 基线数据）。
 *
 * <p>统一维护 51 个 {@code worldgen/} 文件、1 个 {@code dimension/the_aurorian} 与
 * 1 个 {@code dimension_type/the_aurorian}；1.20.1 额外包含仅该版本存在的
 * {@code worldgen/template_pool/ruined_house}。JSON 原样嵌入下方的 text block，
 * 每次调用 {@link #all()} 都会重新解析，调用方可自由读取或修改。</p>
 *
 * <p>输出前由 {@link WorldgenAdapter} 转换：1.19.2 经 {@code toLegacy} 还原旧版 biome 格式，
 * 1.21.1 经 {@code toModern} 拍平 uniform 包装；1.20.1 直接输出 canonical。</p>
 */
public final class WorldgenData {

    /** 一条世界生成数据：目标目录（{@code worldgen} / {@code dimension} / {@code dimension_type}）、
     * 相对于该目录的路径（不含 {@code .json}）与 canonical JSON。 */
    public record Entry(String dir, String path, JsonObject json) {
    }

    /** 世界生成目录名：{@code data/theaurorian/worldgen/}。 */
    private static final String WORLDGEN = "worldgen";
    /** 维度目录名：{@code data/theaurorian/dimension/}。 */
    private static final String DIMENSION = "dimension";
    /** 维度类型目录名：{@code data/theaurorian/dimension_type/}。 */
    private static final String DIMENSION_TYPE = "dimension_type";

    private WorldgenData() {
    }

    /**
     * 返回全部世界生成条目（1.19.2 / 1.21.1：51 + 1 + 1 = 53 条；1.20.1 额外含 template_pool，共 54 条）。
     * 每次调用都会重新解析一份 JSON，调用方可自由读取或修改。
     */
    public static List<Entry> all() {
        List<Entry> entries = new ArrayList<>(54);

        // ---------- worldgen/（51 个；1.20.1 额外含 template_pool/ruined_house） ----------
        entries.add(entry(WORLDGEN, "biome/aurorian_forest", """
{
  "temperature": 0.7,
  "downfall": 0.8,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:hollow",
        "maxCount": 6,
        "minCount": 4,
        "weight": 100
      },
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      },
      {
        "type": "theaurorian:crystalline_sprite",
        "maxCount": 2,
        "minCount": 2,
        "weight": 65
      },
      {
        "type": "theaurorian:spirit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 2
      },
      {
        "type": "theaurorian:moon_acolyte",
        "maxCount": 4,
        "minCount": 1,
        "weight": 35
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      },
      {
        "type": "theaurorian:aurorian_rabbit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 4
      },
      {
        "type": "theaurorian:aurorian_sheep",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [
      "theaurorian:silentwood_tree"
    ],
    [
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ],
    [
      "theaurorian:urn"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "biome/aurorian_forest_hills", """
{
  "temperature": 0.7,
  "downfall": 0.8,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:hollow",
        "maxCount": 6,
        "minCount": 4,
        "weight": 100
      },
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      },
      {
        "type": "theaurorian:crystalline_sprite",
        "maxCount": 2,
        "minCount": 2,
        "weight": 65
      },
      {
        "type": "theaurorian:moon_acolyte",
        "maxCount": 4,
        "minCount": 1,
        "weight": 35
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      },
      {
        "type": "theaurorian:aurorian_rabbit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 4
      },
      {
        "type": "theaurorian:aurorian_sheep",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [
      "theaurorian:silentwood_tree"
    ],
    [
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ],
    [
      "theaurorian:urn"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "biome/aurorian_lakes", """
{
  "temperature": 0.7,
  "downfall": 0.8,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "biome/aurorian_overgrowth", """
{
  "temperature": 0.7,
  "downfall": 0.9,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:hollow",
        "maxCount": 6,
        "minCount": 4,
        "weight": 100
      },
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      },
      {
        "type": "theaurorian:crystalline_sprite",
        "maxCount": 2,
        "minCount": 2,
        "weight": 65
      },
      {
        "type": "theaurorian:moon_acolyte",
        "maxCount": 4,
        "minCount": 1,
        "weight": 35
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      },
      {
        "type": "theaurorian:aurorian_rabbit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 4
      },
      {
        "type": "theaurorian:aurorian_sheep",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [
      "theaurorian:silentwood_tree"
    ],
    [
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "biome/aurorian_plains", """
{
  "temperature": 0.8,
  "downfall": 0.4,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:hollow",
        "maxCount": 6,
        "minCount": 4,
        "weight": 100
      },
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      },
      {
        "type": "theaurorian:crystalline_sprite",
        "maxCount": 2,
        "minCount": 2,
        "weight": 65
      },
      {
        "type": "theaurorian:spirit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 2
      },
      {
        "type": "theaurorian:moon_acolyte",
        "maxCount": 4,
        "minCount": 1,
        "weight": 35
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      },
      {
        "type": "theaurorian:aurorian_rabbit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 4
      },
      {
        "type": "theaurorian:aurorian_sheep",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [
      "theaurorian:silkberry_patch",
      "theaurorian:lavender_patch",
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ],
    [
      "theaurorian:urn"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "biome/aurorian_rough_forest", """
{
  "temperature": 0.5,
  "downfall": 0.5,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:hollow",
        "maxCount": 6,
        "minCount": 4,
        "weight": 100
      },
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      },
      {
        "type": "theaurorian:crystalline_sprite",
        "maxCount": 2,
        "minCount": 2,
        "weight": 65
      },
      {
        "type": "theaurorian:spirit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 2
      },
      {
        "type": "theaurorian:moon_acolyte",
        "maxCount": 4,
        "minCount": 1,
        "weight": 35
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      },
      {
        "type": "theaurorian:aurorian_rabbit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 4
      },
      {
        "type": "theaurorian:aurorian_sheep",
        "maxCount": 3,
        "minCount": 1,
        "weight": 5
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [
      "theaurorian:forest_rock"
    ],
    [
      "theaurorian:silentwood_tree"
    ],
    [
      "theaurorian:silkberry_patch",
      "theaurorian:lavender_patch",
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ],
    [
      "theaurorian:urn"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "biome/weeping_willow_forest", """
{
  "temperature": 0.7,
  "downfall": 0.9,
  "effects": {
    "sky_color": 9805,
    "fog_color": 1714756,
    "water_color": 4020864,
    "water_fog_color": 660768,
    "grass_color_modifier": "swamp",
    "grass_color": 9470285,
    "foliage_color": 9470285,
    "music": {
      "replace_current_music": false,
      "max_delay": 3600,
      "min_delay": 1200,
      "sound": "theaurorian:music"
    }
  },
  "spawners": {
    "monster": [
      {
        "type": "theaurorian:disturbed_hollow",
        "maxCount": 4,
        "minCount": 1,
        "weight": 95
      },
      {
        "type": "theaurorian:spirit",
        "maxCount": 2,
        "minCount": 1,
        "weight": 2
      }
    ],
    "creature": [
      {
        "type": "theaurorian:aurorian_pig",
        "maxCount": 4,
        "minCount": 4,
        "weight": 10
      },
      {
        "type": "theaurorian:aurorian_rabbit",
        "maxCount": 4,
        "minCount": 4,
        "weight": 10
      },
      {
        "type": "theaurorian:aurorian_sheep",
        "maxCount": 4,
        "minCount": 4,
        "weight": 12
      }
    ]
  },
  "spawn_costs": {},
  "carvers": {
    "air": [
      "minecraft:cave",
      "minecraft:cave_extra_underground",
      "minecraft:canyon"
    ]
  },
  "features": [
    [
      "theaurorian:ore_moonstone",
      "theaurorian:ore_cerulean",
      "theaurorian:ore_geode",
      "theaurorian:ore_coal",
      "theaurorian:mushroom_cave",
      "theaurorian:bright_bulb_patch"
    ],
    [],
    [],
    [],
    [],
    [],
    [],
    [],
    [],
    [
      "theaurorian:weeping_willow_tree",
      "theaurorian:aurorian_grass_patch",
      "theaurorian:aurorian_plants"
    ]
  ],
  "has_precipitation": false
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/aurorian_grass_patch", """
{
  "type": "minecraft:random_patch",
  "config": {
    "tries": 32,
    "xz_spread": 7,
    "y_spread": 3,
    "feature": {
      "feature": {
        "type": "minecraft:simple_block",
        "config": {
          "to_place": {
            "type": "minecraft:simple_state_provider",
            "state": {
              "Name": "theaurorian:aurorian_tallgrass"
            }
          }
        }
      },
      "placement": [
        {
          "type": "minecraft:block_predicate_filter",
          "predicate": {
            "type": "minecraft:matching_blocks",
            "blocks": "minecraft:air"
          }
        }
      ]
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/aurorian_plants", """
{
  "type": "minecraft:flower",
  "config": {
    "tries": 64,
    "xz_spread": 6,
    "y_spread": 2,
    "feature": {
      "feature": {
        "type": "minecraft:simple_block",
        "config": {
          "to_place": {
            "type": "minecraft:noise_threshold_provider",
            "seed": 2345,
            "noise": {
              "firstOctave": 0,
              "amplitudes": [
                1
              ]
            },
            "scale": 0.005,
            "threshold": -0.8,
            "high_chance": 0.33333334,
            "default_state": {
              "Name": "theaurorian:lavender_block"
            },
            "low_states": [
              {
                "Name": "theaurorian:lavender_block"
              }
            ],
            "high_states": [
              {
                "Name": "theaurorian:silkberry_block"
              },
              {
                "Name": "theaurorian:petunia"
              }
            ]
          }
        }
      },
      "placement": [
        {
          "type": "minecraft:block_predicate_filter",
          "predicate": {
            "type": "minecraft:matching_blocks",
            "blocks": "minecraft:air"
          }
        }
      ]
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/bright_bulb_patch", """
{
  "type": "minecraft:random_patch",
  "config": {
    "tries": 32,
    "xz_spread": 7,
    "y_spread": 3,
    "feature": {
      "feature": {
        "type": "minecraft:simple_block",
        "config": {
          "to_place": {
            "type": "minecraft:simple_state_provider",
            "state": {
              "Name": "theaurorian:bright_bulb"
            }
          }
        }
      },
      "placement": [
        {
          "type": "minecraft:block_predicate_filter",
          "predicate": {
            "type": "minecraft:would_survive",
            "state": {
              "Name": "theaurorian:bright_bulb"
            }
          }
        }
      ]
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/forest_rock", """
{
  "type": "minecraft:forest_rock",
  "config": {
    "state": {
      "Name": "theaurorian:aurorian_cobblestone"
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/lavender_patch", """
{
  "type": "minecraft:random_patch",
  "config": {
    "tries": 32,
    "xz_spread": 7,
    "y_spread": 3,
    "feature": {
      "feature": {
        "type": "minecraft:simple_block",
        "config": {
          "to_place": {
            "type": "minecraft:simple_state_provider",
            "state": {
              "Name": "theaurorian:lavender_block"
            }
          }
        }
      },
      "placement": [
        {
          "type": "minecraft:block_predicate_filter",
          "predicate": {
            "type": "minecraft:matching_blocks",
            "blocks": "minecraft:air"
          }
        }
      ]
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/mushroom_cave", """
{
  "type": "theaurorian:mushroom_cave",
  "config": {}
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/mushroom_tree", """
{
  "type": "theaurorian:mushroom_tree",
  "config": {}
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/ore_cerulean", """
{
  "type": "minecraft:ore",
  "config": {
    "size": 5,
    "discard_chance_on_air_exposure": 0,
    "targets": [
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:stone_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:cerulean_ore"
        }
      },
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:deepslate_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:deepslate_cerulean_ore"
        }
      }
    ]
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/ore_coal", """
{
  "type": "minecraft:ore",
  "config": {
    "size": 7,
    "discard_chance_on_air_exposure": 0,
    "targets": [
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:stone_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:aurorian_coal_ore"
        }
      },
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:deepslate_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:aurorian_coal_ore"
        }
      }
    ]
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/ore_geode", """
{
  "type": "minecraft:ore",
  "config": {
    "size": 5,
    "discard_chance_on_air_exposure": 0,
    "targets": [
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:stone_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:geode"
        }
      },
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:deepslate_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:geode"
        }
      }
    ]
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/ore_moonstone", """
{
  "type": "minecraft:ore",
  "config": {
    "size": 5,
    "discard_chance_on_air_exposure": 0,
    "targets": [
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:stone_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:moonstone_ore"
        }
      },
      {
        "target": {
          "predicate_type": "minecraft:tag_match",
          "tag": "minecraft:deepslate_ore_replaceables"
        },
        "state": {
          "Name": "theaurorian:deepslate_moonstone_ore"
        }
      }
    ]
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/silentwood_tree", """
{
  "type": "minecraft:tree",
  "config": {
    "force_dirt": false,
    "ignore_vines": true,
    "decorators": [],
    "dirt_provider": {
      "type": "minecraft:simple_state_provider",
      "state": {
        "Name": "theaurorian:aurorian_dirt"
      }
    },
    "trunk_placer": {
      "type": "minecraft:straight_trunk_placer",
      "base_height": 12,
      "height_rand_a": 2,
      "height_rand_b": 1
    },
    "trunk_provider": {
      "type": "minecraft:simple_state_provider",
      "state": {
        "Name": "theaurorian:silentwood_log",
        "Properties": {
          "axis": "y"
        }
      }
    },
    "foliage_placer": {
      "type": "minecraft:spruce_foliage_placer",
      "radius": {
        "type": "minecraft:uniform",
        "value": {
          "min_inclusive": 2,
          "max_inclusive": 3
        }
      },
      "offset": {
        "type": "minecraft:uniform",
        "value": {
          "min_inclusive": 0,
          "max_inclusive": 2
        }
      },
      "trunk_height": {
        "type": "minecraft:uniform",
        "value": {
          "min_inclusive": 5,
          "max_inclusive": 7
        }
      }
    },
    "foliage_provider": {
      "type": "minecraft:simple_state_provider",
      "state": {
        "Name": "theaurorian:silentwood_leaves",
        "Properties": {
          "distance": "7",
          "persistent": "false",
          "waterlogged": "false"
        }
      }
    },
    "minimum_size": {
      "type": "minecraft:two_layers_feature_size",
      "limit": 2,
      "lower_size": 0,
      "upper_size": 2
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/silkberry_patch", """
{
  "type": "minecraft:random_patch",
  "config": {
    "tries": 32,
    "xz_spread": 7,
    "y_spread": 3,
    "feature": {
      "feature": {
        "type": "minecraft:simple_block",
        "config": {
          "to_place": {
            "type": "minecraft:simple_state_provider",
            "state": {
              "Name": "theaurorian:silkberry_block"
            }
          }
        }
      },
      "placement": [
        {
          "type": "minecraft:block_predicate_filter",
          "predicate": {
            "type": "minecraft:matching_blocks",
            "blocks": "minecraft:air"
          }
        }
      ]
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/urn", """
{
  "type": "minecraft:random_patch",
  "config": {
    "tries": 32,
    "xz_spread": 7,
    "y_spread": 3,
    "feature": {
      "feature": {
        "type": "minecraft:simple_block",
        "config": {
          "to_place": {
            "type": "minecraft:simple_state_provider",
            "state": {
              "Name": "theaurorian:urn"
            }
          }
        }
      },
      "placement": [
        {
          "type": "minecraft:block_predicate_filter",
          "predicate": {
            "type": "minecraft:all_of",
            "predicates": [
              {
                "type": "minecraft:matching_blocks",
                "blocks": "minecraft:air"
              },
              {
                "type": "minecraft:matching_blocks",
                "offset": [0, -1, 0],
                "blocks": "theaurorian:aurorian_stone"
              },
              {
                "type": "minecraft:any_of",
                "predicates": [
                  {
                    "type": "minecraft:all_of",
                    "predicates": [
                      { "type": "minecraft:matching_blocks", "offset": [0, 0, 1], "blocks": "theaurorian:aurorian_stone" },
                      { "type": "minecraft:matching_blocks", "offset": [0, 0, -1], "blocks": "theaurorian:aurorian_stone" }
                    ]
                  },
                  {
                    "type": "minecraft:all_of",
                    "predicates": [
                      { "type": "minecraft:matching_blocks", "offset": [0, 0, 1], "blocks": "theaurorian:aurorian_stone" },
                      { "type": "minecraft:matching_blocks", "offset": [1, 0, 0], "blocks": "theaurorian:aurorian_stone" }
                    ]
                  },
                  {
                    "type": "minecraft:all_of",
                    "predicates": [
                      { "type": "minecraft:matching_blocks", "offset": [0, 0, 1], "blocks": "theaurorian:aurorian_stone" },
                      { "type": "minecraft:matching_blocks", "offset": [-1, 0, 0], "blocks": "theaurorian:aurorian_stone" }
                    ]
                  },
                  {
                    "type": "minecraft:all_of",
                    "predicates": [
                      { "type": "minecraft:matching_blocks", "offset": [0, 0, -1], "blocks": "theaurorian:aurorian_stone" },
                      { "type": "minecraft:matching_blocks", "offset": [1, 0, 0], "blocks": "theaurorian:aurorian_stone" }
                    ]
                  },
                  {
                    "type": "minecraft:all_of",
                    "predicates": [
                      { "type": "minecraft:matching_blocks", "offset": [0, 0, -1], "blocks": "theaurorian:aurorian_stone" },
                      { "type": "minecraft:matching_blocks", "offset": [-1, 0, 0], "blocks": "theaurorian:aurorian_stone" }
                    ]
                  },
                  {
                    "type": "minecraft:all_of",
                    "predicates": [
                      { "type": "minecraft:matching_blocks", "offset": [1, 0, 0], "blocks": "theaurorian:aurorian_stone" },
                      { "type": "minecraft:matching_blocks", "offset": [-1, 0, 0], "blocks": "theaurorian:aurorian_stone" }
                    ]
                  }
                ]
              }
            ]
          }
        }
      ]
    }
  }
}
"""));
        entries.add(entry(WORLDGEN, "configured_feature/weeping_willow_tree", """
{
  "type": "theaurorian:weeping_willow_tree",
  "config": {}
}
"""));
        entries.add(entry(WORLDGEN, "noise_settings/the_aurorian", """
{
  "sea_level": 63,
  "disable_mob_generation": false,
  "aquifers_enabled": true,
  "ore_veins_enabled": false,
  "legacy_random_source": false,
  "default_block": {
    "Name": "theaurorian:aurorian_stone"
  },
  "default_fluid": {
    "Name": "minecraft:water",
    "Properties": {
      "level": "0"
    }
  },
  "noise": {
    "min_y": -64,
    "height": 384,
    "size_horizontal": 1,
    "size_vertical": 2
  },
  "noise_router": {
    "barrier": {
      "type": "minecraft:noise",
      "noise": "minecraft:aquifer_barrier",
      "xz_scale": 1,
      "y_scale": 0.5
    },
    "fluid_level_floodedness": {
      "type": "minecraft:noise",
      "noise": "minecraft:aquifer_fluid_level_floodedness",
      "xz_scale": 1,
      "y_scale": 0.67
    },
    "fluid_level_spread": {
      "type": "minecraft:noise",
      "noise": "minecraft:aquifer_fluid_level_spread",
      "xz_scale": 1,
      "y_scale": 0.7142857142857143
    },
    "lava": {
      "type": "minecraft:noise",
      "noise": "minecraft:aquifer_lava",
      "xz_scale": 1,
      "y_scale": 1
    },
    "temperature": {
      "type": "minecraft:shifted_noise",
      "noise": "minecraft:temperature",
      "xz_scale": 0.25,
      "y_scale": 0,
      "shift_x": "minecraft:shift_x",
      "shift_y": 0,
      "shift_z": "minecraft:shift_z"
    },
    "vegetation": {
      "type": "minecraft:shifted_noise",
      "noise": "minecraft:vegetation",
      "xz_scale": 0.25,
      "y_scale": 0,
      "shift_x": "minecraft:shift_x",
      "shift_y": 0,
      "shift_z": "minecraft:shift_z"
    },
    "continents": "minecraft:overworld/continents",
    "erosion": "minecraft:overworld/erosion",
    "depth": "minecraft:overworld/depth",
    "ridges": "minecraft:overworld/ridges",
    "initial_density_without_jaggedness": {
      "type": "minecraft:add",
      "argument1": 0.1171875,
      "argument2": {
        "type": "minecraft:mul",
        "argument1": {
          "type": "minecraft:y_clamped_gradient",
          "from_y": -64,
          "to_y": -40,
          "from_value": 0,
          "to_value": 1
        },
        "argument2": {
          "type": "minecraft:add",
          "argument1": -0.1171875,
          "argument2": {
            "type": "minecraft:add",
            "argument1": -0.078125,
            "argument2": {
              "type": "minecraft:mul",
              "argument1": {
                "type": "minecraft:y_clamped_gradient",
                "from_y": 240,
                "to_y": 256,
                "from_value": 1,
                "to_value": 0
              },
              "argument2": {
                "type": "minecraft:add",
                "argument1": 0.078125,
                "argument2": {
                  "type": "minecraft:clamp",
                  "input": {
                    "type": "minecraft:add",
                    "argument1": -0.703125,
                    "argument2": {
                      "type": "minecraft:mul",
                      "argument1": 4,
                      "argument2": {
                        "type": "minecraft:quarter_negative",
                        "argument": {
                          "type": "minecraft:mul",
                          "argument1": "minecraft:overworld/depth",
                          "argument2": {
                            "type": "minecraft:cache_2d",
                            "argument": "minecraft:overworld/factor"
                          }
                        }
                      }
                    }
                  },
                  "min": -64,
                  "max": 64
                }
              }
            }
          }
        }
      }
    },
    "final_density": {
      "type": "minecraft:min",
      "argument1": {
        "type": "minecraft:squeeze",
        "argument": {
          "type": "minecraft:mul",
          "argument1": 0.64,
          "argument2": {
            "type": "minecraft:interpolated",
            "argument": {
              "type": "minecraft:blend_density",
              "argument": {
                "type": "minecraft:add",
                "argument1": 0.1171875,
                "argument2": {
                  "type": "minecraft:mul",
                  "argument1": {
                    "type": "minecraft:y_clamped_gradient",
                    "from_y": -64,
                    "to_y": -40,
                    "from_value": 0,
                    "to_value": 1
                  },
                  "argument2": {
                    "type": "minecraft:add",
                    "argument1": -0.1171875,
                    "argument2": {
                      "type": "minecraft:add",
                      "argument1": -0.078125,
                      "argument2": {
                        "type": "minecraft:mul",
                        "argument1": {
                          "type": "minecraft:y_clamped_gradient",
                          "from_y": 240,
                          "to_y": 256,
                          "from_value": 1,
                          "to_value": 0
                        },
                        "argument2": {
                          "type": "minecraft:add",
                          "argument1": 0.078125,
                          "argument2": {
                            "type": "minecraft:range_choice",
                            "input": "minecraft:overworld/sloped_cheese",
                            "min_inclusive": -1000000,
                            "max_exclusive": 1.5625,
                            "when_in_range": {
                              "type": "minecraft:min",
                              "argument1": "minecraft:overworld/sloped_cheese",
                              "argument2": {
                                "type": "minecraft:mul",
                                "argument1": 5,
                                "argument2": "minecraft:overworld/caves/entrances"
                              }
                            },
                            "when_out_of_range": {
                              "type": "minecraft:max",
                              "argument1": {
                                "type": "minecraft:min",
                                "argument1": {
                                  "type": "minecraft:min",
                                  "argument1": {
                                    "type": "minecraft:add",
                                    "argument1": {
                                      "type": "minecraft:mul",
                                      "argument1": 4,
                                      "argument2": {
                                        "type": "minecraft:square",
                                        "argument": {
                                          "type": "minecraft:noise",
                                          "noise": "minecraft:cave_layer",
                                          "xz_scale": 1,
                                          "y_scale": 8
                                        }
                                      }
                                    },
                                    "argument2": {
                                      "type": "minecraft:add",
                                      "argument1": {
                                        "type": "minecraft:clamp",
                                        "input": {
                                          "type": "minecraft:add",
                                          "argument1": 0.27,
                                          "argument2": {
                                            "type": "minecraft:noise",
                                            "noise": "minecraft:cave_cheese",
                                            "xz_scale": 1,
                                            "y_scale": 0.6666666666666666
                                          }
                                        },
                                        "min": -1,
                                        "max": 1
                                      },
                                      "argument2": {
                                        "type": "minecraft:clamp",
                                        "input": {
                                          "type": "minecraft:add",
                                          "argument1": 1.5,
                                          "argument2": {
                                            "type": "minecraft:mul",
                                            "argument1": -0.64,
                                            "argument2": "minecraft:overworld/sloped_cheese"
                                          }
                                        },
                                        "min": 0,
                                        "max": 0.5
                                      }
                                    }
                                  },
                                  "argument2": "minecraft:overworld/caves/entrances"
                                },
                                "argument2": {
                                  "type": "minecraft:add",
                                  "argument1": "minecraft:overworld/caves/spaghetti_2d",
                                  "argument2": "minecraft:overworld/caves/spaghetti_roughness_function"
                                }
                              },
                              "argument2": {
                                "type": "minecraft:range_choice",
                                "input": "minecraft:overworld/caves/pillars",
                                "min_inclusive": -1000000,
                                "max_exclusive": 0.03,
                                "when_in_range": -1000000,
                                "when_out_of_range": "minecraft:overworld/caves/pillars"
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      },
      "argument2": "minecraft:overworld/caves/noodle"
    },
    "vein_toggle": {
      "type": "minecraft:interpolated",
      "argument": {
        "type": "minecraft:range_choice",
        "input": "minecraft:y",
        "min_inclusive": -60,
        "max_exclusive": 51,
        "when_in_range": {
          "type": "minecraft:noise",
          "noise": "minecraft:ore_veininess",
          "xz_scale": 1.5,
          "y_scale": 1.5
        },
        "when_out_of_range": 0
      }
    },
    "vein_ridged": {
      "type": "minecraft:add",
      "argument1": -0.07999999821186066,
      "argument2": {
        "type": "minecraft:max",
        "argument1": {
          "type": "minecraft:abs",
          "argument": {
            "type": "minecraft:interpolated",
            "argument": {
              "type": "minecraft:range_choice",
              "input": "minecraft:y",
              "min_inclusive": -60,
              "max_exclusive": 51,
              "when_in_range": {
                "type": "minecraft:noise",
                "noise": "minecraft:ore_vein_a",
                "xz_scale": 4,
                "y_scale": 4
              },
              "when_out_of_range": 0
            }
          }
        },
        "argument2": {
          "type": "minecraft:abs",
          "argument": {
            "type": "minecraft:interpolated",
            "argument": {
              "type": "minecraft:range_choice",
              "input": "minecraft:y",
              "min_inclusive": -60,
              "max_exclusive": 51,
              "when_in_range": {
                "type": "minecraft:noise",
                "noise": "minecraft:ore_vein_b",
                "xz_scale": 4,
                "y_scale": 4
              },
              "when_out_of_range": 0
            }
          }
        }
      }
    },
    "vein_gap": {
      "type": "minecraft:noise",
      "noise": "minecraft:ore_gap",
      "xz_scale": 1,
      "y_scale": 1
    }
  },
  "spawn_target": [
    {
      "temperature": [
        -1,
        1
      ],
      "humidity": [
        -1,
        1
      ],
      "continentalness": [
        -0.11,
        1
      ],
      "erosion": [
        -1,
        1
      ],
      "weirdness": [
        -1,
        -0.16
      ],
      "depth": 0,
      "offset": 0
    },
    {
      "temperature": [
        -1,
        1
      ],
      "humidity": [
        -1,
        1
      ],
      "continentalness": [
        -0.11,
        1
      ],
      "erosion": [
        -1,
        1
      ],
      "weirdness": [
        0.16,
        1
      ],
      "depth": 0,
      "offset": 0
    }
  ],
  "surface_rule": {
    "type": "minecraft:sequence",
    "sequence": [
      {
        "type": "minecraft:condition",
        "if_true": {
          "type": "minecraft:vertical_gradient",
          "random_name": "minecraft:bedrock_floor",
          "true_at_and_below": {
            "above_bottom": 0
          },
          "false_at_and_above": {
            "above_bottom": 5
          }
        },
        "then_run": {
          "type": "minecraft:block",
          "result_state": {
            "Name": "minecraft:bedrock"
          }
        }
      },
      {
        "type": "minecraft:condition",
        "if_true": {
          "type": "minecraft:above_preliminary_surface"
        },
        "then_run": {
          "type": "minecraft:sequence",
          "sequence": [
            {
              "type": "minecraft:condition",
              "if_true": {
                "type": "minecraft:stone_depth",
                "offset": 0,
                "surface_type": "floor",
                "add_surface_depth": false,
                "secondary_depth_range": 0
              },
              "then_run": {
                "type": "minecraft:sequence",
                "sequence": [
                  {
                    "type": "minecraft:condition",
                    "if_true": {
                      "type": "minecraft:biome",
                      "biome_is": [
                        "theaurorian:weeping_willow_forest"
                      ]
                    },
                    "then_run": {
                      "type": "minecraft:condition",
                      "if_true": {
                        "type": "minecraft:water",
                        "offset": 0,
                        "surface_depth_multiplier": 0,
                        "add_stone_depth": false
                      },
                      "then_run": {
                        "type": "minecraft:block",
                        "result_state": {
                          "Name": "theaurorian:aurorian_grass_light"
                        }
                      }
                    }
                  },
                  {
                    "type": "minecraft:condition",
                    "if_true": {
                      "type": "minecraft:water",
                      "offset": 0,
                      "surface_depth_multiplier": 0,
                      "add_stone_depth": false
                    },
                    "then_run": {
                      "type": "minecraft:block",
                      "result_state": {
                        "Name": "theaurorian:aurorian_grass"
                      }
                    }
                  },
                  {
                    "type": "minecraft:block",
                    "result_state": {
                      "Name": "theaurorian:moon_sand"
                    }
                  }
                ]
              }
            },
            {
              "type": "minecraft:condition",
              "if_true": {
                "type": "minecraft:stone_depth",
                "offset": 1,
                "surface_type": "floor",
                "add_surface_depth": false,
                "secondary_depth_range": 0
              },
              "then_run": {
                "type": "minecraft:block",
                "result_state": {
                  "Name": "theaurorian:aurorian_dirt"
                }
              }
            }
          ]
        }
      },
      {
        "type": "minecraft:condition",
        "if_true": {
          "type": "minecraft:vertical_gradient",
          "random_name": "minecraft:deepslate",
          "true_at_and_below": {
            "absolute": 0
          },
          "false_at_and_above": {
            "absolute": 8
          }
        },
        "then_run": {
          "type": "minecraft:block",
          "result_state": {
            "Name": "theaurorian:aurorian_deepslate",
            "axis": "y"
          }
        }
      }
    ]
  }
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/aurorian_grass_patch", """
{
  "feature": "theaurorian:aurorian_grass_patch",
  "placement": [
    {
      "type": "minecraft:noise_threshold_count",
      "noise_level": -0.8,
      "below_noise": 5,
      "above_noise": 10
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "WORLD_SURFACE_WG"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/aurorian_plants", """
{
  "feature": "theaurorian:aurorian_plants",
  "placement": [
    {
      "type": "minecraft:noise_threshold_count",
      "noise_level": -0.8,
      "below_noise": 5,
      "above_noise": 15
    },
    {
      "type": "minecraft:rarity_filter",
      "chance": 6
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "MOTION_BLOCKING"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/bright_bulb_patch", """
{
  "feature": "theaurorian:bright_bulb_patch",
  "placement": [
    {
      "type": "minecraft:count",
      "count": {
        "type": "minecraft:uniform",
        "value": {
          "min_inclusive": 0,
          "max_inclusive": 3
        }
      }
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:height_range",
      "height": {
        "type": "minecraft:uniform",
        "max_inclusive": {
          "absolute": 60
        },
        "min_inclusive": {
          "absolute": -60
        }
      }
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/forest_rock", """
{
  "feature": "theaurorian:forest_rock",
  "placement": [
    {
      "type": "minecraft:count",
      "count": 2
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "MOTION_BLOCKING"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/lavender_patch", """
{
  "feature": "theaurorian:lavender_patch",
  "placement": [
    {
      "type": "minecraft:noise_threshold_count",
      "noise_level": -0.8,
      "below_noise": 5,
      "above_noise": 10
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "WORLD_SURFACE_WG"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/mushroom_cave", """
{
  "feature": "theaurorian:mushroom_cave",
  "placement": [
    {
      "type": "minecraft:count",
      "count": 1
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:height_range",
      "height": {
        "type": "minecraft:uniform",
        "max_inclusive": {
          "absolute": 40
        },
        "min_inclusive": {
          "absolute": 30
        }
      }
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/ore_cerulean", """
{
  "feature": "theaurorian:ore_cerulean",
  "placement": [
    {
      "type": "minecraft:count",
      "count": 24
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:height_range",
      "height": {
        "type": "minecraft:uniform",
        "min_inclusive": {
          "absolute": -32
        },
        "max_inclusive": {
          "absolute": 64
        }
      }
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/ore_coal", """
{
  "feature": "theaurorian:ore_coal",
  "placement": [
    {
      "type": "minecraft:count",
      "count": 48
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:height_range",
      "height": {
        "type": "minecraft:trapezoid",
        "min_inclusive": {
          "absolute": 16
        },
        "max_inclusive": {
          "absolute": 116
        }
      }
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/ore_geode", """
{
  "feature": "theaurorian:ore_geode",
  "placement": [
    {
      "type": "minecraft:count",
      "count": 32
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:height_range",
      "height": {
        "type": "minecraft:trapezoid",
        "min_inclusive": {
          "absolute": 32
        },
        "max_inclusive": {
          "absolute": 116
        }
      }
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/ore_moonstone", """
{
  "feature": "theaurorian:ore_moonstone",
  "placement": [
    {
      "type": "minecraft:count",
      "count": 24
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:height_range",
      "height": {
        "type": "minecraft:uniform",
        "min_inclusive": {
          "absolute": -64
        },
        "max_inclusive": {
          "absolute": 32
        }
      }
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/silentwood_tree", """
{
  "feature": "theaurorian:silentwood_tree",
  "placement": [
    {
      "type": "minecraft:count",
      "count": {
        "type": "minecraft:weighted_list",
        "distribution": [
          {
            "data": 10,
            "weight": 9
          },
          {
            "data": 11,
            "weight": 1
          }
        ]
      }
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:surface_water_depth_filter",
      "max_water_depth": 0
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "OCEAN_FLOOR"
    },
    {
      "type": "minecraft:biome"
    },
    {
      "type": "minecraft:block_predicate_filter",
      "predicate": {
        "type": "minecraft:would_survive",
        "state": {
          "Name": "theaurorian:silentwood_sapling",
          "Properties": {
            "stage": "0"
          }
        }
      }
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/silkberry_patch", """
{
  "feature": "theaurorian:silkberry_patch",
  "placement": [
    {
      "type": "minecraft:noise_threshold_count",
      "noise_level": -0.8,
      "below_noise": 5,
      "above_noise": 10
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "WORLD_SURFACE_WG"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/urn", """
{
  "feature": "theaurorian:urn",
  "placement": [
    {
      "type": "minecraft:noise_threshold_count",
      "noise_level": -0.8,
      "below_noise": 5,
      "above_noise": 10
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "WORLD_SURFACE_WG"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "placed_feature/weeping_willow_tree", """
{
  "feature": "theaurorian:weeping_willow_tree",
  "placement": [
    {
      "type": "minecraft:count",
      "count": {
        "type": "minecraft:uniform",
        "value": {
          "min_inclusive": 1,
          "max_inclusive": 2
        }
      }
    },
    {
      "type": "minecraft:in_square"
    },
    {
      "type": "minecraft:heightmap",
      "heightmap": "WORLD_SURFACE_WG"
    },
    {
      "type": "minecraft:biome"
    }
  ]
}
"""));
        entries.add(entry(WORLDGEN, "structure/darkstone_dungeon", """
{
  "type": "theaurorian:darkstone_dungeon",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure/graveyard", """
{
  "type": "theaurorian:single_template",
  "template": "theaurorian:ruins/graveyard",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure/moon_temple", """
{
  "type": "theaurorian:moon_temple",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_lakes",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "none"
}
"""));
        entries.add(entry(WORLDGEN, "structure/ruined_house", """
{
  "type": "theaurorian:single_template",
  "template": "theaurorian:ruined_house",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure/ruins_1", """
{
  "type": "theaurorian:single_template",
  "template": "theaurorian:ruins/ruins_1",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure/ruins_2", """
{
  "type": "theaurorian:single_template",
  "template": "theaurorian:ruins/ruins_2",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure/runestone_dungeon", """
{
  "type": "theaurorian:runestone_dungeon",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure/umbra_tower", """
{
  "type": "theaurorian:single_template",
  "template": "theaurorian:umbratower/umbratower",
  "biomes": [
    "theaurorian:aurorian_forest",
    "theaurorian:aurorian_plains",
    "theaurorian:aurorian_rough_forest",
    "theaurorian:weeping_willow_forest",
    "theaurorian:aurorian_forest_hills",
    "theaurorian:aurorian_overgrowth"
  ],
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin"
}
"""));
        entries.add(entry(WORLDGEN, "structure_set/graveyard", """
{
  "structures": [
    {
      "structure": "theaurorian:graveyard",
      "weight": 1
    }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "salt": 991236,
    "spacing": 32,
    "separation": 24
  }
}
"""));
        entries.add(entry(WORLDGEN, "structure_set/major_dungeons", """
{
  "structures": [
    {
      "structure": "theaurorian:runestone_dungeon",
      "weight": 1
    },
    {
      "structure": "theaurorian:darkstone_dungeon",
      "weight": 1
    },
    {
      "structure": "theaurorian:moon_temple",
      "weight": 1
    }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "salt": 4244240,
    "spacing": 32,
    "separation": 31
  }
}
"""));
        entries.add(entry(WORLDGEN, "structure_set/ruined_house", """
{
  "structures": [
    {
      "structure": "theaurorian:ruined_house",
      "weight": 1
    }
  ],
  "placement": {
    "salt": 4244241,
    "spacing": 64,
    "separation": 6,
    "type": "minecraft:random_spread"
  }
}
"""));
        entries.add(entry(WORLDGEN, "structure_set/ruins_1", """
{
  "structures": [
    {
      "structure": "theaurorian:ruins_1",
      "weight": 1
    }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "salt": 991234,
    "spacing": 30,
    "separation": 22
  }
}
"""));
        entries.add(entry(WORLDGEN, "structure_set/ruins_2", """
{
  "structures": [
    {
      "structure": "theaurorian:ruins_2",
      "weight": 1
    }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "salt": 991235,
    "spacing": 30,
    "separation": 22
  }
}
"""));
        entries.add(entry(WORLDGEN, "structure_set/umbra_tower", """
{
  "structures": [
    {
      "structure": "theaurorian:umbra_tower",
      "weight": 1
    }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "salt": 991237,
    "spacing": 40,
    "separation": 34
  }
}
"""));
        //? if 1.20.1 {
        entries.add(entry(WORLDGEN, "template_pool/ruined_house", """
{
  "name": "theaurorian:ruined_house",
  "fallback": "minecraft:empty",
  "elements": [
    {
      "weight": 1,
      "element": {
        "location": "theaurorian:ruined_house",
        "processors": "minecraft:empty",
        "projection": "rigid",
        "element_type": "minecraft:single_pool_element"
      }
    }
  ]
}
"""));
        //?}

        // ---------- dimension/（1 个） ----------
        entries.add(entry(DIMENSION, "the_aurorian", """
{
  "type": "theaurorian:the_aurorian",
  "generator": {
    "type": "minecraft:noise",
    "settings": "theaurorian:the_aurorian",
    "biome_source": {
      "type": "minecraft:multi_noise",
      "biomes": [
        {
          "biome": "theaurorian:aurorian_forest",
          "parameters": {
            "temperature": 0,
            "humidity": 0.2,
            "continentalness": -0.5,
            "erosion": 0,
            "weirdness": 0,
            "depth": 0,
            "offset": 0
          }
        },
        {
          "biome": "theaurorian:aurorian_plains",
          "parameters": {
            "temperature": 0,
            "humidity": 0.1,
            "continentalness": -0.3,
            "erosion": 0,
            "weirdness": 0,
            "depth": 0,
            "offset": 0
          }
        },
        {
          "biome": "theaurorian:aurorian_rough_forest",
          "parameters": {
            "temperature": 0,
            "humidity": 0,
            "continentalness": 0,
            "erosion": 0,
            "weirdness": 0,
            "depth": 0,
            "offset": 0
          }
        },
        {
          "biome": "theaurorian:aurorian_forest",
          "parameters": {
            "temperature": 0,
            "humidity": 0,
            "continentalness": 0.05,
            "erosion": 0,
            "weirdness": 0,
            "depth": 0,
            "offset": 0
          }
        },
        {
          "biome": "theaurorian:aurorian_plains",
          "parameters": {
            "temperature": 0,
            "humidity": 0,
            "continentalness": -0.2,
            "erosion": 0,
            "weirdness": 0,
            "depth": 0,
            "offset": 0
          }
        },
        {
          "biome": "theaurorian:aurorian_plains",
          "parameters": {
            "temperature": 0,
            "humidity": 0,
            "continentalness": 0.5,
            "erosion": 0,
            "weirdness": 0,
            "depth": 0,
            "offset": 0
          }
        },
        {
          "biome": "theaurorian:weeping_willow_forest",
          "parameters": {
            "temperature": 0.0,
            "humidity": 0.3,
            "continentalness": 0.0,
            "erosion": 0.0,
            "weirdness": 0.0,
            "depth": 0.0,
            "offset": 0.0
          }
        },
        {
          "biome": "theaurorian:aurorian_forest_hills",
          "parameters": {
            "temperature": 0.0,
            "humidity": 0.1,
            "continentalness": 0.3,
            "erosion": 0.4,
            "weirdness": 0.0,
            "depth": 0.0,
            "offset": 0.0
          }
        },
        {
          "biome": "theaurorian:aurorian_lakes",
          "parameters": {
            "temperature": 0.0,
            "humidity": 0.2,
            "continentalness": -0.8,
            "erosion": -0.4,
            "weirdness": 0.0,
            "depth": 0.3,
            "offset": 0.0
          }
        },
        {
          "biome": "theaurorian:aurorian_overgrowth",
          "parameters": {
            "temperature": 0.0,
            "humidity": 0.1,
            "continentalness": 0.8,
            "erosion": 0.1,
            "weirdness": 0.0,
            "depth": 0.0,
            "offset": 0.0
          }
        }
      ]
    }
  }
}
"""));

        // ---------- dimension_type/（1 个） ----------
        entries.add(entry(DIMENSION_TYPE, "the_aurorian", """
{
  "ultrawarm": false,
  "natural": false,
  "piglin_safe": false,
  "respawn_anchor_works": true,
  "bed_works": true,
  "has_raids": false,
  "has_skylight": true,
  "has_ceiling": false,
  "coordinate_scale": 1,
  "ambient_light": 0.35,
  "fixed_time": 18000,
  "logical_height": 384,
  "effects": "theaurorian:the_aurorian",
  "infiniburn": "#minecraft:infiniburn_overworld",
  "min_y": -64,
  "height": 384,
  "monster_spawn_light_level": {
    "type": "minecraft:uniform",
    "value": {
      "min_inclusive": 0,
      "max_inclusive": 7
    }
  },
  "monster_spawn_block_light_limit": 0
}
"""));

        return entries;
    }

    /** 把 canonical JSON 文本解析为一条新的世界生成数据。 */
    private static Entry entry(String dir, String path, String json) {
        return new Entry(dir, path, JsonParser.parseString(json).getAsJsonObject());
    }
}
