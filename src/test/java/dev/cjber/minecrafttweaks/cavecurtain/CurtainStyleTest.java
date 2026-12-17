package dev.cjber.minecrafttweaks.cavecurtain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

final class CurtainStyleTest {
  @Test
  void fullFadeAndOpacityKeepColourAndOpaqueAlpha() {
    assertEquals(0xff101014, CurtainStyle.argb(0x101014, 255, 1.0F));
  }

  @Test
  void alphaScalesWithFadeAndClamps() {
    assertEquals(0, CurtainStyle.alpha(255, 0.0F));
    assertEquals(51, CurtainStyle.alpha(255, 0.2F));
    assertEquals(128, CurtainStyle.alpha(200, 0.64F));
    assertEquals(255, CurtainStyle.alpha(300, 2.0F));
    assertEquals(0, CurtainStyle.alpha(-5, 1.0F));
    assertEquals(0, CurtainStyle.alpha(255, -1.0F));
  }

  @Test
  void argbMasksColourChannels() {
    assertEquals(0x00ffffff, CurtainStyle.argb(0xffffff, 0, 1.0F));
    assertEquals(0x80abcdef, CurtainStyle.argb(0xabcdef, 255, 128.0F / 255.0F));
    assertEquals(0xffabcdef, CurtainStyle.argb(0x1abcdef, 255, 1.0F));
  }
}
