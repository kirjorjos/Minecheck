package net.minecheck.gradle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Which shape the lifecycle task runs, decided from the task's own properties without a game.
 *
 * <p>The choice used to be read from {@code serverLaunchFile}, which is also what stages a
 * dedicated server for the client's own {@code minecheck.startServer}: wiring the descriptor to get
 * that shape silently selected the parallel one, which then failed on the absent server script
 * before the client launched. A server script is the only thing that asks for a server to be
 * launched beside the client, so it is the only thing that may select the parallel shape.
 */
class LifecycleShapeTest {

  @TempDir Path tempDir;

  private MinecheckLifecycleTest task() {
    Project project = ProjectBuilder.builder().withProjectDir(tempDir.toFile()).build();
    return project.getTasks().create("suite", MinecheckLifecycleTest.class);
  }

  @Test
  void aServerScriptSelectsTheParallelShape() {
    MinecheckLifecycleTest task = task();
    task.getServerScript().set("server-wait-stop.lua");
    assertTrue(task.parallelShape(), "a server script asks for a server to run beside the client");
  }

  @Test
  void aLaunchDescriptorWithoutAServerScriptLeavesTheClientOnItsOwn() {
    MinecheckLifecycleTest task = task();
    task.getServerLaunchFile().set(tempDir.resolve("server-launch.txt").toFile());
    assertFalse(
        task.parallelShape(),
        "the descriptor stages a server the client starts itself; it does not launch one");
  }

  @Test
  void neitherPropertyLeavesTheClientOnItsOwn() {
    MinecheckLifecycleTest task = task();
    assertFalse(task.parallelShape(), "a client-only suite launches no second process");
  }

  @Test
  void aServerScriptBesideADescriptorStaysParallel() {
    MinecheckLifecycleTest task = task();
    task.getServerLaunchFile().set(tempDir.resolve("server-launch.txt").toFile());
    task.getServerScript().set("server-wait-stop.lua");
    assertTrue(
        task.parallelShape(), "the descriptor must not turn off the shape its suites already use");
  }
}
