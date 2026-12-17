package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.block.FireBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FireBlock.class)
abstract class FireBlockMixin {
  @WrapMethod(method = "trySpreadingFire")
  private void retainPlacer(
      World world, BlockPos pos, int spreadFactor, Random random, int age, Operation<Void> spread) {
    String owner = Witness.placer(world, pos);
    if (owner == null) spread.call(world, pos, spreadFactor, random, age);
    else
      Witness.duringPlacement(
          world, pos, owner, () -> spread.call(world, pos, spreadFactor, random, age));
  }
}
