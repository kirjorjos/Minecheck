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

  public static LegacyStructureBlockEntity at(World world, int x, int y, int z) {
    BlockEntity tile = world.getBlockEntity(x, y, z);
    return tile instanceof LegacyStructureBlockEntity ? (LegacyStructureBlockEntity) tile : null;
  }
}
