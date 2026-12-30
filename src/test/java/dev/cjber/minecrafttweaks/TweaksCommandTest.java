package dev.cjber.minecrafttweaks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.cjber.minecrafttweaks.config.TweaksConfig.Feature;
import org.junit.jupiter.api.Test;

final class TweaksCommandTest {
  @Test
  void glassesOnFabricWithoutAccessorySlotNamesTrinkets() {
    //? if <1.21.11 {
    assertEquals(
        "glasses unavailable (needs Trinkets, setting on)",
        TweaksCommand.describe(Feature.GLASSES, true, false, true));
    //?} else {
    /*assertEquals(
        "glasses unavailable (needs Trinkets Updated, setting on)",
        TweaksCommand.describe(Feature.GLASSES, true, false, true));
    *///?}
  }

  @Test
  void glassesOnCuriosWithoutAccessorySlotKeepsSettingOff() {
    assertEquals(
        "glasses unavailable (needs Curios, setting off)",
        TweaksCommand.describe(Feature.GLASSES, false, false, false));
  }

  @Test
  void glassesWithAccessorySlotReportOnlyTheSetting() {
    assertEquals("glasses on", TweaksCommand.describe(Feature.GLASSES, true, true, true));
    assertEquals("glasses on", TweaksCommand.describe(Feature.GLASSES, true, true, false));
  }

  @Test
  void otherFeaturesIgnoreTheAccessorySlot() {
    assertEquals("sprinkler on", TweaksCommand.describe(Feature.SPRINKLER, true, false, true));
    assertEquals("sprinkler on", TweaksCommand.describe(Feature.SPRINKLER, true, false, false));
  }
}
