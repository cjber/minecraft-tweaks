package dev.cjber.minecrafttweaks.neoforge;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * The Curios head slot. Curios is optional, so only code that has checked it is loaded calls this
 * class, which keeps its types out of NeoForgePlatformHooks.
 */
final class CuriosSlot {
  private CuriosSlot() {}

  static boolean isWearingGlasses(Player player) {
    return CuriosApi.getCuriosInventory(player)
        .map(inventory ->
            inventory.findCurios("head").stream().anyMatch(found -> found.stack().is(Glasses.TAG)))
        .orElse(false);
  }
}
