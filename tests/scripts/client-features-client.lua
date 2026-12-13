-- Merged "client features" session.
--
-- The two client-only suites each booted a client to run a minute of assertions in a superflat world
-- they created themselves. They compose without a server and without a disconnect: `input-test.lua`
-- creates the creative world, and `live-test.lua` attaches to the world that is already open (its
-- `createWorld` is skipped in phase mode) and serves the live driver from it.
--
-- `input-test.lua` runs first on purpose: it needs creative mode and an empty hotbar, which is
-- exactly the state a freshly created world leaves behind.

local function phase(name)
  minecheck.log("phase: " .. name)
  minecheck.runScript(name)
end

phase("input-test.lua")
phase("live-test.lua")
-- Last: it attaches and detaches the camera against the world the first phase created, and leaves
-- the player exactly where it found it. The camera attach/detach API is gone from 1.15 on, so this
-- phase is only part of the session on the lines that still have it.
local major = tonumber((minecheck.minecraftVersion():match("^(%d+)")) or "") or 0
local minor = major == 1 and (tonumber((minecheck.minecraftVersion():match("^%d+%.(%d+)")) or "") or 0) or 999
if minor < 15 then
  phase("camera-test.lua")
end

minecheck.client.leaveWorld(30)
minecheck.client.quit()
