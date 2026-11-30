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
      ((net.minecraft.util.registry.BiDefaultedRegistry) Block.REGISTRY)
          .add(4000, blockId, BLOCK);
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

  @SuppressWarnings("unchecked")
  private static void registerBlockEntity() {
    Map<Object, Object> table = null;
    for (Field field : BlockEntity.class.getDeclaredFields()) {
      if (Map.class.isAssignableFrom(field.getType()) && Modifier.isStatic(field.getModifiers())) {
        try {
          field.setAccessible(true);
          table = (Map<Object, Object>) field.get(null);
        } catch (ReflectiveOperationException e) {
          table = null;
        }
        if (table != null) {
          break;
        }
      }
    }
    if (table == null) {
      for (Method method : BlockEntity.class.getDeclaredMethods()) {
        if (Modifier.isStatic(method.getModifiers())
            && method.getParameterTypes().length == 0
            && Map.class.isAssignableFrom(method.getReturnType())) {
          try {
            method.setAccessible(true);
            table = (Map<Object, Object>) method.invoke(null);
          } catch (ReflectiveOperationException e) {
            table = null;
          }
          if (table != null) {
            break;
          }
        }
      }
    }
    if (table == null) {
      throw new IllegalStateException("could not find the block entity id table");
    }
    table.put("minecraft:structure_block", LegacyStructureBlockEntity.class);
    table.put("minecheck:structure_block", LegacyStructureBlockEntity.class);
  }

  /** The block entity at {@code pos}, or null when there is none. */
  public static LegacyStructureBlockEntity at(World world, BlockPos pos) {
    BlockEntity tile = world.getBlockEntity(pos);
    return tile instanceof LegacyStructureBlockEntity ? (LegacyStructureBlockEntity) tile : null;
  }
}
