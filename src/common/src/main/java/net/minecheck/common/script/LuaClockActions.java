package net.minecheck.common.script;

import net.minecheck.common.tick.TickClock;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Tick stepping aliases, barriers and harness-level clock helpers (#541). */
final class LuaClockActions {

  private LuaClockActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    minecheck.set("waitForTicks", new WaitForTicks(api));
    minecheck.set("stepUntil", new StepUntil(api));
    for (LuaTable side : new LuaTable[] {clientSide, serverSide}) {
      side.set("pauseTicks", new Pause(api, false));
      side.set("stepTicks", new Step(api, false));
      side.set("resumeTicks", new Resume(api, false));
      side.set("waitForTicks", new WaitForTicks(api));
      side.set("stepUntil", new StepUntil(api));
    }
    LuaTable harness = new LuaTable();
    harness.set("pauseTicks", new Pause(api, true));
    harness.set("stepTicks", new Step(api, true));
    harness.set("resumeTicks", new Resume(api, true));
    harness.set("waitForTicks", new WaitForTicks(api));
    harness.set("stepUntil", new StepUntil(api));
    minecheck.set("harness", harness);
    LuaTable clock = new LuaTable();
    clock.set("pause", new Pause(api, true));
    clock.set("step", new Step(api, true));
    clock.set("resume", new Resume(api, true));
    clock.set("waitForTicks", new WaitForTicks(api));
    clock.set("stepUntil", new StepUntil(api));
    minecheck.set("clock", clock);
  }

  private static boolean usable(LuaApiContext api) {
    TickClock clock = TickClock.get();
    return (api.config.ownTickClock() || clock.scriptOwned())
        && clock.bound()
        && (clock.running() || clock.paused());
  }

  private static void requireUsable(LuaApiContext api, String action) {
    TickClock clock = TickClock.get();
    if (!api.config.ownTickClock() && !clock.scriptOwned()) {
      throw new LuaError(
          action
              + ": the tick clock is disabled — call minecheck.ownTickClock() or set"
              + " \"ownTickClock\": true in config/minecheck/config.json to let a script hold the"
              + " world's ticks");
    }
    if (!clock.bound()) {
      throw new LuaError(action + ": this loader has no tick gate, so the clock cannot be owned");
    }
    if (!clock.running() && !clock.paused()) {
      throw new LuaError(
          action
              + ": no server tick has run in this process — the tick clock belongs to the server,"
              + " and this client does not run the one it is playing on");
    }
  }

  static final class Pause extends VarArgFunction {
    private final LuaApiContext api;
    private final boolean harness;

    Pause(LuaApiContext api, boolean harness) {
      this.api = api;
      this.harness = harness;
    }

    @Override
    public Varargs invoke(Varargs args) {
      if (harness && !usable(api)) {
        java.util.logging.Logger.getLogger("Minecheck")
            .warning("harness.pauseTicks: this side is not steppable (no owned tick clock here)");
        return LuaValue.FALSE;
      }
      requireUsable(api, "pauseTicks");
      TickClock.get().pause();
      return harness ? LuaValue.TRUE : LuaValue.NIL;
    }
  }

  static final class Step extends VarArgFunction {
    private final LuaApiContext api;
    private final boolean harness;

    Step(LuaApiContext api, boolean harness) {
      this.api = api;
      this.harness = harness;
    }

    @Override
    public Varargs invoke(Varargs args) {
      if (harness && !usable(api)) {
        java.util.logging.Logger.getLogger("Minecheck")
            .warning("harness.stepTicks: this side is not steppable (no owned tick clock here)");
        return LuaValue.FALSE;
      }
      requireUsable(api, "stepTicks");
      long count = args.arg1().checklong();
      if (count < 0) {
        throw new LuaError("stepTicks: ticks must be zero or more, not " + count);
      }
      if (count > 100000) {
        throw new LuaError("stepTicks: at most 100000 ticks per call, not " + count);
      }
      TickClock tickClock = TickClock.get();
      tickClock.pause();
      if (count == 0) {
        return harness ? LuaValue.TRUE : LuaValue.NIL;
      }
      long before = tickClock.stepped();
      long target = before + count;
      tickClock.step(count);
      long deadline = api.deadline(args, 2);
      while (tickClock.stepped() < target) {
        if (api.clock.getAsLong() > deadline) {
          throw new LuaError(
              "stepTicks: "
                  + (tickClock.stepped() - before)
                  + " of "
                  + count
                  + " ticks ran before the timeout");
        }
        api.globals.yield(LuaValue.NIL);
      }
      return harness ? LuaValue.TRUE : LuaValue.NIL;
    }
  }

  static final class Resume extends VarArgFunction {
    private final LuaApiContext api;
    private final boolean harness;

    Resume(LuaApiContext api, boolean harness) {
      this.api = api;
      this.harness = harness;
    }

    @Override
    public Varargs invoke(Varargs args) {
      if (harness && !usable(api)) {
        return LuaValue.FALSE;
      }
      requireUsable(api, "resumeTicks");
      TickClock.get().resume();
      return harness ? LuaValue.TRUE : LuaValue.NIL;
    }
  }

  static final class WaitForTicks extends VarArgFunction {
    private final LuaApiContext api;

    WaitForTicks(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      long n = args.arg1().checklong();
      if (n < 0) {
        throw new LuaError("waitForTicks: ticks must be zero or more, not " + n);
      }
      long deadline = api.deadline(args, 2);
      TickClock tickClock = TickClock.get();
      boolean clockLive = tickClock.bound() && (tickClock.running() || tickClock.paused());
      if (n == 0) {
        return LuaValue.TRUE;
      }
      if (clockLive) {
        long before = tickClock.ticks();
        long target = before + n;
        while (tickClock.ticks() < target) {
          if (api.clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          api.globals.yield(LuaValue.NIL);
        }
        return LuaValue.TRUE;
      }
      // A side with no steppable server clock (for example a client on an external server) still
      // has its own engine tick: yield n times so script timing stays deterministic enough.
      for (long i = 0; i < n; i++) {
        if (api.clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        api.globals.yield(LuaValue.NIL);
      }
      return LuaValue.TRUE;
    }
  }

  static final class StepUntil extends VarArgFunction {
    private final LuaApiContext api;

    StepUntil(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      LuaFunction condition = args.arg1().checkfunction();
      long maxTicks = args.arg(2).optlong(20);
      if (maxTicks < 0) {
        throw new LuaError("stepUntil: maxTicks must be zero or more, not " + maxTicks);
      }
      long deadline = api.deadline(args, 3);
      boolean canStep = usable(api);
      TickClock tickClock = TickClock.get();
      if (canStep) {
        tickClock.pause();
      }
      for (long step = 0; step <= maxTicks; step++) {
        boolean met;
        try {
          met = condition.call().arg1().toboolean();
        } catch (LuaError e) {
          throw e;
        } catch (RuntimeException e) {
          throw LuaApiContext.wrap("stepUntil condition", e);
        }
        if (met) {
          return LuaValue.TRUE;
        }
        if (step == maxTicks) {
          return LuaValue.FALSE;
        }
        if (canStep) {
          long before = tickClock.stepped();
          tickClock.step(1);
          long target = before + 1;
          while (tickClock.stepped() < target) {
            if (api.clock.getAsLong() > deadline) {
              return LuaValue.FALSE;
            }
            api.globals.yield(LuaValue.NIL);
          }
        } else {
          if (api.clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          api.globals.yield(LuaValue.NIL);
        }
      }
      return LuaValue.FALSE;
    }
  }
}
