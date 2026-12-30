package dev.cjber.minecrafttweaks.neoforge;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import dev.cjber.minecrafttweaks.client.GlassesEntrypoint;
import dev.cjber.minecrafttweaks.client.SmallFolkClient;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client start-up at mod construction: RegisterKeyMappingsEvent fires before FMLClientSetupEvent,
 * so the key listener must be on the mod bus by then.
 */
@Mod(value = "minecrafttweaks", dist = Dist.CLIENT)
public final class NeoForgeClientEntrypoint {
  public NeoForgeClientEntrypoint(IEventBus modBus, ModContainer container) {
    ClientPlatformHooks.set(new NeoForgeClientPlatformHooks(modBus));
    CaveCurtainClient.init();
    SmallFolkClient.init();
    // The glasses renderer looks up registered items, which exist only once setup starts.
    modBus.addListener(FMLClientSetupEvent.class, event -> GlassesEntrypoint.initClient());
  }
}
