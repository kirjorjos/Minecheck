package net.minecheck.loader.legacyfabric.structure;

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
 * The modern structure schema on a 1.4.7 world: a byte and a metadata nibble rather than a state.
 *
 * <p>The palette names the block the modern way and carries this line's own number beside it, so a
 * payload written here still reads back even when the name table cannot spell a block.
 */
public final class LegacyStructureNbt {

  private LegacyStructureNbt() {}

  public static NbtCompound capture(
      World world,
      int originX,
      int originY,
      int originZ,
      int sizeX,
      int sizeY,
      int sizeZ,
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
          int id = world.getBlock(px, py, pz);
          int metadata = world.getBlockData(px, py, pz);
          String key = id + "|metadata=" + metadata;
          Integer index = indexes.get(key);
          if (index == null) {
            index = indexes.size();
            indexes.put(key, index);
            palette.addItem(paletteEntry(id, metadata));
          }
          NbtCompound entry = new NbtCompound();
          entry.putIntArray("pos", new int[] {x, y, z});
          entry.putInt("state", index);
          BlockEntity tile = world.getBlockEntity(px, py, pz);
          if (tile != null) {
            NbtCompound nbt = new NbtCompound();
            tile.toNbt(nbt);
            entry.put("nbt", nbt);
          }
          blocks.addItem(entry);
        }
      }
    }
    NbtCompound tag = new NbtCompound();
    tag.put("palette", palette);
    tag.put("blocks", blocks);
    tag.putIntArray("size", new int[] {sizeX, sizeY, sizeZ});
    tag.put(
        "entities",
        captureEntities(world, originX, originY, originZ, sizeX, sizeY, sizeZ, ignoreEntities));
    return tag;
  }

  public static boolean place(World world, int originX, int originY, int originZ, NbtCompound tag) {
    NbtList palette = tag.getList("palette");
    NbtList blocks = tag.getList("blocks");
    if (blocks.size() == 0) {
      return false;
    }
    for (int i = 0; i < blocks.size(); i++) {
      NbtCompound entry = (NbtCompound) blocks.getItem(i);
      int[] rel = entry.getIntArray("pos");
      if (rel.length != 3) {
        return false;
      }
      int stateIndex = entry.getInt("state");
      if (stateIndex < 0 || stateIndex >= palette.size()) {
        return false;
      }
      NbtCompound paletteEntry = (NbtCompound) palette.getItem(stateIndex);
      int id = resolve(paletteEntry);
      if (id < 0) {
        return false;
      }
      int metadata = paletteEntry.getCompound("Properties").getInt("metadata");
      int px = originX + rel[0];
      int py = originY + rel[1];
      int pz = originZ + rel[2];
      world.method_3673(px, py, pz, id, metadata);
      if (entry.contains("nbt")) {
        NbtCompound nbt = entry.getCompound("nbt");
        nbt.putInt("x", px);
        nbt.putInt("y", py);
        nbt.putInt("z", pz);
        BlockEntity tile = BlockEntity.createFromNbt(nbt);
        if (tile != null) {
          world.method_3603(px, py, pz, tile);
        }
      }
    }
    if (tag.contains("entities")) {
      int[] size = tag.getIntArray("size");
      removeEntities(world, originX, originY, originZ, size);
      if (!placeEntities(world, tag.getList("entities"))) {
        return false;
      }
    }
    return true;
  }

  private static NbtCompound paletteEntry(int id, int metadata) {
    Block block = id >= 0 && id < Block.BLOCKS.length ? Block.BLOCKS[id] : null;
    NbtCompound entry = new NbtCompound();
    String name;
    try {
      name =
          block == null
              ? "minecraft:air"
              : net.minecheck.loader.legacyfabric.LegacyFabricNames.blockId(block);
    } catch (RuntimeException e) {
      name = "minecraft:unknown_" + id;
    }
    entry.putString("Name", name);
    NbtCompound properties = new NbtCompound();
    properties.putInt("metadata", metadata);
    properties.putInt("legacyId", id);
    entry.put("Properties", properties);
    return entry;
  }

  private static int resolve(NbtCompound paletteEntry) {
    Block named =
        net.minecheck.loader.legacyfabric.LegacyFabricNames.block(paletteEntry.getString("Name"));
    if (named != null) {
      return named.id;
    }
    return paletteEntry.getCompound("Properties").getInt("legacyId");
  }

  private static NbtList captureEntities(
      World world,
      int originX,
      int originY,
      int originZ,
      int sizeX,
      int sizeY,
      int sizeZ,
      boolean ignoreEntities) {
    NbtList out = new NbtList();
    if (ignoreEntities) {
      return out;
    }
    Box box = Box.of(originX, originY, originZ, originX + sizeX, originY + sizeY, originZ + sizeZ);
    List<Entity> entities = (List<Entity>) (List<?>) world.getEntitiesIn(null, box);
    for (Entity entity : entities) {
      if (entity instanceof PlayerEntity) {
        continue;
      }
      NbtCompound nbt = new NbtCompound();
      if (!entity.saveToNbt(nbt)) {
        continue;
      }
      NbtCompound entry = new NbtCompound();
      NbtList pos = new NbtList();
      pos.addItem(new NbtDouble("", entity.x));
      pos.addItem(new NbtDouble("", entity.y));
      pos.addItem(new NbtDouble("", entity.z));
      entry.put("pos", pos);
      entry.put("nbt", nbt);
      out.addItem(entry);
    }
    return out;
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
      NbtCompound entry = (NbtCompound) entities.getItem(i);
      Entity entity = EntityType.createInstanceFromNbt(entry.getCompound("nbt"), world);
      if (entity == null) {
        return false;
      }
      NbtList pos = entry.getList("pos");
      if (pos.size() == 3) {
        entity.updatePosition(
            ((NbtDouble) pos.getItem(0)).value,
            ((NbtDouble) pos.getItem(1)).value,
            ((NbtDouble) pos.getItem(2)).value);
      }
      world.spawnEntity(entity);
    }
    return true;
  }
}
