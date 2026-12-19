package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric has no hook for adding an attribute to the player type, so one mixin serves every loader:
 * Glasses need the unaided sight attribute on every player so operators can set it with /attribute.
 * The tick hook keeps the unaided effect in step with the face slot, as Fabric has no player tick
 * event.
 */
@Mixin(Player.class)
abstract class PlayerSightMixin {
  @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
  private static void addSight(CallbackInfoReturnable<AttributeSupplier.Builder> result) {
    result.setReturnValue(UnaidedSight.addAttribute(result.getReturnValue()));
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void updateSight(CallbackInfo callback) {
    Player player = (Player) (Object) this;
    if (!player.level().isClientSide()) Glasses.updateSight(player);
  }
}
