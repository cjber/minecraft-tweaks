package dev.cjber.minecrafttweaks;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class GlassesTests implements FabricGameTest {
  private static Identifier id(String path) {
    return Identifier.of("clearsight", path);
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void prescriptionTracksTheFaceSlot(TestContext test) {
    var player = Players.named(test, "Glasses");
    var other = Players.named(test, "Glasses");
    player.getAttributeInstance(UnaidedSight.ATTRIBUTE).setBaseValue(12);
    player.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
    var slots = TrinketsApi.getTrinketComponent(player).orElseThrow().getInventory();
    slots.get("chest").get("necklace").setStack(0, new ItemStack(Glasses.SQUARE));
    var stack = new ItemStack(Glasses.ROUND);
    player.getInventory().setStack(0, stack);
    Glasses.updateSight(player);
    Glasses.updateSight(other);
    test.assertTrue(player.hasStatusEffect(Glasses.unaided()), "Unaided blindness applies");
    test.assertFalse(other.hasStatusEffect(Glasses.unaided()), "Another player is unaffected");

    test.assertTrue(TrinketItem.equipItem(player, stack), "Round glasses equip");
    var face = slots.get("head").get("face");
    test.assertTrue(face.getStack(0).isOf(Glasses.ROUND), "Glasses enter head/face");
    Glasses.updateSight(player);
    test.assertFalse(player.hasStatusEffect(Glasses.unaided()), "Glasses clear unaided blindness");
    test.assertTrue(
        player.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.IRON_HELMET), "Helmet stays on");

    face.removeStack(0);
    Glasses.updateSight(player);
    test.assertTrue(player.hasStatusEffect(Glasses.unaided()), "Blindness returns without them");
    player.getAttributeInstance(UnaidedSight.ATTRIBUTE).setBaseValue(0);
    Glasses.updateSight(player);
    test.assertFalse(player.hasStatusEffect(Glasses.unaided()), "No prescription, no effect");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void glassesCureOnlyBlindness(TestContext test) {
    var player = Players.named(test, "Glasses");
    player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 300));
    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300));
    Glasses.updateSight(player);
    test.assertTrue(player.hasStatusEffect(StatusEffects.BLINDNESS), "Bare-faced stays blind");
    test.assertTrue(TrinketItem.equipItem(player, new ItemStack(Glasses.SQUARE)), "Square equips");
    Glasses.updateSight(player);
    test.assertFalse(player.hasStatusEffect(StatusEffects.BLINDNESS), "Blindness cleared");
    test.assertTrue(player.hasStatusEffect(StatusEffects.SPEED), "Other effects stay");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void allFramesShareTheTag(TestContext test) {
    test.assertTrue(new ItemStack(Glasses.ROUND).isIn(Glasses.TAG), "Round in tag");
    test.assertTrue(new ItemStack(Glasses.SQUARE).isIn(Glasses.TAG), "Square in tag");
    test.assertTrue(new ItemStack(Glasses.HALF_MOON).isIn(Glasses.TAG), "Half-moon in tag");
    test.assertFalse(new ItemStack(Items.IRON_HELMET).isIn(Glasses.TAG), "Helmet not in tag");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void glassesAreCraftable(TestContext test) {
    var recipes = test.getWorld().getRecipeManager();
    var registry = test.getWorld().getRegistryManager();
    check(test, recipes.get(id("round_glasses")), Glasses.ROUND, registry);
    check(test, recipes.get(id("square_glasses")), Glasses.SQUARE, registry);
    check(test, recipes.get(id("half_moon_glasses")), Glasses.HALF_MOON, registry);
    test.complete();
  }

  private static void check(
      TestContext test,
      java.util.Optional<? extends net.minecraft.recipe.RecipeEntry<?>> recipe,
      Item expected,
      net.minecraft.registry.DynamicRegistryManager registry) {
    test.assertTrue(recipe.isPresent(), "Recipe for " + expected + " exists");
    test.assertTrue(
        recipe.get().value().getResult(registry).isOf(expected), "Recipe makes " + expected);
  }

  // Fabric's FakePlayer has no advancement tracker, so this one uses the mock server player.
  @SuppressWarnings("removal")
  @GameTest(templateName = EMPTY_STRUCTURE)
  public void curingBlindnessAwardsSecondSight(TestContext test) {
    ServerPlayerEntity player = test.createMockCreativeServerPlayerInWorld();
    player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 200, 0));
    var server = test.getWorld().getServer();
    player.getAdvancementTracker().reload(server.getAdvancementLoader());
    test.assertTrue(TrinketItem.equipItem(player, new ItemStack(Glasses.ROUND)), "Round equips");
    Glasses.updateSight(player);
    test.assertFalse(player.hasStatusEffect(StatusEffects.BLINDNESS), "Blindness cured");
    var advancement = test.getWorld().getServer().getAdvancementLoader().get(id("second_sight"));
    test.assertTrue(advancement != null, "Second Sight exists");
    test.assertTrue(
        player.getAdvancementTracker().getProgress(advancement).isDone(), "Second Sight awarded");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void prescriptionSurvivesDeath(TestContext test) {
    var oldPlayer = Players.named(test, "Glasses");
    var newPlayer = Players.named(test, "Glasses");
    oldPlayer.getAttributeInstance(UnaidedSight.ATTRIBUTE).setBaseValue(12);
    net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM
        .invoker()
        .copyFromPlayer(oldPlayer, newPlayer, false);
    test.assertTrue(newPlayer.getAttributeValue(UnaidedSight.ATTRIBUTE) == 12.0, "Kept on respawn");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void wanderingTraderSellsRoundGlasses(TestContext test) {
    var trader =
        new net.minecraft.entity.passive.WanderingTraderEntity(
            net.minecraft.entity.EntityType.WANDERING_TRADER, test.getWorld());
    boolean sold = false;
    for (var factory : net.minecraft.village.TradeOffers.WANDERING_TRADER_TRADES.get(1)) {
      var offer = factory.create(trader, test.getWorld().getRandom());
      sold |= offer != null && offer.getSellItem().isOf(Glasses.ROUND);
    }
    test.assertTrue(sold, "Round glasses are on offer");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void prescriptionSurvivesSaveAndReload(TestContext test) {
    var player = Players.named(test, "Glasses");
    player.getAttributeInstance(UnaidedSight.ATTRIBUTE).setBaseValue(12);
    var nbt = player.writeNbt(new NbtCompound());
    var reloaded = Players.named(test, "Glasses");
    reloaded.readNbt(nbt);
    test.assertTrue(reloaded.getAttributeValue(UnaidedSight.ATTRIBUTE) == 12.0, "Value persists");
    test.complete();
  }

  @SuppressWarnings("removal") // the mock server player is the only one whose tick runs the mixin
  @GameTest(templateName = EMPTY_STRUCTURE)
  public void attributeCommandSetsSight(TestContext test) {
    ServerPlayerEntity player = test.createMockCreativeServerPlayerInWorld();
    var server = test.getWorld().getServer();
    server
        .getCommandManager()
        .executeWithPrefix(
            server.getCommandSource().withEntity(player),
            "attribute @s clearsight:unaided_sight base set 12");
    test.assertTrue(player.getAttributeValue(UnaidedSight.ATTRIBUTE) == 12.0, "Value set");
    player.playerTick();
    test.assertTrue(player.hasStatusEffect(Glasses.unaided()), "Effect follows the command");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void spectatorsKeepOrdinarySight(TestContext test) {
    ServerPlayerEntity player = Players.named(test, "Glasses");
    player.changeGameMode(GameMode.SPECTATOR);
    player.getAttributeInstance(UnaidedSight.ATTRIBUTE).setBaseValue(12);
    Glasses.updateSight(player);
    test.assertFalse(player.hasStatusEffect(Glasses.unaided()), "Spectator is unaffected");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void cureRuleFollowsItsSwitch(TestContext test) {
    Switches.with(
        config -> config.glassesCureBlindness = false,
        () -> {
          var player = Players.named(test, "Glasses");
          player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 300, 0));
          test.assertTrue(TrinketItem.equipItem(player, new ItemStack(Glasses.SQUARE)), "Equips");
          Glasses.updateSight(player);
          test.assertTrue(player.hasStatusEffect(StatusEffects.BLINDNESS), "Not cured when off");
          Switches.with(
              config -> config.glassesCureBlindness = true,
              () -> {
                Glasses.updateSight(player);
                test.assertFalse(player.hasStatusEffect(StatusEffects.BLINDNESS), "Cured when on");
              });
        });
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffGlassesDoNothing(TestContext test) {
    Switches.with(
        config -> config.glasses = false,
        () -> {
          var player = Players.named(test, "Glasses");
          player.getAttributeInstance(UnaidedSight.ATTRIBUTE).setBaseValue(12);
          player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 300, 0));
          TrinketItem.equipItem(player, new ItemStack(Glasses.ROUND));
          Glasses.updateSight(player);
          test.assertFalse(player.hasStatusEffect(Glasses.unaided()), "No unaided blindness");
          test.assertTrue(player.hasStatusEffect(StatusEffects.BLINDNESS), "Blindness stays");
        });
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void lootChestsCanDropGlasses(TestContext test) {
    chestDrops(test, LootTables.VILLAGE_CARTOGRAPHER_CHEST, Glasses.ROUND);
    chestDrops(test, LootTables.VILLAGE_TOOLSMITH_CHEST, Glasses.SQUARE);
    chestDrops(test, LootTables.STRONGHOLD_LIBRARY_CHEST, Glasses.HALF_MOON);
    test.complete();
  }

  private static void chestDrops(TestContext test, RegistryKey<LootTable> key, Item expected) {
    LootTable table = test.getWorld().getServer().getReloadableRegistries().getLootTable(key);
    LootContextParameterSet parameters =
        new LootContextParameterSet.Builder(test.getWorld())
            .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(new BlockPos(1, 1, 1)))
            .luck(0.0F)
            .build(LootContextTypes.CHEST);
    boolean found = false;
    for (long seed = 0; seed < 100 && !found; seed++) {
      for (ItemStack stack : table.generateLoot(parameters, seed)) {
        found |= stack.isOf(expected);
      }
    }
    test.assertTrue(found, key.getValue() + " never drops " + expected);
  }
}
