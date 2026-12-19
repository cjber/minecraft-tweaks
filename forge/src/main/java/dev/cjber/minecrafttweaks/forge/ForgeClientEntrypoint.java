package dev.cjber.minecrafttweaks.forge;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import dev.cjber.minecrafttweaks.client.GlassesEntrypoint;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client start-up, run from the mod constructor: Forge posts RegisterKeyMappingsEvent while the
 * Minecraft client is built, before FMLClientSetupEvent, so the key listener must exist by then.
 */
final class ForgeClientEntrypoint {
  private ForgeClientEntrypoint() {}

  static void init(IEventBus modBus) {
    ClientPlatformHooks.set(new ForgeClientPlatformHooks(modBus));
    CaveCurtainClient.init();
    // The glasses renderer looks up registered items, which exist only once setup starts.
    modBus.addListener(
        EventPriority.NORMAL,
        false,
        FMLClientSetupEvent.class,
        event -> GlassesEntrypoint.initClient());
  }
}
