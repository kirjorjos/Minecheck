// Per-node lifecycle suites. This file is the root build script Stonecutter installs, so the suites
// have to live here (or on its classpath): a root task registered only in build.gradle.kts is never
// evaluated in this tree, which is how 4.0.0 shipped without any suite running.

import net.minecheck.gradle.MinecheckLifecycleTest
import net.minecheck.gradle.MinecheckPathCheck
import net.minecheck.gradle.MinecheckScreenshotBaselines
import net.minecheck.gradle.MinecheckScreenshotSync

plugins {
  id("dev.kikugie.stonecutter")
  id("net.minecheck")
  id("com.diffplug.spotless") version "8.10.2"
}

repositories { mavenCentral() }

// The formatting gate every suite runs. The 3.x single-loader root applied spotless in
// build.gradle.kts; in this tree that file is never evaluated (Stonecutter installs this one), so
// the gate was silently gone and a passing run could leave unformatted sources behind. These are
// the sources every node builds from - the plugin is its own build with its own check, and the
// per-node build scripts are imported, not ours to reflow - so one gate per run is one gate per
// node.
// The loader metadata files use Stonecutter's Java-style `//?` guards too. Registering the Java
// handler for their extensions lets the root preprocessor select the active branch; the node's
// preprocessing then strips the comment wrappers so the emitted JSON/TOML/MANIFEST stays strict.
stonecutter {
  handlers {
    inherit("java", "json", "toml", "mcmeta", "info", "mf", "MF")
  }
}

configure<com.diffplug.gradle.spotless.SpotlessExtension> {
  java {
    target("src/**/*.java")
    targetExclude("src/plugin/**")
    // The guarded module trees are the one place in this repo where a comment is syntax: `//? if`
    // is a Stonecutter guard, and the code between two guards is not one program but one branch per
    // Minecraft version. google-java-format treats it as one program: it rewrites `//?` as `// ?`
    // and reflows code across the markers, which silently changes what each version compiles. Their
    // content is merged from copies that were already formatted, so it is formatted once, before
    // the guards, and left alone here.
    targetExclude("src/**/mod/src/main/java/**")
    googleJavaFormat("1.28.0")
    removeUnusedImports()
    importOrder()
    formatAnnotations()
    replaceRegex(
      "collapseEmptyCatch",
      "(catch\\s*\\([^)]*\\)[ \\t]*)\\{[ \\t]*\\r?\\n[ \\t]*\\}",
      "$1{ }",
    )
    trimTrailingWhitespace()
    endWithNewline()
  }
}

// The shared node matrix's module job asks the root for one task - `checkModule` unless
// `.github/metadata.json` renames it - and this tree cannot answer that from the file the 3.x root
// kept it in, because Stonecutter installs this script and never evaluates that one. The plugin is
// an included build rather than a subproject, so its formatting and its tests are reached through
// it.
val pluginBuild = gradle.includedBuilds.first { it.projectDir.name == "plugin" }

tasks.register("checkModule") {
  group = "minecheck"
  description =
    "Runs the formatting gate, the shared modules' tests and the Gradle plugin's own tests"
  dependsOn(
    "spotlessCheck",
    // `:common` holds the suite engine's unit tests; without them this gate is green while they
    // are red, which is how three stale spawn assertions sat failing in #457.
    ":common:test",
    pluginBuild.task(":spotlessCheck"),
    pluginBuild.task(":test"),
  )
}

// GitHub Packages: the :publish-release project publishes every node's remapped jar and its
// `-deobf` twin from `build/artifacts` without configuring all 93 Unimined nodes; the Gradle plugin
// publishes from its own included build. Both run behind the release workflow's `publish` probe.
tasks.register("publish") {
  group = "publishing"
  description =
    "Publishes the staged Minecheck jars and the Gradle plugin to GitHub Packages"
  dependsOn(":publish-release:publish", pluginBuild.task(":publish"))
}

val loaders = listOf("fabric", "quilt", "forge", "neoforge", "legacyfabric")

/** Where one loader's nodes drop their jars: every node of that loader, which all write their own. */
fun loaderJarDirs(loader: String): List<File> =
  file("versions")
    .listFiles()
    ?.filter { it.isDirectory && it.name.endsWith("-$loader") }
    ?.map { File(it, "build/libs") }
    .orEmpty()

/**
 * The `<n>` of a `-dev-<n>` jar name built from [version], or null for anything else.
 *
 * Scoping on the version is what resets the counter: bump major, minor or patch and no jar matches,
 * so the next local build starts at 1 again instead of continuing a number that belonged to the
 * previous release.
 */
