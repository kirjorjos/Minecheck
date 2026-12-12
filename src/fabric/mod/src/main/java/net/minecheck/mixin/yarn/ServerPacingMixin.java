//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.mixin.yarn;
import net.minecheck.common.tick.TickClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//? if 1.14.4 {
import net.minecraft.server.MinecraftServer;
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
//?}
/**
 * Removes the server loop's fifty-millisecond cadence while a script asked for uncapped ticks.
 *
 * <p>1.14's loop does not sleep for the rest of the tick: it computes the next tick's deadline as
 * {@code Math.max(now + 50, tickStart)} and then spins in {@code runTasks} until that deadline
 * passes, draining the task queue in the meantime. That deadline is therefore the whole cadence —
 * others versions park on a {@code Thread.sleep}, this one parks on a value — so making it the
 * tick's own start time, already in the past, is enough to start the next tick as soon as the queue
 * is empty instead of on the next twentieth of a second.
 *
 * <p>Pausing still wins: a held clock runs no tick, so there is no deadline to reach.
 *
 * <p>{@code require = 1} on purpose. This hook is why {@code uncappedTicks} exists on this line, so
 * a Minecraft build whose loop spells the deadline differently must fail to start rather than
 * quietly keep twenty ticks a second. {@link TickClock#pacingHook()} reports whether it ran, which
 * is what {@code uncappedTicks} warns on.
 */
  /**
   * The redirect handler is an instance method because the method it is injected into — {@code
   * MinecraftServer#run} — is one: Mixin checks the handler against the target method, not against
   * the static call being redirected.
   */
    // A watched run can ask for a rate slower than vanilla's (`MINECHECK_TARGET_TPS`): the deadline
    // is this loop's whole cadence, so pushing it out is how the tick is held back.
//? if 1.14.4 {
@Mixin(MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "run",
      at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(JJ)J"),
      require = 1)
  private long minecheck$nextTickDeadline(long deadline, long tickStart) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return tickStart;
    }
    double tps = clock.targetTps();
    if (tps <= 0) {
      return Math.max(deadline, tickStart);
    }
    return Math.max(tickStart + (long) (1000d / tps), tickStart);
  }
}
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "runServer",
      at = @At(value = "INVOKE", target = "Ljava/lang/Thread;sleep(J)V"),
      require = 0)
  private void minecheck$pace(long millis) throws InterruptedException {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    Thread.sleep(millis);
    clock.paceToTarget(() -> true);
  }
}
//?}
//? if 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "runTasksTillTickEnd",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/MinecraftServer;runTasks(Ljava/util/function/BooleanSupplier;)V"),
      require = 0)
  private void minecheck$pace(MinecraftServer server, BooleanSupplier condition) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    server.runTasks(() -> condition.getAsBoolean() || !server.isRunning());
    clock.paceToTarget(() -> condition.getAsBoolean() || !server.isRunning());
  }
}
//?}
//? if 1.21.4 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "runTasksTillTickEnd",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/MinecraftServer;runTasks(Ljava/util/function/BooleanSupplier;)V"),
      require = 0)
  private void minecheck$pace(MinecraftServer server, BooleanSupplier condition) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    server.runTasks(() -> condition.getAsBoolean() || !server.isRunning());
    clock.paceToTarget(() -> condition.getAsBoolean() || !server.isRunning());
  }
}
//?}
//?}
