package net.minecheck.common.script;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.config.ConfigData;
import net.minecheck.common.net.PacketChannel;
import net.minecheck.common.net.PacketInbox;
import net.minecheck.common.progress.ProgressListener;
import net.minecheck.common.result.ExpectRecord;
import net.minecheck.common.result.RunResult;
import net.minecheck.common.result.RunResultWriter;
import net.minecheck.common.tick.TickClock;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.ProgressSnapshot;
import net.minecheck.platform.api.ServerPlatform;
import net.minecheck.platform.api.net.PacketValue;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaThread;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.jse.JsePlatform;

/**
 * Runs a Lua script cooperatively with the client tick loop.
 *
 * <p>The script executes inside a LuaJ coroutine on the client thread. Java-side actions suspend
 * the coroutine by calling {@code globals.yield(...)}; the engine resumes it once per client tick
 * (driven by the loader's tick event) until the script finishes or errors.
 */
public final class ScriptEngine {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private final PlatformServices services;
  private final ClientPlatform client;
  private final ServerPlatform server;
  private final ConfigData config;
  private final Path scriptFile;

  /** Where the CI result contract is written (config/minecheck/run-result.json). */
  private final Path resultFile;

  private final LongSupplier clock;

  /** The script-facing packet surface; drains the loader-fed inbox once per tick. */
  private final PacketChannel packets;

  private static final String INTERNAL_CHUNK_QUERY = "__minecheck_internal_chunk_query";
  private static final String INTERNAL_CHUNK_RESPONSE = "__minecheck_internal_chunk_response";

  /** Remote chunk-state query bridge between a client and a dedicated server script. */
  private final Map<String, String> chunkQueryByKey = new HashMap<>();

  private final Map<String, String> chunkQueryKeyById = new HashMap<>();
  private final Map<String, Boolean> freshRemoteChunkResults = new HashMap<>();
  private final Map<String, Boolean> lastRemoteChunkResults = new HashMap<>();
  private long chunkQuerySequence;

  /** Third-party actions/wait conditions exposed as {@code minecheck.ext} (empty when none). */
  private final PluginRegistry plugins;

  private Globals globals;
  private LuaThread coroutine;
  private boolean finished;
  private boolean failed;
  private String failureMessage;
  private final java.util.List<ExpectRecord> expects = new java.util.ArrayList<>();

  /** Named values a suite's committed baseline is compared against; empty for ordinary runs. */
  private final java.util.Map<String, String> observations = new java.util.LinkedHashMap<>();

  /**
   * Live listeners and connections the script opened (see {@code minecheck.listen}). They are
   * closed when the run ends, however it ends: a bound port outliving its script would make the
   * next run fail to bind, and a leaked connection would keep a dev program talking to a game that
   * has already moved on.
   */
  private final java.util.List<AutoCloseable> live = new java.util.ArrayList<>();

  public ScriptEngine(PlatformServices services, ConfigData config, Path scriptFile) {
    this(
        services,
        config,
        scriptFile,
        null,
        System::currentTimeMillis,
        new PluginRegistry(services.dedicatedServer()));
  }

  public ScriptEngine(
      PlatformServices services, ConfigData config, Path scriptFile, LongSupplier clock) {
    this(services, config, scriptFile, null, clock, new PluginRegistry(services.dedicatedServer()));
  }

  public ScriptEngine(
      PlatformServices services,
      ConfigData config,
      Path scriptFile,
      Path resultFile,
      LongSupplier clock) {
    this(
        services,
        config,
        scriptFile,
        resultFile,
        clock,
        new PluginRegistry(services.dedicatedServer()));
  }

