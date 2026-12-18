-- The setup half of the checkpoint suite: a small arena with a block, a block entity, an entity,
-- and pinned world state, captured as "arena" for every test in this session.
minecheck.manifest{
  phases = {
    { name = "world", expectedSeconds = 20 },
    { name = "arena", expectedSeconds = 10 },
    { name = "capture", expectedSeconds = 8 },
  },
}

minecheck.phase{
  name = "world",
  expectedSeconds = 20,
  timeout = 180,
  body = function()
    if not minecheck.client.createWorld({ name = "minecheck_world", seed = 42, reuse = true }) then
      minecheck.fail("createWorld failed")
    end
    minecheck.expect(minecheck.waitFor(minecheck.client.worldGenSettled, 120), "worldgen settled")
    minecheck.expect(minecheck.client.setWorldTime(6000), "time pinned to noon")
    minecheck.expect(minecheck.client.setWeather("clear"), "weather pinned to clear")
    minecheck.client.runCommand("gamerule randomTickSpeed 3")
  end,
}

-- The arena sits beside the player's spawn column, low enough that its chunks are already loaded.
local p = minecheck.client.getPlayer()
local origin = { x = math.floor(p.pos.x) + 8, y = math.floor(p.pos.y), z = math.floor(p.pos.z) + 8 }
local region = {
  origin = origin,
  size = { x = 4, y = 3, z = 4 },
}
_G.CHECKPOINT_ARENA = { origin = origin, region = region }

local major = tonumber((minecheck.minecraftVersion():match("^(%d+)")) or "") or 0
local MINOR = major == 1 and (tonumber((minecheck.minecraftVersion():match("^%d+%.(%d+)")) or "") or 0) or 999
-- 1.13 turned `CustomName` into a JSON text component: before it the value is the name, from it the
-- value is a JSON string, so the quotes have to survive the command parser. Handing a 1.13+ summon
-- the bare form fails to parse and the pig never loads at all.
local PIG_NAME = MINOR >= 13 and [['"arena-pig"']] or '"arena-pig"'

minecheck.phase{
  name = "arena",
  expectedSeconds = 10,
  timeout = 120,
  body = function()
    local o = origin
    minecheck.client.runCommand(
      "fill " .. o.x .. " " .. o.y .. " " .. o.z .. " "
        .. (o.x + 3) .. " " .. (o.y + 2) .. " " .. (o.z + 3) .. " minecraft:air"
    )
    local function set(dx, dy, dz, block)
      minecheck.client.runCommand(
        "setblock " .. (o.x + dx) .. " " .. (o.y + dy) .. " " .. (o.z + dz) .. " " .. block
      )
    end
    for x = 0, 3 do
      for z = 0, 3 do
        set(x, 0, z, "minecraft:stone")
      end
    end
    set(1, 1, 1, "minecraft:chest")
    set(2, 1, 2, "minecraft:oak_sign")
    minecheck.client.runCommand(
      "summon minecraft:pig "
        .. (o.x + 1.5) .. " " .. (o.y + 1) .. " " .. (o.z + 2.5)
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
        local chest = minecheck.client.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
        return chest ~= nil and chest.id == "minecraft:chest"
      end, 10),
      "the arena chest reached the client"
    )
    minecheck.expect(
      minecheck.waitFor(function()
        return #minecheck.client.findNearbyEntities("minecraft:pig") > 0
      end, 10),
      "the arena pig reached the client"
    )
  end,
}

minecheck.phase{
  name = "capture",
  expectedSeconds = 8,
  timeout = 60,
  body = function()
    minecheck.structureBlock{
      pos = { x = origin.x - 1, y = origin.y, z = origin.z },
      size = { x = 4, y = 3, z = 4 },
      name = "minecheck:debug",
      mode = "SAVE",
      ignoreEntities = true,
      showBoundingBox = false,
    }
    minecheck.expect(
      minecheck.waitFor(function()
        local b = minecheck.client.getBlock({ x = origin.x - 1, y = origin.y, z = origin.z })
        return b ~= nil and b.id == "minecraft:structure_block"
      end, 10),
      "the structure block helper placed its block"
    )
    -- A fresh world drops the player a little above the surface and their fall can still be
    -- ticking when the structure block appears. Capturing now stores the falling position, and
    -- the capture never matches itself once the player lands; wait for the height to hold across
    -- a tick before capturing (as the screenshot suite does).
    local lastY
    minecheck.waitFor(function()
      local y = minecheck.client.getPlayer().pos.y
      local held = lastY ~= nil and y == lastY
      lastY = y
      return held
    end, 10)
    local arena = minecheck.checkpoint{
      name = "arena",
      region = region,
      entities = true,
      player = true,
      world = true,
    }
    minecheck.observe("checkpoint_digest", arena:digest())
    -- A capture reads the region, the player and the world one after another, so a piece that
    -- moved in between - a player landing, the clock ticking over a second of drift - says the
    -- world is still settling, not that the capture is wrong. Let it hold still for a moment.
    local settled = minecheck.waitFor(function()
      return arena:matches()
    end, 15)
    minecheck.expect(settled, "the freshly captured arena matches itself")
    if not settled then
      minecheck.fail("the arena did not match after the capture settled")
    end
  end,
}
