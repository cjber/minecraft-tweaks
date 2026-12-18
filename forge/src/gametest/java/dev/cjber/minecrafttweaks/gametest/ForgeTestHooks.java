package dev.cjber.minecrafttweaks.gametest;

import com.mojang.authlib.GameProfile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.village.WandererTradesEvent;
import top.theillusivec4.curios.api.CuriosApi;

final class ForgeTestHooks implements TestHooks {
  @Override
  public ServerPlayer createPlayer(ServerLevel level, String name) {
    return FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), name));
  }

  @Override
  public ServerPlayer createAdvancementPlayer(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    ServerPlayer player =
        new ServerPlayer(
            level.getServer(), level, new GameProfile(UUID.randomUUID(), "AdvancementPlayer"));
    player.connection =
        new ServerGamePacketListenerImpl(
            level.getServer(), new Connection(PacketFlow.CLIENTBOUND), player) {
          @Override
          public void send(Packet<?> packet) {}

          @Override
          public void send(Packet<?> packet, PacketSendListener listener) {}
        };
    return player;
  }

  @Override
  public void clearGlasses(Player player) {
    CuriosApi.getCuriosInventory(player)
        .resolve()
        .ifPresent(
            inventory ->
                inventory
                    .findFirstCurio(stack -> stack.is(Glasses.TAG))
                    .ifPresent(
                        found -> {
                          var context = found.slotContext();
                          inventory.setEquippedCurio(
                              context.identifier(), context.index(), ItemStack.EMPTY);
                        }));
  }

  @Override
  public boolean hasWanderingGlassesOffer(ServerLevel level) {
    var generic = new ArrayList<VillagerTrades.ItemListing>();
    var rare = new ArrayList<VillagerTrades.ItemListing>();
    var event = new WandererTradesEvent(generic, rare);
    MinecraftForge.EVENT_BUS.post(event);
    var trader = new WanderingTrader(EntityType.WANDERING_TRADER, level);
    for (var listing : event.getGenericTrades()) {
      var offer = listing.getOffer(trader, level.getRandom());
      if (offer != null && offer.getResult().getItem() == Glasses.ROUND.get()) {
        return true;
      }
    }
    return false;
  }
}
