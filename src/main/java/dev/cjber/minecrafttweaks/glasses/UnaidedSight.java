package dev.cjber.minecrafttweaks.glasses;

import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

/** The effect that applies a player's sight limit when they are not wearing glasses. */
public final class UnaidedSight extends StatusEffect {
  // Vanilla builds the player attribute list while the registries are still being filled, before
  // any
  // mod initialiser runs, so the attribute registers itself the first time the mixin touches it.
  public static final RegistryEntry<EntityAttribute> ATTRIBUTE =
      Registry.registerReference(
          Registries.ATTRIBUTE,
          Ids.of("unaided_sight"),
          new ClampedEntityAttribute("attribute.name.clearsight.unaided_sight", 0, 0, 128)
              .setTracked(true));

  UnaidedSight() {
    super(StatusEffectCategory.HARMFUL, 0x657983);
  }
}
