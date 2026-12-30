package dev.cjber.minecrafttweaks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import dev.cjber.minecrafttweaks.config.TweaksConfig.Feature;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
*///?}

/**
 * /tweaks for operators: list the server features, switch one on or off, or reload the file.
 * Replies are plain text so players without the mod read them too.
 */
final class TweaksCommand {
  private TweaksCommand() {}

  static Predicate<CommandSourceStack> operators() {
    //? if <1.21.11 {
    return source -> source.hasPermission(2);
    //?} else {
    /*return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
    *///?}
  }

  static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    LiteralArgumentBuilder<CommandSourceStack> root =
        Commands.literal("tweaks")
            .requires(operators())
            .executes(TweaksCommand::status)
            .then(Commands.literal("status").executes(TweaksCommand::status))
            .then(Commands.literal("reload").executes(TweaksCommand::reload));
    for (Feature feature : Feature.values()) {
      root.then(
          Commands.literal(feature.key)
              .then(Commands.literal("on").executes(context -> set(context, feature, true)))
              .then(Commands.literal("off").executes(context -> set(context, feature, false))));
    }
    dispatcher.register(root);
  }

  private static int reload(CommandContext<CommandSourceStack> context) {
    Optional<String> error = ConfigFile.load();
    if (error.isPresent()) {
      context
          .getSource()
          .sendFailure(
              Component.literal(
                  "Could not read config/minecraft-tweaks.json: "
                      + error.get()
                      + ". Settings unchanged."));
      return 0;
    }
    context
        .getSource()
        .sendSuccess(() -> Component.literal("Reloaded config/minecraft-tweaks.json"), true);
    return status(context);
  }

  private static int set(
      CommandContext<CommandSourceStack> context, Feature feature, boolean enabled) {
    ConfigFile.get().setEnabled(feature, enabled);
    String reply =
        describe(feature, enabled)
            + ConfigFile.save().map(reason -> " (not saved: " + reason + ")").orElse("");
    context.getSource().sendSuccess(() -> Component.literal(reply), true);
    return 1;
  }

  private static int status(CommandContext<CommandSourceStack> context) {
    TweaksConfig config = ConfigFile.get();
    StringBuilder line = new StringBuilder("Homestead Tweaks:");
    for (Feature feature : Feature.values()) {
      line.append(feature == Feature.TNT_WITNESS ? " " : ", ")
          .append(describe(feature, config.isEnabled(feature)));
    }
    context.getSource().sendSuccess(() -> Component.literal(line.toString()), false);
    return 1;
  }

  private static String describe(Feature feature, boolean enabled) {
    return describe(feature, enabled, PlatformHooks.get().hasGlassesSlot(), Platform.isFabric());
  }

  static String describe(Feature feature, boolean enabled, boolean hasSlot, boolean fabric) {
    String setting = enabled ? "on" : "off";
    if (feature == Feature.GLASSES && !hasSlot) {
      //? if <1.21.11 {
      String mod = fabric ? "Trinkets" : "Curios";
      //?} else {
      /*String mod = fabric ? "Trinkets Updated" : "Curios";
      *///?}
      return label(feature) + " unavailable (needs " + mod + ", setting " + setting + ")";
    }
    return label(feature) + " " + setting;
  }

  static String label(Feature feature) {
    return switch (feature) {
      case TNT_WITNESS -> "TNT Witness";
      case RIGHT_CLICK_HARVEST -> "right-click harvest";
      case FARMLAND -> "farmland protection";
      case DOUBLE_DOORS -> "double doors";
      case GLASSES -> "glasses";
      case SPRINKLER -> "sprinkler";
      case SCARECROW -> "scarecrow";
      //? if >=1.21 {
      case SMALL_FOLK -> "Small Folk";
      //?}
    };
  }
}
