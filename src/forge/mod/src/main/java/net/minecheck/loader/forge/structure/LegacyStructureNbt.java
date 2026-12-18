//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.forge.structure;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
//? if 1.4.7 {
import net.minecraft.nbt.NBTTagDouble;
//?}
//? if 1.7.10 {
import java.util.Collections;
import java.util.Comparator;
import net.minecraft.nbt.NBTTagDouble;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import java.util.TreeMap;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
//?}
/**
 * The modern structure schema on a 1.4.7 world.
 *
 * <p>This line knows blocks only by number, so a palette entry names the block the way the newer
 * lines do and keeps the number beside it; a block the name table cannot spell still round-trips
 * through the number. Metadata rides in {@code Properties}, as it does on 1.7.10.
 */
      // This line has no block for air — entry 0 of its block table is empty — so an empty cell
      // would read as an unknown block and abort the restore before a single block was placed.
  /** True for the empty cell a capture records; this line has no block object for air. */
      // `writeToNBT` leaves the type out; vanilla adds it when it writes a chunk, and without it
      // the entity cannot be created again from the captured tag.
//? if 1.4.7 {
public final class LegacyStructureNbt {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

  private LegacyStructureNbt() {}

  public static NBTTagCompound capture(
      World world,
      int originX,
      int originY,
      int originZ,
      int sizeX,
      int sizeY,
      int sizeZ,
      boolean ignoreEntities) {
    Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();
    NBTTagList palette = new NBTTagList();
    NBTTagList blocks = new NBTTagList();
    for (int y = 0; y < sizeY; y++) {
      for (int z = 0; z < sizeZ; z++) {
        for (int x = 0; x < sizeX; x++) {
          int px = originX + x;
          int py = originY + y;
          int pz = originZ + z;
          int id = world.getBlockId(px, py, pz);
          int metadata = world.getBlockMetadata(px, py, pz);
          String key = id + "|metadata=" + metadata;
          Integer index = indexes.get(key);
          if (index == null) {
            index = indexes.size();
            indexes.put(key, index);
            palette.appendTag(paletteEntry(id, metadata));
          }
          NBTTagCompound entry = new NBTTagCompound();
          entry.setIntArray("pos", new int[] {x, y, z});
          entry.setInteger("state", index);
          TileEntity tile = world.getBlockTileEntity(px, py, pz);
          if (tile != null) {
            NBTTagCompound nbt = new NBTTagCompound();
            tile.writeToNBT(nbt);
            entry.setCompoundTag("nbt", nbt);
          }
          blocks.appendTag(entry);
        }
      }
    }
    NBTTagCompound tag = new NBTTagCompound();
    tag.setTag("palette", palette);
    tag.setTag("blocks", blocks);
    tag.setIntArray("size", new int[] {sizeX, sizeY, sizeZ});
    tag.setTag(
        "entities",
        captureEntities(world, originX, originY, originZ, sizeX, sizeY, sizeZ, ignoreEntities));
    return tag;
  }

