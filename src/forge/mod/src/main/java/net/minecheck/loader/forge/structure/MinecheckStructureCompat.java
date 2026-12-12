//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.forge.structure;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
//? if 1.4.7 {
import net.minecraft.item.Item;
import net.minecraft.world.World;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemBlock;
import net.minecraft.world.World;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
//?}
/**
 * Registers 1.4.7's block, its item and its tile entity.
 *
 * <p>This line registers in fixed arrays: the block at 3000 and the matching item one block-id
 * range above it. Both ids have to stay under 4096: this line derives an item's id from its block
 * as {@code 256 + blockId}, and FML's world-id snapshot indexes the 4096-entry block array with
 * that item id. A block at 4000 answered item 4256, which crashed the game during preInit and left
 * the client alive on its crash screen until the run timed out. The tile entity is registered under
 * both ids the plugin uses.
 */
  /** The highest block id whose {@code +256} item id still fits this line's block array. */
    // No item is registered: this line's `ItemBlock(int)` reads `Block.blocksList[id + 256]`, so
    // the block a player would have to hold cannot be named by this id, and a checkpoint places the
    // block straight into the world instead of handing out the item.
//? if 1.4.7 {
public final class MinecheckStructureCompat {

  private static final int MAX_BLOCK_ID = 4096 - 256 - 1;

  public static final int BLOCK_ID = 3000;

  public static final BlockLegacyStructure BLOCK = new BlockLegacyStructure(BLOCK_ID);

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    if (BLOCK_ID > MAX_BLOCK_ID) {
      throw new IllegalStateException(
          "structure block id " + BLOCK_ID + " exceeds " + MAX_BLOCK_ID + " on this line");
    }
    Block.blocksList[BLOCK_ID] = BLOCK;
    TileEntity.addMapping(TileEntityLegacyStructure.class, "minecraft:structure_block");
    TileEntity.addMapping(TileEntityLegacyStructure.class, "minecheck:structure_block");
    TileEntity.addMapping(TileEntityLegacyStructure.class, "StructureBlock");
  }

  public static TileEntityLegacyStructure at(World world, int x, int y, int z) {
    TileEntity tile = world.getBlockTileEntity(x, y, z);
    return tile instanceof TileEntityLegacyStructure ? (TileEntityLegacyStructure) tile : null;
  }
}
//?}
//? if 1.7.10 {
public final class MinecheckStructureCompat {

  public static Object MOD = MinecheckStructureCompat.class;

  public static final BlockLegacyStructure BLOCK = new BlockLegacyStructure();

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register(Object mod) {
    MOD = mod;
    if (registered) {
      return;
    }
    registered = true;
    Block.blockRegistry.addObject(4000, "minecraft:structure_block", BLOCK);
    GameRegistry.registerItem(new ItemBlock(BLOCK), "structure_block");
    GameRegistry.registerTileEntityWithAlternatives(
        TileEntityLegacyStructure.class,
        "minecheck:structure_block",
        "minecraft:structure_block");
  }

  public static TileEntityLegacyStructure at(World world, int x, int y, int z) {
    TileEntity tile = world.getTileEntity(x, y, z);
    return tile instanceof TileEntityLegacyStructure ? (TileEntityLegacyStructure) tile : null;
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public final class MinecheckStructureCompat {

  public static Object MOD = MinecheckStructureCompat.class;

  public static final BlockLegacyStructure BLOCK = new BlockLegacyStructure();

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register(Object mod) {
    MOD = mod;
    if (registered) {
      return;
    }
    registered = true;
    Block.blockRegistry.register(
        4000, new ResourceLocation("minecraft", "structure_block"), BLOCK);
    GameRegistry.registerItem(new ItemBlock(BLOCK), "structure_block");
    GameRegistry.registerTileEntityWithAlternatives(
        TileEntityLegacyStructure.class,
        "minecheck:structure_block",
        "minecraft:structure_block");
  }

  public static TileEntityLegacyStructure at(net.minecraft.world.World world, net.minecraft.util.BlockPos pos) {
    TileEntity tile = world.getTileEntity(pos);
    return tile instanceof TileEntityLegacyStructure ? (TileEntityLegacyStructure) tile : null;
  }
}
//?}
//?}
