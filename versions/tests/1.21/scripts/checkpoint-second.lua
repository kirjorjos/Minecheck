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
    -- The harness restores the entry checkpoint on the server thread just before this phase runs,
    -- so the client may still be receiving it. Both reads wait rather than trust the first tick: the
    -- stale arena is indistinguishable from a restore that did nothing.
    minecheck.expect(
      minecheck.waitFor(function()
        return arena:matches()
      end, 20),
      "the harness restored the entry checkpoint after the first test"
    )
    minecheck.expect(
      minecheck.waitFor(function()
        local chest = minecheck.client.getBlock({ x = o.x + 1, y = o.y + 1, z = o.z + 1 })
        return chest ~= nil and chest.id == "minecraft:chest"
      end, 20),
      "the chest is still in the arena"
    )
    -- Same tolerance as the first test: the client's clock has ticked on since the restore.
    local noonTime = minecheck.client.getWorldTime()
    minecheck.expect(noonTime >= 6000 and noonTime < 6100, "world time is still noon")
  end,
}
