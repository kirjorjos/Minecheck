package net.minecheck.loader.forge;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecheck.common.bootstrap.MinecheckBootstrap;
import net.minecheck.common.script.ScriptEngine;
import net.minecheck.common.tick.TickClock;
import net.minecheck.platform.api.ConfigDirProvider;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.RecipeViewer;
import net.minecheck.platform.api.RecipeViewers;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.server.MinecraftServer;
//? if 1.4.7 {
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.ITickHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.TickType;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.TickRegistry;
import cpw.mods.fml.relauncher.Side;
import java.util.EnumSet;
import net.minecheck.platform.api.PlatformServicesBase;
import net.minecraftforge.common.MinecraftForge;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.concurrent.CompletableFuture;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import java.util.concurrent.CompletableFuture;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
//?}
//? if 1.12 || 1.12.2 {
import java.util.concurrent.CompletableFuture;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
import java.util.concurrent.CompletableFuture;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import java.util.concurrent.CompletableFuture;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
//?}
/**
 * The Forge 1.4.7 entrypoint.
 *
 * <p>This line predates FML's event bus: the mod class is constructed by Forge, its lifecycle
 * arrives as {@code @Mod.EventHandler}-style annotation methods, and ticks are an {@link
 * ITickHandler} registered with {@link TickRegistry}. The only event bus 1.4.7 has is Forge's
 * gameplay bus, which is where the client's sound refusal is registered.
 *
 * <p>Client-only types live in {@link ForgeClientHooks} for the same reason as on the newer lines:
 * loading that class on a dedicated server would name client classes.
 */
  /**
   * Makes this process's Minecheck log lines reach the console.
   *
   * <p>1.4.7's FML installs handlers for the loggers it knows by name and leaves the root logger
   * without one, so a {@code java.util.logging} logger of the mod's own wrote nowhere: the run
   * looked silent even while it was failing, which is exactly when the lines matter. Installed only
   * when nothing above this logger would print, so a launcher that already routes it keeps its own
   * formatting.
   */
  /** The process's one entrypoint; the platform reaches it through this. */
  /**
   * The client-only hooks, held for the run's lifetime: the 1.4.7 event bus keeps no strong
   * reference of its own to a registered listener, so an inline instance could be collected and
   * then silently stop receiving events.
   */
  /** The running dedicated or integrated server, published for the client platform's queries. */
  /**
   * The worker an engine step runs on.
   *
   * <p>One at a time, on its own thread: the client tick cannot resume the script inline (LuaJ
   * refuses to yield on the JVM's main thread, and every {@code waitFor} does), and a shared pool
   * gives no way to say why a step never ran — this thread's name and its failures are in the log.
   */
  /**
   * A throwable as one log line.
   *
   * <p>This line's FML formatter prints a record's message and nothing else, so a throwable handed
   * to the logger on its own showed up as a bare sentence with no type and no stack: the name of
   * the failure has to be in the message.
   */
    // Read from the loader rather than a constant: a hardcoded version silently reports the wrong
    // one the moment this build supports another Minecraft version.
      // 1.4.7 loads translations by exact case, and the pinned options.txt carries the modern
      // lowercase code; the client reads these settings right after this event.
    // Both sides have one. A dedicated server needs it to answer every server-side script action,
    // and a client needs it to query its integrated server.
    // No recipe viewer is bridged on 1.4.7: EMI and REI do not exist for it, and JEI's 1.x line
    // predates the API these bridges were written against. The Lua API is unchanged.
            // Case-insensitively, because this line's own ids are not the lowercase ones the Lua
            // API documents: Forge registers itself as "Forge".
    // The pre-1.9 backport: every node before 1.9 ships its own structure block.
    // `/summon` is spawned through the platform: 1.4.7 has no command to spawn an entity with,
    // and this is the same spawn the Lua surface's own `spawn` uses.
    // Ticks arrive through FML's tick registry on 1.4.7: one handler instance on each side, so the
    // shared fields are updated from whichever side is ticking.
  /** Client setup: this line has no key-binding registry, so the camera toggle is polled. */
    // Script calls arrive on the engine's worker thread; the work that touches the game runs here.
    // A leave a script asked for runs here, not on a scheduled-task queue: the world teardown
    // queues a client task and waits for it, which cannot happen while that queue is draining.
      // Not inline: the client tick runs on the JVM's main thread, and LuaJ refuses to yield a
      // coroutine resumed there ("cannot yield main thread") — which every waitFor does. Hand the
      // tick to a worker like the server path does, one at a time.
    // Before the queue below runs: a script read must see the clock the run holds, not the tick the
    // world just added to it.
    // `/setblock` and `/fill` are not commands this line has; they are registered once the server
    // exists so a client's chat commands reach them. Idempotent, so ticking is harmless.
    // Payloads can arrive on a network thread during login; this is the tick boundary they are
    // handed over at.
    // A client runs an integrated server too; ticking the engine from both would resume one
    // coroutine from two threads at once. The client tick is the single driver there.
  /** The running server, or {@code null} before one exists. */
  /** The server-side platform, or {@code null} before the run built one. */
