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
          "checkpoint \"" + name + "\": player state was declared but this side has no local player"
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
          out.add(
              "gamerule "
                  + entry.getKey()
                  + " expected "
                  + entry.getValue()
                  + ", got "
                  + now);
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
   * whether it already did or was repaired. A restore that cannot be performed throws
   * {@link CheckpointException}; a restore that ran but still differs returns false with the
   * differences available from {@link #differences(CheckpointOps)}.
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
        throw new CheckpointException(
            "checkpoint \"" + name + "\": weather could not be restored");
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

  /** A short window around the first differing character, for a useful log line. */
  private static String firstDifference(String expected, String actual) {
    if (expected == null || actual == null) {
      return "expected " + expected + ", got " + actual;
    }
    int i = 0;
    int max = Math.min(expected.length(), actual.length());
    while (i < max && expected.charAt(i) == actual.charAt(i)) {
      i++;
    }
    int from = Math.max(0, i - 24);
    int to = Math.min(Math.max(expected.length(), actual.length()), i + 48);
    return "at "
        + i
        + " expected ..."
        + expected.substring(from, Math.min(expected.length(), to))
        + "... got ..."
        + actual.substring(from, Math.min(actual.length(), to))
        + "...";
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
          sha.update((entry.getKey() + "=" + entry.getValue() + "\n").getBytes(StandardCharsets.UTF_8));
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
