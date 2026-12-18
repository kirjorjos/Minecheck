//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
package net.minecheck.mixin.mojmap;
import net.minecheck.gl.WindowGlue;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Replaces the 1:1 screen blit with an aspect-fitted present into the physical window. */
@Mixin(RenderTarget.class)
public class RenderTargetMixin {

  @Shadow private int colorTextureId;

  @Inject(method = "blitToScreen", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(int width, int height, CallbackInfo ci) {
    if (WindowGlue.present((RenderTarget) (Object) this, colorTextureId)) {
      ci.cancel();
    }
  }

//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  @Inject(method = "blitToScreen(IIZ)V", at = @At("HEAD"), cancellable = true)
  private void minecheck$presentWithBlend(int width, int height, boolean blend, CallbackInfo ci) {
    if (WindowGlue.present((RenderTarget) (Object) this, colorTextureId)) {
      ci.cancel();
    }
  }
//?}
}
//?}
