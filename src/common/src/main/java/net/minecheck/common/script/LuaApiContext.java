package net.minecheck.common.script;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecheck.common.config.ConfigData;
import net.minecheck.common.net.PacketChannel;
import net.minecheck.platform.api.BlockPosition;
import net.minecheck.platform.api.BlockStateInfo;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.CommandLine;
import net.minecheck.platform.api.CommandResult;
import net.minecheck.platform.api.ParticleInfo;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.ScreenInfo;
import net.minecheck.platform.api.ServerPlatform;
import net.minecheck.platform.api.SlotInfo;
import net.minecheck.platform.api.SoundInfo;
import net.minecheck.platform.api.TitleInfo;
import net.minecheck.platform.api.ToastInfo;
import net.minecheck.platform.api.WidgetInfo;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

/** Shared state and conversions for the {@code LuaApiExtensions} action groups. */
final class LuaApiContext {

  private static final long CLIENT_THREAD_TIMEOUT_MS = 5000;

  final Globals globals;
  final PlatformServices services;
  final ClientPlatform client;
  final ServerPlatform server;
  final ConfigData config;
  final LongSupplier clock;
  final ScriptEngine engine;
  final PacketChannel packets;

  volatile CommandResult lastCommandOutput;
  final Map<String, Integer> logOffsets = new LinkedHashMap<>();

  LuaApiContext(
      Globals globals,
      PlatformServices services,
      ConfigData config,
      LongSupplier clock,
      ScriptEngine engine,
      PacketChannel packets) {
    this.globals = globals;
    this.services = services;
    this.client = services.client();
    this.server = services.server();
    this.config = config;
    this.clock = clock;
    this.engine = engine;
    this.packets = packets;
  }

  void requireClient() {
    if (client == null) {
      throw new LuaError("client-only function called on dedicated server");
    }
  }

  void requireServer() {
    if (server == null) {
      throw new LuaError("server-only function called on client");
    }
  }

  long deadline(Varargs args, int argIndex) {
    double seconds =
        argIndex <= args.narg()
            ? args.arg(argIndex).optdouble(config.defaultTimeout())
            : config.defaultTimeout();
    return clock.getAsLong() + (long) (seconds * 1000);
  }

  static LuaError wrap(String action, RuntimeException e) {
    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    return new LuaError(action + ": " + msg);
  }

  boolean await(BooleanSupplier condition, long timeoutMs) {
    long deadlineAt = clock.getAsLong() + timeoutMs;
    while (true) {
      if (condition.getAsBoolean()) {
        return true;
      }
      if (clock.getAsLong() > deadlineAt) {
        return false;
      }
      globals.yield(LuaValue.NIL);
    }
  }

  <T> T callOnClientThread(Supplier<T> action) {
    AtomicReference<T> result = new AtomicReference<>();
    AtomicReference<RuntimeException> failure = new AtomicReference<>();
    AtomicBoolean done = new AtomicBoolean();
    client.runOnClientThread(
        () -> {
          try {
            result.set(action.get());
          } catch (RuntimeException e) {
            failure.set(e);
          } finally {
            done.set(true);
          }
        });
    if (!await(done::get, CLIENT_THREAD_TIMEOUT_MS)) {
      throw new IllegalStateException(
          "client thread did not run the action within " + CLIENT_THREAD_TIMEOUT_MS + "ms");
    }
    if (failure.get() != null) {
      throw failure.get();
    }
    return result.get();
  }

  void onClientThread(Runnable action) {
    callOnClientThread(
        () -> {
          action.run();
          return null;
        });
  }

  // ------------------------------------------------------------------ conversions

  static byte[] luaBytes(String action, LuaValue value) {
    if (value.type() != LuaValue.TSTRING) {
      throw new LuaError(action + ": expected a string, got " + value.typename());
    }
    LuaString string = value.checkstring();
    byte[] bytes = string.m_bytes;
    int offset = string.m_offset;
    int length = string.m_length;
    if (offset == 0 && length == bytes.length) {
      return bytes;
    }
    return java.util.Arrays.copyOfRange(bytes, offset, offset + length);
  }

  static double[] parsePos(LuaValue pos) {
    LuaTable t = pos.checktable();
    return new double[] {
      t.get("x").checkdouble(), t.get("y").checkdouble(), t.get("z").checkdouble()
    };
  }

