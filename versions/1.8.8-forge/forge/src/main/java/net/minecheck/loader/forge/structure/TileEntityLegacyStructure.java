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
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

/**
 * The pre-1.9 structure block's tile entity.
 *
 * <p>It holds the same fields the 1.10 block holds — name, size, offset, mode, ignoreEntities,
 * showBoundingBox, mirror, rotation, integrity, seed, powered — and it is triggered the same way:
 * a rising redstone edge runs SAVE or LOAD. Files live under {@code <world>/structures/} and hold
 * the modern schema, so a payload written here is the payload every other node writes.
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
  private int posX;
  private int posY;
  private int posZ;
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
    posX = tag.getInteger("posX");
    posY = tag.getInteger("posY");
    posZ = tag.getInteger("posZ");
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
    tag.setInteger("posX", posX);
    tag.setInteger("posY", posY);
    tag.setInteger("posZ", posZ);
    tag.setBoolean("ignoreEntities", ignoreEntities);
    tag.setBoolean("showboundingbox", showBoundingBox);
    tag.setBoolean("powered", powered);
    tag.setFloat("integrity", integrity);
    tag.setLong("seed", seed);
  }

  /** Called by the platform when a script or the GUI configures the block. */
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
    this.posX = offsetX;
    this.ignoreEntities = ignoreEntities;
    this.mode = normalizeMode(mode);
    this.showBoundingBox = showBoundingBox;
    markDirty();
  }

  /**
   * A rising redstone edge runs the configured action, exactly like the vanilla block. Called by
   * the block on a neighbour change; 1.8 has no ticker interface to hang it off.
   */
  public void trigger() {
    if (worldObj == null || worldObj.isRemote) {
      return;
    }
    boolean now = worldObj.isBlockPowered(pos);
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

  /** Writes the configured box to {@code structures/<name>.nbt}. */
  public boolean save() {
    if (worldObj == null || worldObj.isRemote) {
      return false;
    }
    BlockPos origin = pos.add(posX, posY, posZ);
    NBTTagCompound tag =
        LegacyStructureNbt.capture(worldObj, origin, sizeX, sizeY, sizeZ, ignoreEntities);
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

  /** Reads {@code structures/<name>.nbt} and places it at the configured origin. */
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
      BlockPos origin = pos.add(posX, posY, posZ);
      return LegacyStructureNbt.place(worldObj, origin, tag);
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure " + file, e);
      return false;
    }
  }

  /** The file this block writes and reads, under the owning world's directory. */
  public Path file() {
    World world = worldObj;
    Path root =
        world == null
            ? null
            : world.getSaveHandler().getWorldDirectory().toPath();
    if (root == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    return root.resolve("structures").resolve(fileName() + ".nbt");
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
    return posX;
  }

  public int offsetY() {
    return posY;
  }

  public int offsetZ() {
    return posZ;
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
    this.posX = x;
    this.posY = y;
    this.posZ = z;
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

  /** The on-disk name: the structure name with path separators folded, so it stays under {@code structures/}. */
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
