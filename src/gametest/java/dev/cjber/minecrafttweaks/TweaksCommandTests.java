package dev.cjber.minecrafttweaks;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class TweaksCommandTests implements FabricGameTest {
  @GameTest(templateName = EMPTY_STRUCTURE)
  public void commandSwitchesAFeature(TestContext test) {
    var server = test.getWorld().getServer();
    var source = server.getCommandSource().withSilent();
    Switches.with(
        config -> {},
        () -> {
          server.getCommandManager().executeWithPrefix(source, "tweaks double_doors off");
          test.assertFalse(ConfigFile.get().doubleDoors, "double_doors off");
          server.getCommandManager().executeWithPrefix(source, "tweaks double_doors on");
          test.assertTrue(ConfigFile.get().doubleDoors, "double_doors on");
        });
    test.complete();
  }
}
