//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
package net.minecheck.mixin.yarn;
import net.minecheck.gl.yarn.WindowGlue;
import net.minecheck.gl.GameWindowGl;
import net.minecraft.client.gl.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/**
 * Replaces the old 1:1 framebuffer blit with an aspect-fitted present of the fixed logical frame
 * into whatever physical backbuffer the window currently has.
 */
@Mixin(Framebuffer.class)
public class FramebufferMixin {

  @Shadow private int colorAttachment;

  @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(int width, int height, CallbackInfo ci) {
    if (WindowGlue.present((Framebuffer) (Object) this, colorAttachment)) {
      ci.cancel();
    }
  }
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
  @Inject(method = "draw(IIZ)V", at = @At("HEAD"), cancellable = true)
  private void minecheck$presentWithBlend(int width, int height, boolean blit, CallbackInfo ci) {
    if (WindowGlue.present((Framebuffer) (Object) this, colorAttachment)) {
      ci.cancel();
    }
  }
//?}
}
//?}
