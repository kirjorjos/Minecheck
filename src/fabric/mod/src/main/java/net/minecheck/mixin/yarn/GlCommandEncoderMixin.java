//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.mixin.yarn;
import net.minecheck.gl.yarn.WindowGlue;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecheck.gl.GameWindowGl;
import net.minecraft.client.gl.GlCommandEncoder;
import net.minecraft.client.texture.GlTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Presents the logical frame into the physical window instead of a 1:1 blit. */
@Mixin(GlCommandEncoder.class)
public class GlCommandEncoderMixin {

  @Inject(method = "presentTexture", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(GpuTextureView view, CallbackInfo ci) {
    if (view == null || view.texture() == null) {
      return;
    }
    int textureId = ((GlTexture) view.texture()).getGlId();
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
