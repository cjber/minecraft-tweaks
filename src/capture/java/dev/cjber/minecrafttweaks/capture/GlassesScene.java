package dev.cjber.minecrafttweaks.capture;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/**
 * Glasses: the hill above the village on a clear morning. The player has poor sight, so the fog
 * closes in a few blocks away and hides the cottage below until they put round glasses on. The
 * camera stands behind the player's shoulder looking down at the cottage, with the player turned to
 * show their face in profile.
 */
final class GlassesScene {
  /** On the hill, beside the TNT crater. The player stands on the nearest open grass. */
  static final BlockPos HILL = new BlockPos(149, 118, 888);

  /** The cottage's front doors, which the camera looks towards past the player's profile. */
  private static final Vec3d COTTAGE = new Vec3d(127, 114, 847.5);

  /** The prescription: how far the player sees clearly without glasses, in blocks. */
  private static final int SIGHT = 24;

  private static FreeCamera.View[] views;

  private GlassesScene() {}

  /** Puts the player on the hill with poor sight and sets up the two candidate views. */
  static void frame(MinecraftClient client) {
    IntegratedServer server = client.getServer();
    BlockPos spot = server.submit(() -> openGrass(server.getOverworld())).join();
    if (spot == null) {
      CaptureClient.fail(client, "no open grass on the glasses hill");
      return;
    }
    Vec3d feet = Vec3d.ofBottomCenter(spot);
    Vec3d toCottage = COTTAGE.subtract(feet);
    float yaw = (float) Math.toDegrees(Math.atan2(-toCottage.x, toCottage.z));
    Vec3d ahead = facing(yaw);
    Vec3d right = facing(yaw + 90);
    views = new FreeCamera.View[2];
    for (int i = 0; i < 2; i++) {
      double back = i == 0 ? 3.2 : 5.0;
      double aside = i == 0 ? 1.3 : 2.2;
      double up = i == 0 ? 2.8 : 3.8;
      Vec3d eye = feet.subtract(ahead.multiply(back)).add(right.multiply(aside)).add(0, up, 0);
      views[i] = FreeCamera.View.looking(eye, COTTAGE.add(0, -3, 0));
    }
    client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    client.options.getFov().setValue(60);
    CaptureClient.server(
        client,
        spot,
        "gamemode survival @a",
        "time set 1000",
        "attribute @p clearsight:unaided_sight base set " + SIGHT,
        "kill @e[type=item]",
        "tp @a ~0.5 ~ ~0.5 %.0f 10".formatted(yaw + 100));
    view(client, 0);
  }

  static void view(MinecraftClient client, int candidate) {
    FreeCamera.view = views[candidate];
  }

  static void wear(MinecraftClient client) {
    IntegratedServer server = client.getServer();
    server.executeSync(() -> {
      ServerPlayerEntity ember = server.getPlayerManager().getPlayerList().get(0);
      TrinketsApi.getTrinketComponent(ember)
          .orElseThrow()
          .getInventory()
          .get("head")
          .get("face")
          .setStack(0, new ItemStack(Glasses.ROUND));
    });
  }

  /** The block above the nearest grass block to the hill point that has nothing above it. */
  private static BlockPos openGrass(ServerWorld world) {
    for (int r = 0; r <= 10; r++) {
      for (int dx = -r; dx <= r; dx++) {
        for (int dz = -r; dz <= r; dz++) {
          if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
          int x = HILL.getX() + dx;
          int z = HILL.getZ() + dz;
          int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
          BlockPos ground = new BlockPos(x, top - 1, z);
          if (world.getBlockState(ground).isOf(Blocks.GRASS_BLOCK)) return ground.up();
        }
      }
    }
    return null;
  }

  private static Vec3d facing(float yaw) {
    double radians = Math.toRadians(yaw);
    return new Vec3d(-Math.sin(radians), 0, Math.cos(radians));
  }
}