  /**
   * Full constructor. {@code plugins} carries the third-party actions/wait conditions discovered by
   * the composition root ({@code MinecheckBootstrap}); unit tests pass their own registry.
   */
  public ScriptEngine(
      PlatformServices services,
      ConfigData config,
      Path scriptFile,
      Path resultFile,
      LongSupplier clock,
      PluginRegistry plugins) {
    this.services = services;
    this.client = services.client();
    this.server = services.server();
    this.config = config;
    this.scriptFile = scriptFile;
    this.resultFile = resultFile;
    this.clock = pacedClock(clock);
    this.plugins = plugins == null ? new PluginRegistry(services.dedicatedServer()) : plugins;
    this.packets = new PacketChannel(services.network(), PacketInbox.instance(), this::failScript);
    packets.registerInternal(INTERNAL_CHUNK_QUERY, this::handleInternalChunkQuery);
    packets.registerInternal(INTERNAL_CHUNK_RESPONSE, this::handleInternalChunkResponse);
  }

  /**
   * Sends a chunk-state query to the dedicated server when the client cannot answer it locally.
   * Returns null when the transport refused to send; otherwise the query id for {@link
   * #pollRemoteChunkLoaded(int, int, String)} is tracked by key.
   */
  public Boolean requestRemoteChunkLoaded(int chunkX, int chunkZ, String dimension) {
    String key = chunkKey(chunkX, chunkZ, dimension);
    Boolean fresh = freshRemoteChunkResults.remove(key);
    if (fresh != null) return fresh;
    if (chunkQueryByKey.containsKey(key)) return null;
    String id = Long.toString(++chunkQuerySequence);
    List<PacketValue> args = new ArrayList<>();
    args.add(new PacketValue.Str(id));
    args.add(PacketValue.number(chunkX));
    args.add(PacketValue.number(chunkZ));
    if (dimension == null || dimension.isBlank()) {
      args.add(new PacketValue.Nil());
    } else {
      args.add(new PacketValue.Str(dimension));
    }
    boolean sent = packets.send(INTERNAL_CHUNK_QUERY, args);
    if (!sent) {
      return null;
    }
    chunkQueryByKey.put(key, id);
    chunkQueryKeyById.put(id, key);
    return null;
  }

  /**
   * Issues a request if one is not already in flight and returns a fresh answered value, else null.
   */
  public Boolean pollRemoteChunkLoaded(int chunkX, int chunkZ, String dimension) {
    Boolean fresh = requestRemoteChunkLoaded(chunkX, chunkZ, dimension);
    return fresh;
  }

  /** Triggers an asynchronous query and returns the last known answer for a predicate read. */
  public Boolean remoteChunkLoadedPredicate(int chunkX, int chunkZ, String dimension) {
    Boolean fresh = freshRemoteChunkResults.remove(chunkKey(chunkX, chunkZ, dimension));
    if (fresh != null) {
      lastRemoteChunkResults.put(chunkKey(chunkX, chunkZ, dimension), fresh);
      return fresh;
    }
    requestRemoteChunkLoaded(chunkX, chunkZ, dimension);
    return lastRemoteChunkResults.get(chunkKey(chunkX, chunkZ, dimension));
  }

  private static String chunkKey(int chunkX, int chunkZ, String dimension) {
    return chunkX + "," + chunkZ + "," + (dimension == null ? "" : dimension);
  }

  private void handleInternalChunkQuery(List<PacketValue> args) {
    if (server == null || args.size() < 4) return;
    String id = stringArg(args.get(0));
    if (id == null) return;
    int x = intArg(args.get(1), 0);
    int z = intArg(args.get(2), 0);
    String dimension = stringArg(args.get(3));
    boolean loaded;
    try {
      loaded = server.isChunkLoaded(x, z, dimension);
    } catch (RuntimeException e) {
      loaded = false;
    }
    List<PacketValue> reply = new ArrayList<>();
    reply.add(new PacketValue.Str(id));
    reply.add(new PacketValue.Bool(loaded));
    packets.send(INTERNAL_CHUNK_RESPONSE, reply);
  }

