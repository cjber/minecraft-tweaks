package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import dev.cjber.minecrafttweaks.farmland.FarmlandRule;
import net.minecraft.block.BlockState;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Fabric API has no trampling event. Wrapping only the setToDirt call keeps vanilla fall damage.
@Mixin(FarmlandBlock.class)
abstract class FarmlandBlockMixin {
  @WrapOperation(
      method = "onLandedUpon",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/FarmlandBlock;setToDirt(Lnet/minecraft/entity/Entity;Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V"))
  private void keepFarmland(
      Entity entity, BlockState state, World world, BlockPos pos, Operation<Void> setToDirt) {
    TweaksConfig config = ConfigFile.get();
    boolean featherFalling =
        entity instanceof LivingEntity living
            && world
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.FEATHER_FALLING)
                .map(entry -> EnchantmentHelper.getEquipmentLevel(entry, living) > 0)
                .orElse(false);
    if (FarmlandRule.protects(
        config.farmland,
        config.farmlandProtectsFromMobs,
        config.farmlandFeatherFallingOnly,
        entity instanceof PlayerEntity,
        featherFalling)) {
      return;
    }
    setToDirt.call(entity, state, world, pos);
  }
}
