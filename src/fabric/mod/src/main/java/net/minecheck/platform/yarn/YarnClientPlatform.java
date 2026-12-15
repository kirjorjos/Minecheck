//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.platform.yarn;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.util.InputUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.storage.LevelStorage;
//? if 1.14.4 || 1.15.2 {
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.network.ServerAddress;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameRules;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.level.LevelGeneratorType;
//?}
//? if 1.16.4 {
import com.mojang.serialization.Lifecycle;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.network.ServerAddress;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.SimpleRegistry;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.16.5 {
import com.mojang.serialization.Lifecycle;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.SimpleRegistry;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.18.1 {
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.SimpleRegistry;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.18.2 {
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.structure.StructureSet;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.19 || 1.19.2 {
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.structure.StructureSet;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 {
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.20.4 || 1.21 || 1.21.1 {
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
//?}
//? if 1.21.11 {
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import net.minecraft.world.rule.GameRules;
//?}
public class YarnClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  /** The camera this client exposes to scripts and to the loader's client tick hook. */
  private final YarnCameraPlatform cameraPlatform = new YarnCameraPlatform(this);

  @Override
  public net.minecheck.platform.api.CameraPlatform camera() {
    return cameraPlatform;
  }

  /**
   * True while the run's view window is on screen — the human's visible surface when the game's own
   * window is hidden. The camera accepts human input while this or the game's own window has focus.
   */
  boolean viewWindowVisible() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    return window != null && window.visible();
  }

  private MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  private void onClientThread(Runnable r) {
    MinecraftClient mc = mc();
    if (mc.isOnThread()) {
      r.run();
    } else {
      mc.execute(r);
    }
  }

  /** Runs {@code action} on the client thread — inline when already on it, else on a later tick. */
  /**
   * Runs {@code action} on the integrated server's thread — inline when already on it.
   *
   * <p>The world a client hosts is server state: its chunks, its block-change broadcasts, the
   * entities the server ticks and the player it moves. A checkpoint capture or restore touches all
   * of them, and that bookkeeping is plain maps the server thread updates as it ticks, so doing the
   * same work from the client thread races that tick: a restore lands in the world yet its block
   * updates are dropped, and the distance manager can see a chunk mid-update.
   */
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    MinecraftServer server = mc().getServer();
    if (server == null || server.isOnThread()) {
      return action.get();
    }
    return server.submit(action).join();
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }

//?}
  private volatile java.util.concurrent.CompletableFuture<Void> resourceReload;
  private volatile boolean reloadRequested;

  @Override
  public void reloadResources() {
    // Flagged before the dispatch: the caller is not on the client thread, so the reload cannot
    // have started yet, and "settled" must not report true in between.
    reloadRequested = true;
    onClientThread(() -> resourceReload = mc().reloadResources());
  }

  @Override
  public boolean isResourceReloadSettled() {
    java.util.concurrent.CompletableFuture<Void> reload = resourceReload;
    return !reloadRequested || (reload != null && reload.isDone());
  }

  // ------------------------------------------------------------ screenshots

  /**
   * Encode/write thread for captures: the GL readback stays on the render thread, but the crop, the
   * PNG encode and the file write do not. One daemon thread is enough — captures are sequential in
   * a script and the client must never wait on it.
   */
  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  /** GL_RENDERER of the client, recorded in profile.json so renderer drift is diagnosable. */
  private static volatile String screenshotRenderer;

  /** Set while {@code restoreVanillaCamera} is in effect: no render-path work, and no captures. */
  private volatile boolean vanillaCameraRestored;

  /** The run's window, or {@code null} (see {@link #pumpViewWindow()}). */
  private volatile net.minecheck.platform.api.ViewWindow viewWindow;

  /** Client ticks between frames pushed to the view window (~10 fps at 20 ticks a second). */
  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private int viewWindowTicks;

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(net.minecheck.platform.api.ViewWindow window) {
    viewWindow = window;
  }

  /**
   * Pushes the client's latest frame to the view window, if the run opened one.
   *
   * <p>Read on every second tick rather than every tick: a {@code glReadPixels} is a pipeline
   * stall, and a feed a human is watching does not need twenty frames a second. A run without a
   * window never gets past the null check, so the option costs nothing when it is off.
   */
  /**
   * Reads {@code fbo} into ARGB pixels, top row first.
   *
   * <p>Its own readback rather than {@code ScreenshotRecorder}: a capture has to be byte-exact and
   * goes through the profile's own path, while a live frame only has to look right — and reading
   * {@code GL_RGBA} here leaves no question about the channel order a {@code NativeImage} uses
   * internally.
   */
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc().getFramebuffer();
    if (framebuffer == null || framebuffer.textureWidth <= 0 || framebuffer.textureHeight <= 0) {
      return;
    }
    try {
      window.offerFrame(
          readViewFrame(framebuffer.fbo, framebuffer.textureWidth, framebuffer.textureHeight),
          framebuffer.textureWidth,
          framebuffer.textureHeight);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc().getFramebuffer();
    if (framebuffer == null || framebuffer.textureWidth <= 0 || framebuffer.textureHeight <= 0) {
      return;
    }
    try {
      net.minecraft.client.util.ScreenshotRecorder.takeScreenshot(
          framebuffer,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(
                  image.makePixelArray(), framebuffer.textureWidth, framebuffer.textureHeight);
            } finally {
              image.close();
            }
          });
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

//?}
  private static int[] readViewFrame(int fbo, int width, int height) {
    java.nio.ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = org.lwjgl.opengl.GL30.glGetInteger(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_BINDING);
    org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, fbo);
    try {
      org.lwjgl.opengl.GL11.glPixelStorei(org.lwjgl.opengl.GL11.GL_PACK_ALIGNMENT, 1);
      org.lwjgl.opengl.GL11.glReadPixels(
          0,
          0,
          width,
          height,
          org.lwjgl.opengl.GL11.GL_RGBA,
          org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,
          buffer);
    } finally {
      org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  /**
   * Dispatches a key typed into the view window through vanilla's keyboard handler — the same path
   * the human's own keys take, because it is the human's key: the window is the run's single
   * surface, and what it draws is what those keys drive (the player's view moves the player, the
   * camera's view flies the camera).
   *
   * <p>Deliberately <em>not</em> marked with {@link net.minecheck.platform.api.InjectedInput}: that
   * marker is for Minecheck's own synthetic input, and a camera that ignores it must still obey the
   * human typing at this window.
   */
  /**
   * Points the client's clock back at the integrated server's. See {@link
   * ClientPlatform#pinClientClock()} for why the drift is invisible live but not in a capture.
   *
   * <p>Called every client tick from the loader entrypoint, which runs after the level tick (where
   * {@code ClientWorld.tickTime} advanced the day time) and before that frame is rendered — so the
   * frame uses the server's time, not the drifted one. A mismatch is corrected in place; when they
   * already agree nothing is written, so a world the script froze is not touched.
   */
      // Remote server: no authoritative value in this process (see pinClientClock's contract).
      // 1.21.2 replaced setTimeOfDay with one call that also carries the game time.
  /** Set once the pinned counter is installed, or once installation has been given up on. */
//? if 1.14.4 {
  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboard
                .onKey(mc().window.getHandle(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    MinecraftClient mc = mc();
    applyPendingWorldSettings(mc);
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    ServerWorld overworld = server.getWorld(DimensionType.OVERWORLD);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    if (world.getTimeOfDay() != serverTime) {
      world.setTimeOfDay(serverTime);
    }
  }

//?}
//? if 1.15.2 {
  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboard
                .onKey(
                    mc().getWindow().getHandle(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    MinecraftClient mc = mc();
    applyPendingWorldSettings(mc);
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    ServerWorld overworld = server.getWorld(DimensionType.OVERWORLD);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    if (world.getTimeOfDay() != serverTime) {
      world.setTimeOfDay(serverTime);
    }
  }

//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboard
                .onKey(
                    mc().getWindow().getHandle(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    ServerWorld overworld = server.getWorld(World.OVERWORLD);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    if (world.getTimeOfDay() != serverTime) {
      world.setTimeOfDay(serverTime);
    }
  }

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboard
                .onKey(
                    mc().getWindow().getHandle(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    ServerWorld overworld = server.getWorld(World.OVERWORLD);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    if (world.getTimeOfDay() != serverTime) {
      world.setTime(world.getTime(), serverTime, false);
    }
  }

//?}
//? if 1.21.10 || 1.21.11 {
  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            dispatchKeyboard(
                mc().getWindow().getHandle(), down ? GLFW_PRESS : GLFW_RELEASE, glfwKey, 0));
  }

  @Override
  public void pinClientClock() {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    ServerWorld overworld = server.getWorld(World.OVERWORLD);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    if (world.getTimeOfDay() != serverTime) {
      world.setTime(world.getTime(), serverTime, false);
    }
  }

//?}
  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  /**
   * Draws every frame at render delta 1 — see {@link ClientPlatform#pinRenderTickDelta()} for why a
   * capture needs it.
   *
   * <p>The counter object is swapped rather than a value written into it: the client recomputes the
   * delta at the start of every frame, so only an object that keeps reporting 1 survives to the
   * render. The subclass still returns vanilla's tick count, so ticks are scheduled exactly as
   * before — only the interpolation fraction changes.
   */
      // 1.21 stores the concrete `RenderTickCounter.Dynamic`, so match by assignability rather
      // than by the interface's simple name.
  /**
   * A render tick counter that hands the renderer a delta of 1 without touching the tick count.
   *
   * <p>1.21's counter is a {@code Dynamic} whose accumulator is private, and its {@code
   * beginRenderTick} already returns the whole ticks and keeps the fraction for the next frame. So
   * the pinned counter leaves that method alone and overrides only the accessors the renderer reads
   * — {@code getTickDelta} and the frame duration the lighting transition eases by — which keeps
   * the accumulator vanilla's own and stops the client from running one tick per rendered frame on
   * a slow software renderer.
   */
//? if 1.14.4 || 1.15.2 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("RenderTickCounter")) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter {

    private float accumulatedTickDelta = Float.NaN;

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis);
    }

    @Override
    public void beginRenderTick(long timeMillis) {
      if (!Float.isNaN(accumulatedTickDelta)) {
        this.tickDelta = accumulatedTickDelta;
      }
      super.beginRenderTick(timeMillis);
      accumulatedTickDelta = this.tickDelta;
      this.tickDelta = 1.0f;
    }
  }

//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("RenderTickCounter")) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter {

    private float accumulatedTickDelta = Float.NaN;

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis);
    }

    @Override
    public int beginRenderTick(long timeMillis) {
      if (!Float.isNaN(accumulatedTickDelta)) {
        this.tickDelta = accumulatedTickDelta;
      }
      int ticks = super.beginRenderTick(timeMillis);
      accumulatedTickDelta = this.tickDelta;
      this.tickDelta = 1.0f;
      return ticks;
    }
  }

//?}
//? if 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("RenderTickCounter")) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter {

    private float accumulatedTickDelta = Float.NaN;

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis);
    }

    @Override
    public int beginRenderTick(long timeMillis) {
      if (!Float.isNaN(accumulatedTickDelta)) {
        this.tickDelta = accumulatedTickDelta;
      }
      int ticks = super.beginRenderTick(timeMillis);
      accumulatedTickDelta = this.tickDelta;
      this.tickDelta = 1.0f;
      return ticks;
    }
  }

//?}
//? if 1.20.4 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("RenderTickCounter")) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter {

    private float accumulatedTickDelta = Float.NaN;

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis, delta -> delta);
    }

    @Override
    public int beginRenderTick(long timeMillis) {
      if (!Float.isNaN(accumulatedTickDelta)) {
        this.tickDelta = accumulatedTickDelta;
      }
      int ticks = super.beginRenderTick(timeMillis);
      accumulatedTickDelta = this.tickDelta;
      this.tickDelta = 1.0f;
      return ticks;
    }
  }

//?}
//? if 1.21 || 1.21.1 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (net.minecraft.client.render.RenderTickCounter.class.isAssignableFrom(field.getType())) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter.Dynamic {

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis, delta -> delta);
    }

    @Override
    public float getTickDelta(boolean ignoreFreeze) {
      return 1.0f;
    }
  }

