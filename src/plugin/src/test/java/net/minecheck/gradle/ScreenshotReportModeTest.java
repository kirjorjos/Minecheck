package net.minecheck.gradle;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Report mode's two outputs — the path list and the mismatch manifest — tested without a client.
 *
 * <p>The manifest is the only thing the post-merge chore applies: an {@code addition} or {@code
 * change} is copied out of the run's artifact, a {@code deletion} is removed with {@code git rm}. A
 * baseline no capture produced is deliberately a warning rather than a failure, so a write gated on
 * the comparison failing never recorded the deletion, and a picture whose scene was dropped stayed
 * in the tree indefinitely. These pin that it is written for a warning too — and that a run which
 * captured nothing at all still fails instead of declaring every baseline a deletion.
 */
class ScreenshotReportModeTest {

  @TempDir Path tempDir;

  private Path captures() {
    return tempDir.resolve("run/client/screenshots");
  }

  private Path baselines() {
    return tempDir.resolve("tests/baselines/fabric");
  }

  private Path manifest() {
    return tempDir.resolve("build/minecheck/manifest.jsonl");
  }

  private MinecheckScreenshotBaselines task(boolean report) {
    Project project = ProjectBuilder.builder().withProjectDir(tempDir.toFile()).build();
    MinecheckScreenshotBaselines task =
        project.getTasks().create("testFabricShots", MinecheckScreenshotBaselines.class);
    task.getLoader().set("fabric");
    task.getMinecraftVersion().set("1.21.4");
    task.getCapturesDir().set(captures().toFile());
    task.getBaselinesDir().set(tempDir.resolve("tests/baselines").toFile());
    task.getLocalBaselinesDir().set(tempDir.resolve("tests/local-baselines").toFile());
    task.getCiMode().set(true);
    task.getReport().set(report);
    task.getReportFile().set(tempDir.resolve("build/minecheck/shots-report/fabric.txt").toFile());
    task.getManifestFile().set(manifest().toFile());
    return task;
  }

  private void capture(String name, byte[] bytes) throws IOException {
    Files.createDirectories(captures());
    Files.write(captures().resolve(name + ".png"), bytes);
  }

  private void baseline(String name, byte[] bytes) throws IOException {
    Files.createDirectories(baselines());
    Files.write(baselines().resolve(name + ".png"), bytes);
  }

  @Test
  void aBaselineNoCaptureProducedIsManifestedAsADeletion() throws Exception {
    capture("world-settled", png(60));
    baseline("world-settled", png(60));
    baseline("inventory-open", png(40));

    task(true).compareScreenshots();

    assertEquals(
        List.of("{\"path\":\"tests/baselines/fabric/inventory-open.png\",\"class\":\"deletion\"}"),
        Files.readAllLines(manifest(), StandardCharsets.UTF_8));
  }

  /**
   * A loader whose committed tree does not exist yet — a new node - is the first run of the flow:
   * the comparison must still run against the base branch's tree and report every capture as an
   * addition, because those additions are the only record of the set the post-merge chore has to
   * write.
   */
  @Test
  void aLoaderWithNoCommittedTreeReportsEveryCaptureAsAnAddition() throws Exception {
    capture("world-settled", png(60));
    capture("world-night", png(40));

    task(true).compareScreenshots();

    assertEquals(
        List.of(
            "{\"path\":\"tests/baselines/fabric/world-night.png\",\"class\":\"addition\"}",
            "{\"path\":\"tests/baselines/fabric/world-settled.png\",\"class\":\"addition\"}"),
        Files.readAllLines(manifest(), StandardCharsets.UTF_8));
  }

