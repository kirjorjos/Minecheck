//? if 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.gl.WindowGlue;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import net.minecheck.gl.GameWindowGl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Presents the logical frame into the physical SDL window instead of a clipped 1:1 blit. */
@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlSurface")
public class GlSurfaceMixin {

  @Inject(method = "blitFromTexture", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(CommandEncoderBackend encoder, GpuTextureView view, CallbackInfo ci) {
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
