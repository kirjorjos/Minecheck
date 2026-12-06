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
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * The modern structure schema on a 1.4.7 world.
 *
 * <p>This line knows blocks only by number, so a palette entry names the block the way the newer
 * lines do and keeps the number beside it; a block the name table cannot spell still round-trips
 * through the number. Metadata rides in {@code Properties}, as it does on 1.7.10.
 */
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
      // This line has no block for air — entry 0 of its block table is empty — so an empty cell
      // would read as an unknown block and abort the restore before a single block was placed.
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

  /** True for the empty cell a capture records; this line has no block object for air. */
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
      // `writeToNBT` leaves the type out; vanilla adds it when it writes a chunk, and without it
      // the entity cannot be created again from the captured tag.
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
