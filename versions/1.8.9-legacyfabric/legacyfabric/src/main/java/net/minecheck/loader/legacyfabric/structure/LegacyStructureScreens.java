package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/**
 * Opens the structure block's screen.
 *
 * <p>Its own class so a dedicated server never loads a screen: the block only reaches it through
 * the {@code world.isClient} branch.
 */
final class LegacyStructureScreens {

  private LegacyStructureScreens() {}

  static void open(BlockPos pos) {
    MinecraftClient.getInstance().setScreen(new LegacyStructureScreen(pos));
  }
}
