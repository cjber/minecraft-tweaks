package dev.cjber.minecrafttweaks.glasses;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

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
}
