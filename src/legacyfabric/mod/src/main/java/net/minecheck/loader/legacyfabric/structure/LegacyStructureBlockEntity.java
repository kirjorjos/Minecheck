//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.legacyfabric.structure;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.World;
//? if 1.8 || 1.8.8 || 1.8.9 {
import java.io.IOException;
import net.minecraft.util.math.BlockPos;
//?}
/**
 * The 1.4.7 structure block's block entity: same fields, same redstone trigger and same
 * modern-schema file as every other legacy node.
 */
//? if 1.4.7 {
public class LegacyStructureBlockEntity extends BlockEntity {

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
  public void fromNbt(NbtCompound tag) {
    super.fromNbt(tag);
    name = string(tag, "name", name);
    author = string(tag, "author", author);
    mode = normalizeMode(string(tag, "mode", mode));
    metadata = string(tag, "metadata", metadata);
    sizeX = clamp(tag.getInt("sizeX"));
    sizeY = clamp(tag.getInt("sizeY"));
    sizeZ = clamp(tag.getInt("sizeZ"));
    offsetX = tag.getInt("posX");
    offsetY = tag.getInt("posY");
    offsetZ = tag.getInt("posZ");
    ignoreEntities = tag.getBoolean("ignoreEntities");
    showBoundingBox = tag.getBoolean("showboundingbox");
    powered = tag.getBoolean("powered");
    integrity = tag.contains("integrity") ? tag.getFloat("integrity") : 1.0f;
    seed = tag.getLong("seed");
  }

  @Override
  public void toNbt(NbtCompound tag) {
    super.toNbt(tag);
    tag.putString("name", name);
    tag.putString("author", author);
    tag.putString("mode", mode);
    tag.putString("metadata", metadata);
    tag.putInt("sizeX", sizeX);
    tag.putInt("sizeY", sizeY);
    tag.putInt("sizeZ", sizeZ);
    tag.putInt("posX", offsetX);
    tag.putInt("posY", offsetY);
    tag.putInt("posZ", offsetZ);
    tag.putBoolean("ignoreEntities", ignoreEntities);
    tag.putBoolean("showboundingbox", showBoundingBox);
    tag.putBoolean("powered", powered);
    tag.putFloat("integrity", integrity);
    tag.putLong("seed", seed);
  }

  @Override
  public void method_545() {
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return;
    }
    boolean now = level.isAnyFacePowered(x, y, z);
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

