#!/usr/bin/env python3
"""跨版本静态资源一致性校验 + 防漂移门禁（只读）。

用途
----
在 1.19.2 / 1.20.1 / 1.21.1 三个 Stonecutter 节点的 main resources 与 generated
resources 之间执行可重复的静态校验。所有允许的差异必须精确登记在
scripts/cross_version_allowlist.json（manifest）中；脚本本身不硬编码差异路径清单。

检查内容
--------
1. manifest 合法性（schema、字段、路径、hash、重复/冲突、空列表）；
2. 三版本 src/main/resources 逐路径 sha256 比较（结构目录先规范化再比较）；
3. 结构 NBT 目录/数量/文件名集合/相同数/允许差异集合与逐版本 sha256；
4. 已迁移 DataGen 类别在 main resources 中无残留（按路径分段精确匹配）；
5. generated resources 存在性、非空、最小数量阈值、JSON 可解析、lang key；
6. loot 表 JSON 禁止键（components）递归检查与必需文件存在性；
7. generated/.cache 新鲜度（header、条目格式、路径存在、SHA-1、全覆盖）。

本脚本只读：不写任何文件，不调用 Gradle/Java，仅使用 Python 3 标准库。
退出码：0 = PASS；1 = FAIL（校验不通过）；2 = CLI/manifest 配置错误。
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
import time
from collections import Counter, defaultdict
from pathlib import Path

EXIT_OK = 0
EXIT_FAIL = 1
EXIT_CONFIG = 2

HEX64_RE = re.compile(r"^[0-9a-f]{64}$")
CACHE_LINE_RE = re.compile(r"^([0-9a-f]{40}) (.+)$")
SAFE_VERSION_RE = re.compile(r"^[A-Za-z0-9][A-Za-z0-9._-]*$")
SAFE_SEGMENT_RE = re.compile(r"^[A-Za-z0-9._-]+$")
SAFE_CATEGORY_NAME_RE = re.compile(r"^[a-z0-9_]+$")

# 主资源分类输出顺序；这些分类由脚本的通用规则映射，不包含任何白名单路径。
MAIN_CATEGORY_ORDER = [
    "blockstates",
    "models",
    "textures",
    "particles",
    "sounds",
    "patchouli",
    "tinkering",
    "mirror_of_guidance",
    "curios",
    "enchantment",
    "atlases",
    "structures",
    "metadata",
    "lang",
    "other",
]

ASSET_KIND_TO_CATEGORY = {
    "blockstates": "blockstates",
    "models": "models",
    "textures": "textures",
    "particles": "particles",
    "sounds": "sounds",
    "sounds.json": "sounds",
    "patchouli_books": "patchouli",
    "tinkering": "tinkering",
    "atlases": "atlases",
    "lang": "lang",
}

DATA_KIND_TO_CATEGORY = {
    "curios": "curios",
    "enchantment": "enchantment",
    "mirror_of_guidance": "mirror_of_guidance",
    "patchouli_books": "patchouli",
    "tinkering": "tinkering",
    "structure": "structures",
    "structures": "structures",
}


class ConfigError(Exception):
    """manifest 或 CLI 配置错误（退出码 2）。"""

    def __init__(self, issues):
        if isinstance(issues, str):
            issues = [issues]
        self.issues = list(issues)
        super().__init__("; ".join(self.issues))


class Report:
    """收集错误/警告并立即输出，便于分区阅读。"""

    def __init__(self):
        self.errors = []
        self.warnings = []

    def error(self, section, message, category=None):
        self.errors.append({"section": section, "message": message, "category": category})
        print(f"  [FAIL] {message}")

    def warn(self, section, message, category=None):
        self.warnings.append({"section": section, "message": message, "category": category})
        print(f"  [WARN] {message}")


# ---------------------------------------------------------------------------
# 通用工具
# ---------------------------------------------------------------------------

def sha256_file(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def sha1_file(path: Path) -> str:
    return hashlib.sha1(path.read_bytes()).hexdigest()


def safe_rel_path(value):
    """严格校验 POSIX 相对路径：禁止绝对路径、反斜杠、通配符、空/./.. 段。"""
    if not isinstance(value, str) or not value:
        return False
    if value.startswith("/") or "\\" in value:
        return False
    if any(ch in value for ch in "*?[]{}"):
        return False
    if any(ord(ch) < 32 for ch in value):
        return False
    parts = value.split("/")
    if any(part == "" or part == "." or part == ".." for part in parts):
        return False
    return True


def fmt_versions(values, order):
    present = set(values)
    result = [v for v in order if v in present]
    return ", ".join(result) if result else "无"


def fmt_hashes(hdict, order):
    result = [f"{v}={hdict[v]}" for v in order if v in hdict]
    return ", ".join(result) if result else "无"


def clip_list(items, limit=10):
    items = list(items)
    if len(items) <= limit:
        return ", ".join(str(x) for x in items)
    return ", ".join(str(x) for x in items[:limit]) + f" ...（共 {len(items)} 项）"


def classify_resource(path: str) -> str:
    """把规范化后的 main resource 路径映射到统计类别（通用规则）。"""
    if path.startswith("META-INF/") or path in ("pack.mcmeta", "theaurorian.mixins.json"):
        return "metadata"
    parts = path.split("/")
    if len(parts) >= 3 and parts[0] == "assets":
        category = ASSET_KIND_TO_CATEGORY.get(parts[2])
        if category:
            return category
    if len(parts) >= 3 and parts[0] == "data":
        category = DATA_KIND_TO_CATEGORY.get(parts[2])
        if category:
            return category
    return "other"


def matches_category(rel: str, category: dict) -> bool:
    """按路径分段精确匹配生成资源类别：<kind>/<namespace>/<segment>/<file...>。"""
    parts = rel.split("/")
    if len(parts) < 4:
        return False
    if parts[0] != category["kind"]:
        return False
    return parts[2] in category["segments"]


def collect_forbidden_keys(obj, forbidden, prefix=""):
    """递归收集字典中的禁止键路径（用于 loot JSON）。"""
    hits = []
    if isinstance(obj, dict):
        for key, value in obj.items():
            current = f"{prefix}/{key}" if prefix else str(key)
            if key in forbidden:
                hits.append(current)
            hits.extend(collect_forbidden_keys(value, forbidden, current))
    elif isinstance(obj, list):
        for index, value in enumerate(obj):
            current = f"{prefix}/{index}" if prefix else str(index)
            hits.extend(collect_forbidden_keys(value, forbidden, current))
    return hits


# ---------------------------------------------------------------------------
# Manifest 加载与校验（所有配置错误均退出 2）
# ---------------------------------------------------------------------------

def _check_hash_map(entry, ctx, cfg, expected_versions):
    sha = entry.get("sha256")
    if not isinstance(sha, dict):
        cfg.append(f"{ctx}.sha256 必须为对象")
        return
    if set(sha.keys()) != set(expected_versions):
        cfg.append(
            f"{ctx}.sha256 的版本键必须为 {sorted(expected_versions)}，实际为 {sorted(sha.keys())}"
        )
    for ver, digest in sha.items():
        if not isinstance(digest, str) or not HEX64_RE.match(digest):
            cfg.append(f"{ctx}.sha256[{ver!r}] 不是合法的小写 64 位 sha256: {digest!r}")


def _check_reason(entry, ctx, cfg):
    reason = entry.get("reason")
    if not isinstance(reason, str) or not reason.strip():
        cfg.append(f"{ctx}.reason 必须为非空字符串")


def _check_entry_versions(entry, ctx, cfg, version_set):
    ev = entry.get("versions")
    if not isinstance(ev, list) or not ev:
        cfg.append(f"{ctx}.versions 必须为非空列表")
        return None
    if any(not isinstance(x, str) for x in ev):
        cfg.append(f"{ctx}.versions 中的元素必须为字符串")
        return None
    if len(set(ev)) != len(ev):
        cfg.append(f"{ctx}.versions 存在重复版本: {ev!r}")
        return None
    unknown = [x for x in ev if x not in version_set]
    if unknown:
        cfg.append(f"{ctx}.versions 包含未知版本: {unknown}")
        return None
    return list(ev)


def load_and_validate_manifest(manifest_path: Path) -> dict:
    try:
        text = manifest_path.read_text(encoding="utf-8")
    except OSError as exc:
        raise ConfigError(f"无法读取 manifest {manifest_path}: {exc}")
    try:
        data = json.loads(text)
    except ValueError as exc:
        raise ConfigError(f"manifest JSON 解析失败 {manifest_path}: {exc}")

    cfg = []

    def add(message):
        cfg.append(message)

    if not isinstance(data, dict):
        raise ConfigError("manifest 顶层必须为 JSON 对象")

    if data.get("schema_version") != 1:
        add(f"schema_version 必须为整数 1，实际为 {data.get('schema_version')!r}")
    description = data.get("description")
    if not isinstance(description, str) or not description.strip():
        add("description 必须为非空字符串")

    # ---- versions ----
    versions = data.get("versions")
    if not isinstance(versions, list) or len(versions) < 2:
        raise ConfigError("versions 必须为至少包含 2 个版本的列表")
    for ver in versions:
        if not isinstance(ver, str) or not SAFE_VERSION_RE.match(ver):
            raise ConfigError(f"versions 中存在非法版本名: {ver!r}")
    if len(set(versions)) != len(versions):
        raise ConfigError(f"versions 中存在重复版本: {versions!r}")
    version_list = list(versions)
    version_set = set(version_list)

    # ---- structure ----
    structure = data.get("structure")
    structure_entry_versions = []
    expected_count = expected_identical = None
    canonical_dir = None
    structure_dir_by_version = {}
    structure_entries = []
    known_structure_dirs = []
    if not isinstance(structure, dict):
        add("structure 必须为对象")
    else:
        dir_by_version = structure.get("dir_by_version")
        if not isinstance(dir_by_version, dict):
            add("structure.dir_by_version 必须为对象")
        else:
            if set(dir_by_version.keys()) != version_set:
                add(
                    "structure.dir_by_version 的键必须与 versions 完全一致，实际为 "
                    f"{sorted(dir_by_version.keys())}"
                )
            for ver, d in dir_by_version.items():
                if not isinstance(d, str) or not safe_rel_path(d):
                    add(f"structure.dir_by_version[{ver!r}] 不是合法相对目录: {d!r}")
                else:
                    structure_dir_by_version[ver] = d
        canonical_dir = structure.get("canonical_dir")
        if not isinstance(canonical_dir, str) or not safe_rel_path(canonical_dir):
            add(f"structure.canonical_dir 不是合法相对目录: {canonical_dir!r}")
            canonical_dir = None
        expected_count = structure.get("expected_count")
        if isinstance(expected_count, bool) or not isinstance(expected_count, int) or expected_count < 1:
            add(f"structure.expected_count 必须为正整数，实际为 {expected_count!r}")
        expected_identical = structure.get("expected_identical_count")
        if isinstance(expected_identical, bool) or not isinstance(expected_identical, int) or expected_identical < 0:
            add(f"structure.expected_identical_count 必须为非负整数，实际为 {expected_identical!r}")
        if (
            isinstance(expected_count, int)
            and not isinstance(expected_count, bool)
            and isinstance(expected_identical, int)
            and not isinstance(expected_identical, bool)
            and expected_identical > expected_count
        ):
            add("structure.expected_identical_count 不能大于 expected_count")
        common_reason = structure.get("common_reason")
        if not isinstance(common_reason, str) or not common_reason.strip():
            add("structure.common_reason 必须为非空字符串")
        raw_entries = structure.get("allowed_differences")
        if not isinstance(raw_entries, list) or not raw_entries:
            add("structure.allowed_differences 必须为非空列表")
            raw_entries = []
        structure_seen = set()
        structure_canonical_seen = set()
        for idx, entry in enumerate(raw_entries):
            ctx = f"structure.allowed_differences[{idx}]"
            if not isinstance(entry, dict):
                add(f"{ctx} 必须为对象")
                continue
            path = entry.get("path")
            if not isinstance(path, str) or not safe_rel_path(path):
                add(f"{ctx}.path 不是合法相对路径: {path!r}")
                continue
            if path in structure_seen:
                add(f"structure.allowed_differences 路径重复: {path}")
            structure_seen.add(path)
            _check_reason(entry, ctx, cfg)
            ev = _check_entry_versions(entry, ctx, cfg, version_set)
            if ev is not None and set(ev) != version_set:
                add(f"{ctx}.versions 必须覆盖全部版本 {version_list}（结构差异按三版登记）")
            _check_hash_map(entry, ctx, cfg, version_list)
            canonical_path = f"{canonical_dir}/{path}" if canonical_dir else None
            if canonical_path:
                if canonical_path in structure_canonical_seen:
                    add(f"structure.allowed_differences 规范化路径重复: {canonical_path}")
                structure_canonical_seen.add(canonical_path)
            structure_entries.append(entry)
        if (
            isinstance(expected_count, int)
            and not isinstance(expected_count, bool)
            and isinstance(expected_identical, int)
            and not isinstance(expected_identical, bool)
            and expected_identical <= expected_count
            and len(raw_entries) != expected_count - expected_identical
        ):
            add(
                f"structure.allowed_differences 条目数 {len(raw_entries)} 与 "
                f"expected_count - expected_identical_count = {expected_count - expected_identical} 不一致"
            )
        known = set(v for v in structure_dir_by_version.values())
        if canonical_dir:
            known.add(canonical_dir)
        known_structure_dirs = sorted(known)

    # ---- allowed_content_differences ----
    content_entries = []
    raw_content = data.get("allowed_content_differences")
    if not isinstance(raw_content, list) or not raw_content:
        add("allowed_content_differences 必须为非空列表")
        raw_content = []
    content_seen = set()
    for idx, entry in enumerate(raw_content):
        ctx = f"allowed_content_differences[{idx}]"
        if not isinstance(entry, dict):
            add(f"{ctx} 必须为对象")
            continue
        path = entry.get("path")
        if not isinstance(path, str) or not safe_rel_path(path):
            add(f"{ctx}.path 不是合法相对路径: {path!r}")
            continue
        if path in content_seen:
            add(f"allowed_content_differences 路径重复: {path}")
        content_seen.add(path)
        _check_reason(entry, ctx, cfg)
        ev = _check_entry_versions(entry, ctx, cfg, version_set)
        if ev is not None and set(ev) != version_set:
            add(f"{ctx}.versions 必须覆盖全部版本 {version_list}（内容差异要求三版都存在）")
        _check_hash_map(entry, ctx, cfg, version_list)
        content_entries.append(entry)

    # ---- allowed_version_specific ----
    specific_entries = []
    raw_specific = data.get("allowed_version_specific")
    if not isinstance(raw_specific, list) or not raw_specific:
        add("allowed_version_specific 必须为非空列表")
        raw_specific = []
    specific_seen = set()
    for idx, entry in enumerate(raw_specific):
        ctx = f"allowed_version_specific[{idx}]"
        if not isinstance(entry, dict):
            add(f"{ctx} 必须为对象")
            continue
        path = entry.get("path")
        if not isinstance(path, str) or not safe_rel_path(path):
            add(f"{ctx}.path 不是合法相对路径: {path!r}")
            continue
        if path in specific_seen:
            add(f"allowed_version_specific 路径重复: {path}")
        if path in content_seen:
            add(f"allowed_version_specific 与 allowed_content_differences 路径冲突: {path}")
        specific_seen.add(path)
        _check_reason(entry, ctx, cfg)
        ev = _check_entry_versions(entry, ctx, cfg, version_set)
        if ev is not None:
            if set(ev) == version_set:
                add(f"{ctx}.versions 不能覆盖全部版本（版本特有应为全部版本的真正子集）: {path}")
            if not set(ev) <= version_set:
                add(f"{ctx}.versions 包含未知版本: {path}")
            _check_hash_map(entry, ctx, cfg, ev)
        specific_entries.append(entry)

    # 严格路径冲突：结构规范化路径 vs 内容差异/版本特有
    if canonical_dir:
        for entry in structure_entries:
            cpath = f"{canonical_dir}/{entry.get('path', '')}"
            if cpath in content_seen:
                add(f"结构差异与内容差异路径冲突: {cpath}")
            if cpath in specific_seen:
                add(f"结构差异与版本特有路径冲突: {cpath}")

    # ---- migrated_categories ----
    migrated = data.get("migrated_categories")
    data_segments = []
    asset_segments = []
    if not isinstance(migrated, dict):
        add("migrated_categories 必须为对象")
    else:
        for key, target in (("data_segments", data_segments), ("asset_segments", asset_segments)):
            segs = migrated.get(key)
            if not isinstance(segs, list) or not segs:
                add(f"migrated_categories.{key} 必须为非空列表")
                continue
            seen_seg = set()
            for seg in segs:
                if not isinstance(seg, str) or not SAFE_SEGMENT_RE.match(seg):
                    add(f"migrated_categories.{key} 含非法目录段: {seg!r}")
                    continue
                if seg in seen_seg:
                    add(f"migrated_categories.{key} 目录段重复: {seg}")
                seen_seg.add(seg)
                target.append(seg)

    # ---- generated ----
    generated = data.get("generated")
    gen_min_total = {}
    gen_json_exts = []
    categories = []
    category_map = {}
    lang_cfg = {}
    loot_cfg = {}
    cache_cfg = {}
    if not isinstance(generated, dict):
        add("generated 必须为对象")
    else:
        min_total = generated.get("min_total_non_cache_files")
        if not isinstance(min_total, dict):
            add("generated.min_total_non_cache_files 必须为对象")
        else:
            if set(min_total.keys()) != version_set:
                add("generated.min_total_non_cache_files 的键必须与 versions 完全一致")
            for ver, value in min_total.items():
                if isinstance(value, bool) or not isinstance(value, int) or value < 0:
                    add(f"generated.min_total_non_cache_files[{ver!r}] 必须为非负整数: {value!r}")
                else:
                    gen_min_total[ver] = value

        json_exts = generated.get("json_parse_extensions")
        if not isinstance(json_exts, list) or not json_exts:
            add("generated.json_parse_extensions 必须为非空列表")
        else:
            for ext in json_exts:
                if not isinstance(ext, str) or not ext.startswith("."):
                    add(f"generated.json_parse_extensions 含非法扩展名: {ext!r}")
                else:
                    gen_json_exts.append(ext)

        raw_categories = generated.get("categories")
        if not isinstance(raw_categories, list) or not raw_categories:
            add("generated.categories 必须为非空列表")
            raw_categories = []
        kind_segments = defaultdict(set)
        for idx, cat in enumerate(raw_categories):
            ctx = f"generated.categories[{idx}]"
            if not isinstance(cat, dict):
                add(f"{ctx} 必须为对象")
                continue
            name = cat.get("name")
            if not isinstance(name, str) or not SAFE_CATEGORY_NAME_RE.match(name):
                add(f"{ctx}.name 必须为小写标识符: {name!r}")
                continue
            if name in category_map:
                add(f"generated.categories 名称重复: {name}")
            kind = cat.get("kind")
            if kind not in ("data", "assets"):
                add(f"{ctx}.kind 必须为 data 或 assets: {kind!r}")
                continue
            segments = cat.get("segments")
            if not isinstance(segments, list) or not segments:
                add(f"{ctx}.segments 必须为非空列表")
                continue
            clean_segments = []
            for seg in segments:
                if not isinstance(seg, str) or not SAFE_SEGMENT_RE.match(seg):
                    add(f"{ctx}.segments 含非法目录段: {seg!r}")
                    continue
                if seg in clean_segments:
                    add(f"{ctx}.segments 目录段重复: {seg}")
                if seg in kind_segments[kind]:
                    add(f"generated.categories 中 kind={kind} 的目录段跨类别冲突: {seg}")
                clean_segments.append(seg)
                kind_segments[kind].add(seg)
            min_by_version = cat.get("min_by_version")
            if not isinstance(min_by_version, dict):
                add(f"{ctx}.min_by_version 必须为对象")
                min_by_version_clean = {}
            else:
                if set(min_by_version.keys()) != version_set:
                    add(f"{ctx}.min_by_version 的键必须与 versions 完全一致")
                min_by_version_clean = {}
                for ver, value in min_by_version.items():
                    if isinstance(value, bool) or not isinstance(value, int) or value < 0:
                        add(f"{ctx}.min_by_version[{ver!r}] 必须为非负整数: {value!r}")
                    else:
                        min_by_version_clean[ver] = value
            normalized_cat = {
                "name": name,
                "kind": kind,
                "segments": clean_segments,
                "min_by_version": min_by_version_clean,
            }
            category_map[name] = normalized_cat
            categories.append(normalized_cat)

        # lang 配置
        raw_lang = generated.get("lang")
        if not isinstance(raw_lang, dict):
            add("generated.lang 必须为对象")
        else:
            lang_dir = raw_lang.get("dir")
            if not isinstance(lang_dir, str) or not safe_rel_path(lang_dir):
                add(f"generated.lang.dir 不是合法相对目录: {lang_dir!r}")
                lang_dir = None
            req_files = raw_lang.get("required_files")
            clean_req = []
            if not isinstance(req_files, list) or not req_files:
                add("generated.lang.required_files 必须为非空列表")
            else:
                for fname in req_files:
                    if not isinstance(fname, str) or not safe_rel_path(fname) or "/" in fname:
                        add(f"generated.lang.required_files 含非法文件名: {fname!r}")
                        continue
                    if fname in clean_req:
                        add(f"generated.lang.required_files 文件名重复: {fname}")
                    clean_req.append(fname)
            min_keys = raw_lang.get("min_keys")
            clean_min_keys = {}
            if not isinstance(min_keys, dict):
                add("generated.lang.min_keys 必须为对象")
            else:
                for fname, value in min_keys.items():
                    if fname not in clean_req:
                        add(f"generated.lang.min_keys 引用了未列入 required_files 的文件: {fname!r}")
                    if isinstance(value, bool) or not isinstance(value, int) or value < 0:
                        add(f"generated.lang.min_keys[{fname!r}] 必须为非负整数: {value!r}")
                    else:
                        clean_min_keys[fname] = value
            if not clean_min_keys:
                add("generated.lang.min_keys 必须为非空对象（至少为 en_us.json 配置最小 key 数）")
            lang_cfg = {
                "dir": lang_dir,
                "required_files": clean_req,
                "min_keys": clean_min_keys,
            }

        # loot 配置
        raw_loot = generated.get("loot")
        if not isinstance(raw_loot, dict):
            add("generated.loot 必须为对象")
        else:
            loot_cat_name = raw_loot.get("category")
            if not isinstance(loot_cat_name, str) or loot_cat_name not in category_map:
                add(f"generated.loot.category 未引用合法类别: {loot_cat_name!r}")
                loot_category = None
            else:
                loot_category = category_map[loot_cat_name]
                if loot_category["kind"] != "data":
                    add(f"generated.loot.category 必须引用 data 类别: {loot_cat_name!r}")
            forbidden = raw_loot.get("forbidden_keys")
            clean_forbidden = []
            if not isinstance(forbidden, list) or not forbidden:
                add("generated.loot.forbidden_keys 必须为非空列表")
            else:
                for key in forbidden:
                    if not isinstance(key, str) or not key:
                        add(f"generated.loot.forbidden_keys 含非法键: {key!r}")
                    elif key in clean_forbidden:
                        add(f"generated.loot.forbidden_keys 键重复: {key}")
                    else:
                        clean_forbidden.append(key)
            raw_req = raw_loot.get("required_files")
            clean_req_loot = {}
            if not isinstance(raw_req, dict):
                add("generated.loot.required_files 必须为对象")
            else:
                if set(raw_req.keys()) != version_set:
                    add("generated.loot.required_files 的键必须与 versions 完全一致")
                for ver, rels in raw_req.items():
                    if not isinstance(rels, list) or not rels:
                        add(f"generated.loot.required_files[{ver!r}] 必须为非空列表")
                        continue
                    clean_rels = []
                    for rel in rels:
                        if not isinstance(rel, str) or not safe_rel_path(rel):
                            add(f"generated.loot.required_files[{ver!r}] 含非法相对路径: {rel!r}")
                            continue
                        if rel in clean_rels:
                            add(f"generated.loot.required_files[{ver!r}] 路径重复: {rel}")
                        if loot_category is not None and not matches_category(rel, loot_category):
                            add(
                                f"generated.loot.required_files[{ver!r}] 路径不属于 loot 类别 "
                                f"{loot_category['segments']}: {rel}"
                            )
                        clean_rels.append(rel)
                    clean_req_loot[ver] = clean_rels
            loot_cfg = {
                "category": loot_cat_name if loot_category is not None else None,
                "forbidden_keys": clean_forbidden,
                "required_files": clean_req_loot,
            }

        # cache 配置
        raw_cache = generated.get("cache")
        if not isinstance(raw_cache, dict):
            add("generated.cache 必须为对象")
        else:
            cache_dir = raw_cache.get("dir")
            if not isinstance(cache_dir, str) or not safe_rel_path(cache_dir):
                add(f"generated.cache.dir 不是合法相对目录: {cache_dir!r}")
                cache_dir = None
            header_prefix = raw_cache.get("header_prefix")
            if not isinstance(header_prefix, str) or not header_prefix:
                add(f"generated.cache.header_prefix 必须为非空字符串: {header_prefix!r}")
                header_prefix = None
            min_files = raw_cache.get("min_files_by_version")
            clean_min_files = {}
            if not isinstance(min_files, dict):
                add("generated.cache.min_files_by_version 必须为对象")
            else:
                if set(min_files.keys()) != version_set:
                    add("generated.cache.min_files_by_version 的键必须与 versions 完全一致")
                for ver, value in min_files.items():
                    if isinstance(value, bool) or not isinstance(value, int) or value < 0:
                        add(f"generated.cache.min_files_by_version[{ver!r}] 必须为非负整数: {value!r}")
                    else:
                        clean_min_files[ver] = value
            require_coverage = raw_cache.get("require_coverage", True)
            if not isinstance(require_coverage, bool):
                add(f"generated.cache.require_coverage 必须为布尔值: {require_coverage!r}")
                require_coverage = True
            cache_cfg = {
                "dir": cache_dir,
                "header_prefix": header_prefix,
                "min_files_by_version": clean_min_files,
                "require_coverage": require_coverage,
            }

    if cfg:
        raise ConfigError(cfg)

    return {
        "raw": data,
        "versions": version_list,
        "content_entries": content_entries,
        "specific_entries": specific_entries,
        "structure": {
            "dir_by_version": structure_dir_by_version,
            "canonical_dir": canonical_dir,
            "expected_count": expected_count,
            "expected_identical_count": expected_identical,
            "common_reason": structure["common_reason"],
            "entries": structure_entries,
            "known_dirs": known_structure_dirs,
        },
        "migrated": {
            "data_segments": data_segments,
            "asset_segments": asset_segments,
        },
        "generated": {
            "min_total": gen_min_total,
            "json_exts": tuple(gen_json_exts),
            "categories": categories,
            "category_map": category_map,
            "lang": lang_cfg,
            "loot": loot_cfg,
            "cache": cache_cfg,
        },
    }


# ---------------------------------------------------------------------------
# 主资源扫描与规范化
# ---------------------------------------------------------------------------

def scan_main_resources(root: Path, versions, manifest: dict):
    """返回 (raw_maps, norm_maps)。结构目录按 manifest 规范化到 canonical_dir。"""
    st = manifest["structure"]
    dir_by_version = st["dir_by_version"]
    canonical_dir = st["canonical_dir"]
    raw_maps = {}
    norm_maps = {}
    for ver in versions:
        base = root / "versions" / ver / "src" / "main" / "resources"
        raw = {}
        for p in sorted(base.rglob("*")):
            if p.is_file():
                rel = p.relative_to(base).as_posix()
                raw[rel] = sha256_file(p)
        raw_maps[ver] = raw
        expected_struct_dir = dir_by_version[ver]
        prefix = expected_struct_dir + "/"
        norm = {}
        for rel, digest in raw.items():
            nrel = rel
            if rel.startswith(prefix):
                nrel = canonical_dir + rel[len(expected_struct_dir):]
            norm[nrel] = digest
        norm_maps[ver] = norm
    return raw_maps, norm_maps


def print_main_stats_table(report, versions, raw_maps, norm_maps, cat_counts, cat_same,
                           cat_whitelist, cat_specific, raw_counts):
    print("  【主资源分类统计】")
    header = f"  {'类别':<20}" + "".join(f"{v:>9}" for v in versions)
    header += f"{'一致':>10}{'白名单差异':>12}{'版本特有':>10}{'错误':>8}"
    print(header)
    print("  " + "-" * (len(header) - 2))

    category_error_counts = Counter()
    for issue in report.errors:
        if issue.get("category"):
            category_error_counts[issue["category"]] += 1

    for cat in MAIN_CATEGORY_ORDER:
        counts = [cat_counts[cat][v] for v in versions]
        print(
            f"  {cat:<20}"
            + "".join(f"{c:>9}" for c in counts)
            + f"{cat_same[cat]:>10}{cat_whitelist[cat]:>12}{cat_specific[cat]:>10}"
            + f"{category_error_counts.get(cat, 0):>8}"
        )
    totals = [sum(cat_counts[cat][v] for cat in MAIN_CATEGORY_ORDER) for v in versions]
    print(
        f"  {'合计':<20}"
        + "".join(f"{c:>9}" for c in totals)
        + f"{sum(cat_same.values()):>10}{sum(cat_whitelist.values()):>12}"
        + f"{sum(cat_specific.values()):>10}{sum(category_error_counts.values()):>8}"
    )
    print(
        "  原始主资源文件数: "
        + ", ".join(f"{v}={raw_counts[v]}" for v in versions)
    )


def run_main_comparison(report, versions, manifest, raw_maps, norm_maps):
    content_entries = manifest["content_entries"]
    specific_entries = manifest["specific_entries"]
    struct_entries = manifest["structure"]["entries"]
    canonical_dir = manifest["structure"]["canonical_dir"]

    effective_content = {}
    for entry in content_entries:
        effective_content[entry["path"]] = {"entry": entry, "structure": False}
    for entry in struct_entries:
        effective_content[f"{canonical_dir}/{entry['path']}"] = {"entry": entry, "structure": True}
    specific_map = {entry["path"]: entry for entry in specific_entries}

    # 1) 内容差异条目存在性 / 过期检查
    for entry in content_entries:
        path = entry["path"]
        cat = classify_resource(path)
        expected = set(entry["versions"])
        actual = {v for v in versions if path in norm_maps[v]}
        if actual != expected:
            report.error(
                "主资源",
                f"内容差异条目实际存在版本 [{fmt_versions(actual, versions)}] 与 manifest versions "
                f"[{fmt_versions(expected, versions)}] 不符: {path}",
                cat,
            )
        elif len({norm_maps[v][path] for v in versions}) == 1:
            report.warn(
                "主资源",
                f"allowlist 过期：内容差异条目已变为三版一致: {path}",
                cat,
            )

    # 2) 结构差异条目过期检查（结构差集的严格校验在结构小节执行）
    for entry in struct_entries:
        cpath = f"{canonical_dir}/{entry['path']}"
        if all(cpath in norm_maps[v] for v in versions) and len({norm_maps[v][cpath] for v in versions}) == 1:
            report.warn(
                "主资源",
                f"allowlist 过期：结构差异条目已变为三版一致: {entry['path']}",
                "structures",
            )

    # 3) 版本特有 allowlist 条目校验
    specific_valid = set()
    specific_issue = set()
    for entry in specific_entries:
        path = entry["path"]
        cat = classify_resource(path)
        expected = set(entry["versions"])
        actual = {v for v in versions if path in norm_maps[v]}
        ok = True
        if actual != expected:
            pieces = []
            missing = expected - actual
            extra = actual - expected
            if missing:
                pieces.append(f"缺失版本 [{fmt_versions(missing, versions)}]")
            if extra:
                pieces.append(f"多余版本 [{fmt_versions(extra, versions)}]")
            report.error(
                "主资源",
                f"版本特有 allowlist 条目版本集合不符: {path}（{'；'.join(pieces)}；"
                f"manifest=[{fmt_versions(expected, versions)}]，实际=[{fmt_versions(actual, versions)}]）",
                cat,
            )
            ok = False
        else:
            mismatches = []
            for v in versions:
                if v in expected:
                    actual_hash = norm_maps[v][path]
                    expected_hash = entry["sha256"][v]
                    if actual_hash != expected_hash:
                        mismatches.append(f"{v}: 实际={actual_hash} 期望={expected_hash}")
            if mismatches:
                report.error(
                    "主资源",
                    f"版本特有 allowlist 条目 sha256 不符: {path}（{'; '.join(mismatches)}）",
                    cat,
                )
                ok = False
        if ok:
            specific_valid.add(path)
        else:
            specific_issue.add(path)

    # 4) 逐路径通用比较
    union_paths = sorted(set().union(*[set(m.keys()) for m in norm_maps.values()]))
    cat_counts = defaultdict(lambda: {v: 0 for v in versions})
    cat_same = Counter()
    cat_whitelist = Counter()
    cat_specific = Counter()
    common_total = same_total = whitelist_total = specific_total = 0

    for path in union_paths:
        present = [v for v in versions if path in norm_maps[v]]
        cat = classify_resource(path)
        for v in present:
            cat_counts[cat][v] += 1

        if len(present) == len(versions):
            common_total += 1
            hashes = {v: norm_maps[v][path] for v in versions}
            if len(set(hashes.values())) == 1:
                same_total += 1
                cat_same[cat] += 1
                continue
            info = effective_content.get(path)
            if info is None:
                if path in specific_issue:
                    # 已由版本特有 allowlist 校验报错，避免重复
                    continue
                report.error(
                    "主资源",
                    f"未登记的三版内容差异: {path}（版本哈希: {fmt_hashes(hashes, versions)}）",
                    cat,
                )
                continue
            entry = info["entry"]
            mismatches = []
            for v in versions:
                expected_hash = entry["sha256"].get(v)
                if expected_hash != hashes[v]:
                    mismatches.append(f"{v}: 实际={hashes[v]} 期望={expected_hash}")
            if mismatches:
                report.error(
                    "主资源",
                    f"白名单内容差异 sha256 不符: {path}（实际哈希: {fmt_hashes(hashes, versions)}；"
                    f"不符: {'; '.join(mismatches)}）",
                    cat,
                )
            else:
                whitelist_total += 1
                cat_whitelist[cat] += 1
        elif 0 < len(present) < len(versions):
            if path in specific_valid:
                specific_total += 1
                cat_specific[cat] += 1
            elif path in specific_issue:
                # 版本特有 allowlist 条目校验已报错
                continue
            elif path not in specific_map:
                partial_hashes = {v: norm_maps[v][path] for v in present}
                report.error(
                    "主资源",
                    f"未授权的版本特有路径: {path}（存在版本: [{fmt_versions(present, versions)}]；"
                    f"哈希: {fmt_hashes(partial_hashes, versions)}）",
                    cat,
                )

    raw_counts = {v: len(raw_maps[v]) for v in versions}
    print(
        "  规范化后汇总: "
        f"union={len(union_paths)}, 三版都有={common_total}, 公共逐字节一致={same_total}, "
        f"白名单内容差异={whitelist_total}, 版本特有={specific_total}"
    )
    print(
        f"  白名单构成: 非结构内容差异条目={len(content_entries)}，"
        f"结构 NBT remap 差异条目={len(struct_entries)}"
    )
    print_main_stats_table(
        report, versions, raw_maps, norm_maps, cat_counts, cat_same,
        cat_whitelist, cat_specific, raw_counts,
    )


# ---------------------------------------------------------------------------
# 结构 NBT 校验
# ---------------------------------------------------------------------------

def run_structure_checks(report, root: Path, versions, manifest):
    st = manifest["structure"]
    dir_by_version = st["dir_by_version"]
    canonical_dir = st["canonical_dir"]
    expected_count = st["expected_count"]
    expected_identical = st["expected_identical_count"]
    common_reason = st["common_reason"]
    entries = st["entries"]
    known_dirs = st["known_dirs"]

    print(f"  结构规范化目录: {canonical_dir}")
    print(f"  共同原因: {common_reason}")
    print(f"  允许差异条目: {len(entries)} 项")

    struct_files = {}
    for ver in versions:
        base = root / "versions" / ver / "src" / "main" / "resources"
        expected_rel = dir_by_version[ver]
        expected_dir = base / expected_rel

        # 检查是否意外同时存在另一个已知结构目录
        for other_rel in known_dirs:
            if other_rel == expected_rel:
                continue
            other_dir = base / other_rel
            if other_dir.exists():
                other_files = [p for p in other_dir.rglob("*") if p.is_file()]
                if other_files:
                    rels = [p.relative_to(other_dir).as_posix() for p in sorted(other_files)]
                    report.error(
                        "结构",
                        f"{ver} 同时在结构目录 {expected_rel} 与 {other_rel} 中存在文件"
                        f"（{len(rels)} 个，例如: {clip_list(rels, 5)}）",
                        "structures",
                    )
                else:
                    report.warn(
                        "结构",
                        f"{ver} 存在意外的空结构目录: {other_rel}",
                        "structures",
                    )

        if not expected_dir.is_dir():
            report.error("结构", f"{ver} 结构目录不存在: {expected_rel}", "structures")
            struct_files[ver] = {}
            continue

        files = {}
        for p in sorted(expected_dir.rglob("*")):
            if p.is_file():
                files[p.relative_to(expected_dir).as_posix()] = sha256_file(p)
        struct_files[ver] = files

    # 数量校验
    for ver in versions:
        count = len(struct_files[ver])
        if count != expected_count:
            report.error(
                "结构",
                f"{ver} 结构文件数 {count} != 期望 {expected_count}（目录 {dir_by_version[ver]}）",
                "structures",
            )

    # 文件名集合三版一致
    all_names = set().union(*[set(files.keys()) for files in struct_files.values()])
    for ver in versions:
        missing = all_names - set(struct_files[ver].keys())
        if missing:
            report.error(
                "结构",
                f"{ver} 缺少结构文件（相对其他版本）: {clip_list(sorted(missing))}",
                "structures",
            )

    # 三版都有的文件名
    common_names = set.intersection(*[set(files.keys()) for files in struct_files.values()])
    identical_names = []
    diff_names = []
    for name in sorted(common_names):
        hashes = {v: struct_files[v][name] for v in versions}
        if len(set(hashes.values())) == 1:
            identical_names.append(name)
        else:
            diff_names.append(name)
    actual_diff_set = set(diff_names)

    if len(identical_names) != expected_identical:
        report.error(
            "结构",
            f"三版逐字节相同的结构文件数 {len(identical_names)} != 期望 {expected_identical}",
            "structures",
        )

    allowed_names = {entry["path"] for entry in entries}
    unexpected = sorted(actual_diff_set - allowed_names)
    missing_diff = sorted(allowed_names - actual_diff_set)
    for name in unexpected:
        hashes = {v: struct_files[v][name] for v in versions if name in struct_files[v]}
        report.error(
            "结构",
            f"未登记的结构 NBT 差异: {name}（版本哈希: {fmt_hashes(hashes, versions)}）",
            "structures",
        )
    for name in missing_diff:
        present_versions = [v for v in versions if name in struct_files[v]]
        if len(present_versions) != len(versions):
            detail = f"仅在部分版本存在: [{fmt_versions(present_versions, versions)}]"
        else:
            hashes = {v: struct_files[v][name] for v in versions}
            if len(set(hashes.values())) == 1:
                detail = "已变为三版一致（allowlist 过期）"
            else:
                detail = "未出现在实际差异集合"
        report.error(
            "结构",
            f"结构允许差异条目与实际差异集合不符: {name}（{detail}）",
            "structures",
        )

    # 允许差异逐路径、逐版本 sha256 校验
    for entry in entries:
        name = entry["path"]
        for ver in versions:
            if name not in struct_files[ver]:
                continue
            actual_hash = struct_files[ver][name]
            expected_hash = entry["sha256"][ver]
            if actual_hash != expected_hash:
                report.error(
                    "结构",
                    f"结构允许差异 sha256 不符: {name} [{ver}] 实际={actual_hash} 期望={expected_hash}",
                    "structures",
                )

    # 摘要输出
    dir_summary = ", ".join(
        f"{ver}={dir_by_version[ver]}({len(struct_files[ver])})" for ver in versions
    )
    groups = Counter(name.split("/")[0] if "/" in name else "." for name in diff_names)
    group_summary = ", ".join(f"{k}={groups[k]}" for k in sorted(groups)) if groups else "无"
    print(f"  版本/目录/数量: {dir_summary}")
    print(
        f"  三版相同文件数: {len(identical_names)}（期望 {expected_identical}）；"
        f"实际差异文件数: {len(diff_names)}；允许差异条目: {len(entries)}"
    )
    print(f"  差异路径摘要（按一级子目录）: {group_summary}")
    print(f"  差异路径清单: {clip_list(sorted(diff_names), 40)}")


# ---------------------------------------------------------------------------
# 已迁移 DataGen 类别残留检查
# ---------------------------------------------------------------------------

def run_migrated_checks(report, root: Path, versions, manifest):
    data_segments = set(manifest["migrated"]["data_segments"])
    asset_segments = set(manifest["migrated"]["asset_segments"])
    print(
        "  扫描范围: versions/<ver>/src/main/resources（只扫描文件；不扫描根 src/main/resources）"
    )
    print(
        "  匹配规则: data/<namespace>/<segment>/... 且 segment∈"
        f"{sorted(data_segments)}；assets/<namespace>/<segment>/... 且 segment∈{sorted(asset_segments)}"
    )
    for ver in versions:
        base = root / "versions" / ver / "src" / "main" / "resources"
        if not base.is_dir():
            print(f"  {ver}: 主资源目录缺失，跳过残留扫描")
            continue
        hits = []
        for p in sorted(base.rglob("*")):
            if not p.is_file():
                continue
            parts = p.relative_to(base).parts
            if len(parts) < 4:
                continue
            rel = "/".join(parts)
            if parts[0] == "data" and parts[2] in data_segments:
                hits.append(rel)
            elif parts[0] == "assets" and parts[2] in asset_segments:
                hits.append(rel)
        print(f"  {ver}: 残留文件 {len(hits)} 个")
        for rel in hits:
            report.error("残留", f"main resources 残留已迁移 DataGen 类别文件（{ver}）: {rel}", None)


# ---------------------------------------------------------------------------
# 生成资源检查
# ---------------------------------------------------------------------------

def build_generated_inventory(root: Path, ver: str, cache_dir_rel: str, json_exts):
    gen = root / "versions" / ver / "src" / "generated" / "resources"
    if not gen.is_dir():
        return None
    cache_prefix = cache_dir_rel.rstrip("/") + "/"
    noncache = []
    cache_files = []
    for p in sorted(gen.rglob("*")):
        if not p.is_file():
            continue
        rel = p.relative_to(gen).as_posix()
        if rel == cache_dir_rel or rel.startswith(cache_prefix):
            cache_files.append((rel, p))
        else:
            noncache.append((rel, p, p.stat().st_size))
    parsed = {}
    parse_failures = []
    for rel, p, size in noncache:
        if size == 0:
            continue
        if any(rel.endswith(ext) for ext in json_exts):
            try:
                parsed[rel] = json.loads(p.read_text(encoding="utf-8"))
            except Exception as exc:  # noqa: BLE001 - 报告所有解析异常
                parsed[rel] = None
                parse_failures.append((rel, str(exc)))
    return {
        "root": gen,
        "noncache": noncache,
        "cache_files": cache_files,
        "sizes": {rel: size for rel, _, size in noncache},
        "parsed": parsed,
        "parse_failures": parse_failures,
    }


def _parse_required_lang(inv, rel, path):
    """优先使用全局解析结果；若扩展名未配置则回退直接解析。"""
    if rel in inv["parsed"]:
        return inv["parsed"][rel], None
    try:
        return json.loads(path.read_text(encoding="utf-8")), None
    except Exception as exc:  # noqa: BLE001
        return None, str(exc)


def run_generated_checks(report, root: Path, versions, manifest):
    gen_cfg = manifest["generated"]
    cache_dir_rel = gen_cfg["cache"]["dir"]
    json_exts = gen_cfg["json_exts"]
    category_list = gen_cfg["categories"]
    lang_cfg = gen_cfg["lang"]

    inventories = {}
    for ver in versions:
        inv = build_generated_inventory(root, ver, cache_dir_rel, json_exts)
        if inv is None:
            report.error(
                "生成",
                f"{ver} 生成资源目录不存在: versions/{ver}/src/generated/resources",
                None,
            )
        inventories[ver] = inv

    category_counts = {cat["name"]: {} for cat in category_list}
    category_min = {cat["name"]: {} for cat in category_list}

    for ver in versions:
        inv = inventories.get(ver)
        if inv is None:
            print(f"  {ver}: 生成资源目录缺失，跳过")
            continue
        noncache = inv["noncache"]
        sizes = inv["sizes"]
        empty = sorted(rel for rel, _, size in noncache if size == 0)
        nonempty_count = len(noncache) - len(empty)
        min_total = gen_cfg["min_total"][ver]
        if nonempty_count < min_total:
            report.error(
                "生成",
                f"{ver} 非 .cache 非空生成文件数 {nonempty_count} < 最小阈值 {min_total}",
                None,
            )
        for rel in empty:
            report.error("生成", f"{ver} 生成文件为空: {rel}", None)
        if inv["parse_failures"]:
            for rel, exc in inv["parse_failures"]:
                report.error("生成", f"{ver} 生成 JSON 无法解析: {rel}: {exc}", None)
        print(
            f"  {ver}: 非 .cache 文件 {len(noncache)}（非空 {nonempty_count}，最小 {min_total}，"
            f"空文件 {len(empty)}，JSON 解析错误 {len(inv['parse_failures'])}，.cache 文件 {len(inv['cache_files'])}）"
        )

        # 类别计数
        for cat in category_list:
            count = sum(
                1
                for rel, _p, size in noncache
                if size > 0 and matches_category(rel, cat)
            )
            minimum = cat["min_by_version"][ver]
            category_counts[cat["name"]][ver] = count
            category_min[cat["name"]][ver] = minimum
            if count < minimum:
                report.error(
                    "生成",
                    f"{ver} 生成类别 {cat['name']} 文件数 {count} < 最小阈值 {minimum}",
                    None,
                )

    # 类别计数表
    print("  【生成资源类别计数（实际/最小）】")
    header = f"  {'类别':<20}" + "".join(f"{v:>14}" for v in versions)
    print(header)
    print("  " + "-" * (len(header) - 2))
    for cat in category_list:
        row = f"  {cat['name']:<20}"
        for ver in versions:
            if inventories.get(ver) is None:
                row += f"{'跳过':>14}"
            else:
                actual = category_counts[cat['name']][ver]
                minimum = category_min[cat['name']][ver]
                row += f"{str(actual) + '/' + str(minimum):>14}"
        print(row)

    # lang 检查
    print("  【语言文件检查】")
    lang_dir_rel = lang_cfg["dir"]
    required_lang = lang_cfg["required_files"]
    min_keys = lang_cfg["min_keys"]
    for ver in versions:
        inv = inventories.get(ver)
        if inv is None:
            print(f"    {ver}: 生成资源目录缺失，跳过")
            continue
        lang_dir = inv["root"] / lang_dir_rel
        if not lang_dir.is_dir():
            report.error("生成", f"{ver} 语言目录不存在: {lang_dir_rel}", None)
            print(f"    {ver}: 语言目录缺失")
            continue
        parts_summary = []
        for fname in required_lang:
            path = lang_dir / fname
            rel = f"{lang_dir_rel}/{fname}"
            if not path.is_file():
                report.error("生成", f"{ver} 缺少语言文件: {rel}", None)
                parts_summary.append(f"{fname}=缺失")
                continue
            size = path.stat().st_size
            if size == 0:
                # 空文件错误已由通用非空检查报告
                parts_summary.append(f"{fname}=空文件")
                continue
            obj, parse_error = _parse_required_lang(inv, rel, path)
            if parse_error is not None:
                report.error("生成", f"{ver} 语言文件无法解析: {rel}: {parse_error}", None)
                parts_summary.append(f"{fname}=解析失败")
                continue
            if obj is None:
                # 全局解析阶段已报告解析失败
                parts_summary.append(f"{fname}=解析失败")
                continue
            if not isinstance(obj, dict):
                report.error("生成", f"{ver} 语言文件不是 JSON 对象: {rel}", None)
                parts_summary.append(f"{fname}=非对象")
                continue
            if len(obj) == 0:
                report.error("生成", f"{ver} 语言文件 JSON 对象为空: {rel}", None)
                parts_summary.append(f"{fname}=0")
                continue
            key_count = len(obj)
            if fname in min_keys and key_count < min_keys[fname]:
                report.error(
                    "生成",
                    f"{ver} 语言文件 {rel} key 数 {key_count} < 最小阈值 {min_keys[fname]}",
                    None,
                )
            parts_summary.append(f"{fname}={key_count}")
        print(f"    {ver}: " + ", ".join(parts_summary))

    return inventories


# ---------------------------------------------------------------------------
# Loot 坏模式与必需文件
# ---------------------------------------------------------------------------

def run_loot_checks(report, versions, manifest, inventories):
    gen_cfg = manifest["generated"]
    loot_cfg = gen_cfg["loot"]
    loot_category = gen_cfg["category_map"][loot_cfg["category"]]
    forbidden = set(loot_cfg["forbidden_keys"])
    forbidden_list = loot_cfg["forbidden_keys"]
    print(f"  禁止键（递归检查，仅 loot 类别）: {forbidden_list}")
    print(f"  loot 类别路径段: {loot_category['segments']}")

    for ver in versions:
        inv = inventories.get(ver)
        if inv is None:
            print(f"  {ver}: 生成资源目录缺失，跳过 loot 检查")
            continue
        loot_rels = sorted(
            rel for rel, _p, _size in inv["noncache"] if matches_category(rel, loot_category)
        )
        hits_total = 0
        for rel in loot_rels:
            obj = inv["parsed"].get(rel, "__MISSING__")
            path = inv["root"] / rel
            if obj == "__MISSING__":
                if inv["sizes"][rel] == 0:
                    # 空文件已由通用非空检查报告
                    continue
                try:
                    obj = json.loads(path.read_text(encoding="utf-8"))
                except Exception as exc:  # noqa: BLE001
                    report.error("Loot", f"{ver} loot JSON 无法解析: {rel}: {exc}", None)
                    continue
            if obj is None:
                # 解析失败已由通用解析检查报告
                continue
            hits = collect_forbidden_keys(obj, forbidden)
            for key_path in hits:
                hits_total += 1
                report.error(
                    "Loot",
                    f"{ver}/{rel} loot JSON 含禁止键（候选 {forbidden_list}）递归命中: {key_path}",
                    None,
                )
        print(
            f"  {ver}: loot JSON {len(loot_rels)} 个，禁止键命中 {hits_total} 处"
        )

        # 必需 loot 文件
        for rel in loot_cfg["required_files"].get(ver, []):
            path = inv["root"] / rel
            if not path.is_file():
                report.error("Loot", f"{ver} 缺少必需 loot 文件: {rel}", None)
                continue
            size = path.stat().st_size
            if size == 0:
                report.error("Loot", f"{ver} 必需 loot 文件为空: {rel}", None)
                continue
            obj = inv["parsed"].get(rel, "__MISSING__")
            if obj == "__MISSING__":
                try:
                    obj = json.loads(path.read_text(encoding="utf-8"))
                except Exception as exc:  # noqa: BLE001
                    report.error("Loot", f"{ver} 必需 loot 文件无法解析: {rel}: {exc}", None)
                    continue
            if obj is None:
                continue
            if not isinstance(obj, dict):
                report.error("Loot", f"{ver} 必需 loot 文件不是 JSON 对象: {rel}", None)
                continue
            req_hits = collect_forbidden_keys(obj, forbidden)
            if req_hits:
                # 禁止键命中已在上面 loot 扫描中逐条报告；这里只补充汇总
                hit_detail = f"禁止键命中 {len(req_hits)} 处"
            else:
                hit_detail = "禁止键命中 0"
            print(f"    必需文件 {rel}: 存在（{size} 字节，{hit_detail}）")


# ---------------------------------------------------------------------------
# .cache 新鲜度
# ---------------------------------------------------------------------------

def run_cache_checks(report, versions, manifest, inventories):
    cache_cfg = manifest["generated"]["cache"]
    cache_dir_rel = cache_cfg["dir"]
    header_prefix = cache_cfg["header_prefix"]
    min_files_by_version = cache_cfg["min_files_by_version"]
    require_coverage = cache_cfg["require_coverage"]
    print(f"  cache 目录: {cache_dir_rel}；首行头部前缀: {header_prefix!r}；"
          f"cache 文件名不作为内容 hash 校验")
    for ver in versions:
        inv = inventories.get(ver)
        if inv is None:
            print(f"  {ver}: 生成资源目录缺失，跳过 .cache 检查")
            continue
        gen = inv["root"]
        cache_dir = gen / cache_dir_rel
        if not cache_dir.is_dir():
            report.error("Cache", f"{ver} .cache 目录不存在: {cache_dir_rel}", None)
            cache_files = []
        else:
            cache_files = sorted(p for p in cache_dir.rglob("*") if p.is_file())

        min_files = min_files_by_version[ver]
        if len(cache_files) < min_files:
            report.error(
                "Cache",
                f"{ver} .cache 文件数 {len(cache_files)} < 最小阈值 {min_files}",
                None,
            )

        noncache_rels = {rel for rel, _p, _size in inv["noncache"]}
        covered = {}
        entries = 0
        duplicates = 0
        malformed = 0
        missing_targets = 0
        bad_hashes = 0
        for cf in cache_files:
            rel_cf = cf.relative_to(gen).as_posix()
            try:
                text = cf.read_text(encoding="utf-8")
            except Exception as exc:  # noqa: BLE001
                report.error("Cache", f"{ver}/{rel_cf} 无法读取或解码: {exc}", None)
                malformed += 1
                continue
            lines = text.splitlines()
            if not lines or not lines[0].startswith(header_prefix):
                report.error(
                    "Cache",
                    f"{ver}/{rel_cf} 缺少首行 {header_prefix!r} 头部",
                    None,
                )
                malformed += 1
                payload = lines  # 仍尝试解析所有行，以免漏覆盖；首行若非法会再报格式错误
            else:
                payload = lines[1:]

            for line in payload:
                if not line.strip():
                    continue
                match = CACHE_LINE_RE.match(line)
                if not match:
                    report.error(
                        "Cache",
                        f"{ver}/{rel_cf} cache 条目格式非法（应为 40 位 hex SHA-1 + 空格 + 路径）: {line!r}",
                        None,
                    )
                    malformed += 1
                    continue
                expected_sha1, rel_path = match.groups()
                entries += 1
                if not safe_rel_path(rel_path):
                    report.error(
                        "Cache",
                        f"{ver}/{rel_cf} cache 条目路径非法: {rel_path!r}",
                        None,
                    )
                    malformed += 1
                    continue
                target = gen / rel_path
                if not target.is_file():
                    report.error(
                        "Cache",
                        f"{ver}/{rel_cf} cache 条目指向的文件不存在: {rel_path}",
                        None,
                    )
                    missing_targets += 1
                    continue
                if rel_path in covered:
                    duplicates += 1
                    report.warn(
                        "Cache",
                        f"重复 cache 条目: {ver}/{rel_path}（{covered[rel_path][0]} 与 {rel_cf}）",
                        None,
                    )
                else:
                    covered[rel_path] = (rel_cf, expected_sha1)
                actual_sha1 = sha1_file(target)
                if actual_sha1 != expected_sha1:
                    report.error(
                        "Cache",
                        f"{ver}/{rel_cf} cache SHA-1 不匹配: {rel_path} 实际={actual_sha1} 期望={expected_sha1}",
                        None,
                    )
                    bad_hashes += 1

        uncovered = sorted(noncache_rels - set(covered.keys()))
        if require_coverage:
            for rel in uncovered:
                report.error("Cache", f"{ver} 生成文件未被 .cache 覆盖: {rel}", None)
        extra_covered = sorted(set(covered.keys()) - noncache_rels)
        for rel in extra_covered:
            report.warn(
                "Cache",
                f"{ver} cache 条目指向了 .cache 目录内文件（不应如此）: {rel}",
                None,
            )

        print(
            f"  {ver}: .cache 文件 {len(cache_files)} 个（最小 {min_files}），条目 {entries}，"
            f"覆盖 {len(covered)}/{len(noncache_rels)}，未覆盖 {len(uncovered)}，"
            f"缺失目标 {missing_targets}，SHA-1 不符 {bad_hashes}，格式错误 {malformed}，"
            f"重复条目 {duplicates}"
        )


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="validate_cross_version.py",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        description=(
            "跨版本静态资源一致性校验 + 防漂移门禁（只读，仅用 Python 3 标准库；"
            "不写文件，不调用 Gradle/Java）。\n\n"
            "退出码：0=PASS，1=FAIL，2=CLI/manifest 配置错误。"
        ),
        epilog=(
            "示例:\n"
            "  PYTHONDONTWRITEBYTECODE=1 python3 scripts/validate_cross_version.py\n"
            "  PYTHONDONTWRITEBYTECODE=1 python3 scripts/validate_cross_version.py --root /path/to/repo\n"
            "  PYTHONDONTWRITEBYTECODE=1 python3 scripts/validate_cross_version.py \\\n"
            "      --allowlist /path/to/cross_version_allowlist.json\n"
        ),
    )
    default_root = Path(__file__).resolve().parent.parent
    parser.add_argument(
        "--root",
        default=str(default_root),
        help=f"仓库根目录（默认由脚本位置推导: {default_root}）",
    )
    parser.add_argument(
        "--allowlist",
        default=None,
        help="白名单 manifest 路径（默认 <root>/scripts/cross_version_allowlist.json）",
    )
    return parser


def main(argv=None) -> int:
    started = time.perf_counter()
    parser = build_parser()
    args = parser.parse_args(argv)

    root = Path(args.root).expanduser().resolve()
    if not root.is_dir():
        print(f"配置错误：--root 不是存在的目录: {root}", file=sys.stderr)
        return EXIT_CONFIG

    if args.allowlist is None:
        allowlist_path = root / "scripts" / "cross_version_allowlist.json"
    else:
        allowlist_path = Path(args.allowlist).expanduser()
        if not allowlist_path.is_absolute():
            allowlist_path = (Path.cwd() / allowlist_path).resolve()
    if not allowlist_path.is_file():
        print(f"配置错误：白名单 manifest 不存在或不是文件: {allowlist_path}", file=sys.stderr)
        return EXIT_CONFIG

    try:
        manifest = load_and_validate_manifest(allowlist_path)
    except ConfigError as exc:
        print("配置错误：manifest 校验失败：", file=sys.stderr)
        for issue in exc.issues:
            print(f"  - {issue}", file=sys.stderr)
        return EXIT_CONFIG

    versions = manifest["versions"]
    report = Report()

    print("=" * 80)
    print("跨版本静态资源一致性校验（只读门禁）")
    print("=" * 80)
    print()
    print("=" * 80)
    print("[1/7] 配置与 manifest 校验")
    print("=" * 80)
    print(f"仓库根: {root}")
    print(f"白名单: {allowlist_path}")
    print(f"版本: {', '.join(versions)}")
    print(
        f"manifest 配置: schema_version={manifest['raw']['schema_version']}，"
        f"内容差异条目={len(manifest['content_entries'])}，"
        f"版本特有条目={len(manifest['specific_entries'])}，"
        f"结构允许差异={len(manifest['structure']['entries'])}，"
        f"迁移类别段={len(manifest['migrated']['data_segments']) + len(manifest['migrated']['asset_segments'])}，"
        f"生成类别={len(manifest['generated']['categories'])}"
    )

    # ---- 2/3 主资源与结构 ----
    print()
    print("=" * 80)
    print("[2/7] 主资源静态比较（逐路径 sha256；结构目录按 manifest 规范化）")
    print("=" * 80)
    main_bases = {ver: root / "versions" / ver / "src" / "main" / "resources" for ver in versions}
    missing_main = [ver for ver in versions if not main_bases[ver].is_dir()]
    if missing_main:
        for ver in missing_main:
            report.error(
                "主资源",
                f"{ver} 主资源目录不存在: versions/{ver}/src/main/resources",
                None,
            )
        print("  主资源目录缺失，跳过主资源比较与结构 NBT 校验。")
        raw_maps = norm_maps = None
    else:
        raw_maps, norm_maps = scan_main_resources(root, versions, manifest)
        run_main_comparison(report, versions, manifest, raw_maps, norm_maps)

    print()
    print("=" * 80)
    print("[3/7] 结构 NBT 校验（目录/数量/文件名集合/相同数/允许差异集合）")
    print("=" * 80)
    if norm_maps is None:
        print("  主资源目录缺失，跳过结构 NBT 校验。")
    else:
        run_structure_checks(report, root, versions, manifest)

    # ---- 4 已迁移类别残留 ----
    print()
    print("=" * 80)
    print("[4/7] 已迁移 DataGen 类别 main resources 残留检查")
    print("=" * 80)
    run_migrated_checks(report, root, versions, manifest)

    # ---- 5 生成资源 ----
    print()
    print("=" * 80)
    print("[5/7] 生成资源检查（存在/非空/最小阈值/JSON 可解析/lang）")
    print("=" * 80)
    inventories = run_generated_checks(report, root, versions, manifest)

    # ---- 6 Loot ----
    print()
    print("=" * 80)
    print("[6/7] Loot 表坏模式（components）与必需文件检查")
    print("=" * 80)
    run_loot_checks(report, versions, manifest, inventories)

    # ---- 7 Cache ----
    print()
    print("=" * 80)
    print("[7/7] generated/.cache 新鲜度校验")
    print("=" * 80)
    run_cache_checks(report, versions, manifest, inventories)

    # ---- 汇总 ----
    elapsed = time.perf_counter() - started
    print()
    print("=" * 80)
    print("[汇总] 跨版本静态资源一致性校验结果")
    print("=" * 80)
    print(f"错误: {len(report.errors)}；警告: {len(report.warnings)}")
    if report.errors:
        section_counts = Counter(issue.get("section", "未知") for issue in report.errors)
        summary = ", ".join(f"{k}={section_counts[k]}" for k in section_counts)
        print(f"错误分区统计: {summary}")
    print(f"耗时: {elapsed:.3f}s")
    if report.errors:
        print(f"最终结果: FAIL（errors={len(report.errors)}, warnings={len(report.warnings)}）")
        return EXIT_FAIL
    print(f"最终结果: PASS（errors={len(report.errors)}, warnings={len(report.warnings)}）")
    return EXIT_OK


if __name__ == "__main__":
    sys.exit(main())
