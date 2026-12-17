//? if 1.14.4 {
package net.minecheck.loader.forge;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import java.lang.reflect.Field;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.gl.GameWindowGl;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.glfw.GLFWWindowCloseCallback;

/**
 * The view-only game window for Forge 1.14.4, which has no Mixin.
 *
 * <p>The window itself exists before any Forge mod is constructed, so the visibility hint cannot
 * be changed before creation; the window is hidden in the mod constructor, before the first event
 * pump and the first frame. The logical render size is pinned through the window's own fields,
 * the main render target is replaced with an aspect-fitted presenter, and the GLFW input callbacks
 * are detached so human input never reaches the handlers while scripted input still invokes them
 * directly.
 */
public final class Forge114ViewOnly {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean installed;
  private static boolean disabled;

  private static Field framebufferWidthField;
  private static Field framebufferHeightField;
  private static Field guiScaledWidthField;
  private static Field guiScaledHeightField;
  private static Field guiScaleField;
  private static Field mainRenderTargetField;

  private static GLFWKeyCallback keyCallback;
  private static GLFWCharCallback charCallback;
  private static GLFWMouseButtonCallback mouseButtonCallback;
  private static GLFWCursorPosCallback cursorPosCallback;
  private static GLFWScrollCallback scrollCallback;
  private static GLFWWindowCloseCallback closeCallback;

  private Forge114ViewOnly() {}

  /** Installs the hooks as early as the mod construction allows. */
  public static void install() {
    if (installed || disabled) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    if (mc == null || mc.window == null) {
      return;
    }
    if (!mc.isSameThread()) {
      mc.execute(Forge114ViewOnly::install);
      return;
    }
    try {
      resolveFields();
      installNow(mc);
      installed = true;
    } catch (Throwable t) {
      disabled = true;
      LOG.log(
          Level.WARNING,
          "Minecheck: could not install the 1.14.4 view-only window hooks — the window keeps its"
              + " vanilla behavior",
          t);
    }
  }

  /** Pins the flow after a client tick, before a script capture can read the framebuffer. */
  public static void pinForTick() {
    ensureInstalled();
    if (!installed) {
      return;
    }
    try {
      pinNow(Minecraft.getInstance(), false);
    } catch (Throwable t) {
      disabled = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the 1.14.4 view-only window", t);
    }
  }

  /** Pins the flow at the start of a render tick, before the game draws its frame. */
  public static void pinForRender() {
    ensureInstalled();
    if (!installed) {
      return;
    }
    try {
      pinNow(Minecraft.getInstance(), true);
    } catch (Throwable t) {
      disabled = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the 1.14.4 view-only window", t);
    }
  }

  private static void ensureInstalled() {
    if (!installed && !disabled) {
      install();
    }
  }

  private static void installNow(Minecraft mc) throws IllegalAccessException {
    long handle = mc.window.getWindow();
    if (handle == 0L) {
      throw new IllegalStateException("the client window was not created yet");
    }
    boolean visible = visible();
    keyCallback =
        GLFWKeyCallback.create((window, key, scancode, action, mods) -> {});
    GLFW.glfwSetKeyCallback(handle, keyCallback);
    charCallback =
        GLFWCharCallback.create((window, codepoint) -> {});
    GLFW.glfwSetCharCallback(handle, charCallback);
    mouseButtonCallback =
        GLFWMouseButtonCallback.create((window, button, action, mods) -> {});
    GLFW.glfwSetMouseButtonCallback(handle, mouseButtonCallback);
    cursorPosCallback =
        GLFWCursorPosCallback.create((window, xpos, ypos) -> {});
    GLFW.glfwSetCursorPosCallback(handle, cursorPosCallback);
    scrollCallback =
        GLFWScrollCallback.create((window, xoffset, yoffset) -> {});
    GLFW.glfwSetScrollCallback(handle, scrollCallback);
    closeCallback =
        GLFWWindowCloseCallback.create(
            window -> {
              GLFW.glfwSetWindowShouldClose(window, false);
              if (window != 0L) {
                GLFW.glfwHideWindow(window);
              }
            });
    GLFW.glfwSetWindowCloseCallback(handle, closeCallback);
    if (!visible) {
      GLFW.glfwHideWindow(handle);
    } else {
      keepCursorNormal(handle);
    }

    RenderTarget old = mc.getMainRenderTarget();
    if (old != null && !(old instanceof Forge114RenderTarget)) {
      GameWindowPolicy.Profile profile = profile();
      Forge114RenderTarget replacement =
          new Forge114RenderTarget(profile.width(), profile.height());
      replacement.setFilterMode(old.filterMode);
      replacement.setClearColor(
          old.clearChannels[0],
          old.clearChannels[1],
          old.clearChannels[2],
          old.clearChannels[3]);
      if (old.isStencilEnabled()) {
        replacement.enableStencil();
      }
      mainRenderTargetField.set(mc, replacement);
      try {
        old.destroyBuffers();
      } catch (RuntimeException e) {
        LOG.log(Level.FINE, "Minecheck: could not release the old main render target", e);
      }
    }
    pinNow(mc, false);
  }

