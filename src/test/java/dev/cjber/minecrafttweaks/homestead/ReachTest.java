package dev.cjber.minecrafttweaks.homestead;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReachTest {
  @Test
  void sprinklerWatersFarmlandWithinFourBlocks() {
    assertTrue(Reach.sprinklerWaters(0, 1, 0));
    assertTrue(Reach.sprinklerWaters(4, 1, -4));
    assertTrue(Reach.sprinklerWaters(-4, 0, 4));
    assertFalse(Reach.sprinklerWaters(5, 1, 0));
    assertFalse(Reach.sprinklerWaters(0, 1, -5));
  }

  @Test
  void sprinklerDoesNotWaterFarmlandAboveIt() {
    assertFalse(Reach.sprinklerWaters(0, -1, 0));
    assertFalse(Reach.sprinklerWaters(0, 3, 0));
  }

  @Test
  void scarecrowWatchesSixBlocksAcrossAndAFewUpAndDown() {
    assertTrue(Reach.scarecrowWatches(6, 0, -6));
    assertTrue(Reach.scarecrowWatches(0, -2, 0));
    assertTrue(Reach.scarecrowWatches(0, 3, 0));
    assertFalse(Reach.scarecrowWatches(7, 0, 0));
    assertFalse(Reach.scarecrowWatches(0, -3, 0));
    assertFalse(Reach.scarecrowWatches(0, 4, 0));
  }
}
