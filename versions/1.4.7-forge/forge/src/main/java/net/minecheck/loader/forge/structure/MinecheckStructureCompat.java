package net.minecheck.loader.forge.structure;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Registers 1.4.7's block, its item and its tile entity.
 *
 * <p>This line registers in fixed arrays: the block at 4000 and the matching item one block-id
 * range above it. The tile entity is registered under both ids the plugin uses.
 */
public final class MinecheckStructureCompat {

  public static final int BLOCK_ID = 4000;
  public static final int ITEM_ID = BLOCK_ID + 256;

  public static final BlockLegacyStructure BLOCK = new BlockLegacyStructure(BLOCK_ID);

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    Block.blocksList[BLOCK_ID] = BLOCK;
    Item.itemsList[ITEM_ID] = new ItemBlock(BLOCK_ID);
    TileEntity.addMapping(TileEntityLegacyStructure.class, "minecraft:structure_block");
    TileEntity.addMapping(TileEntityLegacyStructure.class, "minecheck:structure_block");
    TileEntity.addMapping(TileEntityLegacyStructure.class, "StructureBlock");
  }

  public static TileEntityLegacyStructure at(World world, int x, int y, int z) {
    TileEntity tile = world.getBlockTileEntity(x, y, z);
    return tile instanceof TileEntityLegacyStructure ? (TileEntityLegacyStructure) tile : null;
  }
}
