package dev.cjber.minecrafttweaks.fabric;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import dev.cjber.minecrafttweaks.client.GlassesEntrypoint;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.FabricClientPlatformHooks;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntrypoint implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientPlatformHooks.set(new FabricClientPlatformHooks());
    CaveCurtainClient.init();
    GlassesEntrypoint.initClient();
  }
}
