//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.platform.api.SyntheticInputState;
import com.mojang.blaze3d.platform.InputConstants;
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import com.mojang.blaze3d.platform.Window;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Mirrors synthetic key presses into GLFW/InputConstants modifier state for shortcuts. */
@Mixin(InputConstants.class)
public class InputConstantsMixin {

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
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
}
//?}
