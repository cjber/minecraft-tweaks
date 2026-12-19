package dev.cjber.minecrafttweaks.gametest;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
//? if <1.21.11 {
import net.minecraft.world.level.GameRules;
//?} else {
/*import net.minecraft.world.level.gamerules.GameRules;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if <1.21.11 {
import net.minecraft.world.entity.vehicle.MinecartTNT;
//?} else {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
*///?}

final class TntWitnessTests {
  private static final BlockPos SITE = new BlockPos(3, 2, 3);

  private TntWitnessTests() {}

  private static ServerPlayer player(GameTestHelper test, String name) {
    return Players.named(test, name);
  }

  private static void useItem(GameTestHelper test, String name, Item item, BlockPos surface) {
    ServerPlayer player = player(test, name);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
    BlockPos pos = test.absolutePos(surface);
    var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    var result =
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    test.assertTrue(result.consumesAction(), "Item use failed: " + item);
  }

  private static void placeTnt(GameTestHelper test) {
    test.setBlock(SITE.below(), Blocks.STONE);
    useItem(test, "Builder", Items.TNT, SITE.below());
  }

  private static void checkBlast(GameTestHelper test, Runnable explode, String owner) {
    checkBlastMessage(test, explode, "Cow was blown up by " + owner);
  }

  private static void checkBlastMessage(GameTestHelper test, Runnable explode, String expected) {
    LivingEntity victim = test.spawn(EntityType.COW, SITE.east());
    victim.setHealth(1);
    explode.run();
    test.assertTrue(victim.isDeadOrDying(), "The blast should kill the nearby victim");
    // LivingEntity clears its damage tracker on death but retains the fatal damage source.
    var damage = victim.getLastDamageSource();
    test.assertTrue(damage != null, "Expected the fatal explosion damage source");
    String message = damage.getLocalizedDeathMessage(victim).getString();
    TestSupport.assertEqual(test, message, expected, "Death message");
    test.succeed();
  }

  public static void switchedOffKeepsVanillaMessage(GameTestHelper test) {
    test.setBlock(SITE.west(), Blocks.REDSTONE_BLOCK);
    placeTnt(test);
    PrimedTnt tnt = TestSupport.findClosest(test, EntityType.TNT, SITE, 1);
    Switches.with(
        config -> config.tntWitness = false,
        () ->
            checkBlastMessage(
                test,
                () -> {
                  tnt.setFuse(1);
                  tnt.tick();
                },
                "Cow blew up"));
  }

  public static void alreadyPoweredPlacement(GameTestHelper test) {
    test.setBlock(SITE.west(), Blocks.REDSTONE_BLOCK);
    placeTnt(test);
    PrimedTnt tnt = TestSupport.findClosest(test, EntityType.TNT, SITE, 1);
    checkBlast(
        test,
        () -> {
          tnt.setFuse(1);
          tnt.tick();
        },
        "Builder");
  }

  public static void separateIgniter(GameTestHelper test) {
    placeTnt(test);
    ServerPlayer lighter = player(test, "Lighter");
    lighter.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
    test.useBlock(SITE, lighter);
    PrimedTnt original = TestSupport.findClosest(test, EntityType.TNT, SITE, 1);
    PrimedTnt loaded = TestSupport.create(test, EntityType.TNT);
    TestSupport.load(test, loaded, TestSupport.save(test, original));
    original.discard();
    checkBlast(
        test,
        () -> {
          loaded.setFuse(1);
          loaded.tick();
        },
        "Lighter");
  }

  private static void activate(MinecartTNT cart, GameTestHelper test) {
    //? if <1.21.11 {
    cart.activateMinecart(0, 0, 0, true);
    //?} else {
    /*cart.activateMinecart(test.getLevel(), 0, 0, 0, true);
    *///?}
  }

  public static void cartOnActivatorRail(GameTestHelper test) {
    test.setBlock(SITE.below(), Blocks.STONE);
    test.setBlock(SITE, Blocks.ACTIVATOR_RAIL);
    useItem(test, "RailBuilder", Items.TNT_MINECART, SITE);
    MinecartTNT cart = TestSupport.findClosest(test, EntityType.TNT_MINECART, SITE, 1);
    activate(cart, test);
    cart.setDeltaMovement(0, 0, 0);
    // The fuse and owner must both survive the cart's save boundary.
    CompoundTag saved = TestSupport.save(test, cart);
    cart.discard();
    MinecartTNT restored = TestSupport.create(test, EntityType.TNT_MINECART);
    TestSupport.load(test, restored, saved);
    test.assertTrue(restored.isPrimed(), "The activator rail lit the cart");
    checkBlast(
        test,
        () -> {
          for (int i = 0; i < 82 && !restored.isRemoved(); i++) restored.tick();
        },
        "RailBuilder");
  }

