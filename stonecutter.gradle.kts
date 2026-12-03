// Per-node lifecycle suites. This file is the root build script Stonecutter installs, so the suites
// have to live here (or on its classpath): a root task registered only in build.gradle.kts is never
// evaluated in this tree, which is how 4.0.0 shipped without any suite running.

import net.minecheck.gradle.MinecheckLifecycleTest
import net.minecheck.gradle.MinecheckScreenshotBaselines

plugins {
  id("dev.kikugie.stonecutter")
  id("net.minecheck")
}

// Settings decides which nodes this build includes (see `scopedNodes` there). Registering a suite
// for a node outside that list would make the build resolve a project that does not exist, and
// registering all 65 is what made every build configure the whole tree.
val nodeNames: List<String> =
  (gradle.extensions.extraProperties.properties["minecheck.nodes"] as? List<*>)?.map {
    it.toString()
  } ?: error("settings.gradle.kts did not publish the node list")

/**
 * The tests tree a node runs. The 1.21.4 nodes use the tree's own `tests/`; every other node uses
 * the copy vendored from its 3.x branch, because those scripts and screenshot baselines differ per
 * version even though the suite set is the same.
 */
fun testsRootFor(node: String): String {
  val mc = node.substringBeforeLast('-')
  return if (mc == "1.21.4") "tests" else "versions/tests/$mc"
}

val nodeCiBaselines =
  providers
    .gradleProperty("minecheck.baselines")
    .map { it.trim().equals("ci", ignoreCase = true) }
    .orElse(providers.environmentVariable("CI").map { it.trim().toBoolean() })
    .orElse(false)

val nodeUpdateBaselines =
  providers.gradleProperty("minecheck.screenshots.update").map { it.trim().toBoolean() }.orElse(false)

val nodeReportBaselines =
  providers
    .gradleProperty("minecheck.screenshots.report")
    .map { it.trim().toBoolean() }
    .orElse(false)

val nodeCompareDir = providers.gradleProperty("minecheck.screenshots.compareDir")
val nodeManifest = providers.gradleProperty("minecheck.screenshots.manifest")
val nodeOnly = providers.gradleProperty("minecheck.screenshots.only")

val nodeProfileWidth =
  providers.gradleProperty("minecheck.screenshot.width").map(String::toInt).orElse(854)
val nodeProfileHeight =
  providers.gradleProperty("minecheck.screenshot.height").map(String::toInt).orElse(480)
val nodeProfileGuiScale =
  providers.gradleProperty("minecheck.screenshot.guiScale").map(String::toInt).orElse(2)
val nodeProfileScale =
  providers.gradleProperty("minecheck.screenshot.scale").map(String::toDouble).orElse(1.0)
val nodeProfileChat =
  providers.gradleProperty("minecheck.screenshot.chat").map(String::toBoolean).orElse(false)

