package dev.cjber.minecrafttweaks.gametest;

import com.mojang.serialization.MapCodec;
import java.lang.reflect.InvocationTargetException;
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
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

public final class NeoForgeGameTests {
  private static final String[][] TESTS = {
    {"CaveCurtainTests", "coverControlsCamera", "cave_curtain_tests_cover_controls_camera"},
    {
      "CaveCurtainTests",
      "effectFollowsCameraAndNeedsSkylight",
      "cave_curtain_tests_effect_follows_camera_and_needs_skylight"
    },
    {"CaveCurtainTests", "edgeFollowsTerrain", "cave_curtain_tests_edge_follows_terrain"},
    {
      "CaveCurtainTests",
      "edgeCoversSteppedTerrainAtEveryHeight",
      "cave_curtain_tests_edge_covers_stepped_terrain_at_every_height"
    },
    {
      "DoubleDoorTests",
      "vanillaPlacesThePartnerWithTheOppositeHinge",
      "double_door_tests_vanilla_places_the_partner_with_the_opposite_hinge"
    },
    {"DoubleDoorTests", "openingOneOpensBoth", "double_door_tests_opening_one_opens_both"},
    {"DoubleDoorTests", "sneakingOpensOneDoor", "double_door_tests_sneaking_opens_one_door"},
    {"DoubleDoorTests", "ironPartnerStaysShut", "double_door_tests_iron_partner_stays_shut"},
    {"DoubleDoorTests", "sameHingeIsNotAPair", "double_door_tests_same_hinge_is_not_apair"},
    {"DoubleDoorTests", "switchedOffOpensOneDoor", "double_door_tests_switched_off_opens_one_door"},
    {"FarmlandTests", "playerLandingKeepsFarmland", "farmland_tests_player_landing_keeps_farmland"},
    {"FarmlandTests", "mobLandingKeepsFarmland", "farmland_tests_mob_landing_keeps_farmland"},
    {
      "FarmlandTests",
      "mobsTrampleWhenOnlyPlayersAreProtected",
      "farmland_tests_mobs_trample_when_only_players_are_protected"
    },
    {
      "FarmlandTests",
      "featherFallingOnlyNeedsTheBoots",
      "farmland_tests_feather_falling_only_needs_the_boots"
    },
    {
      "FarmlandTests",
      "switchedOffTramplesLikeVanilla",
      "farmland_tests_switched_off_tramples_like_vanilla"
    },
    {
      "GlassesTests",
      "prescriptionTracksTheFaceSlot",
      "glasses_tests_prescription_tracks_the_face_slot"
    },
    {"GlassesTests", "glassesCureOnlyBlindness", "glasses_tests_glasses_cure_only_blindness"},
    {"GlassesTests", "allFramesShareTheTag", "glasses_tests_all_frames_share_the_tag"},
    {"GlassesTests", "glassesAreCraftable", "glasses_tests_glasses_are_craftable"},
    {
      "GlassesTests",
      "curingBlindnessAwardsSecondSight",
      "glasses_tests_curing_blindness_awards_second_sight"
    },
    {"GlassesTests", "prescriptionSurvivesDeath", "glasses_tests_prescription_survives_death"},
    {
      "GlassesTests",
      "wanderingTraderSellsRoundGlasses",
      "glasses_tests_wandering_trader_sells_round_glasses"
    },
    {
      "GlassesTests",
      "prescriptionSurvivesSaveAndReload",
      "glasses_tests_prescription_survives_save_and_reload"
    },
    {"GlassesTests", "attributeCommandSetsSight", "glasses_tests_attribute_command_sets_sight"},
    {"GlassesTests", "spectatorsKeepOrdinarySight", "glasses_tests_spectators_keep_ordinary_sight"},
    {"GlassesTests", "cureRuleFollowsItsSwitch", "glasses_tests_cure_rule_follows_its_switch"},
    {
      "GlassesTests", "switchedOffGlassesDoNothing", "glasses_tests_switched_off_glasses_do_nothing"
    },
    {"GlassesTests", "lootChestsCanDropGlasses", "glasses_tests_loot_chests_can_drop_glasses"},
    {"HarvestTests", "matureWheatIsReplanted", "harvest_tests_mature_wheat_is_replanted"},
    {"HarvestTests", "youngWheatIsLeftAlone", "harvest_tests_young_wheat_is_left_alone"},
    {"HarvestTests", "replantingCostsOneSeed", "harvest_tests_replanting_costs_one_seed"},
    {"HarvestTests", "netherWartIsReplanted", "harvest_tests_nether_wart_is_replanted"},
    {"HarvestTests", "cocoaKeepsItsFacing", "harvest_tests_cocoa_keeps_its_facing"},
    {"HarvestTests", "sneakingDoesNotHarvest", "harvest_tests_sneaking_does_not_harvest"},
    {"HarvestTests", "switchedOffLeavesVanilla", "harvest_tests_switched_off_leaves_vanilla"},
    {
      "HomesteadTests",
      "sprinklerWatersFarmlandInRange",
      "homestead_tests_sprinkler_waters_farmland_in_range"
    },
    {
      "HomesteadTests",
      "sprinklerLeavesFarmlandOutOfRangeDry",
      "homestead_tests_sprinkler_leaves_farmland_out_of_range_dry"
    },
    {
      "HomesteadTests",
      "switchedOffSprinklerDoesNothing",
      "homestead_tests_switched_off_sprinkler_does_nothing"
    },
    {
      "HomesteadTests",
      "scarecrowGrowsCropsInReachOnly",
      "homestead_tests_scarecrow_grows_crops_in_reach_only"
    },
    {
      "HomesteadTests",
      "switchedOffScarecrowDoesNothing",
      "homestead_tests_switched_off_scarecrow_does_nothing"
    },
    {"HomesteadTests", "recipesAndDropsExist", "homestead_tests_recipes_and_drops_exist"},
    {
      "TntWitnessTests",
      "switchedOffKeepsVanillaMessage",
      "tnt_witness_tests_switched_off_keeps_vanilla_message"
    },
    {"TntWitnessTests", "alreadyPoweredPlacement", "tnt_witness_tests_already_powered_placement"},
    {"TntWitnessTests", "separateIgniter", "tnt_witness_tests_separate_igniter"},
    {"TntWitnessTests", "cartOnActivatorRail", "tnt_witness_tests_cart_on_activator_rail"},
    {
      "TntWitnessTests",
      "unownedCartKeepsVanillaMessage",
      "tnt_witness_tests_unowned_cart_keeps_vanilla_message"
    },
    {"TntWitnessTests", "burningArrowOnCart", "tnt_witness_tests_burning_arrow_on_cart"},
    {"TntWitnessTests", "replacedBlockIsUnowned", "tnt_witness_tests_replaced_block_is_unowned"},
    {"TntWitnessTests", "chainRetainsPlacer", "tnt_witness_tests_chain_retains_placer"},
    {
      "TntWitnessTests", "spreadingFireKeepsPlacer", "tnt_witness_tests_spreading_fire_keeps_placer"
    },
    {"TntWitnessTests", "pistonMovesPlacer", "tnt_witness_tests_piston_moves_placer"},
    {
      "TweaksCommandTests",
      "commandSwitchesAFeature",
      "tweaks_command_tests_command_switches_afeature"
    },
  };

