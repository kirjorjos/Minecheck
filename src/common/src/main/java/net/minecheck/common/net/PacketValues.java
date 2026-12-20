package net.minecheck.common.net;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import net.minecheck.common.script.LuaInt64;
import net.minecheck.platform.api.net.MinecheckPacket;
import net.minecheck.platform.api.net.PacketValue;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

/**
 * Marshalling between Lua values and the packet wire.
 *
 * <p>Type mapping:
 *
 * <table>
 *   <tr><th>Lua</th><th>wire</th></tr>
 *   <tr><td>nil</td><td>nil</td></tr>
 *   <tr><td>boolean</td><td>bool</td></tr>
 *   <tr><td>integer number within ±2<sup>53</sup></td><td>i32 when it fits, else i64</td></tr>
 *   <tr><td>fractional number, or an integral one past ±2<sup>53</sup></td><td>f64</td></tr>
 *   <tr><td>{@code minecheck.int64(v)}</td><td>i64, exactly</td></tr>
 *   <tr><td>string</td><td>string</td></tr>
 *   <tr><td>{@code minecheck.bytes(s)} marker</td><td>bytes</td></tr>
 *   <tr><td>table with string keys</td><td>map (recursive values)</td></tr>
 *   <tr><td>table with keys 1..n</td><td>list (recursive elements)</td></tr>
 * </table>
 *
 * <p>The ±2<sup>53</sup> cutoff is the last integer a Lua number (a double) holds exactly. Past it
 * the low bits are already gone, so calling the value an integer would claim an exactness it does
 * not have — it travels as f64 instead, and {@code minecheck.int64} is how a script sends all 64
 * bits. The cutoff is inclusive: 2<sup>53</sup> itself is exact and still goes as i64.
 *
 * <p>Tables map recursively: a table whose keys are all strings becomes a map, a table whose keys
 * are exactly {@code 1..n} becomes a list, and either is decoded back to the equivalent Lua table
 * at any nesting depth. This matches the shape {@code getBlockData} and friends give NBT compounds
 * (maps) and NBT lists/arrays (sequences), so structured data can be forwarded without flattening
 * it. An empty table travels as an empty map and comes back as {@code {}}; mixed or sparse keys are
 * rejected, as are functions, threads and userdata.
 *
 * <p>Incoming bytes become a plain Lua string: Lua strings are byte sequences, so a script can
 * index and slice a payload directly.
 */
public final class PacketValues {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  /** Key that marks a table as a raw-bytes wrapper; see {@link #bytesMarker}. */
  public static final String BYTES_KEY = "__minecheck_bytes";

  private PacketValues() {}

  /**
   * Wraps a Lua string in the marker table {@code minecheck.bytes(s)} returns.
   *
   * <p>The wrapper holds the {@link LuaString} itself, never a re-encoded Java string: LuaJ strings
   * are byte sequences, and round-tripping through {@code new String(bytes)} would corrupt bytes
   * above 0x7F on the way back out.
   *
   * <p>A <em>number</em> is not rejected: LuaJ's {@code isstring()} is true for numbers, so it
   * falls through to the string coercion and is wrapped as its decimal text ({@code bytes(5)} is
   * the byte {@code '5'}). Only genuinely non-string types raise. Use {@code type(v) == "string"}
   * in a script to tell the two apart.
   */
  public static LuaValue bytesMarker(LuaValue value) {
    if (!value.isstring()) {
      throw new LuaError("bytes: expected a string, got " + value.typename());
    }
    LuaTable marker = new LuaTable();
    marker.set(BYTES_KEY, value.checkstring());
    return marker;
  }

  /**
   * Converts one Lua argument to a wire value.
   *
   * @param context action name used in error messages (e.g. {@code sendPacket})
   * @param value the Lua value
   * @throws LuaError when the value has no wire representation
   */
  public static PacketValue toWire(String context, LuaValue value) {
    return toWire(context, value, 0);
  }

