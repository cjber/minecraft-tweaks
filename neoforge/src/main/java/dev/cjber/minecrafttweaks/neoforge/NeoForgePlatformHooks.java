package dev.cjber.minecrafttweaks.neoforge;

import com.mojang.serialization.Codec;
import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.GlassesItem;
import dev.cjber.minecrafttweaks.homestead.Homestead;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
//? if <26.3 {
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
//?}
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
*///?}

public final class NeoForgePlatformHooks implements PlatformHooks {
  private static final Codec<Map<String, String>> PLACERS_CODEC =
      Codec.unboundedMap(Codec.STRING, Codec.STRING);
  private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
      DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "tnt_witness");
  private static final DeferredRegister<AttachmentType<?>> OWN_ATTACHMENTS =
      DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Homestead.NAMESPACE);
  //? if <1.21.11 {
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> OWNER =
      ATTACHMENTS.register(
          "owner", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, String>>> PLACERS =
      ATTACHMENTS.register(
          "placers",
          () ->
              AttachmentType.builder(() -> Map.<String, String>of())
                  .serialize(PLACERS_CODEC)
                  .build());
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> FOLK_SIZE =
      OWN_ATTACHMENTS.register(
          "folk_size", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());
  //?} else {
  /*private static IAttachmentSerializer<String> stringSerializer(String key) {
    return new IAttachmentSerializer<>() {
      @Override
      public String read(IAttachmentHolder holder, ValueInput input) {
        return input.read(key, Codec.STRING).orElse("");
      }

      @Override
      public boolean write(String value, ValueOutput output) {
        if (value == null || value.isEmpty()) {
          return false;
        }
        output.store(key, Codec.STRING, value);
        return true;
      }
    };
  }

  private static final IAttachmentSerializer<Map<String, String>> PLACERS_SERIALIZER =
      new IAttachmentSerializer<>() {
        @Override
        public Map<String, String> read(IAttachmentHolder holder, ValueInput input) {
          return input.read("placers", PLACERS_CODEC).orElse(Map.of());
        }

        @Override
        public boolean write(Map<String, String> value, ValueOutput output) {
          if (value == null || value.isEmpty()) {
            return false;
          }
          output.store("placers", PLACERS_CODEC, value);
          return true;
        }
      };
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> OWNER =
      ATTACHMENTS.register(
          "owner",
          () -> AttachmentType.builder(() -> "").serialize(stringSerializer("owner")).build());
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, String>>> PLACERS =
      ATTACHMENTS.register(
          "placers",
          () ->
              AttachmentType.builder(() -> Map.<String, String>of())
                  .serialize(PLACERS_SERIALIZER)
                  .build());
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> FOLK_SIZE =
      OWN_ATTACHMENTS.register(
          "folk_size",
          () ->
              AttachmentType.builder(() -> "").serialize(stringSerializer("folk_size")).build());
  *///?}

  private final IEventBus modBus;
  private boolean registered;

  public NeoForgePlatformHooks(IEventBus modBus) {
    this.modBus = modBus;
  }

  @Override
  public void registerPersistentData() {
    if (!registered) {
      ATTACHMENTS.register(modBus);
      OWN_ATTACHMENTS.register(modBus);
      registered = true;
    }
  }

  @Override
  public boolean hasGlassesSlot() {
    return Platform.isModLoaded("curios");
  }

  @Override
  public Item createGlassesItem(Item.Properties properties) {
    return new GlassesItem(properties);
  }

  @Override
  public boolean isWearingGlasses(Player player) {
    return CuriosSlot.isWearingGlasses(player);
  }

  // Reads use getExistingData: getData would attach and save an empty default on every read.
  @Override
  public String getEntityOwner(Entity entity) {
    return entity.getExistingData(OWNER).filter(owner -> !owner.isEmpty()).orElse(null);
  }

  @Override
  public void setEntityOwner(Entity entity, String owner) {
    if (owner == null || owner.isEmpty()) {
      entity.removeData(OWNER);
    } else {
      entity.setData(OWNER, owner);
    }
  }

  @Override
  public String getBlockEntityOwner(BlockEntity blockEntity) {
    return blockEntity.getExistingData(OWNER).filter(owner -> !owner.isEmpty()).orElse(null);
  }

  @Override
  public void setBlockEntityOwner(BlockEntity blockEntity, String owner) {
    if (owner == null || owner.isEmpty()) {
      blockEntity.removeData(OWNER);
    } else {
      blockEntity.setData(OWNER, owner);
    }
  }

  @Override
  public Map<String, String> getChunkPlacers(LevelChunk chunk) {
    return chunk.getExistingData(PLACERS).filter(placers -> !placers.isEmpty()).orElse(null);
  }

  // Chunk setData and removeData mark the chunk unsaved themselves.
  @Override
  public void setChunkPlacers(LevelChunk chunk, Map<String, String> placers) {
    if (placers == null || placers.isEmpty()) {
      chunk.removeData(PLACERS);
    } else {
      chunk.setData(PLACERS, placers);
    }
  }

  @Override
  public String getFolkSize(Player player) {
    return player.getExistingData(FOLK_SIZE).filter(size -> !size.isEmpty()).orElse(null);
  }

  @Override
  public void setFolkSize(Player player, String size) {
    if (size == null) {
      player.removeData(FOLK_SIZE);
    } else {
      player.setData(FOLK_SIZE, size);
    }
  }

  //? if <26.3 {
  @Override
  public void registerWanderingTrade() {
    NeoForge.EVENT_BUS.addListener(
        WandererTradesEvent.class,
        event ->
            event
                .getGenericTrades()
                //? if <1.21.11 {
                .add((trader, random) -> Glasses.wanderingOffer()));
                //?} else {
                /*.add((level, trader, random) -> Glasses.wanderingOffer()));
                *///?}
  }
  //?}
}
