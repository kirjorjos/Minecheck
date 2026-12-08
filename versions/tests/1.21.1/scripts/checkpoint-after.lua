-- Runs after checkpoint-fail.lua. The harness restored "arena" after that failure, so the added
-- diamond block must be gone and the captured time must be back.
minecheck.manifest{
  phases = {
    { name = "restored", expectedSeconds = 3 },
  },
}

local arena = minecheck.checkpoint.get("arena")
local o = _G.CHECKPOINT_ARENA.origin

minecheck.phase{
  name = "restored",
  expectedSeconds = 3,
  timeout = 30,
  body = function()
    local added = minecheck.client.getBlock({ x = o.x, y = o.y + 1, z = o.z })
    minecheck.expect(added ~= nil and added.id == "minecraft:air", "the added block was removed")
    minecheck.expect(arena:matches(), "the entry checkpoint was restored after the failed test")
    minecheck.observe("containment", "restored")
  end,
}
