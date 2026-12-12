//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.loader.forge.ForgeCameraPlatform;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/**
 * The mojmap half of the camera's Ctrl+scroll speed shortcut.
 *
 * <p>Same reasoning as the yarn mixin: the scroll callback is the only place a wheel notch is
 * visible before vanilla turns it into a hotbar change, and {@code require = 0} keeps a renamed
 * callback from being a startup crash.
 */
@Mixin(MouseHandler.class)
public class MouseScrollMixin {

  @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true, require = 0)
  private void minecheck$cameraSpeed(long window, double xOffset, double yOffset, CallbackInfo ci) {
    if (ForgeCameraPlatform.handleScroll(yOffset)) {
      ci.cancel();
    }
  }
}
//?}
