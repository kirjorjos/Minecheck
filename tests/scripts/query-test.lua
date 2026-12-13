-- Dedicated-server script (entity query integration test):
--  Wait for the CI player to join, place a platform in the player's loaded ticking chunk, spawn a NoAI cow on it, tag it with a unique tag, and verify minecheck.server.findEntities returns it by id / type / tag / position. Also asserts the deterministic gamerules the loader applies at server start.
--
-- Worldgen may leave natural mobs in the generated chunks, so every assertion targets the tagged cow we spawn (never whole-world counts).
local player = "Dev"
local joined = minecheck.server.waitForPlayer(player, 180)
if not joined then
  minecheck.fail("player " .. player .. " never joined the query-test server")
end

local settled = minecheck.waitFor(minecheck.server.worldGenSettled, 180)
if not settled then
  minecheck.fail("worldgen did not settle before spawning")
end

local function check(result, name)
  minecheck.expect(result, name)
  if not result then
    minecheck.fail(name)
  end
end

local function len(t)
  local n = 0
  for _ in pairs(t) do
    n = n + 1
  end
  return n
end

local function hasEntity(list, id)
  for _, e in pairs(list) do
    if e.id == id then
      return e
    end
  end
  return nil
end

-- Deterministic-world gamerules are applied by the loader at server start.
-- {@code gamerule <name>} returns 1 while the rule is true, 0 once false.
local function ruleIsFalse(name)
  return minecheck.server.runCommand("gamerule " .. name).result == 0
end
check(ruleIsFalse("doMobSpawning"), "doMobSpawning is false")
check(ruleIsFalse("doDaylightCycle"), "doDaylightCycle is false")
check(ruleIsFalse("doWeatherCycle"), "doWeatherCycle is false")
check(ruleIsFalse("doInsomnia"), "doInsomnia is false")

-- No entity carries the tag yet.
local none = minecheck.server.findEntities(nil, "querytag")
check(len(none) == 0, "no entity has the tag before tagging")

-- The joined player is an entity too: find them to learn where they stand, then build the platform 2 blocks east so the cow lands in the same loaded ticking chunk as the player (fixed far-away platforms proved unreliable).
local px, py, pz = nil, nil, nil
for _, e in pairs(minecheck.server.findEntities()) do
  if e.type == "minecraft:player" then
    px, py, pz = e.pos.x, e.pos.y, e.pos.z
    break
  end
end
check(px ~= nil, "joined player is findable with a position")

-- The dedicated server runs the harness's flat world (`tests/flat-world.json`): four layers counted
-- up from the bottom of the world — bedrock, two of dirt, grass — so the standing surface is the top
-- of that stack. Where the bottom sits depends on the line: 1.18 starts the layers at -64 and tops
-- out at -60, while 1.16.5 has no negative Y at all. The heightmap answers that per column, so the
-- probe below scans down from the player's own feet and stops at the surface the world reports
-- rather than at a height this script owns.
local bx = math.floor(px) + 2
local bz = math.floor(pz)
-- The player's chunk arrives before its heightmap is primed: an immediate read answers 0, which
-- sits above the scan below and would make it hunt for a surface it can never reach. Zero is not a
-- surface in this world (the flat layers start at 0 or -64), so wait for the heightmap.
local SURFACE_Y
local surfaceKnown = minecheck.waitFor(function()
  SURFACE_Y = minecheck.server.groundHeight(bx, bz)
  return SURFACE_Y ~= nil and SURFACE_Y ~= 0
end, 90)
check(surfaceKnown, "the probe column is loaded, so its surface is known")
local function isAir(x, y, z)
  return minecheck.server.runCommand("execute if block " .. x .. " " .. y .. " " .. z .. " minecraft:air").result == 1
end
local surfY = nil
-- `groundHeight` answers where a player would stand — the first air above the surface — so the scan
-- starts one below it, at the top block of the stack, and walks down from the player's feet.
for y = math.floor(py) + 48, SURFACE_Y - 1, -1 do
  if not isAir(bx, y, bz) then
    surfY = y
    break
  end
end
check(surfY ~= nil, "found surface level beside the player")
local platform = minecheck.server.spawnBlock("minecraft:stone", { x = bx, y = surfY + 1, z = bz }, {}, true)
check(platform.success, "platform block placed beside the player")

-- Spawn the NoAI cow directly ON the platform (feet at surfY + 2): no fall, no suffocation, and NoAI keeps it standing exactly where it lands.
local cow = minecheck.server.spawnEntity("minecraft:cow", { x = bx + 0.5, y = surfY + 2, z = bz + 0.5 }, { NoAI = true })
check(cow.success, "spawnEntity cow succeeded")
check(cow.id ~= nil and cow.id > 0, "spawnEntity returned an entity id")

