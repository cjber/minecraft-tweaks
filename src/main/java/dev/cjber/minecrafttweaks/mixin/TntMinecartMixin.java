package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TntMinecartEntity.class)
abstract class TntMinecartMixin {
  @Inject(
      method = "damage",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/vehicle/TntMinecartEntity;explode(Lnet/minecraft/entity/damage/DamageSource;D)V"))
  private void flamingProjectile(
      DamageSource hit, float amount, CallbackInfoReturnable<Boolean> ci) {
    tntWitness$rememberIgniter(hit);
  }

  @Inject(
      method = "killAndDropSelf",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/entity/vehicle/TntMinecartEntity;prime()V"))
  private void primedByDamage(DamageSource hit, CallbackInfo ci) {
    tntWitness$rememberIgniter(hit);
  }

  @Unique
  private void tntWitness$rememberIgniter(DamageSource hit) {
    if (hit.getAttacker() instanceof PlayerEntity player) {
      ((TntMinecartEntity) (Object) this)
          .setAttached(Witness.OWNER, player.getGameProfile().getName());
    }
  }
}
