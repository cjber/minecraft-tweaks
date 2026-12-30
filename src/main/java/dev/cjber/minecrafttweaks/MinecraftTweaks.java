package dev.cjber.minecrafttweaks;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.homestead.Homestead;
import dev.cjber.minecrafttweaks.homestead.SprinklerSpray;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
//? if >=1.21 {
import dev.cjber.minecrafttweaks.smallfolk.SmallFolk;
//?}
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
    // Player size needs the scale attribute, which Minecraft 1.20.1 does not have.
    //? if >=1.21 {
    SmallFolk.register();
    CommandRegistrationEvent.EVENT.register(
        (dispatcher, registry, selection) -> SmallFolkCommand.register(dispatcher));
    //?}
    CommandRegistrationEvent.EVENT.register(
        (dispatcher, registry, selection) -> TweaksCommand.register(dispatcher));
  }
}
