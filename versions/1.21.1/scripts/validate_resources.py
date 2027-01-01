#!/usr/bin/env python3
"""Full port content integrity gate — categorized checks for The Aurorian.

本脚本在 1.19.2 / 1.20.1 / 1.21.1 三棵移植树之间保持逐字节一致：
单数/复数资源目录（loot_table vs loot_tables、recipe vs recipes、…）、
Forge 与 NeoForge 的目录布局，均由下面的 data_dir()/loot_dirs() 自动探测，不要分叉成三个版本。

Categories (printed in report):
  A lang          B blocks/items assets   C entities/loot
  D structures    E worldgen/biomes       F recipes
  G advancements  H mirror                I sounds/particles
  J registry sync K tags/smoke            L patchouli
  M java refs     N armor layers          O configured features

Exit 0 on success, 1 on failure.
"""
from __future__ import annotations

import gzip
import json
import re
import sys
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "src" / "main" / "resources"
GEN = ROOT / "src" / "generated" / "resources"
JAVA = ROOT / "src" / "main" / "java" / "shiroroku" / "theaurorian"
MODID = "theaurorian"

errors: list[tuple[str, str]] = []
warnings: list[tuple[str, str]] = []
stats: dict[str, str] = {}


def err(cat: str, msg: str) -> None:
    errors.append((cat, msg))


def warn(cat: str, msg: str) -> None:
    warnings.append((cat, msg))


def load_json(path: Path):
    try:
        with path.open(encoding="utf-8") as fh:
            return json.load(fh)
    except Exception as exc:  # noqa: BLE001
        err("json", f"invalid JSON {path.relative_to(ROOT)}: {exc}")
        return None


def resource_roots() -> list[Path]:
    roots = [MAIN]
    if GEN.exists():
        roots.append(GEN)
    return roots


def lang_file(name: str) -> Path | None:
    """定位语言文件：datagen 生成物(GEN)优先，静态资源(MAIN)回退。"""
    for root in (GEN, MAIN):
        path = root / "assets" / MODID / "lang" / name
        if path.is_file():
            return path
    return None


def stems(*rel_dirs: str) -> set[str]:
    out: set[str] = set()
    for rel in rel_dirs:
        for root in resource_roots():
            d = root / rel
            if d.exists():
                out |= {p.stem for p in d.glob("*.json")}
    return out


def data_dir_in(root: Path, *names: str) -> Path:
    """在 root/data/<MODID> 下按顺序探测目录名，返回第一个存在的。

    1.21+ 改成了单数（loot_table/recipe/structure/advancement），
    1.19/1.20 是复数；用探测而不是版本号，避免脚本分叉。
    """
    base = root / "data" / MODID
    for name in names:
        candidate = base / name
        if candidate.exists():
            return candidate
    return base / names[-1]


def data_dir(*names: str) -> Path:
    return data_dir_in(MAIN, *names)


def loot_dirs(*sub: str) -> list[Path]:
    """返回 GEN+MAIN 合并后的 loot 子目录（GEN 优先），仅纳入实际存在的目录。

    自动探测 loot_table / loot_tables（1.21+ 单数、1.19/1.20 复数）；
    迁移后 MAIN 无 loot 目录时安全返回空列表。
    """
    out: list[Path] = []
    for root in (GEN, MAIN):
        base = None
        for name in ("loot_table", "loot_tables"):
            candidate = root / "data" / MODID / name
            if candidate.is_dir():
                base = candidate
                break
        if base is None:
            continue
        target = base.joinpath(*sub)
        if target.is_dir():
            out.append(target)
    return out


def loot_files(*sub: str) -> list[tuple[Path, Path]]:
    """返回 GEN+MAIN 合并后的 loot json 文件 [(所在 loot 子目录, 文件)]，GEN 优先去重。

    以子目录内相对路径去重：同一逻辑文件 GEN 存在时忽略 MAIN 版本。
    """
    out: list[tuple[Path, Path]] = []
    seen: set[Path] = set()
    for d in loot_dirs(*sub):
        for path in sorted(d.rglob("*.json")):
            rel = path.relative_to(d)
            if rel in seen:
                continue
            seen.add(rel)
            out.append((d, path))
    return out


def worldgen_dirs(sub: str) -> list[Path]:
    """返回 GEN+MAIN 合并后的 worldgen 子目录（GEN 优先），仅纳入实际存在的目录。

    迁移后 MAIN 无 worldgen 目录时安全返回空列表。
    """
    out: list[Path] = []
    for root in (GEN, MAIN):
        d = root / "data" / MODID / "worldgen" / sub
        if d.is_dir():
            out.append(d)
    return out


def data_resource(rel: str) -> Path | None:
    """定位 data/<MODID>/<rel>：datagen 生成物(GEN)优先，静态资源(MAIN)回退。"""
    for root in (GEN, MAIN):
        path = root / "data" / MODID / rel
        if path.exists():
            return path
    return None


def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8")


def parse_block_ids() -> set[str]:
    text = read_text(JAVA / "Registry" / "BlockRegistry.java")
    ids = set(re.findall(r'regBlock\w*\(\s*\w+\s*,\s*"([a-z0-9_]+)"', text))
    ids |= set(re.findall(r'(?:BLOCKS\w*)\.register\("([a-z0-9_]+)"', text))
    # fluid blocks are registered in FluidRegistry.java via BlockRegistry.BLOCKS
    if (JAVA / "Registry" / "FluidRegistry.java").exists():
        fluid_text = read_text(JAVA / "Registry" / "FluidRegistry.java")
        ids |= set(re.findall(r'BLOCKS\.register\("([a-z0-9_]+)"', fluid_text))
    return ids


def parse_item_ids() -> set[str]:
    text = read_text(JAVA / "Registry" / "ItemRegistry.java")
    ids = set(re.findall(r'\.register\("([a-z0-9_]+)"', text))
    # fluid buckets are registered in FluidRegistry.java via ItemRegistry.ITEMS
    if (JAVA / "Registry" / "FluidRegistry.java").exists():
        fluid_text = read_text(JAVA / "Registry" / "FluidRegistry.java")
        ids |= set(re.findall(r'ITEMS\.register\("([a-z0-9_]+)"', fluid_text))
    return ids


def parse_entity_ids() -> list[str]:
    text = read_text(JAVA / "Registry" / "EntityRegistry.java")
    return re.findall(r'ENTITIES\.register\("([a-z0-9_]+)"', text)


PROJECTILE_ENTITIES = {
    "cerulean_arrow",
    "crystal_arrow",
    "crystalline_beam",
    "sticky_spiker",
    "webbing",
}

REQUIRED_BIOMES = {
    "aurorian_forest",
    "aurorian_plains",
    "aurorian_rough_forest",
    "aurorian_forest_hills",
    "aurorian_lakes",
    "aurorian_overgrowth",
    "weeping_willow_forest",
}

REQUIRED_STRUCTURES = {
    "runestone_dungeon",
    "darkstone_dungeon",
    "moon_temple",
    "umbra_tower",
    "ruins_1",
    "ruins_2",
    "graveyard",
    "ruined_house",
}

REQUIRED_STRUCTURE_SETS = {
    "major_dungeons",
    "umbra_tower",
    "ruins_1",
    "ruins_2",
    "graveyard",
    "ruined_house",
}

MAJOR_DUNGEON_STRUCTURES = {
    f"{MODID}:runestone_dungeon",
    f"{MODID}:darkstone_dungeon",
    f"{MODID}:moon_temple",
}

STRUCTURE_NBT_MIN = {
    "runestone": 20,
    "darkstone": 14,
    "moontemple": 11,
    "umbratower": 1,
    "ruins": 3,
    "weepingwillow": 5,
}

REQUIRED_MIRROR = {
    "aurorian",
    "dungeons",
    "dungeon_runestone",
    "dungeon_darkstone",
    "dungeon_moon_temple",
    "agriculture",
    "passives",
    "boss_loot",
    "locator",
    "crystalline",
    "aurorianite",
    "umbra",
    "aurorian_steel",
    "crafting",
    "ores",
    "ore_cerulean",
    "ore_moonstone",
    "ore_geode",
}

