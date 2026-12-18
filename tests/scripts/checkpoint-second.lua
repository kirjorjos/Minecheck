-- The second test starts after the harness restored "arena" following the first test. It checks the
-- restored state without restoring again, so a missing entry restore is a visible failure here.
minecheck.manifest{
  phases = {
    { name = "entry", expectedSeconds = 3 },
  },
}

local arena = minecheck.checkpoint.get("arena")
local o = _G.CHECKPOINT_ARENA.origin

minecheck.phase{
  name = "entry",
  expectedSeconds = 3,
  timeout = 30,
  body = function()
    minecheck.expect(arena:name() == "arena", "checkpoint.get returns the named object")
    minecheck.expect(arena:matches(), "the harness restored the entry checkpoint after the first test")
    -- apply() writes the world this client hosts and reads it back there, but the client's own
    -- copy of that world arrives a packet later: wait for it rather than reading in the same tick.
    -- Both waits stay well inside the phase's budget - a wait as long as the ceiling turns a slow
    -- restore into "exceeded 30s" instead of the named failure below.
    minecheck.expect(
      minecheck.waitFor(function()
        local chest = minecheck.client.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
        return chest ~= nil and chest.id == "minecraft:chest"
      end, 10),
      "the chest is still in the arena"
    )
    -- The clock is part of the same copy: the restore puts back the instant the capture pinned and
    -- the client's own clock ticks on from there, so the restored hour is waited for, not read once.
    minecheck.expect(
      minecheck.waitFor(function()
        local t = minecheck.client.getWorldTime()
        return t >= 6000 and t < 6100
      end, 10),
      "world time is still noon"
    )
  end,
}
