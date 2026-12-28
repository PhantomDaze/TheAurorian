#!/usr/bin/env python3
"""TheAurorian 跨版本内容一致性静态验证（只读，不写仓库文件）。

在单分支多版本 worktree 中比较 1.19.2 / 1.20.1 / 1.21.1 三棵树的资源、
脚本、语言 key、结构 NBT 与（可选）构建产物 jar，输出 JSON/Markdown 报告。

默认只做静态检查，不调用 Gradle；除显式运行各树自带的
scripts/validate_resources.py 与 scripts/scan_structure_property_types.py 外，
不执行任何仓库脚本，也不修改仓库文件。

退出码：0 全部通过；1 存在检查失败；2 参数错误。
"""

from __future__ import annotations

import argparse
import gzip
import hashlib
import json
import os
import re
import struct
import subprocess
import sys
import time
import zipfile
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

try:  # Python 3.11+
    import tomllib  # type: ignore
except ImportError:  # pragma: no cover - 兼容旧 Python
    tomllib = None  # type: ignore

ROOT = Path(__file__).resolve().parents[1]
VERSION_DIRS: dict[str, Path] = {
    "1.19.2": ROOT / "versions" / "1.19.2",
    "1.20.1": ROOT / "versions" / "1.20.1",
    "1.21.1": ROOT,
}
ALL_VERSIONS: tuple[str, ...] = ("1.19.2", "1.20.1", "1.21.1")
DEFAULT_VERSIONS: list[str] = list(ALL_VERSIONS)
DEFAULT_REPORT_DIR = Path("/tmp/aurorian-multiversion-verify")
ALLOWLIST_PATH = ROOT / "scripts" / "verify-allowlist.json"

# 结构 NBT 基线：三树均为 61 个，文件夹分布一致。
STRUCTURE_COUNT_BASELINE = 61
STRUCTURE_FOLDER_BASELINE: dict[str, int] = {
    "_root": 1,
    "darkstone": 14,
    "gametest": 3,
    "moontemple": 11,
    "ruins": 3,
    "runestone": 22,
    "umbratower": 2,
    "weepingwillow": 5,
}

# 版本 -> git 溯源提交（仅用于 --git 溯源检查；对象不存在时跳过）
GIT_PROVENANCE: dict[str, str] = {
    "1.19.2": "7ff07f47",
    "1.20.1": "8cc661be",
}

# validate_resources.py 的当前统计基线（仅用于报告对比，不作为硬失败条件）。
REFERENCE_VALIDATOR_STATS: dict[str, str] = {
    "blocks": "107",
    "items": "137",
    "blockstates": "107",
    "item_models": "264",
    "entities": "19",
    "entity_loot": "14",
    "structure_nbt": "61",
    "structure_defs": "8",
    "structure_sets": "6",
    "structure_spawners": "13",
    "structure_boss_spawners": "4",
    "biomes": "7",
    "configured_features": "15",
    "placed_features": "14",
    "willow_feature_steps": "10",
    "dimension_biomes": "7",
    "advancements": "15",
    "mirror_nodes": "18",
    "ogg": "6",
    "armor_materials": "7",
    "armor_layer_refs": "9",
    "configured_feature_java_refs": "3",
}
REFERENCE_VALIDATOR_VERSION_STATS: dict[str, dict[str, str]] = {
    "1.19.2": {
        "lang_en_keys": "419",
        "recipes": "245",
        "tag_files": "122",
        "block_loot": "99",
        "java_refs_checked": "25",
        "java_refs_skipped_dynamic": "24",
        "json_files": "1266",
    },
    "1.20.1": {
        "lang_en_keys": "418",
        "recipes": "245",
        "tag_files": "124",
        "block_loot": "99",
        "java_refs_checked": "30",
        "java_refs_skipped_dynamic": "26",
        "json_files": "1271",
    },
    "1.21.1": {
        "lang_en_keys": "418",
        "recipes": "225",
        "tag_files": "133",
        "block_loot": "103",
        "java_refs_checked": "29",
        "java_refs_skipped_dynamic": "33",
        "json_files": "1304",
    },
}
REFERENCE_STAT_ROWS: list[tuple[str, dict[str, str]]] = [
    ("blocks", {v: "107" for v in ALL_VERSIONS}),
    ("items", {v: "137" for v in ALL_VERSIONS}),
    ("blockstates", {v: "107" for v in ALL_VERSIONS}),
    ("item_models", {v: "264" for v in ALL_VERSIONS}),
    ("entities", {v: "19" for v in ALL_VERSIONS}),
    ("structure_nbt", {v: "61" for v in ALL_VERSIONS}),
    ("configured_features", {v: "15" for v in ALL_VERSIONS}),
    ("placed_features", {v: "14" for v in ALL_VERSIONS}),
    ("biomes", {v: "7" for v in ALL_VERSIONS}),
    ("recipes", {v: REFERENCE_VALIDATOR_VERSION_STATS[v]["recipes"] for v in ALL_VERSIONS}),
    ("block_loot", {v: REFERENCE_VALIDATOR_VERSION_STATS[v]["block_loot"] for v in ALL_VERSIONS}),
    ("tag_files", {v: REFERENCE_VALIDATOR_VERSION_STATS[v]["tag_files"] for v in ALL_VERSIONS}),
    ("json_files", {v: REFERENCE_VALIDATOR_VERSION_STATS[v]["json_files"] for v in ALL_VERSIONS}),
    ("lang_en_keys", {v: REFERENCE_VALIDATOR_VERSION_STATS[v]["lang_en_keys"] for v in ALL_VERSIONS}),
]

KNOWN_ALLOWLIST_CHECKS = {
    "scripts.consistency",
    "lang.keys",
    "resources.normalized_paths",
    "git.provenance",
}

CHECKS: list[dict[str, Any]] = []
USED_ALLOWLIST_IDS: set[str] = set()


# ---------------------------------------------------------------------------
# 基础工具
# ---------------------------------------------------------------------------


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def md5_bytes(data: bytes) -> str:
    return hashlib.md5(data).hexdigest()


def md5_file(path: Path) -> str:
    h = hashlib.md5()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def rel_posix(path: Path, base: Path) -> str:
    return path.relative_to(base).as_posix()


def add_check(
    check_id: str,
    status: str,
    summary: str,
    *,
    details: dict[str, Any] | None = None,
    issues: list[str] | None = None,
    warnings: list[str] | None = None,
    duration_ms: int | None = None,
) -> dict[str, Any]:
    entry = {
        "id": check_id,
        "status": status,
        "summary": summary,
        "issues": issues or [],
        "warnings": warnings or [],
        "details": details or {},
        "duration_ms": duration_ms,
    }
    CHECKS.append(entry)
    return entry


def run_cmd(
    argv: list[str],
    *,
    cwd: Path | None = None,
    env: dict[str, str] | None = None,
) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        argv,
        cwd=str(cwd) if cwd else None,
        env=env,
        text=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        check=False,
    )


def py_env() -> dict[str, str]:
    env = os.environ.copy()
    env["PYTHONDONTWRITEBYTECODE"] = "1"
    return env


def read_json_file(path: Path) -> Any:
    with path.open("r", encoding="utf-8") as fh:
        return json.load(fh)


# ---------------------------------------------------------------------------
# Allowlist
# ---------------------------------------------------------------------------


def has_wildcard(value: str) -> bool:
    return any(ch in value for ch in "*?[]{}")