fun devTagOf(name: String, version: String): Int? =
  Regex("-${Regex.escape(version)}-dev-(\\d+)\\.jar$").find(name)?.groupValues?.get(1)?.toInt()

/**
 * The tag this build's drop-in jars carry, or 0 in CI.
 *
 * `-dev-<n>` is local-only and auto-incrementing: CI builds unclassified so a release asset name
 * stays stable, while a local build takes the next free number across every loader's `build/libs`,
 * so several local builds can sit in one mods folder at once and one build pairs all three of its
 * jars under the same tag. The 3.x root computed this in build.gradle.kts, which this tree never
 * evaluates, so every module's `productionJar` - which reads it while being created, and which any
 * task listing creates - failed on the missing key.
 */
val localDevTag: Int =
  if (providers.environmentVariable("CI").orNull?.isNotBlank() == true) 0
  else
    (loaders
      .flatMap(::loaderJarDirs)
      .filter { it.isDirectory }
      .flatMap { dir -> dir.listFiles()?.toList().orEmpty() }
      .mapNotNull { devTagOf(it.name, project.version.toString()) }
      .maxOrNull() ?: 0) + 1

extra["localDevTag"] = localDevTag

// Settings decides which nodes this build includes (see `scopedNodes` there). Registering a suite
// for a node outside that list would make the build resolve a project that does not exist, and
// registering all 65 is what made every build configure the whole tree.
val nodeNames: List<String> =
  (gradle.extensions.extraProperties.properties["minecheck.nodes"] as? List<*>)?.map {
    it.toString()
  } ?: error("settings.gradle.kts did not publish the node list")

/**
 * The scripts tree every node runs. A test is one file: where the game itself differs the script
 * guards on `minecheck.minecraftVersion()` instead of being copied per version, so a fix lands once.
 */
val SCRIPTS_ROOT = "tests"

/**
 * The tree a node's per-version data lives in: its screenshot baselines and its handoff baseline.
 * Those stay per version — a 1.8 frame is not a 1.21 frame — so the 1.21.4 nodes use the tree's own
 * `tests/` and every other node uses the tree vendored from its 3.x branch.
 */
