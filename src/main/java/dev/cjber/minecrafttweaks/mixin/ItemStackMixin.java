package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Drops the TNT placer BlockItemMixin set once the item use is over, so a placement that never
 * reached onPlace (a failed or cancelled one) leaves nothing behind. Forge and NeoForge run the
 * deferred onPlace inside this call, and no loader has an event after it that always fires.
 */
@Mixin(ItemStack.class)
abstract class ItemStackMixin {
  @WrapMethod(method = "useOn")
  private InteractionResult clearPlacer(UseOnContext context, Operation<InteractionResult> use) {
    try {
      return use.call(context);
    } finally {
      Witness.clearExpectedPlacement();
    }
  }
}
