package dev.cjber.minecrafttweaks.fabric;

import com.mojang.serialization.Codec;
import dev.architectury.platform.Platform;
import dev.cjber.minecrafttweaks.fabric.FabricGlassesItem;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
//? if <26.4 {
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
//?}
//? if <1.21.11 {
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
//? if <26.4 {
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
//?} else {
/*import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
*///?}

public final class FabricPlatformHooks implements PlatformHooks {
  private static final AttachmentType<String> OWNER =
      AttachmentRegistry.createPersistent(witnessId("owner"), Codec.STRING);
  private static final AttachmentType<Map<String, String>> PLACERS =
      AttachmentRegistry.createPersistent(
          witnessId("placers"), Codec.unboundedMap(Codec.STRING, Codec.STRING));

  //? if <1.21.11 {
  private static ResourceLocation witnessId(String path) {
    //? if <1.21 {
    /*return new ResourceLocation("tnt_witness", path);
    *///?} else {
    return ResourceLocation.fromNamespaceAndPath("tnt_witness", path);
    //?}
  }
  //?} else {
  /*private static Identifier witnessId(String path) {
    return Identifier.fromNamespaceAndPath("tnt_witness", path);
  }
  *///?}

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
    //? if <26.4 {
    return TrinketsApi.getTrinketComponent(player)
        .map(component -> (Map<String, Map<String, TrinketInventory>>) component.getInventory())
        .map(inventory -> inventory.get("head"))
        .map(head -> head.get("face"))
        .map(face -> face.hasAnyMatching(stack -> stack.is(Glasses.TAG)))
        .orElse(false);
    //?} else {
    /*return TrinketsApi.getAttachment(player).isEquipped(stack -> stack.is(Glasses.TAG));
    *///?}
  }

  @Override
  public boolean equipGlasses(Player player, ItemStack stack) {
    //? if <26.4 {
    return TrinketItem.equipItem(player, stack);
    //?} else {
    /*TrinketInventory face = TrinketsApi.getAttachment(player).getInventory("head/face");
    if (face == null) {
      return false;
    }
    TrinketSlotAccess access = face.getSlotAccess(0);
    return access != null && access.set(stack);
    *///?}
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
    //? if <1.21.11 {
    TradeOfferHelper.registerWanderingTraderOffers(
        1, factories -> factories.add((entity, random) -> Glasses.wanderingOffer()));
    //?} elif <26.4 {
    /*TradeOfferHelper.registerWanderingTraderOffers(
        builder ->
            builder.addOffersToPool(
                TradeOfferHelper.WanderingTraderOffersBuilder.SELL_SPECIAL_ITEMS_POOL,
                (level, entity, random) -> Glasses.wanderingOffer()));
    *///?}
  }
}
