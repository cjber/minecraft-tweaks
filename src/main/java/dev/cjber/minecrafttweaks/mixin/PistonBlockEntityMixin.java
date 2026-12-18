package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

// Carries a pushed TNT block's placer to where it lands. No loader has an event for a piston
// setting its moved block down, so the moving block entity's tick is wrapped.
@Mixin(PistonMovingBlockEntity.class)
abstract class PistonBlockEntityMixin {
  @WrapMethod(method = "tick")
  private static void moveOwner(
      Level world,
      BlockPos pos,
      BlockState state,
      PistonMovingBlockEntity piston,
      Operation<Void> tick) {
    String owner = Witness.blockOwner(piston);
    if (owner == null) {
      tick.call(world, pos, state, piston);
    } else {
      Witness.duringPlacement(world, pos, owner, () -> tick.call(world, pos, state, piston));
    }
  }

  @WrapMethod(method = "finalTick")
  private void finishOwner(Operation<Void> finish) {
    PistonMovingBlockEntity piston = (PistonMovingBlockEntity) (Object) this;
    String owner = Witness.blockOwner(piston);
    if (owner == null) {
      finish.call();
    } else {
      Witness.duringPlacement(piston.getLevel(), piston.getBlockPos(), owner, () -> finish.call());
    }
  }
}
