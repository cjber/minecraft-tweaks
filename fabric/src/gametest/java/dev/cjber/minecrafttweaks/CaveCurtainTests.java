package dev.cjber.minecrafttweaks;

import dev.cjber.minecrafttweaks.cavecurtain.CaveBoundary;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class CaveCurtainTests implements FabricGameTest {
  @GameTest(templateName = EMPTY_STRUCTURE)
  public void coverControlsCamera(TestContext test) {
    BlockPos eye = test.getAbsolutePos(new BlockPos(3, 2, 3));
    test.assertTrue(!CaveBoundary.underground(test.getWorld(), eye), "An open shaft shows sky");
    test.getWorld().setBlockState(eye.up(2), Blocks.STONE.getDefaultState());
    test.assertTrue(CaveBoundary.underground(test.getWorld(), eye), "Stone covers the camera");
    test.getWorld().removeBlock(eye.up(2), false);
    test.assertTrue(!CaveBoundary.underground(test.getWorld(), eye), "Removing cover restores sky");
    test.getWorld().setBlockState(eye.up(2), Blocks.GLASS.getDefaultState());
    test.assertTrue(!CaveBoundary.underground(test.getWorld(), eye), "Glass keeps the view open");
    test.getWorld().removeBlock(eye.up(2), false);
    test.getWorld().setBlockState(eye.up(2), Blocks.OAK_LEAVES.getDefaultState());
    test.assertTrue(
        !CaveBoundary.underground(test.getWorld(), eye), "Leaves are not an opaque roof");
    test.getWorld().removeBlock(eye.up(2), false);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void effectFollowsCameraAndNeedsSkylight(TestContext test) {
    BlockPos covered = test.getAbsolutePos(new BlockPos(3, 2, 3));
    BlockPos open = test.getAbsolutePos(new BlockPos(6, 2, 3));
    test.getWorld().setBlockState(covered.up(2), Blocks.STONE.getDefaultState());
    test.assertTrue(
        CaveBoundary.underground(test.getWorld(), covered), "Covered camera is underground");
    test.assertTrue(
        !CaveBoundary.underground(test.getWorld(), open),
        "Moving the camera into the open shows sky");
    ServerWorld nether = test.getWorld().getServer().getWorld(World.NETHER);
    if (nether != null) {
      test.assertTrue(
          !CaveBoundary.underground(nether, new BlockPos(0, 64, 0)),
          "A dimension without skylight never shows a curtain");
    }
    test.getWorld().removeBlock(covered.up(2), false);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void edgeFollowsTerrain(TestContext test) {
    WorldChunk chunk = test.getWorld().getWorldChunk(test.getAbsolutePos(BlockPos.ORIGIN));
    int x = chunk.getPos().getEndX();
    int z = chunk.getPos().getStartZ();
    int y = test.getWorld().getTopY() - 32;
    for (int i = 3; i <= 5; i++) {
      test.getWorld().setBlockState(new BlockPos(x, y + 2, z + i), Blocks.STONE.getDefaultState());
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
        faces.size() == 3 && faces.getFirst().equals(List.of(x, y + 2, z + 3, x + 1, y + 2, z + 4)),
        "A missing roof section masks only covered columns: " + faces);
    for (int i = 3; i <= 5; i++) {
      test.getWorld().removeBlock(new BlockPos(x, y + 2, z + i), false);
    }
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void edgeCoversSteppedTerrainAtEveryHeight(TestContext test) {
    WorldChunk chunk = test.getWorld().getWorldChunk(test.getAbsolutePos(BlockPos.ORIGIN));
    int x = chunk.getPos().getStartX();
    int z = chunk.getPos().getStartZ();
    int y = test.getWorld().getTopY() - 32;
    test.getWorld().setBlockState(new BlockPos(x, y + 1, z + 2), Blocks.STONE.getDefaultState());
    test.getWorld().setBlockState(new BlockPos(x, y + 4, z + 6), Blocks.STONE.getDefaultState());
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
    test.getWorld().removeBlock(new BlockPos(x, y + 1, z + 2), false);
    test.getWorld().removeBlock(new BlockPos(x, y + 4, z + 6), false);
    test.complete();
  }
}
