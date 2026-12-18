//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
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
//? if 1.7.10 {
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.TreeMap;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
//?}
/**
 * The modern structure schema on a 1.4.7 world: a byte and a metadata nibble rather than a state.
 *
 * <p>The palette names the block the modern way and carries this line's own number beside it, so a
 * payload written here still reads back even when the name table cannot spell a block.
 */
//? if 1.4.7 {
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
//?}
//? if 1.7.10 {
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
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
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

  static Map<String, String> empty() {
    return new TreeMap<String, String>();
  }
}
//?}
//?}
