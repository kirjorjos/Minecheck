//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.mixin.yarn;
import net.minecheck.platform.api.SyntheticInputState;
import net.minecraft.client.util.InputUtil;
//? if 1.21.10 || 1.21.11 {
import net.minecraft.client.util.Window;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Mirrors synthetic key presses into GLFW/InputUtil modifier state for shortcuts. */
@Mixin(InputUtil.class)
public class InputUtilMixin {

//? if 1.21.10 || 1.21.11 {
  @Inject(method = "isKeyPressed", at = @At("HEAD"), cancellable = true)
  private static void minecheck$syntheticKeyDown(
      Window window, int key, CallbackInfoReturnable<Boolean> cir) {
    if (SyntheticInputState.isKeyDown(key) || SyntheticInputState.isMouseDown(key)) {
      cir.setReturnValue(true);
    }
  }
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Inject(method = "isKeyPressed", at = @At("HEAD"), cancellable = true)
  private static void minecheck$syntheticKeyDown(
      long window, int key, CallbackInfoReturnable<Boolean> cir) {
    if (SyntheticInputState.isKeyDown(key) || SyntheticInputState.isMouseDown(key)) {
      cir.setReturnValue(true);
    }
  }
//?}
}
//?}
