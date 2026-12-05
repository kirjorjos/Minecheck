package net.minecheck.loader.forge.structure;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * The 1.4.7 structure block's tile entity: same fields, same redstone trigger and same
 * modern-schema file as every other legacy node.
 */
public class TileEntityLegacyStructure extends TileEntity {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  public static final String MODE_SAVE = "SAVE";
  public static final String MODE_LOAD = "LOAD";
  public static final String MODE_CORNER = "CORNER";
  public static final String MODE_DATA = "DATA";

  private String name = "minecheck:structure";
  private String author = "Minecheck";
  private String mode = MODE_SAVE;
  private String metadata = "";
  private int sizeX = 1;
  private int sizeY = 1;
  private int sizeZ = 1;
  private int offsetX;
  private int offsetY;
  private int offsetZ;
  private boolean ignoreEntities;
  private boolean showBoundingBox;
  private boolean powered;
  private float integrity = 1.0f;
  private long seed;

  @Override
  public boolean canUpdate() {
    return true;
  }

  @Override
  public void updateEntity() {
    World level = worldObj;
    if (level == null || level.isRemote) {
      return;
    }
    boolean now = level.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
    if (now && !powered) {
      if (MODE_LOAD.equals(mode)) {
        load();
      } else if (MODE_SAVE.equals(mode)) {
        save();
      }
    }
    if (now != powered) {
      powered = now;
      onInventoryChanged();
    }
  }

  @Override
  public void readFromNBT(NBTTagCompound tag) {
    super.readFromNBT(tag);
    name = string(tag, "name", name);
    author = string(tag, "author", author);
    mode = normalizeMode(string(tag, "mode", mode));
    metadata = string(tag, "metadata", metadata);
    sizeX = clamp(tag.getInteger("sizeX"));
    sizeY = clamp(tag.getInteger("sizeY"));
    sizeZ = clamp(tag.getInteger("sizeZ"));
    offsetX = tag.getInteger("posX");
    offsetY = tag.getInteger("posY");
    offsetZ = tag.getInteger("posZ");
    ignoreEntities = tag.getBoolean("ignoreEntities");
    showBoundingBox = tag.getBoolean("showboundingbox");
    powered = tag.getBoolean("powered");
    integrity = tag.hasKey("integrity") ? tag.getFloat("integrity") : 1.0f;
    seed = tag.getLong("seed");
  }

  @Override
  public void writeToNBT(NBTTagCompound tag) {
    super.writeToNBT(tag);
    tag.setString("name", name);
    tag.setString("author", author);
    tag.setString("mode", mode);
    tag.setString("metadata", metadata);
    tag.setInteger("sizeX", sizeX);
    tag.setInteger("sizeY", sizeY);
    tag.setInteger("sizeZ", sizeZ);
    tag.setInteger("posX", offsetX);
    tag.setInteger("posY", offsetY);
    tag.setInteger("posZ", offsetZ);
    tag.setBoolean("ignoreEntities", ignoreEntities);
    tag.setBoolean("showboundingbox", showBoundingBox);
    tag.setBoolean("powered", powered);
    tag.setFloat("integrity", integrity);
    tag.setLong("seed", seed);
  }

  public void configure(
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    this.name = name == null || name.trim().isEmpty() ? "minecheck:structure" : name.trim();
    this.sizeX = clamp(sizeX);
    this.sizeY = clamp(sizeY);
    this.sizeZ = clamp(sizeZ);
    this.offsetX = offsetX;
    this.ignoreEntities = ignoreEntities;
    this.mode = normalizeMode(mode);
    this.showBoundingBox = showBoundingBox;
    onInventoryChanged();
  }

  public void trigger() {
    World level = worldObj;
    if (level == null || level.isRemote) {
      return;
    }
    boolean now = level.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
    if (now && !powered) {
      if (MODE_LOAD.equals(mode)) {
        load();
      } else if (MODE_SAVE.equals(mode)) {
        save();
      }
    }
    if (now != powered) {
      powered = now;
      onInventoryChanged();
    }
  }

