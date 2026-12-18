package dev.cjber.minecrafttweaks.fabric;

import dev.cjber.minecrafttweaks.MinecraftTweaks;
import dev.cjber.minecrafttweaks.platform.FabricPlatformHooks;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.fabricmc.api.ModInitializer;

public final class FabricEntrypoint implements ModInitializer {
  @Override
  public void onInitialize() {
    PlatformHooks.set(new FabricPlatformHooks());
    MinecraftTweaks.init();
  }
}
