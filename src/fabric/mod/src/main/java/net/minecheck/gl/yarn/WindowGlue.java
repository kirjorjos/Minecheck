//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.gl.yarn;

import net.fabricmc.loader.api.FabricLoader;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.gl.GameWindowGl;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;

public final class WindowGlue {

  private WindowGlue() {}

  public static boolean viewOnly() {
    return GameWindowPolicy.visible(FabricLoader.getInstance().getConfigDir());
  }

  public static GameWindowPolicy.Profile profile() {
    return GameWindowPolicy.profile(FabricLoader.getInstance().getConfigDir());
  }

  public static Window clientWindow() {
//? if 1.14.4 {
    return MinecraftClient.getInstance().window;
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
    return MinecraftClient.getInstance().getWindow();
//?}
  }

  public static int[] physicalFramebufferSize() {
    long handle = clientWindow().getHandle();
    int[] width = new int[1];
    int[] height = new int[1];
    GLFW.glfwGetFramebufferSize(handle, width, height);
    int w = width[0];
    int h = height[0];
    if (w <= 0 || h <= 0) {
      w = 1;
      h = 1;
    }
    return new int[] {w, h};
  }

  public static boolean present(Framebuffer framebuffer, int textureId) {
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    if (textureId == 0 || width <= 0 || height <= 0) {
      return false;
    }
    int[] physical = physicalFramebufferSize();
    return GameWindowGl.present(
        textureId, width, height, physical[0], physical[1], viewOnly());
  }

  public static int ceilDiv(int value, int divisor) {
    return Math.max(1, (value + divisor - 1) / divisor);
  }
}
//?}