/** Registers one game-boot suite for [node] and returns its task name. */
fun nodeLifecycle(
  node: String,
  suffix: String,
  description: String,
  script: String,
  coordinator: String? = null,
  serverScript: String? = null,
  generatorScript: String? = null,
  expectedObservations: String? = null,
  expectFailure: Boolean = false,
): String {
  val taskName = "test-$node-$suffix"
  val runRoot = "versions/$node"
  val testsRoot = testsRootFor(node)
  tasks.register<MinecheckLifecycleTest>(taskName) {
    group = "minecheck"
    this.description = description

    loaderTask.set(":$node:runClient")
    dependsOn(":$node:devHelperClientLaunch")

    providers.gradleProperty("minecheck.viewWindow").orNull?.let { value ->
      getViewWindow().set(value.trim().toBoolean())
    }
    providers.gradleProperty("minecheck.progressBar").orNull?.let { value ->
      getProgressBar().set(value.trim().toBoolean())
    }
    providers.gradleProperty("minecheck.tests").orNull?.let { value ->
      getTests().set(value)
    }
    clientLaunchFile.set(layout.projectDirectory.file("$runRoot/build/minecheck/client-launch.txt"))

    this.script.set(script)
    coordinator?.let { this.coordinator.set(it) }
    generatorScript?.let { this.worldGeneratorScript.set(it) }
    expectedObservations?.let { this.expectedObservations.set(file("$testsRoot/$it")) }
    this.expectFailure.set(expectFailure)

    scriptsDir.set(file("$testsRoot/scripts").absolutePath)
    runDir.set(file("$runRoot/run/client").absolutePath)
    resultFile.set(
      layout.projectDirectory.file("$runRoot/run/client/config/minecheck/run-result.json")
    )
    xvfbRun.set(true)

    if (serverScript != null) {
      this.serverScript.set(serverScript)
      serverLoaderTask.set(":$node:runServer")
      dependsOn(":$node:devHelperServerLaunch")
      serverLaunchFile.set(
        layout.projectDirectory.file("$runRoot/build/minecheck/server-launch.txt")
      )
      serverRunDir.set(file("$runRoot/run/server").absolutePath)
      worldName.set("minecheck_world")
      // One template per node. A world another line generated is not this line's world: 1.4.7
      // reads no `generatorName` from a newer level and falls back to generated terrain, and a
      // level it wrote is not the chunk format a 1.21 line expects to read back.
      serverWorldTemplate.set(file("$runRoot/build/minecheck/server-world-template").absolutePath)
      serverPort.set("25565")
      levelSeed.set("0")
      // 1.4.7's flat generator reads `generator-settings` as its own layer string, not as the flat
      // world's JSON declaration: given the JSON it gives up and generates the default terrain,
      // which put the fixtures' fixed coordinates inside generated ground. Its built-in flat preset
      // is exactly the declared layers (bedrock, two dirt, grass), so asking for no declaration is
      // the same world.
      if (node.startsWith("1.4.7-")) {
        serverGeneratorSettings.set("")
      }
    }
  }
  return taskName
}

/** Registers the two screenshot tasks (capture, then byte-for-byte comparison) for [node]. */
fun nodeShots(node: String, loader: String): String {
  val taskName = "test-$node-shots"
  val runTask = "run-$node-shots"
  val runRoot = "versions/$node"
  val testsRoot = testsRootFor(node)

  tasks.register<MinecheckLifecycleTest>(runTask) {
    group = "minecheck"
    description = "Captures the $loader screenshots from the $node client"
    loaderTask.set(":$node:runClient")
    dependsOn(":$node:devHelperClientLaunch")
    clientLaunchFile.set(layout.projectDirectory.file("$runRoot/build/minecheck/client-launch.txt"))
    script.set("screenshots-client.lua")
    scriptsDir.set(file("$testsRoot/scripts").absolutePath)
    runDir.set(file("$runRoot/run/client").absolutePath)
    resultFile.set(
      layout.projectDirectory.file("$runRoot/run/client/config/minecheck/run-result.json")
    )
    worldName.set("minecheck_world")
    xvfbRun.set(true)
    cleanScreenshots.set(true)
    screenshotProfile.set(true)
    screenshotWidth.set(nodeProfileWidth)
    screenshotHeight.set(nodeProfileHeight)
    screenshotGuiScale.set(nodeProfileGuiScale)
    screenshotScale.set(nodeProfileScale)
    screenshotChatVisible.set(nodeProfileChat)
  }

  tasks.register<MinecheckScreenshotBaselines>(taskName) {
    group = "minecheck"
    description = "Compares the $node captures against the vendored $loader baselines, byte for byte"
    dependsOn(runTask)
    getLoader().set(loader)
    capturesDir.set(layout.projectDirectory.dir("$runRoot/run/client/screenshots"))
    baselinesDir.set(layout.projectDirectory.dir("$testsRoot/baselines"))
    localBaselinesDir.set(layout.projectDirectory.dir("$testsRoot/local-baselines"))
    ciMode.set(nodeCiBaselines)
    update.set(nodeUpdateBaselines)
    report.set(nodeReportBaselines)
    reportFile.set(layout.buildDirectory.file("minecheck/shots-report/$node.txt"))
    nodeCompareDir.orNull?.let { path -> compareDir.set(layout.dir(providers.provider { file(path) })) }
    nodeOnly.orNull?.let { path -> only.set(layout.file(providers.provider { file(path) })) }
    nodeManifest.orNull?.let { path ->
      manifestFile.set(layout.file(providers.provider { file(path) }))
    }
  }
  return taskName
}

