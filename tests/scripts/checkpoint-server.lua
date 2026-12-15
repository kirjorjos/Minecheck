-- Dedicated-server half of the checkpoint suite: the server owns the world, so this is the only
-- path that exercises ServerPlatform's structure capture/load (a client checkpoint uses its
-- integrated server). The client half just joins and waits for the cue.
minecheck.manifest{
  phases = {
    { name = "join", expectedSeconds = 30 },
    { name = "arena", expectedSeconds = 10 },
    { name = "capture", expectedSeconds = 20 },
    { name = "restore", expectedSeconds = 20 },
  },
}

local player = "Dev"
if not minecheck.expect(minecheck.server.waitForPlayer(player, 180), "the client joined the checkpoint server") then
  minecheck.fail("player " .. player .. " never joined")
end
if not minecheck.expect(minecheck.waitFor(minecheck.server.worldGenSettled, 180), "worldgen settled") then
  minecheck.fail("worldgen did not settle")
end

local px, py, pz = nil, nil, nil
for _, e in pairs(minecheck.server.findEntities()) do
  if e.type == "minecraft:player" then
    px, py, pz = e.pos.x, e.pos.y, e.pos.z
    break
  end
end
if not minecheck.expect(px ~= nil, "the joined player is findable") then
  minecheck.fail("could not locate the joined player")
end

local origin = { x = math.floor(px) + 8, y = math.floor(py), z = math.floor(pz) + 8 }
local region = { origin = origin, size = { x = 4, y = 3, z = 4 } }

local major = tonumber((minecheck.minecraftVersion():match("^(%d+)")) or "") or 0
local MINOR = major == 1 and (tonumber((minecheck.minecraftVersion():match("^%d+%.(%d+)")) or "") or 0) or 999
-- 1.13 turned `CustomName` into a JSON text component: before it the value is the name, from it the
-- value is a JSON string, so the quotes have to survive the command parser. Handing a 1.13+ summon
-- the bare form fails to parse and the pig never loads at all.
local PIG_NAME = MINOR >= 13 and [['"arena-pig"']] or '"arena-pig"'

local function set(dx, dy, dz, block)
  minecheck.server.runCommand(
    "setblock " .. (origin.x + dx) .. " " .. (origin.y + dy) .. " " .. (origin.z + dz) .. " " .. block
  )
end

minecheck.phase{
  name = "arena",
  expectedSeconds = 10,
  timeout = 120,
  body = function()
    minecheck.server.runCommand(
      "fill " .. origin.x .. " " .. origin.y .. " " .. origin.z .. " "
        .. (origin.x + 3) .. " " .. (origin.y + 2) .. " " .. (origin.z + 3) .. " minecraft:air"
    )
    for x = 0, 3 do
      for z = 0, 3 do
        set(x, 0, z, "minecraft:stone")
      end
    end
    set(1, 1, 1, "minecraft:chest")
    set(2, 1, 2, "minecraft:oak_sign")
    minecheck.server.runCommand(
      "summon minecraft:pig " .. (origin.x + 1.5) .. " " .. (origin.y + 1) .. " " .. (origin.z + 2.5)
        .. " {NoAI:1b,NoGravity:1b,Silent:1b,CustomName:" .. PIG_NAME .. "}"
    )
    -- This line has no `NoGravity` (it arrives in 1.8), so the pig keeps settling onto the arena
    -- floor for a few ticks after `summon`, and its Pos/Motion/OnGround are part of the captured
    -- entity: read twice a tick apart, the same arena differs. Let it come to rest first.
    if MINOR < 8 then
      minecheck.wait(0.5)
    end
    minecheck.expect(
      minecheck.waitFor(function()
        return #minecheck.server.findEntities("minecraft:pig") > 0
      end, 10),
      "the arena pig is live on the server"
    )
    minecheck.expect(minecheck.server.setWorldTime(6000), "time pinned to noon")
    minecheck.expect(minecheck.server.setWeather("clear"), "weather pinned to clear")
  end,
}

local arena = nil
minecheck.phase{
  name = "capture",
  expectedSeconds = 20,
  timeout = 120,
  body = function()
    arena = minecheck.checkpoint{
      name = "server-arena",
      region = region,
      entities = true,
      world = true,
    }
    minecheck.observe("checkpoint_digest", arena:digest())
    minecheck.expect(arena:matches(), "the freshly captured server arena matches itself")
  end,
}

minecheck.phase{
  name = "restore",
  expectedSeconds = 20,
  timeout = 120,
  body = function()
    -- Break every block the player can see, remove the entity, and move the clock: each is a
    -- declared piece of the checkpoint, so a single apply has to repair all three.
    minecheck.server.runCommand(
      "fill " .. origin.x .. " " .. origin.y .. " " .. origin.z .. " "
        .. (origin.x + 3) .. " " .. (origin.y + 2) .. " " .. (origin.z + 3) .. " minecraft:air"
    )
    minecheck.server.runCommand("kill @e[type=minecraft:pig]")
    minecheck.server.runCommand("time set midnight")
    minecheck.expect(not arena:matches(), "the mutated server arena no longer matches")
    minecheck.expect(arena:apply(), "the server restored the arena")
    minecheck.expect(arena:matches(), "the restored server arena matches")
    minecheck.expect(
      minecheck.waitFor(function()
        return minecheck.server.runCommand(
          "execute if block " .. (origin.x + 1) .. " " .. (origin.y + 1) .. " " .. (origin.z + 1) .. " minecraft:chest"
        ).result == 1
      end, 10),
      "the restored chest is back"
    )
    minecheck.expect(
      minecheck.waitFor(function()
        return #minecheck.server.findEntities("minecraft:pig") > 0
      end, 10),
      "the restored pig is back"
    )
  end,
}

minecheck.expect(minecheck.sendPacket("checkpoint-done"), "told the client the checkpoint is done")
if not minecheck.expect(minecheck.server.waitForPlayerLeave(player), "the client left after the checkpoint") then
  minecheck.fail("the client did not leave")
end
minecheck.server.runCommand("stop")
