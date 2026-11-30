package net.minecheck.loader.forge.structure;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

/**
 * The pre-1.9 structure block.
 *
 * <p>It is registered as {@code minecraft:structure_block} so {@code /setblock}, the Lua helper and
 * a script's block id are the same strings the 1.10+ block answers. Opening it is the GUI; there is
 * no command surface.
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
  public boolean hasTileEntity(IBlockState state) {
    return true;
  }

  @Override
  public TileEntity createTileEntity(World world, IBlockState state) {
    return new TileEntityLegacyStructure();
  }

  /** Standard cube rendering; {@link BlockContainer}'s default is the invisible renderer. */
  @Override
  public int getRenderType() {
    return 3;
  }

  @Override
  public boolean isOpaqueCube() {
    return false;
  }

  /** Redstone is how a script (and the 1.10 block) triggers SAVE and LOAD. */
  @Override
  public void onNeighborBlockChange(World world, BlockPos pos, IBlockState state, Block neighbor) {
    TileEntityLegacyStructure tile = MinecheckStructureCompat.at(world, pos);
    if (tile != null) {
      tile.trigger();
    }
  }

  @Override
  public boolean onBlockActivated(
      World world,
      BlockPos pos,
      IBlockState state,
      EntityPlayer player,
      EnumFacing side,
      float hitX,
      float hitY,
      float hitZ) {
    if (!world.isRemote) {
      player.openGui(
          MinecheckStructureCompat.MOD, 0, world, pos.getX(), pos.getY(), pos.getZ());
    }
    return true;
  }
}
