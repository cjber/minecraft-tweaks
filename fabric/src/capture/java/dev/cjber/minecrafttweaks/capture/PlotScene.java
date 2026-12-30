package dev.cjber.minecrafttweaks.capture;

import dev.cjber.minecrafttweaks.capture.mixin.ParticleEngineAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Sprinkler and Scarecrow shots. Each is a plot built beside the lead farm. Nothing is faked:
 * the farmland is watered by running the game's own random tick over it with a sprinkler standing
 * in the field, and the wheat is grown by running the scarecrow's own scheduled tick.
 */
final class PlotScene {
  /** The middle of the sprinkler plot, on the farmland level. */
  static final BlockPos SPRINKLER_SITE = FarmScene.SITE.offset(-12, 0, 40);

  /** The middle of the scarecrow plot. */
  static final BlockPos SCARECROW_SITE = FarmScene.SITE.offset(-12, 0, 72);

  /** Whether the last drawn frame shows the spray. */
  static boolean sprayDrawn;

  private PlotScene() {}

  static FreeCamera.View sprinklerView() {
    return FreeCamera.View.looking(
        Vec3.atLowerCornerOf(SPRINKLER_SITE).add(-3.2, 2.7, 5.2),
        Vec3.atLowerCornerOf(SPRINKLER_SITE).add(1.5, 0.9, 0.4));
  }

  /** High enough to see the shoots past the ripe wheat. */
  static FreeCamera.View scarecrowView() {
    return FreeCamera.View.looking(
        Vec3.atLowerCornerOf(SCARECROW_SITE).add(8.0, 6.0, 8.0),
        Vec3.atLowerCornerOf(SCARECROW_SITE).add(0.5, 1.5, 0.5));
  }

  static void frame(Minecraft client, FreeCamera.View view, BlockPos site, int fov) {
    FreeCamera.view = view;
    client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    client.options.fov().set(fov);
    CaptureClient.server(client, site, "time set 23400");
  }

  static void leave(Minecraft client) {
    FreeCamera.view = null;
    client.options.setCameraType(CameraType.FIRST_PERSON);
    CaptureClient.server(client, FarmScene.SITE, "time set noon");
  }

  /** Levels a 25 by 25 patch of grass round the plot and lays a fence, flowers and lanterns. */
  private static void ground(List<String> c, long seed) {
    c.add("kill @e[type=!player,distance=..40]");
    c.add("fill ~-14 ~1 ~-14 ~14 ~18 ~14 air");
    c.add("fill ~-14 ~-4 ~-14 ~14 ~-1 ~14 dirt");
    c.add("fill ~-14 ~ ~-14 ~14 ~ ~14 grass_block");
    Random random = new Random(seed);
    String[] plants = {"short_grass", "short_grass", "short_grass", "fern", "oxeye_daisy", "poppy"};
    for (int i = 0; i < 150; i++) {
      int x = -14 + random.nextInt(29);
      int z = -14 + random.nextInt(29);
      if (Math.abs(x) < 11 && Math.abs(z) < 10) continue;
      c.add("setblock ~%d ~1 ~%d %s".formatted(x, z, plants[random.nextInt(plants.length)]));
    }
  }

  /** A fenced field of carrots on dry farmland with one sprinkler in the middle. */
  static void buildSprinkler(Minecraft client) {
    List<String> c = new ArrayList<>();
    ground(c, 5);
    c.add("fill ~-9 ~ ~-8 ~9 ~ ~8 farmland[moisture=0]");
    c.add("fill ~-9 ~1 ~-8 ~9 ~1 ~8 carrots[age=1]");
    c.add("setblock ~1 ~1 ~0 minecrafttweaks:sprinkler");
    c.add("fill ~-10 ~1 ~-9 ~10 ~1 ~-9 oak_fence");
    c.add("fill ~-10 ~1 ~9 ~10 ~1 ~9 oak_fence");
    c.add("fill ~-10 ~1 ~-9 ~-10 ~1 ~9 oak_fence");
    c.add("fill ~10 ~1 ~-9 ~10 ~1 ~9 oak_fence");
    for (int x : new int[] {-10, 0, 10}) c.add("setblock ~%d ~2 ~9 lantern".formatted(x));
    c.add("setblock ~-12 ~1 ~-4 hay_block");
    c.add("setblock ~12 ~1 ~3 barrel[facing=up]");
    CaptureClient.server(client, SPRINKLER_SITE, c.toArray(String[]::new));
  }

