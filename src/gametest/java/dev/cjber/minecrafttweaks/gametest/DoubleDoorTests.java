package dev.cjber.minecrafttweaks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

final class DoubleDoorTests {
  private static final BlockPos LEFT = new BlockPos(2, 1, 2);
  private static final BlockPos RIGHT = LEFT.east();

  private DoubleDoorTests() {}

  /** Two doors facing north side by side, hinged on their outer edges, as vanilla places them. */
  private static void doors(GameTestHelper test, Block block) {
    place(test, block, LEFT, DoorHingeSide.LEFT);
    place(test, block, RIGHT, DoorHingeSide.RIGHT);
  }

  private static void place(GameTestHelper test, Block block, BlockPos pos, DoorHingeSide hinge) {
    test.setBlock(pos.below(), Blocks.STONE);
    BlockState lower =
        block
            .defaultBlockState()
            .setValue(DoorBlock.FACING, Direction.NORTH)
            .setValue(DoorBlock.HINGE, hinge)
            .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
    test.setBlock(pos, lower);
    test.setBlock(pos.above(), lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
  }

  private static boolean open(GameTestHelper test, BlockPos pos) {
    return test.getBlockState(pos).getValue(DoorBlock.OPEN);
  }

  public static void vanillaPlacesThePartnerWithTheOppositeHinge(GameTestHelper test) {
    place(test, Blocks.OAK_DOOR, LEFT, DoorHingeSide.LEFT);
    test.setBlock(RIGHT.below(), Blocks.STONE);
    ServerPlayer player = Players.named(test, "Builder");
    // Standing south of the doorway and looking north, as a player placing the pair would.
    BlockPos at = test.absolutePos(RIGHT.south(2));
    //? if <1.21.11 {
    player.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180.0F, 0.0F);
    //?} else {
    /*player.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180.0F, 0.0F);
    *///?}
    player.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_DOOR));
    Players.rightClick(test, player, RIGHT.below());
    test.assertBlockPresent(Blocks.OAK_DOOR, RIGHT);
    TestSupport.assertEqual(
        test,
        test.getBlockState(RIGHT).getValue(DoorBlock.HINGE),
        DoorHingeSide.RIGHT,
        "Placed partner hinge");
    test.succeed();
  }

  public static void openingOneOpensBoth(GameTestHelper test) {
    doors(test, Blocks.OAK_DOOR);
    ServerPlayer player = Players.named(test, "Guest");
    Players.rightClick(test, player, LEFT);
    test.assertTrue(open(test, LEFT) && open(test, RIGHT), "Both doors open");
    Players.rightClick(test, player, RIGHT.above());
    test.assertTrue(!open(test, LEFT) && !open(test, RIGHT), "Both doors closed");
    test.succeed();
  }

  public static void sneakingOpensOneDoor(GameTestHelper test) {
    doors(test, Blocks.SPRUCE_DOOR);
    ServerPlayer player = Players.named(test, "Guest");
    player.setShiftKeyDown(true);
    Players.rightClick(test, player, LEFT);
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Only the clicked door opens");
    test.succeed();
  }

  public static void ironPartnerStaysShut(GameTestHelper test) {
    place(test, Blocks.OAK_DOOR, LEFT, DoorHingeSide.LEFT);
    place(test, Blocks.IRON_DOOR, RIGHT, DoorHingeSide.RIGHT);
    Players.rightClick(test, Players.named(test, "Guest"), LEFT);
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Iron doors need redstone");
    test.succeed();
  }

  public static void sameHingeIsNotAPair(GameTestHelper test) {
    place(test, Blocks.OAK_DOOR, LEFT, DoorHingeSide.LEFT);
    place(test, Blocks.OAK_DOOR, RIGHT, DoorHingeSide.LEFT);
    Players.rightClick(test, Players.named(test, "Guest"), LEFT);
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Two doors in a row stay separate");
    test.succeed();
  }

  public static void switchedOffOpensOneDoor(GameTestHelper test) {
    doors(test, Blocks.OAK_DOOR);
    ServerPlayer player = Players.named(test, "Guest");
    Switches.with(
        config -> config.doubleDoors = false, () -> Players.rightClick(test, player, LEFT));
    test.assertTrue(open(test, LEFT) && !open(test, RIGHT), "Only the clicked door opens");
    test.succeed();
  }
}
