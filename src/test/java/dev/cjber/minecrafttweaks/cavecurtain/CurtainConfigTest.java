package dev.cjber.minecrafttweaks.cavecurtain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.Test;

final class CurtainConfigTest {
  @Test
  void defaultsMatchDocumentedValues() {
    CurtainConfig config = new CurtainConfig();
    assertTrue(config.isEnabled());
    assertEquals(0x101014, config.getColor());
    assertEquals("#101014", config.colorHex());
    assertEquals(255, config.getOpacity());
    assertEquals(4, config.getFadeTicks());
  }

  @Test
  void toggleFlipsEnabled() {
    CurtainConfig config = new CurtainConfig();
    assertFalse(config.toggle());
    assertFalse(config.isEnabled());
    assertTrue(config.toggle());
    assertTrue(config.isEnabled());
  }

  @Test
  void parsesColoursWithOrWithoutHash() {
    assertEquals(0x1b2a44, CurtainConfig.parseColor("#1b2a44"));
    assertEquals(0x1b2a44, CurtainConfig.parseColor("1B2A44"));
    assertNull(CurtainConfig.parseColor(null));
    assertNull(CurtainConfig.parseColor("#12345"));
    assertNull(CurtainConfig.parseColor("#1234567"));
    assertNull(CurtainConfig.parseColor("#12g456"));
    assertNull(CurtainConfig.parseColor(""));
  }

  @Test
  void setColorHexRejectsInvalidValues() {
    CurtainConfig config = new CurtainConfig();
    assertTrue(config.setColorHex("#2b1b3a"));
    assertEquals(0x2b1b3a, config.getColor());
    assertFalse(config.setColorHex("nope"));
    assertEquals(0x2b1b3a, config.getColor());
  }

  @Test
  void clampsOpacityAndFade() {
    CurtainConfig config = new CurtainConfig();
    config.setOpacity(-10);
    assertEquals(0, config.getOpacity());
    config.setOpacity(900);
    assertEquals(255, config.getOpacity());
    config.setFadeTicks(-1);
    assertEquals(0, config.getFadeTicks());
    config.setFadeTicks(1000);
    assertEquals(CurtainConfig.MAX_FADE_TICKS, config.getFadeTicks());
    config =
        CurtainConfig.fromJsonString("{\"opacity\": 1e9999999999, \"fade_ticks\": -1e9999999999}");
    assertEquals(255, config.getOpacity());
    assertEquals(0, config.getFadeTicks());
  }

  @Test
  void resetRestoresDefaults() {
    CurtainConfig config = new CurtainConfig();
    config.setEnabled(false);
    config.setColorHex("#ffffff");
    config.setOpacity(20);
    config.setFadeTicks(30);
    config.reset();
    assertTrue(config.isEnabled());
    assertEquals(0x101014, config.getColor());
    assertEquals(255, config.getOpacity());
    assertEquals(4, config.getFadeTicks());
  }

  @Test
  void jsonRoundTripsEverySetting() {
    CurtainConfig config = new CurtainConfig();
    config.setEnabled(false);
    config.setColorHex("#2b1b3a");
    config.setOpacity(190);
    config.setFadeTicks(10);
    CurtainConfig loaded = CurtainConfig.fromJson(config.toJson());
    assertFalse(loaded.isEnabled());
    assertEquals(0x2b1b3a, loaded.getColor());
    assertEquals(190, loaded.getOpacity());
    assertEquals(10, loaded.getFadeTicks());
  }

  @Test
  void invalidFieldsFallBackOrClamp() {
    CurtainConfig loaded =
        CurtainConfig.fromJsonString(
            "{\"enabled\":false,\"color\":\"bad\",\"opacity\":900,\"fade_ticks\":-4}");
    assertFalse(loaded.isEnabled());
    assertEquals(CurtainConfig.DEFAULT_COLOR, loaded.getColor());
    assertEquals(255, loaded.getOpacity());
    assertEquals(0, loaded.getFadeTicks());
  }

  @Test
  void malformedJsonThrowsAndMistypedFieldsUseDefaults() {
    assertThrows(JsonParseException.class, () -> CurtainConfig.fromJsonString("not json"));
    assertThrows(JsonParseException.class, () -> CurtainConfig.fromJsonString("[]"));
    CurtainConfig mistyped =
        CurtainConfig.fromJsonString(
            "{\"enabled\":\"no\",\"color\":12,\"opacity\":\"200\",\"fade_ticks\":\"3\"}");
    assertTrue(mistyped.isEnabled());
    assertEquals(CurtainConfig.DEFAULT_COLOR, mistyped.getColor());
    assertEquals(255, mistyped.getOpacity());
    assertEquals(CurtainConfig.DEFAULT_FADE_TICKS, mistyped.getFadeTicks());
  }

  @Test
  void unknownFieldsAreIgnored() {
    CurtainConfig loaded =
        CurtainConfig.fromJsonString("{\"colour\":\"#ffffff\",\"extra\":true,\"opacity\":120}");
    assertEquals(CurtainConfig.DEFAULT_COLOR, loaded.getColor());
    assertEquals(120, loaded.getOpacity());
  }
}
