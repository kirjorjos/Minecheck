package net.minecheck.gradle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;

/**
 * Writes a run's mismatch manifest into the committed baseline trees (see {@link
 * ScreenshotBaselineSync} for the decisions).
 *
 * <p>This is the step the post-merge chore performs, as a task rather than as bash in a generated
 * workflow: the pictures a run reported divergent are exactly what the merged branch has to carry,
 * and running it here is what lets a pull request leave the branch it merges into already settled
 * instead of comparing the next one against pictures that base no longer produces.
 */
public abstract class MinecheckScreenshotSync extends DefaultTask {

  /**
   * The manifest report mode wrote: {@code {"path":…,"class":…,"node":…}} per line, with the node
   * added by the matrix because the pictures alone do not say which artifact to fetch them from.
   */
  @Internal
  public abstract RegularFileProperty getManifestFile();

  /**
   * The downloaded capture artifacts, one directory per node, each holding a {@code screenshots/}
   * directory with the run's PNGs and its {@code profile.json}.
   */
  @Internal
  public abstract DirectoryProperty getCapturesRoot();

  @TaskAction
  public void sync() {
    if (!getManifestFile().isPresent()) {
      throw new GradleException(
          "Minecheck: -Pminecheck.screenshots.manifest=<file> names no manifest to apply");
    }
    Path manifest = getManifestFile().get().getAsFile().toPath();
    if (!Files.isRegularFile(manifest)) {
      throw new GradleException("Minecheck: the mismatch manifest " + manifest + " does not exist");
    }
    Path captures =
        getCapturesRoot().isPresent()
            ? getCapturesRoot().get().getAsFile().toPath()
            : getProject()
                .getLayout()
                .getBuildDirectory()
                .dir("minecheck/captures")
                .get()
                .getAsFile()
                .toPath();

    getLogger()
        .lifecycle(
            "Minecheck: applying {} to the committed baselines (captures from {})",
            manifest,
            captures);

    ScreenshotBaselineSync.Result result;
    try {
      result =
          ScreenshotBaselineSync.apply(getProject().getProjectDir().toPath(), captures, manifest);
    } catch (IOException e) {
      throw new GradleException("Minecheck: could not apply the mismatch manifest " + manifest, e);
    }

    for (String skipped : result.skipped()) {
      getLogger().warn("Minecheck: not synced — {}", skipped);
    }
    for (String removed : result.removed()) {
      getLogger().lifecycle("Minecheck: removed baseline {}", removed);
    }
    for (String written : result.written()) {
      getLogger().lifecycle("Minecheck: wrote baseline {}", written);
    }
    getLogger()
        .lifecycle(
            "Minecheck: {} baseline(s) written, {} removed, {} already matched",
            result.written().size(),
            result.removed().size(),
            result.unchanged().size());
    if (!result.changed()) {
      getLogger()
          .lifecycle("Minecheck: the committed pictures already match the run — nothing to sync");
    }
  }
}
