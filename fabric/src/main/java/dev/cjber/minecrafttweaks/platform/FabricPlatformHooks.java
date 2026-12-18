package dev.cjber.minecrafttweaks.platform;

import java.nio.file.Path;
import java.util.Map;
import dev.architectury.platform.Platform;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import dev.cjber.minecrafttweaks.client.FabricGlassesItem;
import dev.cjber.minecrafttweaks.client.GlassesClient;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import java.nio.file.Path;
import java.util.Map;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class FabricPlatformHooks implements PlatformHooks {
  private static final AttachmentType<String> OWNER =
      AttachmentRegistry.createPersistent(
          ResourceLocation.fromNamespaceAndPath("tnt_witness", "owner"), Codec.STRING);
  private static final AttachmentType<Map<String, String>> PLACERS =
      AttachmentRegistry.createPersistent(
          ResourceLocation.fromNamespaceAndPath("tnt_witness", "placers"),
          Codec.unboundedMap(Codec.STRING, Codec.STRING));

  @Override
  public void registerPersistentData() {}

  @Override
  public boolean hasGlassesSlot() {
    return Platform.isModLoaded("trinkets");
  }

  @Override
  public Item createGlassesItem(Item.Properties properties) {
    return new FabricGlassesItem(properties);
  }

  @Override
  public boolean isWearingGlasses(Player player) {
    return TrinketsApi.getTrinketComponent(player)
        .map(component -> (Map<String, Map<String, TrinketInventory>>) component.getInventory())
        .map(inventory -> inventory.get("head"))
        .map(head -> head.get("face"))
        .map(face -> face.hasAnyMatching(stack -> stack.is(Glasses.TAG)))
        .orElse(false);
  }

  @Override
  public boolean equipGlasses(Player player, ItemStack stack) {
    return TrinketItem.equipItem(player, stack);
  }

  @Override
  public String getEntityOwner(Entity entity) {
    return entity.getAttached(OWNER);
  }

  @Override
  public void setEntityOwner(Entity entity, String owner) {
    entity.setAttached(OWNER, owner);
  }

  @Override
  public String getBlockEntityOwner(BlockEntity blockEntity) {
    return blockEntity.getAttached(OWNER);
  }

  @Override
  public void setBlockEntityOwner(BlockEntity blockEntity, String owner) {
    blockEntity.setAttached(OWNER, owner);
  }

  @Override
  public Map<String, String> getChunkPlacers(LevelChunk chunk) {
    return chunk.getAttached(PLACERS);
  }

  @Override
  public void setChunkPlacers(LevelChunk chunk, Map<String, String> placers) {
    chunk.setAttached(PLACERS, placers);
  }

  @Override
  public void registerWanderingTrade() {
    TradeOfferHelper.registerWanderingTraderOffers(
        1, factories -> factories.add((entity, random) -> Glasses.wanderingOffer()));
  }
}
