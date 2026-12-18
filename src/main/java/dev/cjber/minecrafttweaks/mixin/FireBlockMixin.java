package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Fire that spreads into TNT lights it as the TNT's placer. No loader has an event for fire burning
 * a block, so the burn step is wrapped. This is vanilla's signature, which Fabric keeps; Forge and
 * NeoForge change it, so LoaderMixinPlugin applies this one on Fabric only.
 */
@Mixin(FireBlock.class)
abstract class FireBlockMixin {
  @WrapMethod(
      method =
          "checkBurnOut(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/util/RandomSource;I)V")
  private void retainPlacer(
      Level world,
      BlockPos pos,
      int spreadFactor,
      RandomSource random,
      int age,
      Operation<Void> burn) {
    Witness.asPlacer(world, pos, () -> burn.call(world, pos, spreadFactor, random, age));
  }
}
