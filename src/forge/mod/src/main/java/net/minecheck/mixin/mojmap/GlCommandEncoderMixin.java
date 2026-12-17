//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
package net.minecheck.mixin.mojmap;
import net.minecheck.gl.WindowGlue;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecheck.gl.GameWindowGl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Presents the logical frame into the physical window instead of a 1:1 blit. */
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 {
@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public class GlCommandEncoderMixin {

  @Inject(method = "presentTexture", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(GpuTextureView view, CallbackInfo ci) {
    if (view == null || view.texture() == null) {
      return;
    }
    int textureId = ((GlTexture) view.texture()).glId();
    int[] physical = WindowGlue.physicalFramebufferSize();
    if (GameWindowGl.present(
        textureId,
        view.getWidth(0),
        view.getHeight(0),
        physical[0],
        physical[1],
        WindowGlue.viewOnly())) {
      ci.cancel();
    }
  }
}
//?}
//? if 26.2 {
@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public class GlCommandEncoderMixin {

  @Inject(method = "presentTexture", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(GpuTextureView view, int width, int height, CallbackInfo ci) {
    if (view == null || view.texture() == null) {
      return;
    }
    int textureId = ((GlTexture) view.texture()).glId();
    int[] physical = WindowGlue.physicalFramebufferSize();
    if (GameWindowGl.present(
        textureId,
        view.getWidth(0),
        view.getHeight(0),
        physical[0],
        physical[1],
        WindowGlue.viewOnly())) {
      ci.cancel();
    }
  }
}
//?}
//?}
