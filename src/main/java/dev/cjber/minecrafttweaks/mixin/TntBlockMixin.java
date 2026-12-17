package dev.cjber.minecrafttweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.cjber.minecrafttweaks.tntwitness.Witness;
import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.TntBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TntBlock.class)
abstract class TntBlockMixin extends Block {
  private TntBlockMixin(Settings settings) {
    super(settings);
  }

  @Inject(method = "onBlockAdded", at = @At("HEAD"))
  private void placed(
      BlockState state,
      World world,
      BlockPos pos,
      BlockState old,
      boolean notify,
      CallbackInfo ci) {
    if (!world.isClient && !old.isOf(state.getBlock())) {
      Witness.record(world, pos, Witness.currentPlacer(world, pos));
    }
  }

  @Override
  protected void onStateReplaced(
      BlockState state, World world, BlockPos pos, BlockState next, boolean moved) {
    if (!world.isClient && !next.isOf(state.getBlock())) Witness.record(world, pos, null);
    super.onStateReplaced(state, world, pos, next, moved);
  }

  @Override
  protected void onExploded(
      BlockState state,
      World world,
      BlockPos pos,
      Explosion blast,
      BiConsumer<ItemStack, BlockPos> drops) {
    Witness.duringPlacement(
        world,
        pos,
        Witness.placer(world, pos),
        () -> {
          super.onExploded(state, world, pos, blast, drops);
          return null;
        });
  }

  @ModifyArg(
      method =
          "primeTnt(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/LivingEntity;)V",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
  private static Entity rememberIgnition(Entity entity, @Local(argsOnly = true) BlockPos pos) {
    TntEntity tnt = (TntEntity) entity;
    String name =
        tnt.getOwner() instanceof PlayerEntity player
            ? player.getGameProfile().getName()
            : Witness.placer(tnt.getWorld(), pos);
    if (name == null) name = Witness.currentPlacer(tnt.getWorld(), pos);
    if (name != null) tnt.setAttached(Witness.OWNER, name);
    return tnt;
  }

  @ModifyArg(
      method = "onDestroyedByExplosion",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
  private Entity rememberChain(
      Entity entity,
      @Local(argsOnly = true) BlockPos pos,
      @Local(argsOnly = true) Explosion blast) {
    String name = Witness.currentPlacer(entity.getWorld(), pos);
    if (name == null && blast.getEntity() != null)
      name = blast.getEntity().getAttached(Witness.OWNER);
    if (name == null && blast.getCausingEntity() instanceof PlayerEntity player)
      name = player.getGameProfile().getName();
    if (name != null) entity.setAttached(Witness.OWNER, name);
    return entity;
  }
}