  private void handleInternalChunkResponse(List<PacketValue> args) {
    if (client == null || args.size() < 2) return;
    String id = stringArg(args.get(0));
    if (id == null) return;
    boolean loaded = boolArg(args.get(1));
    String key = chunkQueryKeyById.remove(id);
    if (key == null) return;
    chunkQueryByKey.remove(key);
    freshRemoteChunkResults.put(key, loaded);
    lastRemoteChunkResults.put(key, loaded);
  }

  private static String stringArg(PacketValue value) {
    if (value instanceof PacketValue.Str) return ((PacketValue.Str) value).value();
    if (value instanceof PacketValue.Bytes) {
      return new String(
          ((PacketValue.Bytes) value).value(), java.nio.charset.StandardCharsets.UTF_8);
    }
    return null;
  }

  private static int intArg(PacketValue value, int fallback) {
    if (value instanceof PacketValue.Int) return ((PacketValue.Int) value).value();
    if (value instanceof PacketValue.Long) return (int) ((PacketValue.Long) value).value();
    if (value instanceof PacketValue.Double) return (int) ((PacketValue.Double) value).value();
    return fallback;
  }

  private static boolean boolArg(PacketValue value) {
    return value instanceof PacketValue.Bool && ((PacketValue.Bool) value).value();
  }

  /** The phases whose bodies are running, innermost first; see {@code minecheck.phase}. */
  private final java.util.ArrayDeque<PhaseState> phases = new java.util.ArrayDeque<>();

  /** One open phase: what it is called, its budget, when that expires, and its bar slice. */
  private record PhaseState(
      String name, double seconds, long deadline, long startedAt, double expectedSeconds) {}

  private ProgressListener progressListener;
  private PhaseManifest manifest = new PhaseManifest(java.util.List.of());
  private TestPlan plan = new TestPlan(java.util.List.of(), java.util.List.of());
  private boolean inTest;
  private boolean inSetup;
  private String testName;
  private int testIndex;
  private int testTotal;
  private java.util.Set<String> plannedTests = java.util.Set.of();
  private boolean testFailed;
  private String testFailureMessage;
  private boolean failureSeen;

  public void setProgressListener(ProgressListener listener) {
    this.progressListener = listener;
  }

  public void setManifest(PhaseManifest manifest) {
    this.manifest = manifest == null ? new PhaseManifest(java.util.List.of()) : manifest;
  }

  public PhaseManifest manifest() {
    return manifest;
  }

  /**
   * Installs the coordinator's plan, applying {@code -Pminecheck.tests} selection. The plan has
   * already had its {@code when} predicates evaluated, so this method only selects and validates.
   */
  public void setPlan(TestPlan plan) {
    TestPlan incoming =
        plan == null ? new TestPlan(java.util.List.of(), java.util.List.of()) : plan;
    java.util.Set<String> seen = new java.util.HashSet<>();
    for (TestSpec spec : incoming.setups()) {
      if (!seen.add(spec.name())) {
        throw new IllegalArgumentException("plan: duplicate setup name \"" + spec.name() + "\"");
      }
    }
    for (TestSpec spec : incoming.tests()) {
      if (!seen.add(spec.name())) {
        throw new IllegalArgumentException("plan: duplicate test name \"" + spec.name() + "\"");
      }
    }
    java.util.List<String> selected = selectedTests();
    if (selected.isEmpty()) {
      java.util.Set<String> planned = new java.util.HashSet<>();
      for (TestSpec spec : incoming.tests()) {
        planned.add(spec.name());
      }
      this.plannedTests = planned;
      this.plan = incoming;
      return;
    }
    java.util.Set<String> wanted = new java.util.LinkedHashSet<>(selected);
    if (wanted.size() != selected.size()) {
      throw new IllegalArgumentException("plan: duplicate name in -Pminecheck.tests");
    }
    for (String name : wanted) {
      if (incoming.test(name) == null) {
        if (incoming.setup(name) != null) {
          throw new IllegalArgumentException(
              "plan: \"" + name + "\" is a setup script, not a selectable test");
        }
        throw new IllegalArgumentException(
            "plan: \"" + name + "\" is not a planned test; known tests: " + testNames(incoming));
      }
    }
    java.util.Set<String> planned = new java.util.LinkedHashSet<>();
    for (TestSpec spec : incoming.tests()) {
      planned.add(spec.name());
    }
    this.plannedTests = java.util.Set.copyOf(planned);
    java.util.List<TestSpec> tests = new java.util.ArrayList<>();
    for (TestSpec spec : incoming.tests()) {
      if (wanted.contains(spec.name())) {
        tests.add(spec);
      }
    }
    this.plan = new TestPlan(incoming.setups(), tests);
  }

