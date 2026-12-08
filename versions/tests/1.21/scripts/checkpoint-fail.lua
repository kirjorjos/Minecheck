-- This test is meant to fail: it dirties the arena, then fails. The harness restores "arena" and
-- runs the next test; if it did not, checkpoint-after.lua sees the dirty state.
minecheck.manifest{
  phases = {
    { name = "dirty", expectedSeconds = 3 },
    { name = "fail", expectedSeconds = 1 },
  },
}

local o = _G.CHECKPOINT_ARENA.origin

minecheck.phase{
  name = "dirty",
  expectedSeconds = 3,
  timeout = 30,
  body = function()
    minecheck.client.runCommand("setblock " .. o.x .. " " .. (o.y + 1) .. " " .. o.z .. " minecraft:diamond_block")
    minecheck.client.runCommand("time set 18000")
    minecheck.expect(not minecheck.checkpoint.get("arena"):matches(), "the arena is dirty before the failure")
  end,
}

minecheck.phase{
  name = "fail",
  expectedSeconds = 1,
  timeout = 10,
  body = function()
    minecheck.fail("deliberate failure for containment")
  end,
}
