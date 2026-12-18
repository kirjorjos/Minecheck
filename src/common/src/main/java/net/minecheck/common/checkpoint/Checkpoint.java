package net.minecheck.common.checkpoint;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One declared ideal state, captured when it was declared and kept in memory.
 *
 * <p>Only the pieces named in the declaration are captured and restored: a region, the player, the
 * world, or any combination. {@link #matches(CheckpointOps)} never mutates; {@link
 * #apply(CheckpointOps)} restores exactly those pieces and then re-reads them.
 */
public final class Checkpoint {

  private final String name;
  private final Region region;
  private final boolean entities;
  private final boolean player;
  private final boolean world;
  private final byte[] structure;
  private final byte[] compareStructure;
  private final String playerNbt;
  private final Map<String, String> gameRules;
  private final Long time;
  private final String weather;
  private final String digest;

  private Checkpoint(
      String name,
      Region region,
      boolean entities,
      boolean player,
      boolean world,
      byte[] structure,
      byte[] compareStructure,
      String playerNbt,
      Map<String, String> gameRules,
      Long time,
      String weather) {
    this.name = name;
    this.region = region;
    this.entities = entities;
    this.player = player;
    this.world = world;
    this.structure = structure;
    this.compareStructure = compareStructure;
    this.playerNbt = playerNbt;
    this.gameRules = Map.copyOf(gameRules);
    this.time = time;
    this.weather = weather;
    this.digest = computeDigest();
  }

  /** Captures immediately, at declaration time. */
  public static Checkpoint capture(
      String name,
      Region region,
      boolean entities,
      boolean player,
      boolean world,
      CheckpointOps ops) {
    if (name == null || name.isBlank()) {
      throw new CheckpointException("checkpoint: a checkpoint needs a non-blank name");
    }
    if (region == null && !player && !world) {
      throw new CheckpointException(
          "checkpoint \"" + name + "\": declare at least one of region, player or world");
    }
    byte[] structure = null;
    byte[] compareStructure = null;
    if (region != null) {
      structure = ops.captureRegion(region, entities);
      if (structure == null || structure.length == 0) {
        throw new CheckpointException(
            "checkpoint \"" + name + "\": the structure block produced no data for " + region);
      }
      // The entity half of the payload ticks on its own - a mob's air and hurt time, a dropped
      // item's motion and age - so it is kept for the restore but left out of the equality check:
      // two captures of an arena nobody touched would otherwise differ over an entity at rest.
      compareStructure = entities ? ops.captureRegion(region, false) : structure;
      if (compareStructure == null || compareStructure.length == 0) {
        throw new CheckpointException(
            "checkpoint \"" + name + "\": the structure block produced no data for " + region);
      }
    }
    String playerNbt = player ? ops.playerNbt() : null;
    if (player && playerNbt == null) {
      throw new CheckpointException(
          "checkpoint \""
              + name
              + "\": player state was declared but this side has no local player"
              + " (checkpoints need a hosted world)");
    }
    Map<String, String> rules = world ? ops.gameRules() : Map.of();
    Long time = world ? ops.worldTime() : null;
    String weather = world ? ops.weather() : null;
    if (world && (time == null || weather == null)) {
      throw new CheckpointException(
          "checkpoint \"" + name + "\": world state was declared but there is no world to read");
    }
    return new Checkpoint(
        name,
        region,
        entities,
        player,
        world,
        structure,
        compareStructure,
        playerNbt,
        rules,
        time,
        weather);
  }

  public String name() {
    return name;
  }

  public String digest() {
    return digest;
  }

  /** True when every declared piece of live state equals the captured state. Never mutates. */
  public boolean matches(CheckpointOps ops) {
    return differences(ops).isEmpty();
  }

  /**
   * The first few differences between the captured state and the live world, as readable paths.
   * Empty when the checkpoint matches.
   */
  public List<String> differences(CheckpointOps ops) {
    List<String> out = new ArrayList<>();
    if (region != null) {
      byte[] now = ops.captureRegion(region, false);
      if (!java.util.Arrays.equals(compareStructure, now)) {
        out.add("region " + region + " differs from the captured blocks");
      }
    }
    if (player) {
      String now = ops.playerNbt();
      if (!Objects.equals(playerNbt, now)) {
        out.add("player state differs: " + firstDifference(playerNbt, now));
      }
    }
    if (world) {
      Map<String, String> nowRules = ops.gameRules();
      for (Map.Entry<String, String> entry : gameRules.entrySet()) {
        String now = nowRules.get(entry.getKey());
        if (!Objects.equals(entry.getValue(), now)) {
          out.add("gamerule " + entry.getKey() + " expected " + entry.getValue() + ", got " + now);
        }
      }
      // A world's clock ticks between the capture and the read-back - a restore settles for a few
      // ticks before the comparison - so a second of drift is the clock moving, not a difference.
      // A script that moves the time ("time set 18000") moves it far further than that.
      if (!closeInTime(time, ops.worldTime())) {
        out.add("time expected " + time + ", got " + ops.worldTime());
      }
      if (!Objects.equals(weather, ops.weather())) {
        out.add("weather expected " + weather + ", got " + ops.weather());
      }
    }
    return out;
  }

  /**
   * Restores the declared pieces and re-reads them. Returns true when the state matches afterwards,
   * whether it already did or was repaired. A restore that cannot be performed throws {@link
   * CheckpointException}; a restore that ran but still differs returns false with the differences
   * available from {@link #differences(CheckpointOps)}.
   */
  public boolean apply(CheckpointOps ops) {
    if (matches(ops)) {
      return true;
    }
    if (region != null) {
      ops.restoreRegion(region, entities, structure);
      ops.settle();
    }
    if (player) {
      if (!ops.restorePlayerNbt(playerNbt)) {
        throw new CheckpointException(
            "checkpoint \"" + name + "\": the player state could not be restored");
      }
    }
    if (world) {
      for (Map.Entry<String, String> entry : gameRules.entrySet()) {
        if (!ops.setGameRule(entry.getKey(), entry.getValue())) {
          throw new CheckpointException(
              "checkpoint \"" + name + "\": gamerule " + entry.getKey() + " could not be set");
        }
      }
      if (time != null && !ops.setWorldTime(time)) {
        throw new CheckpointException(
            "checkpoint \"" + name + "\": world time could not be restored");
      }
      if (weather != null && !ops.setWeather(weather)) {
        throw new CheckpointException("checkpoint \"" + name + "\": weather could not be restored");
      }
      ops.settle();
      if (time != null && !ops.setWorldTime(time)) {
        // The settle ticks the clock the restore just set, and a checkpoint is read back in the
        // tick its state was written, so the time is written once more after the ticks.
        throw new CheckpointException(
            "checkpoint \"" + name + "\": world time could not be restored");
      }
    }
    // A client reads a world its own server wrote: the restore lands on the server's world and the
    // client's copy of it arrives a packet later, so the first read after a restore can still show
    // the state that was restored away. Give that copy a bounded number of ticks to catch up -
    // each round rewrites the clock, because the ticks a round costs advance it.
    if (restored(ops)) {
      return true;
    }
    // The region is the one piece that is written through the world rather than set outright, and
    // the one a busy client can still be streaming back: a write that was dropped and a copy that
    // was merely late look identical here and different after one more write. Every other piece was
    // set outright and threw if it refused, so the second round is the region's alone.
    if (region == null) {
      return false;
    }
    ops.restoreRegion(region, entities, structure);
    return restored(ops);
  }

  /** How many settle rounds one restore is given before the region is written a second time. */
  private static final int SETTLE_ROUNDS = 60;

  /** Whether every declared piece reads back as captured, allowing for {@link #SETTLE_ROUNDS}. */
  private boolean restored(CheckpointOps ops) {
    for (int attempt = 0; attempt < SETTLE_ROUNDS; attempt++) {
      if (matches(ops)) {
        return true;
      }
      ops.settle();
      if (world && time != null) {
        ops.setWorldTime(time);
      }
    }
    return matches(ops);
  }

  /** A readable reason for the first difference, or null when it matches. */
  public String differenceSummary(CheckpointOps ops) {
    List<String> diffs = differences(ops);
    return diffs.isEmpty() ? null : String.join("; ", diffs.subList(0, Math.min(3, diffs.size())));
  }

  /** How far the world clock may drift between a capture and a read-back: one second of ticks. */
  private static final long TIME_DRIFT_TICKS = 20;

  /**
   * Whether the world clock is where the checkpoint left it, allowing the ticks a read-back costs.
   *
   * <p>Compared modulo the day only when both readings are day times: a node that reports raw world
   * time would otherwise have two readings a day apart look like the clock moving a few ticks.
   */
  private static boolean closeInTime(Long expected, Long now) {
    if (expected == null || now == null) {
      return Objects.equals(expected, now);
    }
    long delta = Math.abs(expected - now);
    if (expected >= 0 && expected < 24000 && now >= 0 && now < 24000) {
      delta = Math.min(delta, 24000 - delta);
    }
    return delta <= TIME_DRIFT_TICKS;
  }

  /**
   * A short window around the first differing character, prefixed with the SNBT field it falls in.
   *
   * <p>The console is the only place a failed comparison is read, and an offset into a wall of
   * values names nothing: on 1.4.7 the arena's player state differed at character 770 for a whole
   * run without saying which field it was, so the captured player and the live one read the same to
   * anyone looking at the log. The path is taken from the compound itself, so the line names {@code
   * Attributes[0].Modifiers[0].UUIDMost} instead.
   */
  private static String firstDifference(String expected, String actual) {
    if (expected == null || actual == null) {
      return "expected " + expected + ", got " + actual;
    }
    int i = 0;
    int max = Math.min(expected.length(), actual.length());
    while (i < max && expected.charAt(i) == actual.charAt(i)) {
      i++;
    }
    String field = fieldAt(expected, i);
    if (field == null) {
      field = fieldAt(actual, i);
    }
    int from = Math.max(0, i - 24);
    int to = Math.min(Math.max(expected.length(), actual.length()), i + 48);
    return (field == null ? "at " + i : field)
        + ": expected ..."
        + expected.substring(from, Math.min(expected.length(), to))
        + "... got ..."
        + actual.substring(from, Math.min(actual.length(), to))
        + "...";
  }

  /** The SNBT field path the character at {@code index} falls in, or null when it names none. */
  private static String fieldAt(String text, int index) {
    if (text == null || index <= 0 || index >= text.length() || text.charAt(0) != '{') {
      return null;
    }
    SnbtPath path = new SnbtPath(text, index);
    path.value(0);
    return path.field;
  }

  /**
   * Reads an SNBT value far enough to name the field a character offset falls in.
   *
   * <p>Only the shape is walked - compounds, lists, and quoted or bare scalars - because the path
   * is all that is wanted here: nothing interprets a value, and a document this reader cannot
   * follow simply yields no name and leaves the offset in the message.
   */
  private static final class SnbtPath {
    private final String text;
    private final int target;
    private final List<String> path = new ArrayList<>();
    private String field;

    SnbtPath(String text, int target) {
      this.text = text;
      this.target = target;
    }

    /** Consumes the value starting at {@code start}; returns the offset after it. */
    private int value(int start) {
      if (field != null || start >= text.length()) {
        return start;
      }
      int i = skipSpace(start);
      if (i >= text.length()) {
        return i;
      }
      char c = text.charAt(i);
      if (c == '{') {
        return compound(i + 1);
      }
      if (c == '[') {
        return list(i + 1);
      }
      return scalar(i);
    }

    /** Consumes the body of a compound, remembering the key each value sits under. */
    private int compound(int start) {
      int i = start;
      while (i < text.length() && field == null) {
        i = skipSpace(i);
        if (i >= text.length()) {
          break;
        }
        char c = text.charAt(i);
        if (c == '}') {
          return i + 1;
        }
        if (c == ',') {
          i++;
          continue;
        }
        int colon = text.indexOf(':', i);
        if (colon < 0) {
          return text.length();
        }
        path.add(unquote(text.substring(i, colon).trim()));
        i = value(colon + 1);
        path.remove(path.size() - 1);
        if (i <= colon) {
          return text.length();
        }
      }
      return i;
    }

    /**
     * Consumes the body of a list, remembering which element each value is.
     *
     * <p>1.9-1.12 NBT strings write each element as {@code index:value} ({@code
     * [0:{Base:20.0d,...},1:{...}]}, {@code Pos:[0:1.5d,1:64.0d]}), so the index is stepped over
     * before the value is read. Read as part of the value, the {@code 0:} of a compound element
     * makes the scalar rule swallow {@code 0:&#123;Base:20.0d} and stop at the element's own comma:
     * the walk then sits on the element's closing brace, consumes nothing, and never moves again.
     */
    private int list(int start) {
      int i = start;
      int element = 0;
      while (i < text.length() && field == null) {
        i = skipSpace(i);
        if (i >= text.length()) {
          break;
        }
        char c = text.charAt(i);
        if (c == ']') {
          return i + 1;
        }
        if (c == ',') {
          i++;
          element++;
          continue;
        }
        path.add("[" + element + "]");
        int rest = afterIndex(i);
        int next = value(rest);
        path.remove(path.size() - 1);
        if (next <= rest) {
          // A value that consumed nothing would be read again forever, and this walk only feeds a
          // log line: give up on naming the field instead of stalling the run.
          return text.length();
        }
        i = next;
      }
      return i;
    }

    /**
     * The offset of the value at {@code start}, past a leading {@code index:} when one is there.
     * Only digits and a colon count as the prefix, so a bare scalar is read where it starts.
     */
    private int afterIndex(int start) {
      int i = start;
      while (i < text.length() && Character.isDigit(text.charAt(i))) {
        i++;
      }
      if (i > start && i < text.length() && text.charAt(i) == ':') {
        return i + 1;
      }
      return start;
    }

    /** Consumes one scalar and names it when the target offset is inside it. */
    private int scalar(int start) {
      int i = start;
      while (i < text.length()) {
        char c = text.charAt(i);
        if (c == '"' || c == '\'') {
          i = endOfString(i) + 1;
          continue;
        }
        if (c == ',' || c == ']' || c == '}') {
          break;
        }
        i++;
      }
      if (field == null && target >= start && target < i) {
        StringBuilder name = new StringBuilder();
        for (String segment : path) {
          if (name.length() > 0 && !segment.startsWith("[")) {
            name.append('.');
          }
          name.append(segment);
        }
        field = name.length() == 0 ? null : name.toString();
      }
      return i;
    }

    /**
     * Index of the quote closing the one at {@code quote}, or the last character when it never
     * does.
     */
    private int endOfString(int quote) {
      char quoteChar = text.charAt(quote);
      int i = quote + 1;
      while (i < text.length()) {
        char c = text.charAt(i);
        if (c == '\\') {
          i += 2;
          continue;
        }
        if (c == quoteChar) {
          return i;
        }
        i++;
      }
      return text.length() - 1;
    }

    private int skipSpace(int i) {
      while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
        i++;
      }
      return i;
    }

    private static String unquote(String key) {
      if (key.length() >= 2
          && (key.startsWith("\"") && key.endsWith("\"")
              || key.startsWith("'") && key.endsWith("'"))) {
        return key.substring(1, key.length() - 1);
      }
      return key;
    }
  }

  private String computeDigest() {
    try {
      MessageDigest sha = MessageDigest.getInstance("SHA-256");
      sha.update(("minecheck-checkpoint-v1\n" + name + "\n").getBytes(StandardCharsets.UTF_8));
      if (region != null) {
        sha.update(region.toString().getBytes(StandardCharsets.UTF_8));
        sha.update((byte) (entities ? 1 : 0));
        sha.update(structure);
      }
      if (playerNbt != null) {
        sha.update(playerNbt.getBytes(StandardCharsets.UTF_8));
      }
      if (world) {
        Map<String, String> sorted = new LinkedHashMap<>();
        for (String key : new java.util.TreeSet<>(gameRules.keySet())) {
          sorted.put(key, gameRules.get(key));
        }
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
          sha.update(
              (entry.getKey() + "=" + entry.getValue() + "\n").getBytes(StandardCharsets.UTF_8));
        }
        sha.update((String.valueOf(time) + "\n" + weather + "\n").getBytes(StandardCharsets.UTF_8));
      }
      StringBuilder hex = new StringBuilder();
      for (byte b : sha.digest()) {
        hex.append(String.format("%02x", b));
      }
      return hex.toString();
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is unavailable", e);
    }
  }
}
