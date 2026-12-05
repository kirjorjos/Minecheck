package net.minecheck.loader.forge.structure;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * The 1.7.10 structure block's tile entity: the same fields, the same redstone trigger and the same
 * modern-schema file under {@code <world>/structures/} as the newer legacy nodes.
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
  private String mirror = "NONE";
  private String rotation = "NONE";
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
  public void readFromNBT(NBTTagCompound tag) {
    super.readFromNBT(tag);
    name = string(tag, "name", name);
    author = string(tag, "author", author);
    mode = normalizeMode(string(tag, "mode", mode));
    metadata = string(tag, "metadata", metadata);
    mirror = string(tag, "mirror", mirror);
    rotation = string(tag, "rotation", rotation);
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
    tag.setString("mirror", mirror);
    tag.setString("rotation", rotation);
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
    markDirty();
  }

  /** Called by the block on a neighbour change; a rising edge runs the configured action. */
  public void trigger() {
    if (worldObj == null || worldObj.isRemote) {
      return;
    }
    boolean now = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
    if (now && !powered) {
      if (MODE_LOAD.equals(mode)) {
        load();
      } else if (MODE_SAVE.equals(mode)) {
        save();
      }
    }
    if (now != powered) {
      powered = now;
      markDirty();
    }
  }

  public boolean save() {
    if (worldObj == null || worldObj.isRemote) {
      return false;
    }
    NBTTagCompound tag =
        LegacyStructureNbt.capture(
            worldObj,
            xCoord + offsetX,
            yCoord + offsetY,
            zCoord + offsetZ,
            sizeX,
            sizeY,
            sizeZ,
            ignoreEntities);
    tag.setString("author", author);
    Path file = file();
    try {
      Files.createDirectories(file.getParent());
      OutputStream out = Files.newOutputStream(file);
      try {
        CompressedStreamTools.writeCompressed(tag, out);
      } finally {
        out.close();
      }
      return true;
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure " + file, e);
      return false;
    }
  }

  public boolean load() {
    if (worldObj == null || worldObj.isRemote) {
      return false;
    }
    Path file = file();
    if (!Files.isRegularFile(file)) {
      LOG.warning("Minecheck: structure file is missing: " + file);
      return false;
    }
    try {
      InputStream in = Files.newInputStream(file);
      NBTTagCompound tag;
      try {
        tag = CompressedStreamTools.readCompressed(in);
      } finally {
        in.close();
      }
      return LegacyStructureNbt.place(
          worldObj, xCoord + offsetX, yCoord + offsetY, zCoord + offsetZ, tag);
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure " + file, e);
      return false;
    }
  }

  public Path file() {
    World world = worldObj;
    if (world == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    return world
        .getSaveHandler()
        .getWorldDirectory()
        .toPath()
        .resolve("structures")
        .resolve(fileName() + ".nbt");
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
    markDirty();
  }

  public void setMode(String mode) {
    this.mode = normalizeMode(mode);
    markDirty();
  }

  public void setSize(int sizeX, int sizeY, int sizeZ) {
    this.sizeX = clamp(sizeX);
    this.sizeY = clamp(sizeY);
    this.sizeZ = clamp(sizeZ);
    markDirty();
  }

  public void setOffset(int x, int y, int z) {
    this.offsetX = x;
    this.offsetY = y;
    this.offsetZ = z;
    markDirty();
  }

  public void setIgnoreEntities(boolean ignoreEntities) {
    this.ignoreEntities = ignoreEntities;
    markDirty();
  }

  public void setShowBoundingBox(boolean showBoundingBox) {
    this.showBoundingBox = showBoundingBox;
    markDirty();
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
