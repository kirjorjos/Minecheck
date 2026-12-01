package net.minecheck.loader.legacyfabric.structure;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * Registers 1.4.7's block, item and block entity in the fixed arrays this line uses.
 *
 * <p>The block goes at 3000 and its item one block-id range above it. Both ids have to stay under
 * 4096: this line derives an item's id from its block as {@code 256 + blockId}, and everything that
 * walks a block id as an item id — FML's own world-id snapshot among them — indexes the 4096-entry
 * block array with it. A block at 4000 answered item 4256 and crashed the game during preInit,
 * which then left the client alive on its crash screen until the run timed out.
 *
 * <p>The block entity id tables are private but are found by shape, and both are filled: the game
 * reads id -> class when it builds an entity from NBT and class -> id when it writes one back.
 */
public final class MinecheckStructureCompat {

  /** The highest block id whose {@code +256} item id still fits this line's block array. */
  private static final int MAX_BLOCK_ID = 4096 - 256 - 1;

  public static final int BLOCK_ID = 3000;
  public static final int ITEM_ID = BLOCK_ID + 256;

  public static final LegacyStructureBlock BLOCK = new LegacyStructureBlock(BLOCK_ID);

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
    Block.BLOCKS[BLOCK_ID] = BLOCK;
    Item.ITEMS[ITEM_ID] = new BlockItem(BLOCK_ID);
    registerBlockEntity();
  }

  @SuppressWarnings("unchecked")
  private static void registerBlockEntity() {
    java.util.List<Map<Object, Object>> tables = new java.util.ArrayList<>();
    for (Field field : BlockEntity.class.getDeclaredFields()) {
      if (!Modifier.isStatic(field.getModifiers()) || !Map.class.isAssignableFrom(field.getType())) {
        continue;
      }
      try {
        field.setAccessible(true);
        Object table = field.get(null);
        if (table instanceof Map) {
          tables.add((Map<Object, Object>) table);
        }
      } catch (ReflectiveOperationException e) {
        // A table this JVM will not open is one the loader has changed shape; the check below
        // reports what is missing rather than guessing.
      }
    }
    for (Method method : BlockEntity.class.getDeclaredMethods()) {
      if (!Modifier.isStatic(method.getModifiers())
          || method.getParameterTypes().length != 0
          || !Map.class.isAssignableFrom(method.getReturnType())) {
        continue;
      }
      try {
        method.setAccessible(true);
        Object table = method.invoke(null);
        if (table instanceof Map && !tables.contains(table)) {
          tables.add((Map<Object, Object>) table);
        }
      } catch (ReflectiveOperationException e) {
        // as above
      }
    }
    Map<Object, Object> byId = null;
    Map<Object, Object> byClass = null;
    for (Map<Object, Object> table : tables) {
      if (table.isEmpty()) {
        continue;
      }
      Object sample = table.keySet().iterator().next();
      if (sample instanceof Class) {
        byClass = table;
      } else if (sample instanceof String) {
        byId = table;
      }
    }
    if (byId == null || byClass == null) {
      throw new IllegalStateException("could not find both block entity id tables");
    }
    byId.put("minecraft:structure_block", LegacyStructureBlockEntity.class);
    byId.put("minecheck:structure_block", LegacyStructureBlockEntity.class);
    byClass.put(LegacyStructureBlockEntity.class, "minecraft:structure_block");
  }

  public static LegacyStructureBlockEntity at(World world, int x, int y, int z) {
    BlockEntity tile = world.getBlockEntity(x, y, z);
    return tile instanceof LegacyStructureBlockEntity ? (LegacyStructureBlockEntity) tile : null;
  }
}