BOSS_ADVANCEMENTS = {"liberated", "exterminated", "dethroned"}

REQUIRED_MF_RECIPES = {
    "keepers_bow.json",
    "queens_chipper.json",
    "moon_shield.json",
}

REQUIRED_ITEM_IDS = {
    "dungeon_locator",
    "keepers_bow",
    "queens_chipper",
    "moon_shield",
    "slime_boots",
    "spiked_chestplate",
    "mirror_of_guidance",
    "trophy_keeper",
    "trophy_moon_queen",
    "trophy_spider",
    "sticky_spiker",
    "webbing",
    "dark_amulet",
    "lockpicks",
    "runestone_key",
    "darkstone_key",
    "moon_temple_key",
}

REQUIRED_BLOCK_IDS = {
    "boss_spawner",
    "weeping_willow_leaves",
    "aurorian_farm_tile",
    "umbra_stone",
    "silentwood_chest",
    "moonlight_forge",
    "scrapper",
    "aurorian_portal",
    "fog_wall",
    "lavender_crop",
    "silkberry_crop",
    "mushroom",
    "mushroom_stem",
}


# ---------------------------------------------------------------------------
# A — language
# ---------------------------------------------------------------------------
def cat_lang() -> dict[str, dict]:
    cat = "A-lang"
    required = ("en_us.json", "zh_cn.json", "es_es.json")
    langs: dict[str, dict] = {}
    for name in required:
        path = lang_file(name)
        if path is None:
            err(cat, f"missing {name} (tried GEN/MAIN assets/{MODID}/lang/{name})")
            continue
        data = load_json(path)
        if not isinstance(data, dict):
            err(cat, f"{name} is not an object")
            continue
        langs[name] = data
    if "en_us.json" in langs:
        en = langs["en_us.json"]
        stats["lang_en_keys"] = str(len(en))
        if len(en) < 350:
            err(cat, f"en_us has only {len(en)} keys (expected >= 350)")
        if len(en) != 419:
            err(cat, f"en_us has {len(en)} keys (expected exactly 419)")
        for name, data in langs.items():
            if name == "en_us.json":
                continue
            missing = sorted(set(en) - set(data))
            extra = sorted(set(data) - set(en))
            if missing:
                err(cat, f"{name} missing {len(missing)} keys vs en_us e.g. {missing[:5]}")
            if extra:
                warn(cat, f"{name} has {len(extra)} extra keys vs en_us")
            if set(data) != set(en):
                err(cat, f"{name} key set != en_us key set ({len(missing)} missing, {len(extra)} extra)")
    return langs


# ---------------------------------------------------------------------------
# B — blocks / items assets
# ---------------------------------------------------------------------------
def cat_blocks_items(langs: dict[str, dict]) -> tuple[set[str], set[str]]:
    cat = "B-blocks-items"
    blocks = parse_block_ids()
    items = parse_item_ids()
    stats["blocks"] = str(len(blocks))
    stats["items"] = str(len(items))

    if len(blocks) < 90:
        err(cat, f"only {len(blocks)} block registrations (expected >= 90)")
    if len(items) < 120:
        err(cat, f"only {len(items)} item registrations (expected >= 120)")

    bs = stems(
        f"assets/{MODID}/blockstates",
    )
    stats["blockstates"] = str(len(bs))
    missing_bs = sorted(blocks - bs)
    if missing_bs:
        err(cat, f"{len(missing_bs)} blocks missing blockstate: {missing_bs[:10]}")
    orphan_bs = sorted(bs - blocks)
    # allow none normally
    if orphan_bs:
        warn(cat, f"{len(orphan_bs)} blockstates without block field: {orphan_bs[:10]}")

    im = stems(f"assets/{MODID}/models/item")
    stats["item_models"] = str(len(im))
    # every non-block-only item should have a model; block items may share
    missing_models = sorted(i for i in items if i not in im and i not in blocks)
    # block items also need models in 1.19 often
    missing_block_item_models = sorted(b for b in blocks if b not in im and b in items or b not in im)
    # BlockRegistry creates BlockItems for almost all blocks — require models for all blocks too
    missing_all = sorted(set(list(items) + list(blocks)) - im)
    # filter: some technical may not — but currently all should
    if missing_all:
        # items that are pure items missing models are errors; block items missing models also errors if not present
        pure = sorted(set(missing_all) & items)
        if pure:
            err(cat, f"{len(pure)} items/blocks missing item model e.g. {pure[:10]}")

    en = langs.get("en_us.json", {})
    missing_block_lang = sorted(b for b in blocks if f"block.{MODID}.{b}" not in en)
    if missing_block_lang:
        err(cat, f"{len(missing_block_lang)} blocks missing lang: {missing_block_lang[:10]}")

    missing_item_lang = []
    for i in sorted(items):
        if f"item.{MODID}.{i}" not in en and f"block.{MODID}.{i}" not in en:
            missing_item_lang.append(i)
    if missing_item_lang:
        err(cat, f"{len(missing_item_lang)} items missing lang: {missing_item_lang[:10]}")

    for rid in REQUIRED_BLOCK_IDS:
        if rid not in blocks:
            err(cat, f"required block not registered: {rid}")
    for rid in REQUIRED_ITEM_IDS:
        if rid not in items:
            err(cat, f"required item not registered: {rid}")

    return blocks, items


# ---------------------------------------------------------------------------
# C — entities / loot / eggs
# ---------------------------------------------------------------------------
def cat_entities(langs: dict[str, dict], items: set[str]) -> list[str]:
    cat = "C-entities"
    entities = parse_entity_ids()
    stats["entities"] = str(len(entities))
    if len(entities) < 19:
        err(cat, f"only {len(entities)} entities (expected >= 19)")

    en = langs.get("en_us.json", {})
    for e in entities:
        if f"entity.{MODID}.{e}" not in en:
            err(cat, f"missing entity lang: entity.{MODID}.{e}")

    living = [e for e in entities if e not in PROJECTILE_ENTITIES]
    # entity loot 从 GEN+MAIN 合并读取（GEN 优先）；迁移后 MAIN 无 loot 目录也安全。
    entity_loot = {path.relative_to(d): path for d, path in loot_files("entities")}
    stats["entity_loot"] = str(len(entity_loot))
    for e in living:
        key = Path(f"{e}.json")
        if key not in entity_loot:
            err(cat, f"living entity missing loot table: {e}")
        else:
            data = load_json(entity_loot[key])
            if isinstance(data, dict) and not data.get("pools"):
                err(cat, f"entity loot empty pools: {e}")

    # spawn eggs for all living
    for e in living:
        egg = f"spawn_egg_{e}"
        if egg not in items:
            err(cat, f"living entity missing spawn egg item: {egg}")
        elif f"item.{MODID}.{egg}" not in en:
            err(cat, f"spawn egg missing lang: {egg}")

    # bosses present
    for boss in ("dungeon_keeper", "dungeon_spider", "moon_queen"):
        if boss not in entities:
            err(cat, f"missing boss entity: {boss}")

    # passives present
    for passive in ("aurorian_pig", "aurorian_rabbit", "aurorian_sheep"):
        if passive not in entities:
            err(cat, f"missing passive entity: {passive}")

    return entities


