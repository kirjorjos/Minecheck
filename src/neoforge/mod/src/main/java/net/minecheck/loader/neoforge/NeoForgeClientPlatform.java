package net.minecheck.loader.neoforge;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
import java.lang.reflect.Method;
import net.minecraft.world.level.GameRules;
//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import java.lang.reflect.Method;
import net.minecheck.common.tick.TickClock;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.GameRules;
//?}
//? if 1.21.11 || 26.1.2 || 26.2 {
import java.lang.reflect.Method;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
//?}
//? if 26.3 {
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
//?}
public class NeoForgeClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  /** The camera this client exposes to scripts and to the client tick hook. */
  /** Key bindings reach the options list through 1.19.2 NeoForge's registration event. */
  /**
   * True while the run's view window is on screen — the human's visible surface when the game's own
   * window is hidden. The camera accepts human input while this or the game's own window has focus.
   */
//? if 1.20.1 {
  private final NeoForgeCameraPlatform cameraPlatform = new NeoForgeCameraPlatform(this);

  @Override
  public net.minecheck.platform.api.CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings(net.minecraftforge.client.event.RegisterKeyMappingsEvent event) {
    cameraPlatform.registerBindings(event);
  }

//?}
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  private final NeoForgeCameraPlatform cameraPlatform = new NeoForgeCameraPlatform(this);

  @Override
  public net.minecheck.platform.api.CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
    cameraPlatform.registerBindings(event);
  }

//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private final NeoForgeCameraPlatform cameraPlatform = new NeoForgeCameraPlatform(this);

  private volatile CreateWorldOptions pendingWorldOptions;

  @Override
  public net.minecheck.platform.api.CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
    cameraPlatform.registerBindings(event);
  }

//?}
  boolean viewWindowVisible() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    return window != null && window.visible();
  }

  private Minecraft mc() {
    return Minecraft.getInstance();
  }

  private void onClientThread(Runnable r) {
    Minecraft mc = mc();
    if (mc.isSameThread()) {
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
//? if 1.20.1 || 1.20.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || server.isSameThread()) {
      return action.get();
    }
    java.util.concurrent.CompletableFuture<T> done = new java.util.concurrent.CompletableFuture<>();
    server.execute(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    return done.join();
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
    onClientThread(() -> resourceReload = mc().reloadResourcePacks());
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
              + net.minecheck.platform.api.ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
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
      // 1.21.6 reads a frame through the screenshot callback: the render target no longer exposes a
      // raw framebuffer id, and the callback is handed the pixels already top-row first.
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
   * net.minecheck.platform.api.ClientPlatform#pinClientClock()} for why the drift is invisible live
   * but not in a capture.
   *
   * <p>Called every client tick from {@code NeoForgeEntrypoint}, after the level tick (where {@code
   * ClientLevel.tickTime} advanced the day time) and before that frame is rendered. A mismatch is
   * corrected in place; when the two already agree nothing is written, so a world the script froze
   * is not touched.
   */
      // Remote server: no authoritative value in this process (see pinClientClock's contract).
      // 1.21.2 replaced setDayTime with the packet handler's own entry point.
  /** Set once the pinned timer is installed, or once installation has been given up on. */
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().getMainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      window.offerFrame(
          readViewFrame(target.frameBufferId, target.width, target.height),
          target.width,
          target.height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboardHandler
                .keyPress(
                    mc().getWindow().getWindow(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getDayTime();
    if (level.getDayTime() != serverTime) {
      level.setDayTime(serverTime);
    }
  }

//?}
//? if 1.21.4 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().getMainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      window.offerFrame(
          readViewFrame(target.frameBufferId, target.width, target.height),
          target.width,
          target.height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboardHandler
                .keyPress(
                    mc().getWindow().getWindow(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getDayTime();
    if (level.getDayTime() != serverTime) {
      level.setTimeFromServer(level.getGameTime(), serverTime, false);
    }
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().getMainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(image.makePixelArray(), target.width, target.height);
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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () ->
            mc().keyboardHandler
                .keyPress(
                    mc().getWindow().getWindow(), glfwKey, 0, down ? GLFW_PRESS : GLFW_RELEASE, 0));
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getDayTime();
    if (level.getDayTime() != serverTime) {
      level.setTimeFromServer(level.getGameTime(), serverTime, false);
    }
  }

//?}
//? if 1.21.10 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().getMainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(image.makePixelArray(), target.width, target.height);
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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () -> {
          try {
            Method m = keyPressMethod();
            m.invoke(
                mc().keyboardHandler,
                mc().getWindow().handle(),
                down ? GLFW_PRESS : GLFW_RELEASE,
                new net.minecraft.client.input.KeyEvent(glfwKey, 0, 0));
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("keyboard: failed to dispatch %s", glfwKey), e);
          }
        });
  }

  private static Method keyPressMethod() throws NoSuchMethodException {
    Method m =
        KeyboardHandler.class.getDeclaredMethod(
            "keyPress", long.class, int.class, net.minecraft.client.input.KeyEvent.class);
    m.setAccessible(true);
    return m;
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getDayTime();
    if (level.getDayTime() != serverTime) {
      level.setTimeFromServer(level.getGameTime(), serverTime, false);
    }
  }

//?}
//? if 1.21.11 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().getMainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(image.makePixelArray(), target.width, target.height);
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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () -> {
          try {
            Method m = keyPressMethod();
            m.invoke(
                mc().keyboardHandler,
                mc().getWindow().handle(),
                down ? GLFW_PRESS : GLFW_RELEASE,
                new net.minecraft.client.input.KeyEvent(glfwKey, 0, 0));
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("keyboard: failed to dispatch %s", glfwKey), e);
          }
        });
  }

  private static Method keyPressMethod() throws NoSuchMethodException {
    Method m =
        KeyboardHandler.class.getDeclaredMethod(
            "keyPress", long.class, int.class, net.minecraft.client.input.KeyEvent.class);
    m.setAccessible(true);
    return m;
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverGameTime = overworld.getGameTime();
    long serverDayTime = overworld.getDayTime();
    if (level.getGameTime() != serverGameTime || level.getDayTime() != serverDayTime) {
      level.setTimeFromServer(serverGameTime, serverDayTime, false);
    }
  }

//?}
//? if 26.1.2 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().getMainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(image.makePixelArray(), target.width, target.height);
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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () -> {
          try {
            Method m = keyPressMethod();
            m.invoke(
                mc().keyboardHandler,
                mc().getWindow().handle(),
                down ? GLFW_PRESS : GLFW_RELEASE,
                new net.minecraft.client.input.KeyEvent(glfwKey, 0, 0));
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("keyboard: failed to dispatch %s", glfwKey), e);
          }
        });
  }

  private static Method keyPressMethod() throws NoSuchMethodException {
    Method m =
        KeyboardHandler.class.getDeclaredMethod(
            "keyPress", long.class, int.class, net.minecraft.client.input.KeyEvent.class);
    m.setAccessible(true);
    return m;
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getGameTime();
    if (level.getGameTime() != serverTime) {
      level.setTimeFromServer(serverTime);
    }
  }

//?}
//? if 26.2 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().gameRenderer.mainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(image.makePixelArray(), target.width, target.height);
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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    onClientThread(
        () -> {
          try {
            Method m = keyPressMethod();
            m.invoke(
                mc().keyboardHandler,
                mc().getWindow().handle(),
                down ? GLFW_PRESS : GLFW_RELEASE,
                new net.minecraft.client.input.KeyEvent(glfwKey, 0, 0));
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("keyboard: failed to dispatch %s", glfwKey), e);
          }
        });
  }

  private static Method keyPressMethod() throws NoSuchMethodException {
    Method m =
        KeyboardHandler.class.getDeclaredMethod(
            "keyPress", long.class, int.class, net.minecraft.client.input.KeyEvent.class);
    m.setAccessible(true);
    return m;
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getGameTime();
    if (level.getGameTime() != serverTime) {
      level.setTimeFromServer(serverTime);
    }
  }

