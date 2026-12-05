// The generated `test:` tree: `test:forge-1.4.7`, `test:1.4.7-forge`, `test:forge` and
// `test:1.4.7`, each optionally suffixed with `-client` (the suites that run in the client's own
// integrated server) or `-server` (the suites a dedicated server hosts). No suffix runs both, client
// first.
//
// Every alias also carries the shape checks of the sides it runs (see MinecheckPathCheck in the
// plugin): they read the logs the suites left behind and assert the shape each side claims. The
// general alias runs both sides in series, so it verifies both branches of the split; a postfix
// alias verifies only the side it names, which is half of the same question and not a full answer.
//
// Nothing runs here: every task is dependsOn wiring over the node suites the root build registers.
// The node list, the alias names and the suite split all come from settings and the root script, so
// a name means the same thing here as it does when it is typed on a command line.
//
// One node's failure does not stop the batch: settings turns `--continue` on for an alias, which is
// how the other suites of the same combination still get to report.

val extra = gradle.extensions.extraProperties.properties

val scope: Set<String> = (extra["minecheck.nodes"] as List<*>).map { it.toString() }.toSet()

// The version whose sources live in the root. A run has to end here: the marker is part of the
// tree a push carries, and leaving it on a node is not a state anyone can push.
val conical = extra["minecheck.conical"].toString()

fun suites(key: String): Map<String, List<String>> =
  (extra[key] as Map<*, *>).entries.associate { entry ->
    entry.key.toString() to (entry.value as List<*>).map { it.toString() }
  }

val clientSuites = suites("minecheck.nodeClientSuites")
val serverSuites = suites("minecheck.nodeServerSuites")

fun checks(key: String): Map<String, String> =
  (extra[key] as Map<*, *>).entries.associate { entry ->
    entry.key.toString() to entry.value.toString()
  }

val clientPathChecks = checks("minecheck.nodeClientPathChecks")
val serverPathChecks = checks("minecheck.nodeServerPathChecks")

/**
 * Sets Stonecutter's active marker, which is the one line in the root script that says which
 * version the sources in the root are written in.
 *
 * It is written here rather than by `stonecutterSwitchTo`: that task regenerates the target's
 * sources, and a build that also generates a node's sources is a build Gradle refuses to order
 * (`stonecutterGenerate` uses `stonecutterMerge`'s output without declaring it). The marker itself
 * is bookkeeping - nothing in this build reads it - so writing the line is all a run needs.
 */
val activeMarks = mutableMapOf<String, TaskProvider<Task>>()
fun activeMark(version: String): TaskProvider<Task> =
  activeMarks.getOrPut(version) {
    tasks.register("active-$version") {
      description = "Marks the sources in the root as written in the $version form"
      val script = rootProject.layout.projectDirectory.file("stonecutter.gradle.kts")
      val marker = Regex("(?m)^stonecutter active \"[^\"]+\"")
      val line = "stonecutter active \"$version\""
      doLast {
        val file = script.asFile
        val text = file.readText()
        check(marker.containsMatchIn(text)) { "no active marker in $file" }
        val updated = marker.replaceFirst(text, line)
        if (updated != text) {
          file.writeText(updated)
          logger.lifecycle("Minecheck: Stonecutter is now active for $version")
        }
      }
    }
  }

val sides: List<Pair<String, (String) -> List<String>>> =
  listOf(
    "" to { node -> clientSuites[node].orEmpty() + serverSuites[node].orEmpty() },
    "-client" to { node -> clientSuites[node].orEmpty() },
    "-server" to { node -> serverSuites[node].orEmpty() },
  )

// The shape checks the same alias carries, keyed like the sides: both for the general alias (the
// run it describes is the one that takes both branches), one for each postfix.
val shapeChecks: Map<String, (String) -> List<String>> =
  mapOf(
    "" to { node -> listOfNotNull(clientPathChecks[node], serverPathChecks[node]) },
    "-client" to { node -> listOfNotNull(clientPathChecks[node]) },
    "-server" to { node -> listOfNotNull(serverPathChecks[node]) },
  )

