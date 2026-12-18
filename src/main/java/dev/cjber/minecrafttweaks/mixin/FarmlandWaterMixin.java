package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.homestead.Homestead;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Fabric API has no hook for what counts as water near farmland; the check is a private static.
@Mixin(FarmlandBlock.class)
abstract class FarmlandWaterMixin {
  @Inject(method = "isWaterNearby", at = @At("HEAD"), cancellable = true)
  private static void sprinklerWaters(
      WorldView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    if (Homestead.waters(world, pos)) cir.setReturnValue(true);
  }
}
