package dev.cjber.minecrafttweaks.smallfolk;

//? if >=1.21 {
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import dev.cjber.minecrafttweaks.homestead.Homestead;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * Small Folk: each player picks Normal, Dwarf or Goblin size. The choice is saved with the player,
 * while the size itself is a scale modifier the game does not save, so switching the tweak off or
 * removing the mod puts everyone back to their usual size. Reach, step height, jump, speed and
 * health have their own attributes, which stay as they are.
 */
public final class SmallFolk {
  /** The settings every player's size and picker follow. */
  private record Settings(boolean enabled, boolean oneChoice, double dwarf, double goblin) {
    private static Settings current() {
      TweaksConfig config = ConfigFile.get();
      return new Settings(
          config.smallFolk, config.smallFolkOneChoice, config.dwarfScale, config.goblinScale);
    }
  }

  /** What a client needs to draw the picker. The choice is empty until the player makes one. */
  public record Status(
      boolean enabled, boolean oneChoice, double dwarfScale, double goblinScale, String choice)
      implements CustomPacketPayload {
    private static final CustomPacketPayload.Type<Status> TYPE =
        new CustomPacketPayload.Type<>(Homestead.id("small_folk"));
    private static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC =
        StreamCodec.composite(
            ByteBufCodecs.BOOL,
            Status::enabled,
            ByteBufCodecs.BOOL,
            Status::oneChoice,
            ByteBufCodecs.DOUBLE,
            Status::dwarfScale,
            ByteBufCodecs.DOUBLE,
            Status::goblinScale,
            ByteBufCodecs.STRING_UTF8,
            Status::choice,
            Status::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
    }

    public Optional<FolkSize> chosen() {
      return FolkSize.byId(choice);
    }

    /** Whether the server would turn down a new choice. */
    public boolean locked() {
      return oneChoice && chosen().isPresent();
    }

    public double scale(FolkSize size) {
      return size.scale(dwarfScale, goblinScale);
    }
  }

  /** The last status this client received, or null on a server without the mod. */
  private static volatile Status received;

  private static Settings applied;

  private SmallFolk() {}

  public static void register() {
    if (Platform.getEnvironment() == Env.CLIENT) {
      NetworkManager.registerReceiver(
          NetworkManager.s2c(),
          Status.TYPE,
          Status.CODEC,
          (status, context) -> context.queue(() -> received = status));
    } else {
      NetworkManager.registerS2CPayloadType(Status.TYPE, Status.CODEC);
    }
    PlayerEvent.PLAYER_JOIN.register(SmallFolk::refresh);
    PlayerEvent.PLAYER_CLONE.register(
        (oldPlayer, newPlayer, alive) -> {
          PlatformHooks.get().setFolkSize(newPlayer, PlatformHooks.get().getFolkSize(oldPlayer));
          resize(newPlayer);
        });
    TickEvent.SERVER_POST.register(SmallFolk::followSettings);
  }

  public static Status received() {
    return received;
  }

  public static void forgetServer() {
    received = null;
  }

  public static Optional<FolkSize> chosen(Player player) {
    return FolkSize.byId(PlatformHooks.get().getFolkSize(player));
  }

  /** Whether the server allows one choice and this player has made it. */
  public static boolean locked(Player player) {
    return ConfigFile.get().smallFolkOneChoice && chosen(player).isPresent();
  }

  /** A player's own choice. False when their size is locked. */
  public static boolean choose(ServerPlayer player, FolkSize size) {
    if (locked(player)) return false;
    set(player, size);
    return true;
  }

  /** Sets the size whether or not the player has already used their one choice. */
  public static void set(ServerPlayer player, FolkSize size) {
    PlatformHooks.get().setFolkSize(player, size.id);
    refresh(player);
  }

  /** Brings a player's size and picker in step with their choice and the settings. */
  public static void refresh(ServerPlayer player) {
    resize(player);
    if (NetworkManager.canPlayerReceive(player, Status.TYPE)) {
      Settings settings = Settings.current();
      NetworkManager.sendToPlayer(
          player,
          new Status(
              settings.enabled(),
              settings.oneChoice(),
              settings.dwarf(),
              settings.goblin(),
              chosen(player).map(size -> size.id).orElse("")));
    }
  }

  private static void resize(ServerPlayer player) {
    TweaksConfig config = ConfigFile.get();
    double scale =
        config.smallFolk
            ? chosen(player)
                .map(size -> size.scale(config.dwarfScale, config.goblinScale))
                .orElse(1.0)
            : 1.0;
    AttributeInstance attribute = player.getAttribute(Attributes.SCALE);
    if (scale == 1.0) {
      attribute.removeModifier(Homestead.id("small_folk"));
    } else {
      attribute.addOrUpdateTransientModifier(
          new AttributeModifier(
              Homestead.id("small_folk"),
              scale - 1.0,
              AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
  }

  private static void followSettings(MinecraftServer server) {
    Settings current = Settings.current();
    if (current.equals(applied)) return;
    applied = current;
    server.getPlayerList().getPlayers().forEach(SmallFolk::refresh);
  }
}
//?}
