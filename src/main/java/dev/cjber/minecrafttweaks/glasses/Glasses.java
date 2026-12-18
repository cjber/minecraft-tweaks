package dev.cjber.minecrafttweaks.glasses;

import dev.architectury.event.events.common.LootEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

/**
 * Glasses: three frames for the accessory face slot that clear Blindness, plus a per-player sight
 * limit that only glasses lift. Registered only when the loader's accessory mod is installed.
 */
public final class Glasses {
  public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, Ids.of("glasses"));
  public static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(Ids.NAMESPACE, Registries.ITEM);
  public static final DeferredRegister<MobEffect> EFFECTS =
      DeferredRegister.create(Ids.NAMESPACE, Registries.MOB_EFFECT);
  public static final DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> CRITERIA =
      DeferredRegister.create(Ids.NAMESPACE, Registries.TRIGGER_TYPE);
  public static final CuredBlindnessCriterion CURED_BLINDNESS = new CuredBlindnessCriterion();
  public static final Item ROUND = PlatformHooks.get().createGlassesItem(settings());
  public static final Item SQUARE = PlatformHooks.get().createGlassesItem(settings());
  public static final Item HALF_MOON = PlatformHooks.get().createGlassesItem(settings());
  public static final RegistrySupplier<MobEffect> UNAIDED =
      EFFECTS.register("unaided_blindness", UnaidedSight::new);

  static {
    ITEMS.register("round_glasses", () -> ROUND);
    ITEMS.register("square_glasses", () -> SQUARE);
    ITEMS.register("half_moon_glasses", () -> HALF_MOON);
    CRITERIA.register("cured_blindness", () -> CURED_BLINDNESS);
  }

  private Glasses() {}

  private static Item.Properties settings() {
    return new Item.Properties().stacksTo(1).fireResistant();
  }

  public static Holder<MobEffect> unaided() {
    return UNAIDED;
  }

  public static void register() {
    ITEMS.register();
    EFFECTS.register();
    CRITERIA.register();
    UnaidedSight.register();
    CreativeTabRegistry.appendBuiltin(
        BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(CreativeModeTabs.TOOLS_AND_UTILITIES),
        ROUND,
        SQUARE,
        HALF_MOON);
    // A prescription follows the player through death.
    PlayerEvent.PLAYER_CLONE.register(
        (oldPlayer, newPlayer, alive) ->
            newPlayer
                .getAttribute(UnaidedSight.ATTRIBUTE)
                .setBaseValue(oldPlayer.getAttributeBaseValue(UnaidedSight.ATTRIBUTE)));
    PlatformHooks.get().registerWanderingTrade();
    registerLoot();
  }

  public static MerchantOffer wanderingOffer() {
    return new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(ROUND), 2, 1, 0.05F);
  }

  /** Keeps the unaided effect and Blindness in step with what the player has in the face slot. */
  public static void updateSight(Player player) {
    boolean unaidedNow = player.hasEffect(UNAIDED);
    if (!ConfigFile.get().glasses || player.isSpectator()) {
      if (unaidedNow) {
        player.removeEffect(UNAIDED);
      }
      return;
    }
    if (PlatformHooks.get().isWearingGlasses(player)) {
      if (ConfigFile.get().glassesCureBlindness
          && player.hasEffect(MobEffects.BLINDNESS)) {
        player.removeEffect(MobEffects.BLINDNESS);
        if (player instanceof ServerPlayer serverPlayer) {
          CURED_BLINDNESS.trigger(serverPlayer);
        }
      }
      if (unaidedNow) {
        player.removeEffect(UNAIDED);
      }
    } else if (player.getAttributeValue(UnaidedSight.ATTRIBUTE) > 0) {
      if (!unaidedNow) {
        player.addEffect(new MobEffectInstance(UNAIDED, -1, 0, false, false, true));
      }
    } else if (unaidedNow) {
      player.removeEffect(UNAIDED);
    }
  }

  private static void registerLoot() {
    LootEvent.MODIFY_LOOT_TABLE.register(
        (key, context, builtin) -> {
          if (!builtin) {
            return;
          }
          if (key == BuiltInLootTables.VILLAGE_CARTOGRAPHER) {
            addPool(context, ROUND, 0.35F);
          } else if (key == BuiltInLootTables.VILLAGE_TOOLSMITH) {
            addPool(context, SQUARE, 0.30F);
          } else if (key == BuiltInLootTables.STRONGHOLD_LIBRARY) {
            addPool(context, HALF_MOON, 0.30F);
          }
        });
  }

  private static void addPool(
      LootEvent.LootTableModificationContext context, Item item, float chance) {
    context.addPool(
        LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add(LootItem.lootTableItem(item).setWeight(1))
            .when(LootItemRandomChanceCondition.randomChance(chance)));
  }
}
