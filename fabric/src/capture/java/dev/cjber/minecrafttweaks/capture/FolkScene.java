package dev.cjber.minecrafttweaks.capture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/**
 * Small Folk at the cottage: the player opens the picker with its key, presses Goblin, and stands
 * on the garden path beside a villager of ordinary height.
 */
final class FolkScene {
  private FolkScene() {}

  static void stand(Minecraft client, BlockPos house) {
    CaptureClient.server(
        client,
        house,
        "time set 11200",
        "kill @e[type=!player,distance=..24]",
        "tp @a ~1.1 ~1 ~4.6 10 0",
        "summon villager ~2.3 ~1 ~4.3 {NoAI:1b,Rotation:[40f,18f],"
            + "VillagerData:{profession:\"minecraft:farmer\",level:2,type:\"minecraft:plains\"}}");
  }

  static FreeCamera.View view(BlockPos house) {
    return FreeCamera.View.looking(
        Vec3.atLowerCornerOf(house).add(0.3, 2.0, 8.6),
        Vec3.atLowerCornerOf(house).add(1.5, 2.0, 3.0));
  }

  /** The garden beside the path, with nobody behind the picker's portraits. */
  static FreeCamera.View garden(BlockPos house) {
    return FreeCamera.View.looking(
        Vec3.atLowerCornerOf(house).add(-1.5, 2.0, 8.0),
        Vec3.atLowerCornerOf(house).add(-3.5, 2.0, 1.0));
  }

  static void openPicker(Minecraft client) {
    KeyMapping.click(InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_J));
  }

  static void pressGoblin(Minecraft client) {
    Component label = Component.translatable("gui.minecrafttweaks.small_folk.goblin");
    client.screen.children().stream()
        .filter(child -> child instanceof Button button && button.getMessage().equals(label))
        .forEach(child -> ((Button) child).onPress());
    // The body trails the head after a teleport; square it up as a step would.
    client.player.setYBodyRot(client.player.getYRot());
  }

  static boolean isGoblin(Minecraft client) {
    return client.screen == null && Math.abs(client.player.getBbHeight() - 0.9F) < 0.001F;
  }

  static void leave(Minecraft client, BlockPos house) {
    client.player.connection.sendCommand("smallfolk normal");
    CaptureClient.server(client, house, "kill @e[type=villager,distance=..24]");
  }
}
