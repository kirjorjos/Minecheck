-- Client half of the spawn integration test:
--  Join the dedicated server, let the server script verify its spawns, then leave.

-- Forge dev clients stop on FML's "mod loading warnings" screen instead of the title screen. Dismiss
-- it before anything else: the button is `fml.button.continue.launch`. On a loader that never shows
-- that screen this matches nothing and does nothing.
if minecheck.client.clickGui("Proceed to main menu", 0, 1) then
  minecheck.expect(minecheck.waitFor(minecheck.client.isOnTitleScreen, 30), "dismissed the mod-loading screen")
end

-- This suite's work is all on the server; in a merged session the client only has to be present, so
-- a phase neither joins nor leaves (see `_G.MINECHECK_PHASE` in docs/lua-api.md).
local phase = _G.MINECHECK_PHASE ~= nil
if not phase then
  local joined = minecheck.client.joinServer("localhost:25565", 300)
  if not minecheck.expect(joined, "joined spawn-test server") then
    minecheck.fail("joinServer failed")
  end

  local left = minecheck.client.leaveWorld(60)
  minecheck.expect(left, "left spawn-test server")
  minecheck.client.quit()
end
