package dev.cjber.minecrafttweaks.forge;

import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.forge.ForgeGlassesItem;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.GlassesItem;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;

@SuppressWarnings("removal")
public final class ForgePlatformHooks implements PlatformHooks {
  private static final String OWNER_TAG = "tnt_witness_owner";
  private static final Capability<ChunkPlacers> CHUNK_PLACERS =
      CapabilityManager.get(new CapabilityToken<>() {});

  public ForgePlatformHooks(IEventBus modBus) {
    modBus.addListener(
        EventPriority.NORMAL,
        false,
        RegisterCapabilitiesEvent.class,
        event -> event.register(ChunkPlacers.class));
  }

  @Override
  public void registerPersistentData() {
    MinecraftForge.EVENT_BUS.addGenericListener(LevelChunk.class, this::attachChunk);
  }

  private void attachChunk(AttachCapabilitiesEvent<LevelChunk> event) {
    if (!event.getObject().getCapability(CHUNK_PLACERS).isPresent()) {
      event.addCapability(
          new ResourceLocation("tnt_witness", "chunk_placers"), new ChunkPlacers());
    }
  }

  @Override
  public boolean hasGlassesSlot() {
    return Platform.isModLoaded("curios");
  }

  @Override
  public Item createGlassesItem(Item.Properties properties) {
    return new ForgeGlassesItem(properties);
  }

  @Override
  public boolean isWearingGlasses(Player player) {
    return CuriosApi.getCuriosInventory(player)
        .resolve()
        .map(inventory -> inventory.findFirstCurio(stack -> stack.is(Glasses.TAG)).isPresent())
        .orElse(false);
  }

  @Override
  public boolean equipGlasses(Player player, ItemStack stack) {
    return CuriosApi.getCuriosInventory(player)
        .resolve()
        .map(
            inventory -> {
              inventory.setEquippedCurio("head", 0, stack);
              return true;
            })
        .orElse(false);
  }

  @Override
  public String getEntityOwner(Entity entity) {
    CompoundTag tag = entity.getPersistentData();
    return tag.contains(OWNER_TAG) ? tag.getString(OWNER_TAG) : null;
  }

  @Override
  public void setEntityOwner(Entity entity, String owner) {
    CompoundTag tag = entity.getPersistentData();
    if (owner == null || owner.isEmpty()) {
      tag.remove(OWNER_TAG);
    } else {
      tag.putString(OWNER_TAG, owner);
    }
  }

  @Override
  public String getBlockEntityOwner(BlockEntity blockEntity) {
    CompoundTag tag = blockEntity.getPersistentData();
    return tag.contains(OWNER_TAG) ? tag.getString(OWNER_TAG) : null;
  }

  @Override
  public void setBlockEntityOwner(BlockEntity blockEntity, String owner) {
    CompoundTag tag = blockEntity.getPersistentData();
    if (owner == null || owner.isEmpty()) {
      tag.remove(OWNER_TAG);
    } else {
      tag.putString(OWNER_TAG, owner);
    }
  }

  @Override
  public Map<String, String> getChunkPlacers(LevelChunk chunk) {
    return chunk
        .getCapability(CHUNK_PLACERS)
        .resolve()
        .map(placers -> placers.values.isEmpty() ? null : new HashMap<>(placers.values))
        .orElse(null);
  }

  @Override
  public void setChunkPlacers(LevelChunk chunk, Map<String, String> placers) {
    chunk
        .getCapability(CHUNK_PLACERS)
        .ifPresent(
            data -> {
              data.values.clear();
              if (placers != null) {
                data.values.putAll(placers);
              }
              chunk.setUnsaved(true);
            });
  }

  @Override
  public void registerWanderingTrade() {
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.NORMAL,
        false,
        WandererTradesEvent.class,
        event ->
            event
                .getGenericTrades()
                .add((trader, random) -> Glasses.wanderingOffer()));
  }

  private static final class ChunkPlacers
      implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    final Map<String, String> values = new HashMap<>();
    private final LazyOptional<ChunkPlacers> holder = LazyOptional.of(() -> this);

    @Override
    public <T> LazyOptional<T> getCapability(
        @NotNull Capability<T> cap, @Nullable Direction side) {
      return cap == CHUNK_PLACERS ? holder.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
      CompoundTag tag = new CompoundTag();
      CompoundTag placers = new CompoundTag();
      values.forEach(placers::putString);
      tag.put("placers", placers);
      return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
      values.clear();
      CompoundTag placers = tag.getCompound("placers");
      for (String key : placers.getAllKeys()) {
        values.put(key, placers.getString(key));
      }
    }
  }
}