def load_allowlist(path: Path) -> list[dict[str, Any]]:
    if not path.is_file():
        raise ValueError(f"allowlist 不存在：{path}")
    data = read_json_file(path)
    if not isinstance(data, dict) or not isinstance(data.get("entries"), list):
        raise ValueError("allowlist 顶层必须包含 entries 数组")
    entries: list[dict[str, Any]] = []
    seen_ids: set[str] = set()
    seen_keys: set[tuple[str, str, tuple[str, ...]]] = set()
    for idx, raw in enumerate(data["entries"]):
        if not isinstance(raw, dict):
            raise ValueError(f"entries[{idx}] 不是对象")
        for field in ("id", "check", "path", "versions", "reason", "ref"):
            if field not in raw:
                raise ValueError(f"entries[{idx}] 缺少字段 {field}")
        eid = raw["id"]
        check = raw["check"]
        epath = raw["path"]
        versions = raw["versions"]
        if not isinstance(eid, str) or not eid:
            raise ValueError(f"entries[{idx}].id 非法")
        if eid in seen_ids:
            raise ValueError(f"allowlist id 重复：{eid}")
        seen_ids.add(eid)
        if check not in KNOWN_ALLOWLIST_CHECKS:
            raise ValueError(f"allowlist {eid} 使用未知 check id：{check}")
        if not isinstance(epath, str) or not epath:
            raise ValueError(f"allowlist {eid} 的 path 为空")
        if has_wildcard(epath):
            raise ValueError(f"allowlist {eid} 的 path 含通配符（禁止）：{epath}")
        if not isinstance(versions, list) or not versions or any(not isinstance(v, str) for v in versions):
            raise ValueError(f"allowlist {eid} 的 versions 非列表或为空")
        if len(set(versions)) != len(versions):
            raise ValueError(f"allowlist {eid} 的 versions 有重复")
        if not set(versions) <= set(ALL_VERSIONS):
            raise ValueError(f"allowlist {eid} 含未知版本：{versions}")
        if not isinstance(raw["reason"], str) or not raw["reason"].strip():
            raise ValueError(f"allowlist {eid} 缺少 reason")
        if not isinstance(raw["ref"], str) or not raw["ref"].strip():
            raise ValueError(f"allowlist {eid} 缺少 ref")
        entry = dict(raw)
        if check == "scripts.consistency":
            kind = entry.get("kind")
            if kind not in ("root_only", "allowed_diff_1211"):
                raise ValueError(f"allowlist {eid} 的 scripts 条目必须提供 kind=root_only|allowed_diff_1211")
            if kind == "root_only" and set(versions) != {"1.21.1"}:
                raise ValueError(f"allowlist {eid} 的 root_only 条目 versions 必须仅含 1.21.1")
            if kind == "allowed_diff_1211" and set(versions) != set(ALL_VERSIONS):
                raise ValueError(f"allowlist {eid} 的 allowed_diff_1211 条目 versions 必须为三版本")
        key = (check, epath, tuple(sorted(versions)))
        if key in seen_keys:
            raise ValueError(f"allowlist 重复条目：{key}")
        seen_keys.add(key)
        entries.append(entry)
    return entries


def entry_active(entry: dict[str, Any], selected: list[str]) -> bool:
    """该 allowlist 条目在当前所选版本子集中是否可能产生差异。"""
    check = entry["check"]
    sel = set(selected)
    if check == "scripts.consistency":
        if entry.get("kind") == "root_only":
            return "1.21.1" in sel
        return "1.21.1" in sel and bool(sel & {"1.19.2", "1.20.1"})
    if check == "git.provenance":
        return bool(sel & set(entry["versions"]))
    expected_present = set(entry["versions"])
    return bool(sel & expected_present) and bool(sel - expected_present)


def find_allowlist_entry(
    entries: list[dict[str, Any]],
    check: str,
    path: str,
    selected: list[str],
    actual_presence: list[str],
    *,
    kind: str | None = None,
) -> dict[str, Any] | None:
    sel = set(selected)
    actual_set = set(actual_presence)
    matches: list[dict[str, Any]] = []
    for e in entries:
        if e["check"] != check or e["path"] != path:
            continue
        if kind is not None and e.get("kind") != kind:
            continue
        if set(e["versions"]) & sel == actual_set:
            matches.append(e)
    if len(matches) == 1:
        USED_ALLOWLIST_IDS.add(matches[0]["id"])
        return matches[0]
    if len(matches) > 1:
        # 理论上 schema 校验已避免同一 (check,path,versions) 重复；不同 versions
        # 在同一 selected 子集下交集相同可能产生歧义，由 strict 报告。
        return None
    return None


# ---------------------------------------------------------------------------
# NBT 最小读取器（只读；标准库实现）
# ---------------------------------------------------------------------------


class NbtNode:
    __slots__ = ("kind", "value")

    def __init__(self, kind: str, value: Any) -> None:
        self.kind = kind
        self.value = value


class NbtReader:
    def __init__(self, data: bytes) -> None:
        self.data = data
        self.pos = 0

    def _take(self, n: int) -> bytes:
        end = self.pos + n
        if end > len(self.data):
            raise ValueError("NBT 数据截断")
        chunk = self.data[self.pos:end]
        self.pos = end
        return chunk

    def _unpack(self, fmt: str) -> Any:
        size = struct.calcsize(fmt)
        return struct.unpack(fmt, self._take(size))[0]

    def _string(self) -> str:
        n = self._unpack(">H")
        return self._take(n).decode("utf-8")

    def read_payload(self, tag: int) -> NbtNode:
        if tag == 1:
            return NbtNode("byte", self._unpack(">b"))
        if tag == 2:
            return NbtNode("short", self._unpack(">h"))
        if tag == 3:
            return NbtNode("int", self._unpack(">i"))
        if tag == 4:
            return NbtNode("long", self._unpack(">q"))
        if tag == 5:
            return NbtNode("float", self._unpack(">f"))
        if tag == 6:
            return NbtNode("double", self._unpack(">d"))
        if tag == 7:
            n = self._unpack(">i")
            return NbtNode("byte_array", self._take(max(0, n)))
        if tag == 8:
            return NbtNode("string", self._string())
        if tag == 9:
            elem_tag = self._unpack(">B")
            n = self._unpack(">i")
            if elem_tag == 0:
                return NbtNode("list", [])
            return NbtNode("list", [self.read_payload(elem_tag) for _ in range(max(0, n))])
        if tag == 10:
            value: dict[str, NbtNode] = {}
            while True:
                child_tag = self._unpack(">B")
                if child_tag == 0:
                    break
                name = self._string()
                value[name] = self.read_payload(child_tag)
            return NbtNode("compound", value)
        if tag == 11:
            n = self._unpack(">i")
            return NbtNode("int_array", self._take(max(0, n) * 4))
        if tag == 12:
            n = self._unpack(">i")
            return NbtNode("long_array", self._take(max(0, n) * 8))
        raise ValueError(f"未知 NBT tag：{tag}")

    def read_root(self) -> tuple[str, NbtNode]:
        tag = self._unpack(">B")
        if tag != 10:
            raise ValueError(f"NBT 根不是 compound（tag={tag}）")
        name = self._string()
        return name, self.read_payload(tag)


def walk_nbt(node: NbtNode):
    """深度优先遍历所有节点。"""
    yield node
    if node.kind == "compound":
        for value in node.value.values():
            yield from walk_nbt(value)
    elif node.kind == "list":
        for value in node.value:
            yield from walk_nbt(value)


def parse_structure_nbt(path: Path) -> tuple[NbtNode, bytes]:
    raw = path.read_bytes()
    data = gzip.decompress(raw) if raw[:2] == b"\x1f\x8b" else raw
    _, root = NbtReader(data).read_root()
    return root, raw


# ---------------------------------------------------------------------------
# 各检查项
# ---------------------------------------------------------------------------


