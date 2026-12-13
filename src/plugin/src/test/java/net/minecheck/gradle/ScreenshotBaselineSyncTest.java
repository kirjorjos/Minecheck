package net.minecheck.gradle;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The manifest apply step, tested without booting a client.
 *
 * <p>This is the write half of the baseline flow: a run says which pictures it diverged from, and
 * applying that list is what the merged branch carries. The cases here are the ones a wrong write
 * would hide - an entry naming no artifact, a path outside the baseline trees, a profile that
 * reaches only one of the trees its node wrote to, and a picture that is already correct.
 */
class ScreenshotBaselineSyncTest {

  @TempDir Path tempDir;

  private Path captures() {
    return tempDir.resolve("captures");
  }

  private Path manifest(String... lines) throws IOException {
    Path file = tempDir.resolve("build/minecheck/manifest.jsonl");
    Files.createDirectories(file.getParent());
    Files.write(file, List.of(lines), StandardCharsets.UTF_8);
    return file;
  }

  private static String entry(String path, String kind, String node) {
    return "{\"path\":\"" + path + "\",\"class\":\"" + kind + "\",\"node\":\"" + node + "\"}";
  }

  private void capture(String node, String name, byte[] bytes) throws IOException {
    Path dir = captures().resolve(node).resolve("screenshots");
    Files.createDirectories(dir);
    Files.write(dir.resolve(name), bytes);
  }

  private Path committed(String path) {
    return tempDir.resolve(path);
  }

  private void committed(String path, byte[] bytes) throws IOException {
    Path file = committed(path);
    Files.createDirectories(file.getParent());
    Files.write(file, bytes);
  }

  private ScreenshotBaselineSync.Result apply(Path manifest) throws IOException {
    return ScreenshotBaselineSync.apply(tempDir, captures(), manifest);
  }

  @Test
  void anAdditionIsCopiedOutOfItsNodesArtifact() throws Exception {
    capture("1.21.4-fabric", "world-settled.png", new byte[] {1, 2, 3});

    ScreenshotBaselineSync.Result result =
        apply(
            manifest(
                entry("tests/baselines/fabric/world-settled.png", "addition", "1.21.4-fabric")));

    assertEquals(List.of("tests/baselines/fabric/world-settled.png"), result.written());
    assertArrayEquals(
        new byte[] {1, 2, 3},
        Files.readAllBytes(committed("tests/baselines/fabric/world-settled.png")));
    assertTrue(result.changed());
  }

  @Test
  void aChangeOverwritesTheCommittedPicture() throws Exception {
    capture("1.21.4-fabric", "world-settled.png", new byte[] {9, 9, 9});
    committed("tests/baselines/fabric/world-settled.png", new byte[] {1, 2, 3});

    ScreenshotBaselineSync.Result result =
        apply(
            manifest(entry("tests/baselines/fabric/world-settled.png", "change", "1.21.4-fabric")));

    assertEquals(List.of("tests/baselines/fabric/world-settled.png"), result.written());
    assertArrayEquals(
        new byte[] {9, 9, 9},
        Files.readAllBytes(committed("tests/baselines/fabric/world-settled.png")));
  }

  @Test
  void aDeletionRemovesTheCommittedPicture() throws Exception {
    committed("tests/baselines/fabric/inventory-open.png", new byte[] {1});

    ScreenshotBaselineSync.Result result =
        apply(
            manifest(
                entry("tests/baselines/fabric/inventory-open.png", "deletion", "1.21.4-fabric")));

    assertEquals(List.of("tests/baselines/fabric/inventory-open.png"), result.removed());
    assertFalse(Files.exists(committed("tests/baselines/fabric/inventory-open.png")));
  }

  /**
   * A node's pictures live under its own version's tree, so that is where the apply writes them:
   * {@code tests/baselines} is 1.21.4's, and a 1.20.1 picture written there would be another
   * version's baseline.
   */
  @Test
  void aNodeOfTheSingleTreeWritesItsOwnTree() throws Exception {
    capture("1.20.1-neoforge", "world-night.png", new byte[] {4, 4});

    ScreenshotBaselineSync.Result result =
        apply(
            manifest(
                entry(
                    "versions/tests/1.20.1/baselines/neoforge/world-night.png",
                    "addition",
                    "1.20.1-neoforge")));

    assertEquals(
        List.of("versions/tests/1.20.1/baselines/neoforge/world-night.png"), result.written());
    assertTrue(
        Files.isRegularFile(committed("versions/tests/1.20.1/baselines/neoforge/world-night.png")));
  }

  /**
   * The profile names the renderer, and a renderer change fails every picture of its tree - so it
   * has to reach the tree, not sit in an artifact nobody reads.
   */
  @Test
  void theProfileLandsInEveryTreeItsNodesPicturesWentTo() throws Exception {
    capture("1.20.1-neoforge", "world-night.png", new byte[] {4});
    capture("1.20.1-neoforge", "profile.json", "{\"scale\":2}".getBytes(StandardCharsets.UTF_8));
    committed(
        "versions/tests/1.20.1/baselines/neoforge/profile.json",
        "{\"scale\":1}".getBytes(StandardCharsets.UTF_8));

    ScreenshotBaselineSync.Result result =
        apply(
            manifest(
                entry(
                    "versions/tests/1.20.1/baselines/neoforge/world-night.png",
                    "addition",
                    "1.20.1-neoforge")));

    assertEquals(
        List.of(
            "versions/tests/1.20.1/baselines/neoforge/world-night.png",
            "versions/tests/1.20.1/baselines/neoforge/profile.json"),
        result.written());
    assertEquals(
        "{\"scale\":2}",
        Files.readString(
                committed("versions/tests/1.20.1/baselines/neoforge/profile.json"),
                StandardCharsets.UTF_8)
            .trim());
  }

  /** An artifact is untrusted input: anything that is not a baseline path writes nothing. */
  @Test
  void aPathOutsideTheBaselineTreesIsNotATarget() throws Exception {
    capture("1.21.4-fabric", "world-settled.png", new byte[] {1});

    ScreenshotBaselineSync.Result result =
        apply(manifest(entry("tests/baselines/../world-settled.png", "change", "1.21.4-fabric")));

    assertTrue(result.written().isEmpty());
    assertEquals(1, result.skipped().size());
    assertFalse(Files.exists(tempDir.resolve("tests/baselines/../world-settled.png")));
  }

  @Test
  void anEntryWithNoCaptureLegIsSkipped() throws Exception {
    ScreenshotBaselineSync.Result result =
        apply(manifest(entry("tests/baselines/fabric/world-settled.png", "addition", "")));

    assertTrue(result.written().isEmpty());
    assertEquals(1, result.skipped().size());
    assertFalse(result.changed());
  }

  @Test
  void aPictureThatAlreadyMatchesIsNotRewritten() throws Exception {
    capture("1.21.4-fabric", "world-settled.png", new byte[] {7, 7});
    committed("tests/baselines/fabric/world-settled.png", new byte[] {7, 7});

    ScreenshotBaselineSync.Result result =
        apply(
            manifest(entry("tests/baselines/fabric/world-settled.png", "change", "1.21.4-fabric")));

    assertEquals(List.of("tests/baselines/fabric/world-settled.png"), result.unchanged());
    assertTrue(result.written().isEmpty());
    assertFalse(result.changed(), "a run that matched everything leaves nothing to commit");
  }
}
