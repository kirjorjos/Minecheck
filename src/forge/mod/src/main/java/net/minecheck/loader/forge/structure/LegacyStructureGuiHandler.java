//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.forge.structure;
//? if 1.4.7 {
import net.minecraft.client.Minecraft;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
//?}
/** Opens the 1.4.7 structure block's screen; kept apart so a dedicated server never loads it. */
//? if 1.4.7 {
final class LegacyStructureGuiHandler {

  private LegacyStructureGuiHandler() {}

  static void open(int x, int y, int z) {
    Minecraft.getMinecraft().displayGuiScreen(new GuiLegacyStructure(x, y, z));
  }
}
//?}
//? if 1.7.10 {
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
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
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
//?}
//?}
