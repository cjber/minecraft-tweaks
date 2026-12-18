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

//? if <1.21 {
/*public final class CuredBlindnessCriterion extends SimpleCriterionTrigger<CuredBlindnessCriterion.Conditions> {
   public static final ResourceLocation ID = Ids.of("cured_blindness");

   public void trigger(ServerPlayer player) {
      this.trigger(player, conditions -> true);
   }

   public ResourceLocation getId() {
      return ID;
   }

   protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
      return new Conditions(player);
   }

   public static final class Conditions extends AbstractCriterionTriggerInstance {
      Conditions(ContextAwarePredicate player) {
         super(CuredBlindnessCriterion.ID, player);
      }
   }
}
*///?} else {
public final class CuredBlindnessCriterion extends SimpleCriterionTrigger<CuredBlindnessCriterion.Conditions> {
   public Codec<CuredBlindnessCriterion.Conditions> codec() {
      return CuredBlindnessCriterion.Conditions.CODEC;
   }

   public void trigger(ServerPlayer player) {
      this.trigger(player, conditions -> true);
   }

   public record Conditions(
      //? if <26.4 {
      Optional<ContextAwarePredicate> player
      //?} else {
      /*Optional<Holder<LootItemCondition>> player
      *///?}
   ) implements SimpleInstance {
      static final Codec<CuredBlindnessCriterion.Conditions> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
            //? if <26.4 {
            EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(CuredBlindnessCriterion.Conditions::player)
            //?} else {
            /*LootItemCondition.CODEC.optionalFieldOf("player").forGetter(CuredBlindnessCriterion.Conditions::player)
            *///?}
         ).apply(instance, CuredBlindnessCriterion.Conditions::new)
      );
   }
}
//?}
