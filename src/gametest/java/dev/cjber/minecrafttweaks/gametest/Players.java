package dev.cjber.minecrafttweaks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class Players {
  private Players() {}

  static ServerPlayer named(GameTestHelper test, String name) {
    return TestHooks.get().createPlayer(test.getLevel(), name);
  }

  static ServerPlayer advancement(GameTestHelper test) {
    return TestHooks.get().createAdvancementPlayer(test);
  }

  /** A right click on a block through the server's own interaction path, as a real player sends. */
  static InteractionResult rightClick(GameTestHelper test, ServerPlayer player, BlockPos relative) {
    BlockPos pos = test.absolutePos(relative);
    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    ItemStack held = player.getMainHandItem();
    return player.gameMode.useItemOn(
        player, test.getLevel(), held, InteractionHand.MAIN_HAND, hit);
  }
}