# ---------------------------------------------------------------------------
# D — structures
# ---------------------------------------------------------------------------
def cat_structures() -> None:
    cat = "D-structures"
    struct_root = data_dir("structure", "structures")
    if not struct_root.exists():
        err(cat, "missing structure directory")
        return

    by_folder: dict[str, int] = defaultdict(int)
    total = 0
    for nbt in struct_root.rglob("*.nbt"):
        total += 1
        rel = nbt.relative_to(struct_root)
        folder = rel.parts[0] if len(rel.parts) > 1 else "_root"
        by_folder[folder] += 1
        raw = nbt.read_bytes()
        if len(raw) < 8:
            err(cat, f"structure too small: {nbt.relative_to(ROOT)}")
            continue
        try:
            decompressed = gzip.decompress(raw) if raw[:2] == b"\x1f\x8b" else raw
            if len(decompressed) < 4:
                err(cat, f"structure gzip empty: {nbt.relative_to(ROOT)}")
        except Exception as exc:  # noqa: BLE001
            err(cat, f"structure gzip invalid {nbt.relative_to(ROOT)}: {exc}")
            continue
        if folder == "darkstone" and (b"minecraft:water" in decompressed or b"minecraft:lava" in decompressed):
            err(cat, f"Darkstone template contains fluid blocks: {nbt.relative_to(ROOT)}")

    stats["structure_nbt"] = str(total)
    if total < 50:
        err(cat, f"expected >= 50 structure NBTs, found {total}")
    for folder, minimum in STRUCTURE_NBT_MIN.items():
        got = by_folder.get(folder, 0)
        if got < minimum:
            err(cat, f"structure/{folder}: expected >= {minimum}, found {got}")

    # 结构定义与结构集可能位于 datagen 生成物(GEN)或静态资源(MAIN)：合并读取，GEN 优先。
    wg_struct_dirs = worldgen_dirs("structure")
    wg_set_dirs = worldgen_dirs("structure_set")
    struct_defs = {p.stem for d in wg_struct_dirs for p in d.glob("*.json")}
    set_defs = {p.stem for d in wg_set_dirs for p in d.glob("*.json")}
    stats["structure_defs"] = str(len(struct_defs))
    stats["structure_sets"] = str(len(set_defs))

    missing_defs = sorted(REQUIRED_STRUCTURES - struct_defs)
    if missing_defs:
        err(cat, f"missing structure definitions: {missing_defs}")
    missing_sets = sorted(REQUIRED_STRUCTURE_SETS - set_defs)
    if missing_sets:
        err(cat, f"missing structure_set definitions: {missing_sets}")

    major_set = data_resource("worldgen/structure_set/major_dungeons.json")
    if major_set is not None:
        data = load_json(major_set)
        if isinstance(data, dict):
            placement = data.get("placement") or {}
            if placement.get("type") != "minecraft:random_spread":
                err(cat, "major_dungeons structure_set must use minecraft:random_spread")
            if placement.get("spacing") != 32 or placement.get("separation") != 31:
                err(cat, "major_dungeons structure_set must use spacing=32 and separation=31")
            structures = data.get("structures") or []
            actual = {
                entry.get("structure")
                for entry in structures
                if isinstance(entry, dict) and isinstance(entry.get("structure"), str)
            }
            if actual != MAJOR_DUNGEON_STRUCTURES:
                err(cat, f"major_dungeons structure_set must contain exactly {sorted(MAJOR_DUNGEON_STRUCTURES)}, got {sorted(actual)}")
            if any(entry.get("weight") != 1 for entry in structures if isinstance(entry, dict)):
                err(cat, "major_dungeons structure_set entries must all have weight 1")
    elif "major_dungeons" in set_defs:
        err(cat, "major_dungeons structure_set file is missing")

    # structure_set -> structure link
    for wg_set in wg_set_dirs:
        for path in wg_set.glob("*.json"):
            data = load_json(path)
            if not isinstance(data, dict):
                continue
            for entry in data.get("structures") or []:
                if not isinstance(entry, dict):
                    continue
                sid = entry.get("structure", "")
                name = sid.split(":")[-1]
                if name not in struct_defs:
                    err(cat, f"structure_set {path.stem} references missing structure {sid}")

    # single_template NBT path exists
    for wg_struct in wg_struct_dirs:
        for path in wg_struct.glob("*.json"):
            data = load_json(path)
            if not isinstance(data, dict):
                continue
            if data.get("type") == f"{MODID}:single_template":
                template = data.get("template", "")
                rel = template.split(":")[-1]
                nbt = struct_root / f"{rel}.nbt"
                if not nbt.exists():
                    err(cat, f"structure {path.stem} template missing NBT: {rel}.nbt")
            biomes = data.get("biomes")
            if isinstance(biomes, list) and not biomes:
                err(cat, f"structure {path.stem} has empty biomes list")
            # Runestone must use custom type (not leftover jigsaw)
            if path.stem == "runestone_dungeon" and data.get("type") != f"{MODID}:runestone_dungeon":
                err(cat, f"runestone_dungeon type should be {MODID}:runestone_dungeon, got {data.get('type')}")

    # Spawner / boss_spawner NBT shape gate (1.18+ / 1.21)
    _validate_structure_spawners(cat, struct_root)


def _validate_structure_spawners(cat: str, struct_root: Path) -> None:
    """Byte/scan level checks for legacy spawner + boss keys inside structure NBTs."""
    legacy_mob = 0
    legacy_contained = 0
    legacy_entity_weight = 0
    spawners_seen = 0
    boss_ok = 0
    for nbt in struct_root.rglob("*.nbt"):
        # Skip gametest fixtures if any
        if "gametest" in nbt.parts:
            continue
        raw = nbt.read_bytes()
        try:
            data = gzip.decompress(raw) if raw[:2] == b"\x1f\x8b" else raw
        except Exception:  # noqa: BLE001
            continue
        # 方块实体的注册 id 是 minecraft:mob_spawner；写成方块名 minecraft:spawner
        # 会让游戏创建空刷怪笼。只匹配字符串标签 id 的值，避免命中 palette 的 Name。
        bad_spawner_id = (
            b"\x08\x00\x02id"
            + len("minecraft:spawner").to_bytes(2, "big")
            + b"minecraft:spawner"
        )
        if bad_spawner_id in data:
            legacy_mob += 1
            err(cat, f"spawner block entity id uses 'minecraft:spawner' (should be 'minecraft:mob_spawner') in {nbt.relative_to(ROOT)}")
        if b"containedboss" in data:
            legacy_contained += 1
            err(cat, f"legacy containedboss in {nbt.relative_to(ROOT)}")
        # SpawnPotentials with capital Entity/Weight (1.12–1.16)
        if b"SpawnPotentials" in data and b"Entity" in data and b"Weight" in data:
            # Heuristic: modern shape uses weight/data; still flag if both legacy keys present
            # Avoid false positive on unrelated Entity keys by requiring SpawnData nearby too
            if b"SpawnData" in data:
                legacy_entity_weight += 1
                err(cat, f"legacy SpawnPotentials Entity/Weight likely in {nbt.relative_to(ROOT)}")
        if b"SpawnData" in data or b"minecraft:spawner" in data:
            spawners_seen += 1
        if b"boss_spawner" in data and b"boss" in data:
            boss_ok += 1
    stats["structure_spawners"] = str(spawners_seen)
    stats["structure_boss_spawners"] = str(boss_ok)
    if spawners_seen == 0:
        warn(cat, "no SpawnData/spawner markers found in structure NBTs")
    if legacy_mob or legacy_contained or legacy_entity_weight:
        stats["structure_spawner_legacy"] = (
            f"mob_spawner={legacy_mob},containedboss={legacy_contained},EntityWeight={legacy_entity_weight}"
        )


