package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * The pre-1.9 structure block on Legacy Fabric.
 *
 * <p>Registered as {@code minecraft:structure_block}, with the GUI as its only authoring surface.
 * There is no command registration; {@code /setblock} places it like any other block.
 */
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

  /** Standard cube rendering; the inherited value for a block with an entity is invisible. */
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
