package net.minecheck.gradle;

import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.FileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/**
 * Minecheck lifecycle test task.
 *
 * <p>Runs the headless Minecraft lifecycle test, driven through the mod's Lua scripts and the
 * {@code run-result.json} verdict each run writes.
 *
 * <p>The shape is chosen by {@link #getServerScript()} <em>alone</em>: a server script is the only
 * thing that asks this task to run a server of its own.
 *
 * <ul>
 *   <li><b>Parallel</b> (when {@code serverScript} is set): the client and the dedicated server are
 *       launched <b>at the same time</b>. The plugin stages a minimal {@code server.properties}
 *       (optionally with a pinned {@code levelSeed} for deterministic worlds — the normal server
 *       jar + installed world-gen mods still generate the world; Minecheck never drives
 *       generation). The server's own script waits for the player to join/leave, asserts, and stops
 *       itself; the client runs {@code script} (or {@code coordinator}) joining the server.
 *   <li><b>Client-only</b> (when it is not): a single client runs {@code coordinator} (multi-phase,
 *       via {@code minecheck.disconnect()} returning to the title screen) or {@code script}. With
 *       {@link #getServerLaunchFile()} also set, the client is handed the server's descriptor, run
 *       dir, template, port and world, so its script can boot the run's dedicated server itself
 *       ({@code minecheck.startServer}) after the integrated phases — the descriptor stages that
 *       server, it does not launch one.
 * </ul>
 *
 * Verdict: the client run is the primary pass/fail and a server run is secondary <em>in role</em>,
 * not in whether its result is checked — a configured server script must still write a {@code
 * run-result.json} that passes. The task fails unless every {@code run-result.json} is {@code
 * finished && !failed} <em>and</em> every recorded {@code minecheck.expect} passed (a run that lost
 * an expectation is not green). The decision itself lives in {@link RunVerdict}, where it is unit
 * tested.
 *
 * <p><b>Up-to-date checks.</b> The launch descriptor only holds a classpath <em>string</em>: Gradle
 * cannot see through it to the code it points at, so without {@link #getModClasspathFiles()} and
 * {@link #getScriptFiles()} a source or script edit would leave the task UP-TO-DATE and silently
 * skip the run (reporting a stale green). Both are declared inputs for exactly that reason.
 *
 * <p>Contract with the mod (the only coupling): a {@code minecheck/scripts/*.lua} tree, a {@code
 * config.json}, and {@code run-result.json} under each loader's {@code config/minecheck}. The
 * plugin holds no reference to Minecraft or the mod's game classes — the game runs as plain
 * subprocesses of this build.
 */
public abstract class MinecheckLifecycleTest extends DefaultTask {

  /** The listener's own log line: the documented way a program finds an ephemeral live port. */
  private static final java.util.regex.Pattern LIVE_LISTEN =
      java.util.regex.Pattern.compile("live listening on ([0-9a-fA-F.:\\[\\]]+):(\\d+)");

  private static final Gson GSON = new Gson();

  /** Loader Gradle task for the client, e.g. {@code :fabric-mod:runClient}. */
  @Input
  public abstract Property<String> getLoaderTask();

  /** Client Lua script (join/run phase). Used when no {@code coordinator} is set. */
  @Input
  public abstract Property<String> getScript();

  /** Optional client coordinator (multi-phase single session; wins over {@code script}). */
  @Input
  @Optional
  public abstract Property<String> getCoordinator();

  /**
   * Optional server Lua script. Setting it is what selects the <b>parallel</b> shape: the task
   * launches this script's dedicated server beside the client. Leave it unset to keep the run in
   * the client-only shape — including when {@link #getServerLaunchFile()} is set so the client's
   * own script can start that server with {@code minecheck.startServer}.
   */
  @Input
  @Optional
  public abstract Property<String> getServerScript();

  /**
   * Optional client script that generates the world the server then runs on (the "from the client"
   * handoff). Setting it turns the run into two phases: this script runs first, the client quits,
   * and its save is staged into a setup dir; the server is then launched with {@code
   * -Ddh.serverSetupDir} pointing at it, so it boots the client-generated world instead of
   * generating one. The normal {@code script}/{@code coordinator} client phase follows and joins
   * that server.
   *
   * <p>Two client processes are needed because the handoff has to happen while no client has the
   * world open: a save copied out from under a running integrated server is a torn copy, and there
   * is no in-process way for Lua to say "the world is closed now" (a run only reports at its end).
   */
  @Input
  @Optional
  public abstract Property<String> getWorldGeneratorScript();

  /** Loader Gradle task for the dedicated server, e.g. {@code :fabric-mod:runServer}. */
  @Input
  @Optional
  public abstract Property<String> getServerLoaderTask();

  /** Directory containing the mod's Lua scripts to stage. */
  @Input
  public abstract Property<String> getScriptsDir();

  /** Client run directory (config/minecheck/* is staged/read here). */
  @Input
  public abstract Property<String> getRunDir();

  /** Dedicated-server run directory. */
  @Input
  @Optional
  public abstract Property<String> getServerRunDir();

  /** Level folder name the server uses. */
  @Input
  @Optional
  public abstract Property<String> getWorldName();

  /** Server port the client joins. */
  @Input
  @Optional
  public abstract Property<String> getServerPort();

  /**
   * Pinned {@code level-seed} for the server's world (empty/absent = normal random generation).
   * Minecheck only writes it into {@code server.properties}; the vanilla jar + installed world-gen
   * mods still generate the world, on the superflat preset {@link #serverProperties()} writes.
   */
  @Input
  @Optional
  public abstract Property<String> getLevelSeed();

  /**
   * The {@code generator-settings} line the dedicated server is given. It defaults to the flat
   * world's declaration ({@code tests/flat-world.json}); a line whose flat generator cannot read
   * that declaration sets it to the empty string, which asks for that line's built-in preset.
   */
  @Input
  @Optional
  public abstract Property<String> getServerGeneratorSettings();

  /**
   * Directory holding one already-generated copy of the server's world, reused instead of
   * regenerating the same seeded world for every suite.
   *
   * <p>Every dedicated-server suite pins the same {@code levelSeed} and {@code worldName} and the
   * staging step deletes the level first, so each of them used to pay for the full spawn-region
   * prep (measured 57-72 s on the CI runners) to rebuild a world identical to the one the previous
   * suite had just built and thrown away — about a quarter of a loader's CI job.
   *
   * <p>The first suite that needs it launches one dedicated server with {@link
   * #getServerWorldScript()} and copies the level that run leaves behind into this directory; every
   * later suite copies that pristine copy into its own run dir. Copying is what keeps the suites
   * honest: a suite that started from a world <em>another suite had played in</em> would begin with
   * leftover blocks and entities, so the template is only ever produced by a server that ran no
   * test script.
   *
   * <p>Unset means {@code <build dir>/minecheck/server-world-template/<world>}. Set it to a blank
   * string to switch reuse off and let every suite generate its own world again.
   */
  @Input
  @Optional
  public abstract Property<String> getServerWorldTemplate();

  /**
   * Lua script the template-generating server runs. It must stop the server as soon as the world is
   * up: that run exists for the world it leaves behind, not for anything it asserts.
   */
  @Input
  @Optional
  public abstract Property<String> getServerWorldScript();

  /**
   * The player name this run is launched with, passed to the game as {@code -Dminecheck.playerName}
   * and readable from a script as {@code minecheck.playerName()}. A server script waits for the
   * player it actually expects instead of repeating a literal that a different dev config silently
   * breaks. Unset means scripts get nil and fall back themselves.
   */
  @Input
  @Optional
  public abstract Property<String> getPlayerName();

  /**
   * Pinned {@code view-distance} for the server (default {@code 10}, the same radius the client's
   * options are pinned to). A test that reaches beyond the simulation distance is not ticking on
   * the server, and reads as a mod bug.
   */
  @Input
  @Optional
  public abstract Property<Integer> getViewDistance();

  /** Pinned {@code simulation-distance} for the server (default {@code 10}). */
  @Input
  @Optional
  public abstract Property<Integer> getSimulationDistance();

  /**
   * Pinned {@code spawn-protection} for the server (default {@code 16}, vanilla's). Set it to
   * {@code 0} when a test builds at spawn as a non-op.
   */
  @Input
  @Optional
  public abstract Property<Integer> getSpawnProtection();

  /**
   * Pinned {@code gamemode} for the server (default {@code survival}, vanilla's). Careful with
   * {@code creative}: the client's inventory key then opens the item palette rather than the
   * player's own slots, so a suite that reads its hotbar through an open inventory will not find
   * what the server gave it.
   */
  @Input
  @Optional
  public abstract Property<String> getGamemode();

  /** Pinned {@code difficulty} for the server (default {@code easy}, vanilla's). */
  @Input
  @Optional
  public abstract Property<String> getDifficulty();

  /**
   * Pinned {@code max-tick-time} for the server, in milliseconds (default {@code 60000},
   * vanilla's). Set it to {@code -1} to turn the watchdog off when a heavy test legitimately stalls
   * a tick: a watchdog kill reads as "hung" rather than as the assertion that was running.
   */
  @Input
  @Optional
  public abstract Property<Integer> getMaxTickTime();

  /**
   * When true, the client's own world directory ({@code saves/<world>}) is left in place instead of
   * being deleted before the run, so a suite that keeps its world between {@code ./gradlew} runs
   * pays world creation once. What a suite does with it is the script's business: {@code
   * createWorld({ name = ..., reuse = true })} joins it, and {@code deleteWorld} is how a run that
   * wants a clean world starts one.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getKeepWorld();

  /** Whether to prepend {@code xvfb-run -a} (headless no-display environments). */
  @Input
  @Optional
  public abstract Property<Boolean> getXvfbRun();

