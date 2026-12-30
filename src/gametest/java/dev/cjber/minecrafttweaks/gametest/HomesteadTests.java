package dev.cjber.minecrafttweaks.gametest;

import dev.cjber.minecrafttweaks.homestead.Homestead;
import dev.cjber.minecrafttweaks.homestead.SprinklerSpray;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("removal")
final class HomesteadTests {
  private static final BlockPos FARM = new BlockPos(2, 2, 2);
  // High above terrain, where the chunk already has full sky light: blocks the test places get no
  // light update, and a crop below light level 9 never grows however often it is ticked.
  private static final BlockPos SCARECROW_SITE = new BlockPos(0, 200, 0);

  private HomesteadTests() {}

  private static BlockState farmland(int moisture) {
    //? if <26.3 {
    return Blocks.FARMLAND
        .defaultBlockState()
        .setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, moisture);
    //?} else {
    /*return Blocks.FARMLAND
        .defaultBlockState()
        .setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE, moisture);
    *///?}
  }

  private static int moistureValue(BlockState state) {
    //? if <26.3 {
    return state.getValue(net.minecraft.world.level.block.FarmBlock.MOISTURE);
    //?} else {
    /*return state.getValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE);
    *///?}
  }

  /** A dry bed with a crop on it, so the farmland does not turn to dirt when it dries. */
  private static void bed(GameTestHelper test, BlockPos pos, int moisture) {
    test.setBlock(pos.below(), farmland(moisture));
    test.setBlock(pos, ((CropBlock) Blocks.WHEAT).getStateForAge(0));
  }

  private static int moisture(GameTestHelper test, BlockPos pos) {
    return moistureValue(test.getBlockState(pos.below()));
  }

  private static void tickFarmland(GameTestHelper test, BlockPos pos) {
    ServerLevel world = test.getLevel();
    BlockPos abs = test.absolutePos(pos.below());
    BlockState state = world.getBlockState(abs);
    state.randomTick(world, abs, world.getRandom());
  }

  public static void sprinklerWatersFarmlandInRange(GameTestHelper test) {
    bed(test, FARM, 0);
    test.setBlock(FARM.offset(4, 0, -4), Homestead.SPRINKLER.get());
    tickFarmland(test, FARM);
    TestSupport.assertEqual(test, moisture(test, FARM), 7, "Moisture beside a sprinkler");
    test.succeed();
  }

  public static void sprinklerLeavesFarmlandOutOfRangeDry(GameTestHelper test) {
    bed(test, FARM, 3);
    test.setBlock(FARM.offset(5, 0, 0), Homestead.SPRINKLER.get());
    tickFarmland(test, FARM);
    TestSupport.assertEqual(test, moisture(test, FARM), 2, "Moisture out of range dries by one");
    test.succeed();
  }

  public static void switchedOffSprinklerDoesNothing(GameTestHelper test) {
    bed(test, FARM, 3);
    test.setBlock(FARM.offset(1, 0, 0), Homestead.SPRINKLER.get());
    Switches.with(config -> config.sprinkler = false, () -> tickFarmland(test, FARM));
    TestSupport.assertEqual(test, moisture(test, FARM), 2, "Moisture with the sprinkler switched off");
    test.succeed();
  }

  private static boolean drawsRandom(
      Block block, BlockState state, ServerLevel world, BlockPos pos) {
    RandomSource seeded = RandomSource.create(0L);
    block.animateTick(state, world, pos, seeded);
    RandomSource fresh = RandomSource.create(0L);
    return seeded.nextLong() != fresh.nextLong();
  }

  /**
   * Covers what a client draws in each state. No test player has a real client behind it, so how the
   * server tells clients about a change, a reload or a join needs a client on a real server.
   */
  public static void switchedOffSprinklerStopsSpraying(GameTestHelper test) {
    Block sprinkler = Homestead.SPRINKLER.get();
    BlockState state = sprinkler.defaultBlockState();
    ServerLevel world = test.getLevel();
    BlockPos pos = test.absolutePos(FARM);
    try {
      test.assertTrue(drawsRandom(sprinkler, state, world, pos), "Spray while the sprinkler is on");
      SprinklerSpray.setSpraying(false);
      test.assertFalse(
          drawsRandom(sprinkler, state, world, pos), "No spray while the sprinkler is off");
      SprinklerSpray.setSpraying(true);
      test.assertTrue(drawsRandom(sprinkler, state, world, pos), "Spray back on");
    } finally {
      SprinklerSpray.setSpraying(true);
    }
    test.succeed();
  }

  public static void blockItemsUseTheBlockName(GameTestHelper test) {
    for (var item : new Item[] {Homestead.SPRINKLER_ITEM.get(), Homestead.SCARECROW_ITEM.get()}) {
      var name = new ItemStack(item).getHoverName().getContents();
      TestSupport.assertEqual(
          test,
          ((TranslatableContents) name).getKey(),
          ((BlockItem) item).getBlock().getDescriptionId(),
          "Item name key");
    }
    test.succeed();
  }

  private static void tickScarecrow(GameTestHelper test, BlockPos scarecrow, int times) {
    ServerLevel world = test.getLevel();
    BlockPos abs = test.absolutePos(scarecrow);
    RandomSource random = RandomSource.create(0L);
    for (int i = 0; i < times; i++) {
      world.getBlockState(abs).tick(world, abs, random);
    }
  }

  private static int age(GameTestHelper test, BlockPos pos) {
    return test.getBlockState(pos).getValue(CropBlock.AGE);
  }

  public static void scarecrowGrowsCropsInReachOnly(GameTestHelper test) {
    TestSupport.setDayTime(test, 6000);
    BlockPos near = SCARECROW_SITE.offset(5, 0, 0);
    BlockPos far = SCARECROW_SITE.offset(0, 0, 8);
    test.setBlock(SCARECROW_SITE, Homestead.SCARECROW.get());
    bed(test, near, 7);
    bed(test, far, 7);
    tickScarecrow(test, SCARECROW_SITE, 400);
    test.assertTrue(age(test, near) > 0, "A crop in reach grows");
    TestSupport.assertEqual(test, age(test, far), 0, "A crop out of reach does not");
    test.succeed();
  }

  public static void switchedOffScarecrowDoesNothing(GameTestHelper test) {
    TestSupport.setDayTime(test, 6000);
    test.setBlock(SCARECROW_SITE, Homestead.SCARECROW.get());
    BlockPos near = SCARECROW_SITE.offset(3, 0, 0);
    bed(test, near, 7);
    Switches.with(
        config -> config.scarecrow = false, () -> tickScarecrow(test, SCARECROW_SITE, 400));
    TestSupport.assertEqual(test, age(test, near), 0, "A crop beside a switched-off scarecrow");
    test.succeed();
  }

  private static boolean recipeExists(ServerLevel world, String path) {
    //? if <1.21 {
    /*net.minecraft.resources.ResourceLocation id =
        new net.minecraft.resources.ResourceLocation("minecrafttweaks", path);
    return world.getServer().getRecipeManager().byKey(id).isPresent();
    *///?} elif <1.21.11 {
    net.minecraft.resources.ResourceLocation id =
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecrafttweaks", path);
    return world.getServer().getRecipeManager().byKey(id).isPresent();
    //?} else {
    /*net.minecraft.resources.Identifier id =
        net.minecraft.resources.Identifier.fromNamespaceAndPath("minecrafttweaks", path);
    return world
        .getServer()
        .getRecipeManager()
        .byKey(
            net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.RECIPE, id))
        .isPresent();
    *///?}
  }

  public static void recipesAndDropsExist(GameTestHelper test) {
    ServerLevel world = test.getLevel();
    for (String name : new String[] {"sprinkler", "scarecrow"}) {
      test.assertTrue(recipeExists(world, name), "Recipe " + name);
    }
    BlockPos pos = test.absolutePos(FARM);
    for (Block block : new Block[] {Homestead.SPRINKLER.get(), Homestead.SCARECROW.get()}) {
      LootParams.Builder builder =
          new LootParams.Builder(world)
              .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
              .withParameter(LootContextParams.TOOL, new ItemStack(Items.DIAMOND_PICKAXE));
      var drops = block.defaultBlockState().getDrops(builder);
      test.assertTrue(drops.size() == 1 && drops.get(0).getItem() == block.asItem(), "The block drops itself");
    }
    test.succeed();
  }
}