  public static boolean place(World world, int originX, int originY, int originZ, NBTTagCompound tag) {
    NBTTagList palette = tag.getTagList("palette");
    NBTTagList blocks = tag.getTagList("blocks");
    if (blocks.tagCount() == 0) {
      LOG.warning("Minecheck: the captured structure has no blocks");
      return false;
    }
    for (int i = 0; i < blocks.tagCount(); i++) {
      NBTTagCompound entry = (NBTTagCompound) blocks.tagAt(i);
      int[] rel = entry.getIntArray("pos");
      if (rel.length != 3) {
        LOG.warning("Minecheck: a captured block has no position (" + rel.length + " values)");
        return false;
      }
      int stateIndex = entry.getInteger("state");
      if (stateIndex < 0 || stateIndex >= palette.tagCount()) {
        LOG.warning("Minecheck: the captured palette has no state " + stateIndex);
        return false;
      }
      NBTTagCompound paletteEntry = (NBTTagCompound) palette.tagAt(stateIndex);
      int px = originX + rel[0];
      int py = originY + rel[1];
      int pz = originZ + rel[2];
      if (isAir(paletteEntry)) {
        world.setBlockAndMetadata(px, py, pz, 0, 0);
        world.removeBlockTileEntity(px, py, pz);
        continue;
      }
      Block block = resolve(paletteEntry);
      if (block == null) {
        LOG.warning(
            "Minecheck: no block for the captured palette entry "
                + paletteEntry.getString("Name")
                + " (id "
                + paletteEntry.getCompoundTag("Properties").getInteger("legacyId")
                + ")");
        return false;
      }
      int metadata = paletteEntry.getCompoundTag("Properties").getInteger("metadata");
      world.setBlockAndMetadata(px, py, pz, block.blockID, metadata);
      if (world.getBlockId(px, py, pz) != block.blockID) {
        LOG.warning(
            "Minecheck: the restored block "
                + block.blockID
                + " did not stay at "
                + px
                + ","
                + py
                + ","
                + pz
                + " — the world holds "
                + world.getBlockId(px, py, pz));
      }
      if (entry.hasKey("nbt")) {
        NBTTagCompound nbt = entry.getCompoundTag("nbt");
        nbt.setInteger("x", px);
        nbt.setInteger("y", py);
        nbt.setInteger("z", pz);
        TileEntity tile = TileEntity.createAndLoadEntity(nbt);
        if (tile != null) {
          world.setBlockTileEntity(px, py, pz, tile);
        }
      }
    }
    if (tag.hasKey("entities")) {
      int[] size = tag.getIntArray("size");
      removeEntities(world, originX, originY, originZ, size);
      if (!placeEntities(world, tag.getTagList("entities"))) {
        return false;
      }
    }
    return true;
  }

  private static boolean isAir(NBTTagCompound paletteEntry) {
    if ("minecraft:air".equals(paletteEntry.getString("Name"))) {
      return true;
    }
    return paletteEntry.getCompoundTag("Properties").getInteger("legacyId") == 0;
  }

  private static NBTTagCompound paletteEntry(int id, int metadata) {
    Block block = Block.blocksList[id];
    NBTTagCompound entry = new NBTTagCompound();
    String name = block == null ? "minecraft:air" : name(block, id);
    entry.setString("Name", name);
    NBTTagCompound properties = new NBTTagCompound();
    properties.setInteger("metadata", metadata);
    properties.setInteger("legacyId", id);
    entry.setCompoundTag("Properties", properties);
    return entry;
  }

  private static String name(Block block, int id) {
    try {
      return net.minecheck.loader.forge.MinecheckNames.blockId(block);
    } catch (RuntimeException e) {
      return "minecraft:unknown_" + id;
    }
  }

  private static Block resolve(NBTTagCompound paletteEntry) {
    Block named = net.minecheck.loader.forge.MinecheckNames.block(paletteEntry.getString("Name"));
    if (named != null) {
      return named;
    }
    int id = paletteEntry.getCompoundTag("Properties").getInteger("legacyId");
    return id >= 0 && id < Block.blocksList.length ? Block.blocksList[id] : null;
  }

  private static NBTTagList captureEntities(
      World world,
      int originX,
      int originY,
      int originZ,
      int sizeX,
      int sizeY,
      int sizeZ,
      boolean ignoreEntities) {
    NBTTagList out = new NBTTagList();
    if (ignoreEntities) {
      return out;
    }
    AxisAlignedBB box =
        AxisAlignedBB.getBoundingBox(
            originX, originY, originZ, originX + sizeX, originY + sizeY, originZ + sizeZ);
    List<Entity> entities =
        (List<Entity>) (List<?>) world.getEntitiesWithinAABBExcludingEntity(null, box);
    for (Entity entity : entities) {
      if (entity instanceof EntityPlayer) {
        continue;
      }
      NBTTagCompound nbt = new NBTTagCompound();
      entity.writeToNBT(nbt);
      nbt.setString("id", EntityList.getEntityString(entity));
      NBTTagCompound entry = new NBTTagCompound();
      NBTTagList pos = new NBTTagList();
      pos.appendTag(new NBTTagDouble("", entity.posX));
      pos.appendTag(new NBTTagDouble("", entity.posY));
      pos.appendTag(new NBTTagDouble("", entity.posZ));
      entry.setTag("pos", pos);
      entry.setCompoundTag("nbt", nbt);
      out.appendTag(entry);
    }
    return out;
  }