  /**
   * When true, the run boots with the deterministic screenshot profile: a pinned window size and
   * GUI scale, no VSync/frame pacing, no clouds, minimal particles, fixed FOV, chat and subtitles
   * off (unless {@link #getScreenshotChatVisible()}), and the tutorial disabled.
   *
   * <p>Off by default: the other lifecycle suites were written against vanilla defaults, and
   * silently changing what a click test sees would be exactly the kind of drift that makes a suite
   * lie.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getScreenshotProfile();

  /**
   * When true, the staged {@code config.json} lets the script own the server's tick loop ({@code
   * ownTickClock}), so a gameplay suite can settle a scene by stepping a fixed tick count without
   * turning on the screenshot profile — which used to be the only thing that wrote the key.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getOwnTickClock();

  /** Captured frame width the profile pins the window to (default {@code 854}). */
  @Input
  @Optional
  public abstract Property<Integer> getScreenshotWidth();

  /** Captured frame height the profile pins the window to (default {@code 480}). */
  @Input
  @Optional
  public abstract Property<Integer> getScreenshotHeight();

  /** GUI scale the profile pins the HUD to (default {@code 2}, never auto). */
  @Input
  @Optional
  public abstract Property<Integer> getScreenshotGuiScale();

  /** Encode-time downscale the captures use (default {@code 1.0}). */
  @Input
  @Optional
  public abstract Property<Double> getScreenshotScale();

  /** Whether chat may appear in a capture (default {@code false}); the profile's escape hatch. */
  @Input
  @Optional
  public abstract Property<Boolean> getScreenshotChatVisible();

  /** Whether the run opens the view window (default {@code false}). */
  @Input
  @Optional
  public abstract Property<Boolean> getViewWindow();

  /** Whether that window paints the progress bossbar (default {@code true}). */
  @Input
  @Optional
  public abstract Property<Boolean> getProgressBar();

  /**
   * Whether the run shows its frames on the machine's own display instead of a headless Xvfb one
   * (default {@code false}). The Xvfb half is Linux-only: macOS and Windows draw on their own
   * window server whether the run is watched or not.
   *
   * <p>The frames go to Minecheck's own view window and the game's window is never mapped, so a run
   * that is being watched cannot be focused and cannot take the mouse: the viewer draws what the
   * client already produced and asks the desk for nothing.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getVisible();

  /** Comma-separated test names to run after setup; empty means every test in the plan. */
  @Input
  @Optional
  public abstract Property<String> getTests();

  /**
   * How long the harness waits for a run's verdict, in minutes (default {@code 20}).
   *
   * <p>The limit exists so a hung run is reported instead of waited on forever; it was a fixed
   * twenty minutes, which made a suite of many in-world tests a wall rather than a choice. Both
   * sides of a lifecycle use it: the server's verdict belongs to the same run.
   */
  @Input
  @Optional
  public abstract Property<Integer> getVerdictTimeout();

  /**
   * When true, the client's {@code screenshots/} directory is emptied before the run, so a capture
   * deleted from the script cannot linger and be compared against a stale baseline.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getCleanScreenshots();

  /**
   * When true, a run verdict that FAILS ({@code finished && failed}) counts as a PASS, and a
   * passing verdict fails the task — for negative tests of the fail path itself. The game processes
   * must STILL exit cleanly (code 0) and write a verdict; a crash or a hung JVM always fails the
   * task.
   */
  @Input
  @Optional
  public abstract Property<Boolean> getExpectFailure();

  /**
   * A live-session driver file (see {@code tests/scripts/live-driver.txt}): {@code
   * <chunk>|<expected reply>} per line, sent to the running script's live listener over TCP while
   * the client is up.
   *
   * <p>Present means the run is expected to serve: the task finds the listener by the {@code live
   * listening on host:port} line in the client's output, connects, sends the chunks, compares the
   * replies, and disconnects so the script can continue. The script asserts the effects itself —
   * the driver only proves the channel works.
   */
  @InputFile
  @Optional
  public abstract RegularFileProperty getLiveDriverFile();

  /**
   * Client launch descriptor: a {@code key=value} file written by the loader's {@code
   * devHelperClientLaunch} task capturing the classpath, main class, args, JVM args, system
   * properties and working dir for {@code runClient}.
   */
  @InputFile
  @Optional
  public abstract RegularFileProperty getClientLaunchFile();

  /**
   * Server launch descriptor (see {@link #getClientLaunchFile()}); written by the loader's {@code
   * devHelperServerLaunch} task.
   *
   * <p>This property stages a dedicated server, it does not launch one: it is the server {@code
   * minecheck.startServer} boots from a client script, and it is also the descriptor the parallel
   * shape runs. Which shape this task runs is {@link #getServerScript()}'s answer, so setting the
   * descriptor with no server script leaves the client on its own — with a server it may start.
   */
  @InputFile
  @Optional
  public abstract RegularFileProperty getServerLaunchFile();

  /** The wrapper script (e.g. {@code ./gradlew}) to invoke. */
  @Input
  @Optional
  public abstract Property<String> getGradleCommand();

  /**
   * The mod code the run actually executes: every launch-classpath entry that lives inside the
   * project (the loader's {@code build/classes} + {@code build/resources}, the {@code :common} and
   * {@code :platform-api} jars, ...).
   *
   * <p>The descriptor holds that classpath as a <em>string</em>, so Gradle cannot see through it:
   * without this input, editing the mod leaves the lifecycle task UP-TO-DATE (compiling the
   * launcher does not invalidate this task) and it reports a stale green. Two classes of entry are
   * skipped: those outside the project (dependency caches, which only change when the dependency
   * does — and a dependency change rewrites the descriptor, itself an input) and anything under a
   * {@code .gradle} directory. The latter matters: unimined regenerates its remapping jars below
   * {@code .gradle/unimined/} on <em>every</em> build, so tracking them would leave this task
   * permanently out of date — the opposite failure. Read at execution-dependency time, i.e. after
   * the descriptor task has written the file.
   */
  @InputFiles
  @Optional
  @PathSensitive(PathSensitivity.RELATIVE)
  public FileCollection getModClasspathFiles() {
    List<File> files = new ArrayList<>();
    files.addAll(projectClasspathEntries(getClientLaunchFile()));
    files.addAll(projectClasspathEntries(getServerLaunchFile()));
    return getProject().files(files);
  }

  /** True when any segment of {@code relative} is a {@code .gradle} directory. */
  private static boolean containsGradleDir(Path relative) {
    for (Path segment : relative) {
      if (segment.toString().equals(".gradle")) {
        return true;
      }
    }
    return false;
  }

  /** The project-local entries of a launch descriptor's {@code classpath=} line, in order. */
  private List<File> projectClasspathEntries(RegularFileProperty prop) {
    Path descriptor = descriptorPath(prop);
    if (descriptor == null || !Files.isRegularFile(descriptor)) {
      return List.of();
    }
    List<File> entries = new ArrayList<>();
    try {
      for (String line : Files.readAllLines(descriptor)) {
        if (!line.startsWith("classpath=")) {
          continue;
        }
        for (String entry : line.substring("classpath=".length()).split(File.pathSeparator)) {
          File file = new File(entry);
          Path path = file.toPath().toAbsolutePath();
          Path root = getProject().getRootProject().getProjectDir().toPath().toAbsolutePath();
          if (path.startsWith(root)
              && !containsGradleDir(root.relativize(path))
              && file.exists()
              && !entries.contains(file)) {
            entries.add(file);
          }
        }
      }
    } catch (IOException e) {
      throw new GradleException("could not read the launch descriptor " + descriptor, e);
    }
    return entries;
  }

  /**
   * The Lua scripts that drive the run (the contents of {@link #getScriptsDir()}): their assertions
   * are the verdict, so editing one must re-run the lifecycle test — see the class javadoc.
   */
  @InputFiles
  @Optional
  @PathSensitive(PathSensitivity.RELATIVE)
  public FileCollection getScriptFiles() {
    String dir = getScriptsDir().getOrNull();
    return dir == null ? getProject().files() : getProject().fileTree(dir);
  }

  private static Path descriptorPath(RegularFileProperty prop) {
    org.gradle.api.file.RegularFile rf = prop.getOrNull();
    return rf == null ? null : rf.getAsFile().toPath();
  }

  /** Where the client writes its verdict (the run's primary pass/fail). */
  @OutputFile
  public abstract RegularFileProperty getResultFile();

  /**
   * Optional JSON of the values this run must report, keyed by {@code minecheck.observe} name.
   *
   * <p>Only the handoff suite sets it. A run that never observed a key — the chunk did not arrive,
   * the script stopped early — fails with that sentence, at the observation, instead of as whatever
   * the next assertion happened to say. The comparison itself lives in {@link HandoffBaseline}.
   */
  @InputFile
  @Optional
  @PathSensitive(PathSensitivity.RELATIVE)
  public abstract RegularFileProperty getExpectedObservations();

  /**
   * Fails the task when a configured baseline does not match what the results observed.
   *
   * <p>Runs after both verdicts are known and required to have passed, so a missing observation is
   * reported as itself rather than as a run that failed for some other reason.
   */
  private void requireObservations(List<RunResultDto> results) {
    org.gradle.api.file.RegularFile baseline = getExpectedObservations().getOrNull();
    if (baseline == null) {
      return;
    }
    String mismatch = HandoffBaseline.mismatch(baseline.getAsFile().toPath(), results);
    if (mismatch != null) {
      throw new GradleException(
          "Minecheck: handoff baseline " + baseline.getAsFile() + " failed: " + mismatch);
    }
  }

