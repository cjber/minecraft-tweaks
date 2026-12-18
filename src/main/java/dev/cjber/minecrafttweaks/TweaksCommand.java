package dev.cjber.minecrafttweaks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

final class TweaksCommand {
   private TweaksCommand() {
   }

   static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      LiteralArgumentBuilder<CommandSourceStack> root = (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                     "tweaks"
                  )
                  //? if <1.21.11 {
                  .requires(TweaksCommand::canUse)
                  //?} else {
                  /*.requires(
                     Commands.hasPermission(
                        new net.minecraft.server.permissions.PermissionCheck.Require(
                           net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)))
                  *///?}
                  )
               .executes(TweaksCommand::status))
            .then(Commands.literal("status").executes(TweaksCommand::status)))
         .then(Commands.literal("reload").executes(context -> {
            ConfigFile.load();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("Reloaded config/minecraft-tweaks.json"), true);
            return status(context);
         }));

      for (TweaksConfig.Feature feature : TweaksConfig.Feature.values()) {
         root.then(
            ((LiteralArgumentBuilder)Commands.literal(feature.key).then(Commands.literal("on").executes(context -> set(context, feature, true))))
               .then(Commands.literal("off").executes(context -> set(context, feature, false)))
         );
      }

      dispatcher.register(root);
   }

   private static int set(CommandContext<CommandSourceStack> context, TweaksConfig.Feature feature, boolean enabled) {
      ConfigFile.get().setEnabled(feature, enabled);
      ConfigFile.save();
      ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal(label(feature) + (enabled ? " on" : " off")), true);
      return 1;
   }

   private static boolean canUse(CommandSourceStack source) {
      //? if <1.21.11 {
      return source.hasPermission(2);
      //?} else {
      /*return source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
      *///?}
   }

   private static int status(CommandContext<CommandSourceStack> context) {
      TweaksConfig config = ConfigFile.get();
      StringBuilder line = new StringBuilder("Homestead Tweaks:");

      for (TweaksConfig.Feature feature : TweaksConfig.Feature.values()) {
         line.append(feature == TweaksConfig.Feature.TNT_WITNESS ? " " : ", ").append(label(feature)).append(config.isEnabled(feature) ? " on" : " off");
      }

      ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal(line.toString()), false);
      return 1;
   }

   static String label(TweaksConfig.Feature feature) {
      return switch (feature) {
         case TNT_WITNESS -> "TNT Witness";
         case RIGHT_CLICK_HARVEST -> "right-click harvest";
         case FARMLAND -> "farmland protection";
         case DOUBLE_DOORS -> "double doors";
         case GLASSES -> "glasses";
         case SPRINKLER -> "sprinkler";
         case SCARECROW -> "scarecrow";
      };
   }
}
