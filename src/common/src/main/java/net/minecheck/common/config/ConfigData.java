package net.minecheck.common.config;

/**
 * Contents of config/minecheck/config.json.
 *
 * <p>The screenshot fields drive the deterministic capture profile ({@code
 * minecheck.captureScreenshot}): the window the client is pinned to, the GUI scale HUD geometry is
 * laid out at, the encode-time downscale, and whether chat may appear in a capture. They are
 * run-level on purpose — one run has one profile, otherwise a baseline has no fixed picture to
 * compare against.
 *
 * <p>Three more fields are about the client the run drives rather than about a script: {@code
 * hideGameWindow} keeps the game's own window from ever appearing (the default), {@code muteAudio}
 * keeps the sound engine from ever opening an audio device (also the default), and {@code
 * viewWindow} shows the instance's frames in a window of Minecheck's own instead.
 *
 * @param script single-phase boot script file name; empty = passive
 * @param coordinator optional coordinator file that declares the order of phases (long-lived
 *     session; wins over {@code script} when set)
 * @param failMode "exit" (default): stop client on script failure; "continue": log and keep going
 * @param defaultTimeout default timeout in seconds for waits/joins
 * @param screenshotWidth captured frame width in pixels (the client's window), 320–7680
 * @param screenshotHeight captured frame height in pixels, 240–4320
 * @param screenshotGuiScale pinned GUI scale, 1–4 (never auto, so HUD geometry is stable)
 * @param screenshotScale encode-time downscale, 0.25–1.0
 * @param screenshotChatVisible whether chat may appear in a capture (default: hidden)
 * @param viewWindow whether to open the run's window onto the client's frames, used when the game's
 *     own window is hidden (default: off)
 * @param progressBar whether the view window also paints the progress bossbar (default: on; no
 *     effect when {@code viewWindow} is off)
 * @param hideGameWindow whether to keep the game's own window from appearing at all (default: on)
 * @param muteAudio whether the sound engine may open an audio device at all (default: no)
 * @param ownTickClock whether scripts may hold, step and hand back the server's tick loop (default:
 *     no — a run that does not ask for it keeps vanilla's twenty ticks a second)
 */
public record ConfigData(
    String script,
    String coordinator,
    String failMode,
    int defaultTimeout,
    int screenshotWidth,
    int screenshotHeight,
    int screenshotGuiScale,
    double screenshotScale,
    boolean screenshotChatVisible,
    boolean viewWindow,
    boolean progressBar,
    boolean hideGameWindow,
    boolean muteAudio,
    boolean ownTickClock) {

  public static final int DEFAULT_SCREENSHOT_WIDTH = 854;

  public static final int DEFAULT_SCREENSHOT_HEIGHT = 480;

  public static final int DEFAULT_SCREENSHOT_GUI_SCALE = 2;

  public static final double DEFAULT_SCREENSHOT_SCALE = 1.0;

  public static final boolean DEFAULT_SCREENSHOT_CHAT_VISIBLE = false;

  public static final boolean DEFAULT_VIEW_WINDOW = false;

  public static final boolean DEFAULT_PROGRESS_BAR = true;

  public static final boolean DEFAULT_HIDE_GAME_WINDOW = true;

  public static final boolean DEFAULT_MUTE_AUDIO = true;

  /**
   * Off by default: owning the clock stops the server the script is playing on, which changes what
   * every other wait in the run means. A suite opts in when it wants the tick count, not the wall
   * clock, to decide what a capture contains.
   */
  public static final boolean DEFAULT_OWN_TICK_CLOCK = false;

  /** Every field of the capture profile and the client switches at their defaults. */
  public ConfigData(String script, String coordinator, String failMode, int defaultTimeout) {
    this(
        script,
        coordinator,
        failMode,
        defaultTimeout,
        DEFAULT_SCREENSHOT_WIDTH,
        DEFAULT_SCREENSHOT_HEIGHT,
        DEFAULT_SCREENSHOT_GUI_SCALE,
        DEFAULT_SCREENSHOT_SCALE,
        DEFAULT_SCREENSHOT_CHAT_VISIBLE,
        DEFAULT_VIEW_WINDOW,
        DEFAULT_PROGRESS_BAR,
        DEFAULT_HIDE_GAME_WINDOW,
        DEFAULT_MUTE_AUDIO,
        DEFAULT_OWN_TICK_CLOCK);
  }

  public static ConfigData defaults() {
    return new ConfigData("", null, "exit", 30);
  }

  public boolean exitOnFail() {
    return !"continue".equalsIgnoreCase(failMode);
  }

  public String entryScript() {
    return (coordinator != null && !coordinator.isBlank()) ? coordinator : script;
  }

  public boolean isCoordinator() {
    return coordinator != null && !coordinator.isBlank();
  }
}
