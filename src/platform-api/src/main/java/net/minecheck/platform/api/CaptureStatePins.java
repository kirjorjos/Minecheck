package net.minecheck.platform.api;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pins render state that vanilla intentionally varies from frame to frame so screenshots are
 * deterministic, and syncs the client's game time with the server.
 *
 * <p>Everything is resolved reflectively once (mojmap and Yarn names are both listed) and any
 * missing field is remembered once and ignored, so a version with renamed fields still captures
 * instead of failing.
 */
public final class CaptureStatePins {
  private static final Logger LOG = Logger.getLogger("minecheck");

  private static volatile boolean resolved;
  private static volatile Class<?> mcClass;
  private static volatile Method getInstance;
  private static volatile Field gameRendererField;
  private static volatile Field guiField;
  private static volatile Field levelField;
  private static volatile boolean missingLogged;

  private CaptureStatePins() {}

  public static Object minecraftInstance() {
    resolve();
    if (getInstance == null) {
      return null;
    }
    try {
      return getInstance.invoke(null);
    } catch (Throwable t) {
      return null;
    }
  }

  private static synchronized void resolve() {
    if (resolved) {
      return;
    }
    resolved = true;
    String[] names = {"net.minecraft.client.Minecraft", "net.minecraft.client.MinecraftClient"};
    for (String name : names) {
      try {
        Class<?> c = Class.forName(name);
        Method m = null;
        for (String getter : new String[] {"getInstance", "getMinecraft"}) {
          try {
            m = c.getMethod(getter);
            break;
          } catch (NoSuchMethodException ignored) {
            // try the next instance getter
          }
        }
        if (m == null) {
          continue;
        }
        m.setAccessible(true);
        mcClass = c;
        getInstance = m;
        gameRendererField = findField(c, "gameRenderer", "gameRenderer");
        guiField = findField(c, "gui", "inGameHud");
        levelField = findField(c, "level", "world");
        return;
      } catch (Throwable ignored) {
        // try the next mapping name
      }
    }
  }

  /** Runs every pin. Call once per client tick before rendering or capturing. */
  public static void pin() {
    Object mc = minecraftInstance();
    if (mc == null) {
      return;
    }
    Object level = readField(mc, levelField);
    if (level == null) {
      // No world: synthetic input must not outlive the session that pressed it.
      SyntheticInputState.clear();
      return;
    }
    try {
      pinLightmapFlicker(mc);
    } catch (Throwable t) {
      logOnce("light flicker pin failed", t);
    }
    try {
      pinCameraEyeHeight(mc);
    } catch (Throwable t) {
      logOnce("camera eye-height pin failed", t);
    }
    try {
      pinVignette(mc);
    } catch (Throwable t) {
      logOnce("vignette pin failed", t);
    }
    try {
      syncGameTime(mc, level);
    } catch (Throwable t) {
      logOnce("game time sync failed", t);
    }
  }

  /** Stops transient HUD elements (action bar, held-item tooltip) from appearing in captures. */
  public static void clearTransientHud() {
    Object mc = minecraftInstance();
    if (mc == null) {
      return;
    }
    Object gui = readField(mc, guiField);
    if (gui == null) {
      return;
    }
    setIntIfPresent(gui, 0, "overlayMessageTime", "overlayRemaining", "overlayMessageRemaining");
    setIntIfPresent(gui, 0, "toolHighlightTimer", "heldItemTooltipFade");
  }

  private static void pinLightmapFlicker(Object mc) throws Exception {
    Object gameRenderer = readField(mc, gameRendererField);
    if (gameRenderer == null) {
      return;
    }
    Object light = null;
    for (String name :
        new String[] {"lightTexture", "getLightTexture", "getLightmapTextureManager"}) {
      light = invokeAny(gameRenderer, name);
      if (light != null) {
        break;
      }
    }
    if (light == null) {
      light = readField(gameRenderer, "lightTexture", "lightmapTextureManager");
    }
    if (light == null) {
      return;
    }
    Class<?> type = light.getClass();
    while (type != null) {
      for (Field f : type.getDeclaredFields()) {
        if (f.getType() != float.class || Modifier.isStatic(f.getModifiers())) {
          continue;
        }
        String name = f.getName();
        String lower = name.toLowerCase();
        if (name.equals("blockLightRedFlicker")
            || name.equals("flickerIntensity")
            || (lower.contains("flicker") && !lower.contains("sky"))) {
          f.setAccessible(true);
          f.setFloat(light, 0.0f);
        }
      }
      type = type.getSuperclass();
    }
  }

