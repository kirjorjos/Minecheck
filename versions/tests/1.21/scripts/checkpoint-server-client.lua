-- Client half of the dedicated-server checkpoint suite. The work is all server-side; this side
-- only has to be in the world while the server captures, mutates and restores the arena.
if minecheck.client.clickGui("Proceed to main menu", 0, 1) then
  minecheck.expect(minecheck.waitFor(minecheck.client.isOnTitleScreen, 30), "dismissed the mod-loading screen")
end

if not minecheck.expect(minecheck.client.joinServer("localhost:25565", 300), "joined the checkpoint server") then
  minecheck.fail("joinServer failed")
end

local done = minecheck.waitForPacket("checkpoint-done", 600)
minecheck.expect(done ~= false, "the server finished its checkpoint phases")
minecheck.expect(minecheck.client.leaveWorld(60), "left the checkpoint server")
minecheck.client.quit()
