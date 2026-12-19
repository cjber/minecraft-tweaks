package dev.cjber.minecrafttweaks.cavecurtain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public final class CaveBoundary {
  private CaveBoundary() {}

  public static boolean underground(Level world, BlockPos eye) {
    if (!world.dimensionType().hasSkyLight()) return false;
    LevelChunk chunk = world.getChunkSource().getChunk(eye.getX() >> 4, eye.getZ() >> 4, false);
    if (chunk == null) return false;

    int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, eye.getX(), eye.getZ());
    BlockPos.MutableBlockPos block = eye.mutable();
    for (int y = eye.getY() + 1; y <= top; y++) {
      block.setY(y);
      //? if <1.21.11 {
      if (chunk.getBlockState(block).isSolidRender(world, block)) return true;
      //?} else {
      /*if (chunk.getBlockState(block).isSolidRender()) return true;
      *///?}
    }
    return false;
  }

  @FunctionalInterface
  public interface Face {
    void draw(int x1, int y1, int z1, int x2, int y2, int z2, CurtainGeometry.Side side);
  }

  private static CurtainGeometry.Side sideOf(Direction side) {
    return switch (side) {
      case DOWN -> CurtainGeometry.Side.DOWN;
      case UP -> CurtainGeometry.Side.UP;
      case NORTH -> CurtainGeometry.Side.NORTH;
      case SOUTH -> CurtainGeometry.Side.SOUTH;
      case WEST -> CurtainGeometry.Side.WEST;
      case EAST -> CurtainGeometry.Side.EAST;
    };
  }

  public static void edge(LevelChunk chunk, int sectionY, Direction side, Face face) {
    CurtainGeometry.edge(
        chunk.getPos().getMinBlockX(),
        chunk.getPos().getMinBlockZ(),
        sectionY,
        sideOf(side),
        (x, z) -> chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15),
        face::draw);
  }

  public static void cap(LevelChunk chunk, int planeY, Direction side, Face face) {
    CurtainGeometry.cap(
        chunk.getPos().getMinBlockX(),
        chunk.getPos().getMinBlockZ(),
        planeY,
        sideOf(side),
        (x, z) -> chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15),
        face::draw);
  }
}
