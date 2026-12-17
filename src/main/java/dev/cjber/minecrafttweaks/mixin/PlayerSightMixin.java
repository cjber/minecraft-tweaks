package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric API has no hook for adding an attribute to the player type, and Glasses need the unaided
 * sight attribute on every player so operators can set it with /attribute. The tick hook keeps the
 * unaided effect in step with the face slot; no Fabric event fires each player tick.
 */
@Mixin(PlayerEntity.class)
abstract class PlayerSightMixin {
  @Inject(method = "createPlayerAttributes", at = @At("RETURN"))
  private static void addSight(CallbackInfoReturnable<DefaultAttributeContainer.Builder> result) {
    result.getReturnValue().add(UnaidedSight.ATTRIBUTE);
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void updateSight(CallbackInfo callback) {
    PlayerEntity player = (PlayerEntity) (Object) this;
    if (!player.getWorld().isClient()) {
      Glasses.updateSight(player);
    }
  }
}
