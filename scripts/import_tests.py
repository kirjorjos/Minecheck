#!/usr/bin/env python3
"""Vendors every 3.x branch's tests/ tree under versions/tests/<mc>/.

The single tree keeps one node per Minecraft version and loader. Each node already carries the
sources of the branch it was imported from; the lifecycle suites in that branch's tests/ tree are
part of what it shipped, and their scripts and screenshot baselines differ per version even though
the suite set does not. So the branch's tests/ tree is imported beside the nodes, once per Minecraft
version (both loaders on a version ran the same scripts), and node-tests.gradle.kts points each node
at it.

1.21.4 is skipped: the tree's own tests/ is that branch's tree. Run from anywhere:

    python3 scripts/import_tests.py
"""

from __future__ import annotations

import io
import json
import shutil
import subprocess
import tarfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def minecraft_versions() -> list[str]:
    entries = json.loads((ROOT / "versions.json").read_text())["versions"]
    seen: list[str] = []
    for entry in entries:
        parts = entry.split(":")
        if len(parts) != 3:
            continue
        mc = parts[0].rsplit("-", 1)[0]
        if mc != "1.21.4" and mc not in seen:
            seen.append(mc)
    return seen


def import_tests(mc: str) -> None:
    archive = subprocess.run(
        ["git", "archive", "--format=tar", f"origin/{mc}/development", "tests"],
        cwd=ROOT,
        check=True,
        capture_output=True,
    ).stdout
    dest = ROOT / "versions" / "tests" / mc
    if dest.exists():
        shutil.rmtree(dest)
    dest.mkdir(parents=True)

    with tarfile.open(fileobj=io.BytesIO(archive)) as tar:
        members = []
        for member in tar.getmembers():
            _, _, relative = member.name.partition("/")
            if not relative:
                continue
            member.name = relative
            members.append(member)
        tar.extractall(dest, members=members, filter="data")


def main() -> None:
    versions = minecraft_versions()
    for index, mc in enumerate(versions, 1):
        import_tests(mc)
        print(f"[{index}/{len(versions)}] versions/tests/{mc}")
    print(f"imported {len(versions)} Minecraft versions")


if __name__ == "__main__":
    main()