  private static void pinCameraEyeHeight(Object mc) throws Exception {
    Object gameRenderer = readField(mc, gameRendererField);
    if (gameRenderer == null) {
      return;
    }
    Object camera = null;
    for (String name : new String[] {"getMainCamera", "getCamera"}) {
      camera = invokeAny(gameRenderer, name);
      if (camera != null) {
        break;
      }
    }
    if (camera == null) {
      camera = readField(gameRenderer, "mainCamera", "camera");
    }
    if (camera == null) {
      return;
    }
    Object entity = null;
    for (String name : new String[] {"getEntity", "getFocusedEntity"}) {
      entity = invokeAny(camera, name);
      if (entity != null) {
        break;
      }
    }
    if (entity == null) {
      entity = readField(camera, "entity", "focusedEntity");
    }
    if (entity == null) {
      return;
    }
    Object height = invokeAny(entity, "getEyeHeight");
    if (!(height instanceof Float)) {
      height = invokeAny(entity, "getStandingEyeHeight");
    }
    if (!(height instanceof Float)) {
      return;
    }
    float eyeHeight = ((Float) height).floatValue();
    setFloatIfPresent(camera, eyeHeight, "eyeHeight", "eyeHeightOld", "cameraY", "lastCameraY");
  }

  private static void pinVignette(Object mc) throws Exception {
    Object gui = readField(mc, guiField);
    if (gui == null) {
      return;
    }
    float darkness = 0.0f;
    try {
      Object gameRenderer = readField(mc, gameRendererField);
      Object camera =
          gameRenderer == null ? null : invokeAny(gameRenderer, "getMainCamera", "getCamera");
      if (camera == null && gameRenderer != null) {
        camera = readField(gameRenderer, "mainCamera", "camera");
      }
      Object entity = camera == null ? null : invokeAny(camera, "getEntity", "getFocusedEntity");
      if (entity == null && camera != null) {
        entity = readField(camera, "entity", "focusedEntity");
      }
      Object level =
          entity == null ? null : invokeAny(entity, "level", "getWorld", "getEntityWorld");
      Object dimension = level == null ? null : invokeAny(level, "dimensionType", "getDimension");
      Object pos = entity == null ? null : invokeAny(entity, "blockPosition", "getBlockPos");
      if (level != null && dimension != null && pos != null) {
        Integer local = null;
        for (String name : new String[] {"getMaxLocalRawBrightness", "getLightLevel"}) {
          Object value = invokeWithArg(level, name, pos);
          if (value instanceof Integer) {
            local = (Integer) value;
            break;
          }
        }
        Object brightness = null;
        if (local != null) {
          brightness = invokeStatic(lightmapClass(), "getBrightness", dimension, local);
        }
        if (brightness == null && local != null) {
          // Lightmap.getBrightness(DimensionType, int): fall back to the raw light level as a
          // normalized brightness so the common case still pins to a stable value.
          brightness = Float.valueOf(local.intValue() / 15.0f);
        }
        if (brightness instanceof Float) {
          float b = ((Float) brightness).floatValue();
          if (b < 0.0f) b = 0.0f;
          if (b > 1.0f) b = 1.0f;
          darkness = 1.0f - b;
        }
      }
    } catch (Throwable ignored) {
      darkness = 0.0f;
    }
    if (darkness < 0.0f) darkness = 0.0f;
    if (darkness > 1.0f) darkness = 1.0f;
    setFloatIfPresent(gui, darkness, "vignetteBrightness", "vignetteDarkness");
  }