  private static void pinNow(Minecraft mc, boolean bind) throws IllegalAccessException {
    if (mc == null || mc.window == null) {
      return;
    }
    GameWindowPolicy.Profile profile = profile();
    Window window = mc.window;
    int scaledWidth = ceilDiv(profile.width(), profile.guiScale());
    int scaledHeight = ceilDiv(profile.height(), profile.guiScale());
    framebufferWidthField.setInt(window, profile.width());
    framebufferHeightField.setInt(window, profile.height());
    guiScaledWidthField.setInt(window, scaledWidth);
    guiScaledHeightField.setInt(window, scaledHeight);
    guiScaleField.setDouble(window, profile.guiScale());
    long handle = window.getWindow();
    if (handle != 0L && visible()) {
      keepCursorNormal(handle);
    }
    RenderTarget target = mc.getMainRenderTarget();
    boolean resized = false;
    if (target != null) {
      resized =
          target.width != profile.width()
              || target.height != profile.height()
              || target.viewWidth != profile.width()
              || target.viewHeight != profile.height();
      if (resized) {
        target.resize(profile.width(), profile.height(), Minecraft.ON_OSX);
      }
    }
    if (mc.screen != null
        && (mc.screen.width != scaledWidth || mc.screen.height != scaledHeight)) {
      mc.screen.resize(mc, scaledWidth, scaledHeight);
    }
    if (resized && mc.gameRenderer != null) {
      mc.gameRenderer.resize(profile.width(), profile.height());
    }
    if (bind && target != null) {
      target.bindWrite(true);
    }
  }

  private static void keepCursorNormal(long handle) {
    GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
    GLFW.glfwSetInputMode(handle, GLFW.GLFW_RAW_MOUSE_MOTION, GLFW.GLFW_FALSE);
  }

  private static boolean visible() {
    return GameWindowPolicy.visible(FMLPaths.CONFIGDIR.get());
  }

  private static GameWindowPolicy.Profile profile() {
    return GameWindowPolicy.profile(FMLPaths.CONFIGDIR.get());
  }

  private static int ceilDiv(int value, int divisor) {
    return Math.max(1, (value + divisor - 1) / divisor);
  }

  private static void resolveFields() throws NoSuchFieldException {
    framebufferWidthField = windowField("field_198131_r", "framebufferWidth");
    framebufferHeightField = windowField("field_198132_s", "framebufferHeight");
    guiScaledWidthField = windowField("field_198133_t", "guiScaledWidth");
    guiScaledHeightField = windowField("field_198134_u", "guiScaledHeight");
    guiScaleField = windowField("field_198135_v", "guiScale");
    mainRenderTargetField = minecraftField("field_147124_at", "mainRenderTarget");
  }

  private static Field windowField(String srg, String mojmap) throws NoSuchFieldException {
    try {
      Field field = ObfuscationReflectionHelper.findField(Window.class, srg);
      field.setAccessible(true);
      return field;
    } catch (RuntimeException ignored) {
      Field field = Window.class.getDeclaredField(mojmap);
      field.setAccessible(true);
      return field;
    }
  }

  private static Field minecraftField(String srg, String mojmap) throws NoSuchFieldException {
    try {
      Field field = ObfuscationReflectionHelper.findField(Minecraft.class, srg);
      field.setAccessible(true);
      return field;
    } catch (RuntimeException ignored) {
      Field field = Minecraft.class.getDeclaredField(mojmap);
      field.setAccessible(true);
      return field;
    }
  }

  /** The main render target with the aspect-fitted present and progress overlay. */
  private static final class Forge114RenderTarget extends RenderTarget {

    Forge114RenderTarget(int width, int height) {
      super(width, height, true, Minecraft.ON_OSX);
    }

    @Override
    public void blitToScreen(int width, int height) {
      blitToScreen(width, height, true);
    }

    @Override
    public void blitToScreen(int width, int height, boolean blend) {
      if (present()) {
        return;
      }
      super.blitToScreen(width, height, blend);
    }

    private boolean present() {
      if (colorTextureId == 0 || this.width <= 0 || this.height <= 0) {
        return false;
      }
      Minecraft mc = Minecraft.getInstance();
      long handle = mc == null || mc.window == null ? 0L : mc.window.getWindow();
      int physicalWidth = this.width;
      int physicalHeight = this.height;
      if (handle != 0L) {
        int[] width = new int[1];
        int[] height = new int[1];
        GLFW.glfwGetFramebufferSize(handle, width, height);
        if (width[0] > 0 && height[0] > 0) {
          physicalWidth = width[0];
          physicalHeight = height[0];
        }
      }
      return GameWindowGl.present(
          colorTextureId,
          this.width,
          this.height,
          physicalWidth,
          physicalHeight,
          Forge114ViewOnly.visible());
    }
  }
}
//?}
