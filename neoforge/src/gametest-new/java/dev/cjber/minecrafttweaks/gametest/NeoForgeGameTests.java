package dev.cjber.minecrafttweaks.gametest;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The test mod for NeoForge 1.21.11 and later, where game tests are registered by event. */
@Mod("minecrafttweaks_test")
public final class NeoForgeGameTests {
  private record Test(String id, Consumer<GameTestHelper> body) {}

  private static final List<Test> TESTS =
      List.of(
          new Test(
              "cave_curtain_tests_cover_controls_camera", CaveCurtainTests::coverControlsCamera),
          new Test(
              "cave_curtain_tests_effect_follows_camera_and_needs_skylight",
              CaveCurtainTests::effectFollowsCameraAndNeedsSkylight),
          new Test("cave_curtain_tests_edge_follows_terrain", CaveCurtainTests::edgeFollowsTerrain),
          new Test(
              "cave_curtain_tests_edge_covers_stepped_terrain_at_every_height",
              CaveCurtainTests::edgeCoversSteppedTerrainAtEveryHeight),
          new Test(
              "double_door_tests_vanilla_places_the_partner_with_the_opposite_hinge",
              DoubleDoorTests::vanillaPlacesThePartnerWithTheOppositeHinge),
          new Test(
              "double_door_tests_opening_one_opens_both", DoubleDoorTests::openingOneOpensBoth),
          new Test(
              "double_door_tests_sneaking_opens_one_door", DoubleDoorTests::sneakingOpensOneDoor),
          new Test(
              "double_door_tests_iron_partner_stays_shut", DoubleDoorTests::ironPartnerStaysShut),
          new Test(
              "double_door_tests_same_hinge_is_not_apair", DoubleDoorTests::sameHingeIsNotAPair),
          new Test(
              "double_door_tests_switched_off_opens_one_door",
              DoubleDoorTests::switchedOffOpensOneDoor),
          new Test(
              "farmland_tests_player_landing_keeps_farmland",
              FarmlandTests::playerLandingKeepsFarmland),
          new Test(
              "farmland_tests_mob_landing_keeps_farmland", FarmlandTests::mobLandingKeepsFarmland),
          new Test(
              "farmland_tests_mobs_trample_when_only_players_are_protected",
              FarmlandTests::mobsTrampleWhenOnlyPlayersAreProtected),
          new Test(
              "farmland_tests_feather_falling_only_needs_the_boots",
              FarmlandTests::featherFallingOnlyNeedsTheBoots),
          new Test(
              "farmland_tests_switched_off_tramples_like_vanilla",
              FarmlandTests::switchedOffTramplesLikeVanilla),
          new Test(
              "glasses_tests_prescription_tracks_the_face_slot",
              GlassesTests::prescriptionTracksTheFaceSlot),
          new Test(
              "glasses_tests_glasses_cure_only_blindness", GlassesTests::glassesCureOnlyBlindness),
          new Test("glasses_tests_all_frames_share_the_tag", GlassesTests::allFramesShareTheTag),
          new Test("glasses_tests_glasses_are_craftable", GlassesTests::glassesAreCraftable),
          new Test(
              "glasses_tests_curing_blindness_awards_second_sight",
              GlassesTests::curingBlindnessAwardsSecondSight),
          new Test(
              "glasses_tests_prescription_survives_death", GlassesTests::prescriptionSurvivesDeath),
          new Test(
              "glasses_tests_wandering_trader_sells_round_glasses",
              GlassesTests::wanderingTraderSellsRoundGlasses),
          new Test(
              "glasses_tests_prescription_survives_save_and_reload",
              GlassesTests::prescriptionSurvivesSaveAndReload),
          new Test(
              "glasses_tests_attribute_command_sets_sight",
              GlassesTests::attributeCommandSetsSight),
          new Test(
              "glasses_tests_spectators_keep_ordinary_sight",
              GlassesTests::spectatorsKeepOrdinarySight),
          new Test(
              "glasses_tests_cure_rule_follows_its_switch", GlassesTests::cureRuleFollowsItsSwitch),
          new Test(
              "glasses_tests_switched_off_glasses_do_nothing",
              GlassesTests::switchedOffGlassesDoNothing),
          new Test(
              "glasses_tests_loot_chests_can_drop_glasses", GlassesTests::lootChestsCanDropGlasses),
          new Test("harvest_tests_mature_wheat_is_replanted", HarvestTests::matureWheatIsReplanted),
          new Test("harvest_tests_young_wheat_is_left_alone", HarvestTests::youngWheatIsLeftAlone),
          new Test("harvest_tests_replanting_costs_one_seed", HarvestTests::replantingCostsOneSeed),
          new Test("harvest_tests_nether_wart_is_replanted", HarvestTests::netherWartIsReplanted),
          new Test("harvest_tests_cocoa_keeps_its_facing", HarvestTests::cocoaKeepsItsFacing),
          new Test("harvest_tests_sneaking_does_not_harvest", HarvestTests::sneakingDoesNotHarvest),
          new Test(
              "harvest_tests_switched_off_leaves_vanilla", HarvestTests::switchedOffLeavesVanilla),
          new Test(
              "homestead_tests_block_items_use_the_block_name",
              HomesteadTests::blockItemsUseTheBlockName),
          new Test(
              "glasses_tests_glasses_explain_the_face_slot_once",
              GlassesTests::glassesExplainTheFaceSlotOnce),
          new Test(
              "homestead_tests_sprinkler_waters_farmland_in_range",
              HomesteadTests::sprinklerWatersFarmlandInRange),
          new Test(
              "homestead_tests_sprinkler_leaves_farmland_out_of_range_dry",
              HomesteadTests::sprinklerLeavesFarmlandOutOfRangeDry),
          new Test(
              "homestead_tests_switched_off_sprinkler_does_nothing",
              HomesteadTests::switchedOffSprinklerDoesNothing),
          new Test(
              "homestead_tests_switched_off_sprinkler_stops_spraying",
              HomesteadTests::switchedOffSprinklerStopsSpraying),
          new Test(
              "homestead_tests_scarecrow_grows_crops_in_reach_only",
              HomesteadTests::scarecrowGrowsCropsInReachOnly),
          new Test(
              "homestead_tests_switched_off_scarecrow_does_nothing",
              HomesteadTests::switchedOffScarecrowDoesNothing),
          new Test("homestead_tests_recipes_and_drops_exist", HomesteadTests::recipesAndDropsExist),
          new Test(
              "tnt_witness_tests_switched_off_keeps_vanilla_message",
              TntWitnessTests::switchedOffKeepsVanillaMessage),
          new Test(
              "tnt_witness_tests_already_powered_placement",
              TntWitnessTests::alreadyPoweredPlacement),
          new Test("tnt_witness_tests_separate_igniter", TntWitnessTests::separateIgniter),
          new Test(
              "tnt_witness_tests_cart_on_activator_rail", TntWitnessTests::cartOnActivatorRail),
          new Test(
              "tnt_witness_tests_unowned_cart_keeps_vanilla_message",
              TntWitnessTests::unownedCartKeepsVanillaMessage),
          new Test("tnt_witness_tests_burning_arrow_on_cart", TntWitnessTests::burningArrowOnCart),
          new Test(
              "tnt_witness_tests_replaced_block_is_unowned",
              TntWitnessTests::replacedBlockIsUnowned),
          new Test("tnt_witness_tests_chain_retains_placer", TntWitnessTests::chainRetainsPlacer),
          new Test(
              "tnt_witness_tests_spreading_fire_keeps_placer",
              TntWitnessTests::spreadingFireKeepsPlacer),
          new Test("tnt_witness_tests_piston_moves_placer", TntWitnessTests::pistonMovesPlacer),
          new Test(
              "tweaks_command_tests_command_switches_afeature",
              TweaksCommandTests::commandSwitchesAFeature),
          new Test(
              "tweaks_command_tests_broken_config_keeps_file_and_settings",
              TweaksCommandTests::brokenConfigKeepsFileAndSettings),
          new Test(
              "small_folk_tests_choosing_a_size_shrinks_the_player",
              SmallFolkTests::choosingASizeShrinksThePlayer),
          new Test("small_folk_tests_size_survives_respawn", SmallFolkTests::sizeSurvivesRespawn),
          new Test(
              "small_folk_tests_size_survives_save_and_reload",
              SmallFolkTests::sizeSurvivesSaveAndReload),
          new Test(
              "small_folk_tests_one_choice_locks_the_size", SmallFolkTests::oneChoiceLocksTheSize),
          new Test(
              "small_folk_tests_operators_can_set_a_locked_size",
              SmallFolkTests::operatorsCanSetALockedSize),
          new Test(
              "small_folk_tests_reach_and_step_stay_the_same",
              SmallFolkTests::reachAndStepStayTheSame),
          new Test(
              "small_folk_tests_goblin_stands_in_a_one_block_gap",
              SmallFolkTests::goblinStandsInAOneBlockGap),
          new Test(
              "small_folk_tests_switched_off_restores_the_usual_size",
              SmallFolkTests::switchedOffRestoresTheUsualSize));