  private static Class<?> lightmapClass() throws Exception {
    for (String name :
        new String[] {
          "net.minecraft.client.renderer.LightTexture",
          "net.minecraft.client.render.LightmapTextureManager"
        }) {
      try {
        return Class.forName(name);
      } catch (ClassNotFoundException ignored) {
        // try next name
      }
    }
    return null;
  }

  private static void syncGameTime(Object mc, Object level) throws Exception {
    Object server = invokeAny(mc, "getSingleplayerServer", "getServer");
    if (server == null) {
      return;
    }
    Object overworld = invokeAny(server, "overworld", "getOverworld");
    if (overworld == null) {
      return;
    }
    Object serverTime = invokeAny(overworld, "getGameTime", "getTime");
    Object clientTime = invokeAny(level, "getGameTime", "getTime");
    if (!(serverTime instanceof Long) || !(clientTime instanceof Long)) {
      return;
    }
    long target = ((Long) serverTime).longValue();
    if (((Long) clientTime).longValue() == target) {
      return;
    }
    Method setter = findMethod(level.getClass(), "setGameTime", long.class);
    if (setter == null) {
      setter = findMethod(level.getClass(), "setTime", long.class);
    }
    if (setter != null) {
      setter.setAccessible(true);
      setter.invoke(level, Long.valueOf(target));
      return;
    }
    Method setTime3 =
        findMethod(level.getClass(), "setTime", long.class, long.class, boolean.class);
    if (setTime3 != null) {
      Object dayTime = invokeAny(overworld, "getDayTime", "getTimeOfDay");
      long day = dayTime instanceof Long ? ((Long) dayTime).longValue() : target;
      setTime3.setAccessible(true);
      setTime3.invoke(level, Long.valueOf(target), Long.valueOf(day), Boolean.FALSE);
      return;
    }
    Method fromServer = findMethod(level.getClass(), "setTimeFromServer", long.class);
    if (fromServer != null) {
      fromServer.setAccessible(true);
      fromServer.invoke(level, Long.valueOf(target));
      return;
    }
    Field field = findField(level.getClass(), "gameTime");
    if (field != null && field.getType() == long.class) {
      field.setAccessible(true);
      field.setLong(level, target);
    }
  }

  private static void setFloatIfPresent(Object target, float value, String... names) {
    Class<?> type = target.getClass();
    while (type != null) {
      for (String name : names) {
        try {
          Field f = type.getDeclaredField(name);
          if (f.getType() == float.class) {
            f.setAccessible(true);
            f.setFloat(target, value);
          }
        } catch (Throwable ignored) {
          // field is absent in this mapping/version
        }
      }
      type = type.getSuperclass();
    }
  }

  private static void setIntIfPresent(Object target, int value, String... names) {
    Class<?> type = target.getClass();
    while (type != null) {
      for (String name : names) {
        try {
          Field f = type.getDeclaredField(name);
          if (f.getType() == int.class) {
            f.setAccessible(true);
            f.setInt(target, value);
          }
        } catch (Throwable ignored) {
          // field is absent in this mapping/version
        }
      }
      type = type.getSuperclass();
    }
  }

  private static Object readField(Object target, String... names) {
    Class<?> type = target.getClass();
    while (type != null) {
      for (String name : names) {
        try {
          Field f = type.getDeclaredField(name);
          f.setAccessible(true);
          return f.get(target);
        } catch (Throwable ignored) {
          // try next name or superclass
        }
      }
      type = type.getSuperclass();
    }
    return null;
  }

  private static Object readField(Object target, Field field) {
    if (field == null) {
      return null;
    }
    try {
      field.setAccessible(true);
      return field.get(target);
    } catch (Throwable t) {
      return null;
    }
  }

  private static Field findField(Class<?> start, String... names) {
    Class<?> type = start;
    while (type != null) {
      for (String name : names) {
        try {
          Field f = type.getDeclaredField(name);
          f.setAccessible(true);
          return f;
        } catch (NoSuchFieldException ignored) {
          // try next
        }
      }
      type = type.getSuperclass();
    }
    return null;
  }

