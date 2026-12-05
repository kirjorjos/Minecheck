package net.minecheck.loader.forge.structure;

import net.minecraft.client.Minecraft;

/** Opens the 1.4.7 structure block's screen; kept apart so a dedicated server never loads it. */
final class LegacyStructureGuiHandler {

  private LegacyStructureGuiHandler() {}

  static void open(int x, int y, int z) {
    Minecraft.getMinecraft().displayGuiScreen(new GuiLegacyStructure(x, y, z));
  }
}
