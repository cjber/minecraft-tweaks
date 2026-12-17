package dev.cjber.minecrafttweaks.capture;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.feature.TreeConfiguredFeatures;

/**
 * The lead image: a farm at sunset, where the player walks through ripe wheat towards the farmhouse
 * and harvests a strip three plants wide. The farm is built here. The strip is not: every plant in
 * it is right-clicked through the client, so the mod harvests and replants it.
 *
 * <p>{@link #SITE} is the farmland block at the middle of the strip's east end. The strip runs
 * west.
 */
public final class FarmScene {
  static final BlockPos SITE = new BlockPos(84, 65, 2046);

  /** Beside the strip, looking west along it towards the house and the setting sun. */
  private static final Camera VIEW = new Camera(Vec3d.of(SITE).add(1.5, 2.4, -1), 98, 6);

  public record Camera(Vec3d pos, float yaw, float pitch) {}

  /** The free camera, or null for the player's own. */
  public static Camera camera;

  private FarmScene() {}

  static void frame(MinecraftClient client) {
    camera = VIEW;
    client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    client.options.getFov().setValue(55);
    CaptureClient.server(client, SITE, "time set 12300");
  }

  /** Back to the player's own eyes at noon, with nothing in their pockets. */
  static void leave(MinecraftClient client) {
    camera = null;
    client.options.setPerspective(Perspective.FIRST_PERSON);
    client.player.getInventory().selectedSlot = 0;
    CaptureClient.server(client, SITE, "clear @a", "time set noon", "gamemode spectator @a");
  }

  static void build(MinecraftClient client) {
    List<String> c = new ArrayList<>();
    c.add("fill ~-34 ~1 ~-23 ~3 ~18 ~12 air");
    c.add("fill ~-34 ~-3 ~-23 ~3 ~-1 ~12 dirt");
    c.add("fill ~-34 ~ ~-23 ~3 ~ ~12 grass_block");
    field(c);
    CaptureClient.server(client, SITE, c.toArray(String[]::new));
    List<String> home = new ArrayList<>();
    yard(home);
    house(home);
    wing(home);
    BlockPos yard = SITE.add(4, 0, -3);
    CaptureClient.server(client, yard, home.toArray(String[]::new));
    client.getServer().executeSync(() -> trees(client.getServer().getOverworld(), yard));
  }

  /** Tilled ground, watered in four places and fenced on both sides. */
  private static void field(List<String> c) {
    c.add("fill ~-16 ~ ~-8 ~0 ~ ~8 farmland[moisture=7]");
    for (int side : new int[] {-10, 10}) {
      c.add("fill ~-17 ~1 ~%d ~1 ~1 ~%d oak_fence".formatted(side, side));
      for (int x = 0; x >= -16; x -= 8) c.add("setblock ~%d ~2 ~%d lantern".formatted(x, side));
    }
  }

  /** Wheat pops off in the dark, so sowing waits until daylight has reached the levelled field. */
  static boolean lit(MinecraftClient client) {
    for (BlockPos pos : BlockPos.iterate(SITE.add(-16, 1, -8), SITE.add(0, 1, 8))) {
      if (client.world.getBaseLightLevel(pos, 0) < 15) return false;
    }
    return true;
  }

  /** Fills the field with ripe wheat. */
  static void sow(MinecraftClient client) {
    List<String> c = new ArrayList<>();
    c.add("kill @e[type=item]");
    c.add("fill ~-16 ~1 ~-8 ~0 ~1 ~8 wheat[age=7]");
    // The water stands around four lantern posts.
    for (int x : new int[] {-4, -12}) {
      for (int z : new int[] {-4, 4}) {
        c.add("setblock ~%d ~1 ~%d oak_fence".formatted(x, z));
        c.add("setblock ~%d ~ ~%d oak_fence[waterlogged=true]".formatted(x, z));
        c.add("setblock ~%d ~2 ~%d lantern".formatted(x, z));
      }
    }
    // A scarecrow near the house.
    c.add("setblock ~-15 ~1 ~7 oak_fence");
    c.add("setblock ~-15 ~2 ~7 hay_block");
    c.add("setblock ~-15 ~2 ~6 oak_fence[south=true]");
    c.add("setblock ~-15 ~2 ~8 oak_fence[north=true]");
    c.add("setblock ~-15 ~3 ~7 carved_pumpkin[facing=east]");
    CaptureClient.server(client, SITE, c.toArray(String[]::new));
  }