  private static Method findMethod(Class<?> start, String name, Class<?>... params) {
    Class<?> type = start;
    while (type != null) {
      try {
        return type.getDeclaredMethod(name, params);
      } catch (NoSuchMethodException ignored) {
        type = type.getSuperclass();
      }
    }
    return null;
  }

  private static Object invokeAny(Object target, String... names) {
    if (target == null) {
      return null;
    }
    return invokeWithArg(target, names, new Object[0], new Class<?>[0]);
  }

  private static Object invokeWithArg(Object target, String name, Object arg) {
    if (target == null || arg == null) {
      return null;
    }
    Class<?> type = arg.getClass();
    // Parameter may be an interface/superclass; scan for a one-arg method whose parameter accepts
    // arg.
    Class<?> start = target.getClass();
    while (start != null) {
      for (Method m : start.getDeclaredMethods()) {
        if (m.getName().equals(name)
            && m.getParameterTypes().length == 1
            && m.getParameterTypes()[0].isAssignableFrom(type)) {
          try {
            m.setAccessible(true);
            return m.invoke(target, arg);
          } catch (Throwable ignored) {
            // try next
          }
        }
      }
      start = start.getSuperclass();
    }
    return null;
  }

  private static Object invokeWithArg(
      Object target, String[] names, Object[] args, Class<?>[] params) {
    for (String name : names) {
      Class<?> type = target.getClass();
      while (type != null) {
        try {
          Method m = type.getDeclaredMethod(name, params);
          m.setAccessible(true);
          return m.invoke(target, args);
        } catch (NoSuchMethodException ignored) {
          type = type.getSuperclass();
        } catch (Throwable ignored) {
          return null;
        }
      }
    }
    return null;
  }

  private static boolean accepts(Class<?> param, Class<?> arg) {
    if (param.isAssignableFrom(arg)) {
      return true;
    }
    if (!param.isPrimitive()) {
      return false;
    }
    return (param == int.class && (arg == Integer.class || arg == Short.class || arg == Byte.class))
        || (param == long.class && (arg == Long.class || arg == Integer.class))
        || (param == float.class && (arg == Float.class || arg == Integer.class))
        || (param == double.class && (arg == Double.class || arg == Float.class))
        || (param == boolean.class && arg == Boolean.class);
  }

  private static Object invokeStatic(Class<?> type, String name, Object first, Object second) {
    if (type == null || first == null || second == null) {
      return null;
    }
    // The vanilla signature is getBrightness(DimensionType, int); find by arity/acceptance so
    // obfuscated/remapped parameter types match without importing game classes.
    for (Method m : type.getDeclaredMethods()) {
      if (!m.getName().equals(name) || !Modifier.isStatic(m.getModifiers())) {
        continue;
      }
      Class<?>[] p = m.getParameterTypes();
      if (p.length != 2) {
        continue;
      }
      if (!accepts(p[0], first.getClass()) || !accepts(p[1], second.getClass())) {
        continue;
      }
      try {
        m.setAccessible(true);
        return m.invoke(null, first, second);
      } catch (Throwable ignored) {
        // try next overload
      }
    }
    // Also handle the second argument being the raw light integer.
    if (second instanceof Number) {
      int raw = ((Number) second).intValue();
      for (Method m : type.getDeclaredMethods()) {
        if (!m.getName().equals(name) || !Modifier.isStatic(m.getModifiers())) {
          continue;
        }
        Class<?>[] p = m.getParameterTypes();
        if (p.length == 2
            && p[0].isInstance(first)
            && (p[1] == int.class || p[1] == Integer.class)) {
          try {
            m.setAccessible(true);
            return m.invoke(null, first, Integer.valueOf(raw));
          } catch (Throwable ignored) {
            // keep trying
          }
        }
      }
    }
    return null;
  }

  private static void logOnce(String message, Throwable t) {
    if (missingLogged) {
      return;
    }
    missingLogged = true;
    LOG.log(Level.FINE, message, t);
  }
}
