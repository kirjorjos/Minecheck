//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.forge.structure;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
//? if 1.7.10 {
import net.minecraft.block.BlockContainer;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.block.BlockContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
//?}
/** The pre-1.9 structure block on 1.4.7; GUI and Lua only, never a command. */
//? if 1.4.7 {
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
//?}
//? if 1.7.10 {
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
    return 0;
  }

  @Override
  public boolean renderAsNormalBlock() {
    return true;
  }

  @Override
  public boolean isOpaqueCube() {
    return true;
  }

  @Override
  public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister register) {
    this.blockIcon = register.registerIcon("minecraft:iron_block");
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
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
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

  @Override
  public int getRenderType() {
    return 3;
  }

  @Override
  public boolean isOpaqueCube() {
    return false;
  }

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
//?}
//?}