  /** The path, hay, flowers and animals between the field and the house. */
  private static void yard(List<String> c) {
    Random random = new Random(11);
    String[] plants = {
      "short_grass", "short_grass", "short_grass", "fern", "oxeye_daisy", "poppy", "dandelion"
    };
    for (int i = 0; i < 260; i++) {
      int x = -38 + random.nextInt(42);
      int z = -20 + random.nextInt(33);
      if (x > -22 && x < -2 && z > -8) continue;
      c.add("setblock ~%d ~1 ~%d %s".formatted(x, z, plants[random.nextInt(plants.length)]));
    }
    c.add("fill ~-22 ~1 ~-9 ~-21 ~1 ~9 air");
    c.add("fill ~-22 ~ ~-8 ~-21 ~ ~4 dirt_path");
    c.add("fill ~-24 ~1 ~-7 ~-22 ~1 ~-5 air");
    c.add("fill ~-24 ~ ~-7 ~-22 ~ ~-6 dirt_path");
    c.add("fill ~-25 ~1 ~5 ~-24 ~1 ~7 hay_block[axis=x]");
    c.add("fill ~-25 ~2 ~5 ~-24 ~2 ~6 hay_block[axis=z]");
    c.add("setblock ~-23 ~1 ~7 hay_block");
    c.add("setblock ~-23 ~1 ~3 barrel[facing=up]");
    c.add("setblock ~-23 ~1 ~2 composter[level=7]");
    c.add("summon cow ~-27 ~1 ~3.5 {NoAI:1b,Rotation:[-60f,0f]}");
    c.add("summon sheep ~-23.5 ~1 ~-12 {NoAI:1b,Rotation:[-120f,0f]}");
    c.add("summon chicken ~-21.5 ~1 ~1.5 {NoAI:1b,Rotation:[-40f,0f]}");
    c.add("summon chicken ~-22.2 ~1 ~-1.4 {NoAI:1b,Rotation:[150f,0f]}");
  }

