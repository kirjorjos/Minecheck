#!/usr/bin/env python3
"""Import one version-loader branch into the Stonecutter tree as a self-contained node.

Each node gets its own copy of the sources it shipped with (that branch's common, platform-api and
loader module) plus a build script derived from that branch's own module script. The scripts differ
per version - mapping versions, loader versions, Java level - so generating them from the branch
rather than from a shared template is what keeps old versions buildable.

Usage: scripts/import_node.py <mc-version> <loader>
"""

import json
import os
import re
import shutil
import subprocess
import sys
import tarfile
import tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# Branch names to module project directories, for copying each branch's sources.
SHARED = {
    "common": "src/common",
    "platform-api": "src/platform-api",
}


def git(*args, **kwargs):
    return subprocess.run(["git", *args], cwd=ROOT, check=True, capture_output=True, **kwargs)


def extract_branch(version, dest):
    archive = git("archive", f"origin/{version}/development", "--prefix=branch/")
    path = os.path.join(dest, "branch.tar")
    with open(path, "wb") as handle:
        handle.write(archive.stdout)
    with tarfile.open(path) as tar:
        tar.extractall(dest, filter="data")
    return os.path.join(dest, "branch")


def node_name(version, loader):
    return f"{version}-{loader}"


def dependency_block(path):
    """The body of a module's dependencies { } block, or "" if it has none."""
    if not os.path.exists(path):
        return ""
    with open(path) as handle:
        text = handle.read()
    marker = text.find("dependencies {")
    if marker < 0:
        return ""
    i = text.index("{", marker)
    depth = 0
    start = i + 1
    while i < len(text):
        if text[i] == "{":
            depth += 1
        elif text[i] == "}":
            depth -= 1
            if depth == 0:
                return text[start:i]
        i += 1
    return ""


def block_body(path, name):
    """The body of a `name { }` block in a module script."""
    if not os.path.exists(path):
        return ""
    with open(path) as handle:
        text = handle.read()
    marker = text.find(f"{name} {{")
    if marker < 0:
        return ""
    i = text.index("{", marker)
    depth, start = 0, i + 1
    while i < len(text):
        if text[i] == "{":
            depth += 1
        elif text[i] == "}":
            depth -= 1
            if depth == 0:
                return text[start:i]
        i += 1
    return ""


def version_declarations(path, existing):
    """Single-line `val xVersion = "..."` declarations a module script defines."""
    if not os.path.exists(path):
        return ""
    with open(path) as handle:
        text = handle.read()
    found = []
    for line in text.split("\n"):
        match = re.match(r'^val (\w+) = ".*"$', line)
        if match and f"val {match.group(1)} =" not in existing:
            found.append(line)
    return ("\n".join(found) + "\n") if found else ""


DROPPED_ASSIGNMENTS = (
    "val fabricMain =",
    "val fabricClasses =",
    "val commonOutput =",
    "val platformApiOutput =",
)
SIBLING_MARKERS = ('project(":common")', 'project(":platform-api")', 'project(":fabric-mod")')


def strip_sibling_refs(text):
    """Remove every reference to the shared module projects.

    Their sources are vendored into the node, so the projects must not be touched: a node is
    configured while settings are read, before any of them exists. The statements come in a few
    shapes - a dependency line, a multi-line `val x = project(...)` block, an argument list - so
    each is handled by shape rather than by one broad regex.
    """
    text = text.replace('listOf(project(":common"), project(":platform-api"), project)', "listOf(project)")

    lines = text.split("\n")
    kept = []
    i = 0
    while i < len(lines):
        line = lines[i]
        drop_assignment = line.lstrip().startswith(DROPPED_ASSIGNMENTS) and "files()" not in line
        if not drop_assignment and not any(marker in line for marker in SIBLING_MARKERS):
            kept.append(line)
            i += 1
            continue

        # Drop the assignment this statement belongs to, when it opened on a previous line.
        while kept and kept[-1].rstrip().endswith("="):
            kept.pop()

        # Drop the statement itself, plus every continuation of it: parens still open, or a chained
        # call on the following lines (`.extensions`, `.getByType(..)` and so on).
        depth = line.count("(") - line.count(")")
        i += 1
        while i < len(lines):
            nxt = lines[i]
            chained = nxt.lstrip().startswith(".")
            if depth > 0 or chained:
                depth += nxt.count("(") - nxt.count(")")
                i += 1
                continue
            break

    text = "\n".join(kept)

    # A source dir the module used for its own resources, which the vendored copy replaces.
    text = re.sub(r'^\s*sourceSets\.main\.get\(\)\.resources\.srcDir\(project\.file\("resources"\)\)\n', "", text, flags=re.M)
    return text


