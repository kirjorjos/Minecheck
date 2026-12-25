import org.gradle.api.artifacts.repositories.MavenArtifactRepository

pluginManagement {
  repositories {
    // The Gradle plugin portal intermittently fails to resolve the foojay resolver plugin and
    // Spotless plugin marker on CI runners, stalling release node builds in the retry loop. The
    // Aliyun plugin mirror carries the plugin markers and implementations, so resolution does not
    // depend on the portal's single host. The marker id
    // `org.gradle.toolchains.foojay-resolver-convention` has a hyphen after `toolchains`, so the
    // filter has to match the whole prefix, not only a dotted suffix. The Spotless marker is not
    // on Maven Central, so it needs the same mirror.
    maven("https://maven.aliyun.com/repository/gradle-plugin") {
      content {
        includeGroupByRegex("org\\.gradle\\.toolchains.*")
        includeGroupByRegex("dev\\.kikugie(\\..*)?")
        includeGroupByRegex("com\\.diffplug\\.spotless.*")
      }
    }
    maven("https://maven.kikugie.dev/releases")
    maven("https://maven.wagyourtail.xyz/releases")
    maven("https://maven.wagyourtail.xyz/snapshots")
    // Cold CI runners are rate-limited by Maven Central (HTTP 429) often enough to stall builds in
    // the retry loop. Aliyun and Huawei mirror all of Central, so put them first for every group
    // and keep Central only as a last-resort fallback.
    maven("https://maven.aliyun.com/repository/public")
    maven("https://repo.huaweicloud.com/repository/maven")
    mavenCentral {
      content {
        excludeGroupByRegex("org\\.gradle\\.toolchains.*")
        excludeGroupByRegex("dev\\.kikugie(\\..*)?")
      }
    }
    gradlePluginPortal { content { excludeGroup("org.apache.logging.log4j") } }
  }
}

// Stonecutter and unimined both pull kotlinx-serialization, at versions far enough apart that
// only one of them can run. Stonecutter needs the 1.8 GeneratedSerializer SPI, unimined needs the
// 1.6+ JsonBuilder API, so resolve the classpath to a release that satisfies both.
buildscript {
  repositories {
    // Settings script classpath resolution consults this repository set too; without the plugin
    // mirrors and Central exclusions here, Gradle still HEADs Central for the foojay marker and
    // Stonecutter after resolving them from pluginManagement, and a 429 fails the build.
    maven("https://maven.aliyun.com/repository/gradle-plugin") {
      content {
        includeGroupByRegex("org\\.gradle\\.toolchains.*")
        includeGroupByRegex("dev\\.kikugie(\\..*)?")
        includeGroupByRegex("com\\.diffplug\\.spotless.*")
      }
    }
    maven("https://maven.kikugie.dev/releases")
    maven("https://maven.wagyourtail.xyz/releases")
    maven("https://maven.wagyourtail.xyz/snapshots")
    maven("https://maven.aliyun.com/repository/public")
    maven("https://repo.huaweicloud.com/repository/maven")
    mavenCentral {
      content {
        excludeGroupByRegex("org\\.gradle\\.toolchains.*")
        excludeGroupByRegex("dev\\.kikugie(\\..*)?")
      }
    }
  }
  configurations.classpath { resolutionStrategy.force("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1") }
}

