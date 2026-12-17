//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.gl;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
//? if 1.20.1 {
import net.minecraftforge.fml.loading.FMLPaths;
//?}
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
import net.neoforged.fml.loading.FMLPaths;
//?}
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.gl.GameWindowGl;
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import org.lwjgl.glfw.GLFW;
//?}
//? if 26.3 {
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
import com.mojang.blaze3d.pipeline.RenderTarget;
//?}
public final class WindowGlue {

  private WindowGlue() {}

  public static boolean viewOnly() {
    return GameWindowPolicy.visible(FMLPaths.CONFIGDIR.get());
  }

  public static GameWindowPolicy.Profile profile() {
    return GameWindowPolicy.profile(FMLPaths.CONFIGDIR.get());
  }

  public static long windowHandle(Window window) {
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
    return window.getWindow();
//?}
//? if 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
    return window.handle();
//?}
  }

  public static long currentHandle() {
    return windowHandle(Minecraft.getInstance().getWindow());
  }

  public static int[] physicalFramebufferSize() {
//? if 26.3 {
    Window.FramebufferSize size = Minecraft.getInstance().getWindow().queryFramebufferSize();
    return new int[] {Math.max(1, size.width()), Math.max(1, size.height())};
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    long handle = currentHandle();
    int[] width = new int[1];
    int[] height = new int[1];
    GLFW.glfwGetFramebufferSize(handle, width, height);
    return new int[] {Math.max(1, width[0]), Math.max(1, height[0])};
//?}
  }

  public static void hideWindow(long handle) {
    if (handle == 0L) {
      return;
    }
//? if 26.3 {
    SDLVideo.SDL_HideWindow(handle);
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    GLFW.glfwHideWindow(handle);
//?}
  }

  public static boolean closeRequested(long handle) {
//? if 26.3 {
    return false;
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    return handle != 0L && GLFW.glfwWindowShouldClose(handle);
//?}
  }

  public static void clearCloseRequest(long handle) {
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
    if (handle != 0L) {
      GLFW.glfwSetWindowShouldClose(handle, false);
    }
//?}
  }

  public static void forceCursorNormal(long handle) {
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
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

//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
  public static boolean present(RenderTarget target, int textureId) {
    int width = target.width;
    int height = target.height;
    if (textureId == 0 || width <= 0 || height <= 0) {
      return false;
    }
    int[] physical = physicalFramebufferSize();
    return GameWindowGl.present(
        textureId, width, height, physical[0], physical[1], viewOnly());
  }
//?}

  public static int ceilDiv(int value, int divisor) {
    return Math.max(1, (value + divisor - 1) / divisor);
  }
}
//?}
