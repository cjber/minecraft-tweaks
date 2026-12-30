package dev.cjber.minecrafttweaks.gametest;

import dev.architectury.event.events.common.PlayerEvent;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.Ids;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("removal")
final class GlassesTests {
  private GlassesTests() {}

  public static void prescriptionTracksTheFaceSlot(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Glasses");
    ServerPlayer other = Players.named(test, "Glasses");
    UnaidedSight.setSight(player, 12);
    player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
    test.assertTrue(
        TestHooks.get().wearInWrongSlot(player, new ItemStack(Glasses.SQUARE.get())),
        "Square glasses sit in another accessory slot");
    var stack = new ItemStack(Glasses.ROUND.get());
    player.getInventory().setItem(0, stack);
    Glasses.updateSight(player);
    Glasses.updateSight(other);
    test.assertFalse(PlatformHooks.get().isWearingGlasses(player), "Only the glasses slot counts");
    test.assertTrue(Glasses.hasUnaided(player), "Unaided blindness applies");
    test.assertFalse(Glasses.hasUnaided(other), "Another player is unaffected");

    test.assertTrue(TestHooks.get().equipGlasses(player, stack), "Round glasses equip");
    test.assertTrue(PlatformHooks.get().isWearingGlasses(player), "Glasses enter their slot");
    Glasses.updateSight(player);
    test.assertFalse(Glasses.hasUnaided(player), "Glasses clear unaided blindness");
    test.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).getItem() == Items.IRON_HELMET, "Helmet stays on");

    TestHooks.get().clearGlasses(player);
    Glasses.updateSight(player);
    test.assertTrue(Glasses.hasUnaided(player), "Blindness returns without them");
    UnaidedSight.setSight(player, 0);
    Glasses.updateSight(player);
    test.assertFalse(Glasses.hasUnaided(player), "No prescription, no effect");
    test.succeed();
  }

  public static void glassesCureOnlyBlindness(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Glasses");
    TestSupport.addBlindness(player, 300);
    TestSupport.addSpeed(player, 300);
    Glasses.updateSight(player);
    test.assertTrue(player.hasEffect(MobEffects.BLINDNESS), "Bare-faced stays blind");
    test.assertTrue(TestHooks.get().equipGlasses(player, new ItemStack(Glasses.SQUARE.get())), "Square equips");
    Glasses.updateSight(player);
    test.assertFalse(player.hasEffect(MobEffects.BLINDNESS), "Blindness cleared");
    test.assertTrue(TestSupport.hasSpeed(player), "Other effects stay");
    test.succeed();
  }

  public static void allFramesShareTheTag(GameTestHelper test) {
    test.assertTrue(TestSupport.inTag(new ItemStack(Glasses.ROUND.get()), Glasses.TAG), "Round in tag");
    test.assertTrue(TestSupport.inTag(new ItemStack(Glasses.SQUARE.get()), Glasses.TAG), "Square in tag");
    test.assertTrue(TestSupport.inTag(new ItemStack(Glasses.HALF_MOON.get()), Glasses.TAG), "Half-moon in tag");
    test.assertFalse(TestSupport.inTag(new ItemStack(Items.IRON_HELMET), Glasses.TAG), "Helmet not in tag");
    test.succeed();
  }

  private static void checkRecipe(
      GameTestHelper test, String path, Item expected) {
    //? if <1.21 {
    /*var recipe = test.getLevel().getServer().getRecipeManager().byKey(Ids.of(path));
    test.assertTrue(recipe.isPresent(), "Recipe for " + expected + " exists");
    test.assertTrue(
        recipe.get().getResultItem(test.getLevel().registryAccess()).getItem() == expected,
        "Recipe makes " + expected);
    *///?} elif <1.21.11 {
    var recipe = test.getLevel().getServer().getRecipeManager().byKey(Ids.of(path));
    test.assertTrue(recipe.isPresent(), "Recipe for " + expected + " exists");
    test.assertTrue(
        recipe.get().value().getResultItem(test.getLevel().registryAccess()).getItem() == expected,
        "Recipe makes " + expected);
    //?} else {
    /*var key =
        net.minecraft.resources.ResourceKey.create(
            Registries.RECIPE, Ids.of(path));
    var recipe = test.getLevel().getServer().getRecipeManager().byKey(key);
    test.assertTrue(recipe.isPresent(), "Recipe for " + expected + " exists");
    boolean makes =
        recipe.get().value().display().stream()
            .anyMatch(
                display ->
                    display
                            .result()
                            .resolveForFirstStack(
                                net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(
                                    test.getLevel()))
                            .getItem()
                        == expected);
    test.assertTrue(makes, "Recipe makes " + expected);
    *///?}
  }

  public static void glassesAreCraftable(GameTestHelper test) {
    checkRecipe(test, "round_glasses", Glasses.ROUND.get());
    checkRecipe(test, "square_glasses", Glasses.SQUARE.get());
    checkRecipe(test, "half_moon_glasses", Glasses.HALF_MOON.get());
    test.succeed();
  }

  public static void glassesExplainTheFaceSlotOnce(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Glasses");
    var stack = new ItemStack(Glasses.ROUND.get());
    //? if <1.21 {
    /*var lines = stack.getTooltipLines(player, TooltipFlag.NORMAL);
    *///?} else {
    var lines =
        stack.getTooltipLines(
            Item.TooltipContext.of(test.getLevel()), player, TooltipFlag.NORMAL);
    //?}
    TestSupport.assertEqual(
        test,
        (int)
            lines.stream()
                .filter(
                    line ->
                        line.getContents() instanceof TranslatableContents text
                            && text.getKey().equals("tooltip.clearsight.glasses"))
                .count(),
        1,
        "Face slot tooltip lines");
    test.succeed();
  }

  public static void curingBlindnessAwardsSecondSight(GameTestHelper test) {
    ServerPlayer player = Players.advancement(test);
    TestSupport.addBlindness(player, 200);
    var server = test.getLevel().getServer();
    player.getAdvancements().reload(server.getAdvancements());
    test.assertTrue(TestHooks.get().equipGlasses(player, new ItemStack(Glasses.ROUND.get())), "Round equips");
    Glasses.updateSight(player);
    test.assertFalse(player.hasEffect(MobEffects.BLINDNESS), "Blindness cured");
    //? if <1.21 {
    /*var advancement = server.getAdvancements().getAdvancement(Ids.of("second_sight"));
    test.assertTrue(advancement != null, "Second Sight exists");
    test.assertTrue(
        player.getAdvancements().getOrStartProgress(advancement).isDone(), "Second Sight awarded");
    *///?} else {
    var advancement = server.getAdvancements().get(Ids.of("second_sight"));
    test.assertTrue(advancement != null, "Second Sight exists");
    test.assertTrue(
        player.getAdvancements().getOrStartProgress(advancement).isDone(), "Second Sight awarded");
    //?}
    test.succeed();
  }

  public static void prescriptionSurvivesDeath(GameTestHelper test) {
    ServerPlayer oldPlayer = Players.named(test, "Glasses");
    ServerPlayer newPlayer = Players.named(test, "Glasses");
    UnaidedSight.setSight(oldPlayer, 12);
    PlayerEvent.PLAYER_CLONE.invoker().clone(oldPlayer, newPlayer, false);
    test.assertTrue(UnaidedSight.sight(newPlayer) == 12.0, "Kept on respawn");
    test.succeed();
  }

  public static void wanderingTraderSellsRoundGlasses(GameTestHelper test) {
    test.assertTrue(
        TestHooks.get().hasWanderingGlassesOffer(test.getLevel()),
        "Round glasses are on offer");
    test.succeed();
  }

  public static void prescriptionSurvivesSaveAndReload(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Glasses");
    UnaidedSight.setSight(player, 12);
    Glasses.updateSight(player);
    test.assertTrue(Glasses.hasUnaided(player), "Prescription applies");
    var tag = TestSupport.save(test, player);
    ServerPlayer reloaded = Players.named(test, "Glasses");
    TestSupport.load(test, reloaded, tag);
    test.assertTrue(UnaidedSight.sight(reloaded) == 12.0, "Value persists");
    test.assertTrue(Glasses.hasUnaided(reloaded), "Effect survives reload");
    test.assertTrue(
        TestHooks.get().equipGlasses(reloaded, new ItemStack(Glasses.ROUND.get())), "Round equips");
    Glasses.updateSight(reloaded);
    test.assertFalse(Glasses.hasUnaided(reloaded), "Glasses clear unaided blindness");
    test.succeed();
  }

  public static void attributeCommandSetsSight(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Glasses");
    var server = test.getLevel().getServer();
    server
        .getCommands()
        .performPrefixedCommand(
            server.createCommandSourceStack().withEntity(player).withSuppressedOutput(),
            "attribute @s clearsight:unaided_sight base set 12");
    test.assertTrue(UnaidedSight.sight(player) == 12.0, "Value set");
    player.doTick();
    test.assertTrue(Glasses.hasUnaided(player), "Effect follows the command");
    test.succeed();
  }

  public static void spectatorsKeepOrdinarySight(GameTestHelper test) {
    ServerPlayer player = Players.named(test, "Glasses");
    player.setGameMode(GameType.SPECTATOR);
    UnaidedSight.setSight(player, 12);
    Glasses.updateSight(player);
    test.assertFalse(Glasses.hasUnaided(player), "Spectator is unaffected");
    test.succeed();
  }

  public static void cureRuleFollowsItsSwitch(GameTestHelper test) {
    Switches.with(
        config -> config.glassesCureBlindness = false,
        () -> {
          ServerPlayer player = Players.named(test, "Glasses");
          TestSupport.addBlindness(player, 300);
          test.assertTrue(TestHooks.get().equipGlasses(player, new ItemStack(Glasses.SQUARE.get())), "Equips");
          Glasses.updateSight(player);
          test.assertTrue(player.hasEffect(MobEffects.BLINDNESS), "Not cured when off");
          Switches.with(
              config -> config.glassesCureBlindness = true,
              () -> {
                Glasses.updateSight(player);
                test.assertFalse(player.hasEffect(MobEffects.BLINDNESS), "Cured when on");
              });
        });
    test.succeed();
  }

  public static void switchedOffGlassesDoNothing(GameTestHelper test) {
    Switches.with(
        config -> config.glasses = false,
        () -> {
          ServerPlayer player = Players.named(test, "Glasses");
          UnaidedSight.setSight(player, 12);
          TestSupport.addBlindness(player, 300);
          TestHooks.get().equipGlasses(player, new ItemStack(Glasses.ROUND.get()));
          Glasses.updateSight(player);
          test.assertFalse(Glasses.hasUnaided(player), "No unaided blindness");
          test.assertTrue(player.hasEffect(MobEffects.BLINDNESS), "Blindness stays");
        });
    test.succeed();
  }

  public static void lootChestsCanDropGlasses(GameTestHelper test) {
    chestDrops(test, BuiltInLootTables.VILLAGE_CARTOGRAPHER, Glasses.ROUND.get());
    chestDrops(test, BuiltInLootTables.VILLAGE_TOOLSMITH, Glasses.SQUARE.get());
    chestDrops(test, BuiltInLootTables.STRONGHOLD_LIBRARY, Glasses.HALF_MOON.get());
    test.succeed();
  }

  //? if <1.21 {
  /*private static void chestDrops(GameTestHelper test, net.minecraft.resources.ResourceLocation key, Item expected) {
    LootTable table = test.getLevel().getServer().getLootData().getLootTable(key);
    checkDrops(test, table, expected);
  }
  *///?} else {
  private static void chestDrops(GameTestHelper test, net.minecraft.resources.ResourceKey<LootTable> key, Item expected) {
    LootTable table = test.getLevel().getServer().reloadableRegistries().getLootTable(key);
    checkDrops(test, table, expected);
  }
  //?}

  private static void checkDrops(GameTestHelper test, LootTable table, Item expected) {
    LootParams parameters =
        new LootParams.Builder(test.getLevel())
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(new BlockPos(1, 1, 1)))
            .withLuck(0.0F)
            .create(LootContextParamSets.CHEST);
    boolean found = false;
    for (long seed = 0; seed < 100 && !found; seed++) {
      for (ItemStack stack : table.getRandomItems(parameters, seed)) {
        found |= stack.getItem() == expected;
      }
    }
    test.assertTrue(found, "Chest never drops " + expected);
  }
}
