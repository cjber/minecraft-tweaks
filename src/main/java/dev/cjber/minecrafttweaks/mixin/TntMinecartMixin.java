package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecartTNT.class)
abstract class TntMinecartMixin {
   @Inject(
      method = "hurt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/MinecartTNT;explode(Lnet/minecraft/world/damagesource/DamageSource;D)V")
   )
   private void flamingProjectile(DamageSource hit, float amount, CallbackInfoReturnable<Boolean> ci) {
      this.tntWitness$rememberIgniter(hit);
   }

   @Inject(method = "destroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/MinecartTNT;primeFuse()V"))
   private void primedByDamage(DamageSource hit, CallbackInfo ci) {
      this.tntWitness$rememberIgniter(hit);
   }

   @Unique
   private void tntWitness$rememberIgniter(DamageSource hit) {
      if (hit.getEntity() instanceof Player player) {
         Witness.setOwner((MinecartTNT)(Object)this, player.getGameProfile().getName());
      }
   }
}