  /** A timber-framed farmhouse with its gable end facing east over the field. */
  private static void house(List<String> c) {
    c.add("fill ~-35 ~ ~-10 ~-26 ~ ~-2 spruce_planks");
    c.add("fill ~-35 ~1 ~-10 ~-26 ~5 ~-2 smooth_quartz");
    c.add("fill ~-35 ~1 ~-10 ~-26 ~1 ~-2 cobblestone");
    // The gable and the roof, narrowing by one block on each side per course.
    for (int i = 0; i < 5; i++) {
      int y = 5 + i;
      if (i > 0) {
        c.add("fill ~-35 ~%d ~%d ~-26 ~%d ~%d smooth_quartz".formatted(y, -11 + i, y, -1 - i));
      }
      c.add(
          "fill ~-36 ~%d ~%d ~-25 ~%d ~%d dark_oak_stairs[facing=south]"
              .formatted(y, -11 + i, y, -11 + i));
      c.add(
          "fill ~-36 ~%d ~%d ~-25 ~%d ~%d dark_oak_stairs[facing=north]"
              .formatted(y, -1 - i, y, -1 - i));
    }
    c.add("fill ~-36 ~10 ~-6 ~-25 ~10 ~-6 dark_oak_slab");
    c.add("fill ~-36 ~9 ~-6 ~-25 ~9 ~-6 dark_oak_planks");
    c.add("fill ~-34 ~1 ~-9 ~-27 ~4 ~-3 air");
    c.add("fill ~-34 ~5 ~-9 ~-27 ~5 ~-3 spruce_planks");
    // Timber frame on the gable end.
    for (int z : new int[] {-10, -2}) {
      c.add("fill ~-26 ~1 ~%d ~-26 ~4 ~%d stripped_dark_oak_log".formatted(z, z));
      c.add("fill ~-35 ~1 ~%d ~-35 ~4 ~%d stripped_dark_oak_log".formatted(z, z));
    }
    c.add("fill ~-26 ~5 ~-10 ~-26 ~5 ~-2 stripped_dark_oak_log[axis=z]");
    c.add("fill ~-26 ~1 ~-7 ~-26 ~4 ~-7 stripped_dark_oak_log");
    c.add("fill ~-26 ~1 ~-5 ~-26 ~4 ~-5 stripped_dark_oak_log");
    c.add("setblock ~-26 ~1 ~-6 spruce_door[facing=west,half=lower]");
    c.add("setblock ~-26 ~2 ~-6 spruce_door[facing=west,half=upper]");
    // Lit windows.
    c.add("fill ~-26 ~2 ~-9 ~-26 ~3 ~-8 orange_stained_glass_pane[north=true,south=true]");
    c.add("fill ~-26 ~2 ~-4 ~-26 ~3 ~-3 orange_stained_glass_pane[north=true,south=true]");
    c.add("fill ~-26 ~7 ~-7 ~-26 ~7 ~-5 orange_stained_glass_pane[north=true,south=true]");
    c.add("fill ~-28 ~2 ~-9 ~-28 ~3 ~-8 ochre_froglight");
    c.add("fill ~-28 ~2 ~-4 ~-28 ~3 ~-3 ochre_froglight");
    c.add("fill ~-27 ~7 ~-7 ~-27 ~7 ~-5 air");
    c.add("fill ~-28 ~7 ~-7 ~-28 ~7 ~-5 ochre_froglight");
    c.add("fill ~-32 ~2 ~-2 ~-30 ~3 ~-2 orange_stained_glass_pane[east=true,west=true]");
    c.add("fill ~-32 ~2 ~-4 ~-30 ~3 ~-4 ochre_froglight");
    c.add("fill ~-25 ~1 ~-10 ~-25 ~1 ~-8 flowering_azalea_leaves[persistent=true]");
    c.add("fill ~-25 ~1 ~-4 ~-25 ~1 ~-2 flowering_azalea_leaves[persistent=true]");
    // Porch.
    c.add("fill ~-25 ~ ~-7 ~-24 ~ ~-5 spruce_planks");
    c.add("fill ~-24 ~1 ~-8 ~-24 ~3 ~-8 spruce_fence");
    c.add("fill ~-24 ~1 ~-4 ~-24 ~3 ~-4 spruce_fence");
    c.add("fill ~-25 ~4 ~-8 ~-24 ~4 ~-4 spruce_slab");
    c.add("setblock ~-24 ~3 ~-7 lantern[hanging=true]");
    c.add("setblock ~-24 ~3 ~-5 lantern[hanging=true]");
    // Chimney, with a fire at the top for smoke.
    c.add("fill ~-34 ~1 ~-4 ~-33 ~11 ~-3 bricks");
    c.add("fill ~-34 ~12 ~-4 ~-33 ~12 ~-3 brick_wall");
    c.add("setblock ~-34 ~11 ~-4 hay_block");
    c.add("setblock ~-34 ~12 ~-4 campfire");
  }