  /**
   * True when {@code name} was in the plan but filtered out by {@code -Pminecheck.tests}. A
   * coordinator keeps its calls in plan order, so an unselected test is a no-op rather than an
   * error; an unknown name is still refused.
   */
  public boolean isPlannedTest(String name) {
    return plannedTests.contains(name);
  }

  private static String testNames(TestPlan plan) {
    java.util.StringJoiner joiner = new java.util.StringJoiner(", ");
    for (TestSpec spec : plan.tests()) {
      joiner.add(spec.name());
    }
    return joiner.toString();
  }

  private static java.util.List<String> selectedTests() {
    String raw = System.getProperty("minecheck.tests", "").trim();
    if (raw.isEmpty()) {
      return java.util.List.of();
    }
    java.util.List<String> names = new java.util.ArrayList<>();
    for (String part : raw.split(",")) {
      String name = part.trim();
      if (!name.isEmpty()) {
        names.add(name);
      }
    }
    return names;
  }

  public TestPlan plan() {
    return plan;
  }

  /**
   * Opens a phase: a named body whose total budget is checked once per tick, so a phase that is
   * slow because it makes twenty correct waits is still bounded as a test.
   */
  public void beginPhase(String name, double expectedSeconds, double seconds) {
    double expected = expectedSeconds;
    if (manifest.phases().size() > 0) {
      PhaseSpec spec = manifest.spec(name);
      if (spec == null) {
        throw new org.luaj.vm2.LuaError("phase \"" + name + "\" is not in the script's manifest");
      }
      if (expected <= 0) {
        expected = spec.expectedSeconds();
      }
    }
    long started = clock.getAsLong();
    phases.push(
        new PhaseState(name, seconds, started + (long) (seconds * 1000), started, expected));
    notifyProgress(ProgressSnapshot.Kind.RUNNING, null);
  }

  /** Backwards entry for {@code withDeadline}, which has no manifest slice of its own. */
  public void beginPhase(String name, double seconds) {
    beginPhase(name, 0, seconds);
  }

  /** Closes the innermost phase, whether its body returned or the run ended inside it. */
  public void endPhase() {
    phases.poll();
    PhaseState parent = phases.peek();
    notifyProgress(ProgressSnapshot.Kind.RUNNING, parent == null ? null : parent.name());
  }

  public boolean inTest() {
    return inTest;
  }

  public boolean inSetup() {
    return inSetup;
  }

  public String currentTestName() {
    return testName;
  }

  public void beginTest(TestSpec spec) {
    inTest = true;
    inSetup = false;
    testName = spec.name();
    testFailed = false;
    testFailureMessage = null;
    failureSeen = false;
    for (int i = 0; i < plan.tests().size(); i++) {
      if (plan.tests().get(i).name().equals(spec.name())) {
        testIndex = i + 1;
        break;
      }
    }
    testTotal = plan.tests().size();
    notifyProgress(ProgressSnapshot.Kind.RUNNING, null);
  }

  /** Marks the current test failed without ending the whole run. */
  public void markTestFailed(String message) {
    testFailed = true;
    testFailureMessage = message;
    notifyProgress(ProgressSnapshot.Kind.FAILED, message);
  }