  private NeoForgeGameTests() {}

  @SuppressWarnings({"removal", "rawtypes", "unchecked"})
  public static void register(RegisterGameTestsEvent event) {
    TestHooks.set(new NeoForgeTestHooks());
    Holder environment =
        event.registerEnvironment(
            Identifier.fromNamespaceAndPath("minecrafttweaks", "empty"),
            new TestEnvironmentDefinition.AllOf());
    for (String[] test : TESTS) {
      Consumer<GameTestHelper> body =
          helper -> {
            try {
              Class<?> type = Class.forName("dev.cjber.minecrafttweaks.gametest." + test[0]);
              type.getMethod(test[1], GameTestHelper.class).invoke(null, helper);
            } catch (InvocationTargetException e) {
              if (e.getCause() instanceof RuntimeException runtime) {
                throw runtime;
              }
              throw new RuntimeException(e.getCause());
            } catch (ReflectiveOperationException e) {
              throw new RuntimeException(e);
            }
          };
      TestData data =
          new TestData(
              environment,
              Identifier.fromNamespaceAndPath("minecrafttweaks", "empty"),
              300,
              0,
              true,
              Rotation.NONE);
      event.registerTest(
          Identifier.fromNamespaceAndPath("minecrafttweaks", test[2]),
          testData -> new MethodGameTest(testData, body),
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
