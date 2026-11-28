package net.minecheck.common.script;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.LongSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.config.ConfigData;
import net.minecheck.common.net.PacketChannel;
import net.minecheck.common.net.PacketInbox;
import net.minecheck.common.result.ExpectRecord;
import net.minecheck.common.result.RunResult;
import net.minecheck.common.result.RunResultWriter;
import net.minecheck.common.tick.TickClock;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.ServerPlatform;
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
    this.clock = clock;
    this.plugins = plugins == null ? new PluginRegistry(services.dedicatedServer()) : plugins;
    this.packets = new PacketChannel(services.network(), PacketInbox.instance(), this::failScript);
  }

  /** The phases whose bodies are running, innermost first; see {@code minecheck.phase}. */
  private final java.util.ArrayDeque<PhaseState> phases = new java.util.ArrayDeque<>();

  /** One open phase: what it is called, its budget, and when that budget expires. */
  private record PhaseState(String name, double seconds, long deadline) {}

  /**
   * Opens a phase: a named body whose total budget is checked once per tick, so a phase that is
   * slow because it makes twenty correct waits is still bounded as a test.
   */
  public void beginPhase(String name, double seconds) {
    phases.push(new PhaseState(name, seconds, clock.getAsLong() + (long) (seconds * 1000)));
  }

  /** Closes the innermost phase, whether its body returned or the run ended inside it. */
  public void endPhase() {
    phases.poll();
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
    } catch (Throwable t) {
      // An Error (a missing method on this line's runtime, say) is as fatal to the step as an
      // Exception: swallowing it here left the run parked until its verdict timeout.
      LOG.log(java.util.logging.Level.SEVERE, "Minecheck: script step failed", t);
      fail("Script crashed: " + t);
    }
  }

  private void prepare() throws IOException {
    LOG.info(String.format("Minecheck: preparing %s", scriptFile.getFileName()));
    globals = JsePlatform.standardGlobals();
    LOG.info("Minecheck: Lua is up, registering the API");
    new LuaMinecheck(globals, services, config, clock, this, packets, plugins).register();
    LOG.info(String.format("Minecheck: reading %s", scriptFile.getFileName()));
    String source = Files.readString(scriptFile);
    LOG.info(String.format("Minecheck: compiling %s", scriptFile.getFileName()));
    LuaValue chunk = globals.load(source, "@" + scriptFile.getFileName());
    LOG.info(String.format("Minecheck: starting %s", scriptFile.getFileName()));
    coroutine = (LuaThread) globals.get("coroutine").get("create").call(chunk);
    LOG.info(String.format("Minecheck script started: %s", scriptFile.getFileName()));
  }

  private void finish(boolean failed) {
    if (finished) {
      return;
    }
    this.finished = true;
    this.failed = failed;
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
    try {
      writeResult();
    } catch (RuntimeException | Error e) {
      // The result file is the best-effort half of the CI contract; the teardown below is not. An
      // error escaping the writer must not leave the game running after the script has ended. It
      // did exactly that: the file was written and then its log line threw, so neither the client
      // nor the server ever ran the failMode=exit path and the harness waited out its timeouts.
      LOG.log(Level.SEVERE, "Minecheck: could not finish writing the run result", e);
    }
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

  private void writeResult() {
    if (resultFile == null) {
      LOG.warning("Minecheck: no result file configured — run-result.json not written");
      return;
    }
    RunResult result =
        new RunResult(
            scriptFile.getFileName().toString(),
            finished,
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
    LOG.log(Level.SEVERE, message);
    finish(true);
  }
}
