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
- Fabric, Forge, NeoForge, Quilt, SpongePowered Mixin, old Minecraft libraries (including
  Mojang's fastutil fork and Legacy Fabric mappings), Forge Scala modules and loader libraries
  (ModLauncher, BootstrapLauncher, SecureJarHandler, typetools), MCP mappings, and mod
  dependencies now resolve from their own Maven repositories before Maven Central, and Central is
  never queried for groups hosted elsewhere (including Unimined's local mapping providers), so
  Central rate limits can no longer stall packaging for any node.
- Spotless and the included Gradle plugin build now resolve their artifacts from the Aliyun and
  Huawei Maven mirrors before Maven Central, so release and CI builds no longer loop on HTTP 429
  rate limits from Central.
- The Spotless plugin marker now resolves from the Aliyun Gradle plugin mirror as well, so CI
  builds no longer depend on the Gradle Plugin Portal for it.
- NeoForge jars now register `minecheck.mixins.json` in `META-INF/neoforge.mods.toml`, so the
  window, input, sound, and server-pacing mixins load at runtime.
- `minecheck.server.*` actions now target the integrated server on newer NeoForge clients, so
  scripts running in a hosted singleplayer world can use spawn, registry, recipe, and player
  actions instead of failing with `server-only function called on client`.
- Item stack ids on 26.1.2 now return resource locations such as `minecraft:stone` instead of
  numeric raw ids, fixing inventory, held-item, and slot tooltip lookups.
- `minecheck.client.useOnBlock`, `clickWidget`, and the Lua `clickSlot` action now perform their
  clicks on 26.1.2 instead of returning `false`.
- `minecheck.client.runCommand` with `capture = true` on an integrated client now returns the
  current command's captured lines and actual success/result instead of stale chat feedback and
  hardcoded success.
- `minecheck.client.runCommand` on integrated clients for Minecraft 1.12.2 and older no longer
  deadlocks the client and server threads.
- Held left-click mining and breaking blocks now work while Minecheck keeps the mouse cursor
  unlocked, instead of stalling because the game saw the mouse as not grabbed.
- `runCommand` with capture now installs its feedback capture through the command source/output on
  every mapping, so command feedback lines are returned instead of silently dropped.
- `minecheck.client.closeScreen` now closes screens through `close`/`onClose` on every mapping
  version, so container screens also close the server-side container and later slot clicks work.
