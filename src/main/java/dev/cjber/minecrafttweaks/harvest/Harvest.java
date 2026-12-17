package dev.cjber.minecrafttweaks.harvest;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

/** Right-click a fully grown crop to collect its drops and leave a freshly planted one. */
public final class Harvest {
  private Harvest() {}

  public static ActionResult onUseBlock(
      PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
    if (hand != Hand.MAIN_HAND
        || !player.canModifyBlocks()
        || !world.canPlayerModifyAt(player, hit.getBlockPos())
        || player.isSneaking()
        || !ConfigFile.get().rightClickHarvest) {
      return ActionResult.PASS;
    }
    BlockPos pos = hit.getBlockPos();
    BlockState state = world.getBlockState(pos);
    BlockState replanted = replanted(state);
    if (replanted == null) return ActionResult.PASS;
    if (world instanceof ServerWorld server) harvest(server, pos, state, replanted, player);
    return ActionResult.SUCCESS;
  }

  /** The age 0 state that replaces a fully grown crop, or null for anything else. */
  public static BlockState replanted(BlockState state) {
    Block block = state.getBlock();
    if (block instanceof CropBlock crop) {
      return crop.isMature(state) ? crop.withAge(0) : null;
    }
    if (block instanceof NetherWartBlock) {
      return state.get(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE
          ? state.with(NetherWartBlock.AGE, 0)
          : null;
    }
    if (block instanceof CocoaBlock) {
      return state.get(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE ? state.with(CocoaBlock.AGE, 0) : null;
    }
    return null;
  }

  private static void harvest(
      ServerWorld world,
      BlockPos pos,
      BlockState state,
      BlockState replanted,
      PlayerEntity player) {
    ItemStack tool = player.getMainHandStack();
    List<ItemStack> drops = Block.getDroppedStacks(state, world, pos, null, player, tool);
    // The new plant costs one seed from the drops, as if the player had replanted it by hand (when
    // the drops have no seed, the replant is free).
    Item seed = state.getBlock().getPickStack(world, pos, state).getItem();
    for (ItemStack stack : drops) {
      if (stack.isOf(seed)) {
        stack.decrement(1);
        break;
      }
    }
    world.setBlockState(pos, replanted, Block.NOTIFY_ALL);
    world.emitGameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Emitter.of(player, replanted));
    world.playSound(
        null,
        pos,
        state.getSoundGroup().getBreakSound(),
        SoundCategory.BLOCKS,
        1.0F,
        0.8F + world.random.nextFloat() * 0.4F);
    for (ItemStack stack : drops) {
      if (!stack.isEmpty()) Block.dropStack(world, pos, stack);
    }
    player.incrementStat(Stats.MINED.getOrCreateStat(state.getBlock()));
    player.addExhaustion(0.005F);
  }
}