//?}
//? if 1.21.4 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (net.minecraft.client.render.RenderTickCounter.class.isAssignableFrom(field.getType())) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter.Dynamic {

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis, delta -> delta);
    }

    @Override
    public float getTickDelta(boolean ignoreFreeze) {
      return 1.0f;
    }

    @Override
    public float getLastFrameDuration() {
      return 1.0f;
    }

    @Override
    public float getLastDuration() {
      return 1.0f;
    }
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    MinecraftClient mc = mc();
    java.lang.reflect.Field counterField = null;
    for (java.lang.reflect.Field field : MinecraftClient.class.getDeclaredFields()) {
      if (net.minecraft.client.render.RenderTickCounter.class.isAssignableFrom(field.getType())) {
        counterField = field;
        break;
      }
    }
    if (counterField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render tick counter on this client — captures keep the vanilla partial"
              + " tick and may differ by a level between runs");
      return;
    }
    try {
      counterField.setAccessible(true);
      Object current = counterField.get(mc);
      if (current instanceof PinnedRenderTickCounter) {
        renderTickDeltaPinned = true;
        return;
      }
      float fixedTimeStep = 0.0f;
      long lastTimeMillis = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("tickDelta")) {
          fixedTimeStep = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastTimeMillis = field.getLong(current);
        }
      }
      counterField.set(mc, new PinnedRenderTickCounter(fixedTimeStep, lastTimeMillis));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedRenderTickCounter
      extends net.minecraft.client.render.RenderTickCounter.Dynamic {

    PinnedRenderTickCounter(float fixedTimeStep, long lastTimeMillis) {
      super(fixedTimeStep, lastTimeMillis, delta -> delta);
    }

    @Override
    public float getTickProgress(boolean ignoreFreeze) {
      return 1.0f;
    }

    @Override
    public float getDynamicDeltaTicks() {
      return 1.0f;
    }

    @Override
    public float getFixedDeltaTicks() {
      return 1.0f;
    }
  }

//?}
  @Override
  public void requestScreenshot(net.minecheck.platform.api.ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      // Nothing in the render path was touched, so there is no picture to compare against a
      // baseline. Say so instead of capturing whatever the client happens to be drawing.
      request.fail(SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(net.minecheck.platform.api.ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  /**
   * Writes a frame that was captured in memory: no readback, because the pixels <em>are</em> the
   * picture.
   */
  @Override
  public void writeFrame(net.minecheck.platform.api.ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new java.io.File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  /**
   * Frames the client has finished drawing, counted by the loader's per-frame hook.
   *
   * <p>A capture needs a frame count and not a delay: the read must pick up a frame drawn
   * <em>after</em> the chat was cleared, and one tick is not one frame. When the client falls
   * behind it catches up with several ticks in a single frame, so "clear on one tick, read on the
   * next" can still be the same picture — which is how a capture once came back with the command
   * feedback it had just cleared.
   */
  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  /**
   * Records that the client finished drawing a frame. Called by the loader entrypoint's per-frame
   * hook, which fires once per frame after the HUD — chat included — has been laid out.
   */
  public static void notifyFrameDrawn() {
    DRAWN_FRAMES.incrementAndGet();
  }

  /**
   * The frame at which the pending capture cleared the chat, in {@link #DRAWN_FRAMES} terms. One
   * capture is pending at a time — the script action blocks until its capture is done — so a field
   * is enough.
   */
  private long chatClearedAtFrame;

  /**
   * One attempt at a capture, on the client (render) thread: empties the chat, waits for a frame
   * drawn without it, then reads the framebuffer into a {@link
   * net.minecraft.client.texture.NativeImage} and hands the pixels to the writer thread; the script
   * keeps ticking meanwhile.
   *
   * <p>Chat lines are the one HUD element a script makes nondeterministic (a message arrives when
   * it arrives, and command feedback from the scene setup arrives in the middle of the run), so a
   * capture without chat empties the HUD. It is emptied here rather than by hiding chat in the
   * options, because the server refuses every command from a client whose chat visibility is hidden
   * ({@code chat.disabled.options}) — and a run that cannot run commands cannot set up a scene.
   *
   * <p>The clear only shows up in the next frame that is drawn, and the read otherwise returns the
   * frame drawn <em>before</em> it, chat included. So the clear is followed by a wait for the frame
   * counter to move, not by a read on the next tick.
   */
    // Outside a world the HUD is not drawn, so there is no chat to take out of the picture.
      // The profile pins the window size; re-assert it when something changed it. The resize is
      // reported back by GLFW over the next frames, so ask again on the next tick.
  /** Records the capture's verdict once its pixels are in hand. */
  /** Crops, downscales and digests the capture in memory — off the render thread. */
  /** Encodes a frame captured in memory and writes it — off the render thread. */
  /**
   * The effective GUI scale: framebuffer pixels per GUI pixel, taken from the window the client
   * laid its HUD out with (so {@code unit = "gui"} regions line up with what a script sees).
   */
//? if 1.14.4 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    MinecraftClient mc = mc();
    boolean clearChat = !request.chatVisible() && mc.world != null;
    if (clearChat && !request.prepared()) {
      mc.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc.getFramebuffer();
    if (framebuffer == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    net.minecraft.client.util.Window window = mc.window;
    if (window.getFramebufferWidth() != request.frameWidth()
        || window.getFramebufferHeight() != request.frameHeight()) {
      org.lwjgl.glfw.GLFW.glfwSetWindowSize(
          window.getHandle(), request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getFramebufferWidth()
              + "x"
              + window.getFramebufferHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getFramebufferWidth();
    int frameHeight = window.getFramebufferHeight();
    int guiScale = guiScale(window);
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit =
          request.unit().equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)
              ? guiScale
              : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    net.minecraft.client.texture.NativeImage image;
    try {
      image = readFramebuffer(framebuffer);
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, image, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    java.nio.file.Path target =
        new java.io.File(mc.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, target);
  }

  private static net.minecraft.client.texture.NativeImage readFramebuffer(
      net.minecraft.client.gl.Framebuffer framebuffer) {
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    java.nio.ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = org.lwjgl.opengl.GL30.glGetInteger(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_BINDING);
    org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      org.lwjgl.opengl.GL11.glPixelStorei(org.lwjgl.opengl.GL11.GL_PACK_ALIGNMENT, 1);
      org.lwjgl.opengl.GL11.glReadPixels(
          0,
          0,
          width,
          height,
          org.lwjgl.opengl.GL11.GL_RGBA,
          org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,
          buffer);
    } finally {
      org.lwjgl.opengl.GL30.glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER, previous);
    }
    net.minecraft.client.texture.NativeImage image =
        new net.minecraft.client.texture.NativeImage(width, height, false);
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        int argb =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
        image.setPixelRgba(column, row, argb);
      }
    }
    return image;
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source.getPixelRgba(sx, sy);
              }
            }
            request.succeedFrame(
                outWidth,
                outHeight,
                pixels,
                net.minecheck.common.screenshot.Digests.sha256(pixels),
                guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            source.close();
          }
        });
  }

  private static void encodeFrame(
      net.minecheck.platform.api.ScreenshotRequest request, java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixelRgba(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeFile(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                request.frameWidth(),
                request.frameHeight(),
                request.guiScale(),
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(
                target,
                outWidth,
                outHeight,
                bytes.length,
                net.minecheck.common.screenshot.Digests.sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
          }
        });
  }

//?}
//? if 1.15.2 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    MinecraftClient mc = mc();
    boolean clearChat = !request.chatVisible() && mc.world != null;
    if (clearChat && !request.prepared()) {
      mc.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc.getFramebuffer();
    if (framebuffer == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    net.minecraft.client.util.Window window = mc.getWindow();
    if (window.getFramebufferWidth() != request.frameWidth()
        || window.getFramebufferHeight() != request.frameHeight()) {
      org.lwjgl.glfw.GLFW.glfwSetWindowSize(
          window.getHandle(), request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getFramebufferWidth()
              + "x"
              + window.getFramebufferHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getFramebufferWidth();
    int frameHeight = window.getFramebufferHeight();
    int guiScale = guiScale(window);
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit =
          request.unit().equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)
              ? guiScale
              : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    net.minecraft.client.texture.NativeImage image;
    try {
      image =
          net.minecraft.client.util.ScreenshotUtils.takeScreenshot(
              mc.getWindow().getFramebufferWidth(),
              mc.getWindow().getFramebufferHeight(),
              framebuffer);
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, image, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    java.nio.file.Path target =
        new java.io.File(mc.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, target);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source.getPixelRgba(sx, sy);
              }
            }
            request.succeedFrame(
                outWidth,
                outHeight,
                pixels,
                net.minecheck.common.screenshot.Digests.sha256(pixels),
                guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            source.close();
          }
        });
  }

  private static void encodeFrame(
      net.minecheck.platform.api.ScreenshotRequest request, java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixelRgba(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeFile(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                request.frameWidth(),
                request.frameHeight(),
                request.guiScale(),
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(
                target,
                outWidth,
                outHeight,
                bytes.length,
                net.minecheck.common.screenshot.Digests.sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
          }
        });
  }

//?}
//? if 1.16.4 || 1.16.5 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    MinecraftClient mc = mc();
    boolean clearChat = !request.chatVisible() && mc.world != null;
    if (clearChat && !request.prepared()) {
      mc.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc.getFramebuffer();
    if (framebuffer == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    net.minecraft.client.util.Window window = mc.getWindow();
    if (window.getFramebufferWidth() != request.frameWidth()
        || window.getFramebufferHeight() != request.frameHeight()) {
      org.lwjgl.glfw.GLFW.glfwSetWindowSize(
          window.getHandle(), request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getFramebufferWidth()
              + "x"
              + window.getFramebufferHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getFramebufferWidth();
    int frameHeight = window.getFramebufferHeight();
    int guiScale = guiScale(window);
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit =
          request.unit().equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)
              ? guiScale
              : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    net.minecraft.client.texture.NativeImage image;
    try {
      image =
          net.minecraft.client.util.ScreenshotUtils.takeScreenshot(
              mc.getWindow().getFramebufferWidth(),
              mc.getWindow().getFramebufferHeight(),
              framebuffer);
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, image, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    java.nio.file.Path target =
        new java.io.File(mc.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, target);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source.getPixelColor(sx, sy);
              }
            }
            request.succeedFrame(
                outWidth,
                outHeight,
                pixels,
                net.minecheck.common.screenshot.Digests.sha256(pixels),
                guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            source.close();
          }
        });
  }

  private static void encodeFrame(
      net.minecheck.platform.api.ScreenshotRequest request, java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixelColor(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeFile(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                request.frameWidth(),
                request.frameHeight(),
                request.guiScale(),
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(
                target,
                outWidth,
                outHeight,
                bytes.length,
                net.minecheck.common.screenshot.Digests.sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
          }
        });
  }

//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    MinecraftClient mc = mc();
    boolean clearChat = !request.chatVisible() && mc.world != null;
    if (clearChat && !request.prepared()) {
      mc.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc.getFramebuffer();
    if (framebuffer == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    net.minecraft.client.util.Window window = mc.getWindow();
    if (window.getFramebufferWidth() != request.frameWidth()
        || window.getFramebufferHeight() != request.frameHeight()) {
      window.setWindowedSize(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getFramebufferWidth()
              + "x"
              + window.getFramebufferHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getFramebufferWidth();
    int frameHeight = window.getFramebufferHeight();
    int guiScale = guiScale(window);
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit =
          request.unit().equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)
              ? guiScale
              : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    net.minecraft.client.texture.NativeImage image;
    try {
      image = net.minecraft.client.util.ScreenshotRecorder.takeScreenshot(framebuffer);
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, image, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    java.nio.file.Path target =
        new java.io.File(mc.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, target);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source.getColor(sx, sy);
              }
            }
            request.succeedFrame(
                outWidth,
                outHeight,
                pixels,
                net.minecheck.common.screenshot.Digests.sha256(pixels),
                guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            source.close();
          }
        });
  }

  private static void encodeFrame(
      net.minecheck.platform.api.ScreenshotRequest request, java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setColor(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeTo(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                request.frameWidth(),
                request.frameHeight(),
                request.guiScale(),
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(
                target,
                outWidth,
                outHeight,
                bytes.length,
                net.minecheck.common.screenshot.Digests.sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
          }
        });
  }