  /**
   * True when this run launches the client and a dedicated server together.
   *
   * <p>{@link #getServerScript()} is the only switch: it names the script the second process runs,
   * and a run with no script for a server to run has nothing to launch. {@link
   * #getServerLaunchFile()} is a different question — it stages the descriptor the client needs to
   * start that server from its own script — so keying the shape off it made "the client hosts the
   * world, then starts the run's own dedicated server" impossible (#405).
   */
  boolean parallelShape() {
    return getServerScript().isPresent();
  }

  @TaskAction
  public void runLifecycle() {
    String entry =
        getCoordinator().getOrNull() != null ? getCoordinator().get() : getScript().get();
    getLogger()
        .lifecycle(
            "Minecheck: starting lifecycle test (entry={}, server={})",
            entry,
            getServerScript().getOrNull());

    Path runDir = Path.of(getRunDir().get());
    Path configDir = runDir.resolve("config/minecheck");

    try {
      if (!getKeepWorld().getOrElse(false)) {
        deleteRecursively(runDir.resolve("saves").resolve(world()));
      }
      if (getCleanScreenshots().getOrElse(false)) {
        deleteRecursively(runDir.resolve("screenshots"));
      }
      stageClientOptions(runDir);
      stageVoiceChatConfig(runDir);
      stageServerStart();
      // A suite runs in one of two shapes, and this is the only place that decides which: a client
      // that hosts the world runs the client scripts on their own, while a suite with a dedicated
      // server to launch runs the same client scripts against it and the server scripts beside
      // them.
      // The scripts are the same either way - a client call means what it says in both - so nothing
      // inside them has to know; `minecheck.isIntegratedServer()` exists for the rare one that
      // asks.
      // The switch is the server script, not the launch descriptor. The descriptor answers a
      // different question ("stage the server this client may start itself"), and answering the
      // shape from it made that combination unreachable: a build that wired the descriptor so
      // `startServer` could work went parallel and failed on the absent server script before the
      // client ever launched.
      if (!parallelShape()) {
        stage(configDir, entry, getCoordinator().isPresent());
        runClientOnce(configDir, "client");
      } else {
        Path setupDir = null;
        if (getWorldGeneratorScript().isPresent()) {
          stage(configDir, getWorldGeneratorScript().get(), false);
          runClientOnce(configDir, "generate");
          setupDir = stageGeneratedWorld(runDir);
        }
        runParallel(configDir, setupDir);
      }
    } catch (IOException e) {
      throw new GradleException("Minecheck lifecycle test failed to orchestrate the game run", e);
    }
  }

  // ---------------------------------------------------------------- client

  /** Runs the client once with the already-staged config and asserts its verdict. */
  private void runClientOnce(Path configDir, String phase) throws IOException {
    Path resultFile = getResultFile().get().getAsFile().toPath();
    Files.deleteIfExists(resultFile);
    stageNatives(Path.of(getRunDir().get()), getClientLaunchFile());

    Path logFile = runLog(getRunDir().get(), "client-" + phase);
    getLogger().lifecycle("Minecheck: [{}] launching client {}", phase, getLoaderTask().get());
    Process p =
        start(
            launcherBuilder(
                getLoaderTask().get(), List.of(), descriptorPath(getClientLaunchFile()), true),
            "client-" + phase,
            logFile);

    // Before the verdict: a serving script is parked until the driver disconnects, so waiting for
    // the verdict first would deadlock the pair.
    List<String> liveProblems =
        getLiveDriverFile().isPresent()
            ? driveLive(getLiveDriverFile().get().getAsFile().toPath(), logFile, p)
            : List.of();

    RunResultDto result = awaitVerdict(resultFile, verdictTimeout(), p, logFile);
    int exit = waitExitAfterVerdict(result, p, "client " + phase);
    getLogger().lifecycle("Minecheck: [{}] client exited (code {})", phase, exit);

    // The world-generation phase is the one client run whose product is a directory rather than a
    // verdict. The oldest loaders' shutdown hooks throw after the world is already saved, and the
    // exit code that leaves behind says nothing about the world that was written; the staging step
    // refuses a directory without a level, so it is the judge of that phase, not the exit code.
    if ("generate".equals(phase) && result != null) {
      if (exit != 0) {
        getLogger()
            .warn(
                "Minecheck: [{}] client exited (code {}) after writing its verdict; the world it"
                    + " generated is on disk and stays the judge of this phase",
                phase,
                exit);
      }
    } else {
      requireCleanExit(exit, "client " + phase);
    }
    requirePassed(result, "client " + phase);
    if (!liveProblems.isEmpty()) {
      throw new GradleException("Minecheck live driver FAILED: " + String.join("; ", liveProblems));
    }
  }

