-- Mutate every declared kind of state, prove matches() notices, and prove apply() repairs it.
minecheck.manifest{
  phases = {
    { name = "mutate", expectedSeconds = 8 },
    { name = "restore", expectedSeconds = 8 },
  },
}

local arena = minecheck.checkpoint.get("arena")
local o = _G.CHECKPOINT_ARENA.origin

minecheck.phase{
  name = "mutate",
  expectedSeconds = 8,
  timeout = 60,
  body = function()
    minecheck.expect(arena:matches(), "the test entered on the arena checkpoint")
    minecheck.client.runCommand("setblock " .. (o.x + 1) .. " " .. (o.y + 1) .. " " .. (o.z + 1) .. " minecraft:air")
    minecheck.client.runCommand("setblock " .. o.x .. " " .. (o.y + 1) .. " " .. o.z .. " minecraft:gold_block")
    minecheck.client.runCommand("kill @e[type=minecraft:pig]")
    minecheck.client.runCommand("time set 18000")
    minecheck.client.runCommand("weather rain")
    minecheck.client.runCommand("gamerule randomTickSpeed 99")
    minecheck.client.runCommand("tp @s " .. (o.x + 4.5) .. " " .. (o.y + 1) .. " " .. (o.z + 4.5))
    minecheck.expect(
      minecheck.waitFor(function()
        local chest = minecheck.client.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
        return chest ~= nil and chest.id == "minecraft:air"
      end, 10),
      "the chest was removed"
    )
    minecheck.expect(not arena:matches(), "matches() sees the mutation")
  end,
}

minecheck.phase{
  name = "restore",
  expectedSeconds = 8,
  timeout = 90,
  body = function()
    minecheck.expect(arena:apply(), "apply() restored the arena")
    -- apply() writes the world this client hosts and reads it back there, but the client's own
    -- copy of that world arrives a packet later: wait for it rather than reading in the same tick.
    minecheck.expect(
      minecheck.waitFor(function()
        local chest = minecheck.client.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
        return chest ~= nil and chest.id == "minecraft:chest"
      end, 30),
      "the chest came back"
    )
    minecheck.expect(
      minecheck.waitFor(function()
        local leftover = minecheck.client.getBlock({ x = o.x, y = o.y + 1, z = o.z })
        return leftover ~= nil and leftover.id == "minecraft:air"
      end, 30),
      "the added block was removed"
    )
    minecheck.expect(
      minecheck.waitFor(function()
        return #minecheck.client.findNearbyEntities("minecraft:pig") > 0
      end, 30),
      "the arena pig came back"
    )
    minecheck.expect(minecheck.client.getWorldTime() == 6000, "world time was restored")
    minecheck.expect(minecheck.client.getWeather() == "clear", "weather was restored")
    minecheck.expect(arena:matches(), "the arena matches after apply()")
  end,
}