# ---------------------------------------------------------------------------
# E — worldgen / biomes / dimension / features
# ---------------------------------------------------------------------------
def _surface_rule_blocks(
    node: object,
    *,
    water_offsets: tuple[int, ...] = (),
    preliminary_surface_guard: bool = False,
) -> list[tuple[str, tuple[int, ...], bool]]:
    """Collect block results and the surface guards active on each result."""
    if isinstance(node, list):
        out: list[tuple[str, tuple[int, ...], bool]] = []
        for child in node:
            out.extend(
                _surface_rule_blocks(
                    child,
                    water_offsets=water_offsets,
                    preliminary_surface_guard=preliminary_surface_guard,
                )
            )
        return out
    if not isinstance(node, dict):
        return []

    node_type = node.get("type")
    if node_type == "minecraft:block":
        state = node.get("result_state")
        if isinstance(state, dict) and isinstance(state.get("Name"), str):
            return [(state["Name"], water_offsets, preliminary_surface_guard)]
        return []

    if node_type == "minecraft:condition":
        condition = node.get("if_true")
        next_water_offsets = water_offsets
        if isinstance(condition, dict) and condition.get("type") == "minecraft:water":
            offset = condition.get("offset")
            if isinstance(offset, int):
                next_water_offsets = (*water_offsets, offset)
        return _surface_rule_blocks(
            node.get("then_run"),
            water_offsets=next_water_offsets,
            preliminary_surface_guard=preliminary_surface_guard
            or (
                isinstance(condition, dict)
                and condition.get("type") == "minecraft:above_preliminary_surface"
            ),
        )

    if node_type == "minecraft:sequence":
        return _surface_rule_blocks(
            node.get("sequence"),
            water_offsets=water_offsets,
            preliminary_surface_guard=preliminary_surface_guard,
        )
    return []


def _surface_rule_has_y_anchor(node: object, absolute: int) -> bool:
    if isinstance(node, list):
        return any(_surface_rule_has_y_anchor(child, absolute) for child in node)
    if not isinstance(node, dict):
        return False
    if (
        node.get("type") == "minecraft:y_above"
        and isinstance(node.get("anchor"), dict)
        and node["anchor"].get("absolute") == absolute
    ):
        return True
    return any(_surface_rule_has_y_anchor(value, absolute) for value in node.values())


def _validate_surface_rule(cat: str, noise: Path) -> None:
    data = load_json(noise)
    if not isinstance(data, dict):
        return
    if data.get("sea_level") != 63:
        err(cat, f"noise sea_level changed: expected 63, found {data.get('sea_level')}")
    rule = data.get("surface_rule")
    if not isinstance(rule, dict):
        err(cat, "noise surface_rule missing")
        return

    blocks = _surface_rule_blocks(rule)
    names = {name for name, *_ in blocks}
    required = {
        f"{MODID}:aurorian_grass",
        f"{MODID}:aurorian_grass_light",
        f"{MODID}:aurorian_dirt",
        f"{MODID}:moon_sand",
    }
    missing = sorted(required - names)
    if missing:
        err(cat, f"surface_rule missing expected land blocks: {missing}")

    moon_sand = f"{MODID}:moon_sand"
    surface_materials = {
        f"{MODID}:aurorian_grass",
        f"{MODID}:aurorian_grass_light",
        f"{MODID}:aurorian_dirt",
        moon_sand,
    }
    for name, water_offsets, preliminary_guard in blocks:
        if name in surface_materials and not preliminary_guard:
            err(cat, f"surface_rule {name} lacks minecraft:above_preliminary_surface guard")
        if name == moon_sand and water_offsets != ():
            err(cat, "surface_rule moon_sand must be the fallback (no water guard) after a water offset 0 land rule")
        if name in {f"{MODID}:aurorian_grass", f"{MODID}:aurorian_grass_light"}:
            if water_offsets and water_offsets != (0,):
                err(cat, f"surface_rule {name} under a non-zero water guard")

    if _surface_rule_has_y_anchor(rule, 55):
        err(cat, "surface_rule contains the forbidden global y_above absolute 55 moon_sand band")


def cat_worldgen() -> None:
    cat = "E-worldgen"
    # biome 可能位于 datagen 生成物(GEN)或静态资源(MAIN)：合并读取，GEN 优先并去重。
    biome_dirs = worldgen_dirs("biome")
    biome_files: dict[str, Path] = {}
    for biome_dir in biome_dirs:
        for path in sorted(biome_dir.glob("*.json")):
            biome_files.setdefault(path.stem, path)
    biomes = set(biome_files)
    stats["biomes"] = str(len(biomes))
    missing = sorted(REQUIRED_BIOMES - biomes)
    if missing:
        err(cat, f"missing biomes: {missing}")

    cf = stems(f"data/{MODID}/worldgen/configured_feature")
    pf = stems(f"data/{MODID}/worldgen/placed_feature")
    stats["configured_features"] = str(len(cf))
    stats["placed_features"] = str(len(pf))
    if pf - cf:
        err(cat, f"placed_feature without configured_feature: {sorted(pf - cf)}")
    if len(pf) < 12:
        err(cat, f"expected >= 12 placed features, found {len(pf)}")

    required_features = {
        "silentwood_tree",
        "weeping_willow_tree",
        "mushroom_cave",
        "lavender_patch",
        "silkberry_patch",
        "urn",
        "ore_cerulean",
        "ore_moonstone",
        "ore_geode",
        "ore_coal",
        "bright_bulb_patch",
    }
    missing_f = sorted(required_features - pf)
    if missing_f:
        err(cat, f"missing placed features: {missing_f}")

    willow_templates = {
        "willow_s1.nbt",
        "willow_s2.nbt",
        "willow_s3.nbt",
        "willow_l1.nbt",
        "willow_l2.nbt",
    }
    willow_dir = data_dir("structure", "structures") / "weepingwillow"
    missing_willow_templates = sorted(
        name for name in willow_templates if not (willow_dir / name).exists()
    )
    if missing_willow_templates:
        err(cat, f"missing weeping willow templates: {missing_willow_templates}")

    # Trees require the vegetal decoration generation step, after terrain and heightmap placement.
    # 只有位置化的 features 列表（>= 10 步）才能断言 step 9；部分移植树把空步骤压缩掉
    # （例如 1.20.1 的 3 步形式），此时不做该断言，只记录步数供人工核对。
    if biome_files:
        willow_biome = biome_files.get("weeping_willow_forest")
        if willow_biome is not None:
            data = load_json(willow_biome)
            features = data.get("features") if isinstance(data, dict) else None
            if isinstance(features, list):
                stats["willow_feature_steps"] = str(len(features))
                if len(features) >= 10:
                    willow_steps = [
                        index
                        for index, step in enumerate(features)
                        if isinstance(step, list) and f"{MODID}:weeping_willow_tree" in step
                    ]
                    if willow_steps != [9]:
                        err(
                            cat,
                            "biome weeping_willow_forest: weeping_willow_tree must appear only at step 9, "
                            f"found {willow_steps}",
                        )

    # biome music + feature refs + spawners lightly
    if biome_files:
        for path in biome_files.values():
            data = load_json(path)
            if not isinstance(data, dict):
                continue
            effects = data.get("effects") or {}
            if "music" not in effects:
                err(cat, f"biome {path.stem}: missing effects.music")
            for step in data.get("features") or []:
                if not isinstance(step, list):
                    continue
                for f in step:
                    if isinstance(f, str) and f.startswith(f"{MODID}:"):
                        name = f.split(":", 1)[1]
                        if name not in pf:
                            err(cat, f"biome {path.stem} references missing placed feature {f}")

    # dimension multi_noise
    dim = data_resource("dimension/the_aurorian.json")
    if dim is None:
        err(cat, "missing dimension/the_aurorian.json")
    else:
        data = load_json(dim)
        if isinstance(data, dict):
            try:
                biome_entries = data["generator"]["biome_source"]["biomes"]
                biome_ids = {b.get("biome") for b in biome_entries if isinstance(b, dict)}
            except Exception:  # noqa: BLE001
                err(cat, "dimension missing multi_noise biomes")
            else:
                stats["dimension_biomes"] = str(len(biome_ids))
                need = {f"{MODID}:{b}" for b in REQUIRED_BIOMES}
                miss = sorted(need - biome_ids)
                if miss:
                    err(cat, f"dimension multi_noise missing: {miss}")

    noise = data_resource("worldgen/noise_settings/the_aurorian.json")
    if noise is None:
        err(cat, "missing noise_settings/the_aurorian.json")
    else:
        _validate_surface_rule(cat, noise)

    dim_type = data_resource("dimension_type")
    if dim_type is None or not dim_type.is_dir() or not list(dim_type.glob("*.json")):
        err(cat, "missing dimension_type")


