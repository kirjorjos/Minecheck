package net.minecheck.platform.api;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Mapping-agnostic reflection helpers shared by the platform API defaults. Each call tries the
 * Yarn, Mojmap and MCP spellings of the same operation so the extended harness APIs work on every
 * loader and Minecraft version.
 */
final class Reflect {

  static final Object MISSING = new Object();

  private Reflect() {}

  static Class<?> findClass(String... names) {
    if (names == null) {
      return null;
    }
    for (String name : names) {
      if (name == null) {
        continue;
      }
      try {
        return Class.forName(name);
      } catch (Throwable ignored) {
        // try next mapping family
      }
      try {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl != null) {
          return Class.forName(name, false, cl);
        }
      } catch (Throwable ignored) {
        // continue
      }
    }
    return null;
  }

  static boolean isWrapperCompatible(Class<?> param, Object arg) {
    if (arg == null) {
      return !param.isPrimitive();
    }
    if (param.isInstance(arg)) {
      return true;
    }
    if (param.isPrimitive()) {
      if (param == boolean.class) {
        return arg instanceof Boolean;
      }
      if (arg instanceof Number) {
        return param == byte.class
            || param == short.class
            || param == int.class
            || param == long.class
            || param == float.class
            || param == double.class
            || param == char.class;
      }
      if (param == char.class) {
        return arg instanceof Character;
      }
    }
    if (param == String.class && arg instanceof CharSequence) {
      return true;
    }
    return false;
  }

  private static boolean matches(Class<?>[] params, Object[] args) {
    if (params.length != args.length) {
      return false;
    }
    for (int i = 0; i < params.length; i++) {
      if (!isWrapperCompatible(params[i], args[i])) {
        return false;
      }
    }
    return true;
  }

  private static Method findMethod(Class<?> start, String name, Object[] args) {
    if (start == null) {
      return null;
    }
    Class<?> type = start;
    while (type != null) {
      try {
        for (Method method : type.getDeclaredMethods()) {
          if (method.getName().equals(name) && matches(method.getParameterTypes(), args)) {
            method.setAccessible(true);
            return method;
          }
        }
      } catch (Throwable ignored) {
        // continue
      }
      type = type.getSuperclass();
    }
    try {
      for (Method method : start.getMethods()) {
        if (method.getName().equals(name) && matches(method.getParameterTypes(), args)) {
          method.setAccessible(true);
          return method;
        }
      }
    } catch (Throwable ignored) {
      // continue
    }
    return null;
  }

  private static Object invokeMethod(Method method, Object target, Object[] args) {
    try {
      return method.invoke(target, args);
    } catch (InvocationTargetException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new RuntimeException(cause);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  /** Calls a named method trying candidate names in order; returns MISSING when none matches. */
  static Object call(Object target, String[] names, Object... args) {
    if (target == null || names == null) {
      return MISSING;
    }
    if (args == null) {
      args = new Object[0];
    }
    for (String name : names) {
      if (name == null) {
        continue;
      }
      Method method = findMethod(target.getClass(), name, args);
      if (method != null) {
        return invokeMethod(method, target, args);
      }
    }
    return MISSING;
  }

  static Object callQuiet(Object target, String[] names, Object... args) {
    if (target == null || names == null) {
      return null;
    }
    if (args == null) {
      args = new Object[0];
    }
    for (String name : names) {
      if (name == null) {
        continue;
      }
      Method method = findMethod(target.getClass(), name, args);
      if (method == null) {
        continue;
      }
      try {
        return invokeMethod(method, target, args);
      } catch (Throwable ignored) {
        // best effort optional accessor
      }
    }
    return null;
  }

  /**
   * Like {@link #callQuiet} but distinguishes "method absent/threw" ({@link #MISSING}) from a null
   * return.
   */
  static Object callOpt(Object target, String[] names, Object... args) {
    if (target == null || names == null) {
      return MISSING;
    }
    if (args == null) {
      args = new Object[0];
    }
    for (String name : names) {
      if (name == null) {
        continue;
      }
      Method method = findMethod(target.getClass(), name, args);
      if (method == null) {
        continue;
      }
      try {
        return invokeMethod(method, target, args);
      } catch (Throwable ignored) {
        // try next candidate
      }
    }
    return MISSING;
  }

  static Object callStatic(Class<?> cls, String[] names, Object... args) {
    if (cls == null) {
      return MISSING;
    }
    if (args == null) {
      args = new Object[0];
    }
    for (String name : names) {
      Method method = findMethod(cls, name, args);
      if (method != null) {
        Object target = Modifier.isStatic(method.getModifiers()) ? null : null;
        return invokeMethod(method, target, args);
      }
    }
    return MISSING;
  }

  static Object callStaticQuiet(Class<?> cls, String[] names, Object... args) {
    try {
      Object value = callStatic(cls, names, args);
      return value == MISSING ? null : value;
    } catch (Throwable ignored) {
      return null;
    }
  }

  /** Calls an own method on the platform implementation, including private helpers. */
  static Object own(Object platform, String... names) {
    return call(platform, names);
  }

  static Object ownQuiet(Object platform, String... names) {
    return callQuiet(platform, names);
  }

  static Object ownField(Object platform, String... names) {
    return field(platform, names);
  }

  static Field findField(Class<?> start, String name) {
    if (start == null || name == null) {
      return null;
    }
    Class<?> type = start;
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

  static Object field(Object target, String... names) {
    if (target == null || names == null) {
      return null;
    }
    boolean isClass = target instanceof Class<?>;
    Class<?> type = isClass ? (Class<?>) target : target.getClass();
    for (String name : names) {
      Field field = findField(type, name);
      if (field == null) {
        continue;
      }
      try {
        if (isClass && !Modifier.isStatic(field.getModifiers())) {
          continue;
        }
        return field.get(isClass ? null : target);
      } catch (Throwable ignored) {
        // try next name
      }
    }
    return null;
  }

  static boolean setField(Object target, String[] names, Object value) {
    if (target == null || names == null) {
      return false;
    }
    Class<?> type = target.getClass();
    for (String name : names) {
      Field field = findField(type, name);
      if (field == null) {
        continue;
      }
      try {
        Object converted = convertValue(value, field.getType());
        field.set(target, converted);
        return true;
      } catch (Throwable ignored) {
        // try next name
      }
    }
    return false;
  }

  private static Object convertValue(Object value, Class<?> type) {
    if (value == null || type.isInstance(value)) {
      return value;
    }
    if (type == String.class) {
      return String.valueOf(value);
    }
    if (value instanceof Number && (type.isPrimitive() || Number.class.isAssignableFrom(type))) {
      Number n = (Number) value;
      if (type == int.class || type == Integer.class) return n.intValue();
      if (type == long.class || type == Long.class) return n.longValue();
      if (type == double.class || type == Double.class) return n.doubleValue();
      if (type == float.class || type == Float.class) return n.floatValue();
      if (type == short.class || type == Short.class) return n.shortValue();
      if (type == byte.class || type == Byte.class) return n.byteValue();
    }
    if (type == boolean.class || type == Boolean.class) {
      if (value instanceof Boolean) return value;
      if (value instanceof Number) return ((Number) value).intValue() != 0;
    }
    return value;
  }

  static Object construct(String[] classNames, Object... args) {
    Class<?> cls = findClass(classNames);
    if (cls == null) {
      return null;
    }
    return construct(cls, args);
  }

  static Object construct(Class<?> cls, Object... args) {
    if (cls == null) {
      return null;
    }
    if (args == null) {
      args = new Object[0];
    }
    for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
      if (!matches(ctor.getParameterTypes(), args)) {
        continue;
      }
      try {
        ctor.setAccessible(true);
        return ctor.newInstance(args);
      } catch (Throwable ignored) {
        // try next
      }
    }
    return null;
  }

  static boolean toBool(Object value, boolean fallback) {
    if (value == MISSING || value == null) {
      return fallback;
    }
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    if (value instanceof Number) {
      return ((Number) value).intValue() != 0;
    }
    if (value instanceof Optional<?>) {
      Optional<?> opt = (Optional<?>) value;
      return opt.isPresent() && toBool(opt.get(), fallback);
    }
    return Boolean.parseBoolean(String.valueOf(value));
  }

  static int toInt(Object value, int fallback) {
    if (value == MISSING || value == null) {
      return fallback;
    }
    if (value instanceof Number) {
      return ((Number) value).intValue();
    }
    if (value instanceof Optional<?>) {
      Optional<?> opt = (Optional<?>) value;
      return opt.isPresent() ? toInt(opt.get(), fallback) : fallback;
    }
    try {
      return Integer.parseInt(String.valueOf(value));
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  static long toLong(Object value, long fallback) {
    if (value == MISSING || value == null) {
      return fallback;
    }
    if (value instanceof Number) {
      return ((Number) value).longValue();
    }
    if (value instanceof Optional<?>) {
      Optional<?> opt = (Optional<?>) value;
      return opt.isPresent() ? toLong(opt.get(), fallback) : fallback;
    }
    try {
      return Long.parseLong(String.valueOf(value));
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  static double toDouble(Object value, double fallback) {
    if (value == MISSING || value == null) {
      return fallback;
    }
    if (value instanceof Number) {
      return ((Number) value).doubleValue();
    }
    if (value instanceof Optional<?>) {
      Optional<?> opt = (Optional<?>) value;
      return opt.isPresent() ? toDouble(opt.get(), fallback) : fallback;
    }
    try {
      return Double.parseDouble(String.valueOf(value));
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  static float toFloat(Object value, float fallback) {
    return (float) toDouble(value, fallback);
  }

  static Object unwrapOptional(Object value) {
    if (value instanceof Optional<?>) {
      Optional<?> opt = (Optional<?>) value;
      return opt.orElse(null);
    }
    return value;
  }

  /** Extracts plain display text from a Text/Component or legacy chat string. */
  static String text(Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof String) {
      return (String) value;
    }
    if (value instanceof CharSequence) {
      return value.toString();
    }
    Object result =
        callQuiet(
            value,
            new String[] {
              "getString", "getUnformattedText", "getFormattedText", "getContents", "asString"
            });
    if (result instanceof Optional<?>) {
      result = unwrapOptional(result);
    }
    if (result instanceof String) {
      return (String) result;
    }
    if (result == null) {
      result = callQuiet(value, new String[] {"getString"});
    }
    return result == null ? String.valueOf(value) : String.valueOf(result);
  }

  /** Returns an ordered list of the items in an Iterable, Collection, array or Java Stream. */
  static List<Object> iterable(Object value) {
    List<Object> out = new ArrayList<>();
    if (value == null || value == MISSING) {
      return out;
    }
    if (value instanceof Optional<?>) {
      Object inner = unwrapOptional(value);
      return inner == null ? out : iterable(inner);
    }
    if (value instanceof Map<?, ?>) {
      out.addAll(((Map<?, ?>) value).values());
      return out;
    }
    if (value instanceof Iterable<?>) {
      for (Object item : (Iterable<?>) value) {
        out.add(item);
      }
      return out;
    }
    if (value.getClass().isArray()) {
      int length = Array.getLength(value);
      for (int i = 0; i < length; i++) {
        out.add(Array.get(value, i));
      }
      return out;
    }
    // Java Stream has iterator()/toList().
    Object iterator = callQuiet(value, new String[] {"iterator"});
    if (iterator instanceof java.util.Iterator<?>) {
      java.util.Iterator<?> it = (java.util.Iterator<?>) iterator;
      while (it.hasNext()) {
        out.add(it.next());
      }
      return out;
    }
    Object listResult = callQuiet(value, new String[] {"toList"});
    if (listResult instanceof Iterable<?> && listResult != value) {
      return iterable(listResult);
    }
    return out;
  }

  static Object callEither(
      Object target, String[] firstNames, String[] secondNames, Object... args) {
    Object result = call(target, firstNames, args);
    if (result != MISSING) {
      return result;
    }
    return call(target, secondNames, args);
  }

  static Object staticField(Class<?> cls, String... names) {
    return field(cls, names);
  }

  static Class<?> componentClass(String varName, Object... fallbackClasses) {
    for (Object o : fallbackClasses) {
      if (o != null && o != MISSING) {
        return o.getClass();
      }
    }
    return null;
  }

  static Map<String, Object> emptyMap() {
    return Collections.emptyMap();
  }

  static List<String> sortedStrings(Collection<String> values) {
    List<String> out = new ArrayList<>(values);
    Collections.sort(out);
    return out;
  }

  static Map<String, Object> mapOf(Object... keyValues) {
    Map<String, Object> out = new LinkedHashMap<>();
    for (int i = 0; i + 1 < keyValues.length; i += 2) {
      out.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
    }
    return out;
  }

  static Collection<String> stringSet(Object iterable) {
    List<String> out = new ArrayList<>();
    for (Object o : iterable(iterable)) {
      if (o != null) {
        out.add(String.valueOf(o));
      }
    }
    return out;
  }

  static Object proxy(Class<?> iface, java.lang.reflect.InvocationHandler handler) {
    try {
      return Proxy.newProxyInstance(
          iface.getClassLoader() == null ? Reflect.class.getClassLoader() : iface.getClassLoader(),
          new Class<?>[] {iface},
          handler);
    } catch (Throwable t) {
      return null;
    }
  }

  static List<Method> methodsNamed(Class<?> start, String name) {
    List<Method> out = new ArrayList<>();
    if (start == null) {
      return out;
    }
    List<Class<?>> types = new ArrayList<>();
    Class<?> type = start;
    while (type != null) {
      types.add(type);
      type = type.getSuperclass();
    }
    try {
      types.addAll(Arrays.asList(start.getInterfaces()));
    } catch (Throwable ignored) {
      // ignore
    }
    for (Class<?> cls : types) {
      try {
        for (Method m : cls.getDeclaredMethods()) {
          if (m.getName().equals(name)) {
            m.setAccessible(true);
            out.add(m);
          }
        }
      } catch (Throwable ignored) {
        // ignore
      }
    }
    return out;
  }

  static String stringAt(Map<String, Object> map, String key) {
    if (map == null) {
      return null;
    }
    Object value = map.get(key);
    return value == null ? null : String.valueOf(value);
  }
}
