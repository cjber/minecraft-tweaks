package dev.cjber.minecrafttweaks.homestead;

/** How far each homestead block reaches, free of game types so it can be unit tested. */
public final class Reach {
  /** Farmland up to this many blocks away on each horizontal axis counts as watered. */
  public static final int SPRINKLER_RADIUS = 4;

  /** Crops up to this many blocks away on each horizontal axis are watched by a scarecrow. */
  public static final int SCARECROW_RADIUS = 6;

  /** Scarecrow reach below and above its own block, so a sunken or raised bed is still covered. */
  public static final int SCARECROW_DOWN = 2;

  public static final int SCARECROW_UP = 3;

  private Reach() {}

  /**
   * True when a sprinkler at the given offset from a farmland block waters it. Offsets are the
   * sprinkler position minus the farmland position. The sprinkler stands level with the crops, one
   * block above the farmland, or on a block above that.
   */
  public static boolean sprinklerWaters(int dx, int dy, int dz) {
    return Math.abs(dx) <= SPRINKLER_RADIUS
        && Math.abs(dz) <= SPRINKLER_RADIUS
        && dy >= 0
        && dy <= 2;
  }

  /** True when a crop at the given offset from a scarecrow is watched by it. */
  public static boolean scarecrowWatches(int dx, int dy, int dz) {
    return Math.abs(dx) <= SCARECROW_RADIUS
        && Math.abs(dz) <= SCARECROW_RADIUS
        && dy >= -SCARECROW_DOWN
        && dy <= SCARECROW_UP;
  }
}
