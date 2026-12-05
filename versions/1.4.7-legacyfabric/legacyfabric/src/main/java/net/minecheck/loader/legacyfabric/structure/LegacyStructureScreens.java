package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.client.Minecraft;

/** Opens the 1.4.7 structure block's screen; kept apart so a server never loads a screen. */
final class LegacyStructureScreens {

  private LegacyStructureScreens() {}

  static void open(int x, int y, int z) {
    Minecraft.getMinecraft().openScreen(new LegacyStructureScreen(x, y, z));
  }
}
