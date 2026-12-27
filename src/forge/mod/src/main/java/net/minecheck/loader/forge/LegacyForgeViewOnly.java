//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
package net.minecheck.loader.forge;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.gl.GameWindowGl;
import net.minecheck.platform.api.MouseMoveDispatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
import net.minecraft.client.shader.Framebuffer;
//?}
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

/**
 * The view-only game window for the legacy Forge lines (Minecraft 1.4.7–1.12.2, LWJGL 2).
 *
 * <p>These lines have no Mixin. The logical render size is pinned through the client's own fields,
 * the main framebuffer (1.7.10+) is replaced with an aspect-fitted presenter, 1.4.7 gets an
 * offscreen target created here, Forge's tick/render events drive the profile and input clearing,
 * and the LWJGL 2 close request is suppressed through a delegating display implementation.
 * LWJGL 2 cannot hide a mapped window, so when {@code viewWindow} is off the window stays mapped
 * and Minecheck logs that fallback.
 */
public final class LegacyForgeViewOnly {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int GL_FRAMEBUFFER = 0x8D40;
  private static final int GL_FRAMEBUFFER_BINDING = 0x8CA6;
  private static final int GL_RENDERBUFFER = 0x8D41;
  private static final int GL_RENDERBUFFER_BINDING = 0x8CA7;
  private static final int GL_RGBA8 = 0x8058;
  private static final int GL_DEPTH_COMPONENT24 = 0x81A6;
  private static final int GL_COLOR_ATTACHMENT0 = 0x8CE0;
  private static final int GL_DEPTH_ATTACHMENT = 0x8D00;
  private static final int GL_FRAMEBUFFER_COMPLETE = 0x8CD5;
  private static final int GL_CLAMP_TO_EDGE = 0x812F;
  private static final int GL_TEXTURE_BINDING_2D = 0x8069;

  private static boolean installed;
  private static boolean hiddenWarningLogged;
  private static boolean closeInstalled;
  private static boolean closeWarned;
  private static boolean closeIgnoredLogged;
  private static boolean failed;
  private static boolean installWarned;

  private static Path configDir;
  private static GameWindowPolicy.Profile profile;

  private static Field mouseReadBufferField;
  private static Field mouseButtonsField;
  private static Field mouseDxField;
  private static Field mouseDyField;
  private static Field mouseDWheelField;
  private static Field keyboardReadBufferField;
  private static Field keyboardKeyDownBufferField;
  private static Field mouseHelperField;
  private static Class<?> cachedMouseHelperOwner;

  private static OffscreenTarget target;

  private LegacyForgeViewOnly() {}

  public static void ensureInstalled() {
    if (installed || failed) {
      return;
    }
    try {
      if (configDir == null) {
        configDir = resolveConfigDir();
      }
      if (configDir == null) {
        if (!installWarned) {
          installWarned = true;
          LOG.warning("Minecheck: could not locate the config directory for the legacy view-only window");
        }
        return;
      }
      profile = GameWindowPolicy.profile(configDir);
      if (!GameWindowPolicy.visible(configDir) && !hiddenWarningLogged) {
        hiddenWarningLogged = true;
        LOG.warning(
            "Minecheck: view-only game window is off, but LWJGL 2 has no hidden window — the game"
                + " window stays mapped; human input and close requests are still ignored");
      }
      resolveInputFields();
      installCloseSuppression();
      installed = true;
    } catch (Throwable t) {
      failed = true;
      LOG.log(Level.WARNING, "Minecheck: could not install the legacy view-only window hooks", t);
    }
  }

  /** Runs before vanilla's client tick, before its keyboard/mouse event loops. */
  public static void onClientTickStart() {
    ensureInstalled();
    if (!installed) {
      return;
    }
    pinNow();
    suppressInput();
  }

  /** Runs before the game renders a frame (RenderTickEvent START). */
  public static void onRenderStart() {
    ensureInstalled();
    if (!installed) {
      return;
    }
    pinNow();
    suppressInput();
//? if 1.4.7 {
    ensureTarget();
    if (target != null) {
      target.bind();
    }
//?}
  }

  /** Runs after the game has rendered a frame (RenderTickEvent END). */
  public static void onRenderEnd() {
    if (!installed) {
      return;
    }
//? if 1.4.7 {
    if (target != null) {
      target.present();
      target.unbind();
    }
//?}
    MouseMoveDispatch.clearPendingLegacyLook();
    suppressInput();
  }

