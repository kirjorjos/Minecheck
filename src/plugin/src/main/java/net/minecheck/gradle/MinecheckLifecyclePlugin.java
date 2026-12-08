package net.minecheck.gradle;

import java.util.Collections;
import java.util.concurrent.Callable;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.JavaExec;
import org.gradle.api.tasks.TaskProvider;

/**
 * Minecheck Gradle plugin.
 *
 * <p>Provides the {@link MinecheckExtension} configuration surface and the {@link
 * MinecheckLifecycleTest} task type, plus {@link #wireLaunchDescriptor} so a build can register one
 * lifecycle test per loader (e.g. {@code testFabric}, {@code testForge}, {@code testQuilt}) and
 * have {@code ./gradlew test} run them in series.
 *
 * <p>The plugin never ships to the game and holds no dependency on Minecraft or the mod's game
 * classes. Its only coupling to the mod is: - a {@code minecheck/scripts/*.lua} tree to stage into
 * the run dir, - a JSON run result written to {@code <run>/config/minecheck/run-result.json}.
 *
 * <p>Typical usage (root build script of the mod being tested):
 *
 * <pre>
 * plugins { id("net.minecheck") }
 *
 * tasks.register&lt;MinecheckLifecycleTest&gt;("testFabric") {
 *     loaderTask       = ":fabric-mod:runClient"
 *     coordinator      = "coordinator.lua"
 *     serverScript     = "server-wait-stop.lua"
 *     serverLoaderTask = ":fabric-mod:runServer"
 *     scriptsDir       = layout.projectDirectory.dir("tests/scripts").asFile.absolutePath
 *     runDir           = layout.projectDirectory.dir("src/fabric/mod/run/client").asFile.absolutePath
 *     serverRunDir     = layout.projectDirectory.dir("src/fabric/mod/run/server").asFile.absolutePath
 *     xvfbRun          = true
 *     MinecheckLifecyclePlugin.wireLaunchDescriptor(project, loaderTask.get(),
 *             "devHelperClientLaunch", "client-launch.txt", clientLaunchFile, this)
 * }
 * tasks.named("test") { dependsOn("testFabric") }
 * </pre>
 */
public class MinecheckLifecyclePlugin implements Plugin<Project> {

  @Override
  public void apply(Project project) {
    project.getExtensions().create("devHelper", MinecheckExtension.class);
  }

  /**
   * Couples a lifecycle task to a loader's {@code devHelper*Launch} descriptor: makes it depend on
   * that task and feed its output file in as a launch input, so the orchestrator can run the game
   * as a direct {@code java} process.
   *
   * <p>The descriptor names the loader's classpath as paths, and those paths are the source sets'
   * <em>output directories</em>: the game loads whatever was last compiled into them. So the
   * descriptor also waits for whatever builds that classpath — the compile and resource tasks the
   * loader's own run task gets as build dependencies of its classpath, which are not part of its
   * {@code dependsOn} and are therefore absent from a lifecycle task that only copies that list.
   * Without this a source edit is silently ignored: the run boots the previous code and reports on
   * it, which is a long wait for an answer about something else.
   *
   * @param root the root project (used to resolve the loader subproject)
   * @param gradleTask the loader's run task path, e.g. {@code :fabric-mod:runClient}
   * @param descriptorTaskName the descriptor task name on the loader project
   * @param descriptorFileName the descriptor file name under {@code build/minecheck/}
   * @param fileProp the lifecycle task's client/server launch file property
   * @param t the lifecycle task to wire
   */
  public static void wireLaunchDescriptor(
      Project root,
      String gradleTask,
      String descriptorTaskName,
      String descriptorFileName,
      RegularFileProperty fileProp,
      MinecheckLifecycleTest t) {
    int idx = gradleTask.lastIndexOf(':');
    if (idx < 0 || idx >= gradleTask.length() - 1) {
      return;
    }
    String projectPath = gradleTask.substring(0, idx);
    if (projectPath.isEmpty() || projectPath.equals(":")) {
      projectPath = ":";
    }
    Project sub = root.findProject(projectPath);
    if (sub == null) {
      return;
    }
    TaskProvider<?> provider = sub.getTasks().named(descriptorTaskName);
    t.dependsOn(provider);
    fileProp.set(sub.getLayout().getBuildDirectory().file("minecheck/" + descriptorFileName));

    // Resolved when the graph is built, not here: a loader's classpath may be a provider that is
    // only finalised after this call, and asking for it at configuration time would either throw
    // or bake in a classpath that has not been assembled yet.
    Task loader = sub.getTasks().findByName(gradleTask.substring(idx + 1));
    if (loader != null) {
      provider.configure(
          descriptor ->
              descriptor.dependsOn(
                  (Callable<Object>)
                      () -> {
                        FileCollection classpath = classpathOf(loader);
                        if (classpath != null) {
                          return classpath.getBuildDependencies();
                        }
                        // No classpath to read: the project's classes are what a descriptor launch
                        // needs in that case, and every Java project has them.
                        Task classes = loader.getProject().getTasks().findByName("classes");
                        return classes == null ? Collections.emptyList() : classes;
                      }));
    }
  }

  /**
   * The classpath a run task executes with, when it can be asked. Every loader this plugin is wired
   * to runs the game through a {@link JavaExec}; the reflective fallbacks are for the ones that
   * wrap it (ModDevGradle's run tasks answer {@code getClasspathProvider} rather than committing to
   * a collection at configuration time).
   */
  private static FileCollection classpathOf(Task task) {
    if (task instanceof JavaExec exec) {
      return exec.getClasspath();
    }
    Object direct = invoke(task, "getClasspath");
    if (direct instanceof FileCollection files) {
      return files;
    }
    Object provider = invoke(task, "getClasspathProvider");
    if (provider instanceof Provider<?> value) {
      Object resolved = value.getOrNull();
      if (resolved instanceof FileCollection files) {
        return files;
      }
    }
    return null;
  }

  private static Object invoke(Task task, String method) {
    try {
      return task.getClass().getMethod(method).invoke(task);
    } catch (ReflectiveOperationException | RuntimeException e) {
      return null;
    }
  }
}
