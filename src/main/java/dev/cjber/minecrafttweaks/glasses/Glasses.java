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
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
//? if <26.4 {
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
//?} else {
/*import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
*///?}
//? if <1.21 {
/*import net.minecraft.advancements.CriterionTrigger;
*///?} elif <26.4 {
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.world.item.trading.ItemCost;
//?} else {
/*import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.world.item.trading.ItemCost;
*///?}

/**
 * Glasses: three frames for the accessory face slot that clear Blindness, plus a per-player sight
 * limit that only glasses lift. Registered only when the loader's accessory mod is installed.
 */
public final class Glasses {
  private static final String MOD_ID = "minecrafttweaks";
  public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, Ids.of("glasses"));
  public static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(MOD_ID, Registries.ITEM);
  public static final DeferredRegister<MobEffect> EFFECTS =
      DeferredRegister.create(MOD_ID, Registries.MOB_EFFECT);
  //? if >=1.21 {
  public static final DeferredRegister<CriterionTrigger<?>> CRITERIA =
      DeferredRegister.create(MOD_ID, Registries.TRIGGER_TYPE);
  //?}
  public static final CuredBlindnessCriterion CURED_BLINDNESS = new CuredBlindnessCriterion();
  public static final RegistrySupplier<Item> ROUND =
      ITEMS.register(
          Ids.of("round_glasses"),
          () -> PlatformHooks.get().createGlassesItem(settings("round_glasses")));
  public static final RegistrySupplier<Item> SQUARE =
      ITEMS.register(
          Ids.of("square_glasses"),
          () -> PlatformHooks.get().createGlassesItem(settings("square_glasses")));
  public static final RegistrySupplier<Item> HALF_MOON =
      ITEMS.register(
          Ids.of("half_moon_glasses"),
          () -> PlatformHooks.get().createGlassesItem(settings("half_moon_glasses")));
  public static final RegistrySupplier<MobEffect> UNAIDED =
      EFFECTS.register(Ids.of("unaided_blindness"), UnaidedSight::new);

  static {
    //? if >=1.21 {
    CRITERIA.register(Ids.of("cured_blindness"), () -> CURED_BLINDNESS);
    //?}
  }

  private Glasses() {}

  private static Item.Properties settings(String path) {
    Item.Properties properties = new Item.Properties().stacksTo(1).fireResistant();
    //? if >=1.21.11 {
    /*properties.setId(
        net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, Ids.of(path)));
    *///?}
    return properties;
  }

  public static MobEffect unaided() {
    return UNAIDED.get();
  }

  public static boolean hasUnaided(Player player) {
    //? if <1.21 {
    /*return player.hasEffect(UNAIDED.get());
    *///?} elif <26.4 {
    return player.hasEffect(UNAIDED);
    //?} else {
    /*return player.hasEffect(UNAIDED.asHolder());
    *///?}
  }

  private static void removeUnaided(Player player) {
    //? if <1.21 {
    /*player.removeEffect(UNAIDED.get());
    *///?} elif <26.4 {
    player.removeEffect(UNAIDED);
    //?} else {
    /*player.removeEffect(UNAIDED.asHolder());
    *///?}
  }

  private static MobEffectInstance unaidedInstance() {
    //? if <1.21 {
    /*return new MobEffectInstance(UNAIDED.get(), -1, 0, false, false, true);
    *///?} elif <26.4 {
    return new MobEffectInstance(UNAIDED, -1, 0, false, false, true);
    //?} else {
    /*return new MobEffectInstance(UNAIDED.asHolder(), -1, 0, false, false, true);
    *///?}
  }

  public static void register() {
    ITEMS.register();
    EFFECTS.register();
    //? if >=1.21 {
    CRITERIA.register();
    //?} else {
    /*registerCriterion();
    *///?}
    UnaidedSight.register();
    CreativeTabRegistry.append(
        CreativeModeTabs.TOOLS_AND_UTILITIES,
        ROUND,
        SQUARE,
        HALF_MOON);
    // A prescription follows the player through death.
    PlayerEvent.PLAYER_CLONE.register(
        (oldPlayer, newPlayer, alive) -> UnaidedSight.copySight(oldPlayer, newPlayer));
    PlatformHooks.get().registerWanderingTrade();
    registerLoot();
  }

  //? if <1.21 {
  /*private static void registerCriterion() {
    try {
      java.lang.reflect.Method register =
          net.minecraft.advancements.CriteriaTriggers.class.getDeclaredMethod(
              "register", CriterionTrigger.class);
      register.setAccessible(true);
      register.invoke(null, CURED_BLINDNESS);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Could not register cured_blindness", e);
    }
  }
  *///?}

  public static net.minecraft.world.item.trading.MerchantOffer wanderingOffer() {
    //? if <1.21 {
    /*return new net.minecraft.world.item.trading.MerchantOffer(
        new ItemStack(Items.EMERALD, 5), new ItemStack(ROUND.get()), 2, 1, 0.05F);
    *///?} else {
    return new net.minecraft.world.item.trading.MerchantOffer(
        new ItemCost(Items.EMERALD, 5), new ItemStack(ROUND.get()), 2, 1, 0.05F);
    //?}
  }

  /** Keeps the unaided effect and Blindness in step with what the player has in the face slot. */
  public static void updateSight(Player player) {
    boolean unaidedNow = hasUnaided(player);
    if (!ConfigFile.get().glasses || player.isSpectator()) {
      if (unaidedNow) {
        removeUnaided(player);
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
        removeUnaided(player);
      }
    } else if (UnaidedSight.sight(player) > 0) {
      if (!unaidedNow) {
        player.addEffect(unaidedInstance());
      }
    } else if (unaidedNow) {
      removeUnaided(player);
    }
  }

  private static void registerLoot() {
    //? if <1.21 {
    /*LootEvent.MODIFY_LOOT_TABLE.register(
        (lootTables, id, context, builtin) -> {
          if (!builtin) {
            return;
          }
          if (id.equals(BuiltInLootTables.VILLAGE_CARTOGRAPHER)) {
            addPool(context, ROUND.get(), 0.35F);
          } else if (id.equals(BuiltInLootTables.VILLAGE_TOOLSMITH)) {
            addPool(context, SQUARE.get(), 0.30F);
          } else if (id.equals(BuiltInLootTables.STRONGHOLD_LIBRARY)) {
            addPool(context, HALF_MOON.get(), 0.30F);
          }
        });
    *///?} elif <26.4 {
    LootEvent.MODIFY_LOOT_TABLE.register(
        (key, context, builtin) -> {
          if (!builtin) {
            return;
          }
          if (key == BuiltInLootTables.VILLAGE_CARTOGRAPHER) {
            addPool(context, ROUND.get(), 0.35F);
          } else if (key == BuiltInLootTables.VILLAGE_TOOLSMITH) {
            addPool(context, SQUARE.get(), 0.30F);
          } else if (key == BuiltInLootTables.STRONGHOLD_LIBRARY) {
            addPool(context, HALF_MOON.get(), 0.30F);
          }
        });
    //?} else {
    /*LootEvent.MODIFY_LOOT_TABLE.register(
        (lookup, key, context, builtin) -> {
          if (!builtin) {
            return;
          }
          if (key == BuiltInLootTables.VILLAGE_CARTOGRAPHER) {
            addPool(context, ROUND.get(), 0.35F);
          } else if (key == BuiltInLootTables.VILLAGE_TOOLSMITH) {
            addPool(context, SQUARE.get(), 0.30F);
          } else if (key == BuiltInLootTables.STRONGHOLD_LIBRARY) {
            addPool(context, HALF_MOON.get(), 0.30F);
          }
        });
    *///?}
  }

  private static void addPool(
      LootEvent.LootTableModificationContext context, Item item, float chance) {
    //? if <26.4 {
    context.addPool(
        LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add(LootItem.lootTableItem(item).setWeight(1))
            .when(LootItemRandomChanceCondition.randomChance(chance)));
    //?} else {
    /*context.addPool(
        LootPool.lootPool()
            .setRolls(ContextIntProviders.exactly(1))
            .add(LootItem.lootTableItem(item).setWeight(1))
            .when(Holder.direct(LootItemRandomChanceCondition.randomChance(chance).build())));
    *///?}
  }
}
