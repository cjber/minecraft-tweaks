package dev.cjber.minecrafttweaks.harvest;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
//? if >=26.4 {
/*import net.minecraft.core.Holder;
*///?}

/** Right-click a fully grown crop to collect its drops and leave a freshly planted one. */
public final class Harvest {
  private Harvest() {}

  public static InteractionResult onUseBlock(
      Player player, Level world, InteractionHand hand, BlockHitResult hit) {
    if (hand != InteractionHand.MAIN_HAND
        || !player.mayBuild()
        || !world.mayInteract(player, hit.getBlockPos())
        || player.isShiftKeyDown()
        || !ConfigFile.get().rightClickHarvest) {
      return InteractionResult.PASS;
    }
    BlockPos pos = hit.getBlockPos();
    BlockState state = world.getBlockState(pos);
    BlockState replanted = replanted(state);
    if (replanted == null) return InteractionResult.PASS;
    if (world instanceof ServerLevel server) harvest(server, pos, state, replanted, player);
    return InteractionResult.SUCCESS;
  }

  /** The age 0 state that replaces a fully grown crop, or null for anything else. */
  public static BlockState replanted(BlockState state) {
    Block block = state.getBlock();
    if (block instanceof CropBlock crop) {
      return crop.isMaxAge(state) ? crop.getStateForAge(0) : null;
    }
    if (block instanceof NetherWartBlock) {
      return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE
          ? state.setValue(NetherWartBlock.AGE, 0)
          : null;
    }
    if (block instanceof CocoaBlock) {
      return state.getValue(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE
          ? state.setValue(CocoaBlock.AGE, 0)
          : null;
    }
    return null;
  }

  private static void harvest(
      ServerLevel world, BlockPos pos, BlockState state, BlockState replanted, Player player) {
    ItemStack tool = player.getMainHandItem();
    List<ItemStack> drops = Block.getDrops(state, world, pos, null, player, tool);
    // The new plant costs one seed from the drops, as if the player had replanted it by hand (when
    // the drops have no seed, the replant is free).
    //? if <1.21.11 {
    Item seed = state.getBlock().getCloneItemStack(world, pos, state).getItem();
    //?} else {
    /*Item seed = state.getCloneItemStack(world, pos, false).getItem();
    *///?}
    for (ItemStack stack : drops) {
      if (stack.is(seed)) {
        stack.shrink(1);
        break;
      }
    }
    world.setBlock(pos, replanted, Block.UPDATE_ALL);
    world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, replanted));
    //? if <26.4 {
    SoundEvent breakSound = state.getSoundType().getBreakSound();
    //?} else {
    /*SoundEvent breakSound = state.getSounds(world).breakSound().map(Holder::value).orElseThrow();
    *///?}
    world.playSound(
        null,
        pos,
        breakSound,
        SoundSource.BLOCKS,
        1.0F,
        0.8F + world.getRandom().nextFloat() * 0.4F);
    for (ItemStack stack : drops) {
      if (!stack.isEmpty()) Block.popResource(world, pos, stack);
    }
    player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
    player.causeFoodExhaustion(0.005F);
  }
}
