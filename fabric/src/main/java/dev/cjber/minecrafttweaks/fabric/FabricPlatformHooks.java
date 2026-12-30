package dev.cjber.minecrafttweaks.fabric;

import com.mojang.serialization.Codec;
import dev.architectury.platform.Platform;
//? if >=1.21 {
import dev.cjber.minecrafttweaks.homestead.Homestead;
//?}
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
//? if <26.3 {
import dev.cjber.minecrafttweaks.glasses.Glasses;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class FabricPlatformHooks implements PlatformHooks {
  private static final AttachmentType<String> OWNER =
      AttachmentRegistry.createPersistent(witnessId("owner"), Codec.STRING);
  private static final AttachmentType<Map<String, String>> PLACERS =
      AttachmentRegistry.createPersistent(
          witnessId("placers"), Codec.unboundedMap(Codec.STRING, Codec.STRING));

  //? if >=1.21 {
  private static final AttachmentType<String> FOLK_SIZE =
      AttachmentRegistry.createPersistent(Homestead.id("folk_size"), Codec.STRING);
  //?}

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
    return TrinketsSlot.createGlassesItem(properties);
  }

  @Override
  public boolean isWearingGlasses(Player player) {
    return TrinketsSlot.isWearingGlasses(player);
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

  //? if >=1.21 {
  @Override
  public String getFolkSize(Player player) {
    return player.getAttached(FOLK_SIZE);
  }

  @Override
  public void setFolkSize(Player player, String size) {
    player.setAttached(FOLK_SIZE, size);
  }
  //?}

  //? if <26.3 {
  @Override
  public void registerWanderingTrade() {
    //? if <1.21.11 {
    TradeOfferHelper.registerWanderingTraderOffers(
        1, factories -> factories.add((entity, random) -> Glasses.wanderingOffer()));
    //?} elif <26.3 {
    /*TradeOfferHelper.registerWanderingTraderOffers(
        builder ->
            builder.addOffersToPool(
                TradeOfferHelper.WanderingTraderOffersBuilder.SELL_COMMON_ITEMS_POOL,
                (level, entity, random) -> Glasses.wanderingOffer()));
    *///?}
  }
  //?}
}
