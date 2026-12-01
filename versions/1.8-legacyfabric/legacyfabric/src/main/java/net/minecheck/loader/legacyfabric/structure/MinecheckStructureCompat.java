package net.minecheck.loader.legacyfabric.structure;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Registers the pre-1.9 structure block on Legacy Fabric.
 *
 * <p>This loader ships no registry API, so the block and item go straight into the vanilla
 * registries the game itself reads. The block entity's id table is private, so it is found by shape
 * (a static map or a static no-arg accessor returning one) rather than by a mapping-dependent name;
 * that keeps the registration working whether this class runs on named or intermediary members.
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
    // Identifier is built reflectively: on this line it is not on the dedicated server's classpath,
    // and a server must still boot. The block is optional there (checkpoints do not need it); the
    // tile entity registration below is common and always runs.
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

  /**
   * Adds the block through the game's own registration rather than the bare registry, so anything
   * else that registration does is done too. The method is private, so it is found by shape; the
   * states are numbered separately by {@link #numberStates()}, because that registration only
   * writes the registry entry.
   */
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
        // Fall through to the plain registry: the loader's registration is not part of its API,
        // and a block the client cannot see still beats no block at all.
      }
    }
    ((net.minecraft.util.registry.BiDefaultedRegistry) Block.REGISTRY).add(4000, blockId, BLOCK);
  }

  /**
   * Numbers the block's states. The registration above only puts the block in the registry: the
   * state ids are numbered by the table the game itself fills, and a state with no id is written to
   * a client as {@code -1} — the block exists on the server and the client shows air at the spot a
   * script just placed it in. Both sides register in the same order, so both sides number the state
   * the same way.
   */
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

  /** The block entity at {@code pos}, or null when there is none. */
  public static LegacyStructureBlockEntity at(World world, BlockPos pos) {
    BlockEntity tile = world.getBlockEntity(pos);
    return tile instanceof LegacyStructureBlockEntity ? (LegacyStructureBlockEntity) tile : null;
  }
}
