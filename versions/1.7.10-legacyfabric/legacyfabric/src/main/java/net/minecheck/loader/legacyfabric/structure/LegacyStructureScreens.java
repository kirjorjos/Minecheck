package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.client.MinecraftClient;

/** Opens the 1.7.10 structure block's screen; kept apart so a server never loads a screen. */
final class LegacyStructureScreens {

  private LegacyStructureScreens() {}

  static void open(int x, int y, int z) {
    MinecraftClient.getInstance().setScreen(new LegacyStructureScreen(x, y, z));
  }
}
