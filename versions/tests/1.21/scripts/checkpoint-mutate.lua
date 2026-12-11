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
    -- A pig killed with loot on drops porkchops where it stood, and the player can pick them up
    -- before the restore - the arena captures the player too, so that pickup would differ from
    -- the capture. The drop is not what this asserts, so mob loot is off for the kill.
    minecheck.client.runCommand("gamerule doMobLoot false")
    minecheck.client.runCommand("kill @e[type=minecraft:pig]")
    minecheck.client.runCommand("gamerule doMobLoot true")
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
    -- The mutation has been asserted at 99; leaving it there mutates the arena again the tick
    -- after apply() puts it back, which made a self-match depend on how fast the runner ticked.
    minecheck.client.runCommand("gamerule randomTickSpeed 0")
  end,
}

minecheck.phase{
  name = "restore",
  expectedSeconds = 8,
  timeout = 90,
  body = function()
    minecheck.expect(arena:apply(), "apply() restored the arena")
    -- apply() writes the arena on the server thread, so the client receives the restored blocks a
    -- tick or two later. Read them through a wait: a fast run otherwise checks the arena it has not
    -- been sent yet, and reports the restore as having put nothing back.
    minecheck.expect(
      minecheck.waitFor(function()
        local chest = minecheck.client.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
        return chest ~= nil and chest.id == "minecraft:chest"
      end, 20),
      "the chest came back"
    )
    minecheck.expect(
      minecheck.waitFor(function()
        local leftover = minecheck.client.getBlock({ x = o.x, y = o.y + 1, z = o.z })
        return leftover ~= nil and leftover.id == "minecraft:air"
      end, 20),
      "the added block was removed"
    )
    minecheck.expect(
      #minecheck.client.findNearbyEntities("minecraft:pig") > 0,
      "the arena pig came back"
    )
    -- apply() puts back the instant the capture pinned and the client's own clock ticks on from
    -- there, so the read lands a tick or two late: assert the restored hour, not one tick of it.
    -- The mutation set 18000, and that is the value this must not see.
    local restoredTime = minecheck.client.getWorldTime()
    minecheck.expect(restoredTime >= 6000 and restoredTime < 6100, "world time was restored")
    minecheck.expect(minecheck.client.getWeather() == "clear", "weather was restored")
    minecheck.expect(
      minecheck.waitFor(function()
        return arena:matches()
      end, 20),
      "the arena matches after apply()"
    )
  end,
}
