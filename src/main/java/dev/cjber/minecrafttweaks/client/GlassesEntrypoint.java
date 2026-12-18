package dev.cjber.minecrafttweaks.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Starts the glasses renderer only when Trinkets is installed. */
public final class GlassesEntrypoint implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    if (FabricLoader.getInstance().isModLoaded("trinkets")) {
      GlassesClient.register();
    }
  }
}
