package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

/** The pre-1.9 structure block on 1.4.7 Legacy Fabric; GUI and Lua only, no command. */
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

  /**
   * The standard cube renderer. On this line type 3 is fire, so answering 3 without being a fire
   * block makes the renderer cast this block to one and the client dies the first time a chunk
   * holding it is drawn.
   */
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
