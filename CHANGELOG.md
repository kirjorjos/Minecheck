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
- Command output, chat history, and game log capture for scripts, with cross-loader support for
  reading the latest command result and observing chat/log entries.
- Client and server player queries (inventory, position, state) plus direct player actions for
  movement, inventory manipulation, and interaction.
- Full entity data queries and entity actions, including spawning, modifying, and inspecting
  entities across every supported Minecraft version and loader.
- Block state, fluid, redstone, and environment queries with richer block data across all loaders.
- Precise block and inventory slot interaction simulation for scripts.
- Generic screen, widget, and tooltip inspection APIs so scripts can assert on GUI contents.
- Client feedback and visual state inspection APIs.
- Semantic recipe viewer queries beyond recipe slots, with support for the installed recipe viewer.
- Arbitrary modded channel payload sending and observation, including nested table payloads and
  channel history.
- Server registry and resource queries with resource-reload synchronization.
- Synchronized deterministic tick stepping for client-server harness scripts.
- Dimension-aware `isChunkLoaded`, `isChunkUnloaded`, `waitForChunk`, `waitForChunkLoaded`,
  and `waitForChunkUnloaded` APIs, plus `waitForConfigReload` and `isConfigReloading` waits for
  mod config reloads after scripts rewrite config files.