# ---------------------------------------------------------------------------
# F — recipes + chest loot
# ---------------------------------------------------------------------------
def cat_recipes(blocks: set[str], items: set[str]) -> None:
    cat = "F-recipes"
    # 配方可能位于 datagen 生成物(GEN)或静态资源(MAIN)：逐个根目录探测并合并，GEN 优先。
    recipe_dirs = [
        d for root in (GEN, MAIN)
        if (d := data_dir_in(root, "recipe", "recipes")).exists()
    ]
    if not recipe_dirs:
        err(cat, "missing recipe directory")
        return
    # (根目录, 文件) 列表；相对路径重复时保留 GEN 的文件。
    recipe_files: list[tuple[Path, Path]] = []
    seen: set[Path] = set()
    for recipes_dir in recipe_dirs:
        for path in sorted(recipes_dir.rglob("*.json")):
            rel = path.relative_to(recipes_dir)
            if rel in seen:
                continue
            seen.add(rel)
            recipe_files.append((recipes_dir, path))
    stats["recipes"] = str(len(recipe_files))
    if len(recipe_files) < 180:
        err(cat, f"expected >= 180 recipes, found {len(recipe_files)}")

    types = Counter()
    for recipes_dir, path in recipe_files:
        data = load_json(path)
        if not isinstance(data, dict):
            continue
        rtype = data.get("type", "?")
        types[rtype] += 1
        # validate result item namespace if present
        result = data.get("result")
        rid = None
        if isinstance(result, str):
            rid = result
        elif isinstance(result, dict):
            rid = result.get("item") or result.get("id")
        if isinstance(rid, str) and rid.startswith(f"{MODID}:"):
            name = rid.split(":", 1)[1]
            if name not in blocks and name not in items:
                err(cat, f"recipe {path.relative_to(recipes_dir)} result unknown: {rid}")

    stats["recipe_types"] = ", ".join(f"{k}={v}" for k, v in sorted(types.items()))
    if types.get("theaurorian:moonlight_forge", 0) < 20:
        err(cat, f"expected >= 20 moonlight_forge recipes, found {types.get('theaurorian:moonlight_forge', 0)}")
    if types.get("theaurorian:scrapper", 0) < 40:
        err(cat, f"expected >= 40 scrapper recipes, found {types.get('theaurorian:scrapper', 0)}")

    for name in REQUIRED_MF_RECIPES:
        if Path("moonlight_forge") / name not in seen:
            err(cat, f"missing moonlight_forge recipe: {name}")

    required_furnace_recipes = {
        "smelting/moon_sand.json",
        "blasting/moon_sand.json",
        "smoking/cooked_aurorian_pork.json",
        "campfire/cooked_aurorian_pork.json",
        "blasting/aurorian_stone.json",
        "smelting/silentwood_charcoal.json",
        "smelting/weeping_willow_charcoal.json",
    }
    missing_furnace = sorted(
        name for name in required_furnace_recipes
        if Path(name) not in seen
    )
    if missing_furnace:
        err(cat, f"missing furnace-family recipes: {missing_furnace}")

    # chest loot：GEN+MAIN 合并（GEN 优先）；迁移后 MAIN 无 loot 目录也安全。
    required_dirs = {"runestone": 3, "darkstone": 3, "moontemple": 3, "ruins": 1}
    for name, minimum in required_dirs.items():
        if not loot_dirs("chests", name):
            err(cat, f"missing chest loot dir chests/{name}")
            continue
        n = len(loot_files("chests", name))
        if n < minimum:
            err(cat, f"chests/{name}: expected >= {minimum}, found {n}")
    # validate chest loot item refs lightly（覆盖合并后的全部 chest json）
    for _, path in loot_files("chests"):
        data = load_json(path)
        if not isinstance(data, dict):
            continue
        _check_loot_item_refs(cat, path, data, blocks, items)


def _check_loot_item_refs(cat: str, path: Path, data: dict, blocks: set[str], items: set[str]) -> None:
    def walk(node):
        if isinstance(node, dict):
            if node.get("type") in ("minecraft:item", "item") and "name" in node:
                name = node["name"]
                if isinstance(name, str) and name.startswith(f"{MODID}:"):
                    iid = name.split(":", 1)[1]
                    if iid not in items and iid not in blocks:
                        err(cat, f"{path.relative_to(ROOT)} unknown item {name}")
            for v in node.values():
                walk(v)
        elif isinstance(node, list):
            for v in node:
                walk(v)

    walk(data)


# ---------------------------------------------------------------------------
# G — advancements
# ---------------------------------------------------------------------------
def cat_advancements(langs: dict[str, dict], items: set[str], blocks: set[str]) -> None:
    cat = "G-advancements"
    # advancements 可能位于 datagen 生成物(GEN)或静态资源(MAIN)：合并读取，GEN 优先。
    adv_dirs: list[Path] = []
    for root in (GEN, MAIN):
        d = data_dir_in(root, "advancement", "advancements")
        if d.is_dir():
            adv_dirs.append(d)
    if not adv_dirs:
        err(cat, "missing advancement directory")
        return
    # 按文件名 stem 去重：同一逻辑文件 GEN 存在时忽略 MAIN 版本。
    files_by_stem: dict[str, Path] = {}
    for adv_dir in adv_dirs:
        for path in sorted(adv_dir.glob("*.json")):
            files_by_stem.setdefault(path.stem, path)
    files = list(files_by_stem.values())
    stats["advancements"] = str(len(files))
    if len(files) < 15:
        err(cat, f"expected >= 15 advancements, found {len(files)}")

    en = langs.get("en_us.json", {})
    stems_set = set(files_by_stem)
    if "root" not in stems_set:
        err(cat, "missing root advancement")

    missing_boss = BOSS_ADVANCEMENTS - stems_set
    if missing_boss:
        err(cat, f"missing boss advancements: {sorted(missing_boss)}")

    for path in files:
        data = load_json(path)
        if not isinstance(data, dict):
            continue
        stem = path.stem
        if stem in BOSS_ADVANCEMENTS:
            reqs = data.get("requirements")
            if not (isinstance(reqs, list) and len(reqs) == 1 and isinstance(reqs[0], list) and len(reqs[0]) >= 2):
                err(cat, f"advancement {stem}: expected OR requirements, got {reqs}")
        display = data.get("display") or {}
        for field in ("title", "description"):
            node = display.get(field) or {}
            if isinstance(node, dict) and node.get("translate"):
                key = node["translate"]
                if key not in en:
                    err(cat, f"advancement {stem} missing lang {key}")
        # parent exists
        parent = data.get("parent")
        if isinstance(parent, str) and parent.startswith(f"{MODID}:"):
            pname = parent.split(":", 1)[1]
            if pname not in stems_set:
                err(cat, f"advancement {stem} parent missing: {parent}")
        # criteria present
        if not data.get("criteria"):
            err(cat, f"advancement {stem} has no criteria")


# ---------------------------------------------------------------------------
# H — mirror
# ---------------------------------------------------------------------------
def cat_mirror(langs: dict[str, dict]) -> None:
    cat = "H-mirror"
    mirror_dir = MAIN / "data" / MODID / "mirror_of_guidance"
    if not mirror_dir.exists():
        err(cat, "missing mirror_of_guidance")
        return
    files = {p.stem: p for p in mirror_dir.glob("*.json")}
    stats["mirror_nodes"] = str(len(files))
    if len(files) < 18:
        err(cat, f"expected >= 18 mirror nodes, found {len(files)}")
    missing = sorted(REQUIRED_MIRROR - set(files))
    if missing:
        err(cat, f"missing required mirror nodes: {missing}")

    en = langs.get("en_us.json", {})
    for stem, path in files.items():
        data = load_json(path)
        if not isinstance(data, dict):
            continue
        for key in ("icon", "x", "y"):
            if key not in data:
                err(cat, f"mirror {stem}: missing {key}")
        name_key = f"mirror_of_guidance.{MODID}.{stem}.name"
        desc_key = f"mirror_of_guidance.{MODID}.{stem}.desc"
        if name_key not in en:
            err(cat, f"mirror {stem}: missing lang {name_key}")
        if desc_key not in en:
            err(cat, f"mirror {stem}: missing lang {desc_key}")
        for child in data.get("children") or []:
            if not isinstance(child, str):
                err(cat, f"mirror {stem}: invalid child {child}")
                continue
            child_id = child.split(":", 1)[-1]
            if child_id not in files:
                err(cat, f"mirror {stem}: dangling child {child}")


