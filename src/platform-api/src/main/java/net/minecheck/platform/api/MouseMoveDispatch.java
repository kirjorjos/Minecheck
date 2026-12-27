package net.minecheck.platform.api;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Moves the client cursor to scaled GUI coordinates through the vanilla mouse handler.
 *
 * <p>Resolved reflectively so one platform-api method serves every mojmap and Yarn version,
 * including the LWJGL 2 lines where the vanilla path is {@code Mouse.setCursorPosition}. On modern
 * versions the handler's own move entrypoint is invoked with raw window coordinates (the same
 * coordinates a real GLFW/SDL cursor callback carries), so the handler's position, hover dispatch
 * and player turning happen exactly as for a real move. The dispatch is marked with {@link
 * InjectedInput} so the mixin guards let it through.
 */
public final class MouseMoveDispatch {
  private static final Logger LOG = Logger.getLogger("minecheck");
  private static volatile boolean legacyLookPending;
  private static volatile boolean minecraftResolved;
  private static volatile Method minecraftGetter;

  private MouseMoveDispatch() {}

  /**
   * Whether a synthetic legacy in-world look delta is waiting for the renderer to consume it.
   *
   * <p>Legacy view-only input suppression clears LWJGL mouse deltas and the mouse helper each
   * tick/render; preserving them until the frame has read them lets the synthetic move turn the
   * player like a native move.
   */
  public static boolean hasPendingLegacyLook() {
    return legacyLookPending;
  }

  /** Clears the pending legacy in-world look after the frame has consumed it. */
  public static void clearPendingLegacyLook() {
    legacyLookPending = false;
  }

  public static boolean dispatch(double guiX, double guiY) {
    Object mc = minecraftInstance();
    if (mc == null) {
      return false;
    }
    try {
      Object mouse = field(mc, "mouseHandler", "mouse", "mouseHelper");
      if (mouse == null) {
        return false;
      }
      Object window = invoke(mc, "getWindow");
      if (window == null) {
        window = field(mc, "window");
      }
      if (window != null) {
        return dispatchModern(mc, mouse, window, guiX, guiY);
      }
      return dispatchLegacy(mc, mouse, guiX, guiY);
    } catch (Throwable t) {
      LOG.log(Level.FINE, "moveMouse: failed to dispatch a mouse move", t);
      return false;
    }
  }

  private static Object minecraftInstance() {
    if (!minecraftResolved) {
      resolveMinecraft();
    }
    Method getter = minecraftGetter;
    if (getter == null) {
      return null;
    }
    try {
      return getter.invoke(null);
    } catch (Throwable t) {
      LOG.log(Level.FINE, "moveMouse: failed to read the client instance", t);
      return null;
    }
  }

  /**
   * Resolves the running client through the context class loader first. On Forge the platform
   * classes live on the system class path while the game itself is loaded by ModLauncher's
   * transforming class loader; looking the game class up through the platform's own loader would
   * see an uninitialized duplicate whose static instance is null.
   */
  private static synchronized void resolveMinecraft() {
    if (minecraftResolved) {
      return;
    }
    minecraftResolved = true;
    ClassLoader context = Thread.currentThread().getContextClassLoader();
    ClassLoader own = MouseMoveDispatch.class.getClassLoader();
    ClassLoader[] loaders = {context, own, ClassLoader.getSystemClassLoader()};
    String[] names = {"net.minecraft.client.Minecraft", "net.minecraft.client.MinecraftClient"};
    for (String name : names) {
      for (ClassLoader loader : loaders) {
        if (loader == null) {
          continue;
        }
        try {
          Class<?> type = Class.forName(name, false, loader);
          for (String getterName : new String[] {"getInstance", "getMinecraft"}) {
            try {
              Method getter = type.getMethod(getterName);
              getter.setAccessible(true);
              minecraftGetter = getter;
              return;
            } catch (NoSuchMethodException ignored) {
              // try the next instance getter
            }
          }
        } catch (Throwable ignored) {
          // try the next loader or mapping name
        }
      }
    }
  }

