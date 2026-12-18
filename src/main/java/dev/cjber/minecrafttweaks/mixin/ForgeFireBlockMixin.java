package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;

/** FireBlockMixin for Forge, which replaces checkBurnOut with tryCatchFire taking the face. */
@Mixin(FireBlock.class)
abstract class ForgeFireBlockMixin {
  @WrapMethod(
      method =
          "tryCatchFire(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/util/RandomSource;ILnet/minecraft/core/Direction;)V")
  private void retainPlacer(
      Level world,
      BlockPos pos,
      int spreadFactor,
      RandomSource random,
      int age,
      Direction face,
      Operation<Void> burn) {
    Witness.asPlacer(world, pos, () -> burn.call(world, pos, spreadFactor, random, age, face));
  }
}
