package dev.cjber.minecrafttweaks.client;

import java.util.List;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Fabric glasses item: Trinkets handles equipping it into the face slot. */
public final class FabricGlassesItem extends TrinketItem {
  public FabricGlassesItem(Item.Properties settings) {
    super(settings);
  }

  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
    super.appendHoverText(stack, context, tooltip, type);
  }
}
