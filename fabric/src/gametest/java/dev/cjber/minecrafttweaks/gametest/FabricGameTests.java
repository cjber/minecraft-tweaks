package dev.cjber.minecrafttweaks.gametest;

//? if <1.21.11 {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//?} else {
/*import net.fabricmc.fabric.api.gametest.v1.GameTest;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
public final class FabricGameTests implements FabricGameTest {
//?} else {
/*public final class FabricGameTests {
*///?}
  static {
    TestHooks.set(new FabricTestHooks());
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void coverControlsCamera(GameTestHelper test) {
    CaveCurtainTests.coverControlsCamera(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void effectFollowsCameraAndNeedsSkylight(GameTestHelper test) {
    CaveCurtainTests.effectFollowsCameraAndNeedsSkylight(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void edgeFollowsTerrain(GameTestHelper test) {
    CaveCurtainTests.edgeFollowsTerrain(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void edgeCoversSteppedTerrainAtEveryHeight(GameTestHelper test) {
    CaveCurtainTests.edgeCoversSteppedTerrainAtEveryHeight(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void vanillaPlacesThePartnerWithTheOppositeHinge(GameTestHelper test) {
    DoubleDoorTests.vanillaPlacesThePartnerWithTheOppositeHinge(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void openingOneOpensBoth(GameTestHelper test) {
    DoubleDoorTests.openingOneOpensBoth(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sneakingOpensOneDoor(GameTestHelper test) {
    DoubleDoorTests.sneakingOpensOneDoor(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void ironPartnerStaysShut(GameTestHelper test) {
    DoubleDoorTests.ironPartnerStaysShut(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sameHingeIsNotAPair(GameTestHelper test) {
    DoubleDoorTests.sameHingeIsNotAPair(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffOpensOneDoor(GameTestHelper test) {
    DoubleDoorTests.switchedOffOpensOneDoor(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void playerLandingKeepsFarmland(GameTestHelper test) {
    FarmlandTests.playerLandingKeepsFarmland(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void mobLandingKeepsFarmland(GameTestHelper test) {
    FarmlandTests.mobLandingKeepsFarmland(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void mobsTrampleWhenOnlyPlayersAreProtected(GameTestHelper test) {
    FarmlandTests.mobsTrampleWhenOnlyPlayersAreProtected(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void featherFallingOnlyNeedsTheBoots(GameTestHelper test) {
    FarmlandTests.featherFallingOnlyNeedsTheBoots(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffTramplesLikeVanilla(GameTestHelper test) {
    FarmlandTests.switchedOffTramplesLikeVanilla(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void prescriptionTracksTheFaceSlot(GameTestHelper test) {
    GlassesTests.prescriptionTracksTheFaceSlot(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void glassesCureOnlyBlindness(GameTestHelper test) {
    GlassesTests.glassesCureOnlyBlindness(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void allFramesShareTheTag(GameTestHelper test) {
    GlassesTests.allFramesShareTheTag(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void glassesAreCraftable(GameTestHelper test) {
    GlassesTests.glassesAreCraftable(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void curingBlindnessAwardsSecondSight(GameTestHelper test) {
    GlassesTests.curingBlindnessAwardsSecondSight(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void prescriptionSurvivesDeath(GameTestHelper test) {
    GlassesTests.prescriptionSurvivesDeath(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void wanderingTraderSellsRoundGlasses(GameTestHelper test) {
    GlassesTests.wanderingTraderSellsRoundGlasses(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void prescriptionSurvivesSaveAndReload(GameTestHelper test) {
    GlassesTests.prescriptionSurvivesSaveAndReload(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void attributeCommandSetsSight(GameTestHelper test) {
    GlassesTests.attributeCommandSetsSight(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void spectatorsKeepOrdinarySight(GameTestHelper test) {
    GlassesTests.spectatorsKeepOrdinarySight(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void cureRuleFollowsItsSwitch(GameTestHelper test) {
    GlassesTests.cureRuleFollowsItsSwitch(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffGlassesDoNothing(GameTestHelper test) {
    GlassesTests.switchedOffGlassesDoNothing(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void lootChestsCanDropGlasses(GameTestHelper test) {
    GlassesTests.lootChestsCanDropGlasses(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void matureWheatIsReplanted(GameTestHelper test) {
    HarvestTests.matureWheatIsReplanted(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void youngWheatIsLeftAlone(GameTestHelper test) {
    HarvestTests.youngWheatIsLeftAlone(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void replantingCostsOneSeed(GameTestHelper test) {
    HarvestTests.replantingCostsOneSeed(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void netherWartIsReplanted(GameTestHelper test) {
    HarvestTests.netherWartIsReplanted(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void cocoaKeepsItsFacing(GameTestHelper test) {
    HarvestTests.cocoaKeepsItsFacing(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sneakingDoesNotHarvest(GameTestHelper test) {
    HarvestTests.sneakingDoesNotHarvest(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffLeavesVanilla(GameTestHelper test) {
    HarvestTests.switchedOffLeavesVanilla(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void blockItemsUseTheBlockName(GameTestHelper test) {
    HomesteadTests.blockItemsUseTheBlockName(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void glassesExplainTheFaceSlotOnce(GameTestHelper test) {
    GlassesTests.glassesExplainTheFaceSlotOnce(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sprinklerWatersFarmlandInRange(GameTestHelper test) {
    HomesteadTests.sprinklerWatersFarmlandInRange(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sprinklerLeavesFarmlandOutOfRangeDry(GameTestHelper test) {
    HomesteadTests.sprinklerLeavesFarmlandOutOfRangeDry(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffSprinklerDoesNothing(GameTestHelper test) {
    HomesteadTests.switchedOffSprinklerDoesNothing(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffSprinklerStopsSpraying(GameTestHelper test) {
    HomesteadTests.switchedOffSprinklerStopsSpraying(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void scarecrowGrowsCropsInReachOnly(GameTestHelper test) {
    HomesteadTests.scarecrowGrowsCropsInReachOnly(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffScarecrowDoesNothing(GameTestHelper test) {
    HomesteadTests.switchedOffScarecrowDoesNothing(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void recipesAndDropsExist(GameTestHelper test) {
    HomesteadTests.recipesAndDropsExist(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffKeepsVanillaMessage(GameTestHelper test) {
    TntWitnessTests.switchedOffKeepsVanillaMessage(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void alreadyPoweredPlacement(GameTestHelper test) {
    TntWitnessTests.alreadyPoweredPlacement(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void separateIgniter(GameTestHelper test) {
    TntWitnessTests.separateIgniter(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void cartOnActivatorRail(GameTestHelper test) {
    TntWitnessTests.cartOnActivatorRail(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void unownedCartKeepsVanillaMessage(GameTestHelper test) {
    TntWitnessTests.unownedCartKeepsVanillaMessage(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void burningArrowOnCart(GameTestHelper test) {
    TntWitnessTests.burningArrowOnCart(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void replacedBlockIsUnowned(GameTestHelper test) {
    TntWitnessTests.replacedBlockIsUnowned(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void chainRetainsPlacer(GameTestHelper test) {
    TntWitnessTests.chainRetainsPlacer(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void spreadingFireKeepsPlacer(GameTestHelper test) {
    TntWitnessTests.spreadingFireKeepsPlacer(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void pistonMovesPlacer(GameTestHelper test) {
    TntWitnessTests.pistonMovesPlacer(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void commandSwitchesAFeature(GameTestHelper test) {
    TweaksCommandTests.commandSwitchesAFeature(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void brokenConfigKeepsFileAndSettings(GameTestHelper test) {
    TweaksCommandTests.brokenConfigKeepsFileAndSettings(test);
  }
  //? if >=1.21 {
  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void choosingASizeShrinksThePlayer(GameTestHelper test) {
    SmallFolkTests.choosingASizeShrinksThePlayer(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sizeSurvivesRespawn(GameTestHelper test) {
    SmallFolkTests.sizeSurvivesRespawn(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void sizeSurvivesSaveAndReload(GameTestHelper test) {
    SmallFolkTests.sizeSurvivesSaveAndReload(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void oneChoiceLocksTheSize(GameTestHelper test) {
    SmallFolkTests.oneChoiceLocksTheSize(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void operatorsCanSetALockedSize(GameTestHelper test) {
    SmallFolkTests.operatorsCanSetALockedSize(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void reachAndStepStayTheSame(GameTestHelper test) {
    SmallFolkTests.reachAndStepStayTheSame(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void goblinStandsInAOneBlockGap(GameTestHelper test) {
    SmallFolkTests.goblinStandsInAOneBlockGap(test);
  }

  //? if <1.21.11 {
  @GameTest(template = EMPTY_STRUCTURE)
  //?} else {
  /*@GameTest
  *///?}
  public void switchedOffRestoresTheUsualSize(GameTestHelper test) {
    SmallFolkTests.switchedOffRestoresTheUsualSize(test);
  }
  //?}
}
