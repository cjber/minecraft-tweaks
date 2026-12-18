package dev.cjber.minecrafttweaks.forge;

import dev.architectury.platform.forge.EventBuses;
import dev.cjber.minecrafttweaks.MinecraftTweaks;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("minecrafttweaks")
public final class ForgeEntrypoint {
  @SuppressWarnings("removal")
  public ForgeEntrypoint() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    EventBuses.registerModEventBus("minecrafttweaks", modBus);
    PlatformHooks.set(new ForgePlatformHooks(modBus));
    MinecraftTweaks.init();
    if (FMLEnvironment.dist == Dist.CLIENT) {
      ForgeClientEntrypoint.init(modBus);
    }
  }
}
