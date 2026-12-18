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
-- A known starting inventory: the gives below are asserted as slots, and a merged session reaches
-- this phase with whatever the world it plays in left in the player's hotbar. A standalone run
-- starts from an empty one, so this only makes the two agree.
minecheck.server.runCommand("clear " .. player)

--- The running line's version, ordered as numbers, so a guard reads as the line it is about.
local function atLeast(major, minor, patch)
  local ma, mi, pa = minecheck.minecraftVersion():match("^(%d+)%.(%d+)%.?(%d*)")
  ma, mi, pa = tonumber(ma) or 0, tonumber(mi) or 0, tonumber(pa) or 0
  if ma ~= major then
    return ma > major
  end
  if mi ~= minor then
    return mi > minor
  end
  return pa >= (patch or 0)
end

local g1 = minecheck.server.runCommand("give " .. player .. " minecraft:emerald 1")
check(g1.result > 0, "emerald given")
-- 1.20.5 replaced the item tag's `display` key with the `custom_name`/`custom_data` components;
-- below that line the name still travels in `display.Name`, and there is no custom data to carry.
local g2 = minecheck.server.runCommand(
  atLeast(1, 20, 5)
      and "give "
        .. player
        .. " minecraft:iron_sword[minecraft:custom_name='{\"text\":\"Minecheck Test Sword\",\"italic\":false}',minecraft:custom_data={minecheck_test_sword:1b}] 1"
    or "give "
      .. player
      .. " minecraft:iron_sword{display:{Name:'{\"text\":\"Minecheck Test Sword\",\"italic\":false}'}} 1"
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
