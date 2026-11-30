package net.minecheck.common.checkpoint;

/**
 * A normalized box a structure block can capture: corners in any order, at most 48 blocks on each
 * axis (the vanilla structure-block limit).
 */
public record Region(int minX, int minY, int minZ, int sizeX, int sizeY, int sizeZ) {

  public static final int MAX_SIZE = 48;

  public Region {
    if (sizeX < 1 || sizeY < 1 || sizeZ < 1) {
      throw new IllegalArgumentException("a checkpoint region must be at least one block on each axis");
    }
    if (sizeX > MAX_SIZE || sizeY > MAX_SIZE || sizeZ > MAX_SIZE) {
      throw new IllegalArgumentException(
          "a checkpoint region is at most "
              + MAX_SIZE
              + " blocks on each axis; split a larger ideal state into several checkpoints");
    }
  }

  /** A region from two corners, whichever order they were given in. */
  public static Region between(int x1, int y1, int z1, int x2, int y2, int z2) {
    int minX = Math.min(x1, x2);
    int minY = Math.min(y1, y2);
    int minZ = Math.min(z1, z2);
    return new Region(
        minX,
        minY,
        minZ,
        Math.abs(x1 - x2) + 1,
        Math.abs(y1 - y2) + 1,
        Math.abs(z1 - z2) + 1);
  }

  /** A region from an origin and a size. */
  public static Region of(int x, int y, int z, int sizeX, int sizeY, int sizeZ) {
    return new Region(x, y, z, sizeX, sizeY, sizeZ);
  }

  public int maxX() {
    return minX + sizeX - 1;
  }

  public int maxY() {
    return minY + sizeY - 1;
  }

  public int maxZ() {
    return minZ + sizeZ - 1;
  }

  /** True when {@code (x, y, z)} is inside the box. */
  public boolean contains(int x, int y, int z) {
    return x >= minX && x <= maxX() && y >= minY && y <= maxY() && z >= minZ && z <= maxZ();
  }

  /** A stable, human-readable form for a failure message. */
  @Override
  public String toString() {
    return "(" + minX + "," + minY + "," + minZ + ") size " + sizeX + "x" + sizeY + "x" + sizeZ;
  }
}
