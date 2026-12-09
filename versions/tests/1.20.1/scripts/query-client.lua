-- Client half of the entity query integration test:
--  Join the dedicated server, assert what the *client* can see through its own view of the world,
--  then punch the server's target to death (the spec's "punch a mob with a particular tag" example,
--  with the type standing in for the tag because vanilla never syncs entity tags to clients).

-- Forge dev clients stop on FML's "mod loading warnings" screen instead of the title screen. Dismiss
-- it before anything else: the button is `fml.button.continue.launch`. On a loader that never shows
-- that screen this matches nothing and does nothing.
if minecheck.client.clickGui("Proceed to main menu", 0, 1) then
  minecheck.expect(minecheck.waitFor(minecheck.client.isOnTitleScreen, 30), "dismissed the mod-loading screen")
end

-- A phase is already in the world; only the coordinator joins and leaves (see `_G.MINECHECK_PHASE`).
local phase = _G.MINECHECK_PHASE ~= nil
if not phase then
  local joined = minecheck.client.joinServer("localhost:25565", 300)
  if not minecheck.expect(joined, "joined query-test server") then
    minecheck.fail("joinServer failed")
  end
end

-- Client-side entity query. The server spawns a vex for this phase: vexes never spawn naturally in
-- the overworld, so the type is a handle the client can actually use to tell our target apart from
-- worldgen mobs.
local targetId = nil
local seen = minecheck.waitFor(function()
  local found = minecheck.client.findNearbyEntities("minecraft:vex")
  if #found == 1 then
    targetId = found[1].id
    return true
  end
  return false
end, 180)
if not minecheck.expect(seen, "client sees the server-spawned target") then
  minecheck.fail("the client never saw the punch target")
end
minecheck.log("query test: client sees target id " .. tostring(targetId))

local function target()
  for _, e in pairs(minecheck.client.findNearbyEntities("minecraft:vex")) do
    if e.id == targetId then
      return e
    end
  end
  return nil
end

-- The server has finished reading the target's state and cues us over Minecheck's packet channel.
-- Attacking any earlier would move the target under the server's own "settled and still" assertions
-- — and, as a phase, this wait is also what keeps the client from swinging before the server has put
-- the sword in its hand. The channel replays history, so a cue sent while the client was still in the
-- beacon phase still satisfies this.
local cued = minecheck.waitForPacket("punch_ready", 180)
if not minecheck.expect(cued ~= false, "server cued the punch phase") then
  minecheck.fail("no punch cue from the server")
end

-- Aim at it and hold attack until it is gone, re-finding it on every swing so a knockback nudge
-- (or the aim being a frame stale) cannot leave the crosshair behind.
local killed = false
for _ = 1, 40 do
  local t = target()
  if t == nil then
    killed = true
    break
  end
  -- pos is the entity's feet; a vex is 0.8 tall, so its middle is 0.4 up.
  minecheck.client.lookAt(t.pos.x, t.pos.y + 0.4, t.pos.z)
  -- Hold the attack until the swing lands: a press that starts and ends between two client ticks is
  -- never sampled, and a busy runner draws few of them.
  minecheck.client.press("key.attack", 2, function()
    return target() == nil
  end)
end
-- The kill is the server's to decide and crosses a packet: a swing that landed on the last
-- pass of the loop is not a miss, it is a death that has not arrived yet.
killed = killed or minecheck.waitFor(function()
  return target() == nil
end, 15)
minecheck.expect(killed, "punched the target to death")
minecheck.expect(#minecheck.client.findNearbyEntities("minecraft:vex") == 0, "the client no longer sees it")

if not phase then
  local left = minecheck.client.leaveWorld(60)
  minecheck.expect(left, "left query-test server")
  minecheck.client.quit()
end
