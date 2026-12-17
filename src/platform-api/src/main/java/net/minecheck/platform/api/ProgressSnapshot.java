package net.minecheck.platform.api;

/**
 * One sample of a run's progress, handed to the game-window progress overlay and the progress log.
 *
 * <p>The fill is computed at paint time rather than baked in: a phase declares how long it expects
 * to take, so the bar moves continuously between two events without the engine having to tick it. A
 * failed sample freezes the fraction where the failure happened.
 *
 * @param kind what the run is doing
 * @param setup true for a setup script, false for a test
 * @param testName the current test or setup name
 * @param testIndex 1-based test position, or 0 outside a test
 * @param testTotal number of tests in the plan, or 0 when unknown
 * @param phaseName the current phase, or null
 * @param phaseIndex 1-based phase position, or 0
 * @param phaseTotal number of phases in the current script, or 0 when no manifest
 * @param phaseStartedAtMillis wall-clock start of the current phase
 * @param phaseExpectedSeconds declared duration of the current phase, or 0
 * @param frozenFraction the fill to show on a failed sample
 * @param message the failure message, or null
 */
public record ProgressSnapshot(
    Kind kind,
    boolean setup,
    String testName,
    int testIndex,
    int testTotal,
    String phaseName,
    int phaseIndex,
    int phaseTotal,
    long phaseStartedAtMillis,
    double phaseExpectedSeconds,
    double frozenFraction,
    String message) {

  public enum Kind {
    IDLE,
    RUNNING,
    FAILED,
    DONE
  }

  public static ProgressSnapshot idle() {
    return new ProgressSnapshot(Kind.IDLE, false, null, 0, 0, null, 0, 0, 0L, 0, 0, null);
  }

  /**
   * The fraction to paint now. While a phase is running it advances linearly over the declared
   * duration; a failed sample returns the frozen fraction, and a completed run returns 1.
   */
  public double fraction(long nowMillis) {
    if (kind == Kind.FAILED) {
      return clamp(frozenFraction);
    }
    if (kind == Kind.DONE) {
      return 1;
    }
    if (phaseTotal <= 0 || phaseIndex <= 0) {
      return 0;
    }
    double within = 0;
    if (phaseExpectedSeconds > 0 && phaseStartedAtMillis > 0) {
      within = (nowMillis - phaseStartedAtMillis) / (phaseExpectedSeconds * 1000.0);
    }
    within = clamp(within);
    return clamp((phaseIndex - 1 + within) / phaseTotal);
  }

  private static double clamp(double value) {
    return value < 0 ? 0 : Math.min(value, 1);
  }
}