# ---------------------------------------------------------------------------
# I — sounds / particles
# ---------------------------------------------------------------------------
def cat_audio() -> None:
    cat = "I-audio"
    sounds_json = MAIN / "assets" / MODID / "sounds.json"
    if not sounds_json.exists():
        err(cat, "missing sounds.json")
        return
    data = load_json(sounds_json)
    if not isinstance(data, dict) or not data:
        err(cat, "sounds.json empty")
        return
    sounds_dir = MAIN / "assets" / MODID / "sounds"
    oggs = list(sounds_dir.rglob("*.ogg")) if sounds_dir.exists() else []
    stats["ogg"] = str(len(oggs))
    if len(oggs) < 6:
        err(cat, f"expected >= 6 ogg, found {len(oggs)}")
    for key, entry in data.items():
        if not isinstance(entry, dict):
            continue
        for s in entry.get("sounds") or []:
            name = s if isinstance(s, str) else (s.get("name") if isinstance(s, dict) else None)
            if not name:
                err(cat, f"sounds.json '{key}' invalid sound ref")
                continue
            rel = name.split(":", 1)[-1]
            path = sounds_dir / f"{rel}.ogg"
            if not path.exists():
                err(cat, f"missing ogg for '{key}': {rel}.ogg")

    particle_dir = MAIN / "assets" / MODID / "particles"
    drip = particle_dir / "weeping_willow_drip.json"
    if not drip.exists():
        err(cat, "missing particles/weeping_willow_drip.json")
    else:
        pdata = load_json(drip)
        if not isinstance(pdata, dict) or "textures" not in pdata:
            err(cat, "weeping_willow_drip.json invalid (need textures)")

    # Java registries
    sound_java = JAVA / "Registry" / "SoundRegistry.java"
    particle_java = JAVA / "Registry" / "ParticleRegistry.java"
    if not sound_java.exists():
        err(cat, "SoundRegistry.java missing")
    else:
        text = read_text(sound_java)
        for rid in ("music", "weepingwillowbell"):
            if f'"{rid}"' not in text:
                err(cat, f"SoundRegistry missing {rid}")
    if not particle_java.exists():
        err(cat, "ParticleRegistry.java missing")
    else:
        text = read_text(particle_java)
        if '"weeping_willow_drip"' not in text:
            err(cat, "ParticleRegistry missing weeping_willow_drip")


# ---------------------------------------------------------------------------
# J — registry sync / tags presence
# ---------------------------------------------------------------------------
def cat_registry_tags(blocks: set[str], items: set[str]) -> None:
    cat = "J-registry-tags"
    # critical Java files
    for rel, needles in {
        "Registry/SoundRegistry.java": ["music"],
        "Registry/ParticleRegistry.java": ["weeping_willow_drip"],
        "Registry/FeatureRegistry.java": ["weeping_willow_tree", "mushroom"],
        "Registry/StructureRegistry.java": ["darkstone", "moon_temple", "single_template"],
    }.items():
        path = JAVA / rel
        if not path.exists():
            err(cat, f"missing {rel}")
            continue
        text = read_text(path)
        for n in needles:
            if n not in text:
                err(cat, f"{rel} missing marker '{n}'")

    # tags from datagen
    tag_files = list((GEN / "data").rglob("tags/**/*.json")) if GEN.exists() else []
    stats["tag_files"] = str(len(tag_files))
    if len(tag_files) < 40:
        err(cat, f"expected >= 40 generated tag files, found {len(tag_files)}")

    # shears tag should include sickle if present
    # 1.20-: forge:shears；1.21 NeoForge: c:tools/shear
    shears_candidates = [
        GEN / "data" / "forge" / "tags" / "items" / "shears.json",
        GEN / "data" / "c" / "tags" / "item" / "tools" / "shear.json",
    ]
    shears = next((p for p in shears_candidates if p.exists()), None)
    if shears is not None:
        data = load_json(shears)
        if isinstance(data, dict):
            values = data.get("values") or []
            if not any("sickle" in str(v) for v in values):
                warn(cat, "shears tag has no sickle entry")
    else:
        warn(cat, "generated shears tag missing (run runData?)")

    # block loot tables：GEN+MAIN 合并（GEN 优先）；迁移后 GEN blocks 会含 urn。
    if loot_dirs("blocks"):
        bloot = {path.relative_to(d).as_posix() for d, path in loot_files("blocks")}
        stats["block_loot"] = str(len(bloot))
        # crops may be special; require majority
        if len(bloot) < 80:
            err(cat, f"expected >= 80 block loot tables, found {len(bloot)}")
    else:
        warn(cat, "generated block loot missing")


# ---------------------------------------------------------------------------
# K — global JSON parse + pack meta
# ---------------------------------------------------------------------------
def cat_json_parse() -> None:
    cat = "K-json"
    count = 0
    for root in resource_roots():
        for path in root.rglob("*.json"):
            if path.is_file():
                load_json(path)
                count += 1
    stats["json_files"] = str(count)
    if count < 500:
        err(cat, f"expected >= 500 json files, found {count}")

    # NeoForge 1.21: neoforge.mods.toml is generated from templates into build/
    # during generateModMetadata; accept either hand-placed or templated path.
    mods_toml_candidates = [
        MAIN / "META-INF" / "neoforge.mods.toml",
        MAIN / "META-INF" / "mods.toml",
        ROOT / "src" / "main" / "templates" / "META-INF" / "neoforge.mods.toml",
        ROOT / "build" / "generated" / "sources" / "modMetadata" / "META-INF" / "neoforge.mods.toml",
    ]
    if not any(p.exists() for p in mods_toml_candidates):
        err(cat, "missing META-INF/neoforge.mods.toml (or mods.toml)")
    pack = MAIN / "pack.mcmeta"
    if not pack.exists():
        err(cat, "missing pack.mcmeta")


# ---------------------------------------------------------------------------
# L — Patchouli guide integrity
# ---------------------------------------------------------------------------
def cat_patchouli_guide() -> None:
    cat = "L-patchouli"
    assets_root = MAIN / "assets" / MODID / "patchouli_books" / "the_aurorian_guide"
    data_book = MAIN / "data" / MODID / "patchouli_books" / "the_aurorian_guide" / "book.json"
    asset_book = assets_root / "book.json"

    if not data_book.exists():
        err(cat, "missing data Patchouli book.json")
    else:
        book = load_json(data_book)
        if isinstance(book, dict) and book.get("use_resource_pack") is not True:
            err(cat, "Patchouli book.json must set use_resource_pack=true")
    if asset_book.exists():
        err(cat, "duplicate Patchouli book.json remains under assets")

    languages = []
    for language in ("en_us", "zh_cn"):
        language_root = assets_root / language
        entry_root = language_root / "entries"
        if not entry_root.exists():
            err(cat, f"missing Patchouli entries for {language}")
            continue
        languages.append(language)
        for path in entry_root.rglob("*.json"):
            data = load_json(path)
            if not isinstance(data, dict):
                continue
            category = data.get("category")
            if not isinstance(category, str) or not category.startswith(f"{MODID}:"):
                err(cat, f"entry category is not namespaced: {path.relative_to(ROOT)}")
            if "readbydefault" in data:
                err(cat, f"legacy readbydefault field: {path.relative_to(ROOT)}")
            if "read_by_default" not in data:
                warn(cat, f"entry has no read_by_default: {path.relative_to(ROOT)}")

    if len(languages) == 2:
        sets = {
            language: {p.relative_to(assets_root / language / "entries") for p in (assets_root / language / "entries").rglob("*.json")}
            for language in languages
        }
        for missing in sorted(sets["en_us"] - sets["zh_cn"]):
            err(cat, f"zh_cn missing entry: {missing}")
        for extra in sorted(sets["zh_cn"] - sets["en_us"]):
            warn(cat, f"zh_cn has no en_us entry: {extra}")

    categories = set()
    for language in languages:
        for path in (assets_root / language / "categories").glob("*.json"):
            data = load_json(path)
            if isinstance(data, dict):
                categories.add(f"{MODID}:{path.stem}")
    for language in languages:
        for path in (assets_root / language / "entries").rglob("*.json"):
            data = load_json(path)
            if isinstance(data, dict) and data.get("category") not in categories:
                err(cat, f"entry references missing category: {path.relative_to(ROOT)}")


