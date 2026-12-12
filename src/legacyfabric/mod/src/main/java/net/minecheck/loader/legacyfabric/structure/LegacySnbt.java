//? if 1.4.7 {
package net.minecheck.loader.legacyfabric.structure;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtShort;
import net.minecraft.nbt.NbtString;
/**
 * Reads SNBT on 1.4.7, which predates the SNBT reader the newer lines carry.
 *
 * <p>Only the shapes a player's own NBT is written in are supported: compounds, lists, quoted and
 * bare strings, and numbers with their suffixes. That is enough for the checkpoint layer, which
 * reads back the string this platform itself produced.
 */
public final class LegacySnbt {

  private final String text;
  private int at;

  private LegacySnbt(String text) {
    this.text = text;
  }

  public static NbtCompound parse(String text) {
    if (text == null) {
      throw new IllegalArgumentException("no SNBT");
    }
    LegacySnbt reader = new LegacySnbt(text);
    reader.skipSpace();
    NbtCompound tag = reader.compound();
    reader.skipSpace();
    if (reader.at != text.length()) {
      throw new IllegalArgumentException("trailing text at " + reader.at);
    }
    return tag;
  }

  private NbtCompound compound() {
    expect('{');
    NbtCompound tag = new NbtCompound();
    skipSpace();
    if (peek() == '}') {
      at++;
      return tag;
    }
    while (true) {
      skipSpace();
      String key = peek() == '"' || peek() == '\'' ? quoted() : bare();
      skipSpace();
      expect(':');
      skipSpace();
      tag.put(key, value());
      skipSpace();
      char c = next();
      if (c == '}') {
        return tag;
      }
      if (c != ',') {
        throw new IllegalArgumentException("expected , or } at " + (at - 1));
      }
    }
  }

  private NbtElement value() {
    skipSpace();
    char c = peek();
    if (c == '{') {
      return compound();
    }
    if (c == '[') {
      return list();
    }
    String raw = peek() == '"' || peek() == '\'' ? quoted() : bare();
    return scalar(raw);
  }

  private NbtList list() {
    expect('[');
    NbtList list = new NbtList();
    skipSpace();
    if (peek() == ']') {
      at++;
      return list;
    }
    while (true) {
      skipSpace();
      list.addItem(value());
      skipSpace();
      char c = next();
      if (c == ']') {
        return list;
      }
      if (c != ',') {
        throw new IllegalArgumentException("expected , or ] at " + (at - 1));
      }
    }
  }

  private static NbtElement scalar(String raw) {
    if (raw.equalsIgnoreCase("true")) {
      return new NbtByte("", (byte) 1);
    }
    if (raw.equalsIgnoreCase("false")) {
      return new NbtByte("", (byte) 0);
    }
    char suffix = raw.charAt(raw.length() - 1);
    String body = raw;
    if (Character.isLetter(suffix) && suffix != 'e' && suffix != 'E') {
      body = raw.substring(0, raw.length() - 1);
    } else {
      suffix = 0;
    }
    try {
      switch (suffix) {
        case 'b':
        case 'B':
          return new NbtByte("", (byte) Integer.parseInt(body));
        case 's':
        case 'S':
          return new NbtShort("", (short) Integer.parseInt(body));
        case 'l':
        case 'L':
          return new NbtLong("", Long.parseLong(body));
        case 'f':
        case 'F':
          return new NbtFloat("", Float.parseFloat(body));
        case 'd':
        case 'D':
          return new NbtDouble("", Double.parseDouble(body));
        default:
          return body.indexOf('.') >= 0 || body.indexOf('e') >= 0 || body.indexOf('E') >= 0
              ? new NbtDouble("", Double.parseDouble(body))
              : new NbtInt("", Integer.parseInt(body));
      }
    } catch (NumberFormatException e) {
      return new NbtString("", raw);
    }
  }

  private String quoted() {
    char quote = next();
    StringBuilder out = new StringBuilder();
    while (true) {
      char c = next();
      if (c == quote) {
        return out.toString();
      }
      if (c == '\\') {
        char escaped = next();
        if (escaped == 'n') {
          out.append('\n');
        } else if (escaped == 't') {
          out.append('\t');
        } else {
          out.append(escaped);
        }
      } else {
        out.append(c);
      }
    }
  }

  private String bare() {
    int start = at;
    while (at < text.length()) {
      char c = text.charAt(at);
      if (c == ',' || c == '}' || c == ']' || c == ':' || Character.isWhitespace(c)) {
        break;
      }
      at++;
    }
    if (start == at) {
      throw new IllegalArgumentException("expected a value at " + at);
    }
    return text.substring(start, at);
  }

  private void skipSpace() {
    while (at < text.length() && Character.isWhitespace(text.charAt(at))) {
      at++;
    }
  }

  private char peek() {
    if (at >= text.length()) {
      throw new IllegalArgumentException("unexpected end of SNBT");
    }
    return text.charAt(at);
  }

  private char next() {
    char c = peek();
    at++;
    return c;
  }

  private void expect(char wanted) {
    char c = next();
    if (c != wanted) {
      throw new IllegalArgumentException("expected " + wanted + " at " + (at - 1));
    }
  }
}
//?}
