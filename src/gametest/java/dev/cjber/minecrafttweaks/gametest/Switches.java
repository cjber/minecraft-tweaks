package dev.cjber.minecrafttweaks.gametest;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import java.util.function.Consumer;

/**
 * Runs a test body with changed settings and restores them before returning. Game tests share one
 * server thread, so a change that is undone in the same call never leaks into another test.
 */
final class Switches {
  private Switches() {}

  static void with(Consumer<TweaksConfig> change, Runnable body) {
    TweaksConfig config = ConfigFile.get();
    String saved = config.toJsonString();
    change.accept(config);
    try {
      body.run();
    } finally {
      TweaksConfig restored = TweaksConfig.fromJsonString(saved);
      config.caveCurtain = restored.caveCurtain;
      config.tntWitness = restored.tntWitness;
      config.rightClickHarvest = restored.rightClickHarvest;
      config.farmland = restored.farmland;
      config.farmlandProtectsFromMobs = restored.farmlandProtectsFromMobs;
      config.farmlandFeatherFallingOnly = restored.farmlandFeatherFallingOnly;
      config.doubleDoors = restored.doubleDoors;
      config.glasses = restored.glasses;
      config.glassesCureBlindness = restored.glassesCureBlindness;
      config.sprinkler = restored.sprinkler;
      config.scarecrow = restored.scarecrow;
      //? if >=1.21 {
      config.smallFolk = restored.smallFolk;
      config.smallFolkOneChoice = restored.smallFolkOneChoice;
      config.dwarfScale = restored.dwarfScale;
      config.goblinScale = restored.goblinScale;
      //?}
    }
  }
}