  static BlockPosition blockPos(LuaValue pos) {
    double[] xyz = parsePos(pos);
    return new BlockPosition(
        (int) Math.floor(xyz[0]), (int) Math.floor(xyz[1]), (int) Math.floor(xyz[2]));
  }

  static LuaValue valueToLua(Object v) {
    if (v == null) {
      return LuaValue.NIL;
    }
    if (v instanceof LuaValue lv) {
      return lv;
    }
    if (v instanceof String s) {
      return LuaValue.valueOf(s);
    }
    if (v instanceof Boolean b) {
      return LuaValue.valueOf(b);
    }
    if (v instanceof Long l) {
      return LuaInt64.of(l);
    }
    if (v instanceof Number n) {
      return LuaValue.valueOf(n.doubleValue());
    }
    if (v instanceof Map<?, ?> m) {
      LuaTable t = new LuaTable();
      for (Map.Entry<?, ?> e : m.entrySet()) {
        t.set(String.valueOf(e.getKey()), valueToLua(e.getValue()));
      }
      return t;
    }
    if (v instanceof List<?> l) {
      LuaTable t = new LuaTable();
      int i = 1;
      for (Object o : l) {
        t.set(i++, valueToLua(o));
      }
      return t;
    }
    if (v.getClass().isArray()) {
      LuaTable t = new LuaTable();
      int n = java.lang.reflect.Array.getLength(v);
      for (int i = 0; i < n; i++) {
        t.set(i + 1, valueToLua(java.lang.reflect.Array.get(v, i)));
      }
      return t;
    }
    return LuaValue.valueOf(String.valueOf(v));
  }

  static LuaTable mapToLua(Map<String, Object> map) {
    LuaValue value = valueToLua(map == null ? Map.of() : map);
    return value.istable() ? value.checktable() : new LuaTable();
  }

  static LuaTable stringsToLua(List<String> strings) {
    LuaTable out = new LuaTable();
    int i = 1;
    for (String s : strings == null ? List.<String>of() : strings) {
      out.set(i++, LuaValue.valueOf(s));
    }
    return out;
  }

  static LuaTable lineToLua(CommandLine line) {
    LuaTable t = new LuaTable();
    t.set("text", LuaValue.valueOf(line.text() == null ? "" : line.text()));
    t.set("role", LuaValue.valueOf(line.role() == null ? "system" : line.role()));
    if (line.raw() != null) {
      t.set("raw", mapToLua(line.raw()));
    }
    return t;
  }

  static LuaTable linesToLua(List<CommandLine> lines) {
    LuaTable out = new LuaTable();
    int i = 1;
    for (CommandLine line : lines == null ? List.<CommandLine>of() : lines) {
      out.set(i++, lineToLua(line));
    }
    return out;
  }

  static LuaTable commandResultToLua(CommandResult result) {
    LuaTable t = new LuaTable();
    t.set("success", LuaValue.valueOf(result.success()));
    t.set("result", LuaValue.valueOf(result.result()));
    if (result.error() != null) {
      t.set("error", LuaValue.valueOf(result.error()));
    } else {
      t.set("error", LuaValue.NIL);
    }
    LuaTable lines = linesToLua(result.output());
    t.set("output", lines);
    t.set("lines", lines);
    return t;
  }

  static LuaTable slotToLua(SlotInfo info) {
    LuaTable t = new LuaTable();
    boolean empty = info == null || info.empty();
    t.set("empty", LuaValue.valueOf(empty));
    if (!empty && info.id() != null) {
      t.set("id", LuaValue.valueOf(info.id()));
    }
    t.set("count", LuaValue.valueOf(empty ? 0 : info.count()));
    if (!empty && info.nbt() != null) {
      t.set("nbt", mapToLua(info.nbt()));
    }
    return t;
  }