//?}
//? if 1.21.4 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    MinecraftClient mc = mc();
    boolean clearChat = !request.chatVisible() && mc.world != null;
    if (clearChat && !request.prepared()) {
      mc.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc.getFramebuffer();
    if (framebuffer == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    net.minecraft.client.util.Window window = mc.getWindow();
    if (window.getFramebufferWidth() != request.frameWidth()
        || window.getFramebufferHeight() != request.frameHeight()) {
      window.setWindowedSize(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getFramebufferWidth()
              + "x"
              + window.getFramebufferHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getFramebufferWidth();
    int frameHeight = window.getFramebufferHeight();
    int guiScale = guiScale(window);
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit =
          request.unit().equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)
              ? guiScale
              : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    net.minecraft.client.texture.NativeImage image;
    try {
      image = net.minecraft.client.util.ScreenshotRecorder.takeScreenshot(framebuffer);
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, image, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    java.nio.file.Path target =
        new java.io.File(mc.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, target);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source.getColorArgb(sx, sy);
              }
            }
            request.succeedFrame(
                outWidth,
                outHeight,
                pixels,
                net.minecheck.common.screenshot.Digests.sha256(pixels),
                guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            source.close();
          }
        });
  }

  private static void encodeFrame(
      net.minecheck.platform.api.ScreenshotRequest request, java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setColorArgb(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeTo(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                request.frameWidth(),
                request.frameHeight(),
                request.guiScale(),
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(
                target,
                outWidth,
                outHeight,
                bytes.length,
                net.minecheck.common.screenshot.Digests.sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
          }
        });
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    MinecraftClient mc = mc();
    boolean clearChat = !request.chatVisible() && mc.world != null;
    if (clearChat && !request.prepared()) {
      mc.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    net.minecraft.client.gl.Framebuffer framebuffer = mc.getFramebuffer();
    if (framebuffer == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    net.minecraft.client.util.Window window = mc.getWindow();
    if (window.getFramebufferWidth() != request.frameWidth()
        || window.getFramebufferHeight() != request.frameHeight()) {
      window.setWindowedSize(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getFramebufferWidth()
              + "x"
              + window.getFramebufferHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getFramebufferWidth();
    int frameHeight = window.getFramebufferHeight();
    int guiScale = guiScale(window);
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit =
          request.unit().equals(net.minecheck.platform.api.ScreenshotRequest.UNIT_GUI)
              ? guiScale
              : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    final int cropX = x;
    final int cropY = y;
    final int cropW = cropWidth;
    final int cropH = cropHeight;
    try {
      net.minecraft.client.util.ScreenshotRecorder.takeScreenshot(
          framebuffer,
          image -> {
            if (image == null) {
              request.fail("framebuffer read failed: no image");
              return;
            }
            finishCapture(
                request,
                write,
                image,
                frameWidth,
                frameHeight,
                cropX,
                cropY,
                cropW,
                cropH,
                guiScale);
          });
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
    }
  }

  private void finishCapture(
      net.minecheck.platform.api.ScreenshotRequest request,
      boolean write,
      net.minecraft.client.texture.NativeImage image,
      int frameWidth,
      int frameHeight,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    if (screenshotRenderer == null) {
      screenshotRenderer = org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, image, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    java.nio.file.Path target =
        new java.io.File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, target);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source.getColorArgb(sx, sy);
              }
            }
            request.succeedFrame(
                outWidth,
                outHeight,
                pixels,
                net.minecheck.common.screenshot.Digests.sha256(pixels),
                guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            source.close();
          }
        });
  }

  private static void encodeFrame(
      net.minecheck.platform.api.ScreenshotRequest request, java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setColorArgb(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeTo(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                request.frameWidth(),
                request.frameHeight(),
                request.guiScale(),
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(
                target,
                outWidth,
                outHeight,
                bytes.length,
                net.minecheck.common.screenshot.Digests.sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
          }
        });
  }

//?}
  private static int guiScale(net.minecraft.client.util.Window window) {
    int scaledWidth = window.getScaledWidth();
    if (scaledWidth <= 0) {
      return 1;
    }
    int scale = Math.round((float) window.getFramebufferWidth() / scaledWidth);
    return Math.max(1, scale);
  }

  /** Crops, downscales, PNG-encodes and writes the capture — all off the render thread. */
  /** Lower-case hex SHA-256, the digest a baseline comparison reports. */
//? if 1.14.4 || 1.15.2 {
  private static void writeScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int frameWidth,
      int frameHeight,
      int guiScale,
      java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                out.setPixelRgba(dx, dy, source.getPixelRgba(sx, sy));
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeFile(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                frameWidth,
                frameHeight,
                guiScale,
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(target, outWidth, outHeight, bytes.length, sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
            source.close();
          }
        });
  }

//?}
//? if 1.16.4 || 1.16.5 {
  private static void writeScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int frameWidth,
      int frameHeight,
      int guiScale,
      java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                out.setPixelColor(dx, dy, source.getPixelColor(sx, sy));
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeFile(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                frameWidth,
                frameHeight,
                guiScale,
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(target, outWidth, outHeight, bytes.length, sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
            source.close();
          }
        });
  }

//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  private static void writeScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int frameWidth,
      int frameHeight,
      int guiScale,
      java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                out.setColor(dx, dy, source.getColor(sx, sy));
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeTo(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                frameWidth,
                frameHeight,
                guiScale,
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(target, outWidth, outHeight, bytes.length, sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
            source.close();
          }
        });
  }

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  private static void writeScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request,
      net.minecraft.client.texture.NativeImage source,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int frameWidth,
      int frameHeight,
      int guiScale,
      java.nio.file.Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          net.minecraft.client.texture.NativeImage out = null;
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            out = new net.minecraft.client.texture.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                out.setColorArgb(dx, dy, source.getColorArgb(sx, sy));
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeTo(tmp);
            java.nio.file.Files.move(
                tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] bytes = java.nio.file.Files.readAllBytes(target);
            net.minecheck.common.screenshot.ScreenshotProfile.write(
                directory,
                frameWidth,
                frameHeight,
                guiScale,
                request.scale(),
                request.chatVisible(),
                screenshotRenderer);
            request.succeed(target, outWidth, outHeight, bytes.length, sha256(bytes));
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          } finally {
            if (out != null) {
              out.close();
            }
            source.close();
          }
        });
  }

//?}
  private static String sha256(byte[] bytes) {
    return net.minecheck.common.screenshot.Digests.sha256(bytes);
  }

  /**
   * The worlds under the game's own {@code saves/}, which is where {@code joinLocalWorld} looks for
   * a world and where a script creates them.
   */
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 {
  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(
        () -> mc().openScreen(new net.minecraft.client.gui.screen.ChatScreen(command ? "/" : "")));
  }

//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(
        () -> mc().setScreen(new net.minecraft.client.gui.screen.ChatScreen(command ? "/" : "")));
  }

//?}
//? if 1.21.10 || 1.21.11 {
  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(
        () ->
            mc().setScreen(
                    new net.minecraft.client.gui.screen.ChatScreen(command ? "/" : "", false)));
  }

//?}
  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }

            // The flat preset supplies the dimension set; its overworld generator is replaced with
            // one built from the shared declaration in tests/flat-world.json, which the harness
            // also
            // gives the dedicated server as `generator-settings`, so both sides build the same
            // surface. The registries arrive already loaded by the server loader, which is why the
            // dimensions are supplied as a function rather than built up front.
          // The no-arg disconnect() lands on a ProgressScreen ("Saving world"), which is not a
          // title screen, so isOnTitleScreen() would never be true after leaving a world. Use the
          // screen-taking overload so the documented phase terminator (back to the title screen)
          // actually happens.
          // Hand the clock back first: a held clock parks the server inside its own tick, and the
          // shutdown below waits for that server thread to finish.
          // `stop()` only ends the client's loop. The integrated server has its own thread, and the
          // client's shutdown ticks until that thread is dead, so it has to be told to stop too --
          // otherwise the JVM stays up after the client has finished saving.
            // A halted server can still be parked in the loop's tick wait, whose condition only
            // looks at the tick schedule. Wake it so it sees the stop, saves, and lets its thread
            // die.
