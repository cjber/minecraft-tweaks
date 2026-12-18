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

@Mixin(DoorBlock.class)
abstract class DoorBlockMixin {
   @Inject(method = "useWithoutItem", at = @At("RETURN"))
   private void openPartner(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result) {
      if (((InteractionResult)result.getReturnValue()).consumesAction()) {
         DoubleDoors.afterUse(player, world, pos);
      }
   }
}
