-- Failure containment: the first test fails on purpose after dirtying the arena; the harness must
-- restore the entry checkpoint and still run the second test. The task expects the run to fail.
minecheck.plan{
  setup = {
    { name = "arena", script = "checkpoint-setup.lua" },
  },
  tests = {
    { name = "fails", script = "checkpoint-fail.lua", entry = "arena" },
    { name = "after", script = "checkpoint-after.lua", entry = "arena" },
  },
}

if not minecheck.setup("arena") then
  minecheck.fail("the checkpoint setup failed")
end
minecheck.test("fails")
if not minecheck.test("after") then
  minecheck.fail("the test after the failure did not run from a restored entry")
end

minecheck.client.leaveWorld(30)
minecheck.client.quit()
