//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.legacyfabric.structure;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;
//? if 1.7.10 {
import net.minecraft.block.Block;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
//?}
/** The pre-1.9 structure block on 1.4.7 Legacy Fabric; GUI and Lua only, no command. */
  /**
   * The standard cube renderer. On this line type 3 is fire, so answering 3 without being a fire
   * block makes the renderer cast this block to one and the client dies the first time a chunk
   * holding it is drawn.
   */
//? if 1.4.7 {
public class LegacyStructureBlock extends BlockWithEntity {

  public LegacyStructureBlock(int id) {
    super(id, Material.IRON);
    setTranslationKey("structure_block");
    setStrength(1.0f);
    setItemGroup(ItemGroup.MISC);
  }

  @Override
  public BlockEntity method_309(World world) {
    return new LegacyStructureBlockEntity();
  }

  @Override
  public boolean hasBlockEntity() {
    return true;
  }

  @Override
  public int getBlockType() {
    return 0;
  }

  @Override
  public boolean renderAsNormalBlock() {
    return true;
  }

  @Override
  public void onNeighborUpdate(World world, int x, int y, int z, int neighbor) {
    BlockEntity tile = world.getBlockEntity(x, y, z);
    if (tile instanceof LegacyStructureBlockEntity) {
      ((LegacyStructureBlockEntity) tile).trigger();
    }
  }

  @Override
  public boolean onActivated(
      World world,
      int x,
      int y,
      int z,
      PlayerEntity player,
      int side,
      float hitX,
      float hitY,
      float hitZ) {
    if (world.isClient) {
      LegacyStructureScreens.open(x, y, z);
    }
    return true;
  }
}
//?}
//? if 1.7.10 {
public class LegacyStructureBlock extends BlockWithEntity {

  public LegacyStructureBlock() {
    super(Material.IRON);
    setTranslationKey("structure_block");
    setStrength(1.0f);
    setItemGroup(ItemGroup.MISC);
  }

  @Override
  public BlockEntity createBlockEntity(World world, int metadata) {
    return new LegacyStructureBlockEntity();
  }

  @Override
  public boolean hasBlockEntity() {
    return true;
  }

  @Override
  public int getBlockType() {
    return 0;
  }

  @Override
  public boolean renderAsNormalBlock() {
    return true;
  }

  @Override
  protected String getTextureName() {
    return "iron_block";
  }

  @Override
  public void onNeighborUpdate(World world, int x, int y, int z, Block neighbor) {
    BlockEntity tile = world.getBlockEntity(x, y, z);
    if (tile instanceof LegacyStructureBlockEntity) {
      ((LegacyStructureBlockEntity) tile).trigger();
    }
  }

  @Override
  public boolean onActivated(
      World world,
      int x,
      int y,
      int z,
      PlayerEntity player,
      int side,
      float hitX,
      float hitY,
      float hitZ) {
    if (world.isClient) {
      LegacyStructureScreens.open(x, y, z);
    }
    return true;
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public class LegacyStructureBlock extends BlockWithEntity {

  public LegacyStructureBlock() {
    super(Material.IRON);
    setTranslationKey("structure_block");
    setStrength(1.0f);
    setItemGroup(ItemGroup.MISC);
  }

  @Override
  public BlockEntity createBlockEntity(World world, int metadata) {
    return new LegacyStructureBlockEntity();
  }

  @Override
  public boolean hasBlockEntity() {
    return true;
  }

  @Override
  public int getBlockType() {
    return 3;
  }

  @Override
  public boolean renderAsNormalBlock() {
    return false;
  }

  @Override
  public void neighborUpdate(World world, BlockPos pos, BlockState state, Block neighbor) {
    BlockEntity tile = world.getBlockEntity(pos);
    if (tile instanceof LegacyStructureBlockEntity) {
      ((LegacyStructureBlockEntity) tile).trigger();
    }
  }

  @Override
  public boolean onUse(
      World world,
      BlockPos pos,
      BlockState state,
      PlayerEntity player,
      Direction side,
      float hitX,
      float hitY,
      float hitZ) {
    if (world.isClient) {
      LegacyStructureScreens.open(pos);
    }
    return true;
  }
}
//?}
//?}
