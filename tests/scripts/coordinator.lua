-- Phases:
--   phase A: create a superflat world, leave it          (title screen)
--   phase B: rejoin the existing local world, leave it    (title screen)
--   phase C: join the parallel dedicated server, leave it (title screen)
--   end:     quit (the one and only process exit)

-- Forge dev clients stop on FML's "mod loading warnings" screen instead of the title screen. Dismiss
-- it before anything else: the button is `fml.button.continue.launch`. On a loader that never shows
-- that screen this matches nothing and does nothing.
if minecheck.client.clickGui("Proceed to main menu", 0, 1) then
  minecheck.expect(minecheck.waitFor(minecheck.client.isOnTitleScreen, 30), "dismissed the mod-loading screen")
end

-- Third-party plugins extend the surface through minecheck.ext; the table always exists (empty when
-- no plugin is installed on the classpath), so a script can index it without a nil guard.
minecheck.expect(type(minecheck.ext) == "table", "minecheck.ext is a table")

local function runPhase(name, fn)
  minecheck.log("phase: " .. name)
  local ok, err = pcall(fn)
  minecheck.expect(ok, name)
  if ok then
    local d = minecheck.client.disconnect(30)
    minecheck.expect(d, name .. " (back to title)")
    minecheck.expect(minecheck.client.isOnTitleScreen(), name .. " (isOnTitleScreen)")
    minecheck.expect(minecheck.client.isInWorld() == false, name .. " (isInWorld false)")
  else
    minecheck.log("phase failed: " .. tostring(err), "error")
    return false
  end
  return true
end

-- phase A: create + leave a fresh world
runPhase("create world", function()
  local c = minecheck.client.createWorld({ name = "minecheck_world" })
  if not c then
    -- A client whose title screen is still finishing can drop the first world-entry request, and
    -- the platform reports that as a plain false rather than an error. Ask once more before
    -- calling the run broken: a world that comes up on the second ask is a slow boot, not a bug.
    c = minecheck.client.createWorld({ name = "minecheck_world" })
  end
  if not c then
    minecheck.fail("createWorld failed")
  end

  local settled = minecheck.waitFor(minecheck.client.worldGenSettled, 90)
  if not settled then
    minecheck.fail("worldgen did not settle before leave")
  end

  minecheck.expect(minecheck.client.isInWorld(), "isInWorld after createWorld")
  minecheck.expect(minecheck.client.isOnTitleScreen() == false, "isOnTitleScreen false in a world")
end)

-- phase B: rejoin the saved world
runPhase("rejoin world", function()
  local j = minecheck.client.joinLocalWorld("minecheck_world", 300)
  if not j then
    minecheck.fail("joinLocalWorld failed")
  end
end)

-- phase C: join the parallel dedicated server on localhost
runPhase("join+leave server", function()
  local j = minecheck.client.joinServer("localhost:25565", 300)
  if not j then
    minecheck.fail("joinServer failed")
  end
  -- Leaving as soon as joinServer returns can beat the server's waitForPlayer poll, which then sees
  -- nobody and fails the run; wait for the server to confirm it saw this player (#504). The server
  -- gives up on the join after 180 s, so a missing cue fails shortly after that rather than at the
  -- default timeout.
  local seen = minecheck.waitForPacket("server-saw-join", 200)
  minecheck.expect(seen ~= false, "the server saw the player join")
end)

minecheck.client.quit()
