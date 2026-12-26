package dev.cjber.minecrafttweaks.config;

import com.google.gson.JsonParseException;
import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds the live settings and keeps config/minecraft-tweaks.json in step with them. Singleplayer
 * shares one copy between the client and the integrated server.
 */
public final class ConfigFile {
  private static final Logger LOGGER = LoggerFactory.getLogger("minecrafttweaks");
  private static final Path PATH = Platform.getConfigFolder().resolve("minecraft-tweaks.json");
  // Written by the stand-alone Cave Curtain mod; read once when this mod's own file is missing.
  private static final Path CAVE_CURTAIN_PATH =
      Platform.getConfigFolder().resolve("cave-curtain.json");

  private static volatile TweaksConfig config = new TweaksConfig();
  // What this mod last read or wrote. Any other text in the file is an edit the player has not
  // loaded yet, or one that does not parse, and is never written over.
  private static String knownText;

  private ConfigFile() {}

  public static TweaksConfig get() {
    return config;
  }

  /**
   * Reads the file, keeps defaults for anything missing, and writes back the complete file. Returns
   * a reason when the file cannot be read, keeping the live settings and leaving the file alone.
   */
  public static synchronized Optional<String> load() {
    TweaksConfig loaded = new TweaksConfig();
    // Not Files.exists, which is also false for a file whose folder cannot be read.
    if (!Files.notExists(PATH)) {
      try {
        String text = Files.readString(PATH);
        loaded = TweaksConfig.fromJsonString(text);
        knownText = text;
      } catch (IOException | JsonParseException e) {
        LOGGER.warn("Could not read {}, keeping the current settings", PATH, e);
        return Optional.of(
            e instanceof JsonParseException ? e.getMessage() : "see the log for details");
      }
    } else if (Files.exists(CAVE_CURTAIN_PATH)) {
      try {
        loaded.caveCurtain = CurtainConfig.fromJsonString(Files.readString(CAVE_CURTAIN_PATH));
        LOGGER.info("Copied Cave Curtain settings from {}", CAVE_CURTAIN_PATH);
      } catch (IOException | JsonParseException e) {
        LOGGER.warn("Could not read {}", CAVE_CURTAIN_PATH, e);
      }
    }
    config = loaded;
    save();
    return Optional.empty();
  }

  /** Writes the live settings, and returns a reason when they did not reach the file. */
  public static synchronized Optional<String> save() {
    try {
      if (!Files.notExists(PATH) && !Files.readString(PATH).equals(knownText)) {
        return Optional.of("config/minecraft-tweaks.json has edits that are not loaded");
      }
      String text = config.toJsonString();
      Files.createDirectories(PATH.getParent());
      Files.writeString(PATH, text);
      knownText = text;
      return Optional.empty();
    } catch (IOException e) {
      LOGGER.warn("Could not write {}", PATH, e);
      return Optional.of("could not write config/minecraft-tweaks.json, see the log");
    }
  }
}
