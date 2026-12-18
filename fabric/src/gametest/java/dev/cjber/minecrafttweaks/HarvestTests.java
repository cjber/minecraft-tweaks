package dev.cjber.minecrafttweaks;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class HarvestTests implements FabricGameTest {
  private static final BlockPos CROP = new BlockPos(2, 2, 2);

  private static void plantWheat(TestContext test, int age) {
    test.setBlockState(CROP.down(), Blocks.FARMLAND);
    test.setBlockState(CROP, ((CropBlock) Blocks.WHEAT).withAge(age));
  }

  private static int dropped(TestContext test, Item item) {
    int count = 0;
    for (ItemEntity entity : test.getEntitiesAround(EntityType.ITEM, CROP, 3)) {
      if (entity.getStack().isOf(item)) count += entity.getStack().getCount();
    }
    return count;
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void matureWheatIsReplanted(TestContext test) {
    plantWheat(test, 7);
    var player = Players.named(test, "Farmer");
    test.assertTrue(Players.rightClick(test, player, CROP).isAccepted(), "Harvest accepted");
    test.expectBlock(Blocks.WHEAT, CROP);
    test.assertEquals(test.getBlockState(CROP).get(CropBlock.AGE), 0, "Replanted age");
    test.assertTrue(dropped(test, Items.WHEAT) >= 1, "The harvest drops wheat");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void youngWheatIsLeftAlone(TestContext test) {
    plantWheat(test, 4);
    var player = Players.named(test, "Farmer");
    Players.rightClick(test, player, CROP);
    test.assertEquals(test.getBlockState(CROP).get(CropBlock.AGE), 4, "Young wheat age");
    test.assertEquals(dropped(test, Items.WHEAT), 0, "No drops from young wheat");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void replantingCostsOneSeed(TestContext test) {
    // Beetroot always drops at least one seed, so the replant cost is visible in the count.
    test.setBlockState(CROP.down(), Blocks.FARMLAND);
    test.setBlockState(CROP, ((CropBlock) Blocks.BEETROOTS).withAge(3));
    var player = Players.named(test, "Farmer");
    Players.rightClick(test, player, CROP);
    test.assertEquals(
        test.getBlockState(CROP).get(net.minecraft.block.BeetrootsBlock.AGE),
        0,
        "Replanted beetroot");
    test.assertEquals(dropped(test, Items.BEETROOT), 1, "One beetroot");
    int seeds = dropped(test, Items.BEETROOT_SEEDS);
    test.assertTrue(seeds >= 0 && seeds <= 3, "Seed drops less the replanted one: " + seeds);
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void netherWartIsReplanted(TestContext test) {
    test.setBlockState(CROP.down(), Blocks.SOUL_SAND);
    test.setBlockState(
        CROP,
        Blocks.NETHER_WART.getDefaultState().with(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE));
    Players.rightClick(test, Players.named(test, "Farmer"), CROP);
    test.assertEquals(test.getBlockState(CROP).get(NetherWartBlock.AGE), 0, "Replanted wart");
    test.assertTrue(dropped(test, Items.NETHER_WART) >= 1, "Wart drops");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void cocoaKeepsItsFacing(TestContext test) {
    test.setBlockState(CROP.west(), Blocks.JUNGLE_LOG);
    test.setBlockState(
        CROP,
        Blocks.COCOA
            .getDefaultState()
            .with(CocoaBlock.FACING, Direction.WEST)
            .with(CocoaBlock.AGE, CocoaBlock.MAX_AGE));
    Players.rightClick(test, Players.named(test, "Farmer"), CROP);
    test.assertEquals(test.getBlockState(CROP).get(CocoaBlock.AGE), 0, "Replanted cocoa");
    test.assertEquals(
        test.getBlockState(CROP).get(CocoaBlock.FACING), Direction.WEST, "Cocoa facing");
    test.assertTrue(dropped(test, Items.COCOA_BEANS) >= 1, "Cocoa drops");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void sneakingDoesNotHarvest(TestContext test) {
    plantWheat(test, 7);
    var player = Players.named(test, "Farmer");
    player.setSneaking(true);
    Players.rightClick(test, player, CROP);
    test.assertEquals(test.getBlockState(CROP).get(CropBlock.AGE), 7, "Sneaking keeps the crop");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffLeavesVanilla(TestContext test) {
    plantWheat(test, 7);
    var player = Players.named(test, "Farmer");
    Switches.with(
        config -> config.rightClickHarvest = false, () -> Players.rightClick(test, player, CROP));
    test.assertEquals(test.getBlockState(CROP).get(CropBlock.AGE), 7, "Off keeps the crop");
    test.assertEquals(dropped(test, Items.WHEAT), 0, "Off drops nothing");
    test.complete();
  }
}
