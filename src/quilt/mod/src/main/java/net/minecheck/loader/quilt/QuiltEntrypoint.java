package net.minecheck.loader.quilt;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecheck.common.bootstrap.MinecheckBootstrap;
import net.minecheck.common.script.ScriptEngine;
import net.minecheck.common.tick.TickClock;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.ConfigDirProvider;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.RecipeViewer;
import net.minecheck.platform.api.RecipeViewers;
import net.minecheck.platform.api.ServerPlatform;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecheck.platform.yarn.YarnClientNetworkPlatform;
import net.minecheck.platform.yarn.YarnClientPlatform;
import net.minecheck.platform.yarn.YarnServerNetworkPlatform;
import net.minecheck.platform.yarn.YarnServerPlatform;
import org.quiltmc.loader.api.QuiltLoader;
//? if 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
import net.minecheck.platform.yarn.EmiRecipeViewer;
import net.minecheck.platform.yarn.JeiRecipeViewer;
import net.minecheck.platform.yarn.ReiRecipeViewer;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.qsl.base.api.entrypoint.ModInitializer;
//?}
//? if 1.21.4 {
import net.fabricmc.api.ModInitializer;
//?}
    // REI's mod id is `roughlyenoughitems`; the provider reports the short id `rei`.
    // Client hooks are registered before the engine exists, so they do not depend on a script being
    // configured: a client with none used to have no tick hook at all, which is exactly the state a
    // camera without a script has to work in. The work below stays gated on the engine, so a
    // passive
    // client behaves as it did; camera work belongs at the top of the hook, above the gate.
      // Per-frame hook for the screenshot suite: captures need to know that a frame was drawn
      // (see YarnClientPlatform#captureScreenshot).
      // The camera ticks at the *start* of the tick, before the player does: it holds the body's
      // rotation at the value the server last saw, and doing that after the player ticked would be
      // after the packet that carries the change.
    // The tick gate: the server's loop is ours to hold (on a client, the integrated one), so a
    // script
    // can stop the world between frames and advance it by a tick count rather than by however many
    // ticks a runner managed to render. Registered before any script exists — the clock belongs to
    // the server, not to a run — and in both environments, so a dedicated server's own scripts can
    // drive it too. The actions stay behind `ownTickClock` in the config.
//? if 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
public class QuiltEntrypoint implements ModInitializer {

  @Override
  public void onInitialize(ModContainer mod) {
    Path configDir = QuiltLoader.getConfigDir();
    String mcVersion =
        QuiltLoader.getModContainer("minecraft")
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"))
            .metadata()
            .version()
            .raw();

    boolean server = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    ClientPlatform client = server ? null : new YarnClientPlatform();
    YarnServerPlatform serverPlatform = server ? new YarnServerPlatform() : null;
    final YarnServerNetworkPlatform serverNetwork = server ? new YarnServerNetworkPlatform() : null;
    final NetworkPlatform network = server ? serverNetwork : new YarnClientNetworkPlatform();

    final List<RecipeViewer> viewers = new ArrayList<>();
    if (!server && QuiltLoader.isModLoaded("emi")) {
      viewers.add(new EmiRecipeViewer());
    }
    if (!server && QuiltLoader.isModLoaded("jei")) {
      viewers.add(new JeiRecipeViewer());
    }
    if (!server && QuiltLoader.isModLoaded("roughlyenoughitems")) {
      viewers.add(new ReiRecipeViewer());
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
          public ClientPlatform client() {
            return client;
          }

          @Override
          public ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return server;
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
            return QuiltLoader.isModLoaded(modId);
          }
        };

    final AtomicReference<ScriptEngine> engineRef = new AtomicReference<>();
    if (client != null) {
      net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register(
          (matrices, tickDelta) -> YarnClientPlatform.notifyFrameDrawn());
      client.camera().registerBindings();
      ClientTickEvents.START_CLIENT_TICK.register(c -> client.camera().tick());
      ClientTickEvents.END_CLIENT_TICK.register(
          c -> {
            ScriptEngine e = engineRef.get();
            if (e == null || e.isFinished()) {
              return;
            }
            client.pinClientClock();
            client.pinRenderTickDelta();
            client.pumpViewWindow();
            if (client.isBootComplete()) {
              e.tick();
            }
          });
    }

