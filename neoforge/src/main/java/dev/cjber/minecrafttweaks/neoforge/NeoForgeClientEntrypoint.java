package dev.cjber.minecrafttweaks.neoforge;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import dev.cjber.minecrafttweaks.client.GlassesEntrypoint;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(modid = "minecrafttweaks", value = Dist.CLIENT)
public final class NeoForgeClientEntrypoint {
  private NeoForgeClientEntrypoint() {}

  @SubscribeEvent
  public static void onClientSetup(FMLClientSetupEvent event) {
    ClientPlatformHooks.set(new NeoForgeClientPlatformHooks(NeoForgeEntrypoint.modBus));
    CaveCurtainClient.init();
    GlassesEntrypoint.initClient();
  }
}
