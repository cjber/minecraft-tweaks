package dev.cjber.minecrafttweaks;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class FarmlandTests implements FabricGameTest {
  private static final BlockPos FIELD = new BlockPos(2, 1, 2);

  /** A landing from three blocks, which vanilla always turns into dirt for a full-size entity. */
  private static void land(TestContext test, Entity entity) {
    BlockPos pos = test.getAbsolutePos(FIELD);
    entity.setPosition(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
    test.getWorld()
        .getBlockState(pos)
        .getBlock()
        .onLandedUpon(test.getWorld(), test.getWorld().getBlockState(pos), pos, entity, 3.0F);
  }

  private static void field(TestContext test) {
    test.setBlockState(FIELD, Blocks.FARMLAND);
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void playerLandingKeepsFarmland(TestContext test) {
    field(test);
    land(test, Players.named(test, "Farmer"));
    test.expectBlock(Blocks.FARMLAND, FIELD);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void mobLandingKeepsFarmland(TestContext test) {
    field(test);
    land(test, test.spawnMob(EntityType.COW, FIELD.up()));
    test.expectBlock(Blocks.FARMLAND, FIELD);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void mobsTrampleWhenOnlyPlayersAreProtected(TestContext test) {
    field(test);
    var cow = test.spawnMob(EntityType.COW, FIELD.up());
    Switches.with(config -> config.farmlandProtectsFromMobs = false, () -> land(test, cow));
    test.expectBlock(Blocks.DIRT, FIELD);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void featherFallingOnlyNeedsTheBoots(TestContext test) {
    field(test);
    var player = Players.named(test, "Farmer");
    Switches.with(config -> config.farmlandFeatherFallingOnly = true, () -> land(test, player));
    test.expectBlock(Blocks.DIRT, FIELD);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffTramplesLikeVanilla(TestContext test) {
    field(test);
    var player = Players.named(test, "Farmer");
    Switches.with(config -> config.farmland = false, () -> land(test, player));
    test.expectBlock(Blocks.DIRT, FIELD);
    test.complete();
  }
}
