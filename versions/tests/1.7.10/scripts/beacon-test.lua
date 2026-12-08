local player = "Dev"
local joined = minecheck.server.waitForPlayer(player, 180)
if not joined then
  minecheck.fail("player " .. player .. " never joined the beacon-test server")
end

local settled = minecheck.waitFor(minecheck.server.worldGenSettled, 180)
if not settled then
  minecheck.fail("worldgen did not settle before setup")
end

local function check(result, name)
  minecheck.expect(result, name)
  if not result then
    minecheck.fail(name)
  end
end

minecheck.server.runCommand("op " .. player)
-- Survival explicitly: the chest assertions below click slots, and a creative client's clicks do not
-- move items between containers. A standalone run inherits survival from the world; a merged
-- session must not depend on whatever mode the world was left in.
minecheck.server.runCommand("gamemode survival " .. player)
-- Let the mode change land before the gives. A merged session reaches this phase with a creative
-- client, whose container is the creative item list until the server's change arrives; a give
-- written in that window lands in that list instead of the inventory, and the client then waits
-- 90 s for an emerald that was sent. The change takes well under a second on a loaded runner.
minecheck.wait(2)
-- A known starting inventory: the gives below are asserted as slots, and a merged session reaches
-- this phase with whatever the world it plays in left in the player's hotbar. A standalone run
-- starts from an empty one, so this only makes the two agree.
minecheck.server.runCommand("clear " .. player)

local g1 = minecheck.server.runCommand("give " .. player .. " minecraft:emerald 1")
check(g1.result > 0, "emerald given")
local g2 = minecheck.server.runCommand(
  "give " .. player .. ' minecraft:iron_sword{display:{Name:\'{"text":"Minecheck Test Sword","italic":false}\'}} 1'
)
check(g2.result > 0, "named sword given")
local g3 = minecheck.server.runCommand("give " .. player .. " minecraft:redstone 8")
check(g3.result > 0, "8 redstone given (partial moveItem check)")

-- A phase shares the session: the coordinator decides when the player leaves and when the server
-- stops (see `_G.MINECHECK_PHASE` in docs/lua-api.md).
if not _G.MINECHECK_PHASE then
  minecheck.log("beacon test: player op'd and items given, waiting for client to leave")
  -- No explicit timeout: the client is a separate process running its own script, so how long it
  -- needs is not something this script can know. A hard-coded 90 s here failed a CI run whose
  -- client was still finishing a Java-side probe at 93 s. The ceiling is config.defaultTimeout,
  -- which the harness stages for the whole run.
  local left = minecheck.server.waitForPlayerLeave(player)
  check(left, "client left after beacon test")
  minecheck.server.runCommand("stop")
end
