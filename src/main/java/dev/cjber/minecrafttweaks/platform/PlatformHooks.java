package dev.cjber.minecrafttweaks.platform;

import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/** Loader-specific pieces that Minecraft and Architectury do not cover. */
public interface PlatformHooks {
  static PlatformHooks get() {
    if (Holder.INSTANCE == null) {
      throw new IllegalStateException("Platform hooks have not been installed");
    }
    return Holder.INSTANCE;
  }

  static void set(PlatformHooks hooks) {
    Holder.INSTANCE = hooks;
  }

  final class Holder {
    private static PlatformHooks INSTANCE;
  }

  void registerPersistentData();

  boolean hasGlassesSlot();

  Item createGlassesItem(Item.Properties properties);

  /**
   * Whether glasses sit in the one slot they work from: Trinkets head/face or the Curios head slot.
   */
  boolean isWearingGlasses(Player player);

  String getEntityOwner(Entity entity);

  void setEntityOwner(Entity entity, String owner);

  String getBlockEntityOwner(BlockEntity blockEntity);

  void setBlockEntityOwner(BlockEntity blockEntity, String owner);

  Map<String, String> getChunkPlacers(LevelChunk chunk);

  void setChunkPlacers(LevelChunk chunk, Map<String, String> placers);

  //? if >=1.21 {
  /** The id of the size the player chose, or null before they choose. Saved with the player. */
  String getFolkSize(Player player);

  void setFolkSize(Player player, String size);
  //?}

  //? if <26.3 {
  /** Adds the glasses to the wandering trader's common trades. */
  void registerWanderingTrade();
  //?}
}
