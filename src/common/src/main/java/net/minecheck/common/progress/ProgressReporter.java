package net.minecheck.common.progress;

import java.util.logging.Logger;
import net.minecheck.platform.api.ProgressSnapshot;
import net.minecheck.platform.api.ViewWindow;

/**
 * Fans a progress sample out to the view window and the log.
 *
 * <p>Log lines exist even when a window is open: a CI transcript is the only record a later reader
 * has, and the window is a convenience. The reporter keeps the last logged event so a repaint never
 * duplicates a line.
 */
public final class ProgressReporter implements ProgressListener {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private final ViewWindow window;
  private String lastKey;

  public ProgressReporter(ViewWindow window) {
    this.window = window;
  }

  @Override
  public void onProgress(ProgressSnapshot snapshot) {
    ViewWindow current = window;
    if (current != null) {
      current.setProgress(snapshot);
    }
    String key =
        snapshot.kind()
            + "|"
            + snapshot.setup()
            + "|"
            + snapshot.testName()
            + "|"
            + snapshot.testIndex()
            + "|"
            + snapshot.phaseName()
            + "|"
            + snapshot.phaseIndex()
            + "|"
            + snapshot.message();
    if (key.equals(lastKey)) {
      return;
    }
    lastKey = key;
    log(snapshot);
  }

  private static void log(ProgressSnapshot snapshot) {
    String test =
        snapshot.setup()
            ? "setup " + snapshot.testName()
            : snapshot.testTotal() > 0
                ? "test "
                    + snapshot.testIndex()
                    + "/"
                    + snapshot.testTotal()
                    + " "
                    + snapshot.testName()
                : "test " + snapshot.testName();
    String phase =
        snapshot.phaseName() == null
            ? ""
            : snapshot.phaseTotal() > 0
                ? " phase "
                    + snapshot.phaseIndex()
                    + "/"
                    + snapshot.phaseTotal()
                    + " "
                    + snapshot.phaseName()
                : " phase " + snapshot.phaseName();
    switch (snapshot.kind()) {
      case RUNNING -> LOG.info("[minecheck] " + test + phase);
      case FAILED ->
          LOG.severe(
              "[minecheck] "
                  + test
                  + phase
                  + ": FAILED"
                  + (snapshot.message() == null ? "" : ": " + snapshot.message()));
      case DONE -> LOG.info("[minecheck] " + test + ": done");
      case IDLE -> LOG.info("[minecheck] waiting for the first test");
    }
  }
}
