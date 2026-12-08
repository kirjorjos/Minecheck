-- Forge frame-tap test, client half:
--  Observe Minecheck's OWN channel through the low-level play-connection tap (the Forge-only
--  observation path) and decode the raw frame without any help from Minecheck's own transport.
--
--  The decoder walks Forge's envelope first: SimpleChannel writes a VarInt message index, then the
--  message payload — which for us is a Minecheck frame { int32 discriminator; String name; ... }.

-- Forge dev clients stop on FML's "mod loading warnings" screen instead of the title screen. Dismiss
-- it before anything else: the button is `fml.button.continue.launch`. On a loader that never shows
-- that screen this matches nothing and does nothing.
if minecheck.client.clickGui("Proceed to main menu", 0, 1) then
  minecheck.expect(minecheck.waitFor(minecheck.client.isOnTitleScreen, 30), "dismissed the mod-loading screen")
end

-- A phase is already in the world; only the coordinator joins and leaves (see `_G.MINECHECK_PHASE`).
local phase = _G.MINECHECK_PHASE ~= nil
if not phase then
  local joined = minecheck.client.joinServer("localhost:25565", 300)
  if not minecheck.expect(joined, "joined the dedicated server") then
    minecheck.fail("joinServer failed")
  end
end

local observed = minecheck.watchPacketChannel("minecheck:main")
minecheck.expect(observed, "the frame tap observes minecheck:main")
if not observed then
  minecheck.fail("watchPacketChannel returned false on a Forge client")
end

-- Forge envelopes the frame behind a SimpleChannel VarInt message index; NeoForge's payload
-- registry does not. One script serves both taps: parse with the index first, then fall back to the
-- bare frame. A misaligned parse throws or yields an empty name, so the fallback only takes over
-- where the envelope really is absent.
local function readTicketedFrame(reader)
  reader.readVarInt() -- Forge SimpleChannel message index
  local discriminator = reader.readInt()
  local name = reader.readString()
  local argc = reader.readVarInt()
  local first = nil
  if argc >= 1 then
    -- Each value is length-framed: VarInt frameLength, then the tag byte, then the payload.
    reader.readVarInt()
    reader.readByte()
    first = reader.readZigZag() -- Minecheck i32 arguments are ZigZag VarInts
  end
  return { discriminator = discriminator, name = name, first = first }
end

local function readBareFrame(reader)
  local discriminator = reader.readInt()
  local name = reader.readString()
  local argc = reader.readVarInt()
  local first = nil
  if argc >= 1 then
    reader.readVarInt()
    reader.readByte()
    first = reader.readZigZag()
  end
  return { discriminator = discriminator, name = name, first = first }
end

minecheck.registerPacketDecoder("minecheck:main", function(bytes)
  -- Handshake/version payloads also travel on this channel; anything unparseable decodes to {} so
  -- the predicate simply skips it instead of failing the run.
  for _, parse in ipairs({ readTicketedFrame, readBareFrame }) do
    local ok, value = pcall(function()
      return parse(minecheck.reader(bytes))
    end)
    if ok and type(value.name) == "string" and #value.name > 0 then
      return value
    end
  end
  return {}
end)

-- In a merged session an earlier phase already watched this same channel (`minecheck:main`), so
-- this decoder replaced that one. A raw frame that arrives before the replacement is decoded by the
-- previous decoder and dropped — which is what made the tap look blind (#121). Say so first, and
-- wait until the server has registered its own decoder, before sending the frame to be tapped.
if _G.MINECHECK_PHASE then
  minecheck.expect(minecheck.sendPacket("tap-entering"), "told the server this client entered its tap phase")
  local go = minecheck.waitForPacket("tap-go", 300)
  minecheck.expect(go ~= false, "the server registered its tap decoder before any raw frame")
end

-- The argument is what proves the *server-side* tap decoded this frame on the wire (4321, not
-- the 1234 the server sends back).
minecheck.expect(minecheck.sendPacket("tap-ready", 4321), "asked the server for tap traffic")

local frame = minecheck.waitForPacket("minecheck:main", function(decoded)
  return decoded.name == "tapped"
end, 60)
minecheck.expect(frame ~= false, "the tap saw the server's raw frame")
if frame then
  minecheck.expect(frame.args[1].discriminator == 0, "raw frame carries the script discriminator")
  minecheck.expect(frame.args[1].first == 1234, "raw frame payload decodes to 1234")
end

minecheck.sendPacket("tap-done")

if not phase then
  local left = minecheck.client.leaveWorld(30)
  minecheck.expect(left, "left the server")
  minecheck.client.quit()
end
