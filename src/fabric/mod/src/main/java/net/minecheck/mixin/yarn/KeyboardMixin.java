//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.mixin.yarn;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
@Mixin(Keyboard.class)
public class KeyboardMixin {

  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(long handle, CallbackInfo ci) {
    ci.cancel();
  }
}
//?}
//? if 1.21.10 || 1.21.11 {
@Mixin(Keyboard.class)
public class KeyboardMixin {

  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(net.minecraft.client.util.Window window, CallbackInfo ci) {
    ci.cancel();
  }
}
//?}
//?}
