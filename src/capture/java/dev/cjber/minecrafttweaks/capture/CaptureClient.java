package dev.cjber.minecrafttweaks.capture;

import com.mojang.authlib.GameProfile;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.emi.trinkets.api.TrinketsApi;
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
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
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

  /** Spots picked for this seed: a plains village on a hillside with a cave under it. */
  private static final BlockPos FARM = new BlockPos(160, 103, 800);

  private static final BlockPos HOUSE = new BlockPos(126, 112, 846);
  private static final BlockPos BLAST = new BlockPos(152, 118, 882);
  private static final BlockPos CAVE = new BlockPos(166, 62, 855);

  private static final List<Step> STEPS = steps();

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
    steps.add(
        new Step(IN_WORLD, client -> server(client, HOUSE, "tp @a ~20 ~25 ~"), 200, true, null));
    steps.add(act(CaptureClient::buildFarm, 40));
    steps.add(act(CaptureClient::buildHouse, 40));
    // Double doors: one click on one door.
    steps.add(
        act(
            client -> server(client, HOUSE, "gamemode survival @a", "tp @a ~1 ~1 ~3.6 180 10"),
            60));
    steps.add(act(CaptureClient::openDoor, 5));
    steps.add(
        view(45, HOUSE, "double-doors.png", "gamemode spectator @a", "tp @a ~3.6 ~1.1 ~4 135 10"));
    // Farmland: animals fall onto the crops first, then Ember lands among them.
    steps.add(act(CaptureClient::dropAnimals, 30));
    steps.add(
        act(
            client -> {
              client.options.getFov().setValue(55);
              client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
              server(
                  client,
                  FARM,
                  "execute as @e[tag=capture] run data merge entity @s {NoAI:1b}",
                  "gamemode survival @a",
                  "tp @a ~16.5 ~0.95 ~2.5 180 -14");
            },
            100));
    steps.add(act(client -> server(client, FARM, "tp @a ~16.5 ~5 ~2.5 180 -14"), 4));
    steps.add(
        new Step(
            client -> IN_WORLD.test(client) && client.player.isOnGround(),
            client -> {},
            2,
            false,
            "farmland.png"));
    steps.add(act(CaptureClient::checkFarmland, 1));
    // Glasses: the same view with poor sight, then with round glasses on.
    steps.add(
        view(
            35,
            FARM,
            "glasses-off.png",
            "attribute Ember clearsight:unaided_sight base set 16",
            "tp @a ~11 ~1 ~-1.5 180 0"));
    steps.add(act(CaptureClient::wearGlasses, 40));
    steps.add(new Step(IN_WORLD, client -> {}, 5, true, "glasses.png"));
    // TNT Witness: the blast kills Ember and the death screen names the builder.
    steps.add(
        act(
            client -> {
              client.options.setPerspective(Perspective.FIRST_PERSON);
              client.options.getFov().setValue(70);
              server(
                  client,
                  BLAST,
                  "attribute Ember clearsight:unaided_sight base set 0",
                  "tp @a ~0.5 ~1 ~3.8 180 14");
            },
            100));
    steps.add(act(CaptureClient::placeTnt, 0));
    steps.add(
        new Step(
            client -> client.currentScreen instanceof DeathScreen,
            client -> {},
            60,
            false,
            "tnt-witness.png"));
    steps.add(
        new Step(
            client -> client.currentScreen instanceof DeathScreen,
            CaptureClient::respawn,
            40,
            false,
            null));
    // Cave Curtain: one camera, the next chunk unloaded on the client, the curtain off and then on.
    steps.add(act(client -> client.player.networkHandler.sendChatCommand("cavecurtain off"), 0));
    steps.add(view(70, CAVE, null, "gamemode spectator @a", "tp @a ~0.5 ~-0.1 ~0.5 -90 3"));
    steps.add(
        act(
            client ->
                server(
                    client,
                    CAVE,
                    "setblock ~3 ~-1 ~-2 torch",
                    "setblock ~3 ~-1 ~3 torch",
                    "setblock ~3 ~1 ~8 torch",
                    "setblock ~7 ~2 ~-4 torch",
                    "setblock ~8 ~ ~1 torch",
                    "setblock ~8 ~ ~6 torch"),
            40));
    steps.add(
        new Step(IN_WORLD, CaptureClient::unloadNextChunk, 20, false, "cave-curtain-off.png"));
    steps.add(
        new Step(
            IN_WORLD,
            client -> client.player.networkHandler.sendChatCommand("cavecurtain on"),
            20,
            false,
            "cave-curtain.png"));
    return steps;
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
    harvestStrip(steps, "harvest.png", FarmScene.VIEW);
    steps.add(act(FarmScene::leave, 5));
  }

  /** Harvests the strip row by row, saving the shot on the last plant. */
  private static void harvestStrip(List<Step> steps, String shot, FarmScene.Camera view) {
    steps.add(act(client -> FarmScene.frame(client, view), 5));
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
                  shot));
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

  /** Two fenced plots beside a path. The site is the ground under the first plot's near corner. */
  private static void buildFarm(MinecraftClient client) {
    server(
        client,
        FARM,
        "fill ~-3 ~1 ~-5 ~23 ~9 ~10 air",
        "fill ~-2 ~-3 ~-1 ~22 ~-1 ~9 dirt",
        "fill ~-2 ~ ~-4 ~22 ~ ~9 grass_block",
        // Wheat either side of a water channel.
        "fill ~-1 ~ ~-1 ~9 ~ ~7 oak_log[axis=x]",
        "fill ~0 ~ ~0 ~8 ~ ~6 farmland[moisture=7]",
        "fill ~0 ~ ~3 ~8 ~ ~3 water",
        "fill ~0 ~1 ~0 ~8 ~1 ~2 wheat[age=7]",
        "fill ~0 ~1 ~4 ~8 ~1 ~6 wheat[age=7]",
        // Young carrots and potatoes.
        "fill ~12 ~ ~-1 ~21 ~ ~7 oak_log[axis=x]",
        "fill ~13 ~ ~0 ~20 ~ ~6 farmland[moisture=7]",
        "fill ~13 ~ ~5 ~20 ~ ~5 water",
        "fill ~13 ~1 ~0 ~20 ~1 ~4 carrots[age=4]",
        "fill ~13 ~1 ~6 ~20 ~1 ~6 potatoes[age=7]",
        // Path, fence, scarecrow and hay.
        "fill ~10 ~ ~-4 ~11 ~ ~9 dirt_path",
        "fill ~-1 ~1 ~8 ~9 ~1 ~8 oak_fence",
        "fill ~12 ~1 ~8 ~21 ~1 ~8 oak_fence",
        "setblock ~9 ~2 ~8 lantern",
        "setblock ~12 ~2 ~8 lantern",
        "setblock ~3 ~2 ~8 hay_block",
        "setblock ~3 ~3 ~8 carved_pumpkin[facing=north]",
        "setblock ~7 ~1 ~7 composter[level=6]",
        "setblock ~0 ~1 ~7 hay_block[axis=x]",
        "setblock ~1 ~1 ~7 hay_block[axis=z]",
        "setblock ~0 ~2 ~7 hay_block[axis=z]",
        "setblock ~20 ~1 ~7 hay_block[axis=x]",
        "setblock ~19 ~1 ~7 hay_block[axis=z]",
        "setblock ~20 ~2 ~7 hay_block[axis=z]",
        "setblock ~13 ~1 ~7 barrel[facing=up]");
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
    BlockPos pos = HOUSE.add(0, 1, 1);
    BlockHitResult hit =
        new BlockHitResult(Vec3d.ofCenter(pos).add(0, 0, -0.3), Direction.SOUTH, pos, false);
    client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
  }

  private static void dropAnimals(MinecraftClient client) {
    server(
        client,
        FARM,
        "kill @e[type=item]",
        "summon cow ~14.5 ~5 ~4 {Tags:[capture],Rotation:[150f,0f]}",
        "summon sheep ~19 ~5 ~3.5 {Tags:[capture],Rotation:[215f,0f]}");
  }

  /** The caption says every plant survived, so the capture fails if one block was trampled. */
  private static void checkFarmland(MinecraftClient client) {
    for (BlockPos pos : BlockPos.iterate(FARM.add(13, 0, 0), FARM.add(20, 0, 4))) {
      if (!client.world.getBlockState(pos).isOf(Blocks.FARMLAND)
          || !client.world.getBlockState(pos.up()).isOf(Blocks.CARROTS)) {
        LOGGER.error("Capture failed: the landing changed the field at {}", pos);
      }
    }
  }

  private static void wearGlasses(MinecraftClient client) {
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

  /** Drops the chunk east of the cave camera on the client, as if it had not arrived yet. */
  private static void unloadNextChunk(MinecraftClient client) {
    ChunkPos next = new ChunkPos((CAVE.getX() >> 4) + 1, CAVE.getZ() >> 4);
    client.world.getChunkManager().unload(next);
    for (ChunkBuilder.BuiltChunk section : client.worldRenderer.builtChunks) {
      if (new ChunkPos(section.getOrigin()).equals(next)) section.delete();
    }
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

  private static void fail(MinecraftClient client, String message) {
    LOGGER.error("Capture failed: {}", message);
    done = true;
    client.scheduleStop();
  }
}
