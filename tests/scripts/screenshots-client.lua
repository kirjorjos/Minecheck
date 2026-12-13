-- Screenshot corpus: the captures that have committed baselines, plus one ad-hoc region capture.
--
-- Nothing here "waits N seconds and hopes": the script makes the picture static and then waits for
-- the frame itself to stop moving. The world is a superflat with the daylight and weather cycles
-- off, the time of day is pinned with a command (noon or midnight — the two times where the sky
-- light the lightmap derives is on a flat part of its curve), the camera is set, and a capture is
-- taken only once two consecutive frames report the same digest (see `settle`), so a slow machine
-- settles later instead of shooting a different picture. The chat lines are cleared by the capture
-- itself, which reads the first frame drawn after that (see `captureScreenshot` in docs/lua-api.md).

-- Forge dev clients stop on FML's "mod loading warnings" screen instead of the title screen.
-- On a loader that never shows that screen this matches nothing and does nothing.
if minecheck.client.clickGui("Proceed to main menu", 0, 1) then
  minecheck.expect(minecheck.waitFor(minecheck.client.isOnTitleScreen, 30), "dismissed the mod-loading screen")
end

local profile = minecheck.config()
-- The frame the profile pins, and the encode-time downscale the config asks for — the size a
-- full-frame capture must come back as.
local frameWidth = profile.screenshotWidth
local frameHeight = profile.screenshotHeight
local guiScale = profile.screenshotGuiScale
local scale = profile.screenshotScale

--- Captures `name` and checks the returned metadata against the profile.
local function shot(name, options)
  local capture = minecheck.client.captureScreenshot(name, options)
  minecheck.expect(capture.bytes > 0, name .. " wrote a non-empty PNG")
  minecheck.expect(capture.sha256 ~= "", name .. " reports a digest")
  minecheck.log(
    name
      .. " -> "
      .. capture.path
      .. " "
      .. capture.width
      .. "x"
      .. capture.height
      .. " "
      .. capture.bytes
      .. "B "
      .. capture.sha256
  )
  return capture
end

--- Runs a scene-setting command and fails the run when the server did not take it.
local function command(cmd)
  -- A command is a server tick's work, so it cannot land while the clock is held: hand the loop
  -- back before sending it. The settle that follows stops it again.
  minecheck.resumeTicks()
  local result = minecheck.client.runCommand(cmd)
  minecheck.log(cmd .. " -> success=" .. tostring(result.success))
  minecheck.expect(result.success == true, "ran /" .. cmd)
end

-- The picture eases for several hundred ticks after a world is created (its lighting is still
-- settling), and how many of those ticks a run gets through before a capture depends on how fast
-- the runner draws frames — so sampling the picture until two frames happen to agree settles at a
-- different count on every machine, and wrote ~30 ad-hoc PNGs into the capture directory each run.
-- Own the clock instead: stop the server this client runs and advance it by ticks the script
-- chooses. Step in chunks and stop once two consecutive samples leave the picture identical: the
-- sample points are tick counts rather than wall-clock moments, so where a settle stops is a
-- property of the scene and not of the machine, and a scene that has converged after two hundred
-- ticks does not pay for four hundred.
--
-- The chunk is the caller's to choose (a scene that eases in a few ticks can be sampled every few
-- ticks; one whose lighting creeps can step further between reads), because how far apart the
-- samples are is a property of the scene, not of this helper. The cap and the chunk are both
-- per-call, so `settle` never decides for a scene how many ticks to step.
local SETTLE_CHUNK = 100
local SETTLE_MAX_TICKS = 400