  /**
   * Drives the script's live listener: finds it in the client's own log output, attaches, sends the
   * driver file's chunks in order and compares each reply.
   *
   * <p>Discovery is by the {@code live listening on host:port} line, which is the documented way a
   * program finds an ephemeral listener — the test exercises the same path a person's shell does.
   * Returns the problems it found instead of throwing, so a mismatch cannot leave the game process
   * running: the caller waits for the verdict and the process exit first, then fails the task.
   */
  private List<String> driveLive(Path driverFile, Path logFile, Process client) {
    List<String> problems = new ArrayList<>();
    List<String> lines;
    try {
      lines = Files.readAllLines(driverFile, StandardCharsets.UTF_8);
    } catch (IOException e) {
      problems.add("cannot read the live driver file " + driverFile + ": " + e.getMessage());
      return problems;
    }

    List<String[]> commands = new ArrayList<>();
    for (String line : lines) {
      String trimmed = line.trim();
      if (trimmed.isEmpty() || trimmed.startsWith("#")) {
        continue;
      }
      int sep = trimmed.indexOf('|');
      if (sep <= 0) {
        problems.add("live driver line has no `chunk|expected` separator: " + trimmed);
        continue;
      }
      commands.add(new String[] {trimmed.substring(0, sep), trimmed.substring(sep + 1)});
    }
    if (!problems.isEmpty()) {
      return problems;
    }
    if (commands.isEmpty()) {
      problems.add("the live driver file has no commands: " + driverFile);
      return problems;
    }

    String host = null;
    int port = -1;
    long deadline = System.currentTimeMillis() + Duration.ofMinutes(5).toMillis();
    while (System.currentTimeMillis() < deadline) {
      java.util.regex.Matcher m = LIVE_LISTEN.matcher(readLog(logFile));
      if (m.find()) {
        host = m.group(1);
        port = Integer.parseInt(m.group(2));
        break;
      }
      if (client != null && !client.isAlive()) {
        break;
      }
      sleep(500);
    }
    if (port <= 0) {
      problems.add(
          "the script never logged a live listener in "
              + logFile
              + " (expected a `live listening on host:port` line)");
      return problems;
    }

    getLogger().lifecycle("Minecheck: [live] attaching to {}:{} ({}) ", host, port, driverFile);
    try (java.net.Socket socket = new java.net.Socket()) {
      socket.connect(new java.net.InetSocketAddress(host, port), 10_000);
      // A served chunk may block (sleep, waitFor, joinServer) and the script keeps ticking until it
      // finishes, so the read timeout is generous rather than tight.
      socket.setSoTimeout(120_000);
      java.io.PrintWriter out =
          new java.io.PrintWriter(
              new java.io.OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
              true);
      java.io.BufferedReader in =
          new java.io.BufferedReader(
              new java.io.InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

      for (String[] command : commands) {
        String chunk = command[0];
        String expected = command[1];
        out.print(chunk);
        out.print('\n');
        out.flush();
        String reply = in.readLine();
        if (reply == null) {
          problems.add("the client closed the live session before replying to `" + chunk + "`");
          break;
        }
        getLogger().lifecycle("Minecheck: [live] {} -> {}", chunk, reply);
        if (!reply.equals(expected)) {
          problems.add(
              "live chunk `" + chunk + "` replied `" + reply + "`, expected `" + expected + "`");
        }
      }
      // Closing the socket is the detach signal: the script's liveAttach returns its served count.
    } catch (IOException e) {
      problems.add("the live driver could not talk to the client: " + e.getMessage());
    }
    return problems;
  }

  private static String readLog(Path logFile) {
    try {
      return Files.isRegularFile(logFile) ? Files.readString(logFile, StandardCharsets.UTF_8) : "";
    } catch (IOException e) {
      return "";
    }
  }

  // ------------------------------------------------------- parallel server

  /**
   * Copies the world the generator client saved into a setup dir the server stages at boot.
   *
   * <p>{@code session.lock} is skipped: it is the integrated server's lock file, meaningless (and
   * actively misleading) in the server's run dir. Everything else, {@code level.dat} first among
   * them, is what makes it the same world.
   */
  private Path stageGeneratedWorld(Path runDir) throws IOException {
    Path source = runDir.resolve("saves").resolve(world());
    if (!Files.isRegularFile(source.resolve("level.dat"))) {
      throw new GradleException(
          "Minecheck: the world generator script ran but left no world at "
              + source
              + " — it must create the world named \""
              + world()
              + "\"");
    }
    Path setup =
        getProject()
            .getLayout()
            .getBuildDirectory()
            .dir("minecheck/server-world")
            .get()
            .getAsFile()
            .toPath();
    deleteRecursively(setup);
    // A dedicated server keeps its level at `<run dir>/<level-name>`, not under `saves/` (that is
    // the singleplayer layout), so the setup dir mirrors the server's run dir, not the client's.
    copyWorld(source, setup.resolve(world()));
    getLogger().lifecycle("Minecheck: staged the client-generated world {} into {}", source, setup);
    return setup;
  }

  /**
   * Copies a world tree, skipping {@code session.lock}: it is the lock file of whichever server had
   * the world open, meaningless (and actively misleading) in another run dir. Everything else,
   * {@code level.dat} first among them, is what makes it the same world.
   */
  private static void copyWorld(Path source, Path target) throws IOException {
    try (var stream = Files.walk(source)) {
      for (Iterator<Path> it = stream.iterator(); it.hasNext(); ) {
        Path p = it.next();
        if (p.getFileName().toString().equals("session.lock")) {
          continue;
        }
        Path dest = target.resolve(source.relativize(p).toString());
        if (Files.isDirectory(p)) {
          Files.createDirectories(dest);
        } else {
          Files.createDirectories(dest.getParent());
          Files.copy(p, dest, StandardCopyOption.REPLACE_EXISTING);
        }
      }
    }
  }

  /** The directory holding the shared server world, or {@code null} when reuse is switched off. */
  private Path serverWorldTemplate() {
    String configured = getServerWorldTemplate().getOrNull();
    if (configured != null && configured.isBlank()) {
      return null;
    }
    if (configured != null) {
      return Path.of(configured);
    }
    return getProject()
        .getLayout()
        .getBuildDirectory()
        .dir("minecheck/server-world-template")
        .get()
        .getAsFile()
        .toPath()
        .resolve(world());
  }

  private String serverWorldScript() {
    return getServerWorldScript().getOrElse("server-generate-world.lua");
  }

  /**
   * Generates the shared world once, with a server that runs no test script, and copies the level
   * it leaves behind into {@code template}.
   */
  private void generateServerWorldTemplate(Path template) throws IOException {
    Path serverRunDir = Path.of(getServerRunDir().get());
    Path serverResult = serverRunDir.resolve("config/minecheck/run-result.json");
    String script = serverWorldScript();

    Files.createDirectories(serverRunDir);
    deleteRecursively(serverRunDir.resolve(world()));
    Files.writeString(serverRunDir.resolve("eula.txt"), "eula=true\n");
    Files.writeString(serverRunDir.resolve("server.properties"), serverProperties());
    stage(serverRunDir.resolve("config/minecheck"), script, false);

    Files.deleteIfExists(serverResult);
    disableForgeConfigWatcher();
    stageNatives(serverRunDir, getServerLaunchFile());
    getLogger()
        .lifecycle(
            "Minecheck: [server] generating the shared world once (script={}) -> {}",
            script,
            template);
    long started = System.currentTimeMillis();
    Process server =
        start(
            launcherBuilder(
                getServerLoaderTask().get(),
                List.of(),
                descriptorPath(getServerLaunchFile()),
                false),
            "server-generate");
    RunResultDto verdict = awaitVerdict(serverResult, verdictTimeout(), server);
    int exit = waitExitAfterVerdict(verdict, server, "server generate");
    // Never the suite's `expectFailure` inversion: this run has to succeed on its own terms.
    RunVerdict outcome = RunVerdict.of(verdict, false);
    if (outcome.isFailure()) {
      throw new GradleException(
          "Minecheck: generating the shared server world FAILED: " + outcome.detail());
    }
    requireCleanExit(exit, "server generate");

    Path generated = serverRunDir.resolve(world());
    if (!Files.isRegularFile(generated.resolve("level.dat"))) {
      throw new GradleException(
          "Minecheck: the world generator server left no world at " + generated);
    }
    deleteRecursively(template);
    Files.createDirectories(template.getParent());
    copyWorld(generated, template);
    getLogger()
        .lifecycle(
            "Minecheck: generated the shared world once in {}s -> {}",
            (System.currentTimeMillis() - started) / 1000,
            template);
  }

  /**
   * Stages the server, then launches client + server together, waits for both.
   *
   * <p>When {@code serverSetupDir} is set the server is launched with {@code -Ddh.serverSetupDir},
   * so it stages that tree into its run dir before Minecheck resolves its script — i.e. it boots
   * the client-generated world instead of generating one.
   */
  private void runParallel(Path clientConfigDir, Path serverSetupDir) throws IOException {
    Path serverRunDir = Path.of(getServerRunDir().get());
    Path serverResult = serverRunDir.resolve("config/minecheck/run-result.json");
    String serverScript = getServerScript().get();

    // A handoff run boots a world the client generated, so it has nothing to reuse.
    Path template = serverSetupDir == null ? serverWorldTemplate() : null;
    try {
      Files.createDirectories(serverRunDir);
      if (template != null && !Files.isRegularFile(template.resolve("level.dat"))) {
        generateServerWorldTemplate(template);
      }
      deleteRecursively(serverRunDir.resolve(world()));
      Files.writeString(serverRunDir.resolve("eula.txt"), "eula=true\n");
      Files.writeString(serverRunDir.resolve("server.properties"), serverProperties());
      stage(serverRunDir.resolve("config/minecheck"), serverScript, false);
      if (template != null) {
        copyWorld(template, serverRunDir.resolve(world()));
        getLogger()
            .lifecycle(
                "Minecheck: [server] reusing the generated world {} instead of regenerating it",
                template);
      }
    } catch (IOException e) {
      throw new GradleException("Minecheck: failed to stage the server run dir", e);
    }

    getLogger()
        .lifecycle(
            "Minecheck: [server] launching {} (script={}) with {}",
            getServerLoaderTask().get(),
            serverScript,
            serverSetupDir == null
                ? "a pinned deterministic world"
                : "the client-generated world from " + serverSetupDir);
    Files.deleteIfExists(serverResult);
    disableForgeConfigWatcher();
    stageNatives(serverRunDir, getServerLaunchFile());
    // The server's own JUL lines never reach the game's latest.log, so the capture is the only copy
    // of what it ran: the shape check reads the script start line back from it.
    Path serverLog = runLog(getServerRunDir().get(), "server");
    Process server =
        start(
            launcherBuilder(
                getServerLoaderTask().get(),
                serverSetupDir == null
                    ? List.of()
                    : List.of("-Ddh.serverSetupDir=" + serverSetupDir),
                descriptorPath(getServerLaunchFile()),
                false),
            "server",
            serverLog);

    stage(
        clientConfigDir,
        getCoordinator().getOrNull() != null ? getCoordinator().get() : getScript().get(),
        getCoordinator().isPresent());

    Path clientResult = getResultFile().get().getAsFile().toPath();
    Files.deleteIfExists(clientResult);
    stageNatives(Path.of(getRunDir().get()), getClientLaunchFile());

    getLogger()
        .lifecycle("Minecheck: [server] launching client in parallel {}", getLoaderTask().get());
    Path clientLog = runLog(getRunDir().get(), "client");
    Process client =
        start(
            launcherBuilder(
                getLoaderTask().get(), List.of(), descriptorPath(getClientLaunchFile()), true),
            "client",
            clientLog);
    RunResultDto clientVerdict = awaitVerdict(clientResult, verdictTimeout(), client, clientLog);
    int clientExit = waitExitAfterVerdict(clientVerdict, client, "client");
    getLogger().lifecycle("Minecheck: [server] client exited (code {})", clientExit);

    // The dedicated half is driven by the client: `server-features-server.lua` waits for a
    // `client-done:` cue before each next phase (600 s each), and `server-wait-stop.lua` and the
    // handoff script wait for the player to leave before they stop the server themselves. A client
    // that failed sends none of those cues, so nothing is left to wait for: sitting out the
    // server's
    // five-minute ceiling and then its 60-second exit grace only ended the run with "server did not
    // exit cleanly (code -1)" - blaming the server for the client's failure, five minutes after the
    // client had already written down what broke. Stop it and let the client's verdict be the
    // failure.
    boolean clientFailed =
        clientExit != 0
            || RunVerdict.of(clientVerdict, getExpectFailure().getOrElse(false)).isFailure();
    if (clientFailed) {
      stopLaunch(server);
      requireCleanExit(clientExit, "client");
      requirePassed(clientVerdict, "client");
    }

    RunResultDto serverVerdict = awaitVerdict(serverResult, Duration.ofMinutes(5), server);
    int serverExit = waitExitAfterVerdict(serverVerdict, server, "server");
    getLogger().lifecycle("Minecheck: [server] server exited (code {})", serverExit);

    requireCleanExit(clientExit, "client");
    requireCleanExit(serverExit, "server");
    requirePassed(clientVerdict, "client");
    requireObservations(List.of(clientVerdict, serverVerdict));
    // A configured server script's verdict is required, not optional: "secondary" describes its
    // role in the pairing, not whether its result is checked. A server that exits without writing
    // one has proved nothing, and skipping it here is exactly how a run goes green while half of it
    // was never verified.
    requirePassed(serverVerdict, "server-script");
  }

  /**
   * Pins the client's render/simulation distance so the integrated server never re-preps its spawn
   * region.
   *
   * <p>The integrated server starts with view distance 10 (its internal default), and {@code
   * IntegratedServer.tick} compares the client's options every tick; on a mismatch (e.g. client
   * options.txt says 12) it calls {@code setViewDistance(12)}, which re-runs spawn-region prep at
   * the larger radius as player-driven, incremental generation with no completion event. That
   * second prep is what leaves a freshly-created world saved mid-ring and makes the rejoin
   * re-generate it at 0% for tens of seconds on slow CI. Writing the client's options.txt with the
   * server's initial value makes the comparison equal every tick, so the synchronous {@code
   * prepareStartRegion} (radius 10, 21x21 chunks) is the ONLY spawn prep — it finishes before the
   * player spawns, the save is always complete, and the rejoin loads from disk instead of
   * regenerating.
   */
  /**
   * The template a client-started dedicated server boots from — the same eula and pinned {@code
   * server.properties} the orchestrator writes for a server it launches itself, so a server started
   * by the script and one started by the task are the same server.
   */
  private void stageServerStart() throws IOException {
    if (descriptorPath(getServerLaunchFile()) == null) {
      return;
    }
    Path template = serverStartTemplate();
    Files.createDirectories(template);
    Files.writeString(template.resolve("eula.txt"), "eula=true\n");
    Files.writeString(template.resolve("server.properties"), serverProperties());
  }

  private Path serverStartTemplate() {
    return getProject()
        .getLayout()
        .getBuildDirectory()
        .dir("minecheck/server-start")
        .get()
        .getAsFile()
        .toPath();
  }

  /**
   * What the client needs to start the run's dedicated server itself: the descriptor, the run dir,
   * the template, and the level it serves. Empty when the build stages no server or the paths are
   * not resolvable yet (a task run outside the orchestrator).
   */
  private List<String> serverControlProps() {
    Path descriptor = descriptorPath(getServerLaunchFile());
    String runDir = getServerRunDir().getOrNull();
    if (descriptor == null || runDir == null || runDir.isBlank()) {
      return List.of();
    }
    return List.of(
        "-Dminecheck.serverLaunch=" + descriptor,
        "-Dminecheck.serverRunDir=" + runDir,
        "-Dminecheck.serverTemplate=" + serverStartTemplate(),
        "-Dminecheck.serverPort=" + port(),
        "-Dminecheck.serverWorld=" + world());
  }

  private void stageClientOptions(Path runDir) throws IOException {
    Files.createDirectories(runDir);
    StringBuilder options = new StringBuilder();
    options.append("renderDistance:10\n").append("simulationDistance:10\n");
    // CI boots the client under Xvfb, which never gives the window focus. Vanilla then opens its
    // pause screen while pause-on-lost-focus is on — 1.20.1 Forge opens it as soon as the level
    // finishes loading — and every injected key goes to that screen instead of the game, so a
    // client-only suite sees a player that never moves. An unattended client must never pause, so
    // this is pinned for every profile, not just the capture one below.
    options.append("pauseOnLostFocus:false\n");
    if (screenshotProfile()) {
      // The deterministic capture profile. Everything here either changes what is drawn (graphics,
      // FOV, particles, clouds, GUI scale, window size) or when it is drawn (VSync, FPS cap), and
      // every one of those would make the same script produce a different PNG on a different run.
      // Authored settings that cannot be expressed here (time of day, weather, the world's seed)
      // belong to the script that created the world.
      options.append("overrideWidth:").append(screenshotWidth()).append('\n');
      options.append("overrideHeight:").append(screenshotHeight()).append('\n');
      options.append("guiScale:").append(screenshotGuiScale()).append('\n');
      options.append("forceUnicodeFont:false\n");
      options.append("graphicsMode:1\n"); // fancy, never fabulous
      options.append("ao:true\n");
      options.append("entityShadows:true\n");
      options.append("biomeBlendRadius:0\n");
      options.append("renderClouds:false\n");
      options.append("particles:2\n"); // minimal
      options.append("fov:70\n");
      options.append("fovEffectScale:0.0\n");
      options.append("screenEffectScale:0.0\n");
      options.append("bobView:false\n");
      options.append("gamma:0.5\n");
      options.append("enableVsync:false\n");
      options.append("maxFps:120\n");
      options.append("fullscreen:false\n");
      options.append("showSubtitles:false\n");
      options.append("reducedDebugInfo:false\n");
      // Chat stays *enabled* here even when captures must not contain it: the server refuses every
      // command from a client whose chat visibility is hidden ("chat.disabled.options"), and a run
      // that cannot run commands cannot set up a scene. The capture empties the chat lines itself
      // and reads the first frame drawn afterwards.
      options.append("chatVisibility:0\n");
      // Tutorial toasts and the multiplayer warning are timing-dependent overlays.
      options.append("tutorialStep:none\n");
      options.append("hideBundleTutorial:true\n");
      options.append("skipMultiplayerWarning:true\n");
      options.append("joinedFirstServer:true\n");
      // The system locale would otherwise pick the UI language.
      options.append("lang:en_us\n");
    }
    Files.writeString(runDir.resolve("options.txt"), options.toString());
    getLogger()
        .lifecycle(
            "Minecheck: pinned client options.txt (render/simulation distance 10{}) in {}",
            screenshotProfile()
                ? ", screenshot profile "
                    + screenshotWidth()
                    + "x"
                    + screenshotHeight()
                    + " guiScale "
                    + screenshotGuiScale()
                : "",
            runDir);
  }

  /**
   * Points Simple Voice Chat's listener at the player, so proximity follows the character rather
   * than whichever camera a human happens to be flying.
   *
   * <p>Minecam's premise is that the human never owns the player: with it installed they fly a
   * detached camera, and Simple Voice Chat's default ({@code freecam_mode = CAMERA}) then hears
   * whatever is around that camera. The mod ships the fix as a client setting, so this is staging,
   * not a patch.
   *
   * <p>The file is merged, never overwritten: the mod writes it on its first client boot with the
   * device and keybind choices a human made, and a test run has no business resetting those. With
   * no Minecam and no Simple Voice Chat installed the file is inert, and an installed version that
   * does not know the key ignores it the same way it ignores its own retired keys.
   */
  private void stageVoiceChatConfig(Path runDir) throws IOException {
    Path file = runDir.resolve("config/voicechat/voicechat-client.properties");
    String key = "freecam_mode";
    String value = "PLAYER";
    String existing = Files.exists(file) ? Files.readString(file) : "";
    Files.createDirectories(file.getParent());
    Files.writeString(file, mergeVoiceChatProperty(existing, key, value));
    getLogger().lifecycle("Minecheck: staged {}={} in {}", key, value, file);
  }

  /**
   * Returns {@code text} with {@code key=value} set, every other line untouched.
   *
   * <p>Separate from the task so the merge is testable without a run directory: the file is owned
   * by another mod, and the only two things that may happen to it are "this key is now PLAYER" and
   * "nothing else moved".
   */
  static String mergeVoiceChatProperty(String text, String key, String value) {
    List<String> lines = new ArrayList<>();
    if (!text.isEmpty()) {
      lines.addAll(List.of(text.split("\n", -1)));
      // A file ending in a newline splits into a trailing empty element; dropping it keeps the
      // rebuilt file from growing a blank line on every run.
      while (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
        lines.remove(lines.size() - 1);
      }
    }
    boolean replaced = false;
    for (int i = 0; i < lines.size(); i++) {
      String line = lines.get(i).trim();
      if (line.startsWith(key + "=") || line.startsWith(key + " =")) {
        lines.set(i, key + "=" + value);
        replaced = true;
        break;
      }
    }
    if (!replaced) {
      lines.add(key + "=" + value);
    }
    return String.join("\n", lines) + "\n";
  }

  // ---------------------------------------------------------------- screenshot profile

  private Duration verdictTimeout() {
    return Duration.ofMinutes(getVerdictTimeout().getOrElse(20));
  }

  private boolean screenshotProfile() {
    return getScreenshotProfile().getOrElse(false);
  }

  private int screenshotWidth() {
    return getScreenshotWidth().getOrElse(854);
  }

  private int screenshotHeight() {
    return getScreenshotHeight().getOrElse(480);
  }

  private int screenshotGuiScale() {
    return getScreenshotGuiScale().getOrElse(2);
  }

  private double screenshotScale() {
    return getScreenshotScale().getOrElse(1.0);
  }

  private boolean screenshotChatVisible() {
    return getScreenshotChatVisible().getOrElse(false);
  }

  /**
   * Builds the {@code server.properties} the plugin hands the server.
   *
   * <p>{@code spawn-animals} / {@code spawn-monsters} are deliberately NOT set to false here:
   * vanilla 1.19.2's {@code ServerWorld.shouldCancelSpawn} DISCARDS any animal/monster that
   * entity-ticks while they're false — including entities a server script spawns in the ticking
   * area around the joined player (they'd vanish within a second). Determinism is instead provided
   * by the loader's {@code doMobSpawning=false} gamerule (no dynamic spawns after worldgen) and the
   * pinned {@code level-seed}; worldgen still bakes animals into chunks either way, so scripts must
   * already target spawned entities by id/tag rather than whole-world counts.
   */
  private String serverProperties() {
    StringBuilder sb = new StringBuilder();
    sb.append("level-name=").append(world()).append('\n');
    sb.append("online-mode=false\n");
    // A dev server exists to be joined. A stale profile or a new version's default must not turn
    // the client away as "not whitelisted", which the harness can only retry until it times out.
    sb.append("white-list=false\n");
    sb.append("enforce-whitelist=false\n");
    sb.append("server-port=").append(port()).append('\n');
    sb.append("enforce-secure-profile=false\n");
    // The same superflat world the client-side scripts create by hand. The suites place blocks,
    // item drops and structures at fixed coordinates and assert on what they find there, while the
    // dedicated server was left on the default generator: on generated terrain those coordinates
    // hold whatever the seed produced, which is how the spawn phase refused a placement into air
    // on 1.18.1 while the same code passed on 1.18.2. Flat ground is the same surface on every seed
    // and every version, so a fixture written against it stays true.
    // `flat`, not `minecraft:flat`: 1.18.1's DedicatedServerProperties does not resolve the
    // namespaced form and silently falls back to normal generation (the world it produced spawned
    // the
    // player at y=63, on the surface of generated terrain).
    sb.append("level-type=flat\n");
    // A village or outpost landing on those coordinates would collide with exactly the same
    // assertions, and no suite asks the generator for one (structures are spawned explicitly).
    sb.append("generate-structures=false\n");
    // The layer stack is not written here either: `tests/flat-world.json` declares it once, and the
    // mods bundle and parse that same file when a script creates a client world. One description,
    // so the server's surface and the client's cannot disagree. A properties value cannot span
    // lines, hence the newline strip.
    Path flatWorld = getProject().getRootProject().file("tests/flat-world.json").toPath();
    String configured = getServerGeneratorSettings().getOrNull();
    try {
      String settings =
          configured != null ? configured : Files.readString(flatWorld).replace("\n", "");
      sb.append("generator-settings=").append(settings.replace("\n", "")).append('\n');
    } catch (IOException e) {
      throw new GradleException("could not read the flat world declaration " + flatWorld, e);
    }
    // The rest of the launch profile. Each of these is something a suite can otherwise trip over
    // and read as a mod bug: a test beyond the simulation distance is not ticking on the server, a
    // non-op cannot build inside spawn protection, and a stall kills a server whose watchdog is on.
    // Pinned here rather than left to the dev run's defaults, so "the test failed" and "the world
    // was set up differently" stay different sentences.
    sb.append("view-distance=").append(getViewDistance().getOrElse(10)).append('\n');
    sb.append("simulation-distance=").append(getSimulationDistance().getOrElse(10)).append('\n');
    // Vanilla's own values are the defaults, so pinning the profile changes nothing a suite
    // already relies on: a build opts into a different world by setting one of these.
    sb.append("spawn-protection=").append(getSpawnProtection().getOrElse(16)).append('\n');
    sb.append("gamemode=").append(getGamemode().getOrElse("survival")).append('\n');
    sb.append("difficulty=").append(getDifficulty().getOrElse("easy")).append('\n');
    sb.append("max-tick-time=").append(getMaxTickTime().getOrElse(60000)).append('\n');
    // The suites teleport an op player around and then punch from wherever it lands, so a survival
    // client is airborne for a tick or two — and vanilla kicks a survival player it sees flying
    // ("Flying is not enabled on this server"). On 1.11 that kick lands mid-session and drops the
    // connection the merged server-features suite runs over, after which both halves wait on each
    // other's cues until their timeouts. A test server has no use for the anti-flight check.
    sb.append("allow-flight=true\n");
    String seed = getLevelSeed().getOrNull();
    if (seed != null && !seed.isBlank()) {
      sb.append("level-seed=").append(seed).append('\n');
    }
    return sb.toString();
  }

  // ---------------------------------------------------------------- verdict

  /**
   * Asserts the run's verdict. Normally a passing verdict passes the task; with {@link
   * #getExpectFailure()} a FAILED verdict is the expected outcome (negative tests of the fail
   * path). In both modes a missing verdict (crashed process) is always a task failure.
   */
  private void requirePassed(RunResultDto result, String what) {
    if (result == null) {
      // Without this the missing file surfaces as a NullPointerException with no message at all:
      // a run that exited before its verdict reached disk has to say so.
      throw new GradleException(
          "Minecheck lifecycle test FAILED: "
              + what
              + " exited without writing a run result — its script stopped before the verdict"
              + " reached disk");
    }
    RunVerdict verdict = RunVerdict.of(result, getExpectFailure().getOrElse(false));
    if (verdict.isFailure()) {
      throw new GradleException(
          "Minecheck lifecycle test FAILED (" + what + "): " + verdict.detail());
    }
    getLogger().lifecycle("Minecheck: {} {}", what, verdict.summary());
  }

  /** A game process that didn't exit 0 hung (or crashed) after writing its verdict. */
  private void requireCleanExit(int exit, String what) {
    if (exit != 0) {
      throw new GradleException(
          "Minecheck lifecycle test FAILED: "
              + what
              + " did not exit cleanly (code "
              + exit
              + ") — the JVM hung or crashed after the run");
    }
  }

  /**
   * Polls for the run verdict, giving up early (before the deadline) if the game process is already
   * dead and no verdict file was written — a crashed process will never produce one, so don't sit
   * out the full deadline.
   */
  /**
   * How long a launch is given to get as far as starting its script.
   *
   * <p>Without this, a game that boots and then never ticks — the 1.4.7 client never reaches its
   * first tick — sits on the whole verdict timeout, and a checkpoint task of three launches spends
   * an hour saying nothing. The launch is stopped instead, with the reason.
   *
   * <p>It times silence, not the whole boot: every byte the launch writes pushes it out again, so a
   * client still loading its mods on a busy runner is not stopped for being slow, while one that
   * has written nothing for four minutes still is. The verdict timeout stays the hard ceiling.
   */
  private static final Duration STARTUP_BUDGET = Duration.ofMinutes(4);

  /**
   * How long a game that has already written its verdict is given to exit on its own.
   *
   * <p>A shutdown that is only slow — every dimension saved, a non-daemon loader thread taking its
   * time — is not a hung one, and a minute was not enough for it on a loaded runner: the process
   * then exits cleanly well after the harness had already called it a crash.
   */
  private static final Duration EXIT_BUDGET = Duration.ofMinutes(5);

  private RunResultDto awaitVerdict(Path resultFile, Duration giveUp, Process p)
      throws IOException {
    return awaitVerdict(resultFile, giveUp, p, null);
  }

  private RunResultDto awaitVerdict(Path resultFile, Duration giveUp, Process p, Path logFile)
      throws IOException {
    long deadline = System.currentTimeMillis() + giveUp.toMillis();
    long startupDeadline = System.currentTimeMillis() + STARTUP_BUDGET.toMillis();
    long lastLogSize = -1;
    while (System.currentTimeMillis() < deadline) {
      if (Files.exists(resultFile)) {
        try {
          RunResultDto r =
              GSON.fromJson(
                  Files.readString(resultFile, StandardCharsets.UTF_8), RunResultDto.class);
          if (r != null) {
            return r;
          }
        } catch (IOException ignored) { }
      }
      if (p != null && !p.isAlive()) {
        return null;
      }
      if (logFile != null && !scriptStarted(logFile)) {
        long logSize = logSize(logFile);
        if (logSize != lastLogSize) {
          // Still writing: a slow boot, not a stuck one.
          lastLogSize = logSize;
          startupDeadline = System.currentTimeMillis() + STARTUP_BUDGET.toMillis();
        }
        if (System.currentTimeMillis() > startupDeadline) {
          // A game that is stuck rather than dead leaves nothing to read but a thread dump, and the
          // dump is what says where it stopped: SIGQUIT writes it to the same stderr the log holds.
          threadDump(p);
          p.destroyForcibly();
          throw new GradleException(
              "Minecheck: the launch wrote nothing for "
                  + STARTUP_BUDGET.toMinutes()
                  + " minutes and never started its script (its output is in "
                  + logFile
                  + "); it is stopped rather than left for the "
                  + giveUp.toMinutes()
                  + "-minute verdict timeout");
        }
      }
      sleep(2000);
    }
    return null;
  }

  /** Writes a thread dump of {@code p} to its stderr, so the launch's log says where it stopped. */
  private static void threadDump(Process p) {
    try {
      new ProcessBuilder("kill", "-3", String.valueOf(p.pid()))
          .redirectErrorStream(true)
          .start()
          .waitFor(10, TimeUnit.SECONDS);
      sleep(3000);
    } catch (Exception ignored) {
      // No `kill` (or no permission): the launch is stopped without one, which is all that matters.
    }
  }

  /** Whether a launch's own log shows the script engine running. */
  /** The current length of a launch's log, or -1 while it cannot be read. */
  private static long logSize(Path logFile) {
    try {
      return Files.size(logFile);
    } catch (IOException e) {
      return -1;
    }
  }

  private static boolean scriptStarted(Path logFile) {
    try {
      String text = Files.readString(logFile, StandardCharsets.UTF_8);
      return text.contains("Minecheck script started")
          || text.contains("Minecheck script finished");
    } catch (IOException e) {
      return false;
    }
  }

  /**
   * Stops a launch that will not stop itself: a normal shutdown first, so logs are flushed and a
   * save gets its chance, then a forced one. Used when the run is already over and the process is
   * only holding the task open.
   */
  private static void stopLaunch(Process p) {
    if (p == null || !p.isAlive()) {
      return;
    }
    p.destroy();
    try {
      if (!p.waitFor(30, TimeUnit.SECONDS)) {
        p.destroyForcibly();
        p.waitFor(10, TimeUnit.SECONDS);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      p.destroyForcibly();
    }
  }

  /**
   * Waits for a launch that has already written its verdict to stop, and stops it if it does not.
   *
   * <p>The verdict is the run's answer, so a shutdown that outlasts the exit budget is a slow one,
   * not a second verdict: the oldest loaders' clients save every dimension and then hold the JVM
   * open past five minutes on a packed runner, and failing the leg for that says nothing about the
   * mod under test. Such a launch is force-stopped here and the leg continues with what it wrote; a
   * launch that wrote no verdict is left to fail on its own, and a failing verdict still fails
   * through {@code requirePassed}.
   */
  private int waitExitAfterVerdict(RunResultDto verdict, Process p, String what) {
    int exit = waitExit(p, EXIT_BUDGET);
    if (exit != -1 || verdict == null) {
      return exit;
    }
    getLogger()
        .warn(
            "Minecheck: the {} wrote its verdict and was still running {} minutes later; stopping it"
                + " (a shutdown that slow is not a failure of the run)",
            what,
            EXIT_BUDGET.toMinutes());
    stopLaunch(p);
    return 0;
  }

  private int waitExit(Process p, Duration giveUp) {
    if (p == null) {
      return -1;
    }
    try {
      return p.waitFor(giveUp.toMillis(), TimeUnit.MILLISECONDS) ? p.exitValue() : -1;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return -1;
    }
  }

  // ---------------------------------------------------------------- staging

  /**
   * Re-states Forge 1.21's {@code disableConfigWatcher} in the server run dir before every launch.
   *
   * <p>Forge reads the key but drops it when it corrects {@code fml.toml}, so a file written once
   * only covers the first server: the next process starts with no key and brings the watcher back.
   * Its NightConfig executor is a non-daemon thread that FML never stops, so a server that ran
   * {@code stop} saves every dimension and then keeps the JVM alive until the harness gives up. The
   * watcher only reloads a config edited on disk mid-run, which no test does. Fabric and Quilt
   * never read {@code fml.toml}, so the other loaders are left alone.
   */
  /**
   * Extracts the platform natives a direct launch needs into {@code <run>/natives}.
   *
   * <p>The suites launch the JVM straight from the launch descriptor instead of through {@code
   * runClient}, and a descriptor-only launch never runs the step that unpacks the native libraries.
   * The classpath still names the {@code -natives-<os>} jars, and the descriptor's {@code
   * -Djava.library.path} points at this directory, so unpacking them here is what makes {@code
   * System.loadLibrary("lwjgl")} find the library. Only entries with this host's extension are
   * taken, which picks the host's classifier out of the classpath without naming an OS.
   */
  private void stageNatives(Path runDir, RegularFileProperty launchFile) throws IOException {
    Path descriptor = descriptorPath(launchFile);
    if (descriptor == null || !Files.isRegularFile(descriptor)) {
      return;
    }
    String classpath = parseDescriptor(descriptor).get("classpath");
    if (classpath == null) {
      return;
    }
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    String extension = os.contains("win") ? ".dll" : os.contains("mac") ? ".dylib" : ".so";
    Path natives = runDir.resolve("natives");
    Files.createDirectories(natives);
    for (String entry : classpath.split(File.pathSeparator)) {
      File jar = new File(entry);
      if (!jar.isFile() || !jar.getName().contains("-natives-")) {
        continue;
      }
      try (ZipFile zip = new ZipFile(jar)) {
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
          ZipEntry zipEntry = entries.nextElement();
          if (zipEntry.isDirectory() || !zipEntry.getName().endsWith(extension)) {
            continue;
          }
          Path target = natives.resolve(Path.of(zipEntry.getName()).getFileName().toString());
          try (InputStream in = zip.getInputStream(zipEntry)) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
          }
        }
      }
    }
  }

