package dev.cjber.minecrafttweaks.forge;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * The Curios head slot. Curios is optional, so only code that has checked it is loaded calls this
 * class, which keeps its types out of ForgePlatformHooks.
 */
final class CuriosSlot {
  private CuriosSlot() {}

  static Item createGlassesItem(Item.Properties properties) {
    return new ForgeGlassesItem(properties);
  }

  static boolean isWearingGlasses(Player player) {
    return CuriosApi.getCuriosInventory(player)
        .resolve()
        .map(inventory ->
            inventory.findCurios("head").stream().anyMatch(found -> found.stack().is(Glasses.TAG)))
        .orElse(false);
  }
}
