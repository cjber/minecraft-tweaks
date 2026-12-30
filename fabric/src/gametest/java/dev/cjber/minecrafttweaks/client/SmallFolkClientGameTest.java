//? if >=26.3 {
/*package dev.cjber.minecrafttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

/^* Picks a size as a player does, with the key and a button, then dies and rejoins with it. ^/
public final class SmallFolkClientGameTest implements FabricClientGameTest {
  @Override
  public void runTest(ClientGameTestContext context) {
    TestWorldSave save;
    try (TestSingleplayerContext world = context.worldBuilder().create()) {
      save = world.getWorldSave();
      world.getConnection().waitForChunksRender();
      context.getInput().pressKey(InputConstants.KEY_J);
      context.waitForScreen(SmallFolkScreen.class);
      context.waitTicks(5);
      context.takeScreenshot("small-folk-picker");
      context.clickScreenButton("gui.minecrafttweaks.small_folk.goblin");
      waitForGoblin(context);
      world.getServer().runCommand("gamerule immediate_respawn true");
      world.getServer().runCommand("kill @a");
      context.waitFor(client -> !client.player.isAlive());
      context.waitFor(client -> client.player.isAlive());
      waitForGoblin(context);
    }
    try (TestSingleplayerContext world = save.open()) {
      waitForGoblin(context);
    }
  }

  private static void waitForGoblin(ClientGameTestContext context) {
    context.waitFor(
        client -> client.player != null && Math.abs(client.player.getBbHeight() - 0.9F) < 0.001F);
  }
}
*///?}
