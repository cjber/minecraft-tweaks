package dev.cjber.minecrafttweaks.glasses;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

/**
 * Glasses: three frames for the Trinkets face slot that clear Blindness, plus a per-player sight
 * limit that only glasses lift. Loaded only when Trinkets is installed.
 */
public final class Glasses {
  public static final TagKey<Item> TAG = TagKey.of(RegistryKeys.ITEM, Ids.of("glasses"));
  public static final CuredBlindnessCriterion CURED_BLINDNESS = new CuredBlindnessCriterion();
  public static final Item ROUND = new GlassesItem(settings());
  public static final Item SQUARE = new GlassesItem(settings());
  public static final Item HALF_MOON = new GlassesItem(settings());

  private static RegistryEntry<StatusEffect> unaided;

  private Glasses() {}

  private static Item.Settings settings() {
    return new Item.Settings().maxCount(1).fireproof();
  }

  public static RegistryEntry<StatusEffect> unaided() {
    return unaided;
  }

  public static void register() {
    unaided =
        Registry.registerReference(
            Registries.STATUS_EFFECT, Ids.of("unaided_blindness"), new UnaidedSight());
    Registry.register(Registries.ITEM, Ids.of("round_glasses"), ROUND);
    Registry.register(Registries.ITEM, Ids.of("square_glasses"), SQUARE);
    Registry.register(Registries.ITEM, Ids.of("half_moon_glasses"), HALF_MOON);
    Registry.register(Registries.CRITERION, Ids.of("cured_blindness"), CURED_BLINDNESS);
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
        .register(entries -> {
          entries.add(ROUND);
          entries.add(SQUARE);
          entries.add(HALF_MOON);
        });
    // A prescription follows the player through death.
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) ->
        newPlayer
            .getAttributeInstance(UnaidedSight.ATTRIBUTE)
            .setBaseValue(oldPlayer.getAttributeBaseValue(UnaidedSight.ATTRIBUTE)));
    TradeOfferHelper.registerWanderingTraderOffers(
        1,
        factories ->
            factories.add((entity, random) ->
                new TradeOffer(
                    new TradedItem(Items.EMERALD, 5), new ItemStack(ROUND), 2, 1, 0.05F)));
    registerLoot();
  }

  /** Keeps the unaided effect and Blindness in step with what the player has in the face slot. */
  public static void updateSight(PlayerEntity player) {
    boolean unaidedNow = player.hasStatusEffect(unaided);
    if (!ConfigFile.get().glasses || player.isSpectator()) {
      if (unaidedNow) {
        player.removeStatusEffect(unaided);
      }
      return;
    }
    if (isWearingGlasses(player)) {
      if (ConfigFile.get().glassesCureBlindness
          && player.hasStatusEffect(StatusEffects.BLINDNESS)) {
        player.removeStatusEffect(StatusEffects.BLINDNESS);
        if (player instanceof ServerPlayerEntity serverPlayer) {
          CURED_BLINDNESS.trigger(serverPlayer);
        }
      }
      if (unaidedNow) {
        player.removeStatusEffect(unaided);
      }
    } else if (player.getAttributeValue(UnaidedSight.ATTRIBUTE) > 0) {
      if (!unaidedNow) {
        player.addStatusEffect(
            new StatusEffectInstance(
                unaided, StatusEffectInstance.INFINITE, 0, false, false, true));
      }
    } else if (unaidedNow) {
      player.removeStatusEffect(unaided);
    }
  }

  private static boolean isWearingGlasses(PlayerEntity player) {
    return TrinketsApi.getTrinketComponent(player)
        .map(component -> component.getInventory().get("head"))
        .map(head -> head.get("face"))
        .map(face -> face.containsAny(stack -> stack.isIn(TAG)))
        .orElse(false);
  }

  private static void registerLoot() {
    LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
      if (!source.isBuiltin()) {
        return;
      }
      if (key == LootTables.VILLAGE_CARTOGRAPHER_CHEST) {
        addPool(tableBuilder, ROUND, 0.35F);
      } else if (key == LootTables.VILLAGE_TOOLSMITH_CHEST) {
        addPool(tableBuilder, SQUARE, 0.30F);
      } else if (key == LootTables.STRONGHOLD_LIBRARY_CHEST) {
        addPool(tableBuilder, HALF_MOON, 0.30F);
      }
    });
  }

  private static void addPool(LootTable.Builder tableBuilder, Item item, float chance) {
    tableBuilder.pool(
        LootPool.builder()
            .rolls(ConstantLootNumberProvider.create(1.0F))
            .with(ItemEntry.builder(item).weight(1))
            .conditionally(RandomChanceLootCondition.builder(chance)));
  }
}