(extra["minecheck.aliasNodes"] as Map<*, *>).forEach { (name, nodes) ->
  val alias = name.toString()
  val selected = (nodes as List<*>).map { it.toString() }.filter { it in scope }
  if (selected.isEmpty()) {
    // Only nodes this build does not include. Registering the name with nothing to run would be a
    // green answer to a task that did nothing, so it is simply absent.
    return@forEach
  }
  val what = if (selected.size == 1) selected.single() else "${selected.size} nodes"

  // Two sides, one after the other, the quicker one first. These are all root-project tasks, so
  // Gradle runs them serially either way; the constraint is what makes "in series" hold whatever
  // order a dependency list happened to be read in.
  val client = selected.flatMap { clientSuites[it].orEmpty() }.distinct()
  val server = selected.flatMap { serverSuites[it].orEmpty() }.distinct()
  if (client.isNotEmpty() && server.isNotEmpty()) {
    val clientPaths = client.map { ":$it" }
    // Additive, not `setMustRunAfter`: the server suites already carry the ordering that keeps the
    // client-side shape check ahead of them (it reads the client log before a server suite's launch
    // would rewrite it), and replacing the list here threw that away.
    server.forEach { task -> tasks.getByPath(":$task").mustRunAfter(clientPaths) }
  }

  // One node runs in its own form; several cannot share a single active marker, so they run in the
  // conical one.
  val target = if (selected.size == 1) selected.single() else conical
  // Registered here, not inside the task action: a task cannot be registered while another one is
  // being configured.
  val mark = activeMark(target)
  val restore = activeMark(conical)
  // An alias that runs the conical node marks and restores the same version, and `activeMark`
  // returns one task per version: a single task cannot both precede a suite and be ordered after it
  // (`dependsOn` plus `mustRunAfter`), which Gradle refuses as a circular dependency. There is
  // nothing to restore in that case - a run of the conical form ends where it already is - so the
  // suites only take the mark and the restore stays out of that graph.
  val restores = target != conical

  // The marker hangs off the suites, not off the alias: an alias whose suite fails is skipped, and
  // a skipped task does not restore anything - which would leave the tree switched exactly when a
  // run went wrong. A finalizer of a suite runs whether that suite passed or failed, and
  // `mustRunAfter` every suite keeps the restore until the last one is done.
  val suitesRun = selected.flatMap { clientSuites[it].orEmpty() + serverSuites[it].orEmpty() }.distinct()
  // Only an alias that leaves a different form behind wires the marker onto its suites. A multi-node
  // alias runs in the conical form, so its suites have nothing to mark: `activeMark(conical)` is the
  // same task their siblings elsewhere restore to, and having one suite depend on it while another
  // finalizes it is the circular dependency Gradle refused.
  if (restores) {
    suitesRun.forEach { suite ->
      tasks.getByPath(":$suite").apply {
        dependsOn(mark)
        finalizedBy(restore)
      }
    }
  }
  // No `mustRunAfter` on the restore: it is a finalizer of every suite in `suitesRun`, and Gradle
  // runs a finalizer once, after the last task that finalizes it. Ordering it explicitly was a
  // global edge on a task every alias shares (the conical mark), so one alias's ordering reached
  // into another's graph - `test:fabric` depends on the conical mark for every node it covers,
  // while `test:1.14.4-fabric` ordered that same mark after its own suites - and Gradle reported
  // that pair as a circular dependency.

  sides.forEach { (postfix, pick) ->
    tasks.register(alias + postfix) {
      group = "test"
      description =
        when (postfix) {
          "-client" ->
            "Runs the client-side suites of $what (integrated server) and verifies that shape"
          "-server" ->
            "Runs the dedicated-server suites of $what and verifies that shape"
          else -> "Runs both sides of $what in series, client first, and verifies both shapes"
        }
      dependsOn(mark)
      if (restores) {
        finalizedBy(restore)
      }
      dependsOn(selected.flatMap(pick).distinct().map { ":$it" })
      dependsOn(selected.flatMap(shapeChecks.getValue(postfix)).distinct().map { ":$it" })
    }
  }
}
