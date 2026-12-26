package dev.cjber.minecrafttweaks.capture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;

/**
 * Cave Curtain: a lantern-lit mine tunnel bored west into the hill beside the village. It runs on
 * into the next chunk, which the client drops with all the terrain behind it as if none had arrived
 * yet, so the far end of the tunnel shows whatever the renderer draws there. The tunnel sits above
 * sea level, where the missing terrain shows daylight sky rather than the dark lower half of the
 * sky.
 *
 * <p>{@link #END} is the floor at the tunnel's closed east end, on its middle line.
 */
final class TunnelScene {
  static final BlockPos END = new BlockPos(134, 104, 787);

  private TunnelScene() {}

  static void build(Minecraft client) {
    List<String> c = new ArrayList<>();
    // Solid rock around the tunnel, so no natural cave or loose gravel breaks into it.
    for (String loose : new String[] {"air", "cave_air", "gravel", "sand", "water", "lava"}) {
      c.add("fill ~-35 ~ ~-3 ~1 ~5 ~3 stone replace " + loose);
    }
    c.add("fill ~-34 ~1 ~-2 ~0 ~4 ~2 air");
    c.add("fill ~-34 ~1 ~ ~0 ~1 ~ rail[shape=east_west]");
    // Timber supports every four blocks, with a lantern under every other beam.
    for (int x = 0; x >= -32; x -= 4) {
      c.add("fill ~%d ~1 ~-2 ~%d ~3 ~-2 spruce_log".formatted(x, x));
      c.add("fill ~%d ~1 ~2 ~%d ~3 ~2 spruce_log".formatted(x, x));
      c.add("fill ~%d ~4 ~-2 ~%d ~4 ~2 stripped_spruce_log[axis=z]".formatted(x, x));
      if (x % 8 == 0) c.add("setblock ~%d ~3 ~-1 lantern[hanging=true]".formatted(x));
    }
    c.add("setblock ~-14 ~3 ~-3 coal_ore");
    c.add("setblock ~-15 ~2 ~-3 coal_ore");
    c.add("setblock ~-19 ~4 ~3 iron_ore");
    c.add("setblock ~-10 ~1 ~3 copper_ore");
    c.add("setblock ~-6 ~1 ~-1 barrel[facing=up]");
    c.add("setblock ~-22 ~4 ~1 cobweb");
    // Not a chest minecart: the game draws those as presents around Christmas.
    c.add("summon furnace_minecart ~-19.5 ~1.1 ~0.5 {Rotation:[90f,0f]}");
    CaptureClient.server(client, END, c.toArray(String[]::new));
  }

  /** Fails the capture if the tunnel's rail is missing, as when a build command did not apply. */
  static void check(Minecraft client) {
    BlockPos rail = END.offset(-8, 1, 0);
    if (!client.level.getBlockState(rail).is(Blocks.RAIL)) {
      CaptureClient.fail(client, "the tunnel was not built: no rail at " + rail);
    }
  }

  /**
   * Drops every chunk west of the camera's on the client, as if none had arrived yet, and rebuilds
   * the renderer so that no terrain built from them earlier stays on screen.
   */
  static void unloadAhead(Minecraft client) {
    ChunkPos camera = client.player.chunkPosition();
    int radius = client.options.getEffectiveRenderDistance() + 3;
    for (int x = camera.x - radius; x < camera.x; x++) {
      for (int z = camera.z - radius; z <= camera.z + radius; z++) {
        client.level.getChunkSource().drop(new ChunkPos(x, z));
      }
    }
    client.levelRenderer.allChanged();
  }
}