  /** Runs the game's random tick on every farmland block, once, as a random tick would. */
  static void water(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeIfPossible(() -> {
      ServerLevel world = server.overworld();
      for (BlockPos pos :
          BlockPos.betweenClosed(
              SPRINKLER_SITE.offset(-9, 0, -8), SPRINKLER_SITE.offset(9, 0, 8))) {
        BlockState state = world.getBlockState(pos);
        if (state.is(Blocks.FARMLAND)) state.randomTick(world, pos.immutable(), world.random);
      }
    });
  }

  /** True once the middle of the plot is wet and the corner is dry, as the caption says. */
  static boolean watered(Minecraft client) {
    return moisture(client, SPRINKLER_SITE.offset(1, 0, 3)) == 7
        && moisture(client, SPRINKLER_SITE.offset(-9, 0, 8)) == 0;
  }

  /**
   * Notes after each drawn frame whether it has water drops clear of the nozzle. The weather is
   * clear, so only the sprinkler makes them.
   */
  static void watchSpray(Minecraft client) {
    double clear = SPRINKLER_SITE.getY() + 2.1;
    sprayDrawn =
        ((ParticleEngineAccess) client.particleEngine)
            .getParticles().values().stream()
                .flatMap(Queue::stream)
                .anyMatch(
                    drop -> drop instanceof SplashParticle && drop.getBoundingBox().minY > clear);
  }

  private static int moisture(Minecraft client, BlockPos pos) {
    BlockState state = client.level.getBlockState(pos);
    return state.is(Blocks.FARMLAND)
        ? state.getValue(net.minecraft.world.level.block.FarmBlock.MOISTURE)
        : -1;
  }

  /** A field of wheat shoots with a scarecrow in it. */
  static void buildScarecrow(Minecraft client) {
    List<String> c = new ArrayList<>();
    ground(c, 9);
    c.add("fill ~-12 ~ ~-9 ~12 ~ ~9 farmland[moisture=7]");
    c.add("fill ~-12 ~1 ~-9 ~12 ~1 ~9 wheat[age=0]");
    c.add("fill ~-1 ~1 ~-1 ~1 ~1 ~1 air");
    c.add("setblock ~ ~1 ~ minecrafttweaks:scarecrow[facing=east]");
    c.add("fill ~-13 ~1 ~-10 ~13 ~1 ~-10 oak_fence");
    c.add("fill ~-13 ~1 ~10 ~13 ~1 ~10 oak_fence");
    c.add("fill ~-13 ~1 ~-10 ~-13 ~1 ~10 oak_fence");
    c.add("fill ~13 ~1 ~-10 ~13 ~1 ~10 oak_fence");
    for (int x : new int[] {-13, 0, 13}) c.add("setblock ~%d ~2 ~10 lantern".formatted(x));
    c.add("time set noon");
    CaptureClient.server(client, SCARECROW_SITE, c.toArray(String[]::new));
  }

  /** Runs the scarecrow's own scheduled tick 1400 times, which ripens the wheat it watches. */
  static void grow(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeIfPossible(() -> {
      ServerLevel world = server.overworld();
      BlockPos pos = SCARECROW_SITE.above();
      for (int i = 0; i < 1400; i++) {
        world.getBlockState(pos).tick(world, pos, world.random);
      }
    });
  }

  /** True once the wheat beside the scarecrow has grown and the far corner has not. */
  static boolean grown(Minecraft client) {
    return age(client, SCARECROW_SITE.offset(2, 1, 2)) > 0
        && age(client, SCARECROW_SITE.offset(-12, 1, 9)) == 0;
  }

  private static int age(Minecraft client, BlockPos pos) {
    BlockState state = client.level.getBlockState(pos);
    return state.is(Blocks.WHEAT)
        ? state.getValue(net.minecraft.world.level.block.CropBlock.AGE)
        : -1;
  }
}