//? if 1.4.7 {
@Mod(modid = "minecheck", name = "Minecheck", acceptedMinecraftVersions = "*")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private static void ensureLogVisible() {
    for (java.util.logging.Logger logger = LOG; logger != null; logger = logger.getParent()) {
      if (logger.getHandlers().length > 0) {
        return;
      }
    }
    java.util.logging.ConsoleHandler handler = new java.util.logging.ConsoleHandler();
    handler.setFormatter(
        new java.util.logging.Formatter() {
          @Override
          public String format(java.util.logging.LogRecord record) {
            return String.format(
                "[%1$tT] [Minecheck/%2$s] %3$s%n",
                new java.util.Date(record.getMillis()), record.getLevel(), formatMessage(record));
          }
        });
    LOG.addHandler(handler);
    LOG.setUseParentHandlers(false);
  }

  private static volatile ForgeEntrypoint instance;

  private boolean dedicated;
  private ForgeClientPlatform client;

  private ForgeClientHooks clientHooks;

  private ForgeServerPlatform serverPlatform;
  private ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;

  private volatile MinecraftServer server;

  private static String describe(Throwable thrown) {
    StringBuilder out = new StringBuilder(String.valueOf(thrown));
    StackTraceElement[] frames = thrown.getStackTrace();
    for (int i = 0; i < Math.min(8, frames.length); i++) {
      out.append("\n    at ").append(frames[i]);
    }
    return out.toString();
  }

  private static final java.util.concurrent.ExecutorService SCRIPT_WORKER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          task -> {
            Thread thread = new Thread(task, "Minecheck script tick");
            thread.setDaemon(true);
            return thread;
          });

  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickSkippedReported = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  private final ITickHandler ticker =
      new ITickHandler() {
        @Override
        public void tickStart(EnumSet<TickType> types, Object... data) {
          if (types.contains(TickType.CLIENT)) {
            tickClientStart();
          }
          if (types.contains(TickType.SERVER)) {
            TickClock.get().awaitTick();
            if (serverPlatform != null) {
              serverPlatform.rememberWorldTime();
            }
          }
          if (types.contains(TickType.RENDER) && client != null) {
            client.pinRenderTickDelta();
          }
        }

        @Override
        public void tickEnd(EnumSet<TickType> types, Object... data) {
          if (types.contains(TickType.SERVER)) {
            tickServerEnd();
          }
          if (types.contains(TickType.CLIENT)) {
            tickClientEnd();
          }
          if (types.contains(TickType.RENDER) && client != null && engine != null) {
            ForgeClientPlatform.notifyFrameDrawn();
          }
        }

        @Override
        public EnumSet<TickType> ticks() {
          return EnumSet.of(TickType.CLIENT, TickType.SERVER, TickType.RENDER);
        }

        @Override
        public String getLabel() {
          return "Minecheck";
        }
      };

  @Mod.PreInit
  public void preInit(FMLPreInitializationEvent event) {
    instance = this;
    ensureLogVisible();
    Path configDir = Loader.instance().getConfigDir().toPath();
    String mcVersion = Loader.instance().getMCVersionString().replace("Minecraft ", "").trim();

    dedicated = FMLCommonHandler.instance().getSide().isServer();
    client = dedicated ? null : new ForgeClientPlatform(configDir);
    clientHooks = dedicated ? null : new ForgeClientHooks();
    if (!dedicated) {
      ForgeClientHooks.canonicaliseLanguage();
    }
    serverPlatform = new ForgeServerPlatform();
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServicesBase() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            if (Loader.isModLoaded(modId)) {
              return true;
            }
            for (ModContainer mod : Loader.instance().getModList()) {
              if (mod.getModId().equalsIgnoreCase(modId)) {
                return true;
              }
            }
            return false;
          }
        };

    net.minecheck.loader.forge.structure.MinecheckStructureCompat.register();

    TickClock.get().bind("forge");

    LegacyCommandShim.setSpawner(
        new LegacyCommandShim.Spawner() {
          @Override
          public int spawn(String id, int x, int y, int z, String nbt) {
            return serverPlatform.spawnEntity(id, x, y, z, nbt);
          }
        });

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    TickRegistry.registerTickHandler(ticker, Side.SERVER);
    if (!dedicated) {
      TickRegistry.registerTickHandler(ticker, Side.CLIENT);
      MinecraftForge.EVENT_BUS.register(clientHooks);
    }
  }

  @Mod.Init
  public void init(FMLInitializationEvent event) {
    if (!dedicated && client != null) {
      client.installCameraBindings();
      client.allowUnfocusedPlay();
    }
  }

  private void tickClientStart() {
    if (client == null) {
      return;
    }
    ForgeClientPlatform.markClientThread();
    ForgeClientPlatform.drainClientTasks();
    ForgeClientPlatform.applyPendingInput();
    client.applyPendingLeave();
    client.applyPendingQuit();
    ForgeSilentSound.shutDownDevice();
    client.camera().tick();
    ForgeClientHooks.tickStart();
  }

  private void tickClientEnd() {
    if (client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      if (clientTickSkippedReported.compareAndSet(false, true)) {
        LOG.info(
            "Minecheck: the client tick is not driving a script (engine "
                + (e == null ? "absent" : "finished")
                + ")");
      }
      return;
    }
    client.pinClientClock();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      if (clientTickRunning.compareAndSet(false, true)) {
        SCRIPT_WORKER.execute(
            () -> {
              try {
                e.tick();
              } catch (Throwable thrown) {
                LOG.log(java.util.logging.Level.WARNING,
                "Minecheck: the client tick threw: " + describe(thrown));
              } finally {
                clientTickRunning.set(false);
              }
            });
      }
    }
  }

  private void tickServerEnd() {
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    MinecraftServer s = MinecraftServer.getServer();
    if (s == null) {
      return;
    }
    this.server = s;
    serverPlatform.holdWorldTime();
    serverPlatform.setServer(s);
    LegacyBlockCommands.register(s);
    ForgeNetworkPlatform.drainServerTasks();
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (!dedicated) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      SCRIPT_WORKER.execute(
          () -> {
            try {
              e.tick();
            } catch (Throwable thrown) {
              LOG.log(java.util.logging.Level.WARNING,
                "Minecheck: the server tick threw: " + describe(thrown));
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }

  public static MinecraftServer server() {
    ForgeEntrypoint entrypoint = instance;
    return entrypoint == null ? null : entrypoint.server;
  }

  public static ForgeServerPlatform serverPlatform() {
    ForgeEntrypoint entrypoint = instance;
    return entrypoint == null ? null : entrypoint.serverPlatform;
  }
}
//?}
//? if 1.7.10 {
@Mod(modid = "minecheck", name = "Minecheck", acceptableRemoteVersions = "*")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private static volatile ForgeEntrypoint instance;

  private boolean dedicated;
  private ForgeClientPlatform client;

  private ForgeClientHooks clientHooks;

  private ForgeServerPlatform serverPlatform;
  private ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;

  private volatile MinecraftServer server;

  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    instance = this;
    Path configDir = Loader.instance().getConfigDir().toPath();
    String mcVersion = Loader.instance().getMCVersionString().replace("Minecraft ", "").trim();

    dedicated = FMLCommonHandler.instance().getSide().isServer();
    client = dedicated ? null : new ForgeClientPlatform(configDir, this);
    clientHooks = dedicated ? null : new ForgeClientHooks();
    serverPlatform = new ForgeServerPlatform();
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            if (Loader.isModLoaded(modId)) {
              return true;
            }
            for (ModContainer mod : Loader.instance().getModList()) {
              if (mod.getModId().equalsIgnoreCase(modId)) {
                return true;
              }
            }
            return false;
          }
        };

    net.minecheck.loader.forge.structure.MinecheckStructureCompat.register(this);

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    FMLCommonHandler.instance().bus().register(this);
    if (!dedicated) {
      MinecraftForge.EVENT_BUS.register(clientHooks);
      FMLCommonHandler.instance().bus().register(clientHooks);
    }
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    if (!dedicated && client != null) {
      client.installCameraBindings();
      client.allowUnfocusedPlay();
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.START && client != null) {
      client.pinRenderTickDelta();
      return;
    }
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        ForgeClientPlatform.applyPendingInput();
        client.applyPendingLeave();
        client.applyPendingQuit();
        ForgeSilentSound.shutDownDevice();
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      if (clientTickRunning.compareAndSet(false, true)) {
        CompletableFuture.runAsync(
            () -> {
              try {
                e.tick();
              } finally {
                clientTickRunning.set(false);
              }
            });
      }
    }
  }

  public static MinecraftServer server() {
    ForgeEntrypoint entrypoint = instance;
    return entrypoint == null ? null : entrypoint.server;
  }

  @SubscribeEvent
  public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null || dedicated && serverPlatform == null) {
      return;
    }
    if (event.player instanceof EntityPlayerMP) {
      ForgeServerChannelTap.installFor((EntityPlayerMP) event.player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (s == null) {
      return;
    }
    this.server = s;
    serverPlatform.setServer(s);
    ForgeNetworkPlatform.drainServerTasks();
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (!dedicated) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
@Mod(modid = "minecheck", name = "Minecheck", acceptableRemoteVersions = "*")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private static volatile ForgeEntrypoint instance;

  private boolean dedicated;
  private ForgeClientPlatform client;

  private ForgeClientHooks clientHooks;

  private ForgeServerPlatform serverPlatform;
  private ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;

  private volatile MinecraftServer server;

  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    instance = this;
    Path configDir = Loader.instance().getConfigDir().toPath();
    String mcVersion = Loader.instance().getMCVersionString().replace("Minecraft ", "").trim();

    dedicated = FMLCommonHandler.instance().getSide().isServer();
    client = dedicated ? null : new ForgeClientPlatform(configDir, this);
    clientHooks = dedicated ? null : new ForgeClientHooks();
    serverPlatform = new ForgeServerPlatform();
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            if (Loader.isModLoaded(modId)) {
              return true;
            }
            for (ModContainer mod : Loader.instance().getModList()) {
              if (mod.getModId().equalsIgnoreCase(modId)) {
                return true;
              }
            }
            return false;
          }
        };

    net.minecheck.loader.forge.structure.MinecheckStructureCompat.register(this);

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    FMLCommonHandler.instance().bus().register(this);
    if (!dedicated) {
      MinecraftForge.EVENT_BUS.register(clientHooks);
      FMLCommonHandler.instance().bus().register(clientHooks);
    }
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    if (!dedicated && client != null) {
      client.installCameraBindings();
      client.allowUnfocusedPlay();
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.START && client != null) {
      client.pinRenderTickDelta();
      return;
    }
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        ForgeClientPlatform.applyPendingInput();
        client.applyPendingLeave();
        client.applyPendingQuit();
        ForgeSilentSound.shutDownDevice();
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      if (clientTickRunning.compareAndSet(false, true)) {
        CompletableFuture.runAsync(
            () -> {
              try {
                e.tick();
              } finally {
                clientTickRunning.set(false);
              }
            });
      }
    }
  }

  public static MinecraftServer server() {
    ForgeEntrypoint entrypoint = instance;
    return entrypoint == null ? null : entrypoint.server;
  }

  @SubscribeEvent
  public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null || dedicated && serverPlatform == null) {
      return;
    }
    if (event.player instanceof EntityPlayerMP) {
      ForgeServerChannelTap.installFor((EntityPlayerMP) event.player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (s == null) {
      return;
    }
    this.server = s;
    serverPlatform.setServer(s);
    ForgeNetworkPlatform.drainServerTasks();
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (!dedicated) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
@Mod(modid = "minecheck", name = "Minecheck", acceptableRemoteVersions = "*")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private static volatile ForgeEntrypoint instance;

  private boolean dedicated;
  private ForgeClientPlatform client;

  private ForgeClientHooks clientHooks;

  private ForgeServerPlatform serverPlatform;
  private ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;

  private volatile MinecraftServer server;

  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    instance = this;
    Path configDir = Loader.instance().getConfigDir().toPath();
    String mcVersion = Loader.instance().getMCVersionString().replace("Minecraft ", "").trim();

    dedicated = FMLCommonHandler.instance().getSide().isServer();
    client = dedicated ? null : new ForgeClientPlatform(configDir);
    clientHooks = dedicated ? null : new ForgeClientHooks();
    serverPlatform = new ForgeServerPlatform();
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            if (Loader.isModLoaded(modId)) {
              return true;
            }
            for (ModContainer mod : Loader.instance().getModList()) {
              if (mod.getModId().equalsIgnoreCase(modId)) {
                return true;
              }
            }
            return false;
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    FMLCommonHandler.instance().bus().register(this);
    if (!dedicated) {
      MinecraftForge.EVENT_BUS.register(clientHooks);
      FMLCommonHandler.instance().bus().register(clientHooks);
    }
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    if (!dedicated && client != null) {
      client.installCameraBindings();
      client.allowUnfocusedPlay();
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.START && client != null) {
      client.pinRenderTickDelta();
      return;
    }
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        ForgeClientPlatform.applyPendingInput();
        client.applyPendingLeave();
        client.applyPendingQuit();
        ForgeSilentSound.shutDownDevice();
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      if (clientTickRunning.compareAndSet(false, true)) {
        CompletableFuture.runAsync(
            () -> {
              try {
                e.tick();
              } finally {
                clientTickRunning.set(false);
              }
            });
      }
    }
  }

  public static MinecraftServer server() {
    ForgeEntrypoint entrypoint = instance;
    return entrypoint == null ? null : entrypoint.server;
  }

  @SubscribeEvent
  public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null || dedicated && serverPlatform == null) {
      return;
    }
    if (event.player instanceof EntityPlayerMP) {
      ForgeServerChannelTap.installFor((EntityPlayerMP) event.player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (s == null) {
      return;
    }
    this.server = s;
    serverPlatform.setServer(s);
    ForgeNetworkPlatform.drainServerTasks();
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (!dedicated) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.12 {
@Mod(modid = "minecheck", name = "Minecheck", acceptableRemoteVersions = "*")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private boolean dedicated;
  private ForgeClientPlatform client;

  private ForgeClientHooks clientHooks;

  private ForgeServerPlatform serverPlatform;
  private ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    Path configDir = Loader.instance().getConfigDir().toPath();
    String mcVersion = Loader.instance().getMCVersionString().replace("Minecraft ", "").trim();

    dedicated = FMLCommonHandler.instance().getSide().isServer();
    client = dedicated ? null : new ForgeClientPlatform();
    clientHooks = dedicated ? null : new ForgeClientHooks();
    serverPlatform = new ForgeServerPlatform();
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return Loader.isModLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      MinecraftForge.EVENT_BUS.register(clientHooks);
    }
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    if (!dedicated && client != null) {
      client.installCameraBindings();
      client.allowUnfocusedPlay();
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.START && client != null) {
      client.pinRenderTickDelta();
      return;
    }
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.applyPendingLeave();
        client.applyPendingWorldStart();
        ForgeSilentSound.shutDownDevice();
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      if (clientTickRunning.compareAndSet(false, true)) {
        CompletableFuture.runAsync(
            () -> {
              try {
                e.tick();
              } finally {
                clientTickRunning.set(false);
              }
            });
      }
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null || dedicated && serverPlatform == null) {
      return;
    }
    if (event.player instanceof EntityPlayerMP) {
      ForgeServerChannelTap.installFor((EntityPlayerMP) event.player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (!dedicated) {
      return;
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.12.2 {
@Mod(modid = "minecheck", name = "Minecheck", acceptableRemoteVersions = "*")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private boolean dedicated;
  private ForgeClientPlatform client;

  private ForgeClientHooks clientHooks;

  private ForgeServerPlatform serverPlatform;
  private ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean clientTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  @Mod.EventHandler
  public void preInit(FMLPreInitializationEvent event) {
    Path configDir = Loader.instance().getConfigDir().toPath();
    String mcVersion = Loader.instance().getMCVersionString().replace("Minecraft ", "").trim();

    dedicated = FMLCommonHandler.instance().getSide().isServer();
    client = dedicated ? null : new ForgeClientPlatform();
    clientHooks = dedicated ? null : new ForgeClientHooks();
    serverPlatform = new ForgeServerPlatform();
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return Loader.isModLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      MinecraftForge.EVENT_BUS.register(clientHooks);
    }
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    if (!dedicated && client != null) {
      client.installCameraBindings();
      client.allowUnfocusedPlay();
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.START && client != null) {
      client.pinRenderTickDelta();
      return;
    }
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.applyPendingLeave();
        ForgeSilentSound.shutDownDevice();
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      if (clientTickRunning.compareAndSet(false, true)) {
        CompletableFuture.runAsync(
            () -> {
              try {
                e.tick();
              } finally {
                clientTickRunning.set(false);
              }
            });
      }
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null || dedicated && serverPlatform == null) {
      return;
    }
    if (event.player instanceof EntityPlayerMP) {
      ForgeServerChannelTap.installFor((EntityPlayerMP) event.player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (!dedicated) {
      return;
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.14.4 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private final boolean dedicated;
  private final ForgeClientPlatform client;

  private final ForgeClientHooks clientHooks;

  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    clientHooks = dedicated ? null : new ForgeClientHooks();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onClientSetup);
      MinecraftForge.EVENT_BUS.register(clientHooks);
    }
  }

  private void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
    client.installCameraBindings();
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        ForgeSilentSound.shutDownDevice();
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    client.hideWindowIfConfigured();
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.15.2 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onClientSetup);
    }
  }

  private void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
    client.installCameraBindings();
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.16.4 || 1.16.5 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onClientSetup);
    }
  }

  private void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
    event.enqueueWork(client::installCameraBindings);
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      client.allowUnfocusedPlay();
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.18.1 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onClientSetup);
    }
  }

  private void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
    event.enqueueWork(client::installCameraBindings);
  }

  private final AtomicBoolean builtinWarmed = new AtomicBoolean();

  private void warmBuiltinRegistryAccess() {
    long start = System.nanoTime();
    try {
      net.minecraft.core.RegistryAccess.builtin();
      java.util.logging.Logger.getLogger("Minecheck")
          .info(
              String.format(
                  "built the builtin registry copy in %d ms, before any world join",
                  (System.nanoTime() - start) / 1_000_000));
    } catch (RuntimeException e) {
      java.util.logging.Logger.getLogger("Minecheck")
          .warning(String.format("could not build the builtin registry copy: %s", e));
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (client.isBootComplete() && builtinWarmed.compareAndSet(false, true)) {
      warmBuiltinRegistryAccess();
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.18.2 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("roughlyenoughitems")) {
      viewers.add(new ForgeReiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onClientSetup);
    }
  }

  private void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
    event.enqueueWork(client::installCameraBindings);
  }

  private final AtomicBoolean builtinWarmed = new AtomicBoolean();

  private void warmBuiltinRegistryAccess() {
    long start = System.nanoTime();
    try {
      net.minecraft.core.RegistryAccess.BUILTIN.get();
      java.util.logging.Logger.getLogger("Minecheck")
          .info(
              String.format(
                  "built the builtin registry copy in %d ms, before any world join",
                  (System.nanoTime() - start) / 1_000_000));
    } catch (RuntimeException e) {
      java.util.logging.Logger.getLogger("Minecheck")
          .warning(String.format("could not build the builtin registry copy: %s", e));
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (client.isBootComplete() && builtinWarmed.compareAndSet(false, true)) {
      warmBuiltinRegistryAccess();
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.19 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("roughlyenoughitems")) {
      viewers.add(new ForgeReiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  private final AtomicBoolean builtinWarmed = new AtomicBoolean();

  private void warmBuiltinRegistryAccess() {
    long start = System.nanoTime();
    try {
      net.minecraft.core.RegistryAccess.BUILTIN.get();
      java.util.logging.Logger.getLogger("Minecheck")
          .info(
              String.format(
                  "built the builtin registry copy in %d ms, before any world join",
                  (System.nanoTime() - start) / 1_000_000));
    } catch (RuntimeException e) {
      java.util.logging.Logger.getLogger("Minecheck")
          .warning(String.format("could not build the builtin registry copy: %s", e));
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (client.isBootComplete() && builtinWarmed.compareAndSet(false, true)) {
      warmBuiltinRegistryAccess();
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.19.2 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("emi")) {
      viewers.add(new ForgeEmiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("roughlyenoughitems")) {
      viewers.add(new ForgeReiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  private final AtomicBoolean builtinWarmed = new AtomicBoolean();

  private void warmBuiltinRegistryAccess() {
    long start = System.nanoTime();
    try {
      net.minecraft.core.RegistryAccess.BUILTIN.get();
      java.util.logging.Logger.getLogger("Minecheck")
          .info(
              String.format(
                  "built the builtin registry copy in %d ms, before any world join",
                  (System.nanoTime() - start) / 1_000_000));
    } catch (RuntimeException e) {
      java.util.logging.Logger.getLogger("Minecheck")
          .warning(String.format("could not build the builtin registry copy: %s", e));
    }
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    if (client.isBootComplete() && builtinWarmed.compareAndSet(false, true)) {
      warmBuiltinRegistryAccess();
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("emi")) {
      viewers.add(new ForgeEmiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("roughlyenoughitems")) {
      viewers.add(new ForgeReiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.20.4 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("roughlyenoughitems")) {
      viewers.add(new ForgeReiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.21 || 1.21.1 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new ForgeJeiRecipeViewer());
    }

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.21.4 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    TickEvent.RenderTickEvent.BUS.addListener(this::onRenderTick);
    TickEvent.ClientTickEvent.BUS.addListener(this::onClientTick);
    TickEvent.ServerTickEvent.BUS.addListener(this::onServerTick);
    net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.BUS.addListener(
        this::onPlayerLogin);
    if (!dedicated) {
      net.minecraftforge.client.event.RegisterKeyMappingsEvent.getBus(
              net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModBusGroup())
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        client.camera().tick();
      }
      return;
    }
    if (event.phase != TickEvent.Phase.END || client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      TickClock.get().awaitTick();
      return;
    }
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.getServer();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 1.21.10 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.get().isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    TickEvent.RenderTickEvent.Post.BUS.addListener(this::onRenderTick);
    TickEvent.ClientTickEvent.Pre.BUS.addListener(this::onClientTickPre);
    TickEvent.ClientTickEvent.Post.BUS.addListener(this::onClientTickPost);
    TickEvent.ServerTickEvent.Pre.BUS.addListener(this::onServerTickPre);
    TickEvent.ServerTickEvent.Post.BUS.addListener(this::onServerTickPost);
    net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.BUS.addListener(
        this::onPlayerLogin);
    if (!dedicated) {
      net.minecraftforge.client.event.RegisterKeyMappingsEvent.getBus(
              net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModBusGroup())
          .addListener(this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  public void onRenderTick(TickEvent.RenderTickEvent.Post event) {
    if (client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  public void onClientTickPre(TickEvent.ClientTickEvent.Pre event) {
    if (client != null) {
      client.camera().tick();
    }
  }

  public void onClientTickPost(TickEvent.ClientTickEvent.Post event) {
    if (client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  public void onServerTickPre(TickEvent.ServerTickEvent.Pre event) {
    TickClock.get().awaitTick();
  }

  public void onServerTickPost(TickEvent.ServerTickEvent.Post event) {
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.server();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
@Mod("minecheck")
public class ForgeEntrypoint {

  private final boolean dedicated;
  private final ForgeClientPlatform client;
  private final ForgeServerPlatform serverPlatform;
  private final ForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public ForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    String mcVersion =
        ModList.getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    final List<RecipeViewer> viewers = new ArrayList<>();

    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return mcVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> configDir;
          }

          @Override
          public net.minecheck.platform.api.ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return dedicated;
          }

          @Override
          public NetworkPlatform network() {
            return network;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return ModList.isLoaded(modId);
          }
        };

    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    TickEvent.RenderTickEvent.Post.BUS.addListener(this::onRenderTick);
    TickEvent.ClientTickEvent.Pre.BUS.addListener(this::onClientTickPre);
    TickEvent.ClientTickEvent.Post.BUS.addListener(this::onClientTickPost);
    TickEvent.ServerTickEvent.Pre.BUS.addListener(this::onServerTickPre);
    TickEvent.ServerTickEvent.Post.BUS.addListener(this::onServerTickPost);
    net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.BUS.addListener(
        this::onPlayerLogin);
    if (!dedicated) {
      net.minecraftforge.client.event.RegisterKeyMappingsEvent.BUS.addListener(
          this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  public void onRenderTick(TickEvent.RenderTickEvent.Post event) {
    if (client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  public void onClientTickPre(TickEvent.ClientTickEvent.Pre event) {
    if (client != null) {
      client.camera().tick();
    }
  }

  public void onClientTickPost(TickEvent.ClientTickEvent.Post event) {
    if (client == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    client.applyPendingWorldRules();
    client.pinClientClock();
    client.pinRenderTickDelta();
    client.pumpViewWindow();
    if (client.isBootComplete()) {
      e.tick();
    }
  }

  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      ForgeServerChannelTap.installFor(player);
    }
  }

  public void onServerTickPre(TickEvent.ServerTickEvent.Pre event) {
    TickClock.get().awaitTick();
  }

  public void onServerTickPost(TickEvent.ServerTickEvent.Post event) {
    TickClock.get().countTick();
    if (serverPlatform == null) {
      return;
    }
    ScriptEngine e = engine;
    if (e == null || e.isFinished()) {
      return;
    }
    MinecraftServer s = event.server();
    if (s == null) {
      return;
    }
    serverPlatform.setServer(s);
    if (rulesApplied.compareAndSet(false, true)) {
      serverPlatform.applyDeterministicRules();
    }
    if (serverTickRunning.compareAndSet(false, true)) {
      CompletableFuture.runAsync(
          () -> {
            try {
              e.tick();
            } finally {
              serverTickRunning.set(false);
            }
          });
    }
  }
}
//?}
