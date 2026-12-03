package net.minecheck.common.checkpoint;

import java.util.Map;

/**
 * The live-world operations a {@link Checkpoint} needs. Implemented by the script layer, which owns
 * the coroutine (a structure save or load takes ticks) and the platform handles.
 *
 * <p>Every method is called from the Lua coroutine; an implementation may suspend through the
 * normal wait machinery while it waits for a structure file or a chunk.
 */
public interface CheckpointOps {

  /** Captures the region through a structure block and returns its canonical NBT bytes. */
  byte[] captureRegion(Region region, boolean entities);

  /** Applies previously captured structure NBT to the region through a structure block. */
  void restoreRegion(Region region, boolean entities, byte[] structure);

  /** The local player's full NBT as SNBT, or null when there is no local player to read. */
  String playerNbt();

  /** Merges captured player SNBT back; false when it could not be applied. */
  boolean restorePlayerNbt(String snbt);

  /** Every gamerule's textual value. */
  Map<String, String> gameRules();

  /** Sets one gamerule; false when the world refused it. */
  boolean setGameRule(String name, String value);

  /** World time of day, or null outside a world. */
  Long worldTime();

  /** Sets world time; false when this side does not own the world. */
  boolean setWorldTime(long ticks);

  /** Weather as clear/rain/thunder, or null outside a world. */
  String weather();

  /** Sets weather; false when this side does not own the world. */
  boolean setWeather(String weather);

  /** Lets the game run a few ticks so a restore is visible to the next read. */
  default void settle() {}
}