def rewrite_script(source, node, loader, extra_dependencies="", extra_declarations="", extra_repositories=""):
    """Turn a branch's module script into a node script.

    The version is injected through the property the script already reads, so mapping and loader
    blocks stay exactly as that branch wrote them.
    """
    text = source

    # The script reads mcVersion from a property; give it the node's version instead.
    text = re.sub(
        r'^val mcVersion = property\("minecraft_version"\) as String$',
        'extra["minecraft_version"] = stonecutter.current.version\nval mcVersion = property("minecraft_version") as String',
        text,
        flags=re.M,
    )

    # Node identity: Stonecutter configures nodes before the root project has a version.
    header = (
        f'group = rootProject.group\n'
        f'version = providers.gradleProperty("minecheck.version").get()\n\n'
        f'// Sources vendored from the {node} branch, so this node builds exactly what shipped.\n'
        f'val nodeRoot = layout.projectDirectory.dir(".")\n'
        f'sourceSets.main.get().java.srcDir(nodeRoot.dir("common/src/main/java"))\n'
        f'sourceSets.main.get().java.srcDir(nodeRoot.dir("platform-api/src/main/java"))\n'
        f'sourceSets.main.get().java.srcDir(nodeRoot.dir("{loader}/src/main/java"))\n'
        f'sourceSets.main.get().java.srcDir(nodeRoot.dir("fabric/src/main/java"))\n'
        f'sourceSets.main.get().resources.srcDir(nodeRoot.dir("{loader}/resources"))\n\n'
        f'// The node compiles its own copy of the shared sources, so the sibling projects are only\n'
        f'val commonOutput = files()\n'
        f'val platformApiOutput = files()\n'
        f'val fabricClasses = files()\n'
        f'// needed for the library dependencies they declare.\n'
    )
    # After the plugins block: imports stay first, and sourceSets needs the java plugin applied.
    plugins_at = text.index("plugins {")
    plugins_end = text.index("\n}", plugins_at) + 3
    text = text[:plugins_end] + "\n" + header + text[plugins_end:]

    # java plugin and the included plugin build: the modules relied on the root's subprojects block
    # and its classpath, neither of which reaches a node.
    text = text.replace("plugins {\n", 'plugins {\n  java\n  id("net.minecheck")\n', 1)
    if text.count('id("net.minecheck")') > 1:
        text = text.replace('id("net.minecheck")\n', "", 1)

    # Repositories the injected dependencies are published to.
    if extra_repositories.strip():
        if "repositories {" in text:
            at = text.index("repositories {") + len("repositories {")
            text = text[:at] + extra_repositories + text[at:]
        else:
            text = text.replace(
                "dependencies {", "repositories {" + extra_repositories + "}\n\ndependencies {", 1
            )

    # Declarations the injected dependencies refer to.
    if extra_declarations.strip():
        text = text.replace("dependencies {", extra_declarations + "\ndependencies {", 1)

    # The shared modules' library dependencies, since their sources are compiled here.
    if extra_dependencies.strip():
        text = text.replace("dependencies {\n", "dependencies {\n" + extra_dependencies, 1)

    # Gradle 9 made SourceSetOutput.resourcesDir read-only; point the copy task at the same place.
    text = re.sub(
        r'sourceSets\.main\.get\(\)\.output\.resourcesDir\s*=\s*\n?\s*layout\.buildDirectory\.dir\("classes/java/main"\)[^\n]*\n',
        'tasks.withType<org.gradle.language.jvm.tasks.ProcessResources>().configureEach {\n'
        '  destinationDirectory.set(layout.buildDirectory.dir("classes/java/main"))\n'
        '}\n',
        text,
    )

    # The dev-tag classifier: node projects are configured before the root sets its extra property.
    text = text.replace(
        'val localDevTag = rootProject.extra["localDevTag"] as Int',
        'val localDevTag =\n  rootProject.providers.provider { (rootProject.extra.properties["localDevTag"] as? Int) ?: 0 }',
    )
    text = text.replace(
        'val localDevTag = rootProject.providers.provider { rootProject.extra["localDevTag"] as Int }',
        'val localDevTag =\n  rootProject.providers.provider { (rootProject.extra.properties["localDevTag"] as? Int) ?: 0 }',
    )
    text = text.replace(
        'archiveClassifier.set(if (localDevTag == 0) "" else "dev-$localDevTag")',
        'archiveClassifier.set(localDevTag.map { if (it == 0) "" else "dev-$it" })',
    )
    text = text.replace(
        'archiveClassifier.set(if (localDevTag.get() == 0) "" else "dev-$localDevTag")',
        'archiveClassifier.set(localDevTag.map { if (it == 0) "" else "dev-$it" })',
    )
    # The licence used to be substituted by the root's cross-project ProcessResources block, which
    # cannot reach a node. Feed it to the branch's own expand() instead, as its first key.
    text = re.sub(
        r"expand\s*\(\s*",
        'expand("licence" to providers.gradleProperty("licence").get(),\n      ',
        text,
    )

    # Shared modules are vendored per node, so no reference to them may survive - including the ones
    # the injected dependency blocks carry.
    return strip_sibling_refs(text)


