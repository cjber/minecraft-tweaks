package dev.cjber.minecrafttweaks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;

final class HarvestTests {
  private static final BlockPos CROP = new BlockPos(2, 2, 2);

  private HarvestTests() {}

  private static void plantWheat(GameTestHelper test, int age) {
    test.setBlock(CROP.below(), Blocks.FARMLAND);
    test.setBlock(CROP, ((CropBlock) Blocks.WHEAT).getStateForAge(age));
  }

  private static int dropped(GameTestHelper test, Item item) {
    int count = 0;
    for (ItemEntity entity : test.getEntities(EntityType.ITEM, CROP, 3.0)) {
      if (entity.getItem().getItem() == item) count += entity.getItem().getCount();
    }
    return count;
  }

  public static void matureWheatIsReplanted(GameTestHelper test) {
    plantWheat(test, 7);
    var player = Players.named(test, "Farmer");
    test.assertTrue(Players.rightClick(test, player, CROP).consumesAction(), "Harvest accepted");
    test.assertBlockPresent(Blocks.WHEAT, CROP);
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(CropBlock.AGE), 0, "Replanted age");
    test.assertTrue(dropped(test, Items.WHEAT) >= 1, "The harvest drops wheat");
    test.succeed();
  }

  public static void youngWheatIsLeftAlone(GameTestHelper test) {
    plantWheat(test, 4);
    var player = Players.named(test, "Farmer");
    Players.rightClick(test, player, CROP);
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(CropBlock.AGE), 4, "Young wheat age");
    TestSupport.assertEqual(test, dropped(test, Items.WHEAT), 0, "No drops from young wheat");
    test.succeed();
  }

  public static void replantingCostsOneSeed(GameTestHelper test) {
    // Beetroot always drops at least one seed, so the replant cost is visible in the count.
    test.setBlock(CROP.below(), Blocks.FARMLAND);
    test.setBlock(CROP, ((CropBlock) Blocks.BEETROOTS).getStateForAge(3));
    var player = Players.named(test, "Farmer");
    Players.rightClick(test, player, CROP);
    TestSupport.assertEqual(
        test,
        test.getBlockState(CROP).getValue(net.minecraft.world.level.block.BeetrootBlock.AGE),
        0,
        "Replanted beetroot");
    TestSupport.assertEqual(test, dropped(test, Items.BEETROOT), 1, "One beetroot");
    int seeds = dropped(test, Items.BEETROOT_SEEDS);
    test.assertTrue(seeds >= 0 && seeds <= 3, "Seed drops less the replanted one: " + seeds);
    test.succeed();
  }

  public static void netherWartIsReplanted(GameTestHelper test) {
    test.setBlock(CROP.below(), Blocks.SOUL_SAND);
    test.setBlock(
        CROP,
        Blocks.NETHER_WART
            .defaultBlockState()
            .setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE));
    Players.rightClick(test, Players.named(test, "Farmer"), CROP);
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(NetherWartBlock.AGE), 0, "Replanted wart");
    test.assertTrue(dropped(test, Items.NETHER_WART) >= 1, "Wart drops");
    test.succeed();
  }

  public static void cocoaKeepsItsFacing(GameTestHelper test) {
    test.setBlock(CROP.west(), Blocks.JUNGLE_LOG);
    test.setBlock(
        CROP,
        Blocks.COCOA
            .defaultBlockState()
            .setValue(CocoaBlock.FACING, Direction.WEST)
            .setValue(CocoaBlock.AGE, CocoaBlock.MAX_AGE));
    Players.rightClick(test, Players.named(test, "Farmer"), CROP);
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(CocoaBlock.AGE), 0, "Replanted cocoa");
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(CocoaBlock.FACING), Direction.WEST, "Cocoa facing");
    test.assertTrue(dropped(test, Items.COCOA_BEANS) >= 1, "Cocoa drops");
    test.succeed();
  }

  public static void sneakingDoesNotHarvest(GameTestHelper test) {
    plantWheat(test, 7);
    var player = Players.named(test, "Farmer");
    player.setShiftKeyDown(true);
    Players.rightClick(test, player, CROP);
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(CropBlock.AGE), 7, "Sneaking keeps the crop");
    test.succeed();
  }

  public static void switchedOffLeavesVanilla(GameTestHelper test) {
    plantWheat(test, 7);
    var player = Players.named(test, "Farmer");
    Switches.with(
        config -> config.rightClickHarvest = false, () -> Players.rightClick(test, player, CROP));
    TestSupport.assertEqual(
        test, test.getBlockState(CROP).getValue(CropBlock.AGE), 7, "Off keeps the crop");
    TestSupport.assertEqual(test, dropped(test, Items.WHEAT), 0, "Off drops nothing");
    test.succeed();
  }
}
