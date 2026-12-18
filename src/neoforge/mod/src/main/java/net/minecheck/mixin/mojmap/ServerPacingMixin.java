package net.minecheck.mixin.mojmap;
import net.minecheck.common.tick.TickClock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
//?}
/**
 * The Forge counterpart of the yarn {@code ServerPacingMixin}: with uncapped ticks on, the loop
 * stops waiting out the rest of its fifty milliseconds and starts the next tick immediately, so the
 * world runs at the machine's own rate.
 *
 * <p>It also carries the other direction: a run with {@code MINECHECK_TARGET_TPS} set paces to that
 * rate through {@link TickClock#paceToTarget}.
 *
 * <p>{@code require = 0}: an optimisation may not break a launch. {@link TickClock#pacingHook()}
 * reports whether it bound, which is what {@code uncappedTicks} warns on.
 */
      // Nothing to wait for: the loop's next iteration starts the next tick immediately.
    // A watched run can ask for a rate slower than vanilla's (`MINECHECK_TARGET_TPS`),
    // measured from the tick's start: a tick that already outran the period waits not at all.
//? if 1.20.1 {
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
//? if 1.20.4 {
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
//? if 1.21 || 1.21.1 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "waitUntilNextTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/MinecraftServer;managedBlock(Ljava/util/function/BooleanSupplier;)V"),
      require = 0)
  private void minecheck$pace(MinecraftServer server, BooleanSupplier condition) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    server.managedBlock(() -> condition.getAsBoolean() || !server.isRunning());
    clock.paceToTarget(() -> condition.getAsBoolean() || !server.isRunning());
  }
}
//?}
//? if 1.21.4 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "waitUntilNextTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/MinecraftServer;managedBlock(Ljava/util/function/BooleanSupplier;)V"),
      require = 0)
  private void minecheck$pace(MinecraftServer server, BooleanSupplier condition) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    server.managedBlock(() -> condition.getAsBoolean() || !server.isRunning());
    clock.paceToTarget(() -> condition.getAsBoolean() || !server.isRunning());
  }
}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "waitUntilNextTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/MinecraftServer;managedBlock(Ljava/util/function/BooleanSupplier;)V"),
      require = 0)
  private void minecheck$pace(MinecraftServer server, BooleanSupplier condition) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    server.managedBlock(() -> condition.getAsBoolean() || !server.isRunning());
    clock.paceToTarget(() -> condition.getAsBoolean() || !server.isRunning());
  }
}
//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
@Mixin(net.minecraft.server.MinecraftServer.class)
public class ServerPacingMixin {

  @Redirect(
      method = "waitUntilNextTick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/MinecraftServer;managedBlock(Ljava/util/function/BooleanSupplier;)V"),
      require = 0)
  private void minecheck$pace(MinecraftServer server, BooleanSupplier condition) {
    TickClock clock = TickClock.get();
    clock.notePacingHook();
    if (clock.uncapped()) {
      return;
    }
    server.managedBlock(() -> condition.getAsBoolean() || !server.isRunning());
    clock.paceToTarget(() -> condition.getAsBoolean() || !server.isRunning());
  }
}
//?}
