package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.homestead.Homestead;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmBlock.class)
abstract class FarmlandWaterMixin {
   @Inject(method = "isNearWater", at = @At("HEAD"), cancellable = true)
   private static void sprinklerWaters(LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      if (Homestead.waters(world, pos)) {
         cir.setReturnValue(true);
      }
   }
}
