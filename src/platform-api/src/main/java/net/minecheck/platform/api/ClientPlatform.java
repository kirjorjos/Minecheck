package net.minecheck.platform.api;

/**
 * Client-side operations backed by the running loader's Minecraft client.
 *
 * <p><b>Threading.</b> Script actions run inside a Lua coroutine, which after its first {@code
 * yield} executes on LuaJ's own {@code Coroutine-N} Java thread — <em>not</em> the client (render)
 * thread. Reads are harmless from there, but anything that <em>mutates</em> client state (screens,
 * input, GLFW, the interaction manager) must be dispatched with {@link
 * #runOnClientThread(Runnable)}: a direct call is a real race — Fabric API's dev check logs {@code
 * Attempted to set screen … outside the render thread. This will likely follow a crash!} for the
 * offenders.
 *
 * <p>Join/leave operations initiate an asynchronous state change; the script engine polls {@link
 * #isInWorld()} / {@link #isOnTitleScreen()} (yielding between ticks) until it completes.
 */
public interface ClientPlatform {

  /**
   * Run {@code action} on the client (render) thread — inline when the caller is already on it,
   * otherwise queued for an upcoming client tick. Queued work therefore has <em>not</em> run yet
   * when this returns; callers that need to observe its effect must yield until it is visible (e.g.
   * poll {@link #isScreenOpen(String)} after {@link #openChat(String)}) rather than assume it
   * happened inline. Used by the script engine to route client-mutating actions (see the threading
   * note above).
   */
  default void runOnClientThread(Runnable action) {
    action.run();
  }

  /** Start joining an existing local (singleplayer) world by name. */
  void joinLocalWorld(String worldName);

  /** Create a new world and start it (the client auto-joins once loaded). */
  void createWorld(CreateWorldOptions options);

  /** Start connecting to a multiplayer server ("host" or "host:port"). */
  void joinServer(String address);

