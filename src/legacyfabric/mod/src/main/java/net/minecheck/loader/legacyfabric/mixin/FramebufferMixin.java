//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9.4 || 1.10.2 || 1.11.2 || 1.12.2 {
package net.minecheck.loader.legacyfabric.mixin;

import net.minecheck.loader.legacyfabric.LegacyFabricViewOnly;
import net.minecraft.client.gl.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the vanilla frame blit with the aspect-fitted view-only present. */
@Mixin(Framebuffer.class)
public class FramebufferMixin {

  @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
  private void minecheck$present(int width, int height, CallbackInfo ci) {
    if (LegacyFabricViewOnly.presentFramebuffer((Object) this)) {
      ci.cancel();
    }
  }
}
//?}
