package dev.cjber.minecrafttweaks.fabric;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import dev.cjber.minecrafttweaks.client.GlassesEntrypoint;
//? if >=1.21 {
import dev.cjber.minecrafttweaks.client.SmallFolkClient;
//?}
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntrypoint implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientPlatformHooks.set(new FabricClientPlatformHooks());
    CaveCurtainClient.init();
    //? if >=1.21 {
    SmallFolkClient.init();
    //?}
    GlassesEntrypoint.initClient();
  }
}
