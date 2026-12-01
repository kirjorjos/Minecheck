package net.minecheck.loader.legacyfabric.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Reads and writes the modern structure NBT schema on a 1.8 world (Legacy Fabric names).
 *
 * <p>The payload is the same {@code palette}/{@code blocks}/{@code entities}/{@code size} a 1.10+
 * structure block writes, so the checkpoint layer never sees a legacy shape on this node either.
 */
public final class LegacyStructureNbt {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private LegacyStructureNbt() {}

  public static NbtCompound capture(
      World world, BlockPos origin, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();
    NbtList palette = new NbtList();
    NbtList blocks = new NbtList();
    for (int y = 0; y < sizeY; y++) {
      for (int z = 0; z < sizeZ; z++) {
        for (int x = 0; x < sizeX; x++) {
          BlockPos pos = origin.add(x, y, z);
          BlockState state = world.getBlockState(pos);
          String key = key(state);
          Integer index = indexes.get(key);
          if (index == null) {
            index = indexes.size();
            indexes.put(key, index);
            palette.add(paletteEntry(state));
          }
          NbtCompound entry = new NbtCompound();
          entry.put("pos", new NbtIntArray(new int[] {x, y, z}));
          entry.putInt("state", index);
          BlockEntity blockEntity = world.getBlockEntity(pos);
          if (blockEntity != null) {
            NbtCompound nbt = new NbtCompound();
            blockEntity.toNbt(nbt);
            entry.put("nbt", nbt);
          }
          blocks.add(entry);
        }
      }
    }
    NbtCompound tag = new NbtCompound();
    tag.put("palette", palette);
    tag.put("blocks", blocks);
    tag.put("size", new NbtIntArray(new int[] {sizeX, sizeY, sizeZ}));
    tag.put("entities", captureEntities(world, origin, sizeX, sizeY, sizeZ, ignoreEntities));
    return tag;
  }

  public static boolean place(World world, BlockPos origin, NbtCompound tag) {
    NbtList palette = tag.getList("palette", 10);
    NbtList blocks = tag.getList("blocks", 10);
    if (blocks.size() == 0) {
      return false;
    }
    for (int i = 0; i < blocks.size(); i++) {
      NbtCompound entry = blocks.getCompound(i);
      int[] rel = entry.getIntArray("pos");
      if (rel.length != 3) {
        return false;
      }
      int stateIndex = entry.getInt("state");
      if (stateIndex < 0 || stateIndex >= palette.size()) {
        return false;
      }
      BlockState state = state(palette.getCompound(stateIndex));
      if (state == null) {
        return false;
      }
      BlockPos pos = origin.add(rel[0], rel[1], rel[2]);
      world.setBlockState(pos, state, 2);
      if (entry.contains("nbt")) {
        NbtCompound nbt = entry.getCompound("nbt");
        nbt.putInt("x", pos.getX());
        nbt.putInt("y", pos.getY());
        nbt.putInt("z", pos.getZ());
        BlockEntity blockEntity = BlockEntity.createFromNbt(nbt);
        if (blockEntity != null) {
          blockEntity.setPos(pos);
          world.setBlockEntity(pos, blockEntity);
        }
      } else {
        world.removeBlockEntity(pos);
      }
    }
    // A restore that is read back as a different region says nothing about why, so the cells that
    // did not take the state they were given are named.
    int reported = 0;
    for (int i = 0; i < blocks.size() && reported < 5; i++) {
      NbtCompound entry = blocks.getCompound(i);
      int[] rel = entry.getIntArray("pos");
      BlockPos pos = origin.add(rel[0], rel[1], rel[2]);
      String wanted = key(state(palette.getCompound(entry.getInt("state"))));
      String found = key(world.getBlockState(pos));
      if (!wanted.equals(found)) {
        reported++;
        LOG.warning(
            "Minecheck: the restore of " + pos + " left " + found + " instead of " + wanted);
      }
    }
    if (tag.contains("entities")) {
      removeEntities(world, origin, tag.getIntArray("size"));
      if (!placeEntities(world, tag.getList("entities", 10))) {
        return false;
      }
    }
    return true;
  }

  private static NbtCompound paletteEntry(BlockState state) {
    NbtCompound entry = new NbtCompound();
    Object id = Block.REGISTRY.getIdentifier(state.getBlock());
    entry.putString("Name", id == null ? "minecraft:air" : id.toString());
    NbtCompound properties = new NbtCompound();
    for (Property property : sorted(state)) {
      properties.putString(
          property.getName(), property.name((Comparable) state.get(property)));
    }
    if (!properties.getKeys().isEmpty()) {
      entry.put("Properties", properties);
    }
    return entry;
  }

  private static BlockState state(NbtCompound entry) {
    Block block = Block.get(entry.getString("Name"));
    if (block == null) {
      return null;
    }
    BlockState state = block.getDefaultState();
    NbtCompound properties = entry.getCompound("Properties");
    for (Object raw : state.getProperties()) {
      Property property = (Property) raw;
      String wanted = properties.getString(property.getName());
      if (wanted.isEmpty()) {
        continue;
      }
      boolean matched = false;
      for (Object value : property.getValues()) {
        if (property.name((Comparable) value).equals(wanted)) {
          state = state.with(property, (Comparable) value);
          matched = true;
          break;
        }
      }
      if (!matched) {
        return null;
      }
    }
    return state;
  }

