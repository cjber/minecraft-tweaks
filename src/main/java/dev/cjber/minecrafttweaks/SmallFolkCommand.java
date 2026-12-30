package dev.cjber.minecrafttweaks;

//? if >=1.21 {
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.smallfolk.FolkSize;
import dev.cjber.minecrafttweaks.smallfolk.SmallFolk;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /smallfolk for every player: pick a size, which is also what the picker screen sends. Operators
 * can add a player to set their size, even after that player has used their one choice.
 */
final class SmallFolkCommand {
  private SmallFolkCommand() {}

  static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    LiteralArgumentBuilder<CommandSourceStack> root =
        Commands.literal("smallfolk").executes(context -> status(context.getSource()));
    for (FolkSize size : FolkSize.values()) {
      root.then(
          Commands.literal(size.id)
              .executes(context -> choose(context.getSource(), size))
              .then(
                  Commands.argument("player", EntityArgument.player())
                      .requires(TweaksCommand.operators())
                      .executes(
                          context ->
                              set(
                                  context.getSource(),
                                  EntityArgument.getPlayer(context, "player"),
                                  size))));
    }
    dispatcher.register(root);
  }

  private static int status(CommandSourceStack source) throws CommandSyntaxException {
    if (switchedOff(source)) return 0;
    ServerPlayer player = source.getPlayerOrException();
    if (SmallFolk.locked(player)) return refuse(source, player);
    FolkSize size = SmallFolk.chosen(player).orElse(FolkSize.NORMAL);
    source.sendSuccess(
        () ->
            Component.literal(
                "You are "
                    + size.phrase
                    + ". Choose with /smallfolk normal, /smallfolk dwarf or /smallfolk goblin."),
        false);
    return 1;
  }

  private static int choose(CommandSourceStack source, FolkSize size)
      throws CommandSyntaxException {
    ServerPlayer player = source.getPlayerOrException();
    if (switchedOff(source)) return 0;
    if (!SmallFolk.choose(player, size)) return refuse(source, player);
    source.sendSuccess(() -> Component.literal("You are now " + size.phrase + "."), false);
    return 1;
  }

  private static int refuse(CommandSourceStack source, ServerPlayer player) {
    source.sendFailure(
        Component.literal(
            "You can choose your size once on this server, and you are "
                + SmallFolk.chosen(player).orElseThrow().phrase
                + "."));
    return 0;
  }

  private static int set(CommandSourceStack source, ServerPlayer player, FolkSize size) {
    if (switchedOff(source)) return 0;
    SmallFolk.set(player, size);
    source.sendSuccess(
        () -> Component.empty().append(player.getDisplayName()).append(" is now " + size.phrase),
        true);
    return 1;
  }

  private static boolean switchedOff(CommandSourceStack source) {
    if (ConfigFile.get().smallFolk) return false;
    source.sendFailure(Component.literal("Small Folk is switched off on this server."));
    return true;
  }
}
//?}
