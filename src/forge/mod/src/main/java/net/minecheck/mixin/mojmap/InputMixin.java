//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.loader.forge.ForgeCameraPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
import net.minecraft.client.player.Input;
//?}
//? if 1.21.4 {
import net.minecraft.client.player.ClientInput;
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import net.minecraft.client.player.ClientInput;
import org.spongepowered.asm.mixin.Shadow;
//?}
/**
 * The mojmap half of the idle-player rule: while the camera has the human's movement keys, the
 * game's own input object is cleared instead of filled, so the body stands still like an idle
 * player's rather than walking wherever the camera flies.
 *
 * <p>Same {@code require = 0} reasoning as the yarn mixin: a renamed method costs the freeze, not
 * the client.
 */
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 {
@Mixin(Input.class)
public class InputMixin {

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
  private void minecheck$idlePlayer(boolean movingSlowly, CallbackInfo ci) {
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    Input input = (Input) (Object) this;
    input.up = false;
    input.down = false;
    input.left = false;
    input.right = false;
    input.jumping = false;
    input.shiftKeyDown = false;
    input.forwardImpulse = 0.0f;
    input.leftImpulse = 0.0f;
    ci.cancel();
  }
}
//?}
//? if 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
@Mixin(Input.class)
public class InputMixin {

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
  private void minecheck$idlePlayer(boolean movingSlowly, float partialTick, CallbackInfo ci) {
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    Input input = (Input) (Object) this;
    input.up = false;
    input.down = false;
    input.left = false;
    input.right = false;
    input.jumping = false;
    input.shiftKeyDown = false;
    input.forwardImpulse = 0.0f;
    input.leftImpulse = 0.0f;
    ci.cancel();
  }
}
//?}
//? if 1.21.4 {
@Mixin(ClientInput.class)
public class InputMixin {

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
  private void minecheck$idlePlayer(CallbackInfo ci) {
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    ClientInput input = (ClientInput) (Object) this;
    input.keyPresses = net.minecraft.world.entity.player.Input.EMPTY;
    input.forwardImpulse = 0.0f;
    input.leftImpulse = 0.0f;
    ci.cancel();
  }
}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
@Mixin(ClientInput.class)
public class InputMixin {

  @Shadow protected net.minecraft.world.phys.Vec2 moveVector;

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
  private void minecheck$idlePlayer(CallbackInfo ci) {
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    ClientInput input = (ClientInput) (Object) this;
    input.keyPresses = net.minecraft.world.entity.player.Input.EMPTY;
    moveVector = net.minecraft.world.phys.Vec2.ZERO;
    ci.cancel();
  }
}
//?}
//?}
