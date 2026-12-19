//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.platform.api.SyntheticInputState;
import com.mojang.blaze3d.platform.InputConstants;
//? if 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import com.mojang.blaze3d.platform.Window;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Mirrors synthetic key presses into GLFW/InputConstants modifier state for shortcuts. */
@Mixin(InputConstants.class)
public class InputConstantsMixin {

//? if 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
  private static void minecheck$syntheticKeyDown(
      Window window, int key, CallbackInfoReturnable<Boolean> cir) {
    if (SyntheticInputState.isKeyDown(key) || SyntheticInputState.isMouseDown(key)) {
      cir.setReturnValue(true);
    }
  }
//?}
//? if 26.3 {
  @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
  private static void minecheck$syntheticKeyDown(
      int key, CallbackInfoReturnable<Boolean> cir) {
    if (SyntheticInputState.isKeyDown(key) || SyntheticInputState.isMouseDown(key)) {
      cir.setReturnValue(true);
    }
  }
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
  private static void minecheck$syntheticKeyDown(
      long window, int key, CallbackInfoReturnable<Boolean> cir) {
    if (SyntheticInputState.isKeyDown(key) || SyntheticInputState.isMouseDown(key)) {
      cir.setReturnValue(true);
    }
  }
//?}
}
//?}
