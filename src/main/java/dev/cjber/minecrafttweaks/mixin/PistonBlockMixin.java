package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonBaseBlock.class)
abstract class PistonBlockMixin {
  @ModifyExpressionValue(
      method = "moveBlocks",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/level/block/piston/MovingPistonBlock;newMovingBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;ZZ)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
  private BlockEntity rememberMovingBlock(BlockEntity entity, @Local(argsOnly = true) Level world) {
    if (!world.isClientSide()
        && entity instanceof PistonMovingBlockEntity piston
        && piston.getMovedState().is(Blocks.TNT)) {
      Direction from = piston.getMovementDirection().getOpposite();
      String owner = Witness.placer(world, piston.getBlockPos().relative(from));
      if (owner != null) {
        Witness.setBlockOwner(piston, owner);
      }
    }

    return entity;
  }
}
