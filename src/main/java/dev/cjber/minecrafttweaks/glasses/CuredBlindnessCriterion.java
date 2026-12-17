package dev.cjber.minecrafttweaks.glasses;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

/** Fires when worn glasses clear Blindness; the Second Sight advancement listens for it. */
public final class CuredBlindnessCriterion
    extends AbstractCriterion<CuredBlindnessCriterion.Conditions> {
  @Override
  public Codec<Conditions> getConditionsCodec() {
    return Conditions.CODEC;
  }

  public void trigger(ServerPlayerEntity player) {
    trigger(player, conditions -> true);
  }

  public record Conditions(Optional<LootContextPredicate> player)
      implements AbstractCriterion.Conditions {
    static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(instance ->
            instance
                .group(
                    EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC
                        .optionalFieldOf("player")
                        .forGetter(Conditions::player))
                .apply(instance, Conditions::new));
  }
}
