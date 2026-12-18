package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
*///?} else {
import java.util.function.BiConsumer;
import net.minecraft.world.item.ItemStack;
//?}
//? if >=1.21.11 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

/**
 * Records who placed each TNT block and hands that name to the primed TNT it becomes. No loader
 * has events for a block being placed, removed, blown up or lit by any cause, so the block hooks
 * are overridden directly.
 */
@SuppressWarnings("deprecation")
@Mixin(TntBlock.class)
abstract class TntBlockMixin extends Block {
  private TntBlockMixin(Properties properties) {
    super(properties);
  }

  @Inject(method = "onPlace", at = @At("HEAD"))
  private void placed(
      BlockState state,
      Level world,
      BlockPos pos,
      BlockState old,
      boolean notify,
      CallbackInfo ci) {
    if (world.isClientSide() || old.is(state.getBlock())) return;
    String owner = Witness.takeExpectedPlacer(world, pos);
    Witness.record(world, pos, owner != null ? owner : Witness.currentPlacer(world, pos));
  }

  //? if <1.21.11 {
  @Override
  public void onRemove(
      BlockState state, Level world, BlockPos pos, BlockState next, boolean moved) {
    if (!world.isClientSide() && !next.is(state.getBlock())) {
      //? if <1.21 {
      /*Witness.forget(world, pos);
      *///?} else {
      Witness.record(world, pos, null);
      //?}
    }
    super.onRemove(state, world, pos, next, moved);
  }
  //?} else {
  /*@Override
  protected void affectNeighborsAfterRemoval(
      BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
    Witness.record(world, pos, null);
    super.affectNeighborsAfterRemoval(state, world, pos, moved);
  }
  *///?}

  //? if <1.21 {
  /*@WrapMethod(method = "wasExploded")
  private void keepPlacer(Level world, BlockPos pos, Explosion blast, Operation<Void> original) {
    Witness.duringPlacement(
        world,
        pos,
        Witness.removedPlacer(world, pos),
        () -> {
          original.call(world, pos, blast);
          return null;
        });
  }
  *///?} elif <1.21.11 {
  @Override
  protected void onExplosionHit(
      BlockState state,
      Level world,
      BlockPos pos,
      Explosion blast,
      BiConsumer<ItemStack, BlockPos> drops) {
    Witness.duringPlacement(
        world,
        pos,
        Witness.placer(world, pos),
        () -> {
          super.onExplosionHit(state, world, pos, blast, drops);
          return null;
        });
  }
  //?} else {
  /*@Override
  protected void onExplosionHit(
      BlockState state,
      ServerLevel world,
      BlockPos pos,
      Explosion blast,
      BiConsumer<ItemStack, BlockPos> drops) {
    Witness.duringPlacement(
        world,
        pos,
        Witness.placer(world, pos),
        () -> {
          super.onExplosionHit(state, world, pos, blast, drops);
          return null;
        });
  }
  *///?}

  @ModifyArg(
      //? if <1.21.11 {
      method =
          "explode(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)V",
      //?} elif <26.4 {
      /*method =
          "prime(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)Z",
      *///?} else {
      /*method =
          "prime(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z",
      *///?}
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
  private static Entity rememberIgnition(Entity entity, @Local(argsOnly = true) BlockPos pos) {
    PrimedTnt tnt = (PrimedTnt) entity;
    String name =
        tnt.getOwner() instanceof Player player
            ? Witness.playerName(player)
            : Witness.placer(tnt.level(), pos);
    if (name == null) name = Witness.currentPlacer(tnt.level(), pos);
    if (name != null) Witness.setOwner(tnt, name);
    return tnt;
  }

  @ModifyArg(
      method = "wasExploded",
      at =
          @At(
              value = "INVOKE",
              //? if <1.21.11 {
              target =
                  "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
              //?} else {
              /*target =
                  "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
              *///?}
  private Entity rememberChain(
      Entity entity,
      @Local(argsOnly = true) BlockPos pos,
      @Local(argsOnly = true) Explosion blast) {
    String name = Witness.currentPlacer(entity.level(), pos);
    if (name == null && blast.getDirectSourceEntity() != null) {
      name = Witness.owner(blast.getDirectSourceEntity());
    }
    if (name == null && blast.getIndirectSourceEntity() instanceof Player player) {
      name = Witness.playerName(player);
    }
    if (name != null) Witness.setOwner(entity, name);
    return entity;
  }
}