  public static void unownedCartKeepsVanillaMessage(GameTestHelper test) {
    test.setBlock(SITE.below(), Blocks.STONE);
    test.setBlock(SITE, Blocks.ACTIVATOR_RAIL);
    BlockPos pos = test.absolutePos(SITE);
    MinecartTNT cart = TestSupport.create(test, EntityType.TNT_MINECART);
    cart.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    activate(cart, test);
    cart.setDeltaMovement(0, 0, 0);
    test.assertTrue(cart.isPrimed(), "The activator rail lit the cart");
    checkBlastMessage(
        test,
        () -> {
          for (int i = 0; i < 82 && !cart.isRemoved(); i++) cart.tick();
        },
        "Cow blew up");
  }

  public static void burningArrowOnCart(GameTestHelper test) {
    test.setBlock(SITE.below(), Blocks.STONE);
    test.setBlock(SITE, Blocks.RAIL);
    useItem(test, "RailBuilder", Items.TNT_MINECART, SITE);
    MinecartTNT cart = TestSupport.findClosest(test, EntityType.TNT_MINECART, SITE, 1);
    var shooter = player(test, "Archer");
    var arrow = TestSupport.create(test, EntityType.ARROW);
    arrow.setOwner(shooter);
    //? if <1.21 {
    /*arrow.setSecondsOnFire(5);
    *///?} else {
    arrow.igniteForSeconds(5);
    //?}
    checkBlast(
        test,
        () -> {
          //? if <1.21.11 {
          cart.hurt(test.getLevel().damageSources().arrow(arrow, shooter), 2);
          //?} else {
          /*cart.hurtServer(test.getLevel(), test.getLevel().damageSources().arrow(arrow, shooter), 2);
          *///?}
        },
        "Archer");
  }

  public static void replacedBlockIsUnowned(GameTestHelper test) {
    placeTnt(test);
    test.setBlock(SITE, Blocks.AIR);
    test.setBlock(SITE, Blocks.TNT);
    test.setBlock(SITE.west(), Blocks.REDSTONE_BLOCK);
    Entity tnt = TestSupport.findClosest(test, EntityType.TNT, SITE, 1);
    LivingEntity victim = test.spawn(EntityType.COW, SITE.east());
    String message =
        test.getLevel()
            .damageSources()
            .explosion(tnt, null)
            .getLocalizedDeathMessage(victim)
            .getString();
    TestSupport.assertEqual(test, message, "Cow blew up", "Unowned TNT should keep the vanilla message");
    test.succeed();
  }

  public static void chainRetainsPlacer(GameTestHelper test) {
    placeTnt(test);
    BlockPos pos = test.absolutePos(SITE);
    test.getLevel()
        .explode(
            null,
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            3,
            Level.ExplosionInteraction.TNT);
    PrimedTnt tnt = TestSupport.findClosest(test, EntityType.TNT, SITE, 1);
    checkBlast(
        test,
        () -> {
          tnt.setFuse(1);
          tnt.tick();
        },
        "Builder");
  }

  public static void spreadingFireKeepsPlacer(GameTestHelper test) {
    placeTnt(test);
    BlockPos fire = SITE.west();
    test.setBlock(fire.below(), Blocks.NETHERRACK);
    test.setBlock(fire, Blocks.FIRE);
    var random = net.minecraft.util.RandomSource.create(24);
    var pos = test.absolutePos(fire);
    //? if <1.21.11 {
    var fireTick = test.getLevel().getGameRules().getRule(GameRules.RULE_DOFIRETICK);
    boolean wasEnabled = fireTick.get();
    fireTick.set(true, test.getLevel().getServer());
    try {
      for (int i = 0; i < 100 && test.getBlockState(SITE).getBlock() == Blocks.TNT; i++) {
        test.getBlockState(fire).tick(test.getLevel(), pos, random);
      }
    } finally {
      fireTick.set(wasEnabled, test.getLevel().getServer());
    }
    //?} else {
    /*var rules = test.getLevel().getGameRules();
    int oldRadius = rules.get(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER);
    rules.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, -1, test.getLevel().getServer());
    try {
      for (int i = 0; i < 100 && test.getBlockState(SITE).getBlock() == Blocks.TNT; i++) {
        test.getBlockState(fire).tick(test.getLevel(), pos, random);
      }
    } finally {
      rules.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, oldRadius, test.getLevel().getServer());
    }
    *///?}
    test.assertTrue(
        test.getBlockState(SITE).getBlock() != Blocks.TNT, "Fire did not ignite the TNT block");
    PrimedTnt tnt = TestSupport.findClosest(test, EntityType.TNT, SITE, 1);
    checkBlast(
        test,
        () -> {
          tnt.setFuse(1);
          tnt.tick();
        },
        "Builder");
  }

  public static void pistonMovesPlacer(GameTestHelper test) {
    placeTnt(test);
    test.setBlock(
        SITE.west(),
        Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
    test.setBlock(SITE.west(2), Blocks.REDSTONE_BLOCK);
    test.runAfterDelay(
        8,
        () -> {
          test.assertBlockPresent(Blocks.TNT, SITE.east());
          test.setBlock(SITE.east(2), Blocks.REDSTONE_BLOCK);
          PrimedTnt tnt = TestSupport.findClosest(test, EntityType.TNT, SITE.east(), 1);
          checkBlast(
              test,
              () -> {
                tnt.setFuse(1);
                tnt.tick();
              },
              "Builder");
        });
  }
}