-- findEntities by type: the cow's network id shows up.
local byType = minecheck.waitFor(function()
  return hasEntity(minecheck.server.findEntities("minecraft:cow"), cow.id) ~= nil
end, 10)
check(byType, "findEntities(type) sees the spawned cow by id")

-- Tag the cow (all cows for simplicity; only ours has the id we track).
local tagged = minecheck.server.runCommand("tag @e[type=minecraft:cow] add querytag")
check(tagged.result >= 1, "tag command ran")

local function ourCow()
  return hasEntity(minecheck.server.findEntities(nil, "querytag"), cow.id)
end

-- findEntities by tag: exactly our cow (no other entity carries the tag).
local byTag = minecheck.waitFor(function()
  return ourCow() ~= nil
end, 5)
check(byTag, "findEntities(tag) sees the tagged cow")
local taggedInfo = ourCow()
check(taggedInfo ~= nil and taggedInfo.type == "minecraft:cow", "tagged entry reports type")
check(taggedInfo ~= nil and taggedInfo.tags[1] == "querytag", "tagged entry reports the tag")
-- Collision resolution runs even with NoAI, so the cow can be nudged by a fraction of a block
-- before this read: the assertion is that it still reports the block column it was spawned in,
-- not bit-exact coordinates.
check(
  taggedInfo ~= nil
    and math.abs(taggedInfo.pos.x - (bx + 0.5)) <= 0.5
    and math.abs(taggedInfo.pos.z - (bz + 0.5)) <= 0.5,
  "tagged entry reports the spawn x/z"
)

-- Combined type + tag filter, and a miss for other types.
local both = minecheck.server.findEntities("minecraft:cow", "querytag")
check(hasEntity(both, cow.id) ~= nil, "findEntities(type, tag) matches the tagged cow")
local misses = minecheck.server.findEntities("minecraft:zombie", "querytag")
check(len(misses) == 0, "findEntities(type, tag) misses other types")

-- The NoAI cow must not move after settling: two consecutive reads report the same position.
local lastX, lastY, lastZ = nil, nil, nil
local still = minecheck.waitFor(function()
  local e = ourCow()
  if e == nil then
    return false
  end
  if lastX ~= nil and e.pos.x == lastX and e.pos.y == lastY and e.pos.z == lastZ then
    return true
  end
  lastX, lastY, lastZ = e.pos.x, e.pos.y, e.pos.z
  return false
end, 15)
check(still, "findEntities(tag) reports the cow settled and still")

-- --- client punch phase -----------------------------------------------------
-- The spec's "punch a mob with a particular tag" example, driven from the *client*: the client
-- finds the target through its own view of the world, aims at it, and attacks until it dies.
--
-- The test double is a mob that never spawns naturally in the overworld, so a client-side type
-- query can only match the one we spawn. A scoreboard tag could not be the client-side handle at
-- all: vanilla never syncs entity tags to clients. A vex is the usual choice; lines before 1.11
-- predate it, and a snow golem is the same kind of handle there — it exists only when a player
-- builds one.
-- The line's minor version, read once: the target, the command roots and the item names below all
-- move at different points of it.
local major = tonumber((minecheck.minecraftVersion():match("^(%d+)")) or "") or 0
local minor = major == 1 and (tonumber((minecheck.minecraftVersion():match("^%d+%.(%d+)")) or "") or 0) or 999
local patch = tonumber((minecheck.minecraftVersion():match("^%d+%.%d+%.(%d+)")) or "") or 0
local TARGET_TYPE = minor < 11 and "minecraft:snow_golem" or "minecraft:vex"
-- 1.21.2 dropped the `generic.` prefix from the attribute ids, so the key the immunity is set
-- under moves there — the old id is "Can't find element" and the command never runs.
local KNOCKBACK =
  (minor > 21 or (minor == 21 and patch >= 2)) and "minecraft:knockback_resistance"
  or "minecraft:generic.knockback_resistance"
local vx = math.floor(px)
local vz = math.floor(pz)
local vy = math.floor(py) + 2 -- Guaranteed air for the spawn (the player's own column above their head; a tree or ceiling there
-- would otherwise swallow the target). `fill` reports the blocks it *changed*, so it is not
-- asserted — an already-empty cell is just as good, and the `execute if block` test below is what
-- actually matters.
minecheck.server.runCommand(
  "fill " .. vx .. " " .. vy .. " " .. vz .. " " .. vx .. " " .. (vy + 1) .. " " .. vz .. " minecraft:air"
)
check(
  minecheck.server.runCommand("execute if block " .. vx .. " " .. vy .. " " .. vz .. " minecraft:air").result == 1,
  "target cell is air"
)
-- Command roots move between lines, so every command below is chosen from the running version
-- instead of assumed: `attribute` arrives in 1.16, and 1.17 replaces `replaceitem` with
-- `item replace ... with ...`.
local vexNbt = { NoAI = true, NoGravity = true }
if minor < 16 then
  -- No `attribute` root yet, and 1.16 is what renames the attribute keys to snake_case, so the
  -- resistance has to arrive with the spawn under its old name — the `data get` below is what
  -- proves it landed.
  vexNbt.Attributes = { { Name = "generic.knockbackResistance", Base = 1.0 } }
