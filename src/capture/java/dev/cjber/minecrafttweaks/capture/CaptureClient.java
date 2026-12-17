package dev.cjber.minecrafttweaks.capture;

import com.mojang.authlib.GameProfile;
import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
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
  private static final String WORLD_NAME = "minecraft-tweaks-capture";
  private static final int STEP_TIMEOUT = 3600;
  private static final int TOTAL_TIMEOUT = 15000;

  /**
   * One scripted step: wait until {@code ready}, run {@code action}, wait {@code delay} ticks, then
   * save {@code shot} if it has one.
   */
  private record Step(
      String name,
      Predicate<MinecraftClient> ready,
      Consumer<MinecraftClient> action,
      int delay,
      String shot) {}

  private static final Predicate<MinecraftClient> IN_WORLD =
      client -> client.getServer() != null && client.player != null && client.world != null;

  private static final List<Step> STEPS =
      List.of(
          new Step("build", IN_WORLD, CaptureClient::buildScenes, 100, null),
          new Step("harvest", IN_WORLD, CaptureClient::harvestRow, 2, null),
          new Step(
              "harvest view",
              IN_WORLD,
              client -> server(client, "tp @a 44.5 -60 36.5 0 32"),
              20,
              "harvest.png"),
          new Step(
              "door approach",
              IN_WORLD,
              client -> server(client, "tp @a 44.0 -60 63.6 180 8"),
              30,
              null),
          new Step("doors", IN_WORLD, CaptureClient::openDoor, 20, "double-doors.png"),
          new Step("tnt", IN_WORLD, CaptureClient::placeTnt, 0, null),
          new Step(
              "death screen",
              client -> client.currentScreen instanceof DeathScreen,
              client -> {},
              60,
              "tnt-witness.png"),
          new Step("respawn", IN_WORLD, CaptureClient::respawn, 20, null),
          new Step(
              "cave",
              client -> IN_WORLD.test(client) && client.player.isAlive(),
              CaptureClient::buildCave,
              100,
              null),
          new Step("curtain", IN_WORLD, CaptureClient::unloadCaptureChunk, 30, "cave-curtain.png"),
          new Step(
              "curtain colour",
              IN_WORLD,
              client -> {
                client.player.networkHandler.sendChatCommand("cavecurtain color #5a2d82");
                client.player.networkHandler.sendChatCommand("cavecurtain opacity 220");
              },
              25,
              "cave-curtain-colour.png"),
          new Step(
              "curtain off",
              IN_WORLD,
              client -> client.player.networkHandler.sendChatCommand("cavecurtain off"),
              12,
              "cave-curtain-off.png"),
          new Step("commands", IN_WORLD, CaptureClient::showCommands, 15, null),
          new Step("chat", CaptureClient::typeNextCommand, client -> {}, 40, "commands.png"));

  private static final List<String> CHAT =
      List.of(
          "cavecurtain on",
          "cavecurtain color #101014",
          "cavecurtain opacity 255",
          "tweaks farmland off",
          "tweaks farmland on",
          "tweaks");

  private static boolean enabled;
  private static boolean done;
  private static boolean worldStarted;
  private static int step = -1;
  private static int phase;
  private static int ticks;
  private static int totalTicks;
  private static File pendingFile;
  private static int screenshotTicks;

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
      LOGGER.info("Minecraft Tweaks screenshots captured");
      done = true;
      client.scheduleStop();
      return;
    }
    Step current = STEPS.get(step);
    if (ticks > STEP_TIMEOUT) {
      fail(client, "Timed out in step " + current.name() + " phase " + phase);
      return;
    }
    switch (phase) {
      case 0 -> {
        if (current.ready().test(client)) {
          current.action().accept(client);
          phase = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (ticks >= current.delay()) {
          if (current.shot() == null) {
            next();
          } else {
            beginScreenshot(client, current.shot());
            phase = 2;
          }
        }
      }
      default -> {
        if (screenshotReady()) {
          LOGGER.info("Captured {}", current.shot());
          next();
        }
      }
    }
  }

  private static void next() {
    step++;
    phase = 0;
    ticks = 0;
  }

  private static void tickCreateWorld(MinecraftClient client) {
    if (ticks == 25) {
      client.getWindow().setWindowedSize(1600, 900);
      client.options.hudHidden = true;
      client.options.pauseOnLostFocus = false;
      client.options.getViewDistance().setValue(8);
      client.options.getFov().setValue(70);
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
                    "Minecraft Tweaks Capture",
                    GameMode.SURVIVAL,
                    false,
                    Difficulty.NORMAL,
                    true,
                    new GameRules(),
                    DataConfiguration.SAFE_MODE),
                new GeneratorOptions(4242L, false, false),
                CaptureClient::flatDimensions,
                null);
      } catch (RuntimeException exception) {
        fail(client, "Could not create the capture world: " + exception);
        return;
      }
      next();
    }
  }

  private static DimensionOptionsRegistryHolder flatDimensions(DynamicRegistryManager registries) {
    return registries
        .get(RegistryKeys.WORLD_PRESET)
        .entryOf(WorldPresets.FLAT)
        .value()
        .createDimensionsRegistryHolder();
  }

  /** The flat world's grass is at y -61. Farm, house and TNT site sit east of the cave scene. */
  private static void buildScenes(MinecraftClient client) {
    client.setScreen(null);
    quiet(client);
    IntegratedServer server = client.getServer();
    server.executeSync(() -> {
      ServerWorld world = server.getOverworld();
      for (int x = -1; x <= 5; x++) {
        for (int z = -1; z <= 4; z++) world.getChunk(x, z);
      }
      run(
          server,
          List.of(
              "gamerule doDaylightCycle false",
              "gamerule doWeatherCycle false",
              "gamerule doMobSpawning false",
              "gamerule randomTickSpeed 0",
              "gamerule showDeathMessages true",
              "time set noon",
              "weather clear",
              "gamemode survival @a",
              "kill @e[type=!player]",
              // A field: three rows of wheat, a water channel, carrots, potatoes and beetroot.
              "fill 39 -61 39 49 -61 47 minecraft:oak_planks",
              "fill 40 -61 40 48 -61 46 minecraft:farmland[moisture=7]",
              "fill 40 -61 43 48 -61 43 minecraft:water",
              "fill 40 -60 40 48 -60 42 minecraft:wheat[age=7]",
              "fill 40 -60 44 48 -60 44 minecraft:carrots[age=7]",
              "fill 40 -60 45 48 -60 45 minecraft:potatoes[age=7]",
              "fill 40 -60 46 48 -60 46 minecraft:beetroots[age=3]",
              // A spruce cabin with a matched pair of oak doors in its south wall.
              "fill 39 -61 52 49 -61 61 minecraft:cobblestone",
              "fill 40 -60 52 48 -56 60 minecraft:spruce_planks hollow",
              "fill 40 -60 52 40 -56 52 minecraft:stripped_spruce_log",
              "fill 48 -60 52 48 -56 52 minecraft:stripped_spruce_log",
              "fill 40 -60 60 40 -56 60 minecraft:stripped_spruce_log",
              "fill 48 -60 60 48 -56 60 minecraft:stripped_spruce_log",
              "fill 43 -60 60 44 -59 60 minecraft:air",
              "setblock 43 -60 60 minecraft:oak_door[facing=south,hinge=right,half=lower]",
              "setblock 43 -59 60 minecraft:oak_door[facing=south,hinge=right,half=upper]",
              "setblock 44 -60 60 minecraft:oak_door[facing=south,hinge=left,half=lower]",
              "setblock 44 -59 60 minecraft:oak_door[facing=south,hinge=left,half=upper]",
              "setblock 41 -58 60 minecraft:glass_pane",
              "setblock 46 -58 60 minecraft:glass_pane",
              "setblock 44 -57 56 minecraft:glowstone",
              "setblock 43 -57 56 minecraft:glowstone",
              "setblock 41 -60 53 minecraft:crafting_table",
              "setblock 42 -60 53 minecraft:furnace[facing=south]",
              "setblock 45 -60 53 minecraft:chest[facing=south]",
              "setblock 47 -60 53 minecraft:barrel[facing=south]",
              "tp @a 44.5 -60 38.5 0 45"));
    });
  }

  /** Right-click the first wheat row through the client, as a player would. */
  private static void harvestRow(MinecraftClient client) {
    for (int x = 41; x <= 47; x++) {
      BlockPos pos = new BlockPos(x, -60, 40);
      BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.NORTH, pos, false);
      client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
    }
  }

  private static void openDoor(MinecraftClient client) {
    BlockPos pos = new BlockPos(43, -60, 60);
    BlockHitResult hit =
        new BlockHitResult(new Vec3d(43.5, -59.5, 60.9), Direction.SOUTH, pos, false);
    client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
  }

  /**
   * Another player places TNT beside a redstone block, which primes it at once. Ember stands close
   * with one heart, so the blast leaves the death screen naming the builder.
   */
  private static void placeTnt(MinecraftClient client) {
    IntegratedServer server = client.getServer();
    server.executeSync(() -> {
      ServerWorld world = server.getOverworld();
      run(
          server,
          List.of(
              "fill 66 -61 36 74 -61 46 minecraft:stone_bricks",
              "setblock 69 -60 40 minecraft:redstone_block",
              "tp @a 70.5 -60 43.5 180 20"));
      ServerPlayerEntity ember = server.getPlayerManager().getPlayerList().get(0);
      ember.setHealth(1.0F);
      FakePlayer builder = FakePlayer.get(world, new GameProfile(UUID.randomUUID(), "Builder"));
      builder.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.TNT));
      BlockPos floor = new BlockPos(70, -61, 40);
      BlockHitResult hit =
          new BlockHitResult(Vec3d.ofCenter(floor).add(0, 0.5, 0), Direction.UP, floor, false);
      builder.getMainHandStack().useOnBlock(new ItemUsageContext(builder, Hand.MAIN_HAND, hit));
    });
  }

  private static void respawn(MinecraftClient client) {
    client.player.requestRespawn();
    client.setScreen(null);
  }

  /** A lit tunnel under a hill; the chunk east of it is unloaded later to open a hole. */
  private static void buildCave(MinecraftClient client) {
    quiet(client);
    server(
        client,
        "gamemode spectator @a",
        "fill 0 0 0 15 26 15 minecraft:stone",
        "fill 0 27 0 15 27 15 minecraft:grass_block",
        "fill 2 21 3 13 25 13 minecraft:air",
        "fill 14 21 3 15 25 13 minecraft:stone_bricks",
        "fill 14 21 6 15 24 10 minecraft:air",
        "fill 2 20 3 15 20 13 minecraft:stone_bricks",
        "fill 16 0 3 26 26 13 minecraft:stone",
        "fill 16 27 3 26 27 13 minecraft:grass_block",
        "fill 16 21 6 21 25 10 minecraft:air",
        "fill 16 20 6 21 20 10 minecraft:stone_bricks",
        "setblock 13 23 4 minecraft:wall_torch[facing=west]",
        "setblock 13 23 12 minecraft:wall_torch[facing=west]",
        "setblock 11 23 3 minecraft:wall_torch[facing=south]",
        "setblock 11 23 13 minecraft:wall_torch[facing=north]",
        "setblock 5 23 3 minecraft:wall_torch[facing=south]",
        "setblock 5 23 13 minecraft:wall_torch[facing=north]",
        "setblock 3 24 2 minecraft:diamond_ore",
        "setblock 3 22 2 minecraft:copper_ore",
        "setblock 7 24 14 minecraft:diamond_ore",
        "setblock 7 22 14 minecraft:copper_ore",
        "setblock 10 24 2 minecraft:copper_ore",
        "setblock 5 24 14 minecraft:copper_ore",
        "setblock 17 23 6 minecraft:wall_torch[facing=south]",
        "setblock 17 23 10 minecraft:wall_torch[facing=north]",
        "setblock 21 23 8 minecraft:wall_torch[facing=west]",
        "setblock 18 24 5 minecraft:diamond_ore",
        "setblock 20 22 5 minecraft:copper_ore",
        "setblock 19 24 11 minecraft:copper_ore",
        "setblock 22 24 8 minecraft:diamond_ore",
        "tp @a 4.5 21 8.5 -90 -10");
  }

  /**
   * Drops chunk (1, 0) on the client only, the state a player sees while terrain streams in. Runs
   * after every other scene that needs the server and client to agree.
   */
  private static void unloadCaptureChunk(MinecraftClient client) {
    client.world.getChunkManager().unload(new ChunkPos(1, 0));
    for (ChunkBuilder.BuiltChunk section : client.worldRenderer.builtChunks) {
      BlockPos origin = section.getOrigin();
      if ((origin.getX() >> 4) == 1 && (origin.getZ() >> 4) == 0) section.delete();
    }
  }

  private static void showCommands(MinecraftClient client) {
    server(client, "tp @a 6.5 21 8.5 -90 -8");
    client.options.hudHidden = false;
    quiet(client);
  }

  private static int chatIndex;

  /**
   * Sends one chat command every third tick so replies arrive in order; ready once all are sent.
   */
  private static boolean typeNextCommand(MinecraftClient client) {
    if (chatIndex < CHAT.size() && client.player != null && ticks % 3 == 0) {
      client.player.networkHandler.sendChatCommand(CHAT.get(chatIndex++));
    }
    return chatIndex >= CHAT.size();
  }

  private static void quiet(MinecraftClient client) {
    client.options.tutorialStep = TutorialStep.NONE;
    client.getTutorialManager().setStep(TutorialStep.NONE);
    client.getToastManager().clear();
    if (client.inGameHud != null) client.inGameHud.getChatHud().clear(true);
  }

  private static void server(MinecraftClient client, String... commands) {
    IntegratedServer server = client.getServer();
    server.executeSync(() -> run(server, List.of(commands)));
  }

  private static void run(IntegratedServer server, List<String> commands) {
    var source = server.getCommandSource().withLevel(4).withSilent();
    for (String command : commands) {
      var parsed = server.getCommandManager().getDispatcher().parse(command, source);
      if (!parsed.getExceptions().isEmpty()) {
        LOGGER.error("Could not parse command {}: {}", command, parsed.getExceptions());
        continue;
      }
      server.getCommandManager().executeWithPrefix(source, command);
    }
  }

  private static void beginScreenshot(MinecraftClient client, String filename) {
    File directory = new File(client.runDirectory, "screenshots");
    if (!directory.isDirectory() && !directory.mkdirs()) {
      fail(client, "Could not create screenshot directory " + directory);
      return;
    }
    pendingFile = new File(directory, filename);
    if (pendingFile.exists() && !pendingFile.delete()) {
      LOGGER.warn("Could not delete old screenshot {}", pendingFile);
    }
    screenshotTicks = 0;
    ScreenshotRecorder.saveScreenshot(
        client.runDirectory, filename, client.getFramebuffer(), message -> {});
  }

  private static boolean screenshotReady() {
    if (++screenshotTicks > 300) {
      LOGGER.error("Capture failed: no screenshot written to {}", pendingFile);
      return true;
    }
    return screenshotTicks >= 8 && pendingFile.isFile() && pendingFile.length() > 0;
  }

  private static void fail(MinecraftClient client, String message) {
    LOGGER.error("Capture failed: {}", message);
    done = true;
    client.scheduleStop();
  }
}
