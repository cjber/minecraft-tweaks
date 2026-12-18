package dev.cjber.minecrafttweaks;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.harvest.Harvest;
import dev.cjber.minecrafttweaks.homestead.Homestead;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class MinecraftTweaks implements ModInitializer {
  @Override
  public void onInitialize() {
    ConfigFile.load();
    // Registers the persistent TNT owner attachments before any chunk or entity is read.
    Witness.register();
    // Glasses wear in the Trinkets face slot, so they exist only when Trinkets is installed.
    if (FabricLoader.getInstance().isModLoaded("trinkets")) {
      Glasses.register();
    }
    Homestead.register();
    UseBlockCallback.EVENT.register(Harvest::onUseBlock);
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registries, environment) -> TweaksCommand.register(dispatcher));
  }
}
