package dev.cjber.minecrafttweaks;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.explosion.Explosion;

public class TntWitnessTests implements FabricGameTest {
  private static final BlockPos SITE = new BlockPos(3, 2, 3);

  private static PlayerEntity player(TestContext test, String name) {
    return FakePlayer.get(test.getWorld(), new GameProfile(UUID.randomUUID(), name));
  }

  private static void useItem(TestContext test, String name, Item item, BlockPos surface) {
    PlayerEntity player = player(test, name);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(item));
    BlockPos pos = test.getAbsolutePos(surface);
    var hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
    var result =
        player.getMainHandStack().useOnBlock(new ItemUsageContext(player, Hand.MAIN_HAND, hit));
    test.assertTrue(result.isAccepted(), "Item use failed: " + item);
  }

  private static void placeTnt(TestContext test) {
    test.setBlockState(SITE.down(), Blocks.STONE);
    useItem(test, "Builder", Items.TNT, SITE.down());
  }

  private static void checkBlast(TestContext test, Runnable explode, String owner) {
    checkBlastMessage(test, explode, "Cow was blown up by " + owner);
  }

  private static void checkBlastMessage(TestContext test, Runnable explode, String expected) {
    LivingEntity victim = test.spawnMob(EntityType.COW, SITE.east());
    victim.setHealth(1);
    explode.run();
    test.assertTrue(victim.isDead(), "The blast should kill the nearby victim");
    // LivingEntity clears its damage tracker on death but retains the fatal damage source.
    var damage = victim.getRecentDamageSource();
    test.assertTrue(damage != null, "Expected the fatal explosion damage source");
    String message = damage.getDeathMessage(victim).getString();
    test.assertEquals(message, expected, "Death message");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void switchedOffKeepsVanillaMessage(TestContext test) {
    test.setBlockState(SITE.west(), Blocks.REDSTONE_BLOCK);
    placeTnt(test);
    TntEntity tnt = test.expectEntity(EntityType.TNT, 3, 2, 3, 1);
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

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void alreadyPoweredPlacement(TestContext test) {
    test.setBlockState(SITE.west(), Blocks.REDSTONE_BLOCK);
    placeTnt(test);
    TntEntity tnt = test.expectEntity(EntityType.TNT, 3, 2, 3, 1);
    checkBlast(
        test,
        () -> {
          tnt.setFuse(1);
          tnt.tick();
        },
        "Builder");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void separateIgniter(TestContext test) {
    placeTnt(test);
    PlayerEntity lighter = player(test, "Lighter");
    lighter.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
    test.useBlock(SITE, lighter);
    TntEntity original = test.expectEntity(EntityType.TNT, 3, 2, 3, 1);
    TntEntity loaded = EntityType.TNT.create(test.getWorld());
    loaded.readNbt(original.writeNbt(new NbtCompound()));
    original.discard();
    checkBlast(
        test,
        () -> {
          loaded.setFuse(1);
          loaded.tick();
        },
        "Lighter");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void cartOnActivatorRail(TestContext test) {
    test.setBlockState(SITE.down(), Blocks.STONE);
    test.setBlockState(SITE, Blocks.ACTIVATOR_RAIL);
    useItem(test, "RailBuilder", Items.TNT_MINECART, SITE);
    TntMinecartEntity cart = test.expectEntity(EntityType.TNT_MINECART, 3, 2, 3, 1);
    cart.onActivatorRail(0, 0, 0, true);
    cart.setVelocity(0, 0, 0);
    // The fuse and owner must both survive the cart's save boundary.
    NbtCompound saved = cart.writeNbt(new NbtCompound());
    cart.discard();
    TntMinecartEntity restored = EntityType.TNT_MINECART.create(test.getWorld());
    restored.readNbt(saved);
    test.assertTrue(restored.isPrimed(), "The activator rail lit the cart");
    checkBlast(
        test,
        () -> {
          for (int i = 0; i < 82 && !restored.isRemoved(); i++) restored.tick();
        },
        "RailBuilder");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void unownedCartKeepsVanillaMessage(TestContext test) {
    test.setBlockState(SITE.down(), Blocks.STONE);
    test.setBlockState(SITE, Blocks.ACTIVATOR_RAIL);
    BlockPos pos = test.getAbsolutePos(SITE);
    TntMinecartEntity cart = EntityType.TNT_MINECART.create(test.getWorld());
    cart.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    cart.onActivatorRail(0, 0, 0, true);
    cart.setVelocity(0, 0, 0);
    test.assertTrue(cart.isPrimed(), "The activator rail lit the cart");
    checkBlastMessage(
        test,
        () -> {
          for (int i = 0; i < 82 && !cart.isRemoved(); i++) cart.tick();
        },
        "Cow blew up");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void burningArrowOnCart(TestContext test) {
    test.setBlockState(SITE.down(), Blocks.STONE);
    test.setBlockState(SITE, Blocks.RAIL);
    useItem(test, "RailBuilder", Items.TNT_MINECART, SITE);
    TntMinecartEntity cart = test.expectEntity(EntityType.TNT_MINECART, 3, 2, 3, 1);
    var shooter = player(test, "Archer");
    var arrow = EntityType.ARROW.create(test.getWorld());
    arrow.setOwner(shooter);
    arrow.setOnFireFor(5);
    checkBlast(
        test,
        () -> cart.damage(test.getWorld().getDamageSources().arrow(arrow, shooter), 2),
        "Archer");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void replacedBlockIsUnowned(TestContext test) {
    placeTnt(test);
    test.removeBlock(SITE);
    test.setBlockState(SITE, Blocks.TNT);
    test.setBlockState(SITE.west(), Blocks.REDSTONE_BLOCK);
    Entity tnt = test.expectEntity(EntityType.TNT, 3, 2, 3, 1);
    LivingEntity victim = test.spawnMob(EntityType.COW, SITE.east());
    String message =
        Explosion.createDamageSource(test.getWorld(), tnt).getDeathMessage(victim).getString();
    test.assertEquals(message, "Cow blew up", "Unowned TNT should keep the vanilla message");
    test.complete();
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void chainRetainsPlacer(TestContext test) {
    placeTnt(test);
    BlockPos pos = test.getAbsolutePos(SITE);
    test.getWorld()
        .createExplosion(
            null,
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            3,
            net.minecraft.world.World.ExplosionSourceType.TNT);
    TntEntity tnt = test.expectEntity(EntityType.TNT, 3, 2, 3, 1);
    checkBlast(
        test,
        () -> {
          tnt.setFuse(1);
          tnt.tick();
        },
        "Builder");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void spreadingFireKeepsPlacer(TestContext test) {
    placeTnt(test);
    BlockPos fire = SITE.west();
    test.setBlockState(fire.down(), Blocks.NETHERRACK);
    test.setBlockState(fire, Blocks.FIRE);
    var random = net.minecraft.util.math.random.Random.create(24);
    var pos = test.getAbsolutePos(fire);
    var fireTick = test.getWorld().getGameRules().get(GameRules.DO_FIRE_TICK);
    boolean wasEnabled = fireTick.get();
    fireTick.set(true, test.getWorld().getServer());
    try {
      for (int i = 0; i < 100 && test.getBlockState(SITE).isOf(Blocks.TNT); i++) {
        test.getBlockState(fire).scheduledTick(test.getWorld(), pos, random);
      }
    } finally {
      fireTick.set(wasEnabled, test.getWorld().getServer());
    }
    TntEntity tnt = test.expectEntity(EntityType.TNT, 3, 2, 3, 1);
    checkBlast(
        test,
        () -> {
          tnt.setFuse(1);
          tnt.tick();
        },
        "Builder");
  }

  @GameTest(templateName = EMPTY_STRUCTURE)
  public void pistonMovesPlacer(TestContext test) {
    placeTnt(test);
    test.setBlockState(
        SITE.west(), Blocks.PISTON.getDefaultState().with(PistonBlock.FACING, Direction.EAST));
    test.setBlockState(SITE.west(2), Blocks.REDSTONE_BLOCK);
    test.waitAndRun(
        8,
        () -> {
          test.expectBlock(Blocks.TNT, SITE.east());
          test.setBlockState(SITE.east(2), Blocks.REDSTONE_BLOCK);
          TntEntity tnt = test.expectEntity(EntityType.TNT, 4, 2, 3, 1);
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