val nodeAggregates = mutableListOf<String>()

nodeNames.forEach { node ->
  val loader = node.substringAfterLast('-')
  val testsRoot = testsRootFor(node)
  val scripts = file("$testsRoot/scripts")
  fun has(name: String) = scripts.resolve(name).isFile

  val suites = mutableListOf<String>()

  if (has("coordinator.lua") && has("server-wait-stop.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "lifecycle",
        "Boots the $node client + dedicated server and runs the Lua lifecycle coordinator",
        "coordinator.lua",
        coordinator = "coordinator.lua",
        serverScript = "server-wait-stop.lua",
      )
  }
  if (has("fail-path-client.lua") && has("fail-path-server.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "fail",
        "Boots the $node client + dedicated server with deliberately-failing Lua and asserts both fail cleanly",
        "fail-path-client.lua",
        serverScript = "fail-path-server.lua",
        expectFailure = true,
      )
  }
  if (has("spawn-client.lua") && has("spawn-test.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "spawn",
        "Runs the $node spawn integration test (spawnEntity/spawnBlock/spawnItemDrop/spawnStructure)",
        "spawn-client.lua",
        serverScript = "spawn-test.lua",
      )
  }
  if (has("query-client.lua") && has("query-test.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "query",
        "Runs the $node entity query integration test (findEntities by type/tag/position)",
        "query-client.lua",
        serverScript = "query-test.lua",
      )
  }
  if (has("beacon-client.lua") && has("beacon-test.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "beacon",
        "Runs the $node beacon GUI integration test (pyramid, sign editor, save)",
        "beacon-client.lua",
        serverScript = "beacon-test.lua",
      )
  }
  if (
    has("world-handoff-client.lua") &&
      has("world-handoff-generate-client.lua") &&
      has("world-handoff-server.lua")
  ) {
    suites +=
      nodeLifecycle(
        node,
        "handoff",
        "Generates a world in the $node client, hands the save to the dedicated server and joins it",
        "world-handoff-client.lua",
        generatorScript = "world-handoff-generate-client.lua",
        serverScript = "world-handoff-server.lua",
        expectedObservations = "handoff-baseline.json",
      )
  }
  if (has("packet-client.lua") && has("packet-test.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "packet",
        "Runs the $node packet integration test (sendPacket/waitForPacket/onPacket/reader)",
        "packet-client.lua",
        serverScript = "packet-test.lua",
      )
  }
  // The frame tap suite only exists on the loaders whose branches registered it: Forge, NeoForge
  // and Legacy Fabric. Fabric and Quilt observe custom payloads at the handler instead.
  if (
    loader in listOf("forge", "neoforge", "legacyfabric") &&
      has("packet-tap-client.lua") &&
      has("packet-tap-server.lua")
  ) {
    suites +=
      nodeLifecycle(
        node,
        "packet-tap",
        "Verifies foreign-channel observation through the $loader connection tap",
        "packet-tap-client.lua",
        serverScript = "packet-tap-server.lua",
      )
  }
  if (has("input-test.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "input",
        "Runs the $node Lua input test (look/break/jump/place) in a creative superflat world",
        "input-test.lua",
      )
  }
  if (has("live-test.lua") && has("live-driver.txt")) {
    val taskName =
      nodeLifecycle(
        node,
        "live",
        "Serves a live Lua session over loopback TCP from the $node client and drives it",
        "live-test.lua",
      )
    tasks.named(taskName, MinecheckLifecycleTest::class.java) {
      liveDriverFile.set(layout.projectDirectory.file("$testsRoot/scripts/live-driver.txt"))
    }
    suites += taskName
  }
  if (has("server-features-client.lua") && has("server-features-server.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "server",
        "Runs the $node server-backed suites as phases of one session (beacon, query, packet, tap, spawn)",
        "server-features-client.lua",
        coordinator = "server-features-client.lua",
        serverScript = "server-features-server.lua",
      )
  }
  if (has("client-features-client.lua")) {
    val taskName =
      nodeLifecycle(
        node,
        "client",
        "Runs the $node client-only suites as phases of one session (input, live)",
        "client-features-client.lua",
        coordinator = "client-features-client.lua",
      )
    // The session's phases include live-test.lua, so this task is the one that serves the loopback
    // session and needs the driver file; without it the phase serves nothing and fails.
    if (has("live-driver.txt")) {
      tasks.named(taskName, MinecheckLifecycleTest::class.java) {
        liveDriverFile.set(layout.projectDirectory.file("$testsRoot/scripts/live-driver.txt"))
      }
    }
    suites += taskName
  }
  if (has("checkpoint-client.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "checkpoint",
        "Runs the $node checkpoint suite (structure-block capture, matches/apply, entry restore)",
        "checkpoint-client.lua",
        coordinator = "checkpoint-client.lua",
      )
  }
  if (has("checkpoint-server-client.lua") && has("checkpoint-server.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "checkpoint-server",
        "Runs the $node checkpoint suite on the dedicated server (region, entities, world state)",
        "checkpoint-server-client.lua",
        serverScript = "checkpoint-server.lua",
      )
  }
  if (has("checkpoint-fail-client.lua")) {
    suites +=
      nodeLifecycle(
        node,
        "checkpoint-fail",
        "Verifies the $node checkpoint suite restores a failed test's entry and keeps running",
        "checkpoint-fail-client.lua",
        coordinator = "checkpoint-fail-client.lua",
        expectFailure = true,
      )
  }
  // A node declares its screenshots by vendoring the script, not by owning a baseline tree. A loader
  // whose tree does not exist yet has to run all the same: every capture then reports as an addition,
  // and the post-merge chore writes that tree from the run - the first commit a new loader's
  // baselines ever get. Gating on the directory left such a node without a shots task at all, so
  // nothing reported the captures and nothing could ever create the tree they belong in.
  if (has("screenshots-client.lua")) {
    suites += nodeShots(node, loader)
  }

  // The aggregate runs the same six tasks each 3.x branch's CI ran: the standard lifecycle, the
  // fail path, the two multi-suite sessions and the screenshots. The individual per-suite tasks stay
  // registered for debugging one scenario, but running them all here would boot the same server
  // twice for every phase.
  val aggregate = "test-$node"
  tasks.register(aggregate) {
    group = "minecheck"
    description = "Runs every lifecycle suite for the $node node"
    dependsOn(
      suites.filter { it.endsWith("-lifecycle") || it.endsWith("-fail") || it.endsWith("-server") || it.endsWith("-client") || it.endsWith("-handoff") || it.endsWith("-checkpoint") || it.endsWith("-shots") }
    )
  }
  nodeAggregates += aggregate
}

