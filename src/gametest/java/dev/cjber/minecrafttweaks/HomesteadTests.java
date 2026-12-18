package dev.cjber.minecrafttweaks;

import dev.cjber.minecrafttweaks.homestead.Homestead;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class HomesteadTests implements FabricGameTest {
  private static final BlockPos FARM = new BlockPos(2, 2, 2);

  /** A dry bed with a crop on it, so the farmland does not turn to dirt when it dries. */
  private static void bed(TestContext test, BlockPos pos, int moisture) {
    test.setBlockState(
        pos.down(), Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, moisture));
    test.setBlockState(pos, ((CropBlock) Blocks.WHEAT).withAge(0));
  }

  private static int moisture(TestContext test, BlockPos pos) {
    return test.getBlockState(pos.down()).get(FarmlandBlock.MOISTURE);
  }

  private static void tickFarmland(TestContext test, BlockPos pos) {
    ServerWorld world = test.getWorld();
    BlockPos abs = test.getAbsolutePos(pos.down());
    BlockState state = world.getBlockState(abs);
    state.randomTick(world, abs, world.getRandom());
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void sprinklerWatersFarmlandInRange(TestContext test) {
    bed(test, FARM, 0);
    test.setBlockState(FARM.add(4, 0, -4), Homestead.SPRINKLER);
    tickFarmland(test, FARM);
    test.assertEquals(moisture(test, FARM), 7, "Moisture beside a sprinkler");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void sprinklerLeavesFarmlandOutOfRangeDry(TestContext test) {
    bed(test, FARM, 3);
    test.setBlockState(FARM.add(5, 0, 0), Homestead.SPRINKLER);
    tickFarmland(test, FARM);
    test.assertEquals(moisture(test, FARM), 2, "Moisture out of range dries by one");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffSprinklerDoesNothing(TestContext test) {
    bed(test, FARM, 3);
    test.setBlockState(FARM.add(1, 0, 0), Homestead.SPRINKLER);
    Switches.with(config -> config.sprinkler = false, () -> tickFarmland(test, FARM));
    test.assertEquals(moisture(test, FARM), 2, "Moisture with the sprinkler switched off");
    test.complete();
  }

  private static void tickScarecrow(TestContext test, BlockPos scarecrow, int times) {
    ServerWorld world = test.getWorld();
    BlockPos abs = test.getAbsolutePos(scarecrow);
    for (int i = 0; i < times; i++) {
      world.getBlockState(abs).scheduledTick(world, abs, world.getRandom());
    }
  }

  private static int age(TestContext test, BlockPos pos) {
    return test.getBlockState(pos).get(CropBlock.AGE);
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void scarecrowGrowsCropsInReachOnly(TestContext test) {
    test.getWorld().setTimeOfDay(6000);
    test.setBlockState(new BlockPos(0, 2, 0), Homestead.SCARECROW);
    BlockPos near = new BlockPos(5, 2, 0);
    BlockPos far = new BlockPos(0, 2, 8);
    bed(test, near, 7);
    bed(test, far, 7);
    tickScarecrow(test, new BlockPos(0, 2, 0), 400);
    test.assertTrue(age(test, near) > 0, "A crop in reach grows");
    test.assertEquals(age(test, far), 0, "A crop out of reach does not");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffScarecrowDoesNothing(TestContext test) {
    test.setBlockState(new BlockPos(0, 2, 0), Homestead.SCARECROW);
    BlockPos near = new BlockPos(3, 2, 0);
    bed(test, near, 7);
    Switches.with(
        config -> config.scarecrow = false, () -> tickScarecrow(test, new BlockPos(0, 2, 0), 400));
    test.assertEquals(age(test, near), 0, "A crop beside a switched-off scarecrow");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void recipesAndDropsExist(TestContext test) {
    ServerWorld world = test.getWorld();
    for (String name : new String[] {"sprinkler", "scarecrow"}) {
      test.assertTrue(
          world.getRecipeManager().get(Identifier.of("minecrafttweaks", name)).isPresent(),
          "Recipe " + name);
    }
    BlockPos pos = test.getAbsolutePos(FARM);
    for (var block : new net.minecraft.block.Block[] {Homestead.SPRINKLER, Homestead.SCARECROW}) {
      LootContextParameterSet.Builder builder =
          new LootContextParameterSet.Builder(world)
              .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(pos))
              .add(LootContextParameters.TOOL, new ItemStack(Items.DIAMOND_PICKAXE));
      var drops = block.getDefaultState().getDroppedStacks(builder);
      test.assertTrue(
          drops.size() == 1 && drops.get(0).isOf(block.asItem()), "The block drops itself");
    }
    test.complete();
  }
}
