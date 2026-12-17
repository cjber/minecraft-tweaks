package dev.cjber.minecrafttweaks.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds the live settings and keeps config/minecraft-tweaks.json in step with them. Singleplayer
 * shares one copy between the client and the integrated server.
 */
public final class ConfigFile {
  private static final Logger LOGGER = LoggerFactory.getLogger("minecrafttweaks");
  private static final Path PATH =
      FabricLoader.getInstance().getConfigDir().resolve("minecraft-tweaks.json");

  private static volatile TweaksConfig config = new TweaksConfig();

  private ConfigFile() {}

  public static TweaksConfig get() {
    return config;
  }

  /** Reads the file, keeps defaults for anything missing, and writes back the complete file. */
  public static synchronized void load() {
    TweaksConfig loaded = new TweaksConfig();
    if (Files.exists(PATH)) {
      try {
        loaded = TweaksConfig.fromJsonString(Files.readString(PATH));
      } catch (IOException e) {
        LOGGER.warn("Could not read {}, using defaults", PATH, e);
      }
    }
    config = loaded;
    save();
  }

  public static synchronized void save() {
    try {
      Files.createDirectories(PATH.getParent());
      Files.writeString(PATH, config.toJsonString());
    } catch (IOException e) {
      LOGGER.warn("Could not write {}", PATH, e);
    }
  }
}
