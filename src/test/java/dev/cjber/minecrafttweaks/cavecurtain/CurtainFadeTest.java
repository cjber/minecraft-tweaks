package dev.cjber.minecrafttweaks.cavecurtain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class CurtainFadeTest {
  @Test
  void startsInactive() {
    CurtainFade fade = new CurtainFade();
    assertFalse(fade.active());
    assertEquals(0.0F, fade.factor(4));
  }

  @Test
  void fadesInOverConfiguredTicks() {
    CurtainFade fade = new CurtainFade();
    fade.update(true, 4);
    assertTrue(fade.active());
    assertEquals(0.25F, fade.factor(4));
    fade.update(true, 4);
    assertEquals(0.5F, fade.factor(4));
    fade.update(true, 4);
    assertEquals(0.75F, fade.factor(4));
    fade.update(true, 4);
    assertEquals(1.0F, fade.factor(4));
    fade.update(true, 4);
    assertEquals(1.0F, fade.factor(4));
  }

  @Test
  void zeroFadeShowsImmediately() {
    CurtainFade fade = new CurtainFade();
    fade.update(true, 0);
    assertEquals(1.0F, fade.factor(0));
  }

  @Test
  void leavingCoverResetsFade() {
    CurtainFade fade = new CurtainFade();
    fade.update(true, 4);
    fade.update(true, 4);
    assertEquals(0.5F, fade.factor(4));
    fade.update(false, 4);
    assertFalse(fade.active());
    assertEquals(0.0F, fade.factor(4));
    fade.update(true, 4);
    assertEquals(0.25F, fade.factor(4));
  }

  @Test
  void reducingFadeTicksCapsFactorAtOne() {
    CurtainFade fade = new CurtainFade();
    fade.update(true, 20);
    assertEquals(0.25F, fade.factor(4));
    fade.update(true, 20);
    fade.update(true, 20);
    fade.update(true, 20);
    assertEquals(1.0F, fade.factor(4));
  }
}
