package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.homestead.Homestead;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
//? if <26.4 {
import net.minecraft.world.level.block.FarmBlock;
//?} else {
/*import net.minecraft.world.level.block.FarmlandBlock;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// No loader has a hook for what counts as water near farmland; the check is a private static.
//? if <26.4 {
@Mixin(FarmBlock.class)
//?} else {
/*@Mixin(FarmlandBlock.class)
*///?}
abstract class FarmlandWaterMixin {
  @Inject(method = "isNearWater", at = @At("HEAD"), cancellable = true)
  private static void sprinklerWaters(
      LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> result) {
    if (Homestead.waters(world, pos)) result.setReturnValue(true);
  }
}
