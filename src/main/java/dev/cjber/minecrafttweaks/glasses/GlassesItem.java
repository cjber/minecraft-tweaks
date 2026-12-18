package dev.cjber.minecrafttweaks.glasses;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A pair of glasses that goes in the accessory face slot. */
public class GlassesItem extends Item {
  public GlassesItem(Item.Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(
        Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
    super.appendHoverText(stack, context, tooltip, type);
  }
}
