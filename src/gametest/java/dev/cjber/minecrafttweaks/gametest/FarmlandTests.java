package dev.cjber.minecrafttweaks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;

final class FarmlandTests {
  private static final BlockPos FIELD = new BlockPos(2, 1, 2);

  private FarmlandTests() {}

  /** A landing from three blocks, which vanilla always turns into dirt for a full-size entity. */
  private static void land(GameTestHelper test, Entity entity) {
    BlockPos pos = test.absolutePos(FIELD);
    entity.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
    test.getLevel()
        .getBlockState(pos)
        .getBlock()
        .fallOn(test.getLevel(), test.getLevel().getBlockState(pos), pos, entity, 3.0F);
  }

  private static void field(GameTestHelper test) {
    test.setBlock(FIELD, Blocks.FARMLAND);
  }

  public static void playerLandingKeepsFarmland(GameTestHelper test) {
    field(test);
    land(test, Players.named(test, "Farmer"));
    test.assertBlockPresent(Blocks.FARMLAND, FIELD);
    test.succeed();
  }

  public static void mobLandingKeepsFarmland(GameTestHelper test) {
    field(test);
    land(test, test.spawn(EntityType.COW, FIELD.above()));
    test.assertBlockPresent(Blocks.FARMLAND, FIELD);
    test.succeed();
  }

  public static void mobsTrampleWhenOnlyPlayersAreProtected(GameTestHelper test) {
    field(test);
    var cow = test.spawn(EntityType.COW, FIELD.above());
    Switches.with(config -> config.farmlandProtectsFromMobs = false, () -> land(test, cow));
    test.assertBlockPresent(Blocks.DIRT, FIELD);
    test.succeed();
  }

  public static void featherFallingOnlyNeedsTheBoots(GameTestHelper test) {
    field(test);
    var player = Players.named(test, "Farmer");
    Switches.with(config -> config.farmlandFeatherFallingOnly = true, () -> land(test, player));
    test.assertBlockPresent(Blocks.DIRT, FIELD);
    test.succeed();
  }

  public static void switchedOffTramplesLikeVanilla(GameTestHelper test) {
    field(test);
    var player = Players.named(test, "Farmer");
    Switches.with(config -> config.farmland = false, () -> land(test, player));
    test.assertBlockPresent(Blocks.DIRT, FIELD);
    test.succeed();
  }
}
