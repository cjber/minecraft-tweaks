package dev.cjber.minecrafttweaks.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import dev.cjber.minecrafttweaks.config.TweaksConfig.Feature;
import org.junit.jupiter.api.Test;

class TweaksConfigTest {
  @Test
  void defaultsSwitchEverythingOn() {
    TweaksConfig config = new TweaksConfig();
    for (Feature feature : Feature.values()) assertTrue(config.isEnabled(feature));
    assertTrue(config.farmlandProtectsFromMobs);
    assertTrue(config.glassesCureBlindness);
    assertFalse(config.farmlandFeatherFallingOnly);
    assertTrue(config.caveCurtain.isEnabled());
  }

  @Test
  void roundTripsEverySetting() {
    TweaksConfig config = new TweaksConfig();
    for (Feature feature : Feature.values()) config.setEnabled(feature, false);
    config.farmlandProtectsFromMobs = false;
    config.farmlandFeatherFallingOnly = true;
    config.glassesCureBlindness = false;
    config.caveCurtain.setEnabled(false);
    //? if >=1.21 {
    config.smallFolkOneChoice = true;
    config.dwarfScale = 0.8;
    config.goblinScale = 0.4;
    //?}
    TweaksConfig read = TweaksConfig.fromJsonString(config.toJsonString());
    assertEquals(config.toJsonString(), read.toJsonString());
  }

  @Test
  void brokenTextThrowsReadableReason() {
    for (String text :
        new String[] {
          "",
          "{\"farmland\" {\"enabled\": false}}",
          "{\"farmland\": {\"enabled\": flase}}",
          "{\"cave_curtain\": {\"color\": \"\\uZZZZ\"}}",
          "{\"farmland\": {\"enabled\": false}} {}"
        }) {
      String reason = reason(text);
      assertTrue(reason.matches("invalid JSON at line 1 column \\d+ path \\S+"), reason);
    }
    assertEquals("expected a JSON object", reason("[1, 2]"));
  }

  @Test
  void wrongTypesKeepTheirDefault() {
    TweaksConfig config =
        TweaksConfig.fromJsonString(
            "{\"double_doors\": {\"enabled\": \"no\"}, \"farmland\": {\"enabled\": false},"
                + " \"tnt_witness\": 3}");
    assertTrue(config.doubleDoors);
    assertFalse(config.farmland);
    assertTrue(config.tntWitness);
  }

  @Test
  void glassesSectionReadsBothSettings() {
    TweaksConfig config =
        TweaksConfig.fromJsonString(
            "{\"glasses\": {\"enabled\": false, \"cure_blindness\": false}}");
    assertFalse(config.glasses);
    assertFalse(config.glassesCureBlindness);
  }

  //? if >=1.21 {
  @Test
  void smallFolkScalesOutsideTheirRangeKeepTheirDefault() {
    TweaksConfig config =
        TweaksConfig.fromJsonString(
            "{\"small_folk\": {\"one_choice\": true, \"dwarf_scale\": 3, \"goblin_scale\": 0.3}}");
    assertTrue(config.smallFolk);
    assertTrue(config.smallFolkOneChoice);
    assertEquals(0.75, config.dwarfScale);
    assertEquals(0.3, config.goblinScale);
    config = TweaksConfig.fromJsonString("{\"small_folk\": {\"dwarf_scale\": 0.2, \"goblin_scale\": \"tiny\"}}");
    assertEquals(0.75, config.dwarfScale);
    assertEquals(0.5, config.goblinScale);
  }
  //?} else {
  /*@Test
  void smallFolkIsAbsentWithoutTheScaleAttribute() {
    assertFalse(new TweaksConfig().toJsonString().contains("small_folk"));
  }
  *///?}

  private static String reason(String text) {
    return assertThrows(JsonParseException.class, () -> TweaksConfig.fromJsonString(text))
        .getMessage();
  }
}
