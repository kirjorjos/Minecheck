package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.block.Block;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

/** The pre-1.9 structure block on 1.7.10 Legacy Fabric; GUI and Lua only, no command. */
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
