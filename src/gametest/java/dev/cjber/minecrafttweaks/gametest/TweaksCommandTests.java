package dev.cjber.minecrafttweaks.gametest;

import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.minecraft.commands.CommandSource;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;

final class TweaksCommandTests {
  private TweaksCommandTests() {}

  public static void commandSwitchesAFeature(GameTestHelper test) {
    var server = test.getLevel().getServer();
    var source = server.createCommandSourceStack().withSuppressedOutput();
    Switches.with(
        config -> {},
        () -> {
          server.getCommands().performPrefixedCommand(source, "tweaks double_doors off");
          test.assertFalse(ConfigFile.get().doubleDoors, "double_doors off");
          server.getCommands().performPrefixedCommand(source, "tweaks double_doors on");
          test.assertTrue(ConfigFile.get().doubleDoors, "double_doors on");
        });
    test.succeed();
  }

  public static void brokenConfigKeepsFileAndSettings(GameTestHelper test) {
    var server = test.getLevel().getServer();
    var capture = new CapturingSource();
    var source = server.createCommandSourceStack().withSource(capture);
    Path path = Platform.getConfigFolder().resolve("minecraft-tweaks.json");
    byte[] original;
    try {
      original = Files.readAllBytes(path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    try {
      Files.writeString(path, "{\"glasses\": {\"cure_blindness\": false}}");
      server.getCommands().performPrefixedCommand(source, "tweaks reload");
      test.assertFalse(
          ConfigFile.get().glassesCureBlindness, "valid reload applies cure_blindness");

      byte[] broken = "{\"glasses\": {\"cure_blindness\": flase}}".getBytes(StandardCharsets.UTF_8);
      Files.write(path, broken);
      server.getCommands().performPrefixedCommand(source, "tweaks double_doors off");
      test.assertFalse(ConfigFile.get().doubleDoors, "setting still applies live");
      test.assertTrue(
          capture.message.endsWith(
              " (not saved: config/minecraft-tweaks.json has edits that are not loaded)"),
          "unsaved reply: " + capture.message);
      test.assertTrue(
          Arrays.equals(broken, Files.readAllBytes(path)), "a save leaves unloaded edits alone");

      server.getCommands().performPrefixedCommand(source, "tweaks reload");
      test.assertTrue(
          Arrays.equals(broken, Files.readAllBytes(path)), "broken file is left untouched");
      test.assertFalse(ConfigFile.get().glassesCureBlindness, "broken reload keeps cure_blindness");
      test.assertFalse(ConfigFile.get().doubleDoors, "broken reload keeps the unsaved change");
      test.assertTrue(
          capture.message.startsWith(
              "Could not read config/minecraft-tweaks.json: invalid JSON at line 1 column "),
          "failure reply: " + capture.message);
      test.assertTrue(
          capture.message.endsWith(". Settings unchanged."), "failure reply: " + capture.message);

      server.getCommands().performPrefixedCommand(source, "tweaks double_doors on");
      test.assertTrue(
          Arrays.equals(broken, Files.readAllBytes(path)),
          "a save after a failed reload leaves the file untouched");

      String corrected =
          "{\"double_doors\": {\"enabled\": \"no\"}, \"sprinkler\": {\"enabled\": false}}";
      Files.writeString(path, corrected);
      server.getCommands().performPrefixedCommand(source, "tweaks scarecrow off");
      test.assertTrue(
          Files.readString(path).equals(corrected), "a save leaves valid unloaded edits alone");
      server.getCommands().performPrefixedCommand(source, "tweaks reload");
      test.assertTrue(ConfigFile.get().doubleDoors, "invalid value falls back to default");
      test.assertFalse(ConfigFile.get().sprinkler, "valid value applies");
      test.assertTrue(
          Files.readString(path).equals(ConfigFile.get().toJsonString()),
          "load rewrites the file in full");

      server.getCommands().performPrefixedCommand(source, "tweaks double_doors off");
      test.assertFalse(ConfigFile.get().doubleDoors, "double_doors off applies");
      test.assertTrue(
          Files.readString(path).equals(ConfigFile.get().toJsonString()),
          "working save writes the file");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    } finally {
      try {
        Files.write(path, original);
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      } finally {
        ConfigFile.load();
      }
    }
    test.succeed();
  }

  private static final class CapturingSource implements CommandSource {
    private String message = "";

    @Override
    public void sendSystemMessage(Component message) {
      this.message = message.getString();
    }

    @Override
    public boolean acceptsSuccess() {
      return true;
    }

    @Override
    public boolean acceptsFailure() {
      return true;
    }

    @Override
    public boolean shouldInformAdmins() {
      return false;
    }
  }
}
