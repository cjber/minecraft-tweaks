package dev.cjber.minecrafttweaks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.mojang.brigadier.CommandDispatcher;
import dev.cjber.minecrafttweaks.config.TweaksConfig.Feature;
import net.minecraft.commands.CommandSourceStack;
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

  //? if >=1.21 {
  @Test
  void onlyOperatorsSetAnotherPlayersSize() {
    var dispatcher = new CommandDispatcher<CommandSourceStack>();
    SmallFolkCommand.register(dispatcher);
    var target = dispatcher.getRoot().getChild("smallfolk").getChild("goblin").getChild("player");
    assertSame(TweaksCommand.OPERATORS, target.getRequirement());
  }
  //?}

  @Test
  void otherFeaturesIgnoreTheAccessorySlot() {
    assertEquals("sprinkler on", TweaksCommand.describe(Feature.SPRINKLER, true, false, true));
    assertEquals("sprinkler on", TweaksCommand.describe(Feature.SPRINKLER, true, false, false));
  }
}
