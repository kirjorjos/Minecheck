package net.minecheck.gradle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Applies a run's mismatch manifest to the committed baseline trees: the pictures a run reported
 * divergent are the ones the branch has to carry, so writing them is what turns a report into a
 * reviewable commit.
 *
 * <p>This is the part of the baseline flow that decides what is written, kept free of Gradle so it
 * can be tested with three temp directories instead of a game boot; {@link MinecheckScreenshotSync}
 * is only the task wrapper around it.
 *
 * <p><b>Why it is here and not in the workflow.</b> The same step exists as bash in the generated
 * post-merge chore, which spells the tree layout out itself: {@code tests/baselines} plus one
 * {@code versions/tests/<mc>/baselines} per version. {@link
 * MinecheckScreenshotBaselines#baselinePrefix()} already builds that path from the loader and the
 * Minecraft version, so the rule lived twice, and a chore that resolved the version root as a
 * listing of itself wrote {@code versions/tests/versions/tests/baselines} and pushed nothing. Here
 * the tool that produced the report also applies it, and a pull request can apply it before it
 * merges instead of leaving its base stale until a run after the merge notices.
 *
 * <p>Semantics, one manifest line at a time ({@code {"path":…,"class":…,"node":…}}):
 *
 * <ul>
 *   <li>{@code addition}, {@code change} ⇒ the picture is copied from {@code <captures>/<node>/
 *       screenshots/} over the committed one;
 *   <li>{@code deletion} ⇒ the committed picture is removed;
 *   <li>any other path shape ⇒ nothing is touched; the manifest arrives from a run's artifact, so
 *       the target is checked against the two committed shapes rather than trusted;
 *   <li>the node's {@code profile.json} is copied beside every tree its pictures were written to.
 * </ul>
 */
public final class ScreenshotBaselineSync {

  /** The capture profile a baseline set was generated with; one per tree, not per picture. */
  public static final String PROFILE_FILE = "profile.json";

  /**
   * The only paths a manifest may name: the root tree, or one version's tree, then a loader, then a
   * picture. A loader id is lowercase, digits and dashes; a Minecraft version is digits and dots.
   */
  private static final Pattern BASELINE_PATH =
      Pattern.compile(
          "^(?:tests/baselines|versions/tests/[0-9][0-9.]*/baselines)/"
              + "[a-z0-9][a-z0-9-]*/[^/]+\\.png$");

  private static final Pattern PATH_FIELD = Pattern.compile("\"path\"\\s*:\\s*\"([^\"]+)\"");
  private static final Pattern CLASS_FIELD = Pattern.compile("\"class\"\\s*:\\s*\"([^\"]+)\"");
  private static final Pattern NODE_FIELD = Pattern.compile("\"node\"\\s*:\\s*\"([^\"]*)\"");

  private ScreenshotBaselineSync() {}

  /** What one apply did; {@link #changed()} says whether the tree needs a commit. */
  public record Result(
      List<String> written, List<String> removed, List<String> unchanged, List<String> skipped) {

    public boolean changed() {
      return !written.isEmpty() || !removed.isEmpty();
    }
  }

  /**
   * Applies every entry of {@code manifestFile} under {@code root} (the checkout), taking pictures
   * from {@code capturesRoot}, which holds one directory per node as its artifact names it.
   *
   * <p>Paths are validated before anything is written, so a malformed entry is a {@code skipped}
   * message rather than a file operation somewhere else in the checkout.
   */
  public static Result apply(Path root, Path capturesRoot, Path manifestFile) throws IOException {
    Path checkout = root.toAbsolutePath().normalize();
    Path captures = capturesRoot.toAbsolutePath().normalize();
    List<String> written = new ArrayList<>();
    List<String> removed = new ArrayList<>();
    List<String> unchanged = new ArrayList<>();
    List<String> skipped = new ArrayList<>();
    // A tree, not a picture, is what a profile describes: each node's artifact carries the profile
    // its captures were made with, and it belongs in every baseline tree those captures went to.
    Map<String, Set<Path>> trees = new LinkedHashMap<>();

    for (String line : Files.readAllLines(manifestFile, StandardCharsets.UTF_8)) {
      if (line.isBlank()) {
        continue;
      }
      String path = field(PATH_FIELD, line);
      String kind = field(CLASS_FIELD, line);
      String node = field(NODE_FIELD, line);
      if (path == null || kind == null) {
        skipped.add("unreadable manifest line: " + line);
        continue;
      }
      if (!BASELINE_PATH.matcher(path).matches()) {
        skipped.add(path + " is not a baseline path — nothing was written");
        continue;
      }
      Path target = checkout.resolve(path);
      switch (kind) {
        case "deletion" -> {
          if (Files.deleteIfExists(target)) {
            removed.add(path);
          } else {
            unchanged.add(path);
          }
        }
        case "addition", "change" -> {
          if (node == null || node.isBlank()) {
            skipped.add(path + " names no capture leg, so its picture cannot be fetched");
            continue;
          }
          String name = target.getFileName().toString();
          Path source = capture(captures, node, name);
          if (source == null) {
            skipped.add("no capture named " + name + " in " + node + "'s artifact");
            continue;
          }
          if (sameBytes(source, target)) {
            unchanged.add(path);
          } else {
            copy(source, target);
            written.add(path);
          }
          trees.computeIfAbsent(node, key -> new LinkedHashSet<>()).add(target.getParent());
        }
        default -> skipped.add("unknown class '" + kind + "' for " + path);
      }
    }

    for (Map.Entry<String, Set<Path>> tree : trees.entrySet()) {
      Path profile = capture(captures, tree.getKey(), PROFILE_FILE);
      if (profile == null) {
        continue;
      }
      for (Path dir : tree.getValue()) {
        Path target = dir.resolve(PROFILE_FILE);
        if (sameBytes(profile, target)) {
          continue;
        }
        copy(profile, target);
        written.add(relative(checkout, target));
      }
    }
    return new Result(written, removed, unchanged, skipped);
  }

  /**
   * A file's parent must be {@code screenshots/}: an artifact may nest its content differently, so
   * the search walks the node rather than assuming a fixed depth - but a file of the same name
   * anywhere else (a log, a report) is not the capture.
   */
  private static Path capture(Path capturesRoot, String node, String name) throws IOException {
    Path nodeDir = capturesRoot.resolve(node);
    if (!Files.isDirectory(nodeDir)) {
      return null;
    }
    try (Stream<Path> files = Files.walk(nodeDir)) {
      return files
          .filter(Files::isRegularFile)
          .filter(p -> p.getFileName().toString().equals(name))
          .filter(
              p ->
                  p.getParent() != null
                      && p.getParent().getFileName() != null
                      && p.getParent().getFileName().toString().equals("screenshots"))
          .sorted(Comparator.comparing(Path::toString))
          .findFirst()
          .orElse(null);
    }
  }

  private static String field(Pattern pattern, String line) {
    Matcher matcher = pattern.matcher(line);
    return matcher.find() ? matcher.group(1) : null;
  }

  private static boolean sameBytes(Path from, Path to) throws IOException {
    if (!Files.isRegularFile(to)) {
      return false;
    }
    return Arrays.equals(Files.readAllBytes(from), Files.readAllBytes(to));
  }

  private static void copy(Path from, Path to) throws IOException {
    Files.createDirectories(to.getParent());
    Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
  }

  private static String relative(Path root, Path path) {
    try {
      return root.relativize(path).toString().replace(java.io.File.separatorChar, '/');
    } catch (IllegalArgumentException e) {
      return path.toString();
    }
  }
}
