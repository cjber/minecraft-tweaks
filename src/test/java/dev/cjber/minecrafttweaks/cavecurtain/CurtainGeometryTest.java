package dev.cjber.minecrafttweaks.cavecurtain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

final class CurtainGeometryTest {
  private record Face(int x1, int y1, int z1, int x2, int y2, int z2, CurtainGeometry.Side side) {}

  @Test
  void eastEdgeFollowsRoofedColumnsAndClipsAtSectionTop() {
    int sectionY = 10;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.edge(
        0,
        0,
        sectionY,
        CurtainGeometry.Side.EAST,
        (x, z) -> x == 15 && z >= 3 && z <= 5 ? sectionY + 2 : sectionY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(List.of(new Face(16, 10, 3, 16, 13, 6, CurtainGeometry.Side.EAST)), faces);
  }

  @Test
  void westEdgeDrawsAtChunkWestPlane() {
    int sectionY = 10;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.edge(
        32,
        0,
        sectionY,
        CurtainGeometry.Side.WEST,
        (x, z) -> x == 32 && z == 5 ? sectionY + 4 : sectionY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(List.of(new Face(32, 10, 5, 32, 15, 6, CurtainGeometry.Side.WEST)), faces);
  }

  @Test
  void northEdgeDrawsAtChunkNorthPlane() {
    int sectionY = 10;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.edge(
        0,
        16,
        sectionY,
        CurtainGeometry.Side.NORTH,
        (x, z) -> z == 16 && x == 5 ? sectionY + 4 : sectionY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(List.of(new Face(5, 10, 16, 6, 15, 16, CurtainGeometry.Side.NORTH)), faces);
  }

  @Test
  void southEdgeDrawsAtChunkSouthPlane() {
    int sectionY = 10;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.edge(
        0,
        0,
        sectionY,
        CurtainGeometry.Side.SOUTH,
        (x, z) -> z == 15 && x == 5 ? sectionY + 4 : sectionY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(List.of(new Face(5, 10, 16, 6, 15, 16, CurtainGeometry.Side.SOUTH)), faces);
  }

  @Test
  void terrainAboveSectionDoesNotDraw() {
    int sectionY = 10;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.edge(
        0,
        0,
        sectionY,
        CurtainGeometry.Side.EAST,
        (x, z) -> sectionY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertTrue(faces.isEmpty());
  }

  @Test
  void capDrawsOnlyCoveredRuns() {
    int planeY = 20;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.cap(
        0,
        0,
        planeY,
        CurtainGeometry.Side.UP,
        (x, z) -> z == 3 && x >= 2 && x <= 4 ? planeY : planeY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(List.of(new Face(2, 20, 3, 5, 20, 4, CurtainGeometry.Side.UP)), faces);
  }

  @Test
  void capDrawsTwoRunsWhenRoofHasHole() {
    int planeY = 20;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.cap(
        0,
        0,
        planeY,
        CurtainGeometry.Side.UP,
        (x, z) -> z == 0 && (x == 1 || x == 3) ? planeY : planeY - 1,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(
        List.of(
            new Face(1, 20, 0, 2, 20, 1, CurtainGeometry.Side.UP),
            new Face(3, 20, 0, 4, 20, 1, CurtainGeometry.Side.UP)),
        faces);
  }

  @Test
  void downCapUsesInclusiveBelowPlaneThreshold() {
    int planeY = 20;
    List<Face> faces = new ArrayList<>();
    CurtainGeometry.cap(
        0,
        0,
        planeY,
        CurtainGeometry.Side.DOWN,
        (x, z) -> z == 2 && x == 0 ? planeY - 1 : planeY - 2,
        (x1, y1, z1, x2, y2, z2, side) -> faces.add(new Face(x1, y1, z1, x2, y2, z2, side)));
    assertEquals(List.of(new Face(0, 20, 2, 1, 20, 3, CurtainGeometry.Side.DOWN)), faces);
  }

  @Test
  void needsCurtainOnlySkipsReadyLoadedInRangeNeighbours() {
    assertFalse(CurtainGeometry.needsCurtain(true, true, true, true));
    assertTrue(CurtainGeometry.needsCurtain(false, true, true, true));
    assertTrue(CurtainGeometry.needsCurtain(true, false, true, true));
    assertTrue(CurtainGeometry.needsCurtain(true, true, false, true));
    assertTrue(CurtainGeometry.needsCurtain(true, true, true, false));
    assertTrue(CurtainGeometry.needsCurtain(false, false, false, false));
  }
}
