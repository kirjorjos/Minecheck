package net.minecheck.loader.forge.structure;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Registers the 1.7.10 structure block.
 *
 * <p>The block goes into the vanilla registry under {@code minecraft:structure_block} — the name
 * {@code /setblock}, the Lua helper and {@code minecheck.getBlock} all use — and the tile entity is
 * registered under both that id and this mod's own so a tag written by the Lua helper loads.
 */
public final class MinecheckStructureCompat {

  public static final Object MOD = new Object();

  public static final BlockLegacyStructure BLOCK = new BlockLegacyStructure();

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register() {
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

  /** The tile entity at {@code (x, y, z)}, or null when there is none. */
  public static TileEntityLegacyStructure at(World world, int x, int y, int z) {
    TileEntity tile = world.getTileEntity(x, y, z);
    return tile instanceof TileEntityLegacyStructure ? (TileEntityLegacyStructure) tile : null;
  }
}
