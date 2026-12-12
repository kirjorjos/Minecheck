//? if 1.4.7 {
package net.minecheck.loader.forge.structure;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
/**
 * Reads SNBT on 1.4.7, which has no {@code JsonToNBT}.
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

  public static NBTTagCompound parse(String text) {
    if (text == null) {
      throw new IllegalArgumentException("no SNBT");
    }
    LegacySnbt reader = new LegacySnbt(text);
    reader.skipSpace();
    NBTTagCompound tag = reader.compound();
    reader.skipSpace();
    if (reader.at != text.length()) {
      throw new IllegalArgumentException("trailing text at " + reader.at);
    }
    return tag;
  }

  private NBTTagCompound compound() {
    expect('{');
    NBTTagCompound tag = new NBTTagCompound();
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
      tag.setTag(key, value());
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

  private NBTBase value() {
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

  private NBTTagList list() {
    expect('[');
    NBTTagList list = new NBTTagList();
    skipSpace();
    if (peek() == ']') {
      at++;
      return list;
    }
    while (true) {
      skipSpace();
      NBTTagCompound wrapper = new NBTTagCompound();
      wrapper.setTag("v", value());
      list.appendTag(wrapper.getTag("v"));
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

  private static NBTBase scalar(String raw) {
    if (raw.equalsIgnoreCase("true")) {
      return new NBTTagByte("", (byte) 1);
    }
    if (raw.equalsIgnoreCase("false")) {
      return new NBTTagByte("", (byte) 0);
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
          return new NBTTagByte("", (byte) Integer.parseInt(body));
        case 's':
        case 'S':
          return new NBTTagShort("", (short) Integer.parseInt(body));
        case 'l':
        case 'L':
          return new NBTTagLong("", Long.parseLong(body));
        case 'f':
        case 'F':
          return new NBTTagFloat("", Float.parseFloat(body));
        case 'd':
        case 'D':
          return new NBTTagDouble("", Double.parseDouble(body));
        default:
          return body.indexOf('.') >= 0 || body.indexOf('e') >= 0 || body.indexOf('E') >= 0
              ? new NBTTagDouble("", Double.parseDouble(body))
              : new NBTTagInt("", Integer.parseInt(body));
      }
    } catch (NumberFormatException e) {
      return new NBTTagString("", raw);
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