//?}
//? if 26.3 {
  @Override
  public void pumpViewWindow() {
    net.minecheck.platform.api.ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc().gameRenderer.mainRenderTarget();
    if (target == null || target.width <= 0 || target.height <= 0) {
      return;
    }
    try {
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
          image -> {
            if (image == null) {
              return;
            }
            try {
              window.offerFrame(image.makePixelArray(), target.width, target.height);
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

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    int scancode = scancodeOf(glfwKey);
    if (scancode < 0) {
      LOG.warning(String.format("keyboard: no scan code for key %s", glfwKey));
      return;
    }
    KeyboardHandler keyboard = mc().keyboardHandler;
    long handle = mc().getWindow().handle();
    onClientThread(
        () ->
            keyboard.keyPress(
                handle,
                down ? SDL_PRESSED : SDL_RELEASED,
                new net.minecraft.client.input.KeyEvent(scancode, keycodeOf(scancode), 0)));
  }

  private static int scancodeOf(int glfwKey) {
    if (glfwKey >= 65 && glfwKey <= 90) { // GLFW_KEY_A..Z, SDL_SCANCODE_A..Z (4...29)
      return org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_A + (glfwKey - 65);
    }
    if (glfwKey >= 48 && glfwKey <= 57) { // GLFW_KEY_0..9, SDL_SCANCODE_0/1..9 (39, 30...38)
      return glfwKey == 48
          ? org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_0
          : org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_1 + (glfwKey - 49);
    }
    if (glfwKey >= 290 && glfwKey <= 301) { // GLFW_KEY_F1..F12, SDL_SCANCODE_F1..F12
      return org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_F1 + (glfwKey - 290);
    }
    return switch (glfwKey) {
      case 32 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_SPACE;
      case 256 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_ESCAPE;
      case 257 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_RETURN;
      case 258 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_TAB;
      case 259 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_BACKSPACE;
      case 261 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_DELETE;
      case 262 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_RIGHT;
      case 263 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LEFT;
      case 264 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_DOWN;
      case 265 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_UP;
      case 340 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LSHIFT;
      case 341 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LCTRL;
      case 342 -> org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_LALT;
      default -> -1;
    };
  }

  private static int keycodeOf(int scancode) {
    return org.lwjgl.sdl.SDLKeyboard.SDL_GetKeyFromScancode(scancode, (short) 0, false);
  }

  @Override
  public void pinClientClock() {
    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
    net.minecraft.client.multiplayer.ClientLevel level = minecraft.level;
    if (level == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = minecraft.getSingleplayerServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.level.ServerLevel overworld = server.overworld();
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getGameTime();
    if (level.getGameTime() != serverTime) {
      level.setTimeFromServer(serverTime);
    }
  }

//?}
  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  /**
   * Draws every frame at render delta 1 — see {@link ClientPlatform#pinRenderTickDelta()} for why a
   * capture needs it. The timer object is swapped rather than a value written into it, because the
   * delta is recomputed at the start of every frame; the subclass still returns vanilla's tick
   * count, so ticks are scheduled exactly as before.
   */
  /**
   * A frame timer that hands the renderer a partial tick of 1 without touching the tick count.
   *
   * <p>1.21's timer accumulates tick time privately, so the pinned subclass leaves {@code
   * advanceTime} alone and overrides only the partial-tick accessor the renderer reads. Ticks are
   * still scheduled exactly as vanilla does, and the accumulator cannot be corrupted by the
   * override.
   */
    /**
     * The fraction of a tick this frame took, which the lighting transition reads to ease the
     * lightmap toward its target. Left at vanilla's value it eases by a different amount on every
     * frame, and two runs of the same held scene landed on slightly different lightmap colours: a
     * level of red and green across every lit pixel, which no baseline update can settle.
     */
    /** The same frame duration on the real-time clock, which the renderer also reads. */
//? if 1.20.1 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    Minecraft mc = mc();
    java.lang.reflect.Field timerField = null;
    for (java.lang.reflect.Field field : Minecraft.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("Timer")) {
        timerField = field;
        break;
      }
    }
    if (timerField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render timer on this client — captures keep the vanilla partial tick and"
              + " may differ by a level between runs");
      return;
    }
    try {
      timerField.setAccessible(true);
      Object current = timerField.get(mc);
      if (current instanceof PinnedTimer) {
        renderTickDeltaPinned = true;
        return;
      }
      float msPerTick = 0.0f;
      long lastMs = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("partialTick")) {
          msPerTick = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastMs = field.getLong(current);
        }
      }
      timerField.set(mc, new PinnedTimer(msPerTick, lastMs));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedTimer extends net.minecraft.client.Timer {

    private float accumulatedPartialTick = Float.NaN;

    PinnedTimer(float msPerTick, long lastMs) {
      super(msPerTick, lastMs);
    }

    @Override
    public int advanceTime(long timeMs) {
      if (!Float.isNaN(accumulatedPartialTick)) {
        this.partialTick = accumulatedPartialTick;
      }
      int ticks = super.advanceTime(timeMs);
      accumulatedPartialTick = this.partialTick;
      this.partialTick = 1.0f;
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
    Minecraft mc = mc();
    java.lang.reflect.Field timerField = null;
    for (java.lang.reflect.Field field : Minecraft.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("Timer")) {
        timerField = field;
        break;
      }
    }
    if (timerField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render timer on this client — captures keep the vanilla partial tick and"
              + " may differ by a level between runs");
      return;
    }
    try {
      timerField.setAccessible(true);
      Object current = timerField.get(mc);
      if (current instanceof PinnedTimer) {
        renderTickDeltaPinned = true;
        return;
      }
      float msPerTick = 0.0f;
      long lastMs = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("partialTick")) {
          msPerTick = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastMs = field.getLong(current);
        }
      }
      timerField.set(mc, new PinnedTimer(msPerTick, lastMs));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedTimer extends net.minecraft.client.Timer {

    private float accumulatedPartialTick = Float.NaN;

    PinnedTimer(float msPerTick, long lastMs) {
      super(msPerTick, lastMs, delta -> delta);
    }

    @Override
    public int advanceTime(long timeMs) {
      if (!Float.isNaN(accumulatedPartialTick)) {
        this.partialTick = accumulatedPartialTick;
      }
      int ticks = super.advanceTime(timeMs);
      accumulatedPartialTick = this.partialTick;
      this.partialTick = 1.0f;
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
    Minecraft mc = mc();
    java.lang.reflect.Field timerField = null;
    for (java.lang.reflect.Field field : Minecraft.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("Timer")) {
        timerField = field;
        break;
      }
    }
    if (timerField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render timer on this client — captures keep the vanilla partial tick and"
              + " may differ by a level between runs");
      return;
    }
    try {
      timerField.setAccessible(true);
      Object current = timerField.get(mc);
      if (current instanceof PinnedTimer) {
        renderTickDeltaPinned = true;
        return;
      }
      float msPerTick = 0.0f;
      long lastMs = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("partialTick")) {
          msPerTick = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastMs = field.getLong(current);
        }
      }
      timerField.set(mc, new PinnedTimer(msPerTick, lastMs));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedTimer extends net.minecraft.client.DeltaTracker.Timer {

    PinnedTimer(float msPerTick, long lastMs) {
      super(msPerTick, lastMs, delta -> delta);
    }

    @Override
    public float getGameTimeDeltaPartialTick(boolean ignoreFreeze) {
      return 1.0f;
    }
  }

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored) {
      return;
    }
    if (renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    Minecraft mc = mc();
    java.lang.reflect.Field timerField = null;
    for (java.lang.reflect.Field field : Minecraft.class.getDeclaredFields()) {
      if (field.getType().getSimpleName().equals("Timer")) {
        timerField = field;
        break;
      }
    }
    if (timerField == null) {
      renderTickDeltaUnavailable = true;
      LOG.warning(
          "Minecheck: no render timer on this client — captures keep the vanilla partial tick and"
              + " may differ by a level between runs");
      return;
    }
    try {
      timerField.setAccessible(true);
      Object current = timerField.get(mc);
      if (current instanceof PinnedTimer) {
        renderTickDeltaPinned = true;
        return;
      }
      float msPerTick = 0.0f;
      long lastMs = 0L;
      for (java.lang.reflect.Field field : current.getClass().getDeclaredFields()) {
        field.setAccessible(true);
        if (field.getType() == float.class && !field.getName().equals("partialTick")) {
          msPerTick = field.getFloat(current);
        } else if (field.getType() == long.class) {
          lastMs = field.getLong(current);
        }
      }
      timerField.set(mc, new PinnedTimer(msPerTick, lastMs));
      renderTickDeltaPinned = true;
      LOG.info("Minecheck: pinned the render tick delta to 1");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  private static final class PinnedTimer extends net.minecraft.client.DeltaTracker.Timer {

    PinnedTimer(float msPerTick, long lastMs) {
      super(msPerTick, lastMs, delta -> delta);
    }

    @Override
    public float getGameTimeDeltaPartialTick(boolean ignoreFreeze) {
      return 1.0f;
    }

    @Override
    public float getGameTimeDeltaTicks() {
      return 1.0f;
    }

    @Override
    public float getRealtimeDeltaTicks() {
      return 1.0f;
    }
  }

//?}
  @Override
  public void requestScreenshot(net.minecheck.platform.api.ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      // Nothing in the render path was touched, so there is no picture to compare against a
      // baseline. Say so instead of capturing whatever the client happens to be drawing.
      request.fail(
          net.minecheck.platform.api.ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(net.minecheck.platform.api.ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(
          net.minecheck.platform.api.ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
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
      request.fail(
          net.minecheck.platform.api.ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new java.io.File(mc().gameDirectory, "screenshots")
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
  /**
   * Records that the client finished drawing a frame. Called by the entrypoint's render tick hook,
   * which fires once per frame.
   */
  /**
   * The frame at which the pending capture cleared the chat, in {@link #DRAWN_FRAMES} terms. One
   * capture is pending at a time — the script action blocks until its capture is done — so a field
   * is enough.
   */
//? if 1.20.1 {
  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private static volatile int drawnFrameWidth;

  private static volatile int drawnFrameHeight;

  public static void notifyFrameDrawn() {
    com.mojang.blaze3d.pipeline.RenderTarget target =
        net.minecraft.client.Minecraft.getInstance().getMainRenderTarget();
    if (target != null) {
      drawnFrameWidth = target.width;
      drawnFrameHeight = target.height;
    }
    DRAWN_FRAMES.incrementAndGet();
  }

//?}
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  public static void notifyFrameDrawn() {
    DRAWN_FRAMES.incrementAndGet();
  }

//?}
  private long chatClearedAtFrame;

  /**
   * One attempt at a capture, on the client (render) thread: empties the chat, waits for a frame
   * drawn without it, then reads the main render target into a {@link
   * com.mojang.blaze3d.platform.NativeImage} and hands the pixels to the writer thread; the script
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
      // 1.21.6 hands the pixels back through a callback instead of returning the image.
  /** Records the capture's verdict once its pixels are in hand. */
  /** Crops, downscales and digests the capture in memory — off the render thread. */
  /** Encodes a frame captured in memory and writes it — off the render thread. */
  /**
   * The effective GUI scale: framebuffer pixels per GUI pixel, taken from the window the client
   * laid its HUD out with (so {@code unit = "gui"} regions line up with what a script sees).
   */
//? if 1.20.1 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    Minecraft mc = mc();
    boolean clearChat = !request.chatVisible() && mc.level != null;
    if (clearChat && !request.prepared()) {
      mc.gui.getChat().clearMessages(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc.getMainRenderTarget();
    if (target == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    com.mojang.blaze3d.platform.Window window = mc.getWindow();
    if (window.getWidth() != request.frameWidth() || window.getHeight() != request.frameHeight()) {
      window.setWindowed(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getWidth()
              + "x"
              + window.getHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }
    if (drawnFrameWidth != request.frameWidth() || drawnFrameHeight != request.frameHeight()) {
      request.retry("waiting for a frame drawn at the profile's window size");
      return;
    }

    int frameWidth = window.getWidth();
    int frameHeight = window.getHeight();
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

    com.mojang.blaze3d.platform.NativeImage image;
    try {
      image = net.minecraft.client.Screenshot.takeScreenshot(target);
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
    java.nio.file.Path targetPath =
        new java.io.File(mc.gameDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, targetPath);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
                pixels[at++] = source.getPixelRGBA(sx, sy);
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixelRGBA(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
//? if 1.20.4 || 1.21 || 1.21.1 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    Minecraft mc = mc();
    boolean clearChat = !request.chatVisible() && mc.level != null;
    if (clearChat && !request.prepared()) {
      mc.gui.getChat().clearMessages(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc.getMainRenderTarget();
    if (target == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    com.mojang.blaze3d.platform.Window window = mc.getWindow();
    if (window.getWidth() != request.frameWidth() || window.getHeight() != request.frameHeight()) {
      window.setWindowed(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getWidth()
              + "x"
              + window.getHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getWidth();
    int frameHeight = window.getHeight();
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

    com.mojang.blaze3d.platform.NativeImage image;
    try {
      image = net.minecraft.client.Screenshot.takeScreenshot(target);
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
    java.nio.file.Path targetPath =
        new java.io.File(mc.gameDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, targetPath);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
                pixels[at++] = source.getPixelRGBA(sx, sy);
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixelRGBA(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
    Minecraft mc = mc();
    boolean clearChat = !request.chatVisible() && mc.level != null;
    if (clearChat && !request.prepared()) {
      mc.gui.getChat().clearMessages(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc.getMainRenderTarget();
    if (target == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    com.mojang.blaze3d.platform.Window window = mc.getWindow();
    if (window.getWidth() != request.frameWidth() || window.getHeight() != request.frameHeight()) {
      window.setWindowed(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getWidth()
              + "x"
              + window.getHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getWidth();
    int frameHeight = window.getHeight();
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

    com.mojang.blaze3d.platform.NativeImage image;
    try {
      image = net.minecraft.client.Screenshot.takeScreenshot(target);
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
    java.nio.file.Path targetPath =
        new java.io.File(mc.gameDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, targetPath);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
                pixels[at++] = source.getPixel(sx, sy);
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixel(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    Minecraft mc = mc();
    boolean clearChat = !request.chatVisible() && mc.level != null;
    if (clearChat && !request.prepared()) {
      mc.gui.getChat().clearMessages(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc.getMainRenderTarget();
    if (target == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    com.mojang.blaze3d.platform.Window window = mc.getWindow();
    if (window.getWidth() != request.frameWidth() || window.getHeight() != request.frameHeight()) {
      window.setWindowed(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getWidth()
              + "x"
              + window.getHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getWidth();
    int frameHeight = window.getHeight();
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
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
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
      com.mojang.blaze3d.platform.NativeImage image,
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
    java.nio.file.Path targetPath =
        new java.io.File(mc().gameDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, targetPath);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
                pixels[at++] = source.getPixel(sx, sy);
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixel(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
//? if 26.2 || 26.3 {
  private void captureScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request, boolean write) {
    Minecraft mc = mc();
    boolean clearChat = !request.chatVisible() && mc.level != null;
    if (clearChat && !request.prepared()) {
      mc.gui.hud.getChat().clearMessages(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    com.mojang.blaze3d.pipeline.RenderTarget target = mc.gameRenderer.mainRenderTarget();
    if (target == null) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    com.mojang.blaze3d.platform.Window window = mc.getWindow();
    if (window.getWidth() != request.frameWidth() || window.getHeight() != request.frameHeight()) {
      window.setWindowed(request.frameWidth(), request.frameHeight());
      request.retry(
          "the client window is "
              + window.getWidth()
              + "x"
              + window.getHeight()
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int frameWidth = window.getWidth();
    int frameHeight = window.getHeight();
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
      net.minecraft.client.Screenshot.takeScreenshot(
          target,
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
      com.mojang.blaze3d.platform.NativeImage image,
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
    java.nio.file.Path targetPath =
        new java.io.File(mc().gameDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(
        request, image, x, y, cropWidth, cropHeight, frameWidth, frameHeight, guiScale, targetPath);
  }

  private static void readFrame(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
                pixels[at++] = source.getPixel(sx, sy);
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = request.outWidth();
            int outHeight = request.outHeight();
            int[] pixels = request.pixels();
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              for (int dx = 0; dx < outWidth; dx++) {
                out.setPixel(dx, dy, pixels[dy * outWidth + dx]);
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
  private static int guiScale(com.mojang.blaze3d.platform.Window window) {
    int scaledWidth = window.getGuiScaledWidth();
    if (scaledWidth <= 0) {
      return 1;
    }
    int scale = Math.round((float) window.getWidth() / scaledWidth);
    return Math.max(1, scale);
  }

  /** Crops, downscales, PNG-encodes and writes the capture — all off the render thread. */
  /** Lower-case hex SHA-256, the digest a baseline comparison reports. */
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  private static void writeScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                out.setPixelRGBA(dx, dy, source.getPixelRGBA(sx, sy));
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private static void writeScreenshot(
      net.minecheck.platform.api.ScreenshotRequest request,
      com.mojang.blaze3d.platform.NativeImage source,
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
          com.mojang.blaze3d.platform.NativeImage out = null;
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            out = new com.mojang.blaze3d.platform.NativeImage(outWidth, outHeight, false);
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                out.setPixel(dx, dy, source.getPixel(sx, sy));
              }
            }
            java.nio.file.Path directory = target.getParent();
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Path tmp = directory.resolve(target.getFileName() + ".part");
            out.writeToFile(tmp);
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
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(
        () -> mc().setScreen(new net.minecraft.client.gui.screens.ChatScreen(command ? "/" : "")));
  }

//?}
//? if 1.21.10 || 1.21.11 || 26.1.2 {
  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(
        () ->
            mc().setScreen(
                    new net.minecraft.client.gui.screens.ChatScreen(command ? "/" : "", false)));
  }

//?}
//? if 26.2 || 26.3 {
  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(
        () ->
            mc().gui
                .setScreen(
                    new net.minecraft.client.gui.screens.ChatScreen(command ? "/" : "", false)));
  }

//?}
  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().gameDirectory.toPath().resolve("saves"));
  }

  /**
   * Accepts the "this world has experimental settings" question NeoForge puts in the way of a local
   * world load.
   *
   * <p>{@code WorldOpenFlows.loadLevel} is a <em>player</em> flow: it stops on a confirmation
   * whenever the world's settings are not lifecycle stable, which is the case for the worlds saved
   * by this dev client — NeoForge enables every mod's datapack in the saved {@code DataPacks} list
   * ({@code mod:emi}, {@code mod:jei}, …), so those worlds are not the builtin registries alone.
   * The screen is set synchronously by the join itself, so a script that called {@code
   * joinLocalWorld} would otherwise sit on it until its timeout, with no world, no error and no way
   * to answer it: {@code isOnTitleScreen} is false, {@code isWorldReady} is false, and nothing is
   * connecting.
   *
   * <p>The join request <em>is</em> the confirmation, so press {@code Proceed} — the same answer
   * the screen's own yes-button gives, which re-runs the load with the warning marked as confirmed.
   * Matched on the button label rather than the screen class: {@code BackupConfirmScreen} is also a
   * {@code ConfirmScreen} (the "back up this world first" question for old customized worlds) and
   * that one has no {@code Proceed}, so it is left for a human to answer.
   */
            // The flat preset supplies the dimension set; its overworld generator is replaced with
            // one built from the shared declaration in tests/flat-world.json, which the harness
            // also
            // gives the dedicated server as `generator-settings`, so both sides build the same
            // surface. The registries arrive already loaded by the world loader, which is why the
            // dimensions are supplied as a function rather than built up front.
          // The no-arg disconnect() lands on a ProgressScreen ("Saving world"), which is not a
          // title screen, so isOnTitleScreen() would never be true after leaving a world. The
          // screen-taking overload is the one to use, and it is also the blocking one: it stops the
          // integrated server and waits for it to shut down, which releases the world directory's
          // session lock. clearClientLevel only tears down the client half, so rejoining straight
          // away raced the shutdown and died with OverlappingFileLockException.
          // Hand the clock back first: a held clock parks the server inside its own tick, and
          // 1.21.4's shutdown waits for that thread to finish.
          // Stop the integrated server before the client. `Minecraft.stop()` only ends the client
          // loop; `Minecraft.destroy()` then ticks until the integrated server *thread* is dead
          // (`isShutdown()`), so a server nobody asked to stop keeps the process alive. Halting it
          // saves the world on its own thread, and the wait in `disconnect` sees it finish.
            // A halted server can still be parked in the loop's tick wait, whose condition only
            // looks at the tick schedule. Wake it so it sees the stop, saves, and lets its thread
            // die -- the client's own shutdown ticks until that thread is gone.
//? if 1.20.1 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().loadLevel(mc.screen, worldName);
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0, 0);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .registryOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT);
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    }));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, false);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect();
          }
          mc.clearLevel(new TitleScreen());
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
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().checkForBackupAndLoad(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0, 0);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .registryOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT);
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect();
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
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0, 0);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules();
    if (!options.mobSpawning()) {
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .registryOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT);
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          net.minecraft.server.MinecraftServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.4 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0, 0);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules(net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    if (!options.mobSpawning()) {
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .lookupOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect();
          }
          mc.disconnect(new TitleScreen());
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          TickClock.get().resume();
          IntegratedServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0, 0);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules(net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    if (!options.mobSpawning()) {
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .lookupOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect(
                net.minecraft.network.chat.Component.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          TickClock.get().resume();
          IntegratedServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.10 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            new net.minecraft.client.input.MouseButtonEvent(
                widget.getX() + widget.getWidth() / 2.0,
                widget.getY() + widget.getHeight() / 2.0,
                new net.minecraft.client.input.MouseButtonInfo(0, 0)),
            false);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    GameRules rules = new GameRules(net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    if (!options.mobSpawning()) {
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
    }
    if (!options.daylightCycle()) {
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
    }
    if (!options.weatherCycle()) {
      rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
    }
    if (!options.insomnia()) {
      rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .lookupOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect(
                net.minecraft.network.chat.Component.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          TickClock.get().resume();
          IntegratedServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
//? if 1.21.11 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            new net.minecraft.client.input.MouseButtonEvent(
                widget.getX() + widget.getWidth() / 2.0,
                widget.getY() + widget.getHeight() / 2.0,
                new net.minecraft.client.input.MouseButtonInfo(0, 0)),
            false);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    pendingWorldOptions = options;
    GameRules rules = new GameRules(net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    if (!options.mobSpawning()) {
      rules.set(GameRules.SPAWN_MOBS, false, null);
    }
    if (!options.daylightCycle()) {
      rules.set(GameRules.ADVANCE_TIME, false, null);
    }
    if (!options.weatherCycle()) {
      rules.set(GameRules.ADVANCE_WEATHER, false, null);
    }
    if (!options.insomnia()) {
      rules.set(GameRules.SPAWN_PHANTOMS, false, null);
    }
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            false, // hardcore
            difficulty(options.difficulty()),
            options.allowCheats(),
            rules,
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .lookupOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  public void applyPendingWorldRules() {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    MinecraftServer server = mc().getSingleplayerServer();
    ServerLevel overworld = server == null ? null : server.overworld();
    if (overworld == null) {
      return;
    }
    GameRules rules = overworld.getGameRules();
    if (!options.mobSpawning()) {
      rules.set(GameRules.SPAWN_MOBS, false, server);
    }
    if (!options.daylightCycle()) {
      rules.set(GameRules.ADVANCE_TIME, false, server);
    }
    if (!options.weatherCycle()) {
      rules.set(GameRules.ADVANCE_WEATHER, false, server);
    }
    if (!options.insomnia()) {
      rules.set(GameRules.SPAWN_PHANTOMS, false, server);
    }
    pendingWorldOptions = null;
    LOG.info("createWorld: applied the option-derived game rules to the integrated server");
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect(
                net.minecraft.network.chat.Component.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          net.minecraft.client.server.IntegratedServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
//? if 26.1.2 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            new net.minecraft.client.input.MouseButtonEvent(
                widget.getX() + widget.getWidth() / 2.0,
                widget.getY() + widget.getHeight() / 2.0,
                new net.minecraft.client.input.MouseButtonInfo(0, 0)),
            false);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    pendingWorldOptions = options;
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            new LevelSettings.DifficultySettings(difficulty(options.difficulty()), false, false),
            options.allowCheats(),
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .lookupOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.screen));
  }

  public void applyPendingWorldRules() {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    MinecraftServer server = mc().getSingleplayerServer();
    ServerLevel overworld = server == null ? null : server.overworld();
    if (overworld == null) {
      return;
    }
    GameRules rules = overworld.getGameRules();
    if (!options.mobSpawning()) {
      rules.set(GameRules.SPAWN_MOBS, false, server);
    }
    if (!options.daylightCycle()) {
      rules.set(GameRules.ADVANCE_TIME, false, server);
    }
    if (!options.weatherCycle()) {
      rules.set(GameRules.ADVANCE_WEATHER, false, server);
    }
    if (!options.insomnia()) {
      rules.set(GameRules.SPAWN_PHANTOMS, false, server);
    }
    pendingWorldOptions = null;
    LOG.info("createWorld: applied the option-derived game rules to the integrated server");
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.screen, mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect(
                net.minecraft.network.chat.Component.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          net.minecraft.client.server.IntegratedServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
//? if 26.2 || 26.3 {
  @Override
  public void joinLocalWorld(String worldName) {
    Minecraft mc = mc();
    if (!mc.getLevelSource().levelExists(worldName)) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () -> {
          mc.createWorldOpenFlows().openWorld(worldName, () -> {});
          proceedPastExperimentalWarning(mc);
        });
  }

  private static void proceedPastExperimentalWarning(Minecraft mc) {
    if (!(mc.gui.screen() instanceof net.minecraft.client.gui.screens.ConfirmScreen confirm)) {
      return;
    }
    net.minecraft.network.chat.Component proceed =
        net.minecraft.network.chat.CommonComponents.GUI_PROCEED;
    for (net.minecraft.client.gui.components.events.GuiEventListener element : confirm.children()) {
      if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget
          && proceed.equals(widget.getMessage())) {
        LOG.info("joinLocalWorld: confirming the world's experimental settings (Proceed)");
        widget.mouseClicked(
            new net.minecraft.client.input.MouseButtonEvent(
                widget.getX() + widget.getWidth() / 2.0,
                widget.getY() + widget.getHeight() / 2.0,
                new net.minecraft.client.input.MouseButtonInfo(vanillaButton(0), 0)),
            false);
        return;
      }
    }
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    pendingWorldOptions = options;
    LevelSettings levelSettings =
        new LevelSettings(
            options.name(),
            gameMode(options.gamemode()),
            new LevelSettings.DifficultySettings(difficulty(options.difficulty()), false, false),
            options.allowCheats(),
            WorldDataConfiguration.DEFAULT);
    Minecraft mc = mc();
    onClientThread(
        () ->
            mc.createWorldOpenFlows()
                .createFreshLevel(
                    options.name(),
                    levelSettings,
                    new WorldOptions(options.seed(), options.structures(), false),
                    registryAccess -> {
                      WorldPreset preset =
                          registryAccess
                              .lookupOrThrow(Registries.WORLD_PRESET)
                              .getOrThrow(WorldPresets.FLAT)
                              .value();
                      FlatLevelSource flat =
                          new FlatLevelSource(
                              FlatWorldSettings.settings(
                                  registryAccess.lookupOrThrow(Registries.BIOME),
                                  registryAccess.lookupOrThrow(Registries.STRUCTURE_SET),
                                  registryAccess.lookupOrThrow(Registries.PLACED_FEATURE)));
                      return preset
                          .createWorldDimensions()
                          .replaceOverworldGenerator(registryAccess, flat);
                    },
                    mc.gui.screen()));
  }

  public void applyPendingWorldRules() {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    MinecraftServer server = mc().getSingleplayerServer();
    ServerLevel overworld = server == null ? null : server.overworld();
    if (overworld == null) {
      return;
    }
    GameRules rules = overworld.getGameRules();
    if (!options.mobSpawning()) {
      rules.set(GameRules.SPAWN_MOBS, false, server);
    }
    if (!options.daylightCycle()) {
      rules.set(GameRules.ADVANCE_TIME, false, server);
    }
    if (!options.weatherCycle()) {
      rules.set(GameRules.ADVANCE_WEATHER, false, server);
    }
    if (!options.insomnia()) {
      rules.set(GameRules.SPAWN_PHANTOMS, false, server);
    }
    pendingWorldOptions = null;
    LOG.info("createWorld: applied the option-derived game rules to the integrated server");
  }

  @Override
  public void joinServer(String address) {
    ServerAddress serverAddress = ServerAddress.parseString(address);
    ServerData info = new ServerData(address, address, ServerData.Type.OTHER);
    onClientThread(
        () -> {
          try {
            Minecraft mc = mc();
            ConnectScreen.startConnecting(mc.gui.screen(), mc, serverAddress, info, false, null);
            LOG.info(
                String.format(
                    "joinServer: ConnectScreen.startConnecting(%s:%s)",
                    serverAddress.getHost(), serverAddress.getPort()));
          } catch (Throwable t) {
            LOG.log(Level.SEVERE, "joinServer: failed to connect", t);
          }
        });
  }

  @Override
  public void leaveWorld() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          if (mc.level != null) {
            mc.level.disconnect(
                net.minecraft.network.chat.Component.translatable("disconnect.quitting"));
          }
          mc.disconnect(new TitleScreen(), false);
        });
  }

  @Override
  public void quit() {
    onClientThread(
        () -> {
          Minecraft mc = mc();
          net.minecheck.common.tick.TickClock.get().resume();
          net.minecraft.client.server.IntegratedServer server = mc.getSingleplayerServer();
          if (server != null) {
            server.halt(false);
            java.util.concurrent.locks.LockSupport.unpark(server.getRunningThread());
          }
          mc.stop();
        });
  }

//?}
  @Override
  public boolean isInWorld() {
    return mc().player != null;
  }

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 {
  @Override
  public boolean isWorldReady() {
    return mc().player != null && mc().screen == null && mc().getOverlay() == null;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().screen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().screen instanceof ConnectScreen;
  }

//?}
//? if 26.2 || 26.3 {
  @Override
  public boolean isWorldReady() {
    return mc().player != null && mc().gui.screen() == null && mc().gui.overlay() == null;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().gui.screen() instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().gui.screen() instanceof ConnectScreen;
  }

//?}
  @Override
  public boolean isLoggingIn() {
    Minecraft mc = mc();
    return mc.player == null && mc.getConnection() != null;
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
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 {
  @Override
  public boolean isConnectFailed() {
    return mc().screen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return mc().getOverlay() == null;
  }

//?}
//? if 26.2 || 26.3 {
  @Override
  public boolean isConnectFailed() {
    return mc().gui.screen() instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return mc().gui.overlay() == null;
  }

//?}
  @Override
  public float worldLoadProgress() {
    Minecraft mc = mc();
    MinecraftServer server = mc.getSingleplayerServer();
    if (mc.player != null || server == null) {
      return -1f;
    }
    ServerLevel overworld = server.overworld();
    return overworld == null ? -1f : overworld.getChunkSource().getPendingTasksCount();
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    ServerLevel overworld = server.overworld();
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    int pending = overworld.getChunkSource().getPendingTasksCount();
    LOG.info(String.format("worldGenSettled: %s pending chunk task(s)", pending));
    return pending == 0;
  }

  /**
   * Resolves a script key name to an {@link InputConstants.Key}. Accepts either a key mapping id
   * ("key.jump") or a GLFW-style key name ("F3"), lower-cased to the "key.keyboard.*" namespace.
   * Returns {@code null} when unresolvable.
   */
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 {
  private static final int GLFW_PRESS = 1;
  private static final int GLFW_RELEASE = 0;
  /** Maps the API's GLFW mouse numbering (0 left, 1 right, 2 middle) to this version's own. */
  private static int vanillaButton(int button) {
    return button;
  }


//?}
//? if 26.3 {
  private static final int SDL_PRESSED = 1;
  private static final int SDL_RELEASED = 0;
  /** Maps the API's GLFW mouse numbering (0 left, 1 right, 2 middle) to 26.3's SDL codes. */
  private static int vanillaButton(int button) {
    return switch (button) {
      case 0 -> 1;
      case 1 -> 3;
      default -> button;
    };
  }


//?}
  private InputConstants.Key resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyMapping mapping : mc().options.keyMappings) {
        if (mapping.getName().equals(key)) {
          return mapping.getKey();
        }
      }
      return null;
    }
    try {
      return InputConstants.getKey("key.keyboard." + key.toLowerCase(Locale.ROOT));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, String.format("keyDown: unresolvable key name '%s'", key), e);
      return null;
    }
  }

  /** Dispatches a synthetic key event through the vanilla {@link KeyboardHandler} handler. */
  /**
   * Dispatches a synthetic key event through the vanilla handler that owns the resolved key type.
   *
   * <p>A binding can be bound to a mouse button — {@code key.attack} and {@code key.use} are, by
   * default — and {@link KeyboardHandler#keyPress} only ever resolves keyboard codes. Dispatching a
   * mouse-bound binding there indexes an unrelated key, so the binding never toggles and the press
   * is silently lost; route it through the mouse handler instead. (Scan codes go through the
   * keyboard handler as a scan code rather than a key symbol.)
   */
  /**
   * Reflects into the private {@link MouseHandler#onPress} callback (the GLFW mouse-button
   * handler), so synthetic clicks flow through the same screen/binding dispatch as real input.
   */
//? if 1.20.1 || 1.20.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  private void dispatchKey(InputConstants.Key key, int action) {
    if (key.getType() == InputConstants.Type.MOUSE) {
      dispatchMouse(key.getValue(), action);
      return;
    }
    KeyboardHandler keyboard = mc().keyboardHandler;
    long handle = mc().getWindow().getWindow();
    boolean scancode = key.getType() == InputConstants.Type.SCANCODE;
    int code = scancode ? -1 : key.getValue();
    int scan = scancode ? key.getValue() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> keyboard.keyPress(handle, code, scan, action, 0)));
  }

  @Override
  public boolean keyDown(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    MouseHandler mouse = mc().mouseHandler;
    long handle = mc().getWindow().getWindow();
    onClientThread(
        () -> {
          try {
            Method m =
                MouseHandler.class.getDeclaredMethod(
                    "onPress", long.class, int.class, int.class, int.class);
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

  @Override
  public boolean mouseDown(int button) {
    dispatchMouse(button, GLFW_PRESS);
    return true;
  }

  @Override
  public void mouseUp(int button) {
    dispatchMouse(button, GLFW_RELEASE);
  }

  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    Minecraft mc = mc();
    if (mc.player == null) {
      return null;
    }
    net.minecraft.world.entity.player.Player p = mc.player;
    return new net.minecheck.platform.api.PlayerInfo(
        p.getGameProfile().getName(),
        p.getX(),
        p.getY(),
        p.getZ(),
        p.level().dimension().location().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getSingleplayerServer();
    return server == null
        ? null
        : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  private void dispatchKey(InputConstants.Key key, int action) {
    if (key.getType() == InputConstants.Type.MOUSE) {
      dispatchMouse(key.getValue(), action);
      return;
    }
    KeyboardHandler keyboard = mc().keyboardHandler;
    long handle = mc().getWindow().getWindow();
    boolean scancode = key.getType() == InputConstants.Type.SCANCODE;
    int code = scancode ? -1 : key.getValue();
    int scan = scancode ? key.getValue() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> keyboard.keyPress(handle, code, scan, action, 0)));
  }

  @Override
  public boolean keyDown(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    MouseHandler mouse = mc().mouseHandler;
    long handle = mc().getWindow().getWindow();
    onClientThread(
        () -> {
          try {
            Method m =
                MouseHandler.class.getDeclaredMethod(
                    "onPress", long.class, int.class, int.class, int.class);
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

  @Override
  public boolean mouseDown(int button) {
    dispatchMouse(button, GLFW_PRESS);
    return true;
  }

  @Override
  public void mouseUp(int button) {
    dispatchMouse(button, GLFW_RELEASE);
  }

  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    Minecraft mc = mc();
    if (mc.player == null) {
      return null;
    }
    net.minecraft.world.entity.player.Player p = mc.player;
    return new net.minecheck.platform.api.PlayerInfo(
        p.getGameProfile().getName(),
        p.getX(),
        p.getY(),
        p.getZ(),
        p.level().dimension().location().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getSingleplayerServer();
    return server == null
        ? null
        : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || server.isSameThread()) {
      return action.get();
    }
    java.util.concurrent.CompletableFuture<T> done = new java.util.concurrent.CompletableFuture<>();
    server.execute(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    return done.join();
  }

//?}
//? if 1.21.10 {
  private void dispatchKey(InputConstants.Key key, int action) {
    if (key.getType() == InputConstants.Type.MOUSE) {
      dispatchMouse(key.getValue(), action);
      return;
    }
    KeyboardHandler keyboard = mc().keyboardHandler;
    long handle = mc().getWindow().handle();
    boolean scancode = key.getType() == InputConstants.Type.SCANCODE;
    int code = scancode ? -1 : key.getValue();
    int scan = scancode ? key.getValue() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> {
                  try {
                    keyPressMethod()
                        .invoke(
                            keyboard,
                            handle,
                            action,
                            new net.minecraft.client.input.KeyEvent(code, scan, 0));
                  } catch (ReflectiveOperationException e) {
                    LOG.log(
                        Level.SEVERE,
                        String.format("keyboard: failed to dispatch %s", key.getName()),
                        e);
                  }
                }));
  }

  @Override
  public boolean keyDown(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    MouseHandler mouse = mc().mouseHandler;
    long handle = mc().getWindow().handle();
    onClientThread(
        () -> {
          try {
            Method m =
                MouseHandler.class.getDeclaredMethod(
                    "onButton",
                    long.class,
                    net.minecraft.client.input.MouseButtonInfo.class,
                    int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(
                  mouse,
                  handle,
                  new net.minecraft.client.input.MouseButtonInfo(button, 0),
                  action);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

  @Override
  public boolean mouseDown(int button) {
    dispatchMouse(button, GLFW_PRESS);
    return true;
  }

  @Override
  public void mouseUp(int button) {
    dispatchMouse(button, GLFW_RELEASE);
  }

  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    Minecraft mc = mc();
    if (mc.player == null) {
      return null;
    }
    net.minecraft.world.entity.player.Player p = mc.player;
    return new net.minecheck.platform.api.PlayerInfo(
        p.getGameProfile().name(),
        p.getX(),
        p.getY(),
        p.getZ(),
        p.level().dimension().location().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getSingleplayerServer();
    return server == null
        ? null
        : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

//?}
//? if 1.21.11 || 26.1.2 || 26.2 {
  private void dispatchKey(InputConstants.Key key, int action) {
    if (key.getType() == InputConstants.Type.MOUSE) {
      dispatchMouse(key.getValue(), action);
      return;
    }
    KeyboardHandler keyboard = mc().keyboardHandler;
    long handle = mc().getWindow().handle();
    boolean scancode = key.getType() == InputConstants.Type.SCANCODE;
    int code = scancode ? -1 : key.getValue();
    int scan = scancode ? key.getValue() : 0;
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () -> {
                  try {
                    keyPressMethod()
                        .invoke(
                            keyboard,
                            handle,
                            action,
                            new net.minecraft.client.input.KeyEvent(code, scan, 0));
                  } catch (ReflectiveOperationException e) {
                    LOG.log(
                        Level.SEVERE,
                        String.format("keyboard: failed to dispatch %s", key.getName()),
                        e);
                  }
                }));
  }

  @Override
  public boolean keyDown(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, GLFW_PRESS);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, GLFW_RELEASE);
    }
  }

  private void dispatchMouse(int button, int action) {
    MouseHandler mouse = mc().mouseHandler;
    long handle = mc().getWindow().handle();
    onClientThread(
        () -> {
          try {
            Method m =
                MouseHandler.class.getDeclaredMethod(
                    "onButton",
                    long.class,
                    net.minecraft.client.input.MouseButtonInfo.class,
                    int.class);
            m.setAccessible(true);
            net.minecheck.platform.api.InjectedInput.begin();
            try {
              m.invoke(
                  mouse,
                  handle,
                  new net.minecraft.client.input.MouseButtonInfo(button, 0),
                  action);
            } finally {
              net.minecheck.platform.api.InjectedInput.end();
            }
          } catch (ReflectiveOperationException e) {
            LOG.log(Level.SEVERE, String.format("mouse: failed to dispatch button %s", button), e);
          }
        });
  }

  @Override
  public boolean mouseDown(int button) {
    dispatchMouse(button, GLFW_PRESS);
    return true;
  }

  @Override
  public void mouseUp(int button) {
    dispatchMouse(button, GLFW_RELEASE);
  }

  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    Minecraft mc = mc();
    if (mc.player == null) {
      return null;
    }
    net.minecraft.world.entity.player.Player p = mc.player;
    return new net.minecheck.platform.api.PlayerInfo(
        p.getGameProfile().name(),
        p.getX(),
        p.getY(),
        p.getZ(),
        p.level().dimension().identifier().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getSingleplayerServer();
    return server == null
        ? null
        : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

//?}
//? if 26.3 {
  private void dispatchKey(InputConstants.Key key, int action) {
    if (key.getType() == InputConstants.Type.MOUSE) {
      dispatchMouse(key.getValue(), action);
      return;
    }
    KeyboardHandler keyboard = mc().keyboardHandler;
    long handle = mc().getWindow().handle();
    int scancode = key.getValue();
    onClientThread(
        () ->
            net.minecheck.platform.api.InjectedInput.run(
                () ->
                    keyboard.keyPress(
                        handle,
                        action,
                        new net.minecraft.client.input.KeyEvent(
                            scancode, keycodeOf(scancode), 0))));
  }

  @Override
  public boolean keyDown(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved == null) {
      return false;
    }
    dispatchKey(resolved, SDL_PRESSED);
    return true;
  }

  @Override
  public void keyUp(String key) {
    InputConstants.Key resolved = resolveKey(key);
    if (resolved != null) {
      dispatchKey(resolved, SDL_RELEASED);
    }
  }

  private void dispatchMouse(int button, int action) {
    MouseHandler mouse = mc().mouseHandler;
    long handle = mc().getWindow().handle();
    onClientThread(
        () -> {
          net.minecheck.platform.api.InjectedInput.begin();
          try {
            mouse.onButton(
                handle, new net.minecraft.client.input.MouseButtonInfo(button, 0), action);
          } finally {
            net.minecheck.platform.api.InjectedInput.end();
          }
        });
  }

  @Override
  public boolean mouseDown(int button) {
    dispatchMouse(vanillaButton(button), SDL_PRESSED);
    return true;
  }

  @Override
  public void mouseUp(int button) {
    dispatchMouse(vanillaButton(button), SDL_RELEASED);
  }

  @Override
  public net.minecheck.platform.api.PlayerInfo getPlayer() {
    Minecraft mc = mc();
    if (mc.player == null) {
      return null;
    }
    net.minecraft.world.entity.player.Player p = mc.player;
    return new net.minecheck.platform.api.PlayerInfo(
        p.getGameProfile().name(),
        p.getX(),
        p.getY(),
        p.getZ(),
        p.level().dimension().identifier().toString());
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer server = mc().getSingleplayerServer();
    return server == null
        ? null
        : server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

//?}
  @Override
  public String playerNbt() {
    return onServerThread(this::playerNbtNow);
  }

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  private String playerNbtNow() {
    Minecraft mc = mc();
    MinecraftServer server = mc.getSingleplayerServer();
    if (server == null || mc.player == null) {
      return null;
    }
    net.minecraft.server.level.ServerPlayer player =
        server.getPlayerList().getPlayer(mc.player.getUUID());
    if (player == null) {
      return null;
    }
    net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
    player.saveWithoutId(tag);
    stripVolatile(tag);
    return tag.toString();
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private String playerNbtNow() {
    Minecraft mc = mc();
    MinecraftServer server = mc.getSingleplayerServer();
    if (server == null || mc.player == null) {
      return null;
    }
    net.minecraft.server.level.ServerPlayer player =
        server.getPlayerList().getPlayer(mc.player.getUUID());
    if (player == null) {
      return null;
    }
    net.minecraft.world.level.storage.TagValueOutput view =
        net.minecraft.world.level.storage.TagValueOutput.createWithContext(
            net.minecraft.util.ProblemReporter.DISCARDING, server.registryAccess());
    player.saveWithoutId(view);
    net.minecraft.nbt.CompoundTag tag = view.buildResult();
    stripVolatile(tag);
    return tag.toString();
  }

//?}
  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  private boolean restorePlayerNbtNow(String snbt) {
    Minecraft mc = mc();
    MinecraftServer server = mc.getSingleplayerServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.level.ServerPlayer player =
        server.getPlayerList().getPlayer(mc.player.getUUID());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.CompoundTag tag = net.minecraft.nbt.TagParser.parseTag(snbt);
      player.load(tag);
      net.minecraft.nbt.ListTag pos = tag.getList("Pos", net.minecraft.nbt.Tag.TAG_DOUBLE);
      if (pos.size() == 3) {
        player.teleportTo(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || server.overworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.CompoundTag rules = server.overworld().getGameRules().createTag();
    for (String key : rules.getAllKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  private boolean restorePlayerNbtNow(String snbt) {
    Minecraft mc = mc();
    MinecraftServer server = mc.getSingleplayerServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.level.ServerPlayer player =
        server.getPlayerList().getPlayer(mc.player.getUUID());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.CompoundTag tag = net.minecraft.nbt.TagParser.parseCompoundFully(snbt);
      player.load(
          net.minecraft.world.level.storage.TagValueInput.create(
              net.minecraft.util.ProblemReporter.DISCARDING, server.registryAccess(), tag));
      net.minecraft.nbt.ListTag pos = tag.getListOrEmpty("Pos");
      if (pos.size() == 3) {
        player.teleportTo(
            pos.getDoubleOr(0, 0.0), pos.getDoubleOr(1, 0.0), pos.getDoubleOr(2, 0.0));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || server.overworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.nbt.CompoundTag rules = server.overworld().getGameRules().createTag();
    for (String key : rules.keySet()) {
      out.put(key, rules.getStringOr(key, ""));
    }
    return out;
  }

//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private boolean restorePlayerNbtNow(String snbt) {
    Minecraft mc = mc();
    MinecraftServer server = mc.getSingleplayerServer();
    if (server == null || mc.player == null || snbt == null) {
      return false;
    }
    net.minecraft.server.level.ServerPlayer player =
        server.getPlayerList().getPlayer(mc.player.getUUID());
    if (player == null) {
      return false;
    }
    try {
      net.minecraft.nbt.CompoundTag tag = net.minecraft.nbt.TagParser.parseCompoundFully(snbt);
      player.load(
          net.minecraft.world.level.storage.TagValueInput.create(
              net.minecraft.util.ProblemReporter.DISCARDING, server.registryAccess(), tag));
      net.minecraft.nbt.ListTag pos = tag.getListOrEmpty("Pos");
      if (pos.size() == 3) {
        player.teleportTo(
            pos.getDoubleOr(0, 0.0), pos.getDoubleOr(1, 0.0), pos.getDoubleOr(2, 0.0));
      }
      return true;
    } catch (Exception e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || server.overworld() == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    GameRules rules = server.overworld().getGameRules();
    rules.availableRules().forEach(rule -> putRule(out, rules, rule));
    return out;
  }

  private static <T> void putRule(
      java.util.Map<String, String> out, GameRules rules, GameRule<T> rule) {
    out.put(rule.getIdentifier().getPath(), rule.serialize(rules.get(rule)));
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

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
        new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
    template.fillFromWorld(
        level,
        new net.minecraft.core.BlockPos(x, y, z),
        new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.world.level.block.Blocks.AIR);
    net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
        new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
    template.fillFromWorld(
        level,
        new net.minecraft.core.BlockPos(x, y, z),
        new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        java.util.List.of(net.minecraft.world.level.block.Blocks.AIR));
    net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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

//? if 1.20.1 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    try {
      net.minecraft.nbt.CompoundTag tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
          new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
      template.load(
          level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
          tag);
      net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
      return template.placeInWorld(
          level,
          pos,
          pos,
          new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
          level.random,
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

//?}
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    try {
      net.minecraft.nbt.CompoundTag tag =
          net.minecraft.nbt.NbtIo.readCompressed(
              new java.io.ByteArrayInputStream(structure),
              net.minecraft.nbt.NbtAccounter.unlimitedHeap());
      net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
          new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
      template.load(
          level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
          tag);
      net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
      return template.placeInWorld(
          level,
          pos,
          pos,
          new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
          level.random,
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null || structure == null) {
      return false;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    try {
      net.minecraft.nbt.CompoundTag tag =
          net.minecraft.nbt.NbtIo.readCompressed(
              new java.io.ByteArrayInputStream(structure),
              net.minecraft.nbt.NbtAccounter.unlimitedHeap());
      net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
          new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
      template.load(
          level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
          tag);
      net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
      return template.placeInWorld(
          level,
          pos,
          pos,
          new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
          level.getRandom(),
          2);
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

//?}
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

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  private static void stripVolatile(net.minecraft.nbt.CompoundTag tag) {
    for (String key : new java.util.ArrayList<>(tag.getAllKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.Tag value = tag.get(key);
      if (value instanceof net.minecraft.nbt.CompoundTag child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.ListTag list) {
        for (net.minecraft.nbt.Tag element : list) {
          if (element instanceof net.minecraft.nbt.CompoundTag child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  private static void stripVolatile(net.minecraft.nbt.CompoundTag tag) {
    for (String key : new java.util.ArrayList<>(tag.keySet())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.Tag value = tag.get(key);
      if (value instanceof net.minecraft.nbt.CompoundTag child) {
        stripVolatile(child);
      } else if (value instanceof net.minecraft.nbt.ListTag list) {
        for (net.minecraft.nbt.Tag element : list) {
          if (element instanceof net.minecraft.nbt.CompoundTag child) {
            stripVolatile(child);
          }
        }
      }
    }
  }

//?}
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
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
    net.minecraft.world.level.block.state.properties.StructureMode structureMode =
        net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
    level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    level.setBlockAndUpdate(
        pos,
        net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
            .defaultBlockState()
            .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
    net.minecraft.world.level.block.entity.BlockEntity blockEntity = level.getBlockEntity(pos);
    if (!(blockEntity
        instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
      return false;
    }
    structure.setStructureName(name);
    structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
    structure.setStructurePos(new net.minecraft.core.BlockPos(offsetX, 0, 0));
    structure.setIgnoreEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.setChanged();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return false;
    }
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        server.overworld().getBlockEntity(new net.minecraft.core.BlockPos(x, y, z));
    return blockEntity
            instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
        && structure.saveStructure();
  }

//? if 1.20.1 {
  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        level.getBlockEntity(new net.minecraft.core.BlockPos(x, y, z));
    if (!(blockEntity
        instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
      return false;
    }
    return structure.loadStructure(level);
  }

//?}
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return false;
    }
    net.minecraft.server.level.ServerLevel level = server.overworld();
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        level.getBlockEntity(new net.minecraft.core.BlockPos(x, y, z));
    if (!(blockEntity
        instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
      return false;
    }
    if (!structure.loadStructureInfo(level)) {
      return false;
    }
    structure.placeStructure(level);
    return true;
  }

//?}
  @Override
  public void setLook(float pitch, float yaw) {
    Minecraft mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.setXRot(pitch);
            mc.player.setYRot(yaw);
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    Minecraft mc = mc();
    onClientThread(
        () -> {
          if (mc.player != null) {
            mc.player.lookAt(
                net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                new net.minecraft.world.phys.Vec3(x, y, z));
          }
        });
  }

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    Minecraft mc = mc();
    if (mc.player == null
        || !mc.player.getGameProfile().getName().equals(entityName)
        || mc.level == null) {
      return null;
    }
    net.minecraft.world.phys.HitResult hit = mc.player.pick(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.core.BlockPos pos = ((net.minecraft.world.phys.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
//? if 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  @Override
  public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
    Minecraft mc = mc();
    if (mc.player == null
        || !mc.player.getGameProfile().name().equals(entityName)
        || mc.level == null) {
      return null;
    }
    net.minecraft.world.phys.HitResult hit = mc.player.pick(5.0, 1.0F, false);
    if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.core.BlockPos pos = ((net.minecraft.world.phys.BlockHitResult) hit).getBlockPos();
    return new net.minecheck.platform.api.BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

//?}
  @Override
  public net.minecheck.platform.api.BlockPosition getCrosshairBlock() {
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null) {
      return null;
    }
    net.minecraft.world.phys.HitResult hit = mc.hitResult;
    if (hit == null || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
      return null;
    }
    net.minecraft.core.BlockPos pos = ((net.minecraft.world.phys.BlockHitResult) hit).getBlockPos();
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
//? if 1.20.1 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.ResourceLocation typeId =
        type == null ? null : net.minecraft.resources.ResourceLocation.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.ResourceLocation actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.getTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.saveWithoutMetadata());
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Long worldTime() {
    Minecraft client = mc();
    return client.level == null ? null : client.level.getDayTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    if (!integratedCommand("time set " + ticks)) {
      return false;
    }
    Minecraft minecraft = mc();
    if (minecraft.level != null) {
      minecraft.level.setDayTime(ticks);
    }
    return true;
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    if (client.level == null) {
      return null;
    }
    if (client.level.isThundering()) {
      return "thunder";
    }
    return client.level.isRaining() ? "rain" : "clear";
  }

//?}
//? if 1.20.4 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.ResourceLocation typeId =
        type == null ? null : net.minecraft.resources.ResourceLocation.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.ResourceLocation actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.getTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.saveWithoutMetadata());
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Long worldTime() {
    Minecraft client = mc();
    return client.level == null ? null : client.level.getDayTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    if (client.level == null) {
      return null;
    }
    if (client.level.isThundering()) {
      return "thunder";
    }
    return client.level.isRaining() ? "rain" : "clear";
  }

//?}
//? if 1.21 || 1.21.1 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.ResourceLocation typeId =
        type == null ? null : net.minecraft.resources.ResourceLocation.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.ResourceLocation actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.getTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.saveWithoutMetadata(mc.level.registryAccess()));
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Long worldTime() {
    Minecraft client = mc();
    return client.level == null ? null : client.level.getDayTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    if (client.level == null) {
      return null;
    }
    if (client.level.isThundering()) {
      return "thunder";
    }
    return client.level.isRaining() ? "rain" : "clear";
  }

//?}
//? if 1.21.4 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.ResourceLocation typeId =
        type == null ? null : net.minecraft.resources.ResourceLocation.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.ResourceLocation actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.getTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.saveWithoutMetadata(mc.level.registryAccess()));
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getServerBlock(pos, null);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }

  @Override
  public Long worldTime() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    if (server != null && server.overworld() != null) {
      return server.overworld().getDayTime();
    }
    return client.level == null ? null : client.level.getDayTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    net.minecraft.world.level.Level level =
        server != null && server.overworld() != null ? server.overworld() : client.level;
    if (level == null) {
      return null;
    }
    if (level.isThundering()) {
      return "thunder";
    }
    return level.isRaining() ? "rain" : "clear";
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.ResourceLocation typeId =
        type == null ? null : net.minecraft.resources.ResourceLocation.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.ResourceLocation actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.getTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.saveWithoutMetadata(mc.level.registryAccess()));
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Long worldTime() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    if (server != null && server.overworld() != null) {
      return server.overworld().getDayTime();
    }
    return client.level == null ? null : client.level.getDayTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    net.minecraft.world.level.Level level =
        server != null && server.overworld() != null ? server.overworld() : client.level;
    if (level == null) {
      return null;
    }
    if (level.isThundering()) {
      return "thunder";
    }
    return level.isRaining() ? "rain" : "clear";
  }

//?}
//? if 1.21.11 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.Identifier typeId =
        type == null ? null : net.minecraft.resources.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.Identifier actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.getTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.saveWithoutMetadata(mc.level.registryAccess()));
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Long worldTime() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    if (server != null && server.overworld() != null) {
      return server.overworld().getDayTime();
    }
    return client.level == null ? null : client.level.getDayTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    net.minecraft.world.level.Level level =
        server != null && server.overworld() != null ? server.overworld() : client.level;
    if (level == null) {
      return null;
    }
    if (level.isThundering()) {
      return "thunder";
    }
    return level.isRaining() ? "rain" : "clear";
  }

//?}
//? if 26.1.2 || 26.2 || 26.3 {
  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
    Minecraft mc = mc();
    net.minecraft.client.multiplayer.ClientLevel level = mc.level;
    if (level == null) {
      return java.util.List.of();
    }
    net.minecraft.resources.Identifier typeId =
        type == null ? null : net.minecraft.resources.Identifier.tryParse(type);
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (net.minecraft.world.entity.Entity entity : level.entitiesForRendering()) {
      net.minecraft.resources.Identifier actual =
          BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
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
              new java.util.HashSet<>(entity.entityTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.core.BlockPos blockPos =
        new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.level.isLoaded(blockPos)) {
      return null;
    }
    net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(blockPos);
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        mc.level.getBlockEntity(blockPos);
    java.util.Map<String, Object> nbt =
        blockEntity == null
            ? null
            : nbtToMap(blockEntity.saveWithoutMetadata(mc.level.registryAccess()));
    return new net.minecheck.platform.api.BlockInfo(
        BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return null;
    }
    NeoForgeServerPlatform view = new NeoForgeServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Long worldTime() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    if (server != null && server.overworld() != null) {
      return server.overworld().getOverworldClockTime();
    }
    return client.level == null ? null : client.level.getOverworldClockTime();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    MinecraftServer server = client.getSingleplayerServer();
    net.minecraft.world.level.Level level =
        server != null && server.overworld() != null ? server.overworld() : client.level;
    if (level == null) {
      return null;
    }
    if (level.isThundering()) {
      return "thunder";
    }
    return level.isRaining() ? "rain" : "clear";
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
  private boolean integratedCommand(String command) {
    MinecraftServer server = mc().getSingleplayerServer();
    if (server == null) {
      return false;
    }
    server.execute(
        () -> {
          try {
            server
                .getCommands()
                .getDispatcher()
                .execute(command, server.createCommandSourceStack());
          } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            LOG.warning("Minecheck: command failed: " + command + ": " + e.getMessage());
          }
        });
    return true;
  }

  @Override
  public Integer groundHeight(int x, int z) {
    Minecraft mc = mc();
    if (mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    // Asked of the chunk, the same way `isChunkLoaded` answers: "does this column have a height"
    // is a property of the loaded chunk, not of one block in it.
    if (!mc.level.hasChunk(x >> 4, z >> 4)) {
      return null;
    }
    return mc.level.getHeight(
        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    Minecraft mc = mc();
    return mc.level != null && mc.level.hasChunk(chunkX, chunkZ);
  }

  // ------------------------------------------------------------ GUI / inventory

  @Override
  public void useItemOnTarget() {
    Minecraft mc = mc();
    if (mc.player == null || mc.gameMode == null || mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.world.phys.HitResult hit = mc.player.pick(5.0, 1.0F, false);
    if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
      mc.gameMode.useItemOn(
          mc.player,
          net.minecraft.world.InteractionHand.MAIN_HAND,
          (net.minecraft.world.phys.BlockHitResult) hit);
    }
  }

    // Label matches beat class-name matches: the label is the same string on every loader, the
    // class
    // name is not (`Button` here, `ButtonWidget` on yarn).
    // The centre is inside the widget, so its own isMouseOver/clicked check passes.
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    Minecraft mc = mc();
    if (!(mc.screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
      return false;
    }
    mc.gameMode.handleInventoryMouseClick(
        acs.getMenu().containerId, slot, button, clickType(actionType), mc.player);
    return true;
  }

  private static net.minecraft.world.inventory.ClickType clickType(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.world.inventory.ClickType.QUICK_MOVE;
      case "swap" -> net.minecraft.world.inventory.ClickType.SWAP;
      case "clone" -> net.minecraft.world.inventory.ClickType.CLONE;
      case "throw" -> net.minecraft.world.inventory.ClickType.THROW;
      case "quick_craft" -> net.minecraft.world.inventory.ClickType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.world.inventory.ClickType.PICKUP_ALL;
      default -> net.minecraft.world.inventory.ClickType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(x, y, button);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(java.util.Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.components.events.GuiEventListener element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.components.AbstractWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(java.util.Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget
          .getClass()
          .getSimpleName()
          .toLowerCase(java.util.Locale.ROOT)
          .equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.components.AbstractWidget target = matches.get(at);
    target.mouseClicked(
        target.getX() + target.getWidth() / 2.0, target.getY() + target.getHeight() / 2.0, button);
    return true;
  }

//?}
//? if 1.21.10 {
  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    Minecraft mc = mc();
    if (!(mc.screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
      return false;
    }
    mc.gameMode.handleInventoryMouseClick(
        acs.getMenu().containerId, slot, button, clickType(actionType), mc.player);
    return true;
  }

  private static net.minecraft.world.inventory.ClickType clickType(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.world.inventory.ClickType.QUICK_MOVE;
      case "swap" -> net.minecraft.world.inventory.ClickType.SWAP;
      case "clone" -> net.minecraft.world.inventory.ClickType.CLONE;
      case "throw" -> net.minecraft.world.inventory.ClickType.THROW;
      case "quick_craft" -> net.minecraft.world.inventory.ClickType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.world.inventory.ClickType.PICKUP_ALL;
      default -> net.minecraft.world.inventory.ClickType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            x, y, new net.minecraft.client.input.MouseButtonInfo(button, 0)),
        false);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(java.util.Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.components.events.GuiEventListener element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.components.AbstractWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(java.util.Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget
          .getClass()
          .getSimpleName()
          .toLowerCase(java.util.Locale.ROOT)
          .equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.components.AbstractWidget target = matches.get(at);
    target.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            target.getX() + target.getWidth() / 2.0,
            target.getY() + target.getHeight() / 2.0,
            new net.minecraft.client.input.MouseButtonInfo(button, 0)),
        false);
    return true;
  }

//?}
//? if 1.21.11 {
  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    Minecraft mc = mc();
    if (!(mc.screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
      return false;
    }
    mc.gameMode.handleInventoryMouseClick(
        acs.getMenu().containerId, slot, button, clickType(actionType), mc.player);
    return true;
  }

  private static net.minecraft.world.inventory.ClickType clickType(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.world.inventory.ClickType.QUICK_MOVE;
      case "swap" -> net.minecraft.world.inventory.ClickType.SWAP;
      case "clone" -> net.minecraft.world.inventory.ClickType.CLONE;
      case "throw" -> net.minecraft.world.inventory.ClickType.THROW;
      case "quick_craft" -> net.minecraft.world.inventory.ClickType.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.world.inventory.ClickType.PICKUP_ALL;
      default -> net.minecraft.world.inventory.ClickType.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            x, y, new net.minecraft.client.input.MouseButtonInfo(button, 0)),
        false);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(java.util.Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.components.events.GuiEventListener element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.components.AbstractWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(java.util.Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget
          .getClass()
          .getSimpleName()
          .toLowerCase(java.util.Locale.ROOT)
          .equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.components.AbstractWidget target = matches.get(at);
    target.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            target.getX() + target.getWidth() / 2.0,
            target.getY() + target.getHeight() / 2.0,
            new net.minecraft.client.input.MouseButtonInfo(button, 0)),
        false);
    return true;
  }

//?}
//? if 26.1.2 {
  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    Minecraft mc = mc();
    if (!(mc.screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
      return false;
    }
    mc.gameMode.handleContainerInput(
        acs.getMenu().containerId, slot, button, clickType(actionType), mc.player);
    return true;
  }

  private static net.minecraft.world.inventory.ContainerInput clickType(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.world.inventory.ContainerInput.QUICK_MOVE;
      case "swap" -> net.minecraft.world.inventory.ContainerInput.SWAP;
      case "clone" -> net.minecraft.world.inventory.ContainerInput.CLONE;
      case "throw" -> net.minecraft.world.inventory.ContainerInput.THROW;
      case "quick_craft" -> net.minecraft.world.inventory.ContainerInput.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.world.inventory.ContainerInput.PICKUP_ALL;
      default -> net.minecraft.world.inventory.ContainerInput.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            x, y, new net.minecraft.client.input.MouseButtonInfo(button, 0)),
        false);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(java.util.Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.components.events.GuiEventListener element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.components.AbstractWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(java.util.Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget
          .getClass()
          .getSimpleName()
          .toLowerCase(java.util.Locale.ROOT)
          .equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.components.AbstractWidget target = matches.get(at);
    target.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            target.getX() + target.getWidth() / 2.0,
            target.getY() + target.getHeight() / 2.0,
            new net.minecraft.client.input.MouseButtonInfo(button, 0)),
        false);
    return true;
  }

//?}
//? if 26.2 || 26.3 {
  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    Minecraft mc = mc();
    if (!(mc.gui.screen()
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
      return false;
    }
    mc.gameMode.handleContainerInput(
        acs.getMenu().containerId, slot, button, clickType(actionType), mc.player);
    return true;
  }

  private static net.minecraft.world.inventory.ContainerInput clickType(String type) {
    return switch (type.toLowerCase(java.util.Locale.ROOT)) {
      case "quick_move" -> net.minecraft.world.inventory.ContainerInput.QUICK_MOVE;
      case "swap" -> net.minecraft.world.inventory.ContainerInput.SWAP;
      case "clone" -> net.minecraft.world.inventory.ContainerInput.CLONE;
      case "throw" -> net.minecraft.world.inventory.ContainerInput.THROW;
      case "quick_craft" -> net.minecraft.world.inventory.ContainerInput.QUICK_CRAFT;
      case "pickup_all" -> net.minecraft.world.inventory.ContainerInput.PICKUP_ALL;
      default -> net.minecraft.world.inventory.ContainerInput.PICKUP;
    };
  }

  @Override
  public boolean clickGui(int button, double x, double y) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.gui.screen();
    if (screen == null) {
      return false;
    }
    screen.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            x, y, new net.minecraft.client.input.MouseButtonInfo(vanillaButton(button), 0)),
        false);
    return true;
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Minecraft mc = mc();
    net.minecraft.client.gui.screens.Screen screen = mc.gui.screen();
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(java.util.Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byLabel =
        new java.util.ArrayList<>();
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> byClass =
        new java.util.ArrayList<>();
    for (net.minecraft.client.gui.components.events.GuiEventListener element : screen.children()) {
      if (!(element instanceof net.minecraft.client.gui.components.AbstractWidget widget)) {
        continue;
      }
      String label = widget.getMessage().getString().trim().toLowerCase(java.util.Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget
          .getClass()
          .getSimpleName()
          .toLowerCase(java.util.Locale.ROOT)
          .equals(wanted)) {
        byClass.add(widget);
      }
    }
    java.util.List<net.minecraft.client.gui.components.AbstractWidget> matches =
        byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    net.minecraft.client.gui.components.AbstractWidget target = matches.get(at);
    target.mouseClicked(
        new net.minecraft.client.input.MouseButtonEvent(
            target.getX() + target.getWidth() / 2.0,
            target.getY() + target.getHeight() / 2.0,
            new net.minecraft.client.input.MouseButtonInfo(vanillaButton(button), 0)),
        false);
    return true;
  }

//?}
  @Override
  public void runCommand(String command) {
    Minecraft mc = mc();
    if (mc.player == null || mc.getConnection() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    mc.getConnection().sendCommand(command);
  }

    // The chat screen must already be open (openChat) — this only types into it.
      // Screens that own their text editing have no field child — the sign editor is one, so
      // dispatch the characters at the screen instead.
  /** The screen's focused edit box, or its first edit box when none is focused. */
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Override
  public boolean typeText(String text, String target) {
    Minecraft mc = mc();
    String kind = target == null ? "" : target.toLowerCase(java.util.Locale.ROOT);
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.components.EditBox field = findEditBox(screen);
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
    if (kind.equals("command") && !field.getValue().startsWith("/")) {
      field.setValue("/" + field.getValue());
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
  public boolean isIntegratedServer() {
    return mc().getSingleplayerServer() != null;
  }

  @Override
  public boolean typeText(String text, String target) {
    Minecraft mc = mc();
    String kind = target == null ? "" : target.toLowerCase(java.util.Locale.ROOT);
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.components.EditBox field = findEditBox(screen);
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
    if (kind.equals("command") && !field.getValue().startsWith("/")) {
      field.setValue("/" + field.getValue());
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
  public boolean typeText(String text, String target) {
    Minecraft mc = mc();
    String kind = target == null ? "" : target.toLowerCase(java.util.Locale.ROOT);
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.components.EditBox field = findEditBox(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(new net.minecraft.client.input.CharacterEvent(text.charAt(i), 0))) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setFocused(field);
    }
    if (kind.equals("command") && !field.getValue().startsWith("/")) {
      field.setValue("/" + field.getValue());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(new net.minecraft.client.input.CharacterEvent(text.charAt(i), 0))) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 26.1.2 {
  @Override
  public boolean typeText(String text, String target) {
    Minecraft mc = mc();
    String kind = target == null ? "" : target.toLowerCase(java.util.Locale.ROOT);
    net.minecraft.client.gui.screens.Screen screen = mc.screen;
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.components.EditBox field = findEditBox(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(new net.minecraft.client.input.CharacterEvent(text.charAt(i)))) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setFocused(field);
    }
    if (kind.equals("command") && !field.getValue().startsWith("/")) {
      field.setValue("/" + field.getValue());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(new net.minecraft.client.input.CharacterEvent(text.charAt(i)))) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
//? if 26.2 || 26.3 {
  @Override
  public boolean typeText(String text, String target) {
    Minecraft mc = mc();
    String kind = target == null ? "" : target.toLowerCase(java.util.Locale.ROOT);
    net.minecraft.client.gui.screens.Screen screen = mc.gui.screen();
    if (screen == null) {
      return false;
    }
    net.minecraft.client.gui.components.EditBox field = findEditBox(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        if (screen.charTyped(new net.minecraft.client.input.CharacterEvent(text.charAt(i)))) {
          typed = true;
        }
      }
      return typed;
    }
    if (screen.getFocused() != field) {
      screen.setFocused(field);
    }
    if (kind.equals("command") && !field.getValue().startsWith("/")) {
      field.setValue("/" + field.getValue());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      if (screen.charTyped(new net.minecraft.client.input.CharacterEvent(text.charAt(i)))) {
        dispatched = true;
      }
    }
    return dispatched;
  }

//?}
  private static net.minecraft.client.gui.components.EditBox findEditBox(
      net.minecraft.client.gui.screens.Screen screen) {
    if (screen.getFocused() instanceof net.minecraft.client.gui.components.EditBox focused) {
      return focused;
    }
    for (net.minecraft.client.gui.components.events.GuiEventListener element : screen.children()) {
      if (element instanceof net.minecraft.client.gui.components.EditBox box) {
        return box;
      }
    }
    return null;
  }

      // Creative mode opens CreativeModeInventoryScreen, which does NOT extend InventoryScreen
      // (both extend AbstractContainerScreen), so match either or openScreen("inventory") would
      // time out for a creative player.
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 {
  @Override
  public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.world.level.block.entity.BlockEntity be =
        mc.level.getBlockEntity(new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(be instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign)) {
      return false;
    }
    onClientThread(() -> mc.player.openTextEdit(sign, true));
    return true;
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    net.minecraft.client.gui.screens.Screen screen = mc().screen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
    }
    return switch (screenId) {
      case "inventory" ->
          screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen
              || screen
                  instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
      case "chat" -> screen instanceof net.minecraft.client.gui.screens.ChatScreen;
      case "beacon" -> screen instanceof net.minecraft.client.gui.screens.inventory.BeaconScreen;
      case "sign" -> screen instanceof net.minecraft.client.gui.screens.inventory.SignEditScreen;
      case "chest" -> screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen;
      case "crafting" ->
          screen instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen;
      case "furnace" -> screen instanceof net.minecraft.client.gui.screens.inventory.FurnaceScreen;
      default -> false;
    };
  }

  private net.minecraft.world.inventory.AbstractContainerMenu openMenu(String screenId) {
    net.minecraft.client.gui.screens.Screen screen = mc().screen;
    if (!(screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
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
    return acs.getMenu();
  }

//?}
//? if 26.2 {
  @Override
  public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.world.level.block.entity.BlockEntity be =
        mc.level.getBlockEntity(new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(be instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign)) {
      return false;
    }
    onClientThread(() -> mc.player.openTextEdit(sign, true));
    return true;
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    net.minecraft.client.gui.screens.Screen screen = mc().gui.screen();
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
    }
    return switch (screenId) {
      case "inventory" ->
          screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen
              || screen
                  instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
      case "chat" -> screen instanceof net.minecraft.client.gui.screens.ChatScreen;
      case "beacon" -> screen instanceof net.minecraft.client.gui.screens.inventory.BeaconScreen;
      case "sign" -> screen instanceof net.minecraft.client.gui.screens.inventory.SignEditScreen;
      case "chest" -> screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen;
      case "crafting" ->
          screen instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen;
      case "furnace" -> screen instanceof net.minecraft.client.gui.screens.inventory.FurnaceScreen;
      default -> false;
    };
  }

  private net.minecraft.world.inventory.AbstractContainerMenu openMenu(String screenId) {
    net.minecraft.client.gui.screens.Screen screen = mc().gui.screen();
    if (!(screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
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
    return acs.getMenu();
  }

//?}
//? if 26.3 {
  @Override
  public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null) {
      throw new IllegalStateException("not in a world");
    }
    net.minecraft.world.level.block.entity.BlockEntity be =
        mc.level.getBlockEntity(new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(be instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign)) {
      return false;
    }
    onClientThread(
        () ->
            mc.player.openTextEdit(
                sign, net.minecraft.world.level.block.entity.SignTextSlot.FRONT));
    return true;
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    net.minecraft.client.gui.screens.Screen screen = mc().gui.screen();
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
    }
    return switch (screenId) {
      case "inventory" ->
          screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen
              || screen
                  instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
      case "chat" -> screen instanceof net.minecraft.client.gui.screens.ChatScreen;
      case "beacon" -> screen instanceof net.minecraft.client.gui.screens.inventory.BeaconScreen;
      case "sign" -> screen instanceof net.minecraft.client.gui.screens.inventory.SignEditScreen;
      case "chest" -> screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen;
      case "crafting" ->
          screen instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen;
      case "furnace" -> screen instanceof net.minecraft.client.gui.screens.inventory.FurnaceScreen;
      default -> false;
    };
  }

  private net.minecraft.world.inventory.AbstractContainerMenu openMenu(String screenId) {
    net.minecraft.client.gui.screens.Screen screen = mc().gui.screen();
    if (!(screen
        instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> acs)) {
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
    return acs.getMenu();
  }

//?}
  @Override
  public int slotCount(String screenId) {
    try {
      return openMenu(screenId).slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

//? if 1.20.1 || 1.20.4 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.world.inventory.AbstractContainerMenu menu = openMenu(screenId);
    if (index < 0 || index >= menu.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (menu.slots.size() - 1) + ")");
    }
    net.minecraft.world.item.ItemStack stack = menu.slots.get(index).getItem();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.nbt.CompoundTag nbt = stack.getTag();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getAllKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.getAsString();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.getAsLong();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.getAsInt();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.getAsByte();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getAsShort();
      }
      return n.getAsDouble();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.world.inventory.AbstractContainerMenu menu = openMenu(screenId);
    if (index < 0 || index >= menu.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (menu.slots.size() - 1) + ")");
    }
    net.minecraft.world.item.ItemStack stack = menu.slots.get(index).getItem();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.world.item.component.CustomData custom =
        stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
    net.minecraft.nbt.CompoundTag nbt = custom == null ? null : custom.copyTag();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getAllKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.getAsString();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.getAsLong();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.getAsInt();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.getAsByte();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getAsShort();
      }
      return n.getAsDouble();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  @Override
  public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
    net.minecraft.world.inventory.AbstractContainerMenu menu = openMenu(screenId);
    if (index < 0 || index >= menu.slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (menu.slots.size() - 1) + ")");
    }
    net.minecraft.world.item.ItemStack stack = menu.slots.get(index).getItem();
    if (stack.isEmpty()) {
      return new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    }
    net.minecraft.world.item.component.CustomData custom =
        stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
    net.minecraft.nbt.CompoundTag nbt = custom == null ? null : custom.copyTag();
    return new net.minecheck.platform.api.SlotInfo(
        false,
        BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
        stack.getCount(),
        nbt == null ? null : nbtToMap(nbt));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.keySet()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.value();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.value();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.value();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.value();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.value();
      }
      return n.doubleValue();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

//?}
  private static GameType gameMode(String name) {

    return switch (name.toLowerCase()) {
      case "survival" -> GameType.SURVIVAL;
      case "adventure" -> GameType.ADVENTURE;
      case "spectator" -> GameType.SPECTATOR;
      default -> GameType.CREATIVE;
    };
  }

//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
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
    return mc().getSingleplayerServer() != null;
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
