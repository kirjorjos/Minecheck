package net.minecheck.gradle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/**
 * Verifies one loader's screenshot captures against its baseline tree, byte for byte (see {@link
 * ScreenshotBaselines} for why pixels can be compared exactly).
 *
 * <p>Runs after the loader's {@code run*Shots} lifecycle task, which writes the PNGs. The verdict
 * is the {@link ScreenshotBaselines comparison}; this class is only the Gradle surface around it.
 *
 * <p><b>Which tree is compared against</b> is the point of {@link #getCiMode()}: locally a capture
 * is compared against {@code tests/local-baselines/<loader>/} (git-ignored scratch generated on
 * this machine), in CI against {@code tests/baselines/<loader>/} (the committed pictures generated
 * by the pinned CI image). Comparing a local capture against CI's pictures would only ever report
 * "different GPU", which says nothing about the code under test.
 *
 * <p>{@code -Pminecheck.screenshots.update=true} rewrites the active tree instead of comparing —
 * the re-baseline path. A missing baseline is written and still fails, so a new capture cannot slip
 * into the tree as a silent pass.
 */
public abstract class MinecheckScreenshotBaselines extends DefaultTask {

  /** Loader name used in messages and as the baseline subdirectory: fabric, forge, quilt. */
  @Input
  public abstract Property<String> getLoader();

  /**
   * The node's Minecraft version. With {@link #getLoader()} it names the tree this run compares
   * against: the baselines are per version (a 1.8 frame is not a 1.21 frame) and per loader, so the
   * path is built from the two rather than from one tests root shared with the scripts.
   */
  @Input
  public abstract Property<String> getMinecraftVersion();

  /** The run's {@code screenshots/} directory (captures written by the client). */
  @Internal
  public abstract DirectoryProperty getCapturesDir();

  /** The committed baseline tree ({@code tests/baselines}); each loader has a subdirectory. */
  @Internal
  public abstract DirectoryProperty getBaselinesDir();

  /** The local scratch tree ({@code tests/local-baselines}), used when not in CI mode. */
  @Internal
  public abstract DirectoryProperty getLocalBaselinesDir();

  /** True ⇒ compare against the committed tree; false ⇒ against the local scratch tree. */
  @Input
  public abstract Property<Boolean> getCiMode();

  /** True ⇒ write every actual over the active baseline instead of comparing. */
  @Input
  @Optional
  public abstract Property<Boolean> getUpdate();

  /**
   * True ⇒ compare and *report* but never fail on a mismatch or a missing baseline.
   *
   * <p>This is step 1 of the baseline flow, on every gated run: a PR compares its own captures
   * against the base branch's pictures and a push against the branch's own committed tree, and a
   * difference there is expected — it is what the run reports and what the post-merge chore then
   * regenerates. The gate that is actually enforced is determinism (the same code capturing twice),
   * which the workflow runs as step 2, against exactly these divergent captures.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getReport();

  /**
   * When set, the tree to compare against, replacing the CI/local baseline resolution.
   *
   * <p>Used by the determinism pass, which points this at the first pass's captures: comparing a
   * run against its own pictures says whether the client renders deterministically, independent of
   * what the base branch has committed.
   */
  @Internal
  public abstract DirectoryProperty getCompareDir();

  /**
   * Where report mode writes the baselines a run diverged from, one committed baseline path per
   * line. The pull-request workflow concatenates these into the list the comment job posts and the
   * post-merge chore regenerates.
   */
  @Internal
  public abstract RegularFileProperty getReportFile();

  /**
   * The mismatch manifest: one JSON object per line, {@code {"path":"<baseline root>/<loader>/…",
   * "class":"addition"|"change"|"deletion"}}.
   *
   * <p>Report mode writes it; the determinism pass reads it. The classes are what make the second
   * pass a verdict: an addition or change must reproduce byte for byte, a deletion must stay
   * absent. Without it a deletion is indistinguishable from a capture that vanished.
   */
  @Internal
  public abstract RegularFileProperty getManifestFile();

  /**
   * When set, a file naming the captures to compare — one committed baseline path or {@code
   * <loader>/<file>} per line. Anything else the run captured is counted but ignored.
   *
   * <p>Used by the determinism pass, which reruns a suite and compares only the captures the first
   * pass found divergent: those are the pictures whose reproducibility decides the check. Absent,
   * but with a comparison tree and a manifest, the manifest's captures are the list.
   */
  @Internal
  public abstract RegularFileProperty getOnly();

