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
    local chest = minecheck.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
    minecheck.expect(chest ~= nil and chest.id == "minecraft:chest", "the chest is still in the arena")
    minecheck.expect(minecheck.getWorldTime() == 6000, "world time is still noon")
  end,
}
