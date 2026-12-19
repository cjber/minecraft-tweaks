package dev.cjber.minecrafttweaks.glasses;

import dev.architectury.platform.Platform;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
//? if >=1.21 {
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
//?}

/** The effect that applies a player's sight limit when they are not wearing glasses. */
public final class UnaidedSight extends MobEffect {
  // Vanilla builds the player attribute list while registries are still being filled, so the
  // attribute registers itself through the loader's deferred registry.
  public static final DeferredRegister<Attribute> ATTRIBUTES =
      DeferredRegister.create("minecrafttweaks", Registries.ATTRIBUTE);
  public static final RegistrySupplier<Attribute> ATTRIBUTE =
      ATTRIBUTES.register(
          Ids.of("unaided_sight"),
          () ->
              new RangedAttribute("attribute.name.clearsight.unaided_sight", 0.0, 0.0, 128.0)
                  .setSyncable(true));
  private static boolean registered;

  UnaidedSight() {
    super(MobEffectCategory.HARMFUL, 0x657983);
  }

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    ATTRIBUTES.register();
  }

  static {
    // Fabric builds DefaultAttributes before mod initialisers run, so the attribute has to be
    // present the first time the player attribute mixin touches it.
    if (Platform.isFabric()) {
      register();
    }
  }

  //? if >=1.21 {
  private static Holder<Attribute> attribute() {
    return BuiltInRegistries.ATTRIBUTE.wrapAsHolder(ATTRIBUTE.get());
  }
  //?}

  public static AttributeSupplier.Builder addAttribute(AttributeSupplier.Builder builder) {
    //? if <1.21 {
    /*return builder.add(ATTRIBUTE.get());
    *///?} else {
    return builder.add(attribute());
    //?}
  }

  public static void copySight(Player oldPlayer, Player newPlayer) {
    //? if <1.21 {
    /*newPlayer
        .getAttribute(ATTRIBUTE.get())
        .setBaseValue(oldPlayer.getAttributeBaseValue(ATTRIBUTE.get()));
    *///?} else {
    newPlayer.getAttribute(attribute()).setBaseValue(oldPlayer.getAttributeBaseValue(attribute()));
    //?}
  }

  public static double sight(Player player) {
    //? if <1.21 {
    /*return player.getAttributeValue(ATTRIBUTE.get());
    *///?} else {
    return player.getAttributeValue(attribute());
    //?}
  }

  public static void setSight(Player player, double value) {
    //? if <1.21 {
    /*player.getAttribute(ATTRIBUTE.get()).setBaseValue(value);
    *///?} else {
    player.getAttribute(attribute()).setBaseValue(value);
    //?}
  }
}