  /**
   * The captures, as a file tree rather than a directory property, so a run that produced nothing
   * is reported by this task ("no captures") instead of failing Gradle's input validation.
   */
  @InputFiles
  @PathSensitive(PathSensitivity.RELATIVE)
  public FileCollection getCaptureFiles() {
    return getProject().fileTree(getCapturesDir());
  }

  /**
   * Both baseline trees are inputs: a changed (or newly committed) baseline must re-run the verdict
   * even when the capture code did not change.
   */
  @InputFiles
  @PathSensitive(PathSensitivity.RELATIVE)
  public FileCollection getBaselineFiles() {
    return getProject()
        .fileTree(getBaselinesDir())
        .plus(getProject().fileTree(getLocalBaselinesDir()));
  }

  /** The baseline root's repository-relative path when the task's tree is not under the project. */
  private static final String DEFAULT_BASELINE_PREFIX = "tests/baselines";

  /**
   * The committed baseline root as a repository-relative path: {@code tests/baselines} for the
   * checkout's own tree, {@code versions/tests/1.20.1/baselines} for a node of the single tree.
   *
   * <p>Taken from {@link #getBaselinesDir()} instead of spelled out, because these are the paths
   * the post-merge chore writes back: a node whose baselines live under {@code versions/tests/<mc>}
   * has to name that tree, or the chore would write its captures over another version's pictures.
   */
  String baselinePrefix() {
    Path project = getProject().getProjectDir().toPath().toAbsolutePath().normalize();
    Path baselines = getBaselinesDir().get().getAsFile().toPath().toAbsolutePath().normalize();
    Path relative;
    try {
      relative = project.relativize(baselines);
    } catch (IllegalArgumentException e) {
      return DEFAULT_BASELINE_PREFIX;
    }
    if (relative.isAbsolute() || relative.startsWith("..")) {
      return DEFAULT_BASELINE_PREFIX;
    }
    return relative.toString().replace(java.io.File.separatorChar, '/');
  }

  @TaskAction
  public void compareScreenshots() {
    String loader = getLoader().get();
    Path captures = getCapturesDir().get().getAsFile().toPath();
    Path active = activeBaselineDirectory(loader);
    boolean update = getUpdate().getOrElse(false);
    Set<String> only = readOnlyList();

    getLogger()
        .lifecycle(
            "Minecheck: verifying {} {} screenshots against {}{}",
            getMinecraftVersion().get(),
            loader,
            active,
            update
                ? " (update mode: writing instead of comparing)"
                : only.isEmpty()
                    ? ""
                    : " (only the " + only.size() + " capture(s) the first pass named)");

    java.util.Map<String, String> classes = readManifest();
    boolean report = getReport().getOrElse(false);

    ScreenshotBaselines.Result result;
    try {
      // A report pass names what differs; it never leaves a baseline it has not confirmed in the
      // tree it compared against, because the write would outlive the verdict either way.
      result =
          ScreenshotBaselines.compare(loader, captures, active, update, only, classes, !report);
    } catch (IOException e) {
      throw new GradleException("Minecheck: could not compare the " + loader + " screenshots", e);
    }

    for (String skipped : result.skipped()) {
      getLogger().lifecycle("Minecheck: {} is an ad-hoc capture — not compared", skipped);
    }
    for (String written : result.written()) {
      getLogger().lifecycle("Minecheck: wrote baseline {}", written);
    }
    for (String tolerated : result.tolerated()) {
      getLogger().lifecycle("Minecheck: {} is within tolerance", tolerated);
    }
    for (String unused : result.unused()) {
      getLogger().warn("Minecheck: baseline {} matches no capture in this run", unused);
    }
    if (!result.filtered().isEmpty()) {
      getLogger()
          .lifecycle(
              "Minecheck: {} {} capture(s) are not named by the rerun list — not compared",
              result.filtered().size(),
              loader);
    }

    if (result.total() == 0 && !result.failed()) {
      throw new GradleException(
          "Minecheck: the "
              + loader
              + " screenshots run produced no captures in "
              + captures
              + " — the script did not call captureScreenshot");
    }
    if (result.failed()) {
      String message =
          "Minecheck screenshot baselines FAILED ("
              + loader
              + "):\n\n"
              + String.join("\n\n", result.failures())
              + "\n";
      if (!report) {
        throw new GradleException(message);
      }
      // Report mode: the divergence is the PR's finding, not its failure. Same text, printed
      // where the workflow and the comment job can pick it up, plus the paths on their own.
      getLogger().warn(message);
      getLogger()
          .lifecycle(
              "Minecheck: {} of {} {} capture(s) differ from the compared tree{}",
              result.failures().size(),
              result.total(),
              loader,
              REPORT_HINT);
    }
    if (report) {
      // Written whether or not the comparison failed. A baseline no capture produced is
      // deliberately a warning (a suite may cover only part of a tree), yet its `deletion` entry
      // is the only thing that tells the post-merge chore to `git rm` the file. Gating these
      // writes on `failed()` left exactly those entries unwritten: a branch that dropped a scene
      // reported the deletion in its comment and kept the picture for ever.
      writeReport(result.failures(), active);
      writeManifest(result, active);
    }
    getLogger()
        .lifecycle(
            "Minecheck: {} of {} {} capture(s) match their baseline (byte for byte)",
            result.matched().size(),
            result.total(),
            loader);
  }