  /**
   * True when {@code address} ("host" or "host:port", port defaulting to 25565) currently accepts a
   * TCP connection — i.e. something is listening there.
   *
   * <p>The {@code joinServer} action probes with this before every Minecraft-level connect attempt,
   * because a connect to a closed port is a guaranteed failure and every failed connect leaves the
   * client on a failure screen — on Forge that is exactly the state a retry collides with. A probe
   * costs one short-lived socket: the server sees a connection that never logs in, which it
   * ignores.
   *
   * <p>Kept on the platform (rather than in the scripting layer) so a test client can answer it
   * without a real listening socket.
   */
  default boolean canReachServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        return false;
      }
    }
    if (host.startsWith("[") && host.endsWith("]")) {
      host = host.substring(1, host.length() - 1); // bracketed IPv6 literal
    }
    try (java.net.Socket socket = new java.net.Socket()) {
      socket.connect(new java.net.InetSocketAddress(host, port), 250);
      return true;
    } catch (java.io.IOException | RuntimeException e) {
      return false;
    }
  }

  /** Leave the current world/server and return to the title screen. */
  void leaveWorld();

  /** Shut down the Minecraft client. */
  void quit();

  /** True when a world is loaded and the local player exists. */
  boolean isInWorld();

  /**
   * True when in a world <em>and</em> ready to interact: the player exists, no screen is open (e.g.
   * the vanilla "downloading terrain" screen right after joining) and no overlay is showing.
   * World-entry actions ({@code createWorld} / {@code joinServer} / {@code joinLocalWorld}) wait
   * for this before returning, so scripts can interact immediately afterwards.
   */
  boolean isWorldReady();

  /** True when on the title screen (no world loaded, not connecting). */
  boolean isOnTitleScreen();

  /**
   * True while a server connection attempt is in flight (e.g. the vanilla ConnectScreen is up). The
   * {@code joinServer} action uses this to avoid stacking connect attempts: it only re-initiates
   * after a previous attempt has concluded (failed, returned to a non-connecting screen) — so a
   * slow dedicated server (still generating its world) is retried instead of failing on the first
   * "server is still starting" disconnect.
   *
   * <p>Best-effort: a connection is <em>not</em> over when the connect screen goes away — the login
   * keeps the client without a player for a while afterwards (Forge's registry handshake takes over
   * a second here), and on Forge no screen is up for part of that window either.
   */
  default boolean isConnecting() {
    return false;
  }

  /**
   * True when the client holds a live connection to a server but has no player yet — the login has
   * been accepted and is still being finished (the server's registry snapshot applied, the level
   * built). False when not connected at all, and false once in a world.
   *
   * <p>This is the window in which {@link #isConnecting()} is already false while a connect attempt
   * is still in flight, so the {@code joinServer} action treats it as busy instead of starting
   * another attempt on top of it. A screen cannot be used as the signal: the login shows no screen
   * of its own, and what is on screen meanwhile belongs to whatever the client was doing before.
   */
  default boolean isLoggingIn() {
    return false;
  }

  /**
   * True when the client is showing a "could not connect" / "disconnected" screen — the visible end
   * of a connect attempt that failed. Together with {@link #isOnTitleScreen()} this is the only
   * state from which {@code joinServer} starts an attempt, because it is the only state that proves
   * the previous attempt is over.
   */
  default boolean isConnectFailed() {
    return false;
  }

  /**
   * True once the client has finished booting (startup splash / resource reload done) and is safe
   * for script actions. Scripts must not start before this: world-entry actions
   * (createWorld/joinLocalWorld) drive the integrated-server loading screen synchronously and
   * deadlock if the SplashOverlay is still up.
   */
  default boolean isBootComplete() {
    return true;
  }

  /**
   * A number that moves while a world load is progressing, or {@code -1} when there is nothing to
   * watch.
   *
   * <p>This exists so a wait does not have to choose between a budget long enough for the slowest
   * machine and one that reports a real hang promptly: while the value changes, the load is alive
   * and may take as long as it needs; once it has not changed for a while, the load is stuck and
   * the wait can give up immediately. Called every tick from a wait loop; treat it as a fresh poll.
   *
   * <p>Deliberately <em>not</em> specified as a percentage: a 1.18.2 client is told almost nothing
   * about an integrated load until it finishes, so an implementation reports whatever it can
   * actually observe and callers must only compare consecutive samples. {@code -1} means "no
   * signal" (not loading, or this platform cannot see one) and leaves the wait on its plain
   * deadline.
   */
  default float worldLoadProgress() {
    return -1f;
  }

  /**
   * True once world chunk generation has settled and it is safe to leave the current world (e.g.
   * before {@link #leaveWorld()}, so the save captures fully-generated spawn chunks instead of
   * re-generating them on rejoin).
   *
   * <p>Semantics:
   *
   * <ul>
   *   <li><b>Outside a local/integrated world</b> (title screen, connecting to a remote server):
   *       returns {@code true} immediately — not applicable, nothing to wait for. The
   *       implementation logs a console warning so scripts calling it in the wrong place are
   *       obvious.
   *   <li><b>In a local/integrated world</b>: {@code true} once the integrated server's
   *       spawn-region (overworld) chunk generation has no pending work. The client has no
   *       independent chunk generator — it renders the integrated server's output — so the server's
   *       pending-task count is the authoritative "fully generated".
   * </ul>
   *
   * Called on the client (render) thread from the script's wait loop; treat it as a fresh poll
   * every tick.
   */
  default boolean isWorldGenSettled() {
    return true;
  }

  /**
   * Press a key down. {@code key} is either a key binding id (e.g. {@code "key.jump"}) or a key
   * name (e.g. {@code "F3"}); see the Lua action reference for the full resolution rules.
   *
   * <p>Called on the client thread from the script engine. Returns {@code false} (and does nothing)
   * if the key could not be resolved.
   */
  boolean keyDown(String key);

  /** Release a key previously pressed with {@link #keyDown(String)}. No-op if unknown. */
  void keyUp(String key);

  /**
   * Press a mouse button down (0 = left, 1 = right, 2 = middle). Returns {@code false} (and does
   * nothing) if the button cannot be dispatched.
   */
  boolean mouseDown(int button);

  /** Release a mouse button previously pressed with {@link #mouseDown(int)}. */
  void mouseUp(int button);

  /**
   * Scroll the wheel by {@code deltaX}/{@code deltaY} notches. Returns {@code false} when the
   * platform cannot dispatch scroll events.
   */
  default boolean scroll(double deltaY, double deltaX) {
    return ScrollDispatch.dispatch(deltaY, deltaX);
  }

  /**
   * Move the mouse cursor to scaled GUI coordinates ({@code 0..scaledWidth} / {@code
   * 0..scaledHeight}, matching {@link #clickGui(int, double, double)}), routed through the vanilla
   * mouse handler on the client thread so the handler's cursor position, hover state, tooltips and
   * in-world look update as a real cursor move would. Returns {@code false} when no mouse handler
   * is reachable yet.
   */
  default boolean moveMouse(double x, double y) {
    return MouseMoveDispatch.dispatch(x, y);
  }

  /**
   * The local player: name, position (feet block coords), and dimension id. May return {@code null}
   * when not in a world (no player yet).
   */
  PlayerInfo getPlayer();

  /**
   * Set the player's look rotation. Pitch: {@code 90} = straight down, {@code -90} = straight up,
   * {@code 0} = horizon. Yaw: {@code 0} = south, positive toward west (vanilla convention).
   */
  void setLook(float pitch, float yaw);

  /** Point the player at the given world position (eye-to-target). */
  void lookAt(double x, double y, double z);

  /**
   * Raycast from the named entity's eyes along its look direction; returns the block position hit,
   * or {@code null} on a miss or if the entity isn't found. Only the local player is resolvable.
   */
  BlockPosition getTargetBlock(String entityName);

  /**
   * The block the renderer's crosshair is on right now — the target an input click actually acts
   * on. This is <b>not</b> the same as {@link #getTargetBlock(String)}: that raycasts from the
   * entity's current rotation on demand, while this returns the game's own crosshair, which the
   * renderer recomputes once per frame. After a {@link #lookAt(double, double, double)} the two
   * disagree until a frame has been drawn, and a press in that window acts on the stale block — so
   * wait on this before asserting that a click changed the world.
   *
   * <p>Returns {@code null} when the client is not in a world or the crosshair is on nothing.
   */
  BlockPosition getCrosshairBlock();

  /**
   * Query the entities the client currently knows about — the ones the server has synced into our
   * loaded chunks, which is what the local player can actually see and reach (and therefore what is
   * worth aiming at). The client-side counterpart of {@link ServerPlatform#findEntities(String,
   * String)}: same {@link EntityInfo} shape, but filtered by <b>type only</b>.
   *
   * <p><b>Why there is no tag filter here:</b> entity scoreboard tags never reach a client in
   * 1.19.2 — no client or network class calls {@code Entity.addTag} and no packet carries the tag
   * set — so {@link EntityInfo#tags()} is always empty client-side and a tag filter could only ever
   * return nothing. Client-side targeting keys off the entity type instead (or a mod coordinates
   * over Minecheck's packet channel); use {@link ServerPlatform#findEntities(String, String)} when
   * a scoreboard tag is the handle.
   *
   * <p>Returns an immutable list. An unknown type yields an empty list rather than an error, and an
   * empty list (never an error) is returned when the client is not in a world.
   *
   * @param type entity type registry id to filter by (e.g. {@code "minecraft:cow"}), or {@code
   *     null} for every entity the client knows about
   */
  java.util.List<EntityInfo> findNearbyEntities(String type);

  /**
   * Execute a chat/console-style command as the local player (sends a command packet to the
   * connected server or integrated world). Commands that need cheats require the player to be op'd
   * on a dedicated server or the world to have cheats enabled. The result count is not observable
   * client-side; callers should verify effects instead. Throws when not connected to a world.
   */
  void runCommand(String command);

  /**
   * True when this client hosts the world it is in: a local world whose integrated server this
   * process owns. False on a dedicated server (there is no client), on a client joined to a remote
   * server, and outside a world.
   *
   * <p>A test script is written to behave the same either way - the coordinator and the suites send
   * the same commands and exchange the same packets whether the world is hosted here or by a
   * dedicated server - so nothing in the harness branches on this. It is here for a script that has
   * to differ for a reason of its own, and for one that reports which of the two it ran against;
   * {@link #runCommand} in particular means the same thing in both: the command is sent as the
   * local player, and the hosting server is whatever the client is connected to.
   */
  boolean isIntegratedServer();

  /**
   * Right-click (use item on) the block currently under the local player's crosshair. Routes
   * through the vanilla interaction manager directly (the same call the mouse handler makes), so it
   * is independent of cursor/focus state — used to open container GUIs deterministically. No-op
   * when the crosshair is not on a block. Throws when not in a world.
   */
  void useItemOnTarget();

  /**
   * Open the sign editor for the sign block at {@code pos} — the screen a right-click on a placed
   * sign opens. This is requested directly rather than synthesized as a click because the
   * client-side use path does not reach the editor on every version (1.16.5's {@code
   * AbstractSignBlock.onUse} only calls {@code SignBlockEntity.onActivate}, so nothing opens the
   * screen). Saving the text still round-trips through the server, so the block entity's text is
   * what proves the editor did real work. Returns {@code false} when {@code pos} holds no sign.
   * Throws when not in a world.
   */
  boolean openSignEditor(BlockPosition pos);

  /**
   * Click the currently open screen at scaled GUI coordinates ({@code 0..scaledWidth} / {@code
   * 0..scaledHeight}), dispatching {@code mouseClicked} directly to the screen (the same call the
   * mouse handler makes for screens). {@code button}: 0 = left, 1 = right, 2 = middle. Returns
   * {@code true} when a screen was open and the click was routed to it (regardless of whether the
   * screen consumed it), {@code false} when no screen is open.
   */
  boolean clickGui(int button, double x, double y);

  /**
   * Clicks the <em>element</em> with the given id on the open screen, dispatching {@code
   * mouseClicked} to that widget from its own centre.
   *
   * <p>The id is matched against, in order: the widget's label (its displayed text, lower-cased and
   * trimmed — the portable form, since the class name differs per mapping) and the widget's class
   * simple name (e.g. {@code ButtonWidget} on yarn vs {@code Button} on mojmap). {@code index}
   * picks among several matches, 1-based; values below 1 mean the first. Returns {@code false} when
   * no screen is open or nothing matches.
   *
   * <p>Dispatching to the widget itself — rather than through the screen's hit-testing — is what
   * makes this deterministic: the caller named the element, so an overlapping overlay must not
   * swallow the click. Use {@link #clickGui(int, double, double)} to exercise real hit-testing
   * instead.
   */
  boolean clickGuiElement(String elementId, int button, int index);

  /**
   * Send one vanilla container click for the open screen's container (e.g. {@code "pickup"}
   * left-click: pick up the slot's stack, or place the held stack). {@code button}: 0 = left, 1 =
   * right. Action types: {@code "pickup"} (default), {@code "quick_move"}, {@code "swap"}, {@code
   * "clone"}, {@code "throw"}, {@code "quick_craft"}, {@code "pickup_all"}. Returns {@code false}
   * when no container screen is open. The server validates each click against the container's
   * current revision, so callers should let a server round-trip land between dependent clicks.
   */
  boolean clickSlot(int slot, int button, String actionType);

  /**
   * Ask the client to reload its resources — the reload a player triggers with F3+T. Dispatched on
   * the client thread and asynchronous: the reload (and everything registered as a resource-reload
   * listener, e.g. a recipe viewer's index) applies over the following ticks, so callers poll
   * {@link #isResourceReloadSettled()}. Useful for making mods that build their indexes in a reload
   * listener pick up data that was not there when they first started (JEI indexes recipes on world
   * join, before the server's recipe sync has landed).
   */
  void reloadResources();

  /**
   * True when no requested resource reload is still in flight — i.e. the last {@link
   * #reloadResources()} has finished (also true before any request).
   */
  boolean isResourceReloadSettled();

  /**
   * Re-assert the server's time of day on the client's level, once per client tick.
   *
   * <p>The client's clock is <em>not</em> the server's: {@code ClientLevel.tickTime} advances the
   * level's day time every tick, and the server only syncs it about once a second. The drift is
   * invisible to a player (a second of "time" is a fraction of a degree of sun angle) but it is not
   * invisible to a capture: the sky gradient, the sky-light colour and the lightmap that modulates
   * every lit surface are all derived from it, so two captures of the same scene a few ticks apart
   * differ by a rounding step across the whole frame. Pointing the client's clock back at the
   * server's before each frame removes the drift, which makes captures byte-reproducible whether
   * the script froze the clock with {@code gamerule doDaylightCycle false} or let the server's own
   * time stand — and it makes the client's picture what the server says the time is, which is also
   * what a player would see the instant after a sync.
   *
   * <p>Only an <em>integrated</em> server is re-asserted (that is the server this process owns and
   * the one a lifecycle test creates); against a remote server the client's clock is left alone,
   * because there is no authoritative value here to re-assert and stepping a remote world's sky is
   * not this mod's business.
   */
  default void pinClientClock() {}

  /**
   * Draw every frame at a render delta of 1 instead of the wall-clock fraction into the tick.
   *
   * <p>The client renders at {@code previous + (current - previous) * delta}, so that fraction
   * decides the sun angle, the lightmap that modulates every lit pixel, the interpolated view and
   * any animated model in a capture. Even with the clock pinned and the view at rest, two frames of
   * the same scene differ by a level across the picture and by more on the texture edges that
   * straddle a rounding step — which is why a baseline verdict could only ever be a tolerance.
   * Pinning the delta makes the frame a function of the script alone, so the verdict is exact
   * bytes.
   *
   * <p>Applied once; implementations must be idempotent, and may do nothing when the client cannot
   * be reached (no render loop), in which case captures keep the vanilla fraction. Called from the
   * loader entrypoint next to {@link #pinClientClock()}.
   */
  default void pinRenderTickDelta() {}

  /**
   * Pin the render state that vanilla varies by frame (lightmap flicker, camera eye height,
   * vignette) and sync the client's game time with the integrated server. Called once per client
   * tick next to {@link #pinClientClock()}.
   */
  default void pinCaptureState() {
    CaptureStatePins.pin();
  }

  /**
   * Publish a progress sample for the game-window overlay. Called from the script's coroutine
   * thread; the overlay reads the newest sample on the render thread, so this is cheap and never
   * blocks. The default stores it in the shared {@link ProgressState}.
   */
  default void setProgress(ProgressSnapshot snapshot) {
    ProgressState.set(snapshot);
  }

  /**
   * Queue a capture of the client's next rendered frame. The platform schedules the GL readback on
   * the render thread, hands the pixels to its PNG encoder, resolves the output path against the
   * run directory ({@code <run>/screenshots/<name>.png}) and reports progress through the request's
   * state.
   *
   * <p>Never blocks and never captures on the calling thread: this is called once per tick by the
   * {@code captureScreenshot} action while it yields, so a platform that needs another tick (for
   * example to let a chat clear wait for the next drawn frame) simply leaves the request queued and
   * is asked again. A change that has to be in the picture — chat emptied out of the HUD — needs a
   * rendered frame rather than a tick, since the client ticks more than once per frame when it
   * falls behind.
   *
   * <p>The default fails the request rather than doing nothing, so a platform without a screenshot
   * implementation surfaces as a clear Lua error instead of a file that never appears.
   */
  default void requestScreenshot(ScreenshotRequest request) {
    request.fail("screenshots are not supported by this platform");
  }

  /**
   * Capture the client's next rendered frame into memory, without encoding or writing a PNG.
   *
   * <p>The readback, the crop, the downscale and the chat clear are {@link #requestScreenshot}'s;
   * what an in-memory capture skips is the PNG encode, the file write and the frame report. On
   * {@link ScreenshotRequest.State#DONE} the request holds the pixels and their digest instead of a
   * path, which is what a loop asking "did the picture change?" should pay for.
   *
   * <p>The default fails the request rather than doing nothing, so a platform without an in-memory
   * path surfaces as a clear Lua error instead of a capture that never completes.
   */
  default void requestFrame(ScreenshotRequest request) {
    request.fail("in-memory frame capture is not supported by this platform");
  }

  /**
   * Encode and write a frame captured in memory — a request built with {@link
   * ScreenshotRequest#forFrame} — and report its path, size and PNG digest through {@link
   * ScreenshotRequest#succeed}.
   *
   * <p>No framebuffer is read: the pixels <em>are</em> the picture, so the work is the encode and
   * the file, done off the render thread like any other capture.
   *
   * <p>The default fails the request.
   */
  default void writeFrame(ScreenshotRequest request) {
    request.fail("writing an in-memory frame is not supported by this platform");
  }

  /**
   * Open the chat screen on the client thread, dispatched asynchronously (see {@link
   * #runOnClientThread(Runnable)}): the screen is <em>not</em> guaranteed to be up when this
   * returns. {@code mode} is {@code "command"} to pre-fill a leading {@code "/"} (so the text is
   * submitted as a command) or anything else for plain chat. Callers poll {@link
   * #isScreenOpen(String) isScreenOpen("chat")} before typing.
   */
  void openChat(String mode);

  /**
   * Type text into a text input on the client, character by character through the vanilla input
   * path (the same {@code charTyped} call a real keyboard makes). Must be called on the client
   * thread (see {@link #runOnClientThread(Runnable)}). {@code target} selects the destination:
   *
   * <ul>
   *   <li>{@code null}/{@code ""}/{@code "field"}: the open screen's focused text field (its first
   *       text field when none is focused). Returns {@code false} when no screen is open or it has
   *       no text field.
   *   <li>{@code "chat"}: the open chat screen (open it with {@link #openChat(String)} first).
   *   <li>{@code "command"}: the open chat screen, with a leading {@code "/"} prepended when the
   *       field does not already start with one, so the text is submitted as a command.
   * </ul>
   *
   * <p>Text is only typed, never submitted — send it with a key action (e.g. {@code press("enter")}
   * for chat). Returns {@code true} when the characters were dispatched to a text field.
   */
  boolean typeText(String text, String target);

  /**
   * Read the block at integer position {@code pos} from the client world: its registry id and, when
   * the block has one, its block entity NBT. Returns {@code null} when the position is not loaded
   * on the client (the client only knows blocks in chunks the server has sent it), so scripts can
   * tell "air" apart from "not known yet" — poll until the read is non-{@code null} after a
   * server-side change. Throws when not in a world.
   */
  BlockInfo getBlock(BlockPosition pos);

  /**
   * Read the block at integer position {@code pos} from the world this client <b>hosts</b> — the
   * integrated server's own view of it, with the block entity's saved NBT compound — instead of
   * from the copy the client was sent.
   *
   * <p>{@link #getBlock(BlockPosition)} answers from the update tag in the client's world, which is
   * a deliberately partial thing: a block entity's inventory can be in it while its tank contents
   * and stored energy are not. This is the same read a server script gets from {@link
   * ServerPlatform#getBlock(BlockPosition)}, so one fixture can assert the same state on both
   * sides.
   *
   * @return the block and its block entity's save NBT, or {@code null} when this client hosts no
   *     world (a client on somebody else's server owns none of its data), when that position is not
   *     loaded there, or when the position is not in a world at all
   */
  BlockInfo getServerBlock(BlockPosition pos);

  /**
   * The same read scoped to {@code dimension} — a dimension id such as {@code
   * "minecraft:the_nether"}, or {@code null} for the overworld, which is what {@link
   * #getServerBlock(BlockPosition)} reads.
   *
   * <p>This is what a client script uses to read the world it hosts from another dimension: the
   * client's own copy only ever holds the dimension the player is in, so a read of a machine room
   * only has an answer through the hosted server.
   *
   * <p>Default: the unnamed read, so a loader that has not learned to resolve dimensions keeps the
   * overworld answer rather than failing to build.
   *
   * @return the block and its block entity's save NBT, or {@code null} when this client hosts no
   *     world, when that dimension is not loaded, or when the position is not loaded in it
   */
  default BlockInfo getServerBlock(BlockPosition pos, String dimension) {
    return ReflectiveClient.serverBlock(this, pos, dimension);
  }

  /**
   * The y of the first air block above the surface at block column {@code (x, z)}, read from the
   * vanilla {@code MOTION_BLOCKING} heightmap — the height a player standing on that column stands
   * at (one above the top solid layer of the harness's flat world).
   *
   * <p>Returns {@code null} when that column's chunk is not loaded on the client, mirroring {@link
   * #getBlock(BlockPosition)}: the heightmap of a chunk the server has not sent is not a height,
   * and a caller must not read it as one. Throws when not in a world.
   */
  Integer groundHeight(int x, int z);

  /**
   * True when the client holds the chunk at chunk coordinates {@code (chunkX, chunkZ)} — a full
   * chunk the server has sent it, not a placeholder. The precondition for every client-side read at
   * those coordinates: {@link #getBlock(BlockPosition)} and {@link #groundHeight(int, int)} answer
   * {@code null} until this is true.
   *
   * <p>A client cannot ask the server for a chunk (vanilla sends only the chunks inside the
   * player's view distance), so this is a read, not a request: to make a far column arrive, the
   * player has to be near it. There is deliberately no client-side loader — see {@link
   * ServerPlatform#loadChunk(int, int)}.
   */
  boolean isChunkLoaded(int chunkX, int chunkZ);

  /**
   * Whether this side holds the chunk at chunk coordinates {@code (chunkX, chunkZ)} in {@code
   * dimension} (a dimension id such as {@code "minecraft:the_nether"}; {@code null} means the
   * dimension the player is currently in).
   *
   * <p>On a client the current dimension is read from the client world, an integrated server is
   * queried through its world, and a remote dedicated server is queried over the Minecheck channel
   * by the script layer when needed. Returns {@code false} when that dimension is not loaded by
   * this side.
   */
  default boolean isChunkLoaded(int chunkX, int chunkZ, String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return isChunkLoaded(chunkX, chunkZ);
    }
    return ReflectiveClient.isChunkLoaded(this, chunkX, chunkZ, dimension);
  }

  /** Inverse of {@link #isChunkLoaded(int, int)}. */
  default boolean isChunkUnloaded(int chunkX, int chunkZ) {
    return !isChunkLoaded(chunkX, chunkZ);
  }

  /** Inverse of {@link #isChunkLoaded(int, int, String)}. */
  default boolean isChunkUnloaded(int chunkX, int chunkZ, String dimension) {
    return !isChunkLoaded(chunkX, chunkZ, dimension);
  }

  /**
   * The world's daylight time in ticks: {@code 0} is sunrise, {@code 6000} noon, {@code 18000}
   * midnight. {@code null} outside a world. This is the time the client sees, which vanilla keeps
   * in step with the server's.
   */
  Long worldTime();

  /**
   * Sets the world's daylight time so a phase can start from a pinned time instead of from whatever
   * the clock happened to reach. Only a client that hosts the world — one with an integrated server
   * — can do this; on somebody else's server the clock belongs to the other process and the answer
   * is {@code false}.
   */
  boolean setWorldTime(long ticks);

  /**
   * The world's weather as {@code "clear"}, {@code "rain"} or {@code "thunder"}; null outside a
   * world.
   */
  String weather();

  /**
   * Sets the world's weather, with the same ownership rule as {@link #setWorldTime(long)}. {@code
   * false} when this client does not own the world's weather.
   */
  boolean setWeather(String weather);

  /**
   * The saves this client can list, copy and delete — the directory the game writes worlds to.
   *
   * <p>A platform that cannot name the directory answers {@code null}, and the world actions say so
   * instead of guessing at a path.
   */
  default WorldStorage worlds() {
    return null;
  }

  /**
   * The directory of the world this client currently hosts, or {@code null} when it is not in a
   * local world. This is the root a structure block's saved {@code .nbt} file lives under; a client
   * playing on somebody else's server answers {@code null} because the file is on that server.
   */
  default java.nio.file.Path worldDirectory() {
    return null;
  }

  /**
   * The local player's full NBT as SNBT, or {@code null} when there is no local world to read it
   * from. Used by checkpoints; a remote server owns its players and is not readable here.
   */
  default String playerNbt() {
    return null;
  }

  /**
   * Merges the given SNBT back onto the local player. Returns {@code false} when this client does
   * not own a local player (no integrated server) or the NBT could not be parsed.
   */
  default boolean restorePlayerNbt(String snbt) {
    return false;
  }

  /**
   * The gamerules that make a test deterministic, as name to textual value. Empty when this client
   * does not host the world.
   */
  default java.util.Map<String, String> gameRules() {
    return java.util.Map.of();
  }

  /** Sets one gamerule on the hosted world; {@code false} when this client does not own it. */
  default boolean setGameRule(String name, String value) {
    return false;
  }

  /**
   * Places a structure block at {@code (x,y,z)} and configures it directly, without a command. The
   * checkpoint layer uses this where the block entity exists (1.9+); legacy nodes fall back to the
   * compat layer.
   */
  default boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    return false;
  }

  /** Triggers SAVE on the structure block at that position; false when there is no block entity. */
  default boolean saveStructureBlock(int x, int y, int z) {
    return false;
  }

  /** Triggers LOAD on the structure block at that position; false when there is no block entity. */
  default boolean loadStructureBlock(int x, int y, int z) {
    return false;
  }

  /**
   * Captures a region straight through the structure-template API, without placing a block. The
   * returned bytes are a compressed modern structure NBT, the same payload a structure block
   * writes.
   */
  default byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return null;
  }

  /** Places a captured structure payload at {@code (x,y,z)}. */
  default boolean placeStructure(int x, int y, int z, byte[] structure) {
    return false;
  }

  /**
   * True when a screen matching {@code screenId} is currently open. {@code screenId} selects which
   * screen must be open: {@code null}/{@code ""} accepts any container/handled screen, a known id
   * ({@code "inventory"}, {@code "beacon"}, {@code "chest"}, {@code "crafting"}, {@code "furnace"},
   * {@code "sign"}, {@code "chat"}) matches that screen class, and an unknown id never matches.
   */
  boolean isScreenOpen(String screenId);

  /**
   * Slot count of the open screen's container (see {@link #isScreenOpen(String)} for the {@code
   * screenId} rules). Returns 0 when no matching screen is open.
   */
  int slotCount(String screenId);

  /**
   * Read one slot of the open screen's container (see {@link #isScreenOpen(String)} for the {@code
   * screenId} rules). Slots are indexed exactly like the underlying vanilla container ({@code 0} =
   * first slot). Throws {@link IllegalStateException} when no matching screen is open.
   */
  SlotInfo getSlot(int index, String screenId);

  // ---------------------------------------------------------- command, chat and log capture

  /**
   * Execute a command as the local player and return its result with any captured feedback lines.
   * The default keeps the old send-only behaviour and reports an empty capture.
   */
  default CommandResult runCommandCaptured(String command) {
    return ReflectiveClient.runCommandCaptured(this, command);
  }

  /** The most recent chat/command feedback lines known to the client, oldest first. */
  default java.util.List<CommandLine> getChat(int maxLines) {
    return ReflectiveClient.getChat(this, maxLines);
  }

  /** Send a plain chat message as the local player. */
  default boolean sendChatMessage(String text) {
    return ReflectiveClient.sendChatMessage(this, text);
  }

  /** Clear the client's visible chat history. */
  default void clearChat() {
    ReflectiveClient.clearChat(this);
  }

  // ---------------------------------------------------------- player inventory, state and actions

  /** The local player's inventory in the portable slot layout. */
  default InventorySnapshot getInventory() {
    return ReflectiveClient.inventorySnapshot(this);
  }

  /** Read one portable inventory slot (0-based; see {@link InventorySnapshot}). */
  default SlotInfo getInventorySlot(int index) {
    return ReflectiveClient.inventorySlot(this, index);
  }

  /** Put a stack into one portable inventory slot; empty stack clears it. */
  default boolean setInventorySlot(int index, SlotInfo stack) {
    return ReflectiveClient.setInventorySlot(this, index, stack);
  }

  /** The stack currently in the player's main hand. */
  default SlotInfo getHeldItem() {
    return ReflectiveClient.heldItem(this);
  }

  /** Select a hotbar slot (0..8). */
  default boolean setSelectedSlot(int index) {
    return ReflectiveClient.setSelectedSlot(this, index);
  }

  /** Equipment by slot name: mainhand, offhand, head, chest, legs, feet, body. */
  default java.util.Map<String, SlotInfo> getEquipment() {
    return ReflectiveClient.equipment(this, false);
  }

  /** Armor pieces by slot name: head, chest, legs, feet, body. */
  default java.util.Map<String, SlotInfo> getArmor() {
    return ReflectiveClient.equipment(this, true);
  }

  /**
   * The local player's runtime state: health, maxHealth, food, saturation, xp, level, gameMode,
   * abilities, permissionLevel, op, effects, attributes and dimension.
   */
  default java.util.Map<String, Object> getPlayerState() {
    return ReflectiveClient.playerState(this);
  }

  /** Ask the client player to respawn after death. */
  default boolean respawn() {
    return ReflectiveClient.respawn(this);
  }

  // ---------------------------------------------------------- block state and environment

  /** Full block state at a position, including properties, fluid, light and redstone. */
  default BlockStateInfo getBlockState(BlockPosition pos, String dimension) {
    return ReflectiveClient.blockState(this, pos, dimension);
  }

  /** Biome registry id at a position, or {@code null} when unloaded/unavailable. */
  default String getBiome(BlockPosition pos, String dimension) {
    return ReflectiveClient.biome(this, pos, dimension);
  }

  /** The dimensions this side knows about. */
  default java.util.List<String> listDimensions() {
    return ReflectiveClient.dimensions(this);
  }

  // ---------------------------------------------------------- interaction simulation

  /** Use a block at a position with a chosen face/hand/slot/sneak state. */
  default boolean useOnBlock(
      BlockPosition pos, String face, String hand, boolean sneaking, int slot) {
    return ReflectiveClient.useOnBlock(this, pos, face, hand, sneaking, slot);
  }

  /** Use the held item (right click in air) with a chosen hand/slot/sneak state. */
  default boolean useItem(String hand, boolean sneaking, int slot) {
    return ReflectiveClient.useItem(this, hand, sneaking, slot);
  }

  /** Attack a block at a position with a chosen face/hand/slot/sneak state. */
  default boolean attackBlock(
      BlockPosition pos, String face, String hand, boolean sneaking, int slot) {
    return ReflectiveClient.attackBlock(this, pos, face, hand, sneaking, slot);
  }

  /** Break a block at a position, either instantly or through a controlled number of ticks. */
  default boolean breakBlock(BlockPosition pos, boolean instant, int ticks) {
    return ReflectiveClient.breakBlock(this, pos, instant, ticks);
  }

  /** Container click with extra options (shift/ctrl/alt/double/drag/swap/throw). */
  default boolean clickSlot(
      int slot, int button, String actionType, java.util.Map<String, Object> options) {
    String action = actionType == null ? "pickup" : actionType;
    if (options != null) {
      if (Boolean.TRUE.equals(options.get("shift"))) action = "quick_move";
      if (Boolean.TRUE.equals(options.get("double"))) action = "pickup_all";
      if (Boolean.TRUE.equals(options.get("drag")) || Boolean.TRUE.equals(options.get("split")))
        action = "quick_craft";
      if (Boolean.TRUE.equals(options.get("swap"))) action = "swap";
      if (Boolean.TRUE.equals(options.get("throw")) || Boolean.TRUE.equals(options.get("drop")))
        action = "throw";
      if (options.get("action") != null) action = String.valueOf(options.get("action"));
    }
    return clickSlot(slot, button, action);
  }

  /** Close the currently open screen. */
  default boolean closeScreen() {
    return ReflectiveClient.closeScreen(this);
  }

  /** Open a screen/menu identified by a registry menu id, optionally at a block position. */
  default boolean openMenu(String menuId, BlockPosition pos, Integer entityId) {
    return ReflectiveClient.openMenu(this, menuId, pos, entityId);
  }

  // ---------------------------------------------------------- generic screen, widget and tooltip
  // inspection

  /** Describe the currently open screen, or {@code null} when none is open. */
  default ScreenInfo getScreenInfo() {
    return ReflectiveClient.screenInfo(this);
  }

  /** The open screen's widgets in child order. */
  default java.util.List<WidgetInfo> getWidgets() {
    return ReflectiveClient.widgets(this);
  }

  /** Click a widget by its id (label, type or generated id). */
  default boolean clickWidget(String widgetId, int button) {
    return ReflectiveClient.clickWidget(this, widgetId, button);
  }

  /** Set a text field widget's text. */
  default boolean setWidgetText(String widgetId, String text) {
    return ReflectiveClient.setWidgetText(this, widgetId, text);
  }

  /**
   * Read item/block tooltip lines for a hover target. Request keys: {@code pos}, {@code slot},
   * {@code item}, {@code shift}.
   */
  default java.util.List<CommandLine> getTooltip(java.util.Map<String, Object> request) {
    return ReflectiveClient.tooltip(this, request);
  }

  // ---------------------------------------------------------- client feedback and visual state

  /** Currently visible toast notifications. */
  default java.util.List<ToastInfo> getToasts() {
    return ReflectiveClient.toasts(this);
  }

  /** Current action-bar text, or {@code null}. */
  default String getActionBar() {
    return ReflectiveClient.actionBar(this);
  }

  /** Current title/subtitle state, or {@code null}. */
  default TitleInfo getTitle() {
    return ReflectiveClient.title(this);
  }

  /** F3 debug lines currently rendered. */
  default java.util.List<String> getDebugInfo() {
    return ReflectiveClient.debugInfo(this);
  }

  /** Active post-processing shader id, or {@code null}. */
  default String getActivePostShader() {
    return ReflectiveClient.activePostShader(this);
  }

  /** Sounds currently playing on the client. */
  default java.util.List<SoundInfo> getPlayingSounds() {
    return ReflectiveClient.playingSounds(this);
  }

  /** Registered sound event ids known to the client. */
  default java.util.List<String> getSoundEvents() {
    return ReflectiveClient.soundEvents(this);
  }

  /** Play a client-side sound fixture. */
  default boolean playSound(String id, double x, double y, double z, double volume, double pitch) {
    return ReflectiveClient.playSound(this, id, x, y, z, volume, pitch);
  }

  /** Particles currently alive on the client. */
  default java.util.List<ParticleInfo> getParticles() {
    return ReflectiveClient.particles(this);
  }

  /** Atlas sprite ids loaded by the client. */
  default java.util.List<String> getAtlasSprites() {
    return ReflectiveClient.atlasSprites(this);
  }

  /** True when the client has loaded an atlas sprite with that id. */
  default boolean hasAtlasSprite(String id) {
    return ReflectiveClient.hasAtlasSprite(this, id);
  }
}
