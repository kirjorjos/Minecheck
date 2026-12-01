package net.minecheck.loader.legacyfabric.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * The modern structure schema on a 1.7.10 Legacy Fabric world.
 *
 * <p>Blocks are an object plus a metadata byte here, so the palette carries the registry id and a
 * {@code metadata} property; the rest of the payload is the same shape every other node writes.
 */
public final class LegacyStructureNbt {

  private LegacyStructureNbt() {}

  public static NbtCompound capture(
      World world, int originX, int originY, int originZ, int sizeX, int sizeY, int sizeZ,
      boolean ignoreEntities) {
    Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();
    NbtList palette = new NbtList();
    NbtList blocks = new NbtList();
    for (int y = 0; y < sizeY; y++) {
      for (int z = 0; z < sizeZ; z++) {
        for (int x = 0; x < sizeX; x++) {
          int px = originX + x;
          int py = originY + y;
          int pz = originZ + z;
          Block block = world.getBlock(px, py, pz);
          int metadata = world.getBlockData(px, py, pz);
          String key = key(block, metadata);
          Integer index = indexes.get(key);
          if (index == null) {
            index = indexes.size();
            indexes.put(key, index);
            palette.add(paletteEntry(block, metadata));
          }
          NbtCompound entry = new NbtCompound();
          entry.put("pos", new NbtIntArray(new int[] {x, y, z}));
          entry.putInt("state", index);
          BlockEntity blockEntity = world.getBlockEntity(px, py, pz);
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
    tag.put(
        "entities",
        captureEntities(world, originX, originY, originZ, sizeX, sizeY, sizeZ, ignoreEntities));
    return tag;
  }

  public static boolean place(
      World world, int originX, int originY, int originZ, NbtCompound tag) {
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
      NbtCompound paletteEntry = palette.getCompound(stateIndex);
      Block block = Block.get(paletteEntry.getString("Name"));
      if (block == null) {
        return false;
      }
      int metadata = paletteEntry.getCompound("Properties").getInt("metadata");
      int px = originX + rel[0];
      int py = originY + rel[1];
      int pz = originZ + rel[2];
      world.setBlock(px, py, pz, block, metadata, 2);
      if (entry.contains("nbt")) {
        NbtCompound nbt = entry.getCompound("nbt");
        nbt.putInt("x", px);
        nbt.putInt("y", py);
        nbt.putInt("z", pz);
        BlockEntity blockEntity = BlockEntity.createFromNbt(nbt);
        if (blockEntity != null) {
          world.method_3603(px, py, pz, blockEntity);
        }
      }
    }
    if (tag.contains("entities")) {
      int[] size = tag.getIntArray("size");
      removeEntities(world, originX, originY, originZ, size);
      if (!placeEntities(world, tag.getList("entities", 10))) {
        return false;
      }
    }
    return true;
  }

  private static NbtCompound paletteEntry(Block block, int metadata) {
    NbtCompound entry = new NbtCompound();
    String id = Block.REGISTRY.getId(block);
    entry.putString("Name", id == null ? "minecraft:air" : id);
    NbtCompound properties = new NbtCompound();
    properties.putInt("metadata", metadata);
    entry.put("Properties", properties);
    return entry;
  }

  private static String key(Block block, int metadata) {
    String id = Block.REGISTRY.getId(block);
    return (id == null ? "minecraft:air" : id) + "|metadata=" + metadata;
  }

  private static NbtList captureEntities(
      World world, int originX, int originY, int originZ, int sizeX, int sizeY, int sizeZ,
      boolean ignoreEntities) {
    NbtList out = new NbtList();
    if (ignoreEntities) {
      return out;
    }
    Box box =
        Box.of(originX, originY, originZ, originX + sizeX, originY + sizeY, originZ + sizeZ);
    List<Entity> entities = (List<Entity>) (List<?>) world.getEntitiesIn(null, box);
    List<NbtCompound> tags = new ArrayList<NbtCompound>();
    for (Entity entity : entities) {
      if (entity instanceof PlayerEntity) {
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
      entry.put(
          "blockPos",
          new NbtIntArray(
              new int[] {
                (int) Math.floor(entity.x) - originX,
                (int) Math.floor(entity.y) - originY,
                (int) Math.floor(entity.z) - originZ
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

  private static void removeEntities(
      World world, int originX, int originY, int originZ, int[] size) {
    if (size.length != 3) {
      return;
    }
    Box box =
        Box.of(originX, originY, originZ, originX + size[0], originY + size[1], originZ + size[2]);
    for (Object raw : world.getEntitiesIn(null, box)) {
      Entity entity = (Entity) raw;
      if (!(entity instanceof PlayerEntity)) {
        entity.remove();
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
      entity.updatePosition(x, y, z);
      world.spawnEntity(entity);
    }
    return true;
  }
}
