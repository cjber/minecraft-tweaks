package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.MinecartItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MinecartItem.class)
abstract class MinecartItemMixin {
  @ModifyArg(
      method = "useOnBlock",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/server/world/ServerWorld;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
  private Entity rememberPlacer(Entity entity, @Local(argsOnly = true) ItemUsageContext context) {
    if (entity instanceof TntMinecartEntity && context.getPlayer() != null) {
      entity.setAttached(Witness.OWNER, context.getPlayer().getGameProfile().getName());
    }
    return entity;
  }
}
