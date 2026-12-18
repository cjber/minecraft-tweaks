package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MinecartItem.class)
abstract class MinecartItemMixin {
   @ModifyArg(
      method = "useOn",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
   )
   private Entity rememberPlacer(Entity entity, @Local(argsOnly = true) UseOnContext context) {
      if (entity instanceof MinecartTNT && context.getPlayer() != null) {
         Witness.setOwner(entity, context.getPlayer().getGameProfile().getName());
      }

      return entity;
   }
}
