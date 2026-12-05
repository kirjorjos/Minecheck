package net.minecheck.loader.forge.structure;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** Routes the 1.7.10 structure-block screen; the server half is the block's tile entity. */
public class LegacyStructureGuiHandler implements IGuiHandler {

  @Override
  public Object getServerGuiElement(
      int id, EntityPlayer player, World world, int x, int y, int z) {
    return null;
  }

  @Override
  public Object getClientGuiElement(
      int id, EntityPlayer player, World world, int x, int y, int z) {
    return new GuiLegacyStructure(x, y, z);
  }
}
