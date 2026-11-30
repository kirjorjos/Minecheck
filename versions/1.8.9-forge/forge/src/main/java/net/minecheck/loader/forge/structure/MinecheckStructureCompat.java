package net.minecheck.loader.forge.structure;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

/**
 * Registers the pre-1.9 structure block with this loader.
 *
 * <p>The block itself is inserted into the vanilla block registry under
 * {@code minecraft:structure_block}; that name is what {@code /setblock}, the Lua helper and
 * {@code minecheck.getBlock} all speak, and it is why the compat block behaves like the one 1.9
 * added. The tile entity is registered under both its own name and the vanilla one so a
 * {@code /setblock} tag carrying {@code id:"minecraft:structure_block"} creates it.
 */
public final class MinecheckStructureCompat {

  /** Identity used only to route this mod's GUI handler; never serialized. */
    /**
   * The {@code @Mod} instance FML knows. `NetworkRegistry.registerGuiHandler` resolves the mod's
   * container from it and `EntityPlayer.openGui` routes through the same key, so a stand-in object
   * is answered with "Invalid attempt to create a GUI during mod construction".
   */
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

  /** The tile entity at {@code pos}, or null when there is none. */
  public static TileEntityLegacyStructure at(net.minecraft.world.World world, net.minecraft.util.BlockPos pos) {
    TileEntity tile = world.getTileEntity(pos);
    return tile instanceof TileEntityLegacyStructure ? (TileEntityLegacyStructure) tile : null;
  }
}
