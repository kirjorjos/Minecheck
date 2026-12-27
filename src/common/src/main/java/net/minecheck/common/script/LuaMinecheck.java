package net.minecheck.common.script;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongSupplier;
import java.util.logging.Logger;
import net.minecheck.common.checkpoint.Checkpoint;
import net.minecheck.common.checkpoint.CheckpointException;
import net.minecheck.common.checkpoint.CheckpointOps;
import net.minecheck.common.checkpoint.Region;
import net.minecheck.common.config.ConfigData;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.common.live.LiveConnection;
import net.minecheck.common.live.LiveException;
import net.minecheck.common.live.LiveListener;
import net.minecheck.common.net.PacketChannel;
import net.minecheck.common.net.PacketValues;
import net.minecheck.common.tick.TickClock;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.ServerPlatform;
import net.minecheck.platform.api.net.PacketValue;
import net.minecheck.platform.api.net.WireFormatException;
import net.minecheck.platform.api.net.WireReader;
import net.minecheck.platform.api.plugin.PluginCall;
import net.minecheck.platform.api.plugin.PluginStep;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/**
 * Registers the {@code minecheck} Lua API surface (spec: lua-action-reference.md).
 *
 * <p>All actions run on the client thread inside a coroutine (see ScriptEngine). Actions that need
 * to wait suspend the coroutine with {@code globals.yield} and re-check their condition on the next
 * resume; local state (initiated flags, deadlines) survives across yields.
 */
public final class LuaMinecheck {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  /** How long to wait for the client thread to run a dispatched action before giving up on it. */
  private static final long CLIENT_THREAD_TIMEOUT_MS = 5000;

  /** How long to wait for {@code openChat} to put the chat screen up before typing into it. */
  private static final long CHAT_OPEN_TIMEOUT_MS = 5000;

  /**
   * Ceiling on one {@code stepTicks} call. A step releases one semaphore permit per tick, so the
   * count has to fit an int and stay a scene, not a whole test run idling in one call.
   */
  private static final long MAX_STEP_TICKS = 1_000_000L;

  private final Globals globals;
  private final PlatformServices services;
  private final ClientPlatform client;
  private final ServerPlatform server;
  private final ConfigData config;
  private final LongSupplier clock;
  private final ScriptEngine engine;
  private final PacketChannel packets;

  /**
   * Actions and wait conditions registered by third-party plugins (empty when none are present).
   */
  private final PluginRegistry plugins;

  /**
   * The dedicated server this run can start, or {@code null} when the build staged none. One per
   * script run: the process belongs to the run that started it.
   */
  private final net.minecheck.common.server.ServerProcess dedicatedServer =
      net.minecheck.common.server.ServerProcess.fromSystemProperties();

  /** Most recent captured command result, for minecheck.lastCommandOutput(). */
  private volatile net.minecheck.platform.api.CommandResult lastCommandOutput;

  /** Config files written by minecheck.files.write that may trigger a mod reload. */
  private final java.util.Map<Path, ConfigChange> configChanges = new LinkedHashMap<>();

  private static final class ConfigChange {
    final Path path;
    final long writtenAtMs;
    final java.nio.file.attribute.FileTime previousAtime;
    long observedAtMs = -1;

    ConfigChange(Path path, long writtenAtMs, java.nio.file.attribute.FileTime previousAtime) {
      this.path = path;
      this.writtenAtMs = writtenAtMs;
      this.previousAtime = previousAtime;
    }
  }

  /** Shared context for the extended Lua action groups. */
  private LuaApiContext api;

  public LuaMinecheck(
      Globals globals,
      PlatformServices services,
      ConfigData config,
      LongSupplier clock,
      ScriptEngine engine,
      PacketChannel packets,
      PluginRegistry plugins) {
    this.globals = globals;
    this.services = services;
    this.client = services.client();
    this.server = services.server();
    this.config = config;
    this.clock = clock;
    this.engine = engine;
    this.packets = packets;
    this.plugins = plugins;
  }

  /**
   * Installs the namespaces a script sees: {@code minecheck} for the calls that mean the same thing
   * on either side, and {@code minecheck.client} / {@code minecheck.server} for the ones that do
   * not.
   *
   * <p>There is deliberately no flat name for a call that belongs to one side. A client-only call
   * and a server-only call used to sit side by side in one table, so a coordinator that read well
   * on a client could only be discovered to be a server script when it ran - and a world-state call
   * spelled the same way on both sides silently meant the client's copy on one and the server's own
   * state on the next. Each of those now has to name the side it means.
   *
   * <p>Both tables always exist, so {@code minecheck.client} is never nil to test against a
   * boolean. A call the running side does not have raises when it is invoked, from the guard the
   * action already carries; a call that both sides have (the world's clock, a command, a block
   * query) is reachable from either table and answers for the world the process owns.
   */
  public void register() {
    LuaTable minecheck = new LuaTable();
    globals.set("minecheck", minecheck);

    LuaTable clientSide = new LuaTable();
    LuaTable serverSide = new LuaTable();
    minecheck.set("client", clientSide);
    minecheck.set("server", serverSide);

    // World entry / exit (client): the client owns the session it is in, so joining and leaving a
    // world is something only it does. A dedicated server's world is the one it was started with.
    clientSide.set("joinLocalWorld", new JoinLocalWorld());
    clientSide.set("createWorld", new CreateWorld());
    clientSide.set("worldExists", new WorldExists());
    clientSide.set("deleteWorld", new DeleteWorld());
    clientSide.set("joinServer", new JoinServer());
    clientSide.set("leaveWorld", new LeaveWorld());
    clientSide.set("disconnect", new Disconnect());
    clientSide.set("quit", new Quit());
    // A process that dies at the call, for a suite that tests what survives a death.
    clientSide.set("crash", new Crash(false));
    serverSide.set("crash", new Crash(true));

    // Assertions / result reporting (both sides: a result is a result wherever it was measured)
    minecheck.set("expect", new Expect());
    minecheck.set("check", new Check());
    minecheck.set("checkEq", new CheckEq());
    minecheck.set("phase", new Phase());
    minecheck.set("withDeadline", new WithDeadline());
    minecheck.set("manifest", new Manifest());
    minecheck.set("plan", new Plan());
    minecheck.set("setup", new Setup());
    minecheck.set("test", new Test());
    minecheck.set("structureBlock", new StructureBlock());
    LuaTable checkpoint = new LuaTable();
    checkpoint.set("get", new GetCheckpoint());
    LuaTable checkpointMeta = new LuaTable();
    checkpointMeta.set("__call", new DeclareCheckpoint());
    checkpoint.setmetatable(checkpointMeta);
    minecheck.set("checkpoint", checkpoint);
    minecheck.set("observe", new Observe());
    minecheck.set("fail", new Fail());

    // Utilities (both sides)
    minecheck.set("log", new LogAction());
    minecheck.set("sleep", new Sleep());
    minecheck.set("wait", new Wait());
    minecheck.set("waitFor", new WaitFor());
    minecheck.set("sleepUntil", new WaitFor());
    minecheck.set("side", new Side());
    minecheck.set("playerName", new PlayerName());
    minecheck.set("minecraftVersion", new MinecraftVersion());
    minecheck.set("isModLoaded", new IsModLoaded());
    minecheck.set("config", new ConfigView());
    minecheck.set("sha256", new Sha256());

    // World state: the same call answers for the world this process owns - the client's hosted
    // world on a client, the dedicated server's own on a server - so both namespaces carry it and
    // the side a suite is written for is the side it names.
    for (LuaTable side : new LuaTable[] {clientSide, serverSide}) {
      side.set("getWorldTime", new GetWorldTime());
      side.set("setWorldTime", new SetWorldTime());
      side.set("getWeather", new GetWeather());
      side.set("setWeather", new SetWeather());
      side.set("getBlock", new GetBlock());
      side.set("getBlockData", new GetBlockData());
      side.set("groundHeight", new GroundHeight());
      side.set("isChunkLoaded", new IsChunkLoaded());
      side.set("isChunkUnloaded", new IsChunkUnloaded());
      side.set("runCommand", new RunCommand());
      side.set("worldGenSettled", new WorldGenSettled());
    }

    // Client-only state: where this client is, what it is showing, and what it holds.
    clientSide.set("isInWorld", new IsInWorld());
    clientSide.set("isOnTitleScreen", new IsOnTitleScreen());
    clientSide.set("isIntegratedServer", new IsIntegratedServer());
    clientSide.set("getPlayer", new GetPlayer());
    clientSide.set("findNearbyEntities", new FindNearbyEntities());

    // Coordinators: run another staged script as a phase of this same session.
    minecheck.set("runScript", new RunScript());

    // The tick clock: the server this process runs, held and advanced by the script.
    minecheck.set("ownTickClock", new OwnTickClock());
    minecheck.set("pauseTicks", new PauseTicks());
    minecheck.set("stepTicks", new StepTicks());
    minecheck.set("resumeTicks", new ResumeTicks());
    minecheck.set("uncappedTicks", new UncappedTicks());

    // Input actions (client)
    clientSide.set("press", new Press());
    clientSide.set("pressCombination", new PressCombination());
    clientSide.set("mouse", new MouseAction());
    clientSide.set("keyPress", new KeyPress());
    clientSide.set("mousePress", new MousePress());
    clientSide.set("scroll", new Scroll());
    clientSide.set("moveMouse", new MoveMouse());

    // Where the local player is looking (client)
    clientSide.set("look", new Look());
    clientSide.set("lookAt", new LookAt());
    clientSide.set("getTargetBlock", new GetTargetBlock());
    clientSide.set("getCrosshairBlock", new GetCrosshairBlock());

    // GUI / inventory (client)
    clientSide.set("openScreen", new OpenScreen());
    clientSide.set("isScreenOpen", new IsScreenOpen());
    clientSide.set("slotCount", new SlotCount());
    clientSide.set("getSlot", new GetSlot());
    clientSide.set("clickGui", new ClickGui());
    clientSide.set("moveItem", new MoveItem());
    clientSide.set("typeText", new TypeText());
    clientSide.set("reloadResources", new ReloadResources());

    // Screenshots (client)
    clientSide.set("captureScreenshot", new CaptureScreenshot());
    clientSide.set("captureFrame", new CaptureFrame());
    clientSide.set("saveScreenshot", new SaveScreenshot());

    // Recipe viewers (soft dependencies: EMI / JEI / ...) - a client draws the screens these read.
    clientSide.set("recipeViewer", new RecipeViewerInfo());
    clientSide.set("getRecipeSlots", new GetRecipeSlots());
    clientSide.set("fillFromRecipe", new FillFromRecipe());

    // The dedicated server a client launched and drives, and the calls that talk to it.
    clientSide.set("startServer", new StartServer());
    clientSide.set("serverStatus", new ServerStatus());
    clientSide.set("waitForServer", new WaitForServer());
    clientSide.set("stopServer", new StopServer());

    // Chunk state waits and config-reload waits (both sides).
    for (LuaTable side : new LuaTable[] {clientSide, serverSide}) {
      side.set("waitForChunk", new WaitForChunk(false));
      side.set("waitForChunkLoaded", new WaitForChunk(false));
      side.set("waitForChunkUnloaded", new WaitForChunk(true));
      side.set("waitForConfigReload", new WaitForConfigReload());
      side.set("isConfigReloading", new IsConfigReloading());
    }

    // Dedicated-server actions: the world a server owns, and the players and entities in it.
    serverSide.set("loadChunk", new LoadChunk());
    serverSide.set("findEntities", new FindEntities());
    serverSide.set("waitForPlayer", new WaitForPlayer());
    serverSide.set("waitForPlayerLeave", new WaitForPlayerLeave());
    serverSide.set("spawnEntity", new SpawnEntity());
    serverSide.set("spawnBlock", new SpawnBlock());
    serverSide.set("spawnItemDrop", new SpawnItemDrop());
    serverSide.set("spawnStructure", new SpawnStructure());

    // Packets (both sides; the loader supplies the transport)
    minecheck.set("sendPacket", new SendPacket());
    minecheck.set("sendPacketTo", new SendPacketTo());
    minecheck.set("waitForPacket", new WaitForPacket());
    minecheck.set("onPacket", new OnPacket());
    minecheck.set("watchPacketChannel", new WatchPacketChannel());
    minecheck.set("registerPacketDecoder", new RegisterPacketDecoder());
    minecheck.set("bytes", new Bytes());
    minecheck.set("int64", new Int64());
    minecheck.set("reader", new Reader());

    // Files: what a mod left on disk outside the world, relative to this side's game directory.
    LuaTable files = new LuaTable();
    files.set("exists", new FileExists());
    files.set("read", new FileRead());
    files.set("write", new FileWrite());
    files.set("list", new FileList());
    files.set("sha256", new FileSha256());
    files.set("delete", new FileDelete());
    minecheck.set("files", files);

    // Live session: a script-owned loopback socket, plus the builtin served breakpoint on top.
    minecheck.set("listen", new Listen());
    minecheck.set("liveAttach", new LiveAttach());

    // Extended actions: capture, players, entities, block state, interaction, screens, feedback,
    // recipe viewers, channels, server queries and tick stepping.
    api = new LuaApiContext(globals, services, config, clock, engine, packets);
    LuaApiExtensions.register(api, minecheck, clientSide, serverSide);

    // Third-party plugins (registered last so their names can be checked against every built-in):
    // flat minecheck.<name> plus the minecheck.ext[<plugin>][<name>] index.
    minecheck.set("ext", new LuaTable());
    registerPlugins(minecheck);
  }

  // ------------------------------------------------------------ plugin extension points

  /**
   * Exposes registered plugin actions and wait conditions to Lua, both flat as {@code
   * minecheck.<name>} and indexed as {@code minecheck.ext[<pluginId>][<name>]}.
   *
   * <p>A name that collides with a built-in action is skipped with a SEVERE log line rather than
   * shadowing it: no third-party mod may silently replace something a script already relies on.
   * Plugin-vs-plugin collisions are already rejected by {@link PluginRegistry} at registration
   * time.
   */
  private void registerPlugins(LuaTable minecheck) {
    LuaTable ext = minecheck.get("ext").checktable();
    int registered = 0;
    for (PluginRegistry.RegisteredAction action : plugins.actions()) {
      if (!claim(minecheck, action.name(), action.pluginId(), "action")) {
        continue;
      }
      PluginActionFn fn = new PluginActionFn(action);
      minecheck.set(action.name(), fn);
      extFor(ext, action.pluginId()).set(action.name(), fn);
      registered++;
    }
    for (PluginRegistry.RegisteredWait wait : plugins.waits()) {
      if (!claim(minecheck, wait.name(), wait.pluginId(), "wait condition")) {
        continue;
      }
      PluginWaitFn fn = new PluginWaitFn(wait);
      minecheck.set(wait.name(), fn);
      extFor(ext, wait.pluginId()).set(wait.name(), fn);
      registered++;
    }
    if (registered > 0) {
      LOG.info(String.format("Minecheck: %s plugin action(s) registered", registered));
    }
  }

  private static boolean claim(LuaTable minecheck, String name, String pluginId, String kind) {
    if (minecheck.get(name).isnil()) {
      return true;
    }
    LOG.severe(
        String.format(
            "Minecheck: plugin '%s' %s '%s' collides with an existing minecheck.%s — skipped",
            pluginId, kind, name, name));
    return false;
  }

  private static LuaTable extFor(LuaTable ext, String pluginId) {
    LuaValue existing = ext.get(pluginId);
    if (existing.istable()) {
      return existing.checktable();
    }
    LuaTable table = new LuaTable();
    ext.set(pluginId, table);
    return table;
  }

  /**
   * Converts a plugin action's result to Lua. The types the plugin API documents pass through
   * (null/Boolean/Number/String/Map/List/array, converted recursively); any other type becomes
   * {@code toString()}, so a plugin's own value class still shows up in the script rather than
   * silently turning into nil.
   */
  private static LuaValue pluginValueToLua(Object v) {
    if (v == null) {
      return LuaValue.NIL;
    }
    if (v instanceof Boolean b) {
      return LuaValue.valueOf(b);
    }
    if (v instanceof Long l) {
      // A 64-bit value (an NBT long tag, or a long a plugin returned): a double would round it,
      // so it keeps its exact form. int/short/byte/float/double are all exact as doubles.
      return LuaInt64.of(l);
    }
    if (v instanceof Number n) {
      return LuaValue.valueOf(n.doubleValue());
    }
    if (v instanceof String s) {
      return LuaValue.valueOf(s);
    }
    if (v instanceof java.util.Map<?, ?> m) {
      LuaTable t = new LuaTable();
      for (java.util.Map.Entry<?, ?> e : m.entrySet()) {
        t.set(String.valueOf(e.getKey()), pluginValueToLua(e.getValue()));
      }
      return t;
    }
    if (v instanceof java.util.List<?> l) {
      LuaTable t = new LuaTable();
      int i = 1;
      for (Object o : l) {
        t.set(i++, pluginValueToLua(o));
      }
      return t;
    }
    if (v.getClass().isArray()) {
      LuaTable t = new LuaTable();
      int n = java.lang.reflect.Array.getLength(v);
      for (int i = 0; i < n; i++) {
        t.set(i + 1, pluginValueToLua(java.lang.reflect.Array.get(v, i)));
      }
      return t;
    }
    return LuaValue.valueOf(String.valueOf(v));
  }

  // ------------------------------------------------------------ helpers

  private void requireClient() {
    if (client == null) {
      throw new LuaError("client-only function called on dedicated server");
    }
  }

  private void requireServer() {
    if (server == null) {
      throw new LuaError("server-only function called on client");
    }
  }

  /** The saves directory, or a sentence saying why this side has none. */
  private net.minecheck.platform.api.WorldStorage requireWorlds(String action) {
    net.minecheck.platform.api.WorldStorage worlds = services.worldStorage();
    if (worlds == null) {
      throw new LuaError(
          action
              + ": this side has no saves directory — worlds are created, reused and deleted on a"
              + " client, not on a dedicated server");
    }
    return worlds;
  }

  /**
   * Timeout deadline in millis for the optional timeout argument (seconds) at {@code argIndex},
   * defaulting to config.defaultTimeout.
   */
  private long deadline(Varargs args, int argIndex) {
    double seconds =
        argIndex <= args.narg()
            ? args.arg(argIndex).optdouble(config.defaultTimeout())
            : config.defaultTimeout();
    return clock.getAsLong() + (long) (seconds * 1000);
  }

  /**
   * A world-entry wait's budget: the call's timeout as a ceiling, plus a stall window that only
   * arms once the platform's {@link ClientPlatform#worldLoadProgress()} has been seen to move.
   *
   * <p>A ceiling alone cannot tell a slow machine from a stuck load. Size it for the slowest
   * contributor and a real hang sits there for minutes before anyone hears about it; size it for
   * the usual case and a loaded CI runner fails a perfectly healthy run — which is exactly how the
   * Forge client's first world load came to be reported as "createWorld failed" while the server
   * was still preparing spawn. The progress signal closes that gap: while it moves the load is
   * alive and may take as long as it needs, and once it has not moved for {@link #STALL_MILLIS} it
   * is stuck, so the wait gives up at once.
   *
   * <p>The window stays disarmed until the signal moves, so a platform that reports none (or a load
   * that never reports one) keeps plain ceiling behaviour instead of failing early.
   */
  private static final class WaitBudget {
    /** How long a load that has been seen to move may sit still before it counts as stuck. */
    private static final long STALL_MILLIS = 60_000L;

    private final long ceiling;
    private long lastMovement;
    private float lastSignal = Float.NaN;
    private boolean armed;

    WaitBudget(long ceiling, long now) {
      this.ceiling = ceiling;
      this.lastMovement = now;
    }

    /** Feeds one sample; a change means the load moved, which pushes the stall window out. */
    void observe(long now, float signal) {
      if (signal < 0) {
        return;
      }
      if (!Float.isNaN(lastSignal) && signal != lastSignal) {
        armed = true;
        lastMovement = now;
      }
      lastSignal = signal;
    }

    /** True when the wait must stop: the ceiling is past, or a moving load has stalled. */
    boolean expired(long now) {
      return now > ceiling || (armed && now - lastMovement >= STALL_MILLIS);
    }
  }

  /** Converts a platform NBT map (as in {@code SlotInfo}/{@code BlockInfo}) into a Lua table. */
  private static LuaTable nbtToLua(java.util.Map<String, Object> nbt) {
    LuaTable out = new LuaTable();
    for (java.util.Map.Entry<String, Object> e : nbt.entrySet()) {
      out.set(e.getKey(), valueToLua(e.getValue()));
    }
    return out;
  }

  /** Converts one plain Java NBT value (map/list/string/number/boolean) into a Lua value. */
  private static LuaValue valueToLua(Object v) {
    if (v == null) {
      return LuaValue.NIL;
    }
    if (v instanceof String s) {
      return LuaValue.valueOf(s);
    }
    if (v instanceof Boolean b) {
      return LuaValue.valueOf(b);
    }
    if (v instanceof Long l) {
      // A 64-bit value (an NBT long tag, or a long a plugin returned): a double would round it,
      // so it keeps its exact form. int/short/byte/float/double are all exact as doubles.
      return LuaInt64.of(l);
    }
    if (v instanceof Number n) {
      return LuaValue.valueOf(n.doubleValue());
    }
    if (v instanceof java.util.Map<?, ?> m) {
      LuaTable t = new LuaTable();
      for (java.util.Map.Entry<?, ?> e : m.entrySet()) {
        t.set(e.getKey().toString(), valueToLua(e.getValue()));
      }
      return t;
    }
    if (v instanceof java.util.List<?> l) {
      LuaTable t = new LuaTable();
      int i = 1;
      for (Object o : l) {
        t.set(i++, valueToLua(o));
      }
      return t;
    }
    return LuaValue.NIL;
  }

  private static LuaError wrap(String action, RuntimeException e) {
    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    return new LuaError(action + ": " + msg);
  }

  /**
   * A check's label, or {@code null} for "let the caller number it".
   *
   * <p>This deliberately does not use {@code optjstring}: LuaJ's base implementation
   * <em>raises</em> for anything that is not nil/boolean/number/string, and {@code LuaTable} does
   * not override it. Since an int64 is a table, {@code expect(cond, minecheck.int64("5"))} used to
   * abort the whole script with <code>bad argument: String expected, got table</code> — the
   * opposite of that action's documented "never aborts the script". A label that is not text is now
   * reported and the check is numbered instead, so a run always keeps its recorded outcomes.
   */
  private String checkName(LuaValue arg, String action) {
    if (arg.isnil()) {
      return null;
    }
    if (arg.isstring()) {
      // True for numbers as well, which read as their digits — the same as every other string
      // context in Lua.
      return arg.tojstring();
    }
    LOG.warning(
        String.format(
            "Minecheck: %s: a %s is not a check name — using the numbered default instead",
            action, arg.typename()));
    return null;
  }

  /**
   * The label for a check: the caller's text, or {@code "<prefix> #<n>"} where {@code n} is the
   * position the record will take — so {@code check} and {@code expect} number one sequence.
   */
  private String named(LuaValue arg, String prefix) {
    String given = checkName(arg, prefix);
    if (given != null) {
      return given;
    }
    return prefix + " #" + (engine != null ? engine.nextExpectNumber() : 1);
  }

  /**
   * Fails the run and stops the script: the ending {@code minecheck.fail} has, shared so a failing
   * {@code check} ends a run exactly the way the documented escape hatch does.
   */
  private void failAndStop(String message) {
    if (engine != null && (engine.inTest() || engine.inSetup())) {
      engine.markTestFailed(message);
      throw new TestFailure(message);
    }
    if (engine != null) {
      engine.failScript(message);
    }
    // Stop the script regardless: yield forever (never resumed finished).
    while (true) {
      globals.yield(LuaValue.NIL);
    }
  }

  /** Parses a Lua position table {@code { x =, y =, z = }} into an SNBT-safe double array. */
  private static double[] parsePos(LuaValue pos) {
    LuaTable t = pos.checktable();
    double x = t.get("x").checkdouble();
    double y = t.get("y").checkdouble();
    double z = t.get("z").checkdouble();
    return new double[] {x, y, z};
  }