# ---------------------------------------------------------------------------
# M — Java 硬编码资源引用
# ---------------------------------------------------------------------------
# 只检查能被静态解析成「模组命名空间 + 资源路径」的字面量；拼接/String.format 全部跳过。
JAVA_PATH_PREFIXES = (
    "textures/",
    "models/",
    "blockstates/",
    "lang/",
    "sounds/",
    "particles/",
    "atlases/",
    "worldgen/",
    "advancements/",
    "advancement/",
    "recipes/",
    "recipe/",
    "loot_tables/",
    "loot_table/",
    "tags/",
    "dimension/",
    "dimension_type/",
    "structures/",
    "structure/",
    "configured_feature/",
    "placed_feature/",
    "biome/",
    "noise_settings/",
    "mirror_of_guidance/",
    "patchouli_books/",
    "curios/",
    "enchantment/",
    "tinkering/",
)
JAVA_ASSET_PREFIXES = (
    "textures/",
    "models/",
    "blockstates/",
    "lang/",
    "sounds/",
    "particles/",
    "atlases/",
)

RL_CALL_RE = re.compile(
    r"(?:new\s+ResourceLocation|ResourceLocation\.fromNamespaceAndPath|ResourceLocation\.parse)\s*\("
)
STRING_LITERAL_RE = re.compile(r'"((?:[^"\\]|\\.)*)"')


def _java_sources() -> list[Path]:
    return sorted(JAVA.rglob("*.java")) if JAVA.exists() else []


def _paren_end(text: str, start: int) -> int:
    """start 指向 '('，返回与之匹配的 ')' 下标；忽略字符串里的括号。"""
    depth = 0
    in_str = False
    escaped = False
    for index in range(start, len(text)):
        char = text[index]
        if in_str:
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == '"':
                in_str = False
            continue
        if char == '"':
            in_str = True
        elif char == "(":
            depth += 1
        elif char == ")":
            depth -= 1
            if depth == 0:
                return index
    return -1


def _brace_end(text: str, start: int) -> int:
    depth = 0
    in_str = False
    escaped = False
    for index in range(start, len(text)):
        char = text[index]
        if in_str:
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == '"':
                in_str = False
            continue
        if char == '"':
            in_str = True
        elif char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return index
    return -1


def _split_top_level(text: str) -> list[str]:
    """按顶层逗号切分参数列表，忽略字符串/括号/大括号内部的逗号。"""
    parts: list[str] = []
    current: list[str] = []
    depth = 0
    in_str = False
    escaped = False
    for char in text:
        if in_str:
            current.append(char)
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == '"':
                in_str = False
            continue
        if char == '"':
            in_str = True
            current.append(char)
        elif char in "([{":
            depth += 1
            current.append(char)
        elif char in ")]}":
            depth -= 1
            current.append(char)
        elif char == "," and depth == 0:
            parts.append("".join(current).strip())
            current = []
        else:
            current.append(char)
    tail = "".join(current).strip()
    if tail:
        parts.append(tail)
    return parts


def _string_literal(expr: str) -> str | None:
    """expr 必须恰好是一个字符串字面量，否则返回 None（拼接/变量均视为不可解析）。"""
    match = re.fullmatch(r'"((?:[^"\\]|\\.)*)"', expr.strip())
    return match.group(1) if match else None


def _string_literals_in(expr: str) -> list[str]:
    return STRING_LITERAL_RE.findall(expr)


def _is_mod_namespace(expr: str) -> bool:
    expr = expr.strip()
    return expr in {"TheAurorian.MODID", "MODID", f'"{MODID}"'}


def _line_of(text: str, pos: int) -> int:
    return text.count("\n", 0, pos) + 1


def _resource_wrappers() -> set[str]:
    """找出返回模组命名空间 ResourceLocation 的 `static ResourceLocation x(String)` 包装。"""
    names: set[str] = set()
    for src in _java_sources():
        text = read_text(src)
        for match in re.finditer(r"static\s+ResourceLocation\s+(\w+)\s*\(\s*String\s+\w+\s*\)\s*\{", text):
            brace = text.find("{", match.start())
            end = _brace_end(text, brace)
            if end < 0:
                continue
            body = text[brace:end]
            if "ResourceLocation" not in body:
                continue
            if MODID in body or "MODID" in body:
                names.add(match.group(1))
                continue
            # 处理 `REF = "theaurorian:..."` 这类同文件常量
            for const in re.finditer(r'(?:static\s+final\s+String|static\s+String)\s+(\w+)\s*=\s*"([^"]*)"', text):
                if const.group(1) in body and const.group(2).startswith(f"{MODID}:"):
                    names.add(match.group(1))
                    break
    return names


def cat_java_refs() -> None:
    cat = "M-java-refs"
    wrappers = _resource_wrappers()
    checked: set[tuple[str, int, str]] = set()
    skipped_dynamic = 0

    def record(src: Path, pos: int, path: str) -> None:
        nonlocal skipped_dynamic
        if not path.startswith(JAVA_PATH_PREFIXES):
            return
        if "%" in path:
            skipped_dynamic += 1
            return
        bucket = "assets" if path.startswith(JAVA_ASSET_PREFIXES) else "data"
        checked.add((str(src.relative_to(ROOT)), _line_of(read_text(src), pos), f"{bucket}/{MODID}/{path}"))

    for src in _java_sources():
        text = read_text(src)
        for match in RL_CALL_RE.finditer(text):
            open_paren = text.find("(", match.start())
            close_paren = _paren_end(text, open_paren)
            if close_paren < 0:
                continue
            args = _split_top_level(text[open_paren + 1:close_paren])
            path: str | None = None
            if len(args) == 2:
                namespace_lit = _string_literal(args[0])
                path_lit = _string_literal(args[1])
                if path_lit is None:
                    skipped_dynamic += 1
                    continue
                if namespace_lit is not None:
                    if namespace_lit != MODID:
                        continue
                elif not _is_mod_namespace(args[0]):
                    continue
                path = path_lit
            elif len(args) == 1:
                single = _string_literal(args[0])
                if single is None:
                    skipped_dynamic += 1
                    continue
                if ":" not in single:
                    # 单参数 RL 默认 minecraft 命名空间（如原版贴图），不是本模组资源
                    continue
                namespace, path = single.split(":", 1)
                if namespace != MODID:
                    continue
            else:
                skipped_dynamic += 1
                continue
            record(src, match.start(), path)

        # 项目自有的包装函数（rl()/modLoc()/id()/key()…）
        for name in wrappers:
            for match in re.finditer(r"\b" + re.escape(name) + r'\s*\(\s*"([^"]+)"\s*\)', text):
                record(src, match.start(), match.group(1))

    stats["java_refs_checked"] = str(len(checked))
    stats["java_refs_skipped_dynamic"] = str(skipped_dynamic)
    for source, line, rel in sorted(checked):
        if not any((root / rel).exists() for root in resource_roots()):
            err(cat, f"{rel} referenced by {source}:{line} does not exist")


