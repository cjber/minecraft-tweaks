package dev.cjber.minecrafttweaks.gametest;

//? if >=1.21 {
import dev.architectury.event.events.common.PlayerEvent;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import dev.cjber.minecrafttweaks.smallfolk.FolkSize;
import dev.cjber.minecrafttweaks.smallfolk.SmallFolk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class SmallFolkTests {
  private SmallFolkTests() {}

  public static void choosingASizeShrinksThePlayer(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Folk");
    TweaksConfig defaults = new TweaksConfig();
    command(test, player, "smallfolk dwarf");
    checkSize(test, player, defaults.dwarfScale, "Dwarf");
    command(test, player, "smallfolk goblin");
    checkSize(test, player, defaults.goblinScale, "Goblin");
    command(test, player, "smallfolk normal");
    checkSize(test, player, 1.0, "Normal");
    Switches.with(
        config -> config.dwarfScale = 0.6,
        () -> {
          command(test, player, "smallfolk dwarf");
          checkSize(test, player, 0.6, "Dwarf with its own scale");
        });
    test.succeed();
  }

  public static void sizeSurvivesRespawn(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Folk");
    SmallFolk.choose(player, FolkSize.GOBLIN);
    ServerPlayer respawned = Players.named(test, "Folk");
    PlayerEvent.PLAYER_CLONE.invoker().clone(player, respawned, false);
    checkSize(test, respawned, 0.5, "Respawned goblin");
    test.succeed();
  }

  public static void sizeSurvivesSaveAndReload(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Folk");
    SmallFolk.choose(player, FolkSize.GOBLIN);
    var tag = TestSupport.save(test, player);
    test.assertFalse(
        tag.toString().contains("minecrafttweaks:small_folk"),
        "The size itself is not saved, so removing the mod restores the player");
    ServerPlayer reloaded = Players.named(test, "Folk");
    TestSupport.load(test, reloaded, tag);
    PlayerEvent.PLAYER_JOIN.invoker().join(reloaded);
    checkSize(test, reloaded, 0.5, "Reloaded goblin");
    test.succeed();
  }

  public static void oneChoiceLocksTheSize(GameTestHelper test) {
    Switches.with(
        config -> config.smallFolkOneChoice = true,
        () -> {
          ServerPlayer player = Players.named(test, "Folk");
          command(test, player, "smallfolk goblin");
          command(test, player, "smallfolk dwarf");
          checkSize(test, player, 0.5, "Goblin after a second choice");
          ServerPlayer usual = Players.named(test, "Folk");
          command(test, usual, "smallfolk normal");
          command(test, usual, "smallfolk goblin");
          checkSize(test, usual, 1.0, "Normal is a choice too");
        });
    test.succeed();
  }

  public static void operatorsCanSetALockedSize(GameTestHelper test) {
    Switches.with(
        config -> config.smallFolkOneChoice = true,
        () -> {
          ServerPlayer player = Players.named(test, "Folk");
          SmallFolk.choose(player, FolkSize.GOBLIN);
          var server = test.getLevel().getServer();
          // The game would look an offline player up only for someone allowed to name one.
          var reply = new TweaksCommandTests.CapturingSource();
          server
              .getCommands()
              .performPrefixedCommand(
                  player.createCommandSourceStack().withSource(reply), "smallfolk dwarf Nobody");
          test.assertTrue(
              !reply.message.isEmpty() && !reply.message.contains("No player was found"),
              "Players cannot name another player: " + reply.message);
          server
              .getCommands()
              .performPrefixedCommand(
                  server.createCommandSourceStack().withSource(reply), "smallfolk dwarf Nobody");
          test.assertTrue(
              reply.message.contains("No player was found"), "Operators can: " + reply.message);
          server
              .getCommands()
              .performPrefixedCommand(
                  server.createCommandSourceStack().withEntity(player).withSuppressedOutput(),
                  "smallfolk dwarf @s");
          checkSize(test, player, 0.75, "Dwarf set by an operator");
        });
    test.succeed();
  }

  public static void reachAndStepStayTheSame(GameTestHelper test) {
    ServerPlayer usual = Players.named(test, "Folk");
    ServerPlayer goblin = Players.named(test, "Folk");
    SmallFolk.choose(goblin, FolkSize.GOBLIN);
    test.assertTrue(goblin.maxUpStep() == usual.maxUpStep(), "Step height");
    same(test, usual, goblin, Attributes.BLOCK_INTERACTION_RANGE, "Block reach");
    same(test, usual, goblin, Attributes.ENTITY_INTERACTION_RANGE, "Attack reach");
    same(test, usual, goblin, Attributes.JUMP_STRENGTH, "Jump");
    same(test, usual, goblin, Attributes.MOVEMENT_SPEED, "Speed");
    same(test, usual, goblin, Attributes.MAX_HEALTH, "Health");
    test.succeed();
  }

  public static void goblinStandsInAOneBlockGap(GameTestHelper test) {
    BlockPos floor = new BlockPos(1, 1, 1);
    test.setBlock(floor, Blocks.STONE);
    test.setBlock(floor.above(2), Blocks.STONE);
    Vec3 gap = Vec3.atBottomCenterOf(test.absolutePos(floor.above()));
    ServerPlayer goblin = Players.named(test, "Folk");
    SmallFolk.choose(goblin, FolkSize.GOBLIN);
    goblin.doTick();
    goblin.setPos(gap);
    goblin.doTick();
    test.assertTrue(goblin.getPose() == Pose.STANDING, "A goblin stands in the gap");
    ServerPlayer usual = Players.named(test, "Folk");
    usual.setPos(gap);
    usual.doTick();
    test.assertFalse(usual.getPose() == Pose.STANDING, "A usual player cannot stand in it");
    test.succeed();
  }

  public static void switchedOffRestoresTheUsualSize(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Folk");
    SmallFolk.choose(player, FolkSize.GOBLIN);
    Switches.with(
        config -> config.smallFolk = false,
        () -> {
          SmallFolk.refresh(player);
          checkSize(test, player, 1.0, "Switched off");
          command(test, player, "smallfolk dwarf");
          TestSupport.assertEqual(
              test, SmallFolk.chosen(player).orElse(null), FolkSize.GOBLIN, "Choice while off");
        });
    SmallFolk.refresh(player);
    checkSize(test, player, 0.5, "Switched back on");
    test.succeed();
  }

  private static void command(GameTestHelper test, ServerPlayer player, String command) {
    test.getLevel()
        .getServer()
        .getCommands()
        .performPrefixedCommand(
            player.createCommandSourceStack().withSuppressedOutput(), command);
  }

  /** The hitbox follows the scale attribute on the player's next tick. */
  private static void checkSize(
      GameTestHelper test, ServerPlayer player, double scale, String message) {
    double value = player.getAttributeValue(Attributes.SCALE);
    test.assertTrue(Math.abs(value - scale) < 1.0E-6, message + " has scale " + value);
    player.doTick();
    test.assertTrue(
        Math.abs(player.getBbHeight() - 1.8 * scale) < 1.0E-4,
        message + " is " + player.getBbHeight() + " blocks tall");
  }

  private static void same(
      GameTestHelper test,
      ServerPlayer usual,
      ServerPlayer goblin,
      Holder<Attribute> attribute,
      String message) {
    test.assertTrue(
        usual.getAttributeValue(attribute) == goblin.getAttributeValue(attribute), message);
  }
}
//?}