//? if 1.14.4 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found;
    try {
      found = storage.levelExists(worldName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.startIntegratedServer(
              worldName,
              worldName,
              new LevelInfo(0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT));
          answerWorldLoadPrompt(mc);
        });
  }

  private volatile CreateWorldOptions pendingWorldOptions;

  private void applyPendingWorldSettings(MinecraftClient mc) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    pendingWorldOptions = null;
    GameRules rules = server.getGameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, server);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, server);
    }
    server.setDifficulty(difficulty(options.difficulty()), true);
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo levelInfo =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false, // hardcore
            LevelGeneratorType.FLAT);
    levelInfo.setGeneratorOptions(FlatWorldSettings.declaration());
    if (options.allowCheats()) {
      levelInfo.enableCommands();
    }
    pendingWorldOptions = options;
    MinecraftClient mc = mc();
    onClientThread(() -> mc.startIntegratedServer(options.name(), options.name(), levelInfo));
  }

  private static void answerWorldLoadPrompt(MinecraftClient mc) {
    Screen screen = mc.currentScreen;
    if (screen instanceof BackupPromptScreen) {
      pressLabelled(screen, new TranslatableText("selectWorld.backupJoinSkipButton"));
    }
  }

  private static void pressLabelled(Screen screen, Text label) {
    for (Element child : screen.children()) {
      if (child instanceof ButtonWidget button && label.getString().equals(button.getMessage())) {
        LOG.info(
            String.format(
                "world load: answered the \"%s\" prompt with \"%s\"",
                screen.getTitle().getString(), label.getString()));
        button.onPress();
        return;
      }
    }
    LOG.warning(
        String.format(
            "world load: \"%s\" is up but has no \"%s\" button",
            screen.getTitle().getString(), label.getString()));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            mc().openScreen(new ConnectScreen(mc().currentScreen, mc(), info));
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.15.2 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found;
    try {
      found = storage.levelExists(worldName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.startIntegratedServer(
              worldName,
              worldName,
              new LevelInfo(0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT));
          answerWorldLoadPrompt(mc);
        });
  }

  private volatile CreateWorldOptions pendingWorldOptions;

  private void applyPendingWorldSettings(MinecraftClient mc) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    MinecraftServer server = mc.getServer();
    if (server == null) {
      return;
    }
    pendingWorldOptions = null;
    GameRules rules = server.getGameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, server);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, server);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, server);
    }
    server.setDifficulty(difficulty(options.difficulty()), true);
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo levelInfo =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false, // hardcore
            LevelGeneratorType.FLAT);
    levelInfo.setGeneratorOptions(FlatWorldSettings.declaration());
    if (options.allowCheats()) {
      levelInfo.enableCommands();
    }
    pendingWorldOptions = options;
    MinecraftClient mc = mc();
    onClientThread(() -> mc.startIntegratedServer(options.name(), options.name(), levelInfo));
  }

  private static void answerWorldLoadPrompt(MinecraftClient mc) {
    Screen screen = mc.currentScreen;
    if (screen instanceof BackupPromptScreen) {
      pressLabelled(screen, new TranslatableText("selectWorld.backupJoinSkipButton"));
    }
  }

  private static void pressLabelled(Screen screen, Text label) {
    for (Element child : screen.children()) {
      if (child instanceof ButtonWidget button && label.getString().equals(button.getMessage())) {
        LOG.info(
            String.format(
                "world load: answered the \"%s\" prompt with \"%s\"",
                screen.getTitle().getString(), label.getString()));
        button.onPress();
        return;
      }
    }
    LOG.warning(
        String.format(
            "world load: \"%s\" is up but has no \"%s\" button",
            screen.getTitle().getString(), label.getString()));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            mc().openScreen(new ConnectScreen(mc().currentScreen, mc(), info));
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.16.4 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found;
    try {
      found = storage.levelExists(worldName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.startIntegratedServer(worldName);
          answerWorldLoadPrompt(mc);
        });
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataPackSettings.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          DynamicRegistryManager.Impl registryManager = DynamicRegistryManager.create();
          Registry<Biome> biomes = registryManager.get(Registry.BIOME_KEY);
          FlatChunkGenerator flat = new FlatChunkGenerator(FlatWorldSettings.config(biomes));
          GeneratorOptions defaults =
              GeneratorOptions.getDefaultOptions(
                  registryManager.get(Registry.DIMENSION_TYPE_KEY),
                  biomes,
                  registryManager.get(Registry.NOISE_SETTINGS_WORLDGEN));
          SimpleRegistry<DimensionOptions> dimensions = defaults.getDimensions();
          DimensionOptions overworld = dimensions.get(DimensionOptions.OVERWORLD);
          dimensions.set(
              dimensions.getRawId(overworld),
              DimensionOptions.OVERWORLD,
              new DimensionOptions(overworld.getDimensionTypeSupplier(), flat),
              Lifecycle.stable());
          GeneratorOptions generatorOptions =
              new GeneratorOptions(options.seed(), options.structures(), false, dimensions);
          mc.method_29607(options.name(), levelInfo, registryManager, generatorOptions);
          answerWorldLoadPrompt(mc);
        });
  }

  private static void answerWorldLoadPrompt(MinecraftClient mc) {
    Screen screen = mc.currentScreen;
    if (screen instanceof BackupPromptScreen) {
      pressLabelled(screen, new TranslatableText("selectWorld.backupJoinSkipButton"));
    } else if (screen instanceof ConfirmScreen
        && new TranslatableText("selectWorld.backupQuestion.experimental")
            .getString()
            .equals(screen.getTitle().getString())) {
      pressLabelled(screen, ScreenTexts.PROCEED);
    }
  }

  private static void pressLabelled(Screen screen, Text label) {
    for (Element child : screen.children()) {
      if (child instanceof ButtonWidget button
          && label.getString().equals(button.getMessage().getString())) {
        LOG.info(
            String.format(
                "world load: answered the \"%s\" prompt with \"%s\"",
                screen.getTitle().getString(), label.getString()));
        button.onPress();
        return;
      }
    }
    LOG.warning(
        String.format(
            "world load: \"%s\" is up but has no \"%s\" button",
            screen.getTitle().getString(), label.getString()));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            mc().openScreen(new ConnectScreen(mc().currentScreen, mc(), info));
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.16.5 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found;
    try {
      found = storage.levelExists(worldName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.startIntegratedServer(worldName);
          answerWorldLoadPrompt(mc);
        });
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataPackSettings.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          DynamicRegistryManager.Impl registryManager = DynamicRegistryManager.create();
          Registry<Biome> biomes = registryManager.get(Registry.BIOME_KEY);
          FlatChunkGenerator flat = new FlatChunkGenerator(FlatWorldSettings.config(biomes));
          GeneratorOptions defaults =
              GeneratorOptions.getDefaultOptions(
                  registryManager.get(Registry.DIMENSION_TYPE_KEY),
                  biomes,
                  registryManager.get(Registry.NOISE_SETTINGS_WORLDGEN));
          SimpleRegistry<DimensionOptions> dimensions = defaults.getDimensions();
          DimensionOptions overworld = dimensions.get(DimensionOptions.OVERWORLD);
          dimensions.set(
              dimensions.getRawId(overworld),
              DimensionOptions.OVERWORLD,
              new DimensionOptions(overworld.getDimensionTypeSupplier(), flat),
              Lifecycle.stable());
          GeneratorOptions generatorOptions =
              new GeneratorOptions(options.seed(), options.structures(), false, dimensions);
          mc.createWorld(options.name(), levelInfo, registryManager, generatorOptions);
          answerWorldLoadPrompt(mc);
        });
  }

  private static void answerWorldLoadPrompt(MinecraftClient mc) {
    Screen screen = mc.currentScreen;
    if (screen instanceof BackupPromptScreen) {
      pressLabelled(screen, new TranslatableText("selectWorld.backupJoinSkipButton"));
    } else if (screen instanceof ConfirmScreen
        && new TranslatableText("selectWorld.backupQuestion.experimental")
            .getString()
            .equals(screen.getTitle().getString())) {
      pressLabelled(screen, ScreenTexts.PROCEED);
    }
  }

  private static void pressLabelled(Screen screen, Text label) {
    for (Element child : screen.children()) {
      if (child instanceof ButtonWidget button
          && label.getString().equals(button.getMessage().getString())) {
        LOG.info(
            String.format(
                "world load: answered the \"%s\" prompt with \"%s\"",
                screen.getTitle().getString(), label.getString()));
        button.onPress();
        return;
      }
    }
    LOG.warning(
        String.format(
            "world load: \"%s\" is up but has no \"%s\" button",
            screen.getTitle().getString(), label.getString()));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            mc().openScreen(new ConnectScreen(mc().currentScreen, mc(), info));
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.18.1 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found;
    try {
      found = storage.levelExists(worldName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.startIntegratedServer(worldName);
          answerWorldLoadPrompt(mc);
        });
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataPackSettings.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          DynamicRegistryManager.Impl registryManager = DynamicRegistryManager.create();
          Registry<Biome> biomes = registryManager.get(Registry.BIOME_KEY);
          FlatChunkGenerator flat = new FlatChunkGenerator(FlatWorldSettings.config(biomes));
          SimpleRegistry<DimensionOptions> dimensions =
              GeneratorOptions.getRegistryWithReplacedOverworldGenerator(
                  registryManager.get(Registry.DIMENSION_TYPE_KEY),
                  GeneratorOptions.getDefaultOptions(registryManager).getDimensions(),
                  flat);
          GeneratorOptions generatorOptions =
              new GeneratorOptions(options.seed(), options.structures(), false, dimensions);
          mc.createWorld(options.name(), levelInfo, registryManager, generatorOptions);
          answerWorldLoadPrompt(mc);
        });
  }

  private static void answerWorldLoadPrompt(MinecraftClient mc) {
    Screen screen = mc.currentScreen;
    if (screen instanceof BackupPromptScreen) {
      pressLabelled(screen, new TranslatableText("selectWorld.backupJoinSkipButton"));
    } else if (screen instanceof ConfirmScreen
        && new TranslatableText("selectWorld.backupQuestion.experimental")
            .getString()
            .equals(screen.getTitle().getString())) {
      pressLabelled(screen, ScreenTexts.PROCEED);
    }
  }

  private static void pressLabelled(Screen screen, Text label) {
    for (Element child : screen.children()) {
      if (child instanceof ButtonWidget button
          && label.getString().equals(button.getMessage().getString())) {
        LOG.info(
            String.format(
                "world load: answered the \"%s\" prompt with \"%s\"",
                screen.getTitle().getString(), label.getString()));
        button.onPress();
        return;
      }
    }
    LOG.warning(
        String.format(
            "world load: \"%s\" is up but has no \"%s\" button",
            screen.getTitle().getString(), label.getString()));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.18.2 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found;
    try {
      found = storage.levelExists(worldName);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.startIntegratedServer(worldName);
          answerWorldLoadPrompt(mc);
        });
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataPackSettings.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          DynamicRegistryManager.Immutable registryManager =
              DynamicRegistryManager.createAndLoad().toImmutable();
          Registry<Biome> biomes = registryManager.get(Registry.BIOME_KEY);
          Registry<StructureSet> structureSets = registryManager.get(Registry.STRUCTURE_SET_KEY);
          FlatChunkGenerator flat =
              new FlatChunkGenerator(
                  structureSets, FlatWorldSettings.config(biomes, structureSets));
          Registry<DimensionOptions> dimensions =
              GeneratorOptions.getRegistryWithReplacedOverworldGenerator(
                  registryManager.get(Registry.DIMENSION_TYPE_KEY),
                  GeneratorOptions.getDefaultOptions(registryManager).getDimensions(),
                  flat);
          GeneratorOptions generatorOptions =
              new GeneratorOptions(options.seed(), options.structures(), false, dimensions);
          mc.createWorld(options.name(), levelInfo, registryManager, generatorOptions);
          answerWorldLoadPrompt(mc);
        });
  }

  private static void answerWorldLoadPrompt(MinecraftClient mc) {
    Screen screen = mc.currentScreen;
    if (screen instanceof BackupPromptScreen) {
      pressLabelled(screen, new TranslatableText("selectWorld.backupJoinSkipButton"));
    } else if (screen instanceof ConfirmScreen
        && new TranslatableText("selectWorld.backupQuestion.experimental")
            .getString()
            .equals(screen.getTitle().getString())) {
      pressLabelled(screen, ScreenTexts.PROCEED);
    }
  }

  private static void pressLabelled(Screen screen, Text label) {
    for (Element child : screen.children()) {
      if (child instanceof ButtonWidget button
          && label.getString().equals(button.getMessage().getString())) {
        LOG.info(
            String.format(
                "world load: answered the \"%s\" prompt with \"%s\"",
                screen.getTitle().getString(), label.getString()));
        button.onPress();
        return;
      }
    }
    LOG.warning(
        String.format(
            "world load: \"%s\" is up but has no \"%s\" button",
            screen.getTitle().getString(), label.getString()));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.19 || 1.19.2 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(mc.currentScreen, worldName));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataPackSettings.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          DynamicRegistryManager.Immutable registryManager =
              DynamicRegistryManager.createAndLoad().toImmutable();
          Registry<Biome> biomes = registryManager.get(Registry.BIOME_KEY);
          Registry<StructureSet> structureSets = registryManager.get(Registry.STRUCTURE_SET_KEY);
          FlatChunkGenerator flat =
              new FlatChunkGenerator(
                  structureSets, FlatWorldSettings.config(biomes, structureSets));
          WorldPreset preset =
              registryManager.get(Registry.WORLD_PRESET_KEY).getOrThrow(WorldPresets.FLAT);
          Registry<DimensionOptions> dimensions =
              GeneratorOptions.getRegistryWithReplacedOverworldGenerator(
                  registryManager.get(Registry.DIMENSION_TYPE_KEY),
                  preset
                      .createGeneratorOptions(options.seed(), options.structures(), false)
                      .getDimensions(),
                  flat);
          GeneratorOptions generatorOptions =
              new GeneratorOptions(options.seed(), options.structures(), false, dimensions);
          mc.createIntegratedServerLoader()
              .createAndStart(options.name(), levelInfo, registryManager, generatorOptions);
        });
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.19.3 || 1.19.4 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(mc.currentScreen, worldName));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      Registry<DimensionType> dimensionTypes =
                          registries.get(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT);
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getWrapperOrThrow(RegistryKeys.BIOME),
                                  registries.getWrapperOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getWrapperOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    }));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.20.1 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(mc.currentScreen, worldName));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      Registry<DimensionType> dimensionTypes =
                          registries.get(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT);
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getWrapperOrThrow(RegistryKeys.BIOME),
                                  registries.getWrapperOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getWrapperOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    }));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, false);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info, false);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.20.4 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(worldName, () -> {}));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      Registry<DimensionType> dimensionTypes =
                          registries.get(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT);
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getWrapperOrThrow(RegistryKeys.BIOME),
                                  registries.getWrapperOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getWrapperOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    },
                    mc.currentScreen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, ServerInfo.ServerType.OTHER);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info, false);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(mc()::stop);
  }

