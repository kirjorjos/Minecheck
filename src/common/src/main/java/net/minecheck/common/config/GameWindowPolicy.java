package net.minecheck.common.config;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The client window's run-level settings, answered at the one moment they are still useful and
 * remembered for the rest of the run.
 *
 * <p>The questions are asked from inside Minecraft's window constructor (see the loader mixins),
 * which runs <em>before</em> any mod entrypoint: on Fabric the client's window exists by the time
 * {@code onInitialize} is called, so {@link net.minecheck.common.bootstrap.MinecheckBootstrap}
 * cannot have set this yet. The file is therefore read here, directly, and cached — one run has one
 * answer, and the decision cannot change between the window being created and the bootstrap
 * running.
 *
 * <p><b>Visibility.</b> {@code viewWindow} in the config is the default. A launch override ({@code
 * MINECHECK_VISIBLE}, or the {@code minecheck.visible} system property) wins over the file for that
 * launch, including an explicit {@code false} that turns a config's {@code true} off. Without
 * either the window is hidden. A file that cannot be read leaves the window hidden: the default is
 * headless, and a broken config should not surprise someone with a window.
 *
 * <p><b>Profile.</b> The screenshot profile ({@code screenshotWidth}, {@code screenshotHeight},
 * {@code screenshotGuiScale}) is the fixed logical size of the client's render target on every run,
 * visible or hidden, so a capture never depends on the physical window size.
 */
public final class GameWindowPolicy {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  /** Environment variable and system property a launch can use to override visibility. */
  public static final String VISIBLE_ENV = "MINECHECK_VISIBLE";

  public static final String VISIBLE_PROPERTY = "minecheck.visible";

  /** The fixed logical render size and pinned GUI scale. */
  public record Profile(int width, int height, int guiScale) {}

  private static volatile Boolean decidedVisible;
  private static volatile Profile decidedProfile;

  private GameWindowPolicy() {}

  /**
   * Whether the client's normal window is shown in view-only mode for this run.
   *
   * @param loaderConfigDir the loader's config directory (the parent of {@code minecheck})
   */
  public static boolean visible(Path loaderConfigDir) {
    Boolean cached = decidedVisible;
    if (cached != null) {
      return cached;
    }
    synchronized (GameWindowPolicy.class) {
      if (decidedVisible != null) {
        return decidedVisible;
      }
      boolean configured = ConfigData.DEFAULT_VIEW_WINDOW;
      try {
        configured = new JsonConfigManager(loaderConfigDir).load().viewWindow();
      } catch (IOException | RuntimeException e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the config before the game window was created —"
                + " creating the window hidden",
            e);
        configured = false;
      }
      boolean visible = resolveVisible(configured, visibilityOverride());
      if (visible && !hasDisplay()) {
        LOG.warning(
            "Minecheck: viewWindow is on, but this machine has no display to show the window on"
                + " — continuing headlessly");
        visible = false;
      }
      LOG.info(
          visible
              ? "Minecheck: view-only game window enabled — showing the client's window"
                  + (displayCheckAvailable()
                      ? ""
                      : " (display availability is not checked before window creation on this platform)")
              : "Minecheck: view-only game window off — creating the client's window hidden");
      decidedVisible = visible;
      return visible;
    }
  }

  /**
   * The pure precedence rule: a launch override wins when it parses as a boolean, otherwise the
   * config's {@code viewWindow} decides. Exposed for tests without touching process-wide env.
   */
  public static boolean resolveVisible(boolean configured, String override) {
    if (override == null || override.trim().isEmpty()) {
      return configured;
    }
    String value = override.trim().toLowerCase(Locale.ROOT);
    if ("true".equals(value)) {
      return true;
    }
    if ("false".equals(value)) {
      return false;
    }
    LOG.warning(
        "Minecheck: ignoring invalid "
            + VISIBLE_ENV
            + " value \""
            + override
            + "\" (expected true or false)");
    return configured;
  }

  /** The launch override, environment first, then JVM system property, or {@code null}. */
  public static String visibilityOverride() {
    String env = System.getenv(VISIBLE_ENV);
    if (env != null && !env.trim().isEmpty()) {
      return env;
    }
    String prop = System.getProperty(VISIBLE_PROPERTY);
    if (prop != null && !prop.trim().isEmpty()) {
      return prop;
    }
    return null;
  }

  /**
   * Whether this platform exposes an environment check for display availability. Only Linux does;
   * macOS and Windows have no cheap pre-creation answer, so {@link #hasDisplay()} assumes a display
   * there and the log says so rather than promising a fallback it cannot perform.
   */
  public static boolean displayCheckAvailable() {
    return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux");
  }

  /** Whether this process has a display on which a GLFW/SDL window can exist. */
  public static boolean hasDisplay() {
    if (!displayCheckAvailable()) {
      return true;
    }
    return present(System.getenv("DISPLAY")) || present(System.getenv("WAYLAND_DISPLAY"));
  }

  private static boolean present(String value) {
    return value != null && !value.trim().isEmpty();
  }

  /**
   * The fixed logical render profile, read from {@code <loaderConfigDir>/minecheck/config.json} the
   * first time it is asked for. A missing or unreadable file falls back to the documented defaults.
   */
  public static Profile profile(Path loaderConfigDir) {
    Profile cached = decidedProfile;
    if (cached != null) {
      return cached;
    }
    synchronized (GameWindowPolicy.class) {
      if (decidedProfile != null) {
        return decidedProfile;
      }
      Profile profile =
          new Profile(
              ConfigData.DEFAULT_SCREENSHOT_WIDTH,
              ConfigData.DEFAULT_SCREENSHOT_HEIGHT,
              ConfigData.DEFAULT_SCREENSHOT_GUI_SCALE);
      try {
        ConfigData config = new JsonConfigManager(loaderConfigDir).load();
        profile =
            new Profile(
                config.screenshotWidth(), config.screenshotHeight(), config.screenshotGuiScale());
      } catch (IOException | RuntimeException e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the config for the render profile — using defaults",
            e);
      }
      decidedProfile = profile;
      return profile;
    }
  }

  /** Clears cached answers. For unit tests only. */
  public static void resetForTests() {
    synchronized (GameWindowPolicy.class) {
      decidedVisible = null;
      decidedProfile = null;
    }
  }
}
