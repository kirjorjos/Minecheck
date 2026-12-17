//? if 1.4.7 || 1.7.10 {
package net.minecheck.loader.legacyfabric.mixin;

import net.minecheck.loader.legacyfabric.LegacyFabricViewOnly;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class RenderFrameMixin {

  @Inject(method = "renderGui", at = @At("HEAD"), require = 1)
  private void minecheck$renderStart(float tickDelta, CallbackInfo ci) {
    LegacyFabricViewOnly.onRenderStart();
  }

  @Inject(method = "renderGui", at = @At("TAIL"), require = 1)
  private void minecheck$renderEnd(float tickDelta, CallbackInfo ci) {
    LegacyFabricViewOnly.onRenderEnd();
  }
}
//?}
//? if 1.8 {
package net.minecheck.loader.legacyfabric.mixin;

import net.minecheck.loader.legacyfabric.LegacyFabricViewOnly;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class RenderFrameMixin {

  @Inject(method = "method_9775", at = @At("HEAD"), require = 1)
  private void minecheck$renderStart(float tickDelta, CallbackInfo ci) {
    LegacyFabricViewOnly.onRenderStart();
  }

  @Inject(method = "method_9775", at = @At("TAIL"), require = 1)
  private void minecheck$renderEnd(float tickDelta, CallbackInfo ci) {
    LegacyFabricViewOnly.onRenderEnd();
  }
}
//?}
//? if 1.8.8 || 1.8.9 || 1.9.4 || 1.10.2 || 1.11.2 || 1.12.2 {
package net.minecheck.loader.legacyfabric.mixin;

import net.minecheck.loader.legacyfabric.LegacyFabricViewOnly;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class RenderFrameMixin {

  @Inject(method = "render", at = @At("HEAD"), require = 1)
  private void minecheck$renderStart(float tickDelta, long nanoTime, CallbackInfo ci) {
    LegacyFabricViewOnly.onRenderStart();
  }

  @Inject(method = "render", at = @At("TAIL"), require = 1)
  private void minecheck$renderEnd(float tickDelta, long nanoTime, CallbackInfo ci) {
    LegacyFabricViewOnly.onRenderEnd();
  }
}
//?}
