//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.mixin.yarn;
import net.minecheck.gl.yarn.WindowGlue;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/**
 * Turns the client's normal window into the view-only surface and keeps its logical render size
 * fixed at the screenshot profile.
 *
 * <p>When {@code viewWindow} is on the window is created visible with its normal chrome. When it is
 * off the window is still created, but never mapped on screen. In both modes the logical
 * framebuffer and GUI dimensions always report the capture profile, so a resized or tiled window
 * changes only the physical preview.
 */
@Mixin(Window.class)
public class WindowMixin {

  @Shadow private int framebufferWidth;
  @Shadow private int framebufferHeight;
  @Shadow private int scaledWidth;
  @Shadow private int scaledHeight;
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  @Shadow private double scaleFactor;
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Shadow private int scaleFactor;
//?}

  private void minecheck$pinProfile() {
    GameWindowPolicy.Profile profile = WindowGlue.profile();
    this.framebufferWidth = profile.width();
    this.framebufferHeight = profile.height();
    this.scaledWidth = WindowGlue.ceilDiv(profile.width(), profile.guiScale());
    this.scaledHeight = WindowGlue.ceilDiv(profile.height(), profile.guiScale());
    this.scaleFactor = profile.guiScale();
  }

  @Inject(
      method = "<init>",
      at =
          @At(
              value = "INVOKE",
              target = "Lorg/lwjgl/glfw/GLFW;glfwDefaultWindowHints()V",
              shift = At.Shift.AFTER))
  private void minecheck$configureVisibility(CallbackInfo callback) {
    if (!WindowGlue.viewOnly()) {
      GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
    }
  }

  @Redirect(
      method = "<init>",
      at =
          @At(
              value = "INVOKE",
              target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J"))
  private long minecheck$createWindow(
      int width, int height, CharSequence title, long monitor, long share) {
    long handle = GLFW.glfwCreateWindow(width, height, title, monitor, share);
    if (handle != 0L) {
      if (!WindowGlue.viewOnly()) {
        GLFW.glfwHideWindow(handle);
      } else {
        GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
      }
    }
    return handle;
  }

  @Inject(method = "<init>", at = @At("TAIL"))
  private void minecheck$pinWindow(CallbackInfo callback) {
    minecheck$pinProfile();
  }

  @Inject(method = "onFramebufferSizeChanged", at = @At("TAIL"))
  private void minecheck$pinAfterResize(long handle, int width, int height, CallbackInfo callback) {
    minecheck$pinProfile();
  }

  @Inject(method = "setScaleFactor", at = @At("TAIL"))
  private void minecheck$pinAfterScale(CallbackInfo callback) {
    minecheck$pinProfile();
  }

  @Inject(method = "updateFramebufferSize", at = @At("TAIL"), require = 0)
  private void minecheck$pinAfterFramebufferUpdate(CallbackInfo callback) {
    minecheck$pinProfile();
  }

  @Inject(method = "setFramebufferWidth", at = @At("TAIL"), require = 0)
  private void minecheck$pinAfterWidthSet(int width, CallbackInfo callback) {
    minecheck$pinProfile();
  }

  @Inject(method = "setFramebufferHeight", at = @At("TAIL"), require = 0)
  private void minecheck$pinAfterHeightSet(int height, CallbackInfo callback) {
    minecheck$pinProfile();
  }

//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Inject(method = "shouldClose", at = @At("HEAD"), cancellable = true)
  private void minecheck$interceptClose(CallbackInfoReturnable<Boolean> cir) {
    if (!WindowGlue.viewOnly()) {
      return;
    }
    long handle = ((Window) (Object) this).getHandle();
    if (handle != 0L && GLFW.glfwWindowShouldClose(handle)) {
      GLFW.glfwSetWindowShouldClose(handle, false);
      GLFW.glfwHideWindow(handle);
    }
    cir.setReturnValue(false);
  }
//?}

//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  /**
   * Vanilla's close callback starts the shutdown watchdog in the background; with the callback left
   * unset the close button still sets GLFW's shouldClose flag, which {@link #minecheck$interceptClose}
   * consumes to hide the window without aborting the run.
   */
  @Inject(method = "setCloseCallback", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressCloseCallback(Runnable callback, CallbackInfo ci) {
    if (WindowGlue.viewOnly()) {
      ci.cancel();
    }
  }
//?}

  @Inject(method = "getFramebufferWidth", at = @At("HEAD"), cancellable = true)
  private void minecheck$framebufferWidth(CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().width());
  }

  @Inject(method = "getFramebufferHeight", at = @At("HEAD"), cancellable = true)
  private void minecheck$framebufferHeight(CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().height());
  }

  @Inject(method = "getScaledWidth", at = @At("HEAD"), cancellable = true)
  private void minecheck$scaledWidth(CallbackInfoReturnable<Integer> cir) {
    GameWindowPolicy.Profile profile = WindowGlue.profile();
    cir.setReturnValue(WindowGlue.ceilDiv(profile.width(), profile.guiScale()));
  }

  @Inject(method = "getScaledHeight", at = @At("HEAD"), cancellable = true)
  private void minecheck$scaledHeight(CallbackInfoReturnable<Integer> cir) {
    GameWindowPolicy.Profile profile = WindowGlue.profile();
    cir.setReturnValue(WindowGlue.ceilDiv(profile.height(), profile.guiScale()));
  }

  @Inject(method = "calculateScaleFactor", at = @At("HEAD"), cancellable = true)
  private void minecheck$guiScale(int desired, boolean fullscreen, CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().guiScale());
  }

//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  @Inject(method = "getScaleFactor", at = @At("HEAD"), cancellable = true)
  private void minecheck$scaleFactor(CallbackInfoReturnable<Double> cir) {
    cir.setReturnValue((double) WindowGlue.profile().guiScale());
  }
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Inject(method = "getScaleFactor", at = @At("HEAD"), cancellable = true)
  private void minecheck$scaleFactor(CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().guiScale());
  }
//?}
}
//?}