  private static void removeEntities(
      World world, int originX, int originY, int originZ, int[] size) {
    if (size.length != 3) {
      return;
    }
    AxisAlignedBB box =
        AxisAlignedBB.getBoundingBox(
            originX, originY, originZ, originX + size[0], originY + size[1], originZ + size[2]);
    List<Entity> entities =
        (List<Entity>) (List<?>) world.getEntitiesWithinAABBExcludingEntity(null, box);
    for (Entity entity : entities) {
      if (!(entity instanceof EntityPlayer)) {
        entity.setDead();
      }
    }
  }

  private static boolean placeEntities(World world, NBTTagList entities) {
    for (int i = 0; i < entities.tagCount(); i++) {
      NBTTagCompound entry = (NBTTagCompound) entities.tagAt(i);
      NBTTagCompound captured = entry.getCompoundTag("nbt");
      Entity entity = EntityList.createEntityFromNBT(captured, world);
      if (entity == null) {
        LOG.warning(
            "Minecheck: the captured entity \""
                + captured.getString("id")
                + "\" could not be created in this world");
        return false;
      }
      NBTTagList pos = entry.getTagList("pos");
      if (pos.tagCount() == 3) {
        entity.setLocationAndAngles(
            ((NBTTagDouble) pos.tagAt(0)).data,
            ((NBTTagDouble) pos.tagAt(1)).data,
            ((NBTTagDouble) pos.tagAt(2)).data,
            entity.rotationYaw,
            entity.rotationPitch);
      }
      world.spawnEntityInWorld(entity);
    }
    return true;
  }
}
//?}
//? if 1.7.10 {
public final class LegacyStructureNbt {

  private LegacyStructureNbt() {}

  public static NBTTagCompound capture(
      World world, int originX, int originY, int originZ, int sizeX, int sizeY, int sizeZ,
      boolean ignoreEntities) {
    Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();
    NBTTagList palette = new NBTTagList();
    NBTTagList blocks = new NBTTagList();
    for (int y = 0; y < sizeY; y++) {
      for (int z = 0; z < sizeZ; z++) {
        for (int x = 0; x < sizeX; x++) {
          int px = originX + x;
          int py = originY + y;
          int pz = originZ + z;
          Block block = world.getBlock(px, py, pz);
          int metadata = world.getBlockMetadata(px, py, pz);
          String key = key(block, metadata);
          Integer index = indexes.get(key);
          if (index == null) {
            index = indexes.size();
            indexes.put(key, index);
            palette.appendTag(paletteEntry(block, metadata));
          }
          NBTTagCompound entry = new NBTTagCompound();
          entry.setTag("pos", new NBTTagIntArray(new int[] {x, y, z}));
          entry.setInteger("state", index);
          TileEntity blockEntity = world.getTileEntity(px, py, pz);
          if (blockEntity != null) {
            NBTTagCompound nbt = new NBTTagCompound();
            blockEntity.writeToNBT(nbt);
            entry.setTag("nbt", nbt);
          }
          blocks.appendTag(entry);
        }
      }
    }
    NBTTagCompound tag = new NBTTagCompound();
    tag.setTag("palette", palette);
    tag.setTag("blocks", blocks);
    tag.setTag("size", new NBTTagIntArray(new int[] {sizeX, sizeY, sizeZ}));
    tag.setTag(
        "entities",
        captureEntities(world, originX, originY, originZ, sizeX, sizeY, sizeZ, ignoreEntities));
    return tag;
  }

