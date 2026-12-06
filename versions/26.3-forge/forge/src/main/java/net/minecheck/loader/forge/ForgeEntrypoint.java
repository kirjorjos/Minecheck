package net.minecheck.loader.forge;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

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
    // Read from the running game rather than a constant: a hardcoded version silently reports the
    // wrong one the moment this build supports another Minecraft version. Mirrors the Fabric/Quilt
    // entrypoints, which read the same value from their loader's mod metadata.
    // 26.1 made ModList's accessors static: there is no per-distribution instance to ask.
    String mcVersion =
        ModList.getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new ForgeClientPlatform();
    serverPlatform = dedicated ? new ForgeServerPlatform() : null;
    network = new ForgeNetworkPlatform(dedicated);

    // 1.21.4 publishes no Forge build of any of the three viewers, so this loader has none.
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

    // The tick gate: the server's loop is ours to hold (on a client, the integrated one), so a
    // script
    // can stop the world between frames and advance it by a tick count rather than by however many
    // ticks a runner managed to render. Bound before any script exists — the clock belongs to the
    // server, not to a run — and in both environments. The actions stay behind `ownTickClock`.
    TickClock.get().bind("forge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    // Registered whether or not a script is configured: the client tick hook is where per-frame
    // client work lives, and a client with no script used to have no hook at all. Every handler
    // below still gates its work on the engine, so a passive client behaves as it did; camera work
    // belongs at the top of the client tick, above that gate.
    // 1.21.6's Forge runs EventBus 7: every event carries its own bus, so a listener goes on the
    // event it handles instead of on one MinecraftForge.EVENT_BUS. The mod-bus event (key bindings)
    // is reached through this mod's bus group, which is also what replaced the removed
    // FMLJavaModLoadingContext#getModEventBus.
    // 1.21.10's Forge splits every tick into a Pre and a Post event, each with its own bus, so the
    // phase checks the older handlers did are now the event type itself.
    TickEvent.RenderTickEvent.Post.BUS.addListener(this::onRenderTick);
    TickEvent.ClientTickEvent.Pre.BUS.addListener(this::onClientTickPre);
    TickEvent.ClientTickEvent.Post.BUS.addListener(this::onClientTickPost);
    TickEvent.ServerTickEvent.Pre.BUS.addListener(this::onServerTickPre);
    TickEvent.ServerTickEvent.Post.BUS.addListener(this::onServerTickPost);
    net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.BUS.addListener(
        this::onPlayerLogin);
    if (!dedicated) {
      // 1.19.2 Forge hands key bindings to the options list through this event instead of a
      // registry call, so the listener has to exist before the client builds its options.
      // 26.1 removed FMLJavaModLoadingContext and gives each event its own static bus.
      net.minecraftforge.client.event.RegisterKeyMappingsEvent.BUS.addListener(
          this::onRegisterKeyMappings);
    }
  }

  private void onRegisterKeyMappings(
      net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    client.installCameraBindings(event);
  }

  /**
   * Per-frame hook for the screenshot suite: a capture must read a frame drawn after it cleared the
   * chat, and a render tick is the only thing that says "a frame was drawn" (a client tick is not —
   * the client can tick several times between two frames).
   */
  public void onRenderTick(TickEvent.RenderTickEvent.Post event) {
    if (client != null && engine != null) {
      ForgeClientPlatform.notifyFrameDrawn();
    }
  }

  public void onClientTickPre(TickEvent.ClientTickEvent.Pre event) {
    if (client != null) {
      // The camera runs before the player does: it holds the body's rotation at the value the
      // server last saw, and doing that after the player ticked would be after the packet that
      // carries the change.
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

  /**
   * Installs the server-side channel tap on each player connection as it appears, so a script that
   * started watching a channel before the client joined still sees that client's payloads.
   */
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
    // Before this tick's world work: a held clock parks the server thread here, which is what keeps
    // the world from advancing between two captures.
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
    // 1.19.2's ServerTickEvent carries the server reference; 1.18.2's did not.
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
