package net.minecheck.loader.forge.structure;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** The pre-1.9 structure block on 1.4.7; GUI and Lua only, never a command. */
public class BlockLegacyStructure extends Block {

  public BlockLegacyStructure(int id) {
    super(id, Material.iron);
    setBlockName("structure_block");
    setHardness(1.0f);
    setCreativeTab(CreativeTabs.tabMisc);
  }

  @Override
  public boolean hasTileEntity() {
    return true;
  }

  @Override
  public TileEntity createTileEntity(World world, int metadata) {
    return new TileEntityLegacyStructure();
  }

  @Override
  public void onNeighborBlockChange(World world, int x, int y, int z, int neighbor) {
    TileEntity tile = world.getBlockTileEntity(x, y, z);
    if (tile instanceof TileEntityLegacyStructure) {
      ((TileEntityLegacyStructure) tile).trigger();
    }
  }

  @Override
  public boolean onBlockActivated(
      World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY,
      float hitZ) {
    if (world.isRemote) {
      LegacyStructureGuiHandler.open(x, y, z);
    }
    return true;
  }
}
