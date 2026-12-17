package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonBlock.class)
abstract class PistonBlockMixin {
  @ModifyExpressionValue(
      method = "move",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/PistonExtensionBlock;createBlockEntityPiston(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Direction;ZZ)Lnet/minecraft/block/entity/BlockEntity;"))
  private BlockEntity rememberMovingBlock(BlockEntity entity, @Local(argsOnly = true) World world) {
    if (!world.isClient
        && entity instanceof PistonBlockEntity piston
        && piston.getPushedBlock().isOf(Blocks.TNT)) {
      Direction from = piston.getMovementDirection().getOpposite();
      String owner = Witness.placer(world, piston.getPos().offset(from));
      if (owner != null) piston.setAttached(Witness.OWNER, owner);
    }
    return entity;
  }
}
