package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
  @WrapMethod(
      method =
          "placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z")
  private boolean withPlacer(
      BlockPlaceContext context, BlockState state, Operation<Boolean> place) {
    if (state.is(Blocks.TNT) && !context.getLevel().isClientSide() && context.getPlayer() != null) {
      String name = Witness.playerName(context.getPlayer());
      Witness.expectPlacement(context.getLevel(), context.getClickedPos(), name);
      return Witness.duringPlacement(
          context.getLevel(),
          context.getClickedPos(),
          name,
          () -> (Boolean) place.call(new Object[] {context, state}));
    }
    return (Boolean) place.call(new Object[] {context, state});
  }
}
