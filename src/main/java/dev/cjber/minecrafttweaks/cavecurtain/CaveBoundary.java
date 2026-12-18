package dev.cjber.minecrafttweaks.cavecurtain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class CaveBoundary {
   private CaveBoundary() {
   }

   public static boolean underground(Level world, BlockPos eye) {
      if (!world.dimensionType().hasSkyLight()) {
         return false;
      }

      LevelChunk chunk = world.getChunkSource().getChunk(eye.getX() >> 4, eye.getZ() >> 4, false);
      if (chunk == null) {
         return false;
      }

      int top = chunk.getHeight(Types.MOTION_BLOCKING, eye.getX(), eye.getZ());
      MutableBlockPos block = eye.mutable();

      for (int y = eye.getY() + 1; y <= top; y++) {
         block.setY(y);
         if (
            //? if <1.21.11 {
            chunk.getBlockState(block).isSolidRender(world, block)
            //?} else {
            /*chunk.getBlockState(block).isSolidRender()
            *///?}
         ) {
            return true;
         }
      }

      return false;
   }

   private static CurtainGeometry.Side sideOf(Direction side) {
      return switch (side) {
         case DOWN -> CurtainGeometry.Side.DOWN;
         case UP -> CurtainGeometry.Side.UP;
         case NORTH -> CurtainGeometry.Side.NORTH;
         case SOUTH -> CurtainGeometry.Side.SOUTH;
         case WEST -> CurtainGeometry.Side.WEST;
         case EAST -> CurtainGeometry.Side.EAST;
         default -> throw new IllegalArgumentException("Unknown side " + side);
      };
   }

   public static void edge(LevelChunk chunk, int sectionY, Direction side, CaveBoundary.Face face) {
      CurtainGeometry.edge(
         chunk.getPos().getMinBlockX(),
         chunk.getPos().getMinBlockZ(),
         sectionY,
         sideOf(side),
         (x, z) -> chunk.getHeight(Types.MOTION_BLOCKING, x & 15, z & 15),
         face::draw
      );
   }

   public static void cap(LevelChunk chunk, int planeY, Direction side, CaveBoundary.Face face) {
      CurtainGeometry.cap(
         chunk.getPos().getMinBlockX(),
         chunk.getPos().getMinBlockZ(),
         planeY,
         sideOf(side),
         (x, z) -> chunk.getHeight(Types.MOTION_BLOCKING, x & 15, z & 15),
         face::draw
      );
   }

   @FunctionalInterface
   public interface Face {
      void draw(int var1, int var2, int var3, int var4, int var5, int var6, CurtainGeometry.Side var7);
   }
}