  /** Reads the 1.4.7 offscreen target into ARGB pixels, or null when it is not ready. */
  public static int[] readArgb() {
    ensureInstalled();
    if (!installed || profile == null) {
      return null;
    }
    ensureTarget();
    if (target == null) {
      return null;
    }
    int width = target.width;
    int height = target.height;
    ByteBuffer buffer = BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
    try {
      target.bind();
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      bindFramebuffer(target.ext, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4;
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

  private static void pinNow() {
    if (profile == null) {
      return;
    }
    try {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc == null) {
        return;
      }
      mc.displayWidth = profile.width();
      mc.displayHeight = profile.height();
      if (mc.gameSettings != null) {
        mc.gameSettings.guiScale = profile.guiScale();
      }
      GuiScreen screen = mc.currentScreen;
      if (screen != null) {
        screen.width = ceilDiv(profile.width(), profile.guiScale());
        screen.height = ceilDiv(profile.height(), profile.guiScale());
      }
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
      ensureFramebuffer(mc);
//?}
    } catch (Throwable t) {
      LOG.log(Level.FINE, "Minecheck: could not pin the legacy view-only profile", t);
    }
  }

//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
  private static void ensureFramebuffer(Minecraft mc) throws Exception {
    Framebuffer old = mc.getFramebuffer();
    if (old == null || profile == null) {
      return;
    }
    if (!(old instanceof LegacyFramebuffer)) {
      LegacyFramebuffer replacement =
          new LegacyFramebuffer(profile.width(), profile.height(), old.useDepth);
      replacement.setFramebufferFilter(old.framebufferFilter);
      if (old.framebufferColor != null && old.framebufferColor.length >= 4) {
        replacement.setFramebufferColor(
            old.framebufferColor[0],
            old.framebufferColor[1],
            old.framebufferColor[2],
            old.framebufferColor[3]);
      }
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
      try {
        if (old.isStencilEnabled()) {
          replacement.enableStencil();
        }
      } catch (Throwable ignored) {
        // Stencil is optional; the presenter works without it.
      }
//?}
      if (!replaceMainFramebuffer(mc, old, replacement)) {
        return;
      }
      try {
        old.deleteFramebuffer();
      } catch (Throwable ignored) {
        // Best effort release of the replaced framebuffer.
      }
      return;
    }
    if (old.framebufferWidth != profile.width()
        || old.framebufferHeight != profile.height()
        || old.framebufferTextureWidth != profile.width()
        || old.framebufferTextureHeight != profile.height()) {
      old.createBindFramebuffer(profile.width(), profile.height());
    }
  }

  private static boolean replaceMainFramebuffer(
      Minecraft mc, Framebuffer old, Framebuffer replacement) {
    try {
      for (Field field : Minecraft.class.getDeclaredFields()) {
        if (!Framebuffer.class.isAssignableFrom(field.getType())) {
          continue;
        }
        field.setAccessible(true);
        if (field.get(mc) == old) {
          field.set(mc, replacement);
          return true;
        }
      }
    } catch (Throwable t) {
      LOG.log(Level.WARNING, "Minecheck: could not replace the legacy main framebuffer", t);
    }
    return false;
  }

  /** The main framebuffer with aspect-fitted presentation into the physical window. */
  private static final class LegacyFramebuffer extends Framebuffer {

    LegacyFramebuffer(int width, int height, boolean useDepth) {
      super(width, height, useDepth);
    }

    @Override
    public void createBindFramebuffer(int width, int height) {
      GameWindowPolicy.Profile current = profile;
      if (current != null) {
        super.createBindFramebuffer(current.width(), current.height());
      } else {
        super.createBindFramebuffer(width, height);
      }
    }

    @Override
    public void framebufferRender(int width, int height) {
      if (present()) {
        return;
      }
      super.framebufferRender(Display.getWidth(), Display.getHeight());
    }

//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    @Override
    public void framebufferRenderExt(int width, int height, boolean blit) {
      if (present()) {
        return;
      }
      super.framebufferRenderExt(Display.getWidth(), Display.getHeight(), blit);
    }
//?}

    private boolean present() {
      if (framebufferTexture == 0
          || framebufferTextureWidth <= 0
          || framebufferTextureHeight <= 0) {
        return false;
      }
      return GameWindowGl.present(
          framebufferTexture,
          framebufferTextureWidth,
          framebufferTextureHeight,
          Math.max(1, Display.getWidth()),
          Math.max(1, Display.getHeight()),
          true);
    }
  }
//?}

  private static void suppressInput() {
    boolean pendingLook = MouseMoveDispatch.hasPendingLegacyLook();
    try {
      Mouse.setGrabbed(false);
    } catch (Throwable ignored) {
      // Mouse may not be created yet.
    }
    try {
      ByteBuffer mouseRead =
          mouseReadBufferField == null ? null : (ByteBuffer) mouseReadBufferField.get(null);
      if (mouseRead != null) {
        mouseRead.position(mouseRead.limit());
      }
      ByteBuffer buttons =
          mouseButtonsField == null ? null : (ByteBuffer) mouseButtonsField.get(null);
      zero(buttons);
      if (!pendingLook && mouseDxField != null) {
        mouseDxField.setInt(null, 0);
      }
      if (!pendingLook && mouseDyField != null) {
        mouseDyField.setInt(null, 0);
      }
      if (mouseDWheelField != null) {
        mouseDWheelField.setInt(null, 0);
      }
    } catch (Throwable t) {
      LOG.log(Level.FINE, "Minecheck: could not clear the legacy mouse state", t);
    }
    try {
      ByteBuffer keyboardRead =
          keyboardReadBufferField == null
              ? null
              : (ByteBuffer) keyboardReadBufferField.get(null);
      if (keyboardRead != null) {
        keyboardRead.position(keyboardRead.limit());
      }
      ByteBuffer keyDown =
          keyboardKeyDownBufferField == null
              ? null
              : (ByteBuffer) keyboardKeyDownBufferField.get(null);
      zero(keyDown);
    } catch (Throwable t) {
      LOG.log(Level.FINE, "Minecheck: could not clear the legacy keyboard state", t);
    }
    if (!pendingLook) {
      clearMouseHelper();
    }
  }

  private static void clearMouseHelper() {
    try {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc == null) {
        return;
      }
      if (mouseHelperField == null || cachedMouseHelperOwner != Minecraft.class) {
        cachedMouseHelperOwner = Minecraft.class;
        mouseHelperField = field(Minecraft.class, "mouseHelper");
        if (mouseHelperField == null) {
          mouseHelperField = field(Minecraft.class, "mouse");
        }
      }
      if (mouseHelperField == null) {
        return;
      }
      Object helper = mouseHelperField.get(mc);
      if (helper == null) {
        return;
      }
      for (Field field : helper.getClass().getDeclaredFields()) {
        if (field.getType() != int.class) {
          continue;
        }
        String name = field.getName();
        if ("x".equals(name) || "y".equals(name) || "deltaX".equals(name) || "deltaY".equals(name)) {
          field.setAccessible(true);
          field.setInt(helper, 0);
        }
      }
    } catch (Throwable t) {
      LOG.log(Level.FINE, "Minecheck: could not clear the legacy mouse helper", t);
    }
  }

  private static void zero(ByteBuffer buffer) {
    if (buffer == null) {
      return;
    }
    for (int i = 0; i < buffer.capacity(); i++) {
      buffer.put(i, (byte) 0);
    }
    buffer.clear();
  }

  private static void ensureTarget() {
    if (target != null || profile == null) {
      return;
    }
    if (profile.width() <= 0 || profile.height() <= 0) {
      return;
    }
    try {
      target = OffscreenTarget.create(profile.width(), profile.height());
    } catch (Throwable t) {
      LOG.log(Level.WARNING, "Minecheck: could not create the legacy offscreen render target", t);
    }
  }

  private static Path resolveConfigDir() {
    for (String className :
        new String[] {"net.minecraftforge.fml.common.Loader", "cpw.mods.fml.common.Loader"}) {
      try {
        Class<?> loaderClass = Class.forName(className);
        Object loader = loaderClass.getMethod("instance").invoke(null);
        Object dir = loaderClass.getMethod("getConfigDir").invoke(loader);
        if (dir instanceof File) {
          return ((File) dir).toPath();
        }
      } catch (Throwable ignored) {
        // Try the other FML package name.
      }
    }
    return null;
  }

  private static void resolveInputFields() {
    mouseReadBufferField = field(Mouse.class, "readBuffer");
    mouseButtonsField = field(Mouse.class, "buttons");
    mouseDxField = field(Mouse.class, "dx");
    mouseDyField = field(Mouse.class, "dy");
    mouseDWheelField = field(Mouse.class, "dwheel");
    keyboardReadBufferField = field(Keyboard.class, "readBuffer");
    keyboardKeyDownBufferField = field(Keyboard.class, "keyDownBuffer");
  }

  private static Field field(Class<?> type, String name) {
    try {
      Field field = type.getDeclaredField(name);
      field.setAccessible(true);
      return field;
    } catch (Throwable t) {
      return null;
    }
  }

  private static int ceilDiv(int value, int divisor) {
    return Math.max(1, (value + divisor - 1) / divisor);
  }

  private static void installCloseSuppression() {
    if (closeInstalled) {
      return;
    }
    try {
      Class<?> display = Class.forName("org.lwjgl.opengl.Display");
      Class<?> iface = Class.forName("org.lwjgl.opengl.DisplayImplementation");
      Field field = display.getDeclaredField("display_impl");
      field.setAccessible(true);
      Object original = field.get(null);
      if (original == null || Proxy.isProxyClass(original.getClass())) {
        closeInstalled = true;
        return;
      }
      Object proxy =
          Proxy.newProxyInstance(
              display.getClassLoader(),
              new Class<?>[] {iface},
              new CloseSuppressingHandler(original));
      replaceStaticFinal(field, proxy);
      closeInstalled = true;
    } catch (Throwable t) {
      if (!closeWarned) {
        closeWarned = true;
        LOG.log(
            Level.WARNING,
            "Minecheck: could not suppress the legacy close request — the close button keeps its"
                + " vanilla behavior",
            t);
      }
    }
  }

  private static void replaceStaticFinal(Field field, Object value) throws Exception {
    Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
    Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
    theUnsafe.setAccessible(true);
    Object unsafe = theUnsafe.get(null);
    Method staticFieldBase = unsafeClass.getMethod("staticFieldBase", Field.class);
    Method staticFieldOffset = unsafeClass.getMethod("staticFieldOffset", Field.class);
    Method putObject =
        unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);
    Object base = staticFieldBase.invoke(unsafe, field);
    long offset = ((Long) staticFieldOffset.invoke(unsafe, field)).longValue();
    putObject.invoke(unsafe, base, offset, value);
  }

