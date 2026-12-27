---
title: Lua API Reference
---

# Minecheck — Lua API Reference

All script actions live on the global `minecheck` table. Functions that need to wait (joining a world, waiting for a player) **suspend the Lua coroutine** each engine tick until the condition is met or the timeout expires — the script never blocks the game's tick loop.

> **Table of contents** — jump to any section:
>
> [Conventions](#conventions) ·
> [config.json](#configjson) ·
> [World entry / exit](#world-entry--exit) ·
> [Server actions](#server-actions) ·
> [Assertions & result reporting](#assertions-and-result-reporting) ·
> [Tests & checkpoints](#tests-and-checkpoints) ·
> [Utilities](#utilities) ·
> [Input (client)](#input-client) ·
> [World / entity queries (client)](#world--entity-queries-client) ·
> [Screenshots (client)](#screenshots-client) ·
> [Packets (both sides)](#packets-both-sides) ·
> [Run result JSON](#run-result-json) ·
> [Coordinators](#coordinators) ·
> [Platform notes](#platform-notes)

---

## Conventions

| Term | Meaning |
|------|---------|
| *timeout* | Seconds (number). If omitted, defaults to `config.defaultTimeout`. All timeouts are **tick-driven** — checked once per game tick, not wall-clock. A world-entry wait reads it as a **ceiling**: a load that is still advancing runs until then, while one that has stopped advancing gives up after a minute without movement. |
| *boolean* | Lua truthy/falsy. Action returns `true` on success, `false` on timeout or refusal. |
| `nil` | Absent / not-applicable return (Lua's `nil`). |

Actions are split into two worlds, and the table a call is reached through says which:

- **Client** (`minecheck.client.*`) — requires a running `MinecraftClient` instance (headless or
  visible). Calling one on a dedicated server raises a Lua error immediately.
- **Server** (`minecheck.server.*`) — requires a running `MinecraftServer`, or a client that hosts the
  world it is playing. Calling one on a visiting client raises a Lua error immediately.

Both tables always exist, so `minecheck.client` is never nil to test against a boolean. A call that
means the same thing on either side — the world's clock and weather, a command, a block query — is
reachable through **both** namespaces and answers for the world the process owns: the client's hosted
world on a client, the dedicated server's own on a server. Name the side a suite is written for, so a
coordinator cannot read well on a client and only fail when it runs on a server.

---

## 64-bit integers

Lua numbers are doubles, so a 64-bit value past 2^53 cannot survive one. Rather than round it silently, every 64-bit integer this API hands a script arrives as an **int64** value that keeps the exact digits and only becomes a number when you use it as one:

- `reader.readLong()`, an `i64` packet argument, and any NBT **long tag** (in `getSlot(...).nbt`, `getBlock(...).nbt`, entity NBT, and plugin return values).

`minecheck.int64(v)` builds one, which is how a script sends a 64-bit value that a literal could not hold. Only 64-bit integers need this: `i32`, `f32` and `f64` are all exactly representable as Lua numbers, so they stay plain numbers.

Exact, always:

```lua
local v = minecheck.int64("72623859790382856")
tostring(v)              -- "72623859790382856"
v:toString()             -- same
v .. ""                 -- same
string.format('%s', v)   -- same
v == 72623859790382856   -- true only against another int64 of the same value;
                         -- a Lua literal has already rounded
v > 72623859790382848    -- true, compared exactly
72623859790382848 < v    -- true, and in this order too
v:eq(v)                  -- true
```

Converted to a number, losing the low bits past 2^53 — this is deliberate, it is what "use it as a number" means:

```lua
v + 1                    -- a plain number (a double)
1 + v, v * 2, v % 3      -- likewise, in both operand orders
-v                       -- a plain number
v:toNumber()             -- the double itself
math.floor(v / 2)        -- the standard library sees a number
```

Two things it cannot do, both consequences of Lua rather than of Minecheck:

- **`type(v)` is `"table"`**, because Lua 5.2 has no integer type and only tables can carry the metatable that makes the arithmetic above work. What matters is that anything *asking for a number* gets one: `math.*`, `string.format('%s','%x','%o','%u')` and every action parameter that takes a number accept it.
- **`72623859790382856 == v` is `false`** when the left operand is a plain number: Lua only tries `__eq` when *both* operands are tables. Write the int64 on the left (`v == 72623859790382856` — and remember that literal has rounded), compare against another int64, or use `v:eq(x)`.

Where a value cannot be used as a number without being wrong, it says so instead of guessing:

- `string.format('%d', v)` raises for a value past 2^31, because this LuaJ build reads `%d` through a 32-bit check. Use `tostring(v)` or `%x`.
- `minecheck.int64("not a number")`, a fractional number, and a decimal string outside 64 signed bits all raise `int64: not a 64-bit integer`.

---

## config.json

Each run reads `config/minecheck/config.json` from the game's run directory. All fields are optional:

```json
{
  "coordinator": "coordinator.lua",
  "script": "my-script.lua",
  "failMode": "exit",
  "defaultTimeout": 300
}
```

| Field | Type | Default | Description |
|-------|------|---------|-------------|
| `coordinator` | string \| null | `null` | Multi-phase entry script (wins over `script` when set). A coordinator composes phases from other staged scripts with [`runScript`](#minecheckrunscriptname--boolean). |
| `script` | string | `""` | Single-phase entry script (used when `coordinator` is absent). |
| `failMode` | string | `"exit"` | `"exit"`: quit/stop on script failure. `"continue"`: log and keep going. |
| `defaultTimeout` | int | `30` | Default timeout in seconds for all wait actions (joins, waits, sleeps). A world-entry wait is a ceiling: it ends early only when the load has stopped advancing. |
| `screenshotWidth` | int | `854` | Fixed logical render and captured frame width in pixels, 320–7680. The physical window may be any size; the preview scales to fit it. |
| `screenshotHeight` | int | `480` | Fixed logical render and captured frame height in pixels, 240–4320. |
| `screenshotGuiScale` | int | `2` | GUI scale the HUD is laid out at, 1–4. Pinned rather than auto, so HUD geometry does not depend on the window. |
| `screenshotScale` | number | `1.0` | Encode-time downscale for smaller artifacts, `0.25`–`1.0`. Part of a baseline's identity. |
| `screenshotChatVisible` | boolean | `false` | Whether chat may appear in a capture. See [the capture profile](#the-capture-profile-why-a-shot-is-reproducible). |
| `viewWindow` | boolean | `false` | Show the game's own window in view-only mode — the run's one window, never a second. Human keyboard and mouse input is ignored and the cursor is never captured; scripted input and captures are unchanged.   Never required: on Linux a machine with no display logs why and runs hidden; macOS and Windows have no pre-creation display check. On the legacy LWJGL 2 nodes (Minecraft 1.4.7–1.12.2) a created window cannot be hidden, so when this is off the window stays mapped and the fallback is logged. |
| `ownTickClock` | boolean | `false` | Let the script hold, step and hand back the tick loop of the server this process runs (`pauseTicks` / `stepTicks` / `resumeTicks`). Off by default: owning the clock stops the world between captures, and a run that never asked for it should keep twenty ticks a second. |
| `muteAudio` | boolean | `true` | Never open an audio device: no ALC context, source set or mixer thread is created. Set `false` to give the run sound back. |

The mod also accepts a JVM system property `-Dminecheck.script=<name>` to override the entry script at launch time. It wins over whatever the file names — `script` or `coordinator` — and it works on a config that names neither, so a one-off run needs no edit to `config.json`. The name is resolved against the same `minecheck/scripts` directory; a name with no matching file starts nothing.

A missing field, and an explicit JSON `null`, both mean "use the default". A file that is not a JSON object, or whose fields have the wrong type (e.g. `"defaultTimeout": "sixty"`), is an error that names the file and the field and **leaves the file alone** — it is not silently replaced by the defaults, because the defaults run no script at all and the resulting "wrote no run-result.json" hides the real cause. Delete the file to regenerate the template.

A `defaultTimeout` the field cannot hold is reported the same way rather than being altered: it must be a **whole number that fits in a 32-bit int**, so `0.5`, `3.9`, `2147483648` and `9223372036854775807` are all errors naming the field and quoting the value. `0` and a negative number *are* accepted — both are representable, and both mean every wait expires at once (a `timeout` argument at the call site still overrides it).

Three fields are about the client the run drives rather than about a script:

- **`muteAudio`** keeps the sound engine from ever opening an audio device. The hook runs inside the
  device open itself and refuses the handle, which is the path a machine with no sound card takes:
  `SoundSystem` already catches it, and vanilla's existing no-audio state is what the rest of the
  engine sees. Nothing after the device open happens — no ALC context, no source sets, no mixer
  thread — because a scripted run has nobody to listen. It defaults to **on**; set it to `false` for
  an audible client, which also brings the mixing work back. A config that cannot be read leaves
  audio off, since nothing in a run checks sound and silence is the cheaper mistake. Vanilla
  reports the refused device once at startup as `Error starting SoundSystem. Turning off sounds &
  music`; that line is this setting doing its job, not a fault, and Minecheck logs the same decision
  as `muteAudio is on — no audio device will be opened` just above it.
- **`viewWindow`** shows the game's own window in view-only mode. The client renders at the fixed
  screenshot profile size and scales that frame into whatever physical window exists, letterboxed
  when the aspect ratios differ; the physical window can be resized by the user or a tiling
  compositor without changing the render resolution or captures. Human keyboard, text and mouse
  input are ignored and the cursor is never captured or hidden, while Minecheck's scripted input
  still works. Closing the window hides it and lets the run finish. When `progressBar` is on the
  progress overlay is painted over the scaled preview only, never in captured pixels. The default
  is **off** (the window is created hidden). `MINECHECK_VISIBLE=true|false` or
  `-Pminecheck.visible=true|false` overrides `viewWindow` for one launch, including an explicit
  `false`. On Linux a machine with no display logs why and runs hidden; macOS and Windows have no
  pre-creation display check, so window creation reports a missing display itself. Forge 1.14.4 has
  no pre-creation window hook, so its window is hidden in mod construction before the first frame
  rather than created hidden. Old configs with `hideGameWindow` still load; that field is ignored.
  On the legacy LWJGL 2 nodes (Minecraft 1.4.7–1.12.2, Fabric and Forge) LWJGL 2 cannot create a
  hidden window or hide a mapped one, so the documented fallback is a mapped window: the logical
  render target, aspect-fit preview, progress overlay, input suppression and captures work the
  same, the fallback is logged once, and a close request cannot hide the window — it is ignored so
  the run keeps going. Forge 1.4.7–1.12.2 has no Mixin, so its window hooks use Forge's tick and
  render events plus reflection.

---

## World entry / exit

### `minecheck.client.joinLocalWorld(name[, timeout]) → boolean`

Joins an existing singleplayer world by its folder name (under the client's saves directory). Polls until the client is in world **and ready to interact** — the vanilla "downloading terrain" screen has cleared (clicks/keys dispatched before that are swallowed by the screen).

| Parameter | Type | Description |
|-----------|------|-------------|
| `name` | string | World folder name, e.g. `"minecheck_world"`. |
| `timeout` | number | Ceiling in seconds (default: `config.defaultTimeout`). The wait ends sooner only if the load stops advancing — a slow machine keeps waiting. |

**Returns:** `true` once in world and ready to interact. `false` on timeout.

A world whose settings are not lifecycle-stable — the normal case for a world saved with mod datapacks, which Forge/Fabric enable by default — makes the loader stop on a *"this world has experimental settings"* confirmation before it starts the integrated server. A script cannot click it, so the join answers it with **Proceed** itself. The join request is the confirmation.

---

### `minecheck.client.createWorld(options[, timeout]) → boolean`

Creates a new **client-side** local world and joins it. Deterministic superflat by default (no structures, no mob spawning, no daylight/weather cycle, no insomnia, seed `0`) — the full normal world-gen options are exposed for flexibility:

```lua
minecheck.client.createWorld({
    name = "minecheck_world",   -- folder name (default)
    seed = 0,                   -- number | string; string.hashCode() if not parseable
    gamemode = "creative",      -- "survival" | "creative" | "adventure" | "spectator"
    difficulty = "normal",      -- "peaceful" | "easy" | "normal" | "hard"
    structures = false,         -- true | false
    mobSpawning = false,        -- true | false
    allowCheats = true,         -- true | false
    daylightCycle = false,      -- true | false (deterministic default)
    weatherCycle = false,       -- true | false (deterministic default)
    insomnia = false,           -- true | false (deterministic default)
    datapacks = {},             -- datapack ids to enable (1.16.4+)
    disabledDatapacks = {},     -- datapack ids to disable (1.16.4+)
    features = {},              -- feature flag ids to enable (1.19.3+)
    reuse = false,              -- true | false: join the existing world of that name
})
```

`datapacks` and `disabledDatapacks` select data packs in the world's creation configuration,
so a pack that is optional and disabled by default — for example a mod's bundled templates — can
load on the first join instead of needing a `/datapack enable` and rejoin. `features` enables
feature flags from the world-creation configuration. Both default to empty, leaving the vanilla
configuration unchanged; on versions older than the stated minimum a non-empty list raises an
error rather than being ignored.

With `reuse = true`, a world of that name that is already on disk is joined instead of created over
— the "pay world creation once" half of a suite that keeps its world between runs. The lifecycle
task's `keepWorld` property stops the harness deleting `saves/<world>` before the run; a suite that
wants a clean world calls [`minecheck.client.deleteWorld`](#minecheckdeleteworldname--boolean) itself.

| Parameter | Type | Description |
|-----------|------|-------------|
| `options` | table | World options (all fields optional; see table above). |
| `timeout` | number | Ceiling in seconds (default: `config.defaultTimeout`). The wait ends sooner only if the load stops advancing — a slow machine keeps waiting. |

**Returns:** `true` once in world and ready to interact (same loading-screen semantics as `joinLocalWorld`). `false` on timeout.

> **Server note:** There is no server-side `createWorld`. 
> The dedicated server generates its world using the normal server jar + installed world-gen mods.
> Determinism comes from a pinned `level-seed` in `server.properties`; the loader also forces the
> same deterministic gamerules (mob spawning, daylight/weather cycle, insomnia off) at server start.

---

### `minecheck.client.worldExists(name) → boolean`

Client only: whether a world of that name is on disk (its folder has a `level.dat`). A suite uses it
to decide between creating a world and joining the one an earlier run left behind.

### `minecheck.client.deleteWorld(name) → boolean`

Client only, and only with no world open: deleting the save a running integrated server has open is
a torn tree, so the call raises `leave the world first` rather than corrupting it. `false` when
there was no such world.

```lua
minecheck.client.disconnect()
minecheck.client.deleteWorld("suite")
minecheck.client.createWorld({ name = "suite" }) -- a clean world, once
```

---

### `minecheck.client.joinServer(address[, timeout]) → boolean`

Joins a dedicated server over real TCP networking. Waits for the address to actually **accept a connection** before each attempt (Forge's dedicated server does not listen at all until it logs `Done`), then retries the Minecraft-level connect — throttled to 20 s — if the attempt fails. Nothing is attempted while a connection, a login or a world is live, so a retry can never abort a join that is already succeeding.

| Parameter | Type | Description |
|-----------|------|-------------|
| `address` | string | `"host:port"`, e.g. `"localhost:25565"`. |
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` once connected, in-world, and ready to interact (loading screen cleared). `false` on timeout.

---

### `minecheck.client.leaveWorld([timeout]) → boolean`

Leaves the current world or server and returns to the **title screen**. Waits until `isInWorld()` is false and `isOnTitleScreen()` is true (vanilla's own no-arg disconnect/clear-level lands on a "Saving world" progress screen, so Minecheck passes an explicit `TitleScreen`).

| Parameter | Type | Description |
|-----------|------|-------------|
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` once at the title screen. `false` on timeout.

---

### `minecheck.client.disconnect([timeout]) → boolean`

**Phase terminator** for coordinators. Identical semantics to `leaveWorld` — leaves the current world/server and waits until the title screen is shown. The name signals a mid-session phase boundary (no clean state is required between phases).

| Parameter | Type | Description |
|-----------|------|-------------|
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` once at the title screen. `false` on timeout.

---

### `minecheck.client.quit() → nil`

Shuts down the client process. Use only as the **final** action in a script — between coordinator phases, use [`disconnect`](#minecheckdisconnected-timeout--boolean) instead.

**Returns:** `nil`.

---

## Server actions

### `minecheck.client.startServer(options) → boolean`

Starts the run's **dedicated server from the client script**, so the integrated phases run first and
the server only boots once they passed. The build stages a launch descriptor and a server template;
the action stages the server's script (and a world, when asked) into the server's run directory and
launches it as a child process.

```lua
assert(minecheck.client.startServer({ script = "suite-server.lua", timeout = 120 }))
```

| Option | Type | Description |
|--------|------|-------------|
| `script` | string | The script the server runs, a file name in the client's own scripts directory. |
| `setupDir` | string | Optional world tree to boot instead of generating one (e.g. the integrated world from `side = "both"`). |
| `world` | string | Optional level folder name (default: the run's `worldName`). |
| `timeout` | number \| false | Seconds to wait for `Done` (default `120`); `false` returns as soon as the process is up. |

**Returns:** `true` when the server reported `Done` (or was started, with `timeout = false`).

> A child JVM is killed by a shutdown hook if the client exits without stopping it, so a failed run
> cannot leave a server on the port behind it.

> **Wiring.** This shape is the client-only one with a server staged behind it: set the lifecycle
> task's `serverLaunchFile` (and `serverRunDir`) so the build hands the client the descriptor, the
> template, the port and the world, and leave `serverScript` unset. A set `serverScript` is what
> makes the task launch a dedicated server of its own, in parallel with the client, and then this
> call has no server left to start.

### `minecheck.client.serverStatus() → string`

One of `"stopped"`, `"starting"`, `"ready"` (its log says `Done`) or `"failed"` (it exited first).

### `minecheck.client.waitForServer([timeout]) → boolean`

Waits, a tick at a time, for the server to become `ready`. `false` when it failed, exited or the
budget ran out (default: `config.defaultTimeout`).

### `minecheck.client.stopServer([timeout]) → boolean`

Writes `stop` to the server's console and waits for it to exit, yielding a tick at a time so the
client keeps rendering while the server saves. `false` when the budget ran out and the process had
to be killed.

```lua
assert(minecheck.client.leaveWorld())
assert(minecheck.client.startServer({ script = "suite-server.lua" }))
assert(minecheck.client.joinServer("localhost:25565"))
-- ... assertions against a real server ...
assert(minecheck.client.leaveWorld())
assert(minecheck.client.stopServer(120))
```

### `minecheck.client.runCommand(cmd)` / `minecheck.server.runCommand(cmd) → table`

Executes a command (no leading `/` needed). On the **dedicated server** it runs as a console command; on the **client** it is sent as the local player's command (game-changing commands need cheats enabled in a local world, or op on a dedicated server).

| Parameter | Type | Description |
|-----------|------|-------------|
| `cmd` | string | The command, e.g. `"stop"`, `"tp @p 0 64 0"`, `"fill ~ ~ ~1 ~8 ~ ~8 minecraft:iron_block"`. |

**Returns:**

```lua
{ success = true, result = <int>, error = nil, output = { ... }, lines = { ... } }
```

- `success` — `false` when the command fails to parse or dispatch; the error message is in
  `error`. On a remote client (one joined to somebody else's server) the server's verdict cannot
  be observed, so the send-only path still reports `true`.
- `result` — number of targets affected (vanilla convention; `0` for commands
  like `stop` that don't target anyone). On a **remote client** the result count is
  unavailable, so `result` is always `0` — verify effects (e.g. a screen opening, a block being placeable) instead.
- `output` / `lines` — the command's captured feedback lines on a dedicated server or an
  integrated client; empty on a remote client.

> **Op note:** the client half of the beacon test relies on `op`: the server
> script runs `op <player>` before the client's own commands so the relative
> `/fill` pyramid build is permitted on the dedicated server.

---

### `minecheck.server.waitForPlayer(name[, timeout]) → boolean`

Blocks until a player with the given name is **online**.

| Parameter | Type | Description |
|-----------|------|-------------|
| `name` | string | Exact player name (case-sensitive). |
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` when the player joins. `false` on timeout.

---

### `minecheck.server.waitForPlayerLeave(name[, timeout]) → boolean`

Blocks until the named player is **no longer online**.

> **Important:** If the player isn't online at call time, this returns `true` *immediately*. 
> In a "wait for join then leave" script, always call [`waitForPlayer`](#minecheckwaitforplayername-timeout--boolean) **first**.

| Parameter | Type | Description |
|-----------|------|-------------|
| `name` | string | Exact player name (case-sensitive). |
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` once they leave (or were never online). `false` on timeout.

### `minecheck.server.spawnEntity(id, pos[, nbt]) → table`

**Server-only.** Spawns an entity by registry id at the given position. The entity is initialized through the vanilla command-spawn path, so mobs are fully initialized before insertion and passenger-bearing entities are supported.

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | string | Entity registry id, e.g. `"minecraft:cow"`. |
| `pos` | table | Position `{ x = number, y = number, z = number }`. |
| `nbt` | table | Optional entity NBT. Nested compounds and lists are supported. A long tag must be an [int64](#64-bit-integers) (`minecheck.int64("...")`), since a Lua number would round it before it reached the writer. |

Entity NBT flags work directly — for example, spawn a cow that stands still with `{ NoAI = true }`:

```lua
minecheck.server.spawnEntity("minecraft:cow", { x = 0.5, y = 100, z = 0.5 }, { NoAI = true })
```

**Returns:**

```lua
{ success = true, id = <entity network id>, error = nil }
```

Unknown ids, invalid NBT, and insertion failures return `{ success = false, id = nil, error = "..." }`.

### `minecheck.server.spawnBlock(id, pos[, nbt][, replace]) → table`

**Server-only.** Places a block by registry id at the given integer block position. By default, an occupied position is left unchanged; pass `replace = true` to overwrite it. If the block creates a block entity, the optional NBT table is applied to it.

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | string | Block registry id, e.g. `"minecraft:stone"`. |
| `pos` | table | Block position `{ x = number, y = number, z = number }`; coordinates are converted to integers. |
| `nbt` | table | Optional block-entity NBT. |
| `replace` | boolean | Whether to overwrite a non-air block (default `false`). |

**Returns:** `{ success = boolean, error = string | nil }`. An occupied position with `replace = false` is a normal unsuccessful result, not a Lua exception.

### `minecheck.server.spawnItemDrop(id, pos[, count][, nbt]) → table`

**Server-only.** Spawns an item entity at the given position.

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | string | Item registry id, e.g. `"minecraft:diamond"`. |
| `pos` | table | Position `{ x = number, y = number, z = number }`. |
| `count` | integer | Stack count (default `1`). |
| `nbt` | table | Optional item-stack NBT. |

**Returns:** `{ success = true, id = <entity network id>, error = nil }`, or a failure table with `success = false` and an error message.

### `minecheck.server.spawnStructure(id, pos) → table`

**Server-only.** Places a loaded structure template at the given integer block position. For example, `"minecraft:igloo/top"` refers to the vanilla igloo-top template. Entities in the template are ignored; use `spawnEntity` when entity placement needs to be controlled explicitly.

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | string | Structure template id, e.g. `"minecraft:igloo/top"`. |
| `pos` | table | Block position `{ x = number, y = number, z = number }`; coordinates are converted to integers. |

**Returns:** `{ success = true, error = nil }` when the template is found and placed, or `{ success = false, error = "..." }` otherwise.

All four spawn actions are server-only; calling one from a client script raises `"server-only function called on client"`.

### `minecheck.server.findEntities([type][, tag]) → table`

**Server-only.** Lists live entities in the overworld, optionally filtered by entity type and/or scoreboard tag. Useful to confirm a spawned entity is present and where it ended up (e.g. verify a `NoAI` cow has not moved).

| Parameter | Type | Description |
|-----------|------|-------------|
| `type` | string | Entity type registry id filter, e.g. `"minecraft:cow"` (default: any type). |
| `tag` | string | Scoreboard tag filter (default: any tag). |

With no arguments it returns **all** entities in the overworld; with both filters it returns entities matching the type **and** carrying the tag. An unknown type yields an empty table rather than an error.

**Returns:** a (possibly empty) table of entity entries:

```lua
{
  {
    id = 42,
    type = "minecraft:cow",
    pos = { x = 1.5, y = 64, z = -2 },
    tags = { "herd" },
  },
}
```

- `id` — entity network id (matches the `id` returned by [`spawnEntity`](#minecheckspawnentity-id-pos-nbt--table)).
- `type` — entity registry id.
- `pos` — feet position.
- `tags` — the entity's scoreboard tags (possibly empty).

> **Client-side counterpart:** to find an entity from a *client* script — the ones the local player can actually see and reach, which is what you need before aiming at or clicking one — use [`findNearbyEntities`](#world--entity-queries-client) below. It has no tag filter, for the reason given there.

---

## GUI / inventory (client)

### `minecheck.client.openScreen(id[, pos][, timeout]) → boolean`

Opens a container/handled screen and waits until it is open. `id` selects the screen: `"inventory"` opens the player inventory (via the inventory key); any other id right-clicks a container block — `pos` (`{ x = number, y = number, z = number }`) is looked at first (when omitted, the current aim is used).

The click waits for that look to land: the rotation is applied on the client thread, so a click sent before the crosshair carries the block would hit air and the game drops the attempt silently. A `pos` that cannot be aimed at still clicks after a few seconds, so a wrong position fails on the timeout instead of waiting out an aim that never arrives.

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | string | Screen id: `"inventory"`, `"beacon"`, `"chest"`, `"crafting"`, `"furnace"`, `"sign"`. |
| `pos` | table | Block position to look at + right-click (required for block screens). |
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` once [`isScreenOpen`](#minecheckisscreenopenid--boolean) reports the screen, `false` on timeout.

> `"inventory"` is opened with a synthetic tap of the inventory key rather than a container interaction, so it works whether or not anything is nearby. It also works in creative mode: the game opens the creative inventory there, and `isScreenOpen("inventory")` matches it (both inventory screens are siblings in 1.18.2, not subclasses of one another).

```lua
minecheck.client.openScreen("beacon", { x = 10.5, y = 65.5, z = 8.5 }, 10)
```

### `minecheck.client.isScreenOpen([id]) → boolean`

Non-blocking check of whether a screen is currently open. With no id (or `nil`), true when **any** container screen is open; a known id only matches that screen.

| Id | Matches |
|----|---------|
| `nil` / `""` | any container/handled screen (not the chat screen) |
| `"inventory"` | the player inventory — the survival inventory screen **or** the creative inventory screen, which are sibling classes in 1.18.2 (see the note on [`openScreen`](#minecheckopenscreenid-pos-timeout--boolean)) |
| `"chat"` | the chat screen (open while typing a message/command) |
| `"beacon"` / `"chest"` / `"crafting"` / `"furnace"` | that container screen |
| `"sign"` | the sign editor — a placed sign, opened through the client |

The sign editor is a plain screen, not a container: `slotCount`/`getSlot` do not apply to it. `openScreen("sign", pos)` asks the client for vanilla's own editor for the sign at `pos` instead of synthesizing a right-click, because the block-use path does not reach the editor on every version (1.16.5 never opens it); closing it with `Done` still saves through the server, so the block entity's text proves the round trip.

The `"chat"` id is useful with [`typeText`](#minechecktypetexttext-target--boolean): wait for it to close after pressing Enter to submit the typed text.

### `minecheck.client.slotCount([id]) → int`

Slot count of the open screen's container (`0` when no matching screen is open). This is the **full vanilla container** — it includes the player's inventory slots, so indices line up exactly with [`getSlot`](#minecheckgetslotindex-id--table): the player inventory has 46 slots (hotbar at 36–44), a single chest 45, and the beacon menu 37 (payment slot at 0, then 27 main + 9 hotbar).

### `minecheck.client.getSlot(index[, id]) → table`

Reads one slot of the open screen's container.

| Parameter | Type | Description |
|-----------|------|-------------|
| `index` | int | Container slot index (0-based, vanilla order). |
| `id` | string | Optional screen id the open screen must match. |

**Returns:**

```lua
{ empty = true,  id = nil,            count = 0,  nbt = nil }
{ empty = false, id = "minecraft:emerald", count = 64, nbt = { minecheck_test_sword = 1 } }
```

- `id` — item registry id; `nbt` mirrors the stack's `minecraft:custom_data` component (nested tables / lists supported). 1.21 items have components rather than one NBT compound; the custom data is the part a stack can carry as free-form NBT.

### `minecheck.client.clickGui(x, y[, button]) → boolean`

Clicks the currently open screen at scaled GUI coordinates (`0..scaledWidth` / `0..scaledHeight`), dispatching `mouseClicked` directly to the screen (the same call the mouse handler makes) — deterministic, independent of cursor/focus state.

| Parameter | Type | Description |
|-----------|------|-------------|
| `x`, `y` | number | Scaled GUI coordinates (pixels in the current GUI scale). |
| `button` | int | 0 = left (default), 1 = right, 2 = middle. |

**Returns:** `true` when a screen was open and the click was routed to it (regardless of whether the screen consumed it), `false` when no screen is open.

### `minecheck.client.clickGui(elementId[, button[, index]]) → boolean`

Clicks a specific **GUI element** by name instead of a point. The id is matched against every clickable widget on the open screen, in order:

1. its **label** — the displayed text, lower-cased and trimmed (`"Cancel"`, `"Done"`, …). This is the portable id: the label is the same on every loader and mapping.
2. its **class simple name** — lower-cased (e.g. `buttonwidget`). Only a fallback, because it *is* mapping-dependent (`ButtonWidget` on Fabric/Quilt, `Button` on Forge), so a script that uses it is loader-specific.

The click is dispatched to that widget from its own centre, *not* through the screen's hit-testing — the caller named the element, so an overlapping overlay must not swallow the click. Use the coordinate form when you want real hit-testing.

| Parameter | Type | Description |
|-----------|------|-------------|
| `elementId` | string | The element's label (or class simple name), matched case-insensitively. |
| `button` | int | 0 = left (default), 1 = right, 2 = middle. |
| `index` | int | Which match to click when several share an id, 1-based (default `1`). |

**Returns:** `true` when the element matched and the click was dispatched, `false` when no screen is open or nothing matches.

```lua
minecheck.client.openScreen("beacon", { x = px, y = py, z = pz })
minecheck.client.clickGui("Cancel")             -- the cancel button, by label
minecheck.waitFor(function() return not minecheck.client.isScreenOpen() end, 5)
```

### `minecheck.client.moveItem(fromSlot, toSlot[, count][, screen]) → boolean`

Moves `count` items (or the whole stack when `count` is omitted) from `fromSlot` to `toSlot` of the open screen's container with vanilla container clicks: a left-click picks the stack up, then — for a partial move — right-clicks drop **one item at a time** into the destination, and the leftover cursor stack is put back into the source slot. The cursor is always left empty (a leftover cursor stack would otherwise be dropped when the screen closes).

| Parameter | Type | Description |
|-----------|------|-------------|
| `fromSlot`, `toSlot` | int | Container slot indices (vanilla order). |
| `count` | int | How many items to move. Omitted/`nil` or `>=` the stack size moves the whole stack; `0` moves nothing. |
| `screen` | string | Optional screen id the open screen must match. |

**Returns:** `true` when the items landed in the destination, `false` when no matching screen is open, `count` is `0`, the source slot is empty, or the destination could not take them all (leftovers stay in the source slot). Raises a Lua error when no matching screen is open.

```lua
-- put the emerald (hotbar slot 0 = container slot 36) into the beacon's payment slot
minecheck.client.moveItem(36, 0, nil, "inventory")

-- move exactly 3 of a stack, leaving the rest in the source slot
minecheck.client.moveItem(38, 10, 3, "inventory")
```

Every click waits for the server round-trip to land (the previous click's effect is visible in the container) before the next one, so no click is rejected on a stale container revision. Verify the result with [`getSlot`](#minecheckgetslotindex-id--table) + `waitFor` — the server round-trip is async.

Raises a Lua error when no matching screen is open (or the index is out of range).

#### Moving a recipe ingredient (recipe-viewer ghost slots)

`fromSlot` may be a **ghost-slot reference** instead of an index, which names an ingredient the recipe viewer shows — the viewer's slots count as part of the GUI:

```lua
{ recipe = "minecraft:stick", slot = 0 }              -- ghost slot 0 of that recipe
{ recipe = "minecraft:stick", slot = 0, viewer = "jei" } -- a named viewer (default: the priority one)
```

`slot` is the same 0-based `index` [`getRecipeSlots`](#minecheckgetrecipeslotsrecipeid-viewerid--table) reports.

A ghost slot is a **wanted item**, not a place to take from: viewer slots are display-only, so the move still happens out of the open container — the first real slot holding one of the ingredient's item ids becomes the source (a tag-backed slot lists all its members, so any of them matches).

```lua
-- put one of the stick recipe's first ingredient into container slot 10
minecheck.client.moveItem({ recipe = "minecraft:stick", slot = 0 }, 10, 1, "inventory")
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `recipe` | string | Recipe registry id the viewer knows (e.g. `"minecraft:stick"`). Required. |
| `slot` | int | The recipe's 0-based ghost-slot index. Required. |
| `viewer` | string | Which viewer to ask (e.g. `"jei"`); default is the priority viewer. |

The count/screen arguments and the return contract are unchanged; a ghost reference additionally returns `false` when no viewer is available, the recipe/slot is unknown to it, the slot resolved to no items (a tag the viewer could not expand), or the container holds none of the ingredient — each miss is logged with its reason.

A ghost reference as the **destination** raises a Lua error (`viewer slots are display-only`): nothing can be put into a slot the viewer merely draws. To fill a container *from* a recipe, use [`fillFromRecipe`](#minecheckfillfromreciperecipeid-maxitems-viewerid--boolean) — that is the viewer's own transfer action.

### `minecheck.client.typeText(text[, target]) → boolean`

Types `text` into a text input, character by character through the vanilla input path (the same `charTyped` call a real keyboard makes) — deterministic, independent of cursor/focus state. The text is only **typed**, never submitted: send it with a key action, e.g. [`press("enter")`](#minecheckpresskey-hold-until--table) for chat.

| Parameter | Type | Description |
|-----------|------|-------------|
| `text` | string | Characters to type. |
| `target` | string | `nil`/`"field"` = the open screen's focused text field (its first text field when none is focused); `"chat"` = the chat screen, opened first when needed; `"command"` = the chat screen with a guaranteed leading `/` (an already-open chat gets the prefix prepended), so the text submits as a command. |

**Returns:** `true` when the characters were dispatched to a text field, `false` when there is nothing to type into (no screen open, or no text field on it).

For `"chat"`/`"command"` the chat screen is opened when it is not already up, and the action **waits for it** (a few ticks) before typing — so a following `press("enter")` submits the text instead of racing the screen. The open and the typing both run on the client thread; a script that asked for a chat screen and kept typing without waiting would be mutating client state from the wrong thread.

```lua
-- type a command through the chat screen and submit it
minecheck.client.typeText("give @s minecraft:diamond 2", "command")
minecheck.client.press("enter")
minecheck.waitFor(function() return not minecheck.client.isScreenOpen("chat") end, 5)

-- type into the open screen's focused field (its first text field when none is focused); applies to any screen with a text input (anvil rename field, sign/book editor, ...)
minecheck.client.typeText("Renamed By Script")
```

All seven GUI actions are client-only; calling one from a server script raises `"client-only function called on dedicated server"`. They also all mutate the client on the client thread: script code runs inside a Lua coroutine, which after its first wait/sleep is no longer on the render thread, so **every** action that mutates client state — screens, keyboard/mouse input, the interaction manager, the network, world entry — dispatches its work there, and the ones that need the outcome suspend the script until it has run (at most one tick each).

---

## Client resources (client)

### `minecheck.client.reloadResources([timeout]) → boolean`

Asks the client to reload its resources — the reload a player triggers with **F3+T** — and waits until it has finished. Everything registered as a resource-reload listener rebuilds during the reload (EMI, for example, re-bakes its recipe index).

| Parameter | Type | Description |
|-----------|------|-------------|
| `timeout` | number | Max seconds to wait for the reload to settle (default: `config.defaultTimeout`). |

**Returns:** `true` once the reload has finished, `false` on timeout.

The reload runs on the client thread and is asynchronous; the action polls the client until the reload is done, so the next line of the script sees the reloaded state. A dedicated-server client is the usual reason to want one: its recipes are sync'd *after* the client owns the world, so a mod that indexed at world-join may have started too early.

Note that a reload is **not** a universal fix for an empty index: JEI does not rebuild on a resource reload at all (it rebuilds when the server *syncs* recipes), and in a dev client it comes up empty regardless — see the note under [`getRecipeSlots`](#minecheckgetrecipeslotsrecipeid-viewerid--table).

```lua
minecheck.client.reloadResources(30)
```

Client-only; calling it from a server script raises `"client-only function called on dedicated server"`.

---

## Screenshots (client)

### `minecheck.client.captureScreenshot(name[, options][, timeout]) → table`

Writes the frame the client is showing to a PNG and returns what was written. The capture is taken on the client's **next rendered frame** — the action yields once per tick while it waits, so the game keeps ticking — and the PNG is encoded and written off the render thread.

```lua
local shot = minecheck.client.captureScreenshot("world-settled")
minecheck.log(shot.path .. " " .. shot.width .. "x" .. shot.height)

-- Top-left 200×60 GUI pixels (a HUD corner), cropped out of the frame:
local hud = minecheck.client.captureScreenshot("hud", {
  region = { x = 0, y = 0, w = 200, h = 60, unit = "gui" },
})
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `name` | string | Capture name, and the file name: `"world-settled"` writes `screenshots/world-settled.png`. A trailing `.png` is stripped rather than doubled. May not be empty or contain `/`, `\`, `..` or control characters. A leading `_` marks an **ad-hoc** capture (written, uploaded, never baselined). |
| `options` | table | Optional; unknown keys raise, so a typo cannot silently capture the whole frame. |
| `options.region` | table | Optional crop: `{ x, y, w, h, unit? }`. All four numbers are required and `w`/`h` must be positive. `unit` is `"framebuffer"` (default, real pixels) or `"gui"` (GUI pixels, multiplied by the pinned GUI scale). The region is clamped to the frame; a region with no overlap raises. |
| `timeout` | number | Max seconds to wait for the frame to be written (default: `config.defaultTimeout`). |

**Returns:**

```lua
{ path   = "/…/client/screenshots/world-settled.png",  -- absolute
  width  = 854,                                        -- of the written PNG
  height = 480,
  bytes  = 412933,
  sha256 = "9f2c…" }                                   -- of the written PNG
```

The digest is returned because a capture is judged by its pixels: when a baseline comparison fails, the same `sha256` in the log and in `run-result.json` is what makes the failure diagnosable without downloading images.

### `minecheck.client.captureFrame([options][, timeout]) → table`

Reads the frame the client is showing into memory and returns it **without writing a PNG**. The crop, the downscale and the chat clear are `captureScreenshot`'s; what it skips is the encode, the file and the frame report — which is what a loop that only wants to know whether the picture moved should pay.

```lua
local first = minecheck.client.captureFrame()
local second = minecheck.client.captureFrame()
if first.sha256 == second.sha256 then
  minecheck.log("the picture did not move")
end
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `options` | table | Optional. `region` (`{ x, y, w, h, unit? }`) crops exactly as `captureScreenshot`'s does. `pixels` (boolean, default `false`) also returns the pixel buffer as a Lua string — four bytes per pixel, the platform's own packing, opaque to a script. |
| `timeout` | number | Max seconds to wait for the frame (default: `config.defaultTimeout`). |

**Returns:** `{ width, height, bytes, sha256, guiScale[, pixels] }`. `sha256` is over the **pixels**, not over a PNG, so it is deliberately not comparable with a written capture's digest — it answers "did the picture move?", not "is this the baseline?".

### `minecheck.client.saveScreenshot(name, frame[, timeout]) → table`

Encodes and writes a frame that `captureFrame` returned, and reports it the way `captureScreenshot` does — `{ path, width, height, bytes, sha256 }`, with the **written PNG's** digest, which is the one a baseline compares. The frame must carry its pixels (`captureFrame({ pixels = true })`), because those pixels are the picture that gets encoded. The name rules and the per-run uniqueness rule are `captureScreenshot`'s.

```lua
local frame = minecheck.client.captureFrame({ pixels = true })
minecheck.client.saveScreenshot("world-settled", frame)
```

### `minecheck.sha256(value) → string`

Lower-case hex SHA-256 of a string, binary included, computed by the JVM. Hashing in Lua would be far slower — a megabyte of pixels costs hundreds of milliseconds in pure Lua and a couple in Java — so a script that wants a digest of its own asks here.

```lua
minecheck.log(minecheck.sha256("abc"))  -- ba7816bf8f01cfea414140de5dae2223…
```

#### The capture profile (why a shot is reproducible)

Minecheck pins the settings that decide what a frame looks like, so the same script on the same machine produces the **same picture** every run. The Gradle plugin writes them into the run's `options.txt`, and `config.json` can override the four starred ones for the run:

| Setting | Pinned value | `config.json` field |
|---------|--------------|---------------------|
| Window size | `854 × 480` | `screenshotWidth` / `screenshotHeight` |
| GUI scale | `2` (never auto) | `screenshotGuiScale` |
| Encode downscale | `1.0` (full size) | `screenshotScale` |
| Chat in captures | cleared one frame before the read | `screenshotChatVisible` |
| Graphics mode / AO / entity shadows / biome blend | fancy / on / on / `0` | — |
| FOV, FOV effects, screen effects, view bobbing | `70`, `0`, `0`, off | — |
| Particles / clouds | minimal / off | — |
| VSync / FPS cap | off / `120` | — |
| Gamma / fullscreen | `0.5` / windowed | — |
| Language, subtitles, F3 overlay, tutorial toasts | `en_us`, off, off, off | — |
| Render / simulation distance | `10` | — |

Two frame-to-frame game state values are pinned on every client tick alongside the day-time clock: the lightmap's random block-light flicker is zeroed, the camera eye height is snapped to the standing eye height (so crouch/eye-height smoothing cannot land between two runs), the vignette darkness is derived directly from the current position's lightmap brightness, and the client's game time is synced from the integrated server's overworld. The chat-clear pass also zeroes the action-bar timer and the held-item tooltip timer, so transient HUD messages cannot leak into a frame.

Chat is the one HUD element a script can make nondeterministic (a line of text whose arrival depends on timing, command feedback from the scene setup among them), so a capture without chat **empties the chat lines and reads the first frame drawn after that**. It does that by emptying the HUD rather than by switching chat off in the options: the server refuses every client command while chat visibility is hidden (`chat.disabled.options`), and a suite that cannot run commands cannot set up a scene. `screenshotChatVisible: true` leaves the lines in — the resulting captures are then only as stable as the chat.

Two things are deliberately **not** part of the profile: time of day and weather. They belong to the world the script creates (`createWorld` already pins the seed and disables the daylight/weather cycle), because a profile that changed the world at capture time would make a baseline depend on capture order.

The **sky is the one thing a script should keep out of a baseline**, and Minecheck does not fully remove it for you: the client's clock is re-synced to the server's every tick, but the client also draws each frame at a *partial* tick, and that fraction moves the sun angle, the sky gradient and the lightmap that modulates every lit surface by a step. Two frames of an
identical scene therefore differ by a level on a few percent of their pixels — a couple of block edges can move further. That is why the shipped suite looks straight down (ground fills the frame) for its world capture, pins the time of day with `/time set` (noon and midnight, where the sky-light curve is flat), and why the baselines are compared byte for byte. The title screen is avoided for the same reason: its background panorama rotates with every rendered frame.

A capture also pins nothing about the **player's look** for you. The view is part of the picture, so a deterministic scene sets it explicitly — a fresh world spawns the player at a random spot near the world spawn, and two runs standing a block apart see different terrain:

```lua
minecheck.client.runCommand("tp @s 0.5 -60 0.5 0 90")  -- position and rotation (yaw 0, pitch 90 = down)
```

What the profile does **not** do is wait for the scene to settle. The action captures the frame that is there; a script that wants a stable picture must already be there —

```lua
minecheck.client.createWorld({ name = "minecheck_world", seed = 0 })
minecheck.waitFor(minecheck.client.worldGenSettled, 120)
minecheck.client.runCommand("time set 6000")
minecheck.client.runCommand("tp @s 0.5 -60 0.5 0 90")
-- then capture once two consecutive frames report the same digest
local previous
while true do
  local frame = minecheck.client.captureFrame()
  if previous ~= nil and frame.sha256 == previous then break end
  previous = frame.sha256
end
minecheck.client.captureScreenshot("world-settled")
```

#### Errors

Every failure is a Lua error naming the action:

| Situation | Message |
|-----------|---------|
| A dedicated server calls it | `client-only function called on dedicated server` |
| No framebuffer | `captureScreenshot: no client framebuffer — is the client in a world?` |
| Duplicate name in one run | `captureScreenshot: "world-settled" was already captured in this run` |
| Bad name | `captureScreenshot: invalid capture name "a/b"` |
| Bad region | `captureScreenshot: region needs numeric x, y, w, h` / `… has no overlap with the 854x480 frame` |
| Unknown option or region field | `captureScreenshot: unknown option "hideHud"` |
| Readback/encode failure | `captureScreenshot: framebuffer read failed: <cause>` |
| Timeout (never yielded a frame) | `captureScreenshot: timed out after 30s waiting for the frame` |

Two names can never be used twice in a run: a second capture would either overwrite a baseline's proof or hide which call produced the file.

#### Where captures go, and the baselines that check them

Captures land in the run directory: `src/<loader>/mod/run/client/screenshots/<name>.png`. The suite's committed baselines live beside the node — `tests/baselines/<loader>/<name>.png` for the 1.21.4 node, `versions/tests/<mc>/baselines/<loader>/<name>.png` for any other — and are compared by the node's `test-<node>-shots` Gradle task after `run-<node>-shots` produced them. Local runs compare against the node's `local-baselines/<loader>/` (git-ignored) instead, because a picture rendered by a different GPU than CI's says nothing about the code:

The comparison is **exact bytes**: a capture passes only when every pixel is identical to its baseline. That is possible because the client pins its render delta to 1 (`ClientPlatform#pinRenderTickDelta`), the scenes are static by construction and the profile is fixed — the fraction of a tick used to be the one input left over, and it moved the lighting of the whole frame by a level. A changed pixel, a missing HUD element or a different GUI all fail; there is no allowance to hide behind.

```bash
./gradlew testFabricShots                                  # capture + compare (local baseline tree)
./gradlew testFabricShots -Pminecheck.screenshots.update=true   # re-baseline into the active tree
./gradlew testFabricShots -Pminecheck.baselines=ci         # compare against the committed tree
```

A missing baseline is written and **fails** the task (review it, then commit it). A baseline whose capture no longer runs is a warning, not a failure. The captures, the run's `run-result.json` and the baseline trees are uploaded as the `screenshots` artifact on every CI run, so a red build comes with the picture that broke it.

---

## Packets (both sides)

The client and the dedicated server are separate processes with a real connection, so they coordinate over **Minecheck packets** on the `minecheck:main` channel — no files, no extra ports. Because the schema is public and stable, Minecheck doubles as a packet-testing harness for other mods that route payloads through its channel.

These actions work on both sides, which is what lets one script body express a client↔server exchange.

| Lua value | wire type |
|-----------|-----------|
| `nil` | `nil` |
| `true` / `false` | `bool` |
| integer number (fits 32 bits) | `i32` |
| integer number (fits 53 bits) | `i64` |
| fractional number | `f64` |
| string | `string` |
| `minecheck.bytes(s)` | `bytes` |
| [int64](#64-bit-integers) | `i64` when the value is outside the `i32` range, else `i32` |
| table with string keys | `map` (recursive values) |
| table with keys `1..n` | `list` (recursive elements) |

A plain integer number larger than 2^53 cannot be expressed in Lua at all, and is sent as `f64`
rather than as a rounded integer; use `minecheck.int64` when the low bits matter. The value is exact in both directions: an incoming `i64` arrives as an int64 and a small one arrives as a plain number.

> **The received Lua type follows the magnitude, not the sender's type.** An integer is sent with the smallest tag that holds it, so `minecheck.int64("5")` travels as `i32` and the peer's script sees the number `5` — while `minecheck.int64("72623859790382856")` travels as `i64` and the peer sees an int64. Nothing is rounded either way, but do not branch on `type(v)`: compare with `==`/`tostring` instead.

Incoming bytes arrive as a plain Lua string — Lua strings *are* byte sequences, so a payload can be indexed, sliced and compared directly. A value whose tag this Minecheck build does not know is skipped (and logged) rather than failing the packet, so a newer peer cannot break an older reader.

Tables travel recursively as maps or lists: a table whose keys are all strings becomes a `map`, a
table whose keys are exactly `1..n` becomes a `list`, and either arrives on the other side as the
equivalent Lua table at any nesting depth. This is the same shape `getBlockData(...).nbt` uses for
NBT compounds (maps) and NBT lists/arrays (lists of numbers), so a script can send that structured
data straight across the channel without flattening it. Nested `minecheck.int64` and
`minecheck.bytes` values keep their exact types; `nil` fields are simply absent; an empty table
travels as an empty map and comes back as `{}`. A table mixing string and integer keys or with gaps
in its array indices raises a Lua error, as do functions, threads and userdata at any depth.

> **Handlers must not yield.** `onPacket` handlers and channel decoders run on the game thread between script steps. Calling `sleep`/`waitFor`/any waiting action inside one would park the game thread; do that work in the main script body instead. An error inside a handler fails the run with a clear message.

### `minecheck.sendPacket(name, ...) → boolean`

Sends a packet: client → server, or server → every connected player. Returns `false` when the channel is unavailable (loader has no networking, not connected yet, no players online).

```lua
minecheck.sendPacket("hello", "ping", 42, true, 2.5, minecheck.bytes("\1\2\3"))
```

### `minecheck.sendPacketTo(playerName, name, ...) → boolean`

Server: sends a packet to one online player. Returns `false` when that player is not online — also on a client, which has no player list to address.

### `minecheck.waitForPacket(name[, predicate][, timeout]) → table | false`

Waits for a packet with that name and returns it as `{ name = "…", args = { … } }` (truthy), or `false` on timeout. The history is not consumed, so a packet that arrived **before** the call (a reply that beat the wait loop) still satisfies it — and re-waiting on the same name returns it again.

When the loader registered **no transport at all**, a packet can never arrive, so this returns `false` at once instead of sitting out the timeout. A channel that merely **is not up yet** is different and still waits — it can come up — so on a client it is worth waiting through the connect.

`predicate` is called with the packet's arguments and gates the match, so repeated packets can be told apart:

```lua
local pong = minecheck.waitForPacket("pong", 60)
local ok = minecheck.waitForPacket("damage", function(amount) return amount > 10 end, 30)
```

### `minecheck.onPacket(name, handler) → nil`

Registers a handler invoked with the packet's arguments whenever a packet with that name is received. Register it **before** the packet can arrive — the handler then observes it even if the script is busy elsewhere.

```lua
local pushed = nil
minecheck.onPacket("push", function(value)
  pushed = value
end)
minecheck.expect(minecheck.waitFor(function() return pushed ~= nil end, 60), "push arrived")
```

### `minecheck.watchPacketChannel(channel) → boolean`

Opts in to observing **another mod's** channel: each payload is handed to that channel's decoder and then behaves like a packet named after the channel. The return value is a claim about *this* channel, not a capability flag: `false` means the channel cannot be observed here, so branch on it and treat it as "not observable" rather than waiting for traffic that will never come.

| Loader | Behaviour |
|--------|-----------|
| Fabric / Quilt | Not observable on 1.21: play payloads are typed, so a receiver exists only for a payload id whose owning mod registered a codec before the play phase, and Fabric's networking API has no receiver to install for an arbitrary channel name. The call returns `false` (and logs why) rather than waiting for traffic that cannot arrive. |
| Forge (client) | Installs a low-level frame tap *below* the play connection: FML's `SimpleChannel` is single-receiver per direction too, but the tap reads each decoded custom payload's bytes as it passes (Forge keeps them on the `ForgePayload` it decoded), so it can observe a channel that something else already receives — `minecheck:main` included. Only the **clientbound** direction is captured. Returns `false` when there is no play connection yet. |
| NeoForge (client) | Installs a low-level frame tap *below* the play connection: NeoForge's payload registry is single-handler per direction too, but the tap re-encodes each decoded typed payload with the codec NeoForge registered for its id, so it can observe a channel that something else already receives — `minecheck:main` included. Only the **clientbound** direction is captured. Returns `false` when there is no play connection yet. |
| Forge (dedicated server) | Taps every **player connection** the same way, capturing the **serverbound** direction (what clients send). Connections that appear later are picked up at login, so a channel can be watched before the client joins. Returns `false` only when no server is running yet. |
| NeoForge (dedicated server) | Taps every **player connection** the same way, capturing the **serverbound** direction (what clients send). Connections that appear later are picked up at login, so a channel can be watched before the client joins. Returns `false` only when no server is running yet. |

> **Observing a foreign channel in practice.** On 1.21, Fabric/Quilt cannot observe another mod's channel at all: play payloads are typed, and the networking API only hands out receivers for payload ids whose owning mod registered a codec — there is no generic channel receiver to install. That is a rule of the loader's networking, not a Minecheck limitation, and it is why the Forge/NeoForge tap sits *below* the payload layer instead, where it can reconstruct any payload's bytes. Two consequences: on Fabric/Quilt, traffic you control must travel on Minecheck's own channel (`sendPacket`/`waitForPacket`), and a script that needs to observe a foreign channel must run on Forge or NeoForge. |

### `minecheck.registerPacketDecoder(channel, decoderFn) → nil`

Gives the script the raw payload bytes of an observed channel and takes back whatever shape it wants. The decoder's **return value** becomes the packet's single argument.

```lua
if minecheck.watchPacketChannel("other-mod:net") then
  minecheck.registerPacketDecoder("other-mod:net", function(bytes)
    local r = minecheck.reader(bytes)
    return { kind = r.readVarInt(), text = r.readString() }
  end)
end
```

### `minecheck.bytes(value) → table`

Marks a Lua string as raw bytes for `sendPacket` (a plain string is sent as `string`). The marker is opaque; it exists only because Lua has one string type.

A **number** is accepted and coerced to its decimal digits (`minecheck.bytes(5)` is the single byte `'5'`, not the byte `5`) — Lua coerce numbers to strings, and LuaJ reports a number as a string. Every other type raises `bytes: expected a string`. Check `type(v) == "string"` if you need to be sure which you have.

### `minecheck.int64(value) → int64`

An exact 64-bit integer, for values a Lua number cannot hold — see [64-bit integers](#64-bit-integers). A string is parsed exactly; a number is converted, which is exact up to 2^53, so pass the string when all 64 bits matter.

```lua
minecheck.sendPacket("seed", minecheck.int64("72623859790382856"))
```

Invalid input raises `int64: not a 64-bit integer`.

### `minecheck.reader(bytes) → table`

A cursor over a byte string, for decoding another mod's payload. Reading past the end raises a Lua error naming the method.

| Method | Reads |
|--------|-------|
| `readByte()` | One unsigned byte (`0..255`). |
| `readVarInt()` | Minecraft VarInt. |
| `readZigZag()` | Signed value, ZigZag-encoded VarInt. |
| `readInt()` | Fixed big-endian 32-bit integer. |
| `readLong()` | Fixed big-endian 64-bit integer, as an exact [int64](#64-bit-integers) — a Lua number would round it. |
| `readFloat()` / `readDouble()` | Fixed big-endian float/double. |
| `readBool()` | One byte (`0` = false). |
| `readString()` | VarInt byte length then UTF-8 (Minecraft's `writeUtf`). |
| `readBytes(n)` | `n` raw bytes. |
| `readBytesVarInt()` | VarInt byte length then that many bytes. |
| `bytes()` | Everything left. |
| `remaining()` / `offset()` | Bytes left / current cursor position. |

```lua
local r = minecheck.reader(payload)
local version = r.readVarInt()
local name = r.readString()
local rest = r.bytes()
```

---

## Live session (both sides)

A script can open a TCP listener on the loopback interface and serve a program on the same machine — a shell, an editor plugin, another agent — while the game keeps running. This is how you drive a run interactively instead of editing a script and relaunching.

The listener belongs to the script: nothing listens unless the script asks, the port is logged when it binds (the only way to find an ephemeral one), and every handle still open when the script finishes or fails is closed by the engine. All waiting calls yield per tick like every other action, so an idle listener costs one poll per tick and never stalls the game.

### `minecheck.listen([port][, host]) → listener`

| Parameter | Type | Description |
|-----------|------|-------------|
| `port` | number \| nil | Port to bind; `0` (default) asks the OS for an ephemeral one. |
| `host` | string \| nil | Interface to bind; defaults to `127.0.0.1`. |

Binds and logs `Minecheck: live listening on <host>:<port>` at INFO. Raises a Lua error when the address cannot be bound (port already in use).

**Listener methods:**

| Method | Returns | Description |
|--------|---------|-------------|
| `listener:port()` | number | The bound port (the real one, for `listen(0)`). |
| `listener:accept([timeout])` | connection \| nil | Waits for a client (`timeout` = `config.defaultTimeout`); nil on timeout. |
| `listener:isOpen()` | boolean | False once closed. |
| `listener:close()` | nil | Stops listening; idempotent. |

**Connection methods:**

| Method | Returns | Description |
|--------|---------|-------------|
| `conn:recv([timeout])` | string \| nil | One line, without its `\n` (or `\r\n`); nil on timeout **or** when the peer closed — `conn:isOpen()` tells them apart. |
| `conn:send(text)` | boolean | Writes `text` plus a newline; false when the peer is gone. |
| `conn:peer()` | string | The peer's `host:port`. |
| `conn:isOpen()` | boolean | True until the peer closes or you close it. |
| `conn:close()` | nil | Closes the connection; idempotent. |

Frames are UTF-8 lines, capped at 1 MiB: a peer that never sends a newline raises instead of growing the buffer. The protocol on top is the script's own — the socket only carries lines.

```lua
local live = minecheck.listen(0) -- logs the port it got
local conn = live:accept(60)
if conn then
  local line = conn:recv(60)
  conn:send("received: " .. tostring(line))
  conn:close()
end
live:close()
```

### `minecheck.liveAttach([port][, timeout]) → number | nil`

The builtin served breakpoint, on top of the two calls above: listen, log the port, accept one client and serve it until it disconnects, then return the number of chunks served (nil when nobody attached in time).

Each line the client sends is a **Lua chunk evaluated in the running script's globals**, so a chunk can read the script's own state and call any `minecheck` action; the reply is one line, `ok <value>` or `err <message>`. Because the script is parked inside this call, a chunk that blocks (`sleep`, `waitFor`, `joinServer`) suspends the script again and resumes when its condition holds — the game ticks on, and the client waits for that chunk's reply.

```lua
minecheck.log("paused for live input")
local served = minecheck.liveAttach(0, 120) -- port in the log; 120 s to attach
minecheck.log("served " .. tostring(served) .. " chunk(s)")
```

Then, from a shell:

```console
$ nc 127.0.0.1 43521
return minecheck.client.getPlayer().pos.y
ok 64.0
minecheck.client.captureScreenshot("from-live")
ok
```

---

## Phases

A lifecycle run has one timeout shape, and it does not fit a suite of many in-world tests:
`config.defaultTimeout` is a **per-wait** ceiling, so every `waitFor`, `joinLocalWorld`, `joinServer`
and `disconnect` gets that budget for itself, and a phase that is slow because it makes twenty
correct waits has no total budget at all. Phases add one.

### `minecheck.phase{ name, body, expectedSeconds, timeout } → boolean`

Runs `body` under `name` with a total budget of `timeout` (default `config.defaultTimeout`). The
budget is tick-driven, like every other timeout: it is checked once per tick, and a body that
spends it fails the run with `<name>: exceeded <n>s` — naming the test that ran out rather than the
wait that happened to be in progress. Every `expect` or `check` recorded inside the phase carries
the phase's name in `run-result.json` as well, so a forty-test suite's flat list still says which
test a failure belonged to.

The table form is the only form. The old positional `phase(name, body, seconds)` call raises an
error naming the table shape, so a stale call fails loudly instead of silently losing its bar
segment.

```lua
minecheck.phase{
    name = "tunnels",
    expectedSeconds = 20,
    timeout = 120,
    body = function()
        minecheck.check(minecheck.client.createWorld({ name = "suite" }), "the world")
        minecheck.check(minecheck.client.joinLocalWorld("suite"), "the join")
    end,
}
```

| Field | Type | Description |
|-------|------|-------------|
| `name` | string | Phase name, used in the verdict and on the checks it records. |
| `body` | function | The test body. |
| `expectedSeconds` | number | How long the progress bar should take to cross this segment. Omitted/0 means the bar has no declared duration for it. |
| `timeout` | number | Total budget (default: `config.defaultTimeout`). Must be positive. |

**Returns:** `true` when the body returns. An overrun never returns: the run ends with the phase's
name in the failure message.

One honest limit: Lua cannot be preempted from Java, so a body that never yields — no `wait`,
`waitFor`, `stepTicks`, join — cannot be interrupted by a tick-driven deadline. Every waiting action
yields once per tick, so ordinary test bodies are covered.

### `minecheck.withDeadline(seconds[, name], body) → boolean`

The budget on its own, for a caller that already has its own phase names. Without a `name` it
reports under the enclosing phase's name (then `MINECHECK_PHASE`, then `run`).

```lua
minecheck.withDeadline(30, "the transfer", function()
    minecheck.stepTicks(600)
end)
```

Budgets nest: an inner budget is checked as well as the outer one, and the innermost name is the one
an overrun reports.

## Tests and checkpoints

A coordinator declares its setup and tests once, then runs them by name. A test owns the progress
bar and its entry checkpoint, and a failure inside it is contained: the entry checkpoint is restored
and the next test runs. Only a failed setup or a failed restore aborts the session.

### `minecheck.manifest{ phases = { ... } }`

Declares the phases a script will run, in order, with their expected durations. The progress bar
uses the total and each `expectedSeconds`; without a manifest the bar stays empty at 0% until the
phases are declared.

```lua
minecheck.manifest{
    phases = {
        { name = "join",        expectedSeconds = 8 },
        { name = "open screen", expectedSeconds = 4 },
    },
}
```

### `minecheck.plan{ setup = { ... }, tests = { ... } }`

Declares the ordered setup scripts and tests. A test may name its `entry` checkpoint, a `when`
predicate, and `abortOnFailure = true` for focused debugging.

```lua
minecheck.plan{
    setup = {
        { name = "arena", script = "arena-setup.lua" },
    },
    tests = {
        { name = "spawn", script = "spawn-client.lua", entry = "arena" },
        { name = "tap", script = "tap-client.lua", entry = "arena",
          when = function() return minecheck.isModLoaded("neoforge") end },
    },
}
```

### `minecheck.setup(name) → boolean`

Runs a setup script from the plan. Setup always runs, including under `-Pminecheck.tests`, and is
not counted in `Test N of M`; it gets its own `Setup: <name>` bar.

### `minecheck.test(name) → boolean`

Runs a test script as one unit. Returns `true` when it finished, `false` when it failed. After the
body, passing or failing, the test's `entry` checkpoint is applied. A failed test does not stop the
session; a failed restore does.

With `-Pminecheck.tests=a,b`, setup still runs and exactly the listed tests run, in plan order.
Unknown, duplicate or unselected names are launch errors.

### `minecheck.checkpoint{ ... } → checkpoint`

Captures an ideal state immediately and returns the object. Only declared pieces are captured and
restored; an unknown key is an error.

```lua
local arena = minecheck.checkpoint{
    name = "arena",
    region = { origin = { x = 0, y = 60, z = 0 }, size = { x = 16, y = 8, z = 16 } },
    entities = true,
    player = true,
    world = true,
}
```

| Key | Type | Description |
|-----|------|-------------|
| `name` | string | Unique within the session. Redeclaring replaces the old capture with a warning. |
| `region` | table | `{ pos1 = ..., pos2 = ... }` or `{ origin = ..., size = ... }`. At most 48 blocks per axis. |
| `entities` | boolean | Capture entities inside the region (the pig in the arena) as part of the structure. |
| `player` | boolean | Capture the local player's NBT (position, rotation, inventory, health, effects, persistent data). |
| `world` | boolean | Capture time, weather and gamerules. |

Object methods:

| Method | Meaning |
|--------|---------|
| `:matches()` | True when every declared piece still equals the capture. Never mutates. |
| `:apply()` | Restores the declared pieces, then returns true when they match. A matching checkpoint is a no-op. |
| `:digest()` | Stable SHA-256 of the captured payload, for logs and `observe`. |
| `:name()` | The declared name. |

```lua
if not arena:matches() then
    minecheck.fail("the test started from a contaminated arena")
end
```

`minecheck.checkpoint.get(name)` returns a checkpoint captured earlier (usually by setup) without
capturing again; a missing name is an error listing the declared names.

### `minecheck.structureBlock{ pos, size, name, mode, ignoreEntities, showBoundingBox } → boolean`

Places and configures a structure block for authoring. It does not save or load; the checkpoint
layer owns that. `size` is validated against the same 1..48 per-axis limit.

---

## Assertions and result reporting

### `minecheck.expect(cond[, name]) → boolean`

Records a named pass/fail expectation into the run result. **Never aborts the script** — always returns the boolean so you can branch on it.

```lua
local ok = minecheck.expect(someCondition, "my check")
if not ok then
    minecheck.fail("my check failed")
end
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `cond` | any | Evaluated as boolean (`nil`/`false` = fail, anything else = pass). |
| `name` | string | Label for the run result (default: `"expect #<count>"`). |

**Returns:** `true` if `cond` was truthy, `false` otherwise.

---

### `minecheck.check(cond[, name]) → boolean`

The fail-fast sibling of [`expect`](#minecheckexpectcond-name--boolean): records the same observation, and on a false `cond` fails the run with `name` and stops the script. That is what a suite sharing one world wants — the first failure ends the run instead of leaving a half-set-up world behind to produce a cascade of misleading verdicts.

```lua
minecheck.check(minecheck.client.isInWorld(), "joined the world")
minecheck.check(#minecheck.client.findNearbyEntities("minecraft:zombie") == 0, "no zombies")
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `cond` | any | Evaluated as boolean (`nil`/`false` = fail, anything else = pass). |
| `name` | string | Label for the run result, and the run's failure message (default: `"check #<n>"`, sharing one sequence with `expect`'s numbering). |

**Returns:** `true`. A false `cond` never returns: the run ends with `name` as its failure message, exactly as if `minecheck.fail(name)` had been called.

---

### `minecheck.checkEq(actual, expected[, name]) → boolean`

`check` with the comparison done for you: records one observation, and unless `actual == expected` fails the run with `<name>: expected <expected>, got <actual>`, so the verdict carries both values instead of leaving the reader to reconstruct them. Equality is Lua's `==`: numbers compare by value, strings by content, tables by identity.

```lua
minecheck.checkEq(minecheck.client.getSlot(0).count, 64, "the stack filled")
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `actual` | any | The value the run measured. |
| `expected` | any | The value it must equal. |
| `name` | string | Label for the run result (default: `"checkEq #<n>"`). |

**Returns:** `true`. A mismatch never returns: the run ends with the expected/got message.

---

### `minecheck.fail(message) → never`

Unconditionally marks the current run **failed** with the given message and stops the script. What happens next depends on [`config.failMode`](#configjson):

- `"exit"` (default) — the client quits (`MinecraftClient.stop()`) or the
  dedicated server issues `stop` via the console. The JVM exits cleanly.
- `"continue"` — the script is stopped but the game process stays alive.

| Parameter | Type | Description |
|-----------|------|-------------|
| `message` | string | Failure description (appears in `run-result.json`). |

**Returns:** never (script is terminated).

---

## Utilities

### `minecheck.log(message[, level]) → nil`

Writes a message to the game log under the `Minecheck` logger.

| Parameter | Type | Description |
|-----------|------|-------------|
| `message` | string | Log text. |
| `level` | string | `"info"` (default), `"warn"`, or `"error"`. |

---

### `minecheck.pauseTicks() → nil`

Holds the server this process runs before its next tick's world work — on a client, the singleplayer
world's integrated server. The client keeps ticking, so the script and the renderer stay alive while
the world stands still. The hold lasts until `resumeTicks` or the next `stepTicks`. A command is a
server tick's work, so one sent while the clock is held stays queued until it moves again.

Requires the tick clock to be owned — [`minecheck.ownTickClock()`](#minecheckowntickclockenabled--boolean) or `ownTickClock: true` in `config.json`.

### `minecheck.ownTickClock([enabled]) → boolean`

Opts the run into owning the server's tick loop from the script, instead of the `ownTickClock` key in `config.json` — the same contract `pauseTicks` / `stepTicks` / `resumeTicks` already need, asked for by the suite that needs it rather than set in a build config whose name only mentions screenshots. Call it at the start of a run, before a world is entered; the grant lasts for the rest of the run, and the engine hands the clock back when the run ends however it ends.

```lua
minecheck.ownTickClock()
minecheck.client.joinLocalWorld("minecheck_world")
minecheck.stepTicks(400)
```

| Parameter | Type | Description |
|-----------|------|-------------|
| `enabled` | boolean | Omit (or `true`) to own the clock; `false` withdraws this action's grant. |

**Returns:** `true` when the clock is owned afterwards. `false` when asked to turn it off, and `false` on a loader that bound no tick gate — there is no clock to hold. Withdrawing only removes this action's grant: a run whose `config.json` already set `ownTickClock` keeps its clock.

A build can also grant it without a script, with the lifecycle task's `ownTickClock` property.

---

### `minecheck.stepTicks(ticks[, timeout]) → nil`

Advances the world exactly `ticks` times and returns once the last one has finished. The ticks run
**back to back** instead of at twenty a second, so a scene that needs two hundred ticks costs a burst
of work rather than ten seconds of game time — the same count on a slow runner and a fast one.

Implies `pauseTicks`, and leaves the clock held when it returns: that is the point, because a capture
taken afterwards is then a function of the tick count the script chose rather than of how many ticks
happened to pass while the frame was drawn.

```lua
minecheck.pauseTicks()
minecheck.stepTicks(400) -- settle a fresh world's lighting without waiting twenty seconds
local shot = minecheck.client.captureScreenshot("world-settled")
```

Requires the tick clock to be owned ([`minecheck.ownTickClock()`](#minecheckowntickclockenabled--boolean) or `ownTickClock: true`), and a server this process runs. A client that is playing on somebody
else's server has no clock here to hold, and the action says so instead of hanging.

### `minecheck.resumeTicks() → nil`

Hands the tick loop back to the wall clock, and un-parks a server thread already waiting in the gate.

Requires the tick clock to be owned — [`minecheck.ownTickClock()`](#minecheckowntickclockenabled--boolean) or `ownTickClock: true` in `config.json`.

### `minecheck.uncappedTicks([enabled]) → nil`

Drops vanilla's fifty-millisecond cadence: each tick starts as soon as the previous one finished, so
the world runs at whatever the machine's milliseconds-per-tick allows — faster than twenty a second
on a runner with headroom, and only as fast as its own ticks on one without. Omitting the argument
turns it on; `false` puts the cadence back.

The client is unaffected: frames are drawn at the renderer's own rate either way, so a capture that
must be a specific picture still holds the clock with `pauseTicks` / `stepTicks`. `resumeTicks`
leaves the mode alone; the end of the run turns it off, so a run cannot leave a server spinning.

Requires the tick clock to be owned ([`minecheck.ownTickClock()`](#minecheckowntickclockenabled--boolean) or `ownTickClock: true`). A loader whose loop has no pacing hook logs a warning when this is called and keeps the vanilla cadence.

### `minecheck.sleep(seconds) → nil`

Sleeps for the given number of seconds (tick-driven, not wall-clock).

| Parameter | Type | Description |
|-----------|------|-------------|
| `seconds` | number | Duration to sleep (required, non-negative). |

---

### `minecheck.wait([seconds]) → nil`

Like `sleep`, but the duration is optional: omit it (or pass `0`) to wait exactly **one tick** — the cheap way to let the world move a frame without guessing a duration.

```lua
minecheck.wait()      -- one tick
minecheck.wait(0.5)   -- half a second
```

---

### `minecheck.waitFor(conditionFn[, timeout]) → boolean`

Polls a Lua function every tick until it returns truthy.

| Parameter | Type | Description |
|-----------|------|-------------|
| `conditionFn` | function | Called each tick; must return a truthy value to stop. |
| `timeout` | number | Max seconds to wait (default: `config.defaultTimeout`). |

**Returns:** `true` when the condition is met. `false` on timeout.

Also exposed as **`minecheck.sleepUntil(conditionFn[, timeout])`** — "sleep until this is true", identical semantics.

```lua
local ok = minecheck.waitFor(function()
    return minecheck.client.isInWorld()
end, 120)
```

---

### `minecheck.client.worldGenSettled([timeout])` / `minecheck.server.worldGenSettled([timeout]) → boolean`

True once world chunk generation has settled (no pending chunk work). Designed to be driven by [`minecheck.waitFor`](#minecheckwaitforconditionfn-timeout--boolean): pass it as the condition function and it is re-polled every tick.

| Side | Behavior |
|------|----------|
| Client, in a local/integrated world | `true` once the integrated server's spawn-region (overworld) generation has no pending chunks — including the post-join view-distance re-prep that otherwise leaves the world saved mid-generation. |
| Client, not in a local world (title / connecting) | Returns `true` immediately and logs a console warning. |
| Dedicated server | `true` once that server's own overworld generation has no pending chunks. |

**Returns:** `boolean`.

Typical use: settle worldgen before leaving a freshly-created world, so the save captures fully-generated spawn chunks instead of re-generating them on rejoin:

```lua
minecheck.client.createWorld({ name = "minecheck_world" })
minecheck.waitFor(minecheck.client.worldGenSettled, 90)
minecheck.client.leaveWorld()
```

---

### `minecheck.side() → string`

Returns `"client"` or `"server"` depending on which side the script is running on. Useful for a single coordinator script shared by both.

---

### `minecheck.client.isIntegratedServer() → boolean`

True when the client owns the world it is in — a local world whose integrated server this process runs. False on a dedicated server, on a client joined to a remote one, and outside a world.

A suite is written to run unchanged in both setups: the coordinator and its client-side calls are the same script either way, the dedicated half is the optional server calls (or a second coordinator), and the two sides talk over the Minecheck packet channel. Nothing in the harness branches on this — it is there for a script that has a reason of its own to differ, and for one that reports which shape it ran against.

```lua
if minecheck.side() == "client" and not minecheck.client.isIntegratedServer() then
  minecheck.log("playing against a dedicated server")
end
```

---

### `minecheck.playerName() → string | nil`

The player name the build pinned for this run — the lifecycle task's `playerName` property, passed to
the game as `-Dminecheck.playerName`. A server script uses it so it waits for the player that
actually joins instead of repeating a literal that a different dev config silently breaks. `nil`
when the build pinned none, so a shared script writes `local name = minecheck.playerName() or "Dev"`.

---

### `minecheck.minecraftVersion() → string`

Returns the Minecraft version string, e.g. `"1.18.2"`.

---

### `minecheck.config() → table`

Returns a read-only snapshot of the current runtime config:

```lua
{
    script         = "my-script.lua",   -- never nil: "" when none is set
    coordinator    = "coordinator.lua", -- nil when none is set (the key is then absent)
    failMode       = "exit",
    defaultTimeout = 300,                -- number
}
```

`script` is an **empty string**, not `nil`, when the config names no script — including when a coordinator is the entry script, which is what `script` still reports. Only `coordinator` reads as `nil`, so branch on `minecheck.config().script == ""`. Each call returns a fresh table: mutating it does not change the config.

---

## World state (both sides)

A suite that shares one world across many tests has two clocks and, without these, no way to pin
either: phases run at different in-game times, and the integrated phase and the dedicated-server
phase start minutes apart. Each phase can now start from a pinned time instead of assuming relative
time — the same reason the seed and the flat generator are pinned in `server.properties`.

### `minecheck.client.getWorldTime()` / `minecheck.server.getWorldTime() → number | nil`

The daylight time in ticks — `0` sunrise, `6000` noon, `18000` midnight — of the world this side is
in. `nil` when there is no world (the title screen, or a server that has not got one yet). On a
client this is the time the client sees; vanilla keeps it in step with the server's.

### `minecheck.client.setWorldTime(ticks)` / `minecheck.server.setWorldTime(ticks) → boolean`

Sets the daylight time, so the next phase starts from a pinned time rather than from whatever the
previous one advanced it to. Requires a world this process owns — an integrated server on a client,
or the dedicated server. A client playing on somebody else's server is told `false`, because that
clock belongs to the other process. A negative count raises.

```lua
minecheck.client.setWorldTime(18000) -- midnight, whatever time the previous phase left
```

### `minecheck.client.getWeather()` / `minecheck.server.getWeather() → string | nil`

`"clear"`, `"rain"` or `"thunder"`, or `nil` when there is no world.

### `minecheck.client.setWeather(weather)` / `minecheck.server.setWeather(weather) → boolean`

Sets the weather to `"clear"`, `"rain"` or `"thunder"` — the same ownership rule as
`setWorldTime`. An unknown name raises instead of silently doing nothing, because a suite that
typo'd it would otherwise keep asserting against the old weather.

## Input (client)

Simulates real keyboard/mouse input through the vanilla input pipeline, so synthetic presses behave exactly like a real player's (keybindings, GUI click handling, held-key movement all apply). Client-only; calling from a server script raises "client-only function called on dedicated server".

All hold-capable actions share one contract:

- With no `hold` and no `until`, the action is a **tap**: the key/button goes down and is released on the next tick — result `{ pressed = true }`.
- With `hold` (number, sec): held down for that long, then released — result `{ pressed = true, held = false, released = "timeout" }`.
- With `until` (function): held down while the predicate is falsy, released when it returns truthy — result `{ pressed = true, held = true, released = "cond" }`.
- With both: released on whichever comes first; `released` reports which one fired.
- If the key/button cannot be resolved (unknown binding id / key name), nothing is pressed and the result is `{ pressed = false, held = false }`.

> **Movement keys are held, not tapped.** Keys like jump/sneak are sampled each movement tick (`isPressed`), so a tap that starts and ends inside one task batch is never seen. Use `press(key, hold)` with a short hold (e.g. `0.25`) for jumps.
>
> **Every hold spans at least one client tick**, even a zero-length one or an `until` predicate that fires on its first call: a down and a release inside a single client tick would never be sampled by the game, so the press would silently do nothing.
>
> **Modifier keys participate in vanilla shortcuts.** While a key or mouse button is synthetically held, the platform mirrors it into `InputConstants.isKeyDown` / `InputUtil.isKeyPressed`, so Ctrl/Shift/Alt combinations (e.g. holding `key.ctrl` while clicking an item) see the held modifier just like a real keyboard. The mirror is cleared when the key is released, the world is left, or a dispatch fails.

### `minecheck.client.press(key[, hold][, until]) → table`

Simulates a keypress.

| Parameter | Type | Description |
|-----------|------|-------------|
| `key` | string | Key binding id (e.g. `"key.jump"`) — the currently-bound key is used — or a key name (e.g. `"F3"`) lower-cased into the `key.keyboard.*` GLFW namespace. |
| `hold` | number \| nil | Hold the key down for this many seconds. |
| `until` | function \| nil | Release the key when this returns truthy. |

Also accepts the shorthand `press(key, untilFn)`.

> A binding may be bound to a **mouse button** — `key.attack` (left) and `key.use` (right) are, by default — and the press is routed to the mouse handler, so `press("key.attack")` really swings. Bindings bound to a keyboard key go to the keyboard handler as before.

### `minecheck.client.pressCombination(keys[, hold][, until]) → table`

As `press`, but for a table of keys pressed together, e.g. `{ "key.sneak", "key.jump" }`. **Atomic**: if any key fails to resolve, nothing is pressed and `{ pressed = false }` is returned.

### `minecheck.client.mouse(button[, hold][, until]) → table`

Mouse button down/up with the same hold/until rules.

| Parameter | Type | Description |
|-----------|------|-------------|
| `button` | number | `0` = left, `1` = right, `2` = middle. |

### `minecheck.client.scroll(deltaY[, deltaX]) → boolean`

Dispatches a raw scroll-wheel event through the client's mouse handler, so whatever screen or
hotbar is under the cursor handles it exactly like a real wheel movement (inventory scrolling,
creative item tabs, hotbar slot cycling). Positive `deltaY` scrolls up/away from the player;
`deltaX` is the optional horizontal notch count and defaults to `0`. Returns `false` when the
platform has no vanilla scroll entrypoint to dispatch into (1.12.2 and older) or the client is not
ready yet.

```lua
minecheck.client.scroll(1)       -- one notch up
minecheck.client.scroll(0, -1)   -- one horizontal notch left
```

### `minecheck.client.moveMouse(x, y) → boolean`

Moves the mouse cursor to scaled GUI coordinates (`0..scaledWidth` / `0..scaledHeight`), the same
coordinate space as [`clickGui`](#minecheckclientclickguix-y-button--boolean). The move is routed
through the client's own mouse handler on the client thread, so the handler's cursor position, hover
state and tooltip rendering update exactly as after a real cursor move (and in-world the camera
turns). Unlike `clickGui`, which dispatches a click at a point and leaves the cursor where it was,
this updates the live cursor position read by hover-driven screens (for example mod screens that
read `MouseHandler` coordinates each frame).

| Parameter | Type | Description |
|-----------|------|-------------|
| `x`, `y` | number | Scaled GUI coordinates (pixels in the current GUI scale). |

**Returns:** `true` when the move was dispatched, `false` when no mouse handler is reachable yet.

```lua
minecheck.client.moveMouse(213, 120) -- centre of the 427x240 GUI at scale 2
```

### `minecheck.client.keyPress(key) → boolean`

Tap convenience: key down then immediately up. Returns `false` if the key can't be resolved.

### `minecheck.client.mousePress(button) → boolean`

Tap convenience for a mouse button (`0`/`1`/`2`). Returns `true` once dispatched.

---

## World / entity queries (client)

### `minecheck.client.getPlayer() → table | nil`

The local player, or `nil` when not in a world:

```lua
{ name = "Dev", pos = { x = 8.5, y = 65.0, z = 8.5 }, dimension = "minecraft:overworld" }
```

### `minecheck.client.look(pitch, yaw) → boolean`

Sets the player's look rotation. `pitch`: `90` = straight down, `-90` = straight up, `0` = horizon. `yaw`: `0` = south, positive toward west (vanilla convention).

### `minecheck.client.lookAt(x, y, z) → boolean`

Points the player at the given world position (eye-to-target).

### `minecheck.client.getTargetBlock(entityName) → table | nil`

Raycasts from the named entity's eyes along its look direction and returns the hit block's position `{ x, y, z }`, or `nil` on a miss. Only the local player is resolvable.

### `minecheck.client.getCrosshairBlock() → table | nil`

The block the **renderer's crosshair** is on — the target a click (`mouse(1)`, `mousePress(1)`, `press("key.use")`, attack) actually acts on. Returns `{ x, y, z }`, or `nil` when the crosshair is on nothing or the client is not in a world.

Unlike [`getTargetBlock`](#minecheckgettargetblockentityname--table--nil), which raycasts from the player's *current* rotation whenever it is called, the crosshair is recomputed by the renderer once per **frame**. Right after a [`lookAt`](#minechecklookatx-y-z--boolean) the two disagree until a frame has been drawn, and a press in that window acts on the stale block — so wait on this before asserting that a press changed the world.

```lua
minecheck.client.lookAt(x, y, z)
local ax, ay, az = x_floor, y_floor, z_floor -- the block the look targets
minecheck.waitFor(function()
  local hit = minecheck.client.getCrosshairBlock()
  return hit ~= nil and hit.x == ax and hit.y == ay and hit.z == az
end, 30)
minecheck.client.mousePress(1) -- now the click cannot act on anything else
```

Client-only.

### `minecheck.client.getBlock(pos)` / `minecheck.server.getBlock(pos) → table | nil`

Reads the block at integer position `pos` (`{ x = number, y = number, z = number }`) from the **client** world.

| Parameter | Type | Description |
|-----------|------|-------------|
| `pos` | table | Block position; non-integer coordinates are floored. |

**Returns:**

```lua
{ id = "minecraft:beacon", nbt = { Levels = 4, Primary = 1, x = 8, y = 64, z = -4 } }
{ id = "minecraft:iron_block" } -- nbt is absent: the block has no block entity
nil -- that position is not loaded on the client
```

- `id` — block registry id (`minecraft:air` for air).
- `nbt` — the block entity's NBT compound (same shape as [`getSlot`](#minecheckgetslotindex-id--table)'s `nbt`); `nil`/absent when the block has no block entity.
- `nil` — the client does not know that position: only chunks the server has sent are readable. **Not the same as air** — after a server-side block change, poll until the read is non-`nil` before asserting.

```lua
local target = minecheck.client.getTargetBlock(minecheck.client.getPlayer())
local below = minecheck.client.getBlock({ x = target.x, y = target.y - 1, z = target.z })
assert(below ~= nil and below.id == "minecraft:iron_block", "pyramid block under the beacon")
```

Client-only; calling it from a server script raises `"client-only function called on dedicated server"`.

### `minecheck.client.getBlockData(pos[, dimension])` / `minecheck.server.getBlockData(pos[, dimension]) → table | nil`

The same block, read **the way the server sees it**: the registry id plus the block entity's *saved* NBT compound, not the partial update tag a client is sent. Assert capability state with this one — a `mekanism:basic_fluid_tank`'s contents and a `mekanism:basic_energy_cube`'s stored energy are only in the saved data, so [`getBlock`](#minecheckgetblockpos--table--nil) reports them as absent no matter what the server holds.

| Parameter | Type | Description |
|-----------|------|-------------|
| `pos` | table | Block position; non-integer coordinates are floored. |
| `dimension` | string, optional | Dimension to read in, e.g. `"minecraft:the_nether"`. Defaults to the overworld. |

**Returns:** the same shape as [`getBlock`](#minecheckgetblockpos--table--nil) (`id`, and `nbt` when the block has a block entity), or `nil` when that position is not loaded on the server. On a client this reads the world it *hosts*; a client joined to somebody else's server owns none of that server's data and gets `nil` (the counterpart there is a server script, which reads its own world).

```lua
minecheck.step(200) -- let the server tick the transfer
local tank = minecheck.client.getBlockData({ x = 8, y = 64, z = -4 })
assert(tank ~= nil and tank.nbt.tanks[1].stored > 0, "the fluid never crossed the tunnel")
```

**`dimension` is what makes a position outside the overworld readable.** Coordinates only name a block together with the dimension holding it: the Nether, the End and any dimension a mod adds all have their own copy of `(8, 64, -4)`, and the unnamed read answers for the overworld's — usually air. Pass the dimension you are standing in to read the block in front of you:

```lua
local here = minecheck.client.getPlayer().dimension -- e.g. "minecraft:the_nether"
local furnace = minecheck.client.getBlockData({ x = 8, y = 64, z = -4 }, here)
assert(furnace ~= nil and furnace.nbt ~= nil, "the furnace in this dimension has its NBT")
```

An unknown name raises an error; a dimension the server has not loaded answers `nil`, like an unloaded position. [`getBlock`](#minecheckgetblockpos--table--nil) takes no dimension: a client's copy of the world only holds the one the player is in.

Both sides: on a client it needs the integrated server (a hosted world), on a dedicated server it reads its own worlds directly.

### `minecheck.client.groundHeight(x, z)` / `minecheck.server.groundHeight(x, z) → integer | nil`

Where a player standing on block column `(x, z)` would stand: the y of the **first air block above the surface**, read from the vanilla `MOTION_BLOCKING` heightmap. Use it instead of a per-version constant — the harness's flat world tops out at -60 where its layers start at -64, and at 4 on 1.16.5, which has no negative Y at all.

| Parameter | Type | Description |
|-----------|------|-------------|
| `x`, `z` | number | Block column; non-integer values are floored. |

**Returns** the integer y, or `nil` when that column's chunk is not loaded — the client has not been sent it, or the server has not loaded it. That is the same "no answer yet" `getBlock` reports, and it is polled the same way: wait until the read is non-`nil` before using the number.

**A freshly delivered chunk can answer `0` before its heightmap is primed** — the forge client does this for a tick or two after a chunk arrives, while a dedicated server has its chunks primed as it generates them. `0` is not a surface in a world whose layers start at `0` or `-64`, so wait for a non-zero height instead of taking the first number; the handoff suite does exactly that.

```lua
local surface = minecheck.client.groundHeight(0, 0)
minecheck.expect(surface ~= nil, "the fixture's column is loaded")
minecheck.server.spawnEntity("minecraft:cow", { x = 0.5, y = surface + 1, z = 0.5 }, { NoAI = true })
```

Both sides: on the client it reads the client's heightmap (synced from the server, so only for chunks the client has), on a dedicated server the overworld's. Unlike [`getBlock`](#minecheckgetblockpos--table--nil) it is not client-only, which is what lets one fixture script run unchanged on every line.

### `minecheck.client.isChunkLoaded(chunkX, chunkZ[, dimension])` / `minecheck.server.isChunkLoaded(chunkX, chunkZ[, dimension]) → boolean`

Whether this side holds the chunk at those **chunk** coordinates (block `x >> 4`, `z >> 4`) — on the client a chunk the server has sent, on a dedicated server one that is loaded by any route. It is the precondition for a read at those coordinates: `getBlock` and `groundHeight` answer `nil` until this is true.

An optional `dimension` (e.g. `"minecraft:overworld"`) asks about a dimension other than the player's current one. A client queries its integrated server locally, and a client connected to a dedicated server sends the query to the server script over the Minecheck channel. On a server, `dimension` selects the world to check (the overworld when omitted).

```lua
minecheck.expect(
  minecheck.waitFor(function()
    return minecheck.client.isChunkLoaded(0, 0)
  end, 90),
  "the fixture's chunk arrived"
)
```

Both sides, like `groundHeight`.

### `minecheck.client.isChunkUnloaded(chunkX, chunkZ[, dimension])` / `minecheck.server.isChunkUnloaded(chunkX, chunkZ[, dimension]) → boolean`

The inverse of [`isChunkLoaded`](#minecheckclientischunkloadedchunkx-chunkz-dimension--minecheckserverischunkloadedchunkx-chunkz-dimension--boolean): true when this side does not hold that chunk. Use it with [`waitFor`](#minecheckwaitforcondition-timeout--boolean) or [`waitForChunkUnloaded`](#minecheckclientwaitforchunkunloadedchunkx-chunkz-dimension-timeout--boolean) to wait for a chunk to unload, including in another dimension.

### `minecheck.server.loadChunk(chunkX, chunkZ) → boolean`

**Server-only.** Force-loads that chunk — the same ticket `forceload add` sets, so it stays loaded for the rest of the run — reads it through so the load is not left to a later tick, and returns `true` once it is loaded.

This is the platform's replacement for the `forceload` command, which only exists from 1.14, and for teleporting a player at a column just to make the server load it.

```lua
assert(minecheck.server.loadChunk(0, 0), "the fixture's chunk is loaded")
local surface = minecheck.client.groundHeight(0, 0)
```

A client cannot ask the server for a chunk — vanilla only sends the chunks inside the player's view distance — so calling this from a client raises rather than pretending. On a client, move the player near the column and wait with [`waitForChunk`](#minecheckclientwaitforchunkchunkx-chunkz-dimension-timeout--boolean).

### `minecheck.client.waitForChunk(chunkX, chunkZ, [dimension], [timeout])` / `minecheck.server.waitForChunk(…) → boolean`

Pauses until this side holds that chunk, polling [`isChunkLoaded`](#minecheckclientischunkloadedchunkx-chunkz-dimension--minecheckserverischunkloadedchunkx-chunkz-dimension--boolean) once per tick, and returns `false` on timeout. It is the client-side companion to `loadChunk`: after moving the player onto a column, this is the wait for the chunk to arrive, instead of hand-rolling `waitFor(function() return minecheck.client.isChunkLoaded(x, z) end)`. An optional `dimension` waits for a chunk in another dimension; on a dedicated server the client asks the server script over the Minecheck channel.

```lua
minecheck.client.runCommand("tp @s 0.5 ~ 0.5") -- move onto the column; the move is what makes the server send it
minecheck.expect(minecheck.server.waitForChunk(0, 0, 90), "the marker's chunk arrived from the server")
local surface = minecheck.client.groundHeight(0, 0)
```

**Both sides**, like `isChunkLoaded`; on a dedicated server it simply waits for the chunk to be loaded. `timeout` defaults to `config.defaultTimeout`, as for [`waitFor`](#minecheckwaitforcondition-timeout--boolean).

### `minecheck.client.waitForChunkLoaded(chunkX, chunkZ, [dimension], [timeout])` / `minecheck.client.waitForChunkUnloaded(…) → boolean`

Explicit forms of [`waitForChunk`](#minecheckclientwaitforchunkchunkx-chunkz-dimension-timeout--boolean), also available on `minecheck.server`. `waitForChunkLoaded` waits until the chunk is loaded; `waitForChunkUnloaded` waits until it is no longer loaded (including in another dimension). Both return `false` on timeout.

```lua
-- wait for the overworld machine chunk to unload after entering a compact dimension
minecheck.expect(
  minecheck.client.waitForChunkUnloaded(0, 0, "minecraft:overworld", 30),
  "the overworld chunk unloaded"
)
```

### `minecheck.client.waitForConfigReload([timeout])` / `minecheck.client.isConfigReloading() → boolean`

Wait until config files written through `minecheck.files.write` have been picked up by a mod's file watcher and a client resource reload has settled. `waitForConfigReload` pauses until the reload settles (or returns `false` on timeout, defaulting to `config.defaultTimeout`); `isConfigReloading` returns the current state without waiting. Also available on `minecheck.server` for server-side config writes.

```lua
minecheck.files.write("config/example-client.toml", contents)
minecheck.expect(minecheck.client.waitForConfigReload(10), "the mod reloaded its config")
```

**Both sides.** Files written outside the config directory do not trigger a config wait.

### `minecheck.client.findNearbyEntities([type]) → table`

**Client-only**, the client-side counterpart of [`findEntities`](#minecheckfindentitiestype-tag--table). Lists the entities the client currently knows about — the ones the server has synced into the client's loaded chunks, which is exactly what the local player can see and reach. Use it to *target* something: find it, aim at it with `lookAt`, then act (`press("key.attack")`, `mouse(1)`, …).

| Parameter | Type | Description |
|-----------|------|-------------|
| `type` | string | Entity type registry id filter, e.g. `"minecraft:vex"` (default: every entity the client knows). |

**Returns** the same entry shape as `findEntities` (`id`, `type`, `pos`, `tags`), from the client's own view. Outside a world it returns an empty table instead of erroring.

> **No tag filter, and `tags` is always empty here.** Entity scoreboard tags never reach a client in 1.18.2 — no client or network class calls `Entity.addTag` and no packet carries the tag set — so a client-side filter on a tag (or an entry's `tags`) could only ever be empty. Two consequences:
>
> - To tell a client-side target apart from worldgen mobs, filter by a **type that cannot spawn naturally** (the harness's punch test uses `minecraft:vex`), or poll an entry's `id` once the server has told you which one to use.
> - When a scoreboard tag is the handle, do the lookup **server-side** with `findEntities` and coordinate over the packet channel (`sendPacket` / `waitForPacket`).

### Punching a mob (the spec's "punch a mob with a particular tag")

There is no single `punch` action, deliberately: it is the composition of three actions, so a script decides reach, cooldown and retries itself.

```lua
-- a vex never spawns naturally, so its type is a usable client-side handle
local list = minecheck.client.findNearbyEntities("minecraft:vex")
assert(#list == 1, "the target is on screen")
local t = list[1]

minecheck.client.lookAt(t.pos.x, t.pos.y + 0.4, t.pos.z) -- pos is the feet; a vex is 0.8 tall
minecheck.client.press("key.attack", 0.7)               -- hold past the attack cooldown, then release
```

The harness's `query` suite runs exactly this end-to-end: the server spawns and tags a vex, arms the client player (`gamemode survival` plus a sword), cues the client over the packet channel once its own assertions are done, and afterwards proves the target died (`findEntities("minecraft:vex", "punchtarget")` is empty). Two side-split details matter: a **creative** player's attacks deal no damage, and a full-damage swing needs the attack **cooldown** respected — which is what `hold` is for.

### `minecheck.client.recipeViewer([viewerId]) → table | nil`

Client: the recipe-viewer mod Minecheck is bridged to, or `nil` when no viewer is installed/ready:

```lua
{ id = "emi" }
```

`viewerId` (e.g. `"emi"`, `"jei"`, `"rei"`) reports that specific installed viewer instead of the priority one; `nil` when it is not installed. With several viewers installed, registration order is the priority order (a viewer that can transfer recipes wins).

> **Viewer id vs mod id.** The ids above are Minecheck's viewer ids. They are not always the loader's mod id: REI's mod is `roughlyenoughitems`, so [`isModLoaded`](#minecheckismodloadedmodid--boolean) must be asked for that id (`minecheck.isModLoaded("roughlyenoughitems")`), while `recipeViewer("rei")` selects the bridge.

Recipe viewers are **soft dependencies** — Minecheck never bundles one. A script should treat `nil` as "this feature is unavailable here" rather than an error:

```lua
local viewer = minecheck.client.recipeViewer()
if viewer == nil then
  minecheck.log("no recipe viewer installed; skipping the recipe checks")
end
```

### `minecheck.client.getRecipeSlots(recipeId[, viewerId]) → table`

Client: the **ghost** ingredient slots the viewer shows for the recipe with registry id
`recipeId` (e.g. `"minecraft:stick"`), as a list in slot order:

```lua
{
  { index = 0, items = { "minecraft:oak_planks", "minecraft:birch_planks", ... } },
  { index = 1, items = {} }, -- a slot the viewer could not resolve to items
}
```

- `index` — position in the recipe's ingredient list (0-based).
- `items` — the item registry ids that satisfy the slot. A tag-backed slot lists its members, so this is usually longer than one.

Returns an empty table when the recipe is unknown, the viewer has not indexed it, or no viewer is available. `viewerId` reads the named viewer rather than the priority one.

```lua
local slots = minecheck.client.getRecipeSlots("minecraft:stick")
assert(#slots > 0, "the stick recipe has ghost slots")
```

### `minecheck.client.fillFromRecipe(recipeId[, maxItems[, viewerId]]) → boolean`

Client: asks the viewer to fill the **currently open container** from the named recipe (the same action as the viewer's own transfer/fill button). `maxItems` caps how many items may be placed; `0` (the default) uses the viewer's own choice. Viewers without an item cap fall back to their default transfer — JEI transfers whole sets, and REI transfers the whole recipe (its transfer handlers take no item cap), so on those `maxItems` is accepted and ignored. `viewerId` drives the named viewer rather than the priority one.

Returns `false` when no viewer is available, the recipe is unknown, no container screen is open, or that container cannot take the recipe.

```lua
minecheck.client.openScreen("inventory")
if minecheck.client.fillFromRecipe("minecraft:stick") then
  minecheck.log("viewer filled the container")
end
```

All three are client-only; calling them from a server script raises
`"client-only function called on dedicated server"`.

### `minecheck.isModLoaded(modId) → boolean`

True when the loader has that mod loaded (e.g. `"jei"`), on either side. The way to branch around a soft dependency: `recipeViewer(id)` cannot tell "not installed" from "installed but not ready", while this reports "not installed" exactly.

```lua
if minecheck.isModLoaded("jei") then
  assert(minecheck.client.recipeViewer("jei") ~= nil, "JEI is installed but not bridged")
end
```

> **Viewer indexes.** Reading slots needs the viewer itself to have indexed the recipe, which Minecheck cannot influence. In a dev client JEI 11.6.0.1024 can come up with an **empty recipe index** while otherwise loading fine: it has its ingredients and categories (measured: 1133 items, 12 categories) but registers 0 recipes — on a local world as well as on a dedicated-server client, and neither a client resource reload ([`reloadResources`](#minecheckreloadresourcestimeout--boolean)) nor a server-side datapack reload (which does restart JEI) changes it. In that state `getRecipeSlots` returns empty for every recipe while `recipeViewer("jei")` still reports JEI as bridged, so treat empty slots as *no data yet*, not as *no viewer* — branch on [`isModLoaded`](#minecheckismodloadedmodid--boolean) for that. EMI and REI index from the client's synced recipes and have no such gap. Each provider logs a one-shot index line on the first read — `JEI index: …` / `REI index: …` — which makes the difference visible in the log.

### `minecheck.client.isInWorld() → boolean`

True when the client is currently in a world (not on the title screen).

### `minecheck.client.isOnTitleScreen() → boolean`

True when the client is at the title screen.

---

## Plugin API (for other mods)

Minecheck is extensible: another mod can add its own script actions and wait conditions. The contract lives in `platform-api` (`net.minecheck.platform.api.plugin`) and is **plain Java** — no LuaJ type crosses it, so a plugin never compiles against LuaJ.

### Discovery

A plugin implements `MinecheckPlugin` and declares itself as a `ServiceLoader` provider by shipping

```
META-INF/services/net.minecheck.platform.api.plugin.MinecheckPlugin
```

with one implementation class name per line. Discovery is loader-agnostic — the mod jar shares Minecheck's classpath on Fabric, Quilt and Forge, so no per-loader entrypoint or metadata is needed. It runs once per engine start and is best-effort: a provider file that cannot be read, or a plugin whose `register()` throws, is logged (`SEVERE`) and skipped, with anything it had already registered rolled back. One broken third-party mod cannot break a run.

```java
package com.example.mymod;

public final class MyPlugin implements MinecheckPlugin {
  @Override
  public String id() {
    return "mymod";
  }

  @Override
  public void register(MinecheckRegistry registry) {
    registry.action("greet", call -> PluginStep.done("hello " + call.requireString(1)));
  }
}
```

### Registering

| Call | Meaning |
|------|---------|
| `registry.action(name, action)` | `minecheck.<name>(...)` runs the action. |
| `registry.waitCondition(name, cond)` | `minecheck.<name>(...)` yields each tick until `cond` holds, then returns `true` — or `false` after `config.defaultTimeout` seconds. |
| `registry.dedicatedServer()` | `true` on a dedicated server, `false` on a client — branch on it so a client-only plugin registers nothing on a server (and vice versa). |

Names must be valid Lua identifiers (`[A-Za-z_][A-Za-z0-9_]*`) and unique across every plugin; actions and wait conditions share one namespace. A name that collides with a **built-in** action is refused loudly when the engine starts (`SEVERE: … collides with an existing minecheck.<name> — skipped`) and the built-in wins — no third-party mod can silently shadow `minecheck.log` or `minecheck.expect`.

Every registered name is also indexed under its plugin id, as `minecheck.ext.<id>.<name>`. The `minecheck.ext` table always exists (empty when nothing is installed), so a script can index it without a nil guard.

### Actions

`PluginAction.run(call)` runs on the game thread inside the script's coroutine and returns a `PluginStep`:

- `PluginStep.done()` / `PluginStep.done(result)` — finished; `result` is handed to the script.
- `PluginStep.waiting()` — call me again next tick. This is how a plugin waits (for a chunk, an entity, another mod's event) without blocking the game.

Returning `null`, or throwing, becomes a Lua error that fails the run; return `PluginStep.done(errorValue)` instead when the script should decide.

### Arguments

`PluginCall` is 1-based, matching Lua:

| Lua argument | Java value |
|--------------|------------|
| `nil` / absent | `null` (and `isNil(i)` is true) |
| boolean | `Boolean` |
| number | `Double` |
| string | `String` |
| `{1, 2, 3}` (array) | `List<Object>` |
| any other table | `Map<String, Object>` (keys stringified, values converted recursively) |

Read them with `optString`/`optNumber`/`optBool` (with a fallback), `requireString`/`requireNumber` (which raise a Lua error naming the expected type), `tableArg(i)` for the map form, or `arg(i)` for the untyped value.

A `PluginStep.done(result)` value converts back the same way — `Map`/`List`/array become a table, anything else becomes `toString()` — so a plugin's own value class still shows up in the script rather than silently turning into `nil`. The one exception is `java.lang.Long`, which becomes an exact [int64](#64-bit-integers) rather than a `Double` that would round it past 2^53.

### Wait conditions

`PluginWaitCondition.satisfied(call)` is polled once per game tick, with the script's coroutine yielded in between, so a Lua call blocks the script without blocking the game. It runs on the game thread and must not suspend.

A plugin that registered a `ready` wait condition next to the `greet` action above is used from Lua exactly like a built-in — no `ext` lookup needed when the name is unambiguous:

```lua
assert(minecheck.ready(), "mymod never became ready")
local greeting = minecheck.greet("script")
minecheck.log(greeting)
-- the same action through the namespaced index (useful when two plugins claim similar names)
minecheck.log("namespaced: " .. minecheck.ext.mymod.greet("again"))
```

---

## Run result JSON

Every run writes `config/minecheck/run-result.json` when the script finishes (or fails). The Gradle plugin reads this to determine pass/fail:

```json
{
    "script": "coordinator.lua",
    "finished": true,
    "failed": false,
    "expects": [
        { "name": "create world", "ok": true },
        { "name": "rejoin world", "ok": true },
        { "name": "join+leave server", "ok": true }
    ]
}
```

| Field | Type | Description |
|-------|------|-------------|
| `script` | string | Entry script filename. |
| `finished` | bool | `true` if the script ran to the end (or hit a terminal `fail`). |
| `failed` | bool | `true` if `fail` was called or a Lua error occurred. |
| `failureMessage` | string | First failure message (from `fail()`). **Omitted entirely when there is none** — Gson drops nulls, so a passing run has no `failureMessage` key at all. |
| `expects` | array | All recorded expectations, in order, each `{ name, ok }`. |
| `observations` | object | Named values recorded with [`observe`](#minecheckobservename-value--nil), each a string. **Omitted entirely when none were recorded**, so an ordinary run writes exactly the file it wrote before this field existed. |

There is no `passed`/`total` pair in the file: the plugin counts them from `expects` when it reads the result.

### `minecheck.observe(name, value) → nil`

Records a named value into `observations`. An observation is what the run **measured**, not a verdict: numbers and booleans are written in their Lua text form (`4`, `true`), and a later call with the same name replaces the earlier one.

It exists so a suite can compare a whole observation against a committed baseline instead of only asking whether the script's own check passed. The world-handoff suite is the one that uses it: it records the surface height it read, the marker height it placed and whether the marker's chunk had arrived, and the Gradle task compares them against `tests/handoff-baseline.json`. A regression there then fails as "the handoff never reported surfaceY" — pointing at the chunk — rather than as whatever the next assertion happened to say.

```lua
minecheck.observe("surfaceY", SURFACE_Y)
minecheck.observe("markerY", MARKER_Y)
```

The plugin's verdict, in full:

- A run **passes** when `finished == true`, `failed == false`, and every recorded `expect` is `ok`. A run that finished but *lost* an expectation is not green — that is how `PASSED (6/7)` used to slip through.
- A missing `run-result.json` is **always** a failure, including in a suite declared to expect failure: a run that reports nothing has proved nothing.
- When the phase is paired with a server script, that server's result is required too. "Secondary" describes its role in the pairing, not whether its result is checked.
- A suite declared `expectFailure` passes only when the run did not pass (unfinished, failed, **or** a lost expectation), and fails outright when the run genuinely passed.

---

## Coordinators

A coordinator is a multi-phase Lua script that uses a **single long-lived client session** to run several actions in sequence, returning to the title screen between phases via `minecheck.client.disconnect()`. This avoids restarting the client between scenarios — there is no clean-state requirement.

```lua
local function runPhase(name, fn)
    minecheck.log("phase: " .. name)
    local ok, err = pcall(fn)
    minecheck.expect(ok, name)
    if ok then
        local d = minecheck.client.disconnect(30)
        minecheck.expect(d, name .. " (back to title)")
    else
        minecheck.log("phase failed: " .. tostring(err), "error")
        return false
    end
    return true
end

-- Phase A: create a world, leave it
runPhase("create world", function()
    local c = minecheck.client.createWorld({ name = "minecheck_world" })
    if not c then minecheck.fail("createWorld failed") end
end)

-- Phase B: rejoin the saved world, leave it
runPhase("rejoin world", function()
    local j = minecheck.client.joinLocalWorld("minecheck_world", 300)
    if not j then minecheck.fail("joinLocalWorld failed") end
end)

-- Phase C: join the parallel dedicated server, leave it
runPhase("join+leave server", function()
    local j = minecheck.client.joinServer("localhost:25565", 300)
    if not j then minecheck.fail("joinServer failed") end
end)

minecheck.client.quit()  -- shut down once all phases are done
```

Key points:

- **`disconnect` not `quit`** between phases — `quit` shuts down the process.
- **`pcall` around each phase** — a failing phase is recorded and skipped; the next phase continues.
- **One process, one session** — no restart overhead; the title screen is the only clean-state boundary.

### `minecheck.runScript(name) → boolean`

**Both sides.** Runs another script from the same `minecheck/scripts` directory, in this session and
in the caller's globals, and returns `true` when it finishes. A coordinator uses it to compose phases
that live in their own files instead of inlining them:

```lua
local function phase(name)
    minecheck.log("phase: " .. name)
    minecheck.runScript(name)
end

phase("beacon-client.lua")
phase("query-client.lua")
minecheck.client.quit()
```

While a phase runs, `_G.MINECHECK_PHASE` holds its file name (it is `nil` in a top-level run), which
is how one script can serve both as a suite of its own and as a phase:

```lua
local phase = _G.MINECHECK_PHASE ~= nil

-- A phase does not end the session it is running inside.
if not phase then
    minecheck.client.leaveWorld(60)
    minecheck.client.quit()
end
```

The phase shares the session: the same world, the same packet channel, the same tick clock, the same
coroutine — so every wait inside it still yields a tick, and state a phase leaves behind (an inventory,
a planted block, a held screen) is there for the next one. It runs in the caller's globals, so a phase
can read a global the coordinator set.

A phase that raises propagates the error to the caller; wrap it in `pcall` to record a failure and
continue. `name` is resolved inside the scripts directory only — a name that climbs out of it is
refused, and a missing file raises rather than silently doing nothing.

---

## Extended harness API

These add-only helpers extend command/chat/log capture, player and entity state, block state and
interactions, screens and widgets, client feedback, semantic recipe-viewer queries, foreign channel
payloads, server registries/resources/reloads and deterministic tick stepping. They are implemented
for every loader and Minecraft version through mapped access to each version's real Minecraft and
loader APIs, so the same script works on Fabric, Quilt, Forge, NeoForge and Legacy Fabric.

### Command, chat and logs

- `minecheck.runCommand(cmd[, options])` / `minecheck.server.runCommandAs(player, cmd[, options])` —
  pass `{ capture = true }` (or `{ as = player }`) to receive `{ success, result, error, output, lines }`
  where each output line is `{ text, role, raw? }`. `minecheck.lastCommandOutput()` returns the most
  recent captured result.
- `minecheck.client.getChat([options])` — recent chat/command feedback lines oldest first.
- `minecheck.client.chat(text)` / `minecheck.chat.send(text)`, `minecheck.client.clearChat()`.
- `minecheck.chat.waitFor(pattern | predicate[, timeout])` — waits for a matching chat line; a string
  is a substring match, `/pattern/` is a regex, and a predicate receives the line table.
- `minecheck.logs.tail(kind[, n])`, `minecheck.logs.find(kind, pattern | predicate)`,
  `minecheck.logs.waitFor(kind, pattern | predicate[, timeout])`, `minecheck.logs.clear(kind)` —
  `kind` selects `client`, `server`, `startup` or a log file under `logs/`. `clear` records the
  current offset so later `waitFor` calls ignore boot noise.

### Player, entity, block and interaction state

- Player queries: `minecheck.client.getInventory()`, `getInventorySlot(index)`,
  `setInventorySlot(index, stack)`, `getHeldItem()`, `setSelectedSlot(index)`, `getEquipment()`,
  `getArmor()`, `getPlayerState()`, `respawn()` and server counterparts `server.getPlayerState(name)`,
  `getPlayerInventory(name)`, `setPlayerInventorySlot(name, index, stack)`,
  `setPlayerSelectedSlot(name, index)`, `give(name, stack[, slot])`, `clearInventory(name)`,
  `killPlayer(name)`, `setGameMode(name, mode)`, `setPlayerPermission(name, level)`,
  `teleport(name, pos[, dimension])`, `addEffect(...)`, `clearEffects(target)`. Stacks use the same
  shape as `getSlot` (`{ id, count, nbt? }` or empty).
- Entity queries/actions: `server.getEntityData(id | uuid | selector | tag)` returns type, UUID,
  position, health, effects, attributes, equipment, tags, item stack for item entities and saved NBT.
  `server.findEntity(target)`, `setEntityNbt(target, nbt)`, `hurtEntity(target, amount[, damageSource])`,
  `healEntity`, `killEntity`, `removeEntity`, `setEquipment(target, slot, stack)` and
  `setAttribute(target, attribute, value)` accept the same targets.
- Block state: `client.getBlockState(pos[, dimension])` / `server.getBlockState(pos[, dimension])`
  returns `{ id, properties, fluid = { id, amount }, light = { block, sky },
  redstone = { power, signal }, nbt? }`, or `nil` when the chunk is not loaded.
  `server.setBlockState(pos, id, properties[, nbt][, replace][, fluidId])` and
  `spawnBlock` accept state properties/fluid; `getBiome(pos[, dimension])`, `listDimensions()` and
  `server.getDimension(id)` cover environment metadata.
- Interaction: `client.useOnBlock(pos[, face][, options])`, `client.useItem([options])`,
  `client.attackBlock(pos[, face][, options])`, `client.breakBlock(pos[, options])`,
  `client.clickSlot(slot, button[, options][, screen])` (shift/ctrl/alt/double/drag/split/swap/throw),
  `client.closeScreen()`, `client.openMenu(menuId[, pos][, entityId])` and
  `server.simulateUse(player, pos, face[, hand[, sneaking]])`. Options accept `hand`, `sneaking`,
  `slot`, `face`, `instant` and `ticks`.

### Screens, widgets, tooltips and feedback

- `minecheck.client.openScreen({ menuId | blockPos | pos | entityId | class })` in addition to the
  existing string shorthand; `client.waitForScreen(id | menuId | predicate[, timeout])`,
  `client.getScreen()` (`{ id, menuId, class, title, widgets, slots }`), `client.getWidgets()`,
  `client.findWidget({ label | type | text | predicate })`, `client.clickWidget(widgetOrId[, button])`,
  `client.setWidgetText(widgetOrId, text)`.
- `client.getTooltip(hoverTarget)` / `getTooltipLines(...)` accept a slot index, a stack shape item
  id, or `{ pos = { x, y, z } }` plus `{ shift = true }` and return normalized tooltip line tables.
- `client.getToasts()`, `client.waitForToast(name | predicate[, timeout])`, `client.getActionBar()`,
  `client.getTitle()`, `client.getDebugInfo()`, `client.getActivePostShader()`,
  `client.getPlayingSounds()`, `client.getSoundEvents()`, `client.playSound(id[, pos][, volume][, pitch])`,
  `client.getParticles()`, `client.countParticles([id][, pos][, radius])`, `client.getAtlasSprites()`,
  `client.hasAtlasSprite(id)`.

### Recipe viewers

`minecheck.client.listCategories([viewerId])`, `listEntries(categoryId[, viewerId])`,
`listRecipes(query[, viewerId])`, `hasRecipe(recipeId[, viewerId])`,
`isRecipeHidden(recipeId[, viewerId])`, `getRecipe(recipeId[, viewerId])`,
`getItemInfo(item[, viewerId])`, `getFluidInfo(fluid[, viewerId])`, `getSubtypes(item[, viewerId])`,
`getGroups([viewerId])`, `isIndexed([viewerId])`, `openCategory(categoryId[, viewerId])`,
`showRecipe(recipeId[, viewerId])` and `waitForViewerIndex([viewerId][, timeout])`. Every semantic
method is also attached to the handle returned by `recipeViewer([viewerId])`, with the viewer id
bound. When no viewer is installed or ready, queries return `false`/`nil`/`{}` gracefully.

### Modded channels

- `minecheck.sendChannelPayload(channel, bytes[, options])` /
  `sendRawPayload(...)` / `sendMalformedPayload(...)` — `options` may carry `{ target = ... }`;
  an explicit target may also be passed as the second argument. Client targets `server`, server
  targets `@a` unless a player name is given. The payload travels through the loader's real channel
  transport (including on 1.21+ typed payloads, where Minecheck registers the channel's payload type
  on demand); `false` only when the connection or named target is unavailable.
- `minecheck.watchPacketChannel(channel[, direction | { direction = ... }])` observes an external
  channel and records raw payloads even without a decoder.
- `minecheck.waitForChannelPacket(channel[, predicate][, timeout])` returns
  `{ channel, direction, phase, bytes, value?, sequence }` (the predicate receives the packet table);
  `minecheck.channelHistory(channel[, limit])` returns recent raw packets in order.

### Server registries, resources and reloads

- `minecheck.registry(registryId[, entryId])` / `server.listRegistry(registryId)` /
  `server.registryEntry(registryId, entryId)`.
- `server.hasResource(packType, id)`, `server.readResource(packType, id)`,
  `server.listResources(packType[, prefix])` where `packType` is `data`/`server` or
  `assets`/`client`.
- `server.recipe(id)`, `server.recipes()`, `server.lootTable(id)`, `server.tags(registry[, tagId])`.
- `server.reloadResources([timeout])`, `server.isReloading()`, `server.waitForReload([timeout])` —
  trigger a reload (or `/reload` fallback) and wait until the server finishes.

### Tick barriers and synchronized stepping

- `server.pauseTicks()`, `server.stepTicks(ticks[, timeout])`, `server.resumeTicks()`,
  `server.ownTickClock([enabled])` are explicit aliases for the dedicated server process; matching
  `client.*` aliases exist for integrated worlds.
- `minecheck.waitForTicks(n[, timeout])` waits `n` engine ticks (or the live server tick clock when
  present) and returns a boolean; `minecheck.stepUntil(condition, maxTicks[, timeout])` steps or waits
  one tick at a time until the condition is truthy, returning `true` on success and `false` when the
  budget/timeout runs out.
- `minecheck.harness.pauseTicks()`, `stepTicks(ticks[, timeout])`, `resumeTicks()`,
  `waitForTicks` and `stepUntil` are harness-level aliases; on a side whose server clock is owned by
  another process they log which side is not steppable and return `false` instead of hanging.
  `minecheck.clock` exposes the same helpers as `pause`/`step`/`resume`/`waitForTicks`/`stepUntil`.

---

## Platform notes

| Feature | Fabric | Quilt | Forge | NeoForge |
|---------|--------|-------|-------|----------|
| `joinLocalWorld` | ✅ | ✅ | ✅ | ✅ |
| `createWorld` | ✅ | ✅ | ✅ | ✅ |
| `joinServer` | ✅ with retry | ✅ with retry | ✅ with retry | ✅ with retry |
| `disconnect` | ✅ | ✅ | ✅ | ✅ |
| `quit` | ✅ | ✅ | ✅ | ✅ |
| `runCommand` | ✅ | ✅ | ✅ | ✅ |
| `waitForPlayer` / `waitForPlayerLeave` | ✅ | ✅ | ✅ | ✅ |
| `spawnEntity` / `spawnBlock` / `spawnItemDrop` / `spawnStructure` | ✅ | ✅ | ✅ | ✅ |
| `findEntities` (server) + `findNearbyEntities` (client) | ✅ | ✅ | ✅ | ✅ |
| `openScreen` / `isScreenOpen` / `slotCount` / `getSlot` / `clickGui` / `moveItem` / `typeText` | ✅ | ✅ | ✅ | ✅ |
| `press` / `pressCombination` / `mouse` / `keyPress` / `mousePress` | ✅ | ✅ | ✅ | ✅ |
| `scroll` | ✅ | ✅ | ✅ 1.14.4+ | ✅ |
| `moveMouse` | ✅ | ✅ | ✅ | ✅ |
| `getPlayer` / `look` / `lookAt` / `getTargetBlock` / `getCrosshairBlock` / `getBlock` / `getBlockData` / `groundHeight` / `isChunkLoaded` / `isChunkUnloaded` / `waitForChunk` / `waitForChunkLoaded` / `waitForChunkUnloaded` / `waitForConfigReload` / `isConfigReloading` | ✅ | ✅ | ✅ | ✅ |
| `loadChunk` (server: force-loads a chunk) | ✅ | ✅ | ✅ | ✅ |
| `isModLoaded` | ✅ | ✅ | ✅ | ✅ |
| `recipeViewer` / `getRecipeSlots` / `fillFromRecipe` (soft dep on a viewer) | ✅ EMI, JEI, REI | ✅ EMI | ✅ JEI | ✅ EMI, JEI, REI |
| `watchPacketChannel` (another mod's channel) | ✅ free channels on every version (1.21+ registers the channel's payload type on demand); own channel refused where the loader keeps one handler per channel | ✅ free channels on every version; own channel refused where the loader keeps one handler per channel | ✅ frame tap below the channel (client: clientbound; server: serverbound) | ✅ frame tap below the channel (client: clientbound; server: serverbound) |
| `config` / `side` / `minecraftVersion` / `wait` / `sleepUntil` / `keyPress` / `lookAt` / `mouse` / `pressCombination` / `sendPacketTo` | ✅ | ✅ | ✅ | ✅ |
| Third-party plugins (`minecheck.ext`, `ServiceLoader` discovery) | ✅ | ✅ | ✅ | ✅ |
| Headless client (Xvfb) | ✅ | ✅ | ✅ | ✅ |

Every action in this document is exercised end-to-end by a lifecycle suite on all four loaders — none is only unit-tested. The `test*Input` suite carries the client-side odds and ends (`config`, `side`, `minecraftVersion`, `wait`, `sleepUntil`, `lookAt`, `mouse`, `pressCombination`, `keyPress`, `getCrosshairBlock`, `moveMouse`, 43 expects), and `test*Packet` covers `sendPacketTo`, `watchPacketChannel` and `side`/`config` on the dedicated server (15 client + 17 server expects). A free foreign channel is observable on every loader and version; a channel another mod already owns is observable through the Forge/NeoForge frame tap below the channel, while Fabric/Quilt refuse it because their networking API keeps one handler per channel (the script compares that case against `isModLoaded("forge")` or `isModLoaded("neoforge")`).

All functions share a single implementation in `common/`; loader-specific platform adapters live in each loader module and are selected at boot time.

The `joinServer` retry loop (throttled at 2 s) was added to handle Forge's "server is still starting" rejection during the dedicated-server boot — it retries until the connection is accepted or the timeout expires.
