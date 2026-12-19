package net.minecheck.platform.api;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dispatches a raw scroll-wheel event into the client's mouse handler.
 *
 * <p>Resolved reflectively so one platform-api method serves every mojmap and Yarn version; the
 * platform entrypoints stay free of version-specific scroll code. The dispatch is marked with
 * {@link InjectedInput} so the mixin guards let it through.
 */
public final class ScrollDispatch {
  private static final Logger LOG = Logger.getLogger("minecheck");

  private ScrollDispatch() {}

  public static boolean dispatch(double deltaY, double deltaX) {
    Object mc = CaptureStatePins.minecraftInstance();
    if (mc == null) {
      return false;
    }
    try {
      Object mouse = field(mc, "mouseHandler", "mouse");
      if (mouse == null) {
        return false;
      }
      Object window = invoke(mc, "getWindow");
      if (window == null) {
        return false;
      }
      Object handle = invoke(window, "handle", "getWindow", "getHandle");
      if (!(handle instanceof Long)) {
        return false;
      }
      Method scroll = null;
      Class<?> mouseClass = mouse.getClass();
      while (mouseClass != null && scroll == null) {
        for (Method method : mouseClass.getDeclaredMethods()) {
          String name = method.getName();
          if ((name.equals("onScroll") || name.equals("onMouseScroll"))
              && method.getParameterTypes().length == 3
              && method.getParameterTypes()[0] == long.class
              && method.getParameterTypes()[1] == double.class
              && method.getParameterTypes()[2] == double.class) {
            scroll = method;
            break;
          }
        }
        mouseClass = mouseClass.getSuperclass();
      }
      if (scroll == null) {
        return false;
      }
      scroll.setAccessible(true);
      InjectedInput.begin();
      try {
        scroll.invoke(mouse, ((Long) handle).longValue(), deltaX, deltaY);
      } finally {
        InjectedInput.end();
      }
      return true;
    } catch (Throwable t) {
      LOG.log(Level.FINE, "scroll: failed to dispatch a scroll event", t);
      return false;
    }
  }

  private static Object field(Object target, String... names) throws Exception {
    Class<?> type = target.getClass();
    while (type != null) {
      for (String name : names) {
        try {
          Field f = type.getDeclaredField(name);
          f.setAccessible(true);
          return f.get(target);
        } catch (NoSuchFieldException ignored) {
          // try the next name or superclass
        }
      }
      type = type.getSuperclass();
    }
    return null;
  }

  private static Object invoke(Object target, String... names) throws Exception {
    Class<?> type = target.getClass();
    while (type != null) {
      for (String name : names) {
        try {
          Method m = type.getDeclaredMethod(name);
          m.setAccessible(true);
          return m.invoke(target);
        } catch (NoSuchMethodException ignored) {
          // try the next name or superclass
        }
      }
      type = type.getSuperclass();
    }
    return null;
  }
}