fun dataRootFor(node: String): String {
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
val nodeCapturesRoot = providers.gradleProperty("minecheck.screenshots.captures")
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

/**
 * The launch override for the view-only game window, or null when this run has none.
 *
 * `MINECHECK_VISIBLE=true|false` is the local switch; `-Pminecheck.visible=true|false` is the same
 * answer for a caller that already passes properties. Kept as text so an explicit `false` is
 * forwarded to the client JVM and can turn off a config that said `viewWindow: true`.
 */
val nodeVisible: String? =
  providers
    .gradleProperty("minecheck.visible")
    .orElse(providers.environmentVariable("MINECHECK_VISIBLE"))
    .orNull
    ?.trim()
    ?.takeIf { it.isNotEmpty() }

// A launch override has to reach the client JVM itself, not only this Gradle configuration:
// direct `runClient` launches inherit this environment, and the lifecycle launcher forwards the
// same value through its launch descriptor.
nodeVisible?.let { value ->
  subprojects {
    tasks.matching { it.name == "runClient" }.configureEach {
      if (this is org.gradle.api.tasks.JavaExec) {
        environment("MINECHECK_VISIBLE", value)
      }
    }
  }
}

/** The in-script tests a run keeps (`MINECHECK_TESTS=a,b`); absent means the script's own plan. */
val nodeTests =
  providers
    .gradleProperty("minecheck.tests")
    .orElse(providers.environmentVariable("MINECHECK_TESTS"))

/** The suite tasks each node's aggregate runs, split by the side they test (see [nodeLifecycle]). */
val nodeClientSuites = mutableMapOf<String, List<String>>()
val nodeServerSuites = mutableMapOf<String, List<String>>()
val suiteHasServer = mutableMapOf<String, Boolean>()

/**
 * The per-node shape checks ([MinecheckPathCheck]), one per side the node has suites for. They are
 * not part of a side: they read what the side's suites left in the run dirs, so a general run of
 * both sides verifies both shapes and a `-client`/`-server` alias verifies only its own.
 */
val nodeClientPathChecks = mutableMapOf<String, String>()
val nodeServerPathChecks = mutableMapOf<String, String>()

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
  val dataRoot = dataRootFor(node)
  tasks.register<MinecheckLifecycleTest>(taskName) {
    group = "minecheck"
    this.description = description
    // A suite is the last chance to notice the tree is not formatted, and the first thing that
    // compiles it: apply before, so what passes here is what a push would carry.
    dependsOn(":spotlessApply")

    loaderTask.set(":$node:runClient")
    dependsOn(":$node:devHelperClientLaunch")

    providers.gradleProperty("minecheck.viewWindow").orNull?.let { value ->
      getViewWindow().set(value.trim().toBoolean())
    }
    providers.gradleProperty("minecheck.progressBar").orNull?.let { value ->
      getProgressBar().set(value.trim().toBoolean())
    }
    nodeVisible
      ?.trim()
      ?.lowercase()
      ?.takeIf { it == "true" || it == "false" }
      ?.toBoolean()
      ?.let { getVisible().set(it) }
    nodeTests.orNull?.let { value -> getTests().set(value) }
    clientLaunchFile.set(layout.projectDirectory.file("$runRoot/build/minecheck/client-launch.txt"))

    this.script.set(script)
    coordinator?.let { this.coordinator.set(it) }
    generatorScript?.let { this.worldGeneratorScript.set(it) }
    expectedObservations?.let { this.expectedObservations.set(file("$dataRoot/$it")) }
    this.expectFailure.set(expectFailure)

    scriptsDir.set(file("$SCRIPTS_ROOT/scripts").absolutePath)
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
  suiteHasServer[taskName] = serverScript != null
  return taskName
}

/** Registers the two screenshot tasks (capture, then byte-for-byte comparison) for [node]. */
fun nodeShots(node: String, loader: String): String {
  val taskName = "test-$node-shots"
  val runTask = "run-$node-shots"
  val runRoot = "versions/$node"
  val dataRoot = dataRootFor(node)

  tasks.register<MinecheckLifecycleTest>(runTask) {
    group = "minecheck"
    description = "Captures the $loader screenshots from the $node client"
    dependsOn(":spotlessApply")
    loaderTask.set(":$node:runClient")
    dependsOn(":$node:devHelperClientLaunch")
    clientLaunchFile.set(layout.projectDirectory.file("$runRoot/build/minecheck/client-launch.txt"))
    script.set("screenshots-client.lua")
    scriptsDir.set(file("$SCRIPTS_ROOT/scripts").absolutePath)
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
    getMinecraftVersion().set(node.substringBeforeLast('-'))
    capturesDir.set(layout.projectDirectory.dir("$runRoot/run/client/screenshots"))
    baselinesDir.set(layout.projectDirectory.dir("$dataRoot/baselines"))
    localBaselinesDir.set(layout.projectDirectory.dir("$dataRoot/local-baselines"))
    ciMode.set(nodeCiBaselines)
    update.set(nodeUpdateBaselines)
    report.set(nodeReportBaselines)
    reportFile.set(layout.buildDirectory.file("minecheck/shots-report/$node.txt"))
    nodeCompareDir.orNull?.let { path -> compareDir.set(layout.dir(providers.provider { file(path) })) }
    nodeOnly.orNull?.let { path -> only.set(layout.file(providers.provider { file(path) })) }
    // One manifest per node by default: the local two-pass run reads it after its report pass, and
    // two nodes in one invocation would otherwise overwrite each other's list.
    manifestFile.set(layout.buildDirectory.file("minecheck/shots-report/$node.jsonl"))
    nodeManifest.orNull?.let { path ->
      manifestFile.set(layout.file(providers.provider { file(path) }))
    }
  }
  return taskName
}

/**
 * Apply a run's mismatch manifest to the committed trees - the step the post-merge chore performs,
 * as a task this repository owns.
 *
 * The chore spelled the same layout as bash in a generated workflow, beside
 * [MinecheckScreenshotBaselines.baselinePrefix], which already builds it from the loader and the
 * Minecraft version; a version root that listed itself produced
 * `versions/tests/versions/tests/baselines` and the sync of #470 pushed nothing. Owning it here also
 * lets a pull request apply the manifest before it merges, so the branch it merges into is never
 * left with the pictures the merge replaced.
 */
tasks.register<MinecheckScreenshotSync>("syncScreenshotBaselines") {
  group = "minecheck"
  description = "Writes a run's mismatch manifest into the committed baseline trees"
  nodeManifest.orNull?.let { path ->
    manifestFile.set(layout.file(providers.provider { file(path) }))
  }
  nodeCapturesRoot.orNull?.let { path ->
    capturesRoot.set(layout.dir(providers.provider { file(path) }))
  }
}

val nodeAggregates = mutableListOf<String>()

nodeNames.forEach { node ->
  val loader = node.substringAfterLast('-')
  val scripts = file("$SCRIPTS_ROOT/scripts")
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
      liveDriverFile.set(layout.projectDirectory.file("$SCRIPTS_ROOT/scripts/live-driver.txt"))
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
        liveDriverFile.set(layout.projectDirectory.file("$SCRIPTS_ROOT/scripts/live-driver.txt"))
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

  // The aggregate runs the same set each 3.x branch's CI ran: the standard lifecycle, the fail
  // path, the multi-suite sessions and the screenshots. The individual per-suite tasks stay
  // registered for debugging one scenario, but running them all here would boot the same server
  // twice for every phase.
  //
  // That set is also what the `test:` aliases are built from, split by the side a suite tests: one
  // with a server script drives a dedicated server, one without runs in the client's own integrated
  // one. Splitting by the scripts a node actually has, rather than by a list of names, is what
  // keeps `test:<node>-client` and `test-<node>` from drifting apart.
  val aggregateSuffixes =
    listOf("lifecycle", "fail", "server", "client", "handoff", "checkpoint", "shots")
  val aggregateSuites = suites.filter { suite -> aggregateSuffixes.any { suite.endsWith("-$it") } }
  nodeClientSuites[node] = aggregateSuites.filter { suiteHasServer[it] != true }
  nodeServerSuites[node] = aggregateSuites.filter { suiteHasServer[it] == true }

  // The shape each side claims is checked from the logs it just wrote: the client-side suites must
  // have run with the client hosting the world (nothing written to the server run dir while they
  // ran), and the server-side suites must have launched a dedicated server that ran a script. The
  // client check is ordered into the gap between the sides - the server suites' logs come after it,
  // and would otherwise look like a server that ran during an integrated one.
  val clientSuites = nodeClientSuites[node].orEmpty()
  val serverSuites = nodeServerSuites[node].orEmpty()
  if (clientSuites.isNotEmpty()) {
    val check = "test-$node-path-client"
    tasks.register<MinecheckPathCheck>(check) {
      group = "minecheck"
      description = "Verifies the $node client suites ran with the client hosting the world"
      dedicated.set(false)
      clientLog.set(
        layout.projectDirectory.file("versions/$node/run/client/logs/client-client.log")
      )
      serverLogs.set(layout.projectDirectory.dir("versions/$node/run/server/logs"))
      report.set(
        layout.projectDirectory.file("versions/$node/build/minecheck/shape-client.txt")
      )
      mustRunAfter(*clientSuites.toTypedArray())
    }
    // Gradle only has "after": the ordering is declared on the side that has to wait, so the server
    // suites wait for the client check rather than the check racing ahead of them.
    serverSuites.forEach { suite -> tasks.getByPath(":$suite").mustRunAfter(check) }
    nodeClientPathChecks[node] = check
  }
  if (serverSuites.isNotEmpty()) {
    val check = "test-$node-path-server"
    tasks.register<MinecheckPathCheck>(check) {
      group = "minecheck"
      description = "Verifies the $node dedicated-server suites launched and scripted a server"
      dedicated.set(true)
      clientLog.set(layout.projectDirectory.file("versions/$node/run/client/logs/client.log"))
      serverLogs.set(layout.projectDirectory.dir("versions/$node/run/server/logs"))
      report.set(
        layout.projectDirectory.file("versions/$node/build/minecheck/shape-server.txt")
      )
      mustRunAfter(*serverSuites.toTypedArray())
    }
    nodeServerPathChecks[node] = check
  }

  val aggregate = "test-$node"
  tasks.register(aggregate) {
    group = "minecheck"
    description = "Runs every lifecycle suite for the $node node and verifies both shapes"
    dependsOn(aggregateSuites)
    dependsOn(listOfNotNull(nodeClientPathChecks[node], nodeServerPathChecks[node]))
  }
  nodeAggregates += aggregate
}

// The alias projects turn these into `test:<node>`, `test:<loader>` and `test:<version>`.
gradle.extensions.extraProperties.set("minecheck.nodeClientSuites", nodeClientSuites)

gradle.extensions.extraProperties.set("minecheck.nodeServerSuites", nodeServerSuites)

gradle.extensions.extraProperties.set("minecheck.nodeClientPathChecks", nodeClientPathChecks)

gradle.extensions.extraProperties.set("minecheck.nodeServerPathChecks", nodeServerPathChecks)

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

// The node whose state the committed sources are written in. It is the tree's decoy (see
// `vcsDecoy` in settings.gradle.kts): switching writes the working tree in that version's form,
// while every project an actual build reaches is a non-active node that compiles a processed copy.
// Stonecutter rewrites this line when you switch versions; keep the marker so its task can find it.
stonecutter active "1.21.4-active" /* [SC] DO NOT EDIT */
