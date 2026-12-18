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

@Mixin(FireBlock.class)
abstract class FireBlockMixin {
   //? if <1.21 {
   @WrapMethod(method = "checkBurnOut", require = 0)
   private void retainPlacer(Level world, BlockPos pos, int spreadFactor, RandomSource random, int age, Operation<Void> spread) {
      String owner = Witness.placer(world, pos);
      if (owner == null) {
         spread.call(new Object[]{world, pos, spreadFactor, random, age});
      } else {
         Witness.duringPlacement(world, pos, owner, () -> (Void)spread.call(new Object[]{world, pos, spreadFactor, random, age}));
      }
   }

   // Forge 1.20.1 replaced checkBurnOut with tryCatchFire taking the face.
   @WrapMethod(method = "tryCatchFire", require = 0)
   private void retainPlacerForForge(Level world, BlockPos pos, int spreadFactor, RandomSource random, int age, Direction face, Operation<Void> spread) {
      String owner = Witness.placer(world, pos);
      if (owner == null) {
         spread.call(new Object[]{world, pos, spreadFactor, random, age, face});
      } else {
         Witness.duringPlacement(world, pos, owner, () -> (Void)spread.call(new Object[]{world, pos, spreadFactor, random, age, face}));
      }
   }
   //?}
}
