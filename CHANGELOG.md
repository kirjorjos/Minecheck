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

## Fixed
- The 1.4.7 through 1.16.4 nodes build Java 7/8 bytecode again. The move to one tree lost the
  downgrade producer, so 4.0.0 shipped Java 17 class files that those game runtimes cannot load.
- The lifecycle suites are wired into the build again, in `stonecutter.gradle.kts` — the root build
  script Stonecutter actually installs. 4.0.0 registered them in `build.gradle.kts`, which that build
  never evaluates, so the release shipped without a suite being run. Every node now has
  `test-<node>`, and `scripts/test_all_nodes.sh` runs the whole sweep.

