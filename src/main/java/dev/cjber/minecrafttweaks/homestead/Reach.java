package dev.cjber.minecrafttweaks.homestead;

public final class Reach {
   public static final int SPRINKLER_RADIUS = 4;
   public static final int SCARECROW_RADIUS = 6;
   public static final int SCARECROW_DOWN = 2;
   public static final int SCARECROW_UP = 3;

   private Reach() {
   }

   public static boolean sprinklerWaters(int dx, int dy, int dz) {
      return Math.abs(dx) <= 4 && Math.abs(dz) <= 4 && dy >= 0 && dy <= 2;
   }

   public static boolean scarecrowWatches(int dx, int dy, int dz) {
      return Math.abs(dx) <= 6 && Math.abs(dz) <= 6 && dy >= -2 && dy <= 3;
   }
}
