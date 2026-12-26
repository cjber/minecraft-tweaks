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
    TweaksConfig read = TweaksConfig.fromJsonString(config.toJsonString());
    assertEquals(config.toJsonString(), read.toJsonString());
  }

  @Test
  void brokenTextThrowsReadableReason() {
    JsonParseException error =
        assertThrows(
            JsonParseException.class,
            () -> TweaksConfig.fromJsonString("{\"farmland\" {\"enabled\": false}}"));
    assertTrue(error.getMessage().contains("line 1 column"), error.getMessage());
    assertFalse(error.getMessage().contains("Exception"), error.getMessage());
    assertEquals(1, error.getMessage().lines().count());
    for (String text : new String[] {"", "[1, 2]"}) {
      error = assertThrows(JsonParseException.class, () -> TweaksConfig.fromJsonString(text));
      assertEquals("expected a JSON object", error.getMessage());
    }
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
}