  private static final class CloseSuppressingHandler implements InvocationHandler {

    private final Object original;

    CloseSuppressingHandler(Object original) {
      this.original = original;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
      String name = method.getName();
      if ("isCloseRequested".equals(name)) {
        if (!closeIgnoredLogged) {
          closeIgnoredLogged = true;
          LOG.warning(
              "Minecheck: close requested on LWJGL 2 — it cannot hide a mapped window, so the"
                  + " close request is ignored and the run continues");
        }
        return Boolean.FALSE;
      }
      if (method.getDeclaringClass() == Object.class) {
        if ("equals".equals(name)) {
          return proxy == args[0];
        }
        if ("hashCode".equals(name)) {
          return System.identityHashCode(proxy);
        }
        if ("toString".equals(name)) {
          return "Minecheck close-suppressing DisplayImplementation";
        }
      }
      try {
        Method target = original.getClass().getMethod(name, method.getParameterTypes());
        target.setAccessible(true);
        return target.invoke(original, args);
      } catch (NoSuchMethodException e) {
        method.setAccessible(true);
        return method.invoke(original, args);
      } catch (InvocationTargetException e) {
        throw e.getCause();
      }
    }
  }

  private static void bindFramebuffer(boolean ext, int framebuffer) {
    if (ext) {
      EXTFramebufferObject.glBindFramebufferEXT(EXTFramebufferObject.GL_FRAMEBUFFER_EXT, framebuffer);
    } else {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
    }
  }

