package dev.cjber.minecrafttweaks.neoforge;

import dev.cjber.minecrafttweaks.MinecraftTweaks;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod("minecrafttweaks")
public final class NeoForgeEntrypoint {
  public static IEventBus modBus;

  public NeoForgeEntrypoint(IEventBus modBus, ModContainer container) {
    NeoForgeEntrypoint.modBus = modBus;
    PlatformHooks.set(new NeoForgePlatformHooks(modBus));
    MinecraftTweaks.init();
  }
}
