-- Handoff phase B (client): join the dedicated server that is running the world this client
-- generated in phase A. The marker block is the proof: it only exists in that save, so a server
-- that generated a world of its own would not have it.
--
-- The world is the flat one the generating client built: the marker sits well above its surface, and
-- the height is read from the joined world below rather than declared here.
local joined = minecheck.client.joinServer("localhost:25565", 300)
minecheck.expect(joined, "joined the server running the generated world")
if not joined then
  minecheck.fail("could not join the handoff server")
end

minecheck.expect(minecheck.waitFor(minecheck.client.worldGenSettled, 90), "joined worldgen settled")

-- A joined client only receives chunks around itself, and the marker's column is not at every
-- line's spawn: step sideways onto 0,0 at the height the player already stands at (a flat world has
-- the same ground there, so the move cannot drop them into it). A client cannot ask for a chunk —
-- `loadChunk` is server-only for exactly that reason — so the move is what makes the server send it,
-- and `waitForChunk` is the wait for it to arrive.
minecheck.client.runCommand("tp @s 0.5 ~ 0.5")
minecheck.expect(minecheck.server.waitForChunk(0, 0, 180), "the marker's chunk arrived from the server")
-- Read the ground beside the marker, not under it: the marker is itself a blocking block, so
-- once it exists, the marked column's heightmap answers with the marker instead of the ground. The
-- later phases would then place and look for their own marker 160 blocks too high — outside the
-- world on 1.16.5. The flat world's surface is the same at both columns.
-- A chunk can be "loaded" before its heightmap is primed: on the forge client the first read here
-- answers 0, and the same read two seconds later answers 4. Zero is not a surface in these worlds
-- (their layers start at 0 or -64), so a non-zero height is the heightmap answering.
local SURFACE_Y
local function surfaceKnown()
  local height = minecheck.client.groundHeight(1, 0)
  SURFACE_Y = height
  return height ~= nil and height ~= 0
end
if not minecheck.expect(minecheck.waitFor(surfaceKnown, 90), "the marker's surface is known") then
  minecheck.fail("the joined world never answered a height for the marker's column")
end
-- 1.4.7's world is 128 blocks tall, so a marker 160 above the surface would be outside it: this
-- line's marker goes as high as its height allows and still sits above the heightmap's read.
local MARKER_Y = SURFACE_Y + (minecheck.minecraftVersion():match("^1%.4%.") and 100 or 160)
minecheck.observe("surfaceY", SURFACE_Y)
minecheck.observe("markerY", MARKER_Y)
minecheck.observe("markerChunkLoaded", minecheck.client.isChunkLoaded(0, 0))

local marked = minecheck.waitFor(function()
  local b = minecheck.client.getBlock({ x = 0, y = MARKER_Y, z = 0 })
  return b ~= nil and b.id == "minecraft:gold_block"
end, 60)
minecheck.expect(marked, "the joined server serves the client's own world (marker present)")
local marker = minecheck.client.getBlock({ x = 0, y = MARKER_Y, z = 0 })
minecheck.observe("markerBlock", marker ~= nil and marker.id or "missing")

minecheck.client.leaveWorld(60)
minecheck.client.quit()
