-- Checkpoint lifecycle: one setup builds an ideal arena and captures it; two tests run against the
-- same entry checkpoint. The first mutates the world and restores it by hand; the harness restores
-- the entry after it, so the second starts from the arena again even though the first changed it.
minecheck.plan{
  setup = {
    { name = "arena", script = "checkpoint-setup.lua" },
  },
  tests = {
    { name = "mutate", script = "checkpoint-mutate.lua", entry = "arena" },
    { name = "second", script = "checkpoint-second.lua", entry = "arena" },
  },
}

if not minecheck.setup("arena") then
  minecheck.fail("the checkpoint setup failed")
end
if not minecheck.test("mutate") then
  minecheck.fail("the mutate test failed")
end
if not minecheck.test("second") then
  minecheck.fail("the second test failed")
end

minecheck.client.leaveWorld(30)
minecheck.client.quit()
