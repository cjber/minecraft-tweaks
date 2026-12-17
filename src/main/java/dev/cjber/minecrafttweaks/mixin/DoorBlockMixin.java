package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.doors.DoubleDoors;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Fabric's UseBlockCallback runs before the door toggles and would have to reimplement the
// toggle; following vanilla's own result keeps door sounds, game events and redstone rules intact.
@Mixin(DoorBlock.class)
abstract class DoorBlockMixin {
  @Inject(method = "onUse", at = @At("RETURN"))
  private void openPartner(
      BlockState state,
      World world,
      BlockPos pos,
      PlayerEntity player,
      BlockHitResult hit,
      CallbackInfoReturnable<ActionResult> result) {
    if (result.getReturnValue().isAccepted()) DoubleDoors.afterUse(player, world, pos);
  }
}
