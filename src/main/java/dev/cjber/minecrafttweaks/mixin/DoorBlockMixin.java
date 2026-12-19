package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.doors.DoubleDoors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if <1.21 {
/*import net.minecraft.world.InteractionHand;
*///?}

// Loader use-block events run before the door toggles and would have to reimplement the toggle;
// following vanilla's own result keeps door sounds, game events and redstone rules intact.
@Mixin(DoorBlock.class)
abstract class DoorBlockMixin {
  //? if <1.21 {
  /*@Inject(method = "use", at = @At("RETURN"))
  private void openPartner(
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit,
      CallbackInfoReturnable<InteractionResult> result) {
    if (result.getReturnValue().consumesAction()) DoubleDoors.afterUse(player, world, pos);
  }
  *///?} else {
  @Inject(method = "useWithoutItem", at = @At("RETURN"))
  private void openPartner(
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      BlockHitResult hit,
      CallbackInfoReturnable<InteractionResult> result) {
    if (result.getReturnValue().consumesAction()) DoubleDoors.afterUse(player, world, pos);
  }
  //?}
}