  static SlotInfo slotFromLua(LuaValue value, String action) {
    if (value == null || value.isnil()) {
      return new SlotInfo(true, null, 0, null);
    }
    if (value.isstring()) {
      return new SlotInfo(false, value.tojstring(), 1, null);
    }
    LuaTable t = value.checktable();
    LuaValue idValue = t.get("id");
    if (idValue.isnil() || idValue.tojstring().isEmpty()) {
      return new SlotInfo(true, null, 0, null);
    }
    int count = t.get("count").optint(1);
    Map<String, Object> nbt = null;
    LuaValue nbtValue = t.get("nbt");
    if (nbtValue.istable()) {
      Object converted = luaToJava(nbtValue);
      if (converted instanceof Map<?, ?> m) {
        nbt = new LinkedHashMap<>();
        for (Map.Entry<?, ?> e : m.entrySet()) {
          nbt.put(String.valueOf(e.getKey()), e.getValue());
        }
      }
    }
    return new SlotInfo(false, idValue.tojstring(), count, nbt);
  }

  static Object luaToJava(LuaValue v) {
    if (v == null || v.isnil()) {
      return null;
    }
    if (v.istable()) {
      LuaTable t = v.checktable();
      boolean array = t.length() > 0 && t.get(1).isnil() == false;
      if (array) {
        boolean onlyIntegers = true;
        Varargs n = t.next(LuaValue.NIL);
        while (!n.arg1().isnil()) {
          if (!n.arg1().isint()) {
            onlyIntegers = false;
            break;
          }
          n = t.next(n.arg1());
        }
        if (onlyIntegers) {
          List<Object> list = new ArrayList<>();
          for (int i = 1; i <= t.length(); i++) {
            list.add(luaToJava(t.get(i)));
          }
          return list;
        }
      }
      Map<String, Object> map = new LinkedHashMap<>();
      Varargs n = t.next(LuaValue.NIL);
      while (!n.arg1().isnil()) {
        map.put(n.arg1().tojstring(), luaToJava(n.arg(2)));
        n = t.next(n.arg1());
      }
      return map;
    }
    if (v.isboolean()) {
      return v.toboolean();
    }
    if (v instanceof LuaInt64 i) {
      return i.longValue();
    }
    if (v.isint()) {
      return v.toint();
    }
    if (v.isnumber()) {
      return v.todouble();
    }
    if (v.isstring()) {
      return v.tojstring();
    }
    return null;
  }

  static Map<String, String> stringMap(LuaValue value) {
    Map<String, String> out = new LinkedHashMap<>();
    if (value != null && value.istable()) {
      LuaTable t = value.checktable();
      Varargs n = t.next(LuaValue.NIL);
      while (!n.arg1().isnil()) {
        out.put(n.arg1().tojstring(), n.arg(2).tojstring());
        n = t.next(n.arg1());
      }
    }
    return out;
  }

  static LuaTable blockStateToLua(BlockStateInfo state) {
    if (state == null) {
      return null;
    }
    LuaTable t = new LuaTable();
    t.set("id", LuaValue.valueOf(state.id()));
    LuaTable props = new LuaTable();
    for (Map.Entry<String, String> e : state.properties().entrySet()) {
      props.set(e.getKey(), LuaValue.valueOf(e.getValue()));
    }
    t.set("properties", props);
    if (state.fluidId() != null) {
      LuaTable fluid = new LuaTable();
      fluid.set("id", LuaValue.valueOf(state.fluidId()));
      fluid.set("amount", LuaValue.valueOf(state.fluidAmount()));
      t.set("fluid", fluid);
    }
    LuaTable light = new LuaTable();
    light.set("block", LuaValue.valueOf(state.lightBlock()));
    light.set("sky", LuaValue.valueOf(state.lightSky()));
    t.set("light", light);
    LuaTable redstone = new LuaTable();
    redstone.set("power", LuaValue.valueOf(state.redstonePower()));
    redstone.set("signal", LuaValue.valueOf(state.redstoneSignal()));
    t.set("redstone", redstone);
    if (state.nbt() != null) {
      t.set("nbt", mapToLua(state.nbt()));
    }
    return t;
  }

  static LuaTable widgetToLua(WidgetInfo w) {
    LuaTable t = new LuaTable();
    t.set("id", LuaValue.valueOf(w.id() == null ? "" : w.id()));
    t.set("type", LuaValue.valueOf(w.type() == null ? "" : w.type()));
    if (w.label() != null) {
      t.set("label", LuaValue.valueOf(w.label()));
    }
    if (w.value() != null) {
      t.set("value", LuaValue.valueOf(w.value()));
    }
    t.set("x", LuaValue.valueOf(w.x()));
    t.set("y", LuaValue.valueOf(w.y()));
    t.set("width", LuaValue.valueOf(w.width()));
    t.set("height", LuaValue.valueOf(w.height()));
    t.set("visible", LuaValue.valueOf(w.visible()));
    t.set("enabled", LuaValue.valueOf(w.enabled()));
    if (w.slotIndex() >= 0) {
      t.set("slot", LuaValue.valueOf(w.slotIndex()));
      t.set("slotIndex", LuaValue.valueOf(w.slotIndex()));
    }
    return t;
  }