  private void disableForgeConfigWatcher() throws IOException {
    if (!isForge121OrNewer(getServerLoaderTask().get())) {
      return;
    }
    Path file = Path.of(getServerRunDir().get()).resolve("config/fml.toml");
    Files.createDirectories(file.getParent());
    List<String> lines =
        Files.isRegularFile(file) ? new ArrayList<>(Files.readAllLines(file)) : new ArrayList<>();
    String key = "disableConfigWatcher";
    int index = -1;
    for (int i = 0; i < lines.size(); i++) {
      if (lines.get(i).trim().startsWith(key)) {
        index = i;
        break;
      }
    }
    if (index >= 0) {
      lines.set(index, key + " = true");
    } else {
      lines.add(key + " = true");
    }
    Files.write(file, lines, StandardCharsets.UTF_8);
  }

  /**
   * Whether the server task belongs to Forge 1.21 or newer.
   *
   * <p>The lifecycle suite now runs one task per Stonecutter node ({@code
   * :1.21.4-forge:runServer}), not only the four {@code :<loader>-mod} projects, so the project
   * name is what identifies the loader: {@code forge-mod}, or a {@code <mc>-forge} node whose
   * {@code <mc>} is 1.21+.
   */
  private static boolean isForge121OrNewer(String serverLoaderTask) {
    int end = serverLoaderTask.lastIndexOf(':');
    if (end <= 0) {
      return false;
    }
    String path = serverLoaderTask.substring(0, end);
    String name = path.substring(path.lastIndexOf(':') + 1);
    if (name.equals("forge-mod")) {
      return true;
    }
    if (!name.endsWith("-forge")) {
      return false;
    }
    String[] parts = name.substring(0, name.length() - "-forge".length()).split("\\.");
    try {
      int major = Integer.parseInt(parts[0]);
      int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
      return major > 1 || (major == 1 && minor >= 21);
    } catch (NumberFormatException e) {
      return false;
    }
  }