//?}
//? if 1.21 || 1.21.1 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(worldName, () -> {}));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      Registry<DimensionType> dimensionTypes =
                          registries.get(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT);
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getWrapperOrThrow(RegistryKeys.BIOME),
                                  registries.getWrapperOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getWrapperOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    },
                    mc.currentScreen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, ServerInfo.ServerType.OTHER);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          net.minecraft.client.MinecraftClient mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          net.minecraft.server.MinecraftServer server = mc.getServer();
          if (server != null) {
            server.stop(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.4 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(worldName, () -> {}));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules =
        new GameRules(net.minecraft.resource.featuretoggle.FeatureFlags.VANILLA_FEATURES);
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      RegistryWrapper<DimensionType> dimensionTypes =
                          registries.getOrThrow(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries
                              .getOrThrow(RegistryKeys.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getOrThrow(RegistryKeys.BIOME),
                                  registries.getOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    },
                    mc.currentScreen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, ServerInfo.ServerType.OTHER);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          MinecraftClient mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          MinecraftServer server = mc.getServer();
          if (server != null) {
            server.stop(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(worldName, () -> {}));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules =
        new GameRules(net.minecraft.resource.featuretoggle.FeatureFlags.VANILLA_FEATURES);
    if (!options.mobSpawning()) {
      rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.get(GameRules.DO_INSOMNIA).set(false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      RegistryWrapper<DimensionType> dimensionTypes =
                          registries.getOrThrow(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries
                              .getOrThrow(RegistryKeys.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getOrThrow(RegistryKeys.BIOME),
                                  registries.getOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    },
                    mc.currentScreen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, ServerInfo.ServerType.OTHER);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect(net.minecraft.text.Text.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          MinecraftClient mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          MinecraftServer server = mc.getServer();
          if (server != null) {
            server.stop(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.11 {
  @Override
  public void joinLocalWorld(String worldName) {
    MinecraftClient mc = mc();
    LevelStorage storage = mc.getLevelStorage();
    boolean found = false;
    try {
      for (LevelStorage.LevelSave save : storage.getLevelList()) {
        if (save.getRootPath().equals(worldName)) {
          found = true;
          break;
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to read level list: " + e.getMessage(), e);
    }
    if (!found) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    IntegratedServerLoader loader = mc.createIntegratedServerLoader();
    onClientThread(() -> loader.start(worldName, () -> {}));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules =
        new GameRules(net.minecraft.resource.featuretoggle.FeatureFlags.VANILLA_FEATURES);
    if (!options.mobSpawning()) {
      rules.setValue(GameRules.DO_MOB_SPAWNING, false, null);
    }
    if (!options.daylightCycle()) {
      rules.setValue(GameRules.ADVANCE_TIME, false, null);
    }
    if (!options.weatherCycle()) {
      rules.setValue(GameRules.ADVANCE_WEATHER, false, null);
    }
    if (!options.insomnia()) {
      rules.setValue(GameRules.SPAWN_PHANTOMS, false, null);
    }
    LevelInfo levelInfo =
        new LevelInfo(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            DataConfiguration.SAFE_MODE);
    MinecraftClient mc = mc();
    onClientThread(
        () ->
            mc.createIntegratedServerLoader()
                .createAndStart(
                    options.name(),
                    levelInfo,
                    new GeneratorOptions(options.seed(), options.structures(), false),
                    registries -> {
                      RegistryWrapper<DimensionType> dimensionTypes =
                          registries.getOrThrow(RegistryKeys.DIMENSION_TYPE);
                      WorldPreset preset =
                          registries
                              .getOrThrow(RegistryKeys.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatChunkGenerator flat =
                          new FlatChunkGenerator(
                              FlatWorldSettings.config(
                                  registries.getOrThrow(RegistryKeys.BIOME),
                                  registries.getOrThrow(RegistryKeys.STRUCTURE_SET),
                                  registries.getOrThrow(RegistryKeys.PLACED_FEATURE)));
                      return new DimensionOptionsRegistryHolder(
                          DimensionOptionsRegistryHolder.createRegistry(
                              dimensionTypes,
                              preset.createDimensionsRegistryHolder().dimensions(),
                              flat));
                    },
                    mc.currentScreen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parse(address);
    ServerInfo info = new ServerInfo(address, address, ServerInfo.ServerType.OTHER);
    onClientThread(
        () -> {
          try {
            ConnectScreen.connect(mc().currentScreen, mc(), serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.connect(%s:%s)",
                    serverAddress.getAddress(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.world != null) {
            mc.world.disconnect(net.minecraft.text.Text.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false, false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          MinecraftClient mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          MinecraftServer server = mc.getServer();
          if (server != null) {
            server.stop(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getThread());
          }
          mc.stop();
        });
  }

//?}
  @Override
  public boolean isInWorld() {
    return mc().player != null;
  }

  @Override
  public boolean isWorldReady() {
    return mc().player != null && mc().currentScreen == null && mc().getOverlay() == null;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    return mc().player == null && mc().getNetworkHandler() != null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return mc().getOverlay() == null;
  }

  /**
   * Spawn-region chunk tasks the integrated server still has outstanding while a local world is
   * loading — the only progress-like number a 1.18.2 client can see before the level is ready.
   *
   * <p>Not a percentage, and deliberately not presented as one: the wait only compares samples, so
   * all this has to do is change while the server is working and stop changing while it is stuck.
   * Reported as {@code -1} whenever there is nothing to watch (no local server, or already in the
   * world), which leaves the caller on its plain deadline.
   */
//? if 1.14.4 || 1.15.2 {
  @Override
  public float worldLoadProgress() {
    MinecraftClient mc = mc();
    if (mc.player != null || mc.getServer() == null) {
      return -1f;
    }
    ServerWorld overworld = mc.getServer().getWorld(DimensionType.OVERWORLD);
    return overworld == null ? -1f : overworld.getChunkManager().getLoadedChunkCount();
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    ServerWorld overworld = server.getWorld(DimensionType.OVERWORLD);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    boolean settled = overworld.getChunkManager().getChunk(0, 0, ChunkStatus.FULL, false) != null;
    LOG.info(String.format("worldGenSettled: origin chunk generated=%s", settled));
    return settled;
  }

//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public float worldLoadProgress() {
    MinecraftClient mc = mc();
    if (mc.player != null || mc.getServer() == null) {
      return -1f;
    }
    ServerWorld overworld = mc.getServer().getWorld(World.OVERWORLD);
    return overworld == null ? -1f : overworld.getChunkManager().getPendingTasks();
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    ServerWorld overworld = server.getWorld(World.OVERWORLD);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    int pending = overworld.getChunkManager().getPendingTasks();
    LOG.info(String.format("worldGenSettled: %s pending chunk task(s)", pending));
    return pending == 0;
  }

//?}
  private static final int GLFW_PRESS = 1;
  private static final int GLFW_RELEASE = 0;

  /**
   * Resolves a script key name to an {@link InputUtil.Key}. Accepts either a key binding id
   * ("key.jump") or a GLFW-style key name ("F3"), lower-cased to the "key.keyboard.*" namespace.
   * Returns {@code null} when unresolvable.
   */
  /**
   * Dispatches a synthetic key event through the vanilla handler that owns the resolved key type.
   *
   * <p>A binding can be bound to a mouse button — {@code key.attack} and {@code key.use} are, by
   * default — and {@link Keyboard#onKey} only ever resolves keyboard codes. Dispatching a
   * mouse-bound binding there indexes an unrelated key, so the binding never toggles and the press
   * is silently lost; route it through the mouse handler instead. (Scan codes go through the
   * keyboard handler as a scan code rather than a key symbol.)
   */
  /**
   * Reflects into the private {@link Mouse#onMouseButton} callback (the GLFW mouse-button handler),
   * so synthetic clicks flow through the same screen/binding dispatch as real input.
   */
//? if 1.14.4 {
  private InputUtil.KeyCode resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : mc().options.keysAll) {
        if (binding.getId().equals(key)) {
          try {
            java.lang.reflect.Field field = KeyBinding.class.getDeclaredField("keyCode");
            field.setAccessible(true);
            InputUtil.KeyCode bound = (InputUtil.KeyCode) field.get(binding);
            if (bound == null || binding.isNotBound()) {
              return null;
            }
            return bound;
          } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.log(Level.WARNING, String.format("keyDown: unresolvable binding '%s'", key), e);
            return null;
          }
        }
      }
      return null;
    }
    try {
      return InputUtil.fromName("key.keyboard." + key.toLowerCase(Locale.ROOT));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, String.format("keyDown: unresolvable key name '%s'", key), e);
      return null;
    }
  }

  private void dispatchKey(InputUtil.KeyCode key, int action) {
    if (key.getCategory() == InputUtil.Type.MOUSE) {
      dispatchMouse(key.getKeyCode(), action);
      return;
    }
    Keyboard keyboard = mc().keyboard;
    long handle = mc().window.getHandle();
    boolean scancode = key.getCategory() == InputUtil.Type.SCANCODE;
    int code = scancode ? -1 : key.getKeyCode();
    int scan = scancode ? key.getKeyCode() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> keyboard.onKey(handle, code, scan, action, 0)));
  }

  @Override
  public boolean keyDown(String key) {
    InputUtil.KeyCode resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputUtil.KeyCode resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    Mouse mouse = mc().mouse;
    long handle = mc().window.getHandle();
    onClientThread(
        () -> {
          try {
            Method m =
                Mouse.class.getDeclaredMethod(
                    "onMouseButton", long.class, int.class, int.class, int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(mouse, handle, button, action, 0);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

//?}
//? if 1.15.2 {
  private InputUtil.KeyCode resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : mc().options.keysAll) {
        if (binding.getId().equals(key)) {
          try {
            java.lang.reflect.Field field = KeyBinding.class.getDeclaredField("keyCode");
            field.setAccessible(true);
            InputUtil.KeyCode bound = (InputUtil.KeyCode) field.get(binding);
            if (bound == null || binding.isNotBound()) {
              return null;
            }
            return bound;
          } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.log(Level.WARNING, String.format("keyDown: unresolvable binding '%s'", key), e);
            return null;
          }
        }
      }
      return null;
    }
    try {
      return InputUtil.fromName("key.keyboard." + key.toLowerCase(Locale.ROOT));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, String.format("keyDown: unresolvable key name '%s'", key), e);
      return null;
    }
  }

  private void dispatchKey(InputUtil.KeyCode key, int action) {
    if (key.getCategory() == InputUtil.Type.MOUSE) {
      dispatchMouse(key.getKeyCode(), action);
      return;
    }
    Keyboard keyboard = mc().keyboard;
    long handle = mc().getWindow().getHandle();
    boolean scancode = key.getCategory() == InputUtil.Type.SCANCODE;
    int code = scancode ? -1 : key.getKeyCode();
    int scan = scancode ? key.getKeyCode() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> keyboard.onKey(handle, code, scan, action, 0)));
  }

  @Override
  public boolean keyDown(String key) {
    InputUtil.KeyCode resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputUtil.KeyCode resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    Mouse mouse = mc().mouse;
    long handle = mc().getWindow().getHandle();
    onClientThread(
        () -> {
          try {
            Method m =
                Mouse.class.getDeclaredMethod(
                    "onMouseButton", long.class, int.class, int.class, int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(mouse, handle, button, action, 0);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 {
  private InputUtil.Key resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : mc().options.keysAll) {
        if (binding.getTranslationKey().equals(key)) {
          try {
            String bound = binding.getBoundKeyTranslationKey();
            if (bound == null || binding.isUnbound()) {
              return null;
            }
            return InputUtil.fromTranslationKey(bound);
          } catch (RuntimeException e) {
            LOG.log(Level.WARNING, String.format("keyDown: unresolvable binding '%s'", key), e);
            return null;
          }
        }
      }
      return null;
    }
    try {
      return InputUtil.fromTranslationKey("key.keyboard." + key.toLowerCase(Locale.ROOT));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, String.format("keyDown: unresolvable key name '%s'", key), e);
      return null;
    }
  }

  private void dispatchKey(InputUtil.Key key, int action) {
    if (key.getCategory() == InputUtil.Type.MOUSE) {
      dispatchMouse(key.getCode(), action);
      return;
    }
    Keyboard keyboard = mc().keyboard;
    long handle = mc().getWindow().getHandle();
    boolean scancode = key.getCategory() == InputUtil.Type.SCANCODE;
    int code = scancode ? -1 : key.getCode();
    int scan = scancode ? key.getCode() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> keyboard.onKey(handle, code, scan, action, 0)));
  }

  @Override
  public boolean keyDown(String key) {
    InputUtil.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputUtil.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    Mouse mouse = mc().mouse;
    long handle = mc().getWindow().getHandle();
    onClientThread(
        () -> {
          try {
            Method m =
                Mouse.class.getDeclaredMethod(
                    "onMouseButton", long.class, int.class, int.class, int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(mouse, handle, button, action, 0);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

//?}
//? if 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  private InputUtil.Key resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : mc().options.allKeys) {
        if (binding.getTranslationKey().equals(key)) {
          try {
            String bound = binding.getBoundKeyTranslationKey();
            if (bound == null || binding.isUnbound()) {
              return null;
            }
            return InputUtil.fromTranslationKey(bound);
          } catch (RuntimeException e) {
            LOG.log(Level.WARNING, String.format("keyDown: unresolvable binding '%s'", key), e);
            return null;
          }
        }
      }
      return null;
    }
    try {
      return InputUtil.fromTranslationKey("key.keyboard." + key.toLowerCase(Locale.ROOT));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, String.format("keyDown: unresolvable key name '%s'", key), e);
      return null;
    }
  }

  private void dispatchKey(InputUtil.Key key, int action) {
    if (key.getCategory() == InputUtil.Type.MOUSE) {
      dispatchMouse(key.getCode(), action);
      return;
    }
    Keyboard keyboard = mc().keyboard;
    long handle = mc().getWindow().getHandle();
    boolean scancode = key.getCategory() == InputUtil.Type.SCANCODE;
    int code = scancode ? -1 : key.getCode();
    int scan = scancode ? key.getCode() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> keyboard.onKey(handle, code, scan, action, 0)));
  }

  @Override
  public boolean keyDown(String key) {
    InputUtil.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputUtil.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    Mouse mouse = mc().mouse;
    long handle = mc().getWindow().getHandle();
    onClientThread(
        () -> {
          try {
            Method m =
                Mouse.class.getDeclaredMethod(
                    "onMouseButton", long.class, int.class, int.class, int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(mouse, handle, button, action, 0);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

//?}
//? if 1.21.10 || 1.21.11 {
  private InputUtil.Key resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : mc().options.allKeys) {
        if (binding.getId().equals(key)) {
          try {
            String bound = binding.getBoundKeyTranslationKey();
            if (bound == null || binding.isUnbound()) {
              return null;
            }
            return InputUtil.fromTranslationKey(bound);
          } catch (RuntimeException e) {
            LOG.log(Level.WARNING, String.format("keyDown: unresolvable binding '%s'", key), e);
            return null;
          }
        }
      }
      return null;
    }
    try {
      return InputUtil.fromTranslationKey("key.keyboard." + key.toLowerCase(Locale.ROOT));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, String.format("keyDown: unresolvable key name '%s'", key), e);
      return null;
    }
  }

  private void dispatchKey(InputUtil.Key key, int action) {
    if (key.getCategory() == InputUtil.Type.MOUSE) {
      dispatchMouse(key.getCode(), action);
      return;
    }
    Keyboard keyboard = mc().keyboard;
    long handle = mc().getWindow().getHandle();
    boolean scancode = key.getCategory() == InputUtil.Type.SCANCODE;
    int code = scancode ? -1 : key.getCode();
    int scan = scancode ? key.getCode() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> dispatchKeyboard(handle, action, code, scan)));
  }

  private void dispatchKeyboard(long handle, int action, int code, int scan) {
    Keyboard keyboard = mc().keyboard;
    try {
      Method m =
          Keyboard.class.getDeclaredMethod(
              "onKey", long.class, int.class, net.minecraft.client.input.KeyInput.class);
      m.setAccessible(true);
      m.invoke(keyboard, handle, action, new net.minecraft.client.input.KeyInput(code, scan, 0));
    } catch (ReflectiveOperationException e) {
      LOG.log(Level.SEVERE, "keyboard: failed to dispatch a key", e);
    }
  }

  @Override
  public boolean keyDown(String key) {
    InputUtil.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputUtil.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    Mouse mouse = mc().mouse;
    long handle = mc().getWindow().getHandle();
    onClientThread(
        () -> {
          try {
            Method m =
                Mouse.class.getDeclaredMethod(
                    "onMouseButton",
                    long.class,
                    net.minecraft.client.input.MouseInput.class,
                    int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(mouse, handle, new net.minecraft.client.input.MouseInput(button, 0), action);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

//?}
  @Override
  public boolean mouseDown(int button) {
    dispatchMouse(button, GLFW_PRESS);
    return true;
  }

  @Override
  public void mouseUp(int button) {
    dispatchMouse(button, GLFW_RELEASE);
  }

//? if 1.14.4 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getEntityName(),
        mc.player.x,
        mc.player.y,
        mc.player.z,
        net.minecraft.world.dimension.DimensionType.getId(mc.player.dimension).toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null
        ? null
        : server.getLevelStorage().getSavesDirectory().resolve(server.getLevelName());
  }

//?}
//? if 1.15.2 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getEntityName(),
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        net.minecraft.world.dimension.DimensionType.getId(mc.player.dimension).toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null
        ? null
        : server.getLevelStorage().getSavesDirectory().resolve(server.getLevelName());
  }

//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getEntityName(),
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        mc.player.getEntityWorld().getRegistryKey().getValue().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

//?}
//? if 1.20.4 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getGameProfile().getName(),
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        mc.player.getEntityWorld().getRegistryKey().getValue().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getGameProfile().getName(),
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        mc.player.getEntityWorld().getRegistryKey().getValue().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    MinecraftServer server = mc().getServer();
    if (server == null || server.isOnThread()) {
      return action.get();
    }
    return server.submit(action).join();
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getGameProfile().getName(),
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        mc.player.getWorld().getRegistryKey().getValue().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

//?}
//? if 1.21.10 || 1.21.11 {
  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    return new net.minecheck.platform.api.PlayerInfo(
        mc.player.getGameProfile().name(),
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        mc.player.getEntityWorld().getRegistryKey().getValue().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

//?}
  @Override
  public String playerNbt() {
    return onServerThread(this::playerNbtNow);
  }

//? if 1.14.4 || 1.15.2 || 1.16.4 {
  private String playerNbtNow() {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null) {
      return null;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return null;
    }
    net.minecraft.nbt.CompoundTag nbt = new net.minecraft.nbt.CompoundTag();
    player.toTag(nbt);
    stripVolatile(nbt);
    return nbt.toString();
  }

//?}
//? if 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  private String playerNbtNow() {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null) {
      return null;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return null;
    }
    net.minecraft.nbt.NbtCompound nbt = new net.minecraft.nbt.NbtCompound();
    player.writeNbt(nbt);
    stripVolatile(nbt);
    return nbt.toString();
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  private String playerNbtNow() {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null) {
      return null;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return null;
    }
    net.minecraft.storage.NbtWriteView view =
        net.minecraft.storage.NbtWriteView.create(
            net.minecraft.util.ErrorReporter.EMPTY, server.getRegistryManager());
    player.writeData(view);
    net.minecraft.nbt.NbtCompound nbt = view.getNbt();
    stripVolatile(nbt);
    return nbt.toString();
  }

//?}
  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

      // readData restores the saved fields but does not move the server player; teleport explicitly
      // so position and rotation are part of the restored state instead of merely stored on it.
//? if 1.14.4 || 1.15.2 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.CompoundTag nbt = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.fromTag(nbt);
      net.minecraft.nbt.ListTag pos = nbt.getList("Pos", 6);
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null
        || server.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD) == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.CompoundTag rules =
        server
            .getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD)
            .getGameRules()
            .toNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

//?}
//? if 1.16.4 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.CompoundTag nbt = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.fromTag(nbt);
      net.minecraft.nbt.ListTag pos = nbt.getList("Pos", 6);
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null || server.getOverworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.CompoundTag rules = server.getOverworld().getGameRules().toNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

//?}
//? if 1.16.5 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.NbtCompound nbt = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.readNbt(nbt);
      net.minecraft.nbt.NbtList pos = nbt.getList("Pos", 6);
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null || server.getOverworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.NbtCompound rules = server.getOverworld().getGameRules().toNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.NbtCompound nbt = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.readNbt(nbt);
      net.minecraft.nbt.NbtList pos = nbt.getList("Pos", net.minecraft.nbt.NbtElement.DOUBLE_TYPE);
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null || server.getOverworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.NbtCompound rules = server.getOverworld().getGameRules().toNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.NbtCompound nbt = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.readNbt(nbt);
      net.minecraft.nbt.NbtList pos = nbt.getList("Pos", net.minecraft.nbt.NbtElement.DOUBLE_TYPE);
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null || server.getOverworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.NbtCompound rules = server.getOverworld().getGameRules().toNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.NbtCompound nbt = net.minecraft.nbt.StringNbtReader.readCompound(snbt);
      player.readData(
          net.minecraft.storage.NbtReadView.create(
              net.minecraft.util.ErrorReporter.EMPTY, server.getRegistryManager(), nbt));
      net.minecraft.nbt.NbtList pos = nbt.getListOrEmpty("Pos");
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0, 0.0), pos.getDouble(1, 0.0), pos.getDouble(2, 0.0));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null || server.getOverworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.NbtCompound rules = server.getOverworld().getGameRules().toNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key, ""));
    }
    return out;
  }

