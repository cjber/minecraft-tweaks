package dev.cjber.minecrafttweaks.tntwitness;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class Witness {
  public static final AttachmentType<String> OWNER =
      AttachmentRegistry.createPersistent(Identifier.of("tnt_witness", "owner"), Codec.STRING);
  private static final AttachmentType<Map<String, String>> PLACERS =
      AttachmentRegistry.createPersistent(
          Identifier.of("tnt_witness", "placers"), Codec.unboundedMap(Codec.STRING, Codec.STRING));

  // Vanilla can remove or immediately prime the block inside a single placement or blast
  // callback.
  private record Placement(World world, BlockPos pos, String owner) {}

  private static final ThreadLocal<Placement> CURRENT = new ThreadLocal<>();

  // The attachment ids keep the stand-alone TNT Witness names, so worlds that used it keep
  // their recorded owners.
  private Witness() {}

  /** Loads this class, which registers both attachment codecs. */
  public static void register() {}

  public static <T> T duringPlacement(World world, BlockPos pos, String name, Supplier<T> action) {
    Placement previous = CURRENT.get();
    CURRENT.set(new Placement(world, pos.toImmutable(), name));
    try {
      return action.get();
    } finally {
      if (previous == null) CURRENT.remove();
      else CURRENT.set(previous);
    }
  }

  public static String currentPlacer(World world, BlockPos pos) {
    Placement current = CURRENT.get();
    return current != null && current.world == world && current.pos.equals(pos)
        ? current.owner
        : null;
  }

  public static String placer(World world, BlockPos pos) {
    Map<String, String> placers = world.getWorldChunk(pos).getAttached(PLACERS);
    return placers == null ? null : placers.get(Long.toString(pos.asLong()));
  }

  public static void record(World world, BlockPos pos, String name) {
    WorldChunk chunk = world.getWorldChunk(pos);
    Map<String, String> old = chunk.getAttachedOrElse(PLACERS, Map.of());
    String key = Long.toString(pos.asLong());
    if (java.util.Objects.equals(old.get(key), name)) return;
    Map<String, String> updated = new HashMap<>(old);
    if (name == null) updated.remove(key);
    else updated.put(key, name);
    chunk.setAttached(PLACERS, updated.isEmpty() ? null : updated);
  }
}
