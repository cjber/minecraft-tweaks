package dev.cjber.minecrafttweaks.gametest;

import com.mojang.authlib.GameProfile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if <1.21.11 {
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
//?} elif <26.4 {
/*import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
*///?} else {
/*import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
*///?}

/** Fabric's test hooks. Installed from the test entrypoint before tests are registered. */
final class FabricTestHooks implements TestHooks {
  @Override
  public ServerPlayer createPlayer(ServerLevel level, String name) {
    return FakePlayer.get(level, new GameProfile(UUID.randomUUID(), name));
  }

  @Override
  @SuppressWarnings("removal")
  public ServerPlayer createAdvancementPlayer(GameTestHelper test) {
    return test.makeMockServerPlayerInLevel();
  }

  @Override
  public void clearGlasses(Player player) {
    //? if <26.4 {
    dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player)
        .ifPresent(
            component -> {
              var face = component.getInventory().get("head").get("face");
              face.setItem(0, ItemStack.EMPTY);
            });
    //?} else {
    /*var face = eu.pb4.trinkets.api.TrinketsApi.getAttachment(player).getInventory("head/face");
    if (face != null) {
      var access = face.getSlotAccess(0);
      if (access != null) {
        access.set(ItemStack.EMPTY);
      }
    }
    *///?}
  }

  @Override
  public boolean hasWanderingGlassesOffer(ServerLevel level) {
    //? if <1.21.11 {
    var trader =
        new WanderingTrader(net.minecraft.world.entity.EntityType.WANDERING_TRADER, level);
    for (var listing : VillagerTrades.WANDERING_TRADER_TRADES.get(1)) {
      var offer = listing.getOffer(trader, level.getRandom());
      if (offer != null && offer.getResult().getItem() == Glasses.ROUND.get()) {
        return true;
      }
    }
    return false;
    //?} elif <26.4 {
    /*var trader =
        new WanderingTrader(net.minecraft.world.entity.EntityType.WANDERING_TRADER, level);
    for (var pair : VillagerTrades.WANDERING_TRADER_TRADES) {
      for (var listing : pair.getLeft()) {
        var offer = listing.getOffer(level, trader, level.getRandom());
        if (offer != null && offer.getResult().getItem() == Glasses.ROUND.get()) {
          return true;
        }
      }
    }
    return false;
    *///?} else {
    /*var tradeRegistry = level.getServer().registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
    var tag =
        TagKey.create(
            Registries.VILLAGER_TRADE,
            net.minecraft.resources.Identifier.fromNamespaceAndPath(
                "minecraft", "wandering_trader/common"));
    var holders = tradeRegistry.get(tag);
    if (holders.isEmpty()) {
      return false;
    }
    for (var raw : holders.get()) {
      var trade = (net.minecraft.world.item.trading.VillagerTrade) ((net.minecraft.core.Holder) raw).value();
      var encoded =
          net.minecraft.world.item.trading.VillagerTrade.CODEC
              .encodeStart(com.mojang.serialization.JsonOps.INSTANCE, trade)
              .getOrThrow();
      if (encoded.toString().contains("clearsight:round_glasses")) {
        return true;
      }
    }
    return false;
    *///?}
  }
}
