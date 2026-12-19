package dev.cjber.minecrafttweaks.client;

import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;

/** Starts the glasses renderer only when the loader's accessory mod is installed. */
public final class GlassesEntrypoint {
  private GlassesEntrypoint() {}

  public static void initClient() {
    ClientPlatformHooks.get().registerGlassesRenderer();
  }
}
