# Changelog

<!--
Pending release notes. Write the entries for the *next* release below this comment.

The release workflow copies everything after the title and this comment into the GitHub Release
body, and aborts the release if there is nothing there. Once the release is published it resets
this file back to this header on the development branch — published notes live in the GitHub
Release, so this file never accumulates version sections.

Suggested shape, delete what you do not use:

## Added
-

## Changed
-

## Fixed
-->

## Added
- A test plan: `minecheck.plan`, `minecheck.setup` and `minecheck.test` run named scripts, count
  only tests in `Test N of M`, and automatically restore each test's entry checkpoint. A failed test
  is contained; a failed restore or setup aborts.
- Declarative checkpoints: `minecheck.checkpoint{...}` captures a structure-block region, entities,
  player NBT and world state, with `:matches()`, `:apply()`, `:digest()` and `minecheck.checkpoint.get`.
- Test progress on the view window: a reused bossbar-styled overlay with per-phase segments from
  `minecheck.manifest` and `minecheck.phase{ expectedSeconds = ... }`, green while running and red
  at the failing check. It is drawn on the Swing window, never in a capture, and headless runs log
  the same progress.
- `-Pminecheck.viewWindow`, `-Pminecheck.progressBar` and `-Pminecheck.tests` for local runs.
- `minecheck.structureBlock{...}` places and configures a structure block for authoring.

## Changed
- `minecheck.phase` takes a single table. The positional form is removed and fails with a message
  naming the table shape.
- A build includes only the nodes whose tasks it will run. Every node's script applies unimined,
  which downloads and remaps a Minecraft jar while the project is configured, so a one-node suite
  used to pay for all 65 — more heap than CI gives a job, and ten minutes of configuration to run a
  task named after one node. Anything the task names do not name still builds the whole tree.

## Fixed
- The legacy Forge nodes register the backport block's GUI handler with the mod instance FML knows.
  The stand-in object a handler was registered with is resolved by FML to no container, which it
  answers with "Invalid attempt to create a GUI during mod construction" between pre-init and init.
- 1.12 Forge realises `runServer` lazily instead of from a `projectsEvaluated` listener, where
  resolving unimined's configurations is refused by Gradle 9 and stops the build before a suite
  starts.
- The per-loader aggregates the shared CI runs are registered in `stonecutter.gradle.kts`, so those
  jobs run a node's suites instead of failing with "Task not found".
- The tree's nodes have a matrix of their own, one job per node, because a per-loader job cannot run
  65 nodes inside its limit.