  /**
   * Records the run as failed without ending it.
   *
   * <p>A test failure is contained — the suite restores and goes on to the next test — but the run
   * is still a failed run: a suite registered with {@code expectFailure} has to see the failure it
   * was written to expect, or it reports a passing run that proved nothing.
   */
  public void noteRunFailure(String message) {
    if (finished || failed) {
      return;
    }
    failed = true;
    failureMessage = message;
  }

  /** A false {@code expect}: the bar goes red, but the script may still recover. */
  public void noteCheckFailure(String name) {
    failureSeen = true;
    notifyProgress(ProgressSnapshot.Kind.FAILED, name);
  }

  public boolean endTest() {
    boolean failed = testFailed;
    ProgressSnapshot.Kind kind = failed ? ProgressSnapshot.Kind.FAILED : ProgressSnapshot.Kind.DONE;
    notifyProgress(kind, failed ? testFailureMessage : null);
    inTest = false;
    testName = null;
    testIndex = 0;
    return failed;
  }

  public void beginSetup(String name) {
    inSetup = true;
    inTest = false;
    testName = name;
    testIndex = 0;
    testTotal = 0;
    testFailed = false;
    failureSeen = false;
    notifyProgress(ProgressSnapshot.Kind.RUNNING, null);
  }

  public boolean endSetup() {
    boolean failed = testFailed;
    notifyProgress(
        failed ? ProgressSnapshot.Kind.FAILED : ProgressSnapshot.Kind.DONE,
        failed ? testFailureMessage : null);
    inSetup = false;
    testName = null;
    return failed;
  }

  private void notifyProgress(ProgressSnapshot.Kind kind, String message) {
    ProgressListener listener = progressListener;
    if (listener == null) {
      return;
    }
    PhaseState phase = phases.peek();
    int phaseIndex = 0;
    int phaseTotal = manifest.phases().size();
    double expected = 0;
    long started = 0;
    if (phase != null) {
      phaseIndex = manifest.indexOf(phase.name());
      if (phaseIndex < 0) {
        phaseIndex = 1;
      }
      expected = phase.expectedSeconds();
      started = phase.startedAt();
    }
    try {
      listener.onProgress(
          new ProgressSnapshot(
              kind,
              inSetup,
              testName,
              testIndex,
              testTotal,
              phase == null ? null : phase.name(),
              phaseIndex,
              phaseTotal,
              started,
              expected,
              currentFraction(),
              message));
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: a progress listener failed", e);
    }
  }

  private double currentFraction() {
    PhaseState phase = phases.peek();
    if (phase == null) {
      return 0;
    }
    int total = manifest.phases().size();
    int index = manifest.indexOf(phase.name());
    if (total <= 0 || index <= 0) {
      return 0;
    }
    double within = 0;
    if (phase.expectedSeconds() > 0) {
      within = (clock.getAsLong() - phase.startedAt()) / (phase.expectedSeconds() * 1000.0);
    }
    within = Math.max(0, Math.min(within, 1));
    return Math.max(0, Math.min((index - 1 + within) / total, 1));
  }

  /** The innermost phase a check would be attributed to; {@code null} outside one. */
  public String currentPhase() {
    PhaseState phase = phases.peek();
    return phase == null ? null : phase.name();
  }

  /**
   * Fails the run when the current phase has spent its budget. Called once per tick, before the
   * script is resumed: every waiting action parks the coroutine at a yield, so between two waits of
   * a slow phase this is where the overrun is noticed.
   *
   * <p>A script that never yields cannot be interrupted this way — Lua cannot be preempted from
   * Java — which the reference documents rather than pretending otherwise.
   */
  private void checkPhaseDeadline() {
    PhaseState phase = phases.peek();
    if (phase == null || clock.getAsLong() <= phase.deadline()) {
      return;
    }
    double seconds = phase.seconds();
    String budget =
        seconds == Math.floor(seconds) ? String.valueOf((long) seconds) : String.valueOf(seconds);
    fail(phase.name() + ": exceeded " + budget + "s");
  }

