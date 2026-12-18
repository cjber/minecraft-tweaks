package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerSightMixin {
   @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
   private static void addSight(CallbackInfoReturnable<Builder> result) {
      result.setReturnValue(UnaidedSight.addAttribute((Builder)result.getReturnValue()));
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void updateSight(CallbackInfo callback) {
      Player player = (Player)(Object)this;
      if (!player.level().isClientSide()) {
         Glasses.updateSight(player);
      }
   }
}