    TickClock.get().bind("quilt");
    ServerTickEvents.START_SERVER_TICK.register(ticking -> TickClock.get().awaitTick());
    ServerTickEvents.END_SERVER_TICK.register(ticking -> TickClock.get().countTick());

    MinecheckBootstrap.init(
        services,
        engine -> {
          engineRef.set(engine);
          if (client == null) {
            AtomicBoolean serverTickRunning = new AtomicBoolean();
            AtomicBoolean rulesApplied = new AtomicBoolean();
            ServerTickEvents.END_SERVER_TICK.register(
                s -> {
                  serverPlatform.setServer(s);
                  serverNetwork.setServer(s);
                  if (rulesApplied.compareAndSet(false, true)) {
                    serverPlatform.applyDeterministicRules();
                  }
                  if (!engine.isFinished() && serverTickRunning.compareAndSet(false, true)) {
                    CompletableFuture.runAsync(
                        () -> {
                          try {
                            engine.tick();
                          } finally {
                            serverTickRunning.set(false);
                          }
                        });
                  }
                });
          }
        });
  }
}
//?}
//? if 1.21.4 {
public class QuiltEntrypoint implements ModInitializer {

  @Override
  public void onInitialize() {
    Path configDir = QuiltLoader.getConfigDir();
    String mcVersion =
        QuiltLoader.getModContainer("minecraft")
            .orElseThrow(() -> new RuntimeException("Failed to get MC version"))
            .metadata()
            .version()
            .raw();

    boolean server = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    ClientPlatform client = server ? null : new YarnClientPlatform();
    YarnServerPlatform serverPlatform = server ? new YarnServerPlatform() : null;
    final YarnServerNetworkPlatform serverNetwork = server ? new YarnServerNetworkPlatform() : null;
    final NetworkPlatform network = server ? serverNetwork : new YarnClientNetworkPlatform();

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
          public ClientPlatform client() {
            return client;
          }

          @Override
          public ServerPlatform server() {
            return serverPlatform;
          }

          @Override
          public boolean dedicatedServer() {
            return server;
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
            return QuiltLoader.isModLoaded(modId);
          }
        };

    final AtomicReference<ScriptEngine> engineRef = new AtomicReference<>();
    if (client != null) {
      net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register(
          (matrices, tickDelta) -> YarnClientPlatform.notifyFrameDrawn());
      client.camera().registerBindings();
      ClientTickEvents.START_CLIENT_TICK.register(c -> client.camera().tick());
      ClientTickEvents.END_CLIENT_TICK.register(
          c -> {
            ScriptEngine e = engineRef.get();
            if (e == null || e.isFinished()) {
              return;
            }
            client.pinClientClock();
            client.pinRenderTickDelta();
            client.pumpViewWindow();
            if (client.isBootComplete()) {
              e.tick();
            }
          });
    }

    TickClock.get().bind("quilt");
    ServerTickEvents.START_SERVER_TICK.register(ticking -> TickClock.get().awaitTick());
    ServerTickEvents.END_SERVER_TICK.register(ticking -> TickClock.get().countTick());

    MinecheckBootstrap.init(
        services,
        engine -> {
          engineRef.set(engine);
          if (client == null) {
            AtomicBoolean serverTickRunning = new AtomicBoolean();
            AtomicBoolean rulesApplied = new AtomicBoolean();
            ServerTickEvents.END_SERVER_TICK.register(
                s -> {
                  serverPlatform.setServer(s);
                  serverNetwork.setServer(s);
                  if (rulesApplied.compareAndSet(false, true)) {
                    serverPlatform.applyDeterministicRules();
                  }
                  if (!engine.isFinished() && serverTickRunning.compareAndSet(false, true)) {
                    CompletableFuture.runAsync(
                        () -> {
                          try {
                            engine.tick();
                          } finally {
                            serverTickRunning.set(false);
                          }
                        });
                  }
                });
          }
        });
  }
}
//?}
