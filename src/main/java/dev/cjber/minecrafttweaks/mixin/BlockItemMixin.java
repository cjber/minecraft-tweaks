package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
  @WrapMethod(
      method = "place(Lnet/minecraft/item/ItemPlacementContext;Lnet/minecraft/block/BlockState;)Z")
  private boolean withPlacer(
      ItemPlacementContext context, BlockState state, Operation<Boolean> place) {
    if (state.isOf(Blocks.TNT) && !context.getWorld().isClient && context.getPlayer() != null) {
      return Witness.duringPlacement(
          context.getWorld(),
          context.getBlockPos(),
          context.getPlayer().getGameProfile().getName(),
          () -> place.call(context, state));
    }
    return place.call(context, state);
  }
}
