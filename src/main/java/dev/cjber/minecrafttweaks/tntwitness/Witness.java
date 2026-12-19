package dev.cjber.minecrafttweaks.tntwitness;

import com.mojang.authlib.GameProfile;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class Witness {
  // Vanilla can remove or immediately prime the block inside a single placement or blast
  // callback.
  private record Placement(Level world, BlockPos pos, String owner) {}

  private static final ThreadLocal<Placement> CURRENT = new ThreadLocal<>();
  private static final ThreadLocal<Placement> EXPECTED = new ThreadLocal<>();
  //? if <1.21 {
  /*private static final ThreadLocal<Placement> REMOVED = new ThreadLocal<>();
  *///?}

  private Witness() {}

  /** Loads the loader's persistent storage types. */
  public static void register() {
    PlatformHooks.get().registerPersistentData();
  }

  public static <T> T duringPlacement(Level world, BlockPos pos, String name, Supplier<T> action) {
    Placement previous = CURRENT.get();
    CURRENT.set(new Placement(world, pos.immutable(), name));
    try {
      return action.get();
    } finally {
      if (previous == null) CURRENT.remove();
      else CURRENT.set(previous);
    }
  }

  /** Runs the action as the placer of the block at this position, if it has one. */
  public static <T> T asPlacer(Level world, BlockPos pos, Supplier<T> action) {
    String owner = placer(world, pos);
    return owner == null ? action.get() : duringPlacement(world, pos, owner, action);
  }

  public static String currentPlacer(Level world, BlockPos pos) {
    Placement current = CURRENT.get();
    return current != null && current.world == world && current.pos.equals(pos)
        ? current.owner
        : null;
  }

  /**
   * Remembers the placer for a block whose onPlace runs after the item use returns, as Forge and
   * NeoForge defer it until their place event passes.
   */
  public static void expectPlacement(Level world, BlockPos pos, String name) {
    EXPECTED.set(new Placement(world, pos.immutable(), name));
  }

  /** Drops a placer that no onPlace consumed, such as when the place event was cancelled. */
  public static void clearExpectedPlacement() {
    EXPECTED.remove();
  }

  /** Consumes the deferred placer, if it belongs to this block. */
  public static String takeExpectedPlacer(Level world, BlockPos pos) {
    Placement expected = EXPECTED.get();
    if (expected != null && expected.world == world && expected.pos.equals(pos)) {
      EXPECTED.remove();
      return expected.owner;
    }
    return null;
  }

  // 1.20.1 calls wasExploded only after the exploded block is gone, so a removal clears the
  // placer but keeps it here. Every removal overwrites it, so it always belongs to the last one.
  //? if <1.21 {
  /*public static void forget(Level world, BlockPos pos) {
    REMOVED.set(new Placement(world, pos.immutable(), placer(world, pos)));
    record(world, pos, null);
  }

  public static String removedPlacer(Level world, BlockPos pos) {
    Placement removed = REMOVED.get();
    return removed != null && removed.world == world && removed.pos.equals(pos)
        ? removed.owner
        : null;
  }
  *///?}

  public static String placer(Level world, BlockPos pos) {
    Map<String, String> placers = PlatformHooks.get().getChunkPlacers(world.getChunkAt(pos));
    return placers == null ? null : placers.get(Long.toString(pos.asLong()));
  }

  public static void record(Level world, BlockPos pos, String name) {
    LevelChunk chunk = world.getChunkAt(pos);
    Map<String, String> old = PlatformHooks.get().getChunkPlacers(chunk);
    if (old == null) old = Map.of();
    String key = Long.toString(pos.asLong());
    if (Objects.equals(old.get(key), name)) return;
    Map<String, String> updated = new HashMap<>(old);
    if (name == null) updated.remove(key);
    else updated.put(key, name);
    PlatformHooks.get().setChunkPlacers(chunk, updated.isEmpty() ? null : updated);
  }

  public static String owner(Entity entity) {
    return PlatformHooks.get().getEntityOwner(entity);
  }

  public static void setOwner(Entity entity, String owner) {
    PlatformHooks.get().setEntityOwner(entity, owner);
  }

  public static String blockOwner(BlockEntity blockEntity) {
    return PlatformHooks.get().getBlockEntityOwner(blockEntity);
  }

  public static void setBlockOwner(BlockEntity blockEntity, String owner) {
    PlatformHooks.get().setBlockEntityOwner(blockEntity, owner);
  }

  public static String playerName(Player player) {
    return profileName(player.getGameProfile());
  }

  public static String profileName(GameProfile profile) {
    //? if <1.21.11 {
    return profile.getName();
    //?} else {
    /*return profile.name();
    *///?}
  }
}
