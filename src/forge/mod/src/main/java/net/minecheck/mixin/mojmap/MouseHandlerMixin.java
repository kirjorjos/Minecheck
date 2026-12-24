//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.gl.WindowGlue;
import net.minecheck.platform.api.InjectedInput;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Ignores OS mouse input; synthetic input marked with {@link InjectedInput} still passes. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

  @Shadow private boolean mouseGrabbed;

//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(long handle, CallbackInfo ci) {
    ci.cancel();
  }
//?}

//? if 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(com.mojang.blaze3d.platform.Window window, CallbackInfo ci) {
    ci.cancel();
  }
//?}

  @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
  private void minecheck$keepCursorUnlocked(CallbackInfo ci) {
    WindowGlue.forceCursorNormal(WindowGlue.currentHandle());
    // Vanilla only continues held attack while the mouse is reported as grabbed; the cursor stays
    // unlocked because of the call above, so keep the input state vanilla expects.
    mouseGrabbed = true;
    ci.cancel();
  }

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
  @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardButton(
      long handle, net.minecraft.client.input.MouseButtonInfo info, int action, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }

  @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardScroll(long handle, double x, double y, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  @Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardMove(long handle, double x, double y, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }

  @Inject(method = "onDrop", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardDrop(long handle, java.util.List<?> paths, int action, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}

//? if 26.3 {
  @Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardMove(
      long handle, double x, double y, double dx, double dy, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }

  @Inject(method = "onDrop", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardDrop(long handle, java.util.List<?> paths, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardScroll(long handle, double x, double y, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}

}
//?}