-- A scene that has stopped moving on the tick clock can still move on the client's own clock: a
-- recipe viewer bakes its index (EMI rebuilds whenever the client receives recipes) and its panel
-- grows a page at a time while the world stands still, which is how `crafting-open` came out as
-- `1/1` in one run and `Page 1 of 2` in the next (#140). So the digest has to hold across a
-- wall-clock gap too, not only across a tick step. The gap and the sample cap are both bounded: a
-- scene that never holds still fails the run instead of writing a picture that is still moving.
--
-- The budget is the client's easing, not the scene's: after the clock is stepped, the lightmap
-- walks toward its new target over the frames that follow, and 1.21 walks it slowly enough that a
-- software renderer needs several seconds of them. The first pair of identical samples ends the
-- wait, so a scene that converges at once pays for two.
--
-- The gap has to outlast that walk, or the samples agree while the picture is still one shade off
-- and the same scene comes out a level apart between runs: on 1.21.4 the lightmap was still moving
-- a second and a half after a 0.5s window called the scene settled, and only the samples past that
-- point agreed run against run. Two and a half seconds clears that walk on a software renderer
-- with room to spare, and the cap still bounds a scene that never stops moving.
local SETTLE_STABLE_GAP = 2.5
local SETTLE_STABLE_SAMPLES = 12

local function settle(label, opts)
  opts = opts or {}
  local chunk = opts.chunk or SETTLE_CHUNK
  local maxTicks = opts.max or SETTLE_MAX_TICKS
  if chunk < 1 then
    minecheck.fail("settle chunk must be at least one tick, got " .. tostring(chunk))
  end
  minecheck.pauseTicks()
  local ticks = 0
  local previous
  while ticks < maxTicks do
    local step = math.min(chunk, maxTicks - ticks)
    minecheck.stepTicks(step)
    ticks = ticks + step
    -- `captureFrame` reads the picture without encoding or writing it: a probe costs a readback and
    -- a hash, which is what makes asking after every chunk cheaper than always stepping the cap.
    local frame = minecheck.client.captureFrame()
    if previous ~= nil and frame.sha256 == previous then
      break
    end
    previous = frame.sha256
  end
  minecheck.log(label .. " settled after " .. ticks .. " ticks")
  -- The client ticks on while the server stands still: give it a few frames of the now-frozen world
  -- to apply the stepped state and finish its own lightmap pass before the caller captures.
  minecheck.wait(0.5)
  -- ...and then hold the same digest across a wall-clock gap, so what the caller captures is a
  -- frame the scene has stopped changing, not one that happens to sit between two chunks of a
  -- background build.
  local previousFrame
  for sample = 1, SETTLE_STABLE_SAMPLES do
    local frame = minecheck.client.captureFrame()
    if previousFrame ~= nil and frame.sha256 == previousFrame then
      minecheck.log(label .. " held still across " .. (sample - 1) * SETTLE_STABLE_GAP .. "s")
      return
    end
    previousFrame = frame.sha256
    minecheck.wait(SETTLE_STABLE_GAP)
  end
  minecheck.fail(
    label
      .. " was still changing after "
      .. SETTLE_STABLE_SAMPLES * SETTLE_STABLE_GAP
      .. "s — the scene never settled"
  )
end

local created = minecheck.client.createWorld({ name = "minecheck_world", seed = 0 })
if not minecheck.expect(created, "created the screenshot world") then
  minecheck.fail("createWorld failed")
end
minecheck.expect(minecheck.waitFor(minecheck.client.isInWorld, 60), "joined the world")
minecheck.expect(minecheck.waitFor(minecheck.client.worldGenSettled, 120), "world generation settled")

-- The camera is part of the picture, so it is pinned too: a fresh world spawns the player at a
-- random spot near the world spawn, and two runs standing a block apart see different terrain. The
-- teleport pins the position; the aim is set through the client (see `stand`), because a command's
-- yaw and pitch are the server's rotation and the client keeps its own look direction.
-- The surface height is the world's, not a constant: 1.18's flat preset tops out at -60, while
-- 1.16.5 has no negative Y at all — its flat surface is the top of the layer list, measured here from
-- the player the world spawned standing on it.
local lastY
minecheck.waitFor(function()
  -- A fresh world drops the player a little above the surface, and the fall's last fraction can
  -- still be on the clock when the generation wait ends: flooring 3.9 names the block inside the
  -- floor, so the pinned spot differed between two runs of the same scene. Wait for the height to
  -- hold across a tick before reading it.
  local y = minecheck.client.getPlayer().pos.y
  local held = lastY ~= nil and y == lastY
  lastY = y
  return held
end, 10)
local SURFACE_Y = math.floor(minecheck.client.getPlayer().pos.y)

local function atPinnedSpot()
  local player = minecheck.client.getPlayer()
  return player ~= nil and player.pos.x == 0.5 and player.pos.y == SURFACE_Y and player.pos.z == 0.5
end

local function stand()
  command("tp @s 0.5 " .. SURFACE_Y .. " 0.5")
  -- The command travels to the server and back, so the move lands a tick or two later.
  minecheck.expect(minecheck.waitFor(atPinnedSpot, 5), "the player stands on the pinned spot")
  -- Look straight down, through the client. `/tp`'s yaw and pitch are the *server's* rotation, and
  -- this client keeps its own look direction, so giving the command a pitch left the camera on the
  -- horizon with the sky in frame — including 1.8's star quads, whose diagonal corners are
  -- fill-rule ties that a multi-threaded rasteriser resolves either way, which flipped one sample
  -- of `world-night` between runs (#231). Ground under the camera carries the sky-light evidence
  -- the night capture exists for, and cannot rasterise two ways.
  local player = minecheck.client.getPlayer()
  minecheck.expect(minecheck.client.lookAt(player.pos.x, player.pos.y - 10, player.pos.z), "aimed the camera straight down")
  minecheck.log(
    string.format("player at %.3f %.3f %.3f in %s", player.pos.x, player.pos.y, player.pos.z, player.dimension)
  )
end

-- Spend the runner's CPU rather than its wall clock: with no tick cap the world runs at whatever
-- milliseconds-per-tick the machine manages, so the ticks between the scene steps stop being a
-- twenty-a-second floor. The captures themselves are still taken on a held clock.
minecheck.uncappedTicks()

local major = tonumber((minecheck.minecraftVersion():match("^(%d+)")) or "") or 0
local MINOR = major == 1 and (tonumber((minecheck.minecraftVersion():match("^%d+%.(%d+)")) or "") or 0) or 999

-- 1.4.7 opens on its tutorial card ("Press 'E' to open your inventory.") and queues it again on
-- every tick until the step is done, so it sits over every frame a scene captures. It is not an
-- options entry on that line (its GameSettings has no tutorial field at all) and it cannot be
-- cleared from the client object, so the step is completed here instead: the inventory is opened
-- and closed once, and the card that the step was waiting on is given its few seconds to fade
-- before the first capture.
if MINOR < 5 then
  minecheck.client.press("e")
  minecheck.expect(
    minecheck.waitFor(function()
      return minecheck.client.isScreenOpen(nil)
    end, 5),
    "the inventory opened"
  )
  minecheck.client.press("escape")
  minecheck.expect(
    minecheck.waitFor(function()
      return not minecheck.client.isScreenOpen(nil)
    end, 5),
    "the inventory closed"
  )
  minecheck.sleep(8)

  -- The clock is pinned twice over: each scene sets the time, and the day cycle is stopped so the
  -- server cannot carry it on between a scene's settle and its capture. With the cycle running, the
  -- night frame moved by a single star pixel between two captures of the same scene, which is a
  -- different digest for a picture nothing in the script had changed.
  command("gamerule doDaylightCycle false")
end

-- 1. The world at noon, looking down: ground, the pinned HUD and the held-block highlight in one
-- frame, with the sky's light at the flat top of its curve.
command("time set 6000")
stand()
settle("world")
local world = shot("world-settled")
minecheck.expect(world.width == frameWidth, "world-settled is " .. frameWidth .. " px wide")
minecheck.expect(world.height == frameHeight, "world-settled is " .. frameHeight .. " px tall")

-- 2. The same view at midnight. This is the capture that proves the clock is pinned: the sky light
-- the lightmap derives is at the bottom of its curve here, so a client left to advance its own
-- clock between server syncs would render a different picture.
command("time set 18000")
-- The command sets the *server's* time; the client learns it from the sync a tick or two later, and
-- the sky and lightmap ease to it, so settle on the digest rather than assuming a wait is enough.
settle("night")
local night = shot("world-night")
minecheck.expect(night.width == frameWidth, "world-night is " .. frameWidth .. " px wide")

-- 3. A container screen over the world: proves a GUI is captured, not just the terrain. A crafting
-- table rather than the player inventory, because in creative the inventory is
-- CreativeInventoryScreen and its tabs are item models: the compass and clock needles are
-- re-derived on every frame, which measured 24-56 pixels moving on *every* consecutive frame — a
-- picture no amount of settling makes reproducible. A block menu has no such element.
-- Relative to where the player stands, not to the origin: the spawn point is not the origin on
-- every line (1.8 spawned at x=508), and a table at (1, SURFACE_Y, 0) is then hundreds of blocks
-- from the camera, where no aim or click can reach it.
local here = minecheck.client.getPlayer()
local tableX = math.floor(here.pos.x) + 1
local tableY = math.floor(here.pos.y)
local tableZ = math.floor(here.pos.z)
command("setblock " .. tableX .. " " .. tableY .. " " .. tableZ .. " minecraft:crafting_table")
local tablePos = { x = tableX, y = tableY, z = tableZ }
minecheck.expect(
  minecheck.waitFor(function()
    return minecheck.client.getBlock(tablePos) ~= nil
  end, 10),
  "the crafting table reached the client"
)

-- Aim at the block's centre, not the position that names it: (1, -60, 0) is a corner of the cube, so
-- a ray to it grazes the edge and the click that opens the menu hits nothing. `openScreen` with a
-- position aims and clicks in one step, so the aim is confirmed here instead and the click follows
-- the crosshair.
local tableCentre = { x = tableX + 0.5, y = tableY + 0.5, z = tableZ + 0.5 }
minecheck.expect(minecheck.client.lookAt(tableCentre.x, tableCentre.y, tableCentre.z), "aimed at the table")
minecheck.expect(
  minecheck.waitFor(function()
    local hit = minecheck.client.getTargetBlock(minecheck.client.getPlayer())
    return hit ~= nil and hit.x == tableX and hit.y == tableY and hit.z == tableZ
  end, 10),
  "the crosshair is on the table"
)
local opened = minecheck.client.openScreen("crafting", nil, 10)
if minecheck.expect(opened, "opened the crafting table") then
  settle("crafting")
  local crafting = shot("crafting-open")
  minecheck.expect(crafting.width == frameWidth, "crafting-open is " .. frameWidth .. " px wide")
  minecheck.client.press("escape")
  -- The HUD capture below needs the world back, so wait for the screen to be gone rather than
  -- assuming the keypress was consumed by the next frame.
  minecheck.expect(
    minecheck.waitFor(function()
      return not minecheck.client.isScreenOpen(nil)
    end, 5),
    "the crafting screen closed"
  )
  -- The screen was opened looking at the table, so the camera comes back down to the ground before
  -- the HUD is captured: a horizon here would put the sky, and its sprites, back in the frame.
  local player = minecheck.client.getPlayer()
  minecheck.expect(
    minecheck.client.lookAt(player.pos.x, player.pos.y - 10, player.pos.z),
    "aimed the camera straight down"
  )
  settle("hud")
else
  minecheck.fail("openScreen(crafting) failed")
end

-- 4. An ad-hoc crop (a leading `_` keeps it out of the baselines): the bottom strip of the HUD in
-- GUI pixels, to prove the region path resolves through the pinned GUI scale.
local hud = shot("_hud-region", {
  region = { x = 0, y = 200, w = frameWidth / guiScale, h = 40, unit = "gui" },
})
minecheck.expect(hud.width == math.floor(frameWidth * scale + 0.5), "_hud-region is the cropped width, not the frame")
minecheck.expect(
  hud.height == math.floor(40 * guiScale * scale + 0.5),
  "_hud-region is the cropped height, not the frame"
)

-- Leave the clock running: a held server never finishes the shutdown this quit starts.
minecheck.resumeTicks()
minecheck.client.quit()