  /** The 1.4.7 offscreen framebuffer used because that line has no Framebuffer class. */
  private static final class OffscreenTarget {

    final int width;
    final int height;
    final int texture;
    final int fbo;
    final int depth;
    final boolean ext;

    private OffscreenTarget(int width, int height, int texture, int fbo, int depth, boolean ext) {
      this.width = width;
      this.height = height;
      this.texture = texture;
      this.fbo = fbo;
      this.depth = depth;
      this.ext = ext;
    }

    static OffscreenTarget create(int width, int height) {
      org.lwjgl.opengl.ContextCapabilities capabilities = GLContext.getCapabilities();
      boolean ext = false;
      if (!(capabilities.OpenGL30 || capabilities.GL_ARB_framebuffer_object)) {
        if (!capabilities.GL_EXT_framebuffer_object) {
          return null;
        }
        ext = true;
      }
      int previousFbo = GL11.glGetInteger(GL_FRAMEBUFFER_BINDING);
      int previousTexture = GL11.glGetInteger(GL_TEXTURE_BINDING_2D);
      int previousRenderbuffer = GL11.glGetInteger(GL_RENDERBUFFER_BINDING);
      int texture = 0;
      int fbo = 0;
      int depth = 0;
      try {
        texture = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, 0x2802, GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, 0x2803, GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(
            GL11.GL_TEXTURE_2D,
            0,
            GL_RGBA8,
            width,
            height,
            0,
            GL11.GL_RGBA,
            GL11.GL_UNSIGNED_BYTE,
            (ByteBuffer) null);
        if (ext) {
          fbo = EXTFramebufferObject.glGenFramebuffersEXT();
          bindFramebuffer(true, fbo);
          EXTFramebufferObject.glFramebufferTexture2DEXT(
              EXTFramebufferObject.GL_FRAMEBUFFER_EXT,
              EXTFramebufferObject.GL_COLOR_ATTACHMENT0_EXT,
              GL11.GL_TEXTURE_2D,
              texture,
              0);
          depth = EXTFramebufferObject.glGenRenderbuffersEXT();
          EXTFramebufferObject.glBindRenderbufferEXT(
              EXTFramebufferObject.GL_RENDERBUFFER_EXT, depth);
          EXTFramebufferObject.glRenderbufferStorageEXT(
              EXTFramebufferObject.GL_RENDERBUFFER_EXT, GL_DEPTH_COMPONENT24, width, height);
          EXTFramebufferObject.glFramebufferRenderbufferEXT(
              EXTFramebufferObject.GL_FRAMEBUFFER_EXT,
              EXTFramebufferObject.GL_DEPTH_ATTACHMENT_EXT,
              EXTFramebufferObject.GL_RENDERBUFFER_EXT,
              depth);
        } else {
          fbo = GL30.glGenFramebuffers();
          bindFramebuffer(false, fbo);
          GL30.glFramebufferTexture2D(
              GL30.GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, texture, 0);
          depth = GL30.glGenRenderbuffers();
          GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, depth);
          GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, width, height);
          GL30.glFramebufferRenderbuffer(
              GL30.GL_FRAMEBUFFER,
              GL30.GL_DEPTH_ATTACHMENT,
              GL30.GL_RENDERBUFFER,
              depth);
        }
        int status =
            ext
                ? EXTFramebufferObject.glCheckFramebufferStatusEXT(
                    EXTFramebufferObject.GL_FRAMEBUFFER_EXT)
                : GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
        if (status != GL_FRAMEBUFFER_COMPLETE) {
          delete(ext, texture, fbo, depth);
          return null;
        }
        return new OffscreenTarget(width, height, texture, fbo, depth, ext);
      } finally {
        bindFramebuffer(ext, previousFbo);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousTexture);
        if (ext) {
          EXTFramebufferObject.glBindRenderbufferEXT(
              EXTFramebufferObject.GL_RENDERBUFFER_EXT, previousRenderbuffer);
        } else {
          GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, previousRenderbuffer);
        }
      }
    }

    private static void delete(boolean ext, int texture, int fbo, int depth) {
      try {
        if (texture != 0) {
          GL11.glDeleteTextures(texture);
        }
        if (fbo != 0) {
          if (ext) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(fbo);
          } else {
            GL30.glDeleteFramebuffers(fbo);
          }
        }
        if (depth != 0) {
          if (ext) {
            EXTFramebufferObject.glDeleteRenderbuffersEXT(depth);
          } else {
            GL30.glDeleteRenderbuffers(depth);
          }
        }
      } catch (Throwable ignored) {
        // Best effort cleanup on a failed FBO creation.
      }
    }

    void bind() {
      bindFramebuffer(ext, fbo);
      GL11.glViewport(0, 0, width, height);
    }

    void unbind() {
      bindFramebuffer(ext, 0);
    }

    void present() {
      bindFramebuffer(ext, 0);
      GameWindowGl.present(
          texture,
          width,
          height,
          Math.max(1, Display.getWidth()),
          Math.max(1, Display.getHeight()),
          true);
    }
  }
}
//?}
