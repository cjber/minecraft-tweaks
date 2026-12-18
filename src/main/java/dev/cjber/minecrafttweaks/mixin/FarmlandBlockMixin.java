package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import dev.cjber.minecrafttweaks.farmland.FarmlandRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FarmBlock.class)
abstract class FarmlandBlockMixin {
   @WrapOperation(
      method = "fallOn",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"
      )
   )
   private void keepFarmland(Entity entity, BlockState state, Level world, BlockPos pos, Operation<Void> setToDirt) {
      TweaksConfig config = ConfigFile.get();
      boolean featherFalling = entity instanceof LivingEntity living
         && world.registryAccess()
            .registryOrThrow(Registries.ENCHANTMENT)
            .getHolder(Enchantments.FEATHER_FALLING)
            .map(entry -> EnchantmentHelper.getEnchantmentLevel(entry, living) > 0)
            .orElse(false);
      if (!FarmlandRule.protects(config.farmland, config.farmlandProtectsFromMobs, config.farmlandFeatherFallingOnly, entity instanceof Player, featherFalling)
         )
       {
         setToDirt.call(new Object[]{entity, state, world, pos});
      }
   }
}
