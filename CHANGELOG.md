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
- `minecheck.client.scroll(deltaY[, deltaX])` dispatches a raw scroll-wheel event through the
  client's mouse handler, so screens, recipe viewers and hotbar slot cycling handle it like a real
  wheel movement. Returns `false` where there is no vanilla scroll entrypoint (1.12.2 and older).

## Fixed
- Screenshot captures pin the remaining per-frame client state: block-light flicker, camera eye
  height, vignette brightness, transient action-bar and held-item tooltip timers, and client game
  time synced from the integrated server. The same scene now produces byte-identical captures.
- Synthetically held keys and mouse buttons mirror into vanilla modifier state
  (`InputConstants.isKeyDown` / `InputUtil.isKeyPressed`), so Ctrl/Shift/Alt shortcuts see the
  held modifier like a real keyboard. The mirror clears on release, world leave or dispatch
  failure.
- The `minecheck.manifest` documentation now says the progress bar stays empty at 0% until phases
  are declared, instead of promising an indeterminate bar the overlay does not draw.
