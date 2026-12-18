package net.minecheck.platform.api;

/**
 * The latest progress sample a client platform was handed, read by the game-window overlay.
 *
 * <p>Lives in the dependency-free platform API so both the script side (which publishes samples)
 * and a loader's GL present hook (which paints them) can see the same value without either owning
 * the other. The value is null while {@code progressBar} is off or before the run starts.
 */
public final class ProgressState {

  private static volatile ProgressSnapshot current;

  private ProgressState() {}

  public static void set(ProgressSnapshot snapshot) {
    current = snapshot;
  }

  public static ProgressSnapshot current() {
    return current;
  }

  public static void clear() {
    current = null;
  }
}
