//? if 26.3 {
package net.minecheck.mixin.mojmap;

import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.backend.opengl.GlBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecheck.gl.WindowGlue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The view-only presenter only exists for the OpenGL backend, so a run asking for a view window
 * tries OpenGL first even when the options prefer Vulkan. Vulkan remains the fallback; the window
 * mixin keeps that fallback hidden rather than showing an unscaled preview without the
 * progress overlay.
 */
@Mixin(PreferredGraphicsApi.class)
public class PreferredGraphicsApiMixin {

  @Inject(method = "getBackendsToTry", at = @At("HEAD"), cancellable = true)
  private void minecheck$preferOpenGlForViewOnly(CallbackInfoReturnable<GpuBackend[]> cir) {
    if (!WindowGlue.viewOnly()) {
      return;
    }
    cir.setReturnValue(new GpuBackend[] {new GlBackend(), new VulkanBackend()});
  }
}
//?}