  /**
   * Records one {@code minecheck.expect} result (called from the Lua action).
   *
   * <p>A {@code null} name means the script gave no usable label, and the check is numbered {@code
   * "expect #<n>"} by position — the documented default. The numbering lives here because the count
   * is "how many expects have been recorded", which only this class knows: two unnamed checks used
   * to record the identical name {@code "expect"}, so the CI report could not tell them apart.
   */
  public void recordExpect(String name, boolean ok) {
    expects.add(
        new ExpectRecord(
            name != null ? name : "expect #" + (expects.size() + 1), ok, currentPhase()));
    if (!ok) {
      noteCheckFailure(name);
    }
  }

  /**
   * The position the next recorded expectation will take. A check that numbers itself ({@code
   * minecheck.check}, whose default label is {@code check #<n>} rather than {@code expect #<n>})
   * asks for it so one run keeps one sequence of numbers.
   */
  public int nextExpectNumber() {
    return expects.size() + 1;
  }

  /**
   * Records one named observation (called from the Lua {@code minecheck.observe}).
   *
   * <p>An observation is a <em>value</em>, not a verdict: what the script measured — the surface it
   * read, whether the chunk had arrived, the block it found. The run result carries them beside the
   * expectations so a suite can compare the whole observation against a committed baseline instead
   * of only asking whether the script's own check passed. A later value for the same name wins.
   */
  public void recordObservation(String name, String value) {
    if (name != null && !name.isEmpty() && value != null) {
      observations.put(name, value);
    }
  }

  /**
   * Registers a live listener or connection so the engine closes it when the run ends.
   *
   * <p>Registration is per-handle, not per-script: a script may open several and close them itself
   * as it goes, and close is idempotent on both sides.
   */
  public void registerLive(AutoCloseable handle) {
    if (handle != null) {
      live.add(handle);
    }
  }

  /** Marks the run failed with a message (called from a Lua {@code minecheck.fail}). */
  public void failScript(String message) {
    if (!finished) {
      fail(message);
    }
  }

  public boolean isFailed() {
    return failed;
  }

  public String failureMessage() {
    return failureMessage;
  }

  public boolean isFinished() {
    return finished;
  }

  public Path scriptFile() {
    return scriptFile;
  }

  /** Advance the script one step. Called once per client tick (or directly in tests). */
  public void tick() {
    if (finished) {
      return;
    }
    checkPhaseDeadline();
    if (finished) {
      return;
    }
    try {
      if (coroutine == null) {
        prepare();
      }
      // Delivered before the resume so a waiting script sees this tick's packets, and while the
      // coroutine is parked so invoking an onPacket handler cannot race the script's own execution.
      packets.tick();
      if (finished) {
        // A handler or decoder failed the run: its coroutine thread was already reaped, so
        // resuming it would raise OrphanedThread instead of finishing cleanly.
        return;
      }
      Varargs out = coroutine.resume(LuaValue.NONE);
      if (!out.arg1().toboolean()) {
        if (finished) {
          // The run ended in this same tick (minecheck.fail): that parks the coroutine in a yield
          // loop and the reaper interrupts it, so the interrupt surfaces here as LuaJ's "orphaned
          // thread". Reporting that as a fresh SEVERE script error would mask the real failure
          // message the run already recorded.
          LOG.info(
              String.format(
                  "Minecheck: coroutine reaped after the run ended (%s)", out.arg(2).tojstring()));
        } else {
          fail("Script error: " + out.arg(2).tojstring());
        }
      } else if ("dead".equals(coroutine.getStatus())) {
        finish(false);
      }
    } catch (Exception e) {
      fail("Script crashed: " + e.getMessage());
    }
  }

