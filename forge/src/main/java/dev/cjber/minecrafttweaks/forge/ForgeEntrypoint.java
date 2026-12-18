package dev.cjber.minecrafttweaks.forge;

import dev.architectury.platform.forge.EventBuses;
import dev.cjber.minecrafttweaks.MinecraftTweaks;
import dev.cjber.minecrafttweaks.forge.ForgePlatformHooks;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("minecrafttweaks")
public final class ForgeEntrypoint {
  public static IEventBus modBus;

  @SuppressWarnings("removal")
  public ForgeEntrypoint() {
    modBus = FMLJavaModLoadingContext.get().getModEventBus();
    EventBuses.registerModEventBus("minecrafttweaks", modBus);
    PlatformHooks.set(new ForgePlatformHooks(modBus));
    MinecraftTweaks.init();
  }
}
