package dev.cjber.minecrafttweaks.gametest;

import dev.cjber.minecrafttweaks.cavecurtain.CaveBoundary;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;

final class CaveCurtainTests {
  private CaveCurtainTests() {}

  public static void coverControlsCamera(GameTestHelper test) {
    TestSupport.openSky(test, new BlockPos(3, 2, 3));
    BlockPos eye = test.absolutePos(new BlockPos(3, 2, 3));
    test.assertTrue(!CaveBoundary.underground(test.getLevel(), eye), "An open shaft shows sky");
    test.getLevel().setBlockAndUpdate(eye.above(2), Blocks.STONE.defaultBlockState());
    test.assertTrue(CaveBoundary.underground(test.getLevel(), eye), "Stone covers the camera");
    test.getLevel().removeBlock(eye.above(2), false);
    test.assertTrue(!CaveBoundary.underground(test.getLevel(), eye), "Removing cover restores sky");
    test.getLevel().setBlockAndUpdate(eye.above(2), Blocks.GLASS.defaultBlockState());
    test.assertTrue(!CaveBoundary.underground(test.getLevel(), eye), "Glass keeps the view open");
    test.getLevel().removeBlock(eye.above(2), false);
    test.getLevel().setBlockAndUpdate(eye.above(2), Blocks.OAK_LEAVES.defaultBlockState());
    test.assertTrue(
        !CaveBoundary.underground(test.getLevel(), eye), "Leaves are not an opaque roof");
    test.getLevel().removeBlock(eye.above(2), false);
    test.succeed();
  }

  public static void effectFollowsCameraAndNeedsSkylight(GameTestHelper test) {
    TestSupport.openSky(test, new BlockPos(3, 2, 3));
    TestSupport.openSky(test, new BlockPos(6, 2, 3));
    BlockPos covered = test.absolutePos(new BlockPos(3, 2, 3));
    BlockPos open = test.absolutePos(new BlockPos(6, 2, 3));
    test.getLevel().setBlockAndUpdate(covered.above(2), Blocks.STONE.defaultBlockState());
    test.assertTrue(
        CaveBoundary.underground(test.getLevel(), covered), "Covered camera is underground");
    test.assertTrue(
        !CaveBoundary.underground(test.getLevel(), open),
        "Moving the camera into the open shows sky");
    ServerLevel nether = test.getLevel().getServer().getLevel(Level.NETHER);
    if (nether != null) {
      test.assertTrue(
          !CaveBoundary.underground(nether, new BlockPos(0, 64, 0)),
          "A dimension without skylight never shows a curtain");
    }
    test.getLevel().removeBlock(covered.above(2), false);
    test.succeed();
  }

  public static void edgeFollowsTerrain(GameTestHelper test) {
    LevelChunk chunk = test.getLevel().getChunkAt(test.absolutePos(BlockPos.ZERO));
    int x = chunk.getPos().getMaxBlockX();
    int z = chunk.getPos().getMinBlockZ();
    int y = TestSupport.maxBuildHeight(test.getLevel()) - 32;
    for (int i = 3; i <= 5; i++) {
      test.getLevel()
          .setBlockAndUpdate(new BlockPos(x, y + 2, z + i), Blocks.STONE.defaultBlockState());
    }
    List<List<Integer>> faces = new ArrayList<>();
    CaveBoundary.edge(
        chunk,
        y,
        Direction.EAST,
        (x1, bottom, z1, x2, top, z2, side) -> faces.add(List.of(x1, z1, x2, z2, bottom, top)));
    test.assertTrue(
        faces.equals(List.of(List.of(x + 1, z + 3, x + 1, z + 6, y, y + 3))),
        "The curtain covers only the three roofed columns at the east edge: " + faces);
    faces.clear();
    CaveBoundary.cap(
        chunk,
        y + 2,
        Direction.UP,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(List.of(x1, y1, z1, x2, y2, z2)));
    test.assertTrue(
        faces.size() == 3 && faces.get(0).equals(List.of(x, y + 2, z + 3, x + 1, y + 2, z + 4)),
        "A missing roof section masks only covered columns: " + faces);
    for (int i = 3; i <= 5; i++) {
      test.getLevel().removeBlock(new BlockPos(x, y + 2, z + i), false);
    }
    test.succeed();
  }

  public static void edgeCoversSteppedTerrainAtEveryHeight(GameTestHelper test) {
    LevelChunk chunk = test.getLevel().getChunkAt(test.absolutePos(BlockPos.ZERO));
    int x = chunk.getPos().getMinBlockX();
    int z = chunk.getPos().getMinBlockZ();
    int y = TestSupport.maxBuildHeight(test.getLevel()) - 32;
    test.getLevel()
        .setBlockAndUpdate(new BlockPos(x, y + 1, z + 2), Blocks.STONE.defaultBlockState());
    test.getLevel()
        .setBlockAndUpdate(new BlockPos(x, y + 4, z + 6), Blocks.STONE.defaultBlockState());
    List<List<Integer>> faces = new ArrayList<>();
    CaveBoundary.edge(
        chunk,
        y,
        Direction.WEST,
        (x1, bottom, z1, x2, top, z2, side) -> faces.add(List.of(x1, z1, x2, z2, bottom, top)));
    test.assertTrue(
        faces.equals(
            List.of(List.of(x, z + 2, x, z + 3, y, y + 2), List.of(x, z + 6, x, z + 7, y, y + 5))),
        "A stepped cave edge follows each terrain height: " + faces);
    test.getLevel().removeBlock(new BlockPos(x, y + 1, z + 2), false);
    test.getLevel().removeBlock(new BlockPos(x, y + 4, z + 6), false);
    test.succeed();
  }
}