  /**
   * A node of the single tree keeps its pictures under {@code versions/tests/<mc>/baselines}, so
   * that is the path the manifest has to name: {@code tests/baselines/<loader>} is another
   * version's tree, and the post-merge chore writes back exactly the paths the manifest carries.
   */
  @Test
  void aNodeOfTheSingleTreeNamesItsOwnBaselineTree() throws Exception {
    Project project = ProjectBuilder.builder().withProjectDir(tempDir.toFile()).build();
    MinecheckScreenshotBaselines task =
        project.getTasks().create("testNodeShots", MinecheckScreenshotBaselines.class);
    task.getLoader().set("neoforge");
    task.getMinecraftVersion().set("1.20.1");
    task.getCapturesDir().set(captures().toFile());
    task.getBaselinesDir().set(tempDir.resolve("versions/tests/1.20.1/baselines").toFile());
    task.getLocalBaselinesDir()
        .set(tempDir.resolve("versions/tests/1.20.1/local-baselines").toFile());
    task.getCiMode().set(true);
    task.getReport().set(true);
    task.getManifestFile().set(manifest().toFile());
    capture("world-night", png(40));

    task.compareScreenshots();

    assertEquals(
        List.of(
            "{\"path\":\"versions/tests/1.20.1/baselines/neoforge/world-night.png\","
                + "\"class\":\"addition\"}"),
        Files.readAllLines(manifest(), StandardCharsets.UTF_8));
  }

  @Test
  void aMismatchIsStillManifestedAsAChange() throws Exception {
    capture("world-settled", png(60));
    baseline("world-settled", png(40));

    task(true).compareScreenshots();

    assertTrue(
        Files.readString(manifest(), StandardCharsets.UTF_8).contains("\"class\":\"change\""));
  }

  @Test
  void aRunThatCapturedNothingFailsInsteadOfDeletingTheWholeTree() throws Exception {
    baseline("world-settled", png(60));

    assertThrows(GradleException.class, () -> task(true).compareScreenshots());
    assertFalse(
        Files.exists(manifest()),
        "every baseline looks stale without captures, so an empty run must not write deletions");
  }

  /**
   * A report pass says what differs; it leaves nothing in the tree it compared against. The chores
   * that write are the confirmed ones - the applying task after a merge, and the second pass of a
   * local run that reproduced the pictures - so a baseline invented here would be one the run never
   * confirmed, left behind even when the report is read and dismissed.
   */
  @Test
  void aReportPassDoesNotWriteTheBaselineItIsMissing() throws Exception {
    capture("world-settled", png(60));

    task(true).compareScreenshots();

    assertFalse(
        Files.exists(baselines().resolve("world-settled.png")),
        "report mode reports the addition; it does not commit a picture nobody confirmed");
    assertEquals(
        List.of("{\"path\":\"tests/baselines/fabric/world-settled.png\",\"class\":\"addition\"}"),
        Files.readAllLines(manifest(), StandardCharsets.UTF_8));
  }

  /**
   * The second pass of a two-pass run gets its list from the manifest: with a comparison tree and a
   * manifest the manifest's captures are what decides the verdict, so a capture the first pass did
   * not report cannot make the rerun red.
   */
  @Test
  void aComparisonTreeAndAManifestAreTheRerunList() throws Exception {
    Path previous = tempDir.resolve("first-pass/fabric");
    Files.createDirectories(previous);
    Files.write(previous.resolve("world-settled.png"), png(60));
    capture("world-settled", png(60));
    capture("unexpected", png(30));
    Files.createDirectories(manifest().getParent());
    Files.write(
        manifest(),
        List.of("{\"path\":\"tests/baselines/fabric/world-settled.png\",\"class\":\"change\"}"));

    MinecheckScreenshotBaselines task = task(false);
    task.getCompareDir().set(tempDir.resolve("first-pass").toFile());

    assertDoesNotThrow(task::compareScreenshots);
  }

  private static byte[] png(int shade) throws IOException {
    BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
    for (int y = 0; y < 16; y++) {
      for (int x = 0; x < 16; x++) {
        image.setRGB(x, y, (shade << 16) | (shade << 8) | shade);
      }
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ImageIO.write(image, "png", out);
    return out.toByteArray();
  }
}
