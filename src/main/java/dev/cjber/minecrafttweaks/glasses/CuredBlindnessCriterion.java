package dev.cjber.minecrafttweaks.glasses;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance;
import net.minecraft.server.level.ServerPlayer;

public final class CuredBlindnessCriterion extends SimpleCriterionTrigger<CuredBlindnessCriterion.Conditions> {
   public Codec<CuredBlindnessCriterion.Conditions> codec() {
      return CuredBlindnessCriterion.Conditions.CODEC;
   }

   public void trigger(ServerPlayer player) {
      this.trigger(player, conditions -> true);
   }

   public record Conditions(Optional<ContextAwarePredicate> player) implements SimpleInstance {
      static final Codec<CuredBlindnessCriterion.Conditions> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(CuredBlindnessCriterion.Conditions::player))
            .apply(instance, CuredBlindnessCriterion.Conditions::new)
      );
   }
}
