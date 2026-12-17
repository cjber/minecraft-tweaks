package dev.cjber.minecrafttweaks.cavecurtain;

/** Face geometry for missing chunk sections, kept free of game types for unit tests. */
public final class CurtainGeometry {
  private CurtainGeometry() {}

  public enum Side {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0);

    public final int offsetX;
    public final int offsetY;
    public final int offsetZ;

    Side(int offsetX, int offsetY, int offsetZ) {
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.offsetZ = offsetZ;
    }

    public boolean vertical() {
      return offsetY != 0;
    }
  }

  @FunctionalInterface
  public interface Heightmap {
    int heightAt(int x, int z);
  }

  @FunctionalInterface
  public interface FaceSink {
    void draw(int x1, int y1, int z1, int x2, int y2, int z2, Side side);
  }

  public static boolean needsCurtain(
      boolean withinDistance, boolean withinHeight, boolean chunkLoaded, boolean renderingReady) {
    return !(withinDistance && withinHeight && chunkLoaded && renderingReady);
  }

  // A missing column has no heightmap. Follow the last known terrain on its loaded side.
  public static void edge(
      int startX, int startZ, int sectionY, Side side, Heightmap heightmap, FaceSink face) {
    int dx = side.offsetX;
    int dz = side.offsetZ;
    int x = startX + (dx > 0 ? 15 : 0);
    int z = startZ + (dz > 0 ? 15 : 0);
    int stepX = Math.abs(dz);
    int stepZ = Math.abs(dx);
    int from = 0;
    int top = sectionY;

    for (int i = 0; i <= 16; i++) {
      int next =
          i == 16
              ? sectionY
              : Math.min(sectionY + 16, 1 + heightmap.heightAt(x + i * stepX, z + i * stepZ));
      if (next != top) {
        if (top > sectionY) {
          int planeX = x + Math.max(dx, 0);
          int planeZ = z + Math.max(dz, 0);
          face.draw(
              planeX + from * stepX,
              sectionY,
              planeZ + from * stepZ,
              planeX + i * stepX,
              top,
              planeZ + i * stepZ,
              side);
        }
        from = i;
        top = next;
      }
    }
  }

  public static void cap(
      int startX, int startZ, int planeY, Side side, Heightmap heightmap, FaceSink face) {
    for (int z = 0; z < 16; z++) {
      int from = -1;
      for (int x = 0; x <= 16; x++) {
        boolean covered =
            x < 16
                && heightmap.heightAt(startX + x, startZ + z)
                    >= planeY - (side == Side.DOWN ? 1 : 0);
        if (covered && from < 0) from = x;
        if (!covered && from >= 0) {
          face.draw(startX + from, planeY, startZ + z, startX + x, planeY, startZ + z + 1, side);
          from = -1;
        }
      }
    }
  }
}