def check_validate_resources(selected: list[str]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    details: dict[str, Any] = {"versions": {}}
    for ver in selected:
        tree = VERSION_DIRS[ver]
        tree_details: dict[str, Any] = {"cwd": str(tree)}
        if not (tree / "scripts" / "validate_resources.py").is_file():
            msg = f"{ver}: 缺少 scripts/validate_resources.py"
            issues.append(msg)
            tree_details["error"] = msg
            details["versions"][ver] = tree_details
            continue
        cp = run_cmd([sys.executable, "scripts/validate_resources.py"], cwd=tree, env=py_env())
        stdout = cp.stdout or ""
        stderr = cp.stderr or ""
        tree_details["exit_code"] = cp.returncode
        tree_details["stdout"] = stdout
        if stderr.strip():
            tree_details["stderr"] = stderr.strip()

        stats: dict[str, Any] = {}
        for line in stdout.splitlines():
            m = re.match(r"^\s{2}([A-Za-z0-9_]+):\s*(.*?)\s*$", line)
            if m:
                key, val = m.group(1), m.group(2)
                stats[key] = int(val) if re.fullmatch(r"-?\d+", val) else val
        tree_details["stats"] = stats

        warn_m = re.search(r"\((\d+)\s+warning\(s\)\)", stdout)
        err_m = re.search(r"\((\d+)\s+error\(s\)\)", stdout)
        warning_count = int(warn_m.group(1)) if warn_m else None
        error_count = int(err_m.group(1)) if err_m else (0 if cp.returncode == 0 else 1)
        tree_details["warning_count"] = warning_count
        tree_details["error_count"] = error_count
        if cp.returncode != 0:
            issues.append(f"{ver}: validate_resources.py 退出码 {cp.returncode}")
        if warning_count is not None and warning_count != 0:
            issues.append(f"{ver}: validate_resources.py 报告 {warning_count} 个 warning")
        if warning_count is None and cp.returncode == 0:
            issues.append(f"{ver}: 无法从 validate_resources.py 输出解析 warning 计数")
        if error_count != 0:
            issues.append(f"{ver}: validate_resources.py 报告 {error_count} 个 error")

        # 记录关键基线对比（仅提示，不作为失败条件）。
        mismatches: list[str] = []
        for key, expected in REFERENCE_VALIDATOR_STATS.items():
            observed = stats.get(key)
            if observed is not None and str(observed) != expected:
                mismatches.append(f"{key}: observed={observed} reference={expected}")
        for key, expected in REFERENCE_VALIDATOR_VERSION_STATS.get(ver, {}).items():
            observed = stats.get(key)
            if observed is not None and str(observed) != expected:
                mismatches.append(f"{key}: observed={observed} reference={expected}")
        tree_details["baseline_mismatches"] = mismatches
        if mismatches:
            warnings.append(f"{ver}: validator 统计与参考基线不同（仅提示）：" + "; ".join(mismatches))
        details["versions"][ver] = tree_details

    # 汇总关键基线表
    baseline_rows: dict[str, dict[str, Any]] = {}
    for key, expected_map in REFERENCE_STAT_ROWS:
        row: dict[str, Any] = {}
        for ver in selected:
            vd = details["versions"].get(ver, {})
            observed = vd.get("stats", {}).get(key)
            row[ver] = {
                "observed": observed,
                "reference": expected_map.get(ver),
                "match": observed is not None and str(observed) == expected_map.get(ver),
            }
        baseline_rows[key] = row
    details["baseline_rows"] = baseline_rows

    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    if status == "WARN":
        # 基线漂移只是提示，不改变总体 PASS；汇总里保留 PASS。
        status = "PASS"
    summary_bits = []
    for ver in selected:
        vd = details["versions"].get(ver, {})
        st = vd.get("stats", {})
        summary_bits.append(
            f"{ver}: exit={vd.get('exit_code')} warn={vd.get('warning_count')} "
            f"blocks={st.get('blocks')} items={st.get('items')} "
            f"blockstates={st.get('blockstates')} item_models={st.get('item_models')} "
            f"structure_nbt={st.get('structure_nbt')}"
        )
    summary = "；".join(summary_bits) if summary_bits else "未运行"
    add_check(
        "validate_resources",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def list_scripts(tree: Path) -> dict[str, str]:
    root = tree / "scripts"
    found: dict[str, str] = {}
    if not root.is_dir():
        return found
    for path in sorted(root.rglob("*")):
        if not path.is_file():
            continue
        rel = rel_posix(path, tree)
        parts = path.relative_to(root).parts
        if "__pycache__" in parts or path.suffix in (".pyc", ".pyo"):
            continue
        found[rel] = sha256_file(path)
    return found


def check_scripts(selected: list[str], allowlist: list[dict[str, Any]]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    manifests = {v: list_scripts(VERSION_DIRS[v]) for v in selected}
    all_paths = sorted(set().union(*(set(m) for m in manifests.values()))) if manifests else []
    script_entries = [e for e in allowlist if e["check"] == "scripts.consistency"]
    root_only = {e["path"]: e for e in script_entries if e.get("kind") == "root_only"}
    allowed_diff = {e["path"]: e for e in script_entries if e.get("kind") == "allowed_diff_1211"}
    details: dict[str, Any] = {
        "manifests": manifests,
        "root_only_allowlisted": sorted(root_only),
        "allowed_diff_1211": sorted(allowed_diff),
        "checked_paths": all_paths,
    }
    old_versions = [v for v in selected if v in ("1.19.2", "1.20.1")]

    for path in all_paths:
        if path in root_only:
            entry = root_only[path]
            if "1.21.1" in selected:
                if path not in manifests["1.21.1"]:
                    issues.append(f"{path}: allowlist 要求仅 1.21.1 存在，但 1.21.1 缺失")
                wrong = [v for v in old_versions if path in manifests[v]]
                if wrong:
                    issues.append(f"{path}: allowlist 仅允许 1.21.1 存在，但出现在 {', '.join(wrong)}")
                if path in manifests.get("1.21.1", {}) and not wrong:
                    USED_ALLOWLIST_IDS.add(entry["id"])
            else:
                wrong = [v for v in selected if path in manifests[v]]
                if wrong:
                    issues.append(f"{path}: 仅 1.21.1 允许存在，但出现在 {', '.join(wrong)}")
            continue

        if path in allowed_diff:
            entry = allowed_diff[path]
            present = [v for v in selected if path in manifests[v]]
            missing = [v for v in selected if path not in manifests[v]]
            if missing:
                issues.append(f"{path}: 在 {', '.join(missing)} 缺失（共享脚本必须三树都存在）")
                continue
            # 旧线 1.19.2 与 1.20.1 之间必须一致
            if len(old_versions) == 2:
                if manifests["1.19.2"][path] != manifests["1.20.1"][path]:
                    issues.append(f"{path}: 1.19.2 与 1.20.1 的 sha256 不一致（允许的差异仅限 1.21.1）")
            root_selected = "1.21.1" in selected
            if root_selected and old_versions:
                old_hashes = {manifests[v][path] for v in old_versions}
                root_hash = manifests["1.21.1"][path]
                if root_hash in old_hashes:
                    # 若 1.21.1 恰好与旧线一致，则不再是差异；不标 used，strict 模式会提示
                    pass
                elif len(old_hashes) == 1:
                    USED_ALLOWLIST_IDS.add(entry["id"])
                else:
                    issues.append(f"{path}: 旧线内部哈希不一致")
            continue

        # 未在 allowlist 登记的脚本：必须所有所选版本都存在且逐字节一致
        present = [v for v in selected if path in manifests[v]]
        missing = [v for v in selected if path not in manifests[v]]
        if missing:
            issues.append(f"{path}: 未登记的脚本缺失于 {', '.join(missing)}")
            continue
        hashes = {manifests[v][path] for v in selected}
        if len(hashes) > 1:
            diff_versions = ", ".join(
                f"{v}={manifests[v][path][:12]}" for v in selected
            )
            issues.append(f"{path}: 未登记的逐字节差异（{diff_versions}）")

    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    if status == "WARN":
        status = "PASS"
    summary = (
        f"所选版本 scripts 共 {len(all_paths)} 个路径；"
        f"root-only 允许 {len(root_only)} 个，1.21.1 允许差异 {len(allowed_diff)} 个"
    )
    add_check(
        "scripts.consistency",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def load_lang_keys(tree: Path, ver: str, issues: list[str]) -> dict[str, dict[str, Any]]:
    result: dict[str, dict[str, Any]] = {}
    lang_dir = tree / "src" / "main" / "resources" / "assets" / "theaurorian" / "lang"
    for lang in ("en_us", "zh_cn", "es_es"):
        path = lang_dir / f"{lang}.json"
        if not path.is_file():
            issues.append(f"{ver}: 缺少语言文件 {path.relative_to(tree)}")
            continue
        try:
            data = read_json_file(path)
        except Exception as exc:  # noqa: BLE001
            issues.append(f"{ver}: 语言文件 JSON 解析失败 {path.name}: {exc}")
            continue
        if not isinstance(data, dict):
            issues.append(f"{ver}: 语言文件顶层不是对象 {path.name}")
            continue
        keys = set(data.keys())
        result[lang] = {"keys": keys, "count": len(keys)}
    # 内部三语种 parity
    if len(result) == 3:
        base_lang = "en_us"
        base = result[base_lang]["keys"]
        for lang in ("zh_cn", "es_es"):
            if result[lang]["keys"] != base:
                only_here = sorted(result[lang]["keys"] - base)
                only_en = sorted(base - result[lang]["keys"])
                issues.append(
                    f"{ver}: 语言键集合不一致 en_us vs {lang} "
                    f"(仅 {lang}: {only_here[:5]}...; 仅 en_us: {only_en[:5]}...)"
                )
    return result


def check_lang_keys(selected: list[str], allowlist: list[dict[str, Any]]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    details: dict[str, Any] = {"versions": {}, "cross_tree_differences": []}
    per_version: dict[str, dict[str, dict[str, Any]]] = {}
    for ver in selected:
        vdata = load_lang_keys(VERSION_DIRS[ver], ver, issues)
        per_version[ver] = vdata
        details["versions"][ver] = {
            "counts": {k: v["count"] for k, v in vdata.items()},
            "internal_parity": len(vdata) == 3
            and all(vdata[k]["keys"] == vdata["en_us"]["keys"] for k in vdata),
        }

    # 跨树 key 集合：以 en_us 为准（内部 parity 失败已单独报错）
    key_sets: dict[str, set[str]] = {
        v: per_version.get(v, {}).get("en_us", {}).get("keys", set()) for v in selected
    }
    union = set().union(*key_sets.values()) if key_sets else set()
    if len(selected) >= 2:
        for key in sorted(union):
            actual_presence = [v for v in selected if key in key_sets.get(v, set())]
            if len(actual_presence) == len(selected):
                continue
            entry = find_allowlist_entry(
                allowlist,
                "lang.keys",
                key,
                selected,
                actual_presence,
            )
            details["cross_tree_differences"].append(
                {
                    "key": key,
                    "present_in": actual_presence,
                    "allowlisted": entry is not None,
                    "allowlist_id": entry["id"] if entry else None,
                }
            )
            if entry is None:
                issues.append(
                    f"语言 key 跨树差异未登记：{key} 仅存在于/缺失于 {actual_presence}（所选：{selected}）"
                )

    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    if status == "WARN":
        status = "PASS"
    counts_txt = ", ".join(
        f"{v}={details['versions'][v]['counts'].get('en_us')}" for v in selected
    )
    summary = f"三语种内部 key parity 已检查（{counts_txt}）；跨树差异 {len(details['cross_tree_differences'])} 条"
    add_check(
        "lang.keys",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


PLURAL_DATA_DIR_MAP = {
    "recipes": "recipe",
    "loot_tables": "loot_table",
    "advancements": "advancement",
    "structures": "structure",
}
TAG_PLURAL_DIR_MAP = {"items": "item", "blocks": "block"}


def normalize_resource_path(rel: str) -> str:
    """归一化资源相对路径（data/... 或 assets/...）。

    - 1.19.2/1.20.1 的复数数据目录与 1.21.1 单数目录对齐；
    - tags/{items,blocks} -> tags/{item,block}；
    - data/forge/tags -> data/c/tags（仅用于路径一致性比较，命名空间布局另行检查）。
    """
    parts = rel.split("/")
    for i in range(len(parts) - 1):
        if parts[i] == "tags" and parts[i + 1] in TAG_PLURAL_DIR_MAP:
            parts[i + 1] = TAG_PLURAL_DIR_MAP[parts[i + 1]]
    if len(parts) >= 3 and parts[0] == "data" and parts[1] == "theaurorian":
        if parts[2] in PLURAL_DATA_DIR_MAP:
            parts[2] = PLURAL_DATA_DIR_MAP[parts[2]]
    if len(parts) >= 3 and parts[0] == "data" and parts[1] == "forge" and parts[2] == "tags":
        parts[1] = "c"
    return "/".join(parts)


def collect_source_files(tree: Path, ver: str) -> tuple[dict[str, list[Path]], dict[str, Any]]:
    """收集版本树 src/main/resources 与 src/generated/resources 中 data/assets 文件。"""
    normalized: dict[str, list[Path]] = {}
    raw_counts: dict[str, int] = {}
    for base_label, base in (
        ("main", tree / "src" / "main" / "resources"),
        ("generated", tree / "src" / "generated" / "resources"),
    ):
        count = 0
        for top in ("data", "assets"):
            top_dir = base / top
            if not top_dir.is_dir():
                continue
            for path in sorted(top_dir.rglob("*")):
                if not path.is_file():
                    continue
                rel = rel_posix(path, base)
                if "/.cache/" in f"/{rel}" or path.suffix in (".pyc", ".pyo"):
                    continue
                count += 1
                norm = normalize_resource_path(rel)
                normalized.setdefault(norm, []).append(path)
        raw_counts[base_label] = count
    return normalized, raw_counts


def resource_category(path: str) -> str:
    if path.startswith("data/theaurorian/recipe/"):
        return "recipes"
    if path.startswith("data/theaurorian/loot_table/"):
        return "loot"
    if path.startswith("data/theaurorian/advancement/"):
        return "advancement"
    if path.startswith("data/theaurorian/structure/"):
        return "structure"
    if path.startswith(("data/c/tags/", "data/minecraft/tags/", "data/curios/tags/", "data/theaurorian/tags/")):
        return "tags"
    if path.startswith("data/theaurorian/worldgen/"):
        return "worldgen"
    if path.startswith("data/theaurorian/enchantment/"):
        return "enchantment"
    if path.startswith("data/theaurorian/curios/"):
        return "curios"
    if path.startswith("assets/theaurorian/textures/"):
        return "textures"
    if path.startswith("assets/theaurorian/blockstates/"):
        return "blockstates"
    if path.startswith("assets/theaurorian/models/"):
        return "models"
    if path.startswith("assets/"):
        return "assets_other"
    return "data_other"


def legacy_recipe_files(tree: Path) -> list[str]:
    """1.21.1 中遗留的 inactive data/theaurorian/recipes/** 文件（信息用途）。"""
    found: list[str] = []
    for base in (tree / "src" / "main" / "resources", tree / "src" / "generated" / "resources"):
        root = base / "data" / "theaurorian" / "recipes"
        if root.is_dir():
            for path in sorted(root.rglob("*")):
                if path.is_file():
                    found.append(rel_posix(path, root))
    return sorted(set(found))


def check_resource_paths(selected: list[str], allowlist: list[dict[str, Any]]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    manifests: dict[str, set[str]] = {}
    raw_counts: dict[str, dict[str, int]] = {}
    for ver in selected:
        files, counts = collect_source_files(VERSION_DIRS[ver], ver)
        manifests[ver] = set(files)
        raw_counts[ver] = counts
    all_paths = sorted(set().union(*manifests.values())) if manifests else []
    details: dict[str, Any] = {
        "normalized_path_counts": {v: len(manifests[v]) for v in selected},
        "source_file_counts": raw_counts,
        "excluded": ["src/generated/resources/.cache/**", "pack.mcmeta/META-INF 等非 data/assets 元数据"],
        "normalization": [
            "data/theaurorian/{recipes,loot_tables,advancements,structures} -> 单数",
            "任何 tags/{items,blocks} -> tags/{item,block}",
            "data/forge/tags -> data/c/tags（仅路径比较；命名空间布局另检）",
            "1.21.1 legacy data/theaurorian/recipes 合并进 recipe 归一化路径（保持与旧线可比较）",
        ],
        "legacy_recipes": {},
        "differences": [],
        "category_summary": {},
    }
    if "1.21.1" in selected:
        legacy = legacy_recipe_files(VERSION_DIRS["1.21.1"])
        details["legacy_recipes"] = {
            "version": "1.21.1",
            "count": len(legacy),
            "files": legacy,
            "note": "inactive legacy 目录；validate_resources.py 的 recipes 统计不包含它",
        }
        if len(legacy) != 26:
            warnings.append(f"1.21.1 legacy recipes 目录文件数为 {len(legacy)}，基线为 26")

    if len(selected) >= 2:
        for path in all_paths:
            actual_presence = [v for v in selected if path in manifests[v]]
            if len(actual_presence) == len(selected):
                continue
            entry = find_allowlist_entry(
                allowlist,
                "resources.normalized_paths",
                path,
                selected,
                actual_presence,
            )
            category = resource_category(path)
            details["differences"].append(
                {
                    "path": path,
                    "category": category,
                    "present_in": actual_presence,
                    "allowlisted": entry is not None,
                    "allowlist_id": entry["id"] if entry else None,
                }
            )
            if entry is None:
                issues.append(
                    f"资源路径差异未登记：{path} 存在于 {actual_presence}（类别 {category}）"
                )

    summary_map: dict[str, dict[str, int]] = {}
    for diff in details["differences"]:
        cat = diff["category"]
        row = summary_map.setdefault(cat, {"allowed": 0, "unexpected": 0, "total": 0})
        row["total"] += 1
        if diff["allowlisted"]:
            row["allowed"] += 1
        else:
            row["unexpected"] += 1
    details["category_summary"] = summary_map

    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    if status == "WARN":
        status = "PASS"
    summary = (
        f"归一化路径数 {details['normalized_path_counts']}；"
        f"已登记差异 {sum(1 for d in details['differences'] if d['allowlisted'])} / "
        f"{len(details['differences'])}，未登记 {len(issues)}"
    )
    add_check(
        "resources.normalized_paths",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def check_tags_namespace(selected: list[str]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    details: dict[str, Any] = {"versions": {}}
    for ver in selected:
        tree = VERSION_DIRS[ver]
        found: dict[str, dict[str, int]] = {}
        for ns in ("forge", "c"):
            total = 0
            for base in (tree / "src" / "main" / "resources", tree / "src" / "generated" / "resources"):
                root = base / "data" / ns / "tags"
                if root.is_dir():
                    total += sum(1 for p in root.rglob("*") if p.is_file())
            found[ns] = {"file_count": total, "present": total > 0}
        expected = {"forge": ver in ("1.19.2", "1.20.1"), "c": ver == "1.21.1"}
        details["versions"][ver] = {"observed": found, "expected": expected}
        for ns in ("forge", "c"):
            if found[ns]["present"] != expected[ns]:
                issues.append(
                    f"{ver}: 标签命名空间 data/{ns}/tags 存在性={found[ns]['present']}，期望={expected[ns]}"
                )
    status = "FAIL" if issues else "PASS"
    summary = "；".join(
        f"{v}: forge={details['versions'][v]['observed']['forge']['file_count']} "
        f"c={details['versions'][v]['observed']['c']['file_count']}"
        for v in selected
    )
    add_check(
        "resources.tags_namespace",
        status,
        summary,
        details=details,
        issues=issues,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def collect_blockstates(tree: Path) -> dict[str, str]:
    result: dict[str, str] = {}
    for base in (tree / "src" / "main" / "resources", tree / "src" / "generated" / "resources"):
        root = base / "assets" / "theaurorian" / "blockstates"
        if not root.is_dir():
            continue
        for path in sorted(root.rglob("*.json")):
            rel = rel_posix(path, root)
            result[rel] = md5_file(path)
    return result


def check_blockstates(selected: list[str]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    maps = {v: collect_blockstates(VERSION_DIRS[v]) for v in selected}
    all_paths = set().union(*(set(m) for m in maps.values())) if maps else set()
    mismatches: list[str] = []
    for path in sorted(all_paths):
        present = [v for v in selected if path in maps[v]]
        if len(present) != len(selected):
            issues.append(f"blockstate 路径缺失/多出：{path}（存在：{present}）")
            continue
        hashes = {maps[v][path] for v in selected}
        if len(hashes) > 1:
            mismatches.append(path)
            issues.append(f"blockstate md5 不一致：{path}（{ {v: maps[v][path] for v in selected} }）")
    details = {
        "counts": {v: len(maps[v]) for v in selected},
        "common_paths": len(all_paths) if all(len(maps[v]) == len(all_paths) for v in selected) else None,
        "md5_mismatches": mismatches,
        "baseline": 107,
    }
    status = "FAIL" if issues else "PASS"
    summary = f"blockstate 数量 {details['counts']}，公共路径 md5 一致" if not issues else f"发现 {len(issues)} 个 blockstate 问题"
    add_check(
        "resources.blockstates",
        status,
        summary,
        details=details,
        issues=issues,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def collect_textures(tree: Path) -> dict[str, str]:
    result: dict[str, str] = {}
    for base in (tree / "src" / "main" / "resources", tree / "src" / "generated" / "resources"):
        root = base / "assets" / "theaurorian" / "textures"
        if not root.is_dir():
            continue
        for path in sorted(root.rglob("*.png")):
            rel = rel_posix(path, root)
            result[rel] = md5_file(path)
    return result


def check_textures(selected: list[str]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    maps = {v: collect_textures(VERSION_DIRS[v]) for v in selected}
    all_paths = set().union(*(set(m) for m in maps.values())) if maps else set()
    common = sorted(p for p in all_paths if all(p in maps[v] for v in selected))
    mismatches: list[str] = []
    for path in common:
        hashes = {maps[v][path] for v in selected}
        if len(hashes) > 1:
            mismatches.append(path)
            issues.append(f"贴图 md5 不一致：{path}（{ {v: maps[v][path] for v in selected} }）")
    non_common = [
        {"path": p, "present_in": [v for v in selected if p in maps[v]]}
        for p in sorted(all_paths)
        if not all(p in maps[v] for v in selected)
    ]
    details = {
        "png_counts": {v: len(maps[v]) for v in selected},
        "common_png_count": len(common),
        "md5_mismatches": mismatches,
        "non_common_paths": non_common,
        "note": "非公共路径差异由 resources.normalized_paths 对照 allowlist 检查",
    }
    status = "FAIL" if issues else "PASS"
    summary = f"PNG 数量 {details['png_counts']}，公共 {len(common)} 个 md5 一致；非公共路径 {len(non_common)} 条"
    add_check(
        "resources.textures",
        status,
        summary,
        details=details,
        issues=issues,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def structure_dir_for(tree: Path) -> Path:
    # 1.21.1 用单数 structure/，旧线用复数 structures/；按实际存在的目录定位。
    candidates = [
        tree / "src" / "main" / "resources" / "data" / "theaurorian" / "structure",
        tree / "src" / "main" / "resources" / "data" / "theaurorian" / "structures",
    ]
    for candidate in candidates:
        if candidate.is_dir():
            return candidate
    return candidates[0] if tree == ROOT else candidates[1]


def inspect_nbt_structure(path: Path) -> dict[str, Any]:
    root, raw = parse_structure_nbt(path)
    bad_properties: list[str] = []
    for node in walk_nbt(root):
        if node.kind == "compound":
            for key, value in node.value.items():
                if key == "Properties" and value.kind == "compound":
                    for pk, pv in value.value.items():
                        if pv.kind != "string":
                            bad_properties.append(f"Properties.{pk}={pv.kind}")
    be_ids: Counter[str] = Counter()
    id_strings: Counter[str] = Counter()
    blocks = root.value.get("blocks")
    if blocks is not None and blocks.kind == "list":
        for block in blocks.value:
            if block.kind != "compound":
                continue
            nbt = block.value.get("nbt")
            if nbt is None or nbt.kind != "compound":
                continue
            bid = nbt.value.get("id")
            if bid is not None and bid.kind == "string":
                be_ids[bid.value] += 1
            for node in walk_nbt(nbt):
                if node.kind == "compound":
                    vid = node.value.get("id")
                    if vid is not None and vid.kind == "string":
                        id_strings[vid.value] += 1
    return {
        "raw_sha256": sha256_bytes(raw),
        "bad_properties": bad_properties,
        "be_ids": dict(be_ids),
        "id_strings": dict(id_strings),
    }


def check_structures(selected: list[str]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    details: dict[str, Any] = {"versions": {}}
    raw_hashes: dict[str, dict[str, str]] = {}
    for ver in selected:
        tree = VERSION_DIRS[ver]
        struct_dir = structure_dir_for(tree)
        vd: dict[str, Any] = {"dir": str(struct_dir), "expected_count": STRUCTURE_COUNT_BASELINE}
        details["versions"][ver] = vd
        if not struct_dir.is_dir():
            issues.append(f"{ver}: 结构目录不存在：{struct_dir}")
            continue
        files = sorted(struct_dir.rglob("*.nbt"))
        vd["count"] = len(files)
        distribution: Counter[str] = Counter()
        for path in files:
            rel = rel_posix(path, struct_dir)
            parts = rel.split("/")
            distribution[parts[0] if len(parts) > 1 else "_root"] += 1
        vd["folder_distribution"] = dict(sorted(distribution.items()))
        vd["folder_baseline"] = STRUCTURE_FOLDER_BASELINE
        if len(files) != STRUCTURE_COUNT_BASELINE:
            issues.append(f"{ver}: 结构数量 {len(files)}，基线 {STRUCTURE_COUNT_BASELINE}")
        if dict(distribution) != STRUCTURE_FOLDER_BASELINE:
            issues.append(
                f"{ver}: 结构文件夹分布 {dict(sorted(distribution.items()))} 与基线 {STRUCTURE_FOLDER_BASELINE} 不一致"
            )

        # 复用各树自带的 Properties 扫描脚本（只读）；必须从各树 cwd 执行。
        scan_script = tree / "scripts" / "scan_structure_property_types.py"
        if not scan_script.is_file():
            issues.append(f"{ver}: 缺少 scripts/scan_structure_property_types.py")
        else:
            cp = run_cmd(
                [sys.executable, "scripts/scan_structure_property_types.py", str(struct_dir)],
                cwd=tree,
                env=py_env(),
            )
            scan_stdout = (cp.stdout or "").strip()
            vd["scan_exit_code"] = cp.returncode
            m = re.search(
                r"SUMMARY\s+files=(\d+)\s+nonstring_palette_props=(\d+)\s+non_byte=(\d+)\s+files_touched=(\d+)\s+apply=(True|False)",
                scan_stdout,
            )
            if cp.returncode != 0 or not m:
                issues.append(f"{ver}: scan_structure_property_types.py 失败（exit={cp.returncode}）")
                vd["scan_output"] = scan_stdout
            else:
                summary = {
                    "files": int(m.group(1)),
                    "nonstring_palette_props": int(m.group(2)),
                    "non_byte": int(m.group(3)),
                    "files_touched": int(m.group(4)),
                    "apply": m.group(5) == "True",
                }
                vd["scan_summary"] = summary
                if summary["files"] != STRUCTURE_COUNT_BASELINE:
                    issues.append(f"{ver}: scan 脚本扫描到 {summary['files']} 个文件，基线 {STRUCTURE_COUNT_BASELINE}")
                if summary["nonstring_palette_props"] != 0:
                    issues.append(f"{ver}: scan 发现 {summary['nonstring_palette_props']} 个非字符串 palette Properties")
                if summary["non_byte"] != 0:
                    issues.append(f"{ver}: scan 发现 {summary['non_byte']} 个 non_byte 属性")
                if summary["files_touched"] != 0 or summary["apply"]:
                    issues.append(f"{ver}: scan 脚本在只读模式下报告了修改（files_touched/apply）")

        bad_properties: list[str] = []
        be_ids: Counter[str] = Counter()
        id_strings: Counter[str] = Counter()
        parse_errors: list[str] = []
        raw_hashes[ver] = {}
        for path in files:
            rel = rel_posix(path, struct_dir)
            try:
                info = inspect_nbt_structure(path)
            except Exception as exc:  # noqa: BLE001
                parse_errors.append(f"{rel}: {exc}")
                continue
            raw_hashes[ver][rel] = info["raw_sha256"]
            bad_properties.extend(f"{rel}: {x}" for x in info["bad_properties"])
            be_ids.update(info["be_ids"])
            id_strings.update(info["id_strings"])
        vd["bad_properties_count"] = len(bad_properties)
        vd["be_ids"] = dict(sorted(be_ids.items()))
        vd["id_strings"] = dict(sorted(id_strings.items()))
        vd["mob_spawner_be_count"] = be_ids.get("minecraft:mob_spawner", 0)
        vd["spawner_error_id_count"] = id_strings.get("minecraft:spawner", 0)
        vd["parse_errors"] = parse_errors
        if parse_errors:
            issues.append(f"{ver}: NBT 解析失败 {len(parse_errors)} 个：{parse_errors[:3]}")
        if bad_properties:
            issues.append(f"{ver}: 发现 {len(bad_properties)} 个非字符串 Properties：{bad_properties[:5]}")
        if id_strings.get("minecraft:spawner", 0):
            issues.append(
                f"{ver}: 发现 {id_strings['minecraft:spawner']} 个错误 spawner id 'minecraft:spawner'"
                "（BE id 应为 minecraft:mob_spawner）"
            )
        vd["raw_sha256_count"] = len(raw_hashes[ver])

    # 仅作信息：NBT 二进制不做逐字节 PASS/FAIL 比较。
    raw_diff_files: list[str] = []
    if len(selected) >= 2:
        common_paths = set.intersection(
            *(set(raw_hashes.get(v, {}).keys()) for v in selected)
        ) if selected else set()
        for rel in sorted(common_paths):
            if len({raw_hashes[v][rel] for v in selected}) > 1:
                raw_diff_files.append(rel)
    details["raw_binary_diff_files_count"] = len(raw_diff_files)
    details["raw_binary_compare"] = "informational only; 不做逐字节失败判断"
    details["raw_binary_diff_files_sample"] = raw_diff_files[:10]

    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    if status == "WARN":
        status = "PASS"
    summary_bits = []
    for ver in selected:
        vd = details["versions"].get(ver, {})
        summary_bits.append(
            f"{ver}: files={vd.get('count')} bad_props={vd.get('bad_properties_count')} "
            f"mob_spawner={vd.get('mob_spawner_be_count')} error_spawner_id={vd.get('spawner_error_id_count')}"
        )
    summary = "；".join(summary_bits) + f"；（信息）raw 二进制差异 {len(raw_diff_files)} 个文件"
    add_check(
        "structures.semantics",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def check_git_provenance(selected: list[str], allowlist: list[dict[str, Any]]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    details: dict[str, Any] = {"repo_root": str(ROOT), "checks": {}}
    allowed_paths_total = 0
    nested = [v for v in selected if v in GIT_PROVENANCE]
    if not nested:
        add_check(
            "git.provenance",
            "SKIP",
            "所选版本不包含嵌套快照（1.19.2/1.20.1），跳过 git 溯源",
            details=details,
            duration_ms=int((time.monotonic() - t0) * 1000),
        )
        return
    top = run_cmd(["git", "-C", str(ROOT), "rev-parse", "--is-inside-work-tree"])
    if top.returncode != 0 or top.stdout.strip() != "true":
        warnings.append("git 不可用或当前目录不在 git 仓库中，跳过溯源检查")
        details["reason"] = "git unavailable"
        add_check(
            "git.provenance",
            "WARN",
            "git 不可用或不在 git 仓库，跳过溯源检查",
            details=details,
            warnings=warnings,
            duration_ms=int((time.monotonic() - t0) * 1000),
        )
        return
    for ver in nested:
        rev = GIT_PROVENANCE[ver]
        vd: dict[str, Any] = {"rev": rev}
        details["checks"][ver] = vd
        exists = run_cmd(["git", "-C", str(ROOT), "cat-file", "-e", f"{rev}^{{commit}}"])
        if exists.returncode != 0:
            vd["status"] = "SKIP"
            warnings.append(f"{ver}: git 对象 {rev} 不存在（fresh clone 场景），跳过")
            continue
        expected_cp = run_cmd(["git", "-C", str(ROOT), "rev-parse", "--verify", f"{rev}^{{tree}}"])
        actual_cp = run_cmd(
            ["git", "-C", str(ROOT), "rev-parse", "--verify", f"HEAD:versions/{ver}"]
        )
        expected = expected_cp.stdout.strip()
        actual = actual_cp.stdout.strip()
        vd["expected_tree"] = expected
        vd["actual_tree"] = actual
        if expected_cp.returncode != 0 or actual_cp.returncode != 0:
            vd["status"] = "FAIL"
            issues.append(f"{ver}: git 溯源树对象解析失败（expected rc={expected_cp.returncode}, actual rc={actual_cp.returncode}）")
        elif expected != actual:
            diff_cp = run_cmd(
                [
                    "git",
                    "-C",
                    str(ROOT),
                    "diff",
                    "--name-only",
                    "--no-renames",
                    expected,
                    actual,
                ]
            )
            if diff_cp.returncode != 0:
                vd["status"] = "FAIL"
                issues.append(
                    f"{ver}: git diff 计算差异路径失败（rc={diff_cp.returncode}）：{diff_cp.stderr.strip()}"
                )
            else:
                changed_paths = [
                    line.strip()
                    for line in diff_cp.stdout.splitlines()
                    if line.strip()
                ]
                allowed_paths: list[str] = []
                unregistered_paths: list[str] = []
                allowed_ids: list[str] = []
                for changed in changed_paths:
                    matches = [
                        e
                        for e in allowlist
                        if e["check"] == "git.provenance"
                        and e["path"] == changed
                        and ver in e["versions"]
                    ]
                    if len(matches) == 1:
                        allowed_paths.append(changed)
                        allowed_ids.append(matches[0]["id"])
                        USED_ALLOWLIST_IDS.add(matches[0]["id"])
                    else:
                        unregistered_paths.append(changed)
                vd["changed_paths"] = changed_paths
                vd["allowed_paths"] = allowed_paths
                vd["unregistered_paths"] = unregistered_paths
                vd["allowed_ids"] = allowed_ids
                allowed_paths_total += len(allowed_paths)
                if unregistered_paths:
                    vd["status"] = "FAIL"
                    issues.append(
                        f"{ver}: HEAD:versions/{ver} 与 {rev}^{{tree}} 存在未登记的差异路径："
                        + "、".join(unregistered_paths)
                        + f"（{actual} != {expected}）"
                    )
                else:
                    vd["status"] = "PASS"
        else:
            vd["status"] = "PASS"
        if vd["status"] == "PASS":
            vd.setdefault("changed_paths", [])
            vd.setdefault("allowed_paths", [])
            vd.setdefault("unregistered_paths", [])
            vd.setdefault("allowed_ids", [])
    details["allowed_paths_total"] = allowed_paths_total
    summary = (
        f"嵌套快照 git 溯源：{len(nested)} 个版本；已登记差异路径 {allowed_paths_total}；"
        f"issues={len(issues)}, warnings={len(warnings)}"
    )
    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    add_check(
        "git.provenance",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def jar_mod_version(tree: Path) -> str:
    text = (tree / "gradle.properties").read_text(encoding="utf-8", errors="replace")
    for line in text.splitlines():
        if line.startswith("mod_version="):
            return line.split("=", 1)[1].strip()
    return ""


def metadata_path_for(ver: str) -> str:
    return "META-INF/neoforge.mods.toml" if ver == "1.21.1" else "META-INF/mods.toml"


def check_jars(selected: list[str]) -> None:
    t0 = time.monotonic()
    issues: list[str] = []
    warnings: list[str] = []
    details: dict[str, Any] = {"versions": {}}
    for ver in selected:
        tree = VERSION_DIRS[ver]
        vd: dict[str, Any] = {"tree": str(tree)}
        details["versions"][ver] = vd
        mod_version = jar_mod_version(tree)
        vd["mod_version"] = mod_version
        if not mod_version:
            issues.append(f"{ver}: 无法从 gradle.properties 读取 mod_version")
            continue
        expected_jar = tree / "build" / "libs" / f"theaurorian-{mod_version}.jar"
        jar_path = expected_jar if expected_jar.is_file() else None
        if jar_path is None:
            libs = tree / "build" / "libs"
            candidates = []
            if libs.is_dir():
                for candidate in sorted(libs.glob("*.jar")):
                    if candidate.name.endswith(("-sources.jar", "-dev.jar", "-javadoc.jar")):
                        continue
                    if mod_version in candidate.name:
                        candidates.append(candidate)
            if len(candidates) == 1:
                jar_path = candidates[0]
                warnings.append(f"{ver}: 预期 jar 不存在，回退使用 {jar_path.name}")
            elif len(candidates) > 1:
                jar_path = candidates[0]
                warnings.append(f"{ver}: 预期 jar 不存在，回退候选多个，取 {jar_path.name}：{[c.name for c in candidates]}")
            else:
                issues.append(f"{ver}: 未找到 build/libs 下的 jar（期望 {expected_jar.name}）")
                continue
        vd["jar"] = str(jar_path)
        vd["jar_size"] = jar_path.stat().st_size
        vd["jar_sha256"] = sha256_file(jar_path)
        if mod_version not in jar_path.name:
            issues.append(f"{ver}: jar 文件名 {jar_path.name} 不包含 mod_version {mod_version}")
        try:
            with zipfile.ZipFile(jar_path, "r") as zf:
                names = zf.namelist()
                bad_entry = zf.testzip()
                vd["entry_count"] = len(names)
                vd["file_entry_count"] = sum(1 for n in names if not n.endswith("/"))
                vd["unique_entry_count"] = len(set(names))
                dups = sorted(n for n, c in Counter(names).items() if c > 1)
                vd["duplicate_entries"] = dups[:20]
                vd["duplicate_count"] = len(dups)
                pyc_entries = sorted(
                    n for n in names
                    if n.endswith((".pyc", ".pyo")) or "__pycache__" in n.split("/")
                )
                vd["pyc_entries"] = pyc_entries[:20]
                vd["pyc_count"] = len(pyc_entries)
                if bad_entry is not None:
                    issues.append(f"{ver}: jar testzip 发现损坏条目：{bad_entry}")
                if dups:
                    issues.append(f"{ver}: jar 含 {len(dups)} 个重复条目：{dups[:5]}")
                if pyc_entries:
                    issues.append(f"{ver}: jar 含 {len(pyc_entries)} 个 Python 字节码条目：{pyc_entries[:5]}")
                meta_path = metadata_path_for(ver)
                vd["metadata_path"] = meta_path
                try:
                    meta_text = zf.read(meta_path).decode("utf-8", errors="replace")
                except KeyError:
                    meta_text = ""
                    issues.append(f"{ver}: jar 缺少 {meta_path}")
                if meta_text:
                    mod_id_ok = False
                    version_value: str | None = None
                    parsed = False
                    if tomllib is not None:
                        try:
                            obj = tomllib.loads(meta_text)
                            mods = obj.get("mods", [])
                            if isinstance(mods, list):
                                for m in mods:
                                    if isinstance(m, dict) and m.get("modId") == "theaurorian":
                                        mod_id_ok = True
                                        version_value = str(m.get("version", ""))
                                        break
                            parsed = True
                        except Exception as exc:  # noqa: BLE001
                            vd["toml_error"] = str(exc)
                    if not parsed:
                        mod_id_ok = bool(re.search(r'^\s*modId\s*=\s*"theaurorian"', meta_text, re.M))
                        m = re.search(r'^\s*version\s*=\s*"([^"]*)"', meta_text, re.M)
                        version_value = m.group(1) if m else None
                    vd["metadata_mod_id_ok"] = mod_id_ok
                    vd["metadata_version"] = version_value
                    if not mod_id_ok:
                        issues.append(f"{ver}: {meta_path} 未找到 modId=theaurorian")
                    if version_value != mod_version:
                        issues.append(
                            f"{ver}: {meta_path} version={version_value!r} 与 mod_version={mod_version!r} 不一致"
                        )
                else_path = "META-INF/mods.toml" if meta_path.endswith("neoforge.mods.toml") else "META-INF/neoforge.mods.toml"
                vd["other_metadata_present"] = else_path in names
        except (zipfile.BadZipFile, OSError) as exc:
            issues.append(f"{ver}: 无法读取 jar {jar_path}: {exc}")

    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    if status == "WARN":
        status = "PASS"
    summary_bits = []
    for ver in selected:
        vd = details["versions"].get(ver, {})
        if vd.get("jar"):
            summary_bits.append(
                f"{ver}: {Path(vd['jar']).name} entries={vd.get('entry_count')} "
                f"dups={vd.get('duplicate_count')} pyc={vd.get('pyc_count')} "
                f"meta={vd.get('metadata_path')} version={vd.get('metadata_version')}"
            )
    summary = "；".join(summary_bits) if summary_bits else "未找到可检查的 jar"
    add_check(
        "jars.metadata",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
        duration_ms=int((time.monotonic() - t0) * 1000),
    )


def check_allowlist_usage(
    selected: list[str], allowlist: list[dict[str, Any]], strict: bool
) -> None:
    active = [e for e in allowlist if entry_active(e, selected)]
    inactive = [e for e in allowlist if not entry_active(e, selected)]
    unused_active = [e for e in active if e["id"] not in USED_ALLOWLIST_IDS]
    inactive_ids = [e["id"] for e in inactive]
    issues: list[str] = []
    warnings: list[str] = []
    if unused_active:
        msg = f"所选版本下生效但未被检查使用的 allowlist 条目 {len(unused_active)} 条：{[e['id'] for e in unused_active[:10]]}"
        if strict:
            issues.append(msg)
        else:
            warnings.append(msg + "（使用 --strict-allowlist 可将其视为失败）")
    status = "FAIL" if issues else ("WARN" if warnings else "PASS")
    details = {
        "total_entries": len(allowlist),
        "active_entries": len(active),
        "used_entries": len(USED_ALLOWLIST_IDS),
        "unused_active": [e["id"] for e in unused_active],
        "not_evaluated_in_selected_versions": inactive_ids,
        "strict": strict,
        "used_ids": sorted(USED_ALLOWLIST_IDS),
    }
    summary = (
        f"entries={len(allowlist)} active={len(active)} used={len(USED_ALLOWLIST_IDS)} "
        f"unused_active={len(unused_active)} inactive={len(inactive)} strict={strict}"
    )
    add_check(
        "allowlist.usage",
        status,
        summary,
        details=details,
        issues=issues,
        warnings=warnings,
    )


# ---------------------------------------------------------------------------
# 报告输出
# ---------------------------------------------------------------------------


def status_rank(status: str) -> int:
    return {"FAIL": 0, "WARN": 1, "PASS": 2, "SKIP": 3}.get(status, 4)


def render_markdown(report: dict[str, Any]) -> str:
    lines: list[str] = []
    lines.append("# TheAurorian 跨版本内容一致性验证报告")
    lines.append("")
    lines.append(f"- 生成时间：{report['generated_at']}")
    lines.append(f"- 仓库根：`{report['root']}`")
    lines.append(f"- 所选版本：{', '.join(report['versions'])}")
    lines.append(f"- 总体结果：**{report['overall']}**（退出码 {report['exit_code']}）")
    lines.append(f"- Allowlist：`{report['allowlist_path']}`；strict={report['strict_allowlist']}；"
                 f"entries={report['allowlist_summary'].get('total_entries', 'n/a')}")
    lines.append("")
    lines.append("## 检查结果")
    lines.append("")
    lines.append("| 检查项 | 状态 | 摘要 |")
    lines.append("| --- | --- | --- |")
    for chk in report["checks"]:
        summary = str(chk["summary"]).replace("|", "\\|").replace("\n", " ")
        lines.append(f"| `{chk['id']}` | {chk['status']} | {summary} |")
    lines.append("")

    # validate_resources 基线表
    vcheck = next((c for c in report["checks"] if c["id"] == "validate_resources"), None)
    if vcheck and vcheck.get("details", {}).get("baseline_rows"):
        lines.append("## validate_resources 统计基线")
        lines.append("")
        vers = report["versions"]
        header = "| 统计项 | " + " | ".join(vers) + " |"
        lines.append(header)
        lines.append("| --- | " + " | ".join("---" for _ in vers) + " |")
        for key, row in vcheck["details"]["baseline_rows"].items():
            cells = []
            for v in vers:
                item = row.get(v, {})
                obs = item.get("observed")
                ref = item.get("reference")
                mark = "=" if item.get("match") else "≠"
                cells.append(f"{obs} ({mark} {ref})")
            lines.append(f"| `{key}` | " + " | ".join(cells) + " |")
        lines.append("")
        lines.append("说明：`=` 表示与登记基线一致，`≠` 仅为提示（不作为硬失败条件）。")
        lines.append("")

    # 资源路径差异分类表
    rcheck = next((c for c in report["checks"] if c["id"] == "resources.normalized_paths"), None)
    if rcheck and rcheck.get("details", {}).get("category_summary"):
        lines.append("## 资源路径差异分类")
        lines.append("")
        lines.append("| 类别 | 已登记 | 未登记 | 总数 |")
        lines.append("| --- | ---: | ---: | ---: |")
        for cat, row in sorted(rcheck["details"]["category_summary"].items()):
            lines.append(f"| {cat} | {row['allowed']} | {row['unexpected']} | {row['total']} |")
        lines.append("")
        legacy = rcheck["details"].get("legacy_recipes", {})
        if legacy:
            lines.append(
                f"1.21.1 legacy `data/theaurorian/recipes/` 文件数：{legacy.get('count')}（inactive tconstruct 死数据，"
                "归一化路径比较时并入 recipe；详见 report.json）。"
            )
            lines.append("")

    # 结构 NBT
    scheck = next((c for c in report["checks"] if c["id"] == "structures.semantics"), None)
    if scheck and scheck.get("details", {}).get("versions"):
        lines.append("## 结构 NBT 语义门禁")
        lines.append("")
        lines.append("| 版本 | 数量 | 分布基线 | non-string Properties | mob_spawner BE | 错误 spawner id | scan exit |")
        lines.append("| --- | ---: | --- | ---: | ---: | ---: | ---: |")
        for v in report["versions"]:
            vd = scheck["details"]["versions"].get(v, {})
            lines.append(
                f"| {v} | {vd.get('count')} | {'OK' if vd.get('folder_distribution') == vd.get('folder_baseline') else 'MISMATCH'} | "
                f"{vd.get('bad_properties_count')} | {vd.get('mob_spawner_be_count')} | "
                f"{vd.get('spawner_error_id_count')} | {vd.get('scan_exit_code')} |"
            )
        lines.append("")
        lines.append(
            f"（信息）NBT raw 二进制差异文件数：{scheck['details'].get('raw_binary_diff_files_count')}；"
            "NBT 二进制不做逐字节失败比较。"
        )
        lines.append("")

    # jar
    jcheck = next((c for c in report["checks"] if c["id"] == "jars.metadata"), None)
    if jcheck and jcheck.get("details", {}).get("versions"):
        lines.append("## Jar 产物校验")
        lines.append("")
        lines.append("| 版本 | jar | 条目 | 重复 | .pyc | 元数据 | metadata version |")
        lines.append("| --- | --- | ---: | ---: | ---: | --- | --- |")
        for v in report["versions"]:
            vd = jcheck["details"]["versions"].get(v, {})
            if not vd.get("jar"):
                lines.append(f"| {v} | （缺失） | | | | | |")
                continue
            lines.append(
                f"| {v} | `{vd.get('jar')}` | {vd.get('entry_count')} | {vd.get('duplicate_count')} | "
                f"{vd.get('pyc_count')} | `{vd.get('metadata_path')}` | {vd.get('metadata_version')} |"
            )
        lines.append("")

    # 问题与警告
    all_issues: list[tuple[str, str]] = []
    all_warnings: list[tuple[str, str]] = []
    for chk in report["checks"]:
        for issue in chk.get("issues", []):
            all_issues.append((chk["id"], issue))
        for warning in chk.get("warnings", []):
            all_warnings.append((chk["id"], warning))
    if all_issues:
        lines.append("## 失败项")
        lines.append("")
        for cid, issue in all_issues:
            lines.append(f"- `{cid}`：{issue}")
        lines.append("")
    if all_warnings:
        lines.append("## 警告 / 跳过说明")
        lines.append("")
        for cid, warning in all_warnings:
            lines.append(f"- `{cid}`：{warning}")
        lines.append("")
    return "\n".join(lines) + "\n"


def write_reports(report: dict[str, Any], report_dir: Path) -> tuple[Path, Path]:
    report_dir.mkdir(parents=True, exist_ok=True)
    json_path = report_dir / "report.json"
    md_path = report_dir / "report.md"
    json_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    md_path.write_text(render_markdown(report), encoding="utf-8")
    return json_path, md_path


# ---------------------------------------------------------------------------
# 主流程
# ---------------------------------------------------------------------------


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="verify-content.py",
        description=(
            "TheAurorian 跨版本内容一致性静态验证（只读）。"
            "默认检查所选版本（默认全部三版本），不调用 Gradle。"
        ),
        epilog=(
            "退出码：0 全部通过；1 存在失败项；2 参数错误。\n"
            "报告默认写入 /tmp/aurorian-multiversion-verify/report.{json,md}。"
        ),
    )
    parser.add_argument(
        "--versions",
        nargs="+",
        metavar="VERSION",
        help="要验证的版本子集（可逗号分隔）：1.19.2 1.20.1 1.21.1；默认全部",
    )
    parser.add_argument(
        "--report-dir",
        type=Path,
        default=DEFAULT_REPORT_DIR,
        help=f"报告输出目录（默认 {DEFAULT_REPORT_DIR}）",
    )
    parser.add_argument(
        "--jars",
        action="store_true",
        help="额外检查三树 build/libs/*.jar 存在、元数据版本一致、无重复条目、无 .pyc",
    )
    parser.add_argument(
        "--strict-allowlist",
        action="store_true",
        help="当前所选版本下生效但未被使用的 allowlist 条目视为失败",
    )
    return parser


def parse_versions(parser: argparse.ArgumentParser, tokens: list[str] | None) -> list[str]:
    if not tokens:
        return list(DEFAULT_VERSIONS)
    result: list[str] = []
    for token in tokens:
        for part in token.split(","):
            part = part.strip()
            if not part:
                continue
            if part not in VERSION_DIRS:
                parser.error(f"未知版本：{part}（可选：{', '.join(ALL_VERSIONS)}）")
            if part not in result:
                result.append(part)
    if not result:
        parser.error("--versions 不能为空")
    return result


def main(argv: list[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    selected = parse_versions(parser, args.versions)
    started_at = datetime.now(timezone.utc).astimezone().isoformat(timespec="seconds")

    issues_pre: list[str] = []
    allowlist: list[dict[str, Any]] = []
    try:
        allowlist = load_allowlist(ALLOWLIST_PATH)
        add_check(
            "allowlist.load",
            "PASS",
            f"已加载 {len(allowlist)} 条 allowlist 条目；路径无通配符",
            details={"path": str(ALLOWLIST_PATH), "entries": len(allowlist)},
        )
    except Exception as exc:  # noqa: BLE001
        issues_pre.append(f"allowlist 载入失败：{exc}")
        add_check(
            "allowlist.load",
            "FAIL",
            f"allowlist 载入失败：{exc}",
            issues=[f"allowlist 载入失败：{exc}"],
            details={"path": str(ALLOWLIST_PATH)},
        )

    if not issues_pre:
        check_validate_resources(selected)
        check_scripts(selected, allowlist)
        check_lang_keys(selected, allowlist)
        check_resource_paths(selected, allowlist)
        check_tags_namespace(selected)
        check_blockstates(selected)
        check_textures(selected)
        check_structures(selected)
        check_git_provenance(selected, allowlist)
        if args.jars:
            check_jars(selected)
        else:
            add_check(
                "jars.metadata",
                "SKIP",
                "未指定 --jars，跳过 jar 产物校验",
                details={},
            )
        check_allowlist_usage(selected, allowlist, args.strict_allowlist)
    else:
        for check_id in (
            "validate_resources",
            "scripts.consistency",
            "lang.keys",
            "resources.normalized_paths",
            "resources.tags_namespace",
            "resources.blockstates",
            "resources.textures",
            "structures.semantics",
            "git.provenance",
            "jars.metadata",
            "allowlist.usage",
        ):
            add_check(check_id, "SKIP", "allowlist 载入失败，未执行")

    # 总体状态
    overall = "FAIL" if any(c["status"] == "FAIL" for c in CHECKS) else "PASS"
    exit_code = 0 if overall == "PASS" else 1

    allowlist_usage = next((c for c in CHECKS if c["id"] == "allowlist.usage"), None)
    report = {
        "schema": 1,
        "generated_at": started_at,
        "root": str(ROOT),
        "versions": selected,
        "allowlist_path": str(ALLOWLIST_PATH),
        "strict_allowlist": args.strict_allowlist,
        "jars_requested": bool(args.jars),
        "overall": overall,
        "exit_code": exit_code,
        "allowlist_summary": (allowlist_usage or {}).get("details", {}),
        "checks": CHECKS,
    }
    try:
        json_path, md_path = write_reports(report, args.report_dir)
    except Exception as exc:  # noqa: BLE001
        print(f"错误：无法写入报告目录 {args.report_dir}: {exc}", file=sys.stderr)
        return 1

    for check in CHECKS:
        print(f"[{check['status']}] {check['id']}: {check['summary']}")
        for issue in check.get("issues", []):
            print(f"    FAIL: {issue}", file=sys.stderr)
        for warning in check.get("warnings", []):
            print(f"    WARN: {warning}", file=sys.stderr)
    print(f"报告：{json_path}")
    print(f"报告：{md_path}")
    print(f"总体结果：{overall}（exit {exit_code}）")
    return exit_code


if __name__ == "__main__":
    raise SystemExit(main())
