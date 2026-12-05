package net.minecheck.mixin.mojmap;

import com.mojang.blaze3d.platform.Window;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Forge/Mojmap twin of {@code net.minecheck.mixin.yarn.WindowMixin}: creates the client's
 * window unmapped when {@code hideGameWindow} says so. The target is the same class in different
 * mappings, so the reasoning lives in the yarn mixin's javadoc.
 *
 * <p>26.3 replaced GLFW with SDL, and the window is created by the GPU backend behind {@code
 * createWindow}: there is no window hint Minecheck can set before creation any more. The window is
 * therefore hidden the moment the constructor returns, before anything has been drawn to it.
 *
 * <p>Registered through the {@code MixinConfigs} manifest attribute (see the module's build
 * script), client-only, because a dedicated server has no window to hide.
 */
@Mixin(Window.class)
public class WindowMixin {

  /**
   * Hides the window the moment its constructor returns.
   *
   * <p>The constructor has not swapped a frame yet, so a window hidden here was never seen. This is
   * the last point Minecheck can hide it from: SDL's creation call sits inside the GPU backend.
   */
  @Inject(method = "<init>", at = @At("TAIL"))
  private void minecheck$hideWindowAfterCreation(CallbackInfo callback) {
    if (!GameWindowPolicy.hide(FMLPaths.CONFIGDIR.get())) {
      return;
    }
    long handle = ((Window) (Object) this).handle();
    if (handle != 0L) {
      SDLVideo.SDL_HideWindow(handle);
    }
  }
}