tasks.register("testNodes") {
  group = "minecheck"
  description = "Runs the lifecycle suites of every Stonecutter node (scripts/test_all_nodes.sh)"
  dependsOn(nodeAggregates)
}

// The aggregate the shared CI runs once per loader. Before every version lived in one tree it was
// the loader's only node; in the tree that is its 1.21.4 node, and `testNodes` runs the rest.
listOf("fabric", "forge", "neoforge", "quilt").forEach { loader ->
  val node = "1.21.4-$loader"
  if (node in nodeNames) {
    // The loader name in `.github/metadata.json` is lowercase (`neoforge`), so the task the matrix
    // derives is `testNeoforgeAll`; the historical spelling stays as an alias.
    val names = mutableListOf("test${loader.replaceFirstChar { it.uppercase() }}All")
    if (loader == "neoforge") names += "testNeoForgeAll"
    names.forEach { name ->
      tasks.register(name) {
        group = "minecheck"
        description = "Runs every lifecycle suite of the $loader 1.21.4 node"
        dependsOn("test-$node")
      }
    }
  }
}

// The node whose state the committed sources are written in. Stonecutter rewrites this line when
// you switch versions; keep the marker comment so its switch task can find it.
stonecutter active "1.21.4-fabric" /* [SC] DO NOT EDIT */
