//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.gl;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.loader.api.FabricLoader;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.gl.GameWindowGl;
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
//?}
//? if 26.3 {
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;
//?}
public final class WindowGlue {

  private WindowGlue() {}

  public static boolean viewOnly() {
    return GameWindowPolicy.visible(FabricLoader.getInstance().getConfigDir());
  }

  public static GameWindowPolicy.Profile profile() {
    return GameWindowPolicy.profile(FabricLoader.getInstance().getConfigDir());
  }

  public static int[] physicalFramebufferSize() {
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    long handle = Minecraft.getInstance().getWindow().handle();
    int[] width = new int[1];
    int[] height = new int[1];
    GLFW.glfwGetFramebufferSize(handle, width, height);
    return new int[] {Math.max(1, width[0]), Math.max(1, height[0])};
//?}
//? if 26.3 {
    Window.FramebufferSize size = Minecraft.getInstance().getWindow().queryFramebufferSize();
    return new int[] {Math.max(1, size.width()), Math.max(1, size.height())};
//?}
  }

  public static void hideWindow(long handle) {
    if (handle == 0L) {
      return;
    }
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    GLFW.glfwHideWindow(handle);
//?}
//? if 26.3 {
    SDLVideo.SDL_HideWindow(handle);
//?}
  }

  public static boolean closeRequested(long handle) {
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    return handle != 0L && GLFW.glfwWindowShouldClose(handle);
//?}
//? if 26.3 {
    return false;
//?}
  }

  public static void clearCloseRequest(long handle) {
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    if (handle != 0L) {
      GLFW.glfwSetWindowShouldClose(handle, false);
    }
//?}
  }

  public static void forceCursorNormal(long handle) {
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    if (handle != 0L) {
      GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
      GLFW.glfwSetInputMode(handle, GLFW.GLFW_RAW_MOUSE_MOTION, GLFW.GLFW_FALSE);
    }
//?}
//? if 26.3 {
    if (handle != 0L) {
      SDLMouse.SDL_SetWindowRelativeMouseMode(handle, false);
      SDLVideo.SDL_SetWindowMouseGrab(handle, false);
    }
//?}
  }

  public static int ceilDiv(int value, int divisor) {
    return Math.max(1, (value + divisor - 1) / divisor);
  }
}
//?}