def main():
    version, loader = sys.argv[1], sys.argv[2]
    node = node_name(version, loader)
    node_dir = os.path.join(ROOT, "versions", node)
    script = os.path.join(node_dir, "build.gradle.kts")
    if os.path.exists(script):
        print(f"{node}: already imported")
        return 0

    with tempfile.TemporaryDirectory() as tmp:
        branch = extract_branch(version, tmp)
        source_script = os.path.join(branch, f"src/{loader}/mod/build.gradle.kts")
        if not os.path.exists(source_script):
            print(f"{node}: branch has no src/{loader}/mod/build.gradle.kts")
            return 1

        os.makedirs(node_dir, exist_ok=True)
        for name, path in SHARED.items():
            src = os.path.join(branch, path, "src") if not path.endswith("src") else os.path.join(branch, path)
            src = os.path.join(branch, path, "src")
            if os.path.isdir(src):
                shutil.copytree(src, os.path.join(node_dir, name, "src"), dirs_exist_ok=True)

        if loader == "quilt":
            # The quilt entrypoint builds the Yarn platform classes the fabric module owns.
            yarn_platform = os.path.join(branch, "src/fabric/mod/src/main/java/net/minecheck/platform")
            if os.path.isdir(yarn_platform):
                shutil.copytree(
                    yarn_platform,
                    os.path.join(node_dir, "fabric/src/main/java/net/minecheck/platform"),
                    dirs_exist_ok=True,
                )

        loader_src = os.path.join(branch, f"src/{loader}/mod/src")
        if os.path.isdir(loader_src):
            shutil.copytree(loader_src, os.path.join(node_dir, loader, "src"), dirs_exist_ok=True)
        loader_res = os.path.join(branch, f"src/{loader}/mod/resources")
        if os.path.isdir(loader_res):
            shutil.copytree(loader_res, os.path.join(node_dir, loader, "resources"), dirs_exist_ok=True)

        shared_deps = dependency_block(os.path.join(branch, "src/common/build.gradle.kts"))
        shared_deps += dependency_block(os.path.join(branch, "src/platform-api/build.gradle.kts"))
        extra_decls = ""
        if loader == "quilt":
            # The vendored Yarn platform classes need the fabric module's viewer dependencies,
            # and the version constants those dependencies refer to.
            fabric_script = os.path.join(branch, "src/fabric/mod/build.gradle.kts")
            fabric_deps = dependency_block(fabric_script)
            # Lines that lean on fabric-only values defined outside the block cannot be injected.
            shared_deps += "\n".join(
                line for line in fabric_deps.split("\n")
                if "basicMathJar" not in line and "extractBasicMath" not in line
            )
            extra_decls = version_declarations(fabric_script, rewritten) if False else ""
        with open(source_script) as handle:
            source_text = handle.read()
            extra_decls = ""
            if loader == "quilt":
                extra_decls = version_declarations(
                    os.path.join(branch, "src/fabric/mod/build.gradle.kts"), source_text
                )
            extra_repos = ""
            if loader == "quilt":
                extra_repos = block_body(
                    os.path.join(branch, "src/fabric/mod/build.gradle.kts"), "repositories"
                )
            rewritten = rewrite_script(
                source_text, node, loader, shared_deps, extra_decls, extra_repos
            )
        with open(script, "w") as handle:
            handle.write(rewritten)

    manifest_path = os.path.join(ROOT, "versions.json")
    with open(manifest_path) as handle:
        manifest = json.load(handle)
    entries, replaced = [], False
    for entry in manifest["versions"]:
        name = entry.split(":")[0]
        if name == node:
            entries.append(f"{node}:{version}:versions/{node}/build.gradle.kts")
            replaced = True
        else:
            entries.append(entry)
    if not replaced:
        print(f"{node}: not in versions.json")
        return 1
    manifest["versions"] = entries
    with open(manifest_path, "w") as handle:
        json.dump(manifest, handle, indent=2)
        handle.write("\n")
    print(f"{node}: imported")
    return 0


if __name__ == "__main__":
    sys.exit(main())
