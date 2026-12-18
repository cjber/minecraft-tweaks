package dev.cjber.minecrafttweaks.neoforge;

import com.mojang.serialization.Codec;
import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.GlassesItem;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;

public final class NeoForgePlatformHooks implements PlatformHooks {
  private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
      DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "tnt_witness");
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> OWNER =
      ATTACHMENTS.register(
          "owner", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());
  private static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, String>>> PLACERS =
      ATTACHMENTS.register(
          "placers",
          () ->
              AttachmentType.builder(() -> Map.<String, String>of())
                  .serialize(Codec.unboundedMap(Codec.STRING, Codec.STRING))
                  .build());

  private final IEventBus modBus;
  private boolean registered;

  public NeoForgePlatformHooks(IEventBus modBus) {
    this.modBus = modBus;
  }

  @Override
  public void registerPersistentData() {
    if (!registered) {
      ATTACHMENTS.register(modBus);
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
    return CuriosApi.getCuriosInventory(player)
        .map(inventory -> inventory.findFirstCurio(stack -> stack.is(Glasses.TAG)).isPresent())
        .orElse(false);
  }

  @Override
  public boolean equipGlasses(Player player, ItemStack stack) {
    return CuriosApi.getCuriosInventory(player)
        .map(
            inventory -> {
              inventory.setEquippedCurio("face", 0, stack);
              return true;
            })
        .orElse(false);
  }

  @Override
  public String getEntityOwner(Entity entity) {
    String owner = entity.getData(OWNER.get());
    return owner == null || owner.isEmpty() ? null : owner;
  }

  @Override
  public void setEntityOwner(Entity entity, String owner) {
    entity.setData(OWNER.get(), owner == null ? "" : owner);
  }

  @Override
  public String getBlockEntityOwner(BlockEntity blockEntity) {
    String owner = blockEntity.getData(OWNER.get());
    return owner == null || owner.isEmpty() ? null : owner;
  }

  @Override
  public void setBlockEntityOwner(BlockEntity blockEntity, String owner) {
    blockEntity.setData(OWNER.get(), owner == null ? "" : owner);
  }

  @Override
  public Map<String, String> getChunkPlacers(LevelChunk chunk) {
    Map<String, String> placers = chunk.getData(PLACERS.get());
    return placers == null || placers.isEmpty() ? null : placers;
  }

  @Override
  public void setChunkPlacers(LevelChunk chunk, Map<String, String> placers) {
    chunk.setData(PLACERS.get(), placers == null ? Map.of() : placers);
  }

  @Override
  public void registerWanderingTrade() {
    NeoForge.EVENT_BUS.addListener(
        WandererTradesEvent.class,
        event ->
            event
                .getGenericTrades()
                .add((trader, random) -> Glasses.wanderingOffer()));
  }
}
