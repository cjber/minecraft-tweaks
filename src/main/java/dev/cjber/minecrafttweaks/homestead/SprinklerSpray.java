package dev.cjber.minecrafttweaks.homestead;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.cjber.minecrafttweaks.config.ConfigFile;
//? if <1.21 {
/*import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
*///?} else {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Tells clients whether the server has the Sprinkler switched on. */
public final class SprinklerSpray {
  private static volatile boolean spraying = true;
  private static boolean lastSent;

  private SprinklerSpray() {}

  //? if >=1.21 {
  private record Payload(boolean spraying) implements CustomPacketPayload {
    private static final CustomPacketPayload.Type<Payload> TYPE =
        new CustomPacketPayload.Type<>(Homestead.id("sprinkler_spray"));
    private static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC =
        StreamCodec.composite(ByteBufCodecs.BOOL, Payload::spraying, Payload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
    }
  }
  //?}

  public static boolean isSpraying() {
    return spraying;
  }

  public static void setSpraying(boolean value) {
    spraying = value;
  }

  public static void register() {
    //? if <1.21 {
    /*if (Platform.getEnvironment() == Env.CLIENT) {
      NetworkManager.registerReceiver(
          NetworkManager.s2c(),
          Homestead.id("sprinkler_spray"),
          (buf, context) -> {
            boolean value = buf.readBoolean();
            context.queue(() -> setSpraying(value));
          });
    }
    *///?} else {
    if (Platform.getEnvironment() == Env.CLIENT) {
      NetworkManager.registerReceiver(
          NetworkManager.s2c(),
          Payload.TYPE,
          Payload.CODEC,
          (payload, context) -> context.queue(() -> setSpraying(payload.spraying())));
    } else {
      NetworkManager.registerS2CPayloadType(Payload.TYPE, Payload.CODEC);
    }
    //?}
    LifecycleEvent.SERVER_STARTED.register(server -> lastSent = ConfigFile.get().sprinkler);
    // The last broadcast value, not the live one, so the next broadcast corrects this player too.
    PlayerEvent.PLAYER_JOIN.register(player -> send(player, lastSent));
    TickEvent.SERVER_POST.register(SprinklerSpray::sendIfChanged);
  }

  private static void sendIfChanged(MinecraftServer server) {
    boolean current = ConfigFile.get().sprinkler;
    if (current == lastSent) {
      return;
    }
    lastSent = current;
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      send(player, current);
    }
  }

  private static void send(ServerPlayer player, boolean value) {
    //? if <1.21 {
    /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
    buf.writeBoolean(value);
    NetworkManager.sendToPlayer(player, Homestead.id("sprinkler_spray"), buf);
    *///?} else {
    if (NetworkManager.canPlayerReceive(player, Payload.TYPE)) {
      NetworkManager.sendToPlayer(player, new Payload(value));
    }
    //?}
  }
}
