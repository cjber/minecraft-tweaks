package dev.cjber.minecrafttweaks.fabric;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if <26.4 {
import dev.emi.trinkets.api.TrinketItem;
//?} else {
/*import dev.cjber.minecrafttweaks.glasses.GlassesItem;
*///?}
//? if <1.21 {
/*import net.minecraft.world.level.Level;
*///?} elif >=1.21.11 {
/*import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
*///?}

/** Fabric glasses item: Trinkets handles equipping it into the face slot. */
@SuppressWarnings("deprecation")
public final class FabricGlassesItem
    //? if <26.4 {
    extends TrinketItem
    //?} else {
    /*extends GlassesItem
    *///?}
{
  public FabricGlassesItem(Item.Properties settings) {
    super(settings);
  }

  //? if <1.21 {
  /*@Override
  public void appendHoverText(
      ItemStack stack, Level level, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
    super.appendHoverText(stack, level, tooltip, type);
  }
  *///?} elif <1.21.11 {
  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(Component.translatable("tooltip.clearsight.glasses").withStyle(ChatFormatting.GRAY));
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
