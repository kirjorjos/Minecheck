//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.platform.api.SyntheticInputState;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Mirrors synthetic key presses into GLFW/InputConstants modifier state for shortcuts. */
@Mixin(InputConstants.class)
public class InputConstantsMixin {

  @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
  private static void minecheck$syntheticKeyDown(
      long window, int key, CallbackInfoReturnable<Boolean> cir) {
    if (SyntheticInputState.isKeyDown(key) || SyntheticInputState.isMouseDown(key)) {
      cir.setReturnValue(true);
    }
  }
}
//?}
