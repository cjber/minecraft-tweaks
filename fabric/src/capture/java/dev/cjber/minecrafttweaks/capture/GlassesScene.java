package dev.cjber.minecrafttweaks.capture;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Glasses: the hill above the village on a clear morning. The player has poor sight, so the fog
 * closes in a few blocks away and hides the village below until they put round glasses on. A level
 * camera stands just behind them with the village in the middle of the frame and the player at the
 * side, turned to show their face in profile.
 */
final class GlassesScene {
  /** On the hill, beside the TNT crater. The player stands on the highest open grass near it. */
  static final BlockPos HILL = new BlockPos(149, 118, 888);

  /** The cottage's front doors, which the camera looks towards past the player. */
  private static final Vec3 COTTAGE = new Vec3(127, 114, 847.5);

  /** The prescription: how far the player sees clearly without glasses, in blocks. */
  private static final int SIGHT = 24;

  private GlassesScene() {}

  /** Puts the player on the hill with poor sight and the camera on the view of the village. */
  static void frame(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    ServerLevel world = server.overworld();
    BlockPos spot = server.submit(() -> openGrass(world)).join();
    if (spot == null) {
      CaptureClient.fail(client, "no open grass on the glasses hill");
      return;
    }
    Vec3 feet = Vec3.atBottomCenterOf(spot);
    Vec3 toCottage = COTTAGE.subtract(feet);
    float yaw = (float) Math.toDegrees(Math.atan2(-toCottage.x, toCottage.z));
    Vec3 ahead = facing(yaw);
    Vec3 right = facing(yaw + 90);
    // Close enough that the player stays inside the clear distance the fog leaves without glasses.
    Vec3 eye = feet.subtract(ahead.scale(3.5)).add(right.scale(1.6)).add(0, 1.3, 0);
    int ground =
        server
            .submit(() ->
                world.getHeight(
                    Heightmap.Types.MOTION_BLOCKING,
                    (int) Math.floor(eye.x),
                    (int) Math.floor(eye.z)))
            .join();
    Vec3 camera = new Vec3(eye.x, Math.max(eye.y, ground + 1.2), eye.z);
    client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    client.options.fov().set(60);
    CaptureClient.server(
        client,
        spot,
        "gamemode survival @a",
        "time set 1000",
        "attribute @p clearsight:unaided_sight base set " + SIGHT,
        "kill @e[type=item]",
        // Village mobs wander; keep them out of the foreground.
        "kill @e[type=!player,distance=..32]",
        "fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace short_grass",
        "fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace tall_grass",
        "tp @a ~0.5 ~ ~0.5 %.0f 0".formatted(yaw + 100));
    FreeCamera.view = FreeCamera.View.looking(camera, COTTAGE.add(0, 1, 0));
  }

  static void wear(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeIfPossible(() -> {
      ServerPlayer ember = server.getPlayerList().getPlayers().get(0);
      TrinketsApi.getTrinketComponent(ember)
          .orElseThrow()
          .getInventory()
          .get("head")
          .get("face")
          .setItem(0, new ItemStack(Glasses.ROUND));
    });
  }

  /**
   * The block above the highest grass block within six of the hill point that has nothing above it,
   * so no bank rises around the player; the nearest one on a tie.
   */
  private static BlockPos openGrass(ServerLevel world) {
    BlockPos best = null;
    for (int r = 0; r <= 6; r++) {
      for (int dx = -r; dx <= r; dx++) {
        for (int dz = -r; dz <= r; dz++) {
          if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
          int x = HILL.getX() + dx;
          int z = HILL.getZ() + dz;
          int top = world.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
          BlockPos ground = new BlockPos(x, top - 1, z);
          if (world.getBlockState(ground).is(Blocks.GRASS_BLOCK)
              && (best == null || top > best.getY())) best = ground.above();
        }
      }
    }
    return best;
  }

  private static Vec3 facing(float yaw) {
    double radians = Math.toRadians(yaw);
    return new Vec3(-Math.sin(radians), 0, Math.cos(radians));
  }
}
