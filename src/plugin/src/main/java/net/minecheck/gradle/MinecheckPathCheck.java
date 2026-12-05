package net.minecheck.gradle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/**
 * The meta test of the lifecycle split: reads the logs one side of a node's suites left behind and
 * asserts the shape they ran in (see {@link SuitePath}).
 *
 * <p>It is wired onto the `test:` aliases rather than typed by anyone. A general alias runs both
 * sides in series and so verifies both shapes — the client-side suites ran with the client hosting
 * the world, the server-side suites launched a dedicated server and ran a script on it — while a
 * {@code -client} or {@code -server} alias verifies only the side it names. That is also why the
 * checks hang off the alias and not the suites: the classes of run differ per alias, and the
 * question "did both branches of the split actually run" is only answerable for the general one.
 */
public abstract class MinecheckPathCheck extends DefaultTask {

  /** True when the side launches a dedicated server; false when the client hosts the world. */
  @Input
  public abstract Property<Boolean> getDedicated();

  /** The harness's own capture of the client process for the side. */
  @InputFile
  @PathSensitive(PathSensitivity.RELATIVE)
  public abstract RegularFileProperty getClientLog();

  /**
   * The dedicated run dir's {@code logs/}, which may not exist yet.
   *
   * <p>An internal detail rather than an input: the check is up to date when the client log it
   * reads has not changed, and every server-side write happens after a client launch that does
   * change it. Declaring the directory would only make Gradle refuse to snapshot a run dir that is
   * not there.
   */
  @Internal
  public abstract DirectoryProperty getServerLogs();

  /** Records which shape the logs showed; also what makes an unchanged run skip the check. */
  @OutputFile
  public abstract RegularFileProperty getReport();

  @TaskAction
  public void check() {
    Path clientLog = getClientLog().get().getAsFile().toPath();
    Path serverLogs = getServerLogs().get().getAsFile().toPath();
    boolean dedicated = getDedicated().get();
    String mismatch = SuitePath.mismatch(clientLog, serverLogs, dedicated);
    if (mismatch != null) {
      throw new GradleException(
          "Minecheck shape check FAILED ("
              + getName()
              + "): "
              + mismatch
              + " — this build asked for "
              + (dedicated ? "a dedicated server" : "an integrated client"));
    }
    String shape = dedicated ? "client + dedicated server" : "integrated client";
    Path report = getReport().get().getAsFile().toPath();
    try {
      Files.createDirectories(report.getParent());
      Files.writeString(report, shape + "\n", StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new GradleException("Minecheck: could not write the shape report " + report, e);
    }
    getLogger().lifecycle("Minecheck: {} verified the {} shape", getName(), shape);
  }
}