  /**
   * Stages scripts into {@code configDir/scripts} and writes {@code config.json} pointing {@code
   * "coordinator"} when {@code coordinator=true}, else {@code "script"}.
   */
  private void stage(Path configDir, String scriptName, boolean coordinator) throws IOException {
    Files.createDirectories(configDir.resolve("scripts"));
    Path scriptsDir = Path.of(getScriptsDir().get());
    Path from = scriptsDir.resolve(scriptName);
    if (!Files.exists(from)) {
      throw new GradleException("Minecheck: script not found in scripts dir: " + from);
    }
    try (var stream = Files.list(scriptsDir)) {
      stream
          .filter(Files::isRegularFile)
          .forEach(
              f -> {
                try {
                  Files.copy(
                      f,
                      configDir.resolve("scripts").resolve(f.getFileName()),
                      StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                  // best-effort staging
                }
              });
    }

    Map<String, Object> config = new LinkedHashMap<>();
    config.put(coordinator ? "coordinator" : "script", scriptName);
    config.put("failMode", "exit");
    // 300 s, not 60: every wait is a tick-driven bump against this budget, and a lifecycle run is
    // slow on the CI runners. A dedicated server there takes 70-120 s to report "Done", and the
    // client is launched in parallel with it, so a join's budget has to outlast the server's own
    // startup. The Forge client's first world load was still at 43% of spawn prep when a 60 s
    // budget expired, which failed the run with nothing wrong in the world it was loading.
    // This is a ceiling, not an expectation: a world load that is still advancing runs until it,
    // and one that has stopped advancing is reported after a minute of no movement.
    config.put("defaultTimeout", 300);
    if (screenshotProfile()) {
      // The same profile the options.txt above pins, told to the mod: it needs these for the
      // capture itself (which frame size to expect, the GUI scale for `unit = "gui"` regions) and
      // writes them into profile.json so a baseline records the settings that produced it.
      config.put("screenshotWidth", screenshotWidth());
      config.put("screenshotHeight", screenshotHeight());
      config.put("screenshotGuiScale", screenshotGuiScale());
      config.put("screenshotScale", screenshotScale());
      config.put("screenshotChatVisible", screenshotChatVisible());
    }
    if (getVisible().getOrElse(false) && !getViewWindow().isPresent()) {
      // The game's window stays unmapped, and this is the window the run is watched through
      // instead; see the property's javadoc.
      config.put("viewWindow", true);
    }
    if (getViewWindow().isPresent()) {
      config.put("viewWindow", getViewWindow().get());
    }
    if (getProgressBar().isPresent()) {
      config.put("progressBar", getProgressBar().get());
    }
    if (screenshotProfile() || getOwnTickClock().getOrElse(false)) {
      // The suite owns the clock: it settles a scene by stepping a fixed tick count and captures
      // while the world is held, so a frame is a function of the script rather than of how fast the
      // runner drew frames. A gameplay suite that needs tick counts asks for the same thing with
      // the task's ownTickClock property, without the capture profile. Every other run keeps
      // vanilla's twenty ticks a second.
      config.put("ownTickClock", true);
    }
    Files.writeString(configDir.resolve("config.json"), GSON.toJson(config) + "\n");
    getLogger()
        .lifecycle(
            "Minecheck: staged config.json ({}={}) into {}",
            coordinator ? "coordinator" : "script",
            scriptName,
            configDir);
  }

  // ---------------------------------------------------------------- process helpers

  /**
   * The launch's system properties plus the pinned player name, when the build set one: the game
   * reads it back as {@code minecheck.playerName()}, on both sides, so a server script and a client
   * script agree on who is joining without either repeating the literal.
   */
  private List<String> withPlayerName(List<String> systemProps) {
    if (!getPlayerName().isPresent() && !getTests().isPresent()) {
      return systemProps;
    }
    List<String> all = new ArrayList<>(systemProps);
    if (getPlayerName().isPresent()) {
      all.add("-Dminecheck.playerName=" + getPlayerName().get());
    }
    if (getTests().isPresent()) {
      all.add("-Dminecheck.tests=" + getTests().get());
    }
    return all;
  }

  /**
   * Builds the launch command. When the loader produced a launch descriptor ({@code
   * devHelper*Launch} task), the game runs as a plain {@code java} process launched directly by
   * this build — true OS-process parallelism with no child {@code ./gradlew} (so no Gradle
   * project-lock serialization between client and server). Falls back to invoking {@code
   * gradleTask} via the wrapper otherwise.
   *
   * @param systemProps extra {@code -Dkey=value} JVM system properties
   * @param client whether this is the run's client: the side that needs a display, and the one that
   *     may start the run's dedicated server itself (the dedicated server is headless)
   */
  private ProcessBuilder launcherBuilder(
      String gradleTask, List<String> systemProps, Path descriptorFile, boolean client) {
    systemProps = withPlayerName(systemProps);
    List<String> cmd = new ArrayList<>();
    if (client && !visible() && getXvfbRun().getOrElse(true) && needsX11()) {
      // Xvfb is an X11 server, so a host without one has nothing to prepend: macOS and Windows have
      // a window server of their own and no `xvfb-run` to call, and asking for it there fails the
      // launch with a missing executable instead of running headless.
      cmd.add(resolveExecutable("xvfb-run"));
      cmd.add("-a");
    }
    if (descriptorFile == null || !Files.isRegularFile(descriptorFile)) {
      getLogger()
          .lifecycle(
              "Minecheck: no launch descriptor at {}, falling back to wrapper task {}",
              descriptorFile,
              gradleTask);
      cmd.add(getGradleCommand().getOrElse("./gradlew"));
      cmd.add("-p");
      cmd.add(".");
      cmd.addAll(systemProps);
      cmd.add(gradleTask);
      cmd.add("--console=plain");
      return new ProcessBuilder(cmd);
    }

    Map<String, String> d = parseDescriptor(descriptorFile);
    String classpath = d.get("classpath");
    String mainClass = d.get("mainClass");
    if (classpath == null || mainClass == null) {
      throw new GradleException(
          "Minecheck: launch descriptor "
              + descriptorFile
              + " is missing classpath/mainClass; is it a devHelper*Launch output?");
    }
    String java = d.get("javaExecutable");
    cmd.add(java != null && !java.isBlank() ? java : javaExecutable());
    List<String> jvmArgs = LaunchDescriptor.splitList(d.get("jvmArgs"));
    if (client && isMacOs() && !jvmArgs.contains("-XstartOnFirstThread")) {
      // GLFW has to own the main thread on macOS, and the official launcher is what normally says
      // so; a descriptor-only launch has nobody else to add it, and the client dies creating its
      // window before any script runs.
      cmd.add("-XstartOnFirstThread");
    }
    cmd.add("-cp");
    cmd.add(classpath);
    for (String p : systemProps) {
      cmd.add(p);
    }
    if (client) {
      // A client may start the run's dedicated server itself (minecheck.startServer).
      for (String p : serverControlProps()) {
        cmd.add(p);
      }
    }
    for (String p : jvmArgs) {
      cmd.add(p);
    }
    for (String s : LaunchDescriptor.splitList(d.get("systemProperties"))) {
      cmd.add("-D" + s);
    }
    cmd.add(mainClass);
    cmd.addAll(LaunchDescriptor.splitList(d.get("args")));

    ProcessBuilder pb = new ProcessBuilder(cmd);
    String wd = d.get("workingDir");
    if (wd != null && !wd.isBlank()) {
      pb.directory(new File(wd));
    }

    pb.environment().putAll(LaunchDescriptor.parseEnvironment(d.get("environment")));
    if (client && visible() && needsX11()) {
      // No Xvfb for a watched run: it draws on the display its watcher is using, through the view
      // window the staged config asked for. macOS and Windows name their display to nobody, so
      // there is no variable to hand over there.
      pb.environment().put("DISPLAY", visibleDisplay());
    }
    return pb;
  }

  /** Whether this run was asked to show its frames on the machine's own display. */
  private boolean visible() {
    return getVisible().getOrElse(false);
  }

  /**
   * Whether this host needs the X11 answers at all: a {@code DISPLAY} to hand a watched run and
   * {@code xvfb-run} for a headless one. Only Linux does - macOS and Windows have a window server
   * that needs no variable naming it, and neither ships an Xvfb.
   */
  static boolean needsX11(String osName) {
    return osName != null && osName.toLowerCase(Locale.ROOT).contains("linux");
  }

  private static boolean needsX11() {
    return needsX11(System.getProperty("os.name", ""));
  }

  /** Whether this host is macOS, where GLFW has to own the main thread. */
  static boolean isMacOs(String osName) {
    return osName != null && osName.toLowerCase(Locale.ROOT).contains("mac");
  }

  private static boolean isMacOs() {
    return isMacOs(System.getProperty("os.name", ""));
  }

  /**
   * The display a visible run draws on: the one this build can itself see. A daemon started from a
   * desktop session has it; one started by CI or a headless IDE server does not, and a run that was
   * asked to be watched has to say so instead of drawing into the void.
   */
  private static String visibleDisplay() {
    String display = System.getenv("DISPLAY");
    if (display == null || display.isBlank()) {
      throw new GradleException(
          "Minecheck: this run was asked to show its window (MINECHECK_VISIBLE), but this build has"
              + " no DISPLAY to show it on. Start the Gradle daemon from a session that has one"
              + " (`./gradlew --stop`, then run this again), or drop the request to run headless.");
    }
    return display;
  }

  /**
   * The absolute path to the JVM's own {@code java} binary, so launching the game never depends on
   * the Gradle daemon's PATH (which is often minimal when the daemon was started by an IDE's gradle
   * server).
   */
  private static String javaExecutable() {
    String home = System.getProperty("java.home");
    if (home != null) {
      Path p = Path.of(home, "bin", "java");
      if (Files.isExecutable(p)) {
        return p.toString();
      }
    }
    return "java";
  }

  /**
   * Resolves an executable to an absolute path by scanning the daemon's PATH plus common locations,
   * falling back to the bare name (which will then rely on the child's PATH). Prevents ENOENT for
   * tools like {@code xvfb-run} that are on the user's login PATH but not on the Gradle daemon's.
   */
  private static String resolveExecutable(String name) {
    List<String> dirs = new ArrayList<>();
    String path = System.getenv("PATH");
    if (path != null) {
      for (String d : path.split(File.pathSeparator)) {
        if (!d.isBlank()) {
          dirs.add(d);
        }
      }
    }
    dirs.add("/usr/local/bin");
    dirs.add("/usr/bin");
    dirs.add("/bin");
    for (String d : dirs) {
      Path p = Path.of(d, name);
      if (Files.isExecutable(p)) {
        return p.toString();
      }
    }
    return name;
  }

  /** Parses the {@code key=value} descriptor file written by {@code devHelper*Launch}. */
  private static Map<String, String> parseDescriptor(Path f) {
    try {
      Map<String, String> m = new LinkedHashMap<>();
      for (String line : Files.readAllLines(f, StandardCharsets.UTF_8)) {
        int eq = line.indexOf('=');
        if (eq <= 0) {
          continue;
        }
        m.put(line.substring(0, eq), line.substring(eq + 1));
      }
      return m;
    } catch (IOException e) {
      throw new GradleException("Minecheck: could not read launch descriptor " + f, e);
    }
  }

  private Process start(ProcessBuilder pb, String label) throws IOException {
    return start(pb, label, null);
  }

  /**
   * Starts a process, forwarding its output to the build log — and, when {@code logFile} is given,
   * to that file as well. The copy on disk is what the live driver reads to find the listener's
   * port, and what is left behind to read after a failed run.
   */
  private Process start(ProcessBuilder pb, String label, Path logFile) throws IOException {
    if (pb.directory() == null) {
      pb.directory(getProject().getRootDir());
    }
    pb.redirectErrorStream(true);
    Process p = pb.start();
    String lp = label == null ? "" : label;
    java.io.OutputStream fileOut = null;
    if (logFile != null) {
      Files.createDirectories(logFile.getParent());
      fileOut = Files.newOutputStream(logFile);
    }
    final java.io.OutputStream sink = fileOut;
    new Thread(
            () -> {
              try {
                InputStream in = p.getInputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                  System.out.write(buf, 0, n);
                  if (sink != null) {
                    sink.write(buf, 0, n);
                    sink.flush();
                  }
                }
              } catch (IOException ignored) { } finally {
                if (sink != null) {
                  try {
                    sink.close();
                  } catch (IOException ignored) { }
                }
              }
            },
            "dh-forward-" + lp)
        .start();
    return p;
  }

  /** The per-phase log file under the run dir ({@code logs/<label>.log}). */
  private Path runLog(String runDir, String label) {
    return Path.of(runDir).resolve("logs").resolve(label + ".log");
  }

  /** Recursively deletes a directory tree (no-op if absent). */
  private static void deleteRecursively(Path dir) throws IOException {
    if (!Files.exists(dir)) {
      return;
    }
    try (var stream = Files.walk(dir)) {
      stream
          .sorted(Comparator.reverseOrder())
          .forEach(
              p -> {
                try {
                  Files.deleteIfExists(p);
                } catch (IOException ignored) { }
              });
    }
  }

  private static void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private String world() {
    return getWorldName().getOrElse("minecheck_world");
  }

  private String port() {
    return getServerPort().getOrElse("25565");
  }

  /** Holds a FIFO open read-write so a reader on the server's stdin never sees EOF. */
  static final class ViaFifo {
    private RandomAccessFile raf;

    ViaFifo(String path) throws IOException {
      raf = new RandomAccessFile(path, "rw");
    }

    void close() {
      try {
        if (raf != null) {
          raf.close();
        }
      } catch (IOException ignored) { }
    }
  }
}
