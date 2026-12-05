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
 * Registers the 1.7.10 Legacy Fabric structure block.
 *
 * <p>This line's registries are keyed by plain strings, so no identifier is needed and the block is
 * available on the dedicated server too. The block entity id table is private; it is found by shape
 * so the registration does not depend on a mapping name.
 */
public final class MinecheckStructureCompat {

  public static final LegacyStructureBlock BLOCK = new LegacyStructureBlock();

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    Block.REGISTRY.add(4000, "minecraft:structure_block", BLOCK);
    Item.REGISTRY.add(4000, "minecheck:structure_block", new BlockItem(BLOCK));
    registerBlockEntity();
  }

  @SuppressWarnings("unchecked")
  private static void registerBlockEntity() {
    // Both of this line's tables are filled: id -> class, which the game reads when it builds an
    // entity from NBT, and class -> id, which it reads when it writes one back. A class missing
    // from the second table is not a state anything can probe for — `BlockEntity.toNbt` throws
    // "is missing a mapping!" at the first save — so leaving it out breaks the first checkpoint
    // that captures the block. Neither table is public, so both are found by shape and told apart
    // by the type of their keys.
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