  private static boolean dispatchModern(
      Object mc, Object mouse, Object window, double guiX, double guiY) throws Exception {
    double rawWidth = number(window, "getScreenWidth", "getWidth");
    double rawHeight = number(window, "getScreenHeight", "getHeight");
    double scaledWidth = number(window, "getGuiScaledWidth", "getScaledWidth");
    double scaledHeight = number(window, "getGuiScaledHeight", "getScaledHeight");
    if (rawWidth <= 0 || rawHeight <= 0 || scaledWidth <= 0 || scaledHeight <= 0) {
      return false;
    }
    double rawX = guiX * rawWidth / scaledWidth;
    double rawY = guiY * rawHeight / scaledHeight;

    Object handleObject = invoke(window, "handle", "getWindow", "getHandle");
    if (!(handleObject instanceof Long)) {
      return false;
    }
    long handle = ((Long) handleObject).longValue();

    Method move = findMove(mouse.getClass());
    if (move == null) {
      return false;
    }
    move.setAccessible(true);
    clearFirstMoveFlags(mouse);

    Class<?>[] params = move.getParameterTypes();
    boolean mojmapMove = "onMove".equals(move.getName());
    Object[] args;
    if (params.length == 5) {
      double previousX = doubleField(mouse, 0.0, "xpos", "x");
      double previousY = doubleField(mouse, 0.0, "ypos", "y");
      args =
          new Object[] {
            Long.valueOf(handle),
            Double.valueOf(rawX),
            Double.valueOf(rawY),
            Double.valueOf(rawX - previousX),
            Double.valueOf(rawY - previousY)
          };
    } else {
      args = new Object[] {Long.valueOf(handle), Double.valueOf(rawX), Double.valueOf(rawY)};
    }

    InjectedInput.begin();
    try {
      if (mojmapMove) {
        BooleanFieldOverride active = forceWindowActive(mc, window);
        try {
          move.invoke(mouse, args);
          Method accumulated = findNoArgMethod(mouse.getClass(), "handleAccumulatedMovement");
          if (accumulated != null) {
            accumulated.setAccessible(true);
            accumulated.invoke(mouse);
          }
        } finally {
          active.restore();
        }
      } else {
        // Yarn's cursor callback accumulates the raw delta only while the window is focused. A
        // hidden/Xvfb run still needs the synthetic move to reach the screen and the player.
        double previousX = doubleField(mouse, rawX, "x");
        double previousY = doubleField(mouse, rawY, "y");
        BooleanFieldOverride focused = forceBooleanField(mc, "windowFocused");
        try {
          move.invoke(mouse, args);
          Method tick = findNoArgMethod(mouse.getClass(), "tick");
          if (tick != null && hasField(mouse.getClass(), "cursorDeltaX")) {
            setDoubleField(mouse, "cursorDeltaX", rawX - previousX);
            setDoubleField(mouse, "cursorDeltaY", rawY - previousY);
            tick.setAccessible(true);
            tick.invoke(mouse);
          }
        } finally {
          focused.restore();
        }
      }
      return true;
    } finally {
      InjectedInput.end();
    }
  }

  private static boolean dispatchLegacy(Object mc, Object mouseHelper, double guiX, double guiY)
      throws Exception {
    int rawWidth = intField(mc, "displayWidth", "width");
    int rawHeight = intField(mc, "displayHeight", "height");
    if (rawWidth <= 0 || rawHeight <= 0) {
      return false;
    }
    Object settings = field(mc, "gameSettings", "options");
    Object scaled = createScaledResolution(mc, settings, rawWidth, rawHeight);
    if (scaled == null) {
      return false;
    }
    double scaledWidth = number(scaled, "getScaledWidth");
    double scaledHeight = number(scaled, "getScaledHeight");
    if (scaledWidth <= 0 || scaledHeight <= 0) {
      return false;
    }

    int displayX = (int) Math.round(guiX * (double) rawWidth / scaledWidth);
    int displayY =
        (int) Math.round((scaledHeight - guiY - 1.0) * (double) rawHeight / scaledHeight);
    displayX = Math.max(0, Math.min(rawWidth - 1, displayX));
    displayY = Math.max(0, Math.min(rawHeight - 1, displayY));

    Class<?> lwjglMouse = Class.forName("org.lwjgl.input.Mouse");
    Method isCreated = method(lwjglMouse, "isCreated");
    if (isCreated != null && !Boolean.TRUE.equals(isCreated.invoke(null))) {
      return false;
    }
    Method setCursor = method(lwjglMouse, "setCursorPosition", int.class, int.class);
    if (setCursor == null) {
      return false;
    }
    Field mouseX = staticField(lwjglMouse, "x");
    Field mouseY = staticField(lwjglMouse, "y");
    int previousX = mouseX == null ? displayX : mouseX.getInt(null);
    int previousY = mouseY == null ? displayY : mouseY.getInt(null);
    int deltaX = displayX - previousX;
    int deltaY = displayY - previousY;

    boolean inWorld = field(mc, "currentScreen", "screen") == null;
    InjectedInput.begin();
    try {
      setCursor.invoke(null, Integer.valueOf(displayX), Integer.valueOf(displayY));
      setStaticInt(lwjglMouse, "absolute_x", displayX);
      setStaticInt(lwjglMouse, "absolute_y", displayY);
      // LWJGL 2's cursor positioning does not populate the frame delta the renderer reads for
      // in-world look; publish the same movement a native move would have produced. With a screen
      // open the game does not consume the delta, so leave it cleared rather than turning later.
      if (inWorld && (deltaX != 0 || deltaY != 0)) {
        setStaticInt(lwjglMouse, "dx", deltaX);
        setStaticInt(lwjglMouse, "dy", deltaY);
        setDeltaField(mouseHelper, "deltaX", "x", deltaX);
        setDeltaField(mouseHelper, "deltaY", "y", deltaY);
        legacyLookPending = true;
      }
    } finally {
      InjectedInput.end();
    }
    return true;
  }