  public void trigger() {
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return;
    }
    boolean now = level.isAnyFacePowered(x, y, z);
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
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return false;
    }
    NbtCompound tag =
        LegacyStructureNbt.capture(
            level,
            x + offsetX,
            y + offsetY,
            z + offsetZ,
            sizeX,
            sizeY,
            sizeZ,
            ignoreEntities);
    tag.putString("author", author);
    Path file = file();
    try {
      Files.createDirectories(file.getParent());
      OutputStream out = Files.newOutputStream(file);
      try {
        NbtIo.writeCompressed(tag, out);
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
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return false;
    }
    Path file = file();
    if (!Files.isRegularFile(file)) {
      LOG.warning("Minecheck: structure file is missing: " + file);
      return false;
    }
    try {
      InputStream in = Files.newInputStream(file);
      NbtCompound tag;
      try {
        tag = NbtIo.readCompressed(in);
      } finally {
        in.close();
      }
      return LegacyStructureNbt.place(level, x + offsetX, y + offsetY, z + offsetZ, tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure " + file, e);
      return false;
    }
  }

  public Path file() {
    World level = getEntityWorld();
    if (level == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    java.io.File levelDat = level.getSaveHandler().getDataFile("level.dat");
    java.io.File dir = levelDat == null ? null : levelDat.getParentFile();
    if (dir == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    return new java.io.File(new java.io.File(dir, "structures"), fileName() + ".nbt").toPath();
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

  private static String string(NbtCompound tag, String key, String fallback) {
    return tag.contains(key) ? tag.getString(key) : fallback;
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
//?}
//? if 1.7.10 {
public class LegacyStructureBlockEntity extends BlockEntity {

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
  public void fromNbt(NbtCompound tag) {
    super.fromNbt(tag);
    name = string(tag, "name", name);
    author = string(tag, "author", author);
    mode = normalizeMode(string(tag, "mode", mode));
    metadata = string(tag, "metadata", metadata);
    mirror = string(tag, "mirror", mirror);
    rotation = string(tag, "rotation", rotation);
    sizeX = clamp(tag.getInt("sizeX"));
    sizeY = clamp(tag.getInt("sizeY"));
    sizeZ = clamp(tag.getInt("sizeZ"));
    offsetX = tag.getInt("posX");
    offsetY = tag.getInt("posY");
    offsetZ = tag.getInt("posZ");
    ignoreEntities = tag.getBoolean("ignoreEntities");
    showBoundingBox = tag.getBoolean("showboundingbox");
    powered = tag.getBoolean("powered");
    integrity = tag.contains("integrity") ? tag.getFloat("integrity") : 1.0f;
    seed = tag.getLong("seed");
  }

  @Override
  public void toNbt(NbtCompound tag) {
    super.toNbt(tag);
    tag.putString("name", name);
    tag.putString("author", author);
    tag.putString("mode", mode);
    tag.putString("metadata", metadata);
    tag.putString("mirror", mirror);
    tag.putString("rotation", rotation);
    tag.putInt("sizeX", sizeX);
    tag.putInt("sizeY", sizeY);
    tag.putInt("sizeZ", sizeZ);
    tag.putInt("posX", offsetX);
    tag.putInt("posY", offsetY);
    tag.putInt("posZ", offsetZ);
    tag.putBoolean("ignoreEntities", ignoreEntities);
    tag.putBoolean("showboundingbox", showBoundingBox);
    tag.putBoolean("powered", powered);
    tag.putFloat("integrity", integrity);
    tag.putLong("seed", seed);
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

  public void trigger() {
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return;
    }
    boolean now = level.isAnyFacePowered(x, y, z);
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
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return false;
    }
    NbtCompound tag =
        LegacyStructureNbt.capture(
            level,
            x + offsetX,
            y + offsetY,
            z + offsetZ,
            sizeX,
            sizeY,
            sizeZ,
            ignoreEntities);
    tag.putString("author", author);
    Path file = file();
    try {
      Files.createDirectories(file.getParent());
      OutputStream out = Files.newOutputStream(file);
      try {
        NbtIo.writeCompressed(tag, out);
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
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return false;
    }
    Path file = file();
    if (!Files.isRegularFile(file)) {
      LOG.warning("Minecheck: structure file is missing: " + file);
      return false;
    }
    try {
      InputStream in = Files.newInputStream(file);
      NbtCompound tag;
      try {
        tag = NbtIo.readCompressed(in);
      } finally {
        in.close();
      }
      return LegacyStructureNbt.place(level, x + offsetX, y + offsetY, z + offsetZ, tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure " + file, e);
      return false;
    }
  }

  public Path file() {
    World level = getEntityWorld();
    if (level == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    return level
        .getSaveHandler()
        .getWorldFolder()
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

  private static String string(NbtCompound tag, String key, String fallback) {
    return tag.contains(key) ? tag.getString(key) : fallback;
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
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public class LegacyStructureBlockEntity extends BlockEntity {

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
  public void fromNbt(NbtCompound tag) {
    super.fromNbt(tag);
    name = string(tag, "name", name);
    author = string(tag, "author", author);
    mode = normalizeMode(string(tag, "mode", mode));
    metadata = string(tag, "metadata", metadata);
    mirror = string(tag, "mirror", mirror);
    rotation = string(tag, "rotation", rotation);
    sizeX = clamp(tag.getInt("sizeX"));
    sizeY = clamp(tag.getInt("sizeY"));
    sizeZ = clamp(tag.getInt("sizeZ"));
    offsetX = tag.getInt("posX");
    offsetY = tag.getInt("posY");
    offsetZ = tag.getInt("posZ");
    ignoreEntities = tag.getBoolean("ignoreEntities");
    showBoundingBox = tag.getBoolean("showboundingbox");
    powered = tag.getBoolean("powered");
    integrity = tag.contains("integrity") ? tag.getFloat("integrity") : 1.0f;
    seed = tag.getLong("seed");
  }

  @Override
  public void toNbt(NbtCompound tag) {
    super.toNbt(tag);
    tag.putString("name", name);
    tag.putString("author", author);
    tag.putString("mode", mode);
    tag.putString("metadata", metadata);
    tag.putString("mirror", mirror);
    tag.putString("rotation", rotation);
    tag.putInt("sizeX", sizeX);
    tag.putInt("sizeY", sizeY);
    tag.putInt("sizeZ", sizeZ);
    tag.putInt("posX", offsetX);
    tag.putInt("posY", offsetY);
    tag.putInt("posZ", offsetZ);
    tag.putBoolean("ignoreEntities", ignoreEntities);
    tag.putBoolean("showboundingbox", showBoundingBox);
    tag.putBoolean("powered", powered);
    tag.putFloat("integrity", integrity);
    tag.putLong("seed", seed);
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

  public void trigger() {
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return;
    }
    boolean now = level.isReceivingRedstonePower(pos);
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
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return false;
    }
    BlockPos origin = pos.add(offsetX, offsetY, offsetZ);
    NbtCompound tag = LegacyStructureNbt.capture(level, origin, sizeX, sizeY, sizeZ, ignoreEntities);
    tag.putString("author", author);
    Path file = file();
    try {
      Files.createDirectories(file.getParent());
      OutputStream out = Files.newOutputStream(file);
      try {
        NbtIo.writeCompressed(tag, out);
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
    World level = getEntityWorld();
    if (level == null || level.isClient) {
      return false;
    }
    Path file = file();
    if (!Files.isRegularFile(file)) {
      LOG.warning("Minecheck: structure file is missing: " + file);
      return false;
    }
    try {
      InputStream in = Files.newInputStream(file);
      NbtCompound tag;
      try {
        tag = NbtIo.readCompressed(in);
      } finally {
        in.close();
      }
      return LegacyStructureNbt.place(level, pos.add(offsetX, offsetY, offsetZ), tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure " + file, e);
      return false;
    }
  }

  public Path file() {
    World level = getEntityWorld();
    if (level == null) {
      throw new IllegalStateException("structure block has no world directory");
    }
    return level
        .getSaveHandler()
        .getWorldFolder()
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

  private static String string(NbtCompound tag, String key, String fallback) {
    return tag.contains(key) ? tag.getString(key) : fallback;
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
//?}
//?}
