//? if >=26.3 {
/*package dev.cjber.minecrafttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.player.LocalPlayer;

/^* Picks a size as a player does, with the key and a button, then sees it follow the switch, a death and a rejoin. ^/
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
      waitForHeight(context, 0.9F);
      world.getServer().runCommand("tweaks small_folk off");
      waitForHeight(context, 1.8F);
      world.getServer().runCommand("tweaks small_folk on");
      waitForHeight(context, 0.9F);
      world.getServer().runCommand("gamerule immediate_respawn true");
      LocalPlayer before = context.computeOnClient(client -> client.player);
      world.getServer().runCommand("kill @a");
      context.waitFor(client -> client.player != null && client.player != before);
      waitForHeight(context, 0.9F);
    }
    try (TestSingleplayerContext world = save.open()) {
      world.getConnection().waitForChunksRender();
      waitForHeight(context, 0.9F);
    }
  }

  private static void waitForHeight(ClientGameTestContext context, float height) {
    context.waitFor(
        client ->
            client.player != null
                && Math.abs(client.player.getBbHeight() - height) < 0.001F);
  }
}
*///?}