  public static boolean place(
      World world, int originX, int originY, int originZ, NBTTagCompound tag) {
    NBTTagList palette = tag.getTagList("palette", 10);
    NBTTagList blocks = tag.getTagList("blocks", 10);
    if (blocks.tagCount() == 0) {
      return false;
    }
    for (int i = 0; i < blocks.tagCount(); i++) {
      NBTTagCompound entry = blocks.getCompoundTagAt(i);
      int[] rel = entry.getIntArray("pos");
      if (rel.length != 3) {
        return false;
      }
      int stateIndex = entry.getInteger("state");
      if (stateIndex < 0 || stateIndex >= palette.tagCount()) {
        return false;
      }
      NBTTagCompound paletteEntry = palette.getCompoundTagAt(stateIndex);
      Block block = Block.getBlockFromName(paletteEntry.getString("Name"));
      if (block == null) {
        return false;
      }
      int metadata =
          paletteEntry.getCompoundTag("Properties").getInteger("metadata");
      int px = originX + rel[0];
      int py = originY + rel[1];
      int pz = originZ + rel[2];
      world.setBlock(px, py, pz, block, metadata, 2);
      if (entry.hasKey("nbt")) {
        NBTTagCompound nbt = (NBTTagCompound) entry.getCompoundTag("nbt").copy();
        nbt.setInteger("x", px);
        nbt.setInteger("y", py);
        nbt.setInteger("z", pz);
        TileEntity blockEntity = TileEntity.createAndLoadEntity(nbt);
        if (blockEntity != null) {
          world.setTileEntity(px, py, pz, blockEntity);
        }
      } else {
        world.removeTileEntity(px, py, pz);
      }
    }
    if (tag.hasKey("entities")) {
      int[] size = tag.getIntArray("size");
      removeEntities(world, originX, originY, originZ, size);
      if (!placeEntities(world, tag.getTagList("entities", 10))) {
        return false;
      }
    }
    return true;
  }

  private static NBTTagCompound paletteEntry(Block block, int metadata) {
    NBTTagCompound entry = new NBTTagCompound();
    Object id = Block.blockRegistry.getNameForObject(block);
    entry.setString("Name", id == null ? "minecraft:air" : id.toString());
    NBTTagCompound properties = new NBTTagCompound();
    properties.setInteger("metadata", metadata);
    entry.setTag("Properties", properties);
    return entry;
  }

  private static String key(Block block, int metadata) {
    Object id = Block.blockRegistry.getNameForObject(block);
    return (id == null ? "minecraft:air" : id.toString()) + "|metadata=" + metadata;
  }

  private static void stripVolatile(NBTTagCompound nbt) {
    nbt.removeTag("Motion");
    nbt.removeTag("FallDistance");
    nbt.removeTag("OnGround");
    nbt.removeTag("Fire");
    nbt.removeTag("Air");
    nbt.removeTag("PortalCooldown");
    nbt.removeTag("HurtTime");
    nbt.removeTag("HurtByTimestamp");
    nbt.removeTag("AttackTime");
    nbt.removeTag("DeathTime");
  }

  private static NBTTagList captureEntities(
      World world, int originX, int originY, int originZ, int sizeX, int sizeY, int sizeZ,
      boolean ignoreEntities) {
    NBTTagList out = new NBTTagList();
    if (ignoreEntities) {
      return out;
    }
    AxisAlignedBB box =
        AxisAlignedBB.getBoundingBox(
            originX, originY, originZ, originX + sizeX, originY + sizeY, originZ + sizeZ);
    List entities = world.getEntitiesWithinAABBExcludingEntity(null, box);
    List<NBTTagCompound> tags = new ArrayList<NBTTagCompound>();
    for (Object raw : entities) {
      Entity entity = (Entity) raw;
      if (entity instanceof EntityPlayer) {
        continue;
      }
      NBTTagCompound nbt = new NBTTagCompound();
      if (!entity.writeToNBTOptional(nbt)) {
        continue;
      }
      stripVolatile(nbt);
      NBTTagCompound entry = new NBTTagCompound();
      NBTTagList pos = new NBTTagList();
      pos.appendTag(new NBTTagDouble(entity.posX));
      pos.appendTag(new NBTTagDouble(entity.posY));
      pos.appendTag(new NBTTagDouble(entity.posZ));
      entry.setTag("pos", pos);
      entry.setTag(
          "blockPos",
          new NBTTagIntArray(
              new int[] {
                (int) Math.floor(entity.posX) - originX,
                (int) Math.floor(entity.posY) - originY,
                (int) Math.floor(entity.posZ) - originZ
              }));
      entry.setTag("nbt", nbt);
      tags.add(entry);
    }
    Collections.sort(
        tags,
        new Comparator<NBTTagCompound>() {
          @Override
          public int compare(NBTTagCompound a, NBTTagCompound b) {
            NBTTagCompound na = a.getCompoundTag("nbt");
            NBTTagCompound nb = b.getCompoundTag("nbt");
            int c = Long.compare(na.getLong("UUIDMost"), nb.getLong("UUIDMost"));
            return c != 0 ? c : Long.compare(na.getLong("UUIDLeast"), nb.getLong("UUIDLeast"));
          }
        });
    for (NBTTagCompound entry : tags) {
      out.appendTag(entry);
    }
    return out;
  }

