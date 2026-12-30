package dev.cjber.minecrafttweaks.gametest;

import com.mojang.authlib.GameProfile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
//? if <1.21.11 {
import net.minecraft.network.PacketSendListener;
//?} else {
/*import io.netty.channel.ChannelFutureListener;
*///?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
//? if <1.21.11 {
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
//?} elif <26.3 {
/*import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
*///?} else {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
*///?}

@SuppressWarnings("removal")
final class NeoForgeTestHooks implements TestHooks {
  private static ServerPlayer initCurios(ServerPlayer player) {
    //? if >=1.21.11 {
    /*CuriosApi.getCuriosInventory(player).ifPresent(inventory -> inventory.reset());
    *///?}
    return player;
  }

  @Override
  public ServerPlayer createPlayer(ServerLevel level, String name) {
    var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), name));
    // A fake player's connection has no channel, which NeoForge asks before sending a payload.
    Connection connection = player.connection.getConnection();
    if (connection.channel() == null) {
      new EmbeddedChannel(connection);
    }
    return initCurios(player);
  }

  @Override
  public ServerPlayer createAdvancementPlayer(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    var server = level.getServer();
    GameProfile profile = new GameProfile(UUID.randomUUID(), "AdvancementPlayer");
    CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
    ServerPlayer player = new ServerPlayer(server, level, profile, cookie.clientInformation());
    Connection connection = new Connection(PacketFlow.CLIENTBOUND);
    player.connection =
        new ServerGamePacketListenerImpl(server, connection, player, cookie) {
          @Override
          public void send(Packet<?> packet) {}
          //? if <1.21.11 {
          @Override
          public void send(Packet<?> packet, PacketSendListener listener) {}
          //?} else {
          /*@Override
          public void send(Packet<?> packet, ChannelFutureListener listener) {}
          *///?}
        };
    return initCurios(player);
  }

  @Override
  public boolean equipGlasses(Player player, ItemStack stack) {
    return CuriosApi.getCuriosInventory(player)
        .filter(
            inventory ->
                inventory.getStacksHandler("head").isPresent()
                    && CuriosApi.isStackValid(new SlotContext("head", player, 0, false, true), stack))
        .map(inventory -> put(inventory, "head", stack))
        .orElse(false);
  }

  @Override
  public boolean wearInWrongSlot(Player player, ItemStack stack) {
    // The necklace slot comes from the test datapack's curios/entities/test_slots.json.
    return CuriosApi.getCuriosInventory(player)
        .map(inventory -> put(inventory, "necklace", stack))
        .orElse(false);
  }

  @Override
  public void clearGlasses(Player player) {
    CuriosApi.getCuriosInventory(player)
        .ifPresent(inventory -> inventory.setEquippedCurio("head", 0, ItemStack.EMPTY));
  }

  private static boolean put(ICuriosItemHandler inventory, String slot, ItemStack stack) {
    inventory.setEquippedCurio(slot, 0, stack.copy());
    return inventory.findCurio(slot, 0).filter(found -> found.stack().is(stack.getItem())).isPresent();
  }

  @Override
  public boolean hasWanderingGlassesOffer(ServerLevel level) {
    //? if <1.21.11 {
    var event = new WandererTradesEvent(new ArrayList<>(), new ArrayList<>());
    NeoForge.EVENT_BUS.post(event);
    var trader = new WanderingTrader(EntityType.WANDERING_TRADER, level);
    for (var listing : event.getGenericTrades()) {
      var offer = listing.getOffer(trader, level.getRandom());
      if (offer != null && offer.getResult().getItem() == Glasses.ROUND.get()) {
        return true;
      }
    }
    return false;
    //?} elif <26.3 {
    /*var generic = new ArrayList<VillagerTrades.ItemListing>();
    var event =
        new WandererTradesEvent(
            new ArrayList<>(), 0, new ArrayList<>(), 0, generic, 5, new ArrayList<>(), level.registryAccess());
    NeoForge.EVENT_BUS.post(event);
    var trader = new WanderingTrader(EntityType.WANDERING_TRADER, level);
    for (var listing : event.getGenericTrades()) {
      var offer = listing.getOffer(level, trader, level.getRandom());
      if (offer != null && offer.getResult().getItem() == Glasses.ROUND.get()) {
        return true;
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
      var trade =
          (net.minecraft.world.item.trading.VillagerTrade)
              ((net.minecraft.core.Holder) raw).value();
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
