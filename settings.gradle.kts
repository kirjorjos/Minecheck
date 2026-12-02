pluginManagement {
  repositories {
    maven("https://maven.kikugie.dev/releases")
    maven("https://maven.wagyourtail.xyz/releases")
    maven("https://maven.wagyourtail.xyz/snapshots")
    mavenCentral()
    gradlePluginPortal { content { excludeGroup("org.apache.logging.log4j") } }
  }
}

// Stonecutter and unimined both pull kotlinx-serialization, at versions far enough apart that
// only one of them can run. Stonecutter needs the 1.8 GeneratedSerializer SPI, unimined needs the
// 1.6+ JsonBuilder API, so resolve the classpath to a release that satisfies both.
buildscript {
  repositories { mavenCentral() }
  configurations.classpath { resolutionStrategy.force("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1") }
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

/** The nodes one requested task needs, or null when the task name does not name any. */
fun nodesForTask(task: String): List<String>? {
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

  if (task in setOf("checkModule", "spotlessCheck", "spotlessApply", "tasks", "projects", "help"))
    return emptyList()

  return null
}

val requestedTasks = gradle.startParameter.taskNames.map { it.removePrefix(":") }
val requestedNodes: List<String>? =
  if (requestedTasks.isEmpty()) null
  else {
    val perTask: List<List<String>?> = requestedTasks.map { nodesForTask(it) }
    if (perTask.any { it == null }) null else perTask.filterNotNull().flatten().distinct()
  }

// The active node is always included: the root script switches Stonecutter to it, and it is the one
// node whose sources the working tree is edited in.
val scopedNodes = ((requestedNodes ?: allNodes.map { it.name }) + vcsNode).distinct()

gradle.extensions.extraProperties.set("minecheck.nodes", scopedNodes)

gradle.extensions.extraProperties.set("minecheck.allNodes", allNodes.map { it.name })

stonecutter {
  create(rootProject) {
    scopedNodes.forEach { name ->
      val node = allNodes.first { it.name == name }
      version(node.name, node.minecraft).buildscript(node.script)
    }
    vcsVersion = vcsNode
  }
}

include(":common")

project(":common").projectDir = file("src/common")

include(":platform-api")

project(":platform-api").projectDir = file("src/platform-api")

include(":fabric-mod")

project(":fabric-mod").projectDir = file("src/fabric/mod")

include(":quilt-mod")

project(":quilt-mod").projectDir = file("src/quilt/mod")

include(":forge-mod")

project(":forge-mod").projectDir = file("src/forge/mod")

include(":neoforge-mod")

project(":neoforge-mod").projectDir = file("src/neoforge/mod")

includeBuild("src/plugin")
