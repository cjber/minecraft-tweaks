package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
abstract class DamageSourceMixin {
  @Inject(method = "getDeathMessage", at = @At("HEAD"), cancellable = true)
  private void nameResponsiblePlayer(LivingEntity victim, CallbackInfoReturnable<Text> result) {
    if (!ConfigFile.get().tntWitness) return;
    DamageSource damage = (DamageSource) (Object) this;
    Entity entity = damage.getSource();
    if (!(entity instanceof TntEntity || entity instanceof TntMinecartEntity)
        || !damage.isIn(DamageTypeTags.IS_EXPLOSION)) return;

    String owner = entity.getAttached(Witness.OWNER);
    if (owner != null) {
      result.setReturnValue(
          Text.translatable(
              "death.attack.explosion.player", victim.getDisplayName(), Text.literal(owner)));
    }
  }
}