  public boolean save() {
    World level = worldObj;
    if (level == null || level.isRemote) {
      return false;
    }
    NBTTagCompound tag =
        LegacyStructureNbt.capture(
            level,
            xCoord + offsetX,
            yCoord + offsetY,
            zCoord + offsetZ,
            sizeX,
            sizeY,
            sizeZ,
            ignoreEntities);
    tag.setString("author", author);
    File file = file();
    try {
      File parent = file.getParentFile();
      if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
        LOG.warning("Minecheck: could not create " + parent);
        return false;
      }
      OutputStream out = new java.io.FileOutputStream(file);
      try {
        CompressedStreamTools.writeCompressed(tag, out);
      } finally {
        out.close();
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure " + file, e);
      return false;
    }
  }

  public boolean load() {
    World level = worldObj;
    if (level == null || level.isRemote) {
      return false;
    }
    File file = file();
    if (!file.isFile()) {
      LOG.warning("Minecheck: structure file is missing: " + file);
      return false;
    }
    try {
      InputStream in = new java.io.FileInputStream(file);
      NBTTagCompound tag;
      try {
        tag = CompressedStreamTools.readCompressed(in);
      } finally {
        in.close();
      }
      return LegacyStructureNbt.place(level, xCoord + offsetX, yCoord + offsetY, zCoord + offsetZ, tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure " + file, e);
      return false;
    }
  }

  public File file() {
    World level = worldObj;
    if (level == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    File levelDat = level.getSaveHandler().getMapFileFromName("level.dat");
    File dir = levelDat == null ? null : levelDat.getParentFile();
    if (dir == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    return new File(new File(dir, "structures"), fileName() + ".nbt");
  }

  public String name() {
    return name;
  }

  public String mode() {
    return mode;
  }

  public int sizeX() {
    return sizeX;
  }

  public int sizeY() {
    return sizeY;
  }

  public int sizeZ() {
    return sizeZ;
  }

  public int offsetX() {
    return offsetX;
  }

  public int offsetY() {
    return offsetY;
  }

  public int offsetZ() {
    return offsetZ;
  }

  public boolean ignoreEntities() {
    return ignoreEntities;
  }

  public boolean showBoundingBox() {
    return showBoundingBox;
  }

  public void setName(String name) {
    this.name = name == null ? "" : name;
    onInventoryChanged();
  }

  public void setMode(String mode) {
    this.mode = normalizeMode(mode);
    onInventoryChanged();
  }

  public void setSize(int sizeX, int sizeY, int sizeZ) {
    this.sizeX = clamp(sizeX);
    this.sizeY = clamp(sizeY);
    this.sizeZ = clamp(sizeZ);
    onInventoryChanged();
  }

  public void setOffset(int x, int y, int z) {
    this.offsetX = x;
    this.offsetY = y;
    this.offsetZ = z;
    onInventoryChanged();
  }

  public void setIgnoreEntities(boolean ignoreEntities) {
    this.ignoreEntities = ignoreEntities;
    onInventoryChanged();
  }

  public void setShowBoundingBox(boolean showBoundingBox) {
    this.showBoundingBox = showBoundingBox;
    onInventoryChanged();
  }

  private String fileName() {
    String raw = name == null || name.trim().isEmpty() ? "minecheck:structure" : name.trim();
    return raw.replace(':', '_').replace('/', '_').replace('\\', '_');
  }

  private static String string(NBTTagCompound tag, String key, String fallback) {
    return tag.hasKey(key) ? tag.getString(key) : fallback;
  }

  private static int clamp(int size) {
    return Math.max(1, Math.min(48, size));
  }

  private static String normalizeMode(String mode) {
    if (mode == null) {
      return MODE_SAVE;
    }
    String upper = mode.toUpperCase(java.util.Locale.ROOT);
    if (MODE_LOAD.equals(upper) || MODE_CORNER.equals(upper) || MODE_DATA.equals(upper)) {
      return upper;
    }
    return MODE_SAVE;
  }
}
