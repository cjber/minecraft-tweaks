package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.world.entity.Entity;
//? if <1.21.11 {
import net.minecraft.world.entity.vehicle.MinecartTNT;
//?} else {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
*///?}
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Names the player who set down a TNT minecart. Loader entity-join events do not say which player
// or item spawned the entity, so the spawn inside the item use is wrapped.
@Mixin(MinecartItem.class)
abstract class MinecartItemMixin {
  @ModifyArg(
      method = "useOn",
      at =
          @At(
              value = "INVOKE",
              //? if <1.21 {
              /*target =
                  "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
              *///?} else {
              target =
                  "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
              //?}
  private Entity rememberPlacer(Entity entity, @Local(argsOnly = true) UseOnContext context) {
    if (entity instanceof MinecartTNT && context.getPlayer() != null) {
      Witness.setOwner(entity, Witness.playerName(context.getPlayer()));
    }
    return entity;
  }
}