  /** A low wing on the north side, its ridge running north. */
  private static void wing(List<String> c) {
    c.add("fill ~-34 ~ ~-17 ~-28 ~ ~-11 spruce_planks");
    c.add("fill ~-34 ~1 ~-17 ~-28 ~3 ~-11 smooth_quartz");
    c.add("fill ~-34 ~1 ~-17 ~-28 ~1 ~-11 cobblestone");
    for (int i = 0; i < 4; i++) {
      int y = 3 + i;
      if (i > 0) {
        c.add("fill ~%d ~%d ~-17 ~%d ~%d ~-11 smooth_quartz".formatted(-35 + i, y, -27 - i, y));
      }
      c.add(
          "fill ~%d ~%d ~-18 ~%d ~%d ~-11 dark_oak_stairs[facing=west]"
              .formatted(-27 - i, y, -27 - i, y));
      c.add(
          "fill ~%d ~%d ~-18 ~%d ~%d ~-11 dark_oak_stairs[facing=east]"
              .formatted(-35 + i, y, -35 + i, y));
    }
    c.add("fill ~-31 ~7 ~-18 ~-31 ~7 ~-11 dark_oak_slab");
    c.add("fill ~-33 ~1 ~-16 ~-29 ~2 ~-11 air");
    c.add("fill ~-28 ~1 ~-17 ~-28 ~2 ~-17 stripped_dark_oak_log");
    c.add("fill ~-28 ~2 ~-15 ~-28 ~2 ~-13 orange_stained_glass_pane[north=true,south=true]");
    c.add("fill ~-30 ~2 ~-15 ~-30 ~2 ~-13 ochre_froglight");
  }

  private static void trees(ServerWorld world, BlockPos site) {
    var feature =
        world
            .getRegistryManager()
            .get(RegistryKeys.CONFIGURED_FEATURE)
            .getOrThrow(TreeConfiguredFeatures.FANCY_OAK);
    int[][] spots = {{-31, 13}, {-38, -13}, {-36, -19}, {-26, -19}};
    for (int[] spot : spots) {
      var random = net.minecraft.util.math.random.Random.create(31L * spot[0] + spot[1]);
      BlockPos pos = site.add(spot[0], 1, spot[1]);
      world.setBlockState(pos, Blocks.AIR.getDefaultState());
      feature.generate(world, world.getChunkManager().getChunkGenerator(), random, pos);
    }
  }

  /** Moves the player to a row of the strip, as if walking down it. */
  static void walk(MinecraftClient client, int row, float yaw) {
    CaptureClient.server(client, SITE, "tp @a ~%.1f ~1 ~0.5 %.0f 30".formatted(row + 0.5, yaw));
  }

  /** True once the client has arrived at the row: the server drops clicks sent before that. */
  static boolean at(MinecraftClient client, int row) {
    return Math.abs(client.player.getX() - SITE.getX() - row - 0.5) < 0.1;
  }

  /** Right-clicks one plant of the strip through the client, as a player would. */
  static void click(MinecraftClient client, int row, int side) {
    client.player.setBodyYaw(client.player.getYaw());
    BlockPos pos = SITE.add(row, 1, side);
    BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
    ActionResult result =
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
    if (result.shouldSwingHand()) client.player.swingHand(Hand.MAIN_HAND);
  }

  /** The harvest the player has picked up goes in their hand. */
  static void holdWheat(MinecraftClient client) {
    for (int slot = 0; slot < 9; slot++) {
      if (client.player.getInventory().getStack(slot).isOf(Items.WHEAT)) {
        client.player.getInventory().selectedSlot = slot;
      }
    }
  }

  /** True while the arm swings and the harvest from the plant has popped up above the wheat. */
  static boolean popping(MinecraftClient client, int row, int side) {
    BlockPos pos = SITE.add(row, 1, side);
    Box plant = new Box(pos).expand(0.5, 1, 0.5);
    return client.player.handSwinging
        && !client
            .world
            .getEntitiesByClass(ItemEntity.class, plant, item -> item.getY() > pos.getY() + 0.8)
            .isEmpty();
  }

  /** The caption says the strip was replanted, so the capture waits here until each plant is. */
  static boolean replanted(MinecraftClient client, int row) {
    for (int side = -1; side <= 1; side++) {
      BlockState state = client.world.getBlockState(SITE.add(row, 1, side));
      if (!state.isOf(Blocks.WHEAT) || state.get(CropBlock.AGE) != 0) return false;
    }
    return true;
  }
}
