package net.minecheck.gradle;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * What one side's logs say about the shape that side ran in: the client ran its script as a client,
 * and either it hosted the world itself or a dedicated server ran beside it.
 *
 * <p>A suite's client script is the same script in both shapes — that is the point of the split,
 * and of {@code minecheck.isIntegratedServer()} existing for the rare script that differs — so the
 * client log cannot by itself say which one it was. What can is the other half: a run with an
 * integrated server wrote nothing to the dedicated run dir, while a run against a dedicated server
 * has a server log whose script started on the server side.
 *
 * <p>"Nothing was written while this client ran" is decided by modification time, not by the server
 * dir being empty: run dirs survive between builds on a developer's machine, so an old dedicated
 * run's log must not make a fresh integrated run fail. Nothing is deleted for the check, either —
 * the logs it reads are the ones a person reads after a failed run.
 *
 * <p>Deliberately a plain class rather than logic inside the task: a Gradle task needs a project
 * and two game launches to run, so the reading has to be reachable from a unit test.
 */
public final class SuitePath {

  /** The mod's script start line with the side it reports: "(client)" or "(dedicated server)". */
  private static final Pattern SCRIPT_STARTED =
      Pattern.compile("Minecheck script started: [^\\n]* \\((client|dedicated server)\\)");

  private SuitePath() {}

  /**
   * Why the logs do not show the shape this side claims, or {@code null} when they do.
   *
   * @param clientLog the harness's capture of the client process for this side
   * @param serverLogs the dedicated run dir's {@code logs/}, which may not exist
   * @param dedicated true when the side launches a dedicated server, false when the client hosts
   *     the world
   */
  public static String mismatch(Path clientLog, Path serverLogs, boolean dedicated) {
    String clientSide = lastStart(clientLog);
    if (clientSide == null) {
      return "the client log "
          + clientLog
          + " has no script start line — the client never ran a script";
    }
    if (!"client".equals(clientSide)) {
      return "the client log " + clientLog + " shows a " + clientSide + " script, not a client one";
    }
    if (!dedicated) {
      Path written = writtenWhile(clientLog, serverLogs);
      if (written != null) {
        return "the client hosted the world, but "
            + written
            + " was written to the server run dir while it ran — a dedicated server launched";
      }
      return null;
    }
    Path serverLog = serverLogs.resolve("server.log");
    String serverSide = lastStart(serverLog);
    if (serverSide == null) {
      return "the client ran against a dedicated server, but "
          + serverLog
          + " has no script start line — no server script ran";
    }
    if (!"dedicated server".equals(serverSide)) {
      return "the server log " + serverLog + " shows a " + serverSide + " script, not a server one";
    }
    return null;
  }

  /** A file in the dedicated run dir's logs that was written no earlier than {@code clientLog}. */
  private static Path writtenWhile(Path clientLog, Path serverLogs) {
    if (!Files.isDirectory(serverLogs)) {
      return null;
    }
    long since = modified(clientLog);
    try (Stream<Path> files = Files.list(serverLogs)) {
      Optional<Path> newest =
          files
              .filter(Files::isRegularFile)
              .filter(file -> modified(file) >= since)
              .max(Comparator.comparingLong(SuitePath::modified));
      return newest.orElse(null);
    } catch (IOException e) {
      throw new UncheckedIOException("cannot list the server logs in " + serverLogs, e);
    }
  }

  /** The side the last script started with, or {@code null} when the log records none. */
  private static String lastStart(Path log) {
    Matcher matcher = SCRIPT_STARTED.matcher(read(log));
    String side = null;
    while (matcher.find()) {
      side = matcher.group(1);
    }
    return side;
  }

  private static String read(Path file) {
    try {
      return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
    } catch (IOException e) {
      throw new UncheckedIOException("cannot read " + file, e);
    }
  }

  private static long modified(Path file) {
    try {
      return Files.getLastModifiedTime(file).toMillis();
    } catch (IOException e) {
      throw new UncheckedIOException("cannot read the timestamp of " + file, e);
    }
  }
}
