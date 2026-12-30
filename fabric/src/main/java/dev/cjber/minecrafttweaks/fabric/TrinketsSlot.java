package dev.cjber.minecrafttweaks.fabric;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
//? if <26.3 {
import dev.emi.trinkets.api.TrinketsApi;
//?} else {
/*import dev.cjber.minecrafttweaks.glasses.GlassesItem;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
*///?}

/**
 * The Trinkets face slot. Trinkets is optional, so only code that has checked it is loaded calls
 * this class, which keeps its types out of FabricPlatformHooks.
 */
final class TrinketsSlot {
  private TrinketsSlot() {}

  static Item createGlassesItem(Item.Properties properties) {
    //? if <26.3 {
    return new FabricGlassesItem(properties);
    //?} else {
    /*return new GlassesItem(properties);
    *///?}
  }

  static boolean isWearingGlasses(Player player) {
    //? if <26.3 {
    return TrinketsApi.getTrinketComponent(player)
        .map(component -> component.getInventory().get("head"))
        .map(head -> head.get("face"))
        .map(face -> face.hasAnyMatching(stack -> stack.is(Glasses.TAG)))
        .orElse(false);
    //?} else {
    /*TrinketInventory face = TrinketsApi.getAttachment(player).getInventory("head/face");
    return face != null && face.hasAnyMatching(stack -> stack.is(Glasses.TAG));
    *///?}
  }
}
