package net.minecheck.loader.forge.structure;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * The pre-1.9 structure block on 1.7.10.
 *
 * <p>This line has metadata instead of block states, so the block is a plain container whose tile
 * entity holds the configuration. Registered as {@code minecraft:structure_block}; no command.
 */
public class BlockLegacyStructure extends BlockContainer {

  public BlockLegacyStructure() {
    super(Material.iron);
    setUnlocalizedName("structure_block");
    setHardness(1.0f);
    setCreativeTab(CreativeTabs.tabMisc);
  }

  @Override
  public TileEntity createNewTileEntity(World world, int metadata) {
    return new TileEntityLegacyStructure();
  }

  @Override
  public boolean hasTileEntity(int metadata) {
    return true;
  }

  @Override
  public TileEntity createTileEntity(World world, int metadata) {
    return new TileEntityLegacyStructure();
  }

  @Override
  public int getRenderType() {
    return 3;
  }

  @Override
  public boolean isOpaqueCube() {
    return false;
  }

  @Override
  public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
    TileEntity tile = world.getTileEntity(x, y, z);
    if (tile instanceof TileEntityLegacyStructure) {
      ((TileEntityLegacyStructure) tile).trigger();
    }
  }

  @Override
  public boolean onBlockActivated(
      World world,
      int x,
      int y,
      int z,
      EntityPlayer player,
      int side,
      float hitX,
      float hitY,
      float hitZ) {
    if (!world.isRemote) {
      player.openGui(MinecheckStructureCompat.MOD, 0, world, x, y, z);
    }
    return true;
  }
}
