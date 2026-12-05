package net.minecheck.loader.forge.structure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

/**
 * Reads and writes the modern structure NBT schema on a 1.8 world.
 *
 * <p>This is the same payload a 1.10+ structure block writes — {@code palette}, {@code blocks},
 * {@code entities} and {@code size} — so the checkpoint layer never sees a legacy shape. The node
 * translates its own block states into palette properties and back; there is no numeric id in the
 * payload.
 */
public final class LegacyStructureNbt {

  private LegacyStructureNbt() {}

  /** Captures a box into the modern schema. Never returns null; an unreadable row is a bug. */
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

  /**
   * Places a payload at {@code origin}, replacing the whole box (air included) and every non-player
   * entity inside it. Returns false when the payload names a block or property this node lacks.
   */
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

  /** The state's properties in a stable order, so a capture is byte-for-byte reproducible. */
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
    // Entity iteration order is not stable across ticks, and the checkpoint digest compares payload
    // bytes: order by UUID so two captures of the same world are equal.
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
        // setDead() only marks the entity: the world unlists it on its next tick, so a capture
        // taken right after the restore would still list it beside the one that replaced it.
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
