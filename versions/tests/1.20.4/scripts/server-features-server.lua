-- Merged "server features" session, dedicated-server half.
--
-- Runs the server side of the suites in server-features-client.lua, in the same order. Each phase
-- script is unchanged apart from skipping its own `stop`/player-leave wait (`_G.MINECHECK_PHASE`),
-- which is what keeps one server alive for all of them instead of booting one per suite.
--
-- The phases are gated on each other: a phase may only start once the client has finished the
-- matching one. Without that the server runs its whole script in a few seconds while the client is
-- still booting and working through beacon — and query's setup (survival, the sword in the client's
-- hand) lands under the client's own reads. The client says when it is done over the packet channel,
-- whose history is replayed, so a message that arrives early is still seen.

local function phase(name)
  minecheck.log("phase: " .. name)
  minecheck.runScript(name)
end

-- 600 s: the client's beacon phase alone takes about a minute and a half on a loaded runner, and the
-- ceiling here is only about noticing a client that died, not a budget for it.
local function after(clientPhase)
  local done = minecheck.waitForPacket("client-done:" .. clientPhase, 600)
  minecheck.expect(done ~= false, "the client finished " .. clientPhase)
end

phase("beacon-test.lua")
after("beacon-client.lua")
phase("query-test.lua")
after("query-client.lua")
phase("packet-test.lua")
after("packet-client.lua")
if minecheck.isModLoaded("forge") or minecheck.isModLoaded("neoforge") then
  phase("packet-tap-server.lua")
  after("packet-tap-client.lua")
end
phase("spawn-test.lua")
-- Every spawn expect is done, so the client may leave now. It waits for this before `leaveWorld`:
-- the phase's own `waitForPlayer` is the first thing it does, and the client's spawn phase is a
-- no-op, so without the cue the client was already gone when this phase started and the run failed
-- with "player Dev never joined the spawn-test server" (#129).
minecheck.expect(minecheck.sendPacket("server-done:spawn-test.lua"), "told the client the spawn phase is done")

local left = minecheck.server.waitForPlayerLeave("Dev")
minecheck.expect(left, "client left after the merged session")
minecheck.server.runCommand("stop")
