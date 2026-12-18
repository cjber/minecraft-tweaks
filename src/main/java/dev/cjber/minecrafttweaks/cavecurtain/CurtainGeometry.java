package dev.cjber.minecrafttweaks.cavecurtain;

public final class CurtainGeometry {
  private CurtainGeometry() {}

  public static boolean needsCurtain(
      boolean withinDistance, boolean withinHeight, boolean chunkLoaded, boolean renderingReady) {
    return !withinDistance || !withinHeight || !chunkLoaded || !renderingReady;
  }

  public static void edge(
      int startX,
      int startZ,
      int sectionY,
      CurtainGeometry.Side side,
      CurtainGeometry.Heightmap heightmap,
      CurtainGeometry.FaceSink face) {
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
      int startX,
      int startZ,
      int planeY,
      CurtainGeometry.Side side,
      CurtainGeometry.Heightmap heightmap,
      CurtainGeometry.FaceSink face) {
    for (int z = 0; z < 16; z++) {
      int from = -1;

      for (int x = 0; x <= 16; x++) {
        boolean covered =
            x < 16
                && heightmap.heightAt(startX + x, startZ + z)
                    >= planeY - (side == CurtainGeometry.Side.DOWN ? 1 : 0);
        if (covered && from < 0) {
          from = x;
        }

        if (!covered && from >= 0) {
          face.draw(startX + from, planeY, startZ + z, startX + x, planeY, startZ + z + 1, side);
          from = -1;
        }
      }
    }
  }

  @FunctionalInterface
  public interface FaceSink {
    void draw(
        int var1, int var2, int var3, int var4, int var5, int var6, CurtainGeometry.Side var7);
  }

  @FunctionalInterface
  public interface Heightmap {
    int heightAt(int var1, int var2);
  }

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
  }
}
