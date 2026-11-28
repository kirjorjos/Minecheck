package net.minecheck.common.world;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.platform.api.WorldStorage;

/**
 * The saves directory on disk: the single implementation every loader's client platform returns.
 *
 * <p>The directory is the game's own, so nothing here guesses at a layout: a world is a folder with
 * a {@code level.dat} in it, which is exactly what the game writes and what the harness copies
 * around. The class is deliberately free of game types so it can be unit tested against a temporary
 * directory.
 */
public final class SavesWorldStorage implements WorldStorage {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private final Path saves;

  public SavesWorldStorage(Path saves) {
    this.saves = saves.toAbsolutePath().normalize();
  }

  @Override
  public List<String> worlds() {
    List<String> names = new ArrayList<>();
    if (!Files.isDirectory(saves)) {
      return names;
    }
    File[] children = saves.toFile().listFiles();
    if (children == null) {
      LOG.warning("Minecheck: could not list " + saves);
      return names;
    }
    for (File child : children) {
      if (Files.isRegularFile(child.toPath().resolve("level.dat"))) {
        names.add(child.getName());
      }
    }
    return names;
  }

  @Override
  public boolean exists(String name) {
    Path dir = safeDirectory(name);
    return dir != null && Files.isRegularFile(dir.resolve("level.dat"));
  }

  @Override
  public boolean copy(String from, String to) {
    Path source = safeDirectory(from);
    Path target = safeDirectory(to);
    if (source == null || target == null || !Files.isRegularFile(source.resolve("level.dat"))) {
      return false;
    }
    try {
      delete(to);
      Files.createDirectories(target);
      copyTree(source.toFile(), target.toFile());
      return true;
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not copy the world " + from + " to " + to, e);
      return false;
    }
  }

  @Override
  public boolean delete(String name) {
    Path dir = safeDirectory(name);
    if (dir == null || !Files.isDirectory(dir)) {
      return false;
    }
    try {
      deleteTree(dir.toFile());
      return true;
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not delete the world " + name, e);
      return false;
    }
  }

  /**
   * Copies {@code source} over {@code target}, one directory at a time.
   *
   * <p>Plain recursion rather than {@code Files.walk}, for the reason {@code
   * MinecheckBootstrap.copyTree} gives: this module ships as Java 7 bytecode (see {@code
   * minecheck.downgradeTo}), and the downgrader's stubs for the stream-returning file methods leave
   * a class that calls them unverifiable on that line.
   */
  private static void copyTree(File source, File target) throws IOException {
    Files.createDirectories(target.toPath());
    File[] children = source.listFiles();
    if (children == null) {
      return;
    }
    for (File child : children) {
      if (child.getName().equals("session.lock")) {
        continue;
      }
      File dest = new File(target, child.getName());
      if (child.isDirectory()) {
        copyTree(child, dest);
      } else {
        Files.createDirectories(dest.getParentFile().toPath());
        Files.copy(child.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
      }
    }
  }

  /** Deletes {@code dir} and everything under it, children first. */
  private static void deleteTree(File dir) throws IOException {
    File[] children = dir.listFiles();
    if (children != null) {
      for (File child : children) {
        deleteTree(child);
      }
    }
    Files.deleteIfExists(dir.toPath());
  }

  @Override
  public Path directory(String name) {
    Path dir = safeDirectory(name);
    if (dir == null) {
      throw new IllegalArgumentException("not a world name: " + name);
    }
    return dir;
  }

  /**
   * The folder for {@code name}, or {@code null} when the name is not one segment directly under
   * the saves directory. A path separator, a {@code ..} or an absolute path is refused rather than
   * normalized into place: a script deletes a world by name, never by path.
   */
  private Path safeDirectory(String name) {
    if (name == null || name.isBlank()) {
      return null;
    }
    if (name.contains("/") || name.contains("\\") || name.equals(".") || name.equals("..")) {
      return null;
    }
    Path dir = saves.resolve(name).normalize();
    return dir.getParent() != null && dir.getParent().equals(saves) ? dir : null;
  }
}
