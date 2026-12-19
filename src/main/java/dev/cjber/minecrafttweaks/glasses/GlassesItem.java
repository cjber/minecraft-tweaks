package dev.cjber.minecrafttweaks.glasses;

import java.util.List;
//? if >=1.21.11 {
/*import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
*///?}
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if <1.21 {
/*import net.minecraft.world.level.Level;
*///?}

/** A pair of glasses that goes in the accessory face slot. */
@SuppressWarnings("deprecation")
public class GlassesItem extends Item {
  public GlassesItem(Item.Properties properties) {
    super(properties);
  }

  //? if <1.21 {
  /*@Override
  public void appendHoverText(
      ItemStack stack, Level level, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(
        Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
    super.appendHoverText(stack, level, tooltip, type);
  }
  *///?} elif <1.21.11 {
  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(
        Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
    super.appendHoverText(stack, context, tooltip, type);
  }
  //?} else {
  /*@Override
  public void appendHoverText(
      ItemStack stack,
      Item.TooltipContext context,
      TooltipDisplay display,
      Consumer<Component> tooltip,
      TooltipFlag type) {
    tooltip.accept(
        Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
    super.appendHoverText(stack, context, display, tooltip, type);
  }
  *///?}
}
