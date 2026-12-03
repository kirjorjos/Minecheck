// The generated `build:` tree: the same four shapes as `test:` without the side postfixes, because a
// node is built whole or not at all.
//
// Tests are an optional prerequisite, not one baked in: a build alias builds and only builds, until
// the caller asks for the suites too (`-Pminecheck.build.tests=true`, or `MINECHECK_BUILD_TESTS`).
// CI asks, because a release is built from a tree whose suites passed; a local "does it still
// compile" does not have to wait for a game to boot.

val extra = gradle.extensions.extraProperties.properties

val scope: Set<String> = (extra["minecheck.nodes"] as List<*>).map { it.toString() }.toSet()

val withTests =
  providers
    .gradleProperty("minecheck.build.tests")
    .orElse(providers.environmentVariable("MINECHECK_BUILD_TESTS"))
    .map { it.trim().toBoolean() }
    .orElse(false)

(extra["minecheck.aliasNodes"] as Map<*, *>).forEach { (name, nodes) ->
  val alias = name.toString()
  val selected = (nodes as List<*>).map { it.toString() }.filter { it in scope }
  if (selected.isEmpty()) {
    return@forEach
  }
  val what = if (selected.size == 1) selected.single() else "${selected.size} nodes"

  tasks.register(alias) {
    group = "build"
    description =
      if (withTests.get()) "Runs the suites of $what, then builds" else "Builds $what"
    dependsOn(selected.map { ":$it:build" })
    if (withTests.get()) {
      dependsOn(":test:$alias")
    }
  }
}
