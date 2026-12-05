package net.minecheck.mixin.mojmap;

import net.minecheck.loader.fabric.FabricClientPlatform;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Counts finished frames for the screenshot suite.
 *
 * <p>A capture needs a frame count and not a delay: the read must pick up a frame drawn after the
 * chat was cleared, and one client tick is not one frame — a client that fell behind draws several
 * ticks in one frame. Fabric has no per-frame event that is not tied to the HUD being drawn, so the
 * end of the renderer's frame is the hook.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

  @Inject(method = "render", at = @At("TAIL"))
  private void minecheck$frameDrawn(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback) {
    FabricClientPlatform.notifyFrameDrawn();
  }
}