//?}
//? if 1.21.11 {
  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.network.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(mc.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.NbtCompound nbt = net.minecraft.nbt.StringNbtReader.readCompound(snbt);
      player.readData(
          net.minecraft.storage.NbtReadView.create(
              net.minecraft.util.ErrorReporter.EMPTY, server.getRegistryManager(), nbt));
      net.minecraft.nbt.NbtList pos = nbt.getListOrEmpty("Pos");
      if (pos.size() == 3) {
        player.requestTeleport(pos.getDouble(0, 0.0), pos.getDouble(1, 0.0), pos.getDouble(2, 0.0));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getServer();
    if (server == null || server.getOverworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    GameRules rules = server.getOverworld().getGameRules();
    rules.streamRules().forEach(rule -> putRule(out, rules, rule));
    return out;
  }

  private static <T> void putRule(
      java.util.Map<String, String> out,
      GameRules rules,
      net.minecraft.world.rule.GameRule<T> rule) {
    out.put(rule.getId().getPath(), rule.getValueName(rules.getValue(rule)));
  }

//?}
  @Override
  public boolean setGameRule(String name, String value) {
    return integratedCommand("gamerule " + name + " " + value);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

//? if 1.14.4 || 1.15.2 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.world.ServerWorld world =
        server.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD);
    net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
    template.setAuthor("Minecheck");
    template.method_15174(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    net.minecraft.nbt.CompoundTag tag = template.toTag(new net.minecraft.nbt.CompoundTag());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

//?}
//? if 1.16.4 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
    template.setAuthor("Minecheck");
    template.saveFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    net.minecraft.nbt.CompoundTag tag = template.toTag(new net.minecraft.nbt.CompoundTag());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

//?}
//? if 1.16.5 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
    template.setAuthor("Minecheck");
    template.saveFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    net.minecraft.nbt.NbtCompound tag = template.writeNbt(new net.minecraft.nbt.NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

//?}
//? if 1.18.1 || 1.18.2 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
    template.setAuthor("Minecheck");
    template.saveFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    net.minecraft.nbt.NbtCompound tag = template.writeNbt(new net.minecraft.nbt.NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

//?}
//? if 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.structure.StructureTemplate template =
        new net.minecraft.structure.StructureTemplate();
    template.setAuthor("Minecheck");
    template.saveFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    net.minecraft.nbt.NbtCompound tag = template.writeNbt(new net.minecraft.nbt.NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.structure.StructureTemplate template =
        new net.minecraft.structure.StructureTemplate();
    template.setAuthor("Minecheck");
    template.saveFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        java.util.List.of(net.minecraft.block.Blocks.AIR));
    net.minecraft.nbt.NbtCompound tag = template.writeNbt(new net.minecraft.nbt.NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

//?}
  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  /**
   * Per-tick counters are not part of the ideal state; they would stop an untouched player matching
   * between two reads.
   */
//? if 1.14.4 || 1.15.2 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world =
        server.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD);
    try {
      net.minecraft.nbt.CompoundTag tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
      template.fromTag(tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      template.place(world, pos, new net.minecraft.structure.StructurePlacementData());
      return true;
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.CompoundTag tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.Tag value = tag.get(key);
      if (value instanceof net.minecraft.nbt.CompoundTag child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.ListTag list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.CompoundTag child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world =
        server.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD);
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setStructureName(name);
    structure.setSize(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server
            .getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD)
            .getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world =
        server.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD);
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure();
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.pitch = pitch;
            mc.player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.arguments.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null || !mc.player.getEntityName().equals(entityName) || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.rayTrace(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.16.4 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.CompoundTag tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
      template.fromTag(tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.CompoundTag tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.Tag value = tag.get(key);
      if (value instanceof net.minecraft.nbt.CompoundTag child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.ListTag list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.CompoundTag child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setStructureName(name);
    structure.setSize(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.pitch = pitch;
            mc.player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null || !mc.player.getEntityName().equals(entityName) || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.16.5 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
      template.readNbt(tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setStructureName(name);
    structure.setSize(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.pitch = pitch;
            mc.player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null || !mc.player.getEntityName().equals(entityName) || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.18.1 || 1.18.2 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
      template.readNbt(tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setStructureName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null || !mc.player.getEntityName().equals(entityName) || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.19 || 1.19.2 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.StructureTemplate template =
          new net.minecraft.structure.StructureTemplate();
      template.readNbt(tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setTemplateName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null || !mc.player.getEntityName().equals(entityName) || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.StructureTemplate template =
          new net.minecraft.structure.StructureTemplate();
      template.readNbt(
          world
              .getRegistryManager()
              .get(net.minecraft.registry.RegistryKeys.BLOCK)
              .getReadOnlyWrapper(),
          tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setTemplateName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null || !mc.player.getEntityName().equals(entityName) || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.20.4 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(
              new java.io.ByteArrayInputStream(structure),
              net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
      net.minecraft.structure.StructureTemplate template =
          new net.minecraft.structure.StructureTemplate();
      template.readNbt(
          world
              .getRegistryManager()
              .get(net.minecraft.registry.RegistryKeys.BLOCK)
              .getReadOnlyWrapper(),
          tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.MODE, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      return false;
    }
    structure.setTemplateName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.saveStructure();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null
        || !mc.player.getGameProfile().getName().equals(entityName)
        || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.21 || 1.21.1 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(
              new java.io.ByteArrayInputStream(structure),
              net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
      net.minecraft.structure.StructureTemplate template =
          new net.minecraft.structure.StructureTemplate();
      template.readNbt(
          world
              .getRegistryManager()
              .get(net.minecraft.registry.RegistryKeys.BLOCK)
              .getReadOnlyWrapper(),
          tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "TicksSinceLastVibration",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      LOG.warning("Minecheck: configureStructureBlock has no integrated server");
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    boolean placed =
        world.setBlockState(
            pos,
            net.minecraft.block.Blocks.STRUCTURE_BLOCK
                .getDefaultState()
                .with(net.minecraft.block.StructureBlock.MODE, structureMode),
            3);
    LOG.info(
        "Minecheck: configureStructureBlock placed="
            + placed
            + " state="
            + world.getBlockState(pos)
            + " loaded="
            + world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4));
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      LOG.warning(
          "Minecheck: configureStructureBlock found "
              + (blockEntity == null ? "no block entity" : blockEntity.getClass().getName())
              + " at "
              + pos);
      return false;
    }
    structure.setTemplateName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      LOG.warning(
          "Minecheck: saveStructureBlock found no structure block at " + x + "," + y + "," + z);
      return false;
    }
    boolean saved = structure.saveStructure();
    LOG.info("Minecheck: saveStructureBlock " + x + "," + y + "," + z + " -> " + saved);
    return saved;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null
        || !mc.player.getGameProfile().getName().equals(entityName)
        || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(
              new java.io.ByteArrayInputStream(structure),
              net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
      net.minecraft.structure.StructureTemplate template =
          new net.minecraft.structure.StructureTemplate();
      template.readNbt(
          world.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.BLOCK), tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "TicksSinceLastVibration",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      LOG.warning("Minecheck: configureStructureBlock has no integrated server");
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    boolean placed =
        world.setBlockState(
            pos,
            net.minecraft.block.Blocks.STRUCTURE_BLOCK
                .getDefaultState()
                .with(net.minecraft.block.StructureBlock.MODE, structureMode),
            3);
    LOG.info(
        "Minecheck: configureStructureBlock placed="
            + placed
            + " state="
            + world.getBlockState(pos)
            + " loaded="
            + world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4));
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      LOG.warning(
          "Minecheck: configureStructureBlock found "
              + (blockEntity == null ? "no block entity" : blockEntity.getClass().getName())
              + " at "
              + pos);
      return false;
    }
    structure.setTemplateName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      LOG.warning(
          "Minecheck: saveStructureBlock found no structure block at " + x + "," + y + "," + z);
      return false;
    }
    boolean saved = structure.saveStructure();
    LOG.info("Minecheck: saveStructureBlock " + x + "," + y + "," + z + " -> " + saved);
    return saved;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null
        || !mc.player.getGameProfile().getName().equals(entityName)
        || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.21.10 || 1.21.11 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    try {
      net.minecraft.nbt.NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(
              new java.io.ByteArrayInputStream(structure),
              net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
      net.minecraft.structure.StructureTemplate template =
          new net.minecraft.structure.StructureTemplate();
      template.readNbt(
          world.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.BLOCK), tag);
      net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
      return template.place(
          world,
          pos,
          pos,
          new net.minecraft.structure.StructurePlacementData(),
          world.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "TicksSinceLastVibration",
          "LastDeathLocation",
          "enteredNetherPosition",
          "Score",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(net.minecraft.nbt.NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof net.minecraft.nbt.NbtCompound child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.NbtList list) {
        for (int i = 0; i < list.size(); i++) {
          if (list.get(i) instanceof net.minecraft.nbt.NbtCompound child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public boolean configureStructureBlock(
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
    MinecraftServer server = mc().getServer();
    if (server == null) {
      LOG.warning("Minecheck: configureStructureBlock has no integrated server");
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.enums.StructureBlockMode structureMode =
        net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    boolean placed =
        world.setBlockState(
            pos,
            net.minecraft.block.Blocks.STRUCTURE_BLOCK
                .getDefaultState()
                .with(net.minecraft.block.StructureBlock.MODE, structureMode),
            3);
    LOG.info(
        "Minecheck: configureStructureBlock placed="
            + placed
            + " state="
            + world.getBlockState(pos)
            + " loaded="
            + world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4));
    net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      LOG.warning(
          "Minecheck: configureStructureBlock found "
              + (blockEntity == null ? "no block entity" : blockEntity.getClass().getName())
              + " at "
              + pos);
      return false;
    }
    structure.setTemplateName(name);
    structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
    structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity blockEntity =
        server.getOverworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    if (!(blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
      LOG.warning(
          "Minecheck: saveStructureBlock found no structure block at " + x + "," + y + "," + z);
      return false;
    }
    boolean saved = structure.saveStructure();
    LOG.info("Minecheck: saveStructureBlock " + x + "," + y + "," + z + " -> " + saved);
    return saved;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.world.ServerWorld world = server.getOverworld();
    net.minecraft.block.entity.BlockEntity blockEntity =
        world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return blockEntity instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
        && structure.loadStructure(world);
  }

  @Override
  public void setLook(float pitch, float yaw) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setPitch(pitch);
            mc.player.setYaw(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    MinecraftClient mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES,
                new net.minecraft.util.math.Vec3d(x, y, z));
          }
        });
  }

  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    MinecraftClient mc = mc();
    if (mc.player == null
        || !mc.player.getGameProfile().name().equals(entityName)
        || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
  @Override
  public net.minecheck.platform.api.BlockPosition getCrosshairBlock() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null) {
      return null;
    }
    net.minecraft.util.hit.HitResult hit = mc.crosshairTarget;
    if (hit == null || hit.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.util.math.BlockPos pos =
        ((net.minecraft.util.hit.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

      // Not in a world: no entities are known, which is a legitimate answer for a script probing
      // before/after a join rather than an error.
      // Scoreboard tags are server-side data: the tag set is empty for every client-side entity
      // (vanilla never syncs it), so this is a faithful copy of what the client actually knows.
  /**
   * The hosted world's own view of the block, read on the server thread — see {@link
   * net.minecheck.platform.api.ClientPlatform#getServerBlock}.
   */
  /**
   * The hosted world's view of the block in {@code dimension}, or in the overworld when it is
   * {@code null} - see {@link
   * net.minecheck.platform.api.ClientPlatform#getServerBlock(BlockPosition, String)}. The client's
   * own copy only holds the dimension the player is in, so a read of any other one has an answer
   * only through the server this client hosts.
   */
//? if 1.14.4 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registry.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.toTag(new net.minecraft.nbt.CompoundTag()));
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.util.registry.Registry.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.15.2 || 1.16.4 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registry.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.toTag(new net.minecraft.nbt.CompoundTag()));
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.util.registry.Registry.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.16.5 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registry.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.writeNbt(new net.minecraft.nbt.NbtCompound()));
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.util.registry.Registry.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registry.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.createNbt());
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.util.registry.Registry.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.19.3 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registries.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.createNbt());
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.19.4 || 1.20.1 || 1.20.4 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registries.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.createNbt());
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registries.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.createNbt(mc.world.getRegistryManager()));
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

//?}
//? if 1.21.4 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    MinecraftClient mc = mc();
    net.minecraft.client.world.ClientWorld world = mc.world;
    if (world == null) {
      return java.util.List.of();
    }
    net.minecraft.util.Identifier typeId =
        type == null ? null : net.minecraft.util.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.entity.Entity entity : world.getEntities()) {
      net.minecraft.util.Identifier actual = Registries.ENTITY_TYPE.getId(entity.getType());
      if (typeId != null && !actual.equals(typeId)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              actual.toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.math.BlockPos blockPos =
        new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
      return null;
    }
    net.minecraft.block.BlockState state = mc.world.getBlockState(blockPos);
    net.minecraft.block.entity.BlockEntity blockEntity = mc.world.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.createNbt(mc.world.getRegistryManager()));
    return new net.minecheck.platform.api.BlockInfo(
        net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getServerBlock(pos, null);
  }

//?}
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    YarnServerPlatform view = new YarnServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }

  /**
   * The daylight time the client sees. Vanilla keeps a client's world time in step with the
   * server's, so this is the same clock a dedicated-server phase reads.
   */
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  @Override
  public Long worldTime() {
    MinecraftClient mc = mc();
    return mc.world == null ? null : mc.world.getTimeOfDay();
  }

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public Long worldTime() {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    if (server != null && server.getOverworld() != null) {
      return server.getOverworld().getTimeOfDay();
    }
    return mc.world == null ? null : mc.world.getTimeOfDay();
  }

//?}
  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  @Override
  public String weather() {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      return null;
    }
    if (mc.world.isThundering()) {
      return "thunder";
    }
    return mc.world.isRaining() ? "rain" : "clear";
  }

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public String weather() {
    MinecraftClient mc = mc();
    MinecraftServer server = mc.getServer();
    net.minecraft.world.World world =
        server != null && server.getOverworld() != null ? server.getOverworld() : mc.world;
    if (world == null) {
      return null;
    }
    if (world.isThundering()) {
      return "thunder";
    }
    return world.isRaining() ? "rain" : "clear";
  }

//?}
  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  /**
   * Queues a command on the integrated server this client hosts, and reports whether there was one
   * to queue it on. A client playing on somebody else's server owns neither the time nor the
   * weather, so it answers false rather than pretending the change happened.
   */
//? if 1.14.4 {
  private boolean integratedCommand(String command) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.execute(() -> server.getCommandManager().execute(server.getCommandSource(), command));
    return true;
  }

  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!mc.world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    return mc.world
            .getChunk(x >> 4, z >> 4)
            .sampleHeightmap(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x & 15, z & 15)
        + 1;
  }

//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 {
  private boolean integratedCommand(String command) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.execute(() -> server.getCommandManager().execute(server.getCommandSource(), command));
    return true;
  }

  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!mc.world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    return mc.world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
  }

//?}
//? if 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  private boolean integratedCommand(String command) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.execute(
        () -> server.getCommandManager().executeWithPrefix(server.getCommandSource(), command));
    return true;
  }

  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!mc.world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    return mc.world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
  }

//?}
//? if 1.21.11 {
  private boolean integratedCommand(String command) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.execute(
        () -> server.getCommandManager().parseAndExecute(server.getCommandSource(), command));
    return true;
  }

  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!mc.world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    return mc.world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
  }

