package net.minecheck.loader.legacyfabric.structure;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * Registers 1.4.7's block, item and block entity in the fixed arrays this line uses.
 *
 * <p>The block goes at 4000 and its item one block-id range above it. The block entity table is
 * private but has an accessor, and both ids the plugin uses are registered in it.
 */
public final class MinecheckStructureCompat {

  public static final int BLOCK_ID = 4000;
  public static final int ITEM_ID = BLOCK_ID + 256;

  public static final LegacyStructureBlock BLOCK = new LegacyStructureBlock(BLOCK_ID);

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    Block.BLOCKS[BLOCK_ID] = BLOCK;
    Item.ITEMS[ITEM_ID] = new BlockItem(BLOCK_ID);
    // The block entity id table is not part of the public API on this line, so it is found by its
    // shape: a static, no-argument accessor that answers a map.
    java.util.Map<Object, Object> table = table();
    table.put("minecraft:structure_block", LegacyStructureBlockEntity.class);
    table.put("minecheck:structure_block", LegacyStructureBlockEntity.class);
  }

  @SuppressWarnings("unchecked")
  private static java.util.Map<Object, Object> table() {
    for (java.lang.reflect.Method method : BlockEntity.class.getDeclaredMethods()) {
      if (java.lang.reflect.Modifier.isStatic(method.getModifiers())
          && method.getParameterTypes().length == 0
          && java.util.Map.class.isAssignableFrom(method.getReturnType())) {
        try {
          method.setAccessible(true);
          return (java.util.Map<Object, Object>) method.invoke(null);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException("could not read the block entity id table", e);
        }
      }
    }
    throw new IllegalStateException("could not find the block entity id table");
  }

  public static LegacyStructureBlockEntity at(World world, int x, int y, int z) {
    BlockEntity tile = world.getBlockEntity(x, y, z);
    return tile instanceof LegacyStructureBlockEntity ? (LegacyStructureBlockEntity) tile : null;
  }
}
