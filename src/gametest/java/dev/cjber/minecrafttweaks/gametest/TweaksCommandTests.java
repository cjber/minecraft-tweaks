package dev.cjber.minecrafttweaks.gametest;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.gametest.framework.GameTestHelper;

final class TweaksCommandTests {
  private TweaksCommandTests() {}

  public static void commandSwitchesAFeature(GameTestHelper test) {
    var server = test.getLevel().getServer();
    var source = server.createCommandSourceStack().withSuppressedOutput();
    Switches.with(
        config -> {},
        () -> {
          server.getCommands().performPrefixedCommand(source, "tweaks double_doors off");
          test.assertFalse(ConfigFile.get().doubleDoors, "double_doors off");
          server.getCommands().performPrefixedCommand(source, "tweaks double_doors on");
          test.assertTrue(ConfigFile.get().doubleDoors, "double_doors on");
        });
    test.succeed();
  }
}
