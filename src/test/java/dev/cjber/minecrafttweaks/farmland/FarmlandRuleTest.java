package dev.cjber.minecrafttweaks.farmland;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FarmlandRuleTest {
  @Test
  void offNeverProtects() {
    assertFalse(FarmlandRule.protects(false, true, false, true, true));
  }

  @Test
  void protectsPlayersAndMobsByDefault() {
    assertTrue(FarmlandRule.protects(true, true, false, true, false));
    assertTrue(FarmlandRule.protects(true, true, false, false, false));
  }

  @Test
  void mobsCanBeLeftToTrample() {
    assertFalse(FarmlandRule.protects(true, false, false, false, false));
    assertTrue(FarmlandRule.protects(true, false, false, true, false));
  }

  @Test
  void featherFallingOnlyNeedsTheEnchantment() {
    assertFalse(FarmlandRule.protects(true, true, true, true, false));
    assertTrue(FarmlandRule.protects(true, true, true, true, true));
  }
}
