package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PistonBlockEntity.class)
abstract class PistonBlockEntityMixin {
  @WrapMethod(method = "tick")
  private static void moveOwner(
      World world, BlockPos pos, BlockState state, PistonBlockEntity piston, Operation<Void> tick) {
    String owner = piston.getAttached(Witness.OWNER);
    if (owner == null) tick.call(world, pos, state, piston);
    else Witness.duringPlacement(world, pos, owner, () -> tick.call(world, pos, state, piston));
  }

  @WrapMethod(method = "finish")
  private void finishOwner(Operation<Void> finish) {
    PistonBlockEntity piston = (PistonBlockEntity) (Object) this;
    String owner = piston.getAttached(Witness.OWNER);
    if (owner == null) finish.call();
    else Witness.duringPlacement(piston.getWorld(), piston.getPos(), owner, () -> finish.call());
  }
}
