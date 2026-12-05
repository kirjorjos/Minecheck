package net.minecheck.loader.forge.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
 * The modern structure schema on a 1.7.10 world.
 *
 * <p>This line has no block states: a block is an object plus a metadata byte. The palette entry
 * therefore carries the registry name and a {@code metadata} entry in its properties, which is the
 * same placeholder the 1.4.7 node uses. Everything else — {@code palette}, {@code blocks},
 * {@code entities}, {@code size} — is the payload a 1.10+ structure block writes.
 */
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

  /**
   * Drops the fields an entity rewrites as it ticks.
   *
   * <p>A region is the durable state of an area: the same pig captured twice in a row differs only
   * in these, so keeping them makes a checkpoint match or fail on timing rather than on state.
   */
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