  static LuaTable screenToLua(ScreenInfo screen) {
    if (screen == null) {
      return null;
    }
    LuaTable t = new LuaTable();
    t.set("id", LuaValue.valueOf(screen.id() == null ? "" : screen.id()));
    if (screen.menuId() != null) {
      t.set("menuId", LuaValue.valueOf(screen.menuId()));
    }
    if (screen.classId() != null) {
      t.set("class", LuaValue.valueOf(screen.classId()));
      t.set("classId", LuaValue.valueOf(screen.classId()));
    }
    if (screen.title() != null) {
      t.set("title", LuaValue.valueOf(screen.title()));
    }
    LuaTable widgets = new LuaTable();
    int i = 1;
    for (WidgetInfo w : screen.widgets()) {
      widgets.set(i++, widgetToLua(w));
    }
    t.set("widgets", widgets);
    t.set("slots", LuaValue.valueOf(screen.slotCount()));
    t.set("slotCount", LuaValue.valueOf(screen.slotCount()));
    return t;
  }

  static LuaTable toastToLua(ToastInfo toast) {
    LuaTable t = new LuaTable();
    if (toast.id() != null) {
      t.set("id", LuaValue.valueOf(toast.id()));
    }
    if (toast.type() != null) {
      t.set("type", LuaValue.valueOf(toast.type()));
    }
    if (toast.title() != null) {
      t.set("title", LuaValue.valueOf(toast.title()));
    }
    if (toast.text() != null) {
      t.set("text", LuaValue.valueOf(toast.text()));
    }
    return t;
  }

  static LuaTable soundToLua(SoundInfo sound) {
    LuaTable t = new LuaTable();
    t.set("id", LuaValue.valueOf(sound.id() == null ? "" : sound.id()));
    LuaTable pos = new LuaTable();
    pos.set("x", LuaValue.valueOf(sound.x()));
    pos.set("y", LuaValue.valueOf(sound.y()));
    pos.set("z", LuaValue.valueOf(sound.z()));
    t.set("pos", pos);
    t.set("volume", LuaValue.valueOf(sound.volume()));
    t.set("pitch", LuaValue.valueOf(sound.pitch()));
    if (sound.category() != null) {
      t.set("category", LuaValue.valueOf(sound.category()));
    }
    t.set("looping", LuaValue.valueOf(sound.looping()));
    return t;
  }

  static LuaTable particleToLua(ParticleInfo p) {
    LuaTable t = new LuaTable();
    t.set("id", LuaValue.valueOf(p.id() == null ? "" : p.id()));
    LuaTable pos = new LuaTable();
    pos.set("x", LuaValue.valueOf(p.x()));
    pos.set("y", LuaValue.valueOf(p.y()));
    pos.set("z", LuaValue.valueOf(p.z()));
    t.set("pos", pos);
    return t;
  }

  static LuaTable titleToLua(TitleInfo title) {
    if (title == null) {
      return null;
    }
    LuaTable t = new LuaTable();
    if (title.title() != null) {
      t.set("title", LuaValue.valueOf(title.title()));
    }
    if (title.subtitle() != null) {
      t.set("subtitle", LuaValue.valueOf(title.subtitle()));
    }
    t.set("fadeIn", LuaValue.valueOf(title.fadeIn()));
    t.set("stay", LuaValue.valueOf(title.stay()));
    t.set("fadeOut", LuaValue.valueOf(title.fadeOut()));
    return t;
  }

  static LuaTable mapListToLua(List<Map<String, Object>> rows) {
    LuaTable out = new LuaTable();
    int i = 1;
    for (Map<String, Object> row : rows == null ? List.<Map<String, Object>>of() : rows) {
      out.set(i++, mapToLua(row));
    }
    return out;
  }
}