// Node scripts declare their own repositories, and Unimined adds Maven Central and its local
// mapping providers while applying the plugin. Put the content-filtered repositories for loader,
// MCP mapping and mod artifacts in front of the Central mirrors as well: Central answers 429 for
// POMs it does not host while the release matrix is busy, and Gradle aborts resolution before it
// reaches the repository that does host them. The Central mirrors and every Maven Central
// repository added later (including Unimined's `MavenRepo`) exclude those groups outright so
// they are never asked for them, and Central remains only as the fallback for everything else.
gradle.beforeProject {
  repositories {
    maven("https://maven.fabricmc.net/") {
      content {
        includeGroup("net.fabricmc")
        includeGroup("net.fabricmc.fabric-api")
      }
    }
    maven("https://maven.minecraftforge.net/") {
      content {
        includeGroup("net.minecraftforge")
        includeGroup("de.oceanlabs.mcp")
        includeGroup("org.scala-lang")
        // Forge's ModLauncher/BootstrapLauncher/SecureJarHandler and typetools live on the Forge
        // Maven repository, not Central, and Central answers 429 for their nonexistent Central
        // POMs instead of 404.
        includeGroup("cpw.mods")
        includeGroup("net.jodah")
      }
    }
    maven("https://repo.spongepowered.org/repository/maven-public/") {
      content { includeGroup("org.spongepowered") }
    }
    maven("https://maven.neoforged.net/releases") {
      content {
        includeGroupByRegex("net\\.neoforged(\\..*)?")
        includeGroup("cpw.mods")
      }
    }
    maven("https://maven.quiltmc.org/repository/release") {
      content { includeGroupByRegex("org\\.quiltmc(\\..*)?") }
    }
    maven("https://maven.legacyfabric.net") {
      content {
        includeGroup("org.lwjgl.lwjgl")
        includeGroup("net.legacyfabric")
      }
    }
    maven("https://libraries.minecraft.net/") {
      content {
        includeGroup("net.minecraft")
        includeGroup("org.lwjgl.lwjgl")
        includeGroup("oshi-project")
        includeGroup("com.ibm.icu")
        includeGroup("com.paulscode")
        includeGroup("lzma")
        includeGroup("it.unimi.dsi")
      }
    }
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
    maven("https://maven.blamejared.com") { content { includeGroup("mezz.jei") } }
    maven("https://maven.shedaniel.me/") { content { includeGroup("me.shedaniel.cloth") } }
    maven("https://maven.architectury.dev/") { content { includeGroup("dev.architectury") } }
    maven("https://maven.aliyun.com/repository/public")
    maven("https://repo.huaweicloud.com/repository/maven")
  }
  repositories.all {
    if (
        this is MavenArtifactRepository &&
            url.toString().trimEnd('/') == "https://repo.maven.apache.org/maven2"
    ) {
      content {
        excludeGroup("net.minecraft")
        excludeGroup("de.oceanlabs.mcp")
        excludeGroup("net.minecraftforge")
        excludeGroup("org.spongepowered")
        excludeGroup("oshi-project")
        excludeGroup("com.ibm.icu")
        excludeGroup("com.paulscode")
        excludeGroup("lzma")
        excludeModule("org.scala-lang", "scala-parser-combinators_2.11")
        excludeModule("org.scala-lang", "scala-swing_2.11")
        excludeModule("org.scala-lang", "scala-xml_2.11")
        excludeGroup("cpw.mods")
        excludeGroup("net.jodah")
        excludeGroup("net.legacyfabric")
        excludeVersion("it.unimi.dsi", "fastutil", "7.0.12_mojang")
        excludeGroupByRegex("net\\.neoforged(\\..*)?")
        excludeGroup("net.fabricmc")
        excludeGroup("net.fabricmc.fabric-api")
        excludeGroupByRegex("org\\.quiltmc(\\..*)?")
        excludeGroup("org.lwjgl.lwjgl")
        excludeGroup("maven.modrinth")
        excludeGroup("mezz.jei")
        excludeGroup("me.shedaniel.cloth")
        excludeGroup("dev.architectury")
      }
    }
  }
  buildscript.repositories {
    maven("https://maven.aliyun.com/repository/gradle-plugin") {
      content {
        includeGroupByRegex("org\\.gradle\\.toolchains.*")
        includeGroupByRegex("dev\\.kikugie(\\..*)?")
        includeGroupByRegex("com\\.diffplug\\.spotless.*")
      }
    }
    maven("https://maven.kikugie.dev/releases")
    maven("https://maven.wagyourtail.xyz/releases")
    maven("https://maven.wagyourtail.xyz/snapshots")
    maven("https://maven.aliyun.com/repository/public")
    maven("https://repo.huaweicloud.com/repository/maven")
  }
}

