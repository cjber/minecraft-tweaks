package dev.cjber.minecrafttweaks.gametest;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//? if >=1.21.11 {
/*import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
*///?}
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class TestSupport {
  private TestSupport() {}

  static <T> void assertEqual(GameTestHelper test, T actual, T expected, String message) {
    test.assertTrue(
        java.util.Objects.equals(actual, expected),
        message + ": expected " + expected + " but was " + actual);
  }

  static <T extends Entity> T findClosest(
      GameTestHelper test, EntityType<T> type, BlockPos relative, double radius) {
    BlockPos pos = test.absolutePos(relative);
    Vec3 center = Vec3.atCenterOf(pos);
    T found = null;
    double best = Double.MAX_VALUE;
    for (T entity : test.getEntities(type, relative, radius)) {
      double distance = entity.position().distanceToSqr(center);
      if (distance <= radius * radius && distance < best) {
        best = distance;
        found = entity;
      }
    }
    if (found == null) {
      throw new AssertionError("No " + type + " near " + relative);
    }
    return found;
  }

  static <T extends Entity> T create(GameTestHelper test, EntityType<T> type) {
    //? if >=1.21.11 {
    /*return type.create(test.getLevel(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
    *///?} else {
    return type.create(test.getLevel());
    //?}
  }

  static CompoundTag save(GameTestHelper test, Entity entity) {
    //? if <1.21.11 {
    return entity.saveWithoutId(new CompoundTag());
    //?} else {
    /*TagValueOutput output =
        TagValueOutput.createWithContext(ProblemReporter.DISCARDING, test.getLevel().registryAccess());
    entity.saveWithoutId(output);
    return output.buildResult();
    *///?}
  }

  static void load(GameTestHelper test, Entity entity, CompoundTag tag) {
    //? if <1.21.11 {
    entity.load(tag);
    //?} else {
    /*entity.load(
        TagValueInput.create(ProblemReporter.DISCARDING, test.getLevel().registryAccess(), tag));
    *///?}
  }

  static int maxBuildHeight(ServerLevel world) {
    //? if >=1.21.11 {
    /*return world.getMaxY();
    *///?} else {
    return world.getMaxBuildHeight();
    //?}
  }

  static void openSky(GameTestHelper test, BlockPos relative) {
    ServerLevel level = test.getLevel();
    BlockPos top = test.absolutePos(relative);
    int max = maxBuildHeight(level);
    for (int y = top.getY() + 1; y < max; y++) {
      BlockPos pos = new BlockPos(top.getX(), y, top.getZ());
      if (!level.getBlockState(pos).isAir()) {
        level.removeBlock(pos, false);
      }
    }
  }

  static void setDayTime(GameTestHelper test, long time) {
    //? if >=26.4 {
    /*test.setTime(time);
    *///?} else {
    test.getLevel().setDayTime(time);
    //?}
  }

  static void addBlindness(Player player, int ticks) {
    player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks));
  }

  static void addSpeed(Player player, int ticks) {
    //? if >=1.21.11 {
    /*player.addEffect(new MobEffectInstance(MobEffects.SPEED, ticks));
    *///?} else {
    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks));
    //?}
  }

  static boolean hasSpeed(Player player) {
    //? if >=1.21.11 {
    /*return player.hasEffect(MobEffects.SPEED);
    *///?} else {
    return player.hasEffect(MobEffects.MOVEMENT_SPEED);
    //?}
  }

  static boolean inTag(ItemStack stack, TagKey<Item> tag) {
    //? if <26.4 {
    return stack.is(tag);
    //?} else {
    /*return stack.is(holder -> holder.is(tag));
    *///?}
  }

}
