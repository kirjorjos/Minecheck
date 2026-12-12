//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.loader.api.FabricLoader;
import net.minecheck.common.config.GameWindowPolicy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import com.mojang.blaze3d.systems.GpuBackend;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}
//? if 26.3 {
import org.lwjgl.sdl.SDLVideo;
//?}
/**
 * Creates the client's
 * window unmapped when {@code hideGameWindow} says so. The target is the same class in different
 * mappings, so the reasoning lives in the yarn mixin's javadoc.
 *
 * <p>26.1 moved window creation out of the constructor: {@code <init>} no longer touches GLFW's
 * hints, and {@code createGlfwWindow} asks the GPU backend for its hints before calling {@code
 * glfwCreateWindow}. The hint therefore has to be set between those two calls, and that call site
 * is inside an ordinary static method — which is what lets this be a callback injector, where the
 * older lines needed a redirect because their call sat in a constructor.
 *
 * <p>Registered through the {@code MixinConfigs} manifest attribute (see the module's build
 * script), client-only, because a dedicated server has no window to hide.
 */
    // After the backend's own hints, so the window is created invisible rather than hidden a frame
    // later; the hints Minecraft set are untouched, only this one is added.
  /**
   * Hides the window the moment its constructor returns.
   *
   * <p>What it protects against is the hint above being ignored: GLFW drops window hints set before
   * the library is initialised, and nothing in Minecheck guarantees the game initialised it before
   * this constructor's hint block. The constructor has not swapped a frame yet, so a window hidden
   * here was never seen.
   */
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
@Mixin(Window.class)
public class WindowMixin {

  @Inject(
      method = "createGlfwWindow",
      at =
          @At(
              value = "INVOKE",
              target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J"))
  private static void minecheck$hideBeforeCreation(
      int width,
      int height,
      String title,
      long monitor,
      GpuBackend backend,
      CallbackInfoReturnable<Long> callback) {
    if (GameWindowPolicy.hide(FabricLoader.getInstance().getConfigDir())) {
      GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
    }
  }

  @Inject(method = "<init>", at = @At("TAIL"))
  private void minecheck$hideWindowAfterCreation(CallbackInfo callback) {
    if (!GameWindowPolicy.hide(FabricLoader.getInstance().getConfigDir())) {
      return;
    }
    long handle = ((Window) (Object) this).handle();
    if (handle != 0L) {
      GLFW.glfwHideWindow(handle);
    }
  }
}
//?}
//? if 26.3 {
@Mixin(Window.class)
public class WindowMixin {

  @Inject(method = "<init>", at = @At("TAIL"))
  private void minecheck$hideWindowAfterCreation(CallbackInfo callback) {
    if (!GameWindowPolicy.hide(FabricLoader.getInstance().getConfigDir())) {
      return;
    }
    long handle = ((Window) (Object) this).handle();
    if (handle != 0L) {
      SDLVideo.SDL_HideWindow(handle);
    }
  }
}
//?}
//?}