  private void prepare() throws IOException {
    globals = JsePlatform.standardGlobals();
    new LuaMinecheck(globals, services, config, clock, this, packets, plugins).register();
    String source = Files.readString(scriptFile);
    LuaValue chunk = globals.load(source, "@" + scriptFile.getFileName());
    coroutine = (LuaThread) globals.get("coroutine").get("create").call(chunk);
    // The side, not the shape: a suite's client script is the same script on an integrated and a
    // dedicated server - that is why one script runs in both - and at this point no world has even
    // been entered, so a client cannot yet say which of the two it will play in. The harness reads
    // these lines back to check which shape a side actually ran (see the plugin's SuitePath).
    LOG.info(
        String.format(
            "Minecheck script started: %s (%s)",
            scriptFile.getFileName(), services.dedicatedServer() ? "dedicated server" : "client"));
  }

  private void finish(boolean failed) {
    if (finished) {
      return;
    }
    this.finished = true;
    // A run that already recorded a failure stays failed: `quit()` at the end of a suite that
    // contained a failing test is still the end of a failed run.
    this.failed = failed || this.failed;
    // A script that stopped while it held the tick clock must not leave the server parked, and one
    // that asked for uncapped ticks must not leave it spinning: the engine owns the run's teardown,
    // so both go back even when the script never said so.
    TickClock.get().resume();
    TickClock.get().setUncapped(false);
    // The script's own opt-in dies with the run it asked for: the clock is global, and a later run
    // in this process did not ask for anything.
    TickClock.get().setScriptOwnership(false);
    LOG.info(
        String.format(
            "Minecheck script %s: %s", failed ? "failed" : "finished", scriptFile.getFileName()));
    closeLive();
    writeResult();
    if (failed && config.exitOnFail()) {
      if (client != null) {
        LOG.severe("failMode=exit — stopping client");
        client.quit();
      } else if (server != null) {
        LOG.severe("failMode=exit — stopping server");
        server.runCommand("stop");
      }
    }
    reapCoroutineThreads();
    if (server != null) {
      scheduleConfigWatcherStop();
    }
  }

  /**
   * Stops NightConfig's config file watcher once this server has stopped.
   *
   * <p>Forge 1.21 never calls {@code FileWatcher.stop()}, and the watcher's scheduled executor is a
   * non-daemon thread: a dedicated server that ran {@code stop} saves every dimension and then
   * keeps the JVM alive, so the run is reported as hung long after the script passed. The watcher
   * only reloads a config edited on disk mid-run, and the run is over. Its class is absent on
   * Fabric and Quilt, where there is nothing to stop.
   *
   * <p>The wait is for the server thread to stop ticking, not a fixed delay: the last save is still
   * running at that point, and stopping the watcher early would only let FML start it again during
   * its own shutdown.
   */
  private void scheduleConfigWatcherStop() {
    Thread watcher =
        new Thread(
            () -> {
              long deadline = System.currentTimeMillis() + 120_000L;
              try {
                while (TickClock.get().running() && System.currentTimeMillis() < deadline) {
                  Thread.sleep(500L);
                }
                // A second and a third pass: FML can start the watcher while it unloads configs.
                for (int pass = 0; pass < 3; pass++) {
                  Thread.sleep(2_000L);
                  stopConfigWatcher();
                }
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }
            },
            "Minecheck-config-watcher-stop");
    watcher.setDaemon(true);
    watcher.start();
  }

  private static void stopConfigWatcher() {
    try {
      Class<?> type = Class.forName("com.electronwill.nightconfig.core.file.FileWatcher");
      Object instance = type.getMethod("defaultInstance").invoke(null);
      type.getMethod("stop").invoke(instance);
      LOG.info("Minecheck: stopped the config file watcher");
    } catch (ClassNotFoundException | NoSuchMethodException e) {
      // NightConfig is not on Fabric or Quilt; nothing started a watcher there.
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(
          java.util.logging.Level.WARNING, "Minecheck: could not stop the config file watcher", e);
    }
  }