  private static void removeEntities(
      World world, int originX, int originY, int originZ, int[] size) {
    if (size.length != 3) {
      return;
    }
    AxisAlignedBB box =
        AxisAlignedBB.getBoundingBox(
            originX, originY, originZ, originX + size[0], originY + size[1], originZ + size[2]);
    for (Object raw : world.getEntitiesWithinAABBExcludingEntity(null, box)) {
      Entity entity = (Entity) raw;
      if (!(entity instanceof EntityPlayer)) {
        entity.setDead();
      }
    }
  }

  private static boolean placeEntities(World world, NBTTagList entities) {
    for (int i = 0; i < entities.tagCount(); i++) {
      NBTTagCompound entry = entities.getCompoundTagAt(i);
      Entity entity = EntityList.createEntityFromNBT(entry.getCompoundTag("nbt"), world);
      if (entity == null) {
        return false;
      }
      double x = entity.posX;
      double y = entity.posY;
      double z = entity.posZ;
      NBTTagList stored = entry.getTagList("pos", 6);
      if (stored.tagCount() == 3) {
        x = stored.getDoubleAt(0);
        y = stored.getDoubleAt(1);
        z = stored.getDoubleAt(2);
      }
      entity.setPosition(x, y, z);
      world.spawnEntityInWorld(entity);
    }
    return true;
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public final class LegacyStructureNbt {

  private LegacyStructureNbt() {}

  public static NBTTagCompound capture(
      World world, BlockPos origin, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();
    NBTTagList palette = new NBTTagList();
    NBTTagList blocks = new NBTTagList();
    for (int y = 0; y < sizeY; y++) {
      for (int z = 0; z < sizeZ; z++) {
        for (int x = 0; x < sizeX; x++) {
          BlockPos pos = origin.add(x, y, z);
          IBlockState state = world.getBlockState(pos);
          String key = key(state);
          Integer index = indexes.get(key);
          if (index == null) {
            index = indexes.size();
            indexes.put(key, index);
            palette.appendTag(paletteEntry(state));
          }
          NBTTagCompound entry = new NBTTagCompound();
          entry.setTag("pos", new NBTTagIntArray(new int[] {x, y, z}));
          entry.setInteger("state", index);
          TileEntity blockEntity = world.getTileEntity(pos);
          if (blockEntity != null) {
            NBTTagCompound nbt = new NBTTagCompound();
            blockEntity.writeToNBT(nbt);
            entry.setTag("nbt", nbt);
          }
          blocks.appendTag(entry);
        }
      }
    }
    NBTTagCompound tag = new NBTTagCompound();
    tag.setTag("palette", palette);
    tag.setTag("blocks", blocks);
    tag.setTag("size", new NBTTagIntArray(new int[] {sizeX, sizeY, sizeZ}));
    tag.setTag("entities", captureEntities(world, origin, sizeX, sizeY, sizeZ, ignoreEntities));
    return tag;
  }

  public static boolean place(World world, BlockPos origin, NBTTagCompound tag) {
    NBTTagList palette = tag.getTagList("palette", 10);
    NBTTagList blocks = tag.getTagList("blocks", 10);
    if (blocks.tagCount() == 0) {
      return false;
    }
    for (int i = 0; i < blocks.tagCount(); i++) {
      NBTTagCompound entry = blocks.getCompoundTagAt(i);
      int[] rel = entry.getIntArray("pos");
      if (rel.length != 3) {
        return false;
      }
      int stateIndex = entry.getInteger("state");
      if (stateIndex < 0 || stateIndex >= palette.tagCount()) {
        return false;
      }
      IBlockState state = state(palette.getCompoundTagAt(stateIndex));
      if (state == null) {
        return false;
      }
      BlockPos pos = origin.add(rel[0], rel[1], rel[2]);
      world.setBlockState(pos, state, 2);
      if (entry.hasKey("nbt")) {
        NBTTagCompound nbt = (NBTTagCompound) entry.getCompoundTag("nbt").copy();
        nbt.setInteger("x", pos.getX());
        nbt.setInteger("y", pos.getY());
        nbt.setInteger("z", pos.getZ());
        TileEntity blockEntity = TileEntity.createAndLoadEntity(nbt);
        if (blockEntity != null) {
          blockEntity.setPos(pos);
          world.setTileEntity(pos, blockEntity);
        }
      } else {
        world.removeTileEntity(pos);
      }
    }
    if (tag.hasKey("entities")) {
      removeEntities(world, origin, tag.getIntArray("size"));
      if (!placeEntities(world, tag.getTagList("entities", 10))) {
        return false;
      }
    }
    return true;
  }

  private static NBTTagCompound paletteEntry(IBlockState state) {
    NBTTagCompound entry = new NBTTagCompound();
    Object id = Block.blockRegistry.getNameForObject(state.getBlock());
    entry.setString("Name", id == null ? "minecraft:air" : id.toString());
    NBTTagCompound properties = new NBTTagCompound();
    for (Map.Entry<IProperty, Comparable> property : properties(state).entrySet()) {
      properties.setString(
          property.getKey().getName(), property.getKey().getName(property.getValue()));
    }
    if (!properties.getKeySet().isEmpty()) {
      entry.setTag("Properties", properties);
    }
    return entry;
  }

  private static IBlockState state(NBTTagCompound entry) {
    Block block = Block.getBlockFromName(entry.getString("Name"));
    if (block == null) {
      return null;
    }
    IBlockState state = block.getDefaultState();
    NBTTagCompound properties = entry.getCompoundTag("Properties");
    for (Object rawProperty : state.getPropertyNames()) {
      IProperty property = (IProperty) rawProperty;
      String wanted = properties.getString(property.getName());
      if (wanted.isEmpty()) {
        continue;
      }
      boolean matched = false;
      for (Object value : property.getAllowedValues()) {
        if (property.getName((Comparable) value).equals(wanted)) {
          state = state.withProperty(property, (Comparable) value);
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

  private static Map<IProperty, Comparable> properties(IBlockState state) {
    Map<String, Map.Entry<IProperty, Comparable>> byName =
        new TreeMap<String, Map.Entry<IProperty, Comparable>>();
    Map<IProperty, Comparable> raw = (Map<IProperty, Comparable>) state.getProperties();
    for (Map.Entry<IProperty, Comparable> entry : raw.entrySet()) {
      byName.put(entry.getKey().getName(), entry);
    }
    Map<IProperty, Comparable> out = new LinkedHashMap<IProperty, Comparable>();
    for (Map.Entry<IProperty, Comparable> entry : byName.values()) {
      out.put(entry.getKey(), entry.getValue());
    }
    return out;
  }

  private static String key(IBlockState state) {
    Object id = Block.blockRegistry.getNameForObject(state.getBlock());
    StringBuilder key = new StringBuilder(id == null ? "minecraft:air" : id.toString());
    for (Map.Entry<IProperty, Comparable> property : properties(state).entrySet()) {
      key.append('|')
          .append(property.getKey().getName())
          .append('=')
          .append(property.getKey().getName(property.getValue()));
    }
    return key.toString();
  }

  private static void stripVolatile(NBTTagCompound nbt) {
    nbt.removeTag("Motion");
    nbt.removeTag("FallDistance");
    nbt.removeTag("OnGround");
    nbt.removeTag("Fire");
    nbt.removeTag("Air");
    nbt.removeTag("PortalCooldown");
    nbt.removeTag("HurtTime");
    nbt.removeTag("HurtByTimestamp");
    nbt.removeTag("AttackTime");
    nbt.removeTag("DeathTime");
  }

  private static NBTTagList captureEntities(
      World world, BlockPos origin, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    NBTTagList out = new NBTTagList();
    if (ignoreEntities) {
      return out;
    }
    AxisAlignedBB box =
        new AxisAlignedBB(origin, origin.add(sizeX, sizeY, sizeZ));
    List<Entity> entities =
        (List<Entity>) (List<?>) world.getEntitiesWithinAABBExcludingEntity(null, box);
    List<NBTTagCompound> tags = new ArrayList<NBTTagCompound>();
    for (Entity entity : entities) {
      if (entity instanceof EntityPlayer) {
        continue;
      }
      NBTTagCompound nbt = new NBTTagCompound();
      if (!entity.writeToNBTOptional(nbt)) {
        continue;
      }
      stripVolatile(nbt);
      NBTTagCompound entry = new NBTTagCompound();
      net.minecraft.nbt.NBTTagList pos = new net.minecraft.nbt.NBTTagList();
      pos.appendTag(new net.minecraft.nbt.NBTTagDouble(entity.posX));
      pos.appendTag(new net.minecraft.nbt.NBTTagDouble(entity.posY));
      pos.appendTag(new net.minecraft.nbt.NBTTagDouble(entity.posZ));
      entry.setTag("pos", pos);
      entry.setTag("blockPos", new NBTTagIntArray(new int[] {
        (int) Math.floor(entity.posX) - origin.getX(),
        (int) Math.floor(entity.posY) - origin.getY(),
        (int) Math.floor(entity.posZ) - origin.getZ()
      }));
      entry.setTag("nbt", nbt);
      tags.add(entry);
    }
    java.util.Collections.sort(
        tags,
        new java.util.Comparator<NBTTagCompound>() {
          @Override
          public int compare(NBTTagCompound a, NBTTagCompound b) {
            NBTTagCompound na = a.getCompoundTag("nbt");
            NBTTagCompound nb = b.getCompoundTag("nbt");
            int c = Long.compare(na.getLong("UUIDMost"), nb.getLong("UUIDMost"));
            return c != 0 ? c : Long.compare(na.getLong("UUIDLeast"), nb.getLong("UUIDLeast"));
          }
        });
    for (NBTTagCompound entry : tags) {
      out.appendTag(entry);
    }
    return out;
  }

  private static void removeEntities(World world, BlockPos origin, int[] size) {
    if (size.length != 3) {
      return;
    }
    AxisAlignedBB box =
        new AxisAlignedBB(origin, origin.add(size[0], size[1], size[2]));
    for (Object entity : world.getEntitiesWithinAABBExcludingEntity(null, box)) {
      if (entity instanceof Entity && !(entity instanceof EntityPlayer)) {
        Entity dead = (Entity) entity;
        dead.setDead();
        world.removeEntity(dead);
      }
    }
  }

  private static boolean placeEntities(World world, NBTTagList entities) {
    for (int i = 0; i < entities.tagCount(); i++) {
      NBTTagCompound entry = entities.getCompoundTagAt(i);
      NBTTagCompound nbt = entry.getCompoundTag("nbt");
      Entity entity = EntityList.createEntityFromNBT(nbt, world);
      if (entity == null) {
        return false;
      }
      double[] pos = new double[] {entity.posX, entity.posY, entity.posZ};
      NBTTagList stored = entry.getTagList("pos", 6);
      if (stored.tagCount() == 3) {
        pos[0] = stored.getDoubleAt(0);
        pos[1] = stored.getDoubleAt(1);
        pos[2] = stored.getDoubleAt(2);
      }
      entity.setPosition(pos[0], pos[1], pos[2]);
      world.spawnEntityInWorld(entity);
    }
    return true;
  }
}
//?}
//?}