//?}
  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient mc = mc();
    return mc.world != null && mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ);
  }

  // ------------------------------------------------------------ GUI / inventory

    // Label matches beat class-name matches: the label is the same string on every loader, the
    // class
    // name is not (`ButtonWidget` here, `Button` on mojmap).
    // The centre is inside the widget, so its own isMouseOver/clicked check passes.
    // The command is sent without a leading slash: the packet carries it that way and the server
    // prefixes it back before dispatch.
    // The chat screen must already be open (openChat) — this only types into it.
      // Screens that own their text editing have no field child — the sign editor is one, so
      // dispatch the characters at the screen instead.
  /** The screen's focused text field, or its first text field when none is focused. */
//? if 1.14.4 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.rayTrace(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      mc.interactionManager.interactBlock(
          mc.player,
          mc.world,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.ContainerScreen<?> handled)) {
      return false;
    }
    net.minecraft.container.Container handler = handled.getContainer();
    if (slot < 0 || slot >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + slot + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    mc.player.networkHandler.sendPacket(
        new net.minecraft.network.packet.c2s.play.ClickWindowC2SPacket(
            handler.syncId,
            slot,
            button,
            slotAction(actionType),
            mc.player.inventory.getCursorStack(),
            handler.getNextActionId(mc.player.inventory)));
    return true;
  }

  private static net.minecraft.container.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.container.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.container.SlotActionType.SWAP;
      case "clone" -> net.minecraft.container.SlotActionType.CLONE;
      case "throw" -> net.minecraft.container.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.container.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.container.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.container.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.AbstractButtonWidget widget)) {
        continue;
      }
      String label = widget.getMessage().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.AbstractButtonWidget target = matches.get(at);
    target.mouseClicked(target.x + target.getWidth() / 2.0, target.y + 1.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.player.sendChatMessage(command.startsWith("/") ? command : "/" + command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.15.2 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.rayTrace(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      mc.interactionManager.interactBlock(
          mc.player,
          mc.world,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.ContainerScreen<?> handled)) {
      return false;
    }
    net.minecraft.container.Container handler = handled.getContainer();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.container.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.container.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.container.SlotActionType.SWAP;
      case "clone" -> net.minecraft.container.SlotActionType.CLONE;
      case "throw" -> net.minecraft.container.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.container.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.container.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.container.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.AbstractButtonWidget widget)) {
        continue;
      }
      String label = widget.getMessage().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.AbstractButtonWidget target = matches.get(at);
    target.mouseClicked(target.x + target.getWidth() / 2.0, target.y + 1.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.player.sendChatMessage(command.startsWith("/") ? command : "/" + command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.16.4 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      mc.interactionManager.interactBlock(
          mc.player,
          mc.world,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.AbstractButtonWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.AbstractButtonWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.AbstractButtonWidget target = matches.get(at);
    target.mouseClicked(
        target.x + target.getWidth() / 2.0, target.y + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.player.sendChatMessage(command.startsWith("/") ? command : "/" + command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.16.5 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      mc.interactionManager.interactBlock(
          mc.player,
          mc.world,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        target.x + target.getWidth() / 2.0, target.y + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.player.sendChatMessage(command.startsWith("/") ? command : "/" + command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.18.1 || 1.18.2 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      mc.interactionManager.interactBlock(
          mc.player,
          mc.world,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        target.x + target.getWidth() / 2.0, target.y + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.player.sendChatMessage(command.startsWith("/") ? command : "/" + command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.19 || 1.19.2 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      // 1.21.11's sign refuses the edit grant to a sneaking player; a use sent while the key is
      // still down reaches the server as a sneak and the save is rejected. Stand up for the use.
      boolean sneaking = mc.player.isSneaking();
      if (sneaking) {
        mc.player.setSneaking(false);
      }
      mc.interactionManager.interactBlock(
          mc.player,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
      if (sneaking) {
        mc.player.setSneaking(true);
      }
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        target.x + target.getWidth() / 2.0, target.y + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.player.sendCommand(command, net.minecraft.text.Text.empty());
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.19.3 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      // 1.21.11's sign refuses the edit grant to a sneaking player; a use sent while the key is
      // still down reaches the server as a sneak and the save is rejected. Stand up for the use.
      boolean sneaking = mc.player.isSneaking();
      if (sneaking) {
        mc.player.setSneaking(false);
      }
      mc.interactionManager.interactBlock(
          mc.player,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
      if (sneaking) {
        mc.player.setSneaking(true);
      }
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        target.getX() + target.getWidth() / 2.0, target.getY() + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.getNetworkHandler().sendChatCommand(command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setInitialFocus(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      // 1.21.11's sign refuses the edit grant to a sneaking player; a use sent while the key is
      // still down reaches the server as a sneak and the save is rejected. Stand up for the use.
      boolean sneaking = mc.player.isSneaking();
      if (sneaking) {
        mc.player.setSneaking(false);
      }
      mc.interactionManager.interactBlock(
          mc.player,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
      if (sneaking) {
        mc.player.setSneaking(true);
      }
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        target.getX() + target.getWidth() / 2.0, target.getY() + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.getNetworkHandler().sendChatCommand(command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setFocused(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.21.4 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      // 1.21.11's sign refuses the edit grant to a sneaking player; a use sent while the key is
      // still down reaches the server as a sneak and the save is rejected. Stand up for the use.
      boolean sneaking = mc.player.isSneaking();
      if (sneaking) {
        mc.player.setSneaking(false);
      }
      mc.interactionManager.interactBlock(
          mc.player,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
      if (sneaking) {
        mc.player.setSneaking(true);
      }
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        target.getX() + target.getWidth() / 2.0, target.getY() + target.getHeight() / 2.0, button);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.getNetworkHandler().sendChatCommand(command);
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().getServer() != null;
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(text.charAt(i), 0)) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setFocused(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(text.charAt(i), 0)) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 1.21.10 || 1.21.11 {
  @Override
  public void useItemOnTarget() {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.util.hit.HitResult hit = mc.player.raycast(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
      // 1.21.11's sign refuses the edit grant to a sneaking player; a use sent while the key is
      // still down reaches the server as a sneak and the save is rejected. Stand up for the use.
      boolean sneaking = mc.player.isSneaking();
      if (sneaking) {
        mc.player.setSneaking(false);
      }
      mc.interactionManager.interactBlock(
          mc.player,
          net.minecraft.util.Hand.MAIN_HAND,
          (net.minecraft.util.hit.BlockHitResult) hit);
      if (sneaking) {
        mc.player.setSneaking(true);
      }
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient mc = mc();
    if (!(mc.currentScreen
        instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      return false;
    }
    net.minecraft.screen.ScreenHandler handler = handled.getScreenHandler();
    mc.interactionManager.clickSlot(
        handler.syncId, slot, button, slotAction(actionType), mc.player);
    return true;
  }

  private static net.minecraft.screen.slot.SlotActionType slotAction(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.screen.slot.SlotActionType.QUICK_MOVE;
      case "swap" -> net.minecraft.screen.slot.SlotActionType.SWAP;
      case "clone" -> net.minecraft.screen.slot.SlotActionType.CLONE;
      case "throw" -> net.minecraft.screen.slot.SlotActionType.THROW;
      case "quick_craft" -> net.minecraft.screen.slot.SlotActionType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.screen.slot.SlotActionType.PICKUP_ALL;
      default -> net.minecraft.screen.slot.SlotActionType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(
        new net.minecraft.client.gui.Click(
            x, y, new net.minecraft.client.input.MouseInput(button, 0)),
        false);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    MinecraftClient mc = mc();
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.widget.ClickableWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.widget.ClickableWidget target = matches.get(at);
    target.mouseClicked(
        new net.minecraft.client.gui.Click(
            target.getX() + target.getWidth() / 2.0,
            target.getY() + target.getHeight() / 2.0,
            new net.minecraft.client.input.MouseInput(button, 0)),
        false);
    return true;
  }

  @Override
  public void runCommand(String command) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.getNetworkHandler().sendChatCommand(command);
  }

  @Override
  public boolean typeText(String text, String target) {
    MinecraftClient mc = mc();
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    net.minecraft.client.gui.screen.Screen screen = mc.currentScreen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.widget.TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(new net.minecraft.client.input.CharInput(text.charAt(i), 0))) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setFocused(field);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(new net.minecraft.client.input.CharInput(text.charAt(i), 0))) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
  private static net.minecraft.client.gui.widget.TextFieldWidget findTextField(
      net.minecraft.client.gui.screen.Screen screen) {
    if (screen.getFocused() instanceof net.minecraft.client.gui.widget.TextFieldWidget focused) {
      return focused;
    }
    for (net.minecraft.client.gui.Element element : screen.children()) {
      if (element instanceof net.minecraft.client.gui.widget.TextFieldWidget widget) {
        return widget;
      }
    }
    return null;
  }

      // Creative mode opens CreativeInventoryScreen, which does NOT extend InventoryScreen
      // (both extend AbstractInventoryScreen), so match either or openScreen("inventory") would
      // time out for a creative player.
//? if 1.14.4 || 1.15.2 {
  @Override
  public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.block.entity.BlockEntity be =
        mc.world.getBlockEntity(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(be instanceof net.minecraft.block.entity.SignBlockEntity sign)) {
      return false;
    }
    onClientThread(() -> mc.player.openEditSignScreen(sign));
    return true;
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    net.minecraft.client.gui.screen.Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof net.minecraft.client.gui.screen.ingame.ContainerScreen;
    }
    return switch (screenId) {
      case "inventory" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen
              || screen instanceof net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
      case "chat" -> screen instanceof net.minecraft.client.gui.screen.ChatScreen;
      case "beacon" -> screen instanceof net.minecraft.client.gui.screen.ingame.BeaconScreen;
      case "sign" -> screen instanceof net.minecraft.client.gui.screen.ingame.SignEditScreen;
      case "chest" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
      case "crafting" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.CraftingTableScreen;
      case "furnace" -> screen instanceof net.minecraft.client.gui.screen.ingame.FurnaceScreen;
      default -> false;
    };
  }

  private net.minecraft.container.Container openHandler(String screenId) {
    net.minecraft.client.gui.screen.Screen screen = mc().currentScreen;
    if (!(screen instanceof net.minecraft.client.gui.screen.ingame.ContainerScreen<?> handled)) {
      throw new IllegalStateException("no container screen is open");
    }
    if (screenId != null && !screenId.isEmpty() && !isScreenOpen(screenId)) {
      throw new IllegalStateException(
          "open screen "
              + screen.getClass().getSimpleName()
              + " does not match '"
              + screenId
              + "'");
    }
    return handled.getContainer();
  }

//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 {
  @Override
  public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.block.entity.BlockEntity be =
        mc.world.getBlockEntity(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(be instanceof net.minecraft.block.entity.SignBlockEntity sign)) {
      return false;
    }
    onClientThread(() -> mc.player.openEditSignScreen(sign));
    return true;
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    net.minecraft.client.gui.screen.Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen;
    }
    return switch (screenId) {
      case "inventory" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen
              || screen instanceof net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
      case "chat" -> screen instanceof net.minecraft.client.gui.screen.ChatScreen;
      case "beacon" -> screen instanceof net.minecraft.client.gui.screen.ingame.BeaconScreen;
      case "sign" -> screen instanceof net.minecraft.client.gui.screen.ingame.SignEditScreen;
      case "chest" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
      case "crafting" -> screen instanceof net.minecraft.client.gui.screen.ingame.CraftingScreen;
      case "furnace" -> screen instanceof net.minecraft.client.gui.screen.ingame.FurnaceScreen;
      default -> false;
    };
  }

  private net.minecraft.screen.ScreenHandler openHandler(String screenId) {
    net.minecraft.client.gui.screen.Screen screen = mc().currentScreen;
    if (!(screen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      throw new IllegalStateException("no container screen is open");
    }
    if (screenId != null && !screenId.isEmpty() && !isScreenOpen(screenId)) {
      throw new IllegalStateException(
          "open screen "
              + screen.getClass().getSimpleName()
              + " does not match '"
              + screenId
              + "'");
    }
    return handled.getScreenHandler();
  }

//?}
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.block.entity.BlockEntity be =
        mc.world.getBlockEntity(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(be instanceof net.minecraft.block.entity.SignBlockEntity sign)) {
      return false;
    }
    // The use already clicked the block, so the server has granted the edit; opening the screen
    // client-side mirrors the Forge/NeoForge path and keeps the typed text out of a screen that
    // the server's own editor packet may replace mid-edit.
    onClientThread(() -> mc.player.openEditSignScreen(sign, true));
    return true;
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    net.minecraft.client.gui.screen.Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen;
    }
    return switch (screenId) {
      case "inventory" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen
              || screen instanceof net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
      case "chat" -> screen instanceof net.minecraft.client.gui.screen.ChatScreen;
      case "beacon" -> screen instanceof net.minecraft.client.gui.screen.ingame.BeaconScreen;
      case "sign" -> screen instanceof net.minecraft.client.gui.screen.ingame.SignEditScreen;
      case "chest" ->
          screen instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
      case "crafting" -> screen instanceof net.minecraft.client.gui.screen.ingame.CraftingScreen;
      case "furnace" -> screen instanceof net.minecraft.client.gui.screen.ingame.FurnaceScreen;
      default -> false;
    };
  }

  private net.minecraft.screen.ScreenHandler openHandler(String screenId) {
    net.minecraft.client.gui.screen.Screen screen = mc().currentScreen;
    if (!(screen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> handled)) {
      throw new IllegalStateException("no container screen is open");
    }
    if (screenId != null && !screenId.isEmpty() && !isScreenOpen(screenId)) {
      throw new IllegalStateException(
          "open screen "
              + screen.getClass().getSimpleName()
              + " does not match '"
              + screenId
              + "'");
    }
    return handled.getScreenHandler();
  }

//?}
  @Override
  public int slotCount(String screenId) {
    try {
      return openHandler(screenId).slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

//? if 1.14.4 || 1.15.2 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.container.Container handler = openHandler(screenId);
    if (index < 0 || index >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    net.minecraft.item.ItemStack stack = handler.slots.get(index).getStack();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.nbt.CompoundTag nbt = stack.getTag();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        net.minecraft.util.registry.Registry.ITEM.getId(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.StringTag s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNumberTag n) {
      if (el instanceof net.minecraft.nbt.LongTag l) {
        return l.getLong();
      }
      if (el instanceof net.minecraft.nbt.IntTag i) {
        return i.getInt();
      }
      if (el instanceof net.minecraft.nbt.ByteTag b) {
        return b.getByte();
      }
      if (el instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getShort();
      }
      return n.getDouble();
    }
    if (el instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.16.4 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.screen.ScreenHandler handler = openHandler(screenId);
    if (index < 0 || index >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    net.minecraft.item.ItemStack stack = handler.slots.get(index).getStack();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.nbt.CompoundTag nbt = stack.getTag();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        net.minecraft.util.registry.Registry.ITEM.getId(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.StringTag s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNumberTag n) {
      if (el instanceof net.minecraft.nbt.LongTag l) {
        return l.getLong();
      }
      if (el instanceof net.minecraft.nbt.IntTag i) {
        return i.getInt();
      }
      if (el instanceof net.minecraft.nbt.ByteTag b) {
        return b.getByte();
      }
      if (el instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getShort();
      }
      return n.getDouble();
    }
    if (el instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.16.5 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.screen.ScreenHandler handler = openHandler(screenId);
    if (index < 0 || index >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    net.minecraft.item.ItemStack stack = handler.slots.get(index).getStack();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.nbt.NbtCompound nbt = stack.getTag();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        net.minecraft.util.registry.Registry.ITEM.getId(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.screen.ScreenHandler handler = openHandler(screenId);
    if (index < 0 || index >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    net.minecraft.item.ItemStack stack = handler.slots.get(index).getStack();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.nbt.NbtCompound nbt = stack.getNbt();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        net.minecraft.util.registry.Registry.ITEM.getId(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.screen.ScreenHandler handler = openHandler(screenId);
    if (index < 0 || index >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    net.minecraft.item.ItemStack stack = handler.slots.get(index).getStack();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.nbt.NbtCompound nbt = stack.getNbt();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.screen.ScreenHandler handler = openHandler(screenId);
    if (index < 0 || index >= handler.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (handler.slots.size() - 1) + ")");
    }
    net.minecraft.item.ItemStack stack = handler.slots.get(index).getStack();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.component.type.NbtComponent custom =
        stack.get(net.minecraft.component.DataComponentTypes.CUSTOM_DATA);
    net.minecraft.nbt.NbtCompound nbt = custom == null ? null : custom.copyNbt();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return nbtString(s);
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  private static String nbtString(net.minecraft.nbt.NbtString s) {
    return s.asString();
  }
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  private static String nbtString(net.minecraft.nbt.NbtString s) {
    return s.asString().orElse("");
  }
//?}
  private static GameMode gameMode(String name) {
    return switch (name.toLowerCase()) {
      case "survival" -> GameMode.SURVIVAL;
      case "adventure" -> GameMode.ADVENTURE;
      case "spectator" -> GameMode.SPECTATOR;
      default -> GameMode.CREATIVE;
    };
  }

//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  private static Difficulty difficulty(String name) {
    return switch (name.toLowerCase()) {
      case "peaceful" -> Difficulty.PEACEFUL;
      case "easy" -> Difficulty.EASY;
      case "hard" -> Difficulty.HARD;
      default -> Difficulty.NORMAL;
    };
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().getServer() != null;
  }

//?}
//? if 1.21.4 {
  private static Difficulty difficulty(String name) {
    return switch (name.toLowerCase()) {
      case "peaceful" -> Difficulty.PEACEFUL;
      case "easy" -> Difficulty.EASY;
      case "hard" -> Difficulty.HARD;
      default -> Difficulty.NORMAL;
    };
  }
//?}
}
//?}
