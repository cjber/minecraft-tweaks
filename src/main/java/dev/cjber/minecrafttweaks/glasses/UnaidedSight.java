package dev.cjber.minecrafttweaks.glasses;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;

/** The effect that applies a player's sight limit when they are not wearing glasses. */
public final class UnaidedSight extends MobEffect {
  // Vanilla builds the player attribute list while registries are still being filled, so the
  // attribute registers itself through the loader's deferred registry.
  public static final DeferredRegister<Attribute> ATTRIBUTES =
      DeferredRegister.create(Ids.NAMESPACE, Registries.ATTRIBUTE);
  public static final RegistrySupplier<Attribute> ATTRIBUTE =
      ATTRIBUTES.register(
          "unaided_sight",
          () ->
              new RangedAttribute(
                      "attribute.name.clearsight.unaided_sight", 0.0, 0.0, 128.0)
                  .setSyncable(true));

  UnaidedSight() {
    super(MobEffectCategory.HARMFUL, 0x657983);
  }

  public static void register() {
    ATTRIBUTES.register();
  }

  public static AttributeSupplier.Builder addAttribute(AttributeSupplier.Builder builder) {
    //? if <1.21 {
    /*return builder.add(ATTRIBUTE.get());
    *///?} elif <26.4 {
    return builder.add(ATTRIBUTE);
    //?} else {
    /*return builder.add(ATTRIBUTE.asHolder());
    *///?}
  }

  public static void copySight(Player oldPlayer, Player newPlayer) {
    //? if <1.21 {
    /*newPlayer.getAttribute(ATTRIBUTE.get()).setBaseValue(oldPlayer.getAttributeBaseValue(ATTRIBUTE.get()));
    *///?} elif <26.4 {
    newPlayer.getAttribute(ATTRIBUTE).setBaseValue(oldPlayer.getAttributeBaseValue(ATTRIBUTE));
    //?} else {
    /*newPlayer.getAttribute(ATTRIBUTE.asHolder()).setBaseValue(oldPlayer.getAttributeBaseValue(ATTRIBUTE.asHolder()));
    *///?}
  }

  public static double sight(Player player) {
    //? if <1.21 {
    /*return player.getAttributeValue(ATTRIBUTE.get());
    *///?} elif <26.4 {
    return player.getAttributeValue(ATTRIBUTE);
    //?} else {
    /*return player.getAttributeValue(ATTRIBUTE.asHolder());
    *///?}
  }

  public static void setSight(Player player, double value) {
    //? if <1.21 {
    /*player.getAttribute(ATTRIBUTE.get()).setBaseValue(value);
    *///?} elif <26.4 {
    player.getAttribute(ATTRIBUTE).setBaseValue(value);
    //?} else {
    /*player.getAttribute(ATTRIBUTE.asHolder()).setBaseValue(value);
    *///?}
  }
}
