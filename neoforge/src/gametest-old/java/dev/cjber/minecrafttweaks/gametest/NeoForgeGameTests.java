package dev.cjber.minecrafttweaks.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("minecrafttweaks")
@PrefixGameTestTemplate(false)
public final class NeoForgeGameTests {
  static {
    TestHooks.set(new NeoForgeTestHooks());
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void coverControlsCamera(GameTestHelper test) {
    CaveCurtainTests.coverControlsCamera(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void effectFollowsCameraAndNeedsSkylight(GameTestHelper test) {
    CaveCurtainTests.effectFollowsCameraAndNeedsSkylight(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void edgeFollowsTerrain(GameTestHelper test) {
    CaveCurtainTests.edgeFollowsTerrain(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void edgeCoversSteppedTerrainAtEveryHeight(GameTestHelper test) {
    CaveCurtainTests.edgeCoversSteppedTerrainAtEveryHeight(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void vanillaPlacesThePartnerWithTheOppositeHinge(GameTestHelper test) {
    DoubleDoorTests.vanillaPlacesThePartnerWithTheOppositeHinge(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void openingOneOpensBoth(GameTestHelper test) {
    DoubleDoorTests.openingOneOpensBoth(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sneakingOpensOneDoor(GameTestHelper test) {
    DoubleDoorTests.sneakingOpensOneDoor(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void ironPartnerStaysShut(GameTestHelper test) {
    DoubleDoorTests.ironPartnerStaysShut(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sameHingeIsNotAPair(GameTestHelper test) {
    DoubleDoorTests.sameHingeIsNotAPair(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffOpensOneDoor(GameTestHelper test) {
    DoubleDoorTests.switchedOffOpensOneDoor(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void playerLandingKeepsFarmland(GameTestHelper test) {
    FarmlandTests.playerLandingKeepsFarmland(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void mobLandingKeepsFarmland(GameTestHelper test) {
    FarmlandTests.mobLandingKeepsFarmland(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void mobsTrampleWhenOnlyPlayersAreProtected(GameTestHelper test) {
    FarmlandTests.mobsTrampleWhenOnlyPlayersAreProtected(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void featherFallingOnlyNeedsTheBoots(GameTestHelper test) {
    FarmlandTests.featherFallingOnlyNeedsTheBoots(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffTramplesLikeVanilla(GameTestHelper test) {
    FarmlandTests.switchedOffTramplesLikeVanilla(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void prescriptionTracksTheFaceSlot(GameTestHelper test) {
    GlassesTests.prescriptionTracksTheFaceSlot(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void glassesCureOnlyBlindness(GameTestHelper test) {
    GlassesTests.glassesCureOnlyBlindness(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void allFramesShareTheTag(GameTestHelper test) {
    GlassesTests.allFramesShareTheTag(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void glassesAreCraftable(GameTestHelper test) {
    GlassesTests.glassesAreCraftable(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void curingBlindnessAwardsSecondSight(GameTestHelper test) {
    GlassesTests.curingBlindnessAwardsSecondSight(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void prescriptionSurvivesDeath(GameTestHelper test) {
    GlassesTests.prescriptionSurvivesDeath(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void wanderingTraderSellsRoundGlasses(GameTestHelper test) {
    GlassesTests.wanderingTraderSellsRoundGlasses(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void prescriptionSurvivesSaveAndReload(GameTestHelper test) {
    GlassesTests.prescriptionSurvivesSaveAndReload(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void attributeCommandSetsSight(GameTestHelper test) {
    GlassesTests.attributeCommandSetsSight(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void spectatorsKeepOrdinarySight(GameTestHelper test) {
    GlassesTests.spectatorsKeepOrdinarySight(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void cureRuleFollowsItsSwitch(GameTestHelper test) {
    GlassesTests.cureRuleFollowsItsSwitch(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffGlassesDoNothing(GameTestHelper test) {
    GlassesTests.switchedOffGlassesDoNothing(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void lootChestsCanDropGlasses(GameTestHelper test) {
    GlassesTests.lootChestsCanDropGlasses(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void matureWheatIsReplanted(GameTestHelper test) {
    HarvestTests.matureWheatIsReplanted(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void youngWheatIsLeftAlone(GameTestHelper test) {
    HarvestTests.youngWheatIsLeftAlone(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void replantingCostsOneSeed(GameTestHelper test) {
    HarvestTests.replantingCostsOneSeed(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void netherWartIsReplanted(GameTestHelper test) {
    HarvestTests.netherWartIsReplanted(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void cocoaKeepsItsFacing(GameTestHelper test) {
    HarvestTests.cocoaKeepsItsFacing(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sneakingDoesNotHarvest(GameTestHelper test) {
    HarvestTests.sneakingDoesNotHarvest(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffLeavesVanilla(GameTestHelper test) {
    HarvestTests.switchedOffLeavesVanilla(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void blockItemsUseTheBlockName(GameTestHelper test) {
    HomesteadTests.blockItemsUseTheBlockName(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void glassesExplainTheFaceSlotOnce(GameTestHelper test) {
    GlassesTests.glassesExplainTheFaceSlotOnce(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sprinklerWatersFarmlandInRange(GameTestHelper test) {
    HomesteadTests.sprinklerWatersFarmlandInRange(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sprinklerLeavesFarmlandOutOfRangeDry(GameTestHelper test) {
    HomesteadTests.sprinklerLeavesFarmlandOutOfRangeDry(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffSprinklerDoesNothing(GameTestHelper test) {
    HomesteadTests.switchedOffSprinklerDoesNothing(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffSprinklerStopsSpraying(GameTestHelper test) {
    HomesteadTests.switchedOffSprinklerStopsSpraying(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void scarecrowGrowsCropsInReachOnly(GameTestHelper test) {
    HomesteadTests.scarecrowGrowsCropsInReachOnly(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffScarecrowDoesNothing(GameTestHelper test) {
    HomesteadTests.switchedOffScarecrowDoesNothing(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void recipesAndDropsExist(GameTestHelper test) {
    HomesteadTests.recipesAndDropsExist(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffKeepsVanillaMessage(GameTestHelper test) {
    TntWitnessTests.switchedOffKeepsVanillaMessage(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void alreadyPoweredPlacement(GameTestHelper test) {
    TntWitnessTests.alreadyPoweredPlacement(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void separateIgniter(GameTestHelper test) {
    TntWitnessTests.separateIgniter(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void cartOnActivatorRail(GameTestHelper test) {
    TntWitnessTests.cartOnActivatorRail(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void unownedCartKeepsVanillaMessage(GameTestHelper test) {
    TntWitnessTests.unownedCartKeepsVanillaMessage(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void burningArrowOnCart(GameTestHelper test) {
    TntWitnessTests.burningArrowOnCart(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void replacedBlockIsUnowned(GameTestHelper test) {
    TntWitnessTests.replacedBlockIsUnowned(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void chainRetainsPlacer(GameTestHelper test) {
    TntWitnessTests.chainRetainsPlacer(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void spreadingFireKeepsPlacer(GameTestHelper test) {
    TntWitnessTests.spreadingFireKeepsPlacer(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void pistonMovesPlacer(GameTestHelper test) {
    TntWitnessTests.pistonMovesPlacer(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void commandSwitchesAFeature(GameTestHelper test) {
    TweaksCommandTests.commandSwitchesAFeature(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void brokenConfigKeepsFileAndSettings(GameTestHelper test) {
    TweaksCommandTests.brokenConfigKeepsFileAndSettings(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void choosingASizeShrinksThePlayer(GameTestHelper test) {
    SmallFolkTests.choosingASizeShrinksThePlayer(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sizeSurvivesRespawn(GameTestHelper test) {
    SmallFolkTests.sizeSurvivesRespawn(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void sizeSurvivesSaveAndReload(GameTestHelper test) {
    SmallFolkTests.sizeSurvivesSaveAndReload(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void oneChoiceLocksTheSize(GameTestHelper test) {
    SmallFolkTests.oneChoiceLocksTheSize(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void operatorsCanSetALockedSize(GameTestHelper test) {
    SmallFolkTests.operatorsCanSetALockedSize(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void reachAndStepStayTheSame(GameTestHelper test) {
    SmallFolkTests.reachAndStepStayTheSame(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void goblinStandsInAOneBlockGap(GameTestHelper test) {
    SmallFolkTests.goblinStandsInAOneBlockGap(test);
  }

  @GameTest(template = "empty", templateNamespace = "minecrafttweaks")
  public void switchedOffRestoresTheUsualSize(GameTestHelper test) {
    SmallFolkTests.switchedOffRestoresTheUsualSize(test);
  }
}
