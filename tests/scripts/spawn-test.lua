-- Dedicated-server script (spawn integration test):
--  Wait for the CI player to join, spawn an entity, block, item drop and structure
--  near world spawn, verify each, then stop the server.
local player = "Dev"
local joined = minecheck.server.waitForPlayer(player, 180)
if not joined then
  minecheck.fail("player " .. player .. " never joined the spawn-test server")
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

-- The fixture is at fixed coordinates and a server loads chunks around its players: the spawn
-- region usually covers 0,0, but a join that outpaces chunk loading answers "That position is not
-- loaded", and a line whose world spawns elsewhere (1.16.5 does) never loads these chunks at all.
-- Force-load the fixture's chunk through the platform rather than the `forceload` command (1.14+),
-- so the summons, the fill and the queries below do not depend on where the world spawned.
check(minecheck.server.loadChunk(0, 0), "the fixture's chunk is force-loaded")

-- The harness generates the dedicated server's world with the flat preset (`level-type=flat`,
-- layers from `tests/flat-world.json`): bedrock, two layers of dirt and grass on top, counted up
-- from the bottom of the world. The heightmap reports where that stack's surface is on this line —
-- -60 where the layers start at -64, four where 1.16.5 starts them at y=0 — so nothing below is
-- written against a height this script owns.
local SURFACE_Y = minecheck.server.groundHeight(0, 0)
check(SURFACE_Y ~= nil, "the fixture's surface is known")
-- High enough above that surface that no terrain, tree or structure can be at the fixture's
-- coordinates, and inside the world on every line. A line whose flat generator cannot read the
-- harness's preset gets a normally generated world instead, and its surface can be high enough that
-- 160 above it is past the build limit: every placement there is refused ("Cannot place block outside
-- of the world") and the wait below never sees its column. The clamp keeps the fixture inside the
-- band every line has, and the fixture clears its own volume below, so this is a choice of
-- neighbourhood rather than a load-bearing height.
local FIXTURE_Y = math.min(SURFACE_Y + 160, 100)

-- entity (spawned with NoAI so it stands still, keeping all tests deterministic)
local cow = minecheck.server.spawnEntity("minecraft:cow", { x = 0.5, y = FIXTURE_Y, z = 0.5 }, { NoAI = true })
check(cow.success, "spawnEntity cow succeeded")
check(cow.id ~= nil and cow.id > 0, "spawnEntity returned an entity id")
local cowFound = minecheck.waitFor(function()
  return minecheck.server.runCommand("execute if entity @e[type=minecraft:cow]").result > 0
end, 5)
check(cowFound, "cow exists on the server")
local cowNoAi = minecheck.server.runCommand("execute if entity @e[type=minecraft:cow,nbt={NoAI:1b}]")
check(cowNoAi.result > 0, "cow has NoAI flag applied")

-- The fixture owns its volume: clear it, so "the first placement goes into air" is a property of
-- this script rather than of whatever worldgen or an earlier phase left at these coordinates.
--
-- The clear is part of the wait rather than a single step before it: a `fill` is one command, and
-- one the server refuses (an unloaded chunk is the race the query below was added for) leaves
-- nothing behind, so polling the state alone spends the whole budget on something nothing will
-- create — that is the 1.11 run that failed here after 69/69 expects and passed on its rerun.
-- Re-clearing on every poll makes a clear that raced the chunk load self-heal, and the failure
-- below names what is actually at the fixture position.
local function clearsTheVolume()
  minecheck.server.loadChunk(0, 0)
  minecheck.server.runCommand(
    "fill 0 " .. (FIXTURE_Y - 1) .. " 0 12 " .. (FIXTURE_Y + 4) .. " 12 minecraft:air"
  )
  local air = minecheck.server.runCommand("execute if block 5 " .. FIXTURE_Y .. " 5 minecraft:air")
  return air.result == 1
end
if not minecheck.waitFor(clearsTheVolume, 120) then
  local here = minecheck.server.getBlock({ x = 5, y = FIXTURE_Y, z = 5 })
  minecheck.fail(
    "the spawn volume never became air and loaded: 5,"
      .. FIXTURE_Y
      .. ",5 is "
      .. (here and here.id or "not loaded")
      .. " after re-clearing it, chunk (0,0) loaded="
      .. tostring(minecheck.server.isChunkLoaded(0, 0))
  )
end

-- block (first placement into air succeeds; a second without replace must refuse)
local BX, BZ = 5, 5
local function blockAtIs(block)
  return minecheck.server.runCommand("execute if block " .. BX .. " " .. FIXTURE_Y .. " " .. BZ .. " " .. block).result == 1
end

local stone = minecheck.server.spawnBlock("minecraft:stone", { x = BX, y = FIXTURE_Y, z = BZ })
check(stone.success, "spawnBlock stone succeeded")
check(blockAtIs("minecraft:stone"), "stone block is at the fixture position")

local occupied = minecheck.server.spawnBlock("minecraft:dirt", { x = BX, y = FIXTURE_Y, z = BZ })
check(not occupied.success, "spawnBlock without replace refuses an occupied position")
check(blockAtIs("minecraft:stone"), "occupied block was not overwritten")

local replaced = minecheck.server.spawnBlock("minecraft:dirt", { x = BX, y = FIXTURE_Y, z = BZ }, {}, true)
check(replaced.success, "spawnBlock with replace=true overwrites")
check(blockAtIs("minecraft:dirt"), "block was replaced with dirt")

-- item drop
local diamond = minecheck.server.spawnItemDrop("minecraft:diamond", { x = 0.5, y = FIXTURE_Y + 2, z = 0.5 }, 3)
check(diamond.success, "spawnItemDrop diamond succeeded")
check(diamond.id ~= nil and diamond.id > 0, "spawnItemDrop returned an entity id")
local itemFound = minecheck.waitFor(function()
  return minecheck.server.runCommand('execute if entity @e[type=minecraft:item,nbt={Item:{id:"minecraft:diamond"}}]').result
    > 0
end, 5)
check(itemFound, "diamond item drop exists on the server")

-- structure: 1.7.10 ships no structure templates at all (its villages are generated in code), so
-- the only honest expectation there is that the call reports why instead of placing something else.
local major = tonumber((minecheck.minecraftVersion():match("^(%d+)")) or "") or 0
local minor = major == 1 and (tonumber((minecheck.minecraftVersion():match("^%d+%.(%d+)")) or "") or 0) or 999
local igloo = minecheck.server.spawnStructure("minecraft:igloo/top", { x = 10, y = FIXTURE_Y, z = 10 })
if minor >= 9 then
  check(igloo.success, "spawnStructure igloo/top succeeded")
else
  check(not igloo.success, "spawnStructure reports that this line has no structure templates")
  check(igloo.error ~= nil, "spawnStructure's refusal carries a reason")
end

-- A phase leaves the session running: the coordinator owns the player-leave wait and the stop (see
-- `_G.MINECHECK_PHASE` in docs/lua-api.md).
if not _G.MINECHECK_PHASE then
  minecheck.log("spawn test: all expects done, waiting for client to leave")
  -- How long the client's own script needs is not knowable here (it is another process), so the
  -- ceiling is config.defaultTimeout, which the harness stages for the whole run, not a guess.
  local left = minecheck.server.waitForPlayerLeave(player)
  check(left, "client left after spawn test")
  minecheck.server.runCommand("stop")
end