  /**
   * Serializes a Lua table to an SNBT string the platforms' native parsers understand. A table with
   * only string keys becomes a compound {@code {k:v,...}}; a table with integer keys 1..n becomes a
   * list {@code [v1,...]}; empty tables become {@code {}}. Strings are quoted with backslash/quote
   * escaping; numbers become int/long/double literals; booleans become {@code true}/{@code false}.
   * {@code nil} (absent) NBT is serialized as an empty string.
   */
  private static String toSnbt(LuaValue v) {
    if (v.isnil()) {
      return "";
    }
    // Checked before istable(): an int64 is a table, and a long tag must stay an exact 123L
    // literal rather than being serialized as a compound.
    if (v instanceof LuaInt64 i) {
      return i.exactText() + "L";
    }
    if (v.istable()) {
      LuaTable t = v.checktable();
      boolean hasStringKey = false;
      boolean hasAnyKey = false;
      Varargs n = t.next(LuaValue.NIL);
      while (!n.arg1().isnil()) {
        hasAnyKey = true;
        if (n.arg1().isstring() && !n.arg1().isint()) {
          hasStringKey = true;
          break;
        }
        n = t.next(n.arg1());
      }
      if (!hasAnyKey) {
        return "{}";
      }
      if (hasStringKey) {
        StringBuilder sb = new StringBuilder("{");
        n = t.next(LuaValue.NIL);
        boolean first = true;
        while (!n.arg1().isnil()) {
          if (!first) {
            sb.append(',');
          }
          sb.append(snbtKey(n.arg1().checkjstring())).append(':').append(toSnbt(n.arg(2)));
          first = false;
          n = t.next(n.arg1());
        }
        return sb.append('}').toString();
      }
      StringBuilder sb = new StringBuilder("[");
      for (int i = 1; i <= t.length(); i++) {
        if (i > 1) {
          sb.append(',');
        }
        sb.append(toSnbt(t.get(i)));
      }
      return sb.append(']').toString();
    }
    if (v.isboolean()) {
      return v.toboolean() ? "true" : "false";
    }
    if (v.isint()) {
      return Integer.toString(v.toint());
    }
    if (v.islong()) {
      return v.tolong() + "L";
    }
    if (v.isnumber()) {
      double d = v.todouble();
      if (d == Math.floor(d) && !Double.isInfinite(d) && Math.abs(d) < 1e15) {
        return (long) d + "L";
      }
      return Double.toString(d);
    }
    if (v.isstring()) {
      return snbtQuote(v.tojstring());
    }
    throw new LuaError("unsupported NBT value type: " + v.typename());
  }

  /**
   * An NBT key, written bare whenever SNBT can read it that way.
   *
   * <p>A quoted key is not the key it looks like on every line: 1.11's {@code JsonToNBT} reads a
   * quoted name without removing the quotes, so {@code {"NoAI":1b}} stores a tag called {@code
   * "NoAI"} - with the quote characters in the name - and the game's own {@code getBoolean("NoAI")}
   * finds nothing. Every NBT a script passed was silently ignored there because of it: a target
   * spawned with {@code NoAI} still flew, and the knockback resistance meant to hold it still was
   * never applied. These are the keys SNBT reads bare; anything else still needs the quotes.
   */
  private static String snbtKey(String s) {
    boolean bare = !s.isEmpty();
    for (int i = 0; bare && i < s.length(); i++) {
      char c = s.charAt(i);
      bare =
          (c >= 'a' && c <= 'z')
              || (c >= 'A' && c <= 'Z')
              || (c >= '0' && c <= '9')
              || c == '_'
              || c == '-'
              || c == '.'
              || c == '+';
    }
    return bare ? s : snbtQuote(s);
  }

