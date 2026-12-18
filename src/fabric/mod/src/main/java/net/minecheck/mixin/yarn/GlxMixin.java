//? if 1.14.4 {
package net.minecheck.mixin.yarn;
import net.minecheck.gl.yarn.WindowGlue;
import com.mojang.blaze3d.platform.GLX;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Intercepts the close request through the 1.14.4 GLX helper that owns it. */
@Mixin(GLX.class)
public class GlxMixin {

  @Inject(method = "shouldClose", at = @At("HEAD"), cancellable = true)
  private static void minecheck$interceptClose(
      Window window, CallbackInfoReturnable<Boolean> cir) {
    if (!WindowGlue.viewOnly()) {
      return;
    }
    long handle = window.getHandle();
    if (handle != 0L && GLFW.glfwWindowShouldClose(handle)) {
      GLFW.glfwSetWindowShouldClose(handle, false);
      GLFW.glfwHideWindow(handle);
    }
    cir.setReturnValue(false);
  }
}
//?}
