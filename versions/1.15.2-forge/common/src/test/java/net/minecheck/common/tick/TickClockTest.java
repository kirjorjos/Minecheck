package net.minecheck.common.tick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * The clock a script owns: a held loop runs nothing, a step runs exactly that many ticks back to
 * back, and a resume un-parks a thread already waiting in the gate.
 *
 * <p>The "server" here is a thread that calls the two loader hooks in order — start of tick, then
 * end of tick — exactly as the entrypoints do.
 */
class TickClockTest {

  private final TickClock clock = new TickClock();
  private final AtomicBoolean stop = new AtomicBoolean();
  private Thread server;

  private void startServer() {
    server =
        new Thread(
            () -> {
              while (!stop.get()) {
                clock.awaitTick();
                clock.countTick();
                sleep(1);
              }
            },
            "fake-server");
    server.setDaemon(true);
    server.start();
    assertTrue(waitUntil(clock::running, 2000), "the fake server never ticked");
  }

  @AfterEach
  void stopServer() {
    stop.set(true);
    clock.resume();
    if (server != null) {
      server.interrupt();
    }
  }

  @Test
  void aHeldClockRunsNothing() {
    startServer();
    clock.pause();
    long atPause = restingTicks();

    sleep(150);

    assertEquals(atPause, clock.ticks(), "a held clock let the world advance");
    assertTrue(clock.paused());
  }

  @Test
  void aStepRunsExactlyTheRequestedTicks() {
    startServer();
    clock.pause();
    long before = restingTicks();
    long steppedBefore = clock.stepped();

    clock.step(5);

    assertTrue(
        waitUntil(() -> clock.stepped() == steppedBefore + 5, 2000), "the step never finished");
    assertEquals(before + 5, clock.ticks(), "a five-tick step ran a different number of ticks");
    assertTrue(clock.paused(), "a step must leave the clock held for the capture that follows");
  }

  @Test
  void steppedTicksDoNotWaitForTheWallClock() {
    startServer();
    clock.pause();
    restingTicks();
    long startedAt = System.nanoTime();

    clock.step(200);

    assertTrue(waitUntil(() -> clock.stepped() >= 200, 5000), "200 stepped ticks never ran");
    long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
    // 200 ticks are ten seconds of game time at twenty a second; a burst must be far quicker.
    assertTrue(elapsedMillis < 2000, "200 stepped ticks took " + elapsedMillis + " ms");
  }

  @Test
  void resumingUnparksAThreadAlreadyInTheGate() {
    startServer();
    clock.pause();
    long atPause = restingTicks();
    assertTrue(clock.paused());

    clock.resume();

    assertTrue(waitUntil(() -> clock.ticks() > atPause, 2000), "resume left the server parked");
    assertFalse(clock.paused());
  }

  @Test
  void noTargetRateLeavesTheLoopToVanilla() {
    TickClock unpaced = new TickClock();

    assertEquals(-1, unpaced.targetTps(), "an unset clock must not invent a rate");
    long startedAt = System.nanoTime();

    unpaced.paceToTarget(() -> true);

    long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
    assertTrue(elapsedMillis < 20, "a clock with no target waited " + elapsedMillis + " ms");
  }

  @Test
  void aTargetRateWaitsOutTheTicksPeriod() {
    TickClock paced = new TickClock(5);
    paced.awaitTick();
    paced.countTick();
    long startedAt = System.nanoTime();

    paced.paceToTarget(() -> true);

    long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
    // Five ticks a second is two hundred milliseconds a tick; a wait that returned at once would
    // leave the loop at whatever rate the machine runs, which is the bug this guards.
    assertTrue(elapsedMillis >= 150, "a five-tick-a-second wait took " + elapsedMillis + " ms");
  }

  @Test
  void aTickThatOutranItsPeriodDoesNotWaitAtAll() {
    TickClock paced = new TickClock(20);
    paced.awaitTick();
    // A stepped burst's ticks are longer than the period they are paced to; waiting anyway is what
    // would turn two thousand of them into a hundred seconds.
    sleep(80);
    long startedAt = System.nanoTime();

    paced.paceToTarget(() -> true);

    long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
    assertTrue(elapsedMillis < 20, "a late tick still waited " + elapsedMillis + " ms");
  }

  @Test
  void aHeldClockIsNotPaced() {
    TickClock paced = new TickClock(1);
    paced.awaitTick();
    paced.pause();
    long startedAt = System.nanoTime();

    paced.paceToTarget(() -> true);

    long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
    assertTrue(elapsedMillis < 20, "a held clock waited " + elapsedMillis + " ms");
  }

  @Test
  void aStoppedServerEndsTheWaitWithoutSleepingOutThePeriod() {
    TickClock paced = new TickClock(1);
    paced.awaitTick();
    paced.countTick();
    long startedAt = System.nanoTime();

    paced.paceToTarget(() -> false);

    long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
    // One tick a second: sleeping out a period that nobody will tick into keeps the JVM alive.
    assertTrue(elapsedMillis < 500, "a stopped server still waited " + elapsedMillis + " ms");
  }

  /** Waits until the loop has come to rest on the held clock, and returns that tick count. */
  private long restingTicks() {
    long previous = clock.ticks();
    while (true) {
      sleep(50);
      long now = clock.ticks();
      if (now == previous) {
        return now;
      }
      previous = now;
    }
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static boolean waitUntil(BooleanSupplier condition, long timeoutMillis) {
    long deadline = System.currentTimeMillis() + timeoutMillis;
    while (System.currentTimeMillis() < deadline) {
      if (condition.getAsBoolean()) {
        return true;
      }
      sleep(5);
    }
    return condition.getAsBoolean();
  }
}
