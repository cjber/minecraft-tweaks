package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
//? if <1.21.11 {
import net.minecraft.world.entity.vehicle.MinecartTNT;
//?} else {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Names the player behind a TNT death. No loader has a hook for the death message text, and
 * vanilla's own "blown up by" key keeps the message translated on every client.
 */
@Mixin(DamageSource.class)
abstract class DamageSourceMixin {
  @Inject(method = "getLocalizedDeathMessage", at = @At("HEAD"), cancellable = true)
  private void nameResponsiblePlayer(
      LivingEntity victim, CallbackInfoReturnable<Component> result) {
    if (!ConfigFile.get().tntWitness) return;
    DamageSource damage = (DamageSource) (Object) this;
    Entity entity = damage.getDirectEntity();
    if (!(entity instanceof PrimedTnt || entity instanceof MinecartTNT)
        || !damage.is(DamageTypeTags.IS_EXPLOSION)) {
      return;
    }
    String owner = Witness.owner(entity);
    if (owner != null) {
      result.setReturnValue(
          Component.translatable(
              "death.attack.explosion.player", victim.getDisplayName(), Component.literal(owner)));
    }
  }
}