  /**
   * The capture names to compare, from {@link #getOnly()}; empty means every capture. Both the
   * {@code tests/baselines/<loader>/<file>} and the {@code <loader>/<file>} spelling are accepted —
   * {@link ScreenshotBaselines#compare} normalizes them, and drops anything that is not a baseline
   * path, so a list meant for a verdict never becomes a file operation.
   */
  private Set<String> readOnlyList() {
    if (!getOnly().isPresent()) {
      // A comparison tree and a manifest are the second pass of a two-pass run: the manifest
      // already names the captures the first pass found divergent, and comparing exactly those is
      // what makes the rerun a verdict. Deriving the list here is what keeps the caller from
      // re-deriving renderer paths by hand - in bash, and in a second place that can drift.
      if (getCompareDir().isPresent() && getManifestFile().isPresent()) {
        Set<String> labels = new TreeSet<>(readManifest().keySet());
        getLogger()
            .lifecycle("Minecheck: comparing the {} capture(s) the manifest names", labels.size());
        return labels;
      }
      return Set.of();
    }
    Path file = getOnly().get().getAsFile().toPath();
    Set<String> labels = new TreeSet<>();
    List<String> lines;
    try {
      lines = Files.readAllLines(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new GradleException(
          "Minecheck: could not read the screenshot comparison list " + file, e);
    }
    for (String line : lines) {
      if (!line.isBlank()) {
        labels.add(line.trim());
      }
    }
    return labels;
  }

  /**
   * An explicit comparison tree, else {@code <baselines>/<loader>} in CI, the local tree otherwise.
   */
  private Path activeBaselineDirectory(String loader) {
    if (getCompareDir().isPresent()) {
      return getCompareDir().get().getAsFile().toPath().resolve(loader);
    }
    boolean ci = getCiMode().getOrElse(false);
    Path root = (ci ? getBaselinesDir() : getLocalBaselinesDir()).get().getAsFile().toPath();
    return root.resolve(loader);
  }

  /** The suffix report mode adds after a divergence count, naming what happens to them. */
  private static final String REPORT_HINT =
      "; they are regenerated on the base branch after the merge";

  /**
   * Writes the baseline paths behind report-mode failures ({@code <baseline
   * root>/<loader>/<file>}), taken from each failure's first line — the comparator starts every
   * block with the label it is about. Anything unparseable is skipped: this list drives a comment
   * and a regeneration, so a missing entry degrades to "not reported", never to a wrong file.
   */
  private void writeReport(List<String> failures, Path active) {
    if (getReportFile().isPresent()) {
      Path file = getReportFile().get().getAsFile().toPath();
      List<String> paths = divergedBaselines(failures, baselinePrefix());
      if (paths.isEmpty()
          && failures.stream().anyMatch(f -> f.startsWith("capture profile changed"))) {
        // A changed profile says every picture of this loader is stale — the failure names no
        // single file, so the whole loader's set is what the comment and the chore have to name.
        paths = allBaselines(active, baselinePrefix());
      }
      try {
        Files.createDirectories(file.getParent());
        Files.write(file, paths);
      } catch (IOException e) {
        throw new GradleException("Minecheck: could not write the screenshot report " + file, e);
      }
    }
  }

  /**
   * Writes the mismatch classes the determinism pass and the post-merge chore read: one JSON line
   * per mismatch, {@code <baseline root>/<loader>/<file>.png} plus {@code addition}, {@code change}
   * or {@code deletion}.
   *
   * <p>A missing baseline is an addition, a differing picture is a change, and a baseline no
   * capture produced is a deletion. The three are deliberately kept apart: the rerun's verdict
   * depends on which one it is looking at, and a deletion is what the chore removes from the
   * committed tree after the merge.
   */
  private void writeManifest(ScreenshotBaselines.Result result, Path active) {
    if (!getManifestFile().isPresent()) {
      return;
    }
    Path file = getManifestFile().get().getAsFile().toPath();
    java.util.Map<String, String> kinds = new java.util.TreeMap<>();
    for (String failure : result.failures()) {
      boolean addition = failure.startsWith("no baseline for ");
      for (String path : divergedBaselines(List.of(failure), baselinePrefix())) {
        kinds.put(path, addition ? "addition" : "change");
      }
    }
    if (kinds.isEmpty()
        && result.failures().stream().anyMatch(f -> f.startsWith("capture profile changed"))) {
      for (String path : allBaselines(active, baselinePrefix())) {
        kinds.put(path, "change");
      }
    }
    for (String unused : result.unused()) {
      kinds.put(baselinePrefix() + "/" + unused, "deletion");
    }
    List<String> lines = new ArrayList<>();
    for (java.util.Map.Entry<String, String> entry : kinds.entrySet()) {
      lines.add("{\"path\":\"" + entry.getKey() + "\",\"class\":\"" + entry.getValue() + "\"}");
    }
    try {
      Files.createDirectories(file.getParent());
      Files.write(file, lines);
    } catch (IOException e) {
      throw new GradleException("Minecheck: could not write the screenshot manifest " + file, e);
    }
  }

  /**
   * The classes a previous pass recorded, keyed by {@code <loader>/<file>.png}. Absent or
   * unreadable manifest ⇒ empty, which makes the pass behave like a plain comparison.
   */
  private java.util.Map<String, String> readManifest() {
    if (!getManifestFile().isPresent()) {
      return java.util.Map.of();
    }
    Path file = getManifestFile().get().getAsFile().toPath();
    if (!Files.isRegularFile(file)) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> classes = new java.util.HashMap<>();
    java.util.regex.Pattern pathPattern =
        java.util.regex.Pattern.compile("\"path\"\\s*:\\s*\"([^\"]+)\"");
    java.util.regex.Pattern classPattern =
        java.util.regex.Pattern.compile("\"class\"\\s*:\\s*\"([^\"]+)\"");
    List<String> lines;
    try {
      lines = Files.readAllLines(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new GradleException("Minecheck: could not read the screenshot manifest " + file, e);
    }
    for (String line : lines) {
      java.util.regex.Matcher path = pathPattern.matcher(line);
      java.util.regex.Matcher kind = classPattern.matcher(line);
      if (!path.find() || !kind.find()) {
        continue;
      }
      String label = path.group(1);
      for (String prefix : List.of(baselinePrefix() + "/", DEFAULT_BASELINE_PREFIX + "/")) {
        if (label.startsWith(prefix)) {
          label = label.substring(prefix.length());
          break;
        }
      }
      classes.put(label, kind.group(1));
    }
    return classes;
  }

  /**
   * Every committed baseline in a baseline directory, sorted: {@code <root>/<loader>/<png>} where
   * {@code root} is the tree the task compares against ({@code tests/baselines}, or a node's {@code
   * versions/tests/<mc>/baselines}).
   */
  static List<String> allBaselines(Path activeDir, String root) {
    List<String> paths = new ArrayList<>();
    String loader = activeDir.getFileName().toString();
    try (java.util.stream.Stream<Path> files = Files.list(activeDir)) {
      files
          .filter(p -> p.getFileName().toString().endsWith(".png"))
          .forEach(p -> paths.add(root + "/" + loader + "/" + p.getFileName()));
    } catch (IOException e) {
      return paths;
    }
    java.util.Collections.sort(paths);
    return paths;
  }

  /** The committed baseline paths named by a comparison's failure blocks, deduplicated. */
  static List<String> divergedBaselines(List<String> failures, String root) {
    List<String> paths = new ArrayList<>();
    for (String failure : failures) {
      String first = failure.split("\n", 2)[0];
      String label = first.replaceFirst("^(no baseline for |screenshot mismatch: )", "").trim();
      String token = label.split(" ", 2)[0];
      if (!token.endsWith(".png")) {
        continue;
      }
      String path = root + "/" + token;
      if (!paths.contains(path)) {
        paths.add(path);
      }
    }
    java.util.Collections.sort(paths);
    return paths;
  }
}