  private static String snbtQuote(String s) {
    StringBuilder sb = new StringBuilder("\"");
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '\\' || c == '"') {
        sb.append('\\').append(c);
      } else {
        sb.append(c);
      }
    }
    return sb.append('"').toString();
  }

  // ------------------------------------------------------------ world entry / exit

  /** minecheck.joinLocalWorld(name, [timeout]) -> boolean */
  private final class JoinLocalWorld extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String name = args.arg1().checkjstring();
      WaitBudget budget = new WaitBudget(deadline(args, 2), clock.getAsLong());
      boolean initiated = false;
      try {
        while (true) {
          if (!initiated) {
            client.joinLocalWorld(name);
            initiated = true;
          }
          if (client.isWorldReady()) {
            return LuaValue.TRUE;
          }
          long now = clock.getAsLong();
          budget.observe(now, client.worldLoadProgress());
          if (budget.expired(now)) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("joinLocalWorld", e);
      }
    }
  }

  /**
   * minecheck.client.createWorld(opts, [timeout]) -> boolean
   *
   * <p>opts: name (default "minecheck_world"), seed (number|string, default 0), gamemode (default
   * "creative"), difficulty (default "normal"), structures (default false), mobSpawning (default
   * false), allowCheats (default true), daylightCycle (default false), weatherCycle (default
   * false), insomnia (default false), datapacks (list of datapack ids to enable), disabledDatapacks
   * (list of datapack ids to disable), features (list of feature flag ids to enable).
   *
   * <p>Deterministic defaults: superflat, no structures, no mob spawning, no daylight/weather
   * cycle, no insomnia — so nothing random can happen (spec §9.3). The client auto-joins once the
   * world is generated; returns true once in-world.
   */
  private final class CreateWorld extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      LuaTable opts = args.arg1().checktable();
      WaitBudget budget = new WaitBudget(deadline(args, 2), clock.getAsLong());
      CreateWorldOptions options = parseOptions(opts);
      // reuse: join the world of that name when it is already on disk rather than create a fresh
      // one over it — the "pay worldgen once" half of a suite that keeps its world between runs.
      net.minecheck.platform.api.WorldStorage worlds = services.worldStorage();
      boolean joinExisting =
          opts.get("reuse").optboolean(false) && worlds != null && worlds.exists(options.name());
      boolean initiated = false;
      try {
        while (true) {
          if (!initiated) {
            if (joinExisting) {
              client.joinLocalWorld(options.name());
            } else {
              client.createWorld(options);
            }
            initiated = true;
          }
          if (client.isWorldReady()) {
            return LuaValue.TRUE;
          }
          long now = clock.getAsLong();
          budget.observe(now, client.worldLoadProgress());
          if (budget.expired(now)) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("createWorld", e);
      }
    }

    private CreateWorldOptions parseOptions(LuaTable opts) {
      String name = opts.get("name").optjstring("minecheck_world");
      long seed = parseSeed(opts.get("seed"));
      String gamemode = opts.get("gamemode").optjstring("creative");
      String difficulty = opts.get("difficulty").optjstring("normal");
      boolean structures = opts.get("structures").optboolean(false);
      boolean mobSpawning = opts.get("mobSpawning").optboolean(false);
      boolean allowCheats = opts.get("allowCheats").optboolean(true);
      boolean daylightCycle = opts.get("daylightCycle").optboolean(false);
      boolean weatherCycle = opts.get("weatherCycle").optboolean(false);
      boolean insomnia = opts.get("insomnia").optboolean(false);
      java.util.List<String> datapacks = parseStringList(opts.get("datapacks"), "datapacks");
      java.util.List<String> disabledDatapacks =
          parseStringList(opts.get("disabledDatapacks"), "disabledDatapacks");
      java.util.List<String> features = parseStringList(opts.get("features"), "features");
      String version = services.minecraftVersion();
      if ((!datapacks.isEmpty() || !disabledDatapacks.isEmpty())
          && !versionAtLeast(version, 1, 16, 4)) {
        throw new LuaError(
            "createWorld: datapacks require Minecraft 1.16.4 or newer (this is " + version + ")");
      }
      if (!features.isEmpty() && !versionAtLeast(version, 1, 19, 3)) {
        throw new LuaError(
            "createWorld: features require Minecraft 1.19.3 or newer (this is " + version + ")");
      }
      return new CreateWorldOptions(
          name,
          seed,
          gamemode,
          difficulty,
          structures,
          mobSpawning,
          allowCheats,
          daylightCycle,
          weatherCycle,
          insomnia,
          datapacks,
          disabledDatapacks,
          features);
    }

    private java.util.List<String> parseStringList(LuaValue value, String field) {
      if (value.isnil()) {
        return java.util.List.of();
      }
      if (!value.istable()) {
        throw new LuaError("createWorld: " + field + " must be a list of strings");
      }
      LuaTable table = value.checktable();
      java.util.List<String> out = new java.util.ArrayList<>();
      for (int i = 1; i <= table.length(); i++) {
        LuaValue entry = table.get(i);
        if (!entry.isstring()) {
          throw new LuaError(
              "createWorld: "
                  + field
                  + " entry "
                  + i
                  + " must be a string, got "
                  + entry.typename());
        }
        out.add(entry.tojstring());
      }
      return java.util.List.copyOf(out);
    }

    private boolean versionAtLeast(String version, int major, int minor, int patch) {
      String[] parts = version.split("\\.");
      try {
        int a = parts.length > 0 ? Integer.parseInt(parts[0]) : 0;
        int b = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        int c = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
        if (a != major) {
          return a > major;
        }
        if (b != minor) {
          return b > minor;
        }
        return c >= patch;
      } catch (NumberFormatException e) {
        return true;
      }
    }

    private long parseSeed(LuaValue v) {
      if (v.isnil()) {
        return 0L;
      }
      if (v.isnumber()) {
        return v.tolong();
      }
      String s = v.tojstring();
      try {
        return Long.parseLong(s.trim());
      } catch (NumberFormatException e) {
        return s.hashCode();
      }
    }
  }

  /**
   * minecheck.client.worldExists(name) -> boolean
   *
   * <p>Client only: whether a world of that name is on disk, so a suite can decide between creating
   * it and {@code createWorld({ name = ..., reuse = true })} joining it.
   */
  private final class WorldExists extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String name = args.arg1().checkjstring();
      return LuaValue.valueOf(requireWorlds("worldExists").exists(name));
    }
  }

  /**
   * minecheck.client.deleteWorld(name) -> boolean
   *
   * <p>Client only, and only with no world open: deleting the save a running integrated server has
   * open is a torn tree, so the action refuses rather than corrupting it. False when there was no
   * such world.
   */
  private final class DeleteWorld extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String name = args.arg1().checkjstring();
      if (client.isInWorld()) {
        throw new LuaError(
            "deleteWorld: leave the world first — deleting a save while its server has it open"
                + " would corrupt it");
      }
      return LuaValue.valueOf(requireWorlds("deleteWorld").delete(name));
    }
  }

  /** minecheck.joinServer(address, [timeout]) -> boolean */
  private final class JoinServer extends VarArgFunction {

    /**
     * How often the address is probed for a listening server while there is nothing to connect to.
     * A closed port costs nothing to detect, and unlike a Minecraft-level attempt it leaves no
     * state behind to fight with.
     */
    private static final long PROBE_INTERVAL_MILLIS = 500L;

    /**
     * Minimum spacing between two Minecraft connect attempts. Generous on purpose: a login that is
     * still completing must never be replaced, and no login takes this long. On Forge there is no
     * observable "login in progress" state to test for — no connect screen, no connection object,
     * and the screen is a stale failure screen — so this interval is what keeps the retry from
     * aborting the attempt it was meant to help.
     */
    private static final long RETRY_INTERVAL_MILLIS = 20_000L;

    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String address = args.arg1().checkjstring();
      long deadline = deadline(args, 2);
      boolean initiated = false;
      boolean portOpen = false;
      long lastAttempt = 0L;
      long lastProbe = 0L;
      try {
        while (true) {
          long now = clock.getAsLong();
          if (client.isWorldReady()) {
            return LuaValue.TRUE;
          }
          // Only ever connect to a port that is actually listening. On Forge the dedicated server
          // does not accept anything until after it logs `Done` (~25 s in), so connecting earlier
          // is a guaranteed failure — and a failed Minecraft connect is exactly the state that used
          // to collide with the attempt that finally got in.
          if (now - lastProbe >= PROBE_INTERVAL_MILLIS) {
            lastProbe = now;
            portOpen = client.canReachServer(address);
          }
          if (portOpen
              && canStartAttempt()
              && (!initiated || now - lastAttempt >= RETRY_INTERVAL_MILLIS)) {
            client.joinServer(address);
            initiated = true;
            lastAttempt = now;
            portOpen = false; // re-probe before the next attempt: the server may have gone away
          }
          if (now > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("joinServer", e);
      }
    }
  }

  /**
   * True only when nothing of the previous attempt is visibly still live, so starting a new one
   * cannot abort a login that is already progressing: not in a world, no connect screen, no
   * logged-in-but-playerless login.
   *
   * <p>Necessary but not sufficient on Forge, which is why it is not the whole guard. During the
   * registry handshake the client has no player, no connect screen and no connection object, so all
   * three read "idle" while a login is a second away from succeeding — a retry fired into that
   * second replaced the login that was about to succeed, which is why the client used to join and
   * be dropped ~1 s later, over and over, while the server's script saw a player arrive and leave.
   * {@link JoinServer#RETRY_INTERVAL_MILLIS} is what keeps the two attempts apart; this only rules
   * out the states that <em>are</em> observable.
   */
  private boolean canStartAttempt() {
    return !client.isInWorld() && !client.isConnecting() && !client.isLoggingIn();
  }

  private final class LeaveWorld extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      long deadline = deadline(args, 1);
      boolean initiated = false;
      try {
        while (true) {
          if (!initiated) {
            client.leaveWorld();
            initiated = true;
          }
          if (!client.isInWorld()) {
            return LuaValue.TRUE;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("leaveWorld", e);
      }
    }
  }

  /**
   * minecheck.client.disconnect([timeout]) -> boolean
   *
   * <p>Coordinator phase terminator: leaves the current world / disconnects from the server and
   * returns to the TITLE SCREEN (not a process quit). Waits until no world is entered; a later
   * world-entry action begins the next phase.
   */
  private final class Disconnect extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      long deadline = deadline(args, 1);
      boolean initiated = false;
      try {
        while (true) {
          if (!initiated) {
            client.leaveWorld();
            initiated = true;
          }
          if (!client.isInWorld()) {
            return LuaValue.TRUE;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("disconnect", e);
      }
    }
  }

  /**
   * minecheck.server.crash([reason]) / minecheck.client.crash([reason]) -> nil
   *
   * <p>Ends a process the way a dying game does, so a suite can test what survives one: the run
   * stops at the call, with a non-zero exit code and no {@code run-result.json} behind it (a run
   * that died has no verdict), after one line a driver can tell from a real crash — {@code
   * Minecheck: intentional crash: <reason>}.
   *
   * <p>{@code minecheck.client.crash} halts the client. {@code minecheck.server.crash} halts a
   * dedicated server running this script, and on a client it kills the dedicated server that client
   * staged and started, so a client-side suite can end a boot before it ever reaches {@code Done} —
   * the shape a boot-recovery mod is tested in.
   *
   * <p>Called after the run has already finished it does nothing: a shutdown in progress is not
   * something to fake a crash over, and a verdict already written stands.
   */
  private final class Crash extends VarArgFunction {
    private final boolean server;

    Crash(boolean server) {
      this.server = server;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String reason = args.optjstring(1, server ? "server" : "client");
      if (engine != null && engine.isFinished()) {
        return LuaValue.NIL;
      }
      if (server && client != null) {
        if (dedicatedServer == null || !dedicatedServer.running()) {
          throw new LuaError(
              "server.crash: this run has no running dedicated server staged; startServer it first");
        }
        crashLine(reason);
        // Forcibly: a boot that is stopped politely would save and shut down cleanly, which is the
        // one thing a crash has to not do.
        dedicatedServer.kill();
        return LuaValue.NIL;
      }
      if (!server && services.dedicatedServer()) {
        throw new LuaError("client-only function called on dedicated server");
      }
      crashLine(reason);
      // halt, not exit: shutdown hooks would run on the way out and could write the verdict that
      // this call exists to leave unwritten.
      Runtime.getRuntime().halt(1);
      return LuaValue.NIL;
    }
  }

  /** The one line that tells an intentional crash apart from a real one. */
  private static void crashLine(String reason) {
    System.out.println("Minecheck: intentional crash: " + reason);
    System.out.flush();
  }

  /** minecheck.quit() -> nil (shuts down the client) */
  private final class Quit extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      client.quit();
      return LuaValue.NIL;
    }
  }

  // ------------------------------------------------------------ assertions / result reporting

  /**
   * minecheck.observe(name, value) -> nil
   *
   * <p>Records a named value into the run result's {@code observations} map, for a suite that
   * compares what the run measured against a committed baseline (e.g. the handoff suite's surface
   * height and marker height). Unlike {@code expect} it carries no verdict: the suite decides what
   * the value must be. Numbers and booleans are written in their Lua text form ({@code 4}, {@code
   * true}); a later call with the same name replaces the earlier value.
   */
  private final class Observe extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      if (engine != null) {
        engine.recordObservation(args.arg1().checkjstring(), args.arg(2).tojstring());
      }
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.expect(cond, name) -> boolean
   *
   * <p>Records a named pass/fail into the run result and returns the boolean so the script can
   * branch on it (if/else style — expect never throws). If {@code name} is omitted it defaults to
   * "expect #&lt;count&gt;".
   */
  private final class Expect extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      boolean ok = args.arg1().toboolean();
      if (engine != null) {
        engine.recordExpect(checkName(args.arg(2), "expect"), ok);
      }
      return LuaValue.valueOf(ok);
    }
  }

  /**
   * minecheck.check(cond[, name]) -> boolean
   *
   * <p>{@code expect} records and carries on; {@code check} records and, when the condition is
   * false, fails the run with the check's label and stops the script. That is the assertion a suite
   * sharing one world wants: the first failure ends the run instead of leaving a half-set-up world
   * behind to produce a cascade of misleading verdicts.
   */
  private final class Check extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      boolean ok = args.arg1().toboolean();
      String name = named(args.arg(2), "check");
      if (engine != null) {
        engine.recordExpect(name, ok);
      }
      if (!ok) {
        failAndStop(name);
      }
      return LuaValue.TRUE;
    }
  }

  /**
   * minecheck.checkEq(actual, expected[, name]) -> boolean
   *
   * <p>{@code check} with the comparison done here, so the verdict reads <code>expected 3, got
   * 4</code> instead of whatever sentence each suite assembled by hand.
   */
  private final class CheckEq extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      LuaValue actual = args.arg1();
      LuaValue expected = args.arg(2);
      // Lua's own equality: numbers by value, strings by content, tables by identity.
      boolean ok = actual.raweq(expected);
      String name = named(args.arg(3), "checkEq");
      if (engine != null) {
        engine.recordExpect(name, ok);
      }
      if (!ok) {
        failAndStop(name + ": expected " + expected.tojstring() + ", got " + actual.tojstring());
      }
      return LuaValue.TRUE;
    }
  }

  /**
   * minecheck.phase{ name =, body =, expectedSeconds =, timeout = } -> boolean
   *
   * <p>Runs {@code body} under a named phase whose total budget is checked once per tick. The
   * per-wait ceiling ({@code config.defaultTimeout}) cannot budget a <em>test</em>, so a phase that
   * is slow because it makes twenty correct waits had no bound of its own; this is that bound, and
   * the phase's name is what an overrun (and every {@code expect} inside it) is reported against.
   *
   * <p>The table form is the only form: a stale positional call fails loudly instead of silently
   * losing the duration the bar needs.
   */
  private final class Phase extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      if (!args.arg1().istable()) {
        throw new LuaError(
            "phase: expected a table { name = ..., body = ..., expectedSeconds = ..., timeout = ... }");
      }
      LuaTable table = args.arg1().checktable();
      String name = table.get("name").checkjstring();
      LuaFunction body = table.get("body").checkfunction();
      double expected = table.get("expectedSeconds").optdouble(0);
      if (expected < 0) {
        throw new LuaError("phase \"" + name + "\": expectedSeconds must not be negative");
      }
      double seconds =
          table.get("timeout").isnumber()
              ? table.get("timeout").todouble()
              : config.defaultTimeout();
      return runPhase(name, expected, seconds, body);
    }
  }

  /** minecheck.manifest{ phases = { { name =, expectedSeconds = }, ... } } */
  private final class Manifest extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      LuaTable table = args.arg1().checktable();
      LuaValue phasesValue = table.get("phases");
      if (!phasesValue.istable()) {
        throw new LuaError("manifest: \"phases\" must be a list");
      }
      LuaTable phases = phasesValue.checktable();
      java.util.List<PhaseSpec> specs = new java.util.ArrayList<>();
      java.util.Set<String> names = new java.util.HashSet<>();
      for (int i = 1; i <= phases.length(); i++) {
        LuaTable entry = phases.get(i).checktable();
        String name = entry.get("name").checkjstring();
        if (name.isBlank()) {
          throw new LuaError("manifest: every phase needs a non-blank name");
        }
        if (!names.add(name)) {
          throw new LuaError("manifest: duplicate phase \"" + name + "\"");
        }
        double expected = entry.get("expectedSeconds").optdouble(0);
        if (expected < 0) {
          throw new LuaError(
              "manifest: phase \"" + name + "\": expectedSeconds must not be negative");
        }
        specs.add(new PhaseSpec(name, expected));
      }
      if (engine != null) {
        engine.setManifest(new PhaseManifest(specs));
      }
      return LuaValue.TRUE;
    }
  }

  /**
   * minecheck.plan{ setup = { { name =, script = }, ... }, tests = { { name =, script =, when =,
   * abortOnFailure = }, ... } }
   */
  private final class Plan extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      if (engine == null) {
        return LuaValue.TRUE;
      }
      LuaTable table = args.arg1().checktable();
      java.util.List<TestSpec> setups = entries(table.get("setup"), true);
      java.util.List<TestSpec> tests = entries(table.get("tests"), false);
      engine.setPlan(new TestPlan(setups, tests));
      return LuaValue.TRUE;
    }

    private java.util.List<TestSpec> entries(LuaValue value, boolean setup) {
      java.util.List<TestSpec> out = new java.util.ArrayList<>();
      if (value.isnil()) {
        return out;
      }
      if (!value.istable()) {
        throw new LuaError("plan: \"" + (setup ? "setup" : "tests") + "\" must be a list");
      }
      LuaTable list = value.checktable();
      for (int i = 1; i <= list.length(); i++) {
        LuaTable entry = list.get(i).checktable();
        String name = entry.get("name").checkjstring();
        String script = entry.get("script").checkjstring();
        if (name.isBlank() || script.isBlank()) {
          throw new LuaError("plan: every entry needs a name and a script");
        }
        LuaValue when = entry.get("when");
        if (!when.isnil()) {
          if (!when.isfunction()) {
            throw new LuaError("plan: \"when\" for \"" + name + "\" must be a function");
          }
          if (!when.checkfunction().call().toboolean()) {
            continue;
          }
        }
        out.add(
            new TestSpec(
                name,
                script,
                setup,
                entry.get("abortOnFailure").toboolean(),
                false,
                entry.get("entry").optjstring(null)));
      }
      return out;
    }
  }

  /** minecheck.setup(name) -> boolean; always runs, even under -Pminecheck.tests. */
  private final class Setup extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      if (engine == null) {
        return LuaValue.TRUE;
      }
      String name = args.checkjstring(1);
      TestSpec spec = engine.plan().setup(name);
      if (spec == null) {
        throw new LuaError("setup: \"" + name + "\" is not in the plan's setup list");
      }
      engine.beginSetup(name);
      PhaseManifest previous = engine.manifest();
      engine.setManifest(new PhaseManifest(java.util.List.of()));
      String message = null;
      try {
        runScriptFile(spec.script());
      } catch (LuaError e) {
        message = e.getMessage();
      } finally {
        engine.setManifest(previous);
        boolean failed = engine.endSetup();
        if (message != null && !failed) {
          engine.markTestFailed(message);
        }
      }
      if (message != null) {
        engine.failScript("setup \"" + name + "\": " + message);
        return LuaValue.FALSE;
      }
      return LuaValue.TRUE;
    }
  }

  /**
   * minecheck.test(name) -> boolean; one script, one bar, one entry restore. A failure is
   * contained: the suite records it and continues with the next selected test.
   */
  private final class Test extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      if (engine == null) {
        return LuaValue.TRUE;
      }
      String name = args.checkjstring(1);
      TestSpec spec = engine.plan().test(name);
      if (spec == null) {
        if (engine.isPlannedTest(name)) {
          return LuaValue
              .TRUE; // selected out by -Pminecheck.tests; the coordinator keeps its shape
        }
        throw new LuaError("test: \"" + name + "\" is not selected or not in the plan");
      }
      if (spec.entry() != null && !checkpoints.containsKey(spec.entry())) {
        engine.failScript(
            "test \""
                + name
                + "\": entry checkpoint \""
                + spec.entry()
                + "\" was not captured; available: "
                + checkpoints.keySet());
        return LuaValue.FALSE;
      }
      engine.beginTest(spec);
      PhaseManifest previous = engine.manifest();
      engine.setManifest(new PhaseManifest(java.util.List.of()));
      String message = null;
      try {
        runScriptFile(spec.script());
      } catch (LuaError e) {
        message = e.getMessage();
        engine.markTestFailed(message);
      } finally {
        engine.setManifest(previous);
      }
      boolean failed = engine.endTest();
      if (failed) {
        engine.noteRunFailure("test \"" + name + "\": " + (message == null ? "failed" : message));
      }
      if (spec.entry() != null) {
        Checkpoint entry = checkpoints.get(spec.entry());
        try {
          if (!entry.apply(ops())) {
            engine.failScript(
                "checkpoint \""
                    + spec.entry()
                    + "\" could not be restored: "
                    + entry.differenceSummary(ops()));
            return LuaValue.FALSE;
          }
        } catch (CheckpointException e) {
          engine.failScript(
              "checkpoint \"" + spec.entry() + "\" could not be restored: " + e.getMessage());
          return LuaValue.FALSE;
        }
      }
      if (failed && spec.abortOnFailure()) {
        engine.failScript("test \"" + name + "\": " + (message == null ? "failed" : message));
      }
      return failed ? LuaValue.FALSE : LuaValue.TRUE;
    }
  }

  /**
   * minecheck.withDeadline(seconds[, name], body) -> boolean
   *
   * <p>The budget on its own, for a caller that already names its work: the name is optional, and
   * without one the enclosing phase's name (or {@code MINECHECK_PHASE}, or {@code "run"}) is what
   * an overrun reports.
   */
  private final class WithDeadline extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      double seconds = args.arg1().checkdouble();
      LuaValue second = args.arg(2);
      String name;
      LuaFunction body;
      if (second.isfunction()) {
        name =
            engine != null && engine.currentPhase() != null ? engine.currentPhase() : phaseLabel();
        body = second.checkfunction();
      } else {
        name = second.optjstring("phase");
        body = args.arg(3).checkfunction();
      }
      return runPhase(name, 0, seconds, body);
    }
  }

  /** The name a budget reports under when the caller gave none: the staged script, or "run". */
  private String phaseLabel() {
    LuaValue staged = globals.get("MINECHECK_PHASE");
    return staged.isstring() ? staged.tojstring() : "run";
  }

  /**
   * Runs a body under a name and a budget. The body is a plain call, like {@code runScript}: a
   * waiting action inside it yields this same coroutine, and the engine notices the overrun at the
   * next tick with the phase still on its stack.
   */
  private Varargs runPhase(String name, double expectedSeconds, double seconds, LuaFunction body) {
    if (seconds <= 0) {
      throw new LuaError("phase \"" + name + "\": the budget must be a positive number of seconds");
    }
    if (engine == null) {
      body.call();
      return LuaValue.TRUE;
    }
    engine.beginPhase(name, expectedSeconds, seconds);
    try {
      body.call();
    } finally {
      engine.endPhase();
    }
    return LuaValue.TRUE;
  }

  // ------------------------------------------------------------ checkpoints / structure blocks

  private final java.util.Map<String, Checkpoint> checkpoints = new LinkedHashMap<>();
  private final AtomicInteger checkpointSequence = new AtomicInteger();

  private CheckpointOps ops() {
    return new Ops();
  }

  /**
   * minecheck.checkpoint{ name, region, entities, player, world } -> checkpoint object
   *
   * <p>Captures immediately and returns the object. Only the keys present are captured and
   * restored; an unknown key is a declaration error so a typo cannot silently capture nothing.
   */
  private final class DeclareCheckpoint extends VarArgFunction {
    private static final java.util.Set<String> KEYS =
        java.util.Set.of("name", "region", "entities", "player", "world");

    @Override
    public Varargs invoke(Varargs args) {
      // A callable table passes itself as the first argument: the declaration is after it.
      LuaValue declaration = args.narg() >= 2 ? args.arg(2) : args.arg1();
      LuaTable table = declaration.checktable();
      requireKeys(table, KEYS, "checkpoint");
      String name = table.get("name").checkjstring();
      LuaValue regionValue = table.get("region");
      Region region = regionValue.isnil() ? null : parseRegion(regionValue);
      boolean entities = table.get("entities").toboolean();
      boolean player = table.get("player").toboolean();
      boolean world = table.get("world").toboolean();
      Checkpoint checkpoint = Checkpoint.capture(name, region, entities, player, world, ops());
      Checkpoint previous = checkpoints.put(name, checkpoint);
      if (previous != null) {
        LOG.warning(
            String.format(
                "Minecheck: checkpoint '%s' declared twice; the newer capture replaced the older"
                    + " one (digest %s)",
                name, checkpoint.digest()));
      }
      LOG.info(
          String.format("Minecheck: checkpoint '%s' captured (%s)", name, checkpoint.digest()));
      return checkpointObject(checkpoint);
    }
  }

  /** minecheck.checkpoint.get(name) -> checkpoint object */
  private final class GetCheckpoint extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String name = args.checkjstring(1);
      Checkpoint checkpoint = checkpoints.get(name);
      if (checkpoint == null) {
        throw new LuaError(
            "checkpoint.get: no checkpoint named \""
                + name
                + "\"; declared: "
                + checkpoints.keySet());
      }
      return checkpointObject(checkpoint);
    }
  }

  /** The Lua object returned by a declaration or lookup. */
  private LuaTable checkpointObject(Checkpoint checkpoint) {
    LuaTable object = new LuaTable();
    object.set("name", new CheckpointMember(checkpoint, "name"));
    object.set("matches", new CheckpointMember(checkpoint, "matches"));
    object.set("apply", new CheckpointMember(checkpoint, "apply"));
    object.set("digest", new CheckpointMember(checkpoint, "digest"));
    return object;
  }

  private final class CheckpointMember extends VarArgFunction {
    private final Checkpoint checkpoint;
    private final String member;

    CheckpointMember(Checkpoint checkpoint, String member) {
      this.checkpoint = checkpoint;
      this.member = member;
    }

    @Override
    public Varargs invoke(Varargs args) {
      switch (member) {
        case "name":
          return LuaValue.valueOf(checkpoint.name());
        case "digest":
          return LuaValue.valueOf(checkpoint.digest());
        case "matches":
          java.util.List<String> differences = checkpoint.differences(ops());
          if (!differences.isEmpty()) {
            LOG.info(
                String.format(
                    "Minecheck: checkpoint '%s' does not match: %s",
                    checkpoint.name(),
                    String.join("; ", differences.subList(0, Math.min(3, differences.size())))));
          }
          return LuaValue.valueOf(differences.isEmpty());
        case "apply":
          try {
            boolean ok = checkpoint.apply(ops());
            if (!ok) {
              LOG.warning(
                  String.format(
                      "Minecheck: checkpoint '%s' still differs after restore: %s",
                      checkpoint.name(), checkpoint.differenceSummary(ops())));
            }
            return LuaValue.valueOf(ok);
          } catch (CheckpointException e) {
            throw new LuaError("checkpoint \"" + checkpoint.name() + "\": " + e.getMessage());
          }
        default:
          return LuaValue.NIL;
      }
    }
  }

  /**
   * minecheck.structureBlock{ pos, size, name, mode, ignoreEntities, showBoundingBox } -> boolean
   *
   * <p>Places and configures a structure block only; checkpoint save/load stays internal. This is
   * the same helper a human uses to author a box, and on a legacy node it goes through the backport
   * block.
   */
  private final class StructureBlock extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      LuaTable table = args.arg1().checktable();
      LuaTable pos = table.get("pos").checktable();
      LuaTable size = table.get("size").checktable();
      int x = pos.get("x").checkint();
      int y = pos.get("y").checkint();
      int z = pos.get("z").checkint();
      int sx = size.get("x").checkint();
      int sy = size.get("y").checkint();
      int sz = size.get("z").checkint();
      Region.of(x, y, z, sx, sy, sz); // validates the 1..48 limit
      String mode = table.get("mode").optjstring("SAVE").toUpperCase(Locale.ROOT);
      if (!java.util.Set.of("SAVE", "LOAD", "CORNER", "DATA").contains(mode)) {
        throw new LuaError("structureBlock: mode must be SAVE, LOAD, CORNER or DATA");
      }
      String name = table.get("name").optjstring("minecheck:structure");
      boolean ignoreEntities = table.get("ignoreEntities").toboolean();
      boolean showBoundingBox = table.get("showBoundingBox").toboolean();
      // Prefer the platform's own placement: a legacy node ships the block and can place it
      // directly, while a 1.9+ node goes through setblock like a human would.
      if (!configureStructure(
          new int[] {x, y, z},
          Region.of(x, y, z, sx, sy, sz),
          name,
          mode,
          ignoreEntities,
          showBoundingBox,
          0)) {
        placeStructureBlock(x, y, z, sx, sy, sz, name, mode, ignoreEntities, showBoundingBox, 0);
      }
      return LuaValue.TRUE;
    }
  }

  private static void requireKeys(LuaTable table, java.util.Set<String> allowed, String action) {
    LuaValue key = LuaValue.NIL;
    while (true) {
      Varargs next = table.next(key);
      key = next.arg1();
      if (key.isnil()) {
        return;
      }
      if (!allowed.contains(key.tojstring())) {
        throw new LuaError(
            action + ": unknown key \"" + key.tojstring() + "\"; allowed: " + allowed);
      }
    }
  }

  /** Parses both region forms: two corners, or an origin and a size. */
  private static Region parseRegion(LuaValue value) {
    LuaTable table = value.checktable();
    LuaValue pos1 = table.get("pos1");
    LuaValue pos2 = table.get("pos2");
    if (!pos1.isnil() || !pos2.isnil()) {
      LuaTable a = pos1.checktable();
      LuaTable b = pos2.checktable();
      return Region.between(
          a.get("x").checkint(),
          a.get("y").checkint(),
          a.get("z").checkint(),
          b.get("x").checkint(),
          b.get("y").checkint(),
          b.get("z").checkint());
    }
    LuaTable origin = table.get("origin").checktable();
    LuaTable size = table.get("size").checktable();
    return Region.of(
        origin.get("x").checkint(),
        origin.get("y").checkint(),
        origin.get("z").checkint(),
        size.get("x").checkint(),
        size.get("y").checkint(),
        size.get("z").checkint());
  }

  /** The implementation handed to {@link Checkpoint}. */
  private final class Ops implements CheckpointOps {
    @Override
    public byte[] captureRegion(Region region, boolean entities) {
      return saveRegion(region, entities);
    }

    @Override
    public void restoreRegion(Region region, boolean entities, byte[] structure) {
      loadRegion(region, entities, structure);
    }

    @Override
    public String playerNbt() {
      return client == null ? null : client.playerNbt();
    }

    @Override
    public boolean restorePlayerNbt(String snbt) {
      return client != null && client.restorePlayerNbt(snbt);
    }

    @Override
    public java.util.Map<String, String> gameRules() {
      return client != null ? client.gameRules() : server.gameRules();
    }

    @Override
    public boolean setGameRule(String name, String value) {
      return client != null ? client.setGameRule(name, value) : server.setGameRule(name, value);
    }

    @Override
    public Long worldTime() {
      return client != null ? client.worldTime() : server.worldTime();
    }

    @Override
    public boolean setWorldTime(long ticks) {
      return client != null ? client.setWorldTime(ticks) : server.setWorldTime(ticks);
    }

    @Override
    public String weather() {
      return client != null ? client.weather() : server.weather();
    }

    @Override
    public boolean setWeather(String weather) {
      return client != null ? client.setWeather(weather) : server.setWeather(weather);
    }

    @Override
    public void settle() {
      sleepTicks(3);
    }
  }

  private void runCheckpointCommand(String command) {
    LOG.info("Minecheck checkpoint command: /" + command);
    if (client != null) {
      client.runCommand(command);
    } else {
      server.runCommand(command);
    }
  }

  private Path checkpointWorldDirectory() {
    Path dir = client != null ? client.worldDirectory() : server.worldDirectory();
    if (dir == null) {
      throw new CheckpointException(
          "this side has no world directory; a checkpoint needs a hosted world");
    }
    return dir;
  }

  private static boolean atLeast113(String version) {
    return atLeast(version, 1, 13);
  }

  private static boolean atLeast(String version, int wantedMajor, int wantedMinor) {
    try {
      String[] parts = version.split("\\.");
      int major = Integer.parseInt(parts[0]);
      int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
      return major > wantedMajor || (major == wantedMajor && minor >= wantedMinor);
    } catch (RuntimeException e) {
      return true;
    }
  }

  /**
   * True from 1.21.6 on: a sign save is only accepted from the player the server let edit the sign,
   * so the harness has to click the block (the block-use path sets that grant) instead of opening
   * the editor client-side. Earlier lines have no such check.
   */
  private static boolean needsSignGrant(String version) {
    try {
      String[] parts = version.split("\\.");
      int major = Integer.parseInt(parts[0]);
      if (major > 1) {
        return true;
      }
      if (major != 1 || parts.length < 2) {
        return false;
      }
      int minor = Integer.parseInt(parts[1]);
      if (minor != 21) {
        return false;
      }
      int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
      return patch >= 6;
    } catch (RuntimeException e) {
      return true;
    }
  }

  private void sleepTicks(int ticks) {
    for (int i = 0; i < ticks; i++) {
      globals.yield(LuaValue.NIL);
    }
  }

  private byte[] saveRegion(Region region, boolean entities) {
    ensureRegionLoaded(region);
    byte[] captured = captureRegionDirect(region, entities);
    if (captured != null) {
      return captured;
    }
    Path root = checkpointWorldDirectory();
    String version = services.minecraftVersion();
    boolean modern = atLeast113(version);
    int id = checkpointSequence.incrementAndGet();
    String name = modern ? "minecheck:cp/" + id : "minecheck_cp_" + id;
    Path file =
        modern
            ? root.resolve("generated/minecheck/structures/cp/" + id + ".nbt")
            : root.resolve("structures/minecheck_cp_" + id + ".nbt");
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      throw new CheckpointException("could not clear the previous structure file " + file, e);
    }
    int[] block = checkpointBlockPosition(region);
    boolean direct = configureStructure(block, region, name, "SAVE", !entities, false, 1);
    if (direct) {
      if (!saveStructure(block)) {
        throw new CheckpointException("the structure block refused to save " + region);
      }
    } else {
      placeStructureBlock(
          block[0],
          block[1],
          block[2],
          region.sizeX(),
          region.sizeY(),
          region.sizeZ(),
          name,
          "SAVE",
          !entities,
          false,
          1);
      runCheckpointCommand(
          "setblock "
              + (block[0] - 1)
              + " "
              + block[1]
              + " "
              + block[2]
              + " minecraft:redstone_block replace");
      sleepTicks(3);
      runCheckpointCommand(
          "setblock "
              + (block[0] - 1)
              + " "
              + block[1]
              + " "
              + block[2]
              + " minecraft:air replace");
    }
    waitForStructure(file);
    runCheckpointCommand(
        "setblock " + block[0] + " " + block[1] + " " + block[2] + " minecraft:air replace");
    try {
      byte[] bytes = Files.readAllBytes(file);
      Files.deleteIfExists(file);
      return bytes;
    } catch (IOException e) {
      throw new CheckpointException("could not read the structure file " + file, e);
    }
  }

  private void loadRegion(Region region, boolean entities, byte[] structure) {
    ensureRegionLoaded(region);
    if (placeRegionDirect(region, structure)) {
      sleepTicks(2);
      return;
    }
    Path root = checkpointWorldDirectory();
    String version = services.minecraftVersion();
    boolean modern = atLeast113(version);
    int id = checkpointSequence.incrementAndGet();
    String name = modern ? "minecheck:cp/" + id : "minecheck_cp_" + id;
    Path file =
        modern
            ? root.resolve("generated/minecheck/structures/cp/" + id + ".nbt")
            : root.resolve("structures/minecheck_cp_" + id + ".nbt");
    try {
      Files.createDirectories(file.getParent());
      Files.copy(
          new java.io.ByteArrayInputStream(structure), file, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      throw new CheckpointException("could not write the structure file " + file, e);
    }
    int[] block = checkpointBlockPosition(region);
    boolean direct = configureStructure(block, region, name, "LOAD", !entities, false, 1);
    if (direct) {
      if (!loadStructure(block)) {
        throw new CheckpointException("the structure block refused to load " + region);
      }
      sleepTicks(4);
    } else {
      placeStructureBlock(
          block[0],
          block[1],
          block[2],
          region.sizeX(),
          region.sizeY(),
          region.sizeZ(),
          name,
          "LOAD",
          !entities,
          false,
          1);
      runCheckpointCommand(
          "setblock "
              + (block[0] - 1)
              + " "
              + block[1]
              + " "
              + block[2]
              + " minecraft:redstone_block replace");
      sleepTicks(3);
      runCheckpointCommand(
          "setblock "
              + (block[0] - 1)
              + " "
              + block[1]
              + " "
              + block[2]
              + " minecraft:air replace");
      sleepTicks(4);
    }
    runCheckpointCommand(
        "setblock " + block[0] + " " + block[1] + " " + block[2] + " minecraft:air replace");
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      LOG.warning("Minecheck: could not delete the transient structure file " + file);
    }
  }

  /** A block just outside the region, with a loaded chunk to stand in. */
  private int[] checkpointBlockPosition(Region region) {
    int[] candidates = {region.minX() - 1, region.maxX() + 1, region.minZ() - 1, region.maxZ() + 1};
    for (int x : candidates) {
      if (chunkLoaded(x >> 4, region.minZ() >> 4)) {
        return new int[] {x, region.minY(), region.minZ()};
      }
    }
    throw new CheckpointException(
        "checkpoint " + region + ": no loaded chunk beside the region for the structure block");
  }

  private void ensureRegionLoaded(Region region) {
    for (int chunkX = region.minX() >> 4; chunkX <= region.maxX() >> 4; chunkX++) {
      for (int chunkZ = region.minZ() >> 4; chunkZ <= region.maxZ() >> 4; chunkZ++) {
        if (!chunkLoaded(chunkX, chunkZ)) {
          throw new CheckpointException(
              "checkpoint region "
                  + region
                  + ": chunk ("
                  + chunkX
                  + ","
                  + chunkZ
                  + ") is not loaded");
        }
      }
    }
  }

  private boolean chunkLoaded(int chunkX, int chunkZ) {
    return client != null
        ? client.isChunkLoaded(chunkX, chunkZ)
        : server.isChunkLoaded(chunkX, chunkZ);
  }

  private byte[] captureRegionDirect(Region region, boolean entities) {
    try {
      return client != null
          ? client.captureStructure(
              region.minX(),
              region.minY(),
              region.minZ(),
              region.sizeX(),
              region.sizeY(),
              region.sizeZ(),
              !entities)
          : server.captureStructure(
              region.minX(),
              region.minY(),
              region.minZ(),
              region.sizeX(),
              region.sizeY(),
              region.sizeZ(),
              !entities);
    } catch (RuntimeException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: direct structure capture failed", e);
      return null;
    }
  }

  private boolean placeRegionDirect(Region region, byte[] structure) {
    try {
      // A structure payload omits air, so without clearing first a block a test added would survive
      // the restore. Air is part of the ideal state. 1.7.10 and 1.8 place through
      // LegacyStructureNbt,
      // which writes the blocks a payload leaves out back out as air; the template everything since
      // applies skips them, so a 1.9 to 1.12 region has to be cleared as well.
      String version = services.minecraftVersion();
      if (atLeast(version, 1, 9)) {
        runCheckpointCommand(
            "fill "
                + region.minX()
                + " "
                + region.minY()
                + " "
                + region.minZ()
                + " "
                + region.maxX()
                + " "
                + region.maxY()
                + " "
                + region.maxZ()
                + " minecraft:air");
        if (atLeast113(version)) {
          sleepTicks(1);
        } else {
          // A legacy client sends the command to its integrated server as a chat packet, so the
          // clear lands a tick or two later: wait for the region to read back clear rather than
          // assuming one tick covered it.
          for (int attempt = 0; attempt < 40 && !regionIsClear(region); attempt++) {
            sleepTicks(1);
          }
        }
      }
      return client != null
          ? client.placeStructure(region.minX(), region.minY(), region.minZ(), structure)
          : server.placeStructure(region.minX(), region.minY(), region.minZ(), structure);
    } catch (RuntimeException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: direct structure placement failed", e);
      return false;
    }
  }

  /** Whether every block in {@code region} reads back as air. */
  private boolean regionIsClear(Region region) {
    if (client == null) {
      return true;
    }
    for (int x = region.minX(); x <= region.maxX(); x++) {
      for (int y = region.minY(); y <= region.maxY(); y++) {
        for (int z = region.minZ(); z <= region.maxZ(); z++) {
          net.minecheck.platform.api.BlockInfo info =
              client.getBlock(new net.minecheck.platform.api.BlockPosition(x, y, z));
          if (info == null || !"minecraft:air".equals(info.id())) {
            return false;
          }
        }
      }
    }
    return true;
  }

  private boolean configureStructure(
      int[] block,
      Region region,
      String name,
      String mode,
      boolean ignoreEntities,
      boolean showBoundingBox,
      int offset) {
    return client != null
        ? client.configureStructureBlock(
            block[0],
            block[1],
            block[2],
            name,
            region.sizeX(),
            region.sizeY(),
            region.sizeZ(),
            offset,
            ignoreEntities,
            mode,
            showBoundingBox)
        : server.configureStructureBlock(
            block[0],
            block[1],
            block[2],
            name,
            region.sizeX(),
            region.sizeY(),
            region.sizeZ(),
            offset,
            ignoreEntities,
            mode,
            showBoundingBox);
  }

  private boolean saveStructure(int[] block) {
    return client != null
        ? client.saveStructureBlock(block[0], block[1], block[2])
        : server.saveStructureBlock(block[0], block[1], block[2]);
  }

  private boolean loadStructure(int[] block) {
    return client != null
        ? client.loadStructureBlock(block[0], block[1], block[2])
        : server.loadStructureBlock(block[0], block[1], block[2]);
  }

  /** Places and configures a structure block; {@code offset} is the structure's offset from it. */
  private void placeStructureBlock(
      int x,
      int y,
      int z,
      int sizeX,
      int sizeY,
      int sizeZ,
      String name,
      String mode,
      boolean ignoreEntities,
      boolean showBoundingBox,
      int offset) {
    boolean modern = atLeast113(services.minecraftVersion());
    String nbt =
        "{id:\"minecraft:structure_block\",name:\""
            + name.replace("\\", "\\\\").replace("\"", "\\\"")
            + "\",mode:\""
            + mode
            + "\",author:\"Minecheck\",posX:"
            + offset
            + ",posY:0,posZ:0,sizeX:"
            + sizeX
            + ",sizeY:"
            + sizeY
            + ",sizeZ:"
            + sizeZ
            + ",ignoreEntities:"
            + (ignoreEntities ? "1b" : "0b")
            + ",showboundingbox:"
            + (showBoundingBox ? "1b" : "0b")
            + ",powered:0b}";
    if (modern) {
      runCheckpointCommand(
          "setblock "
              + x
              + " "
              + y
              + " "
              + z
              + " minecraft:structure_block[mode="
              + mode.toLowerCase(Locale.ROOT)
              + "]"
              + nbt
              + " replace");
    } else {
      int data =
          switch (mode) {
            case "LOAD" -> 1;
            case "CORNER" -> 2;
            case "DATA" -> 3;
            default -> 0;
          };
      runCheckpointCommand(
          "setblock "
              + x
              + " "
              + y
              + " "
              + z
              + " minecraft:structure_block "
              + data
              + " replace "
              + nbt);
    }
  }

  private void waitForStructure(Path file) {
    long deadline = System.currentTimeMillis() + 8000L;
    LOG.info("Minecheck checkpoint waiting for structure file: " + file);
    while (!Files.isRegularFile(file)) {
      if (System.currentTimeMillis() > deadline) {
        throw new CheckpointException(
            "the structure block produced no file at " + file + " within 8s");
      }
      sleepTicks(1);
    }
  }

  /**
   * minecheck.fail(message) -> nil
   *
   * <p>Unconditionally fails the run with the given message and stops the script. Used as the
   * escape hatch after {@code expect} returns false, when the script logic decides it cannot
   * continue.
   */
  private final class Fail extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      failAndStop(args.optjstring(1, "minecheck.fail called"));
      return LuaValue.NIL;
    }
  }

  // ------------------------------------------------------------ input (client)

  /**
   * Shared hold loop for input actions. Presses {@code press} (a boolean-returning platform
   * callback) down, then:
   *
   * <ul>
   *   <li>no {@code hold} and no {@code until} — releases on the next tick (a tap);
   *   <li>{@code hold} only — releases once the given number of seconds have elapsed, but never in
   *       the same client tick it was pressed in;
   *   <li>{@code until} — polls the Lua predicate each tick and releases when it returns truthy
   *       (bounded by {@code hold} if given, otherwise {@code config.defaultTimeout});
   *   <li>both — releases on whichever comes first.
   * </ul>
   *
   * Returns {@code { pressed = bool, held = bool, released = "timeout"|"cond"|nil }} — {@code held}
   * is true when the key was actually pressed down, {@code released} reports why the hold ended
   * (nil for a tap, "timeout" when the deadline elapsed, "cond" when the predicate fired).
   */
  private LuaTable holdLoop(
      java.util.function.BooleanSupplier press,
      java.util.function.Consumer<Boolean> setHeld,
      Varargs args) {
    LuaTable result = new LuaTable();
    if (!press.getAsBoolean()) {
      result.set("pressed", LuaValue.FALSE);
      result.set("held", LuaValue.FALSE);
      result.set("released", LuaValue.NIL);
      return result;
    }
    result.set(
        "pressed",
        LuaValue
            .TRUE); // Accept both `press(key, hold, until)` and the shorthand `press(key, until)`.
    LuaValue second = args.narg() >= 2 ? args.arg(2) : LuaValue.NIL;
    LuaValue third = args.narg() >= 3 ? args.arg(3) : LuaValue.NIL;
    double hold = second.isnumber() ? second.todouble() : -1.0;
    LuaFunction until = null;
    if (second.isfunction()) {
      until = second.checkfunction();
    } else if (third.isfunction()) {
      until = third.checkfunction();
    }

    if (hold < 0 && until == null) {
      // Tap: release on the next tick.
      globals.yield(LuaValue.NIL);
      setHeld.accept(true);
      return result;
    }

    double seconds = hold >= 0 ? hold : config.defaultTimeout();
    long deadline = clock.getAsLong() + (long) (seconds * 1000);
    boolean condFired = false;
    do {
      // A hold must span at least one client tick before the release can be dispatched, for the
      // same reason a tap yields first: a down and an up that land inside one client tick are never
      // sampled by the game's movement tick, so the key silently does nothing. Without this, a hold
      // whose deadline has already elapsed (a short hold, or the coroutine being descheduled by a
      // stall) would press and release in the same tick.
      globals.yield(LuaValue.NIL);
      if (until != null && until.call().toboolean()) {
        condFired = true;
        break;
      }
    } while (clock.getAsLong() <= deadline);
    setHeld.accept(condFired);
    result.set("held", LuaValue.valueOf(condFired));
    result.set("released", LuaValue.valueOf(condFired ? "cond" : "timeout"));
    return result;
  }

  /**
   * minecheck.client.press(key, [hold], [until]) -> table
   *
   * <p>Presses a key (binding id like "key.jump" or key name like "F3") down and releases it per
   * the hold/until rules above. See the Lua action reference for the return contract.
   */
  private final class Press extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String key = args.arg1().checkjstring();
      try {
        return holdLoop(() -> client.keyDown(key), held -> client.keyUp(key), args);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("press", e);
      }
    }
  }

  /**
   * minecheck.client.pressCombination(keys, [hold], [until]) -> table
   *
   * <p>As {@code press} but for a table of keys, e.g. {@code { "key.sneak", "key.jump" }}. All keys
   * are pressed down together; if any key fails to resolve, nothing is pressed and {@code pressed =
   * false} is returned.
   */
  private final class PressCombination extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      LuaTable keys = args.arg1().checktable();
      int count = keys.length();
      String[] resolved = new String[count];
      for (int i = 1; i <= count; i++) {
        resolved[i - 1] = keys.get(i).checkjstring();
      }
      try {
        return holdLoop(
            () -> {
              // All-or-nothing, for real: the release below only runs when this lambda returns
              // true, so a key that fails to resolve after earlier keys were already pressed would
              // otherwise leave them held down forever. Roll back what this lambda pressed.
              java.util.List<String> down = new java.util.ArrayList<>(resolved.length);
              for (String key : resolved) {
                if (!client.keyDown(key)) {
                  for (String alreadyDown : down) {
                    client.keyUp(alreadyDown);
                  }
                  return false;
                }
                down.add(key);
              }
              return true;
            },
            held -> {
              for (String key : resolved) {
                client.keyUp(key);
              }
            },
            args);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("pressCombination", e);
      }
    }
  }

  /**
   * minecheck.client.mouse(button, [hold], [until]) -> table
   *
   * <p>Mouse button down/up (0 = left, 1 = right, 2 = middle) with the same hold/until rules as
   * {@code press}.
   */
  private final class MouseAction extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      int button = args.arg1().checkint();
      try {
        return holdLoop(() -> client.mouseDown(button), held -> client.mouseUp(button), args);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("mouse", e);
      }
    }
  }

  /** minecheck.keyPress(key) -> boolean (tap: down + release) */
  private final class KeyPress extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String key = args.arg1().checkjstring();
      try {
        if (!client.keyDown(key)) {
          return LuaValue.FALSE;
        }
        globals.yield(LuaValue.NIL);
        client.keyUp(key);
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("keyPress", e);
      }
    }
  }

  /** minecheck.mousePress(button) -> boolean (tap: down + release) */
  private final class MousePress extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      int button = args.arg1().checkint();
      try {
        if (!client.mouseDown(button)) {
          return LuaValue.FALSE;
        }
        globals.yield(LuaValue.NIL);
        client.mouseUp(button);
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("mousePress", e);
      }
    }
  }

  /** minecheck.client.scroll(deltaY[, deltaX]) -> boolean */
  private final class Scroll extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      double deltaY = args.arg1().checkdouble();
      double deltaX = args.arg(2).isnil() ? 0.0 : args.arg(2).checkdouble();
      try {
        return LuaValue.valueOf(client.scroll(deltaY, deltaX));
      } catch (RuntimeException e) {
        throw wrap("scroll", e);
      }
    }
  }

  /**
   * minecheck.client.moveMouse(x, y) -> boolean
   *
   * <p>Client: moves the cursor to scaled GUI coordinates ({@code 0..scaledWidth} / {@code
   * 0..scaledHeight}, the same space as {@code clickGui}), routed through the vanilla mouse handler
   * on the client thread so hover state, tooltips and in-world look update like a real cursor move.
   */
  private final class MoveMouse extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      double x = args.arg(1).checkdouble();
      double y = args.arg(2).checkdouble();
      try {
        return LuaValue.valueOf(callOnClientThread(() -> client.moveMouse(x, y)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("moveMouse", e);
      }
    }
  }

  /** minecheck.getPlayer() -> table|nil: { name, pos = {x,y,z}, dimension } */
  private final class GetPlayer extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      net.minecheck.platform.api.PlayerInfo info;
      try {
        info = client.getPlayer();
      } catch (RuntimeException e) {
        throw wrap("getPlayer", e);
      }
      if (info == null) {
        return LuaValue.NIL;
      }
      LuaTable pos = new LuaTable();
      pos.set("x", LuaValue.valueOf(info.x()));
      pos.set("y", LuaValue.valueOf(info.y()));
      pos.set("z", LuaValue.valueOf(info.z()));
      LuaTable t = new LuaTable();
      t.set("name", LuaValue.valueOf(info.name()));
      t.set("pos", pos);
      t.set("dimension", LuaValue.valueOf(info.dimension()));
      return t;
    }
  }

  /** minecheck.look(pitch, yaw) -> boolean (90 = straight down) */
  private final class Look extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      float pitch = (float) args.arg1().checkdouble();
      float yaw = (float) args.arg(2).checkdouble();
      try {
        client.setLook(pitch, yaw);
      } catch (RuntimeException e) {
        throw wrap("look", e);
      }
      return LuaValue.TRUE;
    }
  }

  /** minecheck.lookAt(x, y, z) -> boolean */
  private final class LookAt extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      double x = args.arg1().checkdouble();
      double y = args.arg(2).checkdouble();
      double z = args.arg(3).checkdouble();
      try {
        client.lookAt(x, y, z);
      } catch (RuntimeException e) {
        throw wrap("lookAt", e);
      }
      return LuaValue.TRUE;
    }
  }

  /**
   * minecheck.client.getTargetBlock(entity) -> table|nil
   *
   * <p>Raycasts from the given entity's eyes along its look direction (reach 5) and returns the
   * block position hit as {@code { x =, y =, z = }}, or {@code nil} on a miss. Only the local
   * player is resolvable; pass the table returned by {@code minecheck.client.getPlayer()}.
   */
  private final class GetTargetBlock extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      LuaTable entity = args.arg1().checktable();
      String name = entity.get("name").optjstring(null);
      if (name == null) {
        throw new LuaError(
            "getTargetBlock: entity table needs a 'name' field (pass minecheck.getPlayer())");
      }
      net.minecheck.platform.api.BlockPosition pos;
      try {
        pos = client.getTargetBlock(name);
      } catch (RuntimeException e) {
        throw wrap("getTargetBlock", e);
      }
      if (pos == null) {
        return LuaValue.NIL;
      }
      LuaTable t = new LuaTable();
      t.set("x", LuaValue.valueOf(pos.x()));
      t.set("y", LuaValue.valueOf(pos.y()));
      t.set("z", LuaValue.valueOf(pos.z()));
      return t;
    }
  }

  /**
   * minecheck.client.getCrosshairBlock() -> table|nil
   *
   * <p>The block the renderer's crosshair is on — the target a click acts on, which the game
   * refreshes once per frame rather than on demand. Returns {@code { x =, y =, z = }}, or {@code
   * nil} when the crosshair is on nothing or the client is not in a world.
   */
  private final class GetCrosshairBlock extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      net.minecheck.platform.api.BlockPosition pos;
      try {
        pos = client.getCrosshairBlock();
      } catch (RuntimeException e) {
        throw wrap("getCrosshairBlock", e);
      }
      if (pos == null) {
        return LuaValue.NIL;
      }
      LuaTable t = new LuaTable();
      t.set("x", LuaValue.valueOf(pos.x()));
      t.set("y", LuaValue.valueOf(pos.y()));
      t.set("z", LuaValue.valueOf(pos.z()));
      return t;
    }
  }

  /**
   * The optional dimension a block read takes as its second argument: that dimension id, or {@code
   * null} for the overworld. A missing argument and {@code nil} are the same thing to Lua, so a
   * read that does not name a dimension is exactly what it was before there was one.
   */
  private static String dimensionArg(Varargs args) {
    LuaValue value = args.arg(2);
    if (value.isnil()) {
      return null;
    }
    String id = value.checkjstring().trim();
    return id.isEmpty() ? null : id;
  }

  /**
   * minecheck.client.getBlock(pos) -> table|nil
   *
   * <p>Client: reads the block at integer position {@code pos} ({@code { x =, y =, z = }}) from the
   * client world: {@code { id = <registry id>, nbt = <table|nil> }} where {@code nbt} is the block
   * entity's NBT compound ({@code nil} for blocks without one). Returns {@code nil} when that
   * position is not loaded on the client (only chunks the server has sent are known) — poll until
   * it is non-{@code nil} after a server-side change. Raises an error when not in a world.
   *
   * <p>There is no dimension argument here: the client's copy of the world only ever holds the
   * dimension the player is in. For a block outside it, read {@link GetBlockData} with a dimension
   * name.
   */
  private final class GetBlock extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      double[] xyz = parsePos(args.arg1());
      net.minecheck.platform.api.BlockInfo info;
      try {
        info =
            client.getBlock(
                new net.minecheck.platform.api.BlockPosition(
                    (int) Math.floor(xyz[0]), (int) Math.floor(xyz[1]), (int) Math.floor(xyz[2])));
      } catch (RuntimeException e) {
        throw wrap("getBlock", e);
      }
      if (info == null) {
        return LuaValue.NIL;
      }
      LuaTable t = new LuaTable();
      t.set("id", LuaValue.valueOf(info.id()));
      if (info.nbt() != null) {
        t.set("nbt", nbtToLua(info.nbt()));
      }
      return t;
    }
  }

  /**
   * minecheck.client.getBlockData(pos[, dimension]) -> table|nil
   *
   * <p>The <em>server's</em> view of the block at integer position {@code pos} ({@code { x =, y =,
   * z = }}): {@code { id = <registry id>, nbt = <table|nil> }} where {@code nbt} is the block
   * entity's saved NBT compound. A client is only sent a partial update tag — a tank's contents and
   * a machine's stored energy are not in it — so this is the read to assert capability state with,
   * on either side. {@code nil} when the position is not loaded on the server, or when this client
   * hosts no world to read (a client on somebody else's server owns none of its data).
   *
   * <p>{@code dimension} is the dimension id to read in ({@code "minecraft:the_nether"}, or any id
   * the server has loaded, a modded one included): a scene reads a position in the dimension it
   * stands in with {@code minecheck.client.getBlockData(pos,
   * minecheck.client.getPlayer().dimension)}, because a position in another dimension is air to the
   * overworld — same coordinates, different blocks. Omitted or {@code nil} reads the overworld,
   * which is where every position meant before this argument existed. {@code nil} when that
   * dimension is not loaded.
   */
  private final class GetBlockData extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      double[] xyz = parsePos(args.arg1());
      String dimension = dimensionArg(args);
      net.minecheck.platform.api.BlockPosition pos =
          new net.minecheck.platform.api.BlockPosition(
              (int) Math.floor(xyz[0]), (int) Math.floor(xyz[1]), (int) Math.floor(xyz[2]));
      net.minecheck.platform.api.BlockInfo info;
      try {
        if (client != null) {
          info = client.getServerBlock(pos, dimension);
        } else {
          requireServer();
          info = server.getBlock(pos, dimension);
        }
      } catch (RuntimeException e) {
        throw wrap("getBlockData", e);
      }
      if (info == null) {
        return LuaValue.NIL;
      }
      LuaTable t = new LuaTable();
      t.set("id", LuaValue.valueOf(info.id()));
      if (info.nbt() != null) {
        t.set("nbt", nbtToLua(info.nbt()));
      }
      return t;
    }
  }

  /**
   * minecheck.client.groundHeight(x, z) -> integer|nil
   *
   * <p>Both sides: the y of the first air block above the surface at block column {@code (x, z)},
   * from the vanilla {@code MOTION_BLOCKING} heightmap — where a player standing on that column
   * stands. {@code nil} when that column's chunk is not loaded (the client has not been sent it, or
   * the server has not loaded it), so a baked-in surface height is never needed: read the world.
   */
  private final class GroundHeight extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      int x = (int) Math.floor(args.checkdouble(1));
      int z = (int) Math.floor(args.checkdouble(2));
      Integer y;
      try {
        if (client != null) {
          y = client.groundHeight(x, z);
        } else {
          requireServer();
          y = server.groundHeight(x, z);
        }
      } catch (RuntimeException e) {
        throw wrap("groundHeight", e);
      }
      return y == null ? LuaValue.NIL : LuaValue.valueOf(y.intValue());
    }
  }

  /**
   * minecheck.client.isChunkLoaded(chunkX, chunkZ) -> boolean
   *
   * <p>Both sides: whether this side holds that chunk — on the client a chunk the server has sent,
   * on the server one that is loaded (by a nearby player, by {@code loadChunk}, or by an earlier
   * read). The precondition for a read at those coordinates: {@code getBlock} and {@code
   * groundHeight} answer {@code nil} until this is true.
   */
  private final class IsChunkLoaded extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      int chunkX = (int) Math.floor(args.checkdouble(1));
      int chunkZ = (int) Math.floor(args.checkdouble(2));
      String dimension = args.arg(3).type() == LuaValue.TSTRING ? args.arg(3).tojstring() : null;
      boolean loaded;
      try {
        loaded = readChunkLoaded(chunkX, chunkZ, dimension, true);
      } catch (RuntimeException e) {
        throw wrap("isChunkLoaded", e);
      }
      return LuaValue.valueOf(loaded);
    }
  }

  /** minecheck.client.isChunkUnloaded(chunkX, chunkZ[, dimension]) -> boolean */
  private final class IsChunkUnloaded extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      int chunkX = (int) Math.floor(args.checkdouble(1));
      int chunkZ = (int) Math.floor(args.checkdouble(2));
      String dimension = args.arg(3).type() == LuaValue.TSTRING ? args.arg(3).tojstring() : null;
      try {
        return LuaValue.valueOf(!readChunkLoaded(chunkX, chunkZ, dimension, true));
      } catch (RuntimeException e) {
        throw wrap("isChunkUnloaded", e);
      }
    }
  }

  /**
   * Reads chunk state for the script's side, supporting a dimension on both sides. When a client
   * joined a dedicated server and asks about another dimension, the state travels over the
   * Minecheck channel to the server script; with {@code allowAsync} the predicate returns the last
   * known answer while the query is refreshed, otherwise it waits in the caller's yield loop.
   */
  private boolean readChunkLoaded(int chunkX, int chunkZ, String dimension, boolean allowAsync) {
    if (client == null) {
      requireServer();
      return server.isChunkLoaded(chunkX, chunkZ, dimension);
    }
    if (needsRemoteChunkQuery(dimension)) {
      if (engine == null) return false;
      Boolean value = engine.remoteChunkLoadedPredicate(chunkX, chunkZ, dimension);
      return value != null && value;
    }
    return client.isChunkLoaded(chunkX, chunkZ, dimension);
  }

  private boolean needsRemoteChunkQuery(String dimension) {
    if (client == null || dimension == null || dimension.isBlank()) return false;
    try {
      if (client.isIntegratedServer()) return false;
      net.minecheck.platform.api.PlayerInfo player = client.getPlayer();
      if (player == null) return false;
      return !sameDimension(dimension, player.dimension());
    } catch (RuntimeException e) {
      return false;
    }
  }

  private static boolean sameDimension(String a, String b) {
    if (a == null || b == null) return a == b;
    String left = a.trim().toLowerCase(Locale.ROOT);
    String right = b.trim().toLowerCase(Locale.ROOT);
    if (left.startsWith("minecraft:")) left = left.substring("minecraft:".length());
    if (right.startsWith("minecraft:")) right = right.substring("minecraft:".length());
    return left.equals(right);
  }

  /**
   * minecheck.server.loadChunk(chunkX, chunkZ) -> boolean
   *
   * <p>Server only: force-loads that chunk (the ticket {@code forceload add} sets, so it stays
   * loaded) and returns true once it is. Raises on a client, which cannot make the server send it a
   * chunk — vanilla only sends the chunks inside the player's view distance, so a client has to be
   * moved near a column to receive it.
   */
  private final class LoadChunk extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      if (client != null) {
        throw new LuaError(
            "loadChunk is server-only: a client receives only the chunks the server sends around the player");
      }
      requireServer();
      int chunkX = (int) Math.floor(args.checkdouble(1));
      int chunkZ = (int) Math.floor(args.checkdouble(2));
      boolean loaded;
      try {
        loaded = server.loadChunk(chunkX, chunkZ);
      } catch (RuntimeException e) {
        throw wrap("loadChunk", e);
      }
      return LuaValue.valueOf(loaded);
    }
  }

  // ------------------------------------------------------------ GUI / inventory (client)

  /**
   * minecheck.client.openScreen(id[, pos][, timeout]) -> boolean
   *
   * <p>Client: opens a container/handled screen and waits until it is open. {@code id} is the
   * screen id ({@code "inventory"} opens the player inventory via the inventory key; any other id
   * right-clicks the container block). For a block screen, {@code pos} ({@code { x =, y =, z = }})
   * is looked at before clicking; when omitted the current aim is used. Returns {@code true} once
   * {@code isScreenOpen(id)} is true, {@code false} on timeout.
   *
   * <p>The click waits for the aim it just made to land. {@code lookAt} is applied on the client
   * thread and the click raycasts at that moment, so clicking in the same breath as the rotation is
   * requested aims along the <em>previous</em> look direction: the ray hits air and vanilla's use
   * path drops the attempt silently, leaving the screen shut. Waiting for the crosshair to hold the
   * block {@code pos} names makes the click an act on the block the caller asked for.
   */
  private final class OpenScreen extends VarArgFunction {

    /**
     * How long the click waits for a requested aim to land before clicking anyway. A {@code pos}
     * that cannot be aimed at is a script error, and clicking straight away keeps that failure as
     * the caller's timeout rather than a longer wait for an aim that will never arrive.
     */
    private static final long AIM_GRACE_MILLIS = 5_000;

    /**
     * How long the sign's server-side click is given to open the editor before the harness opens
     * the client-side one itself. A local server answers well inside this; the fallback is for
     * lines whose block-use path never reaches the editor.
     */
    private static final long SIGN_FALLBACK_MILLIS = 3_000;

    /**
     * How long the sign click waits for the crosshair to land on the sign. Its thin shape sits in
     * the middle of the block, so a click made in the same breath as the rotation can miss it and
     * land on whatever stands behind; the wait is the same one the container screens use.
     */
    private static final long SIGN_AIM_GRACE_MILLIS = 2_000;

    /** How often the sign use is retried while its editor has not arrived. */
    private static final long SIGN_RETRY_MILLIS = 750;

    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      if (args.arg1().istable()) {
        LuaTable opts = args.arg1().checktable();
        String menuId =
            opts.get("menuId").isnil()
                ? opts.get("id").optjstring(null)
                : opts.get("menuId").optjstring(null);
        net.minecheck.platform.api.BlockPosition blockPos = null;
        LuaValue p = opts.get("blockPos").isnil() ? opts.get("pos") : opts.get("blockPos");
        if (p.istable()) {
          blockPos = LuaApiContext.blockPos(p);
        }
        Integer entityId = opts.get("entityId").isnil() ? null : opts.get("entityId").optint(0);
        net.minecheck.platform.api.BlockPosition targetPos = blockPos;
        String targetMenu = menuId;
        long menuDeadline = deadline(args, 2);
        boolean opened;
        try {
          opened = callOnClientThread(() -> client.openMenu(targetMenu, targetPos, entityId));
        } catch (RuntimeException e) {
          throw wrap("openScreen", e);
        }
        if (!opened) {
          return LuaValue.FALSE;
        }
        while (menuId != null && !client.isScreenOpen(menuId)) {
          if (clock.getAsLong() > menuDeadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
        return LuaValue.TRUE;
      }
      String id = args.arg1().checkjstring();
      LuaValue pos = args.arg(2);
      long deadline = deadline(args, 3);
      boolean initiated = false;
      boolean clicked = false;
      // The block `pos` names, and the point after which the click no longer waits for it.
      Integer aimX = null;
      Integer aimY = null;
      Integer aimZ = null;
      long aimDeadline = 0;
      // The sign whose click was sent, and when to open its editor client-side if nothing arrived.
      Integer signX = null;
      Integer signY = null;
      Integer signZ = null;
      long signFallbackAt = 0;
      long nextSignClickAt = 0;
      try {
        while (true) {
          if (!initiated) {
            if (id.equals("inventory")) {
              client.keyDown("key.inventory");
              globals.yield(LuaValue.NIL);
              client.keyUp("key.inventory");
            } else if (id.equals("sign")) {
              if (pos.isnil()) {
                return LuaValue.FALSE;
              }
              double[] p = parsePos(pos);
              signX = (int) Math.floor(p[0]);
              signY = (int) Math.floor(p[1]);
              signZ = (int) Math.floor(p[2]);
              if (!needsSignGrant(services.minecraftVersion())) {
                // Before 1.21.11 the client's own editor saves fine; opening it directly keeps
                // the old behavior on lines that have no server-side grant to set.
                if (!client.openSignEditor(
                    new net.minecheck.platform.api.BlockPosition(signX, signY, signZ))) {
                  return LuaValue.FALSE;
                }
                clicked = true;
                signX = null;
              } else {
                // Click the sign first: the server only accepts a save from the player it let edit
                // the sign, and that grant is what the block-use path sets. The client-side screen
                // never tells the server. A line whose use path does not reach the editor gets the
                // screen opened by the fallback below. Aim at the block's centre, not its corner:
                // a sign's thin shape sits in the middle of the block, and a corner ray slips past
                // it onto whatever stands behind. The click is left to the loop below, so it waits
                // for the crosshair to land on the sign like the container clicks do.
                aimX = signX;
                aimY = signY;
                aimZ = signZ;
                aimDeadline = Math.min(deadline, clock.getAsLong() + SIGN_AIM_GRACE_MILLIS);
                client.lookAt(p[0] + 0.5, p[1] + 0.5, p[2] + 0.5);
              }
            } else if (!pos.isnil()) {
              double[] p = parsePos(pos);
              aimX = (int) Math.floor(p[0]);
              aimY = (int) Math.floor(p[1]);
              aimZ = (int) Math.floor(p[2]);
              aimDeadline = Math.min(deadline, clock.getAsLong() + AIM_GRACE_MILLIS);
              client.lookAt(p[0], p[1], p[2]);
            }
            initiated = true;
          }
          if (client.isScreenOpen(id)) {
            return LuaValue.TRUE;
          }
          if (!id.equals("inventory")
              && !clicked
              && aimReadyToClick(aimX, aimY, aimZ, aimDeadline)) {
            onClientThread(() -> client.useItemOnTarget());
            clicked = true;
            if (id.equals("sign")) {
              signFallbackAt = clock.getAsLong() + SIGN_FALLBACK_MILLIS;
              nextSignClickAt = clock.getAsLong() + SIGN_RETRY_MILLIS;
            }
          }
          if (id.equals("sign")
              && clicked
              && signX != null
              && clock.getAsLong() < signFallbackAt
              && clock.getAsLong() >= nextSignClickAt) {
            // A dropped use (the server still awaiting a teleport, a click that raced the
            // rotation) leaves no screen behind; ask again until the fallback opens one.
            onClientThread(() -> client.useItemOnTarget());
            nextSignClickAt = clock.getAsLong() + SIGN_RETRY_MILLIS;
          }
          if (id.equals("sign") && clicked && signX != null && clock.getAsLong() > signFallbackAt) {
            if (!client.openSignEditor(
                new net.minecheck.platform.api.BlockPosition(signX, signY, signZ))) {
              return LuaValue.FALSE;
            }
            signX = null;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("openScreen", e);
      }
    }

    /**
     * True once clicking is the thing to do: no {@code pos} was given (the caller aimed already),
     * the aim was given up on, or the crosshair now holds the block {@code pos} names.
     */
    private boolean aimReadyToClick(Integer x, Integer y, Integer z, long aimDeadline) {
      if (x == null || clock.getAsLong() > aimDeadline) {
        return true;
      }
      net.minecheck.platform.api.PlayerInfo player = client.getPlayer();
      if (player == null) {
        return false;
      }
      net.minecheck.platform.api.BlockPosition hit = client.getTargetBlock(player.name());
      return hit != null && hit.x() == x && hit.y() == y && hit.z() == z;
    }
  }

  /**
   * minecheck.client.isScreenOpen([id]) -> boolean
   *
   * <p>Client: non-blocking check of whether a screen is open. No id (or {@code nil}) returns true
   * when any container screen is open; a known id ({@code "inventory"}, {@code "beacon"}, {@code
   * "chest"}, {@code "crafting"}, {@code "furnace"}, {@code "sign"}) only matches that screen.
   */
  private final class IsScreenOpen extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String id = args.arg1().isnil() ? null : args.arg1().optjstring(null);
      try {
        return LuaValue.valueOf(client.isScreenOpen(id));
      } catch (RuntimeException e) {
        throw wrap("isScreenOpen", e);
      }
    }
  }

  /** minecheck.slotCount([id]) -> int */
  private final class SlotCount extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String id = args.arg1().isnil() ? null : args.arg1().optjstring(null);
      try {
        return LuaValue.valueOf(client.slotCount(id));
      } catch (RuntimeException e) {
        throw wrap("slotCount", e);
      }
    }
  }

  /**
   * minecheck.client.getSlot(index[, id]) -> table
   *
   * <p>Client: reads one slot of the open screen's container: {@code { empty = bool, id = string,
   * count = int, nbt = table|nil }}. Slots are indexed like the vanilla container (0 = first).
   * Raises an error when no matching screen is open.
   */
  private final class GetSlot extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      int index = args.arg1().checkint();
      String id = args.arg(2).isnil() ? null : args.arg(2).optjstring(null);
      net.minecheck.platform.api.SlotInfo info;
      try {
        info = client.getSlot(index, id);
      } catch (RuntimeException e) {
        throw wrap("getSlot", e);
      }
      LuaTable t = new LuaTable();
      t.set("empty", LuaValue.valueOf(info.empty()));
      if (info.id() != null) {
        t.set("id", LuaValue.valueOf(info.id()));
      }
      t.set("count", LuaValue.valueOf(info.count()));
      if (info.nbt() != null) {
        t.set("nbt", nbtToLua(info.nbt()));
      }
      return t;
    }
  }

  /**
   * minecheck.client.clickGui(x, y[, button]) -> boolean minecheck.client.clickGui(elementId[,
   * button[, index]]) -> boolean
   *
   * <p>Client: clicks the currently open screen. With numeric arguments the click lands at scaled
   * GUI coordinates ({@code 0..scaledWidth} / {@code 0..scaledHeight}) and {@code mouseClicked} is
   * dispatched to the screen, so its own hit-testing decides. {@code button}: 0 = left (default), 1
   * = right, 2 = middle. Returns {@code true} when a screen was open and the click was routed to
   * it, {@code false} when no screen is open.
   *
   * <p>With a <b>string</b> first argument it names an on-screen <em>element</em> instead of a
   * point: the id is matched against the element's label (its displayed text — the portable form)
   * and then its class simple name (mapping-dependent), case-insensitively. {@code index} (1-based)
   * chooses among several matches. The click is dispatched to that element from its centre —
   * deterministic, because the caller named it. Returns {@code false} when no screen is open or
   * nothing matches.
   */
  private final class ClickGui extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      try {
        // The exact type, not isstring(): LuaJ reports true for numbers there (Lua's number→string
        // coercion), so a coordinate click would take the element path.
        if (args.arg1().type() == LuaValue.TSTRING) {
          String elementId = args.arg1().checkjstring();
          int button = args.arg(2).optint(0);
          int index = args.arg(3).optint(1);
          return LuaValue.valueOf(
              callOnClientThread(() -> client.clickGuiElement(elementId, button, index)));
        }
        double x = args.arg1().checkdouble();
        double y = args.arg(2).checkdouble();
        int button = args.arg(3).optint(0);
        return LuaValue.valueOf(callOnClientThread(() -> client.clickGui(button, x, y)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("clickGui", e);
      }
    }
  }

  /**
   * minecheck.client.moveItem(fromSlot, toSlot[, count][, screen]) -> boolean
   * minecheck.client.moveItem(ghostRef, toSlot[, count][, screen]) -> boolean
   *
   * <p>Client: moves {@code count} items (or the whole stack when {@code count} is omitted or at
   * least the stack size) from {@code fromSlot} to {@code toSlot} of the open screen's container
   * with vanilla container clicks: a left-click picks the stack up, then — for a partial move —
   * right-clicks drop one item at a time into the destination, and the leftover cursor stack is put
   * back into the source slot (the cursor is always left empty). {@code screen} optionally
   * restricts the open screen.
   *
   * <p>{@code fromSlot} may instead be a <b>ghost-slot reference</b>, {@code { recipe =
   * "<recipeId>", slot = <index>[, viewer = "<viewerId>"] }}, which names an ingredient the recipe
   * viewer shows for that recipe (the same {@code index} {@code getRecipeSlots} reports). The
   * ingredient is a <em>wanted item</em>, not a place to take from — the viewer's slots are
   * display-only, so the move still happens out of the open container: the first real slot holding
   * one of the ingredient's item ids (a tag-backed slot lists all its members) becomes the source.
   * A ghost reference as a <em>destination</em> raises a Lua error, because nothing can be put into
   * a display slot.
   *
   * <p>Every click is preceded by a confirmed server round-trip (the previous click's effect is
   * visible in the container), so no click is rejected on a stale container revision. Returns
   * {@code true} when the items landed in the destination, {@code false} when no matching screen is
   * open, {@code count} is {@code 0}, the source is empty, or the destination could not take them
   * all (leftovers stay in the source slot). A ghost reference additionally returns {@code false}
   * when there is no such recipe slot, no viewer is available, or the container holds none of the
   * ingredient. Verify the final contents with {@code getSlot}.
   */
  private final class MoveItem extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      if (args.arg(2).istable()) {
        throw new LuaError(
            "moveItem: a recipe ghost slot cannot be a destination — viewer slots are display-only. "
                + "Name the ingredient as the source instead "
                + "(moveItem({ recipe = \"…\", slot = n }, toSlot)), or fill the container with "
                + "fillFromRecipe(recipeId)");
      }
      int to = args.arg(2).checkint();
      LuaValue countArg = args.arg(3);
      Integer count = countArg.isnumber() ? countArg.toint() : null;
      String screen = args.arg(4).isnil() ? null : args.arg(4).optjstring(null);
      try {
        if (!client.isScreenOpen(screen)) {
          throw new LuaError("moveItem: no matching open screen");
        }
        if (count != null && count <= 0) {
          return LuaValue.FALSE;
        }
        final int from;
        if (args.arg1().istable()) {
          from = ghostSourceSlot(args.arg1().checktable(), screen);
          if (from < 0) {
            return LuaValue.FALSE;
          }
        } else {
          from = args.arg1().checkint();
        }
        net.minecheck.platform.api.SlotInfo source = client.getSlot(from, screen);
        if (source.empty()) {
          return LuaValue.FALSE;
        }
        final int total = source.count();
        final int want = count == null ? total : Math.min(count, total);
        if (want == total) {
          // Whole stack: one pickup, one place.
          if (!callOnClientThread(() -> client.clickSlot(from, 0, "pickup"))) {
            return LuaValue.FALSE;
          }
          if (!await(() -> client.getSlot(from, screen).empty(), 5000)) {
            return LuaValue.FALSE;
          }
          if (!callOnClientThread(() -> client.clickSlot(to, 0, "pickup"))) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
          return LuaValue.TRUE;
        }
        if (!callOnClientThread(() -> client.clickSlot(from, 0, "pickup"))) {
          return LuaValue.FALSE;
        }
        if (!await(() -> client.getSlot(from, screen).empty(), 5000)) {
          return LuaValue.FALSE;
        }
        net.minecheck.platform.api.SlotInfo dest = client.getSlot(to, screen);
        final int destStart = dest.empty() ? 0 : dest.count();
        int placed = 0;
        while (placed < want) {
          final int expected = destStart + placed + 1;
          if (!callOnClientThread(() -> client.clickSlot(to, 1, "pickup"))) {
            break;
          }
          if (!await(
              () -> {
                net.minecheck.platform.api.SlotInfo d = client.getSlot(to, screen);
                return !d.empty() && d.count() == expected;
              },
              2000)) {
            break;
          }
          placed++;
        }
        final int placedCount = placed;
        boolean restored = true;
        if (placedCount < total) {
          restored = callOnClientThread(() -> client.clickSlot(from, 0, "pickup"));
          if (restored) {
            restored =
                await(
                    () -> {
                      net.minecheck.platform.api.SlotInfo s = client.getSlot(from, screen);
                      return !s.empty() && s.count() == total - placedCount;
                    },
                    2000);
          }
        }
        return LuaValue.valueOf(restored && placedCount == want);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("moveItem", e);
      }
    }
  }

  /**
   * Resolves a ghost-slot reference ({@code { recipe = "…", slot = n[, viewer = "…"] }}) to the
   * real container slot a move should take the ingredient from, or {@code -1} when it cannot be
   * resolved: no viewer available, no such recipe slot, an empty (unresolvable) slot, or none of
   * the ingredient's item ids is present in the open container. Every miss is logged with the
   * reason, so a {@code false} result is diagnosable from the run log.
   */
  private int ghostSourceSlot(LuaTable ref, String screen) {
    LuaValue recipeValue = ref.get("recipe");
    LuaValue slotValue = ref.get("slot");
    if (recipeValue.isnil() || slotValue.isnil()) {
      throw new LuaError(
          "moveItem: a ghost-slot reference needs { recipe = \"<recipeId>\", slot = <index> }");
    }
    String recipeId = recipeValue.checkjstring();
    int ghostIndex = slotValue.checkint();
    LuaValue viewerValue = ref.get("viewer");
    String viewerId = viewerValue.isnil() ? null : viewerValue.checkjstring();
    net.minecheck.platform.api.RecipeViewer v = viewer("moveItem", viewerId);
    if (v == null) {
      LOG.warning(
          String.format(
              "Minecheck: moveItem: no recipe viewer is available for ghost slot %d of %s",
              ghostIndex, recipeId));
      return -1;
    }
    java.util.List<String> wanted = null;
    java.util.List<net.minecheck.platform.api.GhostSlot> slots =
        callOnClientThread(() -> v.recipeSlots(recipeId));
    for (net.minecheck.platform.api.GhostSlot ghost : slots) {
      if (ghost.index() == ghostIndex) {
        wanted = ghost.itemIds();
        break;
      }
    }
    if (wanted == null || wanted.isEmpty()) {
      LOG.warning(
          String.format(
              "Minecheck: moveItem: the viewer has no ghost slot %d with items for recipe %s",
              ghostIndex, recipeId));
      return -1;
    }
    int slotCount = client.slotCount(screen);
    for (int i = 0; i < slotCount; i++) {
      net.minecheck.platform.api.SlotInfo slot = client.getSlot(i, screen);
      if (!slot.empty() && wanted.contains(slot.id())) {
        return i;
      }
    }
    LOG.warning(
        String.format(
            "Minecheck: moveItem: nothing in the container matches ghost slot %d of %s (wanted one of %s)",
            ghostIndex, recipeId, wanted));
    return -1;
  }

  /**
   * minecheck.isModLoaded(modId) -> boolean
   *
   * <p>True when the loader has that mod loaded (e.g. {@code "jei"}), on either side. The way to
   * branch around soft dependencies: a viewer that is installed but not ready is indistinguishably
   * absent from {@link RecipeViewerInfo}, while this reports "not installed" exactly.
   */
  private final class IsModLoaded extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String modId = args.arg1().checkjstring();
      try {
        return LuaValue.valueOf(services.isModLoaded(modId));
      } catch (RuntimeException e) {
        throw wrap("isModLoaded", e);
      }
    }
  }

  /**
   * minecheck.client.isInWorld() -> boolean
   *
   * <p>Client: true when the client is currently in a world (not on the title screen).
   * Non-blocking, which makes it the cheap predicate for a {@link WaitFor} condition or a branch
   * that must not pay a tick when it is already true.
   */
  private final class IsInWorld extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      try {
        return LuaValue.valueOf(client.isInWorld());
      } catch (RuntimeException e) {
        throw wrap("isInWorld", e);
      }
    }
  }

  /**
   * minecheck.client.isOnTitleScreen() -> boolean
   *
   * <p>Client: true when the client is at the title screen. The complement of {@link IsInWorld} in
   * the sense that a disconnect lands here, and the phase terminator the coordinator waits on.
   */
  private final class IsOnTitleScreen extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      try {
        return LuaValue.valueOf(client.isOnTitleScreen());
      } catch (RuntimeException e) {
        throw wrap("isOnTitleScreen", e);
      }
    }
  }

  /**
   * minecheck.client.recipeViewer([viewerId]) -> table|nil
   *
   * <p>Client: the recipe viewer Minecheck is bridged to, as {@code { id = "emi" }}, or {@code nil}
   * when no viewer is installed/ready. {@code viewerId} (e.g. {@code "jei"}) reports that specific
   * installed viewer instead of the priority one; {@code nil} when it is not installed. Viewers are
   * soft dependencies — a script should treat {@code nil} as "this feature is unavailable here"
   * rather than an error.
   */
  private final class RecipeViewerInfo extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      net.minecheck.platform.api.RecipeViewer viewer =
          viewer("recipeViewer", optionalViewerId(args.arg1()));
      if (viewer == null) {
        return LuaValue.NIL;
      }
      LuaTable t = new LuaTable();
      t.set("id", LuaValue.valueOf(viewer.id()));
      // Semantic queries attached to the viewer handle (#538), bound to this viewer id.
      for (String name :
          new String[] {
            "listCategories",
            "listEntries",
            "listRecipes",
            "hasRecipe",
            "isRecipeHidden",
            "getRecipe",
            "getItemInfo",
            "getFluidInfo",
            "getSubtypes",
            "getGroups",
            "isIndexed",
            "openCategory",
            "showRecipe",
            "waitForViewerIndex"
          }) {
        t.set(name, new ViewerAction(api, name, viewer.id()));
      }
      return t;
    }
  }

  /** The viewer id argument of an action, or {@code null} when the argument is absent. */
  private static String optionalViewerId(LuaValue value) {
    return value.isnil() ? null : value.checkjstring();
  }

  /**
   * The viewer an action should use: the one named by the script, or the priority viewer when the
   * script named none. Both resolve to {@code null} when that viewer is absent/unready.
   */
  private net.minecheck.platform.api.RecipeViewer viewer(String action, String viewerId) {
    try {
      return viewerId == null ? services.recipeViewer() : services.recipeViewer(viewerId);
    } catch (RuntimeException e) {
      throw wrap(action, e);
    }
  }

  /**
   * minecheck.client.getRecipeSlots(recipeId[, viewerId]) -> table
   *
   * <p>Client: the ghost ingredient slots the viewer shows for a recipe (by registry id, e.g.
   * {@code "minecraft:stick"}) as a list of {@code { index = int, items = { <item id>, ... } }}.
   * Empty when the recipe is unknown or no viewer is available. {@code viewerId} reads the named
   * viewer rather than the priority one.
   */
  private final class GetRecipeSlots extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String recipeId = args.arg1().checkjstring();
      LuaTable out = new LuaTable();
      net.minecheck.platform.api.RecipeViewer viewer =
          viewer("getRecipeSlots", optionalViewerId(args.arg(2)));
      if (viewer == null) {
        return out;
      }
      // On the client thread: a viewer's recipe lookup is client state (REI's display registry,
      // JEI's layout building), and every other client-reading action goes through here too.
      java.util.List<net.minecheck.platform.api.GhostSlot> slots;
      try {
        slots = callOnClientThread(() -> viewer.recipeSlots(recipeId));
      } catch (RuntimeException e) {
        throw wrap("getRecipeSlots", e);
      }
      int i = 1;
      for (net.minecheck.platform.api.GhostSlot slot : slots) {
        LuaTable t = new LuaTable();
        t.set("index", LuaValue.valueOf(slot.index()));
        LuaTable items = new LuaTable();
        int j = 1;
        for (String id : slot.itemIds()) {
          items.set(j++, LuaValue.valueOf(id));
        }
        t.set("items", items);
        out.set(i++, t);
      }
      return out;
    }
  }

  /**
   * minecheck.client.fillFromRecipe(recipeId[, maxItems[, viewerId]]) -> boolean
   *
   * <p>Client: asks the recipe viewer to fill the open container from the named recipe (its
   * recipe-transfer / fill action). {@code maxItems} caps how many items may be placed ({@code 0},
   * the default, uses the viewer's own choice; viewers without an item cap fall back to their
   * default transfer). {@code viewerId} drives the named viewer rather than the priority one.
   * Returns {@code false} when no viewer is available, the recipe is unknown, or the open container
   * cannot take that recipe.
   */
  private final class FillFromRecipe extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String recipeId = args.arg1().checkjstring();
      int maxItems = args.arg(2).optint(0);
      net.minecheck.platform.api.RecipeViewer viewer =
          viewer("fillFromRecipe", optionalViewerId(args.arg(3)));
      if (viewer == null) {
        return LuaValue.FALSE;
      }
      try {
        // The viewer's transfer actually moves items in the open container, so it must run on the
        // client thread like every other container mutation.
        return LuaValue.valueOf(
            callOnClientThread(() -> viewer.fillFromRecipe(recipeId, maxItems)));
      } catch (RuntimeException e) {
        throw wrap("fillFromRecipe", e);
      }
    }
  }

  /**
   * Yields the running script each tick until {@code condition} holds (true) or {@code timeoutMs}
   * elapses (false). The script engine drives the coroutine from tick events, so the condition is
   * re-evaluated once per tick.
   */
  private boolean await(java.util.function.BooleanSupplier condition, long timeoutMs) {
    long deadline = clock.getAsLong() + timeoutMs;
    while (true) {
      if (condition.getAsBoolean()) {
        return true;
      }
      if (clock.getAsLong() > deadline) {
        return false;
      }
      globals.yield(LuaValue.NIL);
    }
  }

  /**
   * Runs {@code action} on the client thread and suspends the script until it has run there,
   * returning its result.
   *
   * <p>Needed because the script body executes inside a Lua coroutine, which after its first yield
   * runs on LuaJ's own {@code Coroutine-N} Java thread — not the client thread. Every action that
   * mutates client state (screens, input, GLFW, the interaction manager) must go through here; a
   * direct call from an action is a real race (Fabric API's dev check logs {@code Attempted to set
   * screen … outside the render thread}). When the action runs inline (the script is still on the
   * client thread) this returns without yielding.
   */
  private <T> T callOnClientThread(java.util.function.Supplier<T> action) {
    java.util.concurrent.atomic.AtomicReference<T> result =
        new java.util.concurrent.atomic.AtomicReference<>();
    java.util.concurrent.atomic.AtomicReference<RuntimeException> failure =
        new java.util.concurrent.atomic.AtomicReference<>();
    java.util.concurrent.atomic.AtomicBoolean done =
        new java.util.concurrent.atomic.AtomicBoolean();
    client.runOnClientThread(
        () -> {
          try {
            result.set(action.get());
          } catch (RuntimeException e) {
            failure.set(e);
          } finally {
            done.set(true);
          }
        });
    if (!await(done::get, CLIENT_THREAD_TIMEOUT_MS)) {
      throw new IllegalStateException(
          "client thread did not run the action within " + CLIENT_THREAD_TIMEOUT_MS + "ms");
    }
    if (failure.get() != null) {
      throw failure.get();
    }
    return result.get();
  }

  /** {@link #callOnClientThread} for actions with nothing to return. */
  private void onClientThread(Runnable action) {
    callOnClientThread(
        () -> {
          action.run();
          return null;
        });
  }

  /**
   * minecheck.client.reloadResources([timeout]) -> boolean
   *
   * <p>Client: requests a resource reload (the reload a player triggers with F3+T) and waits until
   * it has finished. Everything registered as a resource-reload listener rebuilds during the reload
   * — which is how a mod that indexed its data too early picks up what arrived later: JEI builds
   * its recipe index on world join, before the server's recipe sync lands, and only rebuilds on a
   * reload. Returns {@code true} when the reload finished, {@code false} on timeout.
   */
  private final class ReloadResources extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      long deadline = deadline(args, 1);
      try {
        client.reloadResources();
        while (!client.isResourceReloadSettled()) {
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("reloadResources", e);
      }
    }
  }

  /**
   * minecheck.client.typeText(text[, target]) -> boolean
   *
   * <p>Client: types {@code text} character by character through the vanilla input path. {@code
   * target} selects where: {@code "chat"} opens the chat screen and types there; {@code "command"}
   * does the same but guarantees a leading {@code "/"} so the text is submitted as a command;
   * anything else (or no target) types into the open screen's focused text field (its first text
   * field when none is focused). The text is never submitted — send it with {@code press("enter")}.
   * Returns {@code false} when there is no text input to type into.
   */
  private final class TypeText extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String text = args.arg1().checkjstring();
      String target = args.arg(2).isnil() ? null : args.arg(2).optjstring(null);
      String kind = target == null ? "" : target.toLowerCase(java.util.Locale.ROOT);
      boolean chat = kind.equals("chat") || kind.equals("command");
      try {
        // Opening the chat is a client-thread job, so it is asynchronous: ask for it, wait until it
        // is actually up, then type into it (also on the client thread).
        if (chat && !client.isScreenOpen("chat")) {
          client.openChat(kind);
          if (!await(() -> client.isScreenOpen("chat"), CHAT_OPEN_TIMEOUT_MS)) {
            return LuaValue.FALSE;
          }
        }
        return LuaValue.valueOf(callOnClientThread(() -> client.typeText(text, target)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("typeText", e);
      }
    }
  }

  // ------------------------------------------------------------ screenshots (client)

  /** Capture names already used in this run: a second call with the same name is an error. */
  private final java.util.Set<String> capturedScreenshots = new java.util.HashSet<>();

  /**
   * minecheck.client.captureScreenshot(name[, options][, timeout]) -> table
   *
   * <p>Client: captures the frame the client is showing to a PNG under the run directory's {@code
   * screenshots/} folder and returns {@code { path, width, height, bytes, sha256 }} for the file
   * written.
   *
   * <p>{@code options} holds {@code region} today: {@code { x, y, w, h, unit? }} crops the capture.
   * {@code unit} is {@code "framebuffer"} (default) or {@code "gui"}; a region is clamped to the
   * frame and a region with no overlap raises. Unknown option keys raise, because a typo must not
   * silently capture the whole frame.
   *
   * <p>The capture happens on the client's next rendered frame — the action yields once per tick
   * while it waits, so the game keeps ticking — and the PNG is encoded and written off the render
   * thread. It does <b>not</b> wait for the scene to settle: a script that wants a stable picture
   * must already be there ({@code waitFor}, {@code worldGenSettled}, {@code isScreenOpen}, …).
   */
  private final class CaptureScreenshot extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String name = captureName("captureScreenshot", args.arg1());
      boolean hasRegion = false;
      int rx = 0;
      int ry = 0;
      int rw = 0;
      int rh = 0;
      String unit = net.minecheck.platform.api.ScreenshotRequest.UNIT_FRAMEBUFFER;

      LuaValue optionsArg = args.arg(2);
      if (!optionsArg.isnil()) {
        LuaTable options = optionsArg.checktable();
        for (LuaValue key : options.keys()) {
          String option = key.tojstring();
          if (!option.equals("region")) {
            throw new LuaError("captureScreenshot: unknown option \"" + option + "\"");
          }
        }
        LuaValue regionArg = options.get("region");
        if (!regionArg.isnil()) {
          LuaTable region = regionArg.checktable();
          for (LuaValue key : region.keys()) {
            String field = key.tojstring();
            if (!field.equals("x")
                && !field.equals("y")
                && !field.equals("w")
                && !field.equals("h")
                && !field.equals("unit")) {
              throw new LuaError("captureScreenshot: unknown region field \"" + field + "\"");
            }
          }
          rx = regionInt("captureScreenshot", region, "x");
          ry = regionInt("captureScreenshot", region, "y");
          rw = regionInt("captureScreenshot", region, "w");
          rh = regionInt("captureScreenshot", region, "h");
          if (rw <= 0 || rh <= 0) {
            throw new LuaError(
                "captureScreenshot: region needs a positive w and h, got " + rw + "x" + rh);
          }
          LuaValue unitArg = region.get("unit");
          if (!unitArg.isnil()) {
            unit = unitArg.optjstring("").trim().toLowerCase(java.util.Locale.ROOT);
            if (!unit.equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_FRAMEBUFFER)
                && !unit.equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)) {
              throw new LuaError(
                  "captureScreenshot: region unit must be \"framebuffer\" or \"gui\", got \""
                      + unit
                      + "\"");
            }
          }
          hasRegion = true;
        }
      }

      if (!capturedScreenshots.add(name)) {
        throw new LuaError("captureScreenshot: \"" + name + "\" was already captured in this run");
      }

      double seconds = args.arg(3).isnumber() ? args.arg(3).todouble() : config.defaultTimeout();
      long deadline = clock.getAsLong() + (long) (seconds * 1000);
      net.minecheck.platform.api.ScreenshotRequest request =
          new net.minecheck.platform.api.ScreenshotRequest(
              name,
              hasRegion,
              rx,
              ry,
              rw,
              rh,
              unit,
              config.screenshotScale(),
              config.screenshotChatVisible(),
              config.screenshotWidth(),
              config.screenshotHeight());
      try {
        while (true) {
          // Re-asked every tick while queued: a capture waiting for the chat to clear or for the
          // next drawn frame leaves the request queued and is asked again on the next tick.
          if (request.state() == net.minecheck.platform.api.ScreenshotRequest.State.QUEUED) {
            client.requestScreenshot(request);
          }
          if (request.state() == net.minecheck.platform.api.ScreenshotRequest.State.DONE) {
            LuaTable t = new LuaTable();
            t.set("path", LuaValue.valueOf(request.path().toString()));
            t.set("width", LuaValue.valueOf(request.outWidth()));
            t.set("height", LuaValue.valueOf(request.outHeight()));
            t.set("bytes", LuaValue.valueOf(request.bytes()));
            t.set("sha256", LuaValue.valueOf(request.sha256()));
            return t;
          }
          if (request.state() == net.minecheck.platform.api.ScreenshotRequest.State.FAILED) {
            throw new LuaError("captureScreenshot: " + request.failure());
          }
          if (clock.getAsLong() > deadline) {
            throw new LuaError(
                "captureScreenshot: timed out after "
                    + (seconds == Math.rint(seconds) ? Long.toString((long) seconds) : seconds)
                    + "s waiting for the frame");
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("captureScreenshot", e);
      }
    }
  }

  /**
   * The capture name, with a trailing {@code .png} stripped: the name doubles as the file name, so
   * {@code captureScreenshot("title.png")} writes {@code title.png} rather than {@code
   * title.png.png}. Separators and {@code ..} are refused so a name can never escape the run's
   * screenshots directory, and a leading {@code _} is allowed (it marks an ad-hoc capture the
   * baseline comparison skips).
   */
  private static String captureName(String action, LuaValue arg) {
    if (arg.type() != LuaValue.TSTRING) {
      throw new LuaError(action + ": the capture name must be a string, got " + arg.typename());
    }
    String name = arg.tojstring();
    if (name.endsWith(".png")) {
      name = name.substring(0, name.length() - 4);
    }
    if (name.isBlank()) {
      throw new LuaError(action + ": the capture name must not be empty");
    }
    if (name.contains("/") || name.contains("\\") || name.contains("..")) {
      throw new LuaError(action + ": invalid capture name \"" + name + "\"");
    }
    for (int i = 0; i < name.length(); i++) {
      if (Character.isISOControl(name.charAt(i))) {
        throw new LuaError(action + ": invalid capture name \"" + name + "\"");
      }
    }
    return name;
  }

  /** One whole-number region field, or a Lua error naming it and the action that asked. */
  private static int regionInt(String action, LuaTable region, String field) {
    LuaValue value = region.get(field);
    if (value.isnil()) {
      throw new LuaError(action + ": region needs numeric x, y, w, h (missing \"" + field + "\")");
    }
    if (!value.isnumber()) {
      throw new LuaError(
          action
              + ": region needs numeric x, y, w, h (\""
              + field
              + "\" is a "
              + value.typename()
              + ")");
    }
    double number = value.todouble();
    if (number != Math.rint(number) || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) {
      throw new LuaError(
          action
              + ": region field \""
              + field
              + "\" must be a whole number, got "
              + value.tojstring());
    }
    return (int) number;
  }

  /** The options a capture action accepts: a region crop, and whether the caller wants pixels. */
  private static final class CaptureOptions {
    private boolean hasRegion;
    private int x;
    private int y;
    private int w;
    private int h;
    private String unit = net.minecheck.platform.api.ScreenshotRequest.UNIT_FRAMEBUFFER;
    private boolean pixels;
  }

  /**
   * Reads {@code options} the way the capture actions do: {@code region} ({@code { x, y, w, h,
   * unit? }}) and, when {@code allowPixels}, {@code pixels}. Unknown keys raise, because a typo
   * must not silently capture the whole frame or drop the buffer.
   */
  private static CaptureOptions captureOptions(
      String action, LuaValue optionsArg, boolean allowPixels) {
    CaptureOptions parsed = new CaptureOptions();
    if (optionsArg.isnil()) {
      return parsed;
    }
    LuaTable options = optionsArg.checktable();
    for (LuaValue key : options.keys()) {
      String option = key.tojstring();
      if (option.equals("region")) {
        continue;
      }
      if (allowPixels && option.equals("pixels")) {
        parsed.pixels = options.get("pixels").toboolean();
        continue;
      }
      throw new LuaError(action + ": unknown option \"" + option + "\"");
    }
    LuaValue regionArg = options.get("region");
    if (regionArg.isnil()) {
      return parsed;
    }
    LuaTable region = regionArg.checktable();
    for (LuaValue key : region.keys()) {
      String field = key.tojstring();
      if (!field.equals("x")
          && !field.equals("y")
          && !field.equals("w")
          && !field.equals("h")
          && !field.equals("unit")) {
        throw new LuaError(action + ": unknown region field \"" + field + "\"");
      }
    }
    parsed.x = regionInt(action, region, "x");
    parsed.y = regionInt(action, region, "y");
    parsed.w = regionInt(action, region, "w");
    parsed.h = regionInt(action, region, "h");
    if (parsed.w <= 0 || parsed.h <= 0) {
      throw new LuaError(
          action + ": region needs a positive w and h, got " + parsed.w + "x" + parsed.h);
    }
    LuaValue unitArg = region.get("unit");
    if (!unitArg.isnil()) {
      parsed.unit = unitArg.optjstring("").trim().toLowerCase(java.util.Locale.ROOT);
      if (!parsed.unit.equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_FRAMEBUFFER)
          && !parsed.unit.equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)) {
        throw new LuaError(
            action
                + ": region unit must be \"framebuffer\" or \"gui\", got \""
                + parsed.unit
                + "\"");
      }
    }
    parsed.hasRegion = true;
    return parsed;
  }

  /**
   * minecheck.client.captureFrame([options][, timeout]) -> table
   *
   * <p>Client: reads the frame the client is showing into memory — the same crop, downscale and
   * chat clear a written capture does — and returns {@code { width, height, bytes, sha256, guiScale
   * }} plus {@code pixels} when {@code options.pixels} asks for the buffer. No PNG is encoded, no
   * file is written and no frame report is rewritten, so a loop that only compares pictures pays a
   * readback and a hash instead of an encode, a write and a file to read back.
   *
   * <p>{@code sha256} is over the pixels, not over a PNG: it answers "did the picture move?" and is
   * deliberately not comparable with {@code captureScreenshot}'s digest.
   */
  private final class CaptureFrame extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      CaptureOptions options = captureOptions("captureFrame", args.arg(1), true);
      net.minecheck.platform.api.ScreenshotRequest request =
          new net.minecheck.platform.api.ScreenshotRequest(
              "_frame",
              options.hasRegion,
              options.x,
              options.y,
              options.w,
              options.h,
              options.unit,
              config.screenshotScale(),
              config.screenshotChatVisible(),
              config.screenshotWidth(),
              config.screenshotHeight());
      return awaitRequest(
          "captureFrame", client::requestFrame, request, args.arg(2), options.pixels);
    }
  }

  /**
   * minecheck.client.saveScreenshot(name, frame[, timeout]) -> table
   *
   * <p>Client: encodes and writes a frame {@code captureFrame} returned and reports it the way
   * {@code captureScreenshot} does — {@code { path, width, height, bytes, sha256 }} — with the
   * written PNG's digest, which is the one a baseline compares. The frame must carry its pixels
   * ({@code captureFrame({ pixels = true })}): the pixels are the picture that gets encoded, and
   * the crop and the downscale already happened when they were captured.
   */
  private final class SaveScreenshot extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String name = captureName("saveScreenshot", args.arg1());
      LuaTable frame = args.arg(2).checktable();
      int width = frame.get("width").checkint();
      int height = frame.get("height").checkint();
      int guiScale = frame.get("guiScale").optint(1);
      LuaValue framePixels = frame.get("pixels");
      if (framePixels.isnil()) {
        throw new LuaError(
            "saveScreenshot: the frame carries no pixels — capture it with captureFrame({ pixels"
                + " = true }) to write it");
      }
      int[] pixels =
          net.minecheck.common.screenshot.Digests.unpack(luaBytes("saveScreenshot", framePixels));
      if (width <= 0 || height <= 0 || pixels.length != width * height) {
        throw new LuaError(
            "saveScreenshot: the frame carries "
                + pixels.length
                + " pixels for a "
                + width
                + "x"
                + height
                + " picture — pass a frame from captureFrame({ pixels = true })");
      }
      if (!capturedScreenshots.add(name)) {
        throw new LuaError("saveScreenshot: \"" + name + "\" was already captured in this run");
      }
      net.minecheck.platform.api.ScreenshotRequest request =
          net.minecheck.platform.api.ScreenshotRequest.forFrame(
              name,
              pixels,
              width,
              height,
              config.screenshotScale(),
              config.screenshotChatVisible(),
              config.screenshotWidth(),
              config.screenshotHeight(),
              guiScale);
      return awaitRequest("saveScreenshot", client::writeFrame, request, args.arg(3), false);
    }
  }

  /**
   * The game directory of the side this script is running on: the root {@code minecheck.files}
   * resolves against.
   *
   * <p>Every loader keeps its config at {@code <gameDir>/config}, so the config directory's parent
   * is that root, and on a dedicated server it is the server's own run directory — the two sides
   * never share one, which is why a suite that needs both takes a reading on each.
   */
  private Path gameDir(String action) {
    net.minecheck.platform.api.ConfigDirProvider config = services.configDir();
    Path dir = config == null ? null : config.getConfigDirectory();
    Path parent = dir == null ? null : dir.toAbsolutePath().normalize().getParent();
    if (parent == null) {
      throw new LuaError(action + ": this side has no game directory to resolve a path against");
    }
    return parent;
  }

  /**
   * Resolves a {@code minecheck.files} argument against the game directory.
   *
   * <p>A relative path is the whole point — a suite asserts on the folder a mod manages — so an
   * absolute one, or one that climbs out with {@code ..}, is refused with an error instead of
   * quietly reading something the script never meant to touch.
   */
  private Path filePath(String action, Varargs args) {
    Path root = gameDir(action);
    String path = args.checkjstring(1).trim();
    if (path.isEmpty()) {
      throw new LuaError(action + ": the path must not be blank");
    }
    Path resolved = root.resolve(path).normalize();
    if (!resolved.startsWith(root)) {
      throw new LuaError(
          action + ": '" + path + "' is outside this side's game directory (" + root + ")");
    }
    return resolved;
  }

  /** {@code nil, reason} — the shape every failing {@code minecheck.files} read answers with. */
  private static Varargs nilReason(String reason) {
    return LuaValue.varargsOf(LuaValue.NIL, LuaValue.valueOf(reason));
  }

  /** minecheck.files.exists(path) -> boolean */
  private final class FileExists extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return LuaValue.valueOf(java.nio.file.Files.exists(filePath("files.exists", args)));
    }
  }

  /**
   * minecheck.files.read(path) -> string, or nil plus a reason
   *
   * <p>UTF-8, so a journal or a JSON file reads back as the text that was written.
   */
  private final class FileRead extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      Path path = filePath("files.read", args);
      try {
        return LuaValue.valueOf(
            java.nio.file.Files.readString(path, java.nio.charset.StandardCharsets.UTF_8));
      } catch (IOException e) {
        return nilReason(String.valueOf(e));
      }
    }
  }

  /**
   * minecheck.files.write(path, text) -> true, or nil plus a reason
   *
   * <p>Missing parent directories are created, so a suite can build the fixture it then checks the
   * mod against without staging the whole tree from Gradle first.
   */
  private final class FileWrite extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      Path path = filePath("files.write", args);
      String text = args.checkjstring(2);
      try {
        Path parent = path.getParent();
        if (parent != null) {
          java.nio.file.Files.createDirectories(parent);
        }
        boolean underConfig = isUnderConfigDir(path);
        java.nio.file.attribute.FileTime previousAtime = null;
        if (underConfig) {
          try {
            Object attr = Files.getAttribute(path, "lastAccessTime");
            if (attr instanceof java.nio.file.attribute.FileTime) {
              previousAtime = (java.nio.file.attribute.FileTime) attr;
            }
          } catch (IOException ignored) {
            // new file
          }
        }
        java.nio.file.Files.writeString(path, text, java.nio.charset.StandardCharsets.UTF_8);
        if (underConfig) {
          configChanges.put(
              path, new ConfigChange(path, System.currentTimeMillis(), previousAtime));
        }
        return LuaValue.TRUE;
      } catch (IOException e) {
        return nilReason(String.valueOf(e));
      }
    }
  }

  private boolean isUnderConfigDir(Path path) {
    net.minecheck.platform.api.ConfigDirProvider configDir = services.configDir();
    Path dir = configDir == null ? null : configDir.getConfigDirectory();
    if (dir == null) return false;
    return path.toAbsolutePath().normalize().startsWith(dir.toAbsolutePath().normalize());
  }

  /**
   * minecheck.files.list(path) -> array of {@code { name, size, mtime }}, or nil plus a reason
   *
   * <p>One entry per child, in the order the filesystem lists them (`mtime` in seconds). A suite
   * that cares about order sorts the table itself.
   */
  private final class FileList extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      Path path = filePath("files.list", args);
      if (!java.nio.file.Files.isDirectory(path)) {
        return nilReason("not a directory: " + path);
      }
      LuaTable out = new LuaTable();
      int index = 1;
      try (java.util.stream.Stream<Path> children = java.nio.file.Files.list(path)) {
        for (java.util.Iterator<Path> it = children.iterator(); it.hasNext(); ) {
          Path child = it.next();
          LuaTable entry = new LuaTable();
          entry.set("name", child.getFileName().toString());
          entry.set(
              "size",
              LuaValue.valueOf(
                  java.nio.file.Files.isDirectory(child) ? 0L : java.nio.file.Files.size(child)));
          entry.set(
              "mtime",
              LuaValue.valueOf(java.nio.file.Files.getLastModifiedTime(child).toMillis() / 1000L));
          out.set(index++, entry);
        }
      } catch (IOException e) {
        return nilReason(String.valueOf(e));
      }
      return out;
    }
  }

  /** minecheck.files.sha256(path) -> hex string, or nil plus a reason */
  private final class FileSha256 extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      Path path = filePath("files.sha256", args);
      try {
        return LuaValue.valueOf(
            net.minecheck.common.screenshot.Digests.sha256(java.nio.file.Files.readAllBytes(path)));
      } catch (IOException e) {
        return nilReason(String.valueOf(e));
      }
    }
  }

  /**
   * minecheck.files.delete(path) -> boolean
   *
   * <p>A directory has to be empty, as {@code Files.deleteIfExists} requires: a suite that means to
   * wipe a tree deletes what it listed, so a stray file is not silently thrown away with it.
   */
  private final class FileDelete extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      Path path = filePath("files.delete", args);
      try {
        return LuaValue.valueOf(java.nio.file.Files.deleteIfExists(path));
      } catch (IOException e) {
        return LuaValue.FALSE;
      }
    }
  }

  /**
   * minecheck.sha256(value) -> string
   *
   * <p>Lower-case hex SHA-256 of a string, binary included, computed by the JVM. A script that
   * wants a digest of its own — of a frame's pixels, of a payload it just read — asks here instead
   * of hashing in Lua: a pure-Lua SHA-256 over a megabyte costs hundreds of milliseconds where this
   * costs a couple.
   */
  private final class Sha256 extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return LuaValue.valueOf(
          net.minecheck.common.screenshot.Digests.sha256(luaBytes("sha256", args.arg1())));
    }
  }

  /**
   * minecheck.runScript(name) -> boolean
   *
   * <p>Runs another script from the same {@code minecheck/scripts} directory as the entry script,
   * in this session and in the caller's globals, and returns true once it finishes. This is how a
   * coordinator composes phases that live in their own files instead of inlining them: the phase
   * runs exactly as it would as a top-level script — same {@code minecheck} table, same world, same
   * tick clock, same coroutine, so every wait still yields a tick.
   *
   * <p>{@code _G.MINECHECK_PHASE} holds the phase's name while it runs (nil in a top-level run), so
   * a script that can be either a suite of its own or a phase can tell the difference. That is what
   * lets a phase skip the {@code quit}/{@code stop} that would end the whole session.
   *
   * <p>A phase that raises propagates the error to the caller: wrap the call in {@code pcall} to
   * record a failed phase and carry on with the next one. The name is resolved inside the scripts
   * directory only — a name that climbs out of it is refused, not followed.
   */
  private final class RunScript extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      runScriptFile(args.checkjstring(1).trim());
      return LuaValue.TRUE;
    }
  }

  /** Runs one staged script in this session's globals; shared by runScript/setup/test. */
  private void runScriptFile(String name) {
    if (name == null || name.isEmpty()) {
      throw new LuaError("runScript: name must not be blank");
    }
    if (engine == null) {
      throw new LuaError("runScript: no engine");
    }
    Path scriptFile = engine.scriptFile();
    Path scripts = scriptFile == null ? null : scriptFile.getParent();
    if (scripts == null) {
      throw new LuaError("runScript: the running script has no scripts directory");
    }
    Path directory = scripts.toAbsolutePath().normalize();
    Path file = directory.resolve(name).normalize();
    if (!file.startsWith(directory)) {
      throw new LuaError("runScript: \"" + name + "\" is outside " + directory);
    }
    if (!Files.isRegularFile(file)) {
      throw new LuaError("runScript: no script named \"" + name + "\" in " + directory);
    }
    String source;
    try {
      source = Files.readString(file);
    } catch (IOException e) {
      throw new LuaError("runScript: could not read " + file + ": " + e.getMessage());
    }
    LuaValue previous = globals.get("MINECHECK_PHASE");
    globals.set("MINECHECK_PHASE", LuaValue.valueOf(name));
    try {
      globals.load(source, "@" + name).call();
    } finally {
      globals.set("MINECHECK_PHASE", previous);
    }
  }

  /**
   * Drives one screenshot request to completion, yielding a tick at a time and giving up at the
   * timeout, and returns the table the capture actions answer with.
   */
  private LuaTable awaitRequest(
      String action,
      java.util.function.Consumer<net.minecheck.platform.api.ScreenshotRequest> ask,
      net.minecheck.platform.api.ScreenshotRequest request,
      LuaValue timeoutArg,
      boolean pixels) {
    double seconds = timeoutArg.isnumber() ? timeoutArg.todouble() : config.defaultTimeout();
    long deadline = clock.getAsLong() + (long) (seconds * 1000);
    try {
      while (true) {
        if (request.state() == net.minecheck.platform.api.ScreenshotRequest.State.QUEUED) {
          ask.accept(request);
        }
        net.minecheck.platform.api.ScreenshotRequest.State state = request.state();
        if (state == net.minecheck.platform.api.ScreenshotRequest.State.DONE) {
          LuaTable t = new LuaTable();
          t.set("width", LuaValue.valueOf(request.outWidth()));
          t.set("height", LuaValue.valueOf(request.outHeight()));
          t.set("bytes", LuaValue.valueOf(request.bytes()));
          t.set("sha256", LuaValue.valueOf(request.sha256()));
          t.set("guiScale", LuaValue.valueOf(request.guiScale()));
          if (pixels && request.pixels() != null) {
            t.set(
                "pixels",
                org.luaj.vm2.LuaString.valueOf(
                    net.minecheck.common.screenshot.Digests.pack(request.pixels())));
          }
          if (request.path() != null) {
            t.set("path", LuaValue.valueOf(request.path().toString()));
          }
          return t;
        }
        if (state == net.minecheck.platform.api.ScreenshotRequest.State.FAILED) {
          throw new LuaError(action + ": " + request.failure());
        }
        if (clock.getAsLong() > deadline) {
          throw new LuaError(
              action
                  + ": timed out after "
                  + (seconds == Math.rint(seconds) ? Long.toString((long) seconds) : seconds)
                  + "s waiting for the frame");
        }
        globals.yield(LuaValue.NIL);
      }
    } catch (LuaError e) {
      throw e;
    } catch (RuntimeException e) {
      throw wrap(action, e);
    }
  }

  /** The bytes of a Lua string without a UTF-8 round trip: pixels and payloads are binary. */
  private static byte[] luaBytes(String action, LuaValue value) {
    if (value.type() != LuaValue.TSTRING) {
      throw new LuaError(action + ": expected a string, got " + value.typename());
    }
    org.luaj.vm2.LuaString string = value.checkstring();
    byte[] bytes = string.m_bytes;
    int offset = string.m_offset;
    int length = string.m_length;
    if (offset == 0 && length == bytes.length) {
      return bytes;
    }
    return java.util.Arrays.copyOfRange(bytes, offset, offset + length);
  }

  // ------------------------------------------------------------ server actions

  /**
   * minecheck.client.startServer(opts) -> boolean
   *
   * <p>Launches the run's dedicated server from the client, after the integrated phases have
   * passed: the harness stages the launch descriptor and a server template, and this stages the
   * script (and, with {@code setupDir}, the world) before starting the process.
   *
   * <p>opts: {@code script} (name in the client's scripts directory), {@code setupDir} (a world
   * tree to boot instead of generating one), {@code world} (the level folder), {@code timeout} (how
   * long to wait for {@code Done}; {@code false} returns as soon as the process is up).
   */
  private final class StartServer extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      if (dedicatedServer == null) {
        throw new LuaError(
            "startServer: this run has no dedicated server staged — the build must configure"
                + " serverLoaderTask and a server launch descriptor");
      }
      LuaTable opts = args.arg1().checktable();
      String script = opts.get("script").checkjstring();
      Path scriptsDir =
          engine == null || engine.scriptFile() == null
              ? null
              : engine.scriptFile().toAbsolutePath().getParent();
      if (scriptsDir == null) {
        throw new LuaError("startServer: the running script has no scripts directory");
      }
      Path setupDir =
          opts.get("setupDir").isnil() ? null : Path.of(opts.get("setupDir").tojstring());
      String level =
          opts.get("world")
              .optjstring(System.getProperty("minecheck.serverWorld", "minecheck_world"));
      if (!dedicatedServer.start(scriptsDir, script, setupDir, level)) {
        return LuaValue.FALSE;
      }
      LuaValue timeout = opts.get("timeout");
      if (timeout.isboolean() && !timeout.toboolean()) {
        return LuaValue.TRUE;
      }
      int seconds = timeout.isnumber() ? timeout.toint() : 120;
      return LuaValue.valueOf(dedicatedServer.waitFor(seconds));
    }
  }

  /** minecheck.serverStatus() -> "stopped" | "starting" | "ready" | "failed" */
  private final class ServerStatus extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      return LuaValue.valueOf(
          dedicatedServer == null ? "stopped" : dedicatedServer.status().jsonName());
    }
  }

  /** minecheck.waitForServer([timeout]) -> boolean — Done reported, or a connection accepted. */
  private final class WaitForServer extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      if (dedicatedServer == null) {
        throw new LuaError("waitForServer: this run has no dedicated server staged");
      }
      long deadline = deadline(args, 1);
      while (true) {
        net.minecheck.common.server.ServerProcess.Status now = dedicatedServer.status();
        if (now == net.minecheck.common.server.ServerProcess.Status.READY) {
          return LuaValue.TRUE;
        }
        if (now == net.minecheck.common.server.ServerProcess.Status.FAILED
            || now == net.minecheck.common.server.ServerProcess.Status.STOPPED) {
          return LuaValue.FALSE;
        }
        if (clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        globals.yield(LuaValue.NIL);
      }
    }
  }

  /**
   * minecheck.client.stopServer([timeout]) -> boolean
   *
   * <p>Writes {@code stop} to the child's console and waits, a tick at a time, for it to exit — the
   * client keeps running, so a server that takes a while to save does not freeze the run. False
   * when the budget ran out and the process had to be killed.
   */
  private final class StopServer extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      if (dedicatedServer == null) {
        throw new LuaError("stopServer: this run has no dedicated server staged");
      }
      long deadline = deadline(args, 1);
      boolean asked = false;
      try {
        while (true) {
          if (!asked) {
            asked = true;
            dedicatedServer.requestStop();
          }
          if (!dedicatedServer.running()) {
            return LuaValue.TRUE;
          }
          if (clock.getAsLong() > deadline) {
            dedicatedServer.kill();
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (RuntimeException e) {
        throw wrap("stopServer", e);
      }
    }
  }

  /**
   * minecheck.client.runCommand(cmd) -> table
   *
   * <p>Executes {@code cmd} (no leading '/') and returns {@code { success = true, result = <result
   * count>, error = nil }}. On the dedicated server it runs as a console command; on the client it
   * is sent as the local player's command (cheats/op required for game-changing commands, and the
   * result count is unavailable there — verify effects instead).
   */
  private final class RunCommand extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String cmd = args.arg1().checkjstring();
      boolean capture = false;
      String asPlayer = null;
      LuaValue options = args.arg(2);
      if (options.istable()) {
        LuaTable o = options.checktable();
        capture = o.get("capture").optboolean(false);
        asPlayer = o.get("as").isnil() ? null : o.get("as").optjstring(null);
        if (!capture && (o.get("capture").isnil() || o.get("capture").istable())) {
          capture = true;
        }
      } else if (options.isboolean()) {
        capture = options.toboolean();
      } else if (options.isstring()) {
        asPlayer = options.tojstring();
      }
      try {
        net.minecheck.platform.api.CommandResult result;
        // A client publishes a server platform too - it answers its integrated server's queries -
        // so `server != null` alone does not mean a console exists. Only a dedicated server has a
        // console; a client sends the command as its player.
        if (server != null && services.dedicatedServer()) {
          if (engine != null && cmd.trim().equals("stop")) {
            engine.flushResult();
          }
          result = server.runCommandCaptured(cmd, asPlayer);
        } else {
          requireClient();
          if (client.isIntegratedServer()) {
            // The client hosts the server that runs this command, so the command can be executed
            // and captured directly instead of inferring its result from a chat diff.
            result = callOnClientThread(() -> client.runCommandCaptured(cmd));
          } else {
            java.util.List<net.minecheck.platform.api.CommandLine> before =
                capture ? client.getChat(1000) : java.util.List.of();
            onClientThread(() -> client.runCommand(cmd));
            result =
                new net.minecheck.platform.api.CommandResult(true, 0, null, java.util.List.of());
            if (capture) {
              long captureDeadline = Math.min(deadline(args, 3), clock.getAsLong() + 1_500L);
              // Two engine ticks, then whatever feedback arrived since the pre-call chat size.
              globals.yield(LuaValue.NIL);
              globals.yield(LuaValue.NIL);
              while (clock.getAsLong() < captureDeadline) {
                java.util.List<net.minecheck.platform.api.CommandLine> after = client.getChat(1000);
                if (after.size() > before.size()) {
                  result =
                      new net.minecheck.platform.api.CommandResult(
                          true, 0, null, after.subList(before.size(), after.size()));
                  break;
                }
                globals.yield(LuaValue.NIL);
              }
            }
          }
        }
        lastCommandOutput = result;
        if (api != null) {
          api.lastCommandOutput = result;
        }
        return LuaApiContext.commandResultToLua(result);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("runCommand", e);
      }
    }
  }

  /**
   * minecheck.server.waitForPlayer(name, [timeout]) -> boolean
   *
   * <p>Server: pauses until a player with the given name is online. Returns true when they join,
   * false on timeout.
   */
  private final class WaitForPlayer extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String name = args.arg1().checkjstring();
      long deadline = deadline(args, 2);
      try {
        while (true) {
          if (server.isPlayerOnline(name)) {
            return LuaValue.TRUE;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("waitForPlayer", e);
      }
    }
  }

  /**
   * minecheck.server.waitForPlayerLeave(name, [timeout]) -> boolean
   *
   * <p>Server: pauses until a player with the given name disconnects. Returns true immediately if
   * they are not online at call time ("already left"); otherwise waits and returns true on leave,
   * false on timeout.
   */
  private final class WaitForPlayerLeave extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String name = args.arg1().checkjstring();
      long deadline = deadline(args, 2);
      try {
        while (true) {
          if (!server.isPlayerOnline(name)) {
            return LuaValue.TRUE;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("waitForPlayerLeave", e);
      }
    }
  }

  /**
   * minecheck.server.spawnEntity(id, pos, [nbt]) -> table
   *
   * <p>Server: spawns an entity by registry id (e.g. {@code minecraft:cow}) at {@code pos = { x = ,
   * y =, z = }} with optional NBT (Lua table). Returns {@code { success = true, id = <network id>
   * }} or {@code { success = false, error = <message> }}.
   */
  private final class SpawnEntity extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String id = args.arg1().checkjstring();
      double[] pos = parsePos(args.arg(2));
      String nbt = toSnbt(args.arg(3));
      try {
        int entityId = server.spawnEntity(id, pos[0], pos[1], pos[2], nbt);
        LuaTable t = new LuaTable();
        t.set("success", LuaValue.TRUE);
        t.set("id", LuaValue.valueOf(entityId));
        t.set("error", LuaValue.NIL);
        return t;
      } catch (RuntimeException e) {
        return spawnError("spawnEntity", e);
      }
    }
  }

  /**
   * minecheck.server.spawnBlock(id, pos, [nbt], [replace]) -> table
   *
   * <p>Server: sets a block by registry id (e.g. {@code minecraft:stone}) at {@code pos = { x =, y
   * =, z = }} with optional block-entity NBT. {@code replace} (default false) allows overwriting a
   * non-air block. Returns {@code { success = true }} or {@code { success = false, error =
   * <message> }}.
   */
  private final class SpawnBlock extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String id = args.arg1().checkjstring();
      double[] pos = parsePos(args.arg(2));
      String nbt = toSnbt(args.arg(3));
      boolean replace = args.arg(4).optboolean(false);
      try {
        boolean ok = server.spawnBlock(id, (int) pos[0], (int) pos[1], (int) pos[2], nbt, replace);
        LuaTable t = new LuaTable();
        t.set("success", LuaValue.valueOf(ok));
        t.set("error", ok ? LuaValue.NIL : LuaValue.valueOf("position not replaced (occupied)"));
        return t;
      } catch (RuntimeException e) {
        return spawnError("spawnBlock", e);
      }
    }
  }

  /**
   * minecheck.server.spawnItemDrop(id, pos, [count], [nbt]) -> table
   *
   * <p>Server: spawns an item entity (drop) by item registry id (e.g. {@code minecraft:diamond}) at
   * {@code pos = { x =, y =, z = }} with a count (default 1) and optional stack NBT. Returns {@code
   * { success = true, id = <network id> }} or {@code { success = false, error = <message> }}.
   */
  private final class SpawnItemDrop extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String id = args.arg1().checkjstring();
      double[] pos = parsePos(args.arg(2));
      int count = args.arg(3).optint(1);
      String nbt = args.arg(4).isnil() ? "" : toSnbt(args.arg(4));
      try {
        int entityId = server.spawnItemDrop(id, count, pos[0], pos[1], pos[2], nbt);
        LuaTable t = new LuaTable();
        t.set("success", LuaValue.TRUE);
        t.set("id", LuaValue.valueOf(entityId));
        t.set("error", LuaValue.NIL);
        return t;
      } catch (RuntimeException e) {
        return spawnError("spawnItemDrop", e);
      }
    }
  }

  /**
   * minecheck.server.spawnStructure(id, pos) -> table
   *
   * <p>Server: places a structure template by id (e.g. {@code minecraft:igloo/top}) at {@code pos =
   * { x =, y =, z = }}. Returns {@code { success = true }} or {@code { success = false, error =
   * <message> }}.
   */
  private final class SpawnStructure extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String id = args.arg1().checkjstring();
      double[] pos = parsePos(args.arg(2));
      try {
        boolean ok = server.spawnStructure(id, (int) pos[0], (int) pos[1], (int) pos[2]);
        LuaTable t = new LuaTable();
        t.set("success", LuaValue.valueOf(ok));
        t.set("error", LuaValue.NIL);
        return t;
      } catch (RuntimeException e) {
        return spawnError("spawnStructure", e);
      }
    }
  }

  /**
   * minecheck.server.findEntities([type][, tag]) -> table
   *
   * <p>Server: lists live entities in the overworld matching an optional entity type (registry id,
   * e.g. {@code "minecraft:cow"}) and an optional scoreboard tag. With no args it returns all
   * entities. Each entry: {@code { id = <network id>, type = <registry id>, pos = { x =, y =, z =
   * }, tags = { <tag>, ... } }}. Returns an empty table when nothing matches.
   */
  private final class FindEntities extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireServer();
      String type = args.arg1().isnil() ? null : args.arg1().checkjstring();
      String tag = args.arg(2).isnil() ? null : args.arg(2).checkjstring();
      java.util.List<net.minecheck.platform.api.EntityInfo> found;
      try {
        found = server.findEntities(type, tag);
      } catch (RuntimeException e) {
        throw wrap("findEntities", e);
      }
      LuaTable list = new LuaTable();
      int i = 1;
      for (net.minecheck.platform.api.EntityInfo info : found) {
        list.set(i++, entityTable(info));
      }
      return list;
    }
  }

  /**
   * minecheck.client.findNearbyEntities([type]) -> table
   *
   * <p>Client: the entities the client currently knows about (the server has synced them into our
   * loaded chunks) — i.e. what the local player can see and reach, which is the precondition for
   * aiming at and interacting with one. Pass a type to filter (e.g. {@code "minecraft:cow"}).
   *
   * <p>No tag filter: vanilla never syncs entity scoreboard tags to clients, so a client-side
   * entry's {@code tags} is always empty (use the server-side {@link FindEntities} when a tag is
   * the handle). Returns an empty table when the client is not in a world.
   */
  private final class FindNearbyEntities extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireClient();
      String type = args.arg1().isnil() ? null : args.arg1().checkjstring();
      java.util.List<net.minecheck.platform.api.EntityInfo> found;
      try {
        found = client.findNearbyEntities(type);
      } catch (RuntimeException e) {
        throw wrap("findNearbyEntities", e);
      }
      LuaTable list = new LuaTable();
      int i = 1;
      for (net.minecheck.platform.api.EntityInfo info : found) {
        list.set(i++, entityTable(info));
      }
      return list;
    }
  }

  /** Converts an {@link net.minecheck.platform.api.EntityInfo} to a Lua table. */
  private static LuaTable entityTable(net.minecheck.platform.api.EntityInfo info) {
    LuaTable pos = new LuaTable();
    pos.set("x", LuaValue.valueOf(info.x()));
    pos.set("y", LuaValue.valueOf(info.y()));
    pos.set("z", LuaValue.valueOf(info.z()));
    LuaTable tags = new LuaTable();
    int i = 1;
    for (String t : info.tags()) {
      tags.set(i++, LuaValue.valueOf(t));
    }
    LuaTable e = new LuaTable();
    e.set("id", LuaValue.valueOf(info.id()));
    e.set("type", LuaValue.valueOf(info.type()));
    e.set("pos", pos);
    e.set("tags", tags);
    return e;
  }

  /** Builds {@code { success = false, error = msg }} from a spawn failure. */
  private LuaTable spawnError(String action, RuntimeException e) {
    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    LuaTable t = new LuaTable();
    t.set("success", LuaValue.FALSE);
    t.set("id", LuaValue.NIL);
    t.set("error", LuaValue.valueOf(action + ": " + msg));
    return t;
  }

  // ------------------------------------------------------------ packets

  /**
   * minecheck.sendPacket(name, ...) -> boolean
   *
   * <p>Sends a packet on the Minecheck channel: client -> server, or server -> every connected
   * player. Arguments may be nil/boolean/number/string, a string wrapped with {@code
   * minecheck.bytes}, or structured tables (string-keyed maps and 1..n arrays, recursively).
   * Returns false when the channel is unavailable or the connection is not up.
   */
  private final class SendPacket extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String name = args.arg1().checkjstring();
      return LuaValue.valueOf(packets.send(name, packetArgs("sendPacket", args, 2)));
    }
  }

  /**
   * minecheck.sendPacketTo(playerName, name, ...) -> boolean
   *
   * <p>Server: sends a packet to one online player. Returns false when that player is not online
   * (or when called on a client, which has no player list to address).
   */
  private final class SendPacketTo extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String player = args.arg1().checkjstring();
      String name = args.arg(2).checkjstring();
      return LuaValue.valueOf(packets.sendTo(player, name, packetArgs("sendPacketTo", args, 3)));
    }
  }

  /**
   * minecheck.waitForPacket(name[, predicate][, timeout]) -> table | false
   *
   * <p>Waits until a packet with the given name has been received (checking packets that arrived
   * before the call too), optionally gated by a predicate called with the packet's arguments.
   * Returns the packet as {@code { name = <name>, args = { ... } }} (truthy), or false on timeout.
   */
  private final class WaitForPacket extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String name = args.arg1().checkjstring();
      LuaFunction predicate = args.arg(2).isfunction() ? args.arg(2).checkfunction() : null;
      long deadline = deadline(args, predicate != null ? 3 : 2);
      while (true) {
        for (PacketChannel.Packet packet : packets.received(name)) {
          if (predicate == null || matches(name, predicate, packet)) {
            return packet.toLua();
          }
        }
        // Checked after the history above, so a packet a plugin already delivered still counts.
        // A loader that registered no transport can never deliver one, so there is nothing to wait
        // for: answer false now instead of sleeping out a timeout that cannot end differently.
        // An *unavailable* channel is deliberately not short-circuited — it can come up later.
        if (!packets.hasTransport()) {
          return LuaValue.FALSE;
        }
        if (clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        globals.yield(LuaValue.NIL);
      }
    }

    private boolean matches(String name, LuaFunction predicate, PacketChannel.Packet packet) {
      try {
        return predicate.invoke(packet.varargs()).arg1().toboolean();
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("waitForPacket(" + name + ") predicate", e);
      }
    }
  }

  /**
   * minecheck.onPacket(name, handler) -> nil
   *
   * <p>Registers a handler invoked with the packet's arguments whenever a packet with that name is
   * received. Handlers run on the game thread between script steps and must not yield (no `sleep`
   * or `waitFor` inside a handler); an error in one fails the run.
   */
  private final class OnPacket extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String name = args.arg1().checkjstring();
      packets.onPacket(name, args.arg(2).checkfunction());
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.watchPacketChannel(channel) -> boolean
   *
   * <p>Opts in to observing another mod's channel: every payload received on it is handed to the
   * channel's decoder (see {@code registerPacketDecoder}) and then behaves like a packet named
   * after the channel. Returns false when this loader cannot observe that channel.
   */
  private final class WatchPacketChannel extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String channel = args.arg1().checkjstring();
      String direction = null;
      LuaValue extra = args.arg(2);
      if (extra.isstring()) {
        direction = extra.checkjstring();
      } else if (extra.istable()) {
        LuaTable opts = extra.checktable();
        direction = opts.get("direction").optjstring(null);
        if (direction == null) {
          direction = opts.get("phase").optjstring(null);
        }
      }
      try {
        return LuaValue.valueOf(packets.observe(channel, direction));
      } catch (RuntimeException e) {
        throw wrap("watchPacketChannel", e);
      }
    }
  }

  /**
   * minecheck.registerPacketDecoder(channel, decoder) -> nil
   *
   * <p>Gives the script the raw payload bytes of an observed channel (a Lua string) and takes back
   * whatever shape it wants: the decoder's return value becomes the packet's single argument.
   */
  private final class RegisterPacketDecoder extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String channel = args.arg1().checkjstring();
      packets.registerDecoder(channel, args.arg(2).checkfunction());
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.bytes(value) -> table
   *
   * <p>Marks a Lua string as raw bytes for {@code sendPacket} (strings are sent as text otherwise).
   * The marker is otherwise opaque: incoming bytes arrive as plain Lua strings.
   */
  private final class Bytes extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return PacketValues.bytesMarker(args.arg1());
    }
  }

  /**
   * minecheck.int64(value) -> int64
   *
   * <p>An exact 64-bit integer, for values a Lua number cannot hold ({@code reader.readLong} hands
   * back the same type). A string is parsed exactly; a number is converted, which is exact up to
   * 2^53 — pass the string when all 64 bits matter.
   */
  private final class Int64 extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      LuaValue v = args.arg1();
      if (v instanceof LuaInt64 i) {
        return i;
      }
      if (v.isstring()) {
        return LuaInt64.parse(v.tojstring());
      }
      if (v.isnumber()) {
        double d = v.todouble();
        if (d != Math.rint(d) || Double.isInfinite(d) || d < Long.MIN_VALUE || d > Long.MAX_VALUE) {
          throw new LuaError(
              "int64: not a 64-bit integer: " + d + " (pass a string for all 64 bits)");
        }
        return LuaInt64.of((long) d);
      }
      throw new LuaError("int64: expected a number or a decimal string, got " + v.typename());
    }
  }

  /**
   * minecheck.reader(bytes) -> table
   *
   * <p>A cursor over a byte string, for decoding another mod's payload: {@code readByte}, {@code
   * readVarInt} (MC VarInt), {@code readZigZag}, {@code readInt} / {@code readLong} (fixed
   * big-endian), {@code readFloat}, {@code readDouble}, {@code readBool}, {@code readString},
   * {@code readBytes(n)}, {@code readBytesVarInt}, {@code bytes()}, {@code remaining()} and {@code
   * offset()}.
   */
  private final class Reader extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return readerTable(new WireReader(PacketValues.bytesOf("reader", args.arg1())));
    }
  }

  /** Marshals Lua arguments {@code fromIndex..narg} into wire values. */
  private static java.util.List<PacketValue> packetArgs(
      String action, Varargs args, int fromIndex) {
    java.util.List<PacketValue> values = new java.util.ArrayList<>();
    for (int i = fromIndex; i <= args.narg(); i++) {
      values.add(PacketValues.toWire(action, args.arg(i)));
    }
    return values;
  }

  /** One cursor method; {@code op} reads from the shared {@link WireReader}. */
  @FunctionalInterface
  private interface ReadOp {
    LuaValue read(WireReader reader, Varargs args);
  }

  private static final class ReaderMethod extends VarArgFunction {
    private final WireReader reader;
    private final String name;
    private final ReadOp op;

    ReaderMethod(WireReader reader, String name, ReadOp op) {
      this.reader = reader;
      this.name = name;
      this.op = op;
    }

    @Override
    public Varargs invoke(Varargs args) {
      try {
        return op.read(reader, args);
      } catch (WireFormatException e) {
        throw new LuaError("reader." + name + ": " + e.getMessage());
      }
    }
  }

  private static LuaTable readerTable(WireReader reader) {
    LuaTable t = new LuaTable();
    t.set(
        "readByte", new ReaderMethod(reader, "readByte", (r, a) -> LuaValue.valueOf(r.readByte())));
    t.set(
        "readVarInt",
        new ReaderMethod(reader, "readVarInt", (r, a) -> LuaValue.valueOf(r.readVarInt())));
    t.set(
        "readZigZag",
        new ReaderMethod(reader, "readZigZag", (r, a) -> LuaValue.valueOf(r.readZigZag())));
    t.set("readInt", new ReaderMethod(reader, "readInt", (r, a) -> LuaValue.valueOf(r.readInt())));
    // An i64 is exact in Java but not in a Lua number, so it arrives as an int64 value rather than
    // a double that has already lost the low bits; see LuaInt64.
    t.set("readLong", new ReaderMethod(reader, "readLong", (r, a) -> LuaInt64.of(r.readLong())));
    t.set(
        "readFloat",
        new ReaderMethod(reader, "readFloat", (r, a) -> LuaValue.valueOf(r.readFloat())));
    t.set(
        "readDouble",
        new ReaderMethod(reader, "readDouble", (r, a) -> LuaValue.valueOf(r.readDouble())));
    t.set(
        "readBool", new ReaderMethod(reader, "readBool", (r, a) -> LuaValue.valueOf(r.readBool())));
    t.set(
        "readString",
        new ReaderMethod(reader, "readString", (r, a) -> LuaValue.valueOf(r.readString())));
    t.set(
        "readBytes",
        new ReaderMethod(
            reader, "readBytes", (r, a) -> LuaString.valueOf(r.readBytes(a.arg1().checkint()))));
    t.set(
        "readBytesVarInt",
        new ReaderMethod(reader, "readBytesVarInt", (r, a) -> LuaString.valueOf(r.readBytes())));
    t.set(
        "bytes", new ReaderMethod(reader, "bytes", (r, a) -> LuaString.valueOf(r.readRemaining())));
    t.set(
        "remaining",
        new ReaderMethod(reader, "remaining", (r, a) -> LuaValue.valueOf(r.remaining())));
    t.set("offset", new ReaderMethod(reader, "offset", (r, a) -> LuaValue.valueOf(r.offset())));
    return t;
  }

  // ------------------------------------------------------------ utilities

  /** minecheck.log(msg, [level]) -> nil */
  private final class LogAction extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String msg = args.arg1().checkjstring();
      String level = args.arg(2).optjstring("info");
      switch (level.toLowerCase()) {
        case "warn":
          LOG.warning(String.format("[script] %s", msg));
          break;
        case "error":
          LOG.severe(String.format("[script] %s", msg));
          break;
        default:
          LOG.info(String.format("[script] %s", msg));
          break;
      }
      return LuaValue.NIL;
    }
  }

  /** minecheck.sleep(seconds) -> nil */
  private final class Sleep extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      double seconds = args.arg1().checkdouble();
      long deadline = clock.getAsLong() + (long) (seconds * 1000);
      while (clock.getAsLong() < deadline) {
        globals.yield(LuaValue.NIL);
      }
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.wait([seconds]) -> nil
   *
   * <p>Alias of {@code sleep} with an optional duration: an omitted (or non-positive) duration
   * waits one engine tick, which is enough to "let the world move" a frame without a fixed guess.
   */
  private final class Wait extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      double seconds = args.arg1().optdouble(0);
      if (seconds <= 0) {
        globals.yield(LuaValue.NIL); // one tick: "let the world move", with no fixed guess
        return LuaValue.NIL;
      }
      long deadline = clock.getAsLong() + (long) (seconds * 1000);
      while (clock.getAsLong() < deadline) {
        globals.yield(LuaValue.NIL);
      }
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.pauseTicks() -> nil
   *
   * <p>Holds the server this process runs before its next tick's world work — on a client, the
   * singleplayer world's integrated server. The client keeps ticking, so the script and the
   * renderer stay alive while the world stands still; a capture taken now sees a frozen frame
   * rather than whatever the runner managed to render during it.
   *
   * <p>The hold lasts until {@code resumeTicks} or the next {@code stepTicks}. A command is a
   * server tick's work, so {@code runCommand} while held stays queued until the clock moves again.
   */
  private final class PauseTicks extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireTickClock("pauseTicks");
      TickClock.get().pause();
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.stepTicks(ticks[, timeout]) -> nil
   *
   * <p>Advances the world exactly {@code ticks} times and returns once the last one has finished.
   * The ticks run back to back rather than at twenty a second, so a long scene costs a burst of
   * work instead of the game time it represents — the same tick count on a slow runner and a fast
   * one.
   *
   * <p>Implies {@code pauseTicks}: the clock is still held when this returns, which is the point —
   * a capture that follows is a function of the tick count the script chose, not of how many ticks
   * happened to pass while the frame was being drawn.
   */
  private final class StepTicks extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireTickClock("stepTicks");
      long count = args.arg1().checklong();
      if (count < 0) {
        throw new LuaError("stepTicks: ticks must be zero or more, not " + count);
      }
      if (count > MAX_STEP_TICKS) {
        throw new LuaError(
            "stepTicks: at most " + MAX_STEP_TICKS + " ticks per call, not " + count);
      }
      TickClock tickClock = TickClock.get();
      tickClock.pause();
      if (count == 0) {
        return LuaValue.NIL;
      }
      long before = tickClock.stepped();
      long target = before + count;
      tickClock.step(count);
      long deadline = deadline(args, 2);
      while (tickClock.stepped() < target) {
        if (clock.getAsLong() > deadline) {
          throw new LuaError(
              "stepTicks: "
                  + (tickClock.stepped() - before)
                  + " of "
                  + count
                  + " ticks ran before the timeout");
        }
        globals.yield(LuaValue.NIL);
      }
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.uncappedTicks([enabled]) -> nil
   *
   * <p>Drops vanilla's fifty-millisecond cadence: each tick starts as soon as the previous one
   * finished, so the world runs at whatever the machine's milliseconds-per-tick allows — faster
   * than twenty a second on a runner with headroom, and only as fast as its own ticks on one
   * without. Omitting the argument turns it on; {@code false} puts the cadence back.
   *
   * <p>The client is not affected: frames are drawn at the renderer's own rate either way, so a
   * script that wants a specific picture still holds the clock with {@code pauseTicks}/{@code
   * stepTicks}. {@code resumeTicks} and the end of the run both put the cadence back.
   */
  private final class UncappedTicks extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireTickClock("uncappedTicks");
      boolean enabled = args.arg1().optboolean(true);
      TickClock.get().setUncapped(enabled);
      if (enabled && !TickClock.get().pacingHook()) {
        LOG.warning(
            "Minecheck: uncappedTicks is on but no pacing hook has run — this loader's server loop"
                + " keeps its fifty-millisecond cadence");
      }
      return LuaValue.NIL;
    }
  }

  /**
   * minecheck.ownTickClock([enabled]) -> boolean
   *
   * <p>The script's own opt-in to owning the server's tick loop, instead of the {@code
   * ownTickClock} key in {@code config.json}: the same contract, asked for by the suite that needs
   * it rather than set by a build config whose name says "screenshots". Call it at the start of a
   * run, before a world is entered; the grant applies to the rest of the run, and the engine hands
   * the clock back when the run ends however it ends.
   *
   * <p>Omitting the argument turns ownership on; {@code false} withdraws it. Returns whether the
   * clock is owned afterwards — false when asked to turn it off, and false on a loader that bound
   * no tick gate, which has no clock to hold. Withdrawing only takes away this action's grant: a
   * run whose {@code config.json} already said {@code ownTickClock} keeps its clock.
   */
  private final class OwnTickClock extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      boolean enabled = args.arg1().optboolean(true);
      TickClock tickClock = TickClock.get();
      if (enabled && !tickClock.bound()) {
        LOG.warning(
            "Minecheck: ownTickClock: this loader has no tick gate, so there is no clock to own");
        return LuaValue.FALSE;
      }
      tickClock.setScriptOwnership(enabled);
      return LuaValue.valueOf(enabled || config.ownTickClock());
    }
  }

  /** minecheck.resumeTicks() -> nil — hands the loop back to the wall clock. */
  private final class ResumeTicks extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      requireTickClock("resumeTicks", false);
      TickClock.get().resume();
      return LuaValue.NIL;
    }
  }

  /**
   * Refuses an action that needs the tick clock, with a reason instead of a hang.
   *
   * <p>Two states make it unusable and each gets its own sentence: the run did not opt in with
   * {@code ownTickClock}, no loader bound the gate at all, or the gate is bound but no server tick
   * runs here — a client playing on a server another process owns, where the clock belongs to that
   * process and not to this one.
   */
  private void requireTickClock(String action) {
    requireTickClock(action, true);
  }

  /**
   * {@code requireLive} is false for {@code resumeTicks}: handing the loop back is always safe, and
   * the script does it on its way out, when no tick has run recently by definition.
   */
  private void requireTickClock(String action, boolean requireLive) {
    TickClock tickClock = TickClock.get();
    if (!config.ownTickClock() && !tickClock.scriptOwned()) {
      throw new LuaError(
          action
              + ": the tick clock is disabled — call minecheck.ownTickClock() or set"
              + " \"ownTickClock\": true in config/minecheck/config.json to let a script hold the"
              + " world's ticks");
    }
    if (!tickClock.bound()) {
      throw new LuaError(action + ": this loader has no tick gate, so the clock cannot be owned");
    }
    if (requireLive && !tickClock.running() && !tickClock.paused()) {
      throw new LuaError(
          action
              + ": no server tick has run in this process — the tick clock belongs to the server,"
              + " and this client does not run the one it is playing on");
    }
  }

  /**
   * minecheck.server.waitForChunk(chunkX, chunkZ, [timeout]) -> boolean
   *
   * <p>Both sides: pauses until this side holds that chunk, polling {@link #isChunkLoaded(int,
   * int)} once per tick, and returns false on timeout. The client-side companion to {@code
   * loadChunk}: a client cannot ask the server for a chunk, so after moving the player onto a
   * column it waits for the chunk to arrive instead of hand-rolling {@code waitFor(function()
   * return minecheck.client.isChunkLoaded(x, z) end)}.
   */
  private final class WaitForChunk extends VarArgFunction {
    private final boolean unloaded;

    WaitForChunk(boolean unloaded) {
      this.unloaded = unloaded;
    }

    @Override
    public Varargs invoke(Varargs args) {
      int chunkX = (int) Math.floor(args.checkdouble(1));
      int chunkZ = (int) Math.floor(args.checkdouble(2));
      String dimension = null;
      int timeoutIndex = 3;
      LuaValue third = args.arg(3);
      LuaValue fourth = args.arg(4);
      if (third.type() == LuaValue.TSTRING) {
        dimension = third.tojstring();
        timeoutIndex = 4;
      } else if (fourth.type() == LuaValue.TSTRING) {
        dimension = fourth.tojstring();
      }
      long deadline = deadline(args, timeoutIndex);
      try {
        while (true) {
          Boolean state;
          if (needsRemoteChunkQuery(dimension)) {
            state =
                engine == null
                    ? Boolean.FALSE
                    : engine.pollRemoteChunkLoaded(chunkX, chunkZ, dimension);
          } else {
            state = Boolean.valueOf(readChunkLoaded(chunkX, chunkZ, dimension, false));
          }
          if (state != null) {
            boolean loaded = state;
            if (unloaded ? !loaded : loaded) {
              return LuaValue.TRUE;
            }
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap(unloaded ? "waitForChunkUnloaded" : "waitForChunk", e);
      }
    }
  }

  /** minecheck.client.waitForConfigReload([timeout]) -> boolean */
  private final class WaitForConfigReload extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      long deadline = deadline(args, 1);
      try {
        while (!configReloadSettled()) {
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap("waitForConfigReload", e);
      }
    }
  }

  /** minecheck.client.isConfigReloading() -> boolean */
  private final class IsConfigReloading extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      boolean resourceReload = false;
      if (client != null) {
        try {
          resourceReload = !client.isResourceReloadSettled();
        } catch (RuntimeException ignored) {
          resourceReload = false;
        }
      }
      return LuaValue.valueOf(!configChanges.isEmpty() || resourceReload);
    }
  }

  /**
   * True once every config file written through minecheck.files.write has been observed by a
   * watcher/reader (its access time changed) and had a couple of client ticks to apply, and any
   * client resource reload has settled. When the filesystem does not report reads, the file is
   * allowed a short debounce window before it counts as settled.
   */
  private boolean configReloadSettled() {
    if (client != null) {
      try {
        if (!client.isResourceReloadSettled()) return false;
      } catch (RuntimeException ignored) {
        // treat an unavailable check as settled
      }
    }
    if (configChanges.isEmpty()) return true;
    long now = System.currentTimeMillis();
    boolean allSettled = true;
    java.util.Iterator<java.util.Map.Entry<Path, ConfigChange>> it =
        configChanges.entrySet().iterator();
    while (it.hasNext()) {
      ConfigChange change = it.next().getValue();
      if (!Files.isRegularFile(change.path)) {
        it.remove();
        continue;
      }
      boolean read = false;
      try {
        Object attr = Files.getAttribute(change.path, "lastAccessTime");
        if (attr instanceof java.nio.file.attribute.FileTime) {
          java.nio.file.attribute.FileTime atime = (java.nio.file.attribute.FileTime) attr;
          if (change.previousAtime == null
              ? atime.toMillis() > change.writtenAtMs
              : !atime.equals(change.previousAtime)) {
            read = true;
          }
        }
      } catch (IOException ignored) {
        // fall through to debounce
      }
      long elapsed = now - change.writtenAtMs;
      if (read) {
        if (change.observedAtMs < 0) change.observedAtMs = now;
        if (now - change.observedAtMs < 120) {
          allSettled = false;
          continue;
        }
        it.remove();
      } else if (elapsed >= 2500) {
        it.remove();
      } else {
        allSettled = false;
      }
    }
    return allSettled && configChanges.isEmpty();
  }

  /**
   * minecheck.waitFor(condition, [timeout]) -> boolean
   *
   * <p>Also exposed as {@code sleepUntil} ("sleep until this is true"), same semantics.
   */
  private final class WaitFor extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      LuaFunction condition = args.arg1().checkfunction();
      long deadline = deadline(args, 2);
      while (true) {
        if (condition.call().toboolean()) {
          return LuaValue.TRUE;
        }
        if (clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        globals.yield(LuaValue.NIL);
      }
    }
  }

  /**
   * minecheck.playerName() -> string | nil
   *
   * <p>The player name the build launched this run with ({@code -Dminecheck.playerName}), so a
   * server script waits for the player it actually expects instead of repeating a literal that a
   * different dev config silently breaks. {@code nil} when the build pinned none, which lets a
   * script fall back: {@code local name = minecheck.playerName() or "Dev"}.
   */
  private final class PlayerName extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String name = System.getProperty("minecheck.playerName");
      return name == null || name.isBlank() ? LuaValue.NIL : LuaValue.valueOf(name);
    }
  }

  /** minecheck.side() -> "client" | "server" */
  private final class Side extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return LuaValue.valueOf(services.dedicatedServer() ? "server" : "client");
    }
  }

  /**
   * minecheck.client.isIntegratedServer() -> boolean
   *
   * <p>True when this client owns the world it is in - a local world whose integrated server this
   * process runs. False on a dedicated server, on a client joined to a remote one, and outside a
   * world.
   *
   * <p>A suite runs unchanged in both setups, so this is for a script that has a reason of its own
   * to differ: {@code side()} says which process a script is in, and this says which of the two
   * shapes a client is playing in.
   */
  private final class IsIntegratedServer extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return LuaValue.valueOf(client != null && client.isIntegratedServer());
    }
  }

  /**
   * minecheck.client.worldGenSettled() -> boolean
   *
   * <p>True once world chunk generation has settled (no pending chunk work). Designed to be driven
   * by {@code minecheck.waitFor}: pass it as the condition function and it is re-polled every tick.
   *
   * <p>On the client, in a local/integrated world this is true once the integrated server's
   * spawn-region generation is done; outside a world the platform returns true immediately (and
   * logs a console warning). On a dedicated server it reflects that server's own overworld
   * generation. Typically used to settle worldgen before {@code leaveWorld} so the save captures
   * fully-generated spawn chunks instead of re-generating them on rejoin.
   */
  private final class WorldGenSettled extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      // PlatformServices guarantees exactly one of client/server is set:
      // dedicated server -> server platform, client -> client platform.
      if (services.dedicatedServer()) {
        return LuaValue.valueOf(server.isWorldGenSettled());
      }
      return LuaValue.valueOf(client.isWorldGenSettled());
    }
  }

  /**
   * minecheck.client.getWorldTime() -> number | nil
   *
   * <p>The world's daylight time in ticks ({@code 0} sunrise, {@code 6000} noon, {@code 18000}
   * midnight), or {@code nil} outside a world. Both sides: on a client this is the time the client
   * sees, which vanilla keeps in step with the server's.
   */
  private final class GetWorldTime extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      Long ticks;
      try {
        ticks = client != null ? client.worldTime() : server.worldTime();
      } catch (RuntimeException e) {
        throw wrap("getWorldTime", e);
      }
      return ticks == null ? LuaValue.NIL : LuaValue.valueOf(ticks.longValue());
    }
  }

  /**
   * minecheck.client.setWorldTime(ticks) -> boolean
   *
   * <p>Sets the daylight time, so the next phase starts from a pinned time rather than from
   * whatever the previous one advanced it to. False when this process does not own the world's
   * clock — a client playing on somebody else's server — and a negative count is rejected as not a
   * time of day.
   */
  private final class SetWorldTime extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      long ticks = args.arg1().checklong();
      if (ticks < 0) {
        throw new LuaError("setWorldTime: " + ticks + " is not a time of day");
      }
      boolean ok;
      try {
        ok = client != null ? client.setWorldTime(ticks) : server.setWorldTime(ticks);
      } catch (RuntimeException e) {
        throw wrap("setWorldTime", e);
      }
      return LuaValue.valueOf(ok);
    }
  }

  /** minecheck.getWeather() -> "clear" | "rain" | "thunder" | nil (both sides). */
  private final class GetWeather extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String weather;
      try {
        weather = client != null ? client.weather() : server.weather();
      } catch (RuntimeException e) {
        throw wrap("getWeather", e);
      }
      return weather == null ? LuaValue.NIL : LuaValue.valueOf(weather);
    }
  }

  /**
   * minecheck.client.setWeather(weather) -> boolean
   *
   * <p>Sets the weather to {@code "clear"}, {@code "rain"} or {@code "thunder"}, with the same
   * ownership rule as {@code setWorldTime}. An unknown name raises rather than silently doing
   * nothing, because a suite that mistyped it would otherwise keep asserting against the old
   * weather.
   */
  private final class SetWeather extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      String weather = args.arg1().checkjstring().toLowerCase(java.util.Locale.ROOT);
      if (!weather.equals("clear") && !weather.equals("rain") && !weather.equals("thunder")) {
        throw new LuaError("setWeather: \"" + weather + "\" is not clear, rain or thunder");
      }
      boolean ok;
      try {
        ok = client != null ? client.setWeather(weather) : server.setWeather(weather);
      } catch (RuntimeException e) {
        throw wrap("setWeather", e);
      }
      return LuaValue.valueOf(ok);
    }
  }

  /** minecheck.minecraftVersion() -> string */
  private final class MinecraftVersion extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      return LuaValue.valueOf(services.minecraftVersion());
    }
  }

  /** minecheck.config() -> table (read-only view) */
  private final class ConfigView extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      LuaTable t = new LuaTable();
      t.set("script", config.script());
      if (config.coordinator() != null) {
        t.set("coordinator", config.coordinator());
      }
      t.set("failMode", config.failMode());
      t.set("defaultTimeout", config.defaultTimeout());
      t.set("screenshotWidth", config.screenshotWidth());
      t.set("screenshotHeight", config.screenshotHeight());
      t.set("screenshotGuiScale", config.screenshotGuiScale());
      t.set("screenshotScale", config.screenshotScale());
      t.set("screenshotChatVisible", LuaValue.valueOf(config.screenshotChatVisible()));
      t.set(
          "viewWindow",
          LuaValue.valueOf(
              services.client() != null
                  ? GameWindowPolicy.visible(services.configDir().getConfigDirectory())
                  : config.viewWindow()));
      return t;
    }
  }

  /**
   * minecheck.<name>(...) for a plugin action: invoked on the game thread, and re-invoked once per
   * tick for as long as the plugin returns {@link PluginStep#waiting()}.
   */
  private final class PluginActionFn extends VarArgFunction {

    private final PluginRegistry.RegisteredAction registration;

    PluginActionFn(PluginRegistry.RegisteredAction registration) {
      this.registration = registration;
    }

    @Override
    public Varargs invoke(Varargs args) {
      PluginCall call = new ArgsView(args);
      try {
        while (true) {
          PluginStep step = registration.action().run(call);
          if (step == null) {
            throw new LuaError(
                registration.name() + ": plugin returned no step (return PluginStep.done(...))");
          }
          if (step.finished()) {
            return pluginValueToLua(step.result());
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap(registration.name(), e);
      }
    }
  }

  /**
   * minecheck.<name>(...) for a plugin wait condition: yields each tick until the condition holds,
   * then returns true — or false once {@code config.defaultTimeout} seconds elapse, the same budget
   * {@code waitFor} and {@code waitForPlayer} use.
   */
  private final class PluginWaitFn extends VarArgFunction {

    private final PluginRegistry.RegisteredWait registration;

    PluginWaitFn(PluginRegistry.RegisteredWait registration) {
      this.registration = registration;
    }

    @Override
    public Varargs invoke(Varargs args) {
      PluginCall call = new ArgsView(args);
      long deadline = clock.getAsLong() + config.defaultTimeout() * 1000L;
      try {
        while (true) {
          if (registration.condition().satisfied(call)) {
            return LuaValue.TRUE;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          globals.yield(LuaValue.NIL);
        }
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw wrap(registration.name(), e);
      }
    }
  }

  /**
   * {@link PluginCall} over a LuaJ argument list.
   *
   * <p>This class is the boundary: plugin code sees plain Java values only, so no LuaJ type ever
   * leaks into the extension API and a plugin never has to be recompiled against LuaJ.
   */
  private static final class ArgsView implements PluginCall {

    private final Varargs args;

    ArgsView(Varargs args) {
      this.args = args;
    }

    @Override
    public int argCount() {
      return args.narg();
    }

    @Override
    public boolean isNil(int index) {
      return args.arg(index).isnil();
    }

    @Override
    public String optString(int index, String fallback) {
      LuaValue v = args.arg(index);
      return isText(v) ? v.tojstring() : fallback;
    }

    @Override
    public String requireString(int index) {
      LuaValue v = args.arg(index);
      if (!isText(v)) {
        throw new LuaError("expected a string for argument " + index + ", got " + v.typename());
      }
      return v.tojstring();
    }

    @Override
    public double optNumber(int index, double fallback) {
      LuaValue n = args.arg(index).tonumber();
      return n.isnil() ? fallback : n.todouble();
    }

    @Override
    public double requireNumber(int index) {
      LuaValue n = args.arg(index).tonumber();
      if (n.isnil()) {
        throw new LuaError(
            "expected a number for argument " + index + ", got " + args.arg(index).typename());
      }
      return n.todouble();
    }

    @Override
    public boolean optBool(int index, boolean fallback) {
      LuaValue v = args.arg(index);
      return v.isboolean() ? v.toboolean() : fallback;
    }

    @Override
    public java.util.Map<String, Object> tableArg(int index) {
      LuaValue v = args.arg(index);
      return v.istable() ? tableToJava(v.checktable()) : java.util.Map.of();
    }

    @Override
    public Object arg(int index) {
      return argToJava(args.arg(index));
    }

    /**
     * Strings and numbers both read as text (Lua coerces numbers in concatenation); LuaJ's {@code
     * isstring()} is true for numbers too, so check both explicitly rather than rely on it.
     */
    private static boolean isText(LuaValue v) {
      return v.isstring() || v.isnumber();
    }

    private static java.util.Map<String, Object> tableToJava(LuaTable table) {
      java.util.Map<String, Object> out = new java.util.LinkedHashMap<>();
      for (LuaValue key : table.keys()) {
        out.put(key.tojstring(), argToJava(table.get(key)));
      }
      return out;
    }

    private static Object argToJava(LuaValue v) {
      if (v.isnil()) {
        return null;
      }
      if (v.isboolean()) {
        return v.toboolean();
      }
      if (v.isnumber()) {
        return v.todouble();
      }
      if (v.isstring()) {
        return v.tojstring();
      }
      if (v.istable()) {
        LuaTable table = v.checktable();
        return isArrayLike(table) ? tableToList(table) : tableToJava(table);
      }
      return null;
    }

    /** True for a table whose keys are exactly {@code 1..length} — a Lua array, not a record. */
    private static boolean isArrayLike(LuaTable table) {
      int length = table.length();
      if (length == 0) {
        return false;
      }
      for (LuaValue key : table.keys()) {
        if (!key.isint() || key.toint() < 1 || key.toint() > length) {
          return false;
        }
      }
      return true;
    }

    private static java.util.List<Object> tableToList(LuaTable table) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int i = 1; i <= table.length(); i++) {
        out.add(argToJava(table.get(i)));
      }
      return out;
    }
  }

  // ------------------------------------------------------------ live session

  /**
   * minecheck.listen([port][, host]) -> listener
   *
   * <p>A TCP listener on the loopback interface that the script owns: it exists because the script
   * asked for it, it closes when the script ends, and nothing listens otherwise. {@code port} 0
   * (the default) asks the OS for an ephemeral one; the bound port is logged at INFO, which is how
   * a program on the same machine finds an ephemeral listener.
   */
  private final class Listen extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      int port = args.arg(1).optint(0);
      String host = args.arg(2).optjstring(null);
      try {
        LiveListener listener = LiveListener.open(host, port);
        engine.registerLive(listener);
        return listenerTable(listener);
      } catch (LiveException e) {
        throw wrap("listen", e);
      }
    }
  }

  /**
   * Method on a listener handle; {@code handle:accept()} passes the handle, so it is ignored.
   *
   * <p>{@code op} runs inside the poll loop for the ones that wait; the loop is the same
   * cooperative shape every other wait uses: check once, then yield to the next client tick.
   */
  @FunctionalInterface
  private interface LiveOp {
    LuaValue run(Varargs args);
  }

  private final class LiveMethod extends VarArgFunction {
    private final String name;
    private final LiveOp op;

    LiveMethod(String name, LiveOp op) {
      this.name = name;
      this.op = op;
    }

    @Override
    public Varargs invoke(Varargs args) {
      // `handle:method(...)` passes the handle as the first argument; the methods that take
      // arguments must not see it. (`handle.method(...)` does not pass it, so keep the args as they
      // are when the first one is not a table.)
      Varargs rest = args.arg(1).istable() ? args.subargs(2) : args;
      try {
        return op.run(rest);
      } catch (LuaError e) {
        throw e;
      } catch (LiveException e) {
        throw wrap(name, e);
      }
    }
  }

  private LuaTable listenerTable(LiveListener listener) {
    LuaTable t = new LuaTable();
    t.set("port", new LiveMethod("port", args -> LuaValue.valueOf(listener.port())));
    t.set("isOpen", new LiveMethod("isOpen", args -> LuaValue.valueOf(listener.isOpen())));
    t.set(
        "close",
        new LiveMethod(
            "close",
            args -> {
              listener.close();
              return LuaValue.NIL;
            }));
    t.set("accept", new LiveMethod("accept", args -> acceptLoop(listener, args)));
    return t;
  }

  private LuaValue acceptLoop(LiveListener listener, Varargs args) {
    long deadline = deadline(args, 1);
    while (true) {
      LiveConnection conn = listener.poll();
      if (conn != null) {
        engine.registerLive(conn);
        return connectionTable(conn);
      }
      if (clock.getAsLong() > deadline) {
        return LuaValue.NIL;
      }
      globals.yield(LuaValue.NIL);
    }
  }

  private LuaTable connectionTable(LiveConnection conn) {
    LuaTable t = new LuaTable();
    t.set("recv", new LiveMethod("recv", args -> recvLoop(conn, args)));
    t.set(
        "send", new LiveMethod("send", args -> LuaValue.valueOf(conn.send(args.checkjstring(1)))));
    t.set("peer", new LiveMethod("peer", args -> LuaValue.valueOf(conn.peer())));
    t.set("isOpen", new LiveMethod("isOpen", args -> LuaValue.valueOf(conn.isOpen())));
    t.set(
        "close",
        new LiveMethod(
            "close",
            args -> {
              conn.close();
              return LuaValue.NIL;
            }));
    return t;
  }

  private LuaValue recvLoop(LiveConnection conn, Varargs args) {
    long deadline = deadline(args, 1);
    while (true) {
      String line = conn.pollLine();
      if (line != null) {
        return LuaValue.valueOf(line);
      }
      if (!conn.isOpen() || clock.getAsLong() > deadline) {
        return LuaValue.NIL;
      }
      globals.yield(LuaValue.NIL);
    }
  }

  /**
   * minecheck.liveAttach([port][, timeout]) -> int | nil
   *
   * <p>The builtin served breakpoint: listen, report the port, accept one client and serve it until
   * it disconnects, then return the number of chunks served ({@code nil} when no client attached
   * before the timeout). Every line the client sends is a Lua chunk evaluated in the running
   * script's globals, so a served chunk can read script state and call any {@code minecheck}
   * action; the reply is one line, {@code ok <value>} or {@code err <message>}.
   *
   * <p>Because the script is parked inside this call, a chunk that blocks (a {@code sleep}, a
   * {@code waitFor}, a {@code joinServer}) simply suspends the script again and resumes when its
   * condition holds — the game keeps ticking, and the client waits for the chunk to finish before
   * its reply.
   */
  private final class LiveAttach extends VarArgFunction {
    @Override
    public Varargs invoke(Varargs args) {
      int port = args.arg(1).optint(0);
      double timeoutSeconds = args.arg(2).optdouble(config.defaultTimeout());

      LiveListener listener;
      try {
        listener = LiveListener.open(null, port);
      } catch (LiveException e) {
        throw wrap("liveAttach", e);
      }
      engine.registerLive(listener);
      try {
        long deadline = clock.getAsLong() + (long) (timeoutSeconds * 1000);
        LiveConnection conn = null;
        while (conn == null) {
          conn = listener.poll();
          if (conn != null) {
            break;
          }
          if (clock.getAsLong() > deadline) {
            return LuaValue.NIL;
          }
          globals.yield(LuaValue.NIL);
        }
        engine.registerLive(conn);
        LOG.info(String.format("Minecheck: live client attached (%s)", conn.peer()));

        int served = 0;
        while (true) {
          long lineDeadline = clock.getAsLong() + (long) (timeoutSeconds * 1000);
          String line;
          while (true) {
            try {
              line = conn.pollLine();
            } catch (LiveException e) {
              // A line over the cap is the client's error, not the run's: answer it and move on so
              // the session stays usable.
              conn.send("err " + oneLine(e.getMessage()));
              line = null;
              lineDeadline = clock.getAsLong();
              break;
            }
            if (line != null || !conn.isOpen() || clock.getAsLong() > lineDeadline) {
              break;
            }
            globals.yield(LuaValue.NIL);
          }
          if (line == null) {
            break;
          }
          served++;
          if (!conn.send(evaluate(line))) {
            break;
          }
        }
        LOG.info(String.format("Minecheck: live client detached after %d chunk(s)", served));
        conn.close();
        return LuaValue.valueOf(served);
      } catch (LiveException e) {
        throw wrap("liveAttach", e);
      } finally {
        listener.close();
      }
    }
  }

  /** Runs one served chunk against the script's globals and formats the one-line reply. */
  private String evaluate(String source) {
    try {
      LuaValue chunk = globals.load(source, "@live");
      Varargs out = chunk.invoke(LuaValue.NONE);
      if (out.narg() == 0 || out.arg(1).isnil()) {
        return "ok";
      }
      return "ok " + oneLine(out.arg(1).tojstring());
    } catch (LuaError e) {
      return "err " + oneLine(String.valueOf(e.getMessage()));
    } catch (RuntimeException e) {
      String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
      return "err " + oneLine(msg);
    }
  }

  /** One reply is one line: a chunk's message must not smuggle a second frame in. */
  private static String oneLine(String text) {
    return text == null ? "" : text.replace("\r", " ").replace("\n", " ");
  }
}
