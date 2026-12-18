package dev.cjber.minecrafttweaks.glasses;

//? if <1.21 {
/*import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.21.11 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance;
//?} elif <26.4 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger.SimpleInstance;
*///?} else {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger.SimpleInstance;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
*///?}
import net.minecraft.server.level.ServerPlayer;

/** Fires when worn glasses clear Blindness; the Second Sight advancement listens for it. */
//? if <1.21 {
/*public final class CuredBlindnessCriterion
    extends SimpleCriterionTrigger<CuredBlindnessCriterion.Conditions> {
  public static final ResourceLocation ID = Ids.of("cured_blindness");

  public void trigger(ServerPlayer player) {
    trigger(player, conditions -> true);
  }

  @Override
  public ResourceLocation getId() {
    return ID;
  }

  @Override
  protected Conditions createInstance(
      JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
    return new Conditions(player);
  }

  public static final class Conditions extends AbstractCriterionTriggerInstance {
    Conditions(ContextAwarePredicate player) {
      super(ID, player);
    }
  }
}
*///?} else {
public final class CuredBlindnessCriterion
    extends SimpleCriterionTrigger<CuredBlindnessCriterion.Conditions> {
  @Override
  public Codec<Conditions> codec() {
    return Conditions.CODEC;
  }

  public void trigger(ServerPlayer player) {
    trigger(player, conditions -> true);
  }

  //? if <26.4 {
  public record Conditions(Optional<ContextAwarePredicate> player) implements SimpleInstance {
    static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        EntityPredicate.ADVANCEMENT_CODEC
                            .optionalFieldOf("player")
                            .forGetter(Conditions::player))
                    .apply(instance, Conditions::new));
  }
  //?} else {
  /*public record Conditions(Optional<Holder<LootItemCondition>> player) implements SimpleInstance {
    static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Conditions::player))
                    .apply(instance, Conditions::new));
  }
  *///?}
}
//?}
