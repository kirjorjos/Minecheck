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
- `minecheck.client.createWorld` accepts `datapacks`, `disabledDatapacks` and `features` lists, so
  optional data packs can load on the first join and feature flags can be enabled at world creation.
  Empty lists leave the vanilla configuration unchanged, and a non-empty option unsupported by the
  running Minecraft version (1.16.4+ for datapacks, 1.19.3+ for features) raises a clear Lua error.
- `minecheck.sendPacket`, `sendPacketTo` and `waitForPacket` carry nested Lua tables as maps (all
  string keys) or lists (contiguous `1..n` keys) at any depth, preserving nested
  `minecheck.int64` and `minecheck.bytes` values. Mixed or sparse tables raise a Lua error,
  unknown wire tags are still skipped, and nesting is capped at 64 levels.
