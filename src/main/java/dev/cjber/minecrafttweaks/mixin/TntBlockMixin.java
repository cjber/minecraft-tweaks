package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
//? if >=1.21.11 {
/*import net.minecraft.server.level.ServerLevel;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TntBlock.class)
abstract class TntBlockMixin extends Block {
   private TntBlockMixin(Properties settings) {
      super(settings);
   }

   @Inject(method = "onPlace", at = @At("HEAD"))
   private void placed(BlockState state, Level world, BlockPos pos, BlockState old, boolean notify, CallbackInfo ci) {
      if (!world.isClientSide() && !old.is(state.getBlock())) {
         String owner = Witness.takeExpectedPlacer(world, pos);
         if (owner == null) {
            owner = Witness.currentPlacer(world, pos);
         }
         Witness.record(world, pos, owner);
      }
   }

   //? if >=1.21 && <1.21.11 {
   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState next, boolean moved) {
      if (!world.isClientSide() && !next.is(state.getBlock())) {
         Witness.record(world, pos, null);
      }

      super.onRemove(state, world, pos, next, moved);
   }
   //?} elif >=1.21.11 {
   /*public void affectNeighborsAfterRemoval(BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
      if (!world.isClientSide()) {
         Witness.record(world, pos, null);
      }

      super.affectNeighborsAfterRemoval(state, world, pos, moved);
   }
   *///?}

   //? if <1.21 {
   /*@com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod(method = "wasExploded")
   private void keepPlacer(Level world, BlockPos pos, Explosion blast, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
      String owner = Witness.placer(world, pos);
      if (owner == null) {
         original.call(new Object[]{world, pos, blast});
      } else {
         Witness.duringPlacement(world, pos, owner, () -> {
            original.call(new Object[]{world, pos, blast});
            return null;
         });
      }
   }
   *///?}

   //? if >=1.21 && <1.21.11 {
   protected void onExplosionHit(BlockState state, Level world, BlockPos pos, Explosion blast, BiConsumer<ItemStack, BlockPos> drops) {
      Witness.duringPlacement(world, pos, Witness.placer(world, pos), () -> {
         super.onExplosionHit(state, world, pos, blast, drops);
         return null;
      });
   }
   //?} elif >=1.21.11 {
   /*protected void onExplosionHit(BlockState state, ServerLevel world, BlockPos pos, Explosion blast, BiConsumer<ItemStack, BlockPos> drops) {
      Witness.duringPlacement(world, pos, Witness.placer(world, pos), () -> {
         super.onExplosionHit(state, world, pos, blast, drops);
         return null;
      });
   }
   *///?}

   @ModifyArg(
      //? if <1.21.11 {
      method = "explode(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)V",
      //?} elif <26.4 {
      /*method = "prime(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)Z",
      *///?} else {
      /*method = "prime(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z",
      *///?}
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
   )
   private static Entity rememberIgnition(Entity entity, @Local(argsOnly = true) BlockPos pos) {
      PrimedTnt tnt = (PrimedTnt)entity;
      String name = tnt.getOwner() instanceof Player player ? Witness.playerName(player) : Witness.placer(tnt.level(), pos);
      if (name == null) {
         name = Witness.currentPlacer(tnt.level(), pos);
      }

      if (name != null) {
         Witness.setOwner(tnt, name);
      }

      return tnt;
   }

   @ModifyArg(
      //? if <1.21.11 {
      method = "wasExploded",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
      //?} else {
      /*method = "wasExploded",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
      *///?}
   )
   private Entity rememberChain(Entity entity, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Explosion blast) {
      String name = Witness.currentPlacer(entity.level(), pos);
      if (name == null && blast.getDirectSourceEntity() != null) {
         name = Witness.owner(blast.getDirectSourceEntity());
      }

      if (name == null && blast.getIndirectSourceEntity() instanceof Player player) {
         name = Witness.playerName(player);
      }

      if (name != null) {
         Witness.setOwner(entity, name);
      }

      return entity;
   }
}
