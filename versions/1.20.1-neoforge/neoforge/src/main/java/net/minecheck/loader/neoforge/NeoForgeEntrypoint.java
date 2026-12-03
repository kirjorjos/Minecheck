package net.minecheck.loader.neoforge;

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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod("minecheck")
public class NeoForgeEntrypoint {

  private final boolean dedicated;
  private final NeoForgeClientPlatform client;
  private final NeoForgeServerPlatform serverPlatform;
  private final NeoForgeNetworkPlatform network;
  private volatile ScriptEngine engine;
  private final AtomicBoolean serverTickRunning = new AtomicBoolean();
  private final AtomicBoolean rulesApplied = new AtomicBoolean();

  public NeoForgeEntrypoint() {
    Path configDir = FMLPaths.CONFIGDIR.get();
    // Read from the running game rather than a constant: a hardcoded version silently reports the
    // wrong one the moment this build supports another Minecraft version. Mirrors the Fabric/Quilt
    // entrypoints, which read the same value from their loader's mod metadata.
    String mcVersion =
        ModList.get()
            .getModContainerById("minecraft")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"));

    dedicated = FMLEnvironment.dist.isDedicatedServer();
    client = dedicated ? null : new NeoForgeClientPlatform();
    serverPlatform = dedicated ? new NeoForgeServerPlatform() : null;
    network = new NeoForgeNetworkPlatform(dedicated);

    // This NeoForge line is binary-compatible with Forge mods (same packages, same `forge` mod id),
    // so the viewers are the ordinary 1.20.1 Forge builds, which is what a 1.20.1 NeoForge pack
    // installs.
    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!dedicated && ModList.get().isLoaded("emi")) {
      viewers.add(new NeoForgeEmiRecipeViewer());
    }
    if (!dedicated && ModList.get().isLoaded("jei")) {
      viewers.add(new NeoForgeJeiRecipeViewer());
    }
    // REI's mod id is `roughlyenoughitems`; the provider reports the short id `rei`.
    if (!dedicated && ModList.get().isLoaded("roughlyenoughitems")) {
      viewers.add(new NeoForgeReiRecipeViewer());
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
            // This line ships NeoForge under the `forge` mod id — the loader was still a fork of
            // Forge at 1.20.1, with Forge's packages and mod id — so the platform's own answer for
            // `neoforge` is false even though a NeoForge pack is what is running. Report the loader
            // a script sees: `neoforge` is loaded here, and `forge` still is too, because the Forge
            // API is what the line actually provides.
            if ("neoforge".equals(modId)) {
              return true;
            }
            return ModList.get().isLoaded(modId);
          }
        };

    // The tick gate: the server's loop is ours to hold (on a client, the integrated one), so a
    // script
    // can stop the world between frames and advance it by a tick count rather than by however many
    // ticks a runner managed to render. Bound before any script exists — the clock belongs to the
    // server, not to a run — and in both environments. The actions stay behind `ownTickClock`.
    TickClock.get().bind("neoforge");

    MinecheckBootstrap.init(services, engine -> this.engine = engine);
    // Registered whether or not a script is configured: the client tick hook is where per-frame
    // client work lives, and a client with no script used to have no hook at all. Every handler
    // below still gates its work on the engine, so a passive client behaves as it did; camera work
    // belongs at the top of the client tick, above that gate.
    MinecraftForge.EVENT_BUS.register(this);
    if (!dedicated) {
      // 1.19.2 Forge hands key bindings to the options list through this event instead of a
      // registry call, so the listener has to exist before the client builds its options.
      net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
          .getModEventBus()
          .addListener(this::onRegisterKeyMappings);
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
  @SubscribeEvent
  public void onRenderTick(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.END && client != null && engine != null) {
      NeoForgeClientPlatform.notifyFrameDrawn();
    }
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      if (client != null) {
        // The camera runs before the player does: it holds the body's rotation at the value the
        // server last saw, and doing that after the player ticked would be after the packet that
        // carries the change.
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

  /**
   * Installs the server-side channel tap on each player connection as it appears, so a script that
   * started watching a channel before the client joined still sees that client's payloads.
   */
  @SubscribeEvent
  public void onPlayerLogin(
      net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
    if (engine == null) {
      return;
    }
    if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
      NeoForgeServerChannelTap.installFor(player);
    }
  }

  @SubscribeEvent
  public void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      // Before this tick's world work: a held clock parks the server thread here, which is what
      // keeps the world from advancing between two captures.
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
    // 1.19.2's ServerTickEvent carries the server reference; 1.18.2's did not.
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
