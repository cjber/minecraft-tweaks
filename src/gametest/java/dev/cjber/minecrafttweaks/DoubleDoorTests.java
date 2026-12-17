package dev.cjber.minecrafttweaks;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class DoubleDoorTests implements FabricGameTest {
  private static final BlockPos LEFT = new BlockPos(2, 1, 2);
  private static final BlockPos RIGHT = LEFT.east();

  /** Two doors facing north side by side, hinged on their outer edges, as vanilla places them. */
  private static void doors(TestContext test, Block block) {
    place(test, block, LEFT, DoorHinge.LEFT);
    place(test, block, RIGHT, DoorHinge.RIGHT);
  }

  private static void place(TestContext test, Block block, BlockPos pos, DoorHinge hinge) {
    test.setBlockState(pos.down(), Blocks.STONE);
    BlockState lower =
        block
            .getDefaultState()
            .with(DoorBlock.FACING, Direction.NORTH)
            .with(DoorBlock.HINGE, hinge)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
    test.setBlockState(pos, lower);
    test.setBlockState(pos.up(), lower.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
  }

  private static boolean open(TestContext test, BlockPos pos) {
    return test.getBlockState(pos).get(DoorBlock.OPEN);
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void vanillaPlacesThePartnerWithTheOppositeHinge(TestContext test) {
    place(test, Blocks.OAK_DOOR, LEFT, DoorHinge.LEFT);
    test.setBlockState(RIGHT.down(), Blocks.STONE);
    FakePlayer player = Players.named(test, "Builder");
    // Standing south of the doorway and looking north, as a player placing the pair would.
    BlockPos at = test.getAbsolutePos(RIGHT.south(2));
    player.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180.0F, 0.0F);
    player.setStackInHand(
        net.minecraft.util.Hand.MAIN_HAND,
        new net.minecraft.item.ItemStack(net.minecraft.item.Items.OAK_DOOR));
    Players.rightClick(test, player, RIGHT.down());
    test.expectBlock(Blocks.OAK_DOOR, RIGHT);
    test.assertEquals(
        test.getBlockState(RIGHT).get(DoorBlock.HINGE), DoorHinge.RIGHT, "Placed partner hinge");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void openingOneOpensBoth(TestContext test) {
    doors(test, Blocks.OAK_DOOR);
    FakePlayer player = Players.named(test, "Guest");
    Players.rightClick(test, player, LEFT);
    test.assertTrue(open(test, LEFT) && open(test, RIGHT), "Both doors open");
    Players.rightClick(test, player, RIGHT.up());
    test.assertTrue(!open(test, LEFT) && !open(test, RIGHT), "Both doors closed");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void sneakingOpensOneDoor(TestContext test) {
    doors(test, Blocks.SPRUCE_DOOR);
    FakePlayer player = Players.named(test, "Guest");
    player.setSneaking(true);
    Players.rightClick(test, player, LEFT);
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Only the clicked door opens");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void ironPartnerStaysShut(TestContext test) {
    place(test, Blocks.OAK_DOOR, LEFT, DoorHinge.LEFT);
    place(test, Blocks.IRON_DOOR, RIGHT, DoorHinge.RIGHT);
    Players.rightClick(test, Players.named(test, "Guest"), LEFT);
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Iron doors need redstone");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void sameHingeIsNotAPair(TestContext test) {
    place(test, Blocks.OAK_DOOR, LEFT, DoorHinge.LEFT);
    place(test, Blocks.OAK_DOOR, RIGHT, DoorHinge.LEFT);
    Players.rightClick(test, Players.named(test, "Guest"), LEFT);
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Two doors in a row stay separate");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffOpensOneDoor(TestContext test) {
    doors(test, Blocks.OAK_DOOR);
    FakePlayer player = Players.named(test, "Guest");
    Switches.with(
        config -> config.doubleDoors = false, () -> Players.rightClick(test, player, LEFT));
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Only the clicked door opens");
    test.complete();
  }
}