# ---------------------------------------------------------------------------
# N — 护甲层贴图派生（ArmorMaterial 名称 + 已注册护甲槽位 → _layer_N.png）
# ---------------------------------------------------------------------------
ARMOR_SLOT_LAYER = {
    "HEAD": 1,
    "HELMET": 1,
    "CHEST": 1,
    "CHESTPLATE": 1,
    "FEET": 1,
    "BOOTS": 1,
    "LEGS": 2,
    "LEGGINGS": 2,
}


def _find_java_file(filename: str) -> Path | None:
    for src in _java_sources():
        if src.name == filename:
            return src
    return None


def cat_armor_layers() -> None:
    cat = "N-armor"
    material_file = _find_java_file("MaterialTiers.java")
    if material_file is None:
        err(cat, "MaterialTiers.java missing")
        return
    material_text = read_text(material_file)

    # 字段名 -> ArmorMaterial 名称（armorBuilder(...)/ARMOR_MATERIALS.register(...) 里唯一的纯小写字面量）
    field_to_material: dict[str, str] = {}
    for match in re.finditer(
        r"(?:ArmorMaterial|DeferredHolder<ArmorMaterial,\s*ArmorMaterial>)\s+(\w+)\s*=\s*(?:armorBuilder|ARMOR_MATERIALS\.register)\s*\(",
        material_text,
    ):
        open_paren = material_text.find("(", match.start())
        close_paren = _paren_end(material_text, open_paren)
        if close_paren < 0:
            continue
        for arg in _split_top_level(material_text[open_paren + 1:close_paren]):
            name = _string_literal(arg)
            if name is not None and re.fullmatch(r"[a-z0-9_]+", name):
                field_to_material[match.group(1)] = name
                break
    stats["armor_materials"] = str(len(field_to_material))

    # 类名 -> 隐含槽位 / getArmorTexture 覆写贴图
    class_slot: dict[str, str] = {}
    custom_texture: dict[str, str | None] = {}
    for src in _java_sources():
        text = read_text(src)
        class_match = re.search(r"\bclass\s+(\w+)", text)
        if class_match is None:
            continue
        class_name = class_match.group(1)
        slot_match = re.search(
            r"super\s*\(\s*\w+\s*,\s*(?:EquipmentSlot|ArmorItem\.Type)\.(\w+)", text
        )
        if slot_match is not None:
            class_slot[class_name] = slot_match.group(1)
        if "getArmorTexture" in text:
            # 兼容两种覆写写法：
            #   MODID + ":textures/models/armor/x.png"（1.19/1.20）
            #   ResourceLocation.fromNamespaceAndPath(MODID, "textures/models/armor/x.png")（1.21）
            texture_match = re.search(
                r'":?(textures/models/armor/[a-z0-9_/]+\.png)"', text
            )
            custom_texture[class_name] = texture_match.group(1) if texture_match else None

    requirements: set[tuple[str, int]] = set()
    checked_custom: set[str] = set()
    unresolved_custom: set[str] = set()
    for src in _java_sources():
        text = read_text(src)
        for match in re.finditer(
            r"new\s+(\w+)\s*\(\s*MaterialTiers\.(\w+)\s*(?:,\s*(?:EquipmentSlot|ArmorItem\.Type)\.(\w+))?",
            text,
        ):
            class_name, field, slot = match.group(1), match.group(2), match.group(3)
            material = field_to_material.get(field)
            if material is None:
                # 同名常量是工具等级（ForgeTier/SimpleTier），不是护甲材质
                continue
            if class_name in custom_texture:
                custom = custom_texture[class_name]
                if custom is None:
                    unresolved_custom.add(class_name)
                else:
                    checked_custom.add(custom)
                continue
            if slot is None:
                slot = class_slot.get(class_name)
            if slot is None:
                continue
            layer = ARMOR_SLOT_LAYER.get(slot)
            if layer is None:
                continue
            requirements.add((material, layer))

    stats["armor_layer_refs"] = str(len(requirements))
    if unresolved_custom:
        stats["armor_custom_unresolved"] = ", ".join(sorted(unresolved_custom))
    for material, layer in sorted(requirements):
        rel = f"assets/{MODID}/textures/models/armor/{material}_layer_{layer}.png"
        if not any((root / rel).exists() for root in resource_roots()):
            err(cat, f"missing armor layer texture {rel}")
    for texture in sorted(checked_custom):
        rel = f"assets/{MODID}/{texture}"
        if not any((root / rel).exists() for root in resource_roots()):
            err(cat, f"missing overridden armor texture {rel}")


# ---------------------------------------------------------------------------
# O — Java 引用的 configured_feature
# ---------------------------------------------------------------------------
def cat_configured_features() -> None:
    cat = "O-cfg-feature"
    refs: dict[str, Path] = {}

    def record(name: str, src: Path) -> None:
        if name.startswith(f"{MODID}:"):
            name = name.split(":", 1)[1]
        if re.fullmatch(r"[a-z0-9_/]+", name):
            refs.setdefault(name, src)

    for src in _java_sources():
        text = read_text(src)
        # ResourceKey.create(Registries.CONFIGURED_FEATURE, new ResourceLocation(...))
        for match in re.finditer(
            r"(?:Registries\.CONFIGURED_FEATURE|Registry\.CONFIGURED_FEATURE_REGISTRY)\s*,\s*"
            r"(?:new\s+ResourceLocation|ResourceLocation\.fromNamespaceAndPath|ResourceLocation\.parse)\s*\(",
            text,
        ):
            close_paren = _paren_end(text, text.rfind("(", match.start(), match.end()))
            if close_paren < 0:
                continue
            for literal in _string_literals_in(text[match.end():close_paren]):
                record(literal, src)

        # 包装函数：static ResourceKey<ConfiguredFeature<...>> key(String) { ... }
        for match in re.finditer(
            r"static\s+ResourceKey<ConfiguredFeature[^;{]*?>>\s+(\w+)\s*\(", text
        ):
            wrapper = match.group(1)
            brace = text.find("{", match.end())
            if brace < 0:
                continue
            end = _brace_end(text, brace)
            if end < 0 or "CONFIGURED_FEATURE" not in text[brace:end]:
                continue
            for call in re.finditer(
                r"\b" + re.escape(wrapper) + r'\s*\(\s*"([a-z0-9_/]+)"\s*\)', text
            ):
                record(call.group(1), src)

    stats["configured_feature_java_refs"] = str(len(refs))
    for name, src in sorted(refs.items()):
        rel = f"data/{MODID}/worldgen/configured_feature/{name}.json"
        if not any((root / rel).exists() for root in resource_roots()):
            err(cat, f"missing configured feature {rel} (referenced by {src.relative_to(ROOT)})")


def main() -> int:
    print(f"=== The Aurorian full content validation ===")
    print(f"root: {ROOT}")
    langs = cat_lang()
    blocks, items = cat_blocks_items(langs)
    cat_entities(langs, items)
    cat_structures()
    cat_worldgen()
    cat_recipes(blocks, items)
    cat_advancements(langs, items, blocks)
    cat_mirror(langs)
    cat_audio()
    cat_registry_tags(blocks, items)
    cat_patchouli_guide()
    cat_java_refs()
    cat_armor_layers()
    cat_configured_features()
    cat_json_parse()

    print("\n-- stats --")
    for k, v in stats.items():
        print(f"  {k}: {v}")

    if warnings:
        print(f"\n-- warnings ({len(warnings)}) --")
        by: dict[str, list[str]] = defaultdict(list)
        for c, m in warnings:
            by[c].append(m)
        for c, ms in sorted(by.items()):
            print(f"[{c}]")
            for m in ms:
                print(f"  - {m}")

    if errors:
        print(f"\nFAILED — {len(errors)} error(s)")
        by = defaultdict(list)
        for c, m in errors:
            by[c].append(m)
        for c, ms in sorted(by.items()):
            print(f"[{c}] ({len(ms)})")
            for m in ms:
                print(f"  - {m}")
        return 1

    print(f"\nOK — full content validation passed ({len(warnings)} warning(s))")
    return 0


if __name__ == "__main__":
    sys.exit(main())