  public NeoForgeGameTests(IEventBus modBus) {
    modBus.addListener(RegisterGameTestsEvent.class, NeoForgeGameTests::register);
  }

  @SuppressWarnings({"removal", "rawtypes", "unchecked"})
  private static void register(RegisterGameTestsEvent event) {
    TestHooks.set(new NeoForgeTestHooks());
    Identifier empty = Identifier.fromNamespaceAndPath("minecrafttweaks", "empty");
    Holder environment = event.registerEnvironment(empty, new TestEnvironmentDefinition.AllOf());
    for (Test test : TESTS) {
      TestData data = new TestData(environment, empty, 300, 0, true, Rotation.NONE);
      event.registerTest(
          Identifier.fromNamespaceAndPath("minecrafttweaks", test.id()),
          testData -> new MethodGameTest(testData, test.body()),
          data);
    }
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static final class MethodGameTest extends GameTestInstance {
    private final Consumer<GameTestHelper> body;

    private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
      super(data);
      this.body = body;
    }

    @Override
    public void run(GameTestHelper helper) {
      body.accept(helper);
    }

    @Override
    public MapCodec<? extends GameTestInstance> codec() {
      return FunctionGameTestInstance.CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
      return Component.literal("Homestead Tweaks game test");
    }
  }
}
