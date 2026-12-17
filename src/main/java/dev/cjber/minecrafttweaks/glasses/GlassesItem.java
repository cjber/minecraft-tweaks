package dev.cjber.minecrafttweaks.glasses;

import dev.emi.trinkets.api.TrinketItem;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** A pair of glasses that goes in the Trinkets face slot. */
final class GlassesItem extends TrinketItem {
  GlassesItem(Item.Settings settings) {
    super(settings);
  }

  @Override
  public void appendTooltip(
      ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
    tooltip.add(Text.translatable("tooltip.clearsight.glasses").formatted(Formatting.GRAY));
    super.appendTooltip(stack, context, tooltip, type);
  }
}
