package dev.cjber.minecrafttweaks;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.homestead.Homestead;
import dev.cjber.minecrafttweaks.homestead.SprinklerSpray;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import dev.cjber.minecrafttweaks.tntwitness.Witness;

public final class MinecraftTweaks {
  private MinecraftTweaks() {}

  public static void init() {
    ConfigFile.load();
    // Registers the persistent TNT owner attachments before any chunk or entity is read.
    Witness.register();
    // Glasses wear in the accessory mod's face slot, so they exist only when it is installed.
    if (PlatformHooks.get().hasGlassesSlot()) {
      Glasses.register();
    }
    Homestead.register();
    SprinklerSpray.register();
    CommandRegistrationEvent.EVENT.register(
        (dispatcher, registry, selection) -> TweaksCommand.register(dispatcher));
  }
}