  private static PacketValue toWire(String context, LuaValue value, int depth) {
    if (value.isnil()) {
      return new PacketValue.Nil();
    }
    // Before the table check below: an int64 carries a 64-bit integer that a Lua number cannot, so
    // it is passed through as an integer rather than as a double. It is then narrowed by
    // PacketValue.number() like any other integer, so an int64 inside the i32 range travels as an
    // i32 — exact either way, but the Lua type a receiver sees depends on the magnitude. See
    // PacketValuesTest for the pinned behavior.
    if (value instanceof LuaInt64 i) {
      return PacketValue.number(i.longValue());
    }
    if (value.isboolean()) {
      return new PacketValue.Bool(value.toboolean());
    }
    if (value.isnumber()) {
      double d = value.todouble();
      if (d == Math.rint(d) && !Double.isInfinite(d) && Math.abs(d) <= 9.007199254740992E15) {
        return PacketValue.number((long) d);
      }
      return new PacketValue.Double(d);
    }
    if (value.isstring()) {
      return new PacketValue.Str(value.tojstring());
    }
    if (value.istable()) {
      LuaTable table = value.checktable();
      LuaValue payload = table.rawget(BYTES_KEY);
      if (!payload.isnil()) {
        return new PacketValue.Bytes(bytesOf(context, payload));
      }
      if (depth >= MinecheckPacket.MAX_NESTING) {
        throw new LuaError(context + ": table nesting deeper than " + MinecheckPacket.MAX_NESTING);
      }
      return tableToWire(context, table, depth + 1);
    }
    throw new LuaError(context + ": cannot send a " + value.typename());
  }

  private static PacketValue tableToWire(String context, LuaTable table, int depth) {
    boolean empty = true;
    boolean allStringKeys = true;
    boolean allArrayKeys = true;
    int count = 0;
    int maxIndex = 0;
    Varargs n = table.next(LuaValue.NIL);
    while (!n.arg1().isnil()) {
      empty = false;
      count++;
      LuaValue key = n.arg1();
      if (key.type() == LuaValue.TSTRING) {
        allArrayKeys = false;
      } else if (key.isnumber() && key.isint()) {
        allStringKeys = false;
        int index = key.toint();
        if (index < 1) {
          allArrayKeys = false;
        } else {
          maxIndex = Math.max(maxIndex, index);
        }
      } else {
        allStringKeys = false;
        allArrayKeys = false;
      }
      n = table.next(key);
    }
    if (empty) {
      return new PacketValue.Map(Map.of());
    }
    if (allStringKeys) {
      Map<String, PacketValue> entries = new LinkedHashMap<>();
      n = table.next(LuaValue.NIL);
      while (!n.arg1().isnil()) {
        entries.put(n.arg1().tojstring(), toWire(context, n.arg(2), depth));
        n = table.next(n.arg1());
      }
      return new PacketValue.Map(entries);
    }
    if (allArrayKeys && count == maxIndex) {
      List<PacketValue> items = new ArrayList<>(count);
      for (int i = 1; i <= maxIndex; i++) {
        items.add(toWire(context, table.rawget(i), depth));
      }
      return new PacketValue.List(items);
    }
    throw new LuaError(
        context + ": table keys must be strings (map) or contiguous integers 1..n (array)");
  }

  /** Extracts the raw bytes of a Lua string (Lua strings already are byte sequences). */
  public static byte[] bytesOf(String context, LuaValue value) {
    if (!value.isstring()) {
      throw new LuaError(context + ": expected a string of bytes, got " + value.typename());
    }
    LuaString s = value.checkstring();
    return Arrays.copyOfRange(s.m_bytes, s.m_offset, s.m_offset + s.m_length);
  }

  /** Converts one wire value to the Lua value a script sees. */
  public static LuaValue toLua(PacketValue value) {
    if (value instanceof PacketValue.Bool b) {
      return LuaValue.valueOf(b.value());
    }
    if (value instanceof PacketValue.Int i) {
      return LuaValue.valueOf(i.value());
    }
    if (value instanceof PacketValue.Long l) {
      // Exact, not a rounded double: see LuaInt64.
      return LuaInt64.of(l.value());
    }
    if (value instanceof PacketValue.Double d) {
      return LuaValue.valueOf(d.value());
    }
    if (value instanceof PacketValue.Str s) {
      return LuaValue.valueOf(s.value());
    }
    if (value instanceof PacketValue.Bytes b) {
      return LuaString.valueOf(b.value());
    }
    if (value instanceof PacketValue.List l) {
      LuaTable out = new LuaTable();
      for (int i = 0; i < l.items().size(); i++) {
        out.set(i + 1, toLua(l.items().get(i)));
      }
      return out;
    }
    if (value instanceof PacketValue.Map m) {
      LuaTable out = new LuaTable();
      for (Map.Entry<String, PacketValue> entry : m.entries().entrySet()) {
        LuaValue v = toLua(entry.getValue());
        if (!v.isnil()) {
          out.set(entry.getKey(), v);
        }
      }
      return out;
    }
    if (value instanceof PacketValue.Skipped s) {
      LOG.warning(
          String.format(
              "Minecheck: skipping packet value with unknown tag %d (%s) — this Minecheck build is older than the sender's",
              s.tag(), PacketValue.tagName(s.tag())));
      return LuaValue.NIL;
    }
    return LuaValue.NIL;
  }
}
