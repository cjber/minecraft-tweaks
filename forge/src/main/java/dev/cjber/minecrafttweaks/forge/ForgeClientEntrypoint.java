package dev.cjber.minecrafttweaks.forge;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import dev.cjber.minecrafttweaks.client.GlassesEntrypoint;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.ForgeClientPlatformHooks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = "minecrafttweaks", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ForgeClientEntrypoint {
  private ForgeClientEntrypoint() {}

  @SubscribeEvent
  public static void onClientSetup(FMLClientSetupEvent event) {
    ClientPlatformHooks.set(new ForgeClientPlatformHooks(ForgeEntrypoint.modBus));
    CaveCurtainClient.init();
    GlassesEntrypoint.initClient();
  }
}