  private static Object createScaledResolution(
      Object mc, Object settings, int rawWidth, int rawHeight) {
    String[] names = {
      "net.minecraft.client.gui.ScaledResolution", "net.minecraft.client.util.Window"
    };
    for (String name : names) {
      Class<?> type;
      try {
        type = Class.forName(name);
      } catch (Throwable ignored) {
        continue;
      }
      for (Constructor<?> ctor : type.getDeclaredConstructors()) {
        Class<?>[] params = ctor.getParameterTypes();
        try {
          Object created = null;
          if (params.length == 1 && params[0].isInstance(mc)) {
            ctor.setAccessible(true);
            created = ctor.newInstance(mc);
          } else if (params.length == 3 && params[1] == int.class && params[2] == int.class) {
            if (settings != null && params[0].isInstance(settings)) {
              ctor.setAccessible(true);
              created =
                  ctor.newInstance(settings, Integer.valueOf(rawWidth), Integer.valueOf(rawHeight));
            } else if (params[0].isInstance(mc)) {
              ctor.setAccessible(true);
              created = ctor.newInstance(mc, Integer.valueOf(rawWidth), Integer.valueOf(rawHeight));
            }
          }
          if (created != null) {
            return created;
          }
        } catch (Throwable ignored) {
          // try the next constructor or class
        }
      }
    }
    return null;
  }

  private static Method findMove(Class<?> type) {
    while (type != null) {
      for (Method method : type.getDeclaredMethods()) {
        String name = method.getName();
        if (!name.equals("onMove") && !name.equals("onCursorPos")) {
          continue;
        }
        Class<?>[] params = method.getParameterTypes();
        if (params.length == 3
            && params[0] == long.class
            && params[1] == double.class
            && params[2] == double.class) {
          return method;
        }
        if (params.length == 5
            && params[0] == long.class
            && params[1] == double.class
            && params[2] == double.class
            && params[3] == double.class
            && params[4] == double.class) {
          return method;
        }
      }
      type = type.getSuperclass();
    }
    return null;
  }

  private static Method findNoArgMethod(Class<?> type, String name) {
    while (type != null) {
      try {
        return type.getDeclaredMethod(name);
      } catch (NoSuchMethodException ignored) {
        type = type.getSuperclass();
      }
    }
    return null;
  }

  private static void clearFirstMoveFlags(Object mouse) throws Exception {
    Class<?> type = mouse.getClass();
    while (type != null) {
      for (Field field : type.getDeclaredFields()) {
        if (field.getType() != boolean.class) {
          continue;
        }
        String name = field.getName();
        if ("ignoreFirstMove".equals(name) || "hasResolutionChanged".equals(name)) {
          field.setAccessible(true);
          field.setBoolean(mouse, false);
        }
      }
      type = type.getSuperclass();
    }
  }

  private static BooleanFieldOverride forceWindowActive(Object mc, Object window) {
    BooleanFieldOverride override = forceBooleanField(mc, "windowActive");
    if (override != null) {
      return override;
    }
    BooleanFieldOverride focused = forceBooleanField(window, "focused");
    return focused == null ? BooleanFieldOverride.NOOP : focused;
  }

