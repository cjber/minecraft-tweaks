package dev.cjber.minecrafttweaks.client;

//? if >=1.21 {
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.smallfolk.SmallFolk;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Opens the size picker, or says in the action bar why the server has none. */
public final class SmallFolkClient {
  private static KeyMapping pickerKey;

  private SmallFolkClient() {}

  public static void init() {
    pickerKey = Controls.key("small_folk", InputConstants.KEY_J);
    ClientPlatformHooks.get().registerKeyMapping(pickerKey);
    ClientPlatformHooks.get().onEndClientTick(SmallFolkClient::tick);
    ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> SmallFolk.forgetServer());
  }

  private static void tick(Minecraft client) {
    while (pickerKey.consumeClick()) {
      if (client.player == null) continue;
      SmallFolk.Status status = SmallFolk.received();
      if (status == null) {
        say(client, "message.minecrafttweaks.small_folk.missing");
      } else if (!status.enabled()) {
        say(client, "message.minecrafttweaks.small_folk.off");
      } else {
        //? if <26.3 {
        client.setScreen(new SmallFolkScreen(status));
        //?} else {
        /*client.gui.setScreen(new SmallFolkScreen(status));
        *///?}
      }
    }
  }

  private static void say(Minecraft client, String key) {
    Controls.actionBar(client.player, Component.translatable(key));
  }
}
//?}
