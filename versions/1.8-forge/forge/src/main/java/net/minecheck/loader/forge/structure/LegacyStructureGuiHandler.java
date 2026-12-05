package net.minecheck.loader.forge.structure;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

/** Routes this mod's structure-block screen; the server half is the block's tile entity. */
public class LegacyStructureGuiHandler implements IGuiHandler {

  @Override
  public Object getServerGuiElement(
      int id, EntityPlayer player, World world, int x, int y, int z) {
    return null;
  }

  @Override
  public Object getClientGuiElement(
      int id, EntityPlayer player, World world, int x, int y, int z) {
    return new GuiLegacyStructure(new BlockPos(x, y, z));
  }
}
