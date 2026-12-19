package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.config.TweaksConfig;
import dev.cjber.minecrafttweaks.farmland.FarmlandRule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21 {
import net.minecraft.core.registries.Registries;
//?}
//? if <26.4 {
import net.minecraft.world.level.block.FarmBlock;
//?} else {
/*import net.minecraft.world.level.block.FarmlandBlock;
*///?}

// Fabric has no trampling event, so the same wrap serves every loader. Wrapping only the
// turn-to-dirt call keeps vanilla fall damage.
//? if <26.4 {
@Mixin(FarmBlock.class)
//?} else {
/*@Mixin(FarmlandBlock.class)
*///?}
abstract class FarmlandBlockMixin {
  @WrapOperation(
      method = "fallOn",
      at =
          @At(
              value = "INVOKE",
              //? if <26.4 {
              target =
                  "Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
              //?} else {
              /*target =
                  "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
              *///?}
  //? if <26.4 {
  private void keepFarmland(
      Entity entity, BlockState state, Level world, BlockPos pos, Operation<Void> turnToDirt) {
    if (!minecrafttweaks$protects(entity, world)) turnToDirt.call(entity, state, world, pos);
  }
  //?} else {
  /*private void keepFarmland(
      FarmlandBlock self,
      Entity entity,
      BlockState state,
      Level world,
      BlockPos pos,
      Operation<Void> turnToDirt) {
    if (!minecrafttweaks$protects(entity, world)) turnToDirt.call(self, entity, state, world, pos);
  }
  *///?}

  @Unique
  private static boolean minecrafttweaks$protects(Entity entity, Level world) {
    TweaksConfig config = ConfigFile.get();
    return FarmlandRule.protects(
        config.farmland,
        config.farmlandProtectsFromMobs,
        config.farmlandFeatherFallingOnly,
        entity instanceof Player,
        entity instanceof LivingEntity living && minecrafttweaks$hasFeatherFalling(living, world));
  }

  @Unique
  private static boolean minecrafttweaks$hasFeatherFalling(LivingEntity living, Level world) {
    //? if <1.21 {
    /*return EnchantmentHelper.getEnchantmentLevel(Enchantments.FALL_PROTECTION, living) > 0;
    *///?} elif <1.21.11 {
    return EnchantmentHelper.getEnchantmentLevel(
            world
                .registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.FEATHER_FALLING),
            living)
        > 0;
    //?} else {
    /*return EnchantmentHelper.getEnchantmentLevel(
            world
                .registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FEATHER_FALLING),
            living)
        > 0;
    *///?}
  }
}
