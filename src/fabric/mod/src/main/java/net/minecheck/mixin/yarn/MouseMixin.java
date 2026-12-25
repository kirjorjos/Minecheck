//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.mixin.yarn;
import net.minecheck.gl.yarn.WindowGlue;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
@Mixin(Mouse.class)
public class MouseMixin {

//? if 1.14.4 || 1.15.2 {
  @Shadow private boolean isCursorLocked;
//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Shadow private boolean cursorLocked;
//?}

  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(long handle, CallbackInfo ci) {
    ci.cancel();
  }

  @Inject(method = "lockCursor", at = @At("HEAD"), cancellable = true)
  private void minecheck$keepCursorUnlocked(CallbackInfo ci) {
    long handle = WindowGlue.clientWindow().getHandle();
    GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
    GLFW.glfwSetInputMode(handle, GLFW.GLFW_RAW_MOUSE_MOTION, GLFW.GLFW_FALSE);
    // Vanilla only continues held attack while the mouse reports itself locked; the cursor stays
    // visibly unlocked because of the mode calls above, so keep the state vanilla expects.
//? if 1.14.4 || 1.15.2 {
    isCursorLocked = true;
//?}
//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
    cursorLocked = true;
//?}
    ci.cancel();
  }
}
//?}
//? if 1.21.10 || 1.21.11 {
@Mixin(Mouse.class)
public class MouseMixin {

  @Shadow private boolean cursorLocked;

  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(net.minecraft.client.util.Window window, CallbackInfo ci) {
    ci.cancel();
  }

  @Inject(method = "lockCursor", at = @At("HEAD"), cancellable = true)
  private void minecheck$keepCursorUnlocked(CallbackInfo ci) {
    long handle = WindowGlue.clientWindow().getHandle();
    GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
    GLFW.glfwSetInputMode(handle, GLFW.GLFW_RAW_MOUSE_MOTION, GLFW.GLFW_FALSE);
    // Vanilla only continues held attack while the mouse reports itself locked; the cursor stays
    // visibly unlocked because of the mode calls above, so keep the state vanilla expects.
    cursorLocked = true;
    ci.cancel();
  }
}
//?}
//?}
