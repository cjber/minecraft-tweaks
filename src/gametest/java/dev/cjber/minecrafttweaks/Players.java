package dev.cjber.minecrafttweaks;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

final class Players {
  private Players() {}

  static FakePlayer named(TestContext test, String name) {
    return FakePlayer.get(test.getWorld(), new GameProfile(UUID.randomUUID(), name));
  }

  /** A right click on a block through the server's own interaction path, as a real player sends. */
  static ActionResult rightClick(TestContext test, FakePlayer player, BlockPos relative) {
    BlockPos pos = test.getAbsolutePos(relative);
    BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
    ItemStack held = player.getMainHandStack();
    return player.interactionManager.interactBlock(
        player, test.getWorld(), held, Hand.MAIN_HAND, hit);
  }
}
