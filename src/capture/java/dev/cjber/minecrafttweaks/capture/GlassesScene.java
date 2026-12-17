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
 * Glasses: a forest ridge above a river valley at sunrise. The player has poor sight, so fog closes
 * in until they put round glasses on. The player stands near the camera, half turned towards it,
 * and the valley runs away behind them.
 */
final class GlassesScene {
  /** Near the top of the ridge. The player stands on the nearest open grass. */
  static final BlockPos RIDGE = new BlockPos(110, 105, 512);

  /** The river below, which the camera looks towards. */
  private static final Vec3d VALLEY = new Vec3d(165, 63, 455);

  /** The prescription: how far the player sees clearly without glasses, in blocks. */
  private static final int SIGHT = 20;

  private static FreeCamera.View[] views;

  private GlassesScene() {}

  /** Puts the player on the ridge with poor sight and sets up the two candidate views. */
  static void frame(MinecraftClient client) {
    IntegratedServer server = client.getServer();
    BlockPos spot = server.submit(() -> openGrass(server.getOverworld())).join();
    if (spot == null) {
      CaptureClient.fail(client, "no open grass on the glasses ridge");
      return;
    }
    Vec3d feet = Vec3d.ofBottomCenter(spot);
    Vec3d down = VALLEY.subtract(feet);
    float valley = (float) Math.toDegrees(Math.atan2(-down.x, down.z));
    Vec3d ahead = facing(valley);
    Vec3d left = facing(valley - 90);
    views = new FreeCamera.View[2];
    for (int i = 0; i < 2; i++) {
      double back = i == 0 ? 3.2 : 5.5;
      double aside = i == 0 ? 1.2 : 2.0;
      Vec3d eye = feet.subtract(ahead.multiply(back)).subtract(left.multiply(aside)).add(0, 1.8, 0);
      views[i] = FreeCamera.View.looking(eye, eye.add(ahead.multiply(10)).add(0, -1.2, 0));
    }
    client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    client.options.getFov().setValue(60);
    CaptureClient.server(
        client,
        spot,
        "gamemode survival @a",
        "time set 23300",
        "attribute @p clearsight:unaided_sight base set " + SIGHT,
        "tp @a ~0.5 ~ ~0.5 %.0f 5".formatted(valley + 135));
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

  /** The nearest grass block to the ridge point with nothing solid above it, as the block above. */
  private static BlockPos openGrass(ServerWorld world) {
    for (int r = 0; r <= 10; r++) {
      for (int dx = -r; dx <= r; dx++) {
        for (int dz = -r; dz <= r; dz++) {
          if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
          int x = RIDGE.getX() + dx;
          int z = RIDGE.getZ() + dz;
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
