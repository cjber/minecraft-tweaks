package dev.cjber.minecrafttweaks.capture;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scripted capture run for scripts/capture.sh. It acts only when MINECRAFTTWEAKS_CAPTURE is set and
 * lives in the test-only capture source set, outside the published jar. Every shot comes from real
 * play: clicks go through the client interaction manager and the integrated server.
 */
public final class CaptureClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger("minecrafttweaks-capture");
  private static final long SEED = 4242L;
  private static final String WORLD_NAME = "minecraft-tweaks-capture";
  private static final int STEP_TIMEOUT = 1200;
  private static final int TOTAL_TIMEOUT = 15000;

  /**
   * One scripted step: wait until {@code ready}, run {@code action}, wait {@code delay} ticks and,
   * when {@code settle} is set, for the terrain to finish building, then save {@code shot} if it
   * has one.
   */
  private record Step(
      Predicate<MinecraftClient> ready,
      Consumer<MinecraftClient> action,
      int delay,
      boolean settle,
      String shot) {}

  private static final Predicate<MinecraftClient> IN_WORLD =
      client ->
          client.getServer() != null
              && client.player != null
              && client.world != null
              && client.player.isAlive();

  /** Spots picked for this seed, around a plains village on a hillside. */
  private static final BlockPos FARM = new BlockPos(160, 103, 800);

  private static final BlockPos HOUSE = new BlockPos(126, 112, 846);
  private static final BlockPos BLAST = new BlockPos(152, 118, 882);

  /**
   * Where the player lands on each carrot bed, as offsets from {@link #FARM}: a lane walked through
   * the left bed from front to back, landed with farmland protection off, then the same lane
   * mirrored on the right bed with it on.
   */
  private static final int[][] OFF_LANDINGS = {
    {6, 6}, {7, 6}, {6, 5}, {5, 5}, {5, 4}, {6, 4}, {6, 2}, {7, 2}, {7, 1}, {6, 1}, {6, 0}, {5, 0}
  };

  private static final int[][] ON_LANDINGS = mirrored(OFF_LANDINGS);

  private static final List<Step> STEPS = steps();

  /** The spots reflected across the path, from the left bed onto the right one. */
  private static int[][] mirrored(int[][] spots) {
    int[][] out = new int[spots.length][];
    for (int i = 0; i < spots.length; i++) out[i] = new int[] {21 - spots[i][0], spots[i][1]};
    return out;
  }

  private static Step act(Consumer<MinecraftClient> action, int delay) {
    return new Step(IN_WORLD, action, delay, false, null);
  }

  /** Runs the commands at the site, waits for the view to finish loading and saves it. */
  private static Step view(int fov, BlockPos site, String shot, String... commands) {
    return new Step(
        IN_WORLD,
        client -> {
          client.options.getFov().setValue(fov);
          server(client, site, commands);
        },
        40,
        true,
        shot);
  }

  private static List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    steps.add(act(CaptureClient::prepare, 60));
    farmScene(steps);
    plotScenes(steps);
    steps.add(
        new Step(IN_WORLD, client -> server(client, HOUSE, "tp @a ~20 ~25 ~"), 200, true, null));
    steps.add(act(CaptureClient::buildFarm, 40));
    steps.add(act(CaptureClient::buildHouse, 40));
    steps.add(act(TunnelScene::build, 40));
    doorScene(steps);
    farmlandScene(steps);
    tntScene(steps);
    glassesScene(steps);
    // Last, since dropping the chunk deletes its built sections and nothing may render them again.
    caveScene(steps);
    return steps;
  }

  /** The Sprinkler and Scarecrow shots, each in a plot built beside the lead farm. */
  private static void plotScenes(List<Step> steps) {
    BlockPos sprinkler = PlotScene.SPRINKLER_SITE;
    steps.add(
        new Step(
            IN_WORLD,
            client -> server(client, sprinkler, "gamemode spectator @a", "tp @a ~ ~14 ~"),
            300,
            true,
            null));
    steps.add(act(PlotScene::buildSprinkler, 60));
    steps.add(act(PlotScene::water, 10));
    steps.add(
        act(
            client -> {
              if (!PlotScene.watered(client)) fail(client, "the sprinkler did not water its plot");
            },
            5));
    steps.add(
        new Step(
            IN_WORLD,
            client -> PlotScene.frame(client, PlotScene.sprinklerView(), sprinkler, 45),
            30,
            true,
            "sprinkler.png"));
    BlockPos scarecrow = PlotScene.SCARECROW_SITE;
    steps.add(
        new Step(IN_WORLD, client -> server(client, scarecrow, "tp @a ~ ~14 ~"), 300, true, null));
    steps.add(act(PlotScene::buildScarecrow, 60));
    steps.add(act(PlotScene::grow, 10));
    steps.add(
        act(
            client -> {
              if (!PlotScene.grown(client)) fail(client, "the scarecrow did not grow the wheat");
            },
            5));
    steps.add(
        new Step(
            IN_WORLD,
            client -> PlotScene.frame(client, PlotScene.scarecrowView(), scarecrow, 42),
            30,
            true,
            "scarecrow.png"));
    steps.add(act(PlotScene::leave, 5));
  }

  /** Moves the free camera to a view of the player, waits for it to finish loading and saves it. */
  private static void shoot(List<Step> steps, String shot, int fov, FreeCamera.View view) {
    steps.add(
        new Step(
            IN_WORLD,
            client -> {
              client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
              client.options.getFov().setValue(fov);
              FreeCamera.view = view;
            },
            20,
            true,
            shot));
  }

  /** Double doors at the cottage: the player clicks the right-hand door and both swing open. */
  private static void doorScene(List<Step> steps) {
    Vec3d stand = Vec3d.of(HOUSE).add(2.6, 1, 2.8);
    FreeCamera.View eyes =
        FreeCamera.View.looking(stand.add(0, 1.62, 0), Vec3d.of(HOUSE).add(1.5, 1.6, 1.5));
    steps.add(
        act(
            client ->
                server(
                    client,
                    HOUSE,
                    "time set 11800",
                    "gamemode survival @a",
                    // Village animals wander; keep them out of the doorway.
                    "kill @e[type=!player,distance=..16]",
                    "tp @a %.2f %.2f %.2f %.1f %.1f"
                        .formatted(stand.x, stand.y, stand.z, eyes.yaw(), eyes.pitch())),
            60));
    steps.add(
        new Step(
            client -> IN_WORLD.test(client) && client.player.squaredDistanceTo(stand) < 0.01,
            CaptureClient::openDoor,
            5,
            false,
            null));
    shoot(
        steps,
        "double-doors.png",
        55,
        FreeCamera.View.looking(
            Vec3d.of(HOUSE).add(-2.8, 2.6, 7.5), Vec3d.of(HOUSE).add(1, 2.2, 1.5)));
  }

  /**
   * Farmland protection: the same lane of landings on two matching beds, with the tweak off and on,
   * then the player walks across the intact right bed.
   */
  private static void farmlandScene(List<Step> steps) {
    steps.add(
        act(
            client ->
                server(client, FARM, "time set 1500", "kill @e[type=item]", "tweaks farmland off"),
            5));
    for (int[] spot : OFF_LANDINGS) land(steps, spot);
    steps.add(act(client -> server(client, FARM, "tweaks farmland on"), 5));
    for (int[] spot : ON_LANDINGS) land(steps, spot);
    steps.add(act(CaptureClient::checkFarmland, 1));
    steps.add(act(client -> server(client, FARM, "kill @e[type=item]"), 10));
    shoot(
        steps,
        null,
        70,
        FreeCamera.View.looking(
            Vec3d.of(FARM).add(10.5, 3.5, 11.5), Vec3d.of(FARM).add(10.5, 0, 0.5)));
    int[] start = {15, 5};
    steps.add(
        act(
            client ->
                server(client, FARM, "tp @a ~%d.5 ~1 ~%d.5 90 0".formatted(start[0], start[1])),
            2));
    // Walking does not trample farmland, so the bed stays as the check left it.
    steps.add(
        new Step(
            client -> IN_WORLD.test(client) && landed(client, start),
            client -> client.options.forwardKey.setPressed(true),
            6,
            false,
            "farmland.png"));
    steps.add(act(client -> client.options.forwardKey.setPressed(false), 5));
  }

  /** Drops the player onto one spot of a bed from five blocks up. */
  private static void land(List<Step> steps, int[] spot) {
    steps.add(
        act(
            client ->
                server(client, FARM, "tp @a ~%d.5 ~5 ~%d.5 90 15".formatted(spot[0], spot[1])),
            2));
    steps.add(
        new Step(
            client -> IN_WORLD.test(client) && landed(client, spot), client -> {}, 8, false, null));
  }

  private static boolean landed(MinecraftClient client, int[] spot) {
    return client.player.isOnGround()
        && Math.abs(client.player.getX() - FARM.getX() - spot[0] - 0.5) < 0.1
        && Math.abs(client.player.getZ() - FARM.getZ() - spot[1] - 0.5) < 0.1
        && client.player.getY() < FARM.getY() + 1.5;
  }

  /** TNT Witness at dusk on the hill above the village: the death screen names the builder. */
  private static void tntScene(List<Step> steps) {
    steps.add(
        act(
            client -> {
              FreeCamera.view = null;
              client.options.setPerspective(Perspective.FIRST_PERSON);
              client.options.getFov().setValue(70);
              server(client, BLAST, "time set 12600", "tp @a ~0.5 ~1 ~3.8 180 6");
            },
            100));
    steps.add(act(CaptureClient::placeTnt, 0));
    // The dead player gives off a puff of smoke 20 ticks after dying; wait for it, then clear it
    // and the blast's smoke so neither drifts across the death screen.
    steps.add(
        new Step(
            client -> client.currentScreen instanceof DeathScreen, client -> {}, 40, false, null));
    steps.add(
        new Step(
            client -> client.currentScreen instanceof DeathScreen,
            // Setting the same world again clears every particle.
            client -> client.particleManager.setWorld(client.world),
            2,
            false,
            "tnt-witness.png"));
    steps.add(
        new Step(
            client -> client.currentScreen instanceof DeathScreen,
            CaptureClient::respawn,
            40,
            false,
            null));
  }

  /** Cave Curtain: the mine tunnel with the curtain off and then on. */
  private static void caveScene(List<Step> steps) {
    steps.add(
        act(
            client -> {
              FreeCamera.view = null;
              client.options.setPerspective(Perspective.FIRST_PERSON);
              client.player.networkHandler.sendChatCommand("cavecurtain off");
            },
            0));
    steps.add(
        view(
            70,
            TunnelScene.END,
            null,
            "gamemode spectator @a",
            "attribute @p clearsight:unaided_sight base set 0",
            "time set 6000",
            "tp @a ~-16.5 ~1 ~0.5 90 2"));
    steps.add(act(TunnelScene::check, 0));
    steps.add(new Step(IN_WORLD, TunnelScene::unloadAhead, 20, false, "cave-curtain-off.png"));
    steps.add(
        new Step(
            IN_WORLD,
            client -> client.player.networkHandler.sendChatCommand("cavecurtain on"),
            20,
            false,
            "cave-curtain.png"));
  }

  /** Glasses on the hill above the village: poor sight without them, then round glasses on. */
  private static void glassesScene(List<Step> steps) {
    steps.add(
        new Step(
            IN_WORLD,
            client -> server(client, GlassesScene.HILL, "gamemode spectator @a", "tp @a ~ ~25 ~"),
            200,
            true,
            null));
    steps.add(act(GlassesScene::frame, 60));
    steps.add(new Step(IN_WORLD, client -> {}, 5, true, "glasses-off.png"));
    steps.add(new Step(IN_WORLD, GlassesScene::wear, 40, true, "glasses.png"));
  }

  /**
   * The lead scene: holding a hoe, the player right-clicks their way from the house end of the
   * strip towards the camera, three plants to a row, and the view is saved while the last plant is
   * popping.
   */
  private static void farmScene(List<Step> steps) {
    steps.add(
        new Step(
            IN_WORLD,
            client -> server(client, FarmScene.SITE, "tp @a ~-14 ~12 ~ 90 20"),
            300,
            true,
            null));
    steps.add(act(FarmScene::build, 60));
    steps.add(
        act(
            client ->
                server(
                    client,
                    FarmScene.SITE,
                    "gamemode survival @a",
                    "item replace entity @a weapon.mainhand with iron_hoe"),
            5));
    steps.add(
        new Step(
            client -> IN_WORLD.test(client) && FarmScene.lit(client),
            FarmScene::sow,
            20,
            false,
            null));
    steps.add(act(FarmScene::frame, 5));
    int end = -2;
    for (int i = -16; i <= end; i++) {
      int row = i;
      boolean last = row == end;
      steps.add(act(client -> FarmScene.walk(client, row - 1, last ? -135 : -90), 1));
      for (int side : new int[] {1, 0, -1}) {
        boolean shoot = last && side == -1;
        steps.add(
            new Step(
                client -> IN_WORLD.test(client) && FarmScene.at(client, row - 1),
                client -> FarmScene.click(client, row, side),
                last && !shoot ? 12 : 1,
                false,
                null));
        if (shoot) {
          steps.add(
              new Step(
                  client -> IN_WORLD.test(client) && FarmScene.popping(client, row, side),
                  client -> {},
                  0,
                  false,
                  "harvest.png"));
        }
      }
      steps.add(
          new Step(
              client -> IN_WORLD.test(client) && FarmScene.replanted(client, row),
              client -> {},
              6,
              false,
              null));
    }
    steps.add(act(FarmScene::leave, 5));
  }

  private static boolean enabled;
  private static boolean done;
  private static boolean worldStarted;
  private static int step = -1;
  private static boolean started;
  private static int ticks;
  private static int totalTicks;

  public CaptureClient() {}

  @Override
  public void onInitializeClient() {
    enabled = System.getenv("MINECRAFTTWEAKS_CAPTURE") != null;
    if (enabled) ClientTickEvents.END_CLIENT_TICK.register(CaptureClient::tick);
  }

  private static void tick(MinecraftClient client) {
    if (!enabled || done) return;
    ticks++;
    if (++totalTicks > TOTAL_TIMEOUT) {
      fail(client, "Timed out in step " + step);
      return;
    }
    if (step < 0) {
      tickCreateWorld(client);
      return;
    }
    if (step >= STEPS.size()) {
      LOGGER.info("Homestead Tweaks screenshots captured");
      done = true;
      client.scheduleStop();
      return;
    }
    Step current = STEPS.get(step);
    if (ticks > STEP_TIMEOUT) {
      fail(client, "Timed out in step " + step);
      return;
    }
    if (!started) {
      if (current.ready().test(client)) {
        current.action().accept(client);
        started = true;
        ticks = 0;
      }
    } else if (ticks >= current.delay()
        && (!current.settle() || client.worldRenderer.isTerrainRenderComplete())) {
      if (current.shot() != null) save(client, current.shot());
      next();
    }
  }

  private static void next() {
    step++;
    started = false;
    ticks = 0;
  }

  private static void tickCreateWorld(MinecraftClient client) {
    if (ticks == 25) {
      client.getWindow().setWindowedSize(1600, 900);
      client.options.hudHidden = true;
      client.options.pauseOnLostFocus = false;
      client.options.getViewDistance().setValue(12);
      client.options.getGamma().setValue(1.0);
      quiet(client);
    }
    if (!worldStarted
        && ticks > 60
        && client.currentScreen != null
        && client.getOverlay() == null
        && client.world == null) {
      worldStarted = true;
      try {
        client
            .createIntegratedServerLoader()
            .createAndStart(
                WORLD_NAME,
                new LevelInfo(
                    "Homestead Tweaks Capture",
                    GameMode.SURVIVAL,
                    false,
                    Difficulty.NORMAL,
                    true,
                    new GameRules(),
                    DataConfiguration.SAFE_MODE),
                new GeneratorOptions(SEED, true, false),
                WorldPresets::createDemoOptions,
                null);
      } catch (RuntimeException exception) {
        fail(client, "Could not create the capture world: " + exception);
        return;
      }
      next();
    }
  }

  private static void prepare(MinecraftClient client) {
    client.setScreen(null);
    quiet(client);
    server(
        client,
        BlockPos.ORIGIN,
        "gamerule doDaylightCycle false",
        "gamerule doWeatherCycle false",
        "gamerule doMobSpawning false",
        "gamerule randomTickSpeed 0",
        "gamerule fallDamage false",
        "gamerule naturalRegeneration false",
        "gamerule showDeathMessages true",
        "time set noon",
        "weather clear",
        "gamemode spectator @a");
  }

  /** Two matching carrot beds beside a path. The site is the ground under the left bed's corner. */
  private static void buildFarm(MinecraftClient client) {
    server(
        client,
        FARM,
        "fill ~-6 ~1 ~-5 ~27 ~9 ~14 air",
        "fill ~-6 ~-3 ~-5 ~27 ~-1 ~14 dirt",
        "fill ~-6 ~ ~-5 ~27 ~ ~14 grass_block",
        // Ripe carrots either side of a water channel, in two beds.
        "fill ~3 ~ ~-1 ~9 ~ ~7 oak_log[axis=x]",
        "fill ~4 ~ ~0 ~8 ~ ~6 farmland[moisture=7]",
        "fill ~4 ~ ~3 ~8 ~ ~3 water",
        "fill ~4 ~1 ~0 ~8 ~1 ~2 carrots[age=7]",
        "fill ~4 ~1 ~4 ~8 ~1 ~6 carrots[age=7]",
        "fill ~12 ~ ~-1 ~18 ~ ~7 oak_log[axis=x]",
        "fill ~13 ~ ~0 ~17 ~ ~6 farmland[moisture=7]",
        "fill ~13 ~ ~3 ~17 ~ ~3 water",
        "fill ~13 ~1 ~0 ~17 ~1 ~2 carrots[age=7]",
        "fill ~13 ~1 ~4 ~17 ~1 ~6 carrots[age=7]",
        // Path, and a fence, scarecrow and hay along the back.
        "fill ~10 ~ ~-5 ~11 ~ ~14 dirt_path",
        "fill ~3 ~1 ~-2 ~9 ~1 ~-2 oak_fence",
        "fill ~12 ~1 ~-2 ~18 ~1 ~-2 oak_fence",
        "setblock ~9 ~2 ~-2 lantern",
        "setblock ~12 ~2 ~-2 lantern",
        "setblock ~6 ~2 ~-2 hay_block",
        "setblock ~6 ~3 ~-2 carved_pumpkin[facing=south]",
        "setblock ~8 ~1 ~-3 composter[level=6]",
        "setblock ~4 ~1 ~-3 hay_block[axis=x]",
        "setblock ~5 ~1 ~-3 hay_block[axis=z]",
        "setblock ~4 ~2 ~-3 hay_block[axis=z]",
        "setblock ~17 ~1 ~-3 hay_block[axis=x]",
        "setblock ~16 ~1 ~-3 hay_block[axis=z]",
        "setblock ~17 ~2 ~-3 hay_block[axis=z]",
        "setblock ~13 ~1 ~-3 barrel[facing=up]");
  }

  /**
   * A timber cottage. The site is the ground under the doorway's left side; the front faces south.
   */
  private static void buildHouse(MinecraftClient client) {
    server(
        client,
        HOUSE,
        "fill ~-6 ~1 ~-9 ~7 ~12 ~8 air",
        "fill ~-6 ~-3 ~-9 ~7 ~-1 ~8 dirt",
        "fill ~-6 ~ ~-9 ~7 ~ ~8 grass_block",
        // Walls, floor and timber frame.
        "fill ~-4 ~ ~-7 ~5 ~ ~0 spruce_planks",
        "fill ~-4 ~1 ~-7 ~5 ~4 ~0 white_terracotta hollow",
        "fill ~-3 ~1 ~-6 ~4 ~4 ~-1 air",
        "fill ~-3 ~ ~-6 ~4 ~ ~-1 spruce_planks",
        "fill ~-4 ~1 ~0 ~5 ~1 ~0 cobblestone",
        "fill ~-4 ~1 ~-7 ~-4 ~1 ~0 cobblestone",
        "fill ~5 ~1 ~-7 ~5 ~1 ~0 cobblestone",
        "fill ~-4 ~4 ~0 ~5 ~4 ~0 stripped_dark_oak_log[axis=x]",
        "fill ~-4 ~1 ~0 ~-4 ~3 ~0 dark_oak_log",
        "fill ~5 ~1 ~0 ~5 ~3 ~0 dark_oak_log",
        "fill ~-1 ~1 ~0 ~-1 ~3 ~0 dark_oak_log",
        "fill ~2 ~1 ~0 ~2 ~3 ~0 dark_oak_log",
        "fill ~0 ~3 ~0 ~1 ~3 ~0 dark_oak_planks",
        "fill ~-3 ~2 ~0 ~-2 ~3 ~0 glass_pane[east=true,west=true]",
        "fill ~3 ~2 ~0 ~4 ~3 ~0 glass_pane[east=true,west=true]",
        // Gabled roof.
        "fill ~-4 ~5 ~-6 ~5 ~5 ~-1 white_terracotta",
        "fill ~-4 ~6 ~-5 ~5 ~6 ~-2 white_terracotta",
        "fill ~-4 ~7 ~-4 ~5 ~7 ~-3 white_terracotta",
        "fill ~-5 ~4 ~1 ~6 ~4 ~1 dark_oak_stairs[facing=north]",
        "fill ~-5 ~5 ~0 ~6 ~5 ~0 dark_oak_stairs[facing=north]",
        "fill ~-5 ~6 ~-1 ~6 ~6 ~-1 dark_oak_stairs[facing=north]",
        "fill ~-5 ~7 ~-2 ~6 ~7 ~-2 dark_oak_stairs[facing=north]",
        "fill ~-5 ~8 ~-3 ~6 ~8 ~-3 dark_oak_stairs[facing=north]",
        "fill ~-5 ~4 ~-8 ~6 ~4 ~-8 dark_oak_stairs[facing=south]",
        "fill ~-5 ~5 ~-7 ~6 ~5 ~-7 dark_oak_stairs[facing=south]",
        "fill ~-5 ~6 ~-6 ~6 ~6 ~-6 dark_oak_stairs[facing=south]",
        "fill ~-5 ~7 ~-5 ~6 ~7 ~-5 dark_oak_stairs[facing=south]",
        "fill ~-5 ~8 ~-4 ~6 ~8 ~-4 dark_oak_stairs[facing=south]",
        // The matched pair of doors on a stone step, hinged on the outer edges to open outwards.
        "fill ~0 ~1 ~0 ~1 ~2 ~0 air",
        "fill ~-1 ~ ~1 ~2 ~ ~1 stone_bricks",
        "setblock ~0 ~1 ~1 birch_door[facing=south,hinge=right,half=lower]",
        "setblock ~0 ~2 ~1 birch_door[facing=south,hinge=right,half=upper]",
        "setblock ~1 ~1 ~1 birch_door[facing=south,hinge=left,half=lower]",
        "setblock ~1 ~2 ~1 birch_door[facing=south,hinge=left,half=upper]",
        // Inside: hearth, shelves, rug and lanterns.
        "fill ~-1 ~1 ~-6 ~2 ~3 ~-6 bricks",
        "fill ~0 ~1 ~-6 ~1 ~2 ~-6 air",
        "fill ~0 ~1 ~-7 ~1 ~2 ~-7 bricks",
        "fill ~0 ~1 ~-6 ~1 ~1 ~-6 campfire[facing=south]",
        "fill ~-3 ~1 ~-6 ~-2 ~3 ~-6 bookshelf",
        "fill ~3 ~1 ~-6 ~4 ~3 ~-6 bookshelf",
        "fill ~0 ~1 ~-4 ~1 ~1 ~-1 red_carpet",
        "setblock ~3 ~1 ~-3 spruce_fence",
        "setblock ~3 ~2 ~-3 spruce_pressure_plate",
        "setblock ~-2 ~1 ~-3 crafting_table",
        "setblock ~-1 ~4 ~-3 lantern[hanging=true]",
        "setblock ~2 ~4 ~-3 lantern[hanging=true]",
        // Garden.
        "fill ~0 ~ ~2 ~1 ~ ~8 dirt_path",
        "fill ~-3 ~1 ~1 ~-2 ~1 ~1 flowering_azalea_leaves[persistent=true]",
        "fill ~3 ~1 ~1 ~4 ~1 ~1 flowering_azalea_leaves[persistent=true]",
        "setblock ~-1 ~3 ~1 lantern[hanging=true]",
        "setblock ~2 ~3 ~1 lantern[hanging=true]",
        "setblock ~5 ~1 ~1 barrel[facing=up]",
        "setblock ~-3 ~1 ~2 oxeye_daisy",
        "setblock ~-1 ~1 ~2 poppy",
        "setblock ~3 ~1 ~2 cornflower",
        "setblock ~-2 ~1 ~2 oxeye_daisy");
  }

  private static void openDoor(MinecraftClient client) {
    BlockPos pos = HOUSE.add(1, 1, 1);
    BlockHitResult hit =
        new BlockHitResult(Vec3d.ofCenter(pos).add(0, 0, -0.3), Direction.SOUTH, pos, false);
    client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
  }

  /**
   * The caption compares the beds, so the capture fails unless every switched-off landing trampled
   * its block and the right bed is whole.
   */
  private static void checkFarmland(MinecraftClient client) {
    for (int[] spot : OFF_LANDINGS) {
      BlockPos pos = FARM.add(spot[0], 0, spot[1]);
      if (!client.world.getBlockState(pos).isOf(Blocks.DIRT)) {
        fail(client, "the landing at " + pos + " with protection off did not trample it");
        return;
      }
    }
    for (BlockPos pos : BlockPos.iterate(FARM.add(13, 0, 0), FARM.add(17, 0, 6))) {
      if (pos.getZ() == FARM.getZ() + 3) continue;
      if (!client.world.getBlockState(pos).isOf(Blocks.FARMLAND)
          || !client.world.getBlockState(pos.up()).isOf(Blocks.CARROTS)) {
        fail(client, "the landing with protection on changed the bed at " + pos);
        return;
      }
    }
  }

  /**
   * Another player places TNT beside a redstone block, which primes it at once. Ember stands close
   * with half a heart, so the blast leaves the death screen naming the builder.
   */
  private static void placeTnt(MinecraftClient client) {
    IntegratedServer server = client.getServer();
    server.executeSync(() -> {
      run(server, BLAST, "setblock ~-1 ~1 ~ redstone_block", "setblock ~ ~1 ~ air");
      server.getPlayerManager().getPlayerList().get(0).setHealth(1.0F);
      FakePlayer builder =
          FakePlayer.get(server.getOverworld(), new GameProfile(UUID.randomUUID(), "Builder"));
      builder.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TNT));
      BlockHitResult hit =
          new BlockHitResult(Vec3d.ofCenter(BLAST, 1.0), Direction.UP, BLAST, false);
      var used =
          builder.getMainHandStack().useOnBlock(new ItemUsageContext(builder, Hand.MAIN_HAND, hit));
      if (!used.isAccepted()) {
        LOGGER.error(
            "Capture failed: TNT was not placed, {} on {}",
            used,
            server.getOverworld().getBlockState(BLAST));
      }
    });
  }

  private static void respawn(MinecraftClient client) {
    client.player.requestRespawn();
    client.setScreen(null);
  }

  private static void quiet(MinecraftClient client) {
    client.options.tutorialStep = TutorialStep.NONE;
    client.getTutorialManager().setStep(TutorialStep.NONE);
    client.getToastManager().clear();
    if (client.inGameHud != null) client.inGameHud.getChatHud().clear(true);
  }

  static void server(MinecraftClient client, BlockPos site, String... commands) {
    IntegratedServer server = client.getServer();
    server.executeSync(() -> run(server, site, commands));
  }

  /** Runs each command as an operator standing on the site, so "~" coordinates count from it. */
  private static void run(IntegratedServer server, BlockPos site, String... commands) {
    var source = server.getCommandSource().withLevel(4).withSilent().withPosition(Vec3d.of(site));
    for (String command : commands) {
      var parsed = server.getCommandManager().getDispatcher().parse(command, source);
      if (!parsed.getExceptions().isEmpty() || parsed.getReader().canRead()) {
        LOGGER.error("Capture failed: could not parse command {}", command);
        continue;
      }
      server.getCommandManager().execute(parsed, command);
    }
  }

  /** Saves the frame, and fails the capture if it is too small, nearly black or one flat colour. */
  private static void save(MinecraftClient client, String filename) {
    Path path = client.runDirectory.toPath().resolve("screenshots").resolve(filename);
    try (NativeImage image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
      double sum = 0;
      double squares = 0;
      int count = 0;
      for (int y = 0; y < image.getHeight(); y += 4) {
        for (int x = 0; x < image.getWidth(); x += 4) {
          int color = image.getColor(x, y);
          double light = ((color & 255) + (color >> 8 & 255) + (color >> 16 & 255)) / 3.0;
          sum += light;
          squares += light * light;
          count++;
        }
      }
      double mean = sum / count;
      double spread = Math.sqrt(squares / count - mean * mean);
      if (image.getWidth() < 1600 || image.getHeight() < 900 || mean < 20 || spread < 20) {
        LOGGER.error(
            "Capture failed: {} is {}x{} with brightness {} and spread {}",
            filename,
            image.getWidth(),
            image.getHeight(),
            mean,
            spread);
      }
      Files.createDirectories(path.getParent());
      image.writeTo(path);
      LOGGER.info("Captured {}", filename);
    } catch (IOException exception) {
      LOGGER.error("Capture failed: could not write {}", path, exception);
    }
  }

  static void fail(MinecraftClient client, String message) {
    LOGGER.error("Capture failed: {}", message);
    done = true;
    client.scheduleStop();
  }
}