  /** The state's properties ordered by name, so two captures are byte-for-byte identical. */
  private static List<Property> sorted(BlockState state) {
    List<Property> out = new ArrayList<Property>();
    for (Object raw : state.getProperties()) {
      out.add((Property) raw);
    }
    Collections.sort(
        out,
        new Comparator<Property>() {
          @Override
          public int compare(Property a, Property b) {
            return a.getName().compareTo(b.getName());
          }
        });
    return out;
  }

  private static String key(BlockState state) {
    Object id = Block.REGISTRY.getIdentifier(state.getBlock());
    StringBuilder key = new StringBuilder(id == null ? "minecraft:air" : id.toString());
    for (Property property : sorted(state)) {
      key.append('|')
          .append(property.getName())
          .append('=')
          .append(property.name((Comparable) state.get(property)));
    }
    return key.toString();
  }

  private static NbtList captureEntities(
      World world, BlockPos origin, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    NbtList out = new NbtList();
    if (ignoreEntities) {
      return out;
    }
    List<Entity> entities =
        (List<Entity>) (List<?>) world.getEntitiesIn(null, new Box(origin, origin.add(sizeX, sizeY, sizeZ)));
    List<NbtCompound> tags = new ArrayList<NbtCompound>();
    for (Entity entity : entities) {
      if (entity instanceof PlayerEntity || entity.removed) {
        continue;
      }
      NbtCompound nbt = new NbtCompound();
      if (!entity.saveSelfToNbt(nbt)) {
        continue;
      }
      stripVolatile(nbt);
      NbtCompound entry = new NbtCompound();
      NbtList pos = new NbtList();
      pos.add(new NbtDouble(entity.x));
      pos.add(new NbtDouble(entity.y));
      pos.add(new NbtDouble(entity.z));
      entry.put("pos", pos);
      entry.put("blockPos", new NbtIntArray(new int[] {
        (int) Math.floor(entity.x) - origin.getX(),
        (int) Math.floor(entity.y) - origin.getY(),
        (int) Math.floor(entity.z) - origin.getZ()
      }));
      entry.put("nbt", nbt);
      tags.add(entry);
    }
    Collections.sort(
        tags,
        new Comparator<NbtCompound>() {
          @Override
          public int compare(NbtCompound a, NbtCompound b) {
            NbtCompound na = a.getCompound("nbt");
            NbtCompound nb = b.getCompound("nbt");
            int c = Long.compare(na.getLong("UUIDMost"), nb.getLong("UUIDMost"));
            return c != 0 ? c : Long.compare(na.getLong("UUIDLeast"), nb.getLong("UUIDLeast"));
          }
        });
    for (NbtCompound entry : tags) {
      out.add(entry);
    }
    return out;
  }

  /**
   * Drops the fields an entity rewrites as it ticks.
   *
   * <p>A region is the durable state of an area: the same pig captured twice in a row differs only
   * in these, so keeping them makes a checkpoint match or fail on timing rather than on state.
   */
  private static void stripVolatile(NbtCompound nbt) {
    nbt.remove("Motion");
    nbt.remove("FallDistance");
    nbt.remove("OnGround");
    nbt.remove("Fire");
    nbt.remove("Air");
    nbt.remove("PortalCooldown");
    nbt.remove("HurtTime");
    nbt.remove("HurtByTimestamp");
    nbt.remove("AttackTime");
    nbt.remove("DeathTime");
  }

  private static void removeEntities(World world, BlockPos origin, int[] size) {
    if (size.length != 3) {
      return;
    }
    for (Object raw : world.getEntitiesIn(null, new Box(origin, origin.add(size[0], size[1], size[2])))) {
      Entity entity = (Entity) raw;
      if (!(entity instanceof PlayerEntity)) {
        entity.remove();
        // `remove()` only marks the entity: the world drops it on its next tick, so a capture
        // taken right after the restore would still list it beside the one that replaced it and
        // the region would never match what was captured.
        world.removeEntity(entity);
      }
    }
  }

  private static boolean placeEntities(World world, NbtList entities) {
    for (int i = 0; i < entities.size(); i++) {
      NbtCompound entry = entities.getCompound(i);
      Entity entity = EntityType.createInstanceFromNbt(entry.getCompound("nbt"), world);
      if (entity == null) {
        return false;
      }
      double x = entity.x;
      double y = entity.y;
      double z = entity.z;
      NbtList stored = entry.getList("pos", 6);
      if (stored.size() == 3) {
        x = stored.getDouble(0);
        y = stored.getDouble(1);
        z = stored.getDouble(2);
      }
      entity.refreshPositionAfterTeleport(x, y, z);
      world.spawnEntity(entity);
    }
    return true;
  }

  /** Kept for symmetry with the other legacy nodes; maps a legacy name to itself here. */
  static Map<String, String> empty() {
    return new TreeMap<String, String>();
  }
}
