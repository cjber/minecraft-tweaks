package dev.cjber.minecrafttweaks.client;

import dev.cjber.minecrafttweaks.glasses.GlassesItem;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Forge glasses item: Curios automatically attaches its capability to ICurioItem items. */
public final class ForgeGlassesItem extends GlassesItem implements ICurioItem {
  public ForgeGlassesItem(Item.Properties properties) {
    super(properties);
  }
}
