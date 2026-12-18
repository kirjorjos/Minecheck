//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.gl.WindowGlue;
import com.mojang.blaze3d.platform.Window;
import net.minecheck.common.config.GameWindowPolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import org.lwjgl.glfw.GLFW;
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.3 {
import org.spongepowered.asm.mixin.injection.Redirect;
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import com.mojang.blaze3d.systems.GpuBackend;
//?}
//? if 26.3 {
import com.mojang.renderpearl.api.device.GpuBackend;
import org.lwjgl.sdl.SDLVideo;
//?}
/** View-only visibility, close interception and fixed logical render profile. */
@Mixin(Window.class)
public class WindowMixin {

//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Redirect(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwDefaultWindowHints()V"))
  private void minecheck$resetWindowHints() {
    GLFW.glfwDefaultWindowHints();
    if (!WindowGlue.viewOnly()) {
      GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
    }
  }
//?}

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  @Inject(
      method = "createGlfwWindow",
      at =
          @At(
              value = "INVOKE",
              target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J"))
  private static void minecheck$configureVisibility(
      int width,
      int height,
      String title,
      long monitor,
      GpuBackend backend,
      CallbackInfoReturnable<Long> callback) {
    if (!WindowGlue.viewOnly()) {
      GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
    }
  }
//?}

  @Inject(method = "<init>", at = @At("TAIL"))
  private void minecheck$finishWindowCreation(CallbackInfo callback) {
    if (!WindowGlue.viewOnly()) {
      WindowGlue.hideWindow(WindowGlue.windowHandle((Window) (Object) this));
    }
  }

  @Inject(method = "shouldClose", at = @At("HEAD"), cancellable = true)
  private void minecheck$interceptClose(CallbackInfoReturnable<Boolean> cir) {
    if (!WindowGlue.viewOnly()) {
      return;
    }
    long handle = WindowGlue.windowHandle((Window) (Object) this);
    if (WindowGlue.closeRequested(handle)) {
      WindowGlue.clearCloseRequest(handle);
      WindowGlue.hideWindow(handle);
    }
    cir.setReturnValue(false);
  }

//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  /**
   * Vanilla's close callback starts the shutdown watchdog in the background; with the callback left
   * unset the close button still sets GLFW's shouldClose flag, which {@link #minecheck$interceptClose}
   * consumes to hide the window without aborting the run.
   */
  @Inject(method = "setWindowCloseCallback", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressCloseCallback(Runnable callback, CallbackInfo ci) {
    if (WindowGlue.viewOnly()) {
      ci.cancel();
    }
  }
//?}

//? if 26.3 {
  @Redirect(
      method = "createWindowStatic",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lcom/mojang/renderpearl/api/device/GpuBackend;createWindow(Ljava/lang/String;IIJ)J"))
  private static long minecheck$createWindow(
      GpuBackend backend, String title, int width, int height, long flags) {
    boolean viewOnly = WindowGlue.viewOnly();
    boolean presenter = backend instanceof com.mojang.renderpearl.backend.opengl.GlBackend;
    if (!viewOnly || !presenter) {
      if (viewOnly) {
        java.util.logging.Logger.getLogger("Minecheck")
            .warning(
                "Minecheck: the view-only presenter only supports the OpenGL backend on 26.3 —"
                    + " creating the "
                    + backend.getName()
                    + " window hidden");
      }
      flags |= SDLVideo.SDL_WINDOW_HIDDEN;
    }
    return backend.createWindow(title, width, height, flags);
  }

  @Inject(method = "requestClose", at = @At("HEAD"), cancellable = true)
  private void minecheck$interceptRequestClose(CallbackInfo ci) {
    if (!WindowGlue.viewOnly()) {
      return;
    }
    WindowGlue.hideWindow(WindowGlue.windowHandle((Window) (Object) this));
    ci.cancel();
  }

  @Inject(method = "onQuitRequested", at = @At("HEAD"), cancellable = true)
  private void minecheck$interceptQuit(CallbackInfo ci) {
    if (!WindowGlue.viewOnly()) {
      return;
    }
    WindowGlue.hideWindow(WindowGlue.windowHandle((Window) (Object) this));
    ci.cancel();
  }
//?}

  @Inject(method = "getWidth", at = @At("HEAD"), cancellable = true)
  private void minecheck$framebufferWidth(CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().width());
  }

  @Inject(method = "getHeight", at = @At("HEAD"), cancellable = true)
  private void minecheck$framebufferHeight(CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().height());
  }

  @Inject(method = "getGuiScaledWidth", at = @At("HEAD"), cancellable = true)
  private void minecheck$scaledWidth(CallbackInfoReturnable<Integer> cir) {
    GameWindowPolicy.Profile profile = WindowGlue.profile();
    cir.setReturnValue(WindowGlue.ceilDiv(profile.width(), profile.guiScale()));
  }

  @Inject(method = "getGuiScaledHeight", at = @At("HEAD"), cancellable = true)
  private void minecheck$scaledHeight(CallbackInfoReturnable<Integer> cir) {
    GameWindowPolicy.Profile profile = WindowGlue.profile();
    cir.setReturnValue(WindowGlue.ceilDiv(profile.height(), profile.guiScale()));
  }

  @Inject(method = "calculateScale", at = @At("HEAD"), cancellable = true)
  private void minecheck$guiScale(int desired, boolean fullscreen, CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().guiScale());
  }

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
  @Inject(method = "getGuiScale", at = @At("HEAD"), cancellable = true)
  private void minecheck$currentGuiScale(CallbackInfoReturnable<Integer> cir) {
    cir.setReturnValue(WindowGlue.profile().guiScale());
  }
//?}
}
//?}
