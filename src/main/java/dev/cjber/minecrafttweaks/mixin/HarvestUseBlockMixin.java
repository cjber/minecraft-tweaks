package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.harvest.Harvest;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Right-click harvest runs before vanilla block use. Each loader's use-block event has its own
 * shape, so one hook at the start of the server's item use serves them all.
 */
@Mixin(ServerPlayerGameMode.class)
abstract class HarvestUseBlockMixin {
  @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
  private void harvest(
      ServerPlayer player,
      Level level,
      ItemStack stack,
      InteractionHand hand,
      BlockHitResult hit,
      CallbackInfoReturnable<InteractionResult> result) {
    InteractionResult harvested = Harvest.onUseBlock(player, level, hand, hit);
    if (harvested != InteractionResult.PASS) {
      result.setReturnValue(harvested);
    }
  }
}