end
local vex = minecheck.server.spawnEntity(TARGET_TYPE, { x = vx + 0.5, y = vy, z = vz + 0.5 }, vexNbt)
check(vex.success, "spawnEntity the target succeeded")
check(minecheck.server.runCommand("tag @e[type=" .. TARGET_TYPE .. "] add punchtarget").result >= 1, "marked the punch target")
-- Survival plus a real weapon: a creative player's attacks deal no damage, and a bare fist needs ten
-- hits on a vex. `gamemode` reports the players it *changed*, so an already-survival player returns
-- 0 — assert the resulting mode instead.
minecheck.server.runCommand("gamemode survival " .. player)
check(
  minecheck.server.runCommand("execute if entity @a[gamemode=survival,name=" .. player .. "]").result == 1,
  "client player is in survival"
)
-- The sword has to end up in the *hand*, not merely in the inventory: a merged session's earlier
-- phases (beacon) leave items in the hotbar, so a bare `give` lands the sword in a later slot and the
-- client swings an emerald at the target instead — 40 hits that do nothing. Both forms name the
-- selected slot explicitly, and are the same command in a standalone run where the hotbar is empty.
-- Two things move: 1.17 replaced `replaceitem` with `item replace ... with ...` (every line below
-- 1.17 has no `item` root at all — "Unknown or incomplete command"), and netherite arrives in 1.16
-- ("Unknown item 'minecraft:netherite_sword'"), so earlier lines swing a diamond sword instead.
local swordItem = minor >= 16 and "minecraft:netherite_sword" or "minecraft:diamond_sword"
local swordCommand
if minor < 8 then
  -- Neither `replaceitem` (1.8) nor `item replace` (1.17) exists here: a give is the only way to
  -- put the sword in the hand, and on a fresh join the first free slot is the selected one.
  swordCommand = "give " .. player .. " " .. swordItem .. " 1 0"
elseif minor < 17 then
  swordCommand = "replaceitem entity " .. player .. " hotbar.0 " .. swordItem
else
  swordCommand = "item replace entity " .. player .. " hotbar.0 with " .. swordItem
end
check(minecheck.server.runCommand(swordCommand).result >= 1, "client player given a sword in the hand")
-- Knockback immunity: without it every hit pushes the target out from under the crosshair. The
-- attribute command takes a single-entity selector, so `limit=1` is required (`@e[...]` alone is
-- rejected as "allows more than one" even when only one entity matches).
local knockbackImmune
if minor < 16 then
  knockbackImmune = minecheck.server.runCommand(
    "data get entity @e[type=" .. TARGET_TYPE .. ",tag=punchtarget,limit=1] Attributes[0].Base"
  ).result >= 1
else
  knockbackImmune = minecheck.server.runCommand(
    "attribute @e[type="
      .. TARGET_TYPE
      .. ",tag=punchtarget,limit=1] "
      .. KNOCKBACK
      .. " base set 1.0"
  ).result >= 1
end
check(knockbackImmune, "punch target is knockback-immune")

-- Cue the client over Minecheck's own channel — the documented cross-process signal. Sent only now:
-- the client attacks as soon as it sees the target, and an earlier attack would move it under the
-- "settled and still" assertions above.
minecheck.log("query test: all server expects done, cueing the client to punch")
check(minecheck.sendPacket("punch_ready"), "cued the client over the packet channel")

-- A phase leaves the session running: the coordinator owns the player-leave wait and the stop (see
-- `_G.MINECHECK_PHASE` in docs/lua-api.md).
if not _G.MINECHECK_PHASE then
  -- The client's punch phase runs in another process and decides when it leaves; the ceiling comes
  -- from config.defaultTimeout rather than a number guessed here.
  local left = minecheck.server.waitForPlayerLeave(player)
  check(left, "client left after query test")
  -- The client only leaves once the target is gone, so its absence proves a real player attack
  -- killed it (findEntities by tag, the only side where tags exist).
  check(#minecheck.server.findEntities(TARGET_TYPE, "punchtarget") == 0, "the punched target died")
  minecheck.server.runCommand("stop")
end
