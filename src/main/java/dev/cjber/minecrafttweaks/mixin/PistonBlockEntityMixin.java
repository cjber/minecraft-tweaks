package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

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
      tick.call(new Object[] {world, pos, state, piston});
    } else {
      Witness.duringPlacement(
          world, pos, owner, () -> (Void) tick.call(new Object[] {world, pos, state, piston}));
    }
  }

  @WrapMethod(method = "finalTick")
  private void finishOwner(Operation<Void> finish) {
    PistonMovingBlockEntity piston = (PistonMovingBlockEntity) (Object) this;
    String owner = Witness.blockOwner(piston);
    if (owner == null) {
      finish.call(new Object[0]);
    } else {
      Witness.duringPlacement(
          piston.getLevel(), piston.getBlockPos(), owner, () -> (Void) finish.call(new Object[0]));
    }
  }
}