plugins {
  id("dev.kikugie.stonecutter") version "0.9.8"
  id("xyz.wagyourtail.unimined") version "1.4.2-SNAPSHOT" apply false
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Minecheck"

/**
 * The tree's nodes, read from `versions.json`: the project name, the Minecraft version it targets,
 * and the build script it uses. `stonecutter.create(project, versionsFile)` would include all of
 * them in one call, which is right for a build of the whole tree and wrong for everything else:
 * every node's script applies unimined, and unimined downloads and remaps a Minecraft jar while
 * the project is configured. A one-node run used to pay that for all 65.
 */
data class Node(val name: String, val minecraft: String, val script: String)

val treeFile = file("versions.json")
val treeText = treeFile.readText()
val allNodes =
  Regex("\"([A-Za-z0-9._-]+):([0-9][A-Za-z0-9._-]*):([^\"]+)\"")
    .findAll(treeText)
    .map { match -> Node(match.groupValues[1], match.groupValues[2], match.groupValues[3]) }
    .toList()
val vcsNode =
  Regex("\"vcs\"\\s*:\\s*\"([^\"]+)\"").find(treeText)?.groupValues?.get(1) ?: allNodes.first().name

/**
 * The active node when it is not one of the tree's nodes: a decoy that exists only so the working
 * tree can hold a switched view.
 *
 * Stonecutter never preprocesses the active node - it assumes the root `src/` already holds that
 * version's code - so a committed tree whose `src/` carries `//? if` guards cannot be built for the
 * active version. Naming a decoy as `vcs` moves that assumption onto a project nothing builds, and
 * every node that does build becomes an ordinary non-active node that reads processed copies.
 * It stays out of `allNodes` on purpose: CI, the release set and the alias tree are built from
 * `versions`, and a decoy there would be a node with no Minecraft to build.
 */
val vcsDecoy = vcsNode.takeIf { name -> allNodes.none { it.name == name } }

/**
 * Every name the `test:`/`build:` tree offers, mapped to the nodes it selects: the node itself
 * (`1.4.7-forge`), the same node the other way round (`forge-1.4.7`), one loader and one version.
 * A trailing `-client`/`-server` picks a side of a node and is stripped before this is asked.
 *
 * The names are computed here so the alias projects and the scoping below cannot disagree about
 * what `test:forge` means: both read this one map.
 */
val aliasNodes: Map<String, List<String>> =
  buildMap<String, MutableList<String>> {
    allNodes.forEach { node ->
      val version = node.name.substringBeforeLast('-')
      val loader = node.name.substringAfterLast('-')
      listOf("$loader-$version", node.name, loader, version).forEach { alias ->
        getOrPut(alias) { mutableListOf() }.add(node.name)
      }
    }
  }

/** The nodes one requested task needs, or null when the task name does not name any. */
fun nodesForTask(task: String): List<String>? {
  if (task.startsWith("stonecutter")) {
    // Switching rewrites the active marker in the root script; nothing here reads a node, and the
    // conical node is always in scope.
    return emptyList()
  }

  if (task.startsWith("test:") || task.startsWith("build:")) {
    // The alias tree is a project-per-prefix (see aliases/): a colon is a project path, so the
    // nodes are what the name after it selects. An unknown name selects nothing on purpose — Gradle
    // then reports the missing task in seconds instead of configuring 93 nodes to say the same.
    val spec = task.substringAfter(':').removeSuffix("-client").removeSuffix("-server")
    return aliasNodes[spec] ?: emptyList()
  }

  // The root's own module projects hold the shared sources rather than a node's build: a task in one
  // of them reads no node at all. Without this, `./gradlew :common:test` named nothing the tree
  // recognises and configured every node's Minecraft just to run the shared unit tests.
  if (task.substringBefore(':') in
      setOf("common", "platform-api", "publish-release"))
    return emptyList()

  val named =
    allNodes.map { it.name }.filter { node ->
      task == node ||
        task.startsWith("$node:") ||
        task == "test-$node" ||
        task.startsWith("test-$node-") ||
        task == "run-$node-shots"
    }
  if (named.isNotEmpty()) return named

  // The per-loader aggregates the shared CI runs are the 1.21.4 line's, the node each loader's job
  // tested before every version moved into one tree.
  val loader =
    Regex("^test(Fabric|Forge|NeoForge|Quilt|LegacyFabric)(All|Fail|ServerFeatures|ClientFeatures|WorldHandoff|Shots)?$")
      .find(task)
  if (loader != null) {
    val node = "1.21.4-" + loader.groupValues[1].lowercase()
    return allNodes.map { it.name }.filter { it == node }
  }

  if (task == "testNodes") return allNodes.map { it.name }

  if (
    task in
      setOf(
        "checkModule",
        "spotlessCheck",
        "spotlessApply",
        "syncScreenshotBaselines",
        "tasks",
        "projects",
        "help",
        // The root `publish` task uploads the release workflow's staged jars and the included
        // plugin; it reads `versions.json` itself, so configuring the Unimined nodes would only
        // rebuild what is already staged.
        "publish",
      )
  )
    return emptyList()

  return null
}

// Gradle hands options back in `taskNames`, and for an option that takes a value, the value too:
// `./gradlew tasks --all` arrives as `[tasks, --all]` and `./gradlew :common:test --tests Foo` as
// `[:common:test, --tests, Foo]`. Those are not tasks, and a stray value names no node - which put
// every node back in scope, and is what the shared CI's packaged-jar guard spent its 45-minute step
// on (it asks whether this tree registers one root task) and what made a single module's unit test
// configure 93 nodes to run it.
val optionsWithAValue = setOf("--tests", "-x", "--exclude-task", "-p", "--project-dir")
val requestedTasks =
  buildList {
    var skipValue = false
    for (raw in gradle.startParameter.taskNames) {
      when {
        skipValue -> skipValue = false
        raw.startsWith("-") -> skipValue = raw in optionsWithAValue
        else -> add(raw.removePrefix(":"))
      }
    }
  }
val requestedNodes: List<String>? =
  if (requestedTasks.isEmpty()) null
  else {
    val perTask: List<List<String>?> = requestedTasks.map { nodesForTask(it) }
    if (perTask.any { it == null }) null else perTask.filterNotNull().flatten().distinct()
  }

// An alias is a batch, not a task: one node's suite failing is a result the rest of the batch still
// has to report, which is what `--continue` does. CI passes it on the per-node tasks; an alias asks
// for it so `./gradlew test:forge` cannot stop at the first red node and call the run done.
if (requestedTasks.any { it.startsWith("test:") || it.startsWith("build:") }) {
  gradle.startParameter.isContinueOnFailure = true
}

// A real active node is always included: the root script switches Stonecutter to it, and it is the
// one node whose sources the working tree is edited in. A decoy is not: there is nothing to build.
val scopedNodes =
  ((requestedNodes ?: allNodes.map { it.name }) + listOfNotNull(vcsNode.takeIf { vcsDecoy == null }))
    .distinct()

gradle.extensions.extraProperties.set("minecheck.nodes", scopedNodes)

gradle.extensions.extraProperties.set("minecheck.allNodes", allNodes.map { it.name })

gradle.extensions.extraProperties.set("minecheck.aliasNodes", aliasNodes)

// The version whose sources live in the root: the form a `test:` run starts and ends in.
gradle.extensions.extraProperties.set("minecheck.conical", vcsNode)

stonecutter {
  create(rootProject) {
    scopedNodes.forEach { name ->
      val node = allNodes.first { it.name == name }
      version(node.name, node.minecraft).buildscript(node.script)
    }
    // The decoy's Minecraft version and loader are read out of its own name, so `1.21.4-active`
    // switches the tree to 1.21.4's code and nothing else has to be kept in step with `vcs`.
    vcsDecoy?.let { name ->
      version(name, name.substringBeforeLast('-'))
        .buildscript("build.active.gradle.kts")
    }
    vcsVersion = vcsNode
  }
}

include(":common")

project(":common").projectDir = file("src/common")

include(":platform-api")

project(":platform-api").projectDir = file("src/platform-api")

include(":publish-release")

project(":publish-release").projectDir = file("publish")

includeBuild("src/plugin")

// The generated `test:`/`build:` tree. These are projects, not task prefixes: a colon in a task
// name is a project path, so `test:forge-1.4.7` can only be a task of a project named `test`. Both
// hold nothing but task wiring. Their directories are plural because `.gitignore` drops every
// directory called `build`.
include(":test")

project(":test").projectDir = file("aliases/tests")

include(":build")

project(":build").projectDir = file("aliases/builds")
