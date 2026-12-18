//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.legacyfabric.structure;
//? if 1.4.7 {
import net.minecraft.client.Minecraft;
//?}
//? if 1.7.10 {
import net.minecraft.client.MinecraftClient;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
//?}
/** Opens the 1.4.7 structure block's screen; kept apart so a server never loads a screen. */
//? if 1.4.7 {
final class LegacyStructureScreens {

  private LegacyStructureScreens() {}

  static void open(int x, int y, int z) {
    Minecraft.getMinecraft().openScreen(new LegacyStructureScreen(x, y, z));
  }
}
//?}
//? if 1.7.10 {
final class LegacyStructureScreens {

  private LegacyStructureScreens() {}

  static void open(int x, int y, int z) {
    MinecraftClient.getInstance().setScreen(new LegacyStructureScreen(x, y, z));
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
final class LegacyStructureScreens {

  private LegacyStructureScreens() {}

  static void open(BlockPos pos) {
    MinecraftClient.getInstance().setScreen(new LegacyStructureScreen(pos));
  }
}
//?}
//?}
