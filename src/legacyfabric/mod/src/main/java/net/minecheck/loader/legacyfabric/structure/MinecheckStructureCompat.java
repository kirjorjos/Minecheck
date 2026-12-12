//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.legacyfabric.structure;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.World;
//? if 1.7.10 {
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
//?}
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
  /** The highest block id whose {@code +256} item id still fits this line's block array. */
    // No item is registered: this line's `BlockItem(int)` reads `Block.BLOCKS[id + 256]`, so the
    // block a player would need to hold is an entry the block id cannot name here, and the item is
    // not what a checkpoint uses — the block is placed straight into the world.
        // A table this JVM will not open is one the loader has changed shape; the check below
        // reports what is missing rather than guessing.
        // as above
//? if 1.4.7 {
public final class MinecheckStructureCompat {

  private static final int MAX_BLOCK_ID = 4096 - 256 - 1;

  public static final int BLOCK_ID = 3000;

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
//?}
//? if 1.7.10 {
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
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public final class MinecheckStructureCompat {

  public static final LegacyStructureBlock BLOCK = new LegacyStructureBlock();

  private static boolean registered;

  private MinecheckStructureCompat() {}

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    Object blockId = identifier("minecraft", "structure_block");
    if (blockId != null) {
      addBlock(blockId);
      numberStates();
      Object itemId = identifier("minecheck", "structure_block");
      ((net.minecraft.util.registry.SimpleRegistry) Item.REGISTRY)
          .add(4000, itemId, new BlockItem(BLOCK).setTranslationKey("structure_block"));
    }
    registerBlockEntity();
  }

  private static Object identifier(String namespace, String path) {
    try {
      Class<?> type = Class.forName("net.minecraft.util.Identifier");
      return type.getConstructor(String.class, String.class).newInstance(namespace, path);
    } catch (ReflectiveOperationException e) {
      return null;
    }
  }

  private static void addBlock(Object blockId) {
    for (Method method : Block.class.getDeclaredMethods()) {
      Class<?>[] parameters = method.getParameterTypes();
      if (!Modifier.isStatic(method.getModifiers())
          || parameters.length != 3
          || parameters[0] != int.class
          || parameters[1] != blockId.getClass()
          || parameters[2] != Block.class) {
        continue;
      }
      try {
        method.setAccessible(true);
        method.invoke(null, 4000, blockId, BLOCK);
        return;
      } catch (ReflectiveOperationException e) {
      }
    }
    ((net.minecraft.util.registry.BiDefaultedRegistry) Block.REGISTRY).add(4000, blockId, BLOCK);
  }

  @SuppressWarnings("rawtypes")
  private static void numberStates() {
    net.minecraft.block.BlockState state = BLOCK.getDefaultState();
    net.minecraft.util.collection.IdList states = Block.BLOCK_STATES;
    if (states.getId(state) >= 0) {
      return;
    }
    int id = 0;
    while (states.fromId(id) != null) {
      id++;
    }
    states.set(state, id);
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

  public static LegacyStructureBlockEntity at(World world, BlockPos pos) {
    BlockEntity tile = world.getBlockEntity(pos);
    return tile instanceof LegacyStructureBlockEntity ? (LegacyStructureBlockEntity) tile : null;
  }
}
//?}
//?}