  /**
   * LuaJ runs each Lua coroutine on its own NON-daemon "Coroutine-N" Java thread. A script left
   * suspended when the engine finishes (minecheck.fail inside a pcall'd function, or any yield
   * never resumed again) parks that thread in Object.wait() forever — and a parked non-daemon
   * thread keeps the JVM from exiting after the client/server stops, so a failing run would hang
   * instead of exiting. Interrupt them: LuaJ reaps an interrupted coroutine at its next yield
   * (throws OrphanedThread and the thread dies).
   */
  private void reapCoroutineThreads() {
    for (Thread t : Thread.getAllStackTraces().keySet()) {
      if (t.getName().startsWith("Coroutine-")) {
        t.interrupt();
      }
    }
  }

  private void closeLive() {
    for (AutoCloseable handle : live) {
      try {
        handle.close();
      } catch (Exception e) {
        LOG.log(Level.WARNING, "Minecheck: failed to close a live listener", e);
      }
    }
    live.clear();
  }

  /**
   * The clock a script's own waits and timeouts are measured against.
   *
   * <p>{@code MINECHECK_TARGET_TPS} slows the world down so a person can follow a scene, but a
   * script writes its waits in game time: fifty ticks of falling, four ticks between two reads. A
   * wall clock that keeps running while the world drops to a twentieth leaves every one of those
   * timeouts expiring against a world that has not moved yet — the paced run does not run slowly,
   * it fails. So the script's second is scaled to the rate the run asked for: at twenty ticks a
   * second it is a real second, and at one it is the twenty seconds that rate needs for the same
   * twenty ticks. A run with no target rate (the default) reads the wall clock untouched.
   */
  private static LongSupplier pacedClock(LongSupplier wall) {
    long startedAt = wall.getAsLong();
    return () -> {
      double tps = TickClock.get().targetTps();
      long elapsed = wall.getAsLong() - startedAt;
      if (tps <= 0) {
        return startedAt + elapsed;
      }
      return startedAt + (long) (elapsed * (tps / 20d));
    };
  }

  /**
   * Puts the run's result on disk before the run is finished.
   *
   * <p>A dedicated server's script ends by telling its server to stop, and that stop saves the
   * dimensions and then exits the JVM. The write {@link #finish(boolean)} does when the script
   * returns can lose that race — 1.4.7's handoff did, leaving the harness a server that had exited
   * with no result at all — so the verdict is written before the stop is handed over. The finish
   * that follows rewrites the same file with the finished run's own content.
   */
  public void flushResult() {
    // A script that told its own server to stop has done everything it meant to do, and the finish
    // that would rewrite this file can lose the race with the JVM's exit - 1.4.7 and 1.10.2 exit
    // inside the stop. Written unfinished, those runs read back as "the run failed" with every
    // expectation passed, which is a crash sentence for a run that finished its work.
    writeResult(true);
  }

  private void writeResult() {
    writeResult(finished);
  }

  private void writeResult(boolean completed) {
    if (resultFile == null) {
      LOG.warning("Minecheck: no result file configured — run-result.json not written");
      return;
    }
    RunResult result =
        new RunResult(
            scriptFile.getFileName().toString(),
            completed,
            failed,
            failureMessage,
            java.util.List.copyOf(expects),
            observations.isEmpty() ? null : java.util.Map.copyOf(observations));
    try {
      RunResultWriter.write(resultFile, result);
      LOG.info(
          String.format(
              "Minecheck: wrote run result (%s/%s expects%s) to %s",
              result.passed(), result.total(), failed ? ", FAILED" : "", resultFile));
    } catch (RuntimeException e) {
      LOG.log(Level.SEVERE, "Minecheck: failed to write run result", e);
    }
  }

  private void fail(String message) {
    if (!finished) {
      this.failureMessage = message;
    }
    notifyProgress(ProgressSnapshot.Kind.FAILED, message);
    LOG.log(Level.SEVERE, message);
    finish(true);
  }
}
