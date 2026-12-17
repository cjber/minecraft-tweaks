package dev.cjber.minecrafttweaks.cavecurtain;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class CaveBoundary {
  private CaveBoundary() {}

  public static boolean underground(World world, BlockPos eye) {
    if (!world.getDimension().hasSkyLight()) return false;
    WorldChunk chunk =
        world.getChunkManager().getWorldChunk(eye.getX() >> 4, eye.getZ() >> 4, false);
    if (chunk == null) return false;

    int top = chunk.sampleHeightmap(Heightmap.Type.MOTION_BLOCKING, eye.getX(), eye.getZ());
    BlockPos.Mutable block = eye.mutableCopy();
    for (int y = eye.getY() + 1; y <= top; y++) {
      block.setY(y);
      if (chunk.getBlockState(block).isOpaqueFullCube(world, block)) return true;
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

  public static void edge(WorldChunk chunk, int sectionY, Direction side, Face face) {
    CurtainGeometry.edge(
        chunk.getPos().getStartX(),
        chunk.getPos().getStartZ(),
        sectionY,
        sideOf(side),
        (x, z) -> chunk.sampleHeightmap(Heightmap.Type.MOTION_BLOCKING, x & 15, z & 15),
        face::draw);
  }

  public static void cap(WorldChunk chunk, int planeY, Direction side, Face face) {
    CurtainGeometry.cap(
        chunk.getPos().getStartX(),
        chunk.getPos().getStartZ(),
        planeY,
        sideOf(side),
        (x, z) -> chunk.sampleHeightmap(Heightmap.Type.MOTION_BLOCKING, x & 15, z & 15),
        face::draw);
  }
}
