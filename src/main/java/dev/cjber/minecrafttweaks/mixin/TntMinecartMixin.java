package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
//? if <1.21.11 {
import net.minecraft.world.entity.vehicle.MinecartTNT;
//?} else {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Names the player who lit a TNT minecart. Loader damage events fire for every hit, not only the
// one that lights the fuse, so the two ignition calls are hooked directly.
@Mixin(MinecartTNT.class)
abstract class TntMinecartMixin {
  //? if <1.21.11 {
  @Inject(
      method = "hurt",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/entity/vehicle/MinecartTNT;explode(Lnet/minecraft/world/damagesource/DamageSource;D)V"))
  private void flamingProjectile(
      DamageSource hit, float amount, CallbackInfoReturnable<Boolean> result) {
    minecrafttweaks$rememberIgniter(hit);
  }

  @Inject(
      method = "destroy",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/world/entity/vehicle/MinecartTNT;primeFuse()V"))
  private void primedByDamage(DamageSource hit, CallbackInfo callback) {
    minecrafttweaks$rememberIgniter(hit);
  }
  //?} else {
  /*@Inject(
      method = "hurtServer",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/entity/vehicle/minecart/MinecartTNT;explode(Lnet/minecraft/world/damagesource/DamageSource;D)V"))
  private void flamingProjectile(
      ServerLevel level, DamageSource hit, float amount, CallbackInfoReturnable<Boolean> result) {
    minecrafttweaks$rememberIgniter(hit);
  }

  @Inject(
      method = "destroy",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/entity/vehicle/minecart/MinecartTNT;primeFuse(Lnet/minecraft/world/damagesource/DamageSource;)V"))
  private void primedByDamage(ServerLevel level, DamageSource hit, CallbackInfo callback) {
    minecrafttweaks$rememberIgniter(hit);
  }
  *///?}

  @Unique
  private void minecrafttweaks$rememberIgniter(DamageSource hit) {
    if (hit.getEntity() instanceof Player player) {
      Witness.setOwner((MinecartTNT) (Object) this, Witness.playerName(player));
    }
  }
}