  private static BooleanFieldOverride forceBooleanField(Object target, String name) {
    if (target == null) {
      return BooleanFieldOverride.NOOP;
    }
    Field field = findField(target.getClass(), name);
    if (field == null || field.getType() != boolean.class) {
      return BooleanFieldOverride.NOOP;
    }
    try {
      boolean previous = field.getBoolean(target);
      if (previous) {
        return BooleanFieldOverride.NOOP;
      }
      field.setBoolean(target, true);
      return new BooleanFieldOverride(target, field, previous);
    } catch (Throwable ignored) {
      return BooleanFieldOverride.NOOP;
    }
  }

  private static boolean hasField(Class<?> type, String name) {
    return findField(type, name) != null;
  }

  private static double doubleField(Object target, double fallback, String... names) {
    Object value = field(target, names);
    return value instanceof Number ? ((Number) value).doubleValue() : fallback;
  }

  private static void setDoubleField(Object target, String name, double value) {
    Field field = findField(target.getClass(), name);
    if (field == null || field.getType() != double.class) {
      return;
    }
    try {
      field.setDouble(target, value);
    } catch (Throwable ignored) {
      // best effort for the in-world look delta
    }
  }

  private static void setDeltaField(Object helper, String deltaName, String altName, int value) {
    if (helper == null) {
      return;
    }
    Field field = findField(helper.getClass(), deltaName);
    if (field == null) {
      field = findField(helper.getClass(), altName);
    }
    if (field == null || field.getType() != int.class) {
      return;
    }
    try {
      field.setAccessible(true);
      field.setInt(helper, value);
    } catch (Throwable ignored) {
      // best effort for the in-world look delta
    }
  }

  private static void setStaticInt(Class<?> type, String name, int value) {
    Field field = staticField(type, name);
    if (field == null) {
      return;
    }
    try {
      field.setInt(null, value);
    } catch (Throwable ignored) {
      // optional LWJGL state
    }
  }

  private static Field staticField(Class<?> type, String name) {
    try {
      Field field = type.getDeclaredField(name);
      field.setAccessible(true);
      return field;
    } catch (Throwable ignored) {
      return null;
    }
  }

  private static int intField(Object target, String... names) {
    Object value = field(target, names);
    return value instanceof Number ? ((Number) value).intValue() : 0;
  }

  private static double number(Object target, String... names) throws Exception {
    Object value = invoke(target, names);
    return value instanceof Number ? ((Number) value).doubleValue() : 0.0;
  }

  private static Object field(Object target, String... names) {
    if (target == null) {
      return null;
    }
    Field field = null;
    Class<?> type = target.getClass();
    while (type != null && field == null) {
      for (String name : names) {
        try {
          field = type.getDeclaredField(name);
          break;
        } catch (NoSuchFieldException ignored) {
          // try the next name or superclass
        }
      }
      type = type.getSuperclass();
    }
    if (field == null) {
      return null;
    }
    try {
      field.setAccessible(true);
      return field.get(target);
    } catch (Throwable ignored) {
      return null;
    }
  }

  private static Field findField(Class<?> type, String name) {
    while (type != null) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
      } catch (NoSuchFieldException ignored) {
        type = type.getSuperclass();
      } catch (Throwable ignored) {
        return null;
      }
    }
    return null;
  }

  private static Method method(Class<?> type, String name, Class<?>... params) {
    try {
      Method method = type.getDeclaredMethod(name, params);
      method.setAccessible(true);
      return method;
    } catch (Throwable ignored) {
      return null;
    }
  }

  private static Object invoke(Object target, String... names) throws Exception {
    Class<?> type = target.getClass();
    while (type != null) {
      for (String name : names) {
        try {
          Method method = type.getDeclaredMethod(name);
          method.setAccessible(true);
          return method.invoke(target);
        } catch (NoSuchMethodException ignored) {
          // try the next name or superclass
        }
      }
      type = type.getSuperclass();
    }
    return null;
  }

  private static final class BooleanFieldOverride {
    static final BooleanFieldOverride NOOP = new BooleanFieldOverride(null, null, false);

    private final Object target;
    private final Field field;
    private final boolean previous;

    BooleanFieldOverride(Object target, Field field, boolean previous) {
      this.target = target;
      this.field = field;
      this.previous = previous;
    }

    void restore() {
      if (field == null) {
        return;
      }
      try {
        field.setBoolean(target, previous);
      } catch (Throwable ignored) {
        // restore best effort
      }
    }
  }
}
